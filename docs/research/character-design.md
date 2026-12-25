# How Disney, Pixar, comics and pixel artists make a small figure appealing and readable, and what the walking figure's sprite should change: a lit edge by night, one warm accent at the face, a bigger head and eye, and poses that leave the body's outline

Research notes, December 2026. The question: what do Disney, Pixar and comic and cartoon craft teach about designing an
appealing, readable figure, and which of those guidelines still hold for a very small pixel-art sprite? The figure is the
walking figure that came before Pixelguy: a small person who walks across the screensaver in front of the house, stops, looks up at
the house, waves and walks on, drawn in profile facing right in the look of the early VGA adventure games. The last
sections, [What this means for the walking figure](#what-this-means-for-the-walking-figure) and
[Open questions](#open-questions), rank concrete changes to its sprite with numbers a test can check.

This note builds on three neighbours and does not repeat them: the twelve principles, staging and the silhouette test
for Casita are in [animation-principles.md](animation-principles.md) [E]; how a light's color tints a figure, rim
lights and the night's blue shift are in [shading-and-lighting.md](shading-and-lighting.md) [L]; appeal as simplicity,
McCloud's amplification through simplification and Pixar's "grammar of simpler and rounder shapes" are in
[comic-props.md](comic-props.md) [P].

**Status.** Nothing in this note is built. No file but this note was changed. The sprite changed while the note was
written: the brief describes a 42×54-cell figure with its hood up over a beanie and a backpack, while the working tree
measured here (`SailorSprite.java`, SHA-1 `d86f76c7`) holds a 56×72-cell grid with short black hair, the hood down
with a maroon lining as a collar, and no bag. The rules below are therefore stated as ratios, cell counts and contrast
ratios that hold for either drawing, and each names the value of that snapshot, which is what "today" means below.
Pixelguy's frames have since replaced that sprite and its classes (ADR 0030); the values below describe the figure that
came before him.

## How this was researched, and how far to trust it

- **Read as OCR text** (*primary, OCR*), in scanned copies on the Internet Archive, the text read directly:
  - Thomas and Johnston, *The Illusion of Life* [1]: the principles chapter.
  - Stanchfield, *Drawn to Life*, volume 1 [2].
  - Blair, *Cartoon Animation* [3], the 1994 Walter Foster edition.
  - Williams, *The Animator's Survival Kit* [4]: the walk chapter. Its hand-lettered pages come out of the OCR badly
    garbled, so only the typeset sentences are quoted, and the lettered ones are paraphrased.
  - Eisner, *Comics and Sequential Art* [5], the 1985 expanded edition: the chapter "Expressive Anatomy".

  Page numbers come from the printed numbers the scans kept, mapped through each scan's page index, and are good to
  about one page. Only short passages are quoted.
- **Read in full** (*primary*):
  - A Pixar SIGGRAPH sketch on appeal [8]. graphics.pixar.com now redirects to Pixar's technology-libraries page, so
    the PDF was read in the Internet Archive's Wayback copy of its old address.
  - Two Walt Disney Family Museum teaching sheets, *Shape Language* and *Silhouette* [9][10]. The museum is the
    Disney family's, not the studio's, so they are a teaching summary of studio practice, not studio documents.
- **Read through a fetch tool** (*primary, fetched*). This tool returns a page's text through a language model that
  summarizes it. Quotes were asked for verbatim but were not checked character by character against the page. Read
  this way:
  - The pixel artists' own pages: Derek Yu [13], Pixel Joint's tutorial and a thread there [14][15], Lospec's
    outline articles [16][17], Pedro Medeiros (saint11) [18][19][20] and Raymond Schlitter (Slynyrd) [21]–[24].
  - A Clip Studio tutorial on "doubles" [25].
  - W3C's explanation of WCAG's non-text contrast [26].
- **Not opened**, and nothing was worked around:
  - *Understanding Comics* [6]: the scan here gave unreadable OCR, so the note links to comic-props, which read
    another scan.
  - *Making Comics* [7] and Eisner's *Expressive Anatomy*: the Internet Archive lends these only to signed-in readers
    (HTTP 401). For *Making Comics* only a secondary summary was seen.
  - Pixar in a Box [11]: Khan Academy answered "A required part of this site couldn't load", a page that needs
    JavaScript, for the character-modeling and storytelling units alike.
  - The *New York Times* piece on *Up*'s design: the tool cannot fetch nytimes.com. Only a fan site's summary of it
    was seen [12].
  - A *Daily Bruin* Q&A with a Pixar character art director and a *Fast Company* piece on Pixar's design lessons:
    both HTTP 403.
  - pedro-medeiros.com did not resolve, and saint11.org's article index answered 404. The articles were read on
    saint11.art instead.
- **Computed here** [27]:
  - A probe compiled `animation/` and `render/` from the working tree and sampled every frame of `SailorSprite`. It
    measured the grid, the head and the eye, the hand's neighbours, the outline share and the colors and lone cells of
    each frame painted by day and by night. It also measured silhouette overlaps, plain and blurred into 4×4 and 8×8
    blocks.
  - A script replicates `LightTint.lit`, `PixelRamp` and the sky's stops, and gives contrast ratios by WCAG's formula
    (relative luminance in linear light, Rec. 709 weights, ratio (L1 + 0.05)/(L2 + 0.05)) [26].
  - "Day" is `WARM_WHITE` at exposure 1, "night" is `MOONLIGHT` at exposure 0.6 (`HourLight.NIGHT_EXPOSURE`).
- **Marks**, as in [P]: *Sourced* = the cited source says so. *Inferred* = concluded here from sources. *Proposed* = a
  design value no source gives. *Measured* = computed here from the code.

## Summary

1. **Appeal is clarity, not cuteness.** Thomas and Johnston define appeal as "a quality of charm, pleasing design,
   simplicity, communication, and magnetism", and a drawing "complicated or hard to read lacks appeal" [1, p. 68].
   Pixar's sketch on its rats says the same thing from the studio's side. "By creating clean silhouettes and
   simplified forms, we retain the appealing stylized design even in extreme action", and "Simple shapes also help the
   rats feel smaller" [8].
2. **Stage in silhouette, with the hands off the body.** "Work in silhouette so that everything can be seen clearly.
   Don't have a hand come over a face … Put it away from the face" [1, p. 56]. The Disney Family Museum warns against
   "actions take place in front of the character's body" and tests by filling the drawing in black [10]. Stanchfield
   calls tangents, where two outlines just touch, "the enemy" of a readable drawing [2, ch. 16–18].
3. **A small figure needs a big head, a big eye and few parts.** Blair's cute type is "a large head in proportion to the
   oval body", a cute bear "three heads high" [3, pp. 10, 32]. For small sprites, "the head usually takes up a third to
   half of the total sprite", because realistic proportions "will result in a stick figure" [22]. Derek Yu adds the
   limit: well-defined arms and legs call for a smaller head [13].
4. **The night is where the figure fails today** (*measured*). Under the moon the black hoodie, dark jeans, hair and
   shoes have contrast ratios of 1.1 to 1.4 against the lower night sky. The dark outline has 1.2 to 1.3, and not one
   silhouette cell of any frame reaches 3:1. Only the face, the eye's white and the soles show. A pixel artist's rule
   is that "an outline should always increase contrast, and never decrease it" [17]. A dark outline cannot do that on
   a dark sky, but a light edge on the moonlit side can (3.0 to 3.3:1 for the hoodie's and jeans' light tone).
5. **One warm accent, next to the face.** "Large low saturation areas with small high saturation details" [20]. A warm
   color is the complement of the blue night [20]. Today's maroon collar has a contrast of 1.04 against the hoodie by
   day and 1.0 to 1.1 against the night sky (*measured*), so it adds nothing. An ochre around `#E0A030` reaches 3.9:1
   against the hoodie by day and 3.4:1 against the night sky (*measured*, *proposed*).
6. **A pose is chosen for its final position.** Eisner: "Usually, it is the final position that is the key to its
   meaning" [5, p. 104]. Blair: "The first thing to draw when constructing a figure is the line of action" [3]. Today
   the wave reads at the cell level, but its two frames differ by 50 cells. Blurred into 8×8 blocks, the wave and the
   look up do not differ from standing at all (*measured*).
7. **A walk has four key poses a step: contact, down, passing, up.** The body is lowest on the down, just after
   contact, highest on the up, and "The amount of up and down is the key!" [4, pp. 105–108]. Today the sprite is lowest
   at contact and highest at passing, so it has no down. Its arms swing widest at contact, where Williams puts the
   widest swing on the down [4, p. 107] (*measured*).
8. **Pixel craft: clean clusters, few colors, no pillow.** The pixel artists' pages agree on several points [14][16]–[20]:
   - Lone pixels "expose the underlying grid" [14].
   - Lines are one pixel thick, without "doubles" [13][25].
   - Shading follows the light and does not ring the shape ("pillow-shading … pays no attention to the light source")
     [14][18].
   - A palette stays small [13][14].
   - Ramps shift hue: cooler shadows, warmer lights [20][21].

   Today each frame has 35 to 39 colors and 44 to 69 cells with no neighbour of their own color. A third of the
   figure's cells are outline or inner line (*measured*).

## The figure as measured

From the working tree's snapshot (SHA-1 `d86f76c7`), 12 frames: 8 walk frames, the stand, the look up and the two
wave frames. Every number is *measured* [27].

| What | In the snapshot |
| --- | --- |
| Grid and size | 56×72 cells, 256 cells to a house width (`SailorRenderer.CELLS_PER_HOUSE`). The figure covers rows 8–71, 62–64 rows, 0.25 house widths. A 1280×800 screen draws the house 551 px wide [P], so a cell is 2.15 px and the figure about 138 px tall. The brief's 42×54 grid at 192 cells to the house made a cell 2.87 px. |
| Head, crown of the hair to the chin | 16–18 rows, 0.25–0.28 of the figure's height. |
| Eye | White 3–4 cells (1×3 or 2×3), pupil 2–3 cells (1×2 or 1×3). The pupil is 2×2 only in the look up and the wave. |
| Colors in one painted frame | 35–39, the same count by day and by night. |
| Lone cells (no 4-neighbour of the same color) | 44–69 a frame. |
| Outline cells | Silhouette outline 20–23 % of the figure's cells, inner lines 12–17 %. |
| Near hand in the walk | Passing frames 0 and 4: 7 of its 11 cells border the body, none borders the sky. Other walk frames: 0–3 border the body. |
| Wave | The hand's 10–11 cells all lie off the body, 7 of them against the sky, about 4 cells in front of the face. The raised upper arm's outline touches the jaw's outline over 4 rows (rows 21–24 of frame 10). The hand swings between 150° and 130° from hanging. |
| Silhouettes compared | Wave out against wave in: 50 cells differ (overlap 0.944); in 4×4 blocks 2 differ by at least half a block, in 8×8 blocks none. Look up against stand: 120 cells, 9 blocks, none. Wave against stand: 196–202 cells, 14 blocks, none. Contact (frame 2) against stand: 349 cells, 21 blocks, 3. |
| Bob of the walk | The top of the head is on row 8 at passing (frames 0 and 4), row 9 between, row 10 at contact (frames 2 and 6). The near arm swings widest at frames 2 and 6, the contacts. |
| Night, against the low night sky `#1E255C` | Hoodie 1.18, hair 1.07, jeans 1.42, shoes 1.14, the dark edge 1.19–1.29. Skin 4.04, the eye's white 6.32. Silhouette cells at 3:1 or more: 0 of 152–196 in every frame. Against the horizon stop `#2C2E66` the dark clothes are 1.03–1.31. |
| Night, against the house's wall (`#1185BA` lit) | The dark edge 4.1–4.4, the clothes' light tone 1.0–1.4. |
| Day, against the low sky `#CDEDF2` | Hoodie 7.0, the dark edge 13.5. Against the house's wall (`#19BBDF`): hoodie 3.8, edge 7.3. |
| The face against the hood | Skin against the hoodie 4.74 by day, 3.41 by night. Pupil against skin 9.2 and 5.2. Eye's white against skin 1.6. |
| Collar (maroon lining `#7A2E33`) | 1.04 against the hoodie by day; 1.12 and 1.02 against the two lowest night stops. |
| Ramps | Each material has 5 tones and an edge. Shadows mix toward violet `#2A1450`, lights toward white and then a warm `#FFEFC8` (`PixelRamp`). Inside the outline, the cells within 2 of it turn a tone lighter toward the light and darker away (`ROUNDING`). Skin and soles never drop below their own tone, a rule the code gives "so no shadow reads as a beard". |

## Findings

### 1. Appeal

- **Appeal means a drawing people like to look at, of any kind of figure.** The word "is often misinterpreted to
  suggest cuddly bunnies and soft kittens. To us, it meant anything that a person likes to see, a quality of charm,
  pleasing design, simplicity, communication, and magnetism." "A drawing that is complicated or hard to read lacks
  appeal. Poor design, clumsy shapes, awkward moves, all are low on appeal." "Only simple and direct attitudes make good
  drawings, and without good drawings we have little appeal" [1, pp. 68–69] (*sourced*). [E] and [P] cover the same
  definition for Casita and its props.
- **Pixar's version: simple contour, clean silhouette.** On *Ratatouille*, "When considering the body contour, we strove
  to keep simple direct shapes. By creating clean silhouettes and simplified forms, we retain the appealing stylized
  design even in extreme action. Simple shapes also help the rats feel smaller." The body is "posed in a teardrop shape
  with a slight 'S' shape down the spine", with a low center of gravity for "a soft appeal". "If the visual qualities
  of character get the viewer's attention during the storytelling, that's appeal" [8] (*sourced*).
- **For the figure.** Appeal at 64 rows is mostly legibility: the eye should land on the figure and read what it does.
  The friendly part is carried by round shapes and a soft, low weight (§3) and by the face (§9) (*inferred*).

### 2. Silhouette and readability

- **The silhouette test.** Disney's characters were black and white at first. "There was no way to stage an action
  except in silhouette … A hand in front of the chest would simply disappear … we learned that it is always better to
  show the action in silhouette." Walt: "Work in silhouette so that everything can be seen clearly. Don't have a hand
  come over a face so that you can't see what's happening. Put it away from the face and make it clear" [1, p. 56]
  (*sourced*). Stanchfield: "Silhouette is a test of whether or not the lines have successfully depicted the pose". A
  drawing that fails it "should have been staged to read more clearly, even if it were to be completely blacked in";
  "One does not animate lines, but shapes" [2, ch. 9] (*sourced*).
- **Arms away from the body.** The Disney Family Museum's sheet: "Be careful of having actions take place in front of
  the character's body. These actions might get lost in the overall silhouette or cause odd shapes. To avoid this, try
  drawing your character and then fully color it in with a black marker" [10, p. 3] (*sourced*). Stanchfield's "cheat"
  does this to a finished pose. An elbow "was extended to avoid the tangent it was forming with the back side", and the
  other "was shortened to expose more cheek" [2, ch. 87] (*sourced*).
- **Tangents.** "Tangents are the enemy of the illusion of depth and to be avoided at all cost. Tangents occur when two
  or more lines converge or when one line ends at some point then seems to continue on at another point" [2, ch. 16–18]
  (*sourced*; the OCR runs the chapters together, so the chapter is good to two). In cells, a tangent is two outlines
  that touch with no sky between them, such as the raised arm along the jaw in today's wave (*inferred*).
- **Each part readable on its own.** "Make sure each part of the character, whether the body, hair, or clothes, are
  separately identifiable from each other … should not be layered on top of one another as to create a blob." The
  sheet's black example is captioned "No distinction where clothes, body, or bags are", and its good one notes "Boots
  wider than legs" and a hat that "stops before ears" [10, p. 2] (*sourced*). A dark backpack on a dark hoodie is that
  blob, unless its value differs (*inferred*).
- **No twins.** A Disney studio sign warned of "twins": "both arms or both legs are not only parallel but doing exactly
  the same thing" [1, p. 67] (*sourced*). In profile, a standing figure whose two legs part by the same angle either way
  is a twin (*inferred*).
- **The squint test, in pixel art.** Derek Yu: "if you squint, a few large clusters of light and dark should still
  emerge" [13] (*sourced*). A blur into blocks is a squint a test can run. The silhouette overlaps in [the measured
  table](#the-figure-as-measured) use 4×4 blocks, about the figure seen from four times as far, and 8×8 blocks, eight
  times as far. At 8×8 blocks today's wave and look up are the stand (*measured*).

### 3. Shape language

- **Circle, square, triangle.** The Disney Family Museum's sheet sets out the convention: the circle is "Soft, squishy /
  Harmless / Approachable / Changeable", the square "Solid, sturdy, strong / Supportive / Reliable / Inflexible", the
  triangle "Sharp, directional / Dynamic / Dangerous / Unpredictable". "Circles and ovals are great to use for friendly
  faces. You can also try using them in different parts of the body, clothes, and hair to show the same friendly
  feeling." Squares make things "feel strong, but can feel difficult to move". The sheet also says "It's okay to mix
  shapes together!" and that the shapes "don't always mean one thing" [9, pp. 1–5] (*sourced*).
- **Pixar.** The rats' teardrop body and "simple direct shapes" [8] (*sourced*); *Win or Lose*'s "grammar of simpler and
  rounder shapes" ([P], §1). *Up*'s leads were built on a square and circle motif, the square for the old man, which is
  known here only through a fan site's summary of a *New York Times* piece that could not be opened [12]
  (*secondary*).
- **For the figure.** A friendly passer-by is round: an oval head, a rounded hood or hair mass, a soft pear-shaped
  torso, round hands and rounded shoes, with a few straight lines for the stride's stretch (Stanchfield: "a straight
  line is the symbol for a stretch, and a bent or folded line is the symbol for a squash" [2, ch. 9–10]) (*inferred*).
  The code already builds the figure from ovals and round rects, so this is mostly a matter of keeping corners round
  and avoiding points, such as a pointed hood or spiky hair (*inferred*).

### 4. Proportions and head-to-body ratio

- **Blair's types.** "Cartoon studios often use head size to measure the height of a character — for instance, a cute
  bear may be three heads high, and a pugnacious bear might be five or six heads high" [3, p. 10]. The cute character
  "is based on the proportions of a baby with a large head in proportion to the oval body, a high forehead, and a small
  mouth/eye/chin area" [3, p. 10]. On the page "The Cute Character": "the head is large in relation to the body"; "the
  eyes are spaced low on the head; they are usually large and wide-set"; "the nose and the mouth are always small";
  "there is no neck; the head attaches directly to the body" [3, p. 32] (*sourced*).
- **Small sprites.** Schlitter: "When working with limited size the head usually takes up a third to half of the total
  sprite", "to emphasize the expressive features of the character", and "Going for realistic proportions at such a
  small size will result in a stick figure"; "The smaller the sprite the more condensed and abstracted the proportions
  tend to become" [22] (*sourced*; his sprites are 16×32 px). Derek Yu: "If your character has well defined arms and
  legs, the head will probably need to be smaller to make room for them", and small games' characters "are cute and
  have large heads and eyes" [13] (*sourced*).
- **For the figure.** It must walk, wave and look up, so arms and legs must read. That argues against Schlitter's half
  and for about a third: three heads high, Blair's cute proportion. Today's 0.25–0.28 is four heads high, toward the
  realistic end at which Schlitter's warning begins (*inferred*). The early VGA adventure games drew walking figures of
  roughly this size with smaller heads, so a third is a deliberate step toward the cartoon for appeal (*inferred*; no
  source on those games was read).

### 5. Simplicity and the number of details

- **Basic shapes first, detail only where it serves.** "Basically, simple shapes are what the animator uses in animating
  a character. When these basic shapes are 'working,' then the detail may be added" [2, ch. 10]. "Using a multitude of
  wrinkles only complicates the drawing" [2, ch. 12] (*sourced*; a hand-lettered caption, its wording pieced together
  from garbled OCR). "Placing too many
  complicated shapes in one design will lose its focus" [10, p. 2] (*sourced*). McCloud's amplification through
  simplification is in [P].
- **Pixel artists say it per pixel.** "Good pixel art eliminates all unnecessary detail" [18]; "each pixel is a
  decision and each pixel should improve your drawing, making it more readable" [19]; "Noise is any sort of information
  that does not contribute to the piece" [14] (*sourced*). Derek Yu on a classic 8-bit hero whose features were drawn
  with very few pixels: his moustache exists "to distinguish his nose from the rest of his face", "his sideburns define
  his ears, his sleeves define his hands"; at that size "color plays a larger role in defining the character than
  outlines" [13] (*sourced*). Every detail earns its place by separating two things that would otherwise merge.
- **For the figure.** Each part costs a ring of outline. A pocket, ribbed cuffs and a waistband, each an outlined part 2
  or 3 cells deep, are mostly outline at 64 rows: a third of today's cells are outline or line (*measured*). A detail
  that separates two parts (cuffs from hands, a collar from the face) earns its cells; one that only decorates does
  not (*inferred*).

### 6. Exaggeration

- **Caricature of realism.** "If a character was to be sad, make him sadder; bright, make him brighter; worried, more
  worried; wild, make him wilder … When Walt asked for realism, he wanted a caricature of realism" [1, p. 65]
  (*sourced*). The Disney Family Museum: "Push your pose! … exaggerate the gesture, sometimes even more than what would
  feel natural in real life" [10, p. 3] (*sourced*).
- **For the figure.** The small size is a reason to push further, not less. A 20° swing of the hand at 64 rows moves it
  3 cells, which is lost from a few metres away (*measured*: 8.8 cells of forearm × 2 sin 10°). The look up tips the
  head 22° and leaves the body upright. Both want more angle (*inferred*).

### 7. Value and contrast: dark clothes on a dark night, the face as the focal point

- **Contrast carries the read.** "The difference between the brightness of two colors is known as contrast. A common
  problem newer artists exhibit is not having enough contrast" [14] (*sourced*). For graphics that must be understood,
  WCAG asks "a contrast ratio of at least 3:1 against adjacent color(s)" (Success Criterion 1.4.11) [26] (*sourced*). It
  is written for user-interface graphics; it is used here as a threshold, not as a requirement (*inferred*).
- **Outlines against the background.** "An outline should always be darker than both the object AND the background
  behind it"; "You have to take the background color into consideration when using selective outlining"; "an outline
  should always increase contrast, and never decrease it" [17] (*sourced*). Pixel Joint's tutorial describes
  selective outlining as a way to make "the sprite … read well on any background, instead of melting into a
  similarly-colored background" [14] (*sourced*).
- **Studios use a rim to separate a figure from a dark ground.** Covered in [L] §4: "Characters need to pop from the
  background", and a rim "avoids our character getting lost in the frame". The night's blue shift and its "low overall
  brightnesses" are in [L] §2.
- **What the numbers say.** By night the dark outfit sits at 1.1–1.4:1 against the lower night sky, and its dark edge at
  1.2–1.3:1. The rule of [17] cannot be met there: the sky (relative luminance 0.024) is nearly as dark as any edge
  can be. The same clothes' light tone (tone 3 of the ramp) reaches 2.4–3.3:1 against `#1E255C`, and the ramp's
  lightest tone 6–7:1. When the figure stands in front of the house, the reverse holds: the dark edge is 4.1–4.4:1
  against the moonlit wall, and the light tone 1.0–1.4:1 (*measured*). So no single edge color works. The edge must
  be chosen against what lies behind each cell, which is what selective outlining is [14][17] (*inferred*).
- **The face as focal point.** The face is the largest light area at the top of a dark figure: 4.7:1 against the
  hoodie by day, 3.4:1 by night (*measured*). That is the staging the sources ask for: an expression "so that it can be
  seen" [1, p. 53]. Eisner: in comics the head "invites the most attention and involvement" [5, p. 109] (*sourced*).
  Nothing else on the figure should be as light and as large as the face, or it competes (*inferred*). The soles are
  light but small and at the bottom.
- **Value on the face.** A dark band along the jaw of a face a few cells tall reads as facial hair. The code already
  keeps skin from shading below its own tone for that reason (*inferred*, from the code's comment and the owner's
  request).

### 8. A color accent on a dark outfit

- **Small saturated details on large quiet areas.** "Try using large low saturation areas with small high saturation
  details"; in a complementary scheme one color is the main one and its opposite "is used in some details" [20]
  (*sourced*). Fred Moore's model notes ask to "keep the black and whites fairly well distributed" ([P], §1) (*sourced*
  there).
- **Warm against the night's blue.** The night sky is blue-violet (`#070C24` to `#2C2E66`). Its complement is a warm
  orange-yellow. A saturated red is too dark to help: `#C8342E` under the moon is 1.5–1.7:1 against the sky. An ochre
  `#E0A030` is 3.4:1 against `#1E255C` by night and 3.9:1 against the lit hoodie by day, and a yellow `#F2C230` 4.4:1
  and 5.3:1 (*measured*; the colors are *proposed*).
- **Where.** The eye goes to the most contrasting spot. An accent at the collar, the hood's lining or a cap frames the
  face and adds to the focal point. On the back, on the shoes or on a bag it would draw the eye away from the face
  (*inferred*, from [1, p. 53] on directing attention and [20]).

### 9. The eye and the face at a few pixels

- **Large, simple, few.** Blair's cute eyes are "large and wide-set", with the nose and mouth "always small" [3, p. 32].
  Pixar: "The simplest emotional communication devices are the mouth and eyes", and its riggers kept the skull "less
  squishy to avoid deforming skin from obstructing the eyes" [8] (*sourced*). Derek Yu's classic 8-bit hero has an eye
  of "just two pixels stacked on top of each other" [13] (*sourced*). That is a floor at 16 px of height, not a target
  at 64 rows (*inferred*).
- **Stanchfield on eyes** (ch. 15) came out of the OCR as captions only and is not used.
- **For the figure.** At 2 px a cell, today's walk-frame eye is a 1-cell column of white beside a 1-cell column of
  pupil: 2×3 cells, about 4×6 px. In profile the pupil carries the gaze. It should be at least 2×2 cells so that it can
  move: up in the look up, forward in the walk. The white needs at least one column on the side the pupil is not
  (*inferred*). The pupil's contrast is already high: 9.2:1 against skin by day and 5.2:1 by night (*measured*).

### 10. Staging the wave and the look up, and the line of action

- **Staging.** It is "the presentation of any idea so that it is completely and unmistakably clear … an expression so
  that it can be seen" [1, p. 53]. "Only do one thing at a time" (a caption on the same pages) [1, p. 54] (*sourced*).
- **The line of action comes first.** "An imaginary line extending through the main action of the figure is the 'line
  of action.' Plan your figure and its details to accentuate this line … The first thing to draw when constructing a
  figure is the line of action" [3] (*sourced*). [B] (`bending-body.md`) applies the line of action to Casita's bend.
- **The final position is the gesture.** "A gesture … tends to be subtle and limited to a narrow range of movement.
  Usually, it is the final position that is the key to its meaning … The reader must agree with the selection." "A
  posture is a movement selected out of a sequence of related moments in a single action" [5, pp. 104–105] (*sourced*).
- **For the figure.** Two gestures, each one idea:
  - **Look up.** The line of action is a C-curve from the planted feet up the back to the head turned up. The whole
    upper body tips back, not the head alone (*inferred* from [3] and [10, p. 3]). Today only the head tips.
  - **Wave.** The line runs from the planted foot through the body and up the raised arm to the open hand. Its final
    position is the hand above the head and away from it, which also passes Walt's "Put it away from the face" [1, p.
    56] and the museum's black-marker test [10] (*inferred*). Today the hand is beside the face and below the crown,
    and the upper arm runs along the jaw.

### 11. The walk's key poses

- **Williams.** "Walking is a process of falling over and catching yourself just in time" [4, p. 102]. His normal walk
  is built in a fixed order [4, pp. 107–108] (*sourced*; the lettered pages are paraphrased):
  1. The two contact positions, the arms "always opposite to the legs".
  2. The passing position, "the middle position", slightly higher because the straight leg lifts the pelvis.
  3. The down position, "where the bent leg takes the weight", the lowest point, with the arm swing "at its widest on
     the down position and not on the contact".
  4. The up position, where the foot pushing off lifts the pelvis, body and head "to its highest position".

  "There is a massive amount of information in a walk and we read it instantly", and "The amount of up and down is the
  key!" [4, pp. 104, 105]. Traced live action "floats", so animators "increase the ups and the downs" [4, p. 106]. Tempo:
  a natural walk is "on 12s", half a second a step, two steps a second [4, p. 109] (*sourced*).
- **Blair's walk** uses the same eight drawings a stride. Per step: "Left foot contacts the ground", "Sinks into. Recoil
  position", "Right foot lifts", "High point in step". "The contact drawing is the drawing in which the foot, after
  being lifted, strikes the ground … it is usually these contact drawings that are determined first. They set the
  speed and the size of the character." In a walk the back foot is still touching the ground at contact, and "the arms
  and legs are stretched out the farthest in the contact drawing" [3, "The Walk"] (*sourced*).
- **A pixel artist's 8 frames.** Schlitter: "I feel 8 frames strikes a solid balance between economy and fluidity". His
  poses per step are "the contact point, where the left heel meets the ground", "the down point, as the left foot comes
  flat down", "the pass point, where the legs cross one another in the center", and "the swing point", with the figure
  tallest at the pass and the head moving in "a triangle shaped wave" [24] (*sourced*). He and Williams agree that the
  down comes right after contact and is the lowest. They differ on which pose is highest: Williams the up, Schlitter
  the pass.
- **For the figure.** Eight frames is two steps of four. Today's code calls frame 0 "the legs passing each other". Its
  hip height follows the lower ankle, so the body is lowest at contact and highest at passing: Schlitter's triangle
  wave without a down. Its arms swing widest at contact (*measured*). A mapping that keeps frame 0 as the passing
  frame, so the stand still sits between strides, is in item 4 of the next section (*proposed*).

### 12. Pixel-art craft at sprite size

- **Outline choices.**
  - *A full black outline.* Pure black "gives the sprite an overall cartoony look" [13] (*sourced*).
  - *A colored outline.* "The most basic technique is to use an outline that's a darker shade of the object they're
    outlining" [17]. For an inner line, "you'll use the color of the part that's closest to the viewer" [17]. Inner
    lines are needed only "where there isn't enough contrast (or possibly none)" [16]; "Not every part of your object
    needs to have an outline" [16] (*sourced*).
  - *Selective outlining ("sel-out").* "Selout means replacing a lot of the black outline with lighter colors" [13].
    "Where the sprite is darkest, we'll use a dark color for the outline, and where it's lightest we'll use a lighter
    color" [17] (*sourced*). Pixel Joint's tutorial defines it as "anti-aliasing an outline to a background color",
    and adds that it "is not shading an outline according to a light source" [14] (*sourced*).
  - *The cost.* "If you add an outline around something, you may lose the room to shade it" [13] (*sourced*).
  - Today's sprite already uses a colored outline: the ramp's edge, a dark shade of each material, with no black line
    round the figure. Inner lines take the material's darkest tone. The step these sources point to is selecting the
    edge against the background (§7).
- **Jaggies, doubles and lone pixels.**
  - "Jaggies occur when a pixel or group of pixels are out of place, interrupting the flow of a line" [14]. "With
    curved lines, jaggies crop up when the length of the line segments don't grow or shrink in a consistent manner";
    they cannot be avoided entirely, only minimized [13] (*sourced*).
  - "Doubles" are "duplicated pixels … where it should be a single-pixel line", to be cleaned by removing "any adjacent
    pixels on the curve" [25]. Derek Yu reduces "every line to a single pixel in thickness" [13] (*sourced*).
  - Lone pixels: "Single pixels expose the underlying grid by revealing the resolution of the image" [14] (*sourced*).
    "Orphan pixel" is the cleanup tools' word for them. No tutorial read defines it, so this note uses "lone cell" for a
    cell with no 4-neighbour of its own color.
  - The sprite samples ovals into cells, so its outline steps come from the sampler, not from a hand. Steps of uneven
    length and corner doubles are what a sampler produces (*inferred*).
- **Banding and pillow shading.**
  - "Banding, most simply, is when pixels line up … When neighbor pixels end at the same x or y coordinate on the
    underlying grid, the grid immediately becomes more evident" [14]. Anti-aliasing "can often turn into banding, if
    the pixels end up pretty much hugging the outline" [15]. Banding makes "the object look flat and sometimes blurry"
    [19] (*sourced*).
  - Pillow shading is "Shading by surrounding a central area with increasingly darker bands", bad because it "pays no
    attention to the light source" [14]. It is "best avoided by having a clearer light source and not darkening the
    edges" [18] (*sourced*).
  - Today's `ROUNDING` lightens the cells within 2 of the outline toward the light and darkens them away from it. The
    lit half is light-directed. The dark band on the far half follows the outline all round, a band that hugs the
    outline, which is the pattern [14] and [15] warn against (*inferred*).
- **Limited palettes and hue shifting.**
  - "32 colors is a popular choice for pixel art palettes, but 16 colors is also common" [13]; "The smaller the
    palette, the easier it is to manage" [14] (*sourced*).
  - Hue shifting: "straight ramps are usually boring" [14]. Medeiros makes "the shadow a little more blue and less
    saturated (colder)" and "the light a little more yellow and saturated (warmer)" [20]. Schlitter shifts "20 degrees
    of positive hue shift between each swatch", warming as the swatches brighten, "20 is about as high as I go" [21]
    (*sourced*).
  - Today's ramps already shift that way, toward violet in shadow and warm white in light. The palette per frame (35–39
    colors) is above the 16–32 the sources name for a whole picture (*measured*).
- **Readability at 1×.** "You should be able to see the difference between any two colors that touch" when viewed at 1×
  [17] (*sourced*). Shapes must read without the help of zoom: "The smaller a sprite gets, the less your sprite looks
  like what it's supposed to represent … Making small sprites is about making compromises" [13]; at tiny sizes "many
  details must be compromised" [23] (*sourced*). The kiosk shows a cell at about 2 px, but from across a room, so the
  sprite should pass at 1× and in the blurred-block test (*inferred*).

## What this means for the walking figure

Ranked by how much each change adds to the read for its cost. Each item gives the change, its sources and a check for a
plain `main` test, which `tools/test.py` finds by a name ending in `Test`. The numbers are *proposed* unless marked.
"Silhouette cells" are the cells `edgeKind` calls `OUTLINE`, "night" is `MOONLIGHT` at exposure 0.6 and "day" is
`WARM_WHITE` at exposure 1, as in [the measured table](#the-figure-as-measured).

1. **Choose the silhouette's edge against what lies behind it.** Sources: [14][17], [L] §4, §7 above. Today 0 of 152–196
   silhouette cells reach 3:1 against the night sky.
   - **Change.** The figure's renderer already knows where the house stands. It passes the sprite the color behind each
     row: the sky's color at that height from the scene's `SkyGradient`, or the house's lit wall where the house's body
     lies behind. Each silhouette cell then takes whichever of the ramp's edge and its tone 3 contrasts more with that
     color. In practice that gives a light edge on the night sky, a dark one on the house's wall and a dark one by day.
   - **Check.** By night against `#1E255C`, at least 60 % of the silhouette cells of every frame reach 3:1, and every
     silhouette cell of the head and of the raised hand does. With the house's night wall `#1185BA` behind, the same
     cells reach 3:1 (the dark edge gives 4.1–4.4). By day against `#CDEDF2`, every silhouette cell reaches 3:1 (the
     edge gives 13.5).
2. **One warm accent at the face.** Sources: [20], Moore in [P], §8 above.
   - **Change.** Replace the maroon lining (1.04:1 against the hoodie) with an ochre around `#E0A030`, at the collar,
     the hood's lining or a cap. It is the only saturated hue on the figure.
   - **Check.**
     - Accent cells make up 3–6 % of the figure's cells and lie within 8 rows of the chin.
     - Lit by day, the accent's own tone is at least 3:1 against the lit hoodie (`#E0A030` gives 3.9). Lit by night, it
       is at least 3:1 against `#1E255C` (3.4).
     - No other material outside skin, eye and the neutrals has an HSV saturation of 0.5 or more.
3. **Stage the wave and the look up in silhouette.** Sources: [1, pp. 53–56], [2, ch. 16–18, 87], [3], [5, pp.
   104–105], [10].
   - **Wave.**
     - The hand's centre is at or above the eye's row, and at least 2 cells of sky separate the hand from the head in
       both wave frames. Today the hand is 4 cells off but below the crown.
     - Above the shoulder's row, at least 1 sky cell lies between any cell of the raised arm and any cell of the face.
       Today the outlines touch over 4 rows.
     - The hand swings at least 30° between its out and in frames (today 20°), so the two frames differ in at least 4
       blocks of 4×4 (today 2).
     - Each wave frame differs from the stand in at least 1 block of 8×8 (today 0).
   - **Look up.**
     - The upper body leans back 6–10° about the hips and the head a further 15–20°, so the face turns at least 25° in
       all. Today the head alone turns 22°.
     - The pupil sits in the upper half of the eye.
     - Look up differs from the stand in at least 12 blocks of 4×4 (today 9).
4. **Walk key poses mapped to the 8 frames.** Sources: [3, "The Walk"], [4, pp. 102–109], [24].
   - **Change.** Keep frame 0 as a passing frame, so the stand still sits between strides:

     | Frame | 0 | 1 | 2 | 3 | 4 | 5 | 6 | 7 |
     | --- | --- | --- | --- | --- | --- | --- | --- | --- |
     | Pose | passing, near leg swinging | up, far foot pushes off | contact, near heel down | down, near knee takes the weight | passing, far leg swinging | up | contact, far heel down | down |

     The body rises from contact through passing to up and drops to the down right after contact. The arms swing
     opposite the legs, widest on the down frames 3 and 7, one frame after the legs' widest at contact.
   - **Check.**
     - The head's top row is lowest (largest row) at frames 3 and 7 and highest at frames 1 and 5. Frames 2 and 6 lie
       between, and frames 0 and 4 lie between the contact and the up.
     - The bob from highest to lowest is 2–4 cells, 3–6 % of the height. Today it is 2 cells, peaking at the wrong
       frames.
     - The near hand's horizontal distance from the shoulder is largest at frames 3 and 7.
     - At contact the back foot still touches the floor line.
     - Tempo, for `Choreography`: about two steps a second, 125 ms a frame, after Williams' "12s" [4, p. 109].
5. **Head a third of the height.** Sources: [3, pp. 10, 32], [13], [22].
   - **Change.** Grow the head, crown to chin, to 0.30–0.36 of the figure's height, aiming at 0.33. Today it is
     0.25–0.28. Keep the arms and legs readable, so do not go past 0.36 [13]. Blair's low-set eyes and small nose and
     mouth go with it [3, p. 32].
   - **Check.** In every frame, the rows of the head's parts divided by the figure's rows lie between 0.30 and 0.36.
6. **An eye that can look.** Sources: [3, p. 32], [8], [13].
   - **Change.** Make the pupil at least 2×2 cells in every frame, with at least 1 column of white on the side away
     from where it looks. Today the walk frames have a 1-cell column of each.
   - **Check.**
     - The eye, white and pupil together, is at least 3 cells wide and 3 rows tall in every frame.
     - The pupil is at least 4.5:1 against skin and against the white, by day and by night (today 9.2 and 5.2 against
       skin).
     - The eye's cells keep at least 1 row of skin from the hair.
7. **Clean the clusters, and fewer colors.** Sources: [13][14][18][19][25], [2, ch. 10], [10, p. 2]. Change and check:
   - **Lone cells.** At most 8 a frame, all of them in the eye or the mouth. Today there are 44–69.
   - **Colors.** At most 24 a frame, at most 4 tones of a material in use (edge, dark, mid, light). Today there are
     35–39.
   - **Inner lines.** Drop them where the two parts already differ by at least 1.5:1 (skin on the hoodie, sole on
     shoe), and keep them where a part lies on its own material (the arm over the torso) [16][17]. Inner-line cells
     come to at most 8 % of the figure's cells; today 12–17 %.
   - **Small parts.** A part has at least 2 rows and 2 columns of fill inside its outline. A detail that cannot have
     them (pocket, ribbed cuffs, waistband) becomes a tone of its part with no outline, or goes.
   - **No doubles on the silhouette.** No 2×2 block of silhouette cells.
8. **No pillow band.** Sources: [14][15][18].
   - **Change.** Let `ROUNDING` only lighten, toward the light. The far side's darkening comes from the broad climb
     (`BROAD`) and the cast shadow alone. Keep the ramps' hue shift (violet shadow, warm light), which [20][21]
     describe.
   - **Check.** No cell is darker than the broad climb and the cast shadow alone would make it.
9. **A stand with weight on one leg.** Source: [1, p. 67].
   - **Change.** In the stand, the two thighs are not mirror images: one is near upright and takes the weight, the other
     eases forward.
   - **Check.** In `STAND` the near and far thigh angles differ from mirror images by at least 5°, and the near arm
     hangs at a different angle from the far one.
10. **If a bag comes back, give it its own value.** Source: [10, p. 2]. Its own tone is at least 1.5:1 against the
    hoodie's, by day and by night, and its outline keeps at least 1 cell of the hoodie between it and the arm's.

## Open questions

1. **Edge against the background, or a rim toward the moon?** Item 1 needs the renderer to know the color behind each
   row. A cheaper version lightens only the silhouette cells facing the light (`PropLight.towardX/Y`) when the sky is
   dark. It works on the sky but loses the light edge in front of the house's wall (1.0–1.4:1). Which does the owner
   prefer?
2. **Which accent?** Ochre `#E0A030` (3.4:1 on the night sky), a brighter yellow `#F2C230` (4.4:1) or an orange
   `#E07A2E` (2.7:1, short of 3:1). On a collar, a lining or a cap?
3. **How big a head?** A third is Blair's cute bear. The early VGA adventure games' figures had smaller heads, so a
   third moves the figure toward the cartoon. A preview sheet with 0.28, 0.33 and 0.36 side by side would settle it.
4. **How high the wave?** Above the head reads from far away but is a bigger gesture than a passer-by's greeting. Is a
   wave at eye height with the arm well clear of the jaw enough?
5. **The figure's size on the device.** The brief speaks of roughly 50 px. By `FigureFit` on a 1280×800 screen it is
   about 138 px (a cell 2.15 px). If the kiosk draws it at 50 px, a cell is under 1 px and the cell-level rules
   (lone cells, doubles, eye size) stop being visible. The blurred-block checks then matter more. It should be measured
   on the device.
6. **Night darkening of the face.** By night the face is still the brightest area (skin 4.0:1 against the sky), which
   keeps the focal point. Should the night's "low overall brightnesses" [L] §2 darken it further, or is it right that
   the face stays readable?
7. **Not reached.** Pixar in a Box's character units [11], McCloud's *Making Comics* [7], Eisner's *Expressive
   Anatomy* and the *Up* interview [12] could not be opened (see [How this was researched](#how-this-was-researched-and-how-far-to-trust-it)).
   They might add numbers on face size or shape language that this note lacks.
8. **An ADR.** Items 1, 2 and 7 change what ADR 0030 then stated about the figure's edge, shading and colors, and the
   working tree's sprite already differs from it. Building them needs ADR 0030 edited in place, with the replaced
   choices moved to its Considered options.

## References

Types as in [L] and [E]: **primary (OCR)** = the owner's text, read as OCR of a scan; **primary** = the owner's text,
read; **primary (fetched)** = the owner's page, read through a fetch tool that summarizes, quotes not checked character
by character; **secondary** = someone else's account; **not opened** = could not be read.

- [E] *How great animation studios make characters powerful, alive and appealing*, this repository,
  `docs/research/animation-principles.md`. Internal.
- [L] *How Disney and Pixar shade and light characters*, this repository, `docs/research/shading-and-lighting.md`.
  Internal.
- [P] *How Pixar and Disney make props belong to a character*, this repository, `docs/research/comic-props.md`.
  Internal. Also the source of the 551 px house width on a 1280×800 screen (`FigureFit`).
- [B] *A body that bends*, this repository, `docs/research/bending-body.md`. Internal.

1. Thomas, Frank, and Ollie Johnston. *Disney Animation: The Illusion of Life.* New York: Abbeville Press, 1981. Ch. 3,
   "The Principles of Animation": Staging, pp. 53–56 (silhouette, p. 56); Exaggeration, p. 65; "twins", p. 67; Appeal,
   pp. 68–69. Read as OCR text of a scan on the Internet Archive, item `TheIllusionOfLifeDisneyAnimation`,
   <https://archive.org/details/TheIllusionOfLifeDisneyAnimation>. **Primary (OCR).** Pages ±1.
2. Stanchfield, Walt. *Drawn to Life: 20 Golden Years of Disney Master Classes*, vol. 1, ed. Don Hahn. Focal Press,
   2009. Ch. 9 "Line and Silhouette", ch. 10 "Basic Shapes versus Details", ch. 12 "Simplify Where Possible", ch. 16
   "Avoiding Tangent Lines" and the chapters on space and depth after it, ch. 87 "Learn to Cheat". Read as OCR text of
   a scan on the Internet Archive,
   <https://archive.org/details/drawn-to-life-20-golden-years-of-disney-master-classes-hahn-don-stanchfield-walt>.
   **Primary (OCR)**, cited by chapter; no page numbers survived the OCR.
3. Blair, Preston. *Cartoon Animation.* Laguna Hills, CA: Walter Foster, 1994. Proportions and types, p. 10; "The Cute
   Character", p. 32; "Line of Action"; "The Difference between Walk and Run" and "The Walk" (pages not legible in the
   scan). Read as OCR text of a scan on the Internet Archive,
   <https://archive.org/details/cartoon-animation-by-preston-blair>. **Primary (OCR).** Pages ±1.
4. Williams, Richard. *The Animator's Survival Kit.* London: Faber and Faber, 2001. "Walks", pp. 102–109. Read as OCR
   text of a scan on the Internet Archive, <https://archive.org/details/TheAnimatorsSurvivalKitRichardWilliams>.
   **Primary (OCR)**; the hand-lettered pages are paraphrased. Pages ±1.
5. Eisner, Will. *Comics and Sequential Art*, expanded edition. Tamarac, FL: Poorhouse Press, 1985. "Expressive
   Anatomy", pp. 100–109: the body, gesture and posture, pp. 103–105; the face, p. 109. Read as OCR text of a scan on
   the Internet Archive, <https://archive.org/details/Will_Eisner_Theory_of_Comics_and_Sequential_Art>. **Primary
   (OCR).** Pages ±1.
6. McCloud, Scott. *Understanding Comics: The Invisible Art.* Northampton, MA: Kitchen Sink Press, 1993. Amplification
   through simplification, p. 30, as read in [P]. The scan tried here
   (<https://archive.org/details/UnderstandingComicsTheInvisibleArtByScottMcCloud_201904>) gave unreadable OCR. **Not
   opened here**; see [P].
7. McCloud, Scott. *Making Comics.* New York: Harper, 2006. Ch. 2 on character design. The Internet Archive's copy is
   lending only (HTTP 401). A summary of its three qualities of a character (inner life, visual distinction,
   expressive traits) was seen at <https://etlife.blogs.bucknell.edu/?p=556>. **Not opened**; that summary is
   **secondary** and is not relied on.
8. Konishi, Sonoko, and Michael Venturini. "Articulating The Appeal." Pixar Technical Memo #07-12, SIGGRAPH 2007
   Sketches. <https://graphics.pixar.com/library/ArticulatingAppeal/paper.pdf>, read in the Wayback copy
   <https://web.archive.org/web/20251218105911/https://graphics.pixar.com/library/ArticulatingAppeal/paper.pdf>.
   **Primary.**
9. The Walt Disney Family Museum. *Tips & Techniques: Shape Language*, 2020, 5 pp.
   <https://waltdisney.org/sites/default/files/2020-04/T&T_ShapeLang_v9.pdf>. **Primary** for the museum; a teaching
   summary, not a studio document.
10. The Walt Disney Family Museum. *Tips & Techniques: Silhouette*, 2020, 3 pp.
    <https://www.waltdisney.org/sites/default/files/2020-05/T%26T_Silhouette-final2.pdf>. **Primary** for the museum;
    a teaching summary, not a studio document.
11. Pixar Animation Studios and Khan Academy. *Pixar in a Box*: "Character modeling" and "The art of storytelling",
    lesson 2 "Character". <https://www.khanacademy.org/computing/pixar>. **Not opened** (the page needs JavaScript).
12. Pixar Planet. "Designing Up, Inside and Out", summarizing *The New York Times*, "Designing Up", 17 May 2009
    (<https://www.nytimes.com/2009/05/17/movies/17murph.html>, not opened).
    <https://pixarplanet.com/blog/designing-up-inside-and-out/>. **Secondary.**
13. Yu, Derek. "Pixel Art Tutorial: Basics", 2019–2021. <https://derekyu.com/makegames/pixelart.html>. **Primary
    (fetched).**
14. cure. "The Pixel Art Tutorial", Pixel Joint forum, 27 November 2010. Sections "Terms to know", "Things to avoid"
    (jaggies, banding, pillow-shading, noise, sel-out), "Creating a palette" (color count, hue shifting).
    <https://pixeljoint.com/forum/forum_posts.asp?TID=11299>. **Primary (fetched).**
15. jeremy. Reply in "Banding: what is it?", Pixel Joint forum, 28 November 2010.
    <https://pixeljoint.com/forum/forum_posts.asp?TID=11303>. **Primary (fetched).**
16. skeddles. "Pixel Art Outlines Tutorial", Lospec, 3 April 2016. <https://lospec.com/articles/pixel-art-outlines>.
    **Primary (fetched).**
17. skeddles. "Pixel Art Outlines Part 2: Using Color", Lospec, 3 April 2016.
    <https://lospec.com/articles/pixel-art-outlines-part-2-using-color>. **Primary (fetched).**
18. Medeiros, Pedro (saint11). "4 - Basic Shading", 22 February 2021. <https://saint11.art/pixel_art_articles/article4/>.
    **Primary (fetched).**
19. Medeiros, Pedro (saint11). "5 - Anti-Alias and Banding", 22 February 2021.
    <https://saint11.art/pixel_art_articles/article5/>. **Primary (fetched).**
20. Medeiros, Pedro (saint11). "6 - Basic Color Theory", 23 February 2021.
    <https://saint11.art/pixel_art_articles/article6/>. **Primary (fetched).**
21. Schlitter, Raymond (Slynyrd). "Pixelblog 1 - Color Palettes", 10 January 2018.
    <https://www.slynyrd.com/blog/2018/1/10/pixelblog-1-color-palettes>. **Primary (fetched).**
22. Schlitter, Raymond (Slynyrd). "Pixelblog 22 - Top Down Character Sprites", 21 October 2019.
    <https://www.slynyrd.com/blog/2019/10/21/pixelblog-22-top-down-character-sprites>. **Primary (fetched).**
23. Schlitter, Raymond (Slynyrd). "Pixelblog 47 - Tiny Pixels", 26 November 2023.
    <https://www.slynyrd.com/blog/2023/11/26/pixelblog-47-tiny-pixels>. **Primary (fetched).**
24. Schlitter, Raymond (Slynyrd). "Pixelblog 50 - Human Walk Cycle", 24 May 2024.
    <https://www.slynyrd.com/blog/2024/5/24/pixelblog-50-human-walk-cycle>. **Primary (fetched).**
25. Almeida, Dado (Dadotronic). "How to Draw Pixel Art: A Tutorial", Clip Studio, Art Rocket.
    <https://www.clipstudio.net/how-to-draw/archives/161082>. **Primary (fetched)**, published by a software vendor.
26. W3C. "Understanding Success Criterion 1.4.11: Non-text Contrast", WCAG 2.1.
    <https://www.w3.org/WAI/WCAG21/Understanding/non-text-contrast.html>. **Primary (fetched).** The contrast-ratio
    formula, (L1 + 0.05)/(L2 + 0.05) on relative luminance, is WCAG's.
27. Computed here: a probe compiled against the working tree's `animation/` and `render/` (`SailorSprite.java` SHA-1
    `d86f76c7`), sampling every frame's cells. It painted them by day and night with `CasitaStyle.of(0xFF18BCF2)` with
    soft light, and blurred the silhouettes into 4×4 and 8×8 blocks. A script replicates `LightTint.lit`, `PixelRamp`
    and `SkyPalette`'s stops with WCAG's contrast ratio. Not in the repository.
