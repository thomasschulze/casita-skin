# A Pixar/Disney feel for Casita, keeping its own look

Research note, December 2026. The question: what makes Pixar and Disney character animation and rendering read the
way they do, and which of those traits can be carried into Casita's flat, code-drawn house without changing what
makes it Casita. It contains no code changes.

**Scope and originality.** This note is about techniques and principles only. It copies no film's character, house or
look. The house from *Up*, Luxo Jr. and the Casita of *Encanto* are named only where a primary source uses them as its
example, or (for *Encanto*) as a reference for qualities such as expressiveness and the house as a character. Nothing
here draws, models or quotes their designs, and nothing should. The plugin's name and its look come from the
ESP32-S3-Box house (README.md, first paragraph), and must stay that way.

**How far the sources were checked.** The network proxy in this session blocked direct fetches (`graphics.pixar.com`
and `www.evl.uic.edu` did not resolve, and following the session's rules no other hosts were tried). Every source
below was therefore located and checked through web-search index text, not by reading the full document. Each
citation carries one of these tags:

- **[checked]**: the claim appears in the search engine's indexed text of the primary source itself (title, abstract
  or passage).
- **[recalled]**: the source is real and was located, but the specific wording or detail comes from my knowledge of
  the text and could not be re-read here. Check it before quoting.
- **[secondary]**: only a secondary source (course slides, press, Wikipedia) was found for it.

---

## 1. What Casita is today

What follows is what the code draws and what the images in the repo show (`docs/casita.gif`,
`docs/screensaver.gif`, `assets/skin.webp`, `assets/icon.png`).

| Trait | Where | What it is |
| --- | --- | --- |
| Silhouette | `render/CasitaGeometry.java:32-34` | One convex pentagon (roof tip, two eaves, two floor corners) with rounded corners (cuts 0.075 to 0.09 house widths). As tall as it is wide, less a little (`Pose.MIDDLE_ABOVE_FLOOR` = 0.4875). |
| Body fill | `render/CasitaRenderer.java:32` | **One flat, opaque colour**, `fillOutline(HOUSE, body)`. Default `0xFF18BCF2`, the ESP32-S3-Box blue (`render/CasitaStyle.java:7`); the **user can pick any colour** (`houseColor` in the manifest, `android/HouseStyle.java:12`). It mixes to grey `0xFF595959` while asleep (`CasitaStyle.java:9, 53`). |
| Face | `render/FaceRenderer.java:26-91` | Two solid off-white (`0xFFF2F4F9`) oval eyes with **no pupils and no highlights**, a stroked smile arc, an open half-disc mouth, a "hmm" line, a frown. Closed eyes are short rounded bars ("- -"); joy turns the eyes into arches ("^ ^"). |
| Eye placement | `CasitaGeometry.java:16-19` | Eyes at x = ±0.219, y = +0.056 (just below the eaves), radius 0.069; mouth at y = 0.1875. The roof works as a large "forehead" above a low-set face. |
| Shading | none | No gradients, highlights, rim light, shadows or outline on the house. The only highlight in the whole figure is the shoe shine (`render/LegsRenderer.java:116-119`). |
| Backdrop | `android/SkinBackground.java`, `render/SkyGradient.java` | Voice skin: Voice Only's light paper gradient or dark backdrop. Screensaver: a two-colour vertical sky gradient that follows the sun's elevation. |
| Integration with the light | none | The house's colour does **not** react to the sky: it is the same blue at noon, at sunset and at night (only sleep turns it grey). A lightning flash is laid over the whole screen in front of the house (`render/WeatherLayers.java:38`). |
| Motion | `animation/` | Hops with crouch, stretch and squash (`Hop.java`), lean, breathing (`IdleGesture.java:7-8`), nods (`Nod.java`), wobbles that die away (`Easing.settle`, `Easing.java:65-68`), 15 acts. Every continuous part of the pose is eased toward its target **at one shared rate**, 0.18 per 1/60 s (`PoseSmoother.java:11, 26-37`). |
| Accents | `render/AccentRenderer.java` | Flat shapes in flat colours: sound waves, thought bubbles, z's, notes, hearts, sparkles, tear, steam, sweat, bulb. |

The style is a flat, icon-like character with a strong graphic silhouette. Most of its personality is in the motion
and the face. That matters, because the Pixar/Disney traits that fit it best are the motion traits. The rendering
traits fit only if they stay subtle and keep the flat colour readable as the colour the user picked.

### What the drawing interface offers

`render/Painter.java` offers: `save`/`restore`, `translate`, `rotate`, `scale`; filled `Outline` paths (lines and
quadratic curves only, built by `Outline.roundedPolygon`); filled circles, ovals, round rects and pie arcs; stroked arcs
and lines with round caps; and **one gradient**, `fillVerticalGradient`, an axis-aligned box filled from a top colour to
a bottom colour. Colours are ARGB, so **alpha is available everywhere**.

It does **not** offer: clipping to a path, a gradient fill of an `Outline`, a gradient in any direction but vertical,
radial gradients, blur or soft edges, blend modes, or skew.

Both implementations draw in the current transform: `android/CanvasPainter.java` (Android `Canvas`, anti-aliased
`Paint`, a cached `LinearGradient` shader at lines 82-91) and `tools/preview/.../Java2DPainter.java` (Java2D, `GradientPaint`).
So a gradient drawn inside `BodyFrame.enter` would lean, squash and stretch with the house for free. A new `Painter`
method must also be added to the three test painters in `tests/.../render/CasitaRendererTest.java` (`Recorder`,
`Extent`, `TurnedExtent`).

---

## 2. The motion principles, and where Casita stands

The twelve principles come from Frank Thomas and Ollie Johnston, *The Illusion of Life: Disney Animation* (Abbeville,
1981), ch. 3 "The Principles of Animation" [recalled; the book is not online]. John Lasseter carried them over to
computer animation in "Principles of Traditional Animation Applied to 3D Computer Animation", *Computer Graphics*
21(4), SIGGRAPH '87, pp. 35-44 [checked: title, venue, pages, the flour-sack and Luxo Jr. examples in the
squash-and-stretch section; copies at <https://www.evl.uic.edu/aej/527/papers/lasseter.pdf> and
<https://courses.cs.washington.edu/courses/cse557/08wi/projects/animator/linkedItems/lasseter.pdf>, and the SIGGRAPH
HyperGraph reprint
<https://education.siggraph.org/static/HyperGraph/animation/character_animation/principles/prin_trad_anim.htm>].
Lasseter's follow-up, "Tricks to Animating Characters with a Computer" (SIGGRAPH '94 course 1, "Animation Tricks";
reprinted in *Computer Graphics* 35(2), 2001, pp. 45-47), adds the moving hold and "the thinking character"
[checked: table of contents and the moving-hold passage,
<https://education.siggraph.org/static/HyperGraph/animation/character_animation/principles/lasseter_s94.htm>].

### 2.1 Squash and stretch: keep the volume, stretch on speed

**Source.** Lasseter 1987, "Squash and Stretch": squash and stretch defines an object's rigidity and mass by
distorting its shape during an action [checked, through course-index text]. "The most important rule to squash and
stretch is that, no matter how squashed or stretched out a particular object gets, its volume remains constant"
[checked in one indexed copy, the UCI course PDF; the EVL copy's snippet did not show the sentence]. The paper's
example is a half-filled flour sack [checked]. Its bouncing-ball figure stretches the ball along its path while it
moves fast, squashes it on contact and keeps it round at the slow top of the arc [recalled]. Pixar in a Box (Khan
Academy, made with Pixar), *Animation*, lesson "Squash and stretch", has the ball stretch on the way down and squash at
ground contact, with the timing of the scale set in the graph editor
[checked: <https://en.khanacademy.org/computing/pixar/animate/ball/v/animate-4>,
<https://www.khanacademy.org/computing/pixar/animate/ball/pi/squash-and-stretch-animation-with-bezier-curves>].

**Casita today.**
- Volume (in 2D: area) is *not* kept. `Hop.widthFactor` is `1 - 0.6 * squash` while `heightFactor` is `1 + squash`
  (`animation/Hop.java:58-61`). At the crouch (squash −0.12) the house has **94.3 %** of its area; at the stretch
  (+0.08) **102.8 %**; at the landing (−0.10) **95.4 %**. `FlipAct` (`FlipAct.java:27`) crouches to about 94 %.
  The house visibly loses and gains material, which reads as "scaled", not "squished".
- Stretch peaks at the top of the arc, not at the fast moments. `Hop.squash` and `Hop.lift` use the same window,
  p = 0.2 to 0.65, both peaking at p = 0.425 (`Hop.java:52, 64-67`). So the house is tallest when it is slowest.
  That is the opposite of the ball in both sources.
- Crouch to take-off is a one-frame snap. At p = 0.2 the squash jumps from −0.12 to 0 (`Hop.java:51-52`). The hop
  runs after the smoother (`CasitaAnimator.java:97-103`), so nothing softens it. A fast release is right in itself,
  but this one releases into the *neutral* shape instead of into a stretch.

**Proposal** (`animation/Hop.java`, which `WowAct`, `NapAct`, `PonderAct`, `PerkUp`, `MoodOverlay`, `DanceMove`,
`ShowAnimator` and `ShowSchedule` call, then the acts with a squash of their own: `FlipAct.java:27`,
`HiccupAct.java:17`, `SkateRide.java:88` (Kickflip and Ollie) and the moves in `DanceMove.java`):
1. Keep the area: make the width `1 / heightFactor`, or blend toward it. That is one function, easy to test in a
   `HopTest`: assert that `scaleX * scaleY` stays within 1 % of 1.
2. Stretch on speed: peak the stretch just after take-off and just before landing, with the natural shape at the apex.
   Release the crouch *into* that stretch, so there is no neutral frame between them.
3. Leave the strength and durations as they are (450 ms, lift 0.14). The README describes the hop in words ("crouches,
   stretches in the jump, lands squashed"), and those words stay true.

**Identity risk:** very low. The silhouette only deforms as it already does. **Look gain:** high. The house reads as
soft and alive instead of scaled.

### 2.2 Anticipation

**Source.** Lasseter 1987, "Anticipation": the preparation for an action, which also tells the audience where to
look before the action comes [checked, through course-index text; the "where to look" wording is recalled].
Pixar in a Box compares a ball that squashes down before it hops to Luxo Jr. doing the same [checked, lesson
"Squash and stretch", above].

**Casita today.** Strong already: the hop crouches (`Hop.java:51`), the sneeze inhales for 1.5 s (`SneezeAct.java:14`),
the somersault crouches for 600 ms (`FlipAct.java:6, 17`), Ponder's "Aha!" ends in a hop.

**Proposal.** Two small gaps remain:
- **Wow:** the gasp jerks back only 250 ms in (`WowAct.java:10, 24`). A 100 to 150 ms *forward* dip before the jerk back
  would make the surprise read as a reaction.
- **Speaking nods:** the nod starts straight down (`Nod.java:32`). A tiny lift at the start (the head going up before
  it comes down) would read more like emphasis.

**Risk:** none. **Gain:** small to medium.

### 2.3 Follow-through and overlapping action, and drag

**Source.** Lasseter 1987, "Follow Through and Overlapping Action": how an action ends and leads into the next; parts
of a character do not all start and stop together; his example is Luxo Jr.'s cord trailing behind [checked: the
figure caption on Luxo Jr.'s cord and the definition, through index text]. Thomas & Johnston ch. 3 describe parts that
"drag" behind the main mass and catch up later [recalled]. Teaching slides add that "the eyes often lead the head"
[secondary only: University of Washington CSE 457 lecture slides; not found in Lasseter's text].

**Casita today.**
- Follow-through **exists**: wobbles that die away after a landing, a sneeze or a gasp (`Easing.settle`,
  `Easing.java:65-68`, used in `FlipAct.java:23`, `SneezeAct.java:17`, `WowAct.java:28`).
- Overlap **does not**. `PoseSmoother` eases tilt, offset, scale, sleepiness, eye openness, eye size, look and mouth
  width all at the same rate, 0.18 per frame (`PoseSmoother.java:11, 26-37`). On a phase change, say from listening to
  thinking, every part starts and arrives together. That is the "everything moves at once" look that Lasseter warns
  computer animation slips into.
- The body is rigid apart from uniform scale. The roof tip never lags behind a lean.

**Proposal.**
1. **Per-channel rates in `PoseSmoother`** (`animation/PoseSmoother.java`): the gaze moves first (for example 0.35 per
   frame), then the eye size and openness, then the lean and offset (0.18 as today), and last the squash and the
   sleepiness colour (about 0.10). The eyes then lead, the body follows and the mass settles last. It stays
   deterministic and frame-rate independent (`Easing.keep`), and costs nothing. Tests that pin settle times
   (`CasitaAnimatorTest`, `ShowAnimatorTest`) will need their tolerances looked at.
2. **Roof drag** (a later, bigger step): when the tilt changes fast, shift the roof tip a few hundredths of a house
   width opposite to the motion, then let it spring back with `Easing.settle`. The same idea makes a hop's landing
   squash travel up the house. This needs either a `skew` on `Painter` (Android `Canvas.skew`, Java2D `shear`) applied
   above the eaves, which the current single `Outline` cannot do on its own, or an `Outline` rebuilt every frame.
   `CanvasPainter` caches one Android `Path` per `Outline` in a `WeakHashMap` (`CanvasPainter.java:26, 47-54`), so a
   per-frame outline would need a different, mutable route. The roof tip must come back to the exact rest shape.

**Risk:** (1) none; (2) medium, because the pentagon is the identity, so the amount must stay small. **Gain:** (1)
medium to high, (2) high.

### 2.4 Slow in and slow out, arcs, timing

**Source.** Lasseter 1987, "Slow In and Out" (spacing the in-betweens closer near the key poses), "Arcs" (the visual
path from one extreme to another is an arc, which plain linear interpolation breaks) and "Timing" (the speed of an
action decides how well it reads and how heavy something feels) [recalled for the wording; the section headings are
checked through the HyperGraph reprint]. Pixar in a Box moves from linear interpolation to Bézier curves for exactly
this reason [checked: <https://www.khanacademy.org/partner-content/pixar/animate/ball/v/animation3>].

**Casita today.** Good: almost everything goes through `Easing.smooth`, `Easing.bump` or `Easing.window`
(`Easing.java:38-59`), so it eases in and out. Lifts and sideways offsets are mostly separate curves, so a lean plus a
drift can travel in a slightly bent line rather than an arc. That is minor at Casita's amplitudes.

**Proposal.** None needed beyond §2.1. When writing new acts, have one parameter drive x and y together where a path
should arc (as `MoonwalkRoute` already does).

### 2.5 Secondary action

**Source.** Lasseter 1987, "Secondary Action": an action that results directly from the main one and stays subordinate
to it [recalled].

**Casita today.** Very strong: thought bubbles, sound waves, z's, notes, hearts, sparkles, sweat, steam, tear, bulb
(`AccentRenderer.java`), each eased in and out. Nothing to add. If anything, keep accents *following* body motion with
a small lag (bubbles drifting after a sway), which is the overlap of §2.3.

### 2.6 Exaggeration and staging

**Source.** Lasseter 1987, "Exaggeration": push the essence of an idea, not a distortion of everything. "Staging":
present one idea at a time, so that it is completely and unmistakably clear, and check it in silhouette [recalled for
the wording; the course-index text confirms that staging is about the audience seeing one thing at a time].

**Casita today.** Staging is excellent by construction: one character, centred, with a clean silhouette
(`FigureFit.java`). In the screensaver, the sun and moon sit top right, away from the house (`SkyBodyPlace`,
`ShowLayout`). Exaggeration is moderate: leans of ±7° (`ListeningGesture.java:11`), a wake hop of 0.14 house widths.

**Proposal.** Leave staging alone; it is the reason the flat look works. Exaggeration is a matter of taste. The
§2.1 changes make the existing amounts read as stronger without raising them.

### 2.7 Appeal, asymmetry and the face

**Source.** Lasseter 1987, "Appeal": "anything that a person likes to see: a quality of charm, pleasing design,
simplicity, communication, and magnetism" [recalled; the same wording is checked only on a course page,
<https://www.evl.uic.edu/ralph/508S99/appeal.html>]. Thomas & Johnston warn against "twins", where mirrored left and
right sides make a figure look stiff [secondary: Wikipedia's *Twelve basic principles of animation*; I recall the
passage being in the book but could not check it].

The baby schema (round face, high forehead, large low-set eyes, small nose and mouth) raises perceived cuteness. That
is shown experimentally by Glocker et al., "Baby Schema in Infant Faces Induces Cuteness Perception and Motivation for
Caretaking in Adults", *Ethology* 115(3):257-263, 2009 [checked:
<https://repository.upenn.edu/cog_neuro_pubs/11>]. Stephen Jay Gould's essay "A Biological Homage to Mickey Mouse"
(*Natural History*, 1979; reprinted in *The Panda's Thumb*) measured Disney's character growing larger eyes and a
larger head over decades [checked, via the essay's summary and bibliography; the original magazine text was not seen].

**Casita today.** The face already fits the baby schema: a large "forehead" (the roof), big round eyes set low and wide
(`CasitaGeometry.java:16-19`), a small mouth. That is a big part of why it is appealing. Symmetry: the face is
mirror-symmetric and both eyes always blink together (`CasitaAnimator.java:100`). The wink (`FaceRenderer.java:37-38`)
and the tilts are the only breaks.

**Proposal** (`render/FaceRenderer.java`, `animation/Pose.java`):
- Do **not** add pupils, irises or catchlights to the eyes. The solid off-white dot eyes are the ESP32-S3-Box
  casita's face (see §5).
- Small asymmetries that are already within the vocabulary: when the eyes look sideways, the far eye a few percent
  smaller (a hint of turn); in "hmm" thinking, one eye slightly more closed than the other (a "brow" without
  brows). Each is one factor per eye in `drawEyes`.

**Risk:** low, if kept to a few percent. **Gain:** medium.

### 2.8 Eyes that think: saccades, blinks and the moving hold

**Source.**
- Lasseter 1994, "Moving Holds": in 3D, a dead-still hold makes the motion "die", so characters keep moving slightly
  while holding a pose [checked: the passage that "the combination of the dimensional, realistic look and the smooth
  motion... makes a hold cause the motion to die"]. "The Thinking Character" in the same notes: the audience must
  see the character think before it acts [checked as a heading; the content is recalled].
- Lee, Badler and Badler, "Eyes Alive", *ACM Transactions on Graphics* 21(3):637-644 (SIGGRAPH 2002): a statistical
  model of saccades (quick darts with holds between them, with set magnitude, duration and interval statistics for
  talking and listening) made animated faces look more natural to viewers than stationary or random eyes [checked:
  <https://repository.upenn.edu/hms/51>, <https://www.cis.upenn.edu/~badler/papers/EyesAlive.pdf>].
- Blink shape: the eyelid closes faster than it opens (Evinger, Manning and Sibony, "Eyelid movements: mechanisms and
  normal data", *Investigative Ophthalmology & Visual Science* 32(2), 1991), and blinks often come with large gaze
  shifts (Evinger et al., "Not looking while leaping", *Experimental Brain Research* 100, 1994) [recalled; neither
  was checked online].

**Casita today.**
- Moving hold: yes. At rest the house breathes (`IdleGesture.java:7-8`), drifts and blinks. That part already meets
  Lasseter's point.
- Eye wander is a pure sine of 7 s period (`IdleGesture.java:9`): the eyes glide smoothly from side to side like a
  pendulum.
- The blink is a symmetric `bump` of 160 ms (`Blinker.java:10, 24`), the same speed shutting as opening, and it is
  not tied to gaze shifts.

**Proposal.**
1. **Saccadic idle gaze** (`animation/IdleGesture.java`): replace the sine with hold-and-dart. Pick a target from
   `Easing.noise(n, salt)` (`Easing.java:79`, deterministic and stateless from the clock) for each slot of 1 to 3 s,
   and dart there in about 60 to 100 ms. The README's "lets its eyes wander" stays true. The listening gesture can use
   shorter holds, which matches the paper's separate modes. A fast `look` rate in `PoseSmoother` (§2.3) gives the dart
   for free.
2. **Asymmetric blink** (`animation/Blinker.java`): shut in about a third of the 160 ms and open in the remaining two
   thirds; now and then a double blink; prefer a blink when the gaze jumps a long way. The README says "it blinks
   every 2.5 to 6 seconds", which stays true.

**Risk:** none. **Gain:** high for the price, because the eyes are where people look.

---

## 3. The rendering traits, and how far a flat house can take them

### 3.1 Form: solid drawing and soft shading

**Source.** "Solid drawing" is one of the twelve principles in Thomas & Johnston ch. 3: forms with weight and volume
[recalled]. Pixar's RenderMan team describes its stylised films (for example *Luca*'s foam, shadow terminators) as
art-directed simplifications of light on form rather than flat colour [checked as an overview:
<https://renderman.pixar.com/stories/stylization-at-pixar>]. For a flat-coloured character in a pastel, book-like
style, Pixar's 2026 talk on *Toy Story 5*'s "Playtime" sequences reports simplifying character lighting to ambient
light plus a directional rim light [only the search engine's summary of
<https://research.pixar.com/docs/2026.SiggraphTalks.SDW.pdf> says this; the indexed abstract confirms the talk and
its pastel colour keys, but not the rim-light detail; DOI 10.1145/3799818.3812090].

**Casita today.** Pure flat fill (`CasitaRenderer.java:32`). The user picks the colour.

**Proposal: a body gradient, derived from the body colour.** Lighten the top of the roof slightly and darken
toward the floor, diagonally from top right (where the sun and moon sit) to bottom left, by a few percent:
`Colors.mix(body, white, ~0.08)` at the top right, `Colors.mix(body, CasitaStyle.LEG_SHADOW, ~0.08)` at the bottom
left. Deriving both from the body colour, as `legColorAt` already does (`CasitaStyle.java:56`), keeps every colour the
user picks working, including the sleeping grey.

**Painter work.** A new `fillOutlineGradient(Outline, x0, y0, x1, y1, argb0, argb1)`: on Android a `LinearGradient`
shader on the fill `Paint` with `drawPath` (anti-aliased, no clipping); in Java2D `GradientPaint` with
`Graphics2D.fill(path)`. Drawn inside `BodyFrame.enter`, the gradient leans, squashes and stretches with the house.
Because it is defined in body units, it stays the same frame to frame, so `CanvasPainter` can cache the shader per
colour pair, as it does for the sky (`CanvasPainter.java:82-91`). Cost: one shaded path instead of one flat path per
frame.

**Risk:** medium. This is where "flat icon" starts turning into "rendered". Keep the swing within about ±8 % so the
house still reads as *its* colour at a glance, and check it at docked-card size and on the icon. **Gain:** high: this
single change is the one that makes people say "3D-ish".

### 3.2 Rim light: separating the character from the background

**Source.** The same RenderMan article says rim lights are a common stylising device to help characters separate from
the background so they read clearly in frame [checked only through the search engine's summary of a mirror,
<https://prod.renderman.pixar.com/stories/stylization-at-pixar>]. Pixar's own lighting shader for artists, in
Pellacini and Vidimče (Pixar), "Cinematic Lighting", *GPU Gems*, ch. 10 (2004), builds on Ronen Barzel, "Lighting
Controls for Computer Cinematography", *Journal of Graphics Tools* 2(1):1-20 (1997), which was used on *Toy Story*.
The point of both is that film lights are art-directed cheats, not physics: shaped, placed and given their own
shadows independently, and "shadows are probably the attributes that artists cheat most often" [checked: Barzel's
abstract and the *GPU Gems* chapter's framing, through index text; the quotation is from the *GPU Gems* chapter as
indexed, <https://developer.nvidia.com/gpugems/gpugems/part-ii-lighting-and-shadows/chapter-10-cinematic-lighting>].

**Casita today.** None. Against the day sky, the light-blue house sits on a light-blue sky (see
`docs/screensaver.gif`). The separation there comes only from saturation. That is the weakest spot in the current
pictures, and exactly what rim lights are for.

**Proposal: a thin rim of light along the roof's right slope and the right wall** (light from the top right, where the
sun and moon are). Two ways:
- **No new primitive** (the "cut" trick `Moon.java:25-31` already uses for the crescent): fill `HOUSE` in the rim
  colour, then fill `HOUSE` again in the body colour, scaled by about 0.97 about a point toward the bottom left. The
  pentagon is convex, so the scaled copy stays inside the first, and a crescent of rim shows only along the top right.
  Three painter calls, all existing ones; the silhouette is exactly unchanged.
- **With §3.1's gradient primitive:** draw the inner copy with the body gradient, which gives form and rim in two calls.

The rim colour: the body colour mixed toward the light. By day, toward warm white; at sunset, toward the sky's low,
warm colour; at night, toward the moon's pale colour, and fainter. A lightning flash could brighten it for the length
of the flash, which ties the house into the storm (`WeatherLook`, `ShowFrame.lightningFlash`).

**Risk:** low, if thin (about 0.015 to 0.025 house widths) and only on the lit side. The silhouette does not change.
**Gain:** high in the screensaver, medium in the voice skin.

### 3.3 Bounce light and contact shadow: putting the house in the world

**Source.**
- Bounce: Pixar in a Box, *The art of lighting*, "Master lighting": a Pixar lighting artist explains that a white
  table under the main light gave "a little bit more bounce on all the characters" [checked:
  <https://khanacademy.org/partner-content/pixar/art-of-lighting/introduction-to-virtual-lighting/v/master-light>].
  "Shot lighting" in the same unit: key lights are placed and tuned to make the main character more appealing
  [checked: <https://www.khanacademy.org/computing/pixar/art-of-lighting/introduction-to-virtual-lighting/v/shot-lighting>].
- Contact shadow: how a cast shadow moves is enough to change how high and where an object seems to move.
  Kersten, Mamassian and Knill, "Moving Cast Shadows Induce Apparent Motion in Depth", *Perception* 26(2):171-192,
  1997 [checked: abstract, <https://journals.sagepub.com/doi/10.1068/p260171>, demo
  <https://kerstenlab.psych.umn.edu/demos/shadows>].

**Casita today.** No shadow, no bounce. The hops read only from the house's own motion.

**Proposal.**
- **Soft contact shadow** (`render/CasitaRenderer.java`, before the house): a flat, low-alpha ellipse under the floor
  that shrinks and fades as `offsetY` lifts the house, and widens at a landing squash. With current primitives, this
  is two or three stacked `fillOval`s of falling alpha (no blur needed). Its colour is the backdrop darkened. It must
  stay inside the figure's room: below the floor there are about 0.06 house widths of room (`FIGURE_HEIGHT` 1.22,
  `FIGURE_DROP` 0.06, `CasitaGeometry.java:29`), and the extent tests in `CasitaRendererTest` will check it. The
  legs and skateboard acts need it placed under the shoes or the board.
- **Bounce** at the floor edge: a slightly lighter band in the backdrop's colour along the bottom of the body. It is
  cheap with §3.1's gradient, and optional.

**Risk:** medium for the shadow. README describes Casita as *floating* in both the voice skin and the screensaver, and
a shadow implies a ground. Try it in the voice skin (paper backdrop) first, and in the screensaver only very faintly,
or not at all in the night sky. Low risk for the bounce. **Gain:** medium to high, especially for hops, the somersault
and the skateboard.

### 3.4 Colour scripting: the house lit by its sky

**Source.** Pixar in a Box, *The art of lighting*: a colour script is made for the whole film first, then individual
scenes are lit from it ("Master lighting", above) [checked]. The storytelling unit's "Color" lesson shows colour used
for mood and emotion across a film [checked: <https://www.khanacademy.org/partner-content/hass-storytelling/storytelling-pixar-in-a-box/ah-piab-visual-language/v/color-visual>].
Pixar in a Box "Activity 1: Seeing light and color" has students watch a white ball take on the colours around it
[checked: <https://www.khanacademy.org/computing/pixar/art-of-lighting/introduction-to-virtual-lighting/a/exercise-1-seeing-light>].

**Casita today.** The screensaver already has a colour script, by the sun's elevation (`SkyGradient.java:54-71`):
night, nautical twilight, dawn or dusk in rose or ember, sunrise or sunset in peach or orange, golden hour, day, noon.
The house ignores it. The moon already uses the sky's colour at its height for its cut (`ShowScene.java:41`), so the
pattern of reading `sky.colorAt(...)` for a figure is in the code.

**Proposal** (`render/ShowScene.java:47-49` and `render/CasitaRenderer.java`, plus a new small class, say
`HouseLight`, holding the rim, shade and bounce colours for a sky): pass the sky's colours at the house's height to the
house, and tint the *shading layers* (rim, shadow side, bounce) toward them. Do not tint the base colour, or only by a
few percent at most, so the user's colour stays the user's colour. For example: a warm rim at sunset, a cool, dim rim at
night, a grey, soft rim (or none) in overcast. It needs no new state: it is a pure function of `SunPosition` and
`WeatherLook`, like the sky. The voice skin keeps a neutral light (it has no sky), so the voice skin and the
screensaver match at noon.

**Risk:** low if limited to the shading layers. **Gain:** high in the screensaver: it is the step from "a sticker on a
sky" to "a character in a place".

### 3.5 Shape language

**Source.** Pixar in a Box, *The art of storytelling*, "Visual language" covers line and shape as carriers of meaning
[checked as a lesson that exists; its content on shape was not visible in the index text, so no claim is made about
what it says].

**Casita today.** A pentagon with soft corners: stable and friendly. It is the trademark of the original.

**Proposal.** None. Do not round it further and do not add features to it (windows, door, chimney): they would make
it a different house.

---

## 4. House as character: what *Encanto* shows, as qualities only

Disney's *Encanto* has a house that is a character. It is referenced here **only** for the quality of
expressiveness, not its design. According to production coverage, the filmmakers kept "truth in materials": only
attached parts move, tiles flip and shutters open to show emotion, metal does not bend unless hinged [secondary: Laughing
Place, "Meet Casita, the Anthropomorphic House from Disney's Encanto", 2021; the SIGGRAPH 2022 talk "'Encanto':
Creating a Magical Place" (Kersavage) was located but its content could not be read].

The transferable *principle* is a rule of consistency: decide what the house is made of and let it move only in ways
that material can. For Casita, which is soft (it squashes) and has a face, that argues for keeping all expression in
the body's squash, lean and face, as now. It argues against adding hinged doors, shutters, tiles or windows, which would
copy the *Encanto* vocabulary and break the original design anyway.

---

## 5. What must not change (the original look)

Derived from the code and the current images:

1. **The silhouette:** one convex, rounded pentagon, `CasitaGeometry.HOUSE` with its corner cuts, as tall as wide less a
   little. No windows, doors, chimney, outline stroke or extra parts. The roof-drag idea (§2.3) may bend it in motion
   only, and it must return to this exact shape at rest.
2. **The proportions of the face:** two eyes at ±0.219, y 0.056, radius 0.069; the mouth at y 0.1875; the stroke width
   0.05 (`CasitaGeometry.java:16-20`).
3. **The eyes:** solid off-white dots (`FEATURE_COLOR` `0xFFF2F4F9`), no pupils, irises, catchlights or lashes. The
   closed-eye bars, the "^ ^" arches and the one-eyed wink.
4. **The mouth shapes:** the stroked smile, the soft smile, the open half-disc, "hmm" and the frown.
5. **The colour is the user's:** `DEFAULT_BODY_COLOR` `0xFF18BCF2` (the ESP32-S3-Box blue) and any picked colour must
   read, at a glance, as that colour. Shading derives from it and stays within a few percent; the grey while asleep
   (`SLEEPING_BODY_COLOR`) stays.
6. **Flat accents in their colours:** sound waves, bubbles, z's, notes, hearts, gold sparkles and the rest.
7. **The staging:** the figure centred and as large as `FigureFit` allows, everything inside `FIGURE_WIDTH` ×
   `FIGURE_HEIGHT` (only the notes rise a hair above it), the sun and moon top right.
8. **The acts, their order, timings and README wording:** the durations and descriptions in README.md and the manifest
   (for example the 450 ms hop, the blink every 2.5 to 6 s, the 15 acts). Changes in §2 refine the curves inside
   those durations; if a duration changes, README and manifest must follow (CLAUDE.md, "Docs describe behaviour in
   numbers").
9. **The icon and the skin thumbnail:** `assets/icon.png` and `assets/skin.webp` are generated by `render_preview.py`.
   Any shading change shows up there too. Check it at 128 px, where a gradient or rim can turn into mush.
10. **The constraints:** Java 8, drawing only through `Painter`, deterministic rendering (all of the above are pure
    functions of the pose, the clock and the sun), and a light per-frame cost on a wall tablet.

---

## 6. Shortlist: biggest gain for least identity risk first

| # | Change | Where | Gain | Identity risk | New `Painter` work |
| --- | --- | --- | --- | --- | --- |
| 1 | **Squash and stretch that keep the area and stretch on speed**, with crouch released into stretch (§2.1) | `animation/Hop.java`, own squashes in `FlipAct`, `HiccupAct`, `SkateRide`, `DanceMove` | High | Very low | None |
| 2 | **Overlapping action through per-channel smoothing**: eyes lead, body follows, mass and colour settle last (§2.3) | `animation/PoseSmoother.java` | Medium-high | None | None |
| 3 | **Saccadic gaze and asymmetric blinks** (§2.8) | `animation/IdleGesture.java`, `ListeningGesture.java`, `Blinker.java` | High | None | None |
| 4 | **Thin rim light on the lit (top-right) side**, using the scaled-copy "cut" trick (§3.2) | `render/CasitaRenderer.java`, a small `HouseLight` | High (screensaver) | Low | None (three existing calls) |
| 5 | **Rim and shade tinted by the sky's colour script**, base colour untouched (§3.4) | `render/ShowScene.java`, `CasitaRenderer.java`, `HouseLight` | High (screensaver) | Low | None for the rim; §3.1 for shade |
| 6 | **Subtle body gradient** (±8 %), derived from the body colour (§3.1) | `render/CasitaRenderer.java`, `CasitaStyle.java` | High | Medium | `fillOutlineGradient` (Android `LinearGradient` + `drawPath`; Java2D `GradientPaint`) |
| 7 | **Soft contact shadow** that shrinks with height, voice skin first (§3.3) | `render/CasitaRenderer.java` | Medium-high | Medium (Casita "floats") | None (stacked `fillOval`s); nicer with a radial gradient |
| 8 | **Small anticipations** for Wow and the speaking nod; **face asymmetries** (§2.2, §2.7) | `WowAct.java`, `Nod.java`, `FaceRenderer.java` | Small-medium | Low | None |
| 9 | **Roof drag** on fast leans and landings (§2.3) | `BodyFrame`, `CasitaRenderer`, `Painter` | High | Medium | `skew`, or a per-frame outline route |

Items 1 to 3 change only motion and could ship together as one "animation polish" release. Items 4 and 5 are the
cheapest way to make the screensaver look "lit". Item 6 is the most visible step toward a rendered look, and the one
to judge carefully with `/preview compare` at icon, docked and full-screen sizes.

How each would be checked: `python3 tools/test.py` (a new `HopTest` for the area rule, and extent tests for rim and
shadow staying inside the figure's room), then `/preview compare` against `origin/main` for every picture. Any change
that makes the house look different is user-visible and needs a version bump; README text needs to change only where a
number or a description changes.

---

## 7. Decisions (December 2026)

Settled with the maintainer after this note was written.

**Shipped in 3.4.2 (motion only):** items 1 to 3: squash and stretch that keep the area and stretch on speed;
overlapping action through per-part easing rates; a resting, darting gaze (`Glance`) and a blink that shuts in 55 ms
and opens in 105 ms, sometimes twice. **Added afterwards (item 8, in part):** a forward dip before Wow's gasp and a
small lift before each speaking nod.

**Not doing:**
- Face asymmetries (§2.7): the matching dot eyes are part of the identity.
- Darting eyes while listening, and blinks tied to gaze jumps (§2.8): steady eyes while listening read as attentive.
- The contact shadow and bounce (§3.3): Casita floats, and a shadow implies a floor.
- Checking the claims listed in §8: changes are judged by the preview pictures, not by quotations.

**The lit look, 3.5.0, built in three steps, each approved from before/after previews before the next.** The terms
**soft light**, **rim**, **shading** and **roof drag** are defined in `GLOSSARY.md`.
1. **Rim** (§3.2, §3.4), built and approved:
   - 0.02 house widths where the edge faces the light squarely, tapering to nothing as the edge turns away, so the
     far slope, the far wall and (for a light from above) the floor stay flat.
   - Drawn as a crescent laid over the body fill, not with the cut trick: one crescent per whole degree of light
     direction in the body, built the first time it is needed, so Android's path cache, which works on whole
     outlines, keeps working. The silhouette stays exact because the crescent lies inside it.
   - Direction: in the screensaver from the sun by day and the moon by night, blended through twilight (top right
     when high, from the lower right when the sun is low). The voice skin has a fixed, warm white light from the top
     right.
   - Colour: warm white by day, warmer and more the low sky's colour below 15° of sun, a pale cool moonlight at
     about two thirds the strength by night, softer, greyer and fainter under dense clouds, fog and rain, bright
     white for the length of a lightning flash, and lit the same way while asleep. The rim is the body colour mixed
     toward the light's; the house's own colour is never tinted.
   - A "Soft light" setting, on by default, turns all of the soft light (rim and shading) off in the voice skin and
     the screensaver.
2. **Shading** (§3.1): one new `Painter` method that fills an outline with a gradient in any direction.
   - The lit side is the body colour mixed 8 % toward white, the far side 8 % toward the legs' deep shadow, so it
     works for any colour a user picks; the sleeping grey is shaded too.
   - It runs along the rim's light direction, across the whole house, and leans with it. Its strength follows the
     light's: the full 8 % on a clear day, about two thirds at night, flatter under clouds, never more than 8 %.
3. **Roof drag** (§2.3):
   - The roof tip follows the body's motion through a spring, with no per-act keyframes: it lags sideways by how
     fast the house leans or moves sideways (so the moonwalk slide, the skate ride and step-aside get it too) and dips
     when the roof stops sharply on its way down (a landing, or the end of a squash), settling in about 150 ms.
   - It is capped at 0.03 house widths and returns to the exact rest shape. The eaves, walls and face never move.
   - What hangs on the roof moves with the tip: steam, the light bulb, the thought bubbles and the glints. The music
     notes, hearts and the sweat drop stay put; they float off or run down the wall.
   - Only the roof-tip point moves, in steps of 0.0025 house widths (about 1.5 px on a large screen), so Android's
     path cache keeps working; the rim's crescent is rebuilt from the dragged outline, one per light direction and
     roof step, built the first time it is needed.
   - It is motion, so the Gestures switch turns it off in the voice skin; the screensaver always has it, with no new
     setting. Soft light does not affect it.
   - Approved from before/after frame strips of a fast lean in a dance and a flip landing (about 8 frames each at
     30 fps) and the regenerated README GIFs.
   - All three steps go in one branch and one pull request for 3.5.0.

The app icon stays flat; the skin's thumbnail shows the lit look.

## 8. Claims I could not check against a primary source

- The exact sentences quoted or paraphrased from Lasseter 1987 on slow in/out, arcs, timing, exaggeration, staging
  ("completely and unmistakably clear"), secondary action and appeal ("charm, pleasing design, simplicity,
  communication, and magnetism"), and his bouncing-ball figure with stretch on speed and round at the apex: recalled,
  not re-read (the PDF hosts were blocked). The volume rule and the flour sack were seen in indexed text of a copy.
- "The eyes often lead the head": found only in University of Washington lecture slides, not in Lasseter's text.
- Thomas & Johnston on "twins", "drag" and "solid drawing": the book is not online. "Twins" is attributed to it only by
  Wikipedia.
- The *Toy Story 5* talk's "ambient plus directional rim light": only in the search engine's summary of the PDF, not in
  the visible abstract.
- The RenderMan article's rim-light sentence: only in the search engine's summary of a mirror page.
- The *GPU Gems* "shadows are probably the attributes that artists cheat most often": seen in index text of the chapter
  page, not read in context.
- Evinger et al. 1991 and 1994 on the blink's faster closing and its link to gaze shifts: recalled, not checked.
- *Encanto*'s "truth in materials", tiles and shutters: secondary (press coverage); the SIGGRAPH talk could not be read.
- Gould 1979: checked only through a summary and bibliography, not the magazine.

To check these, allow `www.evl.uic.edu` (Lasseter 1987 PDF), `graphics.pixar.com` and `research.pixar.com` (Pixar
library and the 2026 talk), `renderman.pixar.com` and `developer.nvidia.com` in the session's network settings, and
re-run the reading.
