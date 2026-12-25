# A body that bends: giving Casita a drawn character's freedom, and building it in code

Research notes, December 2026. The question: how can a character drawn in code as a rigid shape (Casita: walls, a
pointed roof and a face) get a hand-drawn character's freedom to bend everywhere? That means a deformable body, walls
and a roof that curve, a curved line of action through the whole body, smears and stretch on fast motion, rubber-hose
flexibility and secondary jiggle. It should also move more overall and still stay appealing and readable. The last
section, [Implications for Casita](#implications-for-casita), ranks a concrete design for `animation/` and `render/`.

**Status.** The code builds items 1, 3, 4 and 6 of the implications: a constant-curvature bend capped at 20°
rather than 30°, the gestures' and acts' leans split into tilt and bend, walls that bow on a squash, and an idle bend
sway (ADRs 0006 and 0007). What hangs on the roof rides the bend at its own place. Item 2 is built as `BodyTrail`, and
the curvature profile of item 1 as an angle of its own, `Pose.counterBend` (ADR 0020). Item 7 is built too (ADR 0021).
Item 5, the smears, was dropped. The proposals start from the code just after version 3.5.1, whose house did not bend yet
but which already had the first changes of [E], such as the held landing squash (ADRs 0001 to 0005). They name its
classes: `RoofDrag` has since become `BodyTrail` and `RoofDip` (ADR 0020), and `RimLight` is gone (ADR 0009).

This note builds on [animation-principles.md](animation-principles.md), cited here as [E]. [E] covers timing,
anticipation, overshoot, springs, blinks and gaze for a house that only tilts, slides and scales. This note does not
repeat that. It covers what [E] left out: the outline itself changing shape.

## How this was researched, and how far to trust it

- **Network.** This session could reach GitHub (through `git clone` and raw.githubusercontent.com) and gitlab.com. It
  could not reach the hosts it tried for the papers and gists: HAL (hal.science, inria.hal.science), CORE and gist
  hosting. The session's proxy also reported dl.acm.org, graphics.pixar.com and archive.org as not allowed. Web
  search was available, so it returned excerpts of those pages.
- **What was read in full** (*primary*): the source code of the animation runtimes. That is Esoteric Software's Spine
  runtimes (branch 4.2), Rive's C++ runtime, DragonBonesJS, Live2D's Cubism Native Framework and Samples, Airbnb's
  Lottie feature table and lottie-android, and Inkscape's Bend Path and Lattice Deformation 2 path effects. It also
  includes two sets of first-party docs kept in git: the libigl tutorial (the library of Jacobson et al.) and Godot's
  2D skeleton tutorial.
- **A second pass, later in December 2026, went for the papers' full texts** on the publishers' and labs' own hosts,
  and none of this note's papers opened:
  - **dl.acm.org** answered every one (Igarashi et al., Sederberg and Parry, Hsu et al., Guay et al. 2013 and 2015,
    SMEAR, Chenney et al.) with a "Just a moment..." bot check (HTTP 403). It was not worked around.
  - **graphics.pixar.com** now redirects to www.pixar.com's "Technology Libraries" page, which sends readers to
    research.pixar.com, a host this session's network does not allow; wiggly splines [21] stayed at the abstract.
  - One source read in full in [E]'s second pass bears on this note: Perlin and Goldberg's *Improv* [28], from
    Perlin's NYU pages. It is cited in §5.
- **What was read only as search excerpts** (*primary (excerpts)* or *primary (record)*): the papers, the Live2D
  editor manual and the Android graphics docs. No quote from them is given unless an excerpt reproduced the wording.
  No page numbers are given.
- **Numbers marked "computed here"** come from two scratch scripts. They rebuild Casita's outline from
  `CasitaGeometry` (the five corners, `CORNER_CUTS`, eight points per corner and edges sampled every 0.02, which gives
  171 points) and apply the deformations described below. No code in the repository was changed.
- Each source in [Sources](#sources) is marked *primary (full text)*, *primary*, *primary (excerpts)*, *primary
  (record)*, *secondary* or *not verified*. No claim from the first pass was contradicted by a full text, because no
  paper behind one could be opened; the markings stay as they were.

## Summary

1. **Bending is what makes a drawn body read as alive and soft.** Animators pose a character along one *line of
   action*, a C curve, an S curve or (for stability) a straight line [25][16]. The squash side curves and the stretch
   side runs straight [25]. Rubber-hose animation made whole limbs into flowing curves with no joints [22]. Casita
   3.5.1 could only *tip*: `BodyFrame.enter` rotated the whole house about the middle of its floor, so the floor tilted
   with the roof. A hand-drawn house would keep its floor planted and curve its body.
2. **The cheapest bend that keeps the volume is a closed-form map along an arc-length spine.** A point that sits
   `x` across and `h` up goes to `spine(h) + x · normal(h)`. This is the formula behind Inkscape's Bend Path [11] and
   Hsu's skeletal strokes [15]. Spine's path constraint measures its curve by arc length too [3]. As long as the
   spine is parameterized by arc length and the body is symmetric about it, the area stays **exactly** the same for
   any curvature. Numerically the change is under 3·10⁻⁵ at a 45° bend on Casita's outline. A naive Bézier spine
   gains 1.7 % of area by a tip shift of 0.2 house widths (computed here).
3. **Runtimes evaluate deformation cheaply in closed form.** Spine and Rive skin vertices with a weighted sum of bone
   matrices, which is linear blend skinning [4][5][12]. DragonBones and Live2D warp parts through a grid of
   piecewise-affine or interpolated cells [6][8]. Lottie interpolates shapes vertex by vertex [10]. None of them
   solves an as-rigid-as-possible system at runtime. ARAP needs a precomputed linear system and an iterative
   local/global solve [12][13], which is far more than a ten-segment house needs.
4. **Rigid features ride the deformation as local frames.** Live2D nests a rotation deformer inside a warp deformer
   so that the child moves and turns rather than distorts [8]. DragonBones gives each child of a `Surface` the affine
   transform of the grid triangle it sits in [6]. Hsu's skeletal strokes bend a picture "while conservating the
   aspect ratio of selected features" [15]. For Casita, the eyes, the mouth and the accents should be drawn in a frame
   that is translated and turned to where the bent body carries them, never warped.
5. **Secondary jiggle is a spring layer with a fixed step.** Spine's physics constraint steps a damped spring at a
   fixed `1/60` s by default and keeps the leftover time. Its damping is a per-1/60 s factor, `pow(damping, 60·step)`,
   which keeps it independent of frame rate. It also caps how much motion a frame may inject [2]. Live2D's physics
   does the same and interpolates between the last two steps [7]. Pixar's wiggly splines get overlap by
   phase-shifting one oscillation along the body [21].
6. **Smears are an elongation along the path of motion for a frame or two.** Classic shorts drew bursts of speed as
   one or two smeared frames between extremes [23]. SMEAR (SIGGRAPH 2024) computes per-part *motion offsets*, how far
   each part leads or trails, and stylizes them into elongated in-betweens, multiple in-betweens and motion lines
   [18]. Chenney et al. drive squash and stretch from velocity and collisions [20].
7. **"More motion" means more channels, each small, on clocks that never line up.** Live2D's sample model breathes
   through five sine layers with periods of 3.2345, 3.5345, 5.5345, 6.5345 and 15.5345 s. The body angle is the
   slowest and smallest at 4, against 8 to 15 for the head angles [7].

## 1. Why bending reads as alive

- **The line of action.** Preston Blair's *Cartoon Animation* has a section on the line of action. A scanned copy,
  seen only in an excerpt, tells the reader to draw a "line of action" through the figure to set its attitude or
  action [25]. Guay, Cani and Ronfard begin from the same practice: the line of action is a tool cartoonists use to
  quickly set and refine a character's overall pose. They give it a mathematical definition and match a 3D
  character's body to a single drawn curve [16]. Their later *space-time sketching* turns one stroke drawn over time
  into a *dynamic line of action* that drives the motion. Its closed-form matching of the skeleton to the line allows
  squash and stretch along it [17]. So in the authors' own framing, squash and stretch happens *along a curved axis*,
  not only along fixed x and y.
- **C, S and straight.** Figure-drawing courses limit the line of action to a C curve, an S curve or a straight line.
  A curved line gives a pose more force than a straight one, a straight line reads as no action, a C suits a body
  braced to act and an S reads as fluid and bouncy [25]. These are secondary teaching sources. Guay et al.'s slides
  appear to mention C- and S-shaped curves, but the excerpt was garbled, so that is **not verified** for [16].
- **Stretch side straight, squash side curved.** The same teaching marks the stretch side of a torso or limb with a
  straight line and the squash side with a curved one [25]. For a house, that means a wall on the inside of a bend
  bows or crowds, and the wall on the outside runs long and smooth.
- **Rubber hose.** In the 1920s–30s American cartoons drew limbs as simple flowing curves without hinged elbows or
  wrists. The style is credited to Bill Nolan's redesign of Felix the Cat, began as a time-saver, and lasted at
  Fleischer until about 1940 [22] (secondary). The point for Casita is that a character with *no* joints can still
  bend everywhere, and that this reads as cartoon flexibility rather than as a broken rigid body.
- **The flour sack.** Animation courses teach weight and emotion with a featureless flour sack. Because it has no face
  or limbs, the whole expression has to come from how the body bends, squashes and drapes. Several course pages say
  *The Illusion of Life* treats it [24] (secondary; the book was not read). Casita is closer to a flour sack than to
  a figure with limbs, so the sack is the right model: a body that slumps, arches and curls is most of what it can
  "say".
- **What Casita did in 3.5.1.** `BodyFrame.enter` translated to the floor's middle, rotated by `tilt`, scaled by
  `scaleX`, `scaleY` and drew the fixed outline. The only change to the outline was `RoofDrag`, which moved the roof's
  tip up to 0.03 house widths (`Pose.MAX_ROOF_DRAG`). [E] noted that Lasseter's Luxo Jr. carries anticipation,
  squash and follow-through through rigid rotations alone. That was Casita's style too. A bend is the step beyond
  Luxo, where the body itself carries the line of action.

## 2. Deformation techniques for a small 2D vector character

### 2.1 Bend along a curved spine (the line of action made literal)

- **The map.** Inkscape's Bend Path effect carries J.F. Barraud's description in a comment: re-parameterize the
  skeleton path B by arc length to get U(s), take the unit normal N(s), and deform each point by
  `(x, y) → U(x) + y·N(x)`, "we go for distance x along the path, and then for distance y along the normal" [11]. The
  code computes exactly that (`compose(uskeleton, x) + y * compose(n, x)`) and scales the width by a parameter [11].
- **Skeletal strokes.** Hsu, Lee and Wiseman describe a skeletal stroke as a way "to specify how to transform a
  predefined picture along a path", bending, shearing and twisting it "while conservating the aspect ratio of
  selected features" [15] (abstract excerpt). Their 1994 SIGGRAPH follow-up applied it to drawing and animation [15].
- **Arc length at runtime.** Spine's path constraint, which lays a chain of bones along a Bézier path, measures each
  cubic by forward differencing. It uses a coarse pass for total length and a finer 10-segment table for position by
  arc length. Its spacing modes are `length`, `fixed`, `percent` and `proportional`, and its rotate modes are
  `tangent`, `chain` and `chainScale` [3].
- **Why arc length matters for volume** (computed here). With the spine parameterized by arc length s and the
  curvature κ(s), the map `(x, s) → spine(s) + x·N(s)` has the Jacobian `1 − x·κ(s)`. Integrated over a cross-section
  that is symmetric about the spine, the `x·κ` term cancels, so the area is `width × length`, exactly as at rest, for
  *any* curvature profile (C or S). This holds as long as no point folds over, which needs |x|·κ < 1. For Casita's
  half-width of 0.5 that means a radius of curvature above 0.5 house widths, or a top angle below 112° for a
  constant-curvature bend. On the 171-point outline:

  | Bend (constant curvature, top tangent turned) | Area / rest | Roof tip moves sideways | Outline stays simple |
  | --- | --- | --- | --- |
  | 5° | 1.00000 | 0.040 | yes |
  | 10° | 1.00000 | 0.080 | yes |
  | 20° | 0.99999 | 0.159 | yes |
  | 30° | 0.99999 | 0.236 | yes |
  | 45° | 0.99997 | 0.345 | yes |
  | S curve, 10° at mid-height, upright top | 0.99999 | 0.113 | yes |

  The residue is the error of sampling the outline at points, not of the map. Two cheap alternatives lose this
  property. A quadratic Bézier spine evaluated at `t = h / height` (not by arc length) gains 0.4 %, 1.7 % and 3.8 % of
  area for tip shifts of 0.1, 0.2 and 0.3 house widths, because the spine grows longer than the body. A horizontal
  shear, `x += d·(h/H)²`, keeps the area exactly, but it does not turn the cross-sections. The body thins at right
  angles to its axis and the roof slopes distort unevenly. All figures computed here.
- **A bend is a lean that keeps its feet.** A constant-curvature bend leaves the floor row (s = 0) exactly where it
  was. A tilt of the same top angle moves the tip about twice as far, 0.975·sin θ against R(1 − cos θ) ≈ 0.975·θ/2
  (computed here). So a bend reads as a lean with the floor planted, which is the drawn-house look, and the legs'
  hips (`Legs.HIP_UP` under the floor) do not move.

### 2.2 Lattices, free-form deformation and warp deformers

- **FFD.** Sederberg and Parry's free-form deformation embeds a shape in a deformable volume, can be applied globally
  or locally with any degree of derivative continuity, and works for surfaces of any type [14] (abstract, via search;
  the Bernstein-lattice details were not seen in an excerpt). Inkscape's *Lattice Deformation 2* is a 2D descendant.
  It warps a path through a 5 × 5 grid of control points expressed as a 2D polynomial patch [11].
- **Live2D's warp and rotation deformers.** A warp deformer reshapes everything parented to it. A rotation deformer
  turns its contents by an angle. Nesting them gives different results. A warp child under a rotation parent suits a
  neck, and a rotation child under a warp parent moves and turns with the warp instead of deforming. The manual also
  warns that rotating a warp or art mesh far can shrink it through interpolation [8] (manual excerpts).
- **DragonBones' `Surface`.** A grid bone of `segmentX` × `segmentY` cells. Each cell is split into two triangles,
  and a child bone or point takes the affine transform of the triangle it lies in. The transforms are computed lazily
  and cached for the frame [6].
- **Motion Amplifiers.** Kazi et al. turn 2D animation principles into seven combinable "amplifiers". Each one deforms
  an underlying grid, and the grid moves the strokes [19] (excerpts). It is evidence that squash, stretch,
  follow-through and similar principles can be packaged as lattice deformers layered over a base motion.
- **Fit for Casita.** A lattice is more general than a spine, but Casita's outline has five corners and the useful
  bends are along one axis. A spine with a curvature profile covers C and S bends with one or two numbers. A lattice
  only pays when bends in two directions are needed at once.

### 2.3 Bone-weighted skinning

- **Spine.** `VertexAttachment.computeWorldVertices` computes each skinned vertex as the sum, over its bones, of
  `weight × (bone matrix · local position + bone translation)`. Keyed per-vertex *deform* offsets are added to the
  local positions first [4].
- **Rive skins vector paths, handles included.** `Weight::deform` blends up to four bone transforms per vertex with
  8-bit weights (`weight / 255`). `CubicVertex::deform` skins a cubic vertex's in and out handles separately
  (`CubicWeight`), so a curve's tangents bend with its bones [5]. This is the closest production precedent to Casita:
  a vector outline, not a textured mesh, deformed per frame.
- **Godot's `Polygon2D`.** Painted per-point weights, white for full and black for none, shared out when several
  bones claim a point. The tutorial warns that bending with too few points gives "unexpected results", and the fix is
  to add *internal vertices* where the geometry should bend [9]. Casita's corners-only outline has the same problem:
  a wall must gain points or curve segments before it can bend.
- **Limits of linear blend skinning.** The libigl tutorial states the formula, calls it "embarassingly parallel", and
  explains its artifact: a weighted blend of rotation matrices is not a rotation, so shapes "shrink and collapse"
  where bone weights overlap at joints [12]. That is the 2D cause of Live2D's warning above [8]. Jacobson et al.'s
  bounded biharmonic weights compute smooth, non-negative weights that sum to one from the handles automatically
  [12]. That suits a mesh with many handles, not a house with one spine.

### 2.4 As-rigid-as-possible

- Igarashi, Moscovich and Hughes deform a 2D shape from handles without a skeleton or FFD domain. The equations are
  set up once at the start of an interaction, after which the free vertices are found quickly [13] (excerpts). The
  libigl tutorial explains the general method: per-element rotations alternate with a sparse global linear solve, a
  local/global iteration, with a precomputation that depends on the mesh and the fixed vertices [12].
- **Fit for Casita.** ARAP gives the most "physical" bends from arbitrary handles, but it needs a triangulated
  interior, a factored system and iterations per frame. That is a dependency far beyond `java.util`, and the code
  rules allow nothing else in `src/`. The arc-length spine gets the same local rigidity for a single-axis body in
  closed form: cross-sections keep their width and only turn.

### 2.5 Shape keys and curved edges

- **Lottie.** The feature table lists shapes, trim paths, masks, expressions (web only) and time remap. It has no
  puppet or warp deformer [10]. Its way to change a shape is shape keyframes. `ShapeData.interpolateBetween` blends
  two shapes vertex by vertex and warns when their control-point counts differ [10]. On Android, an animated shape
  reuses one `Path`. `ShapeContent.getPath` resets and rebuilds it when the shape has changed, from `moveTo`,
  `cubicTo` and `lineTo` [10].
- **Walls that bulge.** A quadratic segment whose control point sits `c` off the middle of a straight edge of length
  ℓ bows out by `c / 2` and adds the parabolic area `ℓ·c / 3` (computed here). That gives an exact area budget, so a
  squash can bulge its walls and still keep the area of ADR 0003 by taking that much more height off.

### 2.6 Smears and stretch along velocity

- **In classic animation.** *The Dover Boys at Pimento University* (Chuck Jones, 1942) is the classic example. Bursts
  of speed are shown with only a frame or two of smeared image between two extreme poses [23] (secondary).
- **SMEAR (Basset, Bénard and Barla, SIGGRAPH 2024).** It works in two steps. Motion offsets say how far each part of
  the mesh should lead in front or trail behind, and those offsets are then stylized into elongated in-betweens at
  interactive rates. The same framework gives multiple in-betweens (copies along the trajectory, past and future) and
  motion lines. A Blender add-on implements it [18] (HAL record and project page excerpts).
- **Velocity-driven squash and stretch.** Chenney et al. add squash and stretch to simulated colliding objects,
  driven by velocity and collision parameters with a few artist controls [20] (excerpts).
- **Games.** A common game smear passes the current and previous positions to a vertex shader, which displaces
  vertices along the motion [27] (secondary; the code gists could not be opened).
- **Fit for Casita.** Casita has no mesh, but two forms fit the `Painter`. An area-keeping stretch along the
  direction of motion is `rotate(φ) · scale(1 + a, 1 / (1 + a)) · rotate(−φ)` about the body's middle, a canvas
  transform with no new path. The SMEAR-style "trailing part lags" is exactly what a velocity-driven bend does: the
  top trails the floor.

### 2.7 Secondary jiggle with springs

- **Spine's physics constraint** [2]:
  - It reads `inertia`, `strength`, `damping`, `mass`, `wind`, `gravity`, `limit` and `fps`. When a field is absent
    from the JSON, the defaults are 1, 100, 1, 1, 0, 0, 5000 and 60. With strength 100 and mass 1 the natural
    frequency is √100 = 10 rad/s, about 1.6 Hz (computed here from the update rule).
  - It accumulates frame time in `remaining` and steps the spring at the fixed `step` while time is left.
  - Each step multiplies the velocity by `pow(damping, 60 · step)`, so `damping` is the share of velocity kept per
    1/60 s, whatever the step.
  - It clamps how much of the bone's movement a frame may add to `limit × delta`, so a teleport does not fling the
    part.
  - It drives translation, rotation, scale and shear offsets on top of the animated bone.
- **Live2D's physics** [7]:
  - It runs pendulum strands driven by input parameters and writes their angles to output parameters.
  - It steps at the rig's fixed FPS from `physics3.json`, carrying the remainder (`_currentRemainTime`).
  - It then interpolates the outputs between the last two states by `alpha = remainder / step`.
  - It resets when a frame gap exceeds a maximum.
- **Wiggly splines.** Kass and Anderson's spline adds resonance and damping, reducing to an ordinary piecewise cubic
  when both are zero. To model overlapping, propagating motion it "generates phase shifts of the spline" that drive
  different degrees of freedom [21] (abstract excerpt). For a bending body this means the base moves first and each
  part higher up follows a little later, so that during a change the body passes through an S before settling into
  its C.
- **Casita's own spring in 3.5.1.** `RoofDrag` was an underdamped spring (ω = 40 rad/s, ζ = 0.6) driven by the finished
  pose. It stepped in sub-steps of at most 1/240 s, capped softly with tanh and snapped back to exactly 0 at rest.
  `BodyTrail` and `RoofDip`, which took its place, are what [E] counts as Casita's follow-through layer.

## 3. How runtimes keep this cheap, and what it costs on Android

| Runtime | What it does per frame | Per-vertex cost |
| --- | --- | --- |
| Spine [2][3][4] | constraints update bone matrices; skinned vertices = Σ weight · bone · position (+ deform offsets) | one 2×3 transform per bone influence |
| Rive [5] | bone matrices × inverse bind; path vertices and cubic handles skinned, ≤ 4 bones, 8-bit weights; path rebuilt | ≤ 4 transforms per vertex and handle |
| DragonBones [6] | grid vertices moved; child points take the affine of their triangle, cached per frame | one affine per child |
| Live2D [7][8] | parameters → deformers (warp grids, rotations) → art meshes; physics in fixed steps | interpolation per vertex |
| Lottie Android [10] | shape keyframes interpolated vertex by vertex; one `Path` reset and rebuilt when changed | a lerp per vertex |
| ARAP [12][13] | local rotations + global sparse solve, iterated | a linear solve per frame |

- **Paths on Android.** The Android developer guide on hardware acceleration says paths are drawn with texture
  masks. Every time a path is created or modified the pipeline makes a new mask, "which can be expensive" [26]
  (excerpt). AOSP's renderer page lists the path cache (4 MB by default) among the properties for Android 8.0 and
  lower. Current HWUI chooses between Skia GL and Skia Vulkan backends [26] (excerpts). How costly a changing path
  is under the Skia pipelines was **not verified** here, so measure it on the kiosk.
- **What Casita relied on in 3.5.1.** Three caches assumed that the outlines are few and repeat:
  - `CanvasPainter` kept a `WeakHashMap<Outline, Path>`.
  - `HouseShape` kept at most 25 × 25 roof-drag shapes, in steps of 0.0025 house widths, for ever.
  - `RimLight` kept every resting crescent and the last 1024 dragged ones.

  A continuous bend breaks that assumption. Either the bend is quantized into these caches, or the bent outline is
  rebuilt into one reused `Path` each frame, as lottie-android does [10].
- **How many segments a bent outline needs** (computed here). The resting outline has five quadratic corners and five
  straight edges. Under a constant-curvature bend, one quadratic per wall approximates the bent wall within 0.03, 0.18
  and 0.33 thousandths of a house width at 10°, 30° and 45°. Each quadratic passes through the mapped ends and the
  mapped middle. Two per wall bring 45° down to 0.04 thousandths. At a 600 px house, 0.18 thousandths is 0.1 px, so
  a bent house needs about ten segments, all quadratic, and the resting outline has ten too.

## 4. Keeping volume and readability while bending

- **Volume by construction.** Use the arc-length spine (§2.1). The area is then exact under any C or S bend. Squash
  along the bent axis (length × (1 + a), width ÷ (1 + a)) keeps it too, and only the wall bulge (§2.5) needs a
  budget. Spine's own IK stretch and compress scale a bone along its length, and the `uniform` option scales both
  axes [1]. Neither keeps area, so a runtime leaves volume to the rig. Casita keeps it in code, as ADR 0003 already
  does for the squash.
- **No folds.** Keep curvature below 1 / half-width (§2.1), with a large margin. The useful range is far smaller
  anyway: a 30° bend already moves the tip 0.24 house widths.
- **Features stay rigid.** Draw each eye, the mouth and the accents in a local frame: the bent spine's point and turn
  at the feature's height, plus its offset across. This is Live2D's rotation-in-warp nesting [8], DragonBones'
  per-triangle affine [6] and Hsu's "aspect ratio of selected features" [15]. On Casita (computed here), at a 20° bend
  the eye line turns 8.9° and the mouth 6.2°, and the eye centers shift 0.03 house widths toward the bend. A single
  frame for the whole face would be off by about ±1.5° between eyes and mouth. Per-feature frames cost one
  `save`/`translate`/`rotate`/`restore` each.
- **Silhouette first.** [E]'s staging test still applies. A bend must change the outline enough to read at the docked
  card's size, or it is noise. The C, S and straight vocabulary [25] gives three distinct silhouettes. Avoid
  compound curves with more than one inflection.

## 5. How much motion is "more"

- **Layering on incommensurate clocks.** Live2D's sample (`LAppModel.cpp`) adds `offset + peak · sin(2πt / cycle)`
  to five parameters at weight 0.5 [7]:

  | Parameter | Peak | Cycle (s) |
  | --- | --- | --- |
  | Head angle X | 15 | 6.5345 |
  | Head angle Y | 8 | 3.5345 |
  | Head angle Z | 10 | 5.5345 |
  | Body angle X | 4 | 15.5345 |
  | Breath | 0.5 ± 0.5 | 3.2345 |

  The periods share the odd `.5345` fraction, so the layers drift in and out of phase rather than looping together.
  The body is the slowest and smallest layer.
- **Follow-through on every part.** Spine applies physics on top of every animated bone, not only on chosen moves [2].
  Wiggly splines propagate one oscillation along the body by phase shifts [21]. In 3.5.1 Casita's `RoofDrag` reacted to
  *every* motion of the finished pose, which is the right pattern for a bend spring too. `BodyTrail` reads the finished
  pose as well, but feels only what moves the tip faster than 0.5 house widths a second.
- **Stiffness reads as weight.** Spine's default constraint rings at about 1.6 Hz (computed here, [2]). Casita's roof
  tip rings at 6.4 Hz (ω = 40 rad/s). A whole body is bigger and should be slower than its tip. That follows [E]'s
  timing-defines-weight point, but the right number is a tuning call. *Improv* makes the same choice for an arm: the
  upper arm follows noise that swings it about once a second and the lower arm noise an octave higher, about twice a
  second, because "the lower arm has about half as much mass as the total arm"; ratios that "varied significantly
  from these did not look natural" [28, "Continuous Signal Generation"].
- **Where "more" becomes noise.** No reachable source gives a threshold. The safeguards from the sources are these:
  keep the idle layers small and the body slower than the face [7], let secondary motion settle to exact rest [2][7]
  (and as `BodyTrail` and `RoofDip` do), and keep one clear line of action per pose [25][16]. Amplitudes should be tuned
  on `/preview` pictures and on a device.

## Implications for Casita

The order is the order of value per risk. Each item names where the code goes, how it stays within the layering rules
in `CLAUDE.md`, and a numeric test for a plain `main` test class, which `tools/test.py` finds by a name ending in
`Test`. Every item is visible to users. Per `CLAUDE.md` each needs its numbers in the page in `docs/` that covers it
and in the manifest, and `/preview` (and `/preview compare` *differs*). Rest poses must stay pixel-identical: at zero
bend the code should return `HouseShape.REST` itself.

### 1. A `bend` channel: the body curves along an arc-length spine, the floor stays planted

- **Pose.** Add `bend`, the turn of the body's axis at the roof's tip in degrees (positive bends right, like `tilt`),
  and `bendShape`, from −1 to 1. At 0 the curvature is constant (a C). At 1 the curvature runs from 2κ at the floor to
  0 at the tip (the lower body bends most). At −1 it runs the other way. An S comes from item 2's two springs rather
  than from a third number. Add `Pose.Builder.bend(…)`, include it in `withoutBodyMotion`, and add `MAX_BEND`
  (start at 30°).
- **Geometry (`render/`).**
  - A new `BentAxis` (plain Java, `java.util` only) maps a body point `(x, aboveFloor)` to the bent body. Its
    `pointX`/`pointY` give the spine point plus x along the normal, and `turnAt(aboveFloor)` gives the local angle.
  - For constant curvature the map is closed form. With κ = θ / L, L = 2·`MIDDLE_ABOVE_FLOOR` and s = height above
    the floor, the spine is (R(1 − cos κs), R sin κs) and the normal is (cos κs, −sin κs) (§2.1). A linear curvature
    profile integrates the angle κ₀s + κ₁s²/2. Its spine needs a short numeric integral (16 steps is plenty), or
    precompute it for the quantized values.
  - `CasitaGeometry.house` maps the five corners' quadratic segments by their ends and middles and turns each straight
    edge into one quadratic. That is ten segments, within 0.2 thousandths of a house width up to 30° (§3).
- **BodyFrame** keeps translate, tilt and scale and adds the bend inside them. `sceneX`/`sceneY` go through
  `BentAxis`, so the legs' hips, which sit at the floor, are unchanged. A new `enterAt(painter, bodyX, aboveFloor)`
  moves the painter into the local frame of a point on the bent body. `angleInBody` (light direction) uses the local
  turn at the body's middle.
- **Face and accents ride the bend.**
  - `FaceRenderer` draws each eye and the mouth inside `enterAt` at their own anchors (eyes at `EYE_Y`, mouth at
    `MOUTH_Y`), so they stay circles and arcs.
  - `AccentRenderer.onRoof` moves to the bent tip *and turns* by the tip's angle.
  - The sweat runs along the right wall's mapped curve, and the tear starts from the mapped left eye.
- **Shading and rim.** `RimLight.crescent` already works from any outline's points. Feed it the bent shape's points.
- **Caching.** Quantize the bend like the roof drag: steps of 0.25° move the tip about 0.002 house widths, or 1.2 px
  on a 600 px house. Fold the roof drag's sideways part into the bend (item 2), so the shape key is (bend step,
  bendShape step, roof drag y step). Keep bent shapes and their crescents in a bounded LRU, as `RimLight` does with
  `DRAGGED_KEPT`. If profiling on the kiosk shows the cache churning, switch the bent body to one reused `Path` that
  is rebuilt per frame, as lottie-android does [10].
- **Tests.**
  - **Area.** For bend in [−MAX, MAX] at 1° steps and bendShape in {−1, 0, 1}, the bent outline's area (shoelace on
    `points()`) is within 1e-3 of the resting one.
  - **Simple and closed.** The bent outline is closed and has no two non-adjacent edges crossing (an O(n²) check on
    171 points).
  - **Floor planted.** Every floor point maps to itself within 1e-6.
  - **Rest.** At bend 0, `HouseShape.of` returns `HouseShape.REST`.
  - **Features inside.** At ±MAX, each eye center lies inside the bent outline by at least `EYE_RADIUS + STROKE`.
  - **Room.** `CasitaRendererTest.TurnedExtent` already traces whatever outline `fillOutline` gets.
    `everyActStaysInsideTheFigure` measures every act with it, `gesturesBendOnlyWhereTheyFit` the gestures.
  - **Not too far.** A `BentAxisTest` checks the closed form against the numeric integral and checks |x|·κ < 0.5 at
    `MAX_BEND`.

### 2. Whole-body follow-through: generalize `RoofDrag` into a bend spring

- **Change.** `RoofDrag` measured how fast the tip moves across the body from tilt, slide and squash, and
  pulled a spring against it. Let that spring drive the *bend* instead of only the tip: the body's top trails its
  motion and swings past rest once.
  - Split it into two springs, lower and upper, the upper one softer and later, and sum their curvature profiles.
    During a change the body then passes through an S and settles into a C. That is the wiggly-spline phase shift [21]
    in two segments.
  - Keep the vertical dip as it is (`roofDragY` in 3.5.1, now `roofDip`).
  - Start from `RoofDrag`'s constants for the upper spring (ω = 40 rad/s, ζ = 0.6). Use a slower lower spring (try
    ω ≈ 18–25 rad/s) so the body reads heavier than its tip (§5).
- **Frame-rate independence.** Move from variable sub-steps to Spine's and Live2D's fixed step with a carried
  remainder [2][7]. Interpolating the output between the last two steps [7] makes 30, 60 and 120 fps agree at shared
  instants.
- **ADRs.** This is secondary motion, as `RoofDrag` was, so ADR 0004's rule is kept: no overshoot in the smoother or in
  the glide aside. But a body that bends toward the result panel while stepping aside must be capped. Give the bend a
  smaller cap while `StepAside` moves, and record the choice in a new ADR, "The body bends on a spring after the
  pose".
- **Tests.**
  - After a 0 → 10° tilt step at 60 fps, the bend peaks opposite to the motion within 150 ms, passes rest once and
    is exactly 0 within 400 ms.
  - At 30, 60 and 120 fps the bend agrees within 0.1° at shared instants.
  - A frame gap over `FRESH_START_AFTER_MS` restarts at rest.
  - During a step aside, |bend| ≤ the step-aside cap.
  - The same moment twice gives the same bend, as `RoofDragTest` checked for the drag.

### 3. Leans become curves: gestures split their lean into tilt and bend

- **Change.** Where a gesture or act leans, give part of the lean to `bend` and keep the rest as `tilt`. The floor
  then stays nearer flat and the line of action shows. Starting points to tune on `/preview`:
  - `ListeningGesture`: the −7° lean becomes −3° tilt and −10° bend, a C toward the speaker.
  - `ThinkingGesture`: the 3° sway becomes a bend sway.
  - `SpeakingGesture`: the 2° nod becomes a bend, so the "head" nods while the floor stays.
  - `SleepingGesture`: the −2° lean becomes a slumped C.
  - `WowAct`'s jerk back becomes a backward arch, `YawnAct`'s stretch an upward arch with straight walls, and
    `SneezeAct`'s inhale an arch back and its snap a forward curl.
- **Why.** A curved line of action gives a pose more force than a straight one [25][16], and the squash side curves
  [25]. A tilt is a straight line of action.
- **Tests.**
  - In each gesture's held pose, |bend| ≥ 5° (the silhouette threshold from [E]'s item 11).
  - The floor's corners move less than with the old pure tilt.
  - The smoother eases `bend` with the critically damped spring that ADR 0002 gives the lean, so the bend never jerks
    at a change of phase. Extend `PoseSmootherTest`'s step test to `bend`.

### 4. Walls that bulge on a squash, with the area kept

- **Change.** On `squashOrStretch` with a negative amount (flat and wide), bow both walls out by a quadratic control
  offset `c = k · |amount|`. Pay for the parabolic area `2·ℓ·c / 3` (computed here, §2.5) by squashing the height that
  much more. On a stretch, keep the walls straight: the stretch side runs straight [25].
- **First users.** `Hop`'s and `FlipAct`'s landing squash and its 40 ms hold, the take-off crouch in the board tricks,
  and `HiccupAct`.
- **Tests.** Area within 1e-3 through `HopTest.keepsItsAreaThroughout`, measured on the outline, not on
  `scaleX · scaleY`. The bulge is zero at rest and on every stretch. The bulge never exceeds 0.03 house widths.

### 5. Smears on fast motion

- **Change.** In the renderer, from the finished pose's screen velocity of the body's middle (a small stateful
  tracker next to the bend spring), stretch the body along the motion: `rotate(φ) · scale(1 + a, 1 / (1 + a)) ·
  rotate(−φ)` about the middle. This keeps the area, and `Painter` already has `rotate` and `scale`. Use
  `a = min(aMax, max(0, |v|·τ − a₀))` so that only real bursts smear.
  - Candidates: the somersault's turn in `FlipAct`, `KickflipAct`, the spin in `DancePartyAct` and `MoonwalkAct`,
    `SneezeAct`'s 120 ms snap and `WowAct`'s jerk.
  - Smear frames last a frame or two in classic shorts [23]. At 60 fps a smear above `a₀` should last at most about
    four frames.
  - Apply it to the body only. Draw the face in its local frame without the smear, so the eyes never turn into
    ellipses.
  - Later, SMEAR's multiple in-betweens [18] could add one or two faded copies of the outline behind the somersault.
- **Tests.**
  - The smear is 0 for every gesture (none moves fast enough).
  - In `FlipAct` the stretch exceeds 1.05 at the fastest turn and lasts ≤ 70 ms above 1.02.
  - The area stays exact (determinant 1).
  - The figure-room test still passes with the smear applied.

### 6. More motion at rest: a slow bend layer on its own clock

- **Change.** Add a slow bend sway to `IdleGesture` and `DozingGesture`, about ±2–3° on a period near 15 s. That is
  slower and smaller than the breath, after Live2D's 15.5 s, 4-peak body layer [7]. Give it an odd period so that it
  drifts against the 3.2 s breath and the glance. This builds on [E]'s item 6, smooth noise on the idle loops, and
  gives that noise a new channel to drive.
- **Tests.** Over 10 minutes, |bend| ≤ 3° in idle, the bend's period differs from the breath's by a non-integer
  ratio, the frame-to-frame change stays small (bounded by the period and amplitude), and the same moment gives the
  same pose (ADR 0001).

### 7. Later: S curves for the dance and the board

`DanceMove` leans up to 18° and `SkateRide` tilts the house on a level board. Both would read better as an S, with the
floor on the board or the shoes and the top swinging the other way. They need item 2's two springs or a keyed
`bendShape`. Add them after items 1–3 have been seen on a device.

### Risks

- **Path cost on Android.** On the old renderer every new or changed path made a new mask, "which can be expensive"
  [26]. Under the Skia pipelines this was not verified. Quantize and cache first (item 1), and measure frame times on
  the kiosk before going uncached. The bent outline has no more segments than the resting one (§3). Avoid allocating a
  new `Outline`, points array and crescent each frame on a kiosk that runs for weeks.
- **Face legibility.** Rigid local frames keep the features round, but a large bend turns the eye line (8.9° at 20°,
  computed here). Cap `bend` so the face never reads as tipped over, and keep the smear off the face.
- **The figure's room.** A 30° bend moves the roof's tip 0.24 house widths, and the thought bubbles and steam ride
  the tip. `FIGURE_WIDTH` leaves 0.35 house widths each side of the house, which the sound waves and bubbles already
  use. `CasitaRendererTest.everyActStaysInsideTheFigure` measures all acts and `gesturesBendOnlyWhereTheyFit` the
  gestures; check `PanelClearance` while stepping aside.
- **Caches and the rim.** `HouseShape.COUNT` and `RimLight`'s keys assumed roof drag only in 3.5.1. A third dimension
  multiplies the shapes, so an LRU bound is required, not optional.
- **Two leans at once.** Tilt and bend can now stack. Keep their sum bounded (for example |tilt| + |bend| / 2 ≤ 20°)
  so the somersault's turn stays a tilt and does not curl.
- **Readability over quantity.** Every new channel adds motion. Keep the line of action to one C, S or straight per
  pose [25] and check each act's key poses in silhouette, as [E] recommends.

### Sketch of the map (for item 1)

The closed form for a constant-curvature bend, in body units (x across, `up` above the floor, y down on screen as in
`CasitaGeometry`):

```java
// theta: the axis's turn at the tip, in radians; length: 2 * Pose.MIDDLE_ABOVE_FLOOR.
static void bend(float x, float up, float theta, float length, float[] out) {
    if (Math.abs(theta) < 1e-6f) { out[0] = x; out[1] = Pose.MIDDLE_ABOVE_FLOOR - up; return; }
    float k = theta / length, a = k * up, cos = (float) Math.cos(a), sin = (float) Math.sin(a);
    out[0] = (1 - cos) / k + x * cos;                       // spine plus x along the normal, sideways
    out[1] = Pose.MIDDLE_ABOVE_FLOOR - (sin / k - x * sin); // and up, turned back into y down
}
```

## Open questions and gaps

- The full texts of Guay et al. 2013 and 2015 [16][17], SMEAR [18], Igarashi et al. [13], Sederberg and Parry [14],
  Hsu et al. [15], wiggly splines [21] and Chenney et al. [20] could not be opened, in the first pass or the second
  (dl.acm.org's bot check; Pixar's papers moved to a host outside this session's network). Claims rest on abstracts
  and search excerpts, as marked.
- Whether Guay et al. define an "expressive" line of action as one with at most one inflection was not verified.
- The cost of a changing `Path` under Android's Skia pipelines was not verified. Measure it.
- How far a calm kiosk companion should bend, and how slow its body spring should be, are design calls for the user,
  tuned on `/preview` and on a device.

## Sources

Types: **primary (full text)** = the owner's whole text, read; **primary** = the owner's text or code, read;
**primary (excerpts)** = the owner's text, read only through search excerpts; **primary (record)** = only an abstract
or bibliographic record was seen; **secondary** = someone else's summary; **not verified** = could not be checked.

- [E] *How great animation studios make characters powerful, alive and appealing*, this repository,
  `docs/research/animation-principles.md`. Internal; its own sources are marked there.
1. Esoteric Software. Spine Runtimes, branch 4.2, `spine-libgdx/.../spine/IkConstraint.java` (bend direction,
   softness, compress, stretch, uniform). <https://github.com/EsotericSoftware/spine-runtimes>. **Primary** (code,
   Spine Runtimes License).
2. Esoteric Software. Spine Runtimes 4.2, `PhysicsConstraint.java`, `PhysicsConstraintData.java`, and the defaults
   in `SkeletonJson.java`. **Primary** (code).
3. Esoteric Software. Spine Runtimes 4.2, `PathConstraint.java` and `PathConstraintData.java`. **Primary** (code).
4. Esoteric Software. Spine Runtimes 4.2, `attachments/VertexAttachment.java` (`computeWorldVertices`). **Primary**
   (code).
5. Rive. `rive-runtime`, `src/bones/weight.cpp`, `src/bones/skin.cpp`, `src/shapes/cubic_vertex.cpp`,
   `src/shapes/path.cpp`, `src/shapes/deformer.cpp`. <https://github.com/rive-app/rive-runtime>. **Primary** (code).
6. DragonBones team. DragonBonesJS, `DragonBones/src/dragonBones/armature/Surface.ts` (MIT).
   <https://github.com/DragonBones/DragonBonesJS>. **Primary** (code).
7. Live2D Inc. Cubism Native Framework, `src/Effect/CubismBreath.cpp` and `src/Physics/CubismPhysics.cpp`
   (<https://github.com/Live2D/CubismNativeFramework>, branch develop); Cubism Native Samples,
   `Samples/OpenGL/Demo/proj.android.cmake/Full/app/src/main/cpp/LAppModel.cpp`
   (<https://github.com/Live2D/CubismNativeSamples>). **Primary** (code, Live2D Open Software license).
8. Live2D Inc. Cubism Editor Manual: "About Deformers" <https://docs.live2d.com/en/cubism-editor-manual/deformer/>,
   "Warp Deformer" <https://docs.live2d.com/en/cubism-editor-manual/making-and-placement-of-warp-deformer/>,
   "Combination of Parent-Child Hierarchy"
   <https://docs.live2d.com/en/cubism-editor-manual/combintion-of-parent-child-relation>. **Primary (excerpts).**
9. Godot Engine documentation, "2D skeletons", `tutorials/animation/2d_skeletons.rst` (marked outdated in the docs
   source). <https://github.com/godotengine/godot-docs>. **Primary.**
10. Airbnb. Lottie, `supported-features.md` (<https://github.com/airbnb/lottie>); lottie-android, `ShapeData.java`,
    `ShapeContent.java`, `MiscUtils.java` (<https://github.com/airbnb/lottie-android>). **Primary.**
11. Inkscape. `src/live_effects/lpe-bendpath.cpp` (Johan Engelen and Steren Giannini, with J.F. Barraud's theory in
    a comment) and `src/live_effects/lpe-lattice2.cpp`. <https://gitlab.com/inkscape/inkscape>. **Primary** (code,
    GPL-2.0-or-later).
12. libigl. Tutorial, chapter 4 "Shape Deformation": Bounded Biharmonic Weights, Dual Quaternion Skinning,
    As-rigid-as-possible. `docs/tutorial.md` in <https://github.com/libigl/libigl.github.io>. **Primary** (the
    library authors' own documentation of Jacobson et al. 2011, Sorkine and Alexa 2007, Chao et al. 2010).
13. Igarashi, Takeo, Tomer Moscovich, and John F. Hughes. "As-Rigid-As-Possible Shape Manipulation." *ACM
    Transactions on Graphics* 24(3), 2005, pp. 1134–1141. Project page
    <https://www-ui.is.s.u-tokyo.ac.jp/~takeo/research/rigid>; SIGGRAPH History Archive
    <https://history.siggraph.org/?p=113958>. **Primary (excerpts).** Full text on dl.acm.org: blocked (bot check).
14. Sederberg, Thomas W., and Scott R. Parry. "Free-Form Deformation of Solid Geometric Models." *Proc. SIGGRAPH '86*,
    doi:10.1145/15886.15903. SIGGRAPH History Archive <https://history.siggraph.org/?p=116034>. **Primary
    (record)**; the lattice details rest on Wikipedia's "Free-form deformation" (**secondary**). Full text on
    dl.acm.org: blocked (bot check).
15. Hsu, Siu Chi, Irene H. H. Lee, and Neil E. Wiseman. "Skeletal Strokes." *Proc. UIST '93*, pp. 197–206,
    doi:10.1145/168642.168662; and Hsu and Lee, "Drawing and Animation Using Skeletal Strokes," *Proc. SIGGRAPH '94*
    (<https://history.siggraph.org/?p=119685>). **Primary (excerpts)** of the abstracts; the quoted wording, with its
    "conservating", is as the excerpt gave it. Full texts on dl.acm.org: blocked (bot check).
16. Guay, Martin, Marie-Paule Cani, and Rémi Ronfard. "The Line of Action: an Intuitive Interface for Expressive
    Character Posing." *ACM Transactions on Graphics* 32(6), article 205 (SIGGRAPH Asia 2013),
    doi:10.1145/2508363.2508397. HAL hal-00861503. **Primary (record)**; the C/S-curve point is **not verified**.
    Full text on dl.acm.org: blocked (bot check).
17. Guay, Martin, Rémi Ronfard, Michael Gleicher, and Marie-Paule Cani. "Space-time Sketching of Character
    Animation." *ACM Transactions on Graphics* 34(4), article 118 (SIGGRAPH 2015), doi:10.1145/2766893. HAL
    hal-01153763; <https://graphics.cs.wisc.edu/Papers/2015/GRGC15a/>. **Primary (excerpts).** Full text on
    dl.acm.org: blocked (bot check).
18. Basset, Jean, Pierre Bénard, and Pascal Barla. "SMEAR: Stylized Motion Exaggeration with ARt-direction." *SIGGRAPH
    2024 Conference Papers*, doi:10.1145/3641519.3657457. HAL hal-04576817; project page
    <https://mostyle.github.io/blog/sig2024>; Blender add-on <https://extensions.blender.org/add-ons/smear/>.
    **Primary (excerpts).** Full text on dl.acm.org: blocked (bot check).
19. Kazi, Rubaiat Habib, Tovi Grossman, Nobuyuki Umetani, and George Fitzmaurice. "Motion Amplifiers: Sketching
    Dynamic Illustrations Using the Principles of 2D Animation." *Proc. CHI 2016*. Autodesk Research
    <https://www.research.autodesk.com/publications/motion-amplifiers-sketching-dynamic-illustrations-using-the-principles-of-2d-animation>.
    **Primary (excerpts).**
20. Chenney, Stephen, Mark Pingel, Rob Iverson, and Marcin Szymanski. "Simulating Cartoon Style Animation." *Proc.
    NPAR 2002*, pp. 133–138, doi:10.1145/508530.508553. Project page
    <https://pages.cs.wisc.edu/~schenney/research/npar/cartoon/index.html>. **Primary (excerpts).** Full text on
    dl.acm.org: blocked (bot check).
21. Kass, Michael, and John Anderson. "Animating Oscillatory Motion With Overlap: Wiggly Splines." *ACM Transactions
    on Graphics* 27(3) (SIGGRAPH 2008); Pixar Technical Memo 06-06a.
    <https://graphics.pixar.com/library/WigglySplines/index.html>. **Primary (excerpts)** (abstract). That URL now
    redirects to <https://www.pixar.com/technology-libraries>, which points to research.pixar.com, outside this
    session's network, so the memo was not read.
22. Wikipedia. "Rubber hose animation." <https://en.wikipedia.org/wiki/Rubber_hose_animation>. **Secondary.**
23. Wikipedia. "The Dover Boys at Pimento University"
    <https://en.wikipedia.org/wiki/The_Dover_Boys_at_Pimento_University>, and Animation Wiki (Fandom) "Dover Boys"
    <https://animation.fandom.com/wiki/Dover_Boys>. **Secondary.**
24. Flour-sack exercise course pages, e.g. BMCC OpenLab "Showing emotion through movement: the flour sack"
    <https://openlab.bmcc.cuny.edu/ani-260-1300-intro-2d-animation-sp-2021/flour-sack-assignment-extra-credit>.
    **Secondary.** Thomas, Frank, and Ollie Johnston, *Disney Animation: The Illusion of Life* (1981): **not read.**
25. Line of action in drawing practice: line-of-action.com, "Gesture basics #1: Line of action"
    <https://line-of-action.com/gesture-basics-1-line-of-action>; Proko, "How to Draw Gesture"
    <https://www.proko.com/course-lesson/how-to-draw-gesture/notes>. **Secondary.** Blair, Preston, *Cartoon
    Animation* (Walter Foster), "Line of Action" section: **primary (excerpts)**, from one scanned copy only.
26. Android Developers, "Hardware acceleration" <https://developer.android.com/topic/performance/hardware-accel>;
    Android Open Source Project, "OpenGLRenderer configuration"
    <https://source.android.com/docs/core/graphics/renderer>; AOSP `libs/hwui/Properties.cpp` (renderer property,
    `skiagl`/`skiavk`). **Primary (excerpts).**
27. "Smear effect in Unity" <https://mome36.github.io/2018/06/09/Smear-Effect-in-Unity>. **Secondary.** The smear
    gists it is often paired with (for example gist.github.com/cjacobwade/c0c524af3e29aacb340ace33729043fb): **not
    verified** (could not be opened).
28. Perlin, Ken, and Athomas Goldberg. "Improv: A System for Scripting Interactive Actors in Virtual Worlds." *Proc.
    SIGGRAPH 96*, pp. 205–216. <https://mrl.cs.nyu.edu/~perlin/improv-paper/>; PDF
    <https://mrl.cs.nyu.edu/publications/sig96-improv/sig96-improv.pdf>. **Primary (full text)**, cited by section
    (also [E]'s source 9).
