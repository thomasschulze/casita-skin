# The moon shows its phase

The screensaver's moon was one fixed crescent, lit on the lower left toward the house. In the north that reads as a
waning moon on every night of the year. The user asked whether the real phase could be read from Home Assistant.
`docs/research/moon-phase.md` found that it can, but coarsely and only with an integration the user has to add, while the
device's clock alone gives it better.

The moon shows its real phase:

- **From the device's clock.** `LunarCurve` works out the elongation, how far the moon has gone round from the sun: 0° at
  new moon, 180° at full moon. It adds six sines to a mean motion, after Meeus. `Surroundings.moon()` gives the phase,
  and a `MoonPhase` travels in every `ShowFrame`, as the sun does, so the same moment still draws the same picture
  (ADR 0001).
- **The shadow's edge is half an ellipse.** The lit side is half the disc, less that ellipse up to a half moon and more it
  beyond. Four layers soften the edge and together are lit as much as the phase says, to within 0.6 percentage points.
- **North unless switched.** A waxing moon is lit on the lower right, a waning one on the lower left, 24° below level. The
  switch **Southern Hemisphere** (`southernHemisphere`, off by default) mirrors that and turns the maria upside down.
  It also sets the seasons half a year on (ADR 0037).
- **A thin crescent stays at new moon,** never less than 4 % of the disc, as the night's light on Casita and the clouds
  comes from the moon. Within 30° of new moon, about two and a half days either side, the light turns through straight
  down, so it changes sides without a jump.
- **Five maria, fixed on the disc.** One shows only once the light has passed all of it, so the shadow never cuts it.
- **Honey only beside a shadow.** The shade toward the dark, `#D8BE8C`, blends into the limb's cream, `#F6EBC6`, from half
  to full moon. A full moon is cream all over.
- **A faint moon stays cream in every phase.** As weather and twilight dim the moon, its lit side fades by the root of
  the starlight up to a half moon, so a faint crescent stays cream, and toward full moon it shows as
  1 − (1 − √starlight)²: a full moon shows 83 % in fog and 63 % with the sun 4° below the horizon. The user chose this
  from two pictures side by side.

The light is as ADR 0010 and 0012 have it: the same color, strength and direction under every phase.

## Consequences

- For about half of the month the lit side faces away from the house. The user accepted that for the real phase.
- `LunarCurveTest` holds the formula within an hour of 19 phase times of the US Naval Observatory in 2000, 2026 and 2050,
  among them the ones it misses by the most. Over all 148 of those years it was at most 0.77 hours off.
- A wrong device clock shows a wrong phase: a day's error changes the lit part by at most 12 percentage points.
  Home Assistant's own moon sensor changes once a day at most, so it can name another phase for a day.
- The moon keeps its corner all night, though the real one rises and sets. It is a true shape in an invented place.
- `MoonShape` is made for the phase rounded to a quarter of a degree, about half an hour, and kept that long, so drawing a
  frame makes no new outline. If the clock is corrected or the switch flipped, the next frame shows it, without a glide.
- `MoonTest` holds the lit share, the side and the maria over all 1440 steps of a month, and that nothing jumps from one
  step to the next, at every step around new and full moon and at each 16th in between. `MoonFrameTest` holds the drawn
  pixels around new and full moon. A full moon with its five maria is in the worst frame of
  `SkyBudgetTest`, 413 painter calls of 420.
- A nearly full moon in fog or at dusk looks a little like an egg, as its dark part has sunk into the sky.
- The user has tested it on a device.

## Considered options

- **Home Assistant's moon sensor.** Rejected: the user has to add the integration, its entity ID depends on the language, and
  its eight names miss the lit part by up to 36 percentage points and now and then skip a full or a new moon.
- **The mean age of the moon, days since a new moon.** Rejected: up to 18.7 hours off, only to save six sines.
- **The hemisphere from `zone.home`.** Rejected: it would read the home's coordinates for a decoration. A switch asks once.
- **No moon, or earthshine alone, at new moon.** Rejected: truer, but the night's light would come from nowhere, and an
  empty sky may look like a fault.
- **Light by the phase.** Rejected: a half moon gives about 9 % of a full moon's light, so most nights would be nearly
  black, and the voice skin shares the light by the hour (ADR 0010).
- **A full moon that fades by the root, like a crescent.** Drawn and rejected: 59 % in fog and 40 % at dusk,
  grey-beige, its maria nearly gone.
- **Less fading by a smaller power, starlight^0.2 at full moon.** This drew the picture the user chose. Rejected for its
  start: the moon would jump to 16 % within the first twentieth of a degree of twilight.
