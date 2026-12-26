# Settings

Under **Settings > Plugin Manager > Casita**:

| Setting | Meaning |
| --- | --- |
| Casita's color | Default is the ESP32-S3-Box blue (`#18BCF2`). Casita turns gray while asleep. Applies to the voice skin and the screensaver. |
| Gestures | Voice skin only: hopping, tilting, bending, swaying, nodding, breathing and the body trailing fast moves. When off, only eyes, mouth, thought bubbles, sound waves and "z" move. |
| Soft light | On by default: Casita's color tinted by the light and the body, its props, the skateboard, the legs, the light bulb and the disguise, and Pixelguy shaded a little lighter toward it and darker away from it, from the top right in the voice skin, from the sun or moon in the screensaver. In both it follows the time of day: a warm white by day, warmer at sunrise and sunset, in the screensaver with a soft golden sheen on the side facing the low sun and a slight gold on the props, the accents and Pixelguy with what comes with him, darker and cooler by night, never below 72 % of its brightness (see [Day and night](sky.md#day-and-night)); clouds and lightning change it only in the screensaver. When off, Casita is flat, as before 3.5.0; its props, pixel Casita and the solid house in the spins of the dance party and the moonwalk keep their form, lit from the top right. Applies to the voice skin and the screensaver. |

In the **Screensaver** group:

| Setting | Meaning |
| --- | --- |
| Pause between acts | 5 to 120 seconds, default 15. Each pause is randomly up to 30% shorter or longer. |
| Night rest | On by default. During night rest Casita mostly sleeps and wakes only rarely and briefly (see [Night rest](screensaver.md#night-rest)). |
| Night rest starts at, Night rest ends at | an hour of the day from 0 to 23 on the device's clock, by default 22 (22:00) and 7 (7:00). Night rest may span midnight; equal hours mean no night rest. |
| One switch for each act, but a single one, **Pixelguy**, for all the acts he comes in | All on; the table in [The screensaver](screensaver.md) lists the acts. The screensaver picks at random among those that are on and fit the moment: Happy and Sad need a weather entity and fitting weather (see [Weather](sky.md#weather)). If all are off or none fits, Casita just stands calmly. Changes apply at once; an act in progress still plays to the end. |
| Weather entity | Optional, empty by default. A Home Assistant `weather` entity whose weather the screensaver shows (see [Weather](sky.md#weather)). The picker shows only weather entities (older Kiosk Satellite versions show all; anything other than `weather.*` is ignored). |
| Sun entity | `sun.sun` by default. A Home Assistant `sun` entity whose elevation and times of dawn, sunrise, noon, sunset and dusk set the screensaver's sky and the sun's height, and the soft light on Casita in the voice skin (see [Day and night](sky.md#day-and-night)). Empty: day or night by the weather and the device's clock. |
| Southern Hemisphere | Off by default. For homes south of the equator: shows the screensaver's moon the way it looks there: its maria upside down, lit on the lower left while it waxes and on the lower right while it wanes (see [Day and night](sky.md#day-and-night)), and has the seasons half a year on (see [Seasons](sky.md#seasons)). |
| Music player | Optional, empty by default. A Home Assistant `media_player` entity; while it plays, Casita dances (see [Music](screensaver.md#music)). The picker shows only media players (older Kiosk Satellite versions show all; anything other than `media_player.*` is ignored). |

Casita also follows **Voice Satellite > Appearance**: *Theme* (Auto, Light, Dark), *Background* (opacity of the
full-screen background; the skin's default is opaque, as with Voice Only), *Overlay mode* (full screen or docked) and
*Reactive activity bar*. *Text size* plays no part because the skin shows no text.

In full screen with *Background* at 100 % or the skin's default, Kiosk Satellite 2026.12.27 and newer stop drawing the
dashboard under Casita once it has faded in, which can make the animation smoother on slow tablets. The dashboard stays
loaded and is back as Casita fades out. With a lower *Background*, in the docked look and on older versions, it is drawn
all along. Lowering *Background* while Casita is on screen brings the dashboard back at once; raising it to 100 % again
takes the dashboard away only the next time Casita comes up or switches to full screen.

Casita does not follow Android's *Remove animations* or its animation scale: it moves even where they are off
([ADR 0032](adr/0032-casita-ignores-androids-animation-scale.md)).

Select the skin under **Voice Satellite > Appearance > Skin for assistant 1** (or 2): Casita is listed there after the
built-in skins. **Preview** shows it for five seconds.
