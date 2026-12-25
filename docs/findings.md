# Findings

What a review, a check or the work itself turned up and nobody has fixed yet. An entry goes when it is fixed or becomes an
issue.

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

## The budget of 420 painter calls is passed in rare moments (2026-12-25)

- **Where:** `SkyBudgetTest.noChangeOfWeatherTakesMoreCalls`, the row *Economy* in `docs/animation.md`.
- **What:** The test looks at a change of weather from 6 start times, at 3 heights of the sun and on 4 screens, so "at any
  moment" in `docs/animation.md` is not quite true. In a simulation one change of weather reached 423 calls at most (`POURING`
  to `HAIL` and `FOG` to `POURING`, at 2560x1080), in 2 of 3,000 runs, for under 0.4 seconds each. Changes about every 12
  seconds reached 437 at most, in 545 of 35 million frames.
- **Effect:** None known that can be seen.
- **Why it was left:** The way down is to thin one weather's trace while another's fades, which is not worth it for an effect
  nobody has seen.

## The clouds' lit side takes one larger step as the sun passes −12° (2026-12-25)

- **Where:** `CloudLight`, the `Math.sqrt(day)` in `lit`.
- **What:** The root is steepest where the daylight begins, so the first step of the sun above −12° turns a cloud's lit side by up to 6 of
  255: 6 in `windy`, 5 in `partlycloudy`, 3 in `cloudy`, `rainy`, `hail` and `snowy-rainy`. The far bank's crowns turn with it.
  Every other step through twilight turns the lit side by at most 3, and none turns a color of the weather's tint by more than 2.
- **Effect:** Hardly seen: one small step in the clouds' brightness, once at dawn and once at dusk.
- **Why it was left:** It is older than the weather's colors at night, and another curve would change the clouds through all of twilight.

## No test holds the night sky to its 0.12 in every weather and season (2026-12-25)

- **Where:** `SkyGradientTest.theNightIsDimAndBlue`, `SeasonToneTest.theNightStaysDimAndBlue`.
- **What:** They hold the mean luminance of 0.12 for the clear sky in each season and for an overcast one without a season, but not
  for a storm's, nor for an overcast one in a season. Measured over the year these stay below it, but only just: 0.1199 in a storm and
  in `pouring`.
- **Effect:** None now. A slightly lighter `SkyPalette.STORM_NIGHT` or season's tone could pass the 0.12 of `docs/sky.md` unnoticed.
- **Why it was left:** It turned up in a check of the docs, which changed no test.
