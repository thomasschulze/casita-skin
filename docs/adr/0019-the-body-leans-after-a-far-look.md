# A calm house leans after a far look

When someone looks far to one side, the eyes get there first and the head follows. In the idle gesture Casita's body
leans up to 1.5° toward where the eyes rest, once they rest more
than 60 % of their reach to one side, and only if they stay there for at least 1.8 s, three slots of `Glance`. The lean starts when the longest dart, 80 ms, would be over, and goes through the
lean's spring (ADR 0002), so it trails the eyes by about 150 ms.

## Consequences

- The lean is a function of the clock, as the glance is (`Glance.farX`).
- About four times a minute the body shifts by more than 0.4°.
- The lean is too slow for the body to trail it (ADR 0020).
- An act has the eyes look where it wants, or shuts them, so while one plays the body does not lean after the idle gaze
  underneath (`Moment.acting`): it stands up within half a second as the act begins and leans again in the pause.
- The user has tested it on a device.

## Considered options

- **Following every look past 30 % or half of the reach.** Rejected: about 31 and 23 shifts a minute. The user watched a
  minute of the second and found it restless.
- **A lean while listening, thinking or speaking.** Rejected: there the eyes rest on one spot, and the gesture leans for
  its own reasons.
