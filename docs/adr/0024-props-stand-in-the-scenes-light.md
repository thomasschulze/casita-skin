# Props stand in the scene's light

Next to the painted sky, clouds and sun, a prop in flat colors of its own, the same by day and by night and with no side
toward the light, looks like clip art. The body and what is drawn in its color take the light (ADR 0008); the props
have to as well.

`PropLight` gives the props the house's light:

- **One light for all.** `CasitaRenderer` hands the `HouseLight` it lights the body with to the props as a `PropLight`,
  but to the disguise the light on the house at rest (ADR 0028). For a material it gives a lit color, `LightTint.lit` of
  it, and a shade, `LightTint.shadow` of that moved 30 % toward the shading's dark, and the light's direction, so each
  prop is lit on the side the house is. A prop may ask for another depth: the steam's shade goes 12 % of the way, as
  light shines into it; the bulb's contact under its cap is darker.
- **In the screensaver a low sun lays a slight gold on them** (`Gilding`), while the house wears its sheen (ADR 0011), of the same color and
  as strong by the same hours and weather. The owner asked for a "much slighter golden lightning on pixelguy and
  everything else (bubbles, ...)": it shows on a second look and leaves every thing its own color. Nearest the light it
  is fullest, and it is gone 75 % of the way across, along a smooth curve. At its full it takes 10 % of a color's blue
  and gives 5 % more red, then mixes the color 17 % toward the sheen's. A color without red goes 25.5 % of the way, to a
  gold taken 60 % toward the sheen's pale rose, so a blue does not turn grey. Below half the brightness of white a color
  takes less, by the square of it, so black trousers, shoes and grip stay black. At sunset the white sock goes from
  `#D6D6D6` to `#E6D7BA` toward the sun, the leather from `#393939` to `#413E3B`. A gleam's white goes up to 30 % toward
  the gold. The accents take it too, as ADR 0026 has them, the disguise in its tones (ADR 0028), and Pixelguy, his skateboard,
  his parachute, his rope's light strip, the sports cars, the yellow and the orange one, the bits of a windscreen and the smoke
  (ADR 0030). From 15° up, by night and without a soft light there is none, and nothing changes. In the voice skin, which has no sheen, the thought
  bubbles, the sound waves and the "z" never take it.
- **Black, grey and white clothes take only the light's brightness.** The trousers, their stripe, the socks and the
  shoes' leather keep their hue and shade toward plain black, but for the slight gold (ADR 0029).
- **Off means flat colors.** With soft light off a prop keeps its form, lit from the top right, but takes no tint: its
  lit color is its own.
- **Painted as the clouds are.** How a prop's parts are drawn in this light is ADR 0025's rule.
- **Kept to what the sky uses.** Mostly the `Painter`'s gradient fills and glows, with fades through alpha on fixed
  colors, so `KeptBlends` reuses its shaders; the filament is a plain stroke, the bolts and the axles' tips plain ovals;
  no thin strip of light along an edge (ADR 0014); outlines of few curves, made at about their size on the screen and
  kept: the board's for each whole degree of its roll (`BoardView`), the shoe's for steps of its heel, its tip and its
  turn, the leg's for steps of its knee and its reach, stretched along the leg.
- **What keeps its own color.** The face; the hearts, glints, tear and drop of sweat, which float
  around the house as the props do, but for the slight gold; pixel Casita, which is the house and takes no gold
  (ADR 0027); the contact under the bulb's cap, which takes none; the grey rims of the shoes and trousers, so they show on the night sky, and the
  shoes' black soles; the bulb's glass, white while cold and warm as it lights, which takes only the light's
  direction, and its filament and halo, a light of their own; and the house's shadow on the deck. The thought bubbles, the "z", the sound waves and the music notes
  are drawn in the house's tinted color, as the body is (ADR 0026).

## Consequences

- By night every prop darkens with the house; the board, the bulb's cap and the steam take the moon's tint, and a
  sunset warms them, while the clothes only darken. `SkateboardTest` and `LegsTest` hold that the board and the shoes
  darken by night.
- `GildingTest` holds how slight the gold is, `PropLightTest` that it comes and goes without a jump and that nothing is
  gilded by day, by night or without a soft light, `SkateboardTest`, `LegsTest`, `IdeaTest`, `DisguiseTest`,
  `SportsCarTest`, `CrashedCarsTest`, `PixelguyLightTest`, `PixelguyParachuteTest`, `PixelguyDropInTest` and `CasitaRendererTest` each prop and accent under it, the face without it, `VoiceHouseTest` the voice skin's accents without it, and `PixelCasitaTest` pixel Casita without it.
- The gold costs no fill: while it shows, a part's one blend runs through six colors instead of two, a leg's through five;
  of the sports cars and the smoke, flat by day, the large rectangles become blends of nine, and of his parachute the
  rows that cross a border between two bands of light blends that step there, as Pixelguy's own do at any hour (ADR 0030).
- A frame with a prop draws several fills for it. On the user's kiosk that runs smoothly.
- The props have classes of their own: `ThoughtBubbles`, and Ponder's `SteamPlume` and `IdeaBulb`, beside
  `AccentRenderer`; `Shoe` draws the shoes for `LegsRenderer`, and `BoardView` holds the board's outlines for a roll.
- The tests' painters (`CasitaRendererTest.Extent` and `TurnedExtent`) know the house by its color, not as the first
  outline drawn, since a prop made of outlines is drawn before it; a glow may reach past the figure's room by the voice
  skin's full-screen padding, as it has no edge to be cut, a solid part may not.
- The user has tested it on a device, but for the slight gold.

## Considered options

- **Flat props.** Rejected: they stay clip art beside the sky.
- **Props tinted as the body is, but flat.** Rejected: the color fits the scene, but the props still have no side
  toward the light.
- **The house's sheen on the props.** Rejected: a white, a skin or a yellow takes 15 % of it, which does not show, and
  all of it turns black trousers khaki.
- **The slight gold on the voice skin's thought bubbles, sound waves and "z" too.** Rejected by the owner together with
  the sheen there (ADR 0011): it only matched the gold on the house, and without that it would come from nowhere.
- **A clear and a bold gold**: a narrow golden zone on the sun's side, dark tones going to bronze and light ones to a hot
  cream. Rejected by the owner, who asked for a much slighter one: it browned the trousers and the board's grip.
- **Shading with strips of light along the edges.** Rejected: ADR 0014 found that such a strip flickers as it moves.
- **Each prop's outline made anew every frame.** Rejected: the Android painter turns each outline into a path once, as
  outlines are few; a new one every frame would make a path every frame. The legs, whose shape changes all the time,
  are one kept outline for each step of the knee's bend and the leg's reach, stretched from the hip to the ankle. Only
  the sock, which joins the moving leg to the moving shoe, changes its four corners each frame; it is not made an
  outline but filled from its corners (`Painter.fillRoundedPolygon`), which the Android painter traces into the one
  path it keeps for shapes that change (ADR 0029).
