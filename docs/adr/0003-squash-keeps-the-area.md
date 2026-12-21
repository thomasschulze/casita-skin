# The house squashes and stretches keeping its area; uniform scales are the listed exceptions

The list of exceptions is gone: ADR 0016 gives the size and the turn channels of their own, which those acts and the
listening swell set now. The breath and the speaking bounce set the scales directly.

Squash and stretch reads as a soft body only if the volume stays: taller means slimmer. Several acts and the weather
moods scaled width and height independently and gained or lost up to 6 % of the house's area, so they now go through
`Pose.Builder.squashOrStretch`, which keeps the area exactly. A few acts change the house's size on purpose, and each
was named with its reason in `ActAreaTest`: the somersault and the board tricks draw the house smaller in the air so its
turned corners stay inside the figure's room, the dance party's spin narrows it to a sliver, and the moonwalk stands it
on legs at a smaller size. Plain `Pose.Builder.stretch` stayed for those uniform scales and for the gestures' gentle
voice-driven swell and breath.

## Consequences

- A new act that squashes uses `squashOrStretch`. `ActAreaTest` runs every `Trick` and fails on any change of area by
  the squash.
- Keeping the area makes a stretch slimmer than the old independent scales did. The amounts were trimmed (wow 7 %,
  yawn 8 %, ponder 6 %) so the widths stay close to before.
- The walls' bow on a squash (ADR 0007) and the bend (ADR 0006) keep the area too, so, but for the size and the turn, the drawn area matches
  what `ActAreaTest` measures from the scales.
