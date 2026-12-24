# Props are painted as the clouds are

Props drawn as detailed objects, with material sheens, a striped graphic, threaded metal and a bulb lit by the sun's
glow, bloom and rays, read beside the house and the painted sky as objects of another picture, and such a bulb as a
second small sun. The research note `docs/research/comic-props.md` proposed drawing them as cartoons, as Casita is.
Rendered and set side by side, that and four other looks were turned down (see the options below); what fitted was to
paint each prop the way the sky's clouds are painted. The sky is what the props stand in front of, so painted alike
they belong to the scene without matching Casita's flat body, which stays as it is.

**The rule.** Every part of a solid prop is painted as a cloud's lobe is (`CloudLobe.fillPart` and `gleamPart`), but for
the trousers and socks, which are shaded across the limb:

- **One soft outline**, rounded, with no rim, ink or hard highlight on it.
- **One blend of two colors along the light**: fully lit up to 0.65 of the way toward the light from the part's middle,
  then blending to the shade at the far edge. The colors come from `PropLight`, and while a low sun lays its slight gold
  on the lit side the same blend runs through six colors (ADR 0024).
- **One soft gleam** (`fillGlow`) toward the light, on rounded parts.

What it means for each prop:

- **The skateboard** is painted part by part; its parts and sizes are ADR 0026's.
- **The legs and shoes**: the shoes' leather is painted by the rule, the trousers and socks shaded across; their shapes
  and colors are ADR 0029's.
- **The light bulb** is soft glass and a cap. Its glass is a pale white, `#F7F8FB`, blending to `#E0E3E9` away from the
  light, and takes no gold; as it lights, a warm glass of yellow into amber is laid over the white. On top, a cap with a small darker
  contact under it, lit by the rule. Inside, one filament arc; on the glass, a gleam. It shines gently: one soft halo,
  breathing slowly with the bulb, reaching about 1.8 of the glass's radii. It lights the roof beside it.
- **The steam**: each burst is a small cloud billow of three puffs, painted as the sky's are, lit nearly white in any
  light (its lit side 85 % of the way to white, its shade, 12 % deep, 60 %), with a gleam. A burst grows from 0.045 to
  0.08 house widths to either side of its middle, the first ones less (0.72 of that, each later one 0.14 more, up to
  all of it), tips gently as it curls, and fades as it dissolves. It rises as far as the figure's room above the roof's
  tip leaves for its billow, with 0.004 to spare.

**Squash.** The board and the shoes squash a little where they land or step, keeping their area (ADR 0003), so they
give under the house as a character's props do, not as furniture. The board gives 0.4 of the house's own landing
squash: 4 % as the house hops on, about 5 % as it lands the Kickflip and about 6 % the Ollie. A Moonwalk shoe gives up
to 6 % as its heel comes down.

## Consequences

- A frame with the lit bulb draws one soft halo for its light. `CasitaStyle` holds the bulb's glass colors and the
  steam's near white.
- `SteamPlume` is handed the `PropLight`. Its billow's outline is kept as the sky's lobes are, so the steam adds no
  outline per frame.
- `Skateboard` and `Foot` carry a squash, set by the acts at a landing or a step and read off the clock as all motion
  is (ADR 0001). It is drawn as a scale of the canvas about the point of contact, so the kept outlines stay.
- `SkateboardTest` holds the board's squash and that its wheels show turning, `LegsTest` and `PropSquashTest` the
  shoes' squash, and `IdeaTest` the white cold glass, the bulb's one halo and the steam painted as the clouds are.
- The user has tested it on a device.

## Considered options

- **Props drawn as detailed objects**: a board of maple plies with grip tape with a sheen, a striped graphic, metal
  trucks and wheels with a core, marks and a bearing; leather loafers with a shine; an Edison bulb of shaded glass and
  a threaded metal cap, lit by a bloom, a halo and seven soft rays. Rejected: in their detail they belong to another
  picture, and the bulb reads as a small sun.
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
- **Inked steam**, white puffs inked in black. Rejected: next to the painted clouds an inked puff reads as a sign, and
  steam is the scene's, not Casita's thought.
- **Rigid props.** Rejected: a fixed shape moved from frame to frame looks like furniture, not like part of a
  character.
