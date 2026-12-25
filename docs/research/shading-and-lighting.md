# How Disney and Pixar shade and light characters, and how the light's color should tint Casita

Research notes, December 2026. The question: how do Walt Disney Animation Studios (and its hand-drawn tradition) and
Pixar shade and light their characters, and in particular, how does the light's color tint a character's own color
(its albedo, or base color)? In 3.5.1 Casita's soft light used its color only for a rim and never tinted Casita's own
color, and the owner wanted it to. The last section, [Implications for Casita](#implications-for-casita), ranks concrete
changes to `render/` with formulas, default strengths and numeric tests.

This note builds on [animation-principles.md](animation-principles.md) [E] and [bending-body.md](bending-body.md)
[B]. Neither covers color or light.

**Status.** The tint is built: ADR 0008 holds the decision, and [As built](#the-draft-in-the-working-tree) says what was
taken of this note. The face keeps its full white rather than item 4's half tint, and the rim that item 6 leaves alone
is gone (ADR 0009). The proposals start from version 3.5.1 and name its classes and constants, of which `SoftLight`,
`RimLight`, `HouseLight.rimColor`, `LEG_SHADOW` and `DAY_SKY` are gone since. While the note was written, the working
tree held an uncommitted draft of the tint (`LightTint`, `HouseLight.exposure()` and `fill()`, new `Colors` helpers).
[The draft in the working tree](#the-draft-in-the-working-tree) compares it with what the sources say. No file but this
note was changed.

## How this was researched, and how far to trust it

- **Network.** This session reached github.com (through `git clone`) and raw.githubusercontent.com. It used them to
  read three studio repositories and two W3C specification sources in full. Every other host this note needed was
  refused or not allowed, and none was worked around:
  - **media.disneyanimation.com** (Burley's course notes [1] and the Paperman talk [21]) did not resolve: the
    session's network does not allow it. www.disneyanimation.com, blog.selfshadow.com (the SIGGRAPH shading course
    pages) and www.w3.org were refused by the proxy (HTTP 403, host not allowed).
  - **rmanwiki.pixar.com and renderman.pixar.com** (RenderMan documentation and Pixar's RenderMan stories [6]–[10])
    were refused. Earlier notes found that graphics.pixar.com redirects to research.pixar.com, which is not allowed,
    so Pixar's library papers [16][19][20] were read only as search excerpts.
  - **developer.nvidia.com** (GPU Gems [12][38]), **history.siggraph.org** (Calahan's 1996 course notes [14]),
    **gfx.cs.princeton.edu** (Petrović et al. [22]), and **www.cs.northwestern.edu, www.cs.utah.edu and
    graphics.stanford.edu** (Gooch et al. [34], the night-rendering papers [29][30]) were refused (HTTP 403).
  - **www.khanacademy.org** (Pixar in a Box [15]) answered "A required part of this site couldn't load", a page that
    needs JavaScript. It was not worked around.
  - **studios.disneyresearch.com** was reachable, but its search found no paper on character lighting color. The
    closest was the art-directable hair shading used on *Tangled*, which is not about light color.
- **Read in full** (*primary*): the Walt Disney Animation Studios BRDF Explorer, including the reference
  implementation of the Disney principled BRDF [2]. From Pixar's OpenUSD: the UsdLux light schema, the blackbody
  color-temperature code, and the UsdPreviewSurface shader and spec [3][4][5]. Also the W3C sources of CSS Color 4
  and Compositing and Blending [36][37].
- **Read only as search excerpts** (*primary (excerpts)*): Burley's notes, the RenderMan documentation and stories,
  Pixar's SIGGRAPH talks, the Paperman talk, the cel-shadow paper, Gooch et al., the night-rendering papers and GPU
  Gems. A quote is given only where an excerpt reproduced the wording.
- **Read as a bibliographic record only** (*primary (record)*): Calahan's course notes [14], Barzel [13], the Joy talk
  [17] and the night-sky model [31].
- **Secondary** sources are marked as such where they are used. They fill the hand-drawn era, where Disney's own
  documents were not reachable.
- **No studio states a numeric limit** on how far lighting may shift a character's hue. The caps in the implications
  are design values derived here from the sources' practices, and they are labeled as such.
- **Numbers marked "computed here"** come from scratch Python scripts. They replicate `Colors.mix`, `SkyLight.at` and
  `SkyGradient` for the sky states, decode and encode sRGB with the CSS Color 4 transfer function [36], and
  evaluate OpenUSD's blackbody spline [4]. Hue is HSV hue. "ΔY" is the change in relative luminance computed in
  linear light with the Rec. 709 weights (0.2126, 0.7152, 0.0722), which are the ones OpenUSD uses [4].

## Summary

1. **In production renderers, light color multiplies surface color.** Each light's color is "just multiplied with the
   emission" [3]. The color temperature "multiplies against the color attribute" [3]. The diffuse response is
   `diffuseColor × NdotL × lightIrradiance` for each light, plus `diffuseColor × skyIrradiance` from the dome [5].
   Disney's principled BRDF multiplies the base color, linearized, into the diffuse lobe [2]. Lights add to each other
   and filter the albedo by multiplication. None of these sources mixes the light toward the surface color or adds it
   on top.
2. **Studios normalize a light's color so it carries hue but not brightness.** OpenUSD divides every blackbody color
   by its Rec. 709 luminance "to the same luminance as (1,1,1)" [4]. Burley's BRDF divides the base color by its
   luminance "to isolate hue+sat" for its tints [2]. Brightness has its own controls (intensity, exposure in stops)
   [3]. For Casita this means the tint can change hue without darkening the house.
3. **Warm key, cool sky: the shadow side takes the sky's color.** Light the lit side gets from the sun is added to the
   light it gets from the sky, while the shadow side gets the sky alone [5]. So a warm sun with a blue sky warms the
   lit side and cools the shadow side. Pixar's uberlight lets the artist set the shadow color, because "slight
   variations of the shadow hue" separate a believable shadow from a fake one [12]. RenderMan's toon filter can step
   "from light color to albedo" and to a chosen "Darks Color" instead of black [7].
4. **Time of day and weather are set by a color script, then by the light's color.** Pixar has made a pastel color
   script for every film since *Toy Story* [27]. The convention for night is a blue shift, even though moonlight is
   reflected sunlight: "low overall contrast, low overall brightnesses, desaturation, and … a 'blue shift'" [29], "a
   well-known practice in film and painting" [30]. Physically, moonlight is about 4000 K (secondary [32]).
5. **Studios protect a character's identity color deliberately, with no stated number.** Pixar's *Soul* team warned
   that lighting changes the skin color a character was designed with (secondary [11]). *Inside Out*'s Joy got a
   separate lighting rig whose edge and outer glows controlled how she looked under the film's lighting setups [16].
   2D pipelines clone a character's palette per lighting and tweak it by hand rather than let a filter recolor it
   [26].
6. **Hand-drawn characters are shaded with painted shadow colors, not by darkening alone.** Disney's tone mattes
   cover self-shadowing [22], and color model artists chose the colors [24]. Paperman left "the final look … directly
   in the hands of the artists", not to an automated toon shader [21]. Toon shading steps the light at a threshold
   and uses an art-directed shadow color (secondary [35]). Casita's smooth 8 % gradient is closer to the painted
   tradition than bands would be.
7. **Rims separate the character from the background.** "Characters need to pop from the background" [8]. The rim
   light "avoids our character getting lost in the frame", and a kicker also shapes part of the front [9]. Casita's
   rim did this in 3.5.1, in the light's color.
8. **Multiply in linear light, or know the error.** Gamma-encoded RGB is not additive; decoding it gives linear values
   that are [36]. With a luminance-normalized tint, multiplying in sRGB differs from linear by at most 4 code values on
   Casita's colors and lights (computed here). Scaling brightness in sRGB is about 2.2 times steeper than it looks: a
   factor of 0.6 is −1.6 stops (computed here).

## 1. How the light's color combines with the surface's color

### 1.1 Multiplication, per light, summed over lights

- **OpenUSD, Pixar's scene description, read in full.** A light's `inputs:color` is "The color of emitted light, in
  the rendering color space. This color is just multiplied with the emission: L_Color = L_Scalar ⋅ color" [3].
  Brightness is separate: `inputs:exposure` "scales the brightness of the light exponentially as a power of 2
  (similar to an F-stop control over exposure)" [3].
- **Hydra Storm's UsdPreviewSurface shader, read in full.** Per light, `d = diffuseColor * evaluateDirectDiffuse()`
  and `lightingContrib.diffuse = occlusion * NdotL * d * lightDiffuseIrradiance`, where `lightDiffuseIrradiance =
  intensity * light.diffuse.rgb` [5]. The sky (dome light) adds `indirect.diffuse = (d * diffuse) * occlusion`, with
  `diffuse` the dome's irradiance [5]. Lights add to each other, and each one multiplies the surface color.
- **Disney's principled BRDF, read in full.** The diffuse lobe returns `(1/PI) * mix(Fd, ss, subsurface) * Cdlin`,
  where `Cdlin = mon2lin(baseColor)` is the base color raised to the power 2.2 [2]. The explorer multiplies that by
  `dot(normal, incidentVector)` for a directional light, then applies `pow(2.0, exposure)` and a display gamma whose
  default is 2.2 [2]. Burley's notes state the model's principle that "intuitive rather than physical parameters
  should be used" (primary (excerpts) [1]).
- **Non-physical controls stay beside the physical model.** UsdLux keeps `inputs:diffuse`, "A multiplier for the
  effect of this light on the diffuse response of materials. This is a non-physical control" [3]. Pixar's 2018 course
  says it describes how complete artistic control was restored after the move to path tracing (primary (excerpts),
  paraphrased [6]).
- **Pixar in a Box** (Pixar's course with Khan Academy) teaches the same split. A surface's color at a point depends
  on "how much light falls on the point", "how the surface reflects light" and where the camera is (primary
  (excerpts) [15]). Its lighting activity has learners watch how lighting changes "the hue and value of light and
  shadow", and how colored paper beside a white sphere tints the sphere and its shadows (primary (excerpts) [15]).

Written out, for a matte surface of albedo `A` lit by a key of color `K` and intensity `k`, plus a sky (fill) of
color `S` and intensity `s`, every operation channel by channel in linear light:

```
lit side    = A × (k · K · max(0, N·L) + s · S)
shadow side = A × s · S
```

### 1.2 Color carries hue, intensity carries brightness

- **OpenUSD's color temperature, read in full.** `colorTemperature` is in kelvin, "The default is a common white
  point, D65. Lower values are warmer and higher values are cooler. The valid range is from 1000 to 10000", and
  "When active, the computed result multiplies against the color attribute" [3]. The code interpolates a table of
  blackbody RGB values with a Catmull-Rom spline, then divides by the Rec. 709 luminance: "Normalize to the same
  luminance as (1,1,1)" [4]. A light's temperature therefore changes its hue, never its brightness.
- **Burley's tints, read in full.** `Cdlum = .3*Cdlin[0] + .6*Cdlin[1] + .1*Cdlin[2]` ("luminance approx.") and
  `Ctint = Cdlum > 0 ? Cdlin/Cdlum : vec3(1)`, commented "normalize lum. to isolate hue+sat" [2]. Specular tint and
  sheen tint mix from white toward this normalized color: `mix(vec3(1), Ctint, sheenTint)` [2]. RenderMan's
  documentation of the same model says that at a sheen tint of 0 the sheen "is achromatic (i.e. doesn't tint incoming
  light)" (primary (excerpts) [6]).

OpenUSD's blackbody table, luminance-normalized, in linear Rec. 709 (computed here from [4]). The sRGB column scales
the brightest channel to full, so it can be compared with Casita's light colors:

| Kelvin | linear R, G, B (luminance 1) | sRGB, brightest channel full |
| --- | --- | --- |
| 2000 | 2.52, 0.65, 0.02 | `#FF8B16` |
| 3000 | 1.77, 0.84, 0.27 | `#FFB86D` |
| 4000 | 1.41, 0.92, 0.53 | `#FFD3A5` |
| 5000 | 1.21, 0.96, 0.76 | `#FFE6D0` |
| 5500 | 1.14, 0.97, 0.86 | `#FFEDE1` |
| 6500 | 1.04, 0.98, 1.04 | `#FFF8FE` |
| 8000 | 0.95, 0.99, 1.24 | `#E3E7FF` |
| 10000 | 0.87, 1.00, 1.43 | `#CDD9FF` |

Casita's light colors, matched to the closest blackbody (computed here): `WARM_WHITE` `#FFF3DC` ≈ 5450 K; the golden
hour at 6°, evening, `#FFEBCB` ≈ 4950 K; sunrise at 0° `#FFCFB4` ≈ 4200 K; sunset at 0° `#FFBA84` ≈ 3250 K;
`MOONLIGHT` `#DCE6FF` ≈ 8400 K; `OVERCAST` `#E4E8EE` ≈ 6850 K. The existing palette already follows the studio
direction: warm low sun, near-neutral overcast, blue moon.

### 1.3 Key, fill, bounce and sky

- **Key and fill.** Industry guides give a key-to-fill ratio of 2:1 as a common starting point (secondary [40]).
  Pixar's RenderMan training for *Only a Dream* puts the key "coming from the bottom left" for a low-key look and adds
  "a bounce light in the opposing direction to shape our character's face while avoiding harsh falloffs" (primary
  (excerpts) [9]). It warms the key "in order to bring out the warm tones in our character's face", following the
  complementary blue and orange of Disney's *Fantasia* Chernabog sequence (primary (excerpts) [9]).
- **Sky as fill.** In the preview surface the dome's irradiance multiplies the diffuse color on every side of the
  object, while each direct light adds only where `NdotL > 0` [5]. The side facing away from the sun therefore shows
  `albedo × sky`. Under a blue sky that side is cooler than the lit side.
- **Bounce.** Pixar in a Box's activity adds colored paper to the set to show how it tints a white sphere and its
  shadows (primary (excerpts) [15]). Casita has no ground or walls to bounce from, so bounce is left out below.

### 1.4 Hue shift in shadows

- **Pixar's uberlight (Barzel's model, Pixar).** In GPU Gems, Pellacini and Vidimce of Pixar use "the diffuse
  contribution of the surface to color the shadow region", which keeps the gradients that make a shadow believable.
  They let "the artist … change the shadow color", noting that "slight variations of the shadow hue" make the
  difference between "a good-looking shadow versus a fake-looking one". In their description, casters spray receivers
  "with the shadow color, which is commonly black" (primary (excerpts) [12]). Barzel's 1997 model, which they
  implement, was used on *Toy Story* (primary (record) [13]).
- **RenderMan's stylized toon.** `PxrStylizedToon` has step modes "Albedo" (step to the object albedo), "Light To
  Albedo" ("steps from white or light color to the albedo color") and "Darks Color" ("steps to a chosen color instead
  of the default black"). It also has an `albedoLift` for dark albedos (primary (excerpts) [7]).
- **Warm-to-cool shading (Gooch et al. 1998, not a studio).** For technical illustration, the shade runs from a cool
  color on surfaces facing away from the light to a warm one on surfaces facing it. Each is the object color plus a
  blue or yellow: `k_cool = (0, 0, b) + α·k_d`, `k_warm = (y, y, 0) + β·k_d`, blended by `(1 + l·n)/2`. The figures
  use b = 0.4, y = 0.4, α = 0.2, β = 0.6, and b = 0.55, y = 0.3, α = 0.25, β = 0.5. The paper says the exact values
  matter little (values: primary (excerpts) [34]; formula: secondary [34]). These are far stronger shifts than a
  character needs. They show the direction: toward blue away from the light, toward yellow on the lit side.

## 2. Mood by time of day and weather

- **The color script decides first.** John Lasseter describes Ralph Eggleston on *Toy Story* making "small pastel
  drawings of each scene" that "concentrated on the basic color". Eggleston would make "five to ten or as many pastels
  as necessary to explain the lighting of the scene and the mood of the scene. Then he gives those to the lighting
  people" (primary (excerpts) [27]). On *WALL-E*, Danielle Feinberg noted that small changes in the light's color
  could confuse viewers about which planet a scene was on (secondary [28]).
- **Sunrise and sunset.** The production sources reached give no kelvin values for golden hour. The physical anchors
  come from the blackbody table (§1.2): a low sun at 2500–3500 K is orange (`#FFA449` to `#FFC78B`), and noon daylight
  at 5000–6500 K is near white. Casita's horizon light (≈ 3250 K) and golden-hour light (≈ 4950 K) sit inside that
  range.
- **Night: a blue shift by convention.** Thompson, Shirley and Ferwerda: "the standard technique for making images
  viewed at daytime lighting levels look like images of night scenes is to use a low overall contrast, low overall
  brightnesses, desaturation, and to give the image a 'blue shift'" (primary (excerpts) [29]). Jensen et al.: "color
  shifting toward blue to suggest dark scenes is a well-known practice in film and painting". Their reference blue
  came from cropping the dark regions of "several paintings of night scenes" and averaging their chromaticity
  (primary (excerpts) [30]). Physically, moonlight is reflected sunlight at around 4000 K. It looks blue because the
  eye's sensitivity shifts toward blue in dim light, the Purkinje effect (secondary [32]). Day-for-night photography
  underexposes and adds a blue filter (secondary [33]). No Disney or Pixar statement on night color was found.
- **Overcast.** None of the sources gives a studio number. The physical direction: an overcast sky's light is
  diffuse, near-neutral and slightly cool (Casita's `OVERCAST` is about 6850 K), with little difference between the
  lit and shadow sides.
- **Lightning.** No studio source covers it. A flash is a brief white key that overpowers the scene's color. In the
  multiplicative model, a white light leaves the albedo's hue as it is (§1.2).

## 3. Stylized and hand-drawn characters

### 3.1 Disney's hand-drawn tradition

- **Shadows were drawn and painted.** Disney's process page says hand-drawn animation draws "each individual frame of
  movement in a scene, including characters, shadows and highlights" (primary (excerpts) [23]). Petrović, Fujito and
  Williams of Disney Feature Animation, with Finkelstein of Princeton, describe three kinds of shadow matte. *Tone
  mattes* cover self-shadowing and the shadows other objects cast onto the character, *contact* mattes show where the
  character meets the ground, and *cast* mattes the shadows it throws on the background (primary (excerpts),
  paraphrased [22]).
- **Painted, not just darkened.** Color model artists "knew color theory and how color can support personality"
  (secondary [24]). The Met's essay on Disney cels describes tone and shadow built from an ordered application of
  paint layers on the back of the cel (secondary [25]). Andreas Deja's blog describes ground shadows painted black on
  a separate level at about 50 % exposure, after transparent shadow paint flickered (secondary, blog comment [24]).
- **A character's colors under different lighting were re-chosen, not filtered.** Toon Boom Harmony, a 2D production
  tool, documents the practice for a night sequence: clone the character's master palette and tweak its colors, so
  every paint zone keeps its identity and gets a night value (primary (excerpts), vendor documentation [26]). No
  Disney document on night color models was reached.

### 3.2 Paperman and later hybrids

- **Paperman (2012).** It started as CG animation, and artists drew final lines over CG renders that the software then
  carried through the in-betweens. "Unlike with an automated 'toon-shader', the final look was directly in the hands
  of the artists in a familiar workflow." A paper texture advected by the motion vectors gave the line and paint a
  coherent texture (primary (excerpts) [21]). The characters were rendered "in high contrast to create the modeling and
  shading" (secondary [21]).
- **Toy Story 5 (2026).** Pixar's talk on the pastel "Playtime" sequences describes simplifying character lighting to
  ambient light plus a directional rim light, after illustrated children's books, and relying on the characters'
  stylized shading for the look (primary (excerpts) [20]; the excerpt is cut off there).

### 3.3 Toon or cel shading: stepped versus smooth

- **Stepped.** Arc System Works' *Guilty Gear Xrd* treats cel shading as a binary lit-or-unlit decision. The threshold
  is 90° "though it could be any other value", and the factors are the threshold, the light vector and the normal
  (primary (excerpts) [35]). Community accounts describe a hand-painted shadow color texture per character (secondary
  [35]). RenderMan's `PxrStylizedToon` quantizes diffuse into "Toon Diffuse Steps", with linstep remapping and gamma
  (primary (excerpts) [7]).
- **Smooth.** Gooch shading blends continuously from cool to warm [34]. Casita's `Shading` is a smooth two-color
  gradient across the body. It fits Casita's flat, rounded, code-drawn look and needs no outline, so this note does
  not recommend bands.

### 3.4 Keeping a character's identity color readable

- **Pixar's *Soul*.** Lighting changes "can affect the skin color of a character", with unintended consequences for
  the story's tone. Pixar's usual diffuse-heavy shaping tended to "overlight or overexpose darker skin" (secondary,
  SIGGRAPH 2021 report [11]). The shading team "had to add more specularity to shape characters" with darker skin
  (primary (excerpts) [10]).
- **Inside Out's Joy.** "Joy, by design, is like a bright yellow light bulb, but she also needs shaping for her appeal
  and the readability of her expressions." A separate rig used edge and outer glows to control how she looked under
  the film's lighting setups (primary (excerpts) [16]). Because she is so bright, the lighters shaped her with color
  instead of value, "Lightest yellows to richer oranges and even red" (secondary [18]). She appears in over 750 shots
  (primary (record) [17]).
- **Elemental's water characters** had to stay "on model" while integrated into the environment (primary (excerpts)
  [19]).
- **What this adds up to.** Studios do let light shift a character's hue, and they treat the character's designed
  color as something to defend with dedicated controls: palettes, glows, rigs, light linking [9][16][26]. None of the
  sources gives a number such as "at most N degrees of hue". The cap in the implications is therefore a design value.

## 4. Rim and kicker lights

- **Purpose.** "Rim lights are another typical stylizing scenario, where characters need to pop from the background
  in order to read them properly in the frame" (primary (excerpts) [8]). On *Only a Dream*, rim light "avoids our
  character getting lost in the frame". "A kicker light differs from a rim in that it also shapes part of the front of
  the character". Two kickers lit the hair, with light linking keeping them off the eyes and face (primary (excerpts)
  [9]).
- **Color and width.** The sources reached give no studio rule for rim width. In the *Only a Dream* breakdown the rim
  is a bright light behind the character, separate from the warm key (primary (excerpts) [9]). The Toy Story 5 talk
  pairs a directional rim with flat ambient light [20]. In 3.5.1 Casita's rim took the light's own color, at most 2 % of
  the house's width (`RimLight.WIDTH`), and faded in from `LIT_FROM` = 0.15. Nothing in the sources argues for changing
  that; ADR 0009 has since left the rim out by choice.

## 5. Practical formulas for a small 2D renderer

- **Decode, multiply, encode.** CSS Color 4's sRGB transfer function: `c ≤ 0.04045 ? c/12.92 : ((c + 0.055)/1.055)^2.4`.
  "Most RGB spaces are not additive, because the components are gamma encoded. Undoing this gamma encoding produces
  linear-light values, which are additive" [36]. GPU Gems 3's chapter on linear color shows a Lambertian sphere whose
  falloff is wrong when lighting is computed on gamma-encoded values (primary (excerpts) [38]). Burley's code
  linearizes the base color with a power of 2.2 before shading [2].
- **The web's own multiply works on encoded values.** Compositing Level 1 defines `multiply` as `B(Cb, Cs) = Cb x Cs`,
  "Multiplying any color with white preserves the original color". It defines `color` as `SetLum(Cs, Lum(Cb))` with
  `Lum(C) = 0.3 x Cred + 0.59 x Cgreen + 0.11 x Cblue`, "useful for coloring monochrome images or tinting color
  images" [37]. An sRGB-space multiply is therefore an established approximation, not an error in kind.
- **How large is the error for Casita?** With a luminance-normalized tint at full strength, sRGB-space and linear
  multiplication differ by at most 4 of 255 in any channel. The worst case is the default blue at sunset: linear
  `#22AEA0`, sRGB `#1FB2A2` (computed here). Brightness is different. Scaling an encoded value by f scales light by
  about f^2.2, so 0.82 is −0.63 stops, 0.72 is −1.04 stops and 0.6 is −1.62 stops (computed here).
- **Formulas that follow the studio model** (all channel by channel; `lin` and `enc` from [36]; `Y` the Rec. 709
  luminance [4]):

```
T      = lin(light) / Y(lin(light))                 // the light's hue at luminance 1, as OpenUSD and Burley normalize [2][4]
tinted = enc( lin(base) × (1 + k · (T − 1)) )       // k = 0: base unchanged; k = 1: base × T, as UsdLux multiplies [3][5]
shadow = enc( lin(tinted) × (1 + f · (S − 1)) )     // S = the sky color normalized the same way; f small
```

  `tint = mix(base, base × lightColor, k)` is the same formula without the normalization, so it also darkens by the
  light's own luminance. For `WARM_WHITE`, an un-normalized sRGB multiply darkens the default blue by 13 % of its
  luminance, and the sunset light darkens it by 54 % (computed here).

## Implications for Casita

The items are ordered by value per risk. Each names where the code goes, keeps to `CLAUDE.md`'s layering (`render/`
imports only `animation/`; `src/` uses `java.util` alone from the JDK, and `Math` is `java.lang`), and gives a numeric
test for a plain `main` test class, which `tools/test.py` finds by a name ending in `Test`.

Every item is user-visible. Per `CLAUDE.md` each needs its numbers in the page in `docs/` that covers it and in the
manifest, and `/preview` plus `/preview compare` (the voice skin and the screensaver both change). With **Soft light**
off, nothing changes: the tint belongs to the soft light, as the shading does.

Reference colors for the numbers below: the default blue `#18BCF2`, the sleeping grey `#595959`, and test colors red
`#E53935`, yellow `#FFD23F`, green `#43A047`, purple `#8E44AD` and off-white `#F2F4F9` (Casita's `FEATURE_COLOR`).

### 1. Multiply Casita's color by the light's normalized color, with a cap that keeps the chosen color (`LightTint`)

- **Where.** A new `LightTint` in `render/`, stateless, with `static int of(int body, int lightColor, float share)`.
  `CasitaRenderer.paint` calls it once per frame when the style has a soft light:
  `body = LightTint.of(style.bodyColorAt(sleepiness), light.color(), LightTint.SHARE)`. That tinted body then feeds
  everything drawn in the house's color: `SoftLight.fill` (the gradient and the rim, so `HouseLight.rimColor` starts
  from the tinted color), `AccentRenderer.draw`, and the legs, through `Colors.mix(tinted, LEG_SHADOW, LEG_SHADE)` (a
  `CasitaStyle.legColorOf(int body)`, as the working tree's draft already has).
- **Formula** (§5): `T = lin(light)/Y(lin(light))`, then `tinted = enc(lin(body) × (1 + k(T − 1)))`. Decode through
  a 256-entry `float` table built once and encode with `Math.pow`. That is about a dozen `pow` calls per frame.
- **One share for the voice skin and the screensaver:** `SHARE = 0.75`. The voice skin's `TOP_RIGHT` light and the
  screensaver's clear-day light are the same `WARM_WHITE`. One share keeps the house the same color when the kiosk
  switches between the two, as `SkinFrameSource` already keeps its place. The per-state differences come from the colors
  `SkyLight.at` already computes, so no new per-state constant is needed.
- **The cap (a design value, not from a source).** Find the largest `k ≤ SHARE` (12 bisection steps) for which
  - the hue moves at most `MAX_HUE_SHIFT = 10°`, weighted by saturation: `|Δhue| · min(1, saturation / 0.2) ≤ 10°`.
    Greys have no hue to protect. The weighting keeps the tint continuous while the house fades to the sleeping grey.
  - and the relative luminance changes by at most `MAX_LUMINANCE_CHANGE = 15 %`.

  This is Joy's separate rig and the cloned palette (§3.4) done as a rule: the light leans the color, and the chosen
  color stays readable.
- **Resulting colors** (computed here; lin/enc, SHARE 0.75, cap applied; k is the share the cap allows):

| Light (from `SkyLight`) | default blue | sleeping grey | red | purple |
| --- | --- | --- | --- | --- |
| voice skin and clear day, `WARM_WHITE` ≈ 5450 K | `#19BBE0` (−4°, −3 %) | `#5C5952` | `#ED3930` | `#9344A0` |
| golden hour, 6°, evening ≈ 4950 K | `#1ABBD8` (−6°, −4 %) | `#5E584F` | `#F2382E` | `#9444A0` (k 0.55) |
| sunset, 0°, evening ≈ 3250 K | `#1FB3C1` (k 0.67, −10°, −15 %) | `#6D5442` | `#F73830` (k 0.27) | `#9743A4` (k 0.20) |
| clear night, `MOONLIGHT` ≈ 8400 K | `#17BCFF` (+2°, +2 %) | `#565961` | `#DE393A` | `#8944BC` |
| dense clouds by day (sky light 0.35) | `#18BCEF` | `#595958` | `#E63934` | `#8F44AB` |
| storm by day (sky light 0.2) | `#18BCF2` (unchanged) | `#595959` | `#E43935` | `#8E44AD` |
| lightning at its peak (white) | unchanged | unchanged | unchanged | unchanged |

  - **Voice skin:** a constant warm lean, the blue −4° and −3 % luminance.
  - **Day and golden hour:** a little warmer than the voice skin.
  - **Sunset:** the strongest lean, stopped by the cap for blue, red, green and purple.
  - **Night:** the blue shift of the night convention [29][30], without darkening. Item 5 is where darkening goes.
  - **Overcast and storm:** near-neutral, because `SkyLight` already mixes the color toward `OVERCAST`.
  - **Lightning:** no tint at the flash's peak, because `SkyLight` mixes the color to white. The flash stays
    `LightningBolt`'s and the rim's job.
- **The sleeping grey** takes the light's hue fully, since it has no saturation for the cap to protect. By night, when
  night rest makes Casita sleep, it turns a cool moonlit grey `#565961`. At sunset it is a warm `#6D5442`. Its
  luminance stays within ±1 %.
- **Cost of the cap.** Across a 6×6×6 sample of the RGB cube, the hardest case is a muted mauve, `#CC99CC`, at sunset.
  The cap lets it take k = 0.08 (computed here). A pale mixed hue under orange light is where the hue moves fastest.
- **Tests (`LightTintTest`).**
  - A white light (`0xFFFFFFFF`) returns each reference color exactly, and so does `share` 0.
  - Over the 6×6×6 cube and the seven lights in the table: the saturation-weighted hue shift is ≤ 10.5°, and |ΔY| ≤
    15.5 %.
  - Under `WARM_WHITE`, red/blue of the default blue rises. Under `MOONLIGHT`, blue/red rises.
  - The sleeping grey under `MOONLIGHT` comes out with blue − red ≥ 8 (expected `#565961`: 97 − 86 = 11).
  - **Continuity.** Sweeping sleepiness from 0 to 1 in steps of 0.01 under the sunset light, no channel of the tinted
    color jumps more than 3 between steps. Sweeping the sun from −18° to 30° in steps of 0.1° through `SkyLight.at`,
    no channel jumps more than 2.
  - `CasitaRendererTest`: with soft light off, the fills are identical to those before the tint, pixel for pixel.

### 2. The far side takes the sky's color: warm key, cool fill (`Shading`)

- **Why.** In the studio model the shadow side is `albedo × sky` (§1.1, §1.3). Pixar's uberlight and RenderMan's toon
  filter both give artists a shadow color in place of black [7][12]. In 3.5.1 `Shading` mixed the far end 8 % toward the
  neutral near-black `LEG_SHADOW` (`#14161B`), which darkens without a hue.
- **Where.** `HouseLight` gains a `fill` color. In the screensaver it is `SkyGradient.top()`, mixed toward white with
  the flash, as the light is. In the voice skin it is a fixed day sky, `WeatherPalette.DAY_SKY` `#6FBFEC`, so the
  voice skin's fill matches the screensaver's clear day. `Shading.fill`'s far end becomes
  `Colors.mix(LightTint.of(tinted, light.fill(), FILL_SHARE), LEG_SHADOW, depth)`. The fill tint first, under the
  same cap as item 1, then 3.5.1's 8 % darkening. The lit end stays `Colors.mix(tinted, LIGHT, depth)`.
- **Default `FILL_SHARE = 0.15`** (computed here; far end in 3.5.1 → new):

| Fill | default blue | sleeping grey | red | yellow |
| --- | --- | --- | --- | --- |
| day sky `#6FBFEC` | `#18AFE1` → `#16B0EC` | `#535454` → `#505559` | `#D43633` → `#CB3736` | `#ECC33C` → `#E2C540` |
| golden-hour sky `#62A9DE` | → `#16B0ED` | → `#50555A` | → `#CB3637` | → `#E2C441` |
| night sky `#070B18` | → `#17AEED` | → `#51545D` | → `#CF3638` | → `#E6C243` |
| overcast sky `#8C99AB` | → `#18AFE5` | → `#535456` | → `#D23634` | → `#E9C33D` |

  The shift is deliberately small. Gooch's b = 0.4 [34] would turn a yellow house green on its far side. At 0.15 the
  greys gain a visible cool cast, and saturated colors lean only by 1° to 6°. A flash makes the fill white, so the far
  end returns to 3.5.1's.
- **Tests (`ShadingTest`).**
  - Under the day fill, for each reference color with saturation ≥ 0.2, the far end's blue/red ratio ≥ the lit end's.
  - The far end's luminance ≤ the lit end's, always.
  - Under a white fill, the far end equals 3.5.1's `Colors.mix(tinted, LEG_SHADOW, depth)` exactly.
  - The sleeping grey's far end under the night sky has blue − red ≥ 8 (expected `#51545D`: 93 − 81 = 12).

### 3. Do the color arithmetic in linear light, and keep brightness separate from hue

- **Why.** Light adds and multiplies in linear values [36]. The studio tools normalize color and handle brightness in
  stops [3][4]. For a normalized tint the sRGB shortcut is within 4 of 255 (§5), so it would be acceptable. Any
  brightness factor in sRGB is not: 0.6 encoded is −1.6 stops.
- **Where.** The decode table and encoder sit in `LightTint` (or in `Colors`, if a second class needs them). The
  existing `Colors.mix` stays as it is. It blends between colors the code already chose, and changing it would move
  every picture.
- **Test.** For every 8-bit value v, `enc(lin(v)) == v`. For the sunset light and the default blue, `LightTint.of`
  agrees with the double-precision reference within 1 in each channel.

### 4. Features take half the tint (optional)

- **Why.** In a lit scene the eyes' whites take the light too, and studios still cheat them: kickers are light-linked
  off the eyes and face [9]. Casita's off-white features (`FEATURE_COLOR` `#F2F4F9`) carry its expression on any sky,
  so they should lean less than the body.
- **Where.** `CasitaRenderer.paint` passes `LightTint.of(FEATURE_COLOR, light.color(), SHARE / 2)` to
  `FaceRenderer.draw`. At 0.375: sunset `#FFEEDE`, sunrise `#FFF0EA`, night `#EEF4FF`, clear day `#F6F4F0` (computed
  here). Leaving the face white, as the working tree's draft does, is also defensible.
- **Test.** Under every light in item 1's table, the features' channel spread (max − min) is ≤ 40 (sunset gives 33)
  and their luminance stays within 5 % of `FEATURE_COLOR`'s.

### 5. Night: darker and less saturated, as the convention also asks (optional, after a device check)

- **Why.** The night convention is a blue shift together with "low overall brightnesses" and "desaturation" [29].
  Item 1 gives only the blue shift. Night rest mostly turns Casita grey at night anyway, which is already
  desaturation.
- **Proposal (a design value).** At `dayness` 0, scale luminance by 0.85 (−0.23 stops, done in linear light) and mix
  saturation 15 % toward grey, both fading in with `1 − dayness`. Keep it out of the voice skin.
- **Risk.** A kiosk screen on a dark room at night. Darker may read better there, or may simply lose Casita. Check on
  the device before choosing the numbers.
- **Test.** At `dayness` 0 the default blue's luminance is 0.85 ± 0.01 of item 1's night color and its HSV saturation
  is 0.85 ± 0.02 of it. At `dayness` 1 the result equals item 1's exactly.

### 6. Leave the rim and the smooth gradient as they are

- The rim is the studios' separation light [8][9], already in the light's color and already thin (2 % of the width).
  Taking the tinted body as its starting color, which item 1 does, is the only change.
- Bands in the style of `PxrStylizedToon` or *Guilty Gear Xrd* [7][35] would be a new look, not a tint. Not
  recommended.
- **Test.** `RimLightTest` keeps passing. For the white light, `rimColor(tinted) == rimColor(body)`.

### The draft in the working tree

An uncommitted draft seen on 2026-12-20 already tints the house. Measured against the sources (all numbers computed
here, by replicating its Java):

- **Normalization.** It normalizes the light by its brightest channel (`Colors.normalized`), mixes 80 % of that from
  white (`TINT_SHARE`) and floors each channel at 0.6 (`TINT_FLOOR`). Every channel of that tint is ≤ 1, so the tint
  always darkens as well as tints: the default blue under the voice skin's light is `#18B5D7`, 10 % less luminous.
  OpenUSD and Burley normalize by luminance, which keeps brightness [2][4]. Item 1's formula gives `#19BBE0` (−3 %).
- **Hue protection.** The 0.6 channel floor stops a deep orange light from removing blue entirely, but it does not
  limit the hue of mixed colors. At sunset, purple goes from `#8E44AD` to `#8E356B`, +41°, and the default blue to
  `#189395`, −14° and −45 % luminance. Item 1's cap holds purple to +10° and blue to −10°.
- **Brightness.** `exposure` (0.6 by night, ×0.82 under clouds) multiplies encoded values, so the night is −1.6 stops
  (−2.25 for a cloudy night). The `MIN_LUMINANCE` floor of 0.72 is measured on encoded luma (0.299/0.587/0.114), which
  is −1.04 stops in light. By night the default blue becomes `#1185BA`, 52 % less luminous. The night convention does
  ask for "low overall brightnesses" [29], so the direction is right. Whether a kiosk at night wants half the luminance
  is item 5's question, and it is better answered as a deliberate value in stops.
- **Fill.** `shadow = mix(lit, lit × normalized(sky top), 0.35)` darkens the far side by 21 % of luminance on a clear
  day for the default blue, against 3.5.1's 15 %. This agrees with §1.3 in direction. At 0.35 of a max-normalized sky
  it is a stronger cool shift than item 2's 0.15 of a luminance-normalized one.
- **Kept white face, tinted legs and accents.** This matches items 1 and 4.

**As built (ADR 0008).** The draft was kept with item 1's normalization by luminance, so the light's color moves
the hue and only the exposure dims: the default blue shows as `#19BBDF` in the voice skin. Its channel floor, luminance
floor, exposures and 35 % max-normalized fill stay as drawn; linear-light arithmetic and the hue cap were not taken.

## Open questions and gaps

- Burley's notes [1], Calahan's "Storytelling Through Lighting" [14], the Paperman talk [21], the cel-shadow paper
  [22], GPU Gems [12][38] and the Pixar SIGGRAPH talks [16][19][20] could not be opened in this session (hosts not
  allowed, §How this was researched). Claims from them rest on search excerpts, as marked.
- No Disney or Pixar source gives a number for how far lighting may move a character's hue. The 10° and 15 % caps,
  the 0.75 share, the 0.15 fill and item 5's values are design values to tune on `/preview` and on the kiosk.
- No first-party Disney document on hand-drawn shadow colors (tone colors per character, night color models) was
  reached. §3.1 relies on a Disney-coauthored paper's excerpt and secondary accounts.
- No studio statement on night color was found. The night convention rests on graphics papers [29][30] and
  cinematography sources [32][33].
- Pixar in a Box's lighting lessons [15] need JavaScript. Only search excerpts were seen.
- HSV hue is a crude measure of perceived hue. A perceptual space such as OKLab would be closer, but it is not from a
  studio source, so the cap stays in HSV and relative luminance, which the tests can compute with `Math` alone.

## Sources

Types: **primary (full text)** = the owner's whole text, read; **primary** = the owner's text or code, read; **primary
(excerpts)** = the owner's text, read only through search excerpts; **primary (record)** = only an abstract or
bibliographic record was seen; **secondary** = someone else's account; **not verified** = could not be checked.

- [E] *How great animation studios make characters powerful, alive and appealing*, this repository,
  `docs/research/animation-principles.md`. Internal.
- [B] *A body that bends*, this repository, `docs/research/bending-body.md`. Internal.
1. Burley, B. *Physically Based Shading at Disney*. SIGGRAPH 2012 course "Practical Physically Based Shading in Film
   and Game Production", Walt Disney Animation Studios.
   <https://disneyanimation.com/publications/physically-based-shading-at-disney>. **Primary (excerpts).**
2. Walt Disney Animation Studios. BRDF Explorer, `src/brdfs/disney.brdf`, `src/shaderTemplates/brdftemplatesphere.frag`,
   `src/brdf/IBLWidget.cpp`, `src/brdf/IBLWindow.cpp`. <https://github.com/wdas/brdf>. **Primary** (code, Apache 2.0
   with modified section 6).
3. Pixar Animation Studios. OpenUSD, `pxr/usd/usdLux/schema.usda` (`inputs:color`, `inputs:colorTemperature`,
   `inputs:enableColorTemperature`, `inputs:exposure`, `inputs:diffuse`). <https://github.com/PixarAnimationStudios/OpenUSD>.
   **Primary.**
4. Pixar Animation Studios. OpenUSD, `pxr/usd/usdLux/blackbody.cpp` (`UsdLuxBlackbodyTemperatureAsRgb`). **Primary**
   (code).
5. Pixar Animation Studios. OpenUSD, `pxr/usd/plugin/usdShaders/shaders/previewSurface.glslfx` and
   `docs/spec_usdpreviewsurface.rst`. **Primary** (code and spec).
6. Pixar. RenderMan documentation, PxrSurface diffuse and sheen parameters, PxrDistantLight, PxrStdAreaLight (color
   temperature) (rmanwiki.pixar.com, renderman.atlassian.net). Also Villemin et al., *Art and Technology at Pixar*,
   SIGGRAPH Asia 2018 course, <https://graphics.pixar.com/library/SigAsia2018Course>. **Primary (excerpts).**
7. Pixar. RenderMan documentation, `PxrStylizedToon` (REN24–REN27). <https://rmanwiki.pixar.com/x/EoANB>. **Primary
   (excerpts).**
8. Pixar. "Stylization at Pixar", RenderMan stories. <https://renderman.pixar.com/stories/stylization-at-pixar>.
   **Primary (excerpts).**
9. Pedersen, L. "Only a Dream", RenderMan training (Pixar co-op short). <https://renderman.pixar.com/only-a-dream>.
   **Primary (excerpts).**
10. Pixar. "Cinematography with Soul", RenderMan stories. <https://renderman.pixar.com/stories/cinematography-with-soul>.
    **Primary (excerpts).**
11. Laughing Place. "SIGGRAPH 2021: Pixar Talks About the Technical Side of Lighting Skin Tones in *Soul*", August
    2021. **Secondary.**
12. Pellacini, F., Vidimce, K. (Pixar). "Cinematic Lighting", *GPU Gems*, ch. 10, 2004, pp. 167–183.
    <https://developer.nvidia.com/gpugems/gpugems/part-ii-lighting-and-shadows/chapter-10-cinematic-lighting>.
    **Primary (excerpts).**
13. Barzel, R. "Lighting Controls for Computer Cinematography", *Journal of Graphics Tools* 2(1), 1997, pp. 1–20.
    **Primary (record).**
14. Calahan, S. "Storytelling Through Lighting", in SIGGRAPH 96 Course 30, *Pixel Cinematography: A Lighting Approach
    for Computer Graphics*. **Primary (record).**
15. Pixar in a Box (Pixar and Khan Academy): "Activity 1: Seeing light and color" (Art of Lighting), "3. Light rays"
    (Rendering), "Spectrum of light" (Color science). <https://www.khanacademy.org/computing/pixar>. **Primary
    (excerpts).**
16. "Familiar Feelings: Emotion Look Re-Development on Pixar's *Inside Out 2*", SIGGRAPH 2024 Talks.
    <https://graphics.pixar.com/library/InsideOut2Shade>. **Primary (excerpts).**
17. Angelidis, A., Merrell, J., Moyer, M., Reisch, A. "Developing Joy for *Inside Out*", SIGGRAPH 2015 Talks,
    doi:10.1145/2775280.2792560. **Primary (record).**
18. *Computer Graphics World*, "A Frame of Mind", vol. 38 no. 3, May/June 2015. **Secondary.**
19. Pixar. "Elemental Characters: Bringing Water to Life", SIGGRAPH 2023 Talks.
    <https://graphics.pixar.com/library/ElementalWater>. **Primary (excerpts).**
20. Skeen, N., Demarest, P. (Pixar). "Coloring Outside the Pipeline: Stylized Pastel Techniques in Disney and Pixar's
    *Toy Story 5*", SIGGRAPH 2026 Talks. <https://research.pixar.com/docs/2026.SiggraphTalks.SDW.pdf>. **Primary
    (excerpts)**; the author list differs between the PDF's header and its citation line.
21. Whited, B., Daniels, E., Kaschalk, M., Osborne, P., Odermatt, K. "Computer-Assisted Animation of Line and Paint in
    Disney's *Paperman*", SIGGRAPH 2012 Talks.
    <https://disneyanimation.com/publications/computer-assisted-animation-of-line-and-paint-in-disneys-paperman/>.
    **Primary (excerpts).** "Rendered in high contrast": Animation World Network, "Inside Disney's New Animated Short
    *Paperman*". **Secondary.**
22. Petrović, L., Fujito, B., Williams, L. (Disney Feature Animation), Finkelstein, A. "Shadows for Cel Animation",
    SIGGRAPH 2000, pp. 511–516. <https://gfx.cs.princeton.edu/proj/cel_shadows/>. **Primary (excerpts).**
23. Walt Disney Animation Studios. "Hand-Drawn Animation", filmmaking process.
    <https://disneyanimation.com/process/hand-drawn-animation/>. **Primary (excerpts).**
24. Deja, A. "Ink and Paint" (3 July 2014) and "Disney Cels" (3 March 2016), *Deja View* blog, with readers'
    comments. **Secondary.**
25. The Metropolitan Museum of Art. "Plastic, Paint, and Movie Magic: A Close Look at Disney Animation Cels".
    <https://www.metmuseum.org/en/essays/disney-cels>. **Secondary.**
26. Toon Boom. Harmony documentation, "Cloning a Colour Palette".
    <https://docs.toonboom.com/help/harmony-14/premium/colour/clone-palette.html>. **Primary (excerpts)**, vendor
    documentation, not a studio.
27. MoMA. *Pixar: 20 Years of Animation*, audio guide (John Lasseter), and "Interview with Ralph Eggleston"
    transcript. <https://www.moma.org/audio/playlist/192/2581>. **Primary (excerpts).**
28. *Business Insider*, "4 genius ways Pixar uses lighting to tell breathtaking stories" (Danielle Feinberg on
    *WALL-E*), 2015. **Secondary.**
29. Thompson, W. B., Shirley, P., Ferwerda, J. A. "A Spatial Post-Processing Algorithm for Images of Night Scenes",
    *Journal of Graphics Tools* 7(1), 2002, pp. 1–12. **Primary (excerpts)** (abstract).
30. Jensen, H. W., Premože, S., Shirley, P., Thompson, W. B., Ferwerda, J. A., Stark, M. M. "Night Rendering",
    University of Utah tech report UUCS-00-016, 2000. <https://cseweb.ucsd.edu/~henrik/papers/night/>. **Primary
    (excerpts).**
31. Jensen, H. W., Durand, F., Stark, M. M., Premože, S., Dorsey, J., Shirley, P. "A Physically-Based Night Sky
    Model", SIGGRAPH 2001. <https://graphics.ucsd.edu/~henrik/papers/nightsky/>. **Primary (record).**
32. PremiumBeat. "Why Do We Color Grade Moonlight Blue?" **Secondary.**
33. Wikipedia. "Day for night". **Secondary.**
34. Gooch, A., Gooch, B., Shirley, P., Cohen, E. "A Non-Photorealistic Lighting Model for Automatic Technical
    Illustration", SIGGRAPH 1998, pp. 447–452. <https://users.cs.northwestern.edu/~bgooch/PDFs/gooch98.pdf>.
    **Primary (excerpts)** for the parameter values; the formula as reproduced by Wikipedia, "Gooch shading",
    **secondary**.
35. Motomura, J. (Arc System Works). "GuiltyGearXrd's Art Style: The X Factor Between 2D and 3D", GDC 2015, handout.
    <https://www.ggxrd.com/Motomura_Junya_GuiltyGearXrd.pdf>. **Primary (excerpts).** Shadow color texture: polycount
    forum. **Secondary.**
36. W3C. *CSS Color Module Level 4*, Editor's Draft, `css-color-4/Overview.bs` (sRGB transfer function; additivity of
    linear light). <https://github.com/w3c/csswg-drafts>. **Primary.**
37. W3C. *Compositing and Blending Level 1*, Editor's Draft, `compositing-1/Overview.bs` (`multiply`, `color`,
    `Lum`). <https://github.com/w3c/csswg-drafts>. **Primary.**
38. Gritz, L., d'Eon, E. "The Importance of Being Linear", *GPU Gems 3*, ch. 24, 2007.
    <https://developer.nvidia.com/gpugems/gpugems3/part-iv-image-effects/chapter-24-importance-being-linear>.
    **Primary (excerpts).**
39. Computed here: scratch scripts replicating `Colors.mix`, `SkyLight.at` and `SkyGradient`, the CSS Color 4
    transfer function [36], OpenUSD's blackbody spline [4] and the working tree's draft `LightTint`. Not in the
    repository.
40. StudioBinder, "Three-point lighting" (key-to-fill 2:1). **Secondary.**
