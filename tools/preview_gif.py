"""Write the preview's frames as a GIF whose colours hold still."""
from PIL import Image

AREA_COLORS, RANGE_COLORS = 192, 64


def write_gif(images, target):
    """Joins {images}, RGB and all of one size, into a looping 25 fps GIF."""
    palette = shared_palette(images)
    # Undithered, as dithering would shimmer and triple the file.
    frames = [image.quantize(palette=palette, dither=Image.Dither.NONE) for image in images]
    frames[0].save(target, save_all=True, append_images=frames[1:], duration=40, loop=0, optimize=True)


def shared_palette(images):
    """
    One palette for every frame: with a palette per frame the same thing changes its colour from frame to frame. Most
    of its colours go by area, for smooth gradients; the rest cover the whole range of colours, however few pixels
    have one, or small things such as the black shoes would turn as blue as the sky around them.
    """
    sample = images[::5]
    width, height = images[0].size
    film = Image.new('RGB', (width, height * len(sample)))
    for n, image in enumerate(sample):
        film.paste(image, (0, n * height))
    by_area = film.quantize(colors=AREA_COLORS, method=Image.Quantize.MEDIANCUT)
    by_range = film.quantize(colors=RANGE_COLORS, method=Image.Quantize.MAXCOVERAGE)
    palette = Image.new('P', (1, 1))
    palette.putpalette(by_area.getpalette()[:3 * AREA_COLORS] + by_range.getpalette()[:3 * RANGE_COLORS])
    return palette
