# How great animation studios make characters powerful, alive and appealing – and what Casita can take from them

Research notes, December 2026. The question: how do Disney, Pixar and other leading studios make characters feel
powerful, alive and appealing, and which of their practices can be applied to a small character animated
procedurally in code? The last section, [Implications for Casita](#implications-for-casita), ranks concrete, testable
changes for the classes under `src/io/github/thomasschulze/casita/animation/`.

## How this was researched, and how far to trust it

- **Sources were followed to their owners** wherever possible: the Disney animators' book, Lasseter's SIGGRAPH paper,
  Pixar's own course with Khan Academy, Disney Research papers, the papers that introduced a technique (Perlin noise,
  wiggly splines, the cartoon animation filter, Eyes Alive), and the practitioners' own pages for game techniques.
- **The session's network reached almost none of them directly.** The full texts on dl.acm.org, university mirrors,
  disneyresearch.com and khanacademy.org could not be opened. What is cited below was read as excerpts that a web
  search returned from those pages, plus one primary source read in full: Robert Penner's easing equations, from the
  npm package `penner` 0.1.3, a port carrying Penner's original 2001 BSD copyright header.
- **Each source in [Sources](#sources) is marked** *primary*, *primary (excerpts)* (the owner's text, read only in
  search excerpts), *primary (record)* (only the abstract or bibliographic record was seen), *secondary*, or
  *not verified*. A claim that rests on a secondary source says so next to it.
- **Quotes** are given only where an excerpt reproduced the wording. They come from course reproductions of the
  papers and were not checked against the publisher's PDF. No page number is given unless a source showed one.
- **Numbers marked "computed here"** were worked out for this note from the cited formula or from Casita's code (a
  scratch harness compiled `animation/` with the JDK and sampled the acts every 5 ms). No code in the repository was
  changed.

## Summary

1. The craft comes down to **timing and spacing**. Lasseter: "More than any other principle, timing defines the weight
   of an object" [2]. Power reads through *contrast*: a slow, deep anticipation, a fast action, a crisp impact, a
   short hold, then overshoot and settle.
2. **A character is never fully still.** A completely held pose looks dead in computer animation. Lasseter's remedy is
   the *moving hold*, where some part keeps drifting [3]. Perlin's procedural answer is coherent noise on the
   parameters, which produces blinking, gaze wandering and balance shifts [8][9].
3. **Parts move on different clocks.** In follow-through and overlapping action, loose parts lag, then overshoot and
   settle [1 via 36]. In code this is a damped spring (Pixar's wiggly splines [15], Disney Research's rig-space
   secondary motion [18], game springs [20][21]).
4. **Eyes carry the life.** Real blinks close fast and reopen slowly [10]. Gaze shifts are fast saccades whose
   duration grows with their size [11 via 13]. Blinks often come with gaze shifts, and large shifts bring the head
   along [12].
5. **Squash and stretch keeps the volume** [2], and anticipation readies the audience for an action, more of it for
   faster or heavier actions [2]. Robots and procedural characters that follow these rules are measurably easier to
   read [27][29].
6. Casita already does several of these well: staggered blend rates, the roof spring, the asymmetric blink, the
   saccade-like glance, and the area-keeping hop. Its main gaps are the following:
   - Every blend *starts* at full speed, because `PoseSmoother` is first-order.
   - The somersault's crouch has let go before take-off, and the house never stretches in the air.
   - Several acts squash without keeping their area.
   - Nothing overshoots its target.
   - Landings have no hold at the moment of impact.
   - The idle loops are perfectly periodic sines.
   - Saccade durations are fixed, and blinks happen independently of gaze shifts.

## 1. The twelve principles, concretely

Frank Thomas and Ollie Johnston set out Disney's twelve basic principles in *The Illusion of Life* (1981) [1]. The
book could not be read for this note, so the list and the short definitions follow secondary summaries [36][37]
except where Lasseter's paper [2], which carried the principles into computer animation at Pixar, is quoted.

| Principle | What it means concretely | Casita today |
| --- | --- | --- |
| **Squash and stretch** | The shape deforms to show weight and flexibility, and its volume stays constant however far it squashes or stretches [2]. It also tells what the material is: rigid or soft [2]. Pixar teaches it as the first animation-variable exercise on the bouncing ball [7]. | `Pose.Builder.squashOrStretch` keeps the area, and `Hop` is tested for it (`HopTest.keepsItsAreaThroughout`). Several acts use the plain `stretch`, which does not keep the area (see §9). |
| **Anticipation** | A preparatory move, usually opposite to the action, that "catch[es] the audience's eye, to prepare them for the next movement". Without it "many actions are abrupt, stiff and unnatural" [2]. "The amount of anticipation used considerably affects the speed of the action which follows it", and "in a slow action the anticipation is often minimized" [2]. Anticipation can also emphasize heavy weight, as in a deep bend before lifting something heavy [2]. | `Hop`: 90 ms crouch. `Nod` lifts before it dips. `SneezeAct`: a 1.5 s inhale before a snap of about 120 ms. `WowAct` dips forward before jerking back. |
| **Staging** | Present one idea so that it is unmistakably clear. Animators test a pose by its silhouette, because a pose that reads in solid black reads at any size [37]. | Gestures lean, squash and move the eyes. Legibility at small sizes (the docked card) has not been checked. |
| **Straight ahead and pose to pose** | Drawing frame by frame versus planning the key poses first and filling in between. Computer keyframing is pose to pose by nature [36]. | Acts are pose to pose: piecewise functions of `ms`. |
| **Follow through and overlapping action** | Loose parts keep moving after the body stops and are pulled back. Parts move on different timings. Thomas and Johnston list the *moving hold* in this family [1 via 36]. | `RoofDrag` (an underdamped spring on the roof tip) and `PoseSmoother`'s staggered rates (eyes, then face, then body, then grey). |
| **Slow in and slow out** | More frames near the extremes and fewer in the middle, so motion accelerates out of one pose and decelerates into the next [36]. Pixar shows it as Bézier curves replacing linear interpolation in the graph editor [7]. | `Easing.smooth` (smoothstep) in the acts. `PoseSmoother` eases *out* only (see §9.2). |
| **Arcs** | Natural motion follows curved paths, not straight lines [36]. | Leans rotate around the floor, which makes arcs. Offsets driven by the same curve on x and y (`SneezeAct`) move in straight lines. |
| **Secondary action** | A smaller action that supports the main one without competing with it [36]. | Thought bubbles, sparkles, steam and notes. The roof carries what hangs on it. |
| **Timing** | The number of drawings, and so the time, an action takes. It defines weight, size and meaning: "Two objects, identical in size and shape, can appear to be two vastly different weights by manipulating timing alone" and "A giant ... moves more slowly" [2]. | Durations are constants in every act. |
| **Exaggeration** | Push the essence of an idea further so that it reads [36]. | Eye growth in `WowAct` (+50 %) and `PerkUp` (+15 %). |
| **Solid drawing** | Form, weight and volume in three dimensions [36]. | Mostly not applicable to a flat house. `SoftLight` shading gives some form. |
| **Appeal** | Every character needs appeal, the heroic, the evil, the comic and the cute alike. Appeal is not cuteness [36]. | Round eyes, a smile and soft motion. |

Lasseter adds that "Personality in character animation is not a principle unto itself, but the intelligent
application of all of the principles" [2].

## 2. How power, weight and strength are conveyed

- **Timing defines weight.** Timing is the principle Lasseter names first for weight and scale [2]. A heavy body
  takes longer to start and to stop, and a giant "has much more weight, more mass, more inertia ... therefore he
  moves more slowly" [2]. A powerful character can still be fast. The power comes from the *contrast* between the
  slow preparation and the fast release.
- **The spacing scale.** Lasseter's paper, drawing on Whitaker and Halas's *Timing for Animation* [6], shows how the
  number of inbetweens between two key poses changes the meaning. With no inbetweens the character has been "hit by
  a tremendous force". With one, it has been "hit by a brick, rolling pin" [2]. Gentler readings follow with more
  inbetweens; that part of the table was not verified. At 24 frames a second, no inbetween means the change happens
  between two frames, 42 ms apart, and one inbetween means about 83 ms (computed here).
- **Anticipation in proportion.** The size and length of the anticipation set up the speed of the action that
  follows, and a heavy lift calls for a deep one [2]. Lasseter's Luxo Jr. lamp has no deforming body. Its arm
  rotations "define the anticipation, squash and stretch, and follow through" [2]. That fits Casita, a rigid
  house that bends only through scale and lean.
- **Ones for fast action.** Williams' rule of thumb is to use twos for normal action and ones for very fast action,
  with runs always on ones. Twos hold each drawing for two frames, 12 drawings a second at 24 fps [5, read via
  excerpts]. A code-driven character renders every frame anyway, so this rule matters only as a reminder that fast
  action needs fine sampling. A snap must be sampled at least every frame, or it reads as a jump.
- **Holds at the extreme (impact).** Fighting games freeze both parties for a moment on a hit, *hitstop*, which
  "emphasiz[es] the power of impact". Smash Bros. caps the freeze and starts the shake large, then shrinks it
  (Sakurai, via a fan translation of his Famitsu column [26], secondary). Game-feel talks make the same point about
  pauses, shake and bounce [24][25]. Eiserloh's camera shake grows with the square of a decaying "trauma" value and
  is driven by Perlin noise, as reported through public reimplementations [25], secondary.
- **Overshoot and settle.** Follow-through means the action does not stop dead: it passes the pose and comes back
  [1 via 36]. In code this is an underdamped spring or an overshooting ease. Penner's `easeOutBack` with its default
  `s = 1.70158` overshoots the target by 10.0 % at 58 % of the way, then lands on it with zero speed. Penner's
  formula, from [19]; the peak was computed here.
- **Interaction limits anticipation.** In games the need to react instantly works against the need for weight.
  Cooper's book discusses the trade-off [31] (secondary; read only through a summary). A voice skin is similar:
  Casita's wake-up hop has to answer the wake word at once, so a long wind-up would read as lag.

## 3. Appeal and readability

- **One clear idea at a time** (staging) and **a pose that reads in silhouette** are the classic tests [1 via 37]. Walt
  Stanchfield's Disney drawing classes treat silhouette as the test of whether the lines depict the pose [37],
  secondary.
- **Timing ahead of the audience.** The SIGGRAPH summary of Lasseter's paper notes that action timed slightly ahead
  of the audience adds suspense and surprise. Too far ahead confuses them, and too far behind bores them [4],
  secondary.
- **Readability helps machines too.** Takayama, Dooley and Ju gave a robot a visible *forethought* cue (anticipation)
  before acting and a *reaction* to whether the task succeeded or failed. In an online video study these cues
  changed how readable people found the robot [27]. Ribeiro and Paiva applied Disney's principles to the EMYS robot's
  emotional expressions and report that they made the emotions easier to understand [29]. Casita, a non-human
  "device" character, is in the same position: its gestures must show what the voice assistant is doing.

## 4. Aliveness in idles

- **The moving hold.** Lasseter's notes on animating characters with a computer warn that a completely still
  computer character looks robotic and dead, because the smooth motion around it makes the hold stand out. His fix
  is to let some part keep drifting in the direction it was moving: an arm, the head or the whole body [3], read via
  the SIGGRAPH education page. Secondary summaries define the moving hold the same way: breathing or a slight change
  of position, so the drawing never goes "dead" [36].
- **Noise on parameters.** Perlin's *Real Time Responsive Animation with Personality* drives puppets with "rhythmic
  and stochastic noise functions" that set time-varying parameters, conveying the "texture" of motion without
  simulating dynamics [8], from the abstract. In *Improv*, coherent noise at several frequencies is a named input
  for limb motion [9]. A later paper describes this noise as producing blinking, gaze wandering about a room and
  balance shifts [8 via a citing paper], secondary. The same Improv work layers behaviors, so an actor can scratch its
  head while it walks [9], read via secondary.
- **Breathing at a living rate.** Resting adults breathe 12 to 20 times a minute (NIH StatPearls and OpenStax
  nursing texts [34], secondary for this purpose). Casita's idle breath has a period of 3.2 s, 18.75 a minute
  (computed here).
- **Blinking at a living rate.** People blink about 10 to 20 times a minute at rest; one optoelectronic study
  measured 19 a minute in women and 11 in men [33]. A review cites 10.5 to 32.5 a minute in conversation [12].
  Casita blinks every 2.5 to 6 s, one blink in about seven doubled. That is about 16 blinks a minute (computed here:
  a mean gap of 4.25 s, with 15 % of blinks doubled).

## 5. Eyes and gaze

- **Blink shape.** Disney Research tracked high-speed video of real blinks. The abstract reports a "pronounced
  asymmetry" in time and space, where conventional animation used symmetric blinks, and the authors derived keyframe
  parameters from it [10]. In their data the most common blink lasted 9 frames; the frame rate was not in the excerpt
  [10]. A high-speed camera study of voluntary blinks reports opening phases of about 200 to 320 ms and cites earlier
  reports of closing phases between 70 and 215 ms [32]. Casita closes in 55 ms and opens in 105 ms. That is the right
  asymmetry at roughly cartoon speed, faster than a real lid.
- **Saccades.** Gaze moves in fast jumps between fixations. The duration grows linearly with the jump's size:
  D = a + b·A for an amplitude A in degrees. Eyes Alive, the SIGGRAPH 2002 model built from eye-tracking data,
  uses a = 20–30 ms and b = 2–2.7 ms per degree. Baloh's classic fit is D = 37 ms + 2.7 ms/° · A. Both are reported
  by Gibaldi and Sabatini [13]; Eyes Alive [11] and Baloh [35] were not read. A 10° jump therefore takes about 40 to
  57 ms, and a 30° jump 80 to 118 ms (computed here).
- **Blinks with gaze shifts.** Blinks "very often occur almost simultaneously with the onset of eye and eye–head gaze
  movements" (Ruhland et al. review [12]).
- **Eyes lead, the head follows.** Most natural gaze shifts use both eyes and head. The threshold for an eye-head
  shift is about 15–20°, varying between people [12]. For stylized, non-human eyes, Pejsa, Mutlu and Gleicher extend
  a human gaze model with parameters for the character's geometry and for performative "staging". It removes
  artifacts such as cross-eyedness on exaggerated faces while keeping gaze communicative [14].
- **Idle gaze wanders.** Perlin's noise-driven gaze wandering [8][9] and Eyes Alive's statistical saccade model [11]
  are the two procedural precedents. Casita's `Glance` is in the second camp: it rests 0.6 to 3 s and darts in 60 ms.

## 6. Follow-through and overlapping action in procedural systems

- **Springs.** A damped harmonic oscillator, x'' = ω²(target − x) − 2ζω·x', gives follow-through for free. With
  ζ < 1 it overshoots and rings, with ζ = 1 (critical damping) it arrives as fast as possible without overshoot, and
  with ζ > 1 it creeps [21]. Holden's *Spring-It-On* gives game developers exact, frame-rate-independent spring
  updates, parameterized by a *halflife* rather than raw stiffness [20]. A critically damped spring that follows a
  target moving at constant speed lags it by halflife / ln 2 (Holden on X [20]). Chou derives ω and ζ from a wanted
  oscillation frequency and decay, including a half-life form, ζ = ln 2 / (ω·λ) [21]. Lowe's *Critically Damped
  Ease-In/Ease-Out Smoothing* in Game Programming Gems 4 is the usual source of this kind of smoothing in game
  engines [22] (record only; the link to Unity's SmoothDamp is a community claim).
- **Pixar: wiggly splines.** Kass and Anderson's wiggly splines add resonance and damping to keyframe splines. With
  both at zero they reduce to ordinary piecewise cubics; otherwise they give oscillation that the animator can still
  key [15], from the abstract.
- **Disney Research: secondary motion on top of keyframes.** Hahn et al. simulate secondary motion in the rig's own
  parameter space, one to two orders of magnitude faster than earlier methods [18]. Jain et al. drive simulated
  cloth and particles from hand-drawn animation [17]. Both treat secondary motion as a layer driven by the main
  performance, which is what Casita's `RoofDrag` does.
- **Filters that add anticipation and follow-through.** The Cartoon Animation Filter subtracts a smoothed (inverted
  Laplacian-of-Gaussian) copy of a motion signal from itself, like an unsharp mask. This adds anticipation before and
  follow-through after a movement, and applied to an outline with time shifts it adds squash and stretch. Its
  drawback is the ringing of any sharpening filter [16], read via excerpts.
- **Layered, blended engines for characters that react live.** Philips' iCat robot engine blends animations through
  animation channels, merging logic and a transition filter. Its iCat follows the user's head, lip-syncs, blinks and
  shows expressions at once [28], from the abstract. Disney's bipedal robot character composes and blends several
  animation sources at runtime into the commands for its controller [30], from the abstract. Rosen's GDC talk shows
  Overgrowth's locomotion built from about 13 keyed poses plus procedural layers [23], secondary.

## 7. Timing numbers the sources give

| What | Number | Source | Casita |
| --- | --- | --- | --- |
| Film frame rate, ones and twos | 24 fps; ones = 24 drawings/s (41.7 ms each), twos = 12/s (83 ms) | Williams [5] via excerpts; ms computed here | renders every frame at 30–60 fps |
| Spacing scale | 0 inbetweens: "hit by a tremendous force"; 1 inbetween: "hit by a brick" | Lasseter [2] after Whitaker & Halas [6] | `Glance` darts in 60 ms (≈ 1.4 film frames) |
| Blink rate | ~10–20/min at rest; 19 (women) and 11 (men) in one study; 10.5–32.5/min in conversation | [33], [12] | ≈ 16/min (computed here) |
| Blink phases | close 70–215 ms (earlier reports), open ≈ 200–320 ms (voluntary blinks); close faster than open | [32], [10] | close 55 ms, open 105 ms |
| Saccade duration | 20–30 ms + 2–2.7 ms/° (Eyes Alive); 37 ms + 2.7 ms/° (Baloh) | [13] reporting [11], [35] | fixed 60 ms, whatever the distance |
| Eye-only vs. eye-head shift | ≈ 15–20° | [12] | the body does not follow the eyes |
| Breathing | 12–20 breaths/min at rest | [34] | 18.75/min (3.2 s period) |
| Back-ease overshoot | 10.0 % at t ≈ 0.58 with s = 1.70158 | Penner [19]; peak computed here | no overshooting ease |
| Critically damped lag | halflife / ln 2 behind a constant-speed target | Holden [20] | — |
| Hitstop | short freeze on impact, capped; the shake starts large and decays | Sakurai [26], secondary | landings squash with no hold |

No source that could be reached gives a fixed anticipation : action : recovery ratio. Lasseter ties the amount of
anticipation to the speed and weight of the action instead [2]. Casita's wake-up hop splits its 450 ms into a
90 ms crouch, a 203 ms jump and a 158 ms landing, 20 : 45 : 35 (computed here).

## 8. Implementation toolbox for a code-drawn character

| Tool | What it gives | Where it comes from |
| --- | --- | --- |
| Smoothstep / cubic ease in-out | slow in and slow out between two keys | Pixar's Bézier timing curves [7]; Penner's equations [19] |
| Back and elastic eases | anticipation (`easeInBack` dips below 0 first) and overshoot (`easeOutBack`) | Penner [19], read in full |
| Critically damped spring | slow in *and* slow out toward a moving target, frame-rate independent | Holden [20], Chou [21], Lowe [22] |
| Underdamped spring | follow-through and settle, secondary motion | [15][18][20][21]; Casita's `RoofDrag` |
| Coherent noise on parameters | breathing, sway and gaze that never repeat exactly | Perlin [8][9] |
| Event-driven decaying shake | impact, flinch | Eiserloh's trauma model [25]; Casita's `Easing.settle` |
| Additive layers | idle + gesture + act + blink + hop + roof drag, each laid over the last | Improv [9], iCat [28], Disney's robot [30]; Casita's `CasitaAnimator.poseInto` |
| Anticipation/follow-through filter | automatic wind-up and overshoot around any curve | Cartoon Animation Filter [16] |

## 9. Implications for Casita

The classes named here live in `src/io/github/thomasschulze/casita/animation/`. Each item gives the principle, the
change, and a numeric check that fits the project's plain-`main` tests, which must be added to `tools/test.py`. Every
change here is visible to users, so per `CLAUDE.md` it also needs updated numbers in README.md and the manifest, a
version bump, and `/preview` to check the new pictures. `/preview compare` is expected to *differ*.

Since this note was written, version 3.6.0 put items 1 to 5 and 7 below into the code; see
[../animation.md](../animation.md) for where each now lives. The observations of the code below describe it as it was.

### What Casita already does right (keep it)

- **Overlapping action.** `PoseSmoother` moves the eyes first (90 % of the way in about 0.09 s), then the face
  (0.13 s), the body (0.19 s) and the grey (0.36 s); figures computed from its per-frame rates [1 via 36].
- **Follow-through.** `RoofDrag` is an underdamped spring (ω = 40 rad/s, ζ = 0.6), driven by the finished pose and
  capped softly with tanh. This is the secondary-motion layer of [15][18].
- **Asymmetric blink.** `Blinker` closes in 55 ms and opens in 105 ms, at a natural rate [10][33].
- **Saccade-and-fixate gaze.** `Glance` rests and darts on stateless noise [11][8].
- **Squash and stretch that keeps the area.** `Hop`, `PerkUp` and `HiccupAct` use `squashOrStretch`, and `HopTest`
  checks the area [2].
- **Timing contrast.** In `SneezeAct`, 1.5 s of inhale and tremble release in about 120 ms, followed by a decaying
  shake (`Easing.settle`). `Nod` lifts before it dips [2].

### Ranked practices

**1. Make the somersault's crouch load into a stretch.** Principles: anticipation, squash and stretch [2]. Classes:
`FlipAct`, and the take-offs in `SkateRide`, `KickflipAct` and `OllieAct`.

- **Seen in the code.** The crouch is `Easing.bump(ms / 600)`. It is deepest at 300 ms (scaleY 0.870) and has
  mostly let go by take-off at 520 ms (scaleY 0.947). Through the air scaleY never exceeds 1 (sampled here).
  `Hop` does this right: it is crouched at take-off (−0.12) and springs straight into a +0.08 stretch.
- **Change.** Hold the crouch, or deepen it slowly, until take-off, perhaps with a small tremble as in `SneezeAct`.
  Then stretch 6–8 % in the first third of the air and come back to natural at the apex.
- **Test.** At `TAKE_OFF_MS` the squash is within 0.02 of its minimum. The largest scaleY in the first third of the
  air is at least 1.05. The area stays within 1e-3 of the air shrink's (1 − shrink)², because the shrink is a
  deliberate uniform scale.

**2. Ease out of a pose as well as into it: second-order smoothing for the body.** Principles: slow in and slow out
[7][36]; springs [20][21][22]. Class: `PoseSmoother`.

- **Seen in the code.** `Easing.approach` is a first-order exponential, so a new target starts at full speed. A 0°
  to 10° tilt change moves 1.8° in the first frame at 60 fps, then 1.48°, 1.21°, 0.99° (sampled here). The motion
  has no slow out of the old pose.
- **Change.** Give tilt, offset and scale a critically damped spring (position plus velocity, with an exact update
  as in [20]). Tune its halflife so it still reaches 90 % in about 0.2 s. Keep the eyes first-order, since a snap is
  right for a saccade.
- **Test.** In `PoseSmootherTest`, step the target tilt 0 → 10. Frame 1's step is smaller than frame 3's (it
  accelerates), the tilt reaches ≥ 9 within 0.2 s ± 30 ms, and it never exceeds 10. Running at 30 and 60 fps reaches
  the same place within 0.05°. The eyes' first step stays above the body's.

**3. Overshoot and settle on arrivals.** Principle: follow-through [1 via 36]; Penner's back ease [19]. Classes:
`Easing` (a new `backOut(t, s)`), and the arrivals in `ListeningGesture`'s lean, `PerkUp`'s flick and `WowAct`'s
jerk.

- **Seen in the code.** Nothing overshoots. `Easing.smooth` and `bump` stay within 0 to 1, and `Easing.settle` only
  adds a wobble after an event.
- **Change.** Let a big lean or squash pass its pose by 5–10 % and come back. Use `backOut` or an underdamped spring
  with ζ ≈ 0.5–0.7. Keep overshoot off the `StepAside` offset, where it would push the house toward the result panel.
- **Test.** `backOut(t, 1.70158)` peaks at 1.100 ± 0.001 near t = 0.58, and `backOut(1) == 1`. For an act, the lean
  peaks 5–15 % past its held value and is back within 1 % of it within 300 ms.

**4. A short hold at the moment of impact.** Principles: timing contrast for power [2]; hitstop [26], secondary.
Classes: `Hop` (landing), `FlipAct`, and the landings in `SkateRide`.

- **Seen in the code.** The landing squash is a key (`Hop`) or a `bump` (`FlipAct`) that turns straight back.
- **Change.** Hold the deepest squash for 2–3 frames (33–50 ms), then release into the settle. Keep the wake-up hop
  at 450 ms or below, because it answers the wake word.
- **Test.** After touch-down the squash stays within 10 % of its extreme for at least 33 ms. `Hop.DURATION_MS` is
  unchanged. `HopTest.neverJumps` and `keepsItsAreaThroughout` still pass.

**5. Keep the volume when acts squash.** Principle: squash and stretch [2]. Classes: `SneezeAct`, `WowAct`,
`YawnAct`, `ShootingStarAct`, `PonderAct`, `DanceMove` and `MoodOverlay`, which use `Pose.Builder.stretch` with
independent x and y.

- **Seen in the code** (sampled every 5 ms). `SneezeAct`'s area ranges from 0.942 (at the snap) to 1.049. `WowAct`
  reaches 1.037, `YawnAct` 1.052, `ShootingStarAct` 1.030 and `PonderAct` 0.972. Growth while drawing breath is
  defensible, but the sneeze's 6 % loss and the wow's 4 % gain are not.
- **Exclude** the deliberate uniform scales: the air shrink in `FlipAct` and `SkateRide`, and the spin to a sliver
  in `DancePartyAct` and `MoonwalkAct`.
- **Change.** Use `squashOrStretch(amount)`, or a deliberate uniform scale times it.
- **Test.** A new test runs every `Trick`'s act every 5 ms. Its area stays within ±2 % of 1, apart from a short list
  of acts allowed a uniform scale. Each entry on that list states its reason and its bound.

**6. Break the perfect loops with coherent noise.** Principle: the moving hold, aliveness [3][8][9]. Classes:
`IdleGesture` (breath, a pure 3.2 s sine), `ThinkingGesture` (2.6 s sway), `SpeakingGesture` (2.0 s),
`ListeningGesture` (2.2 s), and a new smooth value-noise helper next to `Easing.noise`.

- **Change.** Vary each cycle's period by about ±10 % and its depth by about ±20 %, using smooth noise read off the
  clock. It stays stateless and deterministic, like `Beats` and `Glance`.
- **Test.** Over 10 minutes the breath periods have a standard deviation of at least 5 % of their mean, each stays
  between 3.0 and 5.0 s (12–20 a minute [34]), no frame-to-frame change exceeds the current bound, and the same
  moment gives the same pose.

**7. Saccades that scale with distance, and blinks that go with big shifts.** Principle: eyes and gaze [10][12][13].
Classes: `Glance` and `Blinker` (or the code that combines them in `CasitaAnimator`).

- **Seen in the code.** `Glance.DART_SECONDS` is a fixed 0.06 s, and `Blinker` runs on its own clock.
- **Change.** Make a dart last about 30 ms plus a share of its distance, so a dart across the full reach takes
  70–80 ms. This keeps the linear main sequence [13] at cartoon speed. Start a blink with about half the darts larger
  than 60 % of the reach [12].
- **Test.** `GlanceTest` checks that dart duration grows with the distance of the jump. Over 10 simulated minutes,
  at least 40 % of large darts have `eyeOpenness < 0.5` within ±100 ms of their start, and the total blink rate stays
  between 12 and 20 a minute.

**8. Eyes lead, the body follows.** Principles: eye-head coordination [12], overlapping action. Classes:
`IdleGesture` (and `ShowAnimator`'s calm phases).

- **Change.** After a large dart, lean the house up to about 1.5° toward the gaze. The lean then trails the eyes by
  `PoseSmoother`'s body rate.
- **Test.** In the idle state, the cross-correlation of `lookX` with `tilt` peaks at a lag of 80–250 ms with the same
  sign, and |tilt| stays at or below 1.5° (beyond the burn-in sway).

**9. Curve the paths.** Principle: arcs [36]. Class: `SneezeAct`, whose offset of (0.05, 0.02)·sneeze moves along a
straight line, and any act that drives x and y with one curve.

- **Change.** Shift the timing of y against x so the path bows.
- **Test.** The path's largest distance from its chord is at least 15 % of the chord's length.

**10. A ballistic jump.** Principle: slow in and slow out at the top of an arc, gravity. Classes: `Hop.lift` and
`FlipAct`, whose lift is `Easing.bump`, a half sine.

- **Change.** Use the parabola 4u(1 − u). It leaves the floor faster (a slope of 4 against π) and hangs longer at the
  apex (computed here).
- **Test.** During the flight, the second difference of `offsetY` is constant within 5 %.

**11. Check that key poses read in silhouette.** Principle: staging [37]. Classes: every `*Act`.

- **Change.** At each act's key moment, require a silhouette change that shows at the docked card's size: a lean of
  at least 5°, a squash of at least 8 %, or an offset of at least 0.05 house widths. As an alternative, compare
  filled silhouettes rendered by `tools/render_preview.py` against the neutral pose.
- **Test.** A table of each act's key moments, checked against those thresholds.

## Open questions and gaps

- *The Illusion of Life* [1] and *The Animator's Survival Kit* [5] were not read. Claims attributed to them rest on
  secondary summaries or search excerpts, as marked.
- No reachable source gave a canonical anticipation : action : recovery ratio, the frame rate behind Trutoiu et al.'s
  "9 frames" blink, or the rest of Lasseter's spacing table.
- Perlin 1995 [8] was seen only as an abstract. That it covers blinking and gaze comes from a citing paper.
- How much overshoot and hold suits a calm kiosk companion, rather than a fighting-game hero, is a design choice for
  the user. Items 3 and 4 should be tuned against the pictures from `/preview`.

## Sources

Types: **primary** = the owner's text, read; **primary (excerpts)** = the owner's text, read only through search
excerpts; **primary (record)** = only the abstract or bibliographic record was seen; **secondary** = someone else's
summary; **not verified** = could not be checked at all.

1. Thomas, Frank, and Ollie Johnston. *Disney Animation: The Illusion of Life.* New York: Abbeville Press, 1981.
   **Primary, not read**; every claim attributed to it goes through [36] or [37].
2. Lasseter, John. "Principles of Traditional Animation Applied to 3D Computer Animation." *Computer Graphics*
   (Proc. SIGGRAPH '87) 21(4), July 1987, pp. 35–44. doi:10.1145/37402.37407.
   <https://dl.acm.org/doi/10.1145/37402.37407>. Course copy:
   <http://graphics.cs.cmu.edu/nsp/course/15-464/Fall05/papers/lasseter.pdf>. **Primary (excerpts).** Quotes as
   reproduced in course copies.
3. Lasseter, John. "Tricks to Animating Characters with a Computer." SIGGRAPH 94 course notes; ACM copy
   doi:10.1145/563693.563706, <https://dl.acm.org/doi/pdf/10.1145/563693.563706>. SIGGRAPH education page:
   <https://education.siggraph.org/static/HyperGraph/animation/character_animation/principles/lasseter_s94.htm>.
   **Primary (excerpts)**; the journal volume of the ACM reprint is not verified.
4. ACM SIGGRAPH Education Committee, HyperGraph. "Principles of Traditional Animation Applied to 3D Computer
   Animation" (summary page).
   <https://education.siggraph.org/static/HyperGraph/animation/character_animation/principles/prin_trad_anim.htm>.
   **Secondary.**
5. Williams, Richard. *The Animator's Survival Kit.* London: Faber and Faber, 2001; expanded edition 2009. Chapter
   "The Great Ones and Twos Battle". **Primary (excerpts)**; page numbers not verified.
6. Whitaker, Harold, and John Halas. *Timing for Animation.* London: Focal Press, 1981 (cited by [2]). **Not
   verified.**
7. Pixar Animation Studios and Khan Academy. *Pixar in a Box*, Animation unit: "3. Bezier curves",
   <https://www.khanacademy.org/partner-content/pixar/animate/ball/v/animation3>, and "4. Squash and stretch",
   <https://en.khanacademy.org/computing/pixar/animate/ball/v/animate-4>. **Primary (excerpts).**
8. Perlin, Ken. "Real Time Responsive Animation with Personality." *IEEE Transactions on Visualization and Computer
   Graphics* 1(1), 1995, pp. 5–15. <https://ieeexplore.ieee.org/document/468392>. **Primary (record)**: abstract
   only. The blinking and gaze uses come from a citing paper, *The Effects of Noise on the Perception of Animated
   Human Running* (Georgia Tech),
   <https://repository.gatech.edu/server/api/core/bitstreams/248afd31-c14d-41a9-9d4b-72c66056e543/content>,
   **secondary**.
9. Perlin, Ken, and Athomas Goldberg. "Improv: A System for Scripting Interactive Actors in Virtual Worlds." *Proc.
   SIGGRAPH 96*, pp. 205–216. <https://mrl.cs.nyu.edu/~perlin/improv-paper/>. **Primary (excerpts)**; the layering
   example comes from a secondary page.
10. Trutoiu, Laura C., Elizabeth J. Carter, Iain Matthews, and Jessica K. Hodgins. "Modeling and Animating Eye
    Blinks." *ACM Transactions on Applied Perception* 8(3), article 17, 2011. doi:10.1145/2010325.2010327. Disney
    Research PDF: <https://la.disneyresearch.com/wp-content/uploads/Modeling-and-Animating-Eye-Blinks-Paper.pdf>.
    **Primary (excerpts).**
11. Lee, Sooha Park, Jeremy B. Badler, and Norman I. Badler. "Eyes Alive." *ACM Transactions on Graphics* 21(3)
    (Proc. SIGGRAPH 2002), pp. 637–644. doi:10.1145/566570.566629. **Primary (record)**; its constants come via [13].
12. Ruhland, Kerstin, et al. "A Review of Eye Gaze in Virtual Agents, Social Robotics and HCI: Behaviour Generation,
    User Interaction and Perception." *Computer Graphics Forum* 34(6), 2015, pp. 299–326. doi:10.1111/cgf.12603.
    <https://graphics.cs.wisc.edu/Papers/2015/RPABBGMM15/Ruhland_et_al-2015-Computer_Graphics_Forum.pdf>.
    **Secondary** (a review), read via excerpts. The 10.5–32.5/min blink figure appeared in a survey citing Doughty
    and is attributed to the review only through that excerpt.
13. Gibaldi, Agostino, and Silvio P. Sabatini. "The saccade main sequence revised: A fast and repeatable tool for
    oculomotor analysis." *Behavior Research Methods*, 2021. doi:10.3758/s13428-020-01388-2.
    <https://link.springer.com/10.3758/s13428-020-01388-2>. **Secondary** for the Baloh and Eyes Alive constants,
    read via excerpts; the title and year were not checked against the page.
14. Pejsa, Tomislav, Bilge Mutlu, and Michael Gleicher. "Stylized and Performative Gaze for Character Animation."
    *Computer Graphics Forum* 32(2), 2013, pp. 143–152. <https://pages.cs.wisc.edu/~bilge/pubs/2013/EG13-Pejsa.pdf>.
    **Primary (excerpts).** University of Wisconsin–Madison, not Disney.
15. Kass, Michael, and John Anderson (Pixar Animation Studios). "Animating Oscillatory Motion with Overlap: Wiggly
    Splines." *ACM Transactions on Graphics* 27(3) (Proc. SIGGRAPH 2008). **Primary (record)**: abstract excerpt.
16. Wang, Jue, Steven M. Drucker, Maneesh Agrawala, and Michael F. Cohen. "The Cartoon Animation Filter." *ACM
    Transactions on Graphics* 25(3) (Proc. SIGGRAPH 2006), pp. 1169–1173. doi:10.1145/1141911.1142010.
    <http://vis-ucb-maneesh.stanford.edu/papers/animfilter/>. **Primary (excerpts).**
17. Jain, Eakta, Yaser Sheikh, Moshe Mahler, and Jessica Hodgins. "Augmenting Hand Animation with Three-dimensional
    Secondary Motion." *Proc. ACM SIGGRAPH/Eurographics Symposium on Computer Animation (SCA)* 2010, pp. 93–102.
    <https://la.disneyresearch.com/wp-content/uploads/Augmenting-Hand-Animation-with-Three-Dimensional-Secondary-Motion-Paper.pdf>.
    **Primary (record).**
18. Hahn, Fabian, Bernhard Thomaszewski, Stelian Coros, Robert W. Sumner, and Markus Gross. "Efficient Simulation
    of Secondary Motion in Rig-Space." *Proc. SCA* 2013, pp. 165–171.
    <https://ri.cmu.edu/publications/efficient-simulation-of-secondary-motion-in-rig-space>. **Primary (record).**
19. Penner, Robert. "Motion, Tweening, and Easing", chapter 7 of *Robert Penner's Programming Macromedia Flash MX*,
    2002. Chapter PDF: <https://robertpenner.com/easing/penner_chapter7_tweening.pdf>; equations:
    <https://robertpenner.com/scripts/easing_equations.txt>. **Primary**: the equations were read in full in the
    npm package `penner` 0.1.3 (Boris Cherny's port, with Penner's "Copyright © 2001 Robert Penner" BSD header).
    The chapter itself was not read; the publisher is not verified.
20. Holden, Daniel. "Spring-It-On: The Game Developer's Spring-Roll-Call", 2021.
    <https://daniel-holden.com/page/spring-roll-call>. The lag of halflife / ln 2 is from his post on X:
    <https://x.com/anorangeduck/status/1304207460278898688>. **Primary (excerpts).**
21. Chou, Allen. "Game Math: Precise Control over Numeric Springing" and "Game Math: More on Numeric Springing",
    2015. <https://allenchou.net/2015/04/game-math-precise-control-over-numeric-springing>,
    <https://allenchou.net/2015/04/game-math-more-on-numeric-springing>. **Primary (excerpts)**; the ζ = ln 2 / (ωλ)
    form was derived by the search summary from his decay model and checked here.
22. Lowe, Thomas. "Critically Damped Ease-In/Ease-Out Smoothing." In Andrew Kirmse (ed.), *Game Programming Gems 4*,
    Charles River Media, 2004, pp. 95–101. <https://gameenginegems.com/gemsdb/article.php?id=274>. **Primary
    (record)**; content not verified.
23. Rosen, David. "Animation Bootcamp: An Indie Approach to Procedural Animation." GDC 2014.
    <https://gdcvault.com/play/1020583>; <https://www.wolfire.com/blog/2014/05/GDC-2014-Procedural-Animation-Video/>.
    **Secondary** for the content (the talk was not watched).
24. Jonasson, Martin, and Petri Purho. "Juice It or Lose It." GDC Europe 2012.
    <https://gdcvault.com/play/1016487/Juice-It-or-Lose>. **Primary (record)**; the talk was not watched.
25. Eiserloh, Squirrel. "Math for Game Programmers: Juicing Your Cameras With Math." GDC 2016.
    <https://gdcvault.com/play/1023146/Math-for-Game-Programmers-Juicing>. The trauma model is known here through the
    Bevy example <https://bevy.org/examples/camera/2d-screen-shake/>. **Secondary.**
26. Sakurai, Masahiro. Famitsu column vol. 490, on hitstop (2015), in fan translation:
    <https://sourcegaming.info/2015/11/11/thoughts-on-hitstop-sakurais-famitsu-column-vol-490-1/>. **Secondary**
    (the translator warns it may not be exact). His YouTube series *Masahiro Sakurai on Creating Games* (2022) on
    hitstop: **not verified**.
27. Takayama, Leila, Doug Dooley, and Wendy Ju. "Expressing Thought: Improving Robot Readability with Animation
    Principles." *Proc. 6th ACM/IEEE International Conference on Human-Robot Interaction (HRI)* 2011, pp. 69–76.
    doi:10.1145/1957656.1957674. **Primary (record).**
28. van Breemen, A. J. N. "Animation Engine for Believable Interactive User-Interface Robots." *Proc. IEEE/RSJ IROS*
    2004, vol. 3, pp. 2873–2878. doi:10.1109/IROS.2004.1389845. **Primary (record).**
29. Ribeiro, Tiago, and Ana Paiva. "The Illusion of Robotic Life: Principles and Practices of Animation for Robots."
    *Proc. HRI* 2012, pp. 383–390. doi:10.1145/2157689.2157814. **Primary (record).**
30. Grandia, Ruben, Espen Knoop, et al. (Disney Research / Walt Disney Imagineering). "Design and Control of a
    Bipedal Robotic Character." *Robotics: Science and Systems* 2024; arXiv:2501.05204.
    <https://la.disneyresearch.com/publication/design-and-control-of-a-bipedal-robotic-character/>. **Primary
    (record).**
31. Cooper, Jonathan. *Game Anim: Video Game Animation Explained.* CRC Press, 2019. Excerpt:
    <https://www.gamedeveloper.com/production/the-12-principles-of-animation-in-video-games>. **Secondary** for the
    responsiveness-versus-weight point, which came from a student's summary.
32. "High-speed camera characterization of voluntary eye blinking kinematics." *Journal of the Royal Society
    Interface*, 2013. <https://pmc.ncbi.nlm.nih.gov/articles/PMC4043155/>. **Primary (excerpts)**; the authors and
    volume were not checked.
33. "Spontaneous blinking in healthy persons: an optoelectronic study of eyelid motion." *Ophthalmic and
    Physiological Optics*, 2008. <https://pubmed.ncbi.nlm.nih.gov/18565090/>. **Primary (excerpts)**; the authors
    were not checked.
34. StatPearls (NCBI Bookshelf NBK537306), <https://www.ncbi.nlm.nih.gov/books/NBK537306/>, and OpenStax, *Clinical
    Nursing Skills*, 15.6 "Respiration", <https://openstax.org/books/clinical-nursing-skills/pages/15-6-respiration>.
    **Secondary** for this use (the 12–20/min range came via search excerpts); the StatPearls chapter title was not
    checked.
35. Baloh, R. W., et al. Saccade velocity study, *Neurology*, 1975 (as cited by [13]). **Not verified.**
36. Wikipedia. "Twelve basic principles of animation",
    <https://en.wikipedia.org/wiki/Twelve_basic_principles_of_animation>, and "Follow through and overlapping
    action", <https://en.wikipedia.org/wiki/Follow_through_and_overlapping_action>. **Secondary**: summaries of [1].
37. Stanchfield, Walt. *Drawn to Life*, chapter 9 "Line and Silhouette" (Focal Press).
    <https://www.oreilly.com/library/view/drawn-to-life/9780240810966/xhtml/18_chapter9.xhtml>; and animation-school
    notes on silhouette readability (e.g. <https://www.animatorisland.com/perfect-posing-2-appealing-and-readable/>).
    **Secondary.**
