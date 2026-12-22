# The walls bulge as the house squashes, derived in render, with the area kept

A squash that only scales the house reads as a box pressed flat, not a soft body. In a drawn squash the sides bulge.
`WallBulge` bows both walls out as the house squashes: nothing for a squash below 3 %, so a breath or a nod leaves
the walls straight, then a bow that grows with the squash beyond that: the curve's control point moves out half a house
width for each unit of squash, so the middle of each wall moves out half as far, at most 0.03 house widths, reached at a
15 % squash. A stretch leaves the walls straight. The squash is read off the pose's own scales,
√(scaleY / scaleX) − 1 (`Pose.squash`), apart from its size and turn (ADR 0016), so the bow follows every act, gesture and mood that squashes, with nothing to set.

The bow adds area. `HouseShape.heightScale` pays for it by drawing the bowed house that much lower: the resting area
divided by the bowed area, found once for each bow step (0.0025 house widths). So squash and stretch still keep the
area, as ADR 0003 asks. The floor stays planted, because `BodyFrame` scales the height about the floor.

## Consequences

- The bow is worked out in `render/`, from the pose. `Pose` has no channel for it, so `animation/` knows nothing of it,
  and a squash that ADR 0003's `ActAreaTest` passes still keeps its area as drawn.
- The bow, the bend (ADR 0006), the counter bend and the roof's dip share one quantized shape key in `HouseShape`.
- The face rides the squash, and the walls' bow does not touch it.

## Considered options

- **A `bulge` channel in `Pose`, for acts to set.** Rejected: every squash already says how far it presses the house,
  and a second number could disagree with it.
- **Keeping the area by narrowing the house rather than lowering it.** Rejected: the bow already widens the walls, and
  narrowing the floor would undo the bulge just where it shows.
