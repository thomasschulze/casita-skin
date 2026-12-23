# On the board and in the dances the body curves instead of tipping

The dances leaned the whole house by 9 to 18° and the skateboard tricks by 4°, stiffly around the floor's middle. On the
board that lifted a corner of the floor off a level deck, and a dancer reads better when the hips lead and the shoulders
follow ([research/bending-body.md](../research/bending-body.md), item 7). These leans go mostly into `Pose.bend` and
`Pose.counterBend`.

- **Rolling** (`SkateRide`): no tilt. A 16° counter bend with 2° of bend leans the middle of the body into the roll and
  brings the top nearly upright again: an S over a flat floor.
- **Ollie** (`OllieAct`): the floor tips with the board, by up to 18°, and the top bends back by 60 % of that.
- **Dance act, step touch and lean** (`DanceMove.sway`): the floor tips 4°, 3° and 6°, the top 9°, 8° and 14° further. A
  counter bend of 14°, 12° and 12° runs a quarter of a sway ahead, so the lower half already goes to the new side as the top
  passes the middle.
- **Twist**: 5° of tilt and a 16° counter bend at the same time, so the middle turns further than the top.

## Consequences

- In the dances the top of the house turns about as far as a straight lean of the same sway would, in the twist a third
  as far. On the board it turns 2° while rolling and about 7° in the ollie, while the floor tips up to 18°. Its tip travels less far to the
  side, as a curve is shorter across than a straight lean.
- The outline changes on nearly every frame of the plain dance, 62 times a second, and 28 to 35 times a second on the
  board and in the dance party. Only about a third of those come back from the cache (`HouseShape.KEPT`):
  the dances repeat, but the calm sway of 2.5° goes on under them and shifts their shapes. On the user's kiosk they run
  smoothly. If they stutter on a slower one, fading that sway out while an act plays, as the lean after a far look is,
  would bring nearly all of them back.
- `SCurveTest` holds the flat floor on the deck, the ollie's more upright top, the hips' lead and that the twist turns the
  middle further than the top.
- The user has tested it on a device.

## Considered options

- **Leaving the S to the trailing body (ADR 0020).** Rejected: it curves back against the motion by up to 1.8° of counter
  bend, too little to read as a dancer's hips.
- **Curving the other moves too**, the head toss of rocking out, the finale's pose and the moonwalk's lean. Left as they
  are: they are short, held still or small, and the moonwalk's lean must keep the hips over the legs.
- **The landing wobble as a bend.** Left as a tilt: after a hard landing the house rocks on its board, floor and all.
