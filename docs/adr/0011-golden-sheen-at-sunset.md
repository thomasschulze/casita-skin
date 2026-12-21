# A low sun lays a soft golden sheen on the side facing it

With the soft light following the hour (ADR 0010), a red or yellow Casita glowed at sunset, but the default blue turned
teal: the light multiplies the house's color (ADR 0008), and a blue has hardly any red for an orange light to light up,
so the light could only take its blue away. The user asked for "the soft golden sheen for blue at sunset", first in the
voice skin and then in the screensaver too.

Studios let light shift a character's hue but defend its designed color with dedicated controls, such as glows and
shaping by color rather than by value, and smooth shading blends from warm on the lit side to cool away from it (see
`docs/research/shading-and-lighting.md`, §3.3 and §3.4). A tint cannot add the warmth a color lacks, so the sheen is
such a control: laid over the color on the lit side, while the rest of the house keeps its own:

- **Where.** In the same fill as the shading (`Shading`), along the light's direction in the body: at the body's
  farthest point toward the light up to 85 % of the sheen's color over the shaded color, fading to nothing at 60 % of
  the way across the blend along the curve (1 − x)³ (1 + 3x) of the way x through that reach (`Shading.sheenFade`):
  flat at the far point and flatter still at its end, with no bend there, so the gold rises out of the house's own
  color without a line and its last stretch is so faint that it shows strongly on about a quarter of the house. A
  fainter sheen keeps closer to the light, down to 45 % of that reach, so a faint one is a small one and never a veil.
  It leans, bends and squashes with the house and stays under the face.
- **Its color.** The low sky's color lifted halfway to a light honey, `#FFE08A`, then a fifth of the way to a warm white,
  `#FFF8F0` (`HourLight.sheenColor`): a pale honey gold by evening, a pale peach by morning, so Casita's own blue stays
  the lead. Where the sheen is faint it turns to a pale rose, `#FFB4BA`, by the square of its
  strength, so over a blue it passes through lilac on its way to gold.
- **When.** By the sun's elevation (`HourLight.sheen`): none from 15° up, growing along a smooth curve to nearly full
  by 3°, full down to −2° and fading out by −12°; a rising sun's at most 85 %. One rule for the voice skin's light
  and the screensaver's.
- **For which colors.** As much as the color has little red against its brightest channel, times 1.25, from 15 % for a
  red, orange, yellow, grey or white to all of it for the default blue; a navy takes nine tenths or more, a green 70 to
  90 % and a blue violet such as `#7A4FD0` about half. It is measured on the color as the light shows it.
- **The tint under it.** Under the sheen a color with little red takes that much less of the light's hue: the default
  blue at sunset takes none, so it stays its own blue (`#15A3D2`, not `#1A989A`) and only the scene's brightness dims it.
  The sheen carries the light's warmth instead.
- **In the screensaver.** The sheen faces the sun where it stands, so a setting sun puts it on the lower right, along
  the floor on a portrait screen. While it glows the key light keeps to the sun: the light turns from the sun to the
  moon by the dayness moved toward the sun as far as the sheen is strong, so it turns only as the sheen fades through
  dusk, mostly while the sun sinks from about −7° to −11°. Clouds take the sheen away by the sky light they leave, none
  at 35 % and below, so a few clouds leave about 70 % of it and dense clouds, fog, rain, snow and storms none. A lightning flash is white.

## Consequences

- From 15° up and by night the voice skin and the screensaver are pixel-identical to before; below 15° the house
  shows its own color under a gold top right in both. `VoiceLightTest`, `SkyLightTest`, `ShadingTest` and
  `LightTintTest` hold the hours, the direction, the weather, the fade without a step, the share each color takes and
  that a cool color keeps its own: the sheen shows strongly (more than 90 steps from the plain shading, its channels'
  differences added up) on at most 33 % of the house (on the default blue 28 %, a navy 32 %; 35 % to 39 % before it
  was softened), and at least 45 % of it stays within 30 steps of its own color. Where the gold rises out of the blue,
  the outer half of the sheen, its color changes by at most 8.4 steps for each 1 % of the way (8.5 before), and the
  sunset sheen's color is paler: its strongest channel stands at most 47 % above its weakest (56 % before).
- No fill more: the body's blend runs through 14 colors instead of 2 while the sheen shows. The stops keep their
  places, so a sheen that comes and goes, or a sun that moves every frame, changes only colors, and the painter's kept
  blend is found again as long as they round alike. `Painter` gains a blend of several colors on an outline, which
  every painter implements.
- A red, orange or yellow house is at most a touch brighter at its top right; the sleeping grey takes a faint warmth.
- Without the sheen, under dense clouds, the tint is as before, so a blue house under an overcast sunset leans teal as
  it did; the light there is grey enough that it hardly shows.
- On a portrait screen the light turns from a sun far below to the moon top right through about 150°, up to 6° in a
  tenth of a degree of the sun, about half a minute.

## Considered options

Each was drawn on the default blue, then a navy, a green, a violet, a red, a yellow and the sleeping grey, at 1280 by
800 on the dark and the light backdrop and on the docked cards, at 10, 6, 3, 0, −3, −6 and −9 degrees.

- **A straight mix toward the low sky's orange or a honey.** Rejected: half way it goes grey, over the teal a sage
  green.
- **A cream gold, `#FFE9B8`.** Rejected: luminous but mint green over the teal.
- **Laid as light, added or screened.** Rejected: over a blue an added orange goes mint, as the blue's green channel
  is already high.
- **A second fill over the body.** Rejected: it doubles the antialiased edge, which shows a thin blue line around the
  gold roof on the light backdrop, and costs a fill.
- **A gold that fades toward a saturated rose, `#FF7A86`.** Good at full strength, a grey mauve while the sheen comes
  and goes.
- **Without holding the tint back.** Rejected: the gold lies over the teal and stays greenish.
- **Strengths and reaches 75 % over 50 %, 90 % over 55 %, 90 % over 62 %, 100 % over 62 %.** The first is muddy
  khaki at 6°, the last turns the roof orange; 90 % over 55 % chosen first, along a smoothstep. The user then found its
  edge too hard and the gold too much ("soften the sheen's edge and turn it down a little"): it covered nearly half the
  house and, in the screensaver, turned from blue to gold over a narrow band.
- **Softening it: less of it over a longer fall-off.** Tried over the default blue, a navy, a green and a violet, at
  1280 by 800 and 800 by 1280: 65 % to 80 % of a cream or pink-cream gold go sage or khaki grey over the blue, as a mix
  of blue and gold does half way; a lilac or a pale warm white where the sheen is faint gives a lavender or aqua band;
  an eased straight ramp, colors passing at an even pace and compositing in linear light change little or make the
  gold larger. With the same gold, a reach of a third makes the edge harder, not softer: a softer edge takes a paler
  gold. Chosen: 85 % of a gold lifted a fifth of the way to a warm white, faded over 60 % of the way along
  (1 − x)³ (1 + 3x), whose faint end keeps the strong gold to about a quarter of the house.
- **The sheen's own direction in the screensaver, apart from the light's.** Rejected: one blend has one direction, and
  a sheen from the sun under a light from the moon would contradict the house's own shading.
- **Compositing in linear light.** Not taken: the colors were chosen by eye on encoded values, as in ADR 0008.
