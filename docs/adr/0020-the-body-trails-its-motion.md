# The body trails its motion on two springs

A body that moves as one stiff piece, with at most the tip of its roof lagging behind a fast lean, bend or slide, reads
as wood. In a drawn character the whole body trails, and on the way back its halves are out of step, so it passes
through an S ([research/bending-body.md](../research/bending-body.md), item 2). `BodyTrail` reads
the finished pose, measures how fast the roof's tip moves across the body, and pulls two springs back against that: one of
40 rad/s for the upper half and one of 20 rad/s for the lower half, both damped 0.6. Their sum adds to `Pose.bend`, their
difference to `Pose.counterBend`. It goes on after everything but the turn trail (ADR 0033), in the voice skin and in the screensaver. The roof's
tip has no sideways lag of its own; only its dip on a hard stop, `RoofDip`, goes on with the trail.

## Consequences

- `BodyTrail.LOOSENESS` is the one number that says how loose Casita is. At 0.5 each fast motion bends the body by up to about 4°
  back against it, and the tip travels up to about 0.03 house widths.
- Only what moves the tip faster than 0.5 house widths a second is felt. The breath, the sways, the lean after a far look,
  the nod and the bop to music are slower, so they leave the body exactly as they set it.
- After the motion ends the body swings past its pose once, a little, and is exactly in it within 0.4 s.
- Gliding aside for a result panel it trails by at most about 1.4°, a third of the usual, and hardly swings past, so it does
  not wobble toward the panel. That keeps to ADR 0004.
- A body turning faster than 200° a second tumbles rather than leans: the trail fades and is gone at 300°, so the
  somersault does not curl up.
- A turn about the upright axis is not felt here. The solid house trails that with a twist of its own (ADR 0033).
- The springs are solved exactly (`Spring`), so the trail does not depend on the frame rate.
- In the voice skin, with Gestures off nothing trails, and when they come back it starts at rest. The screensaver has
  no such switch and always trails.
- The user has tested it on a device.

## Considered options

- **A looser body**, `LOOSENESS` 1. Rejected by the user, who compared both strengths side by side.
- **Smears on the fastest motion** (the research's item 5). Dropped by the user after seeing the body trail, which already
  softens the sneeze's snap and the wow's jerk.
- **Keeping the roof's sideways lag as well.** Rejected: the tip would lag twice.
- **One spring for the whole body.** Rejected: both halves would swing in step, a C and never an S.
- **Trailing every motion, however slow.** Rejected: the calm house would never be still, and the user had already found a
  calm house that shifts too often restless (ADR 0019).
- **Driving the springs from the speed of the body's middle.** Rejected: a lean turns the body around its floor, so its
  middle moves half as fast as the tip, and a bend hardly moves it.
