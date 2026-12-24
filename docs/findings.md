# Findings

What a review, a check or the work itself turned up and nobody has fixed yet. An entry goes when it is fixed or becomes an
issue.

## What Pixelguy's light costs on a tablet is not measured (2026-12-25)

- **Where:** `PixelRuns.fillRun`, drawn by `CanvasPainter.fillRoundedPolygonGradient`.
- **What:** With the soft light on, at any hour, up to 125 of his some 850 rectangles a frame are blends. Each blend is a
  path filled with a shader, not a plain rectangle, and allocates four small arrays.
- **Effect:** His acts might run less smoothly on a slow tablet. The tests hold how many rectangles and blends there are, not
  how long they take.
- **Why it was left:** It takes a device to measure. If it shows, reuse the arrays and fill an upright blend as a
  rectangle with the shader.
