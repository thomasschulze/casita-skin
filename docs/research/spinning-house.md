# A spin that reads as solid: draw the house as a block with a side, a roof slope and a blank back, not as a drawing squeezed to a sliver

Research notes, December 2026. The question, from the owner: how can Casita spin around its own upright axis so that it
looks like a solid, more realistic thing turning, and not like a flat card being turned? The section [What this means
for Casita](#what-this-means-for-casita) compares four ways to draw the spin, recommends one and ranks its steps.

This note builds on [animation-principles.md](animation-principles.md) (timing, overshoot),
[bending-body.md](bending-body.md) (deformation, Live2D's and other runtimes' deformers) and
[shading-and-lighting.md](shading-and-lighting.md) (how light meets a surface), and does not repeat them.

**Status.** The solid house is built for every spin (ADR 0033), which states the numbers in use, without the wind-up and the
overshoot this note proposes; its roof trails the turn and swings past the front. The text below describes the code before that. It has not been seen on a device.

## How this was researched, and how far to trust it

- **The code** was read at commit `3c4c36f` on `main`. Files are under `src/io/github/thomasschulze/casita/`.
- **Read in full** (*primary*): Troje and McAdam on the silhouette illusion [5].
- **Read in part** (*primary, in part*), the parts named in [Sources](#sources): the 2.5D cartoon models paper [4], the
  study of depth cues in a turning wire cube [6], Moho's tutorial manual [8], Live2D's tutorial on turning a face [7],
  Android's documentation [10][11][12] and the Android and Skia source [13][14][15].
- **Seen as a page image**: page 87 of Williams [1]. Its text is hand-lettered and the scan's OCR is unreadable.
- **Read as OCR text** (*primary, OCR*), passages found by searching a scan: *The Illusion of Life* [2], Stanchfield [3]
  and Blair [16].
- **Search result only**: the abstract of Kersten et al. on moving shadows [9]; their lab's demo page was read.
- **Not read**: Wallach and O'Connell's 1953 paper on the kinetic depth effect (HTTP 403), known here only through [5]
  and [6]; Toon Boom's lessons on head turns and rotating rigs (their pages redirect without end). Nothing rests on
  them.
- **Marks**: *Sourced* = the cited source says so. *Computed here* = from a throwaway program that uses Casita's own
  `CasitaGeometry`, `Shading` and `LightTint`. *Proposed* = a design value no source gives.

## Summary

1. **The card is what the code draws.** The whole picture, face and all, is scaled by cos of the angle. A solid's
   outline never gets narrower than its depth, its front slides sideways as it turns, and its back has no face.
2. **Animators name this fault.** If only the features move, they "slide around the head while the head remains static"
   [1]; flat color made Disney's characters look like "display cardboards" until a shaded "turning edge" was added [2].
3. **Overlap and tone say more than perspective.** In a turning wire cube, perspective explained about 1 % of which way
   people saw it turn, and brightness by nearness almost 50 % [6]. So a side in another tone is worth more than a
   perspective camera.
4. **Android's 3D camera does not help.** It turns a flat drawing into a flat drawing in perspective [11][14]. With a
   level camera and no perspective, each part of a turning house needs only the scaling and shifting `Painter` has.
5. **Recommended: the solid house**, 0.6 house widths deep. The first step, one darker side behind today's front and a
   back without a face, already takes the card away.

## Why it looks like a card today

- `SpinTurn.widthAt` gives cos(angle), held at ±0.06 near edge-on. `DanceMove.SPIN` and `MoonwalkRoute`'s `Spin`
  multiply it into `Pose.turnWidth`, and `Pose.drawnScaleX` is `scaleX · size · turnWidth`.
- `BodyFrame.enter` scales the canvas by `drawnScaleX`. The outline, the shading, the face, the disguise and the accents
  are all drawn inside it, so **everything** narrows alike, the music notes beside the house too.
- Past a quarter turn the scale is negative: at 180° the house shows its face again, mirrored. The real back never
  shows.
- `Shading` does follow the squeezed frame (`BodyFrame.angleInBody`), so its blend turns a little. The body's color does
  not change as it turns, and no edge appears inside the outline.
- `HouseShape.of` flips the bend for the mirrored side, and `PropLight.inBody` flips the light for the pixel sprites.
- The shoes are the exception. `Shoe` blends a side view into a toe-on view, so in the moonwalk solid shoes turn under a
  flat house.
- The spins are fast: 1250 ms in the dance party's spin (2.5 beats), 600 ms in the Moonwalk act (1.2 beats) and 400 ms
  in the dance party's moonwalk (0.8 beats).

## Findings

### 1. How animators turn a character

- **The form has to turn, not only the features.** Williams passes on Art Babbitt's lesson. A plain in-between of a side
  view and a front view "will look like the features slide around the head while the head remains static", so the middle
  position is displaced "to make it convincing" [1, p. 87].
- **Dip and blink.** On the same page: "we tend to lower our head on a turn", and the eyes will probably blink during it
  [1, p. 87]. The dance party's spin and the Moonwalk act already shut the eyes in the turn, the dance party's moonwalk
  does not; none dips, and the dance party's spin rises.
- **Overlap, size and foreshortening make depth.** Stanchfield teaches six rules of perspective, taken from Bruce
  McIntyre: surface, size, surface plus size, overlap, surface lines and foreshortening. For a turning head he has the
  ear grow as it comes nearer, change shape and follow an arc, "as if the ear were orbiting the outside of a sphere",
  for the greatest effect of depth [3, "Dimensional Drawing"].
- **A shaded turning edge cures cardboard.** Beside painted backgrounds, Disney's flat-colored cels "were beginning to
  look like display cardboards". A waxy crayon rubbed on the cel to darken the color meant that "a turning edge could be
  suggested" [2, about p. 276].
- **Very fast twirls are not drawn at all.** Blair replaces the legs with an animated blur in "a three or four drawing
  twirl" [16, p. 146].

### 2. How 2D tools turn a character

- **2.5D cartoon models.** Rivers, Igarashi and Durand give each drawn shape one point in 3D. The point is rotated and
  decides where the shape sits and what covers it, while the shape itself is blended in 2D between a few drawn views [4,
  §3]. They reject blending in 2D alone because the paths "curve, and strokes proceed along them at varying speed" and
  the order from front to back changes [4, §3]. The outline from behind is the mirrored outline from the front [4,
  §5.3]. Their limits matter here: edges *inside* a shape that merge with its outline as it turns are not supported, and
  sharp shapes blend badly [4, §6]. A gabled house has exactly such edges, so it is better computed than blended.
- **Live2D.** Each part of the face gets its own deformer "to create parallax", and every one is shaped "slightly
  thinner in the back and wider in the front" [7].
- **Moho.** Its manual says it is "difficult to rotate a head in 3D space" in 2D, and its example puts flat eyes and a
  flat mouth on a real 3D head [8, pp. 271–272]. The solid house below has the same split: a solid body with flat
  features on it.

### 3. What makes a turn read as depth

- **An outline alone is ambiguous.** The spinning dancer can be seen turning either way. As a silhouette it "lacks any
  cues from self-occlusion" [5]. *Inferred*: a front that visibly covers a side settles it.
- **Perspective is weak and tone is strong.** For a wire cube turning in perspective, the amount of perspective
  explained "about 1%" of the variance in the direction seen, and making near edges brighter almost 50 % [6,
  introduction, reporting Schwartz and Sperling 1983]. A wire cube is not a filled house, so this gives a ranking and
  not a number to copy.
- **A raised camera helps a little.** People tend to see an ambiguous figure from above, about 1.2 percentage points
  more often for each degree the camera is raised [5]. For Casita it would lift the back of the floor off the floor line
  that the legs and Pixelguy stand on. Not worth it.
- **Shadows tell where a thing is.** A ball's moving shadow changes the path it seems to take in depth [9]. The house
  has no shadow on the floor today (only the board has one), and one that spins with it would be a new thing in the
  scene.

### 4. The geometry

All *derived here*. The angle φ starts at 0 and the front swings to the right first, as today (`SpinTurn.sidewaysAt`).
Write c = cos φ and s = sin φ. A point `x` to the right and `z` toward the viewer on the resting house lands at

```
X = x · c + z · s        (its height does not change: level camera, no perspective)
```

- **A block** `w` wide and `d` deep is `w·|c| + d·|s|` wide on screen. It is never narrower than the smaller of the two,
  and widest, `√(w² + d²)`, at `atan(d / w)`.
- **What shows.** The front while c > 0, the back while c < 0. The left wall and the left roof slope while s > 0, the
  right ones while s < 0. Never both walls.
- **The roof.** Its ridge runs from front to back, so from the side the gable becomes a flat top `d` wide at the height
  of the roof's tip, above a line at the eaves.
- **The outline** is the convex hull of the front and the back outline, each squeezed by |c| and set `d·s` apart. It
  keeps their rounded corners, except near 90°, where it becomes a sharp rectangle unless the block is rounded in depth
  as well.
- **A soft body instead.** Let every level slice be an ellipse, `D` as deep as it is wide. Then the outline is exactly
  the resting outline scaled across by `√(c² + D²s²)`. A feature at `x = ½ sin t` lands at `½ (sin t · c + D cos t ·
  s)`, is scaled across by `c − D tan t · s`, and is hidden once that reaches 0.

### 5. What Android offers

- **`android.graphics.Camera`** computes a matrix for a rotation in 3D that is applied to a canvas [11]. The Skia code
  behind it projects one flat patch into one 3×3 matrix [14]. So one drawing stays a card, now in perspective, and still
  vanishes edge-on. It could carry the walls one by one, but without perspective a wall needs only a scale and a shift.
- **`Canvas.drawVertices`** is hardware accelerated only from API 29 [10]. On Android 7 the accelerated canvas ignores
  the call: "does not support drawVertices(); ignore" [13]. It also has no antialiasing [12]. Ruled out for
  `minAndroidSdk` 24.
- **Paths and gradients** work everywhere. The cost is known: each new or changed path gets a new texture mask, "which
  can be expensive" [10], and Android 7 keeps those textures by the path's generation ID [15]. The guide advises reusing
  one `Path` with `rewind` [10], which `CanvasPainter.changing` already does for the socks.
- **`Painter` needs nothing new.** `fillRoundedPolygonGradient` takes a shape that changes on every frame, and Java2D
  draws it for the previews.

## What this means for Casita

### The approaches side by side

The card, the soft body and the solid house, the last in its first step and in full, were drawn at eight angles with
Casita's real outline, tint and shading, and looked at.

| | Today's card | Soft body (`D` = 0.8) | **Solid house** (`d` = 0.6) | Card in perspective (not drawn) |
| --- | --- | --- | --- | --- |
| Look | a paper sign | a soft tent; the face slides round a body that hardly changes | plainly a house with walls and a roof | a paper sign in perspective |
| Risk | the complaint itself | Babbitt's "features slide around the head" [1]; nothing moves while the face is hidden | the pointed roof is flat for a moment at 90° and 270° | the complaint stays |
| Effort | none | medium: each feature needs its own place, width and hiding | medium: one new class for the shape, one transform for the face | medium, and a new `Painter` call |
| Fills for the body per frame | 1, kept outline | 1, kept outline | 2 in the first step, 3 in full, changing shapes | 1 |
| Bend, squash | works, with the flip in `HouseShape` | works, without the flip | works if the shape is turned first and bent after | works |
| Legs | hips at ±0.17·c | the same | the same, and the nearer leg should be drawn last | the same |
| Disguise, pixel Casita | squeezed with the body | the disguise would have to wrap | the disguise rides the front as the face does; pixel Casita has no side | squeezed |

No act today spins in the disguise or as pixel Casita, so neither has to be solved now.

What each shows, in house widths (*computed here*; the solid house with its rounding):

| Angle | Card | Soft body | Solid house |
| --- | --- | --- | --- |
| 0° | 1.00 wide, face | 1.00 wide, face | 1.00 wide, face; the resting picture |
| 45° | 0.71 wide, the whole face squeezed | 0.91 wide; right eye at 0.41, 43 % wide; left eye at 0.10, 99 % wide | 1.05 wide; front 0.71 of it, a little lighter; left wall and roof slope darker; eyes at 0.04 and 0.34, 71 % wide |
| 90° | 0.06 wide, a sliver with a face | 0.80 wide; right eye gone, left eye 40 % wide, mouth nearly gone | 0.60 wide; wall and roof slope only, no face |
| 135° | 0.71 wide, face mirrored | 0.91 wide, blank | 1.05 wide; the blank back in shade, the left side lit |
| 180° | 1.00 wide, face mirrored | 1.00 wide, blank | 1.00 wide, blank back |

The second half mirrors the outline, with the light still from the right: at 315° the front is in shade.

### Recommendation

**Draw the solid house.** It alone changes the form of its outline, shows edges that sweep across it and has parts that
cover each other, and it alone looks like a *house* turning. The soft body is cheaper to paint and keeps the pointed
roof, so it is the fallback if the owner finds the side view too much like a box. The camera's perspective is not worth
its cost.

The steps, by what they show for their effort:

1. **A side and a back (most of the gain).** `Pose` gets `turn`, an angle in degrees, in place of `turnWidth`: the sign
   of sin φ is needed, and a width does not hold it. Draw the block's outline in one darker tone, then the resting
   outline squeezed by |c| and shifted by ±`d/2`·s over it, with the face only while c > 0. The music notes stop
   narrowing, as the turn is no longer part of `drawnScaleX`.
2. **Light on each part.** Front, wall and roof slope each get a tone by which way they face, so the front darkens as it
   turns from the light.
3. **Rounding in depth**, so the side view is a soft loaf and not a rectangle.
4. **Timing**: a wind-up, a small overshoot and a settle in the dance party's spin.
5. **The nearer leg on top**: while s > 0 the leg that starts on the left is the nearer one.

### Numbers and formulas

From `CasitaGeometry`: `HALF_WIDTH` 0.5, `EAVE_Y` 0.0125, `ROOF_TIP_Y` −0.4875, `FLOOR_Y` 0.4875, `EYE_X` 0.219,
`EYE_RADIUS` 0.069. *Proposed*: depth `d` = 0.6, rounding `r` = 0.09 (the largest of `CORNER_CUTS`).

**The outline.** The hull of copies of the resting outline at depths ±z, each scaled by k about the house's middle, then
turned:

```
u = 0 … 1 in four copies:   z = d/2 − r·(1 − u),   k = 1 − 2r·(1 − √(1 − u²))
point (x, y) of a copy  →   (x·k·c ± z·s,  y·k)
```

**The front (or back)** is the hull of the copies from `d/2 − r·|c|` to `d/2` on its side. At 0° that is the resting
outline, and at 90° it has shrunk to nothing, so it leaves without a jump.

**The face** keeps its resting places on the front: shift by `(d/2 − r·c/2)·s`, then scale across by c. That shift
matters. With a fixed `d/2 − r/2` the eye hung 0.045 over the wall just before 90°.

**The tones.** For a part whose outward side points `yaw` degrees to the right of the viewer, with the light `a` degrees
to the right: `facing = max(0, cos(yaw − a)) − cos a`. That is 0 for the front at rest, so the resting color stays. The
yaw is φ for the front, φ − 180° for the back, φ − 90° for the left wall and φ + 90° for the right one. The pictures
used a = 40°; `60° · towardX` gives 37° for `HouseLight.TOP_RIGHT` and follows the sun. They mix up to 5 % toward white
and about 45 % toward a shade of the body's own color, and the roof slope takes 0.55 of its wall's `facing` plus 0.1.
Scale all of it by `Shading.depth(light) / Shading.DEPTH`, so it fades at night as the shading does.

**The bend.** Turn first, bend after: send the turned points through `BentAxis`, whose bend is meant on screen. The flip
in `HouseShape.of` then goes away. Each feature enters its frame at its turned place and is scaled by c inside it.

**Timing** (*proposed*) for `DanceMove.SPIN`, with `Easing.keyed`, as the act may overshoot (ADR 0004):

| Beat | 0.4 | 0.9 | 3.1 | 3.5 |
| --- | --- | --- | --- | --- |
| Angle | 0° | −15° | 366° | 360° |

It stays inside the time in which the move is at full strength (0.4 to 3.6 beats). The face is hidden for about 360 ms,
against 435 ms with the same solid on today's timing. A dip of about 0.02 in the wind-up would follow Williams [1]. The
moonwalk's spins stay as they are at first, as they sit between glides without room for a wind-up.

**Speed** (*computed here*), the fastest frame:

| Spin | Turn per frame at 60 / 30 fps | Width change per frame at 60 fps: card → solid |
| --- | --- | --- |
| Dance party, today's timing | 7° / 14° | 0.11 → 0.08 |
| Dance party, proposed timing | 9° / 17° | – → 0.11 |
| Moonwalk act | 15° / 30° | 0.23 → 0.17 |
| Dance party's moonwalk | 22° / 45° | 0.35 → 0.25 |

In the last one the solid may pass too fast to be read; one beat instead of 0.8 would help if the route can spare it.

**Cost.** Three gradient fills in place of one, of up to 0.85 square house widths against 0.72 at rest, for at most
1.6 s at a time. Building both hulls took about 25 µs a frame on a PC, in unoptimized code that allocates; the real
class should reuse its arrays. What three changing paths cost on a tablet was not measured.

### What a test can check

- **Never a sliver**: at every angle the outline is at least 0.6 and at most 1.11 wide (computed: 0.600 to 1.101).
  Without the rounding the width equals `|c| + d·|s|` to a millionth, and is at most 1.167.
- **Planted**: the floor and the roof's tip keep their heights at every angle (computed: no drift).
- **At rest nothing changes**: at 0° and 360° the renderer takes today's path, with the same painter calls. The
  throwaway drawing, which did not, differed in at most 5 pixels by one level.
- **No jump**: from one 0.05° step to the next the front's area changes by less than 0.001 square house widths (computed
  0.0006), also across 90°. The tones should be held the same way (not computed).
- **The face stays on the front**: while c > 0 both eyes lie inside the front's edges, and while c ≤ 0 no fill in the
  feature color is made.
- **Direction**: just after the start both eyes have moved to the right, and the wall shows on the left.
- **Room**: `CasitaRendererTest.actsThatLeaveTheFloorStayInsideTheFigure` and `theNotesKeepClearOfTheHouse` still pass;
  the house reaches 0.55 to either side, and the figure has 0.85.
- **Changed on purpose**: `ShowAnimatorTest` asks for a width below 0 and below 0.2 in the spins, `ActAreaTest`,
  `PoseTest`, `HouseShapeTest`, `WallBulgeTest`, `ShadingTest`, `PropLightTest` and `BodyTrailTest` set or read
  `turnWidth`.

### Decisions it touches

- **ADR 0016** is rewritten: the turn becomes an angle and leaves `drawnScaleX`. `Legs.hipX`, which reads `drawnScaleX`,
  needs the cosine by itself, and so does `MoonwalkRoute`, which fades its lean by the width.
- **ADR 0003** names `turnWidth`. The drawn area still changes in a spin, as it does today, apart from the squash.
- **ADR 0006** states where the features sit on the bend; it gains the order "turn, then bend". **ADR 0007** is
  untouched, if the hull is made from the bowed outline.
- **ADR 0008 and 0009**: a darker wall is new shading on the body, but not a rim, as it is a part of its own. The golden
  sheen (ADR 0011) needs a rule: only on parts that face the sun.
- **ADR 0004** already allows the overshoot. **ADR 0020**: the body trail does not feel a turn today, and need not.
- **ADR 0027 and 0028** would need a line that neither pixel sprite spins.
- **ADR 0021, 0022, 0024 and 0025** keep their decisions. The notes no longer narrow.
- `docs/screensaver.md` says the dance party's spin goes "until it is only a sliver", and `docs/animation.md` and
  `GLOSSARY.md` have no word yet for the house's side or back.

## Options considered

- **Only raise the smallest width**, say from 0.06 to 0.6. One line of code, but the face still squeezes and mirrors: a
  thicker card.
- **A full 3D model** with a depth buffer. Far more than a block with five visible parts needs, and outside `Painter`.
- **Blended drawings from several views**, as in 2.5D models [4]. Useful for organic shapes; a gabled block is exact in
  a few lines.
- **A smear on the fast spins** [16]. Smears were dropped once (ADR 0020). Try the solid first.

## Open questions

1. **Does it read in motion**, at 400 to 600 ms and 30 frames a second, on the wall tablet? Everything here was judged
   on still pictures.
2. **Is the depth right?** 0.6 is a guess by eye; 0.7 looked heavier. Is the flat-topped side view still Casita?
3. **What is on the back?** Blank is honest and calm, but a small back door or window would show the turn while the face
   is away. That is the owner's choice.
4. **Do three changing paths a frame stay smooth on Android 7?** Measure before adding steps 2 and 3.
5. **Eyes open or shut?** Open eyes make the turn easier to follow in the pictures; the dance party's spin and the
   Moonwalk act shut them now.
6. **The wind-up's contrast.** Turned 15° to the left, the lit wall is nearly the front's color and the edge is faint.
7. **Low sun and night.** The tones were tried only under the voice skin's daylight.

## Sources

Pages of scanned books are good to about one page unless stated. Types as in the neighbouring notes.

1. Williams, Richard. *The Animator's Survival Kit.* London: Faber and Faber. P. 87, seen as a page image of a scan on
   the Internet Archive, <https://archive.org/details/TheAnimatorsSurvivalKitRichardWilliams>. **Primary (page image).**
2. Thomas, Frank, and Ollie Johnston. *Disney Animation: The Illusion of Life.* New York: Abbeville Press, 1981. The
   passage on self-ink lines and the blend, about p. 276 (±3, worked out from the OCR).
   <https://archive.org/details/TheIllusionOfLifeDisneyAnimation>. **Primary (OCR)**, that passage; obvious OCR errors
   in the quotes corrected.
3. Stanchfield, Walt, ed. Don Hahn. *Drawn to Life*, volume 1. Focal Press. Chapter "Dimensional Drawing".
   <https://archive.org/details/drawn-to-life-20-golden-years-of-disney-master-classes-hahn-don-stanchfield-walt>.
   **Primary (OCR)**, that chapter in excerpts.
4. Rivers, Alec, Takeo Igarashi, and Frédo Durand. "2.5D Cartoon Models." *ACM Transactions on Graphics* 29(4), 2010,
   article 59. <https://www-ui.is.s.u-tokyo.ac.jp/~takeo/papers/alec_siggraph2010_cartoon.pdf>. **Primary (in part)**:
   §§1–6 and the results; the rest skimmed.
5. Troje, Nikolaus F., and Matthew McAdam. "The viewing-from-above bias and the silhouette illusion." *i-Perception* 1,
   2010, pp. 143–148. <https://doi.org/10.1068/i0408>. **Primary (full text).**
6. Dosher, Barbara Anne, George Sperling, and Stephen A. Wurst. "Tradeoffs between stereopsis and proximity luminance
   covariance as determinants of perceived 3D structure." *Vision Research* 26(6), 1986, pp. 973–990.
   <https://sites.socsci.uci.edu/~maplab/webdocs/DosherSperlWurst1986.pdf>. **Primary (in part)**: the abstract and part
   of the introduction, whose percentages report Schwartz and Sperling 1983, which was not read.
7. Live2D Inc. Cubism Editor Tutorials, "5. Adding XY Facial Movement".
   <https://docs.live2d.com/en/cubism-editor-tutorials/xy/>. **Primary (in part)**: the steps for Angle X.
8. Lost Marble. *Moho 13.5 Tutorial Manual*, "Using 3D Models in a Face", pp. 271–272.
   <https://lostmarble.com/manual/13.5/Moho%20Tutorial%20Manual.pdf>. **Primary (in part)**: that tutorial's opening.
9. Kersten, Daniel, Pascal Mamassian, and David C. Knill. "Moving cast shadows induce apparent motion in depth."
   *Perception* 26(2), 1997, pp. 171–192, <https://doi.org/10.1068/p260171>. **Primary (abstract, from a search
   result)**; the lab's demo page, <https://kerstenlab.psych.umn.edu/demos/shadows>, was read.
10. Android Developers. "Hardware acceleration": the table of supported operations and the tips.
    <https://developer.android.com/topic/performance/hardware-accel>. **Primary (in part).**
11. Android Developers. `android.graphics.Camera`: `getMatrix`, `rotateY`, `setLocation`.
    <https://developer.android.com/reference/android/graphics/Camera>. **Primary (in part).**
12. Android Developers. `android.graphics.Canvas`: `drawVertices`.
    <https://developer.android.com/reference/android/graphics/Canvas>. **Primary (in part).**
13. Android Open Source Project, branch `nougat-release`, `libs/hwui/DisplayListCanvas.h` and `RecordingCanvas.h`.
    <https://github.com/aosp-mirror/platform_frameworks_base>. **Primary** (code, the lines on `drawVertices`).
14. Skia, branch `chrome/m53`, `src/utils/SkCamera.cpp`, `patchToMatrix`; Android's
    `core/jni/android/graphics/Camera.cpp` (`nougat-release`) wraps its `Sk3DView`. <https://github.com/google/skia>.
    **Primary** (code, in part).
15. Android Open Source Project, branch `nougat-release`, `libs/hwui/PathCache.cpp`. **Primary** (code, in part).
16. Blair, Preston. *Cartoon Animation.* Walter Foster. "Fast Action – Impact – Speed", p. 146.
    <https://archive.org/details/cartoon-animation-by-preston-blair>. **Primary (OCR)**, that passage.
