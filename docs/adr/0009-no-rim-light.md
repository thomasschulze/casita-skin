# The soft light has no rim: the tint and the shading are the light

The soft light tints the whole body and shades it (ADR 0008), and the body reads as lit on its own. In cinematography
a rim light separates a figure from its background, and it comes from behind (see
`docs/research/shading-and-lighting.md`, §4). A rim from the key light's own side, on top of a tinted and shaded body,
is a second highlight on the side that already shows the light. The research found no studio rule against such a rim; leaving it out is a
design choice, made for the look of a body lit by one light, at the cost of the rim's separation from the sky.

So the soft light has no rim. `Shading` fills the body with the tinted color, shaded, in one fill, and
`HouseLight` has no rim color. Its strength only says how far the body is shaded.

## Consequences

- One fill for the body on every frame, and no crescent outlines to make and keep for each light direction and
  shape.
- On dark night skies and in a downpour the house's edge shows only through its own color against the sky. The house
  has no outline either, so a color close to the sky's could blend in at its edge. The default blue and the sleeping
  grey stand well clear of the night palette; a user who picks a very dark color has Soft light off as a way back.
- `HouseShape` keeps the points along a bent outline for `Shading`, which finds the ends of its blend on them.

## Considered options

- **A rim**, a thin crescent of the light's color along the edges facing it, 2 % of the house's width where an edge
  faces it squarely. Built first, when it was the only place the light's color showed. Rejected once the body was
  tinted and shaded: it became a second highlight.
- **Keeping the rim, toned down.** Rejected: any rim on the key side doubles the highlight the shading already gives.
- **A rim on the side away from the light, as a back light.** Rejected for now: the screensaver has no light behind
  the house, and inventing one would contradict the sky the house stands in.
