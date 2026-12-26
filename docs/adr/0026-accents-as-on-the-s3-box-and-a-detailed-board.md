# Accents as on the ESP32-S3-Box, and a detailed board

Accents drawn as white comic shapes inked in black, and hearts in red inked in black, read beside the flat house as
signs from a comic, not as Casita's own. The ESP32-S3-Box casita that Casita follows (`casita/thinking_320_240.png` in
[esphome/wake-word-voice-assistants](https://github.com/esphome/wake-word-voice-assistants)) draws its thought bubbles
as three flat circles in the house's own blue. The owner asked for that look, the hearts without ink, a little
darker and rounder, and the "z" as plainly as the house is drawn; the S3-Box has no sleeping "z", so they take the
style of Casita's first "z", three strokes in its color. The owner asked for one style for every accent, the music
notes in Casita's color like the "z" and the bubbles.

A skateboard of a few soft parts reads as a vague shape: the near and far wheel of each truck merge into one pale pill,
the truck into it, under a thick deck. The owner asked for a thin board with clearly drawn wheels, its screws, its
trucks and its seven-ply maple, each part painted as ADR 0025's rule paints a prop.

Every accent but the steam and the light bulb, which are painted as props (ADR 0025), is one flat shape in one color,
with no ink and no shading but, in the screensaver, a low sun's slight gold, and each is filled as one shape, so a fading accent shows no darker joins where its parts
would overlap. The sound waves, the thought bubbles, the "z" and the music
notes take Casita's color as its light tints it, so they show on the day and the night sky alike; the hearts are red,
the glints gold `#FFD23F`, the tear and the drop of sweat a pale blue `#CFEFFF`.

While the screensaver's low sun lays its slight gold on the props (ADR 0024), the accents take it too, as the owner asked;
in the voice skin, which has no sheen (ADR 0011), they take none and stay flat at any hour. The thought
bubbles and the hearts are large enough for sides: each is golden toward the sun and in its own color from three
quarters of the way across. The music notes, the "z", the sound waves, the tear, the drop of sweat and the glints are too small or
too thin, so each takes about two thirds of the gold as a whole and stays in one color. At sunset the default blue's
bubbles go from `#15A3D2` to `#4FAAC9` toward the sun, its notes to `#3BA8CC`, the hearts to `#FC5E6A` and the tear to
`#D9ECE7`; the glints, golden already, hardly change. By day and by night they are flat.

- **The thought bubbles** are flat discs in Casita's color as its light tints it, the color the sound waves take: no
  ink, no shading but the slight gold. Their places and sizes are the S3-Box's: radii of 0.028, 0.05 and 0.069 house widths, the large one
  where the bulb lights. When an idea comes, the large one swells into the bulb's glass and fades as the glass shows. As a disc has no ink to hide the glass's edge, the glass
  comes in under it at half its size and catches up as both swell, while the bubble bobs less and less, so neither the
  glass's edge nor its neck shows past the bubble. The bubble starts to clear at 0.6 of the gathering, with the glass by
  then fully there under it and the cap coming in; by 0.75 it has settled, still, on a glass as large as it is, so no
  sky shows in a ring round the glass as it fades.
- **The "z"** are three strokes each, a top bar, a diagonal and a bottom bar, 0.022 house widths thick once grown to size and
  thinner while they grow in, in the sleeping gray as the light tints it. Each is filled as one shape, its outer corners
  rounded as a stroke's round ends are, so a fading z shows no darker spots where three strokes would overlap; as its
  strokes keep their width while it grows on, one shape is kept for each hundredth of their width against its size. Each pops up a quarter past its
  size, leans its own way, rocks, grows and fades as it sways up to the right.
- **The hearts** are plain red, `#F0476C`, with no ink. Their outline is one smooth curve through
  32 points: the classic heart curve, x = sin³ t, for the lobes and the notch, and below the widest point x taken 60 %
  of the way to sin t, so the lower sides swell out and the point is round. Both halves meet where x is 1 either way, so
  no kink shows.
- **The music notes** are eighth notes in Casita's tinted color, each one shape: an oval head 0.045 house widths
  either side of its middle and 0.75 as high, a stem 0.016 wide rising from the head's right end, its right edge running
  straight on from the head's, its round top centred 0.12 above the head's middle, and a flag as wide running from the
  stem's top 0.045 to the right and as far down, with a round end. They grow to 1.4 times that size as they rise, and come in and go fast, solid
  most of their way, as the hearts do. A note seen at least half keeps 0.04 house widths clear of the house through
  every dance, so in its color it never merges into the body.
- **The deck** is 0.03 house widths thick, its kick 0.08, pressed from seven plies that show on its edge in strips, the
  maple `#EBBF82` and a darker maple `#C78C50` by turns, the outer ones light: the deck is painted in the maple, and the
  second, fourth and sixth ply as three darker bands over it along the edge that shows. The board stands 0.175 house widths high, so
  its wheels, 0.048 in radius and 0.04 wide, show whole below the deck, clearing it by 0.034, with the trucks between.
  The hops on and off rise 0.11 and 0.08, and the Ollie pops 0.145, which keeps its roof in the figure's room but for
  the take-off. There the house springs from its crouch into a 5 % stretch, over the first 240 ms of the leap in both board
  tricks, and its roof rises past the room by up to 0.020 house widths in the Kickflip and 0.025 in the Ollie. The padding
  around the room is 0.116 full screen, so nothing is cut off.
- **The trucks**, built from the deck down, as a truck is seen from the side: a plate 0.008 thick and 0.112 long under the
  deck, a yellow urethane bushing (`#FFC23D`) 0.022 tall on the kingpin, set 0.052 in toward the middle of the board,
  the hanger from its pivot round the bushing down and out to the axle, and the axle through both wheels in the plate's
  darker metal. Each truck is drawn for the left end and mirrored for the right, its light mirrored with it.
- **The bolts**: four domed heads on the grip over each truck, 0.0075 in radius, 0.044 apart along the board and 0.04
  across, each in the shade with a lit cap toward the light. They show only while the grip does.
- **The wheels**: each tread is painted in the shade, and the near wheels' outer faces lit over it, so each near wheel
  shows a round face with a clear edge and its tread beyond. On the face sit the dark bearing, 0.44 of the wheel's
  radius, the hex nut on the axle, 0.3 to its corners, its top face lighter and set toward the light so it
  shows its bevel, and the axle's tip. The far wheels show only their tread, deeper in the shade. As the board turns onto
  its edge in a kickflip, near and far change over; there the near treads have darkened to the far ones' shade and the
  gleams faded, both over the last 0.3 of the face's cosine, so no wheel's color jumps.

## Consequences

- `CasitaStyle` holds `BULB_WHITE` for the glass, apart from the bubbles' color, and `BOARD_PLY`, `BOARD_PLATE`,
  `BOARD_BUSHING` and `BOARD_BOLT`.
- `ThoughtBubbles` and `AccentRenderer` are handed the `PropLight` for the gold. `ThoughtBubbles` is also handed Casita's color, as `AccentRenderer` is for the sound waves, the "z" and the music notes.
  `CasitaStyle` holds no color for the notes.
- A frame with the board draws 25 shaded parts, and 16 small ovals for the eight bolts, a head and a lit cap each,
  while the grip shows and 2 for the axles' tips while the wheels' faces do. `BoardView` keeps the darker plies', the
  truck parts' and the wheel faces' outlines for each degree of roll, with each truck part where it lies, so its blend is laid over it.
- `CasitaRendererTest.aLowSunGildsEveryAccentButNotTheFace` and
  `IdeaTest.aLowSunGildsTheBubbles` hold the gold.
- `IdeaTest.theBubblesAreFlatDiscsInTheHousesColor`, `theGlassSwellsUnderTheBubble` and `theCapWaitsForTheBubbleToGiveWay`
  hold the bubbles; `SnoreTest` the "z", each one shape, in the house's tinted gray; `CasitaRendererTest` the plain hearts
  (`theHeartsAreSolidRedMostOfTheirWay`) and the notes, each one shape in the house's tinted color and clear of the house
  (`theNotesAreFlatInTheHousesColor`, `theNotesKeepClearOfTheHouse`);
  `SkateboardTest` the thin deck, its seven plies, the trucks' parts, the bolts, the wheels' faces, nuts and bearings,
  and the change from near to far without a jump.
- `BoardTakeOffTest` holds the stretch, `CasitaRendererTest.everyActStaysInsideTheFigure` that the roof rises
  past the room only while the house stretches, and in five acts alone: at most 0.03 house widths in the two board tricks
  and the Wow, 0.005 in the Dance party and 0.035 as Pixelguy drives in. `theRisingRoofIsNotCutOffOnAnyScreen` holds that so
  high a roof still lies on every usual screen.
- The user has tested it on a device, but for the slight gold.

## Considered options

- **Inked accents**: the thought bubbles and the "z" white inked in black, the hearts red inked in black. Rejected by
  the owner: the bubbles should be blue, as on the S3-Box.
- **Flat at sunset in the screensaver too.** Not kept: beside gilded props the owner wanted the bubbles and the rest to take the gold.
- **Shaded balls in Casita's color.** Not taken: the S3-Box draws flat circles, as flat as
  the house is without soft light.
- **The classic heart curve all round.** Rejected: its sides pinch into a sharp point, which looked edgy. A heart 35 %
  of the way to a sine all round, and one 60 % of the way, were tried; the owner chose the classic curve on top and the
  60 % one below.
- **Each ply drawn whole over the deck, every one covering less than the one before.** Tried first: six fills where
  three bands do, each laid over most of the deck.
- **Each "z" as three stroked lines**, as Casita's first "z" were drawn. Rejected in review: where the round ends overlap
  at the corners, a fading z showed darker spots.
- **A metal hub disc on each wheel.** Tried first; replaced by the bearing, nut and axle tip, which the owner asked to be
  more detailed.
- **A deck 0.049 thick in four soft parts, with one rounded block per truck above its axle.** Rejected: a vague
  shape, as above, and the near wheel hides such a truck. Set in toward the middle, as
  a real kingpin is, the hanger shows beside the wheel.
- **Lower the board with the thinner deck, to 0.158, so the trucks keep their length.** Tried; the wheels then filled the
  gap under the deck and no truck showed.
- **A take-off stretch that stays in the figure's room.** Tried: even 3 % reached out of it in the Kickflip, and so did a
  stretch over 160 ms and a leap 10 to 20 % lower.
