# Android's physics-based animation: Casita already has its best idea, and can take its exact underdamped spring

Research notes, December 2026. The question: what does Android's physics-based animation offer (spring and fling, in the
library AndroidX `dynamicanimation`), and what could Casita take from it? The last section, [Implications for
Casita](#implications-for-casita), ranks concrete, testable changes for
`src/io/github/thomasschulze/casita/animation/` and says what to leave as it is.

**Status.** The code builds item 4 of the implications: a landing's wobble starts at the touchdown. It keeps the
existing `Easing.settle` rather than adding the `Easing.ring` proposed there, as the preview showed the landing squash
still reading as an impact, and `LandingWobbleTest` holds it. Items 1 and 2 are built too: `Spring` is the one exact
spring, which `PoseSmoother`, the body's trail (`BodyTrail`, ADR 0020) and what is left of `RoofDrag`, now `RoofDip`,
share, and `SpringTest` holds it. The body's slower spring got 20 rad/s, not the 22 item 2 suggests. Items 3 and 5 were
dropped by the owner, as they would hardly ever be seen. The system's animation scale is decided in ADR 0032. The
proposals start from version 3.6.1, in which the roof's spring was `RoofDrag`.

This note builds on [animation-principles.md](animation-principles.md) [E] (springs in §6) and
[bending-body.md](bending-body.md) [B] (the follow-through spring, its item 2) and does not repeat them.

## How this was researched, and how far to trust it

- **The source was read, not only the guides.** The library's Java files were read in full at one fixed androidx commit
  and compared with the sources jars of 1.1.0 (stable) and 1.2.0-rc01 from Google's Maven. The spring and fling formulas
  are the same in all three.
- **The maths was run.** `SpringForce` from both released AARs was driven next to Casita's `PoseSmoother` on a desktop
  JVM, through reflection, as the method is not public.
- **Not opened:**
  - **m3.material.io** answered with a page that says only "This website requires JavaScript". Material's values come
    from its two source repositories instead [10][11].
  - **developer.android.com/…/animations/physics-based-animation**, a guessed address, does not exist (404).
    The overview links to the spring and fling guides, which were read, and to the API reference, for which the source
    was read instead.
- **Numbers marked "computed here"** come from the cited formula, or from Casita's classes compiled into a scratch
  harness. Settle times are for a step from rest, until the value stays within 2 % of the step. Nothing was tried on a
  device, and no code in the repository was changed.

## Summary

1. **The point of physics-based animation is the change of mind.** A new target changes the force, not the speed, so the
   motion carries on smoothly [1]. Casita's lean, bend and slide already do this. `PoseSmoother`'s spring and the
   library's critically damped branch agree to 0.000002° over 90 frames and three changes of target (computed here).
2. **Android's stiffness is ω².** Casita's `LEAN_FREQUENCY = 20` is ω in rad/s, so it is 400 in Android's units, exactly
   Compose's `StiffnessMediumLow` [8]. The 40 rad/s at damping 0.6 of `RoofDip` and `BodyTrail`'s upper spring is 1600.
3. **The library solves the underdamped spring exactly too**; `RoofDrag` approximated it in sub-steps in 3.6.1 and lost
   a fifth of its overshoot. The closed form was the thing to take, above all for the bend's springs, and `Spring` has
   it.
4. **The library itself is not usable here.** It needs a `Looper` and the `Choreographer`, keeps its own time and hides
   the solver. It is also in maintenance mode [4].
5. **One place does what Google warns about:** `StepAside` turns its speed round in one frame when its target changes
   mid-glide. It is cheap to fix, but rare.

## 1. The model and the API

**What it is for.** Google's advice is that animations "should maintain momentum when their target changes and make
smooth transitions during any changes" [1]. An `ObjectAnimator` has a fixed duration. To give it a new target you cancel
and restart it, which "creates an abrupt stop in the animation, and a disjointed movement afterwards". In a
physics-based animation "the change in the target value results in a change in force. The new force applies on the
existing velocity, which makes a continuous transition to the new target" [1]. Compose's guide gives the same reason:
`spring` "guarantees the continuity of velocity when target value changes amid animations" [7].

**The classes.** `DynamicAnimation` is the base: start value, start velocity, minimum and maximum, listeners.
`SpringAnimation` is driven by a `SpringForce` (stiffness, damping ratio, final position). `FlingAnimation` slows a
starting speed by friction "proportional to an object's velocity" [3].

**The constants** [5], all for a unit mass, as the solver uses only ω = √stiffness and the damping ratio ζ:

| Stiffness | Value | ω, rad/s (computed here) | | Damping ratio | Value | Overshoot (computed here) |
| --- | --- | --- | --- | --- | --- | --- |
| `STIFFNESS_HIGH` | 10 000 | 100 | | `DAMPING_RATIO_HIGH_BOUNCY` | 0.2 | 52.7 % |
| `STIFFNESS_MEDIUM` (default) | 1500 | 38.7 | | `DAMPING_RATIO_MEDIUM_BOUNCY` (default) | 0.5 | 16.3 % |
| `STIFFNESS_LOW` | 200 | 14.1 | | `DAMPING_RATIO_LOW_BOUNCY` | 0.75 | 2.8 % |
| `STIFFNESS_VERY_LOW` | 50 | 7.1 | | `DAMPING_RATIO_NO_BOUNCY` | 1 | 0 % |

Overshoot is exp(−πζ/√(1 − ζ²)), whatever the stiffness. The defaults are a bouncy spring: 16 % past, settled in about
209 ms (computed here).

**Start velocity** is in the property's units per second and defaults to 0. It is meant for handing over a gesture's
speed [2]. A fling with no start velocity ends on its next frame [5].

**When it ends.** The caller sets the *minimum visible change*. The defaults are 1 pixel, 0.1 degree, 1/256 of alpha and
1/500 of scale [5]. For other properties the rule is the range of the value divided by the range in pixels [3]. A spring
ends once its distance is below 0.75 × that change *and* its speed is below 62.5 times that distance per second, that is,
less than the threshold in a 16 ms frame. It then jumps exactly onto the target [5]. A fling tests only the speed [5].

## 2. The maths in the source

With x the distance from the target, v the speed and t the time step, `SpringForce.updateValues` [5] picks one of three
exact solutions of x'' = −ω²x − 2ζωv:

- **Underdamped, ζ < 1.** ω_d = ω√(1 − ζ²), and x(t) = e^(−ζωt) · (x₀ cos ω_d t + ((ζω x₀ + v₀)/ω_d) sin ω_d t).
- **Critically damped, ζ = 1.** x(t) = (x₀ + (v₀ + ωx₀) t) · e^(−ωt).
- **Overdamped, ζ > 1.** γ± = −ζω ± ω√(ζ² − 1), and x(t) = A e^(γ₋t) + B e^(γ₊t), with B = (γ₋x₀ − v₀)/(γ₋ − γ₊) and
  A = x₀ − B.

The speed is the derivative of each. The state after one step is the start of the next.

- **Fling.** v(t) = v₀ e^(−4.2 f t) and x(t) = x₀ + (v(t) − v₀)/(−4.2 f), with f the friction, 1 by default [5]. So a
  fling travels v₀/(4.2 f) in all, with a time constant of 238 ms at friction 1. At 2000 px/s it covers 465 px in 894 ms
  (computed here).
- **A fling is Casita's `Easing.approach`, seen from the other side.** The distance left shrinks exponentially in both.
  The body rate (0.18 a frame, 84 ms) is a fling of friction 2.8 and `SunGlide` (1 s) one of 0.24 (computed here).
- **Frame gaps.** The step is the whole time since the last frame, in milliseconds, with no upper limit. An exact
  solution needs none: one step of 96 ms and six of 16 ms agree to 0.00000001 (computed here). The first frame only notes
  the time. 1.2.0-rc01 also treats time running backwards as no time [5]. Casita caps a gap at 100 ms by choice.
- **A new target mid-flight.** `animateToFinalPosition` takes half the next frame with the old target and half with the
  new, as an approximation of a target that moved in between [5]. `PoseSmoother` gives the whole frame to the new target,
  half a frame (8 ms) ahead.
- **The end rule can swallow a small overshoot.** The spring may be stopped on its first pass through the target, if that
  is slow enough. At 60 fps with ω = 40 and ζ = 0.6 a move needs at least 11 visible changes before its overshoot shows
  at all (computed here).
- **The system's animation scale.** On Android 13 and later the library divides time by the user's animator duration
  scale. At 0 it jumps to the end [5].

## 3. Related first-party material

- **Compose** has the same constants plus `StiffnessMediumLow` (400), "the default stiffness for springs used in
  enter/exit transitions", and its default spring does not bounce (ζ = 1) [8]. Its solver has the same three branches.
  The useful difference is the form: `FloatSpringSpec` gives the value as a **pure function of the time played**, the
  start, the target and the start speed [8]. That fits ADR 0001: an act may use a spring with no state, read off its
  clock.
- **Material 3** names springs by speed and by purpose. *Spatial* springs move or reshape things and may overshoot.
  *Effects* springs, for color and opacity, must not, so all have ζ = 1 [10]. Small parts get the fast spring, full-screen
  moves the slow one [10].
- **The stretch at the end of a list** (`EdgeEffect`, read at Android 16) is the platform's own squash and stretch. It
  uses the underdamped solution with ω = 24.657 and ζ = 0.98, which is as good as no overshoot. For the last 8 px it
  switches to a constant 200 px/s, because "instead of landing very slowly, a better experience is achieved if the final
  destination is arrived at quicker" [9].
- **`OverScroller`** (read at Android 7.0) is no spring. A fling follows a precomputed spline, the overshoot past an edge
  a parabola with constant deceleration, and the way back the cubic 3t² − 2t³, which is Casita's `Easing.smooth` [12].

**Casita next to them, in the same units** (computed here from the cited constants):

| Spring | Stiffness (ω²) | ω, rad/s | ζ | 90 % after | Overshoot | Within 2 % after |
| --- | --- | --- | --- | --- | --- | --- |
| **Casita: lean, bend, slide** | **400** | **20** | **1** | **194 ms** | **0** | **292 ms** |
| Compose `StiffnessMediumLow`, no bounce [8] | 400 | 20 | 1 | 194 ms | 0 | 292 ms |
| Platform edge stretch [9] | 608 | 24.7 | 0.98 | 154 ms | 0.0 % | 227 ms |
| Material standard, slow spatial [10][11] | 300 | 17.3 | 0.9 | 197 ms | 0.2 % | 271 ms |
| Material standard, default spatial [10][11] | 700 | 26.5 | 0.9 | 129 ms | 0.2 % | 178 ms |
| Material expressive, default spatial [11] | 380 | 19.5 | 0.8 | 153 ms | 1.5 % | 193 ms |
| Material expressive, fast spatial [11] | 800 | 28.3 | 0.6 | 83 ms | 9.5 % | 210 ms |
| **Casita: roof dip, upper body trail** | **1600** | **40** | **0.6** | **59 ms** | **9.5 %** | **149 ms** |
| Library default [5] | 1500 | 38.7 | 0.5 | 55 ms | 16.3 % | 209 ms |

Casita sits where Google's own springs sit: the body between Material's slow and default, the roof tip with the bounce of
Material's bounciest spring and twice its stiffness, as a small part should be.

## 4. Is the library usable here?

No, for five independent reasons:

- **The layers.** `animation/` may import only `java.util`, and `android/` only `android`, the SDK and Casita
  (`config/checkstyle/import-control.xml`). `androidx` is allowed nowhere.
- **The build.** `tools/build.py` compiles against the SDK jar and the Android platform alone and dexes only Casita's own
  classes. It resolves no Maven dependencies and has no shrinker.
- **The time.** An animation takes its time from a per-thread handler that needs a `Looper` and the `Choreographer`, and
  `start()` throws on any other thread [5]. The desktop preview and the tests have neither. The value would depend on when
  the animation was started rather than on the frame's time, against ADR 0001. A custom frame scheduler can be plugged in,
  but not the time itself [5].
- **The solver is hidden.** `updateValues` is package-private [5], so the maths cannot be used without the machinery.
- **Weight and future.** The library needs `androidx.core` 1.1.0 and `androidx.collection` 1.4.2, and from 1.2.0-rc01
  Kotlin's standard library [6]. The AAR is 40 kB, but core and collection add 681 kB and 776 kB before shrinking [6],
  against a Casita package of 113 kB (3.5.1) and a 4 MB limit. It "is in maintenance mode and will only receive critical
  fixes" [4].

The other limits would have been met: 1.1.0 needs API 21 and 1.2.0-rc01 needs API 24 [6], and both compiled here under
`--release 8`. Whether Kiosk Satellite already carries these classes was not checked; the plugin SDK does not offer them.

The closed forms above are a few lines of `java.lang.Math`. Casita's `Spring` has the two it needs.

## Implications for Casita

In order of value per risk. A change that shows needs its numbers in the page in `docs/` that covers it and in the
manifest, and a look through `/preview`.

### 1. One exact spring, shared, for the roof drag and the bend to come

- **Change.** Move `PoseSmoother.Spring` into a small class of its own in `animation/`, with a frequency and a damping
  ratio, and add the underdamped branch from §2. `PoseSmoother` keeps ω = 20, ζ = 1. `RoofDrag` gets ω = 40, ζ = 0.6 in
  place of its loop of 1/240 s sub-steps. Its caps, the landing impulse, the 100 ms limit and the snap to rest stay.
- **Why.** The sub-steps damped more than the constants said: the tip swung 7.5 % past instead of 9.5 %, and was up to
  6.6 % of a step away from the exact solution (computed here). For a pull as large as the cap that was 0.002 house
  widths, under one drawn step of 0.0025, so this alone will hardly show. Its worth is in item 2.
- **It replaces advice in [B].** Item 2 there proposes a fixed step with a carried remainder and interpolation, as Spine
  and Live2D do. With the exact solution none of that is needed: the spring is the same at every frame rate. What still
  differs a little is the pull, as `BodyTrail` measures speeds from frame to frame.
- **Test.** A new `SpringTest`: one step of 96 ms equals six of 16 ms within 1e-5, for ζ = 1 and 0.6; the peak from rest
  is 1.095 ± 0.002 at ζ = 0.6 and never above 1 at ζ = 1; a new target changes the speed by nothing at that instant.
  `RoofDragTest`, now `RoofDipTest`, and `PoseSmootherTest` stay green.
- **ADRs.** None against it. ADR 0002 bars an underdamped spring from the smoother, and the smoother keeps ζ = 1.

### 2. The bend's follow-through spring: start from these values

[B]'s item 2 describes the change, its tests and the new ADR it needs. This research adds numbers for its slower, lower
spring (computed here):

| ω, rad/s | Android stiffness | ζ | 90 % after | Overshoot | Within 2 % after |
| --- | --- | --- | --- | --- | --- |
| 18 | 324 | 0.6 | 131 ms | 9.5 % | 330 ms |
| **22** | **484** | **0.6** | **107 ms** | **9.5 %** | **270 ms** |
| 25 | 625 | 0.6 | 94 ms | 9.5 % | 238 ms |
| 19.5 (Material expressive, default [11]) | 380 | 0.8 | 153 ms | 1.5 % | 193 ms |

- **Suggestion.** ω = 22 and ζ = 0.6. A 4° swing then passes rest by 0.38°, just more than one 0.25° step of the drawn
  bend. At ζ = 0.8 it would pass by 0.06° and never show.
- **Do not copy the library's end rule.** With 0.25° as the visible change it would stop that swing after about 138 ms,
  on its first pass through rest, before the overshoot (computed here). The much tighter rule of `RoofDrag`, now
  `RoofDip`'s, is the one to follow.

### 3. `StepAside` keeps its speed when it changes its mind

- **Now.** The glide eases a linear progress, so a new target halfway turns the speed from +3.3 to −3.3 glides a second
  in one frame: Google's "abrupt stop … and a disjointed movement afterwards" [1]. In 3.6.1 the roof showed it: in a
  1280 × 800 landscape the house moves 0.47 of its width, and the tip was thrown across by 0.025 house widths in one
  frame, nearly its whole cap of 0.03 (computed here).
- **Change.** On a new target, start a cubic from the present place *and speed* to rest at the target, over the same
  450 ms: p(u) = p₀(2u³ − 3u² + 1) + 450 ms · v₀(u³ − 2u² + u) + p₁(3u² − 2u³). From rest this is `Easing.smooth`
  itself, so an ordinary glide draws as before. Turned halfway, it runs on to 0.64 of the way, then comes back; the tip
  moves at most 0.008 a frame. Clamp it to 0..1, as several changes of mind in a row could reach −0.08 or 1.08 (computed
  here).
- **Why not a spring.** To be 99 % there in 450 ms a critically damped one needs ω = 14.75. It peaks at 5.4 glides a
  second instead of 3.3, pulls the roof 1.6 times as hard, never quite arrives, and changes every glide (computed here).
- **Cost.** A glide turned halfway takes 450 ms, not 225 ms. Turned from coming back to going aside, the house first
  drifts up to 0.15 of the way on toward the panel, for about 100 ms (computed here).
- **Test.** `StepAsideTest`: turned halfway, the speeds 1 ms before and after differ by under 5 %; the amount stays in
  0..1 over random turns; 450 ms after the last turn it is exactly 0 or 1. `turnsBackFromWhereItIs` asserts "a
  quarter out is a quarter back" and must change.
- **ADRs.** In line with ADR 0004: no glide passes its target. It is worth little in daily use, as a turn needs a new
  interaction or an announcement within 450 ms of the text that announced a panel.

### 4. A landing's wobble starts at the landing

- **In 3.6.1.** `FlipAct` landed upright at 1520 ms, and at 1900 ms its tilt speed jumped from 0 to 75° a second with
  nothing to push it (computed here). `SkateRide` did the same 220 ms after its landing. In physics-based motion only a
  force changes the speed, and the force is the impact. That conclusion is this note's, not Google's.
- **Change.** Add `Easing.ring`, the underdamped spring struck at time 0, as a pure function of the time: A e^(−ζωt) sin
  ω_d t. Start it at the touchdown. With A = 3°, 3.6.1's period of 0.25 s and ζ = 0.2 (Android's "high bouncy",
  stiffness 658) it swings 2.2°, −1.2°, 0.6°, −0.3° and is under 0.1° after 663 ms. In 3.6.1 it swung 2.9°, −2.4°, 1.6°,
  −0.8°. Fade the last of it out, so it ends at exactly 0. The sneeze's and the yawn's shakes are the house's own doing,
  so they keep `Easing.settle`.
- **Test.** `FlipActTest`: except at take-off and touchdown, the tilt speed changes by under 30° a second between
  samples 5 ms apart. The somersault's own turn needs up to 22, 3.6.1's wobble broke it with 75. Check in `/preview`
  that a swing during the 40 ms hold does not weaken the impact; if it does, start at the release, 100 ms after
  touchdown.
- **ADRs.** In line with 0001 and 0004, as it lives in the act.

### 5. `SunGlide` gathers speed

- **Now.** A first-order ease, so a sun corrected by 20° sets off at once at 20° a second.
- **Change.** The spring of item 1 with ω = 1.69 and ζ = 1. It is 90 % there after the same 2.3 s, but peaks at 12.4° a
  second after 0.6 s. Behind the real sun (0.25° a minute) it trails by 1.2 s instead of 1.0 s, which cannot be seen
  (computed here). Low value: it happens when the first reading arrives or a setting changes.
- **Test.** After a 20° correction the first 60 fps frame moves under 0.02° (now 0.33°), it never passes the target, and
  30 and 60 fps agree.

### Leave as it is

- **`PoseSmoother`'s spring.** It already is the library's critically damped branch, at a stiffness Google uses for
  transitions. ADR 0002 and its ban on overshoot stand.
- **The squash and the lift on their first-order rate.** One detail is new. ADR 0002 says a spring lags the voice by about
  45° more. That holds for ω = 20 (46° more at 5 Hz), but at ω = 45 (stiffness 2025) the lag is the same, 70° against 69°,
  while it arrives in 86 ms instead of 193 ms and bounces 1.9 times as high (computed here). So the lag alone does not rule
  out every spring. It does not justify reopening the ADR either: the body would then move faster than the face (0.13 s),
  and nothing found here shows that these two start with a visible jolt.
- **`RoofDip`'s constants and its rest rule.** The bounce matches Material's fast expressive spring, and the rule is
  about 19 times stricter than the library's would be (0.0001 against 0.0019 house widths, for a visible step of 0.0025).
  It costs about 120 ms more of motion and cannot cut off a swing (computed here).
- **`Easing.backOut` on the wow's pop.** It goes 10 % past after 128 ms; a spring with the same peak would be ω = 30.5,
  ζ = 0.59 (computed here), close to Material's fast expressive one. `backOut` also ends exactly on time, which an act
  needs.
- **Flings.** Nothing in Casita is thrown by a hand, and `Easing.approach` is the same curve.

### Decided since

- **The system's animation scale.** The library follows it from Android 13 on [5]; Casita does not read it. ADR 0032
  decides that a kiosk set to "remove animations" does not calm the house. The *Gestures* setting comes close to it, in
  the voice skin only.

## Sources

Types: **primary (full text)** = the owner's whole page or file, read; **primary** = the owner's text or code, the parts
used read; **internal** = this repository. All read in December 2026. The androidx files are cited at commit `09c4b25`
(2026-12-17).

1. Android Developers. "Introduction to animations", section "Physics-based motion".
   <https://developer.android.com/develop/ui/views/animations/overview?hl=en#physics-based>. **Primary**, the English
   version of the page the question started from. It still says "Android Support library"; the library is AndroidX today.
2. Android Developers. "Animate movement using spring physics".
   <https://developer.android.com/develop/ui/views/animations/spring-animation?hl=en>. **Primary (full text).** It names
   the constants without their values; those are in [5].
3. Android Developers. "Move views using a fling animation".
   <https://developer.android.com/develop/ui/views/animations/fling-animation?hl=en>. **Primary (full text).** It gives
   the smallest visible rotation as "1/10 pixel"; the source says degrees [5].
4. Android Developers. "Dynamicanimation" release notes.
   <https://developer.android.com/jetpack/androidx/releases/dynamicanimation?hl=en>. **Primary (full text).** 1.1.0
   stable since April 9, 2025; 1.2.0-rc01 of December 16, 2026.
5. androidx, `dynamicanimation`, package `androidx.dynamicanimation.animation`. **Primary (full text)** of the Java files:
   - [`SpringForce.java`](https://github.com/androidx/androidx/blob/09c4b2528b87824b537e0092ee73ab0db0697dc7/dynamicanimation/dynamicanimation/src/main/java/androidx/dynamicanimation/animation/SpringForce.java#L272):
     constants from line 40, `updateValues` at 272.
   - [`SpringAnimation.java`](https://github.com/androidx/androidx/blob/09c4b2528b87824b537e0092ee73ab0db0697dc7/dynamicanimation/dynamicanimation/src/main/java/androidx/dynamicanimation/animation/SpringAnimation.java#L262):
     the half-and-half step for a new target, and the end.
   - [`FlingAnimation.java`](https://github.com/androidx/androidx/blob/09c4b2528b87824b537e0092ee73ab0db0697dc7/dynamicanimation/dynamicanimation/src/main/java/androidx/dynamicanimation/animation/FlingAnimation.java#L194):
     `DragForce`, with the −4.2.
   - [`DynamicAnimation.java`](https://github.com/androidx/androidx/blob/09c4b2528b87824b537e0092ee73ab0db0697dc7/dynamicanimation/dynamicanimation/src/main/java/androidx/dynamicanimation/animation/DynamicAnimation.java#L671):
     visible changes from line 274, `doAnimationFrame` at 671.
   - [`AnimationHandler.java`](https://github.com/androidx/androidx/blob/09c4b2528b87824b537e0092ee73ab0db0697dc7/dynamicanimation/dynamicanimation/src/main/java/androidx/dynamicanimation/animation/AnimationHandler.java#L83):
     the handler per thread, the `Choreographer`, the duration scale.
6. Google's Maven repository, `androidx.dynamicanimation:dynamicanimation` 1.1.0 and 1.2.0-rc01: metadata, POMs, AARs
   (manifest, class files) and sources jars.
   <https://dl.google.com/dl/android/maven2/androidx/dynamicanimation/dynamicanimation/maven-metadata.xml>. Sizes of
   `androidx.core:core:1.1.0` and `androidx.collection:collection-jvm:1.4.2` from the same host's HTTP headers.
   **Primary.**
7. Android Developers. "Customize animations" (Compose).
   <https://developer.android.com/develop/ui/compose/animation/customize?hl=en>. **Primary**, the parts on `spring`.
8. androidx, Compose `animation-core`, same commit. **Primary**:
   [`Spring` in `VectorizedAnimationSpec.kt`](https://github.com/androidx/androidx/blob/09c4b2528b87824b537e0092ee73ab0db0697dc7/compose/animation/animation-core/src/commonMain/kotlin/androidx/compose/animation/core/VectorizedAnimationSpec.kt#L846),
   [`SpringSimulation.kt`](https://github.com/androidx/androidx/blob/09c4b2528b87824b537e0092ee73ab0db0697dc7/compose/animation/animation-core/src/commonMain/kotlin/androidx/compose/animation/core/SpringSimulation.kt#L124),
   [`FloatAnimationSpec.kt`](https://github.com/androidx/androidx/blob/09c4b2528b87824b537e0092ee73ab0db0697dc7/compose/animation/animation-core/src/commonMain/kotlin/androidx/compose/animation/core/FloatAnimationSpec.kt#L133).
9. AOSP, `EdgeEffect.java` at `android-16.0.0_r1`, constants and `updateSpring`.
   <https://android.googlesource.com/platform/frameworks/base/+/refs/tags/android-16.0.0_r1/core/java/android/widget/EdgeEffect.java#749>.
   **Primary.**
10. Material Components for Android 1.14.0, `docs/theming/Motion.md`, "Springs".
    <https://github.com/material-components/material-components-android/blob/1.14.0/docs/theming/Motion.md>. **Primary.**
    The standard scheme's values.
11. androidx, Compose Material 3, tokens version 41.1.19, same commit. **Primary (full text)**:
    [`ExpressiveMotionTokens.kt`](https://github.com/androidx/androidx/blob/09c4b2528b87824b537e0092ee73ab0db0697dc7/compose/material3/material3/src/commonMain/kotlin/androidx/compose/material3/tokens/ExpressiveMotionTokens.kt),
    [`StandardMotionTokens.kt`](https://github.com/androidx/androidx/blob/09c4b2528b87824b537e0092ee73ab0db0697dc7/compose/material3/material3/src/commonMain/kotlin/androidx/compose/material3/tokens/StandardMotionTokens.kt).
    Material's design site, m3.material.io, was **not read** (it needs JavaScript).
12. AOSP, `OverScroller.java` at `android-7.0.0_r1` (API 24), class `SplineOverScroller`.
    <https://android.googlesource.com/platform/frameworks/base/+/refs/tags/android-7.0.0_r1/core/java/android/widget/OverScroller.java#538>.
    **Primary.**

- **[E]** [animation-principles.md](animation-principles.md), **[B]** [bending-body.md](bending-body.md), and the ADRs
  in [../adr/](../adr/). **Internal.**
