# The house's size and its turn are channels of their own, apart from the squash

Squash and stretch keeps the house's area (ADR 0003), but a pose had only a width and a height, so an act that drew the
house smaller, or turned it about its upright axis, multiplied that into the same two numbers. The area then changed on
purpose, and `ActAreaTest` had to list five acts as exceptions, among them the board tricks, whose landings squash
hardest and were hardly checked.

`Pose` has three separate things: the squash (`scaleX`, `scaleY`), the `size`, wide and high alike, and the `turn` of a
solid house in degrees, with the `twist` its trailing roof adds (ADR 0033). `drawnScaleX` and `drawnScaleY` multiply the first two
together for whoever draws or measures the whole house: `BodyFrame`, the body trail, the legs and feet under its hips,
the thought bubbles, the board's shadow and the disguise. `HouseShape` takes only the squash, the bend and the dip,
as the outline's shape does not depend on its size. The `turn`
is no part of `drawnScaleX`: how wide a solid house looks follows from its depth, and what hangs beside it does not narrow.

## Consequences

- `ActAreaTest` runs every act and has no exceptions. A second check there keeps every act's size at or below 1.
- `Pose.squash()`, and with it the walls' bow (ADR 0007), sees only a real squash, not a turn. The 2 % by which
  a house sinks after a spin bow no wall, as that starts past 3 %.
- The somersault, the board tricks and the moonwalk set `size`; every spin, the dance party's and the
  moonwalk's, sets `turn`. The house swells with a loud voice while listening, as `size`.
- A spin stretches the house about 5 % through `squashOrStretch`, so it grows slimmer as well. The turn trail does
  that, not the act (ADR 0033).
- The somersault's shrink follows its turn, not the clock: upright the house is its own size, and from 45° on
  it is 16 % smaller. On the diagonal its corners reach farthest.
- An act multiplies onto the size it finds, and adds to the turn, as it adds to the lean it finds.
- The breath and the speaking bounce, in the gestures, and the nod scale width and height by themselves, by up to
  4 %. They are not acts, so `ActAreaTest` does not see them.
- The user has tested it on a device.

## Considered options

- **A width of its own for a flat turn**, 1 facing you, −1 showing the mirror side. Dropped: every spin shows a solid house
  (ADR 0033).
- **A size channel alone.** Rejected: the turn itself changes neither size nor squash, and they would have stayed on the list.
- **Keep the list.** Rejected: an act on it could gain or lose area by mistake without a test noticing.
