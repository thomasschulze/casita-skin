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

## What `Painter.fillShapes` costs on a tablet is not measured (2026-12-25)

- **Where:** `CanvasPainter.fillShapes`, called by `ShapeBatch`.
- **What:** It puts dozens of drops into one path that changes on every frame. Android 7 may rasterize such a path into a
  texture as large as its box: the house's, five times a frame while it rains, and once the whole screen's, for the gleams
  of the drops on the glass. The preview's software renderer takes 0.20 ms for 60 drops as one path and 0.11 ms as 60
  circles.
- **Effect:** Rainy weather might run less smoothly on a slow tablet.
- **Why it was left:** It takes a device to measure. If it shows, split a batch by regions, paint fewer films of
  `WaterShapes`, or draw each gleam as an oval where the budget of ADR 0012 leaves the calls.

## No test draws with `CanvasPainter` (2026-12-25)

- **Where:** `android/CanvasPainter`.
- **What:** `fillShapes`, like its other fills, is checked by the compiler and through `Outline.traceShapes`, which it shares
  with the preview's painter, but never on Android.
- **Effect:** A mistake in the few lines of its own shows only on a device.
- **Why it was left:** The tests run without Android.

## Rain on the roof lies over what hangs before it (2026-12-25)

- **Where:** `ShowScene`, `RainOnHouse`.
- **What:** The water is painted once the whole house is, so a drop that bursts on the roof's tip lies before Ponder's light
  bulb.
- **Effect:** Hardly seen: a drop of a few pixels for up to 0.3 seconds.
- **Why it was left:** The bulb is drawn within the house, and a seam there would be for this alone.

## The cap of snow measures the roof anew on every frame (2026-12-25)

- **Where:** `SnowOnHouse.measure`, `HouseSurface.topOver`.
- **What:** Each of the cap's 49 places walks some 170 points of the outline, though the outline is the same array while the
  house's shape does not change. On a desktop computer all the snow takes 0.02 ms a frame without the painting itself.
- **Effect:** Perhaps half a millisecond on a slow tablet.
- **Why it was left:** It takes a device to measure. If it shows, keep the edge for each place until the array changes.

## In a flip some of the snow falls before Casita's face (2026-12-25)

- **Where:** `SnowSlide.lump`, `OffTheEave`.
- **What:** The hop into the flip shakes the snow loose, and the last lumps leave the eave while the house is upside down
  over its place. They then fall past the front, eyes and all.
- **Effect:** A few crumbs before the face for half a second, once in a flip in `snowy`.
- **Why it was left:** To let them fall behind the house, its drawn outline would have to be cut out of them.

## The seasons have not been seen on a device (2026-12-25)

- **Where:** `SeasonTone`, `AutumnHaze`, `Leaves`, `LoneLeaf`.
- **What:** Colors, haze and leaves were looked at in the preview alone. In autumn a windy frame draws up to 13 leaves, each
  an outline filled with a blend, and the haze is one more blend over 30 % of the screen.
- **Effect:** A panel that shows few shades may band the haze or the dim nights, and a slow tablet may drop frames in a windy
  autumn.
- **Why it was left:** It takes a device. The painter calls and the cover are within the budget of ADR 0012.

## A leaf in the air may change its kind as the hour turns (2026-12-25)

- **Where:** `SeasonLeaf.of`, `Leaves`, `YearClock`.
- **What:** During a passing the shares of the seasons move once an hour, by less than 0.25 percentage points. A leaf whose
  number lies in that gap turns into another season's, or comes or goes, in mid flight.
- **Effect:** Seldom seen: with nine things in the air in `windy` weather, once in some 35 to 75 hours of a passing.
- **Why it was left:** To keep each leaf as it set out, the show would have to remember them.

## The way a drop wipes through the mist covers what stands behind it (2026-12-25)

- **Where:** `GlassDrops.trail`, `MistOnGlass`.
- **What:** The clear way is painted in the sky's color, up to 54 % strong, as a painter cannot take the mist away again.
- **Effect:** Where Pixelguy or his car stands at the very edge of the screen in `fog`, most likely on a portrait one, a narrow stripe
  of sky color lies over it for a few seconds.
- **Why it was left:** The way would have to be cut out of three layers of mist, each with its own blend.

## The dew measures the roof for each of its beads (2026-12-25)

- **Where:** `DewOnHouse.bead`, `HouseSurface.overRoof`.
- **What:** Each of the 54 beads looks through the whole outline of the house for its place on the roof, in every frame of `fog`.
- **Effect:** Most of the dew's cost, about 0.01 ms a frame on a desktop.
- **Why it was left:** Small, and the same as for the snow cap: the places could be kept as long as the house's shape stays the same, for both at once.

## The small leaf off Pixelguy's hair flies across Casita's face (2026-12-25)

- **Where:** `LeavesOnSprites`.
- **What:** Torn off, it flies up to 0.74 house widths to the right and fades out there. Where he stands on Casita's left, that is before its face.
- **Effect:** In `windy` weather a leaf of 7 by 5 cells crosses an eye or the mouth for less than a second. The larger leaves on the glass keep off the face.
- **Why it was left:** To go around the face it would have to know where the house is, or fly off almost straight up.

## Android 7 may build blends anew on every frame (2026-12-25)

- **Where:** `KeptBlends.KEPT`, used by `CanvasPainter`.
- **What:** `KeptBlends` keeps 128 shaders, but Android 7 keeps the textures behind them in a cache of its own, of 512 KB by
  default (`GradientCache.cpp` in HWUI, AOSP 7.0). Rain at noon needs 911 KB a frame on average, 352 KB in 3.21.0, and fog
  1989 KB, 1264 KB in 3.21.0. What does not fit is built again.
- **Effect:** The screensaver might stutter on a tablet with Android 7. Many weathers were already over 512 KB in 3.21.0.
- **Why it was left:** The numbers are worked out for GLES 3, not measured. It takes a device to see whether it shows.

## The budget of 420 painter calls is passed in rare moments (2026-12-25)

- **Where:** `SkyBudgetTest.noChangeOfWeatherTakesMoreCalls`, the row *Economy* in `docs/animation.md`.
- **What:** The test looks at a change of weather from 6 start times, at 3 heights of the sun and on 4 screens, so "at any
  moment" in `docs/animation.md` is not quite true. In a simulation one change of weather reached 423 calls at most (`POURING`
  to `HAIL` and `FOG` to `POURING`, at 2560x1080), in 2 of 3,000 runs, for under 0.4 seconds each. Changes about every 12
  seconds reached 437 at most, in 545 of 35 million frames.
- **Effect:** None known that can be seen.
- **Why it was left:** The way down is to thin one weather's trace while another's fades, which is not worth it for an effect
  nobody has seen.
