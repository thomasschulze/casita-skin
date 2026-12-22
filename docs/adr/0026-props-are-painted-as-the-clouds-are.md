# Props are painted as the clouds are

ADR 0024 gave the props the scene's light and drew them as solids: the skateboard a real board of maple plies, grip
tape with a sheen, a striped graphic, metal trucks in three parts and wheels with a core, marks and a bearing; the
shoes leather loafers with a shine; the light bulb an Edison bulb of shaded glass and a threaded metal cap, lit by a
bloom, a halo and seven soft rays. Beside the house and the painted sky they read as detailed objects of another
picture, and the bulb, drawn with the sun's glow, bloom and rays, read as a second small sun.

The research note `docs/research/comic-props.md` proposed drawing them as cartoons, as Casita is. Rendered and set side
by side, that and four other looks were turned down (see the options below); what fitted was to paint each prop the way
the sky's clouds are painted. The sky is what the props stand in front of, so painted alike they belong to the scene
without matching Casita's flat body, which stays as it is.

**The rule.** Every part of a solid prop is painted as a cloud's lobe is (`CloudLobe.fill` and `gleam`), but for the
trousers and socks, which keep their shading across the limb:

- **One soft outline**, rounded, with no rim, ink, hard highlight or material detail on it.
- **One two-color blend along the light**: fully lit up to 0.65 of the way toward the light from the part's middle,
  then blending to the shade at the far edge. The colors come from `PropLight`, its default shade depth unchanged.
- **One soft gleam** (`fillGlow`) toward the light, on rounded parts.

What it means for each prop:

- **The skateboard**, a little thicker and rounder than before: the deck 0.049 house widths thick, its kick 0.08, the
  wheels 0.048 in radius and 0.04 wide. Four parts: the maple deck; its face, the dark grip on top and a plain orange
  underside; one rounded block per truck; the wheels, with a gleam and one faint soft mark that shows them turn. The
  plies, the grip's sheen, the graphic, the axle and the wheels' cores, marks and bearings are gone. The house's
  shadow on the deck stays. The board stands 0.175 house widths high, up from 0.135, so the larger wheels show whole
  below the deck with the trucks between them; the hops on and off rise as much higher (0.11 and 0.08), and the
  Ollie pops 0.145, down from 0.15, to keep its roof in the figure's room.
- **The legs and shoes.** The legs taper less, 0.046 at the hip and 0.044 at the ankle, the trousers shaded as before.
  The sock is plain white, 0.08 up the shin, with no folds. The shoes are slim, low, glossy black loafers, 0.22 long,
  that show the white sock, with a gleam on the toe and no shine crescent. The grey of the soles and the rims stays.
- **The light bulb** is soft glass and one cap. Cold, its glass is the white of the thought bubble it grows from;
  lit, it warms to yellow and amber. Inside, one filament arc; on top, a gleam. It shines gently: one soft halo,
  breathing slowly with the bulb, reaching about 1.8 of the glass's radii. The rays, the bloom, the reflected window,
  the cap's threads and the filament's wires and coils are gone. It still lights the roof.
- **The steam** is no longer inked (ADR 0025): each burst is a small cloud billow of three puffs, painted as the sky's
  are, lit nearly white in any light (its lit side 85 % of the way to white, its shade 60 %), with a gleam. A burst
  grows from 0.045 to 0.08 house widths to either side of its middle, tips gently as it curls, and fades as it dissolves.

**What stays inked.** The comic signs keep ADR 0025's white and black ink: the "z" and the thought bubbles, whose
large one is now a round bubble, not a cloud of seven bumps, so it swells into the round glass of the bulb. The hearts
join them, red inked in black. The music notes, the tear, the sweat, the glints and the sound waves stay as they are.

**Squash.** The board and the shoes squash a little where they land or step, keeping their area (ADR 0003), so they
give under the house as a character's props do, not as furniture: the board by 4 % as the house hops on, 5 % as it
lands the Kickflip and 6 % the Ollie; a Moonwalk shoe by up to 6 % as its heel comes down.

This replaces, from ADR 0024, the "drawn as solids" list of parts and the bulb's bloom, rays and window; it keeps the
one light for all, the flat colors when soft light is off, the board's one projection, the kept outlines and the grey
rims. It takes the steam out of ADR 0025's inked accents and adds the hearts to them.

## Consequences

- A frame with the board draws fewer fills, four parts instead of eleven, and a frame with the lit bulb one soft halo
  instead of a halo, a bloom and seven rays. `CasitaStyle` loses the board's ply, grip sheen, graphic, truck shine, wheel core
  and wheel mark colors, the shoe's shine and the bulb cap's shine, and gains the steam's near white.
- The steam takes the light again: `SteamPlume` is handed the `PropLight`. Its billow's outline is kept as the sky's
  lobes are, so the steam adds no outline per frame. `InkedShape.cloud` is gone.
- The large bubble and the bulb's glass are both round and white, so the bubble turns into the bulb without a seam.
  The glass is fully seen before the bubble's white starts to clear, so no sky shows through between them.
- `Skateboard` and `Foot` carry a squash, set by the acts at a landing or a step and read off the clock as all motion
  is (ADR 0001). It is drawn as a scale of the canvas about the point of contact, so the kept outlines stay.
- ADR 0027 later made the deck thinner, 0.03, and gave the board back its detail, painted part by part as this rule
  paints them: seven plies on the deck's edge, trucks of a plate, a bushing, a hanger and an axle, four bolts on the
  grip per truck, and wheels whose treads lie in the shade, the near ones with a lit face, a bearing and a hex nut. It
  also took the ink off the hearts, the "z" and the thought bubbles.
- `SkateboardTest` holds the board's squash and that its wheels still show turning, `LegsTest` the shoes' squash,
  `IdeaTest` the bulb's halo, the round bubble and the uninked steam, and `CasitaRendererTest` the inked hearts.
- ADR 0028 later made the trousers loose, 0.068 to 0.076 wide, with a hem 0.08 up the shin, over a sock of its own, softly shaded, that
  widens down to fill the shoe's opening, with a pale grey stripe down the outer seam, and reshaped the loafers: 0.2 long, tall at the heel and
  low at a blunt toe, the opening sloping down to a small tongue, with a black sole and heel and a brighter gleam.

## Considered options

- **Keep the props as ADR 0024 drew them.** Rejected: in their detail they belong to another picture, and the bulb
  reads as a small sun.
- **Comic props** (`docs/research/comic-props.md`): an orange board, big round black cartoon shoes, an inked bulb with
  short yellow rays, inked accents, the house's 8 % shading, tried at three strengths. Rejected by the owner: "I don't
  like the design at all". Of its strengths the mild one was preferred, "a little more realistic", and its proportions
  are the ones kept.
- **Pixar-like props**: the mild proportions with glossy wheels, a shadow under the deck and a bulb without rays.
  Rejected: "not Pixar enough".
- **Candy colors and bolder materials.** Rejected: "no Pixar", and the shoes must not be candy-colored.
- **Pixar-like props, second round**: trousers shaded as cylinders, glossy black leather with a hot spot. Rejected:
  the owner asked for the props to match the background, as the clouds are, and to be simpler.
- **Pixel art**, on a chunky grid of 1/40 and a fine one of 1/60 of the house, bubbles, steam and bulb included.
  Rejected: the owner went back to the props painted as the clouds are.
- **Inked steam, as ADR 0025 drew it.** Rejected: next to the painted clouds an inked puff reads as a sign, and steam
  is the scene's, not Casita's thought.
- **Rigid props.** Rejected: a fixed shape moved from frame to frame looks like furniture, not like part of a
  character.
- **Ink the tear, the sweat and the glints too.** Not taken up: only the hearts were asked for.
