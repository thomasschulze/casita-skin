# The lean, the bend and the sideways slide blend on a spring; the squash and the lift do not

`PoseSmoother` used to ease every part with a first-order exponential, which starts each blend at full speed: a change
of phase jerked the house into motion. Animation's slow in and slow out asks for a start that gathers speed as well as
an arrival that slows, so the lean (`tilt`), the bend (`bend`, ADR 0006) and the sideways offset now follow a critically damped spring, updated with
its exact solution so that 30 and 60 frames a second agree. It reaches 90 % of a new target in about 0.19 s, like the
old body rate, and being critically damped it does not swing past a new target, which matters for the glide aside for a
result panel. The squash and the offset up and down keep the first-order body rate: the speaking bounce, the nod and the
listening pulse follow the voice through them, and a spring lags such a signal by about 45° more at syllable rate, so
the bounce's lift and its squash would fall out of step with each other and with the voice. The eyes, the face and the
sleepy grey stay first-order too: a dart of the eyes should snap, not wind up.

## Consequences

- The speaking nod drives both the bend (4°, ADR 0006) and the lift. Its bend rides the spring and trails its dip by
  about 25 ms at the nod's speed. If that ever shows, lay the nod over the pose after the smoother, as the hop is,
  rather than giving up the spring.
- The bend has its own spring, with the same constants as the lean's, so the two arrive together.

## Considered options

- **A spring for every body part.** Rejected for the reason above; `PoseSmootherTest` checks that the lift moves with
  the squash.
- **An underdamped spring, for overshoot.** Rejected: overshoot in the smoother would apply to every change of phase,
  including the glide toward the result panel. Overshoot belongs to acts (see 0004).
