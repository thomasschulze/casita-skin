# The screensaver's sky is painted by the house's own rules

The screensaver's sky had a two-color gradient, a flat sun disc, even rows of puffs and weather drawn as streaks. Next
to a softly shaded, warmly lit house it looked like a second hand had drawn it. The user asked to "improve all
backgrounds, weather animations, sun, moon or redraw them completely" by the published principles of light, color and
motion that the big animation studios teach (`docs/research/shading-and-lighting.md`, `docs/animation.md`). The house
itself was to stay as it is.

The sky is painted by the house's own rules, in `render/`, through the `Painter` alone:

- **Color script.** `SkyGradient` blends five stops (at 0, 34, 62, 84 and 100 % of the height) whose hue turns with the
  sun's elevation, from `SkyPalette`'s colors at −18, −12, −6, 0, 6, 9, 12, 30 and 50 degrees. The overcast and storm
  palettes are mixed in by how much light the weather leaves (`WeatherLook.skyLight`: 80 % with a few clouds, 35 %
  overcast, a fifth when pouring or in a storm). The deep night stays dim in every weather:
  the sky's own colors have at most 0.12 mean luminance, and at most 0.23 at the horizon, the bottom edge. The season
  gives the open sky its tone (ADR 0037). A storm's low sky is rose-grey rather than olive.
- **Weather shows at night as by day.** What falls, the wind's ribbons, the clouds, the fog and the water it leaves stand out from
  the night sky at least as much as from the day's. The clouds have a mean luminance of about 0.13 to 0.26 at night, and the sheets
  of heavy rain, which cover much of the screen, are dimmer than its drops. Fine hail and sleet far off show at half their
  day strength (`IceLight`): pale ice on a dark sky stands out more, so that is still more than by day, but at most 40 % of
  what the larger stones and flakes show, so that in a still it does not read as stars. What the wind carries has a rule
  of its own (ADR 0037): autumn's and winter's leaves stand out less than by day.
- **One key light.** `CloudLight` lights every cloud, the far bank, the overcast deck and the hail from where the sun or
  the moon stands; the hail as seen from the middle of the screen, so all stones share one light. Faces toward it are
  warm, faces away take the sky's color, and nothing is grey.
- **Depth by air.** Clouds stand at three depths. The far ones take 46 % of the sky's color, the middle ones 20 % and
  the near ones none. They come round in 620, 400 and 260 s and up to 6 % more for each further cloud, the stars in
  1500, 1000 and 700 s.
- **Glow, not outline.** The sun and the moon bloom from a small core into a wide halo with no rim. Behind dense clouds
  the sun is only a soft warm glow, never a disc or crescent.
- **The moon is cream**, `#F6EBC6` at its limb, as the user asked; its phase, its shading and how its lit side fades
  are ADR 0013's. Its moonlight on the house and clouds stays cool. As weather dims it, its dark part sinks first:
  earthshine fades by the square of the starlight, faster than the lit side, so a faint moon stays cream and never
  turns into a beige disc.
- **No ground.** The house floats. A far bank of clouds 10 % of the height, about 13 % in a storm, lies along
  the horizon behind it. It is sky, not a hill.
- **Overcast is a ceiling.** It is a deck 17 to 20 % of the screen's shorter side deep, with three rows of billows, plus
  fewer, larger, lower clouds before it. On a portrait screen the deck's depth is measured on the shorter side plus 80 %
  of the extra height, and the clouds hang lower. On a screen more than a quarter taller than wide, two more clouds fill
  the band between it and the roof, so no bare sky opens above the house.
- **A frame budget for slow wall tablets.** A frame's sky and weather, with what it leaves on the glass and
  in the scene (ADR 0035), make at most 420 painter calls. The clouds, the
  bank and the fog take at most 150 of them and cover the screen at most twice. There is no blur, no offscreen layer and
  no blend mode beyond source-over, all of which are slow or missing on Android 7.

## Consequences

- Each rule has a test (`docs/animation.md`, *The sky behind it*). `SkyBudgetTest` holds the 420 calls
  over many moments on twelve screens, and just after each rain, snow, hail, fog and wind gave way to another weather, as the worst frame, one of pouring rain at dusk with a shooting star, depends
  on how many drops, clouds and stars happen to show, and the clouds' share and the cover at five moments on four. The worst frame, with a full moon and its maria, makes 413 calls, and the one that covers most, in fog, covers 4.3 screens; the test allows 5. Two things
  keep it there: patches of fine rain, snow and hail that lie wholly off the screen are not drawn, and a cloud saves the
  canvas once for all its billows.
- `WeatherTintTest` holds the weather's contrast at night to at least the day's, clouds, fog and the rain low down as they are
  painted, and every color of the weather's tint (`WeatherTint`) through twilight to 2 of 255 a step. The light `CloudLight`
  works out from the tint has no such bound: a cloud's lit side turns by up to 6 of 255 in the step at −12°
  (issue #173). `HailTest` holds the fine ice between the two bounds. No test bounds how bright the clouds and the fog
  are at night.
- `OvercastTest.noEmptyBandAboveTheRoof` measures cloud cover in the band between the ceiling and the roof on 800x1280,
  1080x1920 and 600x1024 over 20 minutes. It must average at least 30 %, which is what a landscape cloudy sky has there,
  and reach at least 20 % in every row. The result is 35 to 56 %. A landscape screen draws no extra
  clouds there.
- `CloudBankTest.neverOlive` holds every weather's low sky and far clouds at sunset and dusk away from olive hues
  (between 45° and 170°) unless they are near grey or pale.
- The sky's colors follow the sun in steps of a twentieth of a degree, as the voice skin's light does (ADR 0010).
  `SteppedSky` keeps the `WeatherLook`, the `SkyGradient` and the `CloudLight` while the step, the sun's course and
  noon, the weather, the time of year, the layout and the flash's step stay, so they are made about every 12 seconds rather than every
  frame. The sun's disc and its glow on the horizon follow the exact sun, since a disc moving in steps would jump
  about 2 px near the horizon.
- On a portrait screen the deck's path is stretched up to about twice as tall. The hardware renderer of Android 7
  rasterizes paths into textures, so its edge may soften there. It has been tested on a device.
- The preview draws a sheet of every weather in landscape at sunset and dusk, and in portrait by day, at sunset and at
  night (`screensaver-weather-hours.png`).

## Considered options

- **More drops in the air:** 54 and 14 near ones when pouring, 46 and 12 in a storm. They took the calls that the drops on the
  glass and in the scene need; 36 and 6, and 32 and 4, look as wet with those.
- **Far hail and sleet at a quarter of their strength at night**, so that they never read as stars. Rejected: they stood
  out less than by day. Staying far behind the larger ice keeps them from reading as stars as well.
- **Brighter clouds, fog and sheets of rain at night.** Rejected: they added 10 % of light to a whole frame of `pouring`, though the
  clouds already stood out as much as by day.
- **Bitmaps or painted textures.** Rejected: the plugin draws everything in code, and bitmaps would neither scale with
  the screen nor follow the light.
- **Blur, offscreen layers or additive blending for glows and fog.** Rejected: slow or missing on API 24. Glows are
  radial blends that fall off smoothly instead.
- **A hill or ground under the house.** Drawn once and removed on purpose: the house floats. The far cloud bank gives
  the horizon its weight.
- **A silver moon with a cool halo.** Drawn in the first pass. The user preferred a cream moon.
- **A veil of fog before the house's feet.** It left a pale strip with a hard edge across the body, so it was taken out.
  The banks behind the house carry the fog.
- **For the portrait band: hanging the clouds from the deeper deck.** That reopened the gap below it. Lowering only the
  regular clouds left the band's top and bottom rows bare on 1080x1920. Two more clouds laid by the screen's height,
  under a deck that hangs only partly deeper, filled every row and stayed within the budget. A heavy storm cloud there
  instead of a puff cost 151 calls.
- **A storm's olive low sky (`#76949A` into `#C2BC9C`).** Read as sickly next to the rose of a setting sun. It is now
  `#7889A8` into `#C9B2A8`.
- **A deep night's horizon of at most 0.22, with a storm's and three seasons' lowest color slightly darker.** Tried and not
  taken: nobody could see the difference, at most 4 of 255, and the mean of 0.12 already keeps the night dim enough to sleep by.
