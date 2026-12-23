# The loops of a house at rest never repeat exactly

A house at rest breathes and sways on sines, which come back the same every few seconds. Nothing alive does that, and a
kiosk shows them for hours. A breath or a sway is a `Loop`: smooth noise shifts each round in time by up to 14 % of
it, and makes it up to 20 % shallower. The noise is read off the clock like the wave itself, one number for each round
with a smooth way between them, so a loop keeps no state (ADR 0001) and the same moment gives the same pose.

The breaths and sways of the idle, listening, thinking, speaking, sleeping and dozing gestures use it, each with a
`Salt` of its own.

## Consequences

- A round lasts 86 to 114 % of its period. The idle breath goes from 3.2 to 3.5 s, so that every breath lasts 3 to 4 s,
  within the 12 to 20 a minute of people at rest.
- Noise only ever takes from the depth, so the reach each gesture states and the checks of the figure's room still hold.
- A gesture reads its loop once a frame, so the lean, the bend and the slide that share one stay in step.
- The loops jump once when the clock comes round after 18.6 hours.
- The user has tested it on a device.

## Considered options

- **Noise in place of the wave.** Rejected: a breath should still be told from its rhythm, only not from a metronome's.
- **Unevenness that goes deeper as well as shallower.** Rejected: every stated degree would grow with it.
- **The same for the speaking mouth's shape, the look around while dozing and the accents.** Left out: the first is
  covered by the voice, and the other two are not breaths or sways of the body.
