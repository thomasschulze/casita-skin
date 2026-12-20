# How Casita moves

Casita is a rigid house drawn in code, so it has none of a drawn character's freedom to bend. What it has is a lean, a
squash or stretch, an offset, its eyes and its mouth, all set per frame in a `Pose`. This page says how the classic
principles of character animation map onto those few controls, where each lives in
`src/io/github/thomasschulze/casita/animation/`, and which test holds it in place. The sources, with how far each could be
checked, are in [research/animation-principles.md](research/animation-principles.md); the decisions with their
trade-offs are in [adr/](adr/).

## The layers of a frame

1. **Gesture** (one per `Phase`): the pose the house moves toward, read off the clock (ADR 0001).
2. **`PoseSmoother`**: eases from the last frame's pose toward it. The eyes lead, the face follows, the body follows the
   face, the sleepy grey settles last (overlapping action). The lean and the sideways slide ride a critically damped
   spring, so they ease out of the old pose as well as into the new (ADR 0002).
3. **Blinks**, the `Blinker`'s and the gesture's own, which `GestureBlink` plays to their end across a change of phase
   (ADR 0005), then the **hop** and the **perk-up**, laid over the eased pose so none of them lingers.
4. In the screensaver, the **act** shapes the pose after that, then the weather's **mood**.
5. The renderer adds the **roof drag**, a spring on the roof's tip driven by the finished pose (follow-through).

## Principle by principle

| Principle | In Casita | Guarded by |
| --- | --- | --- |
| Squash and stretch, keeping the volume | `Pose.Builder.squashOrStretch`; every act and mood uses it, with uniform scales only where listed (ADR 0003) | `HopTest.keepsItsAreaThroughout`, `ActAreaTest`, `WeatherMoodTest.moodsKeepTheArea` |
| Anticipation | `Hop`'s crouch, `Nod`'s lift before the dip, `SneezeAct`'s 1.5 s breath before a 120 ms snap, `WowAct`'s forward dip, `FlipAct`'s crouch held until take-off | `HopTest.springsFromTheCrouchStraightIntoTheStretch`, `FlipActTest.staysCrouchedUntilItTakesOff` |
| Timing and holds for impact | `Hop` and `FlipAct` hold the deepest landing squash about 40 ms before letting go | `HopTest.holdsTheLandingSquashForAFewFrames`, `FlipActTest.holdsTheLandingSquash` |
| Slow in and slow out | `Easing.smooth` and `Easing.keyed` in the acts; the spring in `PoseSmoother` | `EasingTest.keyedEasesFromKeyToKey`, `PoseSmootherTest.theLeanEasesOutOfItsOldPoseAndIntoTheNew` |
| Follow-through: overshoot and settle | `Easing.backOut` (10 % past at 58 % of the way) on the wow's eyes and the perk-up's swing back; `Easing.settle` for the wobble after a landing or a sneeze; the roof drag (ADR 0004) | `EasingTest`, `WowActTest`, `PerkUpTest`, `RoofDragTest` |
| Overlapping action | `PoseSmoother`'s staggered rates: eyes 90 % in about 0.09 s, face 0.13 s, body 0.19 s, grey 0.36 s | `PoseSmootherTest.theEyesLeadTheBodyFollowsAndTheGreySettlesLast` |
| Staging and silhouette | each act's key pose changes the outline: a lean, a squash, an offset; the somersault turns near the top of its jump and lands upright, inside the figure's room | `CasitaRendererTest.actsThatLeaveTheFloorStayInsideTheFigure` (somersault and board tricks) |
| Eyes: saccades | `Glance` rests 0.6 to 3 s, then darts in 30 ms for a small step, up to 80 ms from one side to the other; through the eyes' easing that shows as 0.10 to 0.13 s | `GlanceTest.restsThenDarts`, `GlanceTest.dartsTakeLongerTheFurtherTheyGo` |
| Eyes: blinks | `Blinker` shuts in 55 ms and opens in 105 ms every 2.5 to 6 s; `Glance` adds a blink to about half its large darts, for 12 to 20 a minute in all | `BlinkerTest`, `GlanceTest.blinksWithAboutHalfTheLargeDarts`, `CasitaAnimatorTest.blinksAtANaturalRateAndWithLargeDarts`, `CasitaAnimatorTest.aDartBlinkPlaysToItsEndAndStartsOnlyWithItsDart` |
| The moving hold | breath, sway and the wandering eyes keep every gesture alive at rest | `CasitaAnimatorTest.breathesSmoothlyAfterWeeks` |
| Exaggeration | the wow's eyes grow by half, the perk-up's by 15 %; the sneeze shakes itself off | `ShowAnimatorTest` |

## Rules for new motion

- **Squash with `squashOrStretch`.** A uniform scale goes on the list in `ActAreaTest` with its reason.
- **Give a big action a wind-up in proportion**, and keep the wind-up through to the release; let it go at the release,
  not before.
- **Hold an impact for two or three frames** (33 to 50 ms) before the recovery.
- **Overshoot where an act arrives at a pose it then holds**, with `Easing.backOut`, never through `mix` or `window`,
  which clamp it. Not in the smoother, not on the glide aside (ADR 0004).
- **Keep it a function of the clock.** State goes into an animator (ADR 0001).
- **Check the figure's room** for anything that turns or leaves the floor; add the act to
  `CasitaRendererTest.actsThatLeaveTheFloorStayInsideTheFigure`.
- **Look at it** with `/preview`, and state the new numbers in README.md.

## Not done yet

The research ranks a few more practices that are not in the code: smooth noise on the period and depth of the idle
loops so they do not repeat exactly, a lean that follows a large dart of the eyes, curved paths where an act moves x and
y with one curve (the sneeze), a parabolic rather than half-sine jump, and a silhouette check of every act's key poses.
Two deeper changes would remove special cases that are there now: laying fast, voice- or clock-driven effects (darts,
the nod) over the pose after the smoother, as blinks already are, so their timing shows as set; and a uniform size
channel in `Pose`, apart from the squash, so `ActAreaTest` needs no list of exceptions and the somersault's shrink can
follow its turn rather than the clock.
