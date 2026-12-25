# How Pixar and Disney make props belong to a character, and how Casita's props can share its comic style

Research notes, December 2026. The question, from the owner: everything that comes out of Casita, its legs, the
skateboard, the thought bubbles, the light bulb, the steam, the "z" and every other prop an act brings, should share one
comic style that matches Casita's own look, not the look of the sky behind it. The owner's examples: the bulb looks too
much like the background, and the skateboard is not comic enough. "Comic" means the way Pixar and Disney feature
animation style such things: props that clearly belong to the character, not to the painted world.

Casita itself, its body, face, shading and colors, does not change (the planned cinematic redraw changes only the scene,
and so does this note). The last sections, [Style rules for Casita's props](#style-rules-for-casitas-props) and
[Open questions](#open-questions), turn the findings into rules that can be coded and checked against ADR 0024 and
the inked-accents ADR.

**Status.** The owner tried this note's comic look at three strengths and turned it down; only the proportions of the
mild one were kept. ADRs 0024 to 0026 hold what was decided instead, so the open questions below are settled. What the
note says is drawn "today" was seen in 3.13.0, before the props were redrawn. The inked-accents ADR it cites, which drew
the "z", the thought bubbles and the steam white and inked in black, has since been withdrawn and its file removed: the
accents are now drawn as on the ESP32-S3-Box (ADR 0026).

## How this was researched, and how far to trust it

- **The code** was read at commit `ca20ef1` on `main`. Every reference `File.java:line` is under
  `src/io/github/thomasschulze/casita/render/`. The pictures were rendered with `tools/render_preview.py` into
  `dist/preview/` and looked at in crops (`screensaver-acts.png`, rows Nap, Dance, Ponder, Kickflip, Moonwalk; the
  README's daytime moonwalk frames). Numbers marked *computed here* come from the constants in the code.
- **The cinematic redraw's own notes** (`docs/research/cinematic-look.md`, `docs/plans/cinematic-scene.md`) are not in
  this checkout; they live on the branch `cinematic-scene`, which is not on this machine's remote list. What this note
  says about the redraw is limited to the decisions the owner recorded: a soft sun disc in a wide glow with light shafts,
  the ray starburst gone, and a subtle painterly grain over the sky.
- **Read in full** (*primary*): six Pixar SIGGRAPH talks from Pixar's research library [6][7][8][9][10][11] and two Walt
  Disney Animation Studios SIGGRAPH talks [4][5].
- **Read as OCR text** (*primary, OCR*): *The Illusion of Life* [1], *Understanding Comics* [2] and *The Lexicon of
  Comicana* [3], in scanned copies on the Internet Archive. Page numbers are worked out from the page numbers the OCR
  kept and are good to about one page; a word the OCR lost is shown as "[…]". Only short passages are quoted.
- **Interviews** (*primary, interview*): two interviews with Sony Pictures Imageworks artists on the *Spider-Verse*
  films [13][14], published by a trade site and by a software vendor. The studio's SIGGRAPH 2019 production session was
  read as its archive record only [12].
- **Not opened**: *Animation Magazine*'s report on *Klaus*, quoted in search results with a remark by its director
  about 2D characters looking "like stickers" on painted backgrounds (HTTP 403). This note does not use that remark.
- **Not reached**: fxphd's report on the *Spider-Verse* SIGGRAPH talks (HTTP 403); no Pixar in a Box lesson on shape
  language was found (the character modeling unit teaches subdivision surfaces, not design); the course copy of
  Lasseter's 1987 paper did not answer. Nothing was worked around.
- **Marks**: *Sourced* = the cited source says so. *Inferred* = concluded here from sources. *Proposed* = a design value
  for Casita that no source gives.

## Summary

1. **Take the light from the scene, the drawing from the character.** Studios that mix a stylized character layer with
   a painted world keep the two apart by how they are drawn, not by how they are lit: Disney's flat cel characters
   stood against rounded, painted backgrounds [1, p. 246]; comics pair iconic characters with more realistic
   backgrounds, "one set of lines to see, another set of lines to be", and McCloud names Disney as its master [2,
   pp. 42–43]; Pixar's *Toy Story 5* sketched its environments "as thinly as possible", drew props "more defined" and
   characters "most fully realized" [6]; Pixar's *Hoppers* laid its painterly brush only on background plates from which
   "all characters and FX" were removed, which "helps separate our foregrounds and characters from the background" [7].
   ADR 0024 already gives the props the scene's light; what is missing is the character's drawing.
2. **A prop drawn like the character reads as part of it; a prop drawn like the world reads as an object.** McCloud
   shows how a sword in Japanese comics may be drawn cartoony, with "life" as "an extension of my cartoon identity", or
   very realistic, "to make us aware of the sword as an object" [2, p. 44]. This is the owner's complaint in one picture: Casita's skateboard and
   bulb are drawn as objects.
3. **The character's drawing means: simple, round, few parts, flat color blocks, and flexible.** Appeal is "charm,
   pleasing design, simplicity", and "a drawing that is complicated or hard to read lacks appeal" [1, p. 68]. Pixar's
   *Win or Lose* built its world on "a grammar of simpler and rounder shapes" and traced hand-drawn effects into flat
   shapes "extruded into rounded, cartoony shapes" [8]; *Toy Story 5* kept its characters in "clean, minimalist, and
   hand-painted color blocks under varying lighting conditions" [6]. Fred Moore's model notes for Mickey ask for shoes
   "large and bulky", between hard and soft so they "help animation" yet stay shoes, and legs "larger at the shoe"
   [1, appendix]. Rigid motion belongs to "chairs and dishes and pans" [1, p. 47].
4. **What emanates from a character is a sign, drawn in the style of the character's world.** Comics call these signs emanata:
   sweat drops (plewds), heat lines, the "z" of snoring, the cloud-shaped thought balloon, and "a lightbulb overhead"
   for an idea [3, pp. 28–29, 39, 47]. The *Spider-Verse* films hand-drew their effects because "comics are drawn by
   hand", and "every effect needed to feel coherent with the stylistic rules of its universe" [14]. Disney's effects
   animators searched for "a way of drawing that was compatible with the style" [1, p. 257]. The inked-accents ADR already drew the
   "z", the thought bubbles and the steam this way.
5. **Today the bulb is drawn with the sun's vocabulary** (*computed here*): a disc in a tight halo and a wide bloom with
   soft rays out to 2.25 radii, each 0.13 of its length wide to either side (`IdeaBulb.java:27-30`), against the sun's
   disc in a tight corona and a wide bloom with soft rays out to 2.2 radii, 0.12 of their length wide to either side
   (`Sun.java:10-33`). After the redraw the sun becomes a soft disc in a wide glow, so a softly glowing bulb will look
   even more like a small sun.
6. **Today the skateboard is drawn as a real board** (*computed here*): its wheels are 6.2 % of the deck's length across,
   the deck is 35 times as long as it is thick, and it is made of 13 material colors in about 39 fills a frame (maple
   plies, grip tape with a sheen, a striped graphic, metal trucks in three parts, wheels with a core, three marks and a
   bearing).
7. **Recommendation** (*proposed*): two families. **Solid props** (the skateboard, the legs and shoes) keep the scene's
   light (ADR 0024) but are drawn as Casita is: a few large rounded shapes, exaggerated proportions, flat color blocks
   shaded no deeper than the house, no outline, and a little squash. **Signs** (the "z", the thought bubbles, the steam,
   and now the bulb) are white, inked in black, in any light (the inked-accents ADR), and the bulb leaves the sun's glow for inked
   comic rays. Nothing of the scene's painterly treatment, grain, brush, haze or soft glow, is ever drawn over either
   family.

## How Casita and its props are drawn today

### Casita

| Trait | Where | What it is |
| --- | --- | --- |
| Shape | `CasitaGeometry.java:34` | One simple house outline, its corners rounded by 0.075 to 0.09 house widths. |
| Color | `CasitaStyle.java:7` | One saturated color, `#18BCF2` unless the user picks another. |
| Shading | `Shading.java:21` | One gradient across the whole body along the light, at most 8 % toward white and 8 % toward a deep shadow. |
| Line | ADR 0009 | No outline and no rim. |
| Face | `CasitaStyle.java:11`, `CasitaGeometry.java:20` | Flat off-white shapes, `#F2F4F9`, unshaded; the smile is a round-capped line 0.05 house widths thick. |
| Light | ADR 0008 | The scene's light tints the body; the face keeps its white. |

Seen in the previews, Casita reads as a flat-color character with a soft volume: almost a cel, a single block of color
with a gentle turn toward the light, and a face of off-white shapes. That is the drawing its props should share.

### The props

| Prop | Where | Drawn as | Reads as |
| --- | --- | --- | --- |
| Skateboard | `SkateboardRenderer.java`, `BoardView.java:22`, colors `CasitaStyle.java:32-44` | A real board seen 18° from above: deck 1.16 long and 0.033 thick, maple edge with a dyed ply, dark grip tape with a sheen gradient of 11 stops (`SkateboardRenderer.java:43`), a striped graphic of 10 stops below (`:47`), trucks of plate, hanger and axle (0.011 to 0.015 thick), wheels of radius 0.036 with a shaded rim, a ball, a core, three marks and a bearing (`:181`). About 39 fills a frame. | An object. In the previews it is a thin dark sliver under the house with tiny wheels. |
| Legs | `LegsRenderer.java:20-34` | Tapered limbs, 0.052 at the hip to 0.038 at the ankle, in black trousers shaded across in 8 steps on a grey rim, white socks with two folds. | Fairly close to the character: simple, but thin and tapering the wrong way for a cartoon (see Moore [1, appendix]). |
| Shoes | `Shoe.java:18-46` | Black loafers 0.2 long with toe box, instep, opening, heel block, leather lit toward the light, a shine crescent on the toe and a grey sole and rim. | Realistic footwear, small beside the house. |
| Thought bubbles | `ThoughtBubbles.java:26-28`, inked-accents ADR | White, inked in black 0.012 thick: two discs and a cloud of seven bumps. | Comic signs. |
| Steam | `SteamPlume.java:17-27`, inked-accents ADR | White puffs of six bumps, inked a seventh of their reach. | Comic signs. |
| "z" | `AccentRenderer.java:27-40` | Bold white letters, inked 0.34 of their half height. | Comic signs. |
| Bulb | `IdeaBulb.java` | An Edison bulb: glass shaded toward the light, a threaded metal cap in five gradients, two wires and four filament coils (`:154`), a window reflection (`:40`), and when lit a bloom, a halo and seven soft rays (`:27-30`, `:98-113`), "as the sun does" (`:13`). | The sky: the same glow, bloom and soft rays as the sun (`Sun.java:10-33`). In the previews it reads as a second, small sun beside the moon. |
| Music notes | `AccentRenderer.java:42`, `CasitaStyle.java:63` | Black notes on a thin grey rim. | Signs, flat. |
| Hearts, glints | `AccentRenderer.java:52-60` | Flat pink hearts, flat gold four-pointed glints. | Signs, flat, not inked. |
| Tear, sweat | `AccentRenderer.java:62` | A flat pale blue drop, `#CFEFFF`, not inked. | Signs, flat, not inked; pale blue on a blue house. |
| Sound waves | `AccentRenderer.java:78` | Arcs in the body's own color. | Part of the character. |

Two things stand out. The props that already read as comic, the "z", bubbles and steam, are the flat ones. And the two
the owner names are the two with the most material detail and the most of the sky's vocabulary: the board imitates
wood, tape, metal and urethane; the bulb imitates glass, metal and a filament and shines like the sun.

## Findings

### 1. How props come to belong to a character rather than to the set

**A prop drawn in the character's style is part of the character.** McCloud's cartoon self holds a sword and explains
that in Japanese comics it "might be very cartoony in one sequence", owing its "life" to being "an extension of my
cartoon identity", but "become very realistic" in another, "not only to show us the details, but to make us aware of the
sword as an object, something with weight, texture and physical complexity" [2, p. 44] (*sourced*). Realism is used
there on purpose, to make a thing other than the character. Casita's board and bulb are drawn the second way.

**Appeal is simplicity and readable design.** Thomas and Johnston define appeal as "a quality of charm, pleasing design,
simplicity, communication, and magnetism", and add: "A drawing that is complicated or hard to read lacks appeal. Poor
design, clumsy shapes, awkward moves, all are low on appeal" [1, p. 68] (*sourced*). McCloud examines cartooning
as "a form of amplification": "by stripping down an image to its essential 'meaning', an artist can amplify that
meaning in a way that realistic art can't" [2, p. 30] (*sourced*; the OCR scrambled the panel's columns, the wording is
put back together from it).

**Pixar's stylized shows build every part of the world from one shape grammar.** *Win or Lose* designed its world
around "a grammar of simpler and rounder shapes that still incorporated unique stylization"; its effects artists traced
hand-drawn effects "into flat polygons" and "extruded [them] into rounded, cartoony shapes", designed dust puffs "first
in 2D", and made tears and drool by "simple interpolation between sculpted shapes" [8] (*sourced*). In *Toy Story 5*'s
Playtime sequences, "we replaced hyper-realistic physical details with handcrafted brushstrokes", and stylized normals
kept the characters in "clean, minimalist, and hand-painted color blocks under varying lighting conditions" [6]
(*sourced*). In *Inside Out*'s Abstract Thought sequence, the surfaces "had to become more simple while still being
recognizable" [11] (*sourced*).

**What a character wears is designed with it, in its proportions.** Fred Moore's model notes for Mickey, reprinted at
the end of *The Illusion of Life*, build Mickey from a circle "or better as a ball", ask to "keep the black and whites
fairly well distributed", and say the shoes are "large and bulky", "a medium […] hard and soft", flexible enough to
"help animation" but stiff enough to stay shoes, "too floppy on a walk" being what to avoid, though they may be
"distort[ed]" in action;
the legs are "larger at the shoe", the knee low on the leg [1, appendix] (*sourced*; the OCR cut the ends of some lines).

**Props move like the character, not like furniture.** Squash and stretch was the studio's "most important discovery":
a fixed shape moved from drawing to drawing shows "a marked rigidity", which in life "occurs only with the most rigid
shapes, such as chairs and dishes and pans" [1, p. 47] (*sourced*). When a train engine was to be animated, "Walt was not
content to have a small engine as a prop; he wanted to give it personality": puffing and steaming, "it squatted down to
the ground in fatigue" [1, p. 74] (*sourced*). Moore's shoes are flexible for the same reason [1, appendix].

**Color ties a prop to its owner.** *Win or Lose* designed its characters "with a contrasting color scheme in mind to
represent their own desires and struggles", and each character had "their own unique animation device", some of them 2D
[9] (*sourced*). No source found states a rule for a prop's color beyond this; that a prop shares its owner's palette is
*inferred* from [1, appendix] and [9].

### 2. How what emanates from a character is styled

**Comics have a vocabulary of signs for what goes on inside a character.** Mort Walker named them: emanata are what
"cartoonists have emanating from their characters"; plewds, the flying sweat drops, "are one of the most useful devices
to show emotion"; "emanata can come from things as well as people", such as the waftarom of a smell, the heat lines of
hot coffee and the solrads of the sun [3, pp. 28–29]. A "Cumulus" balloon shows "the thoughts inside a character's head"
[3, p. 39]; a "person getting an idea must have a lightbulb overhead", and snoring is a sawn log "or merely with a Z or
lots of z's" [3, p. 47] (*sourced*). Only the OCR text was read, not the drawings, so how Walker draws them, in what line and color, is not
checked here.

**Effects follow the style of the character's world, not physical accuracy.** Sony's *Into the Spider-Verse* was
"inspired by the graphic look of comic books", with "2D hand-drawn effects", and "design and style was more important
than accuracy or realism" [12] (*sourced*, archive record). For the sequel its look-of-picture supervisor said: "Comics
are drawn by hand, so it makes sense to add as much hand drawn artwork to the frame as possible", and its 2D effects
animator: "Every effect needed to feel coherent with the stylistic rules of its universe. The explosions in Gwen's world
don't look the same as the explosions in Spider-man 2099's world" [14] (*sourced*, interview). Thomas and Johnston say
the same of Disney's effects department: "each film had its own design concept, and the drafting of the effects had to
comply", searching for "a way of drawing that was compatible with the style but still allowed the necessary freedom of
movement" [1, p. 257] (*sourced*).

**How an effect moves sells it more than how it is rendered.** When the *Pinocchio* animators put most of their effort
into "the choice of inks, of colors, highlights" for bubbles, Walt commented "not on the […] and colors, but the quality
of the animation": "The bubbles should be full of air" [1, p. 257] (*sourced*).

**Even a glowing character needs shape before glow.** Pixar's Joy "is like a bright yellow light bulb, but she also
needs shaping for her appeal and the readability of her expressions"; she got a lighting rig of her own whose edge and
outer glows were set for each scene [10] (*sourced*). For Casita's bulb, which is a sign, this argues for a readable
shape first and a glow held small (*inferred*).

### 3. How a stylized character layer and a painterly world stay coherent but distinct

**Separation by drawing technique is the oldest Disney answer.** When Walt had backgrounds animated in perspective, "it
further separated the flat characters on the cels from the rounded forms in the background by contrasting the two
different techniques" [1, p. 246] (*sourced*). The Character Model Department's sketches were in soft pastels, "a
source of annoyance, and envy, to the animators, who were restricted to line drawings and flat color" [1, p. 206]
(*sourced*).

**Comics: iconic characters, more realistic backgrounds.** "No one expects audiences to identify with brick walls or
landscapes", so "backgrounds tend to be slightly more realistic"; Hergé's clear line "combines very iconic characters
with unusually realistic backgrounds", "one set of lines to see, another set of lines to be"; "in the world of
animation, where the effect happens to be a practical necessity, Disney has used it with impressive results for over 50
years" [2, pp. 42–43] (*sourced*).

**Pixar: a ladder of finish, characters on top.** *Toy Story 5* built its Playtime images in layers "to accommodate
separate stylization methods for the backgrounds, sets, and characters: environments would be sketched as thinly as
possible, props would be more defined but retain a sense of irregular and transparent edges, and characters would be most
fully realized"; character lighting was simplified "to ambient illumination and a directional rim light", relying on
"the stylized shading of the characters to integrate them into the pastel world" [6] (*sourced*). There the props in
question are the set's, not the characters'; for props a character carries, the ladder puts them with the character
(*inferred*).

**Pixar: the painterly treatment stays on the background.** For *Hoppers*' brush strokes, a precomp "removed all
characters and FX, generating clean background plates", and the strokes went only there, to arrive at "background
simplification via an invisible effect" that "helps separate our foregrounds and characters from the background, which
brings them forward" [7] (*sourced*). Note that the FX, effects such as Casita's steam and bulb, were kept out of the
painterly layer with the characters.

**Sony: line work belongs to the characters.** On *Across the Spider-Verse*, "we needed line work everywhere", yet "the
backgrounds were not heavy on line work" [13] (*sourced*, interview). Disney's Paperman talk: "Lines in traditional
animation often describe silhouettes of shapes" [4] (*sourced*).

**The counterweight: share the light.** For *Klaus*, whose 2D characters were lit to look almost volumetric, the
director says: "We needed to have a lighting reference for the background and the characters that was very cohesive"
[15] (*sourced*, interview). That is what ADR 0024 did for Casita's props, and why ADR 0024 rejected flat
props. *Moana*'s hand-drawn tapa likewise went to "the lighting and compositing department" for "lighting" after
clean-up [5] (*sourced*). The sources together say: share the light, keep the drawing apart (*inferred*).

## What this means for Casita

The owner's two examples fail on the drawing, not on the light:

- **The bulb** borrows the sky's drawing. Its glow, bloom and soft rays are the sun's in all but size (summary, item 5).
  Once the redraw makes the sun a soft disc in a wide glow, a soft bulb will match it even more. Its glass, cap and
  filament are a material study, the opposite of a sign. And it sits next to the thought bubbles, which the inked-accents ADR already
  made comic signs: an idea that starts inked and ends as a shaded glass object changes style in mid-thought.
- **The skateboard** borrows the world's drawing: real proportions, thin parts, 13 material colors and many small
  pieces. McCloud's realistic sword [2, p. 44].
- **The legs and shoes** are closer, simple and dark, but taper away from the shoe and wear small realistic loafers,
  where Moore's cartoon legs grow toward large, bulky, flexible shoes [1, appendix].
- **The "z", bubbles and steam** already work as signs [3]. They are the model for the bulb.

One difference from the comics matters: Casita has no outline (ADR 0009). So the solid props should not get one either,
or they would be drawn more "comic-strip" than their owner; ink belongs to the signs, as in the inked-accents ADR (*inferred*).

## Style rules for Casita's props

Each rule names its sources and how it stands to the ADRs. Numbers are *proposed* unless marked otherwise, and should be
tried on preview sheets before they are fixed.

### General rules

- **G1. The light comes from the scene, the drawing from Casita.** Solid props keep `PropLight`'s tint and direction.
  Sources: [6][7][15], [1, p. 246]. ADR 0024: agrees on the light. ADR 0008: agrees.
- **G2. Nothing of the scene's painterly treatment touches a prop.** Grain, brush texture, haze, depth fog and soft focus
  are drawn under the figure, never over it; a planned grain over the sky must be drawn before the house and its props.
  Sources: [7] (characters and FX removed from the painterly plates), [6], [13]. No ADR covers this yet.
- **G3. Few large, round parts.** A solid prop has at most about four visible parts; no corner sharper, for its size,
  than the house's (corners rounded by at least a quarter of the part's smaller side); no part thinner than half the
  face's line, 0.025 house widths, which is about 14 px on a 1280×800 screen (*computed here*: the screensaver draws
  the house 551 px wide there, `FigureFit.java:31-39`). Sources: [1, p. 68], [2, p. 30], [8], [6]. ADR 0024: conflicts
  with its "drawn as solids" list (grip, maple edge, trucks, wheels each shaded); keeps its one projection and its kept
  outlines.
- **G4. Flat color blocks, shaded no deeper than the house.** One gradient per part along the light, at most as deep as
  `Shading.DEPTH` (8 %), instead of `PropLight`'s 30 % (`PropLight.java:13`); no material imitation (wood plies, metal
  stops, sheens, marks). Sources: [6] ("color blocks"), [1, p. 246], [2, pp. 42–43]. ADR 0024: conflicts with its default
  shade depth and its reason ("a small thing turns away from the light faster than a wall"), which is physical, not
  stylistic; the light's tint and side stay. ADR 0009 and ADR 0014: agree, no rim and no strip of light along an edge.
- **G5. A small palette shared with the house.** White parts are the face's off-white (`FEATURE_COLOR`, already nearly
  `COMIC_FILL`); black parts are the one dark the house shades toward and the ink is drawn in (`#14161B`, already
  `Shading.SHADOW`, `SHOE_COLOR` and `COMIC_INK`); each prop adds one accent color at most. Sources: [1, appendix]
  ("black and whites fairly well distributed"), [9]. ADR 0024: agrees that some colors stay fixed (the grey rims on the
  night sky); conflicts with the board's 13 material colors.
- **G6. Solids have no outline; signs are inked.** Casita has no outline (ADR 0009), so its solid props have none
  either; the comic accents keep the inked-accents ADR's ink. Sources: [13] (lines belong to the character layer; Casita's layer has
  none, so *inferred*), [3]. Inked-accents ADR: agrees. ADR 0024: agrees (it gives the solids no outline).
- **G7. Props flex.** A solid prop squashes and stretches a little with the action, keeping its area. Sources: [1, p. 47],
  [1, p. 74], [1, appendix]. ADR 0003: agrees, if the prop keeps its area as the house does. ADR 0004: overshoot stays
  in acts.
- **G8. Signs are flat and keep their colors.** A sign (emanata) has no shading, no soft glow and no material; it is
  white inked in black, as the inked-accents ADR decided, or one flat color. Sources: [3], [12], [14], [1, p. 257]. Inked-accents ADR: agrees
  and extends to the bulb. ADR 0024: conflicts for the bulb (see below).
- **G9. The soft glow belongs to the sky.** `fillGlow` halos, blooms and soft rays are the sun's and the moon's
  language; a prop may throw light (the bulb's light on the roof) but is not itself drawn as a glow. Sources: the
  measured likeness of bulb and sun (summary, item 5), [10] (shape before glow), [7]. No ADR covers this yet.

### Per prop

**Skateboard.** Keep `BoardView`'s single projection, its kept outlines for each degree of roll and the house's shadow
on the deck (ADR 0024). Change its drawing:

- Proportions: the deck about twice as thick (0.033 → 0.065), its kicks higher (0.06 → 0.10), the wheels about 1.7 times
  as large (radius 0.036 → 0.06), so they show clearly under the house in every board trick. The deck may be a little
  shorter so the wheels stay inside the figure's room. Sources: [2, p. 44], [8], [1, appendix] (props in the
  character's proportions).
- Parts: deck, top, two trucks as one rounded dark block each, four wheels. No plies, stripes, sheen, plate, hanger or
  axle as separate pieces, no wheel core, bearing or second and third mark; one dark dot on each wheel's face is enough to
  show it turning. Sources: [1, p. 68], [8].
- Colors: the deck's side and bottom in one saturated accent, its top one dark, the wheels the face's off-white, the
  trucks the shared dark. Which accent is an [open question](#open-questions).
- Shading: one gradient per part at the house's depth (G4). Fills a frame: about 13 instead of about 39 (*computed
  here*: deck side and top 2, per end 2 wheels of 2 fills and 1 truck, the shadow 1).
- Motion: on a landing the deck squashes, thicker and shorter at the same area, for a few frames, the way the house does
  on it (G7).
- ADR 0024: keeps its light and projection, replaces its "drawn as solids" detail and its colors. ADR 0003: agrees.

**Legs and shoes.** Keep the kept limb outlines for steps of the knee, the knee's bend toward the shoes, the shoe's bend
at the ball and its blend through the toe-on view (ADR 0024).

- Legs: reverse the taper, narrower at the hip than at the ankle (about 0.04 → 0.05), as Moore's legs are "larger at the
  shoe" [1, appendix]; trousers one flat dark shaded at the house's depth; the sock a flat off-white band without folds.
- Shoes: larger and rounder, about 0.26 house widths long instead of 0.2, a high round toe, the heel block and instep
  merged into one soft shape; one flat lit side instead of the leather gradient and shine crescent. Keep the grey sole
  and rim, which keep the shoes apart from the night sky (ADR 0024). Sources: [1, appendix] ("large and bulky").
- Motion: the shoes may squash a little on a step and stretch as they lift (G7) [1, appendix] ("distorted in action").
- ADR 0024: keeps the light and the grey rims, replaces the leather shine and the sock's folds.

**Bulb.** Move it from the solid props to the signs, and out of the sky's vocabulary:

- Shape: a chunky, round bulb, its glass about two thirds of its height, a short cap of two or three rounded bands, all
  one silhouette, inked in black as the thought bubbles are (ink 0.012 house widths, `ThoughtBubbles.java:26`) so the
  large bubble can turn into the bulb with its ink kept instead of fading it out first. Sources: [3, p. 47], the inked-accents ADR.
- Fill: cold, the comic white; lit, a flat warm yellow (`BULB_COLOR`), with one flat off-white highlight shape toward the
  light and at most one simple inked loop for a filament. No glass gradient, window reflection, metal stops, wires or
  coils.
- Glow: no bloom, halo or soft rays. Instead 6 to 8 short inked rays, round-capped strokes, white or yellow over a wider
  black stroke, that pop out with the 10 % overshoot it already has and settle (the comic "solrads" [3, pp. 28–29]). At
  most a tight glow within about 1.3 radii, if the owner wants one. Keep the warm light it throws on the roof
  (`IdeaBulb.java:88-96`): that light ties the bulb to the house. Sources: G9, [10].
- Keeps its colors in any light, as the bubbles do. Fills a frame: about 13 to 21 instead of about 25, and no radial
  glows instead of 11 (*computed here*: today 9 glows for bloom, halo and rays, 2 more in the glass and the filament,
  5 cap fills, 3 glass fills and 6 filament strokes; proposed 2 glass, 2 cap, 1 highlight, 1 or 2 filament and 7 rays
  of 1 or 2 strokes).
- ADR 0024: **conflicts**. ADR 0024 put the bulb's glass and cap in the scene's light and rejected flat props as clip art.
  The inked-accents ADR later found that the comic white inked in black does not look like clip art beside the sky and took the
  bubbles out of the light for the same reason this note gives: one comic style with the "z". The bulb is the bubble
  the idea turns into, so the same reasoning applies. Inked-accents ADR: agrees. ADR 0014: the inked rays are lines between two
  edges, like the rim that flickered; at 0.012 house widths they are about 7 px wide on a 1280×800 screen (*computed
  here*), far wider than the 1 to 2.4 px strip that flickered; the bulb shows only in the Ponder act, in the screensaver, but it
  should still be watched on the device.

**Thought bubbles, steam and "z".** Keep them as the inked-accents ADR made them. They are the model for the bulb. No change.

**Tear and sweat.** They are plewds [3, pp. 28–29], signs. Today they are flat pale blue without ink, and the drop runs
down a blue house. Inking them as the bubbles are, the pale blue kept as their fill, would put them in the same family
and make them show on the house. Whether to do so is an [open question](#open-questions). ADR 0024 keeps their colors;
ink does not change the fill.

**Hearts, glints and music notes.** Flat single colors, already signs; the notes have the grey rim of the shoes. They fit
G8. Inking the hearts and glints would make the sign family uniform; it is an [open question](#open-questions), not a
need.

**Sound waves.** Drawn in the body's own color, they already belong to Casita. No change.

### Cost on the kiosk

Every rule above makes a frame cheaper or keeps it as it is: fewer fills on the board (about 13 instead of 39), no
radial glows on the bulb, flat fills instead of multi-stop gradients. The outlines stay kept as ADR 0024 requires, the
board's per degree of roll, the shoe's and leg's per step. The board's squash on a landing is a scale on the canvas, not
a new outline. Everything uses what `Painter` already has: `fillOutline`, `fillOutlineGradient`, `fillCircle`,
`strokeLine` with its round caps.

## Open questions

1. **The bulb as a comic sign.** Should the bulb leave the scene's light (ADR 0024) and become white and yellow, inked in
   black, with inked rays instead of the sun's glow? Should it keep a tight glow at all?
2. **The skateboard's accent color.** A fixed accent for the deck (which one?), or one worked out from Casita's color,
   such as its complement, so a red house gets a different board from a blue one? Should the grip stay dark?
3. **No ink on the solid props.** This note recommends no outline on the board, legs and shoes because Casita has none.
   Does the owner agree, or should everything that comes out of Casita be inked, which would make the props more
   "comic-strip" than the house?
4. **How far to exaggerate.** Deck twice as thick, wheels 1.7 times as large, shoes 1.3 times as long are first guesses.
   A preview sheet with two or three strengths side by side would settle them.
5. **Shading depth.** Should the solid props shade only as deep as the house (8 %) instead of 30 %? This undoes a reason
   ADR 0024 gave.
6. **Tear and sweat, hearts and glints.** Ink them too, so every sign shares the bubbles' look, or leave them flat?
7. **Shoes.** Keep black loafers made rounder and larger, or a classic cartoon shoe, larger still and perhaps in a color?
8. **Squash on props.** Should the board flex on a landing and the shoes on a step? It is more motion to design and test.
9. **A new ADR.** Building any of this changes what ADR 0024 decided for the bulb, the board's detail and the shade
   depth, so the build needs an ADR that says which parts of ADR 0024 it replaces.

## References

1. Thomas, Frank, and Ollie Johnston. *Disney Animation: The Illusion of Life.* New York: Abbeville Press, 1981. Read
   as OCR text of a scan on the Internet Archive. Ch. 3, "The Principles of Animation": Squash and Stretch, p. 47;
   Appeal, pp. 68–69. Ch. 4, "Discovery 1934–1936": the engine as a prop, p. 74. Ch. 9, "Our Procedures", Character
   Model Department: line drawings and flat color, p. 206 (±3). Ch. 10, "How to Get It on the Screen": flat characters on the cels,
   p. 246; the Effects Department and the *Pinocchio* bubbles, p. 257. Appendix, Fred Moore's model notes "Analysis of
   Mickey Mouse". **Primary (OCR).** Pages ±1.
2. McCloud, Scott. *Understanding Comics: The Invisible Art.* Northampton, MA: Kitchen Sink Press, 1993. Ch. 2, "The
   Vocabulary of Comics": amplification, p. 30; the masking effect, pp. 42–43; the sword,
   p. 44. Read as OCR text of a scan on the Internet Archive. **Primary (OCR).** Pages ±1.
3. Walker, Mort. *The Lexicon of Comicana.* Port Chester, NY: Museum of Cartoon Art, 1980. Emanata, plewds,
   waftaroms, indotherms and solrads, pp. 28–29; fumetti and the "Cumulus" balloon, pp. 38–39; symbolia (the lightbulb,
   the z's), p. 47. Read as OCR text of a scan on the Internet Archive. **Primary (OCR).** Pages ±1.
4. Whited, Brian, Eric Daniels, Michael Kaschalk, Patrick Osborne, and Kyle Odermatt. "Computer-Assisted Animation of
   Line and Paint in Disney's Paperman." SIGGRAPH 2012 Talks.
   <https://media.disneyanimation.com/uploads/production/publication_asset/122/asset/pman.pdf>. **Primary.**
5. Keech, Kim, Rachel Bibb, Brian Whited, and Bre Achorn. "The Role of Hand-Drawn Animation in Disney's Moana."
   SIGGRAPH 2017 Talks. doi:10.1145/3084363.3085079.
   <https://media.disneyanimation.com/uploads/production/publication_asset/168/asset/handdrawnanimation.pdf>.
   **Primary.**
6. Skeen, Nate, Peter Demarest, Patrick Yu Wang, Dave Quirus, Ravindra Dwivedi, Max Gilbert, Alexander Alvarado, and
   Laura Grieve. "Coloring Outside the Pipeline: Stylized Pastel Techniques in Disney and Pixar's Toy Story 5." SIGGRAPH
   2026 Talks. doi:10.1145/3799818.3812090. <https://research.pixar.com/docs/2026.SiggraphTalks.SDW.pdf>. **Primary.**
7. Finch, Greg, Jon Reisch, Dan Enstrom, and Chia-Chi Hu. "Brushing Up on Illumination: Temporal Coherence in Painterly
   Compositing in Disney and Pixar's Hoppers." SIGGRAPH 2026 Talks.
   <https://research.pixar.com/docs/2026.SiggraphTalks.FRE.pdf>. **Primary.**
8. Chang, Edwin, Eric Lacroix, and Aimei Kutt. "Pixar's Win or Lose – Stylized FX in an Animated Series." SIGGRAPH 2024
   Talks. <https://research.pixar.com/docs/2024.SiggraphTalks.CLK.pdf>. **Primary.**
9. Lin, Patrick, and Brian Boyd. "Cinematography of Win or Lose." SIGGRAPH 2024 Talks. doi:10.1145/3641233.3664319.
   <https://research.pixar.com/docs/2024.SiggraphTalks.LB.pdf>. **Primary.**
10. Lacaze, Ana, Masha Ellsworth, Ben Porter, Athena Xenakis, Te Hu, Markus Kranzler, Jacob Kuenzel, and Alexis
    Angelidis. "Familiar Feelings: Emotion Look Re-Development on Pixar's Inside Out 2." SIGGRAPH 2024 Talks.
    <https://research.pixar.com/docs/2024.SiggraphTalks.LEPXHKKA.pdf>. **Primary.**
11. Fowler Deluna, Sarah, et al. "An Abstract Journey: Production Focus on the 'Abstract Thought' Sequence in Pixar's
    'Inside Out'." SIGGRAPH 2015 Talks. <https://research.pixar.com/docs/2015.SiggraphTalks.BDEHJKLLLSZ.pdf>.
    **Primary.**
12. Dimian, Danny, Joshua Beveridge, Bret St. Clair, Pav Grochola, and Ben Hendricks (Sony Pictures Imageworks). "Swing
    into Another Dimension: The Making of 'Spider-Man: Into the Spider-Verse'." SIGGRAPH 2019 Production Sessions.
    <https://history.siggraph.org/?p=89078>. **Primary (record)**: the archive's abstract only.
13. Lasker, Michael (Sony Pictures Imageworks, VFX supervisor), interviewed in "This was the first CG animated movie
    I've ever heard of that actually had a dedicated inking team", *befores & afters*, 28 June 2023.
    <https://beforesandafters.com/2023/06/28/this-was-the-first-cg-animated-movie-ive-ever-heard-of-that-actually-had-a-dedicated-inking-team/>.
    **Primary (interview).**
14. Grochola, Pav (Sony Pictures Imageworks, look of picture / FX supervisor), and Nikolaos Finizio (2D FX animator),
    interviewed in "Behind the amazing 2DFX in Spider-Man: Across The Spider-Verse", Toon Boom blog.
    <https://www.toonboom.com/?p=16859>. **Primary (interview)**, published by a software vendor.
15. Pablos, Sergio (director, *Klaus*), interviewed in Failes, Ian, "Here's what made the 2D animation in 'Klaus' look
    3D", *befores & afters*, 14 November 2019.
    <https://beforesandafters.com/2019/11/14/heres-what-made-the-2d-animation-in-klaus-look-3d/>.
    **Primary (interview).**
16. Computed here: the constants of `IdeaBulb`, `Sun`, `SkateboardRenderer`, `BoardView`, `LegsRenderer`, `Shoe`,
    `ThoughtBubbles`, `PropLight`, `Shading` and `FigureFit` at commit `ca20ef1`, and fill counts read off their draw
    methods. Not in the repository.
