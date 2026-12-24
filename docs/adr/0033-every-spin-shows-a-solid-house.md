# Every spin shows a solid house

A spin that squeezes the whole drawing by the cosine of its angle looks like a card on a stick: the house narrows to a
sliver, its face with it, and its mirror image comes round where its back should be. The owner asked for a spin that looks
like a real thing turning. The research is in [research/spinning-house.md](../research/spinning-house.md): a solid's outline
never gets narrower than its depth, its front slides sideways as it turns, and sides in tones of their own say more about
depth than perspective does.

In the dance party's spin (`DanceMove.SPIN`) and in every spin of the moonwalk, in its act and in the dance party
(`MoonwalkRoute`), the house turns by `Pose.turn`, an angle in degrees that `SpinTurn` works out for both, and `SolidHouse`
draws it 0.6 house widths deep:

- **Its form.** The outline carried back in depth, its front and back edges rounded over 0.09 house widths, seen level and
  without perspective. It shows its front or its blank back, one wall and one slope of the roof. On its way round it is
  between 0.60 and 1.10 house widths wide, before the dance party's 4 % stretch slims it or the moonwalk
  draws it 12 % smaller. The parts lie side by side, the wall and the slope reaching 0.02 under the
  front, and the front goes all the way to the far edge and the floor.
- **Its face** goes with the front, as narrow as the front looks, and is not drawn once the front is edge-on. In the dance
  party the eyes stay open, so the turn can be followed; the moonwalk act shuts them with its "ooh".
- **Its light.** Each side takes a tone by how much more or less it faces the light than the resting front does, up to 11 %
  toward white or 66 % toward a dark tone of the house's own color. The front and back darken by at most 25 %, so the face
  stays clear. The tones fade with the light, to no less than half, and go in
  steps of a sixty-fourth, so a spin does not push every other blend out of those the painter keeps. The shading's blend and the golden sheen (ADR 0011)
  stay where the resting house has them, as the light does not turn with the house.
- **Its timing.** It turns straight away, easing in and out, once round and no farther (`Easing.smooth`): the dance party's
  spin to the right in 1.25 s, from the move's second beat on, the moonwalk act's in 0.6 s and the dance party's moonwalk in
  0.4 s.
- **On legs** it turns the way the shoes swing round through the front: to the left when they pointed right, to the right when
  they pointed left. The hips lie in the middle of its depth and swing round with it, the feet under them (`Legs.hipX`).

## Consequences

- At 0° and 360° the resting house is drawn, by the same calls. A hundredth of a degree from there the front has its
  outline and its colors, so the spin starts and ends without a jump (`SolidHouseTest`).
- The house turns first and bends after (ADR 0006), so a sway or a trailing body bends as it does at rest.
- A corner reaches farther out than a wall, so the music notes keep up to 0.12 house widths farther from the house while it
  is turned, those that start low the most.
- A turned house changes its shape on every frame. It is filled as three changing polygons through one path, without
  keeping an outline; their colors change too, so the painter makes new blends for as long as the spin lasts. What that
  costs on a tablet has not been measured.
- The turn is counted the short way round and scaled by the move's strength, so it must be at rest while the strength is
  below 1; `ShowAnimatorTest.theDancePartySpinsOnceRoundAsASolidHouse` checks it.
- In 0.4 s the house turns up to 22° from one frame to the next at 60 frames a second, and 45° at 30.
- The shoes swing half round while the house goes once round, so while it shows its back they point toward you. There is no
  drawing of a shoe from behind.
- No act turns the house in its disguise or as pixel Casita, and those do not turn with it.

## Considered options

- **The flat card, no narrower than its depth.** Rejected: the face still squeezes and comes round mirrored.
- **A soft body whose outline hardly changes while the face slides round it.** Cheaper, and it keeps the pointed roof, but
  the face looks as if it slides over a house that stands still.
- **Android's `Camera`.** Rejected: it turns a flat drawing into a flat drawing in perspective, and `render/` draws
  without Android.
- **One dark body under the front.** Rejected: its edge would shine through around the front's as a darker rim.
- **The blend squeezed and turned with each side.** Rejected: the light would turn with the house, and the sheen would jump.
- **A wind-up and an overshoot**, 15° to the left first and 6° too far at the end. Rejected by the owner after seeing it: the
  spin should turn straight away, and the two make it last longer.
- **The moonwalk's spins flat**, as they are short and stand on legs. Rejected by the owner: every spin should look solid.
- **Eyes shut in the dance party's spin.** Rejected: open eyes show which way it turns.
