# Weather leaves traces on the glass and in the scene

The rain fell behind the house and before it, and touched nothing. The user pointed at another screensaver of Kiosk
Satellite, on which rain drips down the screen, and asked for the same here, then for rain that drips onto Casita,
Pixelguy and everything else in the scene, and last for the same from every weather. The other screensaver's code is
under a license that allows no derived work, so only its look was the model.

What a weather leaves is a **trace**, and `WeatherTraces` is the one place where a weather adds its own: it is asked
right after each thing is drawn what lies on it, on the house, the rope, a pixel sprite and at last the glass, before
everything. `AllTraces` holds one for each kind of weather that leaves any: `RainTraces` is the rain's, `SnowTraces` the
snow's, and sleet has a share in both.

- **Traces lie on what was drawn, not on a model of it.** `HouseSurface` finds the edge of the roof in the outline that
  was just filled, or in the rows of the turned and twisted `SolidHouse`, and carries places on the front as the face is
  carried. `SpriteSurface` is given the cells a sprite was just painted with and finds the topmost one in each column. So
  neither a new act nor a new frame, face or shape of hair needs a line about rain.
- **How wet it is belongs to the show.** `WetnessFollower` steps the `Wetness` of a frame (ADR 0001): water comes within
  8 seconds of rain and dries within 12, and a show that starts in the rain is wet through at once. Each rainy weather
  has a share in it and what is seen is mixed by the shares, so no change of weather jumps. What lands stops with the
  rain; what clings and runs outlasts it.
- **Two clocks run the water.** The glass's runs 1.4 times as fast in a storm and 1.5 times when pouring. The house's
  runs at 0.7 (sleet) to 1.6 times (pouring) its usual speed and up to 7 times faster yet while the house hops, shakes or
  turns, which so shakes the water off. Neither ever runs back.
- **The face stays free.** No drop clings to the glass or runs down it before Casita's face; the runs on the wall pass
  beside the eyes, and beside the disguise. No drop hangs or falls before Pixelguy's face.
- **Water on the wall is pale and soft.** A run is a small bead with a shaded underside and a gleam, and over it a wet
  track in the sky's light at an eleventh to a third of its strength, which fades upward.
- **Water on a pixel sprite is pixels,** 1 or 2 cells large and on the sprite's grid, and so is water on pixel Casita, in
  its cells.
- **No weather reaches Pixelguy under his open parachute.** `AllTraces` holds this for all of them.
- **Snow stays lying, so the show remembers it.** `SnowFollower` steps the `SnowCover` of a frame: how thick the cap lies on
  each slope of the roof, up to 0.038 house widths, and when the last slab let go. A slope lets go when the house moves faster than
  0.55 house widths a second or leans more than 7.5° to that side, else by itself after 50 to 90 seconds, slush after 7 to 14. How the
  slab slides, breaks and crumbles follows from the time since then alone. So a hop
  that shakes the house also clears its roof.
- **The cap grows out of the drawn edge.** It is measured at 49 places across the roof that `HouseSurface` finds, and hangs
  over the edge in soft tongues, so it bends, squashes and turns with the house. A slab is drawn by the function that drew the
  cap, moved down the slope, so nothing changes shape at the moment it lets go.
- **On Pixelguy snow lies where he does not move it himself:** on his hair and behind his head on his shoulders and his hood,
  never on his arms, hands or face, told by the palette's indices of his topmost cells. It is shaken off as he tumbles.
- **All traces share the frame budget** of ADR 0012. `Painter.fillShapes` fills all drops of one color in one call, which
  takes the water on the house to 5 fills and that on a sprite to 1, the snow on the house to 5 and on a sprite to 2. In return fewer drops fall through the air.

## Consequences

- `RainTracesTest` holds the runs to the house in every act, turned and twisted too, and off the face, the glass and
  Pixelguy clear of theirs, him dry under his open parachute, and that nothing lands after the rain. `WetnessTest`
  holds that no change of weather jumps and no clock runs back, `HouseSurfaceTest` and `SpriteSurfaceTest` that the
  surfaces lie where the drawing ends. `SkyBudgetTest` looks at each rain and at snow giving way to each weather, as what
  the first left is still there.
- `SnowTracesTest` holds the cap to the drawn roof in every act and every turn, the faces and Pixelguy's skin free, the
  slab to an area that never jumps from one frame to the next, and the fills to their number. `SnowCoverTest` holds when a slope lets go
  and that no change of weather jumps.
- A weather to come adds a value of its own beside `Wetness`, with its follower, an implementation of `WeatherTraces`
  and a line in `AllTraces`.
- Without rain or snow nothing is asked of the surfaces, and every picture is as it is without traces. The voice skin has no weather.
- A wet frame makes one new object, the surface's `BodyFrame`; the traces themselves make none.
- One path over the whole house is one call, but not a free one. The preview fills 60 drops as one path in twice the
  time of 60 circles, and Android 7 may rasterize each changing path into a texture as large as its box.
- The user has not tested it on a device.

## Considered options

- **Each drop a call of its own.** Not taken: pouring rain leaves some 60 drops on the house alone, on a frame that has
  about 60 calls to spare.
- **Traces that know each act and each frame.** Not taken: a table of roof lines, hands and hems would have to follow
  every change of a pose or a sprite.
- **One number for how wet it is.** Not taken: sleet, rain, pouring rain and a storm differ in kind, as pouring has the
  most runners and a storm fewer clinging drops than rain, so no single number orders them.
- **Runs on the wall in the drops' dark shade and bright light.** Not taken: they read as dark lines with a white dot.
- **A cap read off the clock,** which lets go every so often. Not taken: a hop with a full cap that stays put looks glued on.
- **A crest of snow drawn once and moved with the house.** Not taken: it stands off the roof as soon as the house bends or turns.
- **Snow on the rope, and a pile on the floor.** Not taken: nothing stays on a rope that swings, and Casita floats, so there
  is no floor to pile on.
- **A gleam on the house in sunny weather, frost on a clear night.** Not taken: `sunny`, `partlycloudy`, `cloudy` and `clear-night`
  leave no trace, as the user chose. A gleam would be a second highlight beside the light of ADR 0009, and on a wall it reads
  as a reflection of the room; frost needs a temperature, which Casita does not read, and would be wrong in summer.
- **Water on signs, such as the notes and the thought bubbles, and on Pixelguy under his parachute.** Not taken: signs are
  not things in the scene, and the open parachute is an umbrella.
