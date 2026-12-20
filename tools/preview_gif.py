"""Write the preview's frames as a GIF whose colours hold still."""
from collections import Counter

from PIL import Image

AREA_COLORS, RANGE_COLORS = 240, 16


def write_gif(images, target):
    """Joins {images}, RGB and all of one size, into a looping 25 fps GIF."""
    areas = Counter()
    for image in images:
        areas.update({color: area for area, color in image.getcolors(image.width * image.height)})
    palette = shared_palette(areas)
    shades = list(zip(palette[::3], palette[1::3], palette[2::3], strict=True))
    # Pillow matches colours to a palette only roughly, enough to put stripes of another colour on the house.
    index = {packed(Image.new('RGB', (1, 1), color))[0]: nearest(color, shades) for color in areas}
    # Undithered, as dithering would shimmer and triple the file.
    frames = []
    for image in images:
        frame = Image.frombytes('P', image.size, bytes(map(index.__getitem__, packed(image))))
        frame.putpalette(palette)
        frames.append(frame)
    frames[0].save(target, save_all=True, append_images=frames[1:], duration=40, loop=0, optimize=True)


def shared_palette(areas):
    """
    One palette for every frame: with a palette per frame the same thing changes its colour from frame to frame. Most
    of its colours go by area, for smooth gradients, but by its square root, or the few frames in which the house fades
    to grey would get none. The rest cover the whole range of colours, however few pixels have one, or small things such
    as the black shoes would turn as blue as the sky around them. {areas} counts the pixels of each colour in all frames.
    """
    swatch = [color for color, area in sorted(areas.items()) for _ in range(round(area ** 0.5))]
    sample = Image.new('RGB', (len(swatch), 1))
    sample.putdata(swatch)
    by_area = sample.quantize(colors=AREA_COLORS, method=Image.Quantize.MEDIANCUT, kmeans=1)
    by_range = sample.quantize(colors=RANGE_COLORS, method=Image.Quantize.MAXCOVERAGE)
    return by_area.getpalette()[:3 * AREA_COLORS] + by_range.getpalette()[:3 * RANGE_COLORS]


def nearest(color, shades):
    """The index of the shade closest to {color}; a wrong tint counts on top, as it shows more than a wrong brightness."""
    red, green, blue = color

    def distance(n):
        r, g, b = shades[n][0] - red, shades[n][1] - green, shades[n][2] - blue
        return r * r + g * g + b * b + (r - g) ** 2 + (g - b) ** 2 + (b - r) ** 2

    return min(range(len(shades)), key=distance)


def packed(image):
    """The pixels of {image} as one number each, which is much faster to look up than three."""
    return memoryview(image.convert('RGBA').tobytes()).cast('I')
