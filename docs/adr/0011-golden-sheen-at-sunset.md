# In the screensaver a low sun lays a soft golden sheen on the side facing it

A low sun's orange light makes a red or yellow Casita glow, but it turns the default blue teal: the light multiplies the
house's color (ADR 0008), and a blue has hardly any red for an orange light to light up, so the light can only take its
blue away. The user asked for "the soft golden sheen for blue at sunset". In the screensaver the sky shows the sun that
lays it; the voice skin shows none, so there the sheen would be gold from nowhere.

Studios let light shift a character's hue but defend its designed color with dedicated controls, such as glows and
shaping by color rather than by value, and smooth shading blends from warm on the lit side to cool away from it (see
`docs/research/shading-and-lighting.md`, §3.3 and §3.4). A tint cannot add the warmth a color lacks, so the sheen is
such a control: laid over the color on the lit side, while the rest of the house keeps its own:

- **Where.** In the same fill as the shading (`Shading`), along the light's direction in the body: at the body's
  farthest point toward the light up to 80 % of the sheen's color over the shaded color, fading to nothing at 50 % of
  the way across the blend along the curve (1 − x)³ (1 + 3x) of the way x through that reach (`LitBlend`):
  flat at the far point and flatter still at its end, with no bend there, so the gold rises out of the house's own
  color without a line and its last stretch is so faint that it shows strongly on about a fifth of the house. A
  fainter sheen keeps closer to the light, down to 45 % of that reach, so a faint one is a small one and never a veil.
  It leans, bends and squashes with the house and stays under the face. While the house turns as a solid thing the sheen
  stays where the sun is, on whichever side has turned there (ADR 0033).
- **Its color.** The low sky's color lifted halfway to a light honey, `#FFE08A`, then three tenths of the way to a warm
  white, `#FFF8F0`, while the sun is up (`HourLight.sheenColor`): a pale honey gold by evening, a pale peach by morning,
  so Casita's own blue stays the lead. Below the horizon, at dusk and at dawn, it is lifted ever less toward the white,
  along a smooth curve, and not at all by −6°, so the afterglow keeps a blue under it warm. Where the sheen is faint it
  turns to a pale rose, `#FFB4BA`, by the square of its strength, so over a blue it passes through lilac rather than
  green on its way to gold. Where the gold and the blue cancel, the sun's side of a blue passes through a pale, greyish
  light: by evening as the sheen grows, at about 5° to 6°, and as it fades, at about −7°; by morning, under a rising
  sun's softer sheen, from about 5° down to −6°.
- **When.** By the sun's elevation (`HourLight.sheen`): none from 15° up, growing along a smooth curve to nearly full
  by 3°, full down to −2° and fading out by −12°; a rising sun's at most 85 %. In the screensaver alone: the voice
  skin has no sheen at any hour.
- **For which colors.** As much as the color has little red against its brightest channel, times 1.25, from 15 % for a
  red, orange, yellow, grey or white to all of it for the default blue; a navy takes nine tenths or more, a green 70 to
  90 % and a blue violet such as `#7A4FD0` about half. It is measured on the color as the light shows it.
- **The tint under it.** Under the sheen a color with little red takes that much less of the light's hue: the default
  blue at sunset takes none, so it stays its own blue (`#15A3D2`, not `#189DB3`) and only the scene's brightness dims it.
  The sheen carries the light's warmth instead. The voice skin spares a cool color just as far, by the same hours and
  the same strength, with no sheen over it (`HouseLight.coolSpared`, which `VoiceLight` sets with `sparingCool`), so
  there the default blue shows the sunset by dimming alone (ADR 0010).
- **On the house alone.** What stands on it and floats around it takes a far slighter gold (ADR 0024), and the face none.
- **From where the sun stands.** The sheen faces the sun where it stands, so a setting sun puts it on the lower right, along
  the floor on a portrait screen. While it glows the key light keeps to the sun: the light turns from the sun to the
  moon by the dayness moved toward the sun as far as the sheen is strong, so it turns only as the sheen fades through
  dusk, mostly while the sun sinks from about −7° to −11°. Clouds take the sheen away by the sky light they leave, none
  at 35 % and below, so a few clouds leave about 70 % of it and dense clouds, fog, rain, snow and storms none. A lightning flash is white.

## Consequences

- In the voice skin at any hour, and in the screensaver from 15° up and by night, there is no sheen, and the house is
  lit as ADR 0008 and 0010 have it; below 15° the screensaver's house shows its own color under a gold side toward the
  sun. `SkyLightTest`, `ShadingTest` and `LightTintTest` hold the hours, the gold over a cool color, the direction, the
  weather, the fade without a step, the share each color takes and that a cool color keeps its own; `VoiceLightTest` and
  `VoiceHouseTest` hold that the voice skin has neither the sheen nor its gold on the accents, and that a blue stays blue
  there. The sheen shows strongly (more than 90 steps from the plain shading, its channels'
  differences added up) on at most 26 % of the house (on the default blue 21 %, a navy 25 %), and at least 60 % of it stays within 30 steps of its own color. Where the gold rises out of the blue,
  the outer half of the sheen, its color changes by at most 9.5 steps for each 1 % of the way, and the sunset sheen's
  color is pale: its weakest channel is at least 58 % of its strongest. At sunset the point nearest the sun on the default blue, a
  navy and a green stays a warm gold, not a khaki or a grey: a hue of at most 55° with its weakest channel at most
  85 % of its strongest; at −4° its weakest channel is at most 75 % of its strongest, and the default blue's at −6° at
  most 88 %.
- No fill of its own: while the sheen shows, the body's one blend runs through 14 colors, not 2. The stops keep their
  places, so a sheen that comes and goes, or a sun that moves every frame, changes only colors, and the painter's kept
  blend is found again as long as they round alike. `Painter` has a blend of several colors on an outline, which
  every painter implements.
- A red, orange or yellow house is at most a touch brighter toward the sun; the sleeping grey takes a faint warmth.
- Under dense clouds, without the sheen and its sparing, the tint is ADR 0008's in full, so a blue house under an overcast sunset
  leans teal; the light there is grey enough that it hardly shows.
- On a portrait screen the light turns from a sun far below to the moon top right through about 150°, up to 6° in a
  tenth of a degree of the sun, about half a minute.

## Considered options

Each was drawn on the default blue, then a navy, a green, a violet, a red, a yellow and the sleeping grey, at 1280 by
800 on the dark and the light backdrop and on the docked cards, at 10, 6, 3, 0, −3, −6 and −9 degrees.

- **The sheen in the voice skin too.** Rejected by the owner: around sunrise and sunset Casita turned gold at the top
  right, full screen and docked, where no sky explains it.
- **The voice skin without the sheen and without sparing a cool color.** Rejected: the default blue goes teal at sunset,
  `#1A989A`, a navy slate grey and a violet plum.
- **A weaker tint for every color in the voice skin instead**, the screensaver's light without the extra glow of ADR
  0010. Rejected: the blue still turns petrol, `#189DB3`, and a red and a yellow lose their glow.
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
  khaki at 6°, the last turns the roof orange; 90 % over 55 % along a smoothstep was built first. The user found its
  edge too hard and the gold too much ("soften the sheen's edge and turn it down a little"): it covered nearly half the
  house and, in the screensaver, turned from blue to gold over a narrow band.
- **Softening it: less of it over a longer fall-off.** Tried over the default blue, a navy, a green and a violet, at
  1280 by 800 and 800 by 1280: 65 % to 80 % of a cream or pink-cream gold go sage or khaki grey over the blue, as a mix
  of blue and gold does half way; a lilac or a pale warm white where the sheen is faint gives a lavender or aqua band;
  an eased straight ramp, colors passing at an even pace and compositing in linear light change little or make the
  gold larger. With the same gold, a reach of a third makes the edge harder, not softer: a softer edge takes a paler
  gold. Taken first: 85 % of a gold lifted a fifth of the way to a warm white, faded over 60 % of the way along
  (1 − x)³ (1 + 3x), whose faint end kept the strong gold to 28 % of the default blue.
- **The same pale gold at every hour.** Lifted three tenths of the way to the warm white below the horizon too, the
  gold turned a blue a grey beige at dusk, its weakest channel 93 % of its strongest at −6°.
- **A paler gold over less of the house.** The user asked to make the sun's light on Casita "a little lighter and
  less". Tried on the default blue, a navy, a green and a violet, with the edge held to 8.4 steps for each 1 %: a reach
  of 50 % or 55 % stays that soft only at 72 % to 75 % of the sheen's color, where the top right turns a sage cream
  (its hue near 60° rather than 40°), however pale the gold; at 80 % or more, any reach under 60 % rises more steeply,
  and a fade steeper at the far point and flatter at its end does the same. Taken next: 80 % of a gold lifted three
  tenths of the way to the warm white over the 60 % reach, which kept the strong gold to 27 % of the default blue and
  turned its top right toward khaki (46°, a green house 53°). The user then asked for less of it, a softer fade and a
  weaker start. A weaker sheen over a blue mixes toward the grey between them: at 75 % the top right turns olive
  (56°), at 70 % leaning rose a grey beige, and a sheen weaker as a whole turns grey beige to grey green at 85 % to
  90 % of its strength. Chosen by the user: the 80 % start over half the blend, with the edge allowed 9.5 steps for
  each 1 % on a navy, where no line shows at 1280 by 800 or three times that size.
- **The sheen's own direction in the screensaver, apart from the light's.** Rejected: one blend has one direction, and
  a sheen from the sun under a light from the moon would contradict the house's own shading.
- **Compositing in linear light.** Not taken: the colors were chosen by eye on encoded values, as in ADR 0008.
