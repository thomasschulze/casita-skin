# The soft light tints the body, within caps that keep the chosen color

Until now the soft light only laid a rim and shaded the body toward white and toward the legs' dark. Its color, warm at
sunset, cool under the moon, showed on the rim alone, so Casita looked painted onto the sky rather than standing in its
light. Production renderers multiply a surface's color by the light's, with the light's color divided by its luminance
so that color sets the hue and intensity the brightness, and the side away from the key light takes the color of the
light that fills it, in daylight the blue of the sky (see `docs/research/shading-and-lighting.md`, §1).

`LightTint` now does that, by the same `HouseLight` that lays the rim:

- **Lit color.** Each channel of the body's color is multiplied by 80 % of the light's color divided by its luminance,
  and 20 % white, but by no less than 0.6, and then by the scene's brightness (`HouseLight.exposure`). If that leaves
  the house below 72 % of its own color's luminance, it is scaled back up to that.
- **Shadow side.** The far end of `Shading`'s gradient is the lit color moved 35 % toward itself multiplied by the fill
  light's color, normalized to its brightest channel (`HouseLight.fill`), and then mixed toward the legs' dark as far
  as the lit side goes toward white, as before. The fill alone would leave a color in its own hue, a blue in a blue
  sky, as bright on its shadow side as it is lit; the dark keeps every color shaded.
- **Exposure and fill.** In the voice skin the exposure is 1 and the fill a cool blue, `#9DB4E0`. In the screensaver
  `SkyLight` sets the exposure to 1 by day, 0.6 by night, blended through twilight, times 1 − 0.18 × the weather's
  overcast, and back to 1 at a flash; the fill is the top of the sky, white at a flash.
- **What takes it.** The body, the legs (shaded from the tinted color) and the accents drawn in the body's color: the
  sound waves, thought bubbles and "z" (the music notes too until they turned black, as blue ones hardly showed on the day
  sky). The face stays off-white, so it reads the same in any light, and
  the socks, shoes and accents with colors of their own keep them. With soft light off nothing is tinted.

## Consequences

- The light's color moves the hue but not the brightness: a grey keeps its brightness under any light, and the voice
  skin's warm white keeps the default blue's within 3 % (`#18BCF2` shows as `#19BBDF`). Only the exposure darkens, so
  night and clouds are the only things that dim the house. `LightTintTest` holds this.
- The two caps decide how far a light can go. A saturated orange sunset leans a blue house teal but cannot turn it
  orange, and a clear night darkens it only while that keeps 72 % of its luminance, so a red house stays red under the
  moon. `LightTintTest` holds both, for a red and the sleeping grey. Under a strongly colored, dim light a bright
  channel can clip at full before the rescale reaches the 72 %; the sky's colors stay far from that.
- `HouseLight` carries two more values, so every light says how bright its scene is and what fills its shade. The
  voice skin's `TOP_RIGHT` names its own; the four-argument `HouseLight.toward` is neutral, exposure 1 and a white fill
  that leaves the far side the lit color.
- The rim is laid over the tinted color, so its blend toward the light's color starts from what the house shows.
- ADR 0010 later let the voice skin's light follow the time of day; its values above are now those of a clear day.
- ADR 0009 later removed the rim altogether: with the body tinted and shaded, the rim only doubled the light.
- ADR 0011 later lowered the tint's share under a low sun's golden sheen for colors with little red, so a blue house
  no longer turns teal at sunset.
- ADR 0024 later gave the props the light as well: the skateboard, the legs, now in black trousers, the socks and shoes and the bulb's glass
  and cap take its tint and are shaded from its side; the shoes' grey soles and rims, the music notes and the "z", now
  white comic letters inked in black, keep their colors. ADR 0025 then inked the thought bubbles and the steam the same
  way, so they no longer take the tint.

## Considered options

Five tints were drawn on a blue and a red house through a day and its weathers before building (designs A to E):

- **A, no tint (as before).** Rejected: the light's color stops at the rim.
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
