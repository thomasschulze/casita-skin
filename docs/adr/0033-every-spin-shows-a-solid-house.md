# Every spin shows a solid house

A spin that squeezes the whole drawing by the cosine of its angle looks like a card on a stick: the house narrows to a
sliver, its face with it, and its mirror image comes round where its back should be. The owner asked for a spin that
looks like a real thing turning. The research is in [research/spinning-house.md](../research/spinning-house.md): a
solid's outline never gets narrower than its depth, its front slides sideways as it turns, and sides in tones of their
own say more about depth than perspective does.

In the dance party's spin (`DanceMove.SPIN`) and in every spin of the moonwalk, in its act and in the dance party
(`MoonwalkRoute`), the house turns by `Pose.turn`, an angle in degrees that `SpinTurn` works out for both, and
`SolidHouse` draws it 0.6 house widths deep. The house is soft: as its floor turns, its body trails (`TurnTrail`).

- **Its form.** The outline carried back in depth, its front and back edges rounded over 0.09 house widths, seen level
  and without perspective. The front and the back swell by 0.04 house widths each, within the 0.6, so that a twisted
  house has no hard waist at the height where it is edge-on; facing you the swell does not show. The roof is as deep as
  the floor. `SolidForm` holds these numbers. The house shows its front or its blank back, one wall and one slope of the
  roof. On its way round it is between 0.60 and 1.07 house widths wide, before the stretch slims it or the moonwalk
  draws it 12 % smaller. The parts lie side by side, the wall and the slope reaching 0.02 under the front, and the front
  goes all the way to the far edge and the floor.
- **Its softness.** The floor turns as the act says, and with it the hips; the roof is left behind, evenly up the house
  (`Pose.twist`): by up to 18° in the dance party's spin, 28° in the moonwalk act's and 31° in the dance party's
  moonwalk. As the turn stops, the roof swings on past the front, by up to 1.5°, 4.5° and 6°, and settles: it is within
  1.5° after 0.45 s and exactly still after 0.9 s. As it spins the house also stretches by about 5 %, keeping its area,
  and as it stops it sinks by up to 2 %. Two springs give both, of 18 and 15 rad/s, damped 0.4 and 0.35, pulled by how
  fast the house turns up to 26° and 5 %. No act sets a twist, and only a turn makes one.
- **Its face** goes with the front, each feature as narrow as the front looks at its height, and not drawn once that is
  less than 6 % of its width. In the dance party the eyes stay open, so the turn can be followed; the moonwalk act shuts
  them with its "ooh".
- **Its light.** Each side takes one tone by how much more or less it faces the light than the resting front does, up to
  11 % toward white or 66 % toward a dark tone of the house's own color. The front and back darken by at most 25 %, so
  the face stays clear. The tones fade with the light, to no less than half, and go in steps of a sixty-fourth, so a
  spin does not push every other blend out of those the painter keeps. The shading's blend and the golden sheen (ADR
  0011) stay where the resting house has them, as the light does not turn with the house.
- **Its timing.** The floor turns straight away, easing in and out, once round and no farther (`Easing.smooth`): the
  dance party's spin to the right in 1.25 s, from the move's second beat on, the moonwalk act's in 0.6 s and the dance
  party's moonwalk in 0.4 s.
- **On legs** it turns the way the shoes swing round through the front: to the left when they pointed right, to the
  right when they pointed left. The hips lie in the middle of its depth and swing round with it, the feet under them
  (`Legs.hipX`).

## Consequences

- At 0° and 360°, untwisted, the resting house is drawn, by the same calls. A hundredth of a degree from there the front
  has its outline and its colors, so the spin starts and ends without a jump (`SolidHouseTest`).
- The house turns first and bends after (ADR 0006), so a sway or a trailing body bends as it does at rest.
- A corner reaches farther out than a wall, so the music notes keep up to 0.12 house widths farther from the house while
  it is turned, those that start low the most.
- A turned house changes its shape on every frame. It is filled as three changing polygons through one path, without
  keeping an outline; their colors change too, so the painter makes new blends for as long as the spin lasts and up to
  0.9 s more, until the twist is gone. Near a quarter or a half turn a twisted house shows both sides that give way to
  each other, each at its own rows, so it is four polygons there, for a moment five. What that costs on a tablet has not been
  measured.
- The twist and the body trail (ADR 0020) do not double: the one turns the house about its upright axis and feels only
  the turn, the other curves it across the screen and feels everything but the turn. The turn trail goes on last, so the
  roof's dip and the body trail do not take its stretch for a motion of the body.
- The feet stay where the act put them, and the hips over them turn with the floor; the stretch moves the hips by less
  than 0.01 house widths.
- Another depth is a change of the numbers in `SolidForm`; `SolidHouseTest` takes them from there.
- The owner has seen the trailing body in the preview; it has not been tested on a device.
- The turn is counted the short way round and scaled by the move's strength, so it must be at rest while the strength is
  below 1; `ShowAnimatorTest.theDancePartySpinsOnceRoundAsASolidHouse` checks it.
- In 0.4 s the house turns up to 22° from one frame to the next at 60 frames a second, and 45° at 30.
- The shoes swing half round while the house goes once round, so while it shows its back they point toward you. There is
  no drawing of a shoe from behind.
- No act turns the house in its disguise or as pixel Casita, and those do not turn with it.

## Considered options

- **A thinner house**, 0.38 house widths deep with a roof that narrows toward its ridge, or 0.25. Rejected by the owner
  after seeing both in motion next to 0.6.
- **The flat card, no narrower than its depth.** Rejected: the face still squeezes and comes round mirrored.
- **A soft body whose outline hardly changes while the face slides round it.** Cheaper, and it keeps the pointed roof,
  but the face looks as if it slides over a house that stands still.
- **Android's `Camera`.** Rejected: it turns a flat drawing into a flat drawing in perspective, and `render/` draws
  without Android.
- **One dark body under the front.** Rejected: its edge would shine through around the front's as a darker rim.
- **The blend squeezed and turned with each side.** Rejected: the light would turn with the house, and the sheen would
  jump.
- **A wind-up and an overshoot of the turn itself**, 15° to the left first and 6° too far at the end. Rejected by the
  owner after seeing it: the spin should turn straight away, and the two make it last longer. The roof's swing past the
  front takes no time from the act.
- **A stiff house**, turned as one piece. Replaced: the owner asked for physics in the solid house.
- **A wobble in depth as it lands, or growing wider with speed.** Not taken: the house faces you at every landing, so
  its depth does not show, and wider would work against the stretch.
- **The moonwalk's spins flat**, as they are short and stand on legs. Rejected by the owner: every spin should look
  solid.
- **Eyes shut in the dance party's spin.** Rejected: open eyes show which way it turns.
