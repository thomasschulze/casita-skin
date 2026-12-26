# Weather leaves traces on the glass and in the scene

The rain fell behind the house and before it, and touched nothing. The user pointed at another screensaver of Kiosk
Satellite, on which rain drips down the screen, and asked for the same here, then for rain that drips onto Casita,
Pixelguy and everything else in the scene, and last for the same from every weather. The other screensaver's code is
under a license that allows no derived work, so only its look was the model.

What a weather leaves is a **trace**, and `WeatherTraces` is the one place where a weather adds its own: it is asked
right after each thing is drawn what lies on it, on the house, the rope, a pixel sprite and at last the glass, before
everything. `AllTraces` holds one for each kind of weather that leaves any. `RainTraces` is the rain's; what the others
leave is in ADR 0036.

- **Traces lie on what was drawn, not on a model of it.** `HouseSurface` finds the edge of the roof in the outline that
  was just filled, or in the rows of the turned and twisted `SolidHouse`, and carries places on the front as the face is
  carried. `SpriteSurface` is given the cells a sprite was just painted with and finds the topmost one in each column. So
  neither a new act nor a new frame, face or shape of hair needs a line about rain.
- **How wet it is belongs to the show.** `WetnessFollower` steps the `Wetness` of a frame (ADR 0001): water comes within
  8 seconds of rain and dries within 12, and a show that starts in the rain is wet through at once. Each rainy weather
  has a share in it and what is seen is mixed by the shares, so no change of weather jumps. What lands in the scene
  stops with the rain; what clings and runs, and the drops on the glass, thin out as it dries.
- **Two clocks run the water** on the glass and on the house; that on a pixel sprite keeps to the show's. The glass's runs 1.4 times as fast in a storm and 1.5 times when pouring. The house's
  runs at 0.7 (sleet) to 1.6 times (pouring) its usual speed and up to 7 times as fast again while the house hops, shakes or
  turns, which so shakes the water off. Neither ever runs back.
- **A drop that has let go is on its own.** It falls straight down where it let go, whatever the house, the sprite or the rope does
  next. From an eave it does so by the clock, as the height of a resting eave is known. A sprite's next frame has other edges, and the rope
  swings and is pulled up, so `LooseDrops` remembers the place for the length of the fall. A drop under Pixelguy, his parachute or the rope's knot falls only if it
  was seen to hang until it let go, and once it is out of sight, as before his face, or the knot has passed it as the rope rushes in or bounces, nothing more comes of it in its round
  (`LooseDrops.forget`): none begins in mid-air. At a car's nose it falls as the clock has it.
- **Water that is added begins at the top.** As rain begins or grows, more water runs along a car and more drops slip down the rope. `SpentRounds` remembers
  the round that each of them was in while there was too little water for it, so it begins with its next one: on the car's roof or windscreen,
  in the first 35 % of its way, within 2.8 seconds, at the rope's top within 2.6.
- **A car in the air carries no water.** Nothing lands on a sports car in the air, but what has let go of it before it was thrown falls on (`SpriteSurface.leave`). The water
  still running along it ends with the throw, which `SpentRounds` remembers too, and once the car is down again the next run begins as
  one that is added does, within 2.8 seconds. `SpentRounds` also holds back a burst that the car did not carry yet as its drop came, so none shows halfway through. The
  drawing of the rain has no other state.
- **The face stays free.** No drop clings to the glass or runs down it where Casita's face rests; the runs on the wall pass
  beside the eyes, and beside the disguise. No drop hangs or falls before Pixelguy's face.
- **Water on the wall is pale and soft.** A run is a small bead with a shaded underside and a gleam, and over it a wet
  track in the sky's light at 11 to 30 % of its strength, which fades upward.
- **Water on a pixel sprite is pixels,** 1 or 2 cells wide and up to 3 high, on the sprite's grid, a drop still falling a streak of them, and so is water on pixel Casita, in
  its cells.
- **All traces share the frame budget** of ADR 0012. `Painter.fillShapes` fills all drops of one color in one call, which
  takes the water on the house to 5 fills and that on a sprite to 1. In return fewer drops fall through the air.

## Consequences

- `RainTracesTest` holds the runs to the house in every act, turned and twisted too, and off the face, the glass and
  Pixelguy clear of theirs, him dry under his open parachute, and that nothing lands on the house after the rain. `WetnessTest`
  holds that no change of weather jumps and no clock runs back, `HouseSurfaceTest` and `SpriteSurfaceTest` that the
  surfaces lie where the drawing ends. `RainTracesTest.noDropBeginsInMidAir` plays every act with Pixelguy on foot by 20 clocks and
  follows each drop of him and his parachute back to where it hung, `aDropFromTheRopeFallsStraight` each that falls from the rope, `noDropStaysBehindUpOnTheRope` that the knot leaves none above it,
  and `noRunBeginsHalfwayAsTheRainGrows` and `noDropBeginsHalfwayDownTheRope` the water that a car and the rope gain as it begins to pour; `CrashedCarsTest` holds the drops of a thrown car to where they let go,
  and that no run, drop or burst begins halfway once it is down. `SkyBudgetTest` looks at each rain, at snow, at hail, at fog and at wind giving way to each weather, as what
  the first left is still there.
- A weather to come adds a value of its own beside `Wetness`, with its follower, an implementation of `WeatherTraces`
  and a line in `AllTraces`.
- In weather that leaves no trace nothing is asked of the surfaces, and every picture is as it is without traces. The voice skin has no weather.
- Drawing a wet frame makes two small objects, the surface's `BodyFrame` and the `FigureFit` of the house at rest, and any
  frame up to three `Wetness` values, as the clocks run on in dry weather; the traces themselves make none.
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
- **Water on signs, such as the notes and the thought bubbles, and on Pixelguy under his parachute.** Not taken: signs are
  not things in the scene, and the open parachute is an umbrella.
