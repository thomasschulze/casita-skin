# Build, test and structure

## Build and test

Python 3.10 or newer, JDK 17 or newer and an Android SDK with a platform and build-tools (set `ANDROID_HOME`):

```sh
python3 tools/test.py
python3 tools/build.py --android-platform 35
```

The tests of the preview tools need Pillow and are skipped without it. To run every test, install the version that the
`Check` action uses, which needs Python 3.11 or newer:

```sh
python3 -m pip install -r requirements-test.txt
```

The linters, Checkstyle for Java and Ruff for Python, need JDK 21 or newer; the first run downloads Checkstyle:

```sh
python3 -m pip install -r requirements-lint.txt
python3 tools/lint.py
```

`tools/render_preview.py` draws Casita without a device using Java2D: a contact sheet of all states, one of the voice
skin's light through the day (`dist/preview/voice-light.png`) and an animation of a whole voice turn to `dist/preview/`, plus the thumbnail `assets/skin.webp` and the icon `assets/icon.png`. For
the screensaver it adds a contact sheet of all acts with a last row for night rest (`dist/preview/screensaver-acts.png`),
a still of the screensaver (`dist/preview/screensaver.png`), one of all weathers, the house in a pause and at the weather's best
moment: a hop of the happy act, the tear of the sad one, a flinch at lightning or else a dance (`dist/preview/screensaver-weather.png`), one of all weathers at sunset, at dusk and on a portrait screen
(`dist/preview/screensaver-weather-hours.png`), one of the sun and moon in motion in
landscape and portrait (`dist/preview/screensaver-sky.png`), one of the moon's phases from the north, from the south, in
fog and at dusk (`dist/preview/screensaver-moon.png`), one of the sky through the sun's states from night to noon
and back (`dist/preview/screensaver-sun.png`), an animation of a whole day in ten seconds (`dist/preview/sun-day.webp`), one of several acts with shortened pauses
(`dist/preview/screensaver.webp`), one of the newest act alone, the last in the `Act` enum (`dist/preview/new-acts.webp`) and the animations in the [README](../README.md): the voice turn
with the house in the middle of the frame (`docs/casita.webp`), and at 320×200 the kickflip in snow by day
(`docs/kickflip-in-snow.webp`), Pixelguy at sunset (`docs/pixelguy-at-sunset.webp`), the dance party in a thunderstorm at
night (`docs/dance-party-in-storm.webp`) and the shooting star on a clear night (`docs/shooting-star.webp`), which the
screensaver page shows too. All animations are lossy animated WebP at 25 fps (ADR 0031); the README's do not live under `assets/` so
that they stay out of the package (needs Pillow).

`tools/render_preview.py --act <NAME>` draws a single act instead, named by its constant in the `Act` enum in any case,
and leaves every other picture alone: `dist/preview/act-<name>.webp`, the act and 0.6 s of the pause after it at 1280×800
and 25 fps, by day, or at night if the act needs the night sky.

`tools/pixelguy/author.py` draws Pixelguy's frames from shapes on a skeleton and the hand-pixeled stamps beside it, and
writes them into `src/.../render/PixelguyFrames.java`. Change a pose or a stamp there and run it again; never edit the
Java source, which `tools/test_pixelguy_author.py` checks against the tool.

## Install a ZIP

For testing, you can install a self-built ZIP (`dist/casita-skin-<version>.zip`) directly under
**Plugin Manager > Developer tools > Install from ZIP**. It cannot replace a Casita installed from GitHub; that one has
to be uninstalled first, and its settings are lost.

## Structure

| Package | Job |
| --- | --- |
| `animation` | plain Java, without Android: states, gestures per state, blinking (`GestureBlink` for the blinks that come with darts of the eyes), hops, perking up at a follow-up question (`PerkUp`), nodding, breaths and sways that never repeat exactly (`Loop`), the wandering eyes (`Glance`), level envelope, artificial syllables, the voices of a pretend conversation, heard and answering, in the chat act and the README's animation of a voice turn (`PretendVoice`); `CasitaAnimator` yields a `Pose` per frame whose extras (sound waves, thought bubbles, "z", notes, hearts, tear, sparkles, steam, sweat, light bulb) are each an `Accent`, the skateboard a `Skateboard`, the disguise's glasses, nose, eyebrows and moustache a `Disguise`, the ride both board tricks share `SkateRide`, Ponder's timing that its drawing shares `Idea`, and the legs it dances on `Legs` with a `Foot` each, and the lashes how far they have grown, 0 to 1. For the screensaver the acts (`Act` with the key of its switch, each played by a `Choreography`; the acts switched on and the pause between them a `ShowProgram`), `ShowSchedule` for what plays when (pauses and random acts, which acts the weather, the night sky and the kind of show allow, the usual show, the dances to music or the night rest, and how long its pauses last, the night rest's dozing, peeking and morning hop with `NightRest`, the sun's glide with `SunGlide` and the show's clock), `MusicRole` for whether an act is a dance or needs music, the dance party's moves (`DanceMove`) on the shared beat (`DanceBeat`), Pixelguy's way through each of his acts (`PixelguyRoute`, leg by leg: gaits, stunts, the climb, the way down his rope and the roof, the flights in which he makes several moves, his ride on the skateboard, and the run and the jog, which have one pace each), his rope, how low it hangs and how it swings (`Rope`), how the house turns its eyes and its body to him, starts and gives under him (`PixelguyWatch`), the line of the roof he climbs (`RoofLine`), the moonwalk's way (`MoonwalkRoute`: glides with `MoonwalkStep`, which says where each foot steps from its hip (`Stride`), spins with `SpinTurn`, which the dance party's spin shares, a hold and a toe stand, shared by the moonwalk and the dance party) and `MusicBop` for bopping to the music between them, `Mood` for how each `Weather` makes the house feel, which the happy and the sad act wait for, `WeatherOverlay` for the flinch at lightning and the happy act's gaze at the snowflakes, `SunPosition` for the sun's elevation and course and what follows from it (`Daylight` for day or night, the day's light, the starlight and whether the night sky is out for the shooting star), `MoonPhase` for the moon's phase and the hemisphere it is seen from, `Lightning` for the flashes, `SkyBodyMotion` for the motion of sun and moon, `Salt` for the numbers that give everything irregular, from the lightning to the snowflakes, a pattern of its own, and `ShowAnimator`, which yields a `ShowFrame` per frame from the schedule's cue, with Pixelguy, the boy who runs, tumbles and waves in front of the house, climbs its roof, comes down on it on a rope and skates past it, as a `Pixelguy`, his rope as a `Rope`, and `ActStage`, which plays one act on its own for the tests and the preview; `StepAside` lets the voice skin glide smoothly aside and back; `BodyTrail` lets the body trail fast motion on two `Spring`s and `RoofDip` dips the roof's tip on a hard stop, both laid over the finished pose by `FollowThrough` in the voice skin and the screensaver |
| `render` | `CasitaRenderer` draws a `Pose` through the `Painter` interface, independent of the drawing library, in a `HouseLight` when the `CasitaStyle` has a soft light (`LightTint` tints the body's color by the light, `PropLight` gives the props a lit and a shade color for each of their materials in it, `Shading` fills it shaded and lays a low sun's golden `Sheen` in the same fill; `HourLight` is the key light by the sun's elevation, from which `SkyLight` makes the screensaver's light in its sky and weather and `VoiceLight` the voice skin's), the outline with the roof's tip as far down as it dips, its walls bowed by a squash (`WallBulge`) and its body bent along its spine (`BentAxis`), all three in `HouseShape`, and turned about its upright axis as a `SolidHouse` with walls, a roof and a back, with the sound waves, "z" and, for the screensaver, music notes, all in Casita's color, and hearts, sparkles, the tear and sweat (`AccentRenderer`), the thought bubbles (`ThoughtBubbles`), flat discs in Casita's color, the color the "z" take, Ponder's steam (`SteamPlume`) and Ponder's light bulb (`IdeaBulb`), painted as a cloud's lobe is (`CloudLobe`) as the board and the shoes are; `FaceRenderer` draws the eyes, the mouth and the lashes that hang on the eyes' lids; `PixelCasita` draws the house as pixel Casita for the Pixel act, its face sampled into a `PixelGrid`; `SkateboardRenderer` draws the board seen a little from above, its plies, trucks and bolts, its wheels turning as it rolls, also mid-kickflip or tilted in the ollie, with the outlines for each degree of its roll in `BoardView`; `PixelguyRenderer` draws Pixelguy on the house's floor line, as high above it as he is on his rope or in the air, or where the roof takes him while he holds on to it, a cell at a time, his frames picked and painted by `PixelguySprite` from `PixelguyFrames`, which `tools/pixelguy/author.py` writes; `RopeRenderer` draws his rope behind him in the same cells, both on the `PixelguyGrid`; `DisguiseRenderer` draws the disguise on the face as pixel art, its parts sampled into a `PixelGrid` in the body that a `DisguiseSprite` holds, which shades them on a `PixelRamp` per material and fills them in runs along each row (`PixelRuns`, which Pixelguy shares); `LegsRenderer` draws the legs in black trousers and socks under the house, the knee curving out, and `Shoe` the shoes, which bend at the ball as the heel comes up, the legs reaching up to their hips in the house's leaning, bending, stretching body (`BodyFrame`, in which the house, its face and its accents are drawn too); `VoiceHouse` draws the voice skin's house in the light of the hour; `ShowScene` draws the screensaver on a `Screen` from its `ShowLayout` (where the house, the sun, the moon and the shooting star sit on the screen, clear of each other) with the sky by the sun's elevation (`SkyGradient`, its color script in `SkyPalette`; `SteppedSky` keeps its colors and the clouds' light while the sun stays within a `SunStep`, a twentieth of a degree), the low sun's light along the horizon (`HorizonGlow`), the stars (`StarField`), the sun (`Sun`, its colors by how low and how veiled it is in `VeiledSun`) on its way up and down and the moon (`Moon`, its lit side, shade and maria by its phase in `MoonShape`), both placed by `SkyBodyPlace`, and the shooting star (`ShootingStar`); `WeatherLook` says in one table how each weather looks by day and by night, `WeatherTint` gives its colors, blended between day and night through twilight, `CloudLight` works out the one light all of it shares (with `SunOnClouds`, the sun's light on clouds before it, and `MoonOnCeiling`, the moon behind a closed sky), and `WeatherLayers` draws it: the clouds (`Clouds` with their shapes in `CloudShape` and `CloudLobe`, the overcast ceiling `CloudDeck`), the far cloud bank (`CloudBank`), fog (`FogBands`), rain (`Rain`, `RainVeil`, `RainSheets`, by its `Rainfall`), snow (`Snow`, `SnowDust`, `SnowCrystal`), sleet's wet flakes (`WetFlakes`), hail (`Hail`), all that falls leaning with the gusts (`LeaningFall`, `Gusts`, fine things far off as a `PatchField`, how many, how fast and how large as a `Swarm`, what the ice and snow share in `IceLight`), wind (`WindRibbons` along a `WindPath`, `Leaves`) and lightning (`LightningBolt`, `BoltShape`); `KeptBlends` keeps the color blends a painter draws with, so a steady frame makes none anew, and `Standpoint` moves the canvas from one thing to the next without saving it for each; `FigureFit` fits Casita into a frame, `PanelClearance` knows the room beside Kiosk Satellite's result |
| `skin` | `VoiceSkinSession` follows Voice Satellite through the plugin SDK, holds the current state and shows or hides the overlay; `SkinFrameSource` hands both looks the same house, its pose, how far it has stepped aside and the sun that lights it, so switching between them keeps it where it is; `SpeechOnset` tells from the level when the answer can be heard; `ResultPanelExpectation` decides in one place from the turn's events whether a result panel is expected; `ResultPanelForecast` predicts from a turn's tools whether Kiosk Satellite will show a result; `SkinSettings` holds color, gestures and soft light, and the color and soft light apply to the screensaver too |
| `screensaver` | without Android: offers the screensaver to Kiosk Satellite, without crashing on older versions; `ShowSettings` reads its settings, `NightHours` holds the night rest hours, `DeviceClock` reads the device's time, `Surroundings` follows the chosen weather entity, sun entity and media player (each named by an `EntityChoice`, which ignores entities of another domain; all through `EntityFeed`, which reads each state as an `EntityState`) and decides where the sun stands, for the screensaver and for the voice skin's light: by the sun entity, else by day or night as the weather or the clock tells, `WeatherConditions` names the weather of each Home Assistant condition, `SunReading` holds what the sun entity says and places the sun at any moment by the day's course (`SolarCurve`, times read by `IsoInstant`), `LunarCurve` works out the moon's phase from the device's clock, `ShowFrameSource` passes everything on to its animation |
| `android` | `Painter` on an Android `Canvas`, the views and the two overlay looks, the screensaver's view |

`CasitaPlugin` only wires the parts together. The tests under `tests/` run without a device.

How the motion follows the craft of animation (squash that keeps the area, a body that bends, anticipation, holds,
overshoot, slow in and slow out, eyes that lead) is in [animation.md](animation.md), with the research behind
it in [research/](research/animation-principles.md) and the decisions in [adr/](adr/).
