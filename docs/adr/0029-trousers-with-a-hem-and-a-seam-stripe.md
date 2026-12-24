# Trousers with a hem and a seam stripe, socks and loafers as in the picture

Legs drawn as one tapered shape in black trousers, with a white sock laid over the bottom of the limb as a gradient,
read as striped stockings rather than as trousers over socks. The owner showed a picture of a moonwalk in black trousers that stop at a clean hem above white socks, with a pale stripe
down the side, and asked for the legs to follow that look, then for the socks and the shoes' shape to follow it too.

- **The trousers** are a shape of their own, shaded across, from the hip down to a hem 0.08 house widths up
  the shin from the ankle. They are loose, as in an animation of the moonwalk the owner sent: 0.068 at the hip,
  widening a little to 0.076 at the hem, so they hang straight rather than taper, more than a third of the shoe's
  length across.
- **The hem** lies square across the shin however the knee bends: every outline of the leg is built across its middle
  line's own direction, not across the line from hip to ankle, and the hem's place along the leg is found from the
  middle line's length near the ankle. Its corners are rounded by 0.003 house widths, enough to soften them.
- **The sock** is white, a shape of its own, shaped as in a sketch the owner sent: it starts 0.02 up under the
  trousers, 0.064 wide, a little narrower than the hem, and runs down to the shoe's opening, where its two bottom
  corners lie a little inside the leather. From the side they lie at the heel counter and at the tongue, so the sock's
  back runs straight down into the heel and its front sweeps forward to the tongue, filling the opening as a foot does;
  toe on they lie at either side of the opening, 0.13 shoe lengths from its middle, so the sock hangs as a tube. The
  shoe gives these corners as it gives the ankle, so they bend, rise and turn with it, and keeps them deep enough in
  the leather, 0.15 to 0.26 shoe lengths up, that they stay hidden however far it bends and turns: at least 0.009
  house widths inside its edge, half again as far as the sock's rim reaches past them. The sock's outline
  is built in large units and drawn scaled down, as the trousers' and the shoes' are, since Android 7 smears a path it
  enlarges. It is shaded across as the
  trousers are, but only 0.07 of the way into the shade, so it stays white and still looks round.
- **The stripe** is pale grey, 0.009 house widths wide, from the hip to the hem, and takes the light
  across the leg as the trousers do. It runs down the outer seam: down the leg's middle when the shoes point to the
  side, moving out to 0.024 from the middle, toward the leg's outer edge, as they turn toe on.
- **The rim.** Sock and trousers each stand on the 0.006 grey rim, drawn behind both, so no grey line falls across
  the sock at the hem. The rims fade in after the black. The sock's rim is its outline widened by as much at its
  sides; at its bottom it only lengthens the sock's end along itself, so it reaches no deeper into the shoe than the
  sock does and no grey nub shows where the shoe tilts.
- **The shoes** are glossy black loafers painted by ADR 0025's rule, shaped as in a close-up the owner sent: 0.2 house
  widths long, tall at the heel counter and low at the toe. From the side, in shoe lengths: the heel
  counter stands 0.3 high at the back; the opening is cut in a straight line sloping down from 0.32 at its back to a
  small tongue 0.255 high at its front, so the white sock shows in a wedge; from the tongue the vamp bulges a little,
  0.2 high, and falls through the toe box, 0.155, to a blunt, round toe whose nose is 0.085 up and rounded by 0.1.
  Below, a block heel 0.275 long stands apart from the ball by an arch 0.035 high. The sole and heel are black, however far the shoe bends: the
  whole outline is filled 0.85 of the way from the grey to the shoe's black, and the grey rim is drawn over it only
  around the leather, running to the same black at the floor, so the grey shows as a rim up the shoe, where it keeps
  the shoe apart from the night sky. The gleam on the toe is 0.75 strong, as patent leather shines. The ankle sits
  0.215 shoe lengths up and 0.19 behind the middle.
- **The step**, as in the owner's animation: a planted shoe stands steeply on its toes, its heel coming up 50° about
  the ball, so the ankle rises higher and the knee bends forward over the toes. Everything up to the
  ball turns with the heel, the vamp above it included, and the shoe bends from there to the floor over the next 0.15
  shoe lengths, so the tongue never tips over the vamp into a notch in the instep. On the tips of its toes it turns 30°
  further about its tip. Standing so on both shoes, the ankle rises about 0.063 house widths and moves
  about 0.11 forward, as seen from the side, so the toe stand at the end of the act lifts the house 0.045, and the legs reach 0.98 of their length, the knees soft.

- **Neutral colors.** The trousers, socks, shoes, their rim and the stripe are neutral black, grey and white with no
  blue in them: trousers `#181818` with a sheen of `#363636`, shoes `#161616` with leather `#424242`, the rim `#808080`,
  the stripe `#C9C9C9` and the socks `#F7F7F7`. Their shaded sides go toward plain black (`PropLight.neutralShade`),
  not into the sky-tinted shadow the other props take (ADR 0024), which on black and white clothes read as blue. Their
  lit sides take only the brightness of the scene's light, not its hue (`PropLight.neutralLit`), so they stay black,
  grey and white under the blue moon and the warm sunset too. Only a low sun's slight gold (ADR 0024) lies on their side
  toward it, a cream on the white sock and hardly any on the black. The rims and the soles take no light at all.

## Consequences

- The leg's outlines depend on its reach as well as on the knee's bend, since the hem lies a fixed length up the shin.
  They are kept, 256 at most, for steps of 0.002 house widths of the bend and 0.008 of the reach, each drawn to the
  leg's exact reach, so the hem lies at most 0.0016 house widths from its place; a leg keeps its stripe for four steps of its place to
  either side. The sock joins the leg to the shoe, both moving, so its corners and its rim's are worked out each frame,
  four each, two shapes a leg, and filled from them (`Painter.fillRoundedPolygon`): no outline is made of them, and
  the Android painter traces them into one path it reuses.
- `LegsTest` holds the hem's height, its width against the hip's, the sock narrower than the hem, under it and shaded
  across, the stripe's place seen from the side and toe on, the sole black and the instep without a notch however far
  the heel comes up, the clothes without color in any light, and the slight gold on the socks while the trousers stay black. Its other tests hold the shoe: the toes on the floor as the heel comes up, the ankle and the sock's ends inside the shoe, the gleam on it.
  `CasitaRendererTest` ties the toe stand's rise to the drawn shoe: on its toes, the legs reach 0.95 to 0.99 of their
  length.
- The user has tested it on a device, but for the slight gold.

## Considered options

- **A plain flat white sock.** Rejected: beside the shaded trousers it read as a flat patch, not a round
  sock.
- **A slim low loafer 0.22 long, its opening level at 0.3 and its toe 0.06 up.** Rejected: it is not the picture's.
- **A shallower step, the heel up 30° and the toes turning 34° further.** Rejected: the owner's animation stands the
  planted shoe steeply on its toes.
- **A low-cut loafer with a long toe that tips up.** Tried first and rejected: the owner pointed back to the picture,
  whose loafer is short, tall and round-toed.
- **A strap with a slot across the instep**, as a penny loafer has. Tried and rejected: the close-up shows a plain
  loafer, and its tongue and sloping opening are what was meant.
- **A grey sole.** Rejected: the picture's sole and heel are black; the grey rim up the shoe is enough to
  show it on the night sky.
- **A beige stripe, as in the picture.** Not taken: a pale grey sits with the grey rims of the shoes and trousers.
- **The sock as a tube down to the ankle, inside the shoe.** Tried first and rejected: the owner's sketch shows the sock
  filling the opening down to the heel counter and the tongue.
- **Slim legs tapering from 0.046 at the hip to 0.044 at the ankle, the sock a gradient over their bottom 0.08.**
  Rejected: trousers and sock in one shape read as a striped stocking.
- **The sock as a gradient on the leg, with a hard top.** Rejected: one shape cannot be wider above the hem
  than below it, so the trousers would not hang over the sock.
- **A stripe on the near leg only.** Not taken: at the moonwalk's size which leg is nearer does not read, and two
  stripes keep the legs alike.
