# Fast motions keep their own timing past the smoother

`PoseSmoother` blends one phase's pose into the next, but every motion inside a phase went through it as well. It rounded
off what is fast on purpose: a dart of the eyes set at 30 to 80 ms showed as 100 to 130 ms, and a nod lost over a quarter
of its depth, its bend deepest about 20 ms after its dip.

The gaze now eases only across a change of phase. As the phase changes, `PoseSmoother.retarget` takes the distance between
where the eyes look and where the new gesture has them look, and that distance melts away at the eyes' rate, 35 % for
each 1/60 s. The gesture's own gaze passes untouched under it. For a gesture whose eyes rest on one spot that is exactly
the blend there was before.

The nod is laid over the eased pose, as the hop and the perk-up are: `Nod.applyToFace` moves the gaze and
`Nod.applyToBody` the bend, the dip and the squash.

## Consequences

- A dart shows in the 30 to 80 ms `Glance` sets for it. `CasitaAnimatorTest.theDartsShowExactlyAsTheyAreSet` holds that.
- A change of phase starts from the gaze on screen, also in the middle of a dart or of another blend, so the eyes never
  jump; `theGazeNeverJumpsAtAChangeOfPhase` tries every pair of phases.
- The nod's parts are deepest in the same frame, 200 ms in. Its amounts came down to what was seen before: a bend of 2.9°
  instead of 4°, a dip of 0.025 house widths instead of 0.035, a squash of 0.032 instead of 0.045 and 0.225 instead of 0.25
  down for the eyes. The lift before it is a fifth of the dip instead of three tenths, of which half was seen.
- The nod slows into its rest by itself now, as nothing rounds its stop off.
- A nod runs to its end when the house stops speaking in the middle of it, as a dart's blink does.
- A gesture must move its own gaze smoothly, as nothing smooths it afterwards.
- A large dart now ends about when the lid of its blink (ADR 0005) shuts, so the lid hides much of it, as in people.

## Considered options

- **A method on `Gesture` that lays its darts over the eased pose, with a class that fades them across a change of phase.**
  Rejected: the blend above gives the same picture without either.
- **The same for the squash and the lift.** Rejected: ADR 0002 keeps the speaking bounce and the listening pulse on the
  body rate, in step with each other and with the voice.
