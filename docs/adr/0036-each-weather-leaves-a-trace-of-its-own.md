# Each weather leaves a trace of its own

The rain leaves its traces on the glass and in the scene (ADR 0035), and the user asked for the same from every weather. Snow
is no water, though: it stays where it falls. So each kind of weather leaves what it would, on the same surfaces, and
weathers in which nothing falls leave nothing.

- **Snow stays lying, so the show remembers it.** `SnowFollower` steps the `SnowCover` of a frame (ADR 0001): how thick the
  cap lies on each slope of the roof, about 0.038 house widths when full, and when the last slab let go. A slope lets go when
  the house moves faster than 0.55 house widths a second or leans more than 7.5° to that side, a bend counting for 70 %, else by
  itself after 50 to 90 seconds, slush after 7 to 14. How the slab slides, breaks and crumbles follows from the time since
  then. So a hop that shakes the house also clears its roof.
- **The cap grows out of the drawn edge.** It is measured at 49 places across the roof that `HouseSurface` finds, and hangs
  over the edge in soft tongues, so it bends, squashes and turns with the house. A slab is drawn by the function that drew the
  cap, moved down the slope, so nothing changes shape at the moment it lets go.
- **A lump that has left the eave is on its own,** whatever the house does next. `OffTheEave` remembers where it left, as
  `LooseDrops` does for the rain (ADR 0035).
- **On Pixelguy snow lies where he does not move it himself:** on his hair and, behind his head, on his shoulders and his hood,
  never on his arms, hands or face, which the palette's indices of his topmost cells tell. He shakes it off as he tumbles.
- **Sleet leaves both,** what the rain in it does and slush, which is half as thick as snow, greyer, and creeps.
- **No weather reaches Pixelguy under his open parachute.** `AllTraces` holds this for all of them.
- **Snow keeps to the frame budget** of ADR 0012 with at most 5 fills on the house, 2 on a sprite and 8 calls on the glass.

## Consequences

- `SnowTracesTest` holds the cap to the drawn roof in every act and every turn, the faces and Pixelguy's skin free, the
  slab to an area that never jumps from one frame to the next, and the calls to their number. `SnowCoverTest` holds when a
  slope lets go and that no change of weather jumps.
- A dance leaves the roof bare within its first hops, so a full cap is seen mostly in pauses and calm acts.
- A snowy frame makes three small objects more, the snow cover and its two slopes; the traces themselves make none.
- The user has not tested it on a device.

## Considered options

- **A cap read off the clock,** which lets go every so often. Not taken: one that stays put through a hop looks glued on.
- **A crest of snow drawn once and moved with the house.** Not taken: it stands off the roof as soon as the house bends or turns.
- **Snow on the rope, and a pile on the floor.** Not taken: nothing stays on a rope that swings, and Casita floats, so there
  is no floor to pile on.
- **A gleam on the glass in sunny weather, frost on a clear night.** Not taken: `sunny`, `partlycloudy`, `cloudy` and
  `clear-night` leave no trace, as the user chose. A gleam would be a second highlight beside the light of ADR 0009, and on a
  wall it reads as a reflection of the room; frost needs a temperature, which Casita does not read, and would be wrong in
  summer.
