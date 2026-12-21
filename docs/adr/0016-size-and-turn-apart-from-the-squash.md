# The house's size and its turn are channels of their own, apart from the squash

Squash and stretch keeps the house's area (ADR 0003), but a pose had only a width and a height, so an act that drew the
house smaller, or turned it about its upright axis, multiplied that into the same two numbers. The area then changed on
purpose, and `ActAreaTest` had to list five acts as exceptions, among them the board tricks, whose landings squash
hardest and were hardly checked.

`Pose` now has three separate things: the squash (`scaleX`, `scaleY`), the `size`, wide and high alike, and the
`turnWidth`, 1 facing you, near 0 edge-on and −1 showing the mirror side. `drawnScaleX` and `drawnScaleY` multiply them
together for whoever draws or measures the house: `BodyFrame`, `HouseShape`, the roof drag and the feet under its hips.

## Consequences

- `ActAreaTest` runs every act and has no exceptions. A second check there keeps every act's size at or below 1.
- `Pose.squash()`, and with it the walls' bow (ADR 0007), sees only a real squash, not a spin's narrow width.
- The somersault, the board tricks and the moonwalk set `size`; both spins set `turnWidth`. The house still swells with a
  loud voice while listening, now as `size`.
- The dance party's spin stretched 4 % taller at its height without getting slimmer. It keeps its area now.
- The somersault's shrink now follows its turn rather than the clock: upright the house is its own size, and from 45° on
  it is 16 % smaller. On the diagonal its corners reach farthest.
- An act multiplies onto the size and turn it finds, as it adds to the lean it finds.
- The breath, the speaking bounce and the nod still scale width and height by themselves in the gestures, by up to 5 %.
  They are gestures and not acts, so `ActAreaTest` does not see them.

## Considered options

- **A size channel alone.** Rejected: the spins change neither size nor squash, and they would have stayed on the list.
- **Keep the list.** Rejected: an act on it could gain or lose area by mistake without a test noticing.
