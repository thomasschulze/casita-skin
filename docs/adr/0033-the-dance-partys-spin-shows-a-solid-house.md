# The dance party's spin shows a solid house

A spin that squeezes the whole drawing by the cosine of its angle looks like a card on a stick: the house narrows to a
sliver, its face with it, and its mirror image comes round where its back should be. The owner asked for a spin that looks
like a real thing turning. The research is in [research/spinning-house.md](../research/spinning-house.md): a solid's outline
never gets narrower than its depth, its front slides sideways as it turns, and sides in tones of their own say more about
depth than perspective does.

In `DanceMove.SPIN` the house turns by `Pose.turn`, an angle in degrees, and `SolidHouse` draws it 0.6 house widths deep:

- **Its form.** The outline carried back in depth, its front and back edges rounded over 0.09 house widths, seen level and
  without perspective. It shows its front or its blank back, one wall and one slope of the roof. On its way round it is
  between 0.60 and 1.10 house widths wide, before the move's 4 % stretch slims it. The parts lie side by side, the wall and the slope reaching 0.02 under the
  front, and the front goes all the way to the far edge and the floor.
- **Its face** goes with the front, as narrow as the front looks, and is not drawn once the front is edge-on. The eyes stay
  open, so the turn can be followed.
- **Its light.** Each side takes a tone by how much more or less it faces the light than the resting front does, up to 11 %
  toward white or 66 % toward a dark tone of the house's own color. The front and back darken by at most 25 %, so the face
  stays clear. The tones fade with the light, to no less than half, and go in
  steps of a sixty-fourth, so a spin does not push every other blend out of those the painter keeps. The shading's blend and the golden sheen (ADR 0011)
  stay where the resting house has them, as the light does not turn with the house.
- **Its timing**, in beats of the move: from 0.4 to 0.9 it winds up 15° to the left, until 3.1 it turns to 366°, and by 3.5
  it has settled at 360°.

## Consequences

- At 0° and 360° the resting house is drawn, by the same calls. A hundredth of a degree from there the front has its
  outline and its colors, so the spin starts and ends without a jump (`SolidHouseTest`).
- The house turns first and bends after (ADR 0006), so a sway or a trailing body bends as it does at rest.
- A corner reaches farther out than a wall, so the music notes keep up to 0.12 house widths farther from the house while it
  is turned, those that start low the most.
- A turned house changes its shape on every frame. It is filled as three changing polygons through one path, without
  keeping an outline; their colors change too, so the painter makes new blends for about a second and a half. What that
  costs on a tablet has not been measured.
- The turn is counted the short way round and scaled by the move's strength, so it must be at rest while the strength is
  below 1; `ShowAnimatorTest.theDancePartySpinsOnceRoundAsASolidHouse` checks it.
- The spins of the moonwalk, in its act and in the dance party, are flat (`SpinTurn`). They last 0.4 to 0.6 s, too short
  for a wind-up, and stand on legs.
- No act turns the house as a solid thing in its disguise, as pixel Casita or on legs, and those do not turn with it.

## Considered options

- **The flat card, no narrower than its depth.** Rejected: the face still squeezes and comes round mirrored.
- **A soft body whose outline hardly changes while the face slides round it.** Cheaper, and it keeps the pointed roof, but
  the face looks as if it slides over a house that stands still.
- **Android's `Camera`.** Rejected: it turns a flat drawing into a flat drawing in perspective, and `render/` draws
  without Android.
- **One dark body under the front.** Rejected: its edge would shine through around the front's as a darker rim.
- **The blend squeezed and turned with each side.** Rejected: the light would turn with the house, and the sheen would jump.
- **Eyes shut, as in the other dances.** Rejected: open eyes show which way it turns.
