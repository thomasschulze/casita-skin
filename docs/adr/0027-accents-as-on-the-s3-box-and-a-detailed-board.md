# Accents as on the ESP32-S3-Box, and a detailed board

ADR 0025 drew the thought bubbles and the sleeping house's "z" as white comic shapes inked in black, and ADR 0026 added
the hearts, red inked in black. Beside the flat house they read as signs from a comic, not as Casita's own. The
ESP32-S3-Box casita that Casita follows (`casita/thinking_320_240.png` in
[esphome/wake-word-voice-assistants](https://github.com/esphome/wake-word-voice-assistants)) draws its thought bubbles
as three flat circles in the house's own blue. The owner asked for that look back, the hearts without ink, a little
darker and rounder, and the "z" as plainly as the house is drawn; the S3-Box has no sleeping "z", so they take the
style of Casita's first "z", three strokes in its color.

ADR 0026 also made the skateboard a few soft parts. Beside the wheels it read as a vague shape: the near and far wheel
of each truck merged into one pale pill, the truck into it, and the deck was thick. The owner asked for a thinner board
with clearly drawn wheels, then for its screws, its trucks and its seven-ply maple.

- **The thought bubbles** are flat discs in Casita's color as its light tints it, the color the sound waves take: no
  ink, no shading. Their places, sizes and gathering stay as they were. When an idea comes, the large one still
  swells into the bulb's glass and fades as the glass shows. As a disc has no ink to hide the glass's edge, the glass
  comes in under it at half its size and catches up as both swell, while the bubble bobs less and less, so neither the
  glass's edge nor its neck shows past the bubble. The bubble starts to clear at 0.6 of the gathering, with the glass by
  then fully there under it and the cap coming in; by 0.75 it has settled, still, on a glass as large as it is, so no
  sky shows in a ring round the glass as it fades.
- **The "z"** are three strokes each, a top bar, a diagonal and a bottom bar, 0.022 house widths thick once grown to size and
  thinner while they grow in, in the sleeping gray as the light tints it. Each is filled as one shape, its outer corners
  rounded as a stroke's round ends are, so a fading z shows no darker spots where three strokes would overlap; as its
  strokes keep their width while it grows on, one shape is kept for each hundredth of their width against its size. Their motion stays: each pops up a quarter past its
  size, leans its own way, rocks, grows and fades as it sways up to the right.
- **The hearts** are plain red, `#F0476C` instead of `#FF6F91`, with no ink. Their outline is one smooth curve through
  32 points: the classic heart curve, x = sin³ t, for the lobes and the notch, and below the widest point x taken 60 %
  of the way to sin t, so the lower sides swell out and the point is round. Both halves meet where x is 1 either way, so
  no kink shows.
- **The deck** is 0.03 house widths thick instead of 0.049, pressed from seven plies that show on its edge in strips, the
  maple `#EBBF82` and a darker maple `#C78C50` by turns, the outer ones light: the deck is painted in the maple, and the
  second, fourth and sixth ply as three darker bands over it along the edge that shows. The board stands 0.175 high as before, so
  its wheels clear the deck by 0.034 and the trucks show between.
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

- `InkedShape` and the colors `COMIC_FILL` and `COMIC_INK` are gone. `CasitaStyle` gains `BULB_WHITE` for the glass, which
  had shared the bubbles' white, and `BOARD_PLY`, `BOARD_PLATE`, `BOARD_BUSHING` and `BOARD_BOLT`.
- `ThoughtBubbles` is handed Casita's color, as `AccentRenderer` is for the sound waves and the "z".
- A frame with the board draws 25 shaded parts instead of 8, and 16 small ovals for the bolts while the grip shows
  and 2 for the axles' tips while the wheels' faces do. `BoardView` keeps the darker plies', the truck parts' and the wheel faces' outlines for each degree
  of roll, as it kept the others, and with each truck part where it lies, so its blend is laid over it.
- `IdeaTest.theBubblesAreFlatDiscsInTheHousesColor`, `theGlassSwellsUnderTheBubble` and `theCapWaitsForTheBubbleToGiveWay`
  hold the bubbles; `SnoreTest` the "z", each one shape, in the house's tinted gray; `CasitaRendererTest` the plain hearts
  (`theHeartsAreSolidRedMostOfTheirWay`);
  `SkateboardTest` the thin deck, its seven plies, the trucks' parts, the bolts, the wheels' faces, nuts and bearings,
  and the change from near to far without a jump.

## Considered options

- **Keep the inked accents of ADR 0025.** Rejected by the owner: the bubbles should be blue, as on the S3-Box.
- **Shaded balls in Casita's color, as ADR 0024 drew the bubbles.** Not taken: the S3-Box draws flat circles, as flat as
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
- **A truck above its axle, as ADR 0026's block was.** Rejected: the near wheel hides it all. Set in toward the middle, as
  a real kingpin is, the hanger shows beside the wheel.
- **Lower the board with the thinner deck, to 0.158, so the trucks keep their length.** Tried; the wheels then filled the
  gap under the deck and no truck showed.
