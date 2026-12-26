# The voice skin's light follows the time of day

The soft light has followed the sun in the screensaver from the start, while the voice skin kept one warm white from the
top right at any hour. So Casita came up as bright for a question at midnight as at noon, in a room that had long gone
dark, and a sunset outside the window left no trace on it.

The voice skin's light, full screen and docked, follows the same sun as the screensaver's sky
(`Surroundings.sun()`: the sun entity, else the weather, else the clock):

- **One rule for the voice skin and the screensaver.** `HourLight` gives the light's color, its strength and the
  scene's brightness by the sun's elevation. `SkyLight` lays the screensaver's weather, lightning and direction over
  it, `VoiceLight` what the voice skin has of its own.
- **The clear day.** From 15° up the light is `HouseLight.TOP_RIGHT`, a warm white from the top right with the cool
  fill of ADR 0008. Below,
  the strength keeps to that light's share of the screensaver's, 0.5 to 0.55, and the fill blends from its cool blue to
  the clear sky's top by the sun's dayness, from 6° down to −12°.
- **The twilight glows more than in the screensaver.** The voice skin shows no sky, so the house alone has to tell the
  hour. `VoiceLight` moves the light's color half of the rest of the way to the low sky's, growing from 15° to the
  horizon, full down to −6° and gone at −12°. The low sky's share of the light goes from 47 % to 73 % at the horizon,
  and from 23 % to 62 % at −6°, where `HourLight` is already mostly moonlight.
- **No sheen; a color with little red keeps its hue.** The golden sheen of ADR 0011 is the screensaver's, as no sky here
  explains a gold on one side. `VoiceLight` still spares a color with little red the light's hue as far as that sheen is
  strong, so a blue dims through the sunset and does not turn teal.
- **From the top right, without weather.** Nothing on the backdrop or the card shows where a low sun would stand, and
  a light from below would only make the face look odd; clouds nobody sees would look like a fault.
- **A sun that jumps glides,** by the same `SunGlide`, since Home Assistant's first state can arrive while Casita
  shows. `SkinFrame` carries the sun as shown, so pose, place and light belong to one moment. On the first frame and after
  more than a second without one (`CasitaAnimator.FRESH_START_AFTER_MS`, when the pose starts afresh too) it stands
  there at once.

## Consequences

- The default blue shows as `#19BBDF` by day, `#15A3D2` at sunset, `#1288B0` at −6° and `#1185BA` by night; a red `#F14F33`,
  `#F84023`, `#CC3526`, `#A5392C` and a yellow `#FDC32C`, `#FF9F1E`, `#D68321`, `#AB8F26`. `VoiceLightTest` holds that day, sunset, dusk and night each differ on a blue, a red and a
  yellow house, the blue from −6° to the night mainly on its shaded side, that each stays the color it is, and that no tenth of a degree shows as a step.
- The caps of ADR 0008 hold. The 72 % floor on the brightness takes over between about −6° (the default
  blue) and −8° (a red), so from there to the night only the hue and the shading still change. A tint cannot make a
  blue house orange, so a blue shows the sunset by dimming alone.
- The colors come from `SkyGradient`, so a repainted sky changes the voice skin's light below 15° with it. The
  painted sky of ADR 0012 is pale yellow at its very bottom, which would turn the default blue sea green at sunset, so
  the low sky's color is taken 92 % of the way down, between that gold and the band over it (`HourLight.lowSky`): an
  orange, ember or rose light.
- The plugin's sun entity matters to users who never start the screensaver; the manifest and `docs/settings.md` say
  so. The screensaver reads it too, so nothing more is asked of Home Assistant.
- `VoiceHouse` keeps the last light and makes a new one only when the sun has moved a twentieth of a degree, about every
  12 seconds, so drawing a frame makes no new light. The frame budget asks for that, and the sky it reads may grow.
- The picker's thumbnail and the README's voice turn show a clear day.

## Considered options

- **The screensaver's light, without the extra glow.** Rejected: night and sunset showed, but at −6° the light
  was nearly neutral, so dusk was only a darker day.
- **A stronger glow, 70 % of the rest of the way.** Rejected: red and yellow looked richer still, but the default blue
  turned a dull sea green.
- **The light toward the shown side from the low sun, as in the screensaver.** Rejected, see above.
- **Dimming the backdrop too.** Rejected: the backdrop follows Voice Satellite's theme and opacity, which are the
  user's choice.
- **The device's clock alone.** Rejected: in December and June it would be hours off from the window, and from the
  screensaver Casita just came out of.
