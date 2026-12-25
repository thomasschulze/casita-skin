"""Write the preview's frames as an animated WebP."""

# One frame of the animations, as RenderPreview writes them.
FRAME_MS = 40
# Lossy at 80: the storm's rain makes a GIF of the dance party 7.9 MB and this 1.9 MB, and the house looks the same.
QUALITY = 80
# The encoder's effort, 0 to 6: 6 takes thirty times as long for a file 5 % smaller.
METHOD = 4


def write_webp(images, target):
    """Joins {images}, RGB and all of one size, into a looping 25 fps animated WebP."""
    images[0].save(target, 'WEBP', save_all=True, append_images=images[1:], duration=FRAME_MS, loop=0, quality=QUALITY, method=METHOD)
