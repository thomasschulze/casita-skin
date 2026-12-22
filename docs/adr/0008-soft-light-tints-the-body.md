# The soft light tints the body, within caps that keep the chosen color

A soft light that only shades the body toward white and toward the dark, while its color, warm at sunset, cool under
the moon, shows nowhere on it, leaves Casita looking painted onto the sky rather than standing in its light. Production renderers multiply a surface's color by the light's, with the light's color divided by its luminance
so that color sets the hue and intensity the brightness, and the side away from the key light takes the color of the
light that fills it, in daylight the blue of the sky (see `docs/research/shading-and-lighting.md`, §1).

`LightTint` does that, from the `HouseLight` that shades the body:

- **Lit color.** Each channel of the body's color is multiplied by 80 % of the light's color divided by its luminance,
  and 20 % white (less under a low sun's golden sheen for a color with little red, ADR 0011), but by no less
  than 0.6, and then by the scene's brightness (`HouseLight.exposure`). If that leaves
  the house below 72 % of its own color's luminance, it is scaled back up to that.
- **Shadow side.** The far end of `Shading`'s gradient is the lit color moved 35 % toward itself multiplied by the fill
  light's color, normalized to its brightest channel (`HouseLight.fill`), and then mixed toward the shading's dark,
  `#14161B`, as far as the lit side goes toward white. The fill alone would leave a color in its own hue, a blue in a blue
  sky, as bright on its shadow side as it is lit; the dark keeps every color shaded.
- **Exposure and fill.** The exposure is 1 by day and 0.6 by night, blended through twilight (`HourLight.exposure`),
  in the voice skin and the screensaver alike (ADR 0010). On a clear day the voice skin's fill is a cool blue,
  `#9DB4E0`, which blends to the clear sky's top as the sun goes down. In the screensaver `SkyLight` multiplies the
  exposure by 1 − 0.18 × the weather's overcast and sets it to 1 at a flash; the fill is the top of the sky, white at a
  flash.
- **What takes it.** The body and the accents drawn in its color: the sound waves, the thought bubbles, the "z" and the
  music notes. The props stand in the same light (ADR 0024). The face stays off-white, so it reads the same in any
  light, and the accents with colors of their own, the hearts, glints, tear and sweat, keep them. With soft light off
  nothing is tinted.

## Consequences

- The light's color moves the hue but not the brightness: a grey keeps its brightness under any light, and the voice
  skin's warm white keeps the default blue's within 3 % (`#18BCF2` shows as `#19BBDF`). Only the exposure darkens, so
  night and clouds are the only things that dim the house. `LightTintTest` holds this.
- The two caps decide how far a light can go. A saturated orange sunset cannot turn a house orange, and a clear night
  darkens it only while that keeps 72 % of its luminance, so a red house stays red under the moon. `LightTintTest`
  holds the floor on a red, the cap on a white house under a sunset, and that the sleeping grey turns cool. Under a strongly colored, dim light a bright
  channel can clip at full before the rescale reaches the 72 %; the sky's colors stay far from that.
- `HouseLight` carries the scene's exposure and the fill's color, so every light says how bright its scene is and
  what fills its shade; `HouseLight.toward` takes both. `TOP_RIGHT`, the voice skin's clear day, names its own.
- With the body tinted and shaded, the light needs no rim (ADR 0009).

## Considered options

Five tints were drawn on a blue and a red house through a day and its weathers before building (designs A to E):

- **A, no tint.** Rejected: the light's color shows nowhere on the body.
- **B, the light's color multiplies Casita's.** Rejected alone: the hue changes, but the night is as bright as the day.
- **C, B with the scene's brightness: 60 % by night, 82 % under clouds.** Rejected alone: the shadow side keeps the
  lit side's hue, so the house looks lit from everywhere.
- **D, B with a strong cool fill on the shadow side.** Rejected: the fill turns the shade blue-grey, the red house
  most of all.
- **E, C and D together, the fill gentler (35 %).** Chosen, with the floors on each channel and on the luminance so no
  light makes the color unrecognizable.

The first build of E normalized the light by its brightest channel. Every channel of the tint was then at most 1, so
the tint also darkened: the voice skin's blue by 10 %, the blue at sunset by 45 %. Normalizing by luminance, as the
research found renderers do, removed that and left the look of E otherwise as drawn.

Two further steps from the research were not taken:

- **Arithmetic in linear light.** The caps and exposures were chosen by eye on the encoded colors; in linear light the
  night's 0.6 would be a gentler dimming and every value would have to be chosen again. With a luminance-normalized
  tint the multiply differs by at most 4/255 between the two.
- **A cap on the hue's turn** (at most 10°, weighted by saturation). The channel floor already keeps a color
  from losing a channel, but not a mixed color's hue from turning. Worth adding if a device shows a color that reads
  wrong.
