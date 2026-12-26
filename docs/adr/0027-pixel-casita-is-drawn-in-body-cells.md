# Pixel Casita is drawn in cells of the body

The Pixel act turns Casita into pixel Casita, a pixel sprite of itself, gaping and looking around confused, and back, and
so does Pixelguy's spell in Pixelguy casts a spell. The owner
chose a sprite as in an old video game over a mosaic of the smooth drawing, shaded as in a study of pixel-art shading
they showed: a ramp of tones from a pale
highlight to a deep, purple shade, dithered between; and pixels no coarser than 32 across the house. The sprite has no
outline. `Painter` has no offscreen canvas to draw small and scale up, so the sprite is drawn as cells.

- **The grid lies in the body**, inside `BodyFrame.enter`, so it leans, bends, squashes and stretches with the house.
  Its columns lie on the middle and the walls, as every step has an even number of them, and its rows on the floor, so
  the sprite is the same on both sides and stands where the house stood. A cell belongs to the house if its middle lies inside
  the house's bent outline (`HouseShape.points`), so the sprite never reaches more than half a cell past it.
- **Three steps**: 64, 48 and 32 cells across the house, each held while the act's `Pose.pixelation` passes a third
  of its way; `PixelTurn` times it for both acts, with a duck before each change, a stretch through it and wider eyes. The sprite fades in over the smooth house during the first step, then is drawn alone.
- **Tones**: five (`PixelRamp`, which the disguise shares, ADR 0028), from the house's color, as the light tints it, mixed 66 % and 36 % toward a deep indigo, through
  its own color, to 30 % toward white and 66 % toward a warm cream: the shades shift cool and the highlights warm, as
  pixel artists shift hue along a ramp. A cell's tone follows how far it lies toward the light across the house, the
  ramp climbing 4.6 tones from the far side to the near one, so the house's own color holds the middle; where one tone
  gives way to the next, a checkerboard two cells wide dithers between them. The cells on an edge that faces
  the light take a tone more, a highlight one cell wide along that edge. Which way a cell on the edge faces is taken
  from the stretch of the outline nearest to it, as it runs on the house at rest, so a wall or a slope has its
  highlight whole or not at all, and neither a bend nor a duck switches it, but for the cell at its end, where a round
  corner begins, which may switch with a bend. The sprite has no outline: every other cell on
  the edge has the tone of its place. The light is that on the house at rest (`RestingLight`, ADR 0030), so its
  direction does not turn as the house sways across the screen, and the house's lean turns it only in steps of 15°, as
  on the disguise (`PropLight.inBody`, ADR 0028), so the tones hold still as the house breathes and sways; the squash is
  left out for the same reason. The mixes are fixed, as the soft shading's own fades toward nothing at night. Without a
  soft light the sprite keeps its shading, lit from the top right as the props are. At sunset it takes neither the
  smooth house's sheen (ADR 0011) nor the props' slight gold (ADR 0024): its warm highlights stand for both.
- **The face is sampled into a `PixelGrid`**, a `Painter` that keeps its own moves of the canvas and colors each cell
  whose middle a shape covers. `FaceRenderer` draws into it as it draws on the screen, so the eyes look, blink and squint
  in cells. A disc, an oval or a ring lands with its middle on the nearest corner of a cell, so the eyes and the "O"
  come out even and alike, and the eyes move a whole pixel at a time. Lines thinner than a cell are drawn a cell thick, so the mouth and a shut eye never break up, and a cell that
  hangs by one side from a cell covered all round is dropped, as a pixel artist cleans the nub a round shape leaves.
- **The accents stay smooth**, drawn over the sprite: they float around the house rather than sit on it.
- **No seams**: the house's cells are filled first as one stepped outline in its own color, and each run of another
  color over it reaches a quarter cell into the row below where that row goes on in its color, so where cells meet
  the seam shows one of their colors, never the sky.
- **The round "O"** is a mouth of its own, `MouthShape.ROUND`: a ring, which in cells still reads as an "O", where the open
  mouth's half disc reads as a "U". The Pixelguy climbs, Pixelguy drops in, Pixelguy runs through, Pixelguy skates,
  Pixelguy parachutes, Pixelguy drives in and Pixelguy does a crash test acts make it too, on the smooth house, and
  Pixelguy casts a spell on pixel Casita.

## Consequences

- Like the smooth house, the sprite has no outline (ADR 0009), so a color close to the sky's can blend in at its edge. The
  highlight along the edge toward the light is a step of the sprite's own tones, which the smooth house's soft light has
  not.
- The cells inside the house, the way out at its edge and the stepped outline of its cells are found once for each
  shape and step and kept for the last 64 shapes, as the house meets the same ones again while it leans back and forth; the tones and the face each frame. The Pixel act draws the sprite for about 5 of its 6.2 seconds, Pixelguy casts a spell for 4.7 of its 10.7.
- Each step is a visible jump, on purpose; the cells never shimmer as the house breathes or sways, because they move
  with it.
- The tests that measure the house by its outline (`CasitaRendererTest.TurnedExtent`) measure the pose drawn smooth;
  `PixelCasitaTest` keeps the sprite on its smooth house.
- The look without an outline is not yet tested on a device, in either act.

## Considered options

- **A grid upright on the screen.** Rejected: the cells under the breathing, swaying house would change every frame.
- **Cells that shrink and grow smoothly.** Rejected for the same shimmer.
- **A mosaic of the smooth drawing**, each cell the shaded color under its middle. The owner chose the flat sprite.
- **The light's direction itself in steps of 15°.** The first version. Not kept: the top-right light points 51° up,
  1.2° from the edge of its step, so the act's 1.5° lean to the right flipped every tone and its lean back flipped
  them again.
- **The light on the swaying house.** Not kept: its direction turns by up to 8° as the house sways across the screen, so a
  whole slope, wall or floor took or lost its highlight from one frame to the next, on tall portrait screens by day and
  by night, on every screen under a low sun.
- **A highlight that holds on for a few degrees past its limit.** Rejected: it would have to remember the frame before
  (ADR 0001).
- **The soft shading in steps.** Rejected: its blend is 8 % deep by day and fades by night, so its steps would vanish.
- **Two or three flat tones in a band along the edge.** The first version; the owner asked for the shading of pixel
  art instead.
- **A dark outline**, the first cell all round in the house's color mixed 78 % toward a darker indigo, with the highlight
  just inside it. Built with the ramp of tones, after the study; by day it showed as a black border, and the
  owner wanted it gone.
- **No highlight either.** Rejected: the lit roof slope melted into the day sky, and the top tone was left as stray cells.
- **The way out toward the neighbours that lie outside**, of the eight round a cell. Rejected: on a bent slope's longer
  steps they lie above alone, so one or two cells on the slope away from the light took the highlight.
- **The way out of the bent outline.** Rejected: under a light near the limit, as on a portrait screen, a whole slope's
  highlight came and went as the house leaned.
- **The way out before the bend alone**, of an outline whose walls still bow and whose tip still dips. Rejected: in a
  duck the bowed wall's stretches each face another way, so on a tall portrait screen its highlight broke up.
- **Coarser steps, down to 18 cells across.** The first version; too raw for the owner.
- **A face drawn for the sprite alone.** Rejected: it would copy `FaceRenderer` and drift from it.
