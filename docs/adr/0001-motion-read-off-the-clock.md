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

- One thing outside the animators remembers: where on the screen a drop let go of a pixel sprite (`LooseDrops`, ADR 0035).
  Only the drawing knows the sprite's outline. A wet picture drawn alone lets the drop fall from where the sprite hangs
  free in it; every dry one follows from its moment alone.
- Anything that must react to what happened a moment ago (easing toward a new target, a spring, the body's trail) goes
  into an animator, not into a gesture or an act.
- Variation is drawn from `Easing.noise` with a salt per use, and `Salt` lists them all with the numbers each takes. A
  new kind of variation adds a constant of its own there, or it moves in lockstep with an existing one: `Easing.noise`
  accepts no bare number, and `SaltTest` fails when two constants take the same one.
