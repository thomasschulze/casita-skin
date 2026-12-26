# Pixelguy is a pixel sprite on the floor line

The Pixelguy act has a boy run, tumble and wave in front of the house, in Pixelguy climbs he climbs its roof and sits on
the tip, in Pixelguy drops in he comes down a rope onto the tip, slides down the roof and is bumped off, in Pixelguy
runs through he runs past it from the left to the right, in Pixelguy skates he does so on a skateboard, in Pixelguy
parachutes he sinks down beside it on a parachute, packs it and strolls off, in Pixelguy casts a spell he turns it into
pixel Casita, in Pixelguy drives in he stops a sports car before it, burns its tires and shoots off, and in Pixelguy
does a crash test he is a dummy that runs into it with that car, until another one throws the car on top of him. Pixelguy is an
original character of about eight: straight black hair, tousled over the forehead and the top of the ear, a baggy white
hoodie with a cuffed hood, baggy black jeans and black sneakers on black soles. He is drawn with realistic proportions,
in the look of the early VGA adventure games, so he is pixel art, drawn with the scene:

- **A scene element, carried by the frame.** Pixelguy runs far out of the figure's room, so he is not a prop of the
  pose. `ShowFrame` carries him as it carries the shooting star, and `ShowScene` draws him after the house and before
  the weather in front of it: he is in front of the house, and the rain falls in front of both.
- **Frames authored by a tool, with hand-pixeled stamps.** `tools/pixelguy/author.py` places shapes on a skeleton, two
  legs bent at the knee, two arms bent at the elbow and a roomy hoodie, samples them at the cells' centres and shades
  each part toward the light from the top right: three tones per material, a dark outline where a part meets the sky
  or a part behind it, and a tone less where a part in front casts a shadow. A cell whose four neighbours all differ
  from it takes their most common color. Over that it stamps what a skeleton cannot draw, each pixeled by hand: the
  head seen from the side, looking up, from the front and halfway between front and side, the cuffed hood from the side
  and from behind, the waving hand, the hand with its fingers spread and the hand over his mouth. The spread hand is
  pixeled level and halfway up and only mirrored or turned by quarters, so its cells stay as they were drawn. That makes
  185 frames for 42 moves.
- **The head is a layer, put on before the light.** Each frame is drawn without its head and says which head it wears,
  where its neck is, and how the head turns or is mirrored. A head is three stamps, one over the other: the skull with
  the ear, a face, and hair with the fringe over the brow. Each of his four views has nine faces; from the side and
  looking up his hair has eight shapes, facing us and halfway five, which stand in for the rest. `Pixelguy.looking` picks
  both. A fifth view, the molded head of the crash test dummy, is a skull alone, which holds its one face for all nine,
  under the side view's hair. An arm, the hood or a hand that lies over the head is marked in the frame, so the head goes
  behind it; so are the cells that close the molded head's outline where turning it tears it open. `PixelguyFigure`
  puts body and head together as color indices, and only then does the light tint them, so the figure has one outline
  and one light. It has eight rows of room below the canvas for hair that hangs down as he stands on his hands.
- **His face matches what he does, beat by beat.** Each move has the face that suits it, effort in a cartwheel, mischief
  as he sneaks, a smile as he sits, and a leg of his route puts another over it where the story asks for one: fright
  as he tips over the eave, joy once a landing holds. Apart from a blink of 0.12 seconds and a wink of 0.45, a face shows
  for at least 0.2 seconds. He winks at us, from the roof's tip and from his car; at Casita he grins. From the side a smile is
  close to neutral and a wink to mischief at his size, so there joy, effort, fright and mischief carry the story.
- **But as the crash test dummy he is a thing, and the house has the feelings.** There his one molded face never changes,
  whatever happens to him: all nine faces of the dummy's view are the same, so neither a move nor a blink can change it.
  Trunk, neck and head are one stiff piece, and his arms hang at his sides. That he is dazed shows in his body alone: he
  lies a while, gets up in four pictures of 0.375 seconds and rocks 7° back and 5° forward about his feet.
- **The dummy is orange but for his sneakers, with Pixelguy's hair.** A snug suit on the same skeleton, joints and neck of steel, a
  white ring on the shoulder, a measuring tape for a belt, and a head of its own in the suit's orange, with hollows for
  eyes, a seam and a bolt for an ear. The hair is his, the same stamps swinging on the same springs. The hair and the
  markings keep him apart from the known dummies (`docs/research/crash-test-dummies.md`).
- **His hair swings after his head** on two springs; its shapes are authored, its motion is not (ADR 0034).
- **Generated Java, one string per frame.** `src/` loads no files, so the tool writes `PixelguyFrames.java`: the 29
  colors, each frame's box in a canvas 120 by 150 cells, and its cells as one string of runs, and `PixelguyHeads.java`
  with the stamps of the heads. A string a frame stays under Java's 64 KB per constant and per method. The factors of
  the shears that turn a head are in the source too, so the device turns each cell exactly where the tool does.
  `tools/test_pixelguy_author.py` draws everything again and fails while a Java source differs.
- **Shading drawn in, the scene's light laid over it in three bands.** The tones are in the frames. The light tints each
  of the 29 colors (`PropLight.lit`), so by moonlight Pixelguy darkens with the house, and `LightBands` lays it across
  the whole figure, head and body in one, by day and by night too: three flat bands of whole cells, square to the light,
  5 % lighter toward it, 1 % lighter round his middle and 5 % dimmer away from it, less in a fainter light. Under a low
  sun they take the slight gold of ADR 0024, his hair and his trousers next to none. The bands lie about his hip and
  stay there, whichever way he turns his head and however his hair swings, so no step shows at his neck and nothing
  crawls over him. They take the light as it falls on the house at rest, so they hold still while it sways.
- **Seated he faces us.** On the roof's tip he sits with his face to us, his knees apart and his hands on them, his legs
  hanging before the house. In Pixelguy climbs he looks to the right and to the left, his head halfway for 0.12 seconds,
  then in profile for 0.66 seconds, his chest turned a little after it and one hand propped beside him. `build_front`
  places these shapes, even on both sides of his hip's column. Each side he looks to has frames of its own, with only
  the head mirrored, so his body stays put and lit from the top right as he turns.
- **On the skateboard he stands sideways.** Riding he has his chest to us and his head turned to where he rolls, his
  feet over the axles, his knees bent and his arms out, as a skater stands. Half a turn takes him through his profile,
  the board end on, until his back is to us, his head still turned the way he goes; the same three frames backwards turn
  him back on the floor. Only pushing off is he in profile, his front foot on the board. `build_ride` places these
  shapes.
- **The board is part of his frames.** It is 47 cells long, its wheels on the row his soles fill when he stands, and it
  takes no color of its own: grip in the black of his sneakers, maple in his skin tones, wheels and trucks in the
  hoodie's whites and greys. `add_board` projects it from the height of its deck, tilted on its back wheels, turned
  about the upright or rolled about its long axis. In the heelflip it rolls the opposite way to Casita's kickflip: he
  faces us, so its grip turns toward us first.
- **Mirrored to face left.** The frames face right, or us. Facing left, each frame is drawn as its mirror image about
  the hip, so the light drawn into him then falls from the top left, while the bands of the scene's light stay where they
  are. Seated and on the skateboard he is never mirrored.
- **On the floor line, upright, a cell at a time.** The canvas has 256 cells to a house width. Standing, Pixelguy is 85
  rows tall, 0.33 house widths, a third of the house's height. His soles fill the canvas's row 148, whose bottom lies on
  the house's resting floor line; a toe tipped down reaches the row below. Column 55 is his hip, which his x places
  from the house's middle where it stands in the scene, so he drifts with its slow sway and keeps his place beside it.
  The canvas stays upright on the screen and moves a whole cell at a time, as pixel art moves; his lift raises it by
  whole rows.
- **On the roof he goes with the house, still upright.** `Pixelguy.holding` says how firmly he holds on to it, 0 to 1.
  His place is given for the resting house, along `RoofLine`; the renderer adds how far the roof nearest to him has
  moved as the house breathes, bends, leans, squashes and dips its tip (`BodyFrame.roofShiftX`, `roofShiftY`), times his
  hold. The hold grows during his leap to the eave and fades during his drop, so he never jumps. He is not turned with
  the roof, so his cells stay on the screen's grid.
- **Frames by move.** A gait, walking, running, jogging, strolling, sneaking or climbing, plays its frames over and
  over, a cycle each two steps, so his feet follow the distance and never slide. The wave swings the hand out and in, a
  frame each swing, and sitting he swings his legs by turns, four frames from three drawings. Climbing down, he plays
  the climb backwards. On the skateboard a push has six frames, and on two wheels four sway his arms. Gathering his
  parachute, giggling and sliding down the roof repeat too. Every other move, a still pose, the skid, the crouch, the
  landing or a stunt, goes through its frames once as its progress goes from 0 to 1. Down the rope a hand's grip counts
  as a step does: he sinks 15 cells with each, as far as the hand that holds goes up his picture.
- **The rope is a scene element of its own.** `Rope` says how low its end is and how the part below Pixelguy's hands
  swings and snakes; `ShowFrame` carries it and `ShowScene` draws it after the house and before him. It hangs over the
  roof's tip, ten cells before his hip, and `PixelguyGrid` places both, so his hands never leave it. `RopeRenderer`
  draws it in his cells and on his grid, a dark edge, a fibre and a light strip that each run as far as the rope is
  straight, and a twist every eight rows counted from its end: a tall portrait screen shows some 600 rows of it, which
  cell by cell would cost several times what he does.
- **The parachute is a scene element of its own, with frames of its own.** `Parachute` says where it is and whether it
  is open, falling, a heap or being gathered; `ShowScene` draws it after the rope and before him.
  `tools/pixelguy/parachute.py` shades a dome of red and white panels in his cells and writes `ParachuteFrames.java`, 19
  frames: nine leans from left to right, five of it falling, the heap and four as he gathers it. Its canvas shares his
  hip's column and floor row, so its lines meet in his hands while he hangs on it. Its light is drawn in from the top
  right, as his is. Under a low sun it is gilded, lighter toward the sun and dimmer away from it as the car is, in seven
  bands across its dome; by day and by night it is only tinted. Of the rope only the light strip takes the gold.
- **The pack is part of his frames.** Two reds in his palette draw it, in his arms and on his back: his arm comes before
  its straps and his back before the pack, which one sprite behind or before him cannot do.
- **On the parachute he sways as it leans.** The open parachute leans one way as his legs swing out the other, both by
  the same number, so neither runs ahead. He sinks clear of the roof and lands 0.66 house widths left of the house's
  middle, where the narrowest usual screen still shows the heap to his left.
- **He comes from 3.4 house widths up,** above the top edge of a portrait screen 2.8 times as high as wide. A landscape
  screen shows only 0.3 house widths above the roof, so on the rope he slides fast down to 1.45 house widths and climbs
  from there, and until he can be seen the shaking rope tells that he comes. On the parachute he comes fast too and is
  down to a steady 0.42 house widths a second after 1.5 seconds, when he comes into view there, and Casita, looking up a
  second earlier, tells that he comes.
- **The spell is its sparks, a scene element of its own.** `Spell` says from the clock alone where each spark is, how
  many cells it is wide and which of six bright colors it has; `ShowFrame` carries it, and `ShowScene` draws it after
  the house and before him, so the sparks fly over the house's front but never hide his hands. Through the 0.9 seconds
  of his sweep each hand leaves a spark every 22 ms on its way round the shoulder, 4 cells wide and fading to 2 in 0.45
  seconds; as he coils, 36 of them gather in a ball 22 cells wide behind his hip; as he thrusts, a volley of 16 and then
  one every 20 ms cross to the house in 0.38 seconds, growing from 3 to 6 cells, and burst into two or three pieces each
  at 16 places all over the front, clear of the eyes and the mouth. `SpellRenderer` draws each as one opaque square on
  his grid, at most 80 at once, in its own color by day and by night, as it glows.
- **His hands lead the sparks.** The way of the sparks round his shoulder is given in `Spell` as an angle for each
  picture of the sweep, taken from the poses in `tools/pixelguy/author.py`.
- **The spell lands as the house changes.** The first sparks hit as pixel Casita's first step, 64 cells across, begins
  (ADR 0027). Its cells are 4 to 8 of his wide, and the sparks, up to 6 wide, lead from his to its.
- **The sports car is a scene element of its own, his head put on at its window.** `SportsCar` says where it is, how far its
  nose is up, how far he has turned to us, his face and his hair, whether the engine shakes it, which wheels spin and what smoke hangs behind
  it; `ShowScene` draws it after the house and in front of it, before the weather. `tools/pixelguy/sports_car.py` draws
  a flat yellow wedge of no make, 208 by 58 cells, in 17 frames of 18 colors: the body pitched from two cells down to
  two up, its seat empty, the wheel, four rolling and two spinning, and for the crash test five of the wreck and the body
  with dark windows. With them it writes where his neck is and which
  cells the window shows at each pitch, and `SportsCarDriver` puts the head he has on foot there, in the face and the
  hair of the moment, cut off by the window. A wheel is painted at each axle before the body, so the two turn apart in the burnout. The shaking moves
  the body, not the wheels, a cell down or up every 40 ms.
- **What the crash test makes of the car is a value of its own.** `CarCrash` in `SportsCar` says whether it is the orange
  car, who sits at the wheel, whether it is a wreck, how that flies, how much of what the weather leaves it carries and when its glass burst; `CarCrash.NONE` for every
  other act. The orange car is the same one mirrored, in seven colors of its own, `ShowFrame.otherCar`, drawn in front of him and his. The
  dummy's head can rise into the window by 28 cells, and his suit shows where Pixelguy's white hood does. Each car has a
  `SpriteSurface.Kind`, as the weather remembers its drops, flakes and stones by it.
- **The wreck in the air is drawn anew at 30 degrees either way and turned on by quarters.** With the level one that
  gives twelve angles from three pictures, and every cell stays on the one grid. A picture is 156 rows high, more than the
  128 of a frame, so it is two frames, the upper a row longer, so no seam shows between them. A low sun gilds the wreck as it
  gilds the standing car, the light turned back into it. In the air nothing the weather leaves stays on it.
- **The smoke stays where it rose.** `tools/pixelguy/tire_smoke.py` draws every 50 ms of it, 51 frames of what billows
  up behind the car and as many of the low smoke before its rear tire, in three tones. It is placed by where the car
  stood, so it hangs there as the car shoots off, and the tool knows the car's way to let the last puffs follow the
  tire.
- **The car and the smoke are painted in layers, laid out ahead.** `PixelRuns` would take some 1,720 rectangles for the
  car and 790 for the smoke. `tools/pixelguy/layers.py` takes a frame apart from the top instead, each time the
  rectangle that settles the most cells for its fills, so large areas are painted first and details over them: at most
  777 for the body, 193 for a wheel and 371 for the smoke. His head goes over the body in runs, up to 166 rectangles, so
  the car with him takes at most 1,297. A cell is a fraction more or less than whole pixels, so where
  two rectangles meet the earlier one reaches a quarter cell under the later one, or a strip of its color bridges the
  border, and none ends hidden where its color would show. `PixelLayers` paints them in their order.
- **A low sun gilds the car and its smoke without a rectangle more.** `LayerColors` lays the slight gold of ADR 0024
  across the car as one thing, wheels and body, and across the smoke as another. As their shading is drawn in, it also
  makes them lighter toward the sun and as much dimmer away from it, by as much as the house is shaded and as far as the
  sheen has come: 7 % at sunset, 7.5 % at the most. A rectangle takes the color of its middle as a whole; one that spans
  18 % or more of the way across, at most 120 in a frame, is a blend, so no edge shows in the gold; the blacks, which
  hardly take any light, are never one. His head at the window takes the light of its place in the car in one tone for
  each color. By day and by night every color is only tinted.
- **What of a car lies beside the screen is not painted.** Both cars come from and go to far beyond it, and on a narrow screen
  the wreck rests with its tail there. `Edges` leaves out every rectangle that touches no pixel: 17 % of all painter
  calls in the crash test on 1280x800, 33 % on 1024x768. The weather still gets the whole car, so its drops and stones stay the same.
- **The light on him and on what comes with him is kept while nothing changes it.** `RestingLight` holds it until the style, the sky's colors, the
  screen or a flash changes, and `LightBands` and `SportsCarRenderer` keep the colors they worked out for it.
- **It stops where all of it fits.** Its middle stands 0.49 house widths left of the house's, its tail 3 cells from the
  edge of a 1024x768 screen at the far end of the sway, its nose below the mouth. It comes from and goes to 2.2 house
  widths.
- **In the crash test the yellow car does not all fit, and may cover part of an eye.** It crashes into the house's left
  wall, where a 1024x768 screen cuts up to 93 cells off its tail, and comes down at the right one, where it cuts up to 51
  off its nose. Its window is whole in the picture on every usual screen as the dummy flies out of it and as he turns up
  there again; while the empty wreck rests at the wall a narrow screen cuts up to 13 of its 58 columns. In the
  air the car is before part of an eye for up to 0.27 seconds in all, while the house looks at just that car. The orange one
  passes before the mouth for up to 0.38 seconds, never before an eye.
- **Both flights go over the roof.** The dummy flies on one bow 234 cells high from a start 42 above the floor, the wreck
  on one 241 high, once round. So the face stays free, and the eyes have something to follow. As the wreck rises above the top
  edge of a landscape screen by up to 22 cells for a moment, a higher bow would show less of it and a lower one lead
  through the roof.
- **The orange car throws the wreck up and backward, over itself.** Its flat nose slips 22 cells under the wreck's, as a
  bull's horn would. It is a cartoon's physics: a plain push from the right would send the wreck to the left, away from the
  dummy it has to fall on.
- **The wreck's nose stays at the wall** within 3 cells while that gives and springs back, then the wreck rests where
  the wall has pushed it. `CrashTestRide` takes the wall's way from the act, so the two cannot drift apart.
- **The bump is timed to touch him.** He brakes and lets go of the house at the eave, so its hips swing out without him,
  and its side reaches his back within six cells as his flight begins, while it still swings and pushes him on to the
  left faster than he fell. From there he flies on one parabola at the gravity of his somersault, split between two
  moves, and lands where the narrowest usual screen still shows all of him.

## Consequences

- `Pixelguy` holds where his hip is and how high he is in house widths, which way he faces, his move, how far into it he
  is, how firmly he holds on to the house, his face and his hair. The legs of a `PixelguyRoute` give his face, and
  `SportsCarRide` gives it at the wheel. `Choreography.pixelguyAt` gives him, `Pixelguy.NONE` in every act but the
  eight he is on foot or on his board in. Each of them has a `PixelguyRoute`, and he runs at one pace in all of them,
  1.23 house widths a second, and jogs at one, 0.67. On the skateboard he rolls at 0.5 and leaves on two wheels at 0.25,
  so the manual can be read on a narrow screen. A flight in which he makes several moves is a `PixelguyRoute.Flight`:
  one parabola at the gravity of his somersault, cut into its parts. `Choreography.ropeAt` gives the rope, `Rope.NONE`
  in every act but one, `Choreography.parachuteAt` the parachute, `Parachute.NONE` in every act but one,
  `Choreography.spellAt` the spell, `Spell.NONE` in every act but one, and `Choreography.sportsCarAt` the sports car,
  `SportsCar.NONE` in every act but two, whose ways `SportsCarRide` and `CrashTestRide` hold. `Choreography.otherCarAt` gives
  the orange car, `SportsCar.NONE` in every act but the crash test.
- `PixelguyFrames` holds the generated bodies and `PixelguyHeads` the heads; `PixelguyFigure` puts them together, again
  only when the frame, the face or the hair changes, `PixelguySprite` picks a move's frame and paints the figure in `LightBands`, and
  `PixelguyRenderer` places it on the floor line or the roof. `ParachuteRenderer` does all that for the parachute, whose
  frames `PixelFrames` holds. `PixelRuns` fills the cells in runs, as it does the disguise's; a run goes on through a band's border, filled with a
  blend that steps there from one color to the next, so the light takes no rectangle more: at most 125 of his and 170 of the
  parachute's are blends.
  `SportsCarRenderer` places the car's frames and the smoke's, which `PixelLayers` reads and paints in `LayerColors`,
  `SportsCarDriver` his head at its window, `TumblingCarRenderer` the wreck in the air and `BrokenGlass` the 18 pieces
  that burst out of its windscreen at either crash, each on a parabola that follows from the time alone.
- Pixelguy, his parachute, the sports cars and the smoke are the pixel sprites whose cells are authored ahead. Pixel
  Casita and the disguise ride the house's bend and its live face, so their cells are sampled from their shapes each
  frame (ADR 0027, ADR 0028); Pixelguy is carried by the house but never bends with it, so nothing in him needs sampling
  at run time.
- The scene's light does not turn the shading drawn into him: facing right he is lit from the top right, facing left
  from the top left, so at times his highlights face away from the sun or the moon that lights the house. The bands of
  light over them are the scene's, whichever way he faces.
- A pose or a stamp changes in `tools/pixelguy/`, and the tool is run again; nobody edits `PixelguyFrames.java`,
  `PixelguyHeads.java`, `ParachuteFrames.java`, `SportsCarFrames.java` or `TireSmokeFrames.java`. Laying out the car or
  the smoke takes minutes, so `tools/test_sports_car.py` does not repeat it: it paints the rectangles in the Java source
  and compares the cells with the pictures the tools draw.
- `PixelguyTest` holds the boxes, the floor row, the palette's size, the few lone cells, the floor line, the size, the
  whole cells, the mirror image, the lift, the frames by move, the wave's hand at the eye with sky between, the face
  kept clear while he stands beside the house, the seated frames' two eyes, even sides and turned head, the ends of his
  way off every usual screen in all acts but the crash test, the night and the scene's order. Running through, he is
  over the mouth for less than 0.45 seconds and never over an eye, though the eyes are 15 % bigger just then: starting,
  the house stretches 6 %, which lifts them two cells clear of his head.
- `PixelguyHeadTest` holds every frame in each face and each shape of the hair to the check sums the tool writes into
  `PixelguyLooks`, the first 169 frames with a neutral face and still hair to their cells before the head was a layer,
  none cut off, the mirror image, and at most 850 rectangles, but for 876 as he pops the skateboard with his hair on end.
  It holds the dummy's 16 frames to one face whatever he should look like, and the top of its head to hair or its
  outline, on which nothing the weather leaves lies.
- `PixelguyFacesTest` holds the faces of each act in their order, those that must fall on a beat to it, how long each
  shows, his blinks as he stands or sits, and his two winks.
- `PixelguyClimbTest` holds the roof's line to the drawn outline, his place on it as the house bends, squashes and dips,
  the whole cells there, his seat on the tip, the face kept clear all through the act and the room above the roof on
  every usual screen.
- `PixelguyDropInTest` holds the rope to the top edge, his grid and fewer rectangles than he takes, his hands to the
  rope, him to the roof as he slides, the house's side to his back at the bump in eight shows, the face kept clear and
  all of him on every usual screen from the tip to his landing.
- `PixelguySkateTest` holds him clear of both eyes all through the act and over the mouth for less than a second, both
  jumps four cells or more inside every usual screen, and the manual in view for 0.8 seconds on a narrow screen and 1.5
  on a 16:10 one.
- `PixelguyParachuteTest` holds the parachute's frames to few lone cells, its own palette and at most 650 rectangles,
  its lines to his hands, both clear of the roof as he sinks in eight shows, the face kept clear, him, the falling
  parachute and the heap on every usual screen, the night and the scene's order.
- `PixelguySpellTest` holds the sparks to his grid, their number and size, to his hands through the sweep, in a ball as
  he coils and in a stream to the house, no eye covered by more than a quarter, them between the house and him, and all
  of him beside the house, his flung hands too, on every usual screen.
- `SportsCarTest` holds the car to at most 1,300 rectangles, him in it, and the smoke to 375, his head at the window to the one he has on foot,
  the wheels to the floor line, the car
  to whole cells, off every usual screen at both ends and on it while it stands, both eyes clear all through and the
  mouth but for less than 0.45 seconds as it shoots off, in eight shows, the smoke to the rear tire, the night
  and the scene's order. Under a low sun it holds both to the rectangles they take by day, at most 120 of them blends, the
  gold on the car to steps of at most 12 levels, the three channels added up, where two rectangles of one color meet side by
  side, and his skin to one golden tone a color.
- `CrashedCarsTest` holds the orange car to the yellow one's cells mirrored, the dummy's suit and his rising head to the
  window, the wreck to its twelve angles, its gold to the standing wreck's, the glass to the grid, the floor and 0.9 seconds,
  the weather to the drawn cells of a car on its wheels, each car's to itself and what has let go of one to its fall as that is
  thrown, the low sun's gold to both cars and the glass, and the cars to at most 1,150 rectangles for
  the orange one, 1,500 for the wreck in the air with its glass and 1,300 with the dummy at the wheel.
- `EdgesTest` holds both cars, their smoke and their glass, all through both acts on three screens, to exactly those rectangles
  that touch the screen, and `RestingLightTest` a scene that has drawn before to what a new one draws after each change of the light.
- `PixelguyCrashTestTest` holds the wreck's nose to the wall, the dummy's start to the car's window and his way to clear of
  the roof until he is past its tip, the orange nose under the wreck's, the landed wreck over 85 % of him, him on every usual
  screen once he is out of the car, the car's window whole on them as he flies out and as he turns up again, both cars off
  them at their ends, the face clear but for the moments above, and the cars and him to at most 3,300 rectangles in all. They
  take up to 3,124, nearly twice the 1,665 the drive-in's car and smoke take.
- `CasitaRendererTest.everyActStaysInsideTheFigure` holds how far the leaping house's roof rises past the figure's room, and
  `theRisingRoofIsNotCutOffOnAnyScreen` that so high a roof still lies on every usual screen.
- `PixelguyLightTest` holds his bands to three tones, lighter toward the light whichever way he faces, his hair and trousers to
  dark ones, a color in the same place to the same tone in any look, and while the house sways, and him to the rectangles he
  takes unlit, at most 130 of them blends. `PixelguyParachuteTest` holds the parachute to its rectangles and, by day and by night,
  to its tint, and `PixelguyDropInTest` the gold to the rope's light strip.
- The user has tested the Pixelguy act on a device, not yet Pixelguy climbs, Pixelguy drops in, Pixelguy runs through,
  Pixelguy skates, Pixelguy parachutes, Pixelguy casts a spell, Pixelguy drives in, whose car takes more fills than he
  does on foot, nor Pixelguy does a crash test, which takes the most of all.

## Considered options

- **The heads drawn into every frame.** Not taken: nine faces and eight shapes of hair would need 72 pictures of each
  frame.
- **The head painted as a sprite of its own, over the body.** Not taken: the light would be laid on twice, a seam would
  show at the neck, and an arm before the face would need a third layer.
- **One face for each move.** Not taken: he crouches in focus before a jump and in joy after a landing.
- **His heads in the car's frames, or as patches over them.** Not taken: nine faces and eight shapes of hair at five
  pitches would each need cells of their own, while on foot his head is there already.
- **Runs cut at the borders of the bands.** Built first, as a preview: it looks the same but takes some 80 rectangles more, and he
  already takes 850.
- **The bands in the light on the swaying house.** Not taken: its direction turns by up to 6° as the house sways, so along
  each border single cells would blink.
- **The gold on his shading turned as he faces left.** Not taken: his frames would have to be relit, twice as many.
- **The turned heads generated too.** Not taken: it would add some 60 KB for what a few shears do.
- **On the skateboard in profile, mirrored after half a turn.** Not taken: with his feet along the board he would look
  like a walker on a plank, and mirrored he would face away from where he rolls.
- **The skateboard as Casita's, a prop with a soft outline, or as a scene element of its own as the rope is.** Not
  taken: his feet push, tilt and catch it, so it belongs to each pose, and a smooth board under a pixel sprite would not
  look like his.
- **At most 24 sparks, 1 to 4 cells wide.** Built first, as a preview: at about 2 px a cell on a 1280x800 screen they
  looked thin and few, and the owner asked for larger and denser ones.
- **The sparks in the scene's light, or over him.** Not taken: by night they would dim, and in front they would hide the
  hands that cast them.
- **The spread hand turned to any angle, as the head is.** Not taken: the shears of a turn that is no quarter tear its
  thin fingers apart.
- **The rope as part of `Pixelguy`.** Not taken: it falls before he comes and is pulled up after he lets go.
- **The rope as a prop of the pose, or held by the house as he is on the roof.** Not taken: it reaches from the screen's
  top edge, far out of the figure's room, and as the house breathed it would slip through his hands.
- **The parachute in his frames.** Not taken: it is wider than his canvas, leans on its own and falls away from him.
- **The parachute drawn from shapes at run time.** Not taken: as for him, sampling it costs more than reading it.
- **The pack as a state of the parachute, behind him.** Not taken: it goes from his arms to his back, before him and
  behind.
- **Landing further left.** Not taken: the heap would leave a 1024x768 screen.
- **The car through `PixelRuns`.** Not taken: 40 % more rectangles, in the act with the most to paint.
- **Fewer rectangles for the car by fewer tones.** Not taken: it would save some 40 a frame and flatten the panels.
- **Each of the car's rectangles in one flat gold.** Not taken: the longest cross most of the car, so their ends showed
  as patches in the paint and the smoke.
- **The car's gold in bands of whole cells.** Not taken: each band cuts the rectangles it crosses into more, and by day
  the car already takes 1,297 of the 1,300 it may.
- **Layers without the reach and the strips.** Not taken: they take fewer rectangles, but the sky or a far color shows
  as a thin line where two of them only touch.
- **The wheels in the body's frames.** Not taken: every pitch would need a frame for every turn of the wheel.
- **The dummy climbs out from under the wreck and walks off.** Not taken: some 3 seconds longer, for a weaker ending than his
  head turning up at the wheel, which the owner chose.
- **The orange car comes back and pushes the wreck off, him on its bonnet.** Not taken: some 2 seconds longer and once more
  before the house, with frames of him lying on a car.
- **The orange car turns beyond the screen and rams the wreck from behind.** Not taken: it would not come from the right,
  and on a narrow screen the crash would lie outside the picture.
- **The wreck rebounds to the right side first.** Not taken: there is no room, and it would run the dummy down too early.
- **The dummy runs into the house on foot.** Not taken: the owner wanted the car.
- **Pixelguy's own face over the suit.** Not taken: the owner asked for a dummy's head, without any play of features.
- **Outlined hollows and an outlined mouth on the dummy.** Not taken: they read as a frown, so as an expression.
- **Quartered discs, checkered bands, dark joints or a face plate on the dummy.** Not taken: known dummies wear them.
- **The rope through `PixelRuns`.** Not taken: some 2,000 rectangles on a portrait screen.
- **Climbing hand under hand all the way from above the screen.** Not taken: at a climber's pace a landscape screen
  would show nothing but the rope for seven seconds.
- **A walker drawn cell by cell in letters, one per material, and shaded at run time.** Built first: a sailor 56 by 72
  cells with a `PixelRamp` per material and a dark edge all round. Replaced: a cartwheel, a flick-flack and a
  somersault need dozens of frames, more than can be drawn by hand at that size, and the owner asked for a boy in
  realistic proportions.
- **His x from the screen's resting middle, apart from the house's sway.** Not taken: the house sways up to 0.06 house
  widths either way, so standing beside it he would cover its eye; with the house, he drifts at most 3 cells while
  he stands and waves.
- **The figure built from shapes at run time.** Not taken: sampling a dozen shapes into some 3,400 cells each frame
  costs far more than reading them, and the hand-pixeled head and hand could not be laid over it.
- **Painted as the props are, one soft outline and one blend per part (ADR 0025).** Not taken: the owner asked for the
  Pixel act's style.
- **Seated in profile, facing the way he climbed.** Not taken: he would look past us all the while he sits, and could
  not look to both sides.
- **Frames of their own for facing left in every move.** Not taken: they would double the frames, and his light falling
  from the other side shows in no frame.
- **The look to the left as the mirror image of the look to the right.** Not taken: the light on his hoodie and trousers
  would change sides in one step as he turns from facing us, some 330 cells of his body at once.
- **The frames in a file beside the code.** Not taken: `src/` uses `java.util` alone and loads no files.
- **A prop of the pose, as the skateboard is.** Not taken: props stay inside the figure's room, which the tests hold,
  and Pixelguy runs off the screen.
- **A grid in the body, as pixel Casita's (ADR 0027).** Not taken: Pixelguy does not lean or bend with the house, and on
  the roof he only goes where it goes.
- **The cells of the other pixel sprites**, 32 to 64 across the house for pixel Casita, 48 for the disguise. Not
  taken: standing, he would be 11 to 21 rows tall, too few for realistic proportions, a face or a cartwheel. His cells
  are a quarter to an eighth of theirs, which pixel artists avoid within one picture; he shares the screen with
  another pixel sprite only while Casita is under his spell.
- **Tones and edge from `PixelRamp`**, five tones toward indigo and cream and a checkerboard dither between them, as on
  pixel Casita and the disguise, and an edge mixed 78 % toward `#180A2C`, as on the disguise only. Not taken: at
  about 2 px a cell on a 1280x800 screen the checkerboard blurs into a flat middle tone, and an indigo edge would outline the white hoodie in
  purple.
