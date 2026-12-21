# The clouds have no rim: a thin strip of light flickers as they drift

Under an open sky the nearer clouds' crowns had an edge of light toward the sun or the moon: the crown's outline, filled
in the light's color and set off by 1.4 % of the cloud's size, showed as a strip 1 to 2.4 px wide behind the crown. The user saw this
white rim flicker.

The strip lay between two edges of the same outline, and a cloud's outline moves on in steps as it drifts, bobs and
swells by a few pixels a second. Measured on the Android 17 emulator (API 37) at 1280x800:

- The hardware renderer gives an outline as detailed as a cloud's no antialiasing at all at about a cloud's size (tried
  at 70 to 230 px), so its edges move by whole pixels. A circle, an outline of 8 lines and a detailed one 380 px large
  came out smooth. Other devices may differ.
- The software rasterizer does antialias it, but there too the strip's brightness jumped from frame to frame.

Each edge steps at a moment of its own, so the strip changed between one and two pixels wide, as the brightest thing
next to a dark sky. By night 141 pixels a frame jumped by 40 levels or more, and the worst by 166 of 255 there and back.

Now `CloudLobe` draws no rim. The shading and the gleam, a soft glow inside the crown, show where the light comes from.
Both are blends, which move on smoothly.

## Consequences

- By night 96 pixels a frame jump instead of 141, and the worst by half as much. By day the change is small (86 to 74),
  as the rim hardly stood out there. In software none jump that far by night, where 17 did.
- What is left is the clouds' own edge against the sky, which still moves in whole pixels on such a renderer. It is one
  edge with less contrast, not a strip.
- By moonlight the crowns stand out less sharply. They stay well lighter than the night sky.
- One fill and two moves of the canvas less for each near cloud under an open sky.
- `CloudsTest.lightGathersInTheNearCrownsNotOnTheirEdge` holds that no billow peeks out behind its like. It checks what
  is drawn, not how a device rasterizes it.
- The user has tested it on a device.

## Considered options

- **The rim's light blended into the crown's side toward the light.** Drawn at 40, 70 and 100 % of the rim's color. It
  flickered nearly as little by night (97 to 100 pixels a frame), but the worst jump grew with its strength, and it was a
  second highlight next to the gleam. ADR 0009 took the house's rim away for that reason.
- **A wider rim.** Rejected: both its edges would still move in steps.
- **Clouds that move by whole pixels.** Rejected: at a few pixels a second the whole cloud would jerk.
