# How great animation studios make characters powerful, alive and appealing – and what Casita can take from them

Research notes, December 2026. The question: how do Disney, Pixar and other leading studios make characters feel
powerful, alive and appealing, and which of their practices can be applied to a small character animated
procedurally in code? The last section, [Implications for Casita](#9-implications-for-casita), ranks concrete, testable
changes for the classes under `src/io/github/thomasschulze/casita/animation/`.

## How this was researched, and how far to trust it

- **Sources were followed to their owners** wherever possible: the Disney animators' book, Lasseter's SIGGRAPH paper,
  Pixar's own course with Khan Academy, Disney Research papers, the papers that introduced a technique (Perlin noise,
  wiggly splines, the cartoon animation filter, Eyes Alive), and the practitioners' own pages for game techniques.
- **The first pass reached almost none of them directly.** The full texts on dl.acm.org, university mirrors,
  disneyresearch.com and khanacademy.org could not be opened. What was cited then was read as excerpts that a web
  search returned from those pages, plus one primary source read in full: Robert Penner's easing equations, from the
  npm package `penner` 0.1.3, a port carrying Penner's original 2001 BSD copyright header.
- **A second pass, later in December 2026, went for the full texts** on the owners' own hosts and read three in full:
  Perlin and Goldberg's *Improv* [9] (the HTML and PDF on Perlin's NYU pages), Perlin's 1995 paper [8] (the author's
  16-page PostScript preprint on the same pages; page numbers below are the preprint's, not the journal's), and Hahn
  et al.'s rig-space paper [18] (the PDF on Disney Research Studios' site). The rest stayed shut:
  - **dl.acm.org** answered every paper (Lasseter 1987 and 1994, Eyes Alive, Trutoiu et al., the Cartoon Animation
    Filter, Takayama et al.) with a "Just a moment..." bot check (HTTP 403). It was not worked around, so **Lasseter's
    quotes are still unchecked against the full text**.
  - **graphics.pixar.com** now redirects to www.pixar.com's "Technology Libraries" page, which points to Pixar's
    papers on research.pixar.com, a host this session's network does not allow. Wiggly splines [15] stayed unread.
  - **khanacademy.org** answered with a "Client Challenge" page that needs JavaScript, so Pixar in a Box [7] stayed
    unread. www.pixar.com's Pixar in a Box page only links to it.
  - **studios.disneyresearch.com** carries the Zurich lab's papers, not Trutoiu et al.'s blinks [10], Jain et al. [17]
    or the bipedal robot [30]; its search found none of them.
- **Each source in [Sources](#sources) is marked** *primary (full text)* (the owner's whole text, read), *primary*
  (the owner's text or code, read), *primary (excerpts)* (the owner's text, read only in search excerpts), *primary
  (record)* (only the abstract or bibliographic record was seen), *secondary*, or *not verified*. A claim that rests
  on a secondary source says so next to it.
- **Quotes** from the sources read in full were checked against them. The others are given only where an excerpt
  reproduced the wording; Lasseter's come from course reproductions of the paper and were not checked against the
  publisher's PDF. No page number is given unless a source showed one.
- **Corrections from the second pass** are marked *Corrected (full text)* where they stand, with what the note said
  before.
- **Numbers marked "computed here"** were worked out for this note from the cited formula or from Casita's code (a
  scratch harness compiled `animation/` with the JDK and sampled the acts every 5 ms). No code in the repository was
  changed.

## Summary

1. The craft comes down to **timing and spacing**. Lasseter: "More than any other principle, timing defines the weight
   of an object" [2]. Power reads through *contrast*: a slow, deep anticipation, a fast action, a crisp impact, a
   short hold, then overshoot and settle.
2. **A character is never fully still.** A completely held pose looks dead in computer animation. Lasseter's remedy is
   the *moving hold*, where some part keeps drifting [3]. Perlin's procedural answer is coherent noise on the
   parameters: it gives a standing figure "subtle restlessness and weight shifting", without which it "looks stiff
   and unrealistic" [8], and it conveys balancing, the randomness of blinking and a wandering gaze [9].
3. **Parts move on different clocks.** In follow-through and overlapping action, loose parts lag, then overshoot and
   settle [1 via 36]. In code this is a damped spring (Pixar's wiggly splines [15], Disney Research's rig-space
   secondary motion [18], game springs [20][21]).
4. **Eyes carry the life.** Real blinks close fast and reopen slowly [10]. Gaze shifts are fast saccades whose
   duration grows with their size [11 via 13]. Blinks often come with gaze shifts, and large shifts bring the head
   along [12].
5. **Squash and stretch keeps the volume** [2], and anticipation readies the audience for an action, more of it for
   faster or heavier actions [2]. Robots and procedural characters that follow these rules are measurably easier to
   read [27][29].
6. Casita already did several of these well before this work: staggered blend rates, the roof spring, the
   asymmetric blink, the saccade-like glance, and the area-keeping hop. Its main gaps were the following; most are closed since,
   as the [status table](#status-in-the-code) shows:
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

| Principle | What it means concretely | Casita (now) |
| --- | --- | --- |
| **Squash and stretch** | The shape deforms to show weight and flexibility, and its volume stays constant however far it squashes or stretches [2]. It also tells what the material is: rigid or soft [2]. Pixar teaches it as the first animation-variable exercise on the bouncing ball [7]. | `Pose.Builder.squashOrStretch` keeps the area. Now every act and the flinch at lightning squash through it, and a smaller or turned house is set apart from the squash (ADRs 0003 and 0016); before, several acts used the plain `stretch` (see §9, item 5). |
| **Anticipation** | A preparatory move, usually opposite to the action, that "catch[es] the audience's eye, to prepare them for the next movement". Without it "many actions are abrupt, stiff and unnatural" [2]. "The amount of anticipation used considerably affects the speed of the action which follows it", and "in a slow action the anticipation is often minimized" [2]. Anticipation can also emphasize heavy weight, as in a deep bend before lifting something heavy [2]. | `Hop`: 90 ms crouch. `Nod` lifts before it dips. `SneezeAct`: a 1.5 s inhale before a snap of about 120 ms. `WowAct` dips forward before jerking back. `FlipAct` holds its crouch until take-off (3.6.0). |
| **Staging** | Present one idea so that it is unmistakably clear. Animators test a pose by its silhouette, because a pose that reads in solid black reads at any size [37]. | Gestures lean, squash and move the eyes. Every act is checked to stay inside the figure's room, but for the roof as the house stretches (ADR 0026); each act's key pose must change the outline by a lean, a squash or a shift that still reads at the docked card's size (see §9, item 11). |
| **Straight ahead and pose to pose** | Drawing frame by frame versus planning the key poses first and filling in between. Computer keyframing is pose to pose by nature [36]. | Acts are pose to pose: piecewise functions of `ms`. |
| **Follow through and overlapping action** | Loose parts keep moving after the body stops and are pulled back. Parts move on different timings. Thomas and Johnston list the *moving hold* in this family [1 via 36]. | `BodyTrail` (two springs that bend the body back against fast motion, ADR 0020), `RoofDip` (a spring on the roof tip) and `PoseSmoother`'s staggered rates (eyes, then face, then body, then grey). Now `WowAct` and `PerkUp` overshoot with `Easing.backOut` (ADR 0004). |
| **Slow in and slow out** | More frames near the extremes and fewer in the middle, so motion accelerates out of one pose and decelerates into the next [36]. Pixar shows it as Bézier curves replacing linear interpolation in the graph editor [7]. | `Easing.smooth` and `Easing.keyed` in the acts. Now `PoseSmoother` moves the lean and the sideways slide on a critically damped spring, so they ease out of the old pose too (ADR 0002); before, it eased into the new pose only (see §9, item 2). |
| **Arcs** | Natural motion follows curved paths, not straight lines [36]. | Leans rotate around the floor, which makes arcs. `SneezeAct` moves down 110 ms after it moves forward, so its path bows; one curve drove both before, in a straight line. |
| **Secondary action** | A smaller action that supports the main one without competing with it [36]. | Thought bubbles, sparkles, steam and notes. The roof carries what hangs on it. |
| **Timing** | The number of drawings, and so the time, an action takes. It defines weight, size and meaning: "Two objects, identical in size and shape, can appear to be two vastly different weights by manipulating timing alone" and "A giant ... moves more slowly" [2]. | Durations are constants in every act. `Hop` and `FlipAct` hold the landing squash about 40 ms (3.6.0). |
| **Exaggeration** | Push the essence of an idea further so that it reads [36]. | Eye growth in `WowAct` (+50 %) and `PerkUp` (+15 %). |
| **Solid drawing** | Form, weight and volume in three dimensions [36]. | Mostly not applicable to a flat house. `Shading`'s blend gives some form, and a spin shows a solid house (`SolidHouse`, ADR 0033). |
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
  inbetweens; that part of the table was not verified. The second pass could not open the full text (ACM's bot
  check), so even these two rows are as course copies reproduce them. At 24 frames a second, no inbetween means the
  change happens between two frames, 42 ms apart, and one inbetween means about 83 ms (computed here).
- **Anticipation in proportion.** The size and length of the anticipation set up the speed of the action that follows,
  and a heavy lift calls for a deep one [2]. Lasseter's Luxo Jr. lamp has no deforming body. Its arm rotations "define
  the anticipation, squash and stretch, and follow through" [2]. That fitted Casita in 3.5.1, a rigid house with only
  scale and lean; since then its body bends too (ADR 0006).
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
- **Noise on parameters.** Perlin's *Real Time Responsive Animation with Personality* drives puppets with "Rhythmic
  and stochastic noise functions" that set time-varying parameters, conveying the "texture" of motion without
  simulating dynamics [8, abstract]. Its casual standing pose has no rhythmic motion at all: a few joints follow
  noise, which "gives the effect of subtle restlessness and weight shifting. The motion is subtle, but if it is left
  out, the puppet looks stiff and unrealistic" [8, §2.3, preprint p. 7]. Its sources are raised sines and cosines at
  two frequencies an octave apart and independent noise channels. It times signals and transitions by the system
  clock rather than a frame counter, so that behaviour "should not change with frame rate" [8, §2.7, preprint
  p. 11], as Casita's ADR 0001 does.
- **Improv** [9, "Continuous Signal Generation"] builds most actions from "combinations of sine, cosine and coherent
  noise". Coherent noise "can be used to convey the small motions of a character trying to maintain balance, the
  controlled randomness of eye blinking, or the way a character's gaze wanders around a room", because viewers
  perceive the statistics of a motion, not its mechanism. A talking gesture drives the upper arm with noise N0 and
  the lower arm with N1, an octave higher, so the upper arm swings about once a second and the lower arm about twice;
  ratios far from these "did not look natural". Improv composites actions in back-to-front groups with weights that
  ease between 0 and 1, so an actor can scratch its head while it keeps walking [9, "Action Compositing"].
  *Corrected (full text):* the note said the blinking, gaze and balance uses came from a paper citing Perlin 1995,
  and the head-scratch example from a secondary page. Both are in *Improv* itself; Perlin 1995 does not mention
  blinking.
- **Breathing at a living rate.** Resting adults breathe 12 to 20 times a minute (NIH StatPearls and OpenStax
  nursing texts [34], secondary for this purpose). Casita's idle breath has a period of about 3.5 s, 17 a minute,
  each breath 3 to 4 s long (computed here; 3.2 s before).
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
- **Gaze outlasts the body.** Perlin's dancer puts her hands on her hips first and only "a beat later" turns to look
  at the viewer; going into a dance, she keeps looking at the viewer while her body turns away, because "one's gaze
  on another person is a more emotional signifier than is changing one's bodily activity, and therefore should
  happen more slowly" [8, §2.7, preprint p. 11]. Her head's pull toward the aim point fades as the body turns away
  and reaches zero at a dot product of −0.6 between the body's forward direction and the aim, found by trial and
  error [8, preprint p. 12]. So for eye contact the gaze arrives a beat after the pose and lingers after the pose
  changes. Item 8 below, where the body follows a dart, suits idle glances, not looking at the user.
- **Idle gaze wanders.** Improv's noise-driven gaze wandering [9] and Eyes Alive's statistical saccade model [11]
  are the two procedural precedents. Casita's `Glance` is in the second camp: it rests 0.6 to 3 s, and now
  its darts take 30 to 80 ms by distance (60 ms fixed before).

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
- **Disney Research: secondary motion on top of keyframes.** Hahn et al. augment keyframed animation with simulated
  secondary motion in the rig's own parameter space, so the result is animation curves that artists can still edit
  [18, §1]. A linearized formulation, a physics-based volumetric skinning and a deferred Jacobian update make it one
  to two orders of magnitude faster than the rig-space physics of Hahn et al. 2012 it builds on: ×18 to ×348 in their
  Table 1, which still leaves 0.13 to 0.58 s of computation per frame, an offline tool rather than a real-time one.
  They step with a constant 0.01 s [18, §5–6]. *Corrected (full text):* the note said "faster than earlier methods";
  the comparison is with that one predecessor. Jain et al. drive simulated
  cloth and particles from hand-drawn animation [17]. Both treat secondary motion as a layer driven by the main
  performance, which is what Casita's `BodyTrail` and `RoofDip` do (at the time of this research one class, `RoofDrag`).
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

| What | Number | Source | Casita (now) |
| --- | --- | --- | --- |
| Film frame rate, ones and twos | 24 fps; ones = 24 drawings/s (41.7 ms each), twos = 12/s (83 ms) | Williams [5] via excerpts; ms computed here | renders every frame at 30–60 fps |
| Spacing scale | 0 inbetweens: "hit by a tremendous force"; 1 inbetween: "hit by a brick" | Lasseter [2] after Whitaker & Halas [6], not checked against the full text | `Glance` darts in 30–80 ms (≈ 0.7–1.9 film frames; 60 ms before 3.6.0) |
| Blink rate | ~10–20/min at rest; 19 (women) and 11 (men) in one study; 10.5–32.5/min in conversation | [33], [12] | ≈ 16/min from the `Blinker` alone (computed here); 12–20/min with the dart blinks (`CasitaAnimatorTest`) |
| Blink phases | close 70–215 ms (earlier reports), open ≈ 200–320 ms (voluntary blinks); close faster than open | [32], [10] | close 55 ms, open 105 ms |
| Saccade duration | 20–30 ms + 2–2.7 ms/° (Eyes Alive); 37 ms + 2.7 ms/° (Baloh) | [13] reporting [11], [35] | 30 ms + 25 ms per reach, 30–80 ms; fixed 60 ms before 3.6.0 |
| Eye-only vs. eye-head shift | ≈ 15–20° | [12] | calm, the body leans up to 1.5° after a long look past 60 % of the reach (ADR 0019) |
| Breathing | 12–20 breaths/min at rest | [34] | ≈ 17/min (3.5 s period, each breath 3 to 4 s); 18.75/min (3.2 s) before |
| Back-ease overshoot | 10.0 % at t ≈ 0.58 with s = 1.70158 | Penner [19]; peak computed here | `Easing.backOut` on the wow and the perk-up |
| Critically damped lag | halflife / ln 2 behind a constant-speed target | Holden [20] | — |
| Hitstop | short freeze on impact, capped; the shake starts large and decays | Sakurai [26], secondary | `Hop` and `FlipAct` hold the landing squash ≈ 40 ms |

No source that could be reached gives a fixed anticipation : action : recovery ratio. Lasseter ties the amount of
anticipation to the speed and weight of the action instead [2]. Casita's wake-up hop splits its 450 ms into a
90 ms crouch, a 203 ms jump and a 158 ms landing, 20 : 45 : 35 (computed here).

## 8. Implementation toolbox for a code-drawn character

| Tool | What it gives | Where it comes from |
| --- | --- | --- |
| Smoothstep / cubic ease in-out | slow in and slow out between two keys | Pixar's Bézier timing curves [7]; Penner's equations [19] |
| Back and elastic eases | anticipation (`easeInBack` dips below 0 first) and overshoot (`easeOutBack`) | Penner [19], read in full |
| Critically damped spring | slow in *and* slow out toward a moving target, frame-rate independent | Holden [20], Chou [21], Lowe [22] |
| Underdamped spring | follow-through and settle, secondary motion | [15][18][20][21]; Casita's `BodyTrail` and `RoofDip` |
| Coherent noise on parameters | breathing, sway and gaze that never repeat exactly | Perlin [8][9] |
| Event-driven decaying shake | impact, flinch | Eiserloh's trauma model [25]; Casita's `Easing.settle` |
| Additive layers | idle + gesture + act + blink + hop + the body's trail and the roof's dip, each laid over the last | Improv [9], iCat [28], Disney's robot [30]; Casita's `CasitaAnimator.poseInto` |
| Anticipation/follow-through filter | automatic wind-up and overshoot around any curve | Cartoon Animation Filter [16] |

## 9. Implications for Casita

The classes named here live in `src/io/github/thomasschulze/casita/animation/`. Each item gives the principle, the
change, and a numeric check that fits the project's plain-`main` tests, which `tools/test.py` finds by a class name
ending in `Test`. Every change here is visible to users, so per `CLAUDE.md` it also needs updated numbers in the page in
`docs/` that covers it and in the manifest, and `/preview` to check the new pictures. `/preview compare` is expected to
*differ*.

### Status in the code

The ranked items below propose changes to version 3.5.1: what they say of the code was seen in that version, and they
name its classes, of which `MoodOverlay` is now `WeatherOverlay` and `Trick` is `Act`. The table says what has been
built since, where it lives and which test holds it, as the code stands now; [../animation.md](../animation.md) maps
every principle onto the code, and [../adr/](../adr/) records the decisions (ADRs 0001 to 0007 and 0016 to 0021). The
same work also gave the house a bend along its spine and walls that bow on a squash, which this ranking did not cover;
[bending-body.md](bending-body.md) has that research.

| # | Practice | Status | Where, and the test that holds it |
| --- | --- | --- | --- |
| 1 | Crouch loads into a stretch | Done | `FlipAct`: crouch (−13 %) held to take-off at 520 ms, +7 % stretch 120 ms into the air; `FlipActTest.staysCrouchedUntilItTakesOff`, `FlipActTest.springsIntoAStretchEarlyInTheAir`. The board tricks (`SkateRide`): crouch (−12 %) held to the pop, +5 % stretch 120 ms into the air, gone after 240 ms; `BoardTakeOffTest`. There the roof rises up to 0.025 house widths into the padding of 0.116 (ADR 0026; `CasitaRendererTest.theRisingRoofIsNotCutOffOnAnyScreen`). The somersault also turns only between 15 % and 85 % of its flight and draws itself 16 % smaller while turned, so it stays in the figure's room (`CasitaRendererTest.everyActStaysInsideTheFigure`, `FlipActTest.shrinksOnlyAsFarAsItIsTurned`). |
| 2 | Ease out of a pose as well as into it | Done | `PoseSmoother`: the lean, the sideways offset and the bend on a critically damped spring (ω = 20 rad/s, 90 % in about 0.19 s), updated exactly so 30 and 60 fps agree; the squash and the lift stay first-order so the bounce keeps step with the voice, and the eyes, face and grey stay first-order too (ADR 0002); `PoseSmootherTest.theLeanEasesOutOfItsOldPoseAndIntoTheNew`, `PoseSmootherTest.theLeanSettlesWithoutOvershootAtAnyFrameRate`. |
| 3 | Overshoot and settle | Done | `Easing.backOut` (s = 1.70158, 10 % past at 58 % of the way) on `WowAct`'s eyes and stretch and `PerkUp`'s swing back to the listening lean; not in the smoother or the glide aside, and never through `mix` or `window`, which clamp it (ADR 0004); `EasingTest`, `WowActTest`, `PerkUpTest`. `ListeningGesture`'s lean, named in item 3, does not overshoot. |
| 4 | Hold at impact | Done | `Hop` (still 450 ms in all) and `FlipAct` hold the landing squash about 40 ms; `HopTest.holdsTheLandingSquashForAFewFrames`, `FlipActTest.holdsTheLandingSquash`. `SkateRide` landings unchanged. |
| 5 | Keep the volume when acts squash | Done | `squashOrStretch` in the sneeze, wow (stretch trimmed to 7 %), yawn (8 %), ponder (6 %), shooting star, the sad act (4 %) and `WeatherOverlay`'s flinch; the air shrink, the spins and the moonwalk's smaller house are size and turn, apart from the squash (ADRs 0003 and 0016); `ActAreaTest.everyActKeepsTheAreaAsItSquashes`, `WeatherOverlayTest.flinchesKeepTheArea`. |
| 6 | Coherent noise on the idle loops | Done | `Loop` shifts each round of a breath or a sway by up to 14 % of it and makes it up to 20 % shallower, on `Easing.smoothNoise`, in the idle, listening, thinking, speaking, sleeping and dozing gestures (ADR 0018); the idle breath went from 3.2 to about 3.5 s, so each stays within 3 to 4 s; `LoopTest`. Perlin's standing pose [8] and Improv's octave noise [9], read in full since, back it (§4). |
| 7 | Saccades by distance, blinks with large shifts | Done | `Glance`: 30 ms + 25 ms per reach, so 30 to 80 ms; about half the darts over 1.2 reaches blink, laid over after the smoother through `Gesture.blinkOpenness` (ADR 0005), and `GestureBlink` plays each such 160 ms blink to its end across a change of phase; `GlanceTest.dartsTakeLongerTheFurtherTheyGo`, `GlanceTest.blinksWithAboutHalfTheLargeDarts`, `CasitaAnimatorTest.blinksAtANaturalRateAndWithLargeDarts` (12 to 20 a minute in all), `CasitaAnimatorTest.aDartBlinkPlaysToItsEndAndStartsOnlyWithItsDart`. The darts show as they are set, past the eyes' easing (ADR 0017). |
| 8 | Eyes lead, the body follows | Done | `IdleGesture` leans up to 1.5° after a look past 60 % of the reach that rests for at least 1.8 s (`Glance.farX`), about 150 ms behind the eyes; `CasitaAnimatorTest.theBodyLeansAfterAFarLook`. On idle glances only, as Perlin's gaze that outlasts the body (§5) argues (ADR 0019). |
| 9 | Curved paths | Done | `SneezeAct` moves down 110 ms after it moves forward, so its path bows by a fifth of its chord; `SneezeActTest.theSneezeThrowsTheHouseAlongAnArc`. |
| 10 | Ballistic jump | Done | `Easing.arc`, 4u(1 − u), lifts `Hop`, `FlipAct`, the board tricks with their hops on and off, and the dance party's finale; eyes, mouths, bounces on the spot and the jolt of a hiccup keep `bump`; `JumpTest.everyJumpFallsAtOneRate`. |
| 11 | Silhouette check of key poses | Done | `SilhouetteTest` lists the key moment of every act and holds each to the thresholds of item 11, a bend counting as a lean; an act that is not listed fails. The shooting star and the sad act missed them and got a stronger pose: the body leans 3° and bends 7° after the star, 10° at the roof's tip, and droops 8° when sad. The figure's room is checked for every act, bent or straight, in which only the stretching roof rises past it (ADR 0026; `CasitaRendererTest.everyActStaysInsideTheFigure`), and bending never takes a gesture out of it where it fits standing straight (`gesturesBendOnlyWhereTheyFit`). |

Two deeper changes that are not in this ranking are built too: the darts and the nod keep their own timing past the
smoother (ADR 0017), and `Pose` has a size and a turn apart from the squash, so `ActAreaTest` needs no list of exceptions
(ADR 0016).

### What Casita already does right (keep it)

- **Overlapping action.** `PoseSmoother` moves the eyes first (90 % of the way in about 0.09 s), then the face
  (0.13 s), the body (0.19 s) and the grey (0.36 s); figures computed from its per-frame rates [1 via 36].
- **Follow-through.** `BodyTrail` bends the body on two underdamped springs (ω = 40 and 20 rad/s, ζ = 0.6) and `RoofDip`
  dips the roof's tip on a third (ω = 40 rad/s, ζ = 0.6), all driven by the finished pose and capped softly with tanh.
  This is the secondary-motion layer of [15][18].
- **Asymmetric blink.** `Blinker` closes in 55 ms and opens in 105 ms, at a natural rate [10][33].
- **Saccade-and-fixate gaze.** `Glance` rests and darts on stateless noise [11][9].
- **Squash and stretch that keeps the area.** `Hop`, `PerkUp` and `HiccupAct` use `squashOrStretch`, and `HopTest`
  checks the area [2].
- **Timing contrast.** In `SneezeAct`, 1.5 s of inhale and tremble release in about 120 ms, followed by a decaying
  shake (`Easing.settle`). `Nod` lifts before it dips [2].

### Ranked practices

**1. Make the somersault's crouch load into a stretch.** Principles: anticipation, squash and stretch [2]. Classes:
`FlipAct`, and the take-offs in `SkateRide`, `KickflipAct` and `OllieAct`.

- **Seen in 3.5.1.** The crouch is `Easing.bump(ms / 600)`. It is deepest at 300 ms (scaleY 0.870) and has
  mostly let go by take-off at 520 ms (scaleY 0.947). Through the air scaleY never exceeds 1 (sampled here).
  `Hop` does this right: it is crouched at take-off (−0.12) and springs straight into a +0.08 stretch.
- **Change.** Hold the crouch, or deepen it slowly, until take-off, perhaps with a small tremble as in `SneezeAct`.
  Then stretch 6–8 % in the first third of the air and come back to natural at the apex.
- **Test.** At `TAKE_OFF_MS` the squash is within 0.02 of its minimum. The largest scaleY in the first third of the
  air is at least 1.05. The area stays within 1e-3 of the air shrink's (1 − shrink)², because the shrink is a
  deliberate uniform scale.

**2. Ease out of a pose as well as into it: second-order smoothing for the body.** Principles: slow in and slow out
[7][36]; springs [20][21][22]. Class: `PoseSmoother`.

- **Seen in 3.5.1.** `Easing.approach` is a first-order exponential, so a new target starts at full speed. A 0°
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

- **Seen in 3.5.1.** Nothing overshoots. `Easing.smooth` and `bump` stay within 0 to 1, and `Easing.settle` only
  adds a wobble after an event.
- **Change.** Let a big lean or squash pass its pose by 5–10 % and come back. Use `backOut` or an underdamped spring
  with ζ ≈ 0.5–0.7. Keep overshoot off the `StepAside` offset, where it would push the house toward the result panel.
- **Test.** `backOut(t, 1.70158)` peaks at 1.100 ± 0.001 near t = 0.58, and `backOut(1) == 1`. For an act, the lean
  peaks 5–15 % past its held value and is back within 1 % of it within 300 ms.

**4. A short hold at the moment of impact.** Principles: timing contrast for power [2]; hitstop [26], secondary.
Classes: `Hop` (landing), `FlipAct`, and the landings in `SkateRide`.

- **Seen in 3.5.1.** The landing squash is a key (`Hop`) or a `bump` (`FlipAct`) that turns straight back.
- **Change.** Hold the deepest squash for 2–3 frames (33–50 ms), then release into the settle. Keep the wake-up hop
  at 450 ms or below, because it answers the wake word.
- **Test.** After touch-down the squash stays within 10 % of its extreme for at least 33 ms. `Hop.DURATION_MS` is
  unchanged. `HopTest.neverJumps` and `keepsItsAreaThroughout` still pass.

**5. Keep the volume when acts squash.** Principle: squash and stretch [2]. Classes: `SneezeAct`, `WowAct`,
`YawnAct`, `ShootingStarAct`, `PonderAct`, `DanceMove` and `MoodOverlay`, which use `Pose.Builder.stretch` with
independent x and y.

- **Seen in 3.5.1** (sampled every 5 ms). `SneezeAct`'s area ranges from 0.942 (at the snap) to 1.049. `WowAct`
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

- **Seen in 3.5.1.** `Glance.DART_SECONDS` is a fixed 0.06 s, and `Blinker` runs on its own clock.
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
  "9 frames" blink, or the rest of Lasseter's spacing table. The full texts that might answer the last two
  (Lasseter 1987 on dl.acm.org, Trutoiu et al. on dl.acm.org or Disney Research's Pittsburgh pages) could not be
  opened in the second pass either: ACM answered with a bot check, and Disney Research Studios' site does not carry
  the paper.
- Lasseter's quotes [2][3], Pixar's wiggly splines [15] and Pixar in a Box [7] are still unchecked against their full
  texts; see [How this was researched](#how-this-was-researched-and-how-far-to-trust-it) for what each host answered.
- *Resolved:* Perlin 1995 [8] has been read in full (the author's preprint). It covers balance, nervousness and
  restlessness through noise, and a gaze that outlasts the body, but not blinking; the blinking and wandering gaze
  are Improv's [9].
- How much overshoot and hold suits a calm kiosk companion, rather than a fighting-game hero, is a design choice for
  the user. Items 3 and 4 should be tuned against the pictures from `/preview`.

## Sources

Types: **primary (full text)** = the owner's whole text, read; **primary** = the owner's text or code, read;
**primary (excerpts)** = the owner's text, read only through search excerpts; **primary (record)** = only the
abstract or bibliographic record was seen; **secondary** = someone else's summary; **not verified** = could not be
checked at all.

1. Thomas, Frank, and Ollie Johnston. *Disney Animation: The Illusion of Life.* New York: Abbeville Press, 1981.
   **Primary, not read**; every claim attributed to it goes through [36] or [37].
2. Lasseter, John. "Principles of Traditional Animation Applied to 3D Computer Animation." *Computer Graphics*
   (Proc. SIGGRAPH '87) 21(4), July 1987, pp. 35–44. doi:10.1145/37402.37407.
   <https://dl.acm.org/doi/10.1145/37402.37407>. Course copy:
   <http://graphics.cs.cmu.edu/nsp/course/15-464/Fall05/papers/lasseter.pdf>. **Primary (excerpts).** Quotes as
   reproduced in course copies. Full text: blocked (dl.acm.org answered with a bot check, December 2026).
3. Lasseter, John. "Tricks to Animating Characters with a Computer." SIGGRAPH 94 course notes; ACM copy
   doi:10.1145/563693.563706, <https://dl.acm.org/doi/pdf/10.1145/563693.563706>. SIGGRAPH education page:
   <https://education.siggraph.org/static/HyperGraph/animation/character_animation/principles/lasseter_s94.htm>.
   **Primary (excerpts)**; the journal volume of the ACM reprint is not verified. Full text on dl.acm.org: blocked
   (bot check).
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
   <https://en.khanacademy.org/computing/pixar/animate/ball/v/animate-4>. **Primary (excerpts).** Khan Academy
   answered the second pass with a JavaScript "Client Challenge"; www.pixar.com's Pixar in a Box page only links
   there.
8. Perlin, Ken. "Real Time Responsive Animation with Personality." *IEEE Transactions on Visualization and Computer
   Graphics* 1(1), 1995, pp. 5–15. <https://ieeexplore.ieee.org/document/468392>. Author's preprint (PostScript, 16
   pages, from `dancer2.dvi`), linked from his vita <https://mrl.cs.nyu.edu/~perlin/doc/vita.html>:
   <https://mrl.cs.nyu.edu/~perlin/perlin.ieee.ps/perlin.ieee.ps>. **Primary (full text)** of the preprint; section
   numbers are the preprint's, and it was not compared with the journal version. *Corrected:* the first pass marked
   it *primary (record)* and credited it, through a citing paper (*The Effects of Noise on the Perception of
   Animated Human Running*, Georgia Tech, **secondary**), with blinking and gaze wandering; those uses are in [9].
9. Perlin, Ken, and Athomas Goldberg. "Improv: A System for Scripting Interactive Actors in Virtual Worlds." *Proc.
   SIGGRAPH 96*, pp. 205–216 (pages from the record; the authors' copies print none).
   <https://mrl.cs.nyu.edu/~perlin/improv-paper/>; PDF
   <https://mrl.cs.nyu.edu/publications/sig96-improv/sig96-improv.pdf>. **Primary (full text)**, cited by section.
10. Trutoiu, Laura C., Elizabeth J. Carter, Iain Matthews, and Jessica K. Hodgins. "Modeling and Animating Eye
    Blinks." *ACM Transactions on Applied Perception* 8(3), article 17, 2011. doi:10.1145/2010325.2010327. Disney
    Research PDF: <https://la.disneyresearch.com/wp-content/uploads/Modeling-and-Animating-Eye-Blinks-Paper.pdf>.
    **Primary (excerpts).** Full text: dl.acm.org blocked (bot check); not on studios.disneyresearch.com;
    the la.disneyresearch.com copy was not tried, that host not being among those this pass was allowed to use.
11. Lee, Sooha Park, Jeremy B. Badler, and Norman I. Badler. "Eyes Alive." *ACM Transactions on Graphics* 21(3)
    (Proc. SIGGRAPH 2002), pp. 637–644. doi:10.1145/566570.566629. **Primary (record)**; its constants come via [13].
    Full text on dl.acm.org: blocked (bot check).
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
    Full text: graphics.pixar.com now redirects to www.pixar.com/technology-libraries, which sends readers to
    research.pixar.com, outside this session's network.
16. Wang, Jue, Steven M. Drucker, Maneesh Agrawala, and Michael F. Cohen. "The Cartoon Animation Filter." *ACM
    Transactions on Graphics* 25(3) (Proc. SIGGRAPH 2006), pp. 1169–1173. doi:10.1145/1141911.1142010.
    <http://vis-ucb-maneesh.stanford.edu/papers/animfilter/>. **Primary (excerpts).** Full text on dl.acm.org:
    blocked (bot check).
17. Jain, Eakta, Yaser Sheikh, Moshe Mahler, and Jessica Hodgins. "Augmenting Hand Animation with Three-dimensional
    Secondary Motion." *Proc. ACM SIGGRAPH/Eurographics Symposium on Computer Animation (SCA)* 2010, pp. 93–102.
    <https://la.disneyresearch.com/wp-content/uploads/Augmenting-Hand-Animation-with-Three-Dimensional-Secondary-Motion-Paper.pdf>.
    **Primary (record).** Not on studios.disneyresearch.com.
18. Hahn, Fabian, Bernhard Thomaszewski, Stelian Coros, Robert W. Sumner, and Markus Gross. "Efficient Simulation
    of Secondary Motion in Rig-Space." *Proc. SCA* 2013, pp. 165–171 (pages from the record).
    <https://studios.disneyresearch.com/2013/07/19/efficient-simulation-of-secondary-motion-in-rig-space/>; PDF
    <https://studios.disneyresearch.com/wp-content/uploads/2019/03/Efficient-Simulation-of-Secondary-Motion-in-Rig-Space.pdf>.
    **Primary (full text).** *Corrected:* "faster than earlier methods" became "faster than Hahn et al. 2012", with
    Table 1's figures (§6).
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
    doi:10.1145/1957656.1957674. **Primary (record).** Full text on dl.acm.org: blocked (bot check).
28. van Breemen, A. J. N. "Animation Engine for Believable Interactive User-Interface Robots." *Proc. IEEE/RSJ IROS*
    2004, vol. 3, pp. 2873–2878. doi:10.1109/IROS.2004.1389845. **Primary (record).**
29. Ribeiro, Tiago, and Ana Paiva. "The Illusion of Robotic Life: Principles and Practices of Animation for Robots."
    *Proc. HRI* 2012, pp. 383–390. doi:10.1145/2157689.2157814. **Primary (record).**
30. Grandia, Ruben, Espen Knoop, et al. (Disney Research / Walt Disney Imagineering). "Design and Control of a
    Bipedal Robotic Character." *Robotics: Science and Systems* 2024; arXiv:2501.05204.
    <https://la.disneyresearch.com/publication/design-and-control-of-a-bipedal-robotic-character/>. **Primary
    (record).** Not found on studios.disneyresearch.com.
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
