# Props are drawn as cartoons

ADR 0024 gave the props the scene's light and drew them as solids: the skateboard a real board of maple plies, grip
tape with a sheen, a striped graphic, metal trucks in three parts and wheels with a core and a bearing; the shoes leather
loafers with a shine; the light bulb an Edison bulb of shaded glass and a threaded metal cap, lit by a bloom, a halo and
soft rays. Beside the house they read as objects of the painted world, not as Casita's own. The bulb in particular was
drawn with the sun's vocabulary, its glow, bloom and soft rays the sun's in all but size, and read as a second small sun.
ADR 0025 had already found the same for the thought bubbles and the steam, and made them comic signs.

The research note `docs/research/comic-props.md` found that Disney, Pixar and comics keep a stylized character apart
from a painted world by how they draw it, not by how they light it, and that a prop the character owns is drawn as the
character is. So the props now come in two families:

- **Solid props**, the skateboard and the legs in socks and shoes, keep the scene's light (ADR 0024) but are drawn as
  Casita is: a few large, rounded parts in cartoon proportions, one flat color block each, shaded along the light no
  deeper than the house, 8 % (`Shading.DEPTH`), instead of 30 %, and no outline, as Casita has none (ADR 0009). The
  board's deck is an orange accent, `#FF7A3D`, whatever Casita's color, with a dark top, off-white wheels and dark
  trucks; the shoes are black cartoon shoes, large and round with a high toe. The board and the shoes squash a little
  where they land, keeping their area (ADR 0003).
- **Signs**, what emanates from Casita, are flat and keep their colors in any light. The "z", the thought bubbles and
  the steam stay white inked in black (ADR 0025); the light bulb joins them, white inked in black when cold and a flat
  yellow when lit, with short inked rays in place of the sun's glow; the tear, the sweat, the hearts and the glints get
  the same black ink round their own fills. The music notes and the sound waves stay as they are.

Two rules hold for both families:

- **No painterly scene treatment over a prop.** Grain, brush texture, haze, fog or soft focus that the sky may gain is
  drawn under the figure, never over Casita or its props.
- **The soft glow belongs to the sky.** Halos, blooms and soft rays are the sun's and the moon's. A prop may throw light,
  as the bulb warms the roof, and the lit bulb keeps one tight glow within about 1.3 of its radii, but no prop is drawn
  as a glow.

This replaces, from ADR 0024, the "drawn as solids" detail list, the default 30 % shade depth and its reason, that a
small thing turns away from the light faster than a wall, and the bulb's place among the lit solids. It keeps from ADR
0024 the one light for all, the flat colors when soft light is off, the board's one projection, the kept outlines and
the grey rims of the shoes and the trousers. It extends ADR 0025 to the bulb, the tear, the sweat, the hearts and the
glints.

## Consequences

- The board, the legs and the shoes still darken by night and take the moon's tint, but their shade is as shallow as
  the house's. `PropLightTest` holds that a prop's shade is no deeper than the house's.
- The bulb, the tear, the sweat, the hearts and the glints no longer take the light. `IdeaTest` holds that the bulb is
  inked in any light and has no glow beyond about 1.3 radii; it is handed no `PropLight`, as the bubbles are not.
- The large thought bubble and the bulb now share one ink, so the bubble can turn into the bulb with its line kept.
- A frame with the board draws about 13 fills instead of about 39, and a frame with the lit bulb no soft rays, bloom or
  halo. `CasitaStyle` loses the board's material colors, the shoe's shine and the bulb's glass, metal and window.
- `Skateboard` and `Foot` carry a squash, set by the acts at a landing or a step and read off the clock as all motion is
  (ADR 0001). It is drawn as a scale of the canvas about the point of contact, so the kept outlines stay.

## Considered options

- **Keep the props as ADR 0024 drew them.** Rejected: drawn as objects, the board and the bulb belong to the painted
  world, and the bulb reads as a small sun.
- **Ink the solid props too.** Rejected: Casita has no outline, so inked props would be drawn more comic-strip than
  their owner. Ink stays with the signs.
- **A board in a color worked out from Casita's, such as its complement.** Rejected: one fixed accent is simpler and
  reads on every house color the user may pick; orange is the color the board's underside already had.
- **Keep the solid props' shade at 30 %.** Rejected: the reason was physical, not a matter of style; next to the house's
  8 % it made the props look modelled and the house flat.
- **Black loafers, made rounder and larger.** Rejected for classic cartoon shoes, which read better at the screensaver's
  size and match the cartoon legs that widen toward them.
- **The bulb as a sign with no glow at all.** Rejected: a tight glow tells a lit bulb from a cold one at a glance, as
  long as it stays within the bulb's own size and does not grow into a bloom.
- **Leave the tear, the sweat, the hearts and the glints flat.** Rejected: one sign family is easier to read, and the
  pale blue tear hardly showed on a blue house without ink.
- **Rigid props.** Rejected: a fixed shape moved from frame to frame looks like furniture, not like part of a character.
