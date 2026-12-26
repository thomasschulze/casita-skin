# The disguise is a pixel sprite

The Zak Casita act gives the house a novelty disguise: big dark glasses, a nose hanging from their bridge, bushy
eyebrows and a moustache. It is worn on the face, so it is drawn inside the body, over the eyes and the mouth, and
rides the bend as they do. The owner asked for the Pixel act's style for "glasses, nose, brows, everything". So the
disguise is pixel art on the smooth house, shaded as pixel Casita is (ADR 0027):

- **Cells of the body.** The parts keep their smooth outlines, which are sampled into a `PixelGrid` of 48 cells across
  the house, its columns on the house's middle and walls and its rows up from the floor. A cell takes the part whose
  outline covers its middle; a later part covers an earlier one. The grid lies in the body, so the cells lean, bend
  and stretch with it and never crawl across the face.
- **Pixel Casita's ramp.** Each material, the frame, the nose, its wings and the hair, gets a `PixelRamp` of five
  tones: two shades toward indigo, its own color and two highlights toward white and cream. A cell's tone is set by
  how far it lies toward the light across its part, climbing 4.6 tones from the far side to the near one, with a
  checkerboard dither 2 cells wide where one tone gives way to the next. The cells just inside the edge that faces
  the light take one tone more. A low sun lays the props' slight gold (ADR 0024) on the tones, the more the higher a
  tone, most on the pale highlights and none on the deepest shade; the edges and the lenses take none.
- **A dark edge.** The hair, the nose's wings, the nose and the frame each have an edge one cell wide, the
  material mixed 78 % toward a deep indigo, `#180A2C`; pixel Casita has none (ADR 0027). It lies
  where the part meets the face or a part behind it, in the order hair, wings, nose, frame and lenses from back to front. The lenses and the glints have no
  edge.
- **Lenses that mirror a landscape.** Each lens shows five bands down it, a blue sky, a pale sky, a bright horizon,
  brown ground and deep ground, dithered where one band gives way to the next, and a glint up in its sky in the bulb's
  white. The nose has a glint on its tip in its top tone. The lenses hide the eyes: the eyes are not drawn while the
  disguise shows, so none peeks round a lens as it grows, nor when a flinch at lightning opens them wide.
- **Steady tones.** The light is that on the house at rest (`RestingLight`, ADR 0030), and the house's lean turns it only
  in steps of 15°, both as on pixel Casita (`PropLight.inBody`), so while the house sways or wobbles after the pop no cell
  changes its tone.
- **No mouth.** The moustache sits under the nose's tip, and the mouth is not drawn once the disguise has grown to 0.6
  of its size.

The whole disguise grows from the nose's upper middle, so it springs out of the face as one thing; at half its size
it covers about a quarter as many cells.

## Consequences

- `Disguise` holds how far it has grown and how far the eyebrows are raised. `DisguiseRenderer` holds the outlines and
  samples them into `DisguiseSprite`, which colors the cells and fills them in runs along each row. A run reaches a
  quarter cell under the next one, so no seam shows the face between them. `CasitaRenderer` draws the disguise after
  the face; `FaceRenderer` leaves out the eyes while it shows and the mouth while it hides it.
- `PixelRamp` and `PixelGrid` are pixel Casita's; `Colors.over` blends the grid's translucent paint.
- `CasitaStyle` holds the disguise's colors: the frame, the lens's sky, pale sky, horizon, ground and deep ground, the
  nose and its wings, and the hair.
- `DisguiseTest` holds the cells on the grid, the dark edges, the nose shaded toward the light, the lenses'
  landscape, the hidden eyes and mouth, the nose, its wings and the moustache in their places, every cell on the
  house, the bend, the raised eyebrows, the growth, the steady tones, the night's light and the low sun's gold.
  `ShowSceneTest` holds the disguise's and pixel Casita's tones while the house sways across the screen.
- The user has tested it on a device, but for the slight gold.

## Considered options

- **Painted as the props are, one soft outline and one blend per part (ADR 0025).** Built first, at the owner's
  request. The owner then asked for the Pixel act's style for everything.
- **Only the glasses and the nose in pixels.** The owner's first words; then "glasses, nose, brows, everything".
- **The whole house in pixels while it wears the disguise.** Not taken: that is the Pixel act's story, and the owner
  asked for the disguise's style, not Casita's.
- **The light's direction itself in steps of 15°, as pixel Casita first took it.** Not taken: the top-right light points
  51° up, 1.2° from the edge of its step, so the wobble after the pop would flip every tone back and forth.
- **The light on the swaying house.** Not kept: its direction turns by up to 8° as the house sways across the screen, so
  dozens of cells changed their tone from one frame to the next, on some screens by day and by night, on every one
  under a low sun.
- **Lenses that let the eyes show through.** Not taken: in the model the lenses hide the eyes, and see-through lenses
  would muddy the house's color with the glass's.
