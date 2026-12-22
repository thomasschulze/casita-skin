# Animations are lossy animated WebP

The README shows Casita in motion: a voice turn, and four acts in their weathers in two rows of two, the kickflip in
snow by day, Pixelguy at sunset, the dance party in a thunderstorm at night and the shooting star on a clear night. The
screensaver page shows the four acts too. The preview also writes animations for a look on the desktop: several acts,
the newest act and a whole day.

`tools/preview_webp.py` writes every one of them as a lossy animated WebP: 25 fps, looping, quality 80, encoder effort
4. A thunderstorm's rain changes about 30 % of the pixels in every frame, so the 16.6 s dance party in the storm, at
320×200, takes 1.9 MB.

## Consequences

- The README's animations are `docs/*.webp`, made by `tools/render_preview.py` alongside the thumbnail
  `assets/skin.webp`; the preview's own animations are `dist/preview/*.webp`.
- Browsers and GitHub play animated WebP in an image tag, so the README needs no HTML around the images.
- Lossy WebP stores colour at half the resolution, so a shape a few pixels wide drifts by up to 15 levels in a
  channel; the house's flat blue and its gradients keep their colour, with no 256-colour palette to band them.
  `tools/test_preview_webp.py` holds this, and that every frame plays 40 ms and the animation loops.
- Effort 4 encodes the dance party in 4 s; effort 6 takes two minutes for a file 5 % smaller, too slow for the preview
  skill, which renders twice for each comparison.

## Considered options

- **GIF with one shared palette for all frames, undithered.** Used until the four acts came: the dance party in the
  storm took 7.9 MB, and the README about 11.8 MB in all. Not taken: a GIF can write only the pixels that change, but
  the rain changes too many.
- **GIF at 12.5 fps.** Not taken: the storm still took 4.5 MB, and the dance looked choppy.
- **Lossy WebP at quality 70 or 90.** 70 takes 1.3 MB but softens the rain; 90 takes 2.9 MB and looks the same as 80.
- **An MP4 video.** Not taken: a README plays only videos uploaded to GitHub, not files in the repository.
- **Animated PNG.** Not taken: it is lossless, so no smaller than the GIF.
