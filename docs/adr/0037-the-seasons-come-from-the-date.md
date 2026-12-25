# The seasons come from the date

The screensaver's sky follows the sun, the moon and the weather, but a day in July looked like one in January. The user asked
whether the screensaver respects the time of year, chose this look from a preview of the four seasons, wanted no
holidays, and wanted the seasons to show at night as they do by day.

Each season shows in what the wind carries, in a single leaf on a calm, dry day or night, and in the tone of the open sky:

- **By the date alone.** `YearClock` reads the date and the time of day in the device's time zone, once an hour and at once
  when the clock was set. A `TimeOfYear`, how much of each `Season` there is, travels in every `ShowFrame`, as the moon's
  phase does (ADR 0013), so the same moment still draws the same picture (ADR 0001). The switch **Southern Hemisphere**
  takes it half a year on.
- **Four weeks to come.** The seasons start on 1 March, 18 May, 7 September and 17 November, two to five weeks
  before the astronomical ones, and are there in full 28 days later. The shares of the two that meet always add up
  to one and follow `Easing.smooth`, over midnight and New Year too. A leap year's 366 days are laid over 365.
- **`SeasonLeaf` is the one list of what flies.** It holds an outline, two colors and a size for each kind, picks a kind by
  the time of year and a number, and draws it. `Leaves` and `LoneLeaf` use it, and so can anything on which one of the
  wind's leaves comes to rest.
- **At night the leaves keep their colors.** One light falls on all of it, on what the wind carries as on the lone leaf:
  white by day, `#B2AFB4` at night, a blend of both through twilight. It leaves them 69 % of their brightness,
  about what the moonlight leaves Casita (72 % at least, ADR 0008), and is nearly without color, so petals stay pink,
  leaves green and maples red.
- **The lone leaf flies by day and at night alike**, every 40 seconds in `sunny`, `clear-night`, `partlycloudy`, `cloudy` and
  without a weather, always in full, and during the night rest too. So one in the air flies on as Home Assistant turns
  `sunny` into `clear-night`. In winter and without a date there is none.
- **The tone belongs to the open sky.** `SeasonTone` holds five colors by day, with a low sun and at night for each season,
  and `SkyGradient` leans toward them before the clouds are mixed over it: by 85, 60 and 80 %. The clouds, the far bank
  and the light on Casita are worked out from that sky, so they follow without a line about seasons. In a passing the two tones are mixed first and leaned toward once.
  From 30° to 50° the day's tone moves in the upper half of the sky as far as `SkyPalette`'s day does to its noon, by 37 of
  255 in the red at the top, so a high noon has its deeper blue in every season. Below, it moves less and less, as a golden
  horizon would turn olive.
- **The haze is autumn's own.** `AutumnHaze` is one fill over the lowest 30 % of the screen after the cloud bank, in the
  sky's color at 95 % of the way down, 50 % dense at the bottom edge.
- **No season without a date.** `TimeOfYear.NONE` gives the sky every tone leans from. The voice skin draws in it, and so do
  all pictures of the preview but the sheet of the seasons and an act for which `--date` names a day, so they are the same
  whenever they are drawn.

## Consequences

- `TimeOfYearTest` and `YearClockTest` hold the dates, the south, leap years, a clock that starts in 1970, and that no share
  moves by more than 0.25 percentage points an hour over the year, 0.45 where summer time starts. `SeasonToneTest` holds every
  channel of the sky to 2 of 255 an hour, the deep night in every weather to blue and to the limits of ADR 0012, 0.12 mean
  luminance and 0.23 at the horizon, and every low sun to colors that are never muddy.
- `WindTest.eachSeasonKeepsItsColorsAtNight` holds each leaf's saturation at night to 0.05 of the day's and, but for what is
  nearly white, its hue to 6°, and `WindTest.leavesStandOutFromTheNightSky` its distance from the sky behind it. `LoneLeafTest` holds the lone leaf's way
  through twilight, from `sunny` into `clear-night` and in the night rest, and the 0.12 with it in the sky.
- Autumn costs the most: four more leaves in the wind and the haze. The worst frame of all makes 413 of the 420 painter
  calls of ADR 0012. Winter costs less than no season.
- Reading the date makes a few small objects an hour. The other frames make none for it.
- A leaf in the air may change its kind as the hour turns during a passing, about once in 35 to 75 hours of wind.
- A device whose clock starts in 1970 shows winter in the north until the clock is set.
- At the equator the seasons are those of the chosen hemisphere.
- The pictures in the README show the sky without a season, which no device draws.
- The user has not tested it on a device.

## Considered options

- **The season from Home Assistant's `sensor.season`.** Not taken: the user has to add that integration, it knows no passing,
  and the device's date gives the same.
- **The hemisphere from the home's coordinates.** Not taken, as for the moon (ADR 0013).
- **Seasons that fade toward the equator.** Not taken: that needs the latitude, and the user did not want it.
- **Nothing at night but the sky's own colors.** Rejected: only a slight shift of color low in the sky told a night in October from
  one in April.
- **A blue light on the leaves at night, at half the day's strength (`#6F7FAE`).** Moonlight is blue, but it turned petals
  violet, dandelion seeds blue and red leaves nearly black, so no season could be told.
- **A light at 88 % (`#E2DFE2`).** Not taken: it lights the leaves better than the house they pass.
- **Frost in winter and fireflies in summer.** Not taken: the user wants the seasons to show at night by what there is by day,
  and nothing new. Frost would need the temperature too.
- **Holidays.** Not taken: they differ by country and belief.
- **Leaves on the ground, bare trees.** Not taken: Casita floats, there is no ground.
- **A tone on the overcast sky as well.** Not taken: the palettes of the overcast and the storm are balanced against olive
  and grey for themselves (ADR 0012).
