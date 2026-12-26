# Motion is read off the clock; only the animators keep state

Gestures and acts are pure functions of the moment: a `Gesture` reads only its `Moment`, an act's `Choreography` only
the milliseconds since it began, and irregular things in them (eye darts in `Glance`, lightning through `Beats`) come
from hashed noise on the clock rather than from a random generator. State lives only in the animators (`CasitaAnimator`,
`ShowAnimator`) and the parts they own: the `PoseSmoother`'s current pose and speeds, the level envelope, the hop, the
nod, the perk-up, `GestureBlink`, the follow-through, and in the screensaver the weather overlay, how wet the rain has made the scene
(`WetnessFollower`, ADR 0035), how much snow lies on it (`SnowFollower`) when it hailed and when it was windy last (`Bouts`) and how much mist the fog has left (`MistFollower`, all ADR 0036), the bop to music, the
swing of Pixelguy's hair (`HairSwing`, which steps through its act from the start and so still depends on the moment
only, ADR 0034) and the show's schedule. The only random generators, those of the `Blinker`, the babbling mouth
(`Babble`) and the schedule, are parts of an animator too. We chose this so that one gesture instance can be shared by
every animator, the sky and the house agree on a moment without talking to each other, the same moment always draws the
same picture (which is what lets `/preview compare` prove a change left the drawing alone), and the tests can sample any
moment without playing the frames before it.

## Consequences

- Outside the animators only the drawing of the traces (ADR 0035 and 0036) remembers what happened, as only it knows the
  outlines: where a thing let go of a sprite or the rope or left the roof (`LooseDrops`, `OffTheEave`), what is over early
  (`SpentRounds`) and what sticks (`StuckLeaf`, `LeavesOnSprites`). So a picture with traces drawn alone may lack some, such
  as the drops that fall from Pixelguy and the hailstones that have hopped off a sprite, or show one that is over in the
  show. Every other picture follows from its moment alone.
- Anything that must react to what happened a moment ago (easing toward a new target, a spring, the body's trail) goes
  into an animator, not into a gesture or an act.
- Variation is drawn from `Easing.noise` with a salt per use, and `Salt` lists them all with the numbers each takes. A
  new kind of variation adds a constant of its own there, or it moves in lockstep with an existing one: `Easing.noise`
  accepts no bare number, and `SaltTest` fails when two constants take the same one.
