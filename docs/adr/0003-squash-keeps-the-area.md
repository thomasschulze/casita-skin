# The house squashes and stretches keeping its area

Squash and stretch reads as a soft body only if the volume stays: taller means slimmer. So every act, and the flinch at
lightning, squashes through `Pose.Builder.squashOrStretch`, which keeps the area exactly. What draws the house smaller or
turns it on purpose, the somersault, the board tricks, the spins, the moonwalk and the listening swell, does so through
channels of their own, `size`, `turnWidth` and `turn` (ADR 0016), not through the squash. The gestures' breath and speaking
bounce and the nod set the scales directly with `Pose.Builder.scale`, by at most 4 %; they are not acts.

## Consequences

- A new act that squashes uses `squashOrStretch`. `ActAreaTest` runs every `Act`, with no exceptions, and fails on any
  change of area by the squash.
- Keeping the area makes a stretch slimmer than independent scales of the same height would. The amounts are set for
  that: wow 7 %, yawn 8 %, ponder 6 %.
- The walls' bow on a squash (ADR 0007) and the bend (ADR 0006) keep the area too, so, but for the size and the turn, the drawn area matches
  what `ActAreaTest` measures from the scales.

## Considered options

- **Width and height scaled independently.** Rejected: acts and the weather's moods gained or lost up to 6 % of the
  house's area, and a stretch read as a box growing, not a soft body.
- **A list of acts in `ActAreaTest` excepted from the check, for those that shrink or turn the house.** Rejected: an act
  on the list could change its area by mistake unseen. The size and the turn became channels of their own (ADR 0016).
