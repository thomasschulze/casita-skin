# Casita ignores Android's animation scale

Android lets a user slow its animations down or turn them off: the animator scale in the developer options, and *Remove
animations* among the accessibility settings, which sets that scale and two others to 0. Casita does not read them and
moves at its own pace whatever they say.

Kiosk setup guides often turn Android's animations off to make a tablet feel faster, not because its user wants a still
picture. A house that followed the scale would stand frozen on such a kiosk and look broken. Kiosk Satellite had that
standstill in its Weather Mood and undid it ([research note](../research/android-animation-framework.md)).

## Consequences

- Nothing in the code reads the scale. The motion is read off the clock (ADR 0001), not driven by Android's animators, so
  the scale cannot reach it by accident either.
- Someone who turns animations off because motion troubles them still sees Casita move. In the voice skin the *Gestures*
  setting calms the body; the screensaver has no such switch.
- A part driven by one of Android's animators would stop at a scale of 0, so none is used for Casita's motion.

## Considered options

- **Follow the scale.** Rejected: it says too little about why it was set, and on a kiosk it mostly means speed.
- **A setting that follows it, off by default**, as Weather Mood has. Not taken: nobody has asked for it. It is the way to go
  if someone does.
