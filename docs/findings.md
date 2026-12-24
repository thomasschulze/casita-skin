# Findings left open

What a review, a check or the work itself turned up and nobody has fixed yet. One entry each; delete it once it is done.

- **What `Painter.fillShapes` costs on an old tablet is not measured.** It puts dozens of drops into one path that changes on
  every frame. Android 7 may rasterize such a path into a texture as large as its box, up to the whole house, five times a
  frame while it rains. The preview's software renderer takes 0.20 ms for 60 drops as one path and 0.11 ms as 60 circles.
  To do: watch the frame rate on a wall tablet in `pouring`; if it drops, split a `ShapeBatch` by regions or paint two films
  of `WaterShapes`, not three.
- **No test draws with `CanvasPainter`.** Its `fillShapes`, like its other fills, is checked by the compiler and by the shared
  `Outline.traceShapes`, which the preview's painter runs through too, but never on Android.
- **Water is drawn over what hangs before the house.** The rain on the house is painted once the whole of it is, so a drop that
  bursts on the roof's tip lies before Ponder's light bulb. It has not been seen to disturb.
