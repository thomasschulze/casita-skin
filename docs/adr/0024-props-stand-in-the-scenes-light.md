# Props stand in the scene's light

Next to the painted sky, clouds and sun the props looked like clip art: the skateboard was three flat strokes and four
ovals, Ponder's steam three grey discs on the roof's tip, its light bulb a yellow disc half stuck in the left roof slope,
and the moonwalk's shoes black slabs that tipped rigidly on zigzag legs. Only the body and what is drawn in its color
took the light (ADR 0008); every prop kept its own flat colors by day and by night, and had no side toward the light.

`PropLight` now gives the props the house's light:

- **One light for all.** `CasitaRenderer` hands the `HouseLight` it lights the body with to the props as a
  `PropLight`. For a material it gives a lit color, `LightTint.lit` of it, and a shade, `LightTint.shadow` of that moved
  toward the shading's dark, by default 30 %, less for what the light shines into, such as the steam, the glass and
  the pale wood, more for the bulb's metal cap, and the light's direction, so each prop is lit on the side the house is.
- **Off means flat colors.** With soft light off a prop keeps its form, lit from the top right, but takes no tint: its
  lit color is its own.
- **Drawn as solids.** The board is one projection seen 18° from above through its whole roll, its grip, maple edge,
  bright underside, trucks and wheels each shaded; the legs, in black trousers, are shaded across, the shoes' leather toward the light;
  the steam's puffs are shaded below and lit on their crowns, the thought bubbles are balls, the bulb has glass and a
  metal cap.
- **Kept to what the sky uses.** Mostly the `Painter`'s gradient fills, balls and glows, with fades through alpha on
  fixed colors, so `KeptBlends` reuses its shaders; the wheels' cores and the filament are plain circles and strokes,
  and only the cap's threads change their colors, warming with the glow; no thin strip of light along an edge (ADR 0014); outlines of few curves,
  made at about their size on the screen and kept: the board's for each whole degree of its roll (`BoardView`), the
  shoe's for steps of its heel, its tip and its turn, the leg's for steps of its knee, stretched along the leg.
- **What keeps its own color.** The face; the music notes, the sleeping house's comic "z", white inked in black, the hearts, glints, tear and drop of sweat, which float around
  the house as the props do; the grey of the shoes' soles and rims and of the trousers' rim, so they show on the night sky; the bulb's glow and
  filament, which are a light of their own, and the window it reflects; and the house's shadow on the deck.

## Consequences

- By night every prop darkens with the house and takes the moon's tint, and a sunset warms it. `SkateboardTest`
  and `LegsTest` hold that the board and the shoes darken by night, `IdeaTest` held that the thought bubbles took the moon's
  tint until ADR 0025 inked them.
- A frame with a prop draws more fills than before. How smooth that runs on the kiosk can only be judged on the device.
- The props have classes of their own: `ThoughtBubbles`, and Ponder's `SteamPlume` and `IdeaBulb`, took
  the thoughts, the steam and the bulb out of `AccentRenderer`, `Shoe` draws the shoes for `LegsRenderer`, and `BoardView` holds the board's outlines for a roll.
- The tests' painters (`CasitaRendererTest.Extent` and `TurnedExtent`) know the house by its color, not as the first
  outline drawn, since a prop made of outlines is drawn before it; a glow may reach past the figure's room by the voice
  skin's full-screen padding, as it has no edge to be cut, a solid part may not.
- ADR 0008's list of what takes the light now includes the props.
- ADR 0025 later took the thought bubbles and the steam out of the light again: drawn as shaded balls and soft glows,
  they did not match the comic "z", so they are now white and inked in black, as the "z" are.
- ADR 0026 later painted the props as the sky's clouds are: they keep this light but lose the detail listed under
  "drawn as solids" for one soft blend and a gleam each; the bulb lost its bloom, rays and window, and the steam came
  back into the light.
- ADR 0029 later made the shoes' sole and heel black and gave the trousers, socks and shoes only the light's
  brightness, not its hue, so they stay black, grey and white; only their grey rims keep their color as listed here.

## Considered options

- **Flat props, as before.** Rejected: they stay clip art beside the sky.
- **Props tinted as the body is, but flat.** Rejected: the color fits the scene, but the props still have no side
  toward the light.
- **Shading with strips of light along the edges.** Rejected: ADR 0014 found that such a strip flickers as it moves.
- **Each prop's outline made anew every frame.** Rejected: the Android painter turns each outline into a path once, as
  outlines are few; a new one every frame would make a path every frame. The legs, whose shape changes all the time,
  are one kept outline for each step of the knee's bend, stretched from the hip to the ankle.
