# The soft light has no rim: the tint and the shading are the light

Since the soft light came in, it laid a thin crescent of the light's color along the edges facing it, 2 % of the house's
width where an edge faced it squarely. Until ADR 0008 that rim was the only place the light's color showed. Since ADR 0008
the light tints the whole body and shades it, and the body reads as lit on its own. In cinematography a rim light
separates a figure from its background, and it comes from behind (see `docs/research/shading-and-lighting.md`, §4).
Casita's rim came from the key light's own side, on top of a tinted and shaded body, so it became a second highlight
on the side that already showed the light. The research found no studio rule against such a rim; leaving it out is a
design choice, made for the look of a body lit by one light, at the cost of the rim's separation from the sky.

Now `RimLight` is gone. `SoftLight` fills the body with the tinted color shaded by `Shading`, one fill, and
`HouseLight` no longer has a rim color. Its strength now only says how far the body is shaded.

## Consequences

- One fill less on every frame, and no crescent outlines to make and keep for each light direction and shape.
- On dark night skies and in a downpour the house's edge shows only through its own color against the sky. The house
  has no outline either, so a color close to the sky's could blend in at its edge. The default blue and the sleeping
  grey stand well clear of the night palette; a user who picks a very dark color has Soft light off as a way back.
- `HouseShape` still keeps the points along a bent outline: `Shading` finds the ends of its blend on them.

## Considered options

- **Keeping the rim, toned down.** Rejected: any rim on the key side doubles the highlight the shading already gives.
- **A rim on the side away from the light, as a back light.** Rejected for now: the screensaver has no light behind
  the house, and inventing one would contradict the sky the house stands in.
