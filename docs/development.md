# Build, test and structure

## Build and test

Python 3.10 or newer, JDK 17 or newer and an Android SDK with a platform and build-tools (set `ANDROID_HOME`):

```sh
python3 tools/test.py
python3 tools/build.py --android-platform 35
```

The linters, Checkstyle for Java and Ruff for Python, need JDK 21 or newer; the first run downloads Checkstyle:

```sh
python3 -m pip install -r requirements-lint.txt
python3 tools/lint.py
```

`tools/render_preview.py` draws Casita without a device using Java2D: a contact sheet of all states, one of the voice
skin's light through the day (`dist/preview/voice-light.png`) and a GIF of a whole voice turn to `dist/preview/`, plus the thumbnail `assets/skin.webp` and the icon `assets/icon.png`. For
the screensaver it adds a contact sheet of all acts with a last row for night rest (`dist/preview/screensaver-acts.png`),
a still of the screensaver (`dist/preview/screensaver.png`), one of all weathers, the house resting and at the weather's best
moment: a hop of the happy act, the tear of the sad one, a flinch at lightning or else a dance (`dist/preview/screensaver-weather.png`), one of all weathers at sunset, at dusk and on a portrait screen
(`dist/preview/screensaver-weather-hours.png`), one of the sun and moon in motion in
landscape and portrait (`dist/preview/screensaver-sky.png`), one of the moon's phases from the north, from the south, in
fog and at dusk (`dist/preview/screensaver-moon.png`), one of the sky through the sun's states from night to noon
and back (`dist/preview/screensaver-sun.png`), a GIF of a whole day in ten seconds (`dist/preview/sun-day.gif`), a GIF of several acts with shortened pauses
(`dist/preview/screensaver.gif`), a GIF of the newest act alone, the last in the `Act` enum (`dist/preview/new-acts.gif`) and the two GIFs in the [README](../README.md), the voice turn
(`docs/casita.gif`) and the moonwalk under the day's sky (`docs/screensaver.gif`); they do not live under `assets/` so
that they stay out of the package (needs Pillow).

## Install a ZIP

For testing, you can install a self-built ZIP (`dist/casita-skin-<version>.zip`) directly under
**Plugin Manager > Developer tools > Install from ZIP**. It cannot replace a Casita installed from GitHub; that one has
to be uninstalled first, and its settings are lost.

## Structure

| Package | Job |
| --- | --- |
| `animation` | plain Java, without Android: states, gestures per state, blinking (`GestureBlink` for the blinks that come with darts of the eyes), hops, perking up at a follow-up question (`PerkUp`), nodding, breaths and sways that never repeat exactly (`Loop`), the wandering eyes (`Glance`), level envelope, artificial syllables, the voice of a pretend answer in the chat act and the README's GIF of a voice turn (`PretendVoice`); `CasitaAnimator` yields a `Pose` per frame whose extras (sound waves, thought bubbles, "z", notes, hearts, tear, sparkles, steam, sweat, light bulb) are each an `Accent`, the skateboard a `Skateboard` and the legs it dances on `Legs` with a `Foot` each, and the lashes how far they have grown, 0 to 1. For the screensaver the acts (`Act` with the key of its switch, each played by a `Choreography`; the acts switched on and the pause between them a `ShowProgram`), `ShowSchedule` for what plays when (pauses and random acts, which acts the weather, the night sky and the kind of show allow, the usual show, the dances to music or the night rest, and how long its pauses last, the night rest's dozing, peeking and morning hop with `NightRest`, the sun's glide with `SunGlide` and the show's clock), `MusicRole` for whether an act is a dance or needs music, the dance party's moves (`DanceMove`) on the shared beat (`DanceBeat`), the moonwalk's way (`MoonwalkRoute`: glides with `MoonwalkStep`, which says where each foot steps from its hip (`Stride`), spins with `SpinTurn`, a hold and a toe stand, shared by the moonwalk and the dance party) and `MusicBop` for bopping to the music between them, `Mood` for how each `Weather` makes the house feel, which the happy and the sad act wait for, `WeatherOverlay` for the flinch at lightning and the happy act's gaze at the snowflakes, `SunPosition` for the sun's elevation and course and what follows from it (`Daylight` for day or night, the day's light, the starlight and whether the night sky is out for the shooting star), `MoonPhase` for the moon's phase and the hemisphere it is seen from, `Lightning` for the flashes, `SkyBodyMotion` for the motion of sun and moon, `Salt` for the numbers that give everything irregular, from the lightning to the snowflakes, a pattern of its own, and `ShowAnimator`, which yields a `ShowFrame` per frame from the schedule's cue, and `ActStage`, which plays one act on its own for the tests and the preview; `StepAside` lets the voice skin glide smoothly aside and back; `BodyTrail` lets the body trail fast motion on two `Spring`s and `RoofDip` dips the roof's tip on a hard stop, both laid over the finished pose by `FollowThrough` in the voice skin and the screensaver |
| `render` | `CasitaRenderer` draws a `Pose` through the `Painter` interface, independent of the drawing library, in a `HouseLight` when the `CasitaStyle` has a soft light (`LightTint` tints the body's color by the light, `Shading` fills it shaded and lays a low sun's golden `Sheen` in the same fill; `HourLight` is the key light by the sun's elevation, from which `SkyLight` makes the screensaver's light in its sky and weather and `VoiceLight` the voice skin's), the outline with the roof's tip as far down as it dips, its walls bowed by a squash (`WallBulge`) and its body bent along its spine (`BentAxis`), all three in `HouseShape`, with hearts, notes, sparkles, steam, sweat and light bulb for the screensaver; `FaceRenderer` draws the eyes, the mouth and the lashes that hang on the eyes' lids; `SkateboardRenderer` draws the board from the side, also mid-kickflip or tilted in the ollie; `LegsRenderer` draws the legs, socks and shoes under the house, a shoe up on its toe with the knee bent, the legs reaching up to their hips in the house's leaning, bending, stretching body (`BodyFrame`, in which the house, its face and its accents are drawn too); `VoiceHouse` draws the voice skin's house in the light of the hour; `ShowScene` draws the screensaver on a `Screen` from its `ShowLayout` (where the house, the sun, the moon and the shooting star sit on the screen, clear of each other) with the sky by the sun's elevation (`SkyGradient`, its color script in `SkyPalette`; `SteppedSky` keeps its colors and the clouds' light while the sun stays within a `SunStep`, a twentieth of a degree), the low sun's light along the horizon (`HorizonGlow`), the stars (`StarField`), the sun (`Sun`, its colors by how low and how veiled it is in `VeiledSun`) on its way up and down and the moon (`Moon`, its lit side, shade and maria by its phase in `MoonShape`), both placed by `SkyBodyPlace`, and the shooting star (`ShootingStar`); `WeatherLook` says in one table how each weather looks by day and by night, `WeatherTint` gives its colors, blended between day and night through twilight, `CloudLight` works out the one light all of it shares (with `SunOnClouds`, the sun's light on clouds before it, and `MoonOnCeiling`, the moon behind a closed sky), and `WeatherLayers` draws it: the clouds (`Clouds` with their shapes in `CloudShape` and `CloudLobe`, the overcast ceiling `CloudDeck`), the far cloud bank (`CloudBank`), fog (`FogBands`), rain (`Rain`, `RainVeil`, `RainSheets`, by its `Rainfall`), snow (`Snow`, `SnowDust`, `SnowCrystal`), sleet's wet flakes (`WetFlakes`), hail (`Hail`), all that falls leaning with the gusts (`LeaningFall`, `Gusts`, fine things far off as a `PatchField`, how many, how fast and how large as a `Swarm`, what the ice and snow share in `IceLight`), wind (`WindRibbons` along a `WindPath`, `Leaves`) and lightning (`LightningBolt`, `BoltShape`); `KeptBlends` keeps the color blends a painter draws with, so a steady frame makes none anew, and `Standpoint` moves the canvas from one thing to the next without saving it for each; `FigureFit` fits Casita into a frame, `PanelClearance` knows the room beside Kiosk Satellite's result |
| `skin` | `VoiceSkinSession` follows Voice Satellite through the plugin SDK, holds the current state and shows or hides the overlay; `SkinFrameSource` hands both looks the same house, its pose, how far it has stepped aside and the sun that lights it, so switching between them keeps it where it is; `SpeechOnset` tells from the level when the answer can be heard; `ResultPanelExpectation` decides in one place from the turn's events whether a result panel is expected; `ResultPanelForecast` predicts from a turn's tools whether Kiosk Satellite will show a result; `SkinSettings` holds color, gestures and soft light, and the color and soft light apply to the screensaver too |
| `screensaver` | without Android: offers the screensaver to Kiosk Satellite, without crashing on older versions; `ShowSettings` reads its settings, `NightHours` holds the night rest hours, `DeviceClock` reads the device's time, `Surroundings` follows the chosen weather entity, sun entity and media player (each named by an `EntityChoice`, which ignores entities of another domain; all through `EntityFeed`, which reads each state as an `EntityState`) and decides where the sun stands, for the screensaver and for the voice skin's light: by the sun entity, else by day or night as the weather or the clock tells, `WeatherConditions` names the weather of each Home Assistant condition, `SunReading` holds what the sun entity says and places the sun at any moment by the day's course (`SolarCurve`, times read by `IsoInstant`), `LunarCurve` works out the moon's phase from the device's clock, `ShowFrameSource` passes everything on to its animation |
| `android` | `Painter` on an Android `Canvas`, the views and the two overlay looks, the screensaver's view |

`CasitaPlugin` only wires the parts together. The tests under `tests/` run without a device.

How the motion follows the craft of animation (squash that keeps the area, a body that bends, anticipation, holds,
overshoot, slow in and slow out, eyes that lead) is in [animation.md](animation.md), with the research behind
it in [research/](research/animation-principles.md) and the decisions in [adr/](adr/).
