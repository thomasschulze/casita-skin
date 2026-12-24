# Overshoot and settle live in the acts and cues, never in the smoother or the glide aside

Follow-through says an arrival passes its pose and comes back. Casita gets it where an act or cue knows the pose it
arrives at: the eyes and stretch of `WowAct` overshoot their growth by a tenth and settle, and the perk-up's "ear" swings a
tenth past the listening lean, both with Penner's back ease (`Easing.backOut`, s = 1.70158). It is kept out of
`PoseSmoother` and out of `StepAside`, where an overshoot would carry the house toward the result panel it is making
room for and would apply to every change of phase rather than to the moments that deserve emphasis.
The body's trail (ADR 0020) swings past too, but only after a fast motion, and while the house steps aside a third as far. So does the roof of a solid house after a spin (ADR 0033).

## Consequences

- `Easing.backOut` passes 1, so it must not go through `Easing.mix` or `Easing.window`, which clamp to 0..1; multiply
  by it instead.
- It leaves 0 at speed s + 3. Where a jolt would show (the turn at the top of the perk-up), feed it a `smooth`ed
  progress so it starts at rest.
