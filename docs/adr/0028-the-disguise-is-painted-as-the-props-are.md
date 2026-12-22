# The disguise is painted as the props are

The Zak Casita act gives the house a novelty disguise: big black glasses, a nose hanging from their bridge, bushy
eyebrows and a moustache. The owner showed two pictures of the classic one as the model, one in pixels, and asked for
it "not pixelated and in the common style we use". It is worn on the face, so it is drawn inside the body, over the
eyes and mouth, and rides the bend as they do.

It follows the rule of ADR 0026, the props painted as the sky's clouds are, and stands in the scene's light through
`PropLight` (ADR 0024):

- **Frames, wings and hair as a cloud's lobe.** The rims, the bridge, the temples, the nose's wings, the eyebrows and
  the moustache are each one soft outline with one blend from their lit color to their shade along the light. The
  frames are black, lit to a dark grey; the hair is dark grey.
- **The nose shaded across, as the legs are.** It is a long column from between the lenses down past them, so it is
  lit down its ridge toward the light, shaded on the far side and less on the near one, as in the model, with a soft
  gleam on its tip. Its wings lie behind it, either side of its lower half, deeper in color and shade.
- **Lenses that mirror a landscape.** As in the model, each lens shows a blue sky paling toward a bright horizon and
  brown ground below, five colors down the lens, each tinted by the light, with a small gleam up in its sky. They hide
  the eyes: the eyes stay shut while the lenses grow or shrink, so they never show round a lens.
- **Spiky hair.** The eyebrows' strands fan up, the inner ones leaning in and the outer ones out, and the moustache's
  hang down, leaning out. Their tips are rounded only slightly, every other corner as far as its edges allow. The
  eyebrows droop at their outer ends along the roof's slope, so raised, or popping a tenth past their size, they stay
  on the house.
- **No mouth.** As in the model, the moustache sits under the nose's tip and the mouth is not drawn once the disguise
  has grown to 0.6 of its size.

The whole disguise grows from the nose's upper middle, so it springs out of the face as one thing, and keeps its
outlines: each is made once, at about its size on the screen, and only scaled and moved.

## Consequences

- `Disguise` holds how far it has grown and how far the eyebrows are raised; `DisguiseRenderer` draws it from
  `CasitaRenderer`, after the face. `FaceRenderer` leaves the mouth out while the disguise hides it.
- `CasitaStyle` gains the disguise's colors: the frame and its shade, the lens's sky, pale sky, horizon, ground and
  deep ground, the nose and its wings, and the hair.
- A frame with the disguise draws 13 shaded parts and 3 gleams.
- `DisguiseTest` holds the painting, the lenses over the eyes, upright and bent, the nose, its wings and the moustache
  in their places, the hidden mouth, the parts on the house, the raised eyebrows, the growth and the night's light.

## Considered options

- **Pixel art, as in the first model.** Rejected by the owner: "not pixelated".
- **Blue lenses in one blend, a short nose and soft, rounded tufts.** Tried first. The owner asked for the nose
  "a little longer like in the picture and the nose tip more present", then showed a second picture.
- **A round ball for the tip on a narrow bridge, the grin showing under the moustache.** Tried next. Rejected: the
  owner wanted it "like in the picture", a long column with its wings behind it.
- **Lenses that let the eyes show through.** Not taken: in the model the lenses hide the eyes, and see-through lenses
  would muddy the house's color with the glass's.
