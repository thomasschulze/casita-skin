# Comic accents are white, inked in black

ADR 0024 put the thought bubbles and Ponder's steam in the scene's light. The bubbles became balls in Casita's color,
shaded toward the light, and the steam became soft glows with no edge, lit on their crowns. Soon after, the sleeping
house's "z" became bold comic letters, white with black ink, which keep their colors in any light. Beside them the
bubbles and the steam read as a second, softer style, and the bubbles hardly showed against a house of the same color.

The thought bubbles and the steam are now drawn as the "z" are:

- **White, inked in black, in any light.** `InkedShape` holds a shape's white and its ink, the same shape grown all
  round, as one outline each: a polygon pushed out for the "z", a cloud's bumps grown for the large thought bubble and
  the steam. It also draws the small bubbles, as a white circle on a larger one of ink, as plain circles need no
  outline. It draws the ink first and the white on top, each with a strength of its own. The "z" are drawn through it
  too, unchanged: their ink and white fade together, so a fading "z" still reads on a white card.
- **Ink ahead of the white where they clear.** With the white on the ink, a shape whose two fade together lets the black
  through and greys before it is gone. The large bubble did so over the bulb's glass, the steam against the sky. So their
  ink starts to fade first, as fast as the white but ahead of it: the bubbles' from 0.35 of the gathering, the white
  from 0.5; a puff's from 0.26 of its life, its white from 0.38. They go pale, not grey. Fading faster instead was
  rejected: the bubbles clear in 200 ms, and a steeper ink jumped from frame to frame.
- **The thought bubbles.** The two small ones are white circles on a black ring 0.012 house widths thick at their size.
  The large one is a cloud, a ring of seven round bumps that meet in sharp notches, and rocks up to 4° as it bobs. Its
  ink is the same bumps grown by the same 0.012, so the line runs as thick into the notches as round the bumps. When an
  idea comes, the timing stays as it was: the small ones drift into the large one, which swells to the bulb's glass and
  fades, its ink first, as the glass shows.
- **The steam.** Each burst is one white puff of six round bumps, inked a seventh of its reach thick, that turns as it
  curls. A solid puff, unlike a glow, has an edge that must stay in the figure's room. So a burst now grows to 0.056 instead of a
  glow of 0.09, and rises as far as the room above the roof's tip leaves for its grown puff, ink and all, with 0.004
  to spare: about 0.115 house widths instead of 0.17. `SteamPlume` works the rise out from the figure's room, so a
  larger puff rises less.

## Consequences

- The bubbles and the steam no longer take the light's tint or its shading. `IdeaTest.theBubblesAreInkedInAnyLight`
  holds that they draw the same by day, by moonlight and without a soft light, and `theSteamIsInkedInAnyLight` that a burst of
  steam is a white puff on its black ink; `SteamPlume` is handed no light at all.
- `CasitaStyle.COMIC_FILL` and `COMIC_INK`, before `SNORE_FILL` and `SNORE_INK`, are the colors of every comic accent.
  The steam's own colors are gone.
- A frame with steam draws two fills per burst instead of seven glows.
- ADR 0026 later took the steam out of the ink, painting it as a cloud's billow, made the large thought bubble round,
  and inked the hearts the same way, red in black.
- ADR 0027 later took the ink away altogether: the thought bubbles are flat discs in Casita's color, as on the
  ESP32-S3-Box, the "z" three strokes in its color and the hearts plain red. `InkedShape` is gone.

## Considered options

- **Shaded balls and soft glows, as ADR 0024 made them.** Rejected: they do not match the comic "z", and the bubbles in
  Casita's color merge with the roof they hang from.
- **Flat discs, as before ADR 0024.** Rejected: flat, they look like clip art beside the painted sky (ADR 0024).
- **Casita's color with an ink outline.** Rejected: two kinds of comic accent, white and colored, would still be two styles,
  and a colored bubble still shows less on a house of its color.
- **Ink and white as overlapping circles.** Rejected: where circles overlap, their alpha adds up as they fade, and
  darker seams show. One outline each has no seams.
- **A polygon with bowed edges for the cloud, inked as the "z" are, the polygon pushed out.** Rejected: each bump leaves
  its notch steeply, so ink pushed out from the polygon thinned to almost nothing in the notches, and at the voice skin's
  size the edge looked dashed. Eight shallow bumps also looked like a gear, not a cloud.
