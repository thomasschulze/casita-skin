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
- **A sprite has patches of snow and no flakes.** The patches on him, the cars and the parachute grow and thin where they lie; no flake is seen to come down on
  them. The snow falls behind the house and in front of it, and single flakes settle on the roof and the glass.
- **A car that has been thrown comes down bare** and gathers snow, dew and bursting drops again at his pace, about two thirds within 2.5 seconds.
  How much it carries follows from the act's time since the landing alone, `CarCrash.carries`, which its `SpriteSurface` hands to the traces.
- **Sleet leaves both,** what the rain in it does and slush, which is half as thick as snow, greyer, and creeps.
- **Hail bounces off and leaves nothing,** so all of it is read off the clock: seven stones on the roof in turn, three on
  the glass, two on Pixelguy and six on each of his things and on the other car. A stone that has left the roof or a sprite is on its own, as a lump is. The drawing
  remembers which have found nothing to hit, so that none starts in midair, and off a sprite they fall behind it, so that none passes a face.
- **What comes in rounds asks whether its round began in its weather.** `Bouts` holds when it hailed and when it was windy, the last
  time and the one before. A stone thrown while it hailed ends its fall after that, and none shows that would have been thrown before. So
  neither the hail nor the leaves need any fading in or out.
- **Fog settles where things are cold:** on the edges of the glass and under the edge of the roof. `MistFollower` carries how much, 0 to
  1, within 8 seconds of fog and for 12 after it, and all of it grows and thins by that. The mist leaves the middle of the glass clear, so
  Casita stays as sharp as in any weather. What moves in it is one drop at a time that wipes a way, in the mist as in the dew.
- **The wind blows on what it carries,** the season's own things (ADR 0037): one at a time on the slope toward it, on the glass, in Pixelguy's
  hair and on his parachute. `StuckLeaf` remembers what one was as it set out, so a passing season changes none that sticks, and
  where it was torn off, so the house does not drag it along. On the glass they stick only high up or low down, as their way in and off
  runs across the screen.
- **No weather reaches Pixelguy under his open parachute.** `AllTraces` holds this for all of them. In his car he is as
  bare of snow, so the crash test dummy brings none as he flies out of it.
- **All of it keeps to the frame budget** of ADR 0012. Snow takes at most 5 fills on the house, 2 on a sprite and 8 calls on
  the glass, hail 3, 2 and 2, fog 2, 1 and 48, wind 7, 2 and 7.

## Consequences

- `SnowTracesTest` holds the cap to the drawn roof in every act and every turn, the faces and Pixelguy's skin free, what lies on a sprite to its topmost cells, the
  slab to an area that never jumps from one frame to the next, and the calls to their number. `SnowCoverTest` holds when a
  slope lets go and that no change of weather jumps.
- `CrashedCarsTest.theWeatherComesBackSlowlyOnTheLandedWreck` holds the wreck to at most a tenth of what lay on it as it comes down, and to more and more after
  that, in snow, sleet, pouring rain and fog.
- `HailTracesTest` holds the stones out of the house in every act and every turn and off the faces, and that they come and go
  one by one with the weather; `BoutsTest` holds when it hailed.
- `FogTracesTest` holds the dew on the drawn house in every act and every turn, the mist and its drops off the face on three screens
  and the ways they wipe within the mist; `MistFollowerTest` holds how it comes and goes.
- `WindTracesTest` holds what sticks to the drawn roof in every act and every turn, on the glass off the face on three screens, and
  that none jumps, switches with the weather or changes with the year.
- A dance leaves the roof bare within its first hops, so a full cap is seen mostly in pauses and calm acts.
- A snowy frame makes three small objects more, the snow cover and its two slopes; the traces themselves make none.
- The user has not tested it on a device.

## Considered options

- **A cap read off the clock,** which lets go every so often. Not taken: one that stays put through a hop looks glued on.
- **What a car carries stepped from frame to frame,** as `SnowFollower` does it for Pixelguy, with a share each for the snow, the water and the dew.
  Not taken: the act's time gives all three without remembering anything, so they are right in a single picture too.
- **A crest of snow drawn once and moved with the house.** Not taken: it stands off the roof as soon as the house bends or turns.
- **Flakes of their own that settle on the sprites.** Not taken: a flake comes down for 1.3 seconds, and a sprite does not wait for it. Aimed at the
  place where the sprite was as it set out, 72 % of those meant for Pixelguy on foot (457 of 639 in 40 shows) end in the air before Casita, as he has gone on.
  Aimed anew in every frame, they fly sideways along with him or a car and turn up halfway down.
- **Snow on the rope, and a pile on the floor.** Not taken: nothing stays on a rope that swings, and Casita floats, so there
  is no floor to pile on.
- **Hail that fades in and out.** Not taken: a stone that grows pale in the air is no stone.
- **Hailstones that stay lying.** Not taken: they would need a pile that grows and melts, on a roof they have just rolled off.
- **Leaves that pile up on the roof.** Not taken: a wind that carries them on would not let them lie.
- **Mist over all of the glass.** Not taken: it would lie before Casita's face and take its color.
- **A gleam on the glass in sunny weather, frost on a clear night.** Not taken: `sunny`, `partlycloudy`, `cloudy` and
  `clear-night` leave no trace, as the user chose. A gleam would be a second highlight beside the light of ADR 0009, and on a
  wall it reads as a reflection of the room; frost needs a temperature, which Casita does not read, and would be wrong in
  summer.
