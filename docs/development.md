# Build, test and structure

## Build and test

Python 3.10 or newer, JDK 17 or newer and an Android SDK with a platform and build-tools (set `ANDROID_HOME`):

```sh
python3 tools/test.py
python3 tools/build.py --android-platform 35 --version <version>-dev
```

`<version>` is the one in `kiosk-satellite-plugin.json`; `-dev` keeps a local ZIP apart from a release.
It counts as older than the release of that number, even if its code is newer.

`python3 tools/test.py render.RainTest` runs only the Java test classes named and shows what they print; the
package may be shortened or left out.

`python3 tools/mutate.py <list>` shows which errors the tests miss: it puts each error of a TOML list into a copy of the
repo and runs the test classes or the `tools/test_*.py` script named for it. `--help` explains the list. It needs Python
3.11 or newer.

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

`tools/render_preview.py` draws Casita without a device using Java2D and needs Pillow. It writes contact sheets, stills and
animations to `dist/preview/`, which [SHEETS.md](../.claude/skills/preview/SHEETS.md) describes one by one, the thumbnail
`assets/skin.webp`, the icon `assets/icon.png` and the animations of the README and the screensaver page, `docs/*.webp`. All
animations are lossy animated WebP at 25 fps (ADR 0031); those in `docs/` do not live under `assets/` so that they stay out of
the package.

`tools/render_preview.py --act <NAME>` draws a single act instead, `dist/preview/act-<name>.webp`, and leaves every other
picture alone. The [preview skill](../.claude/skills/preview/SKILL.md#look) explains its options.

`tools/pixelguy/author.py` draws Pixelguy's frames from shapes on a skeleton and the hand-pixeled stamps beside it, and
writes them into `src/.../render/PixelguyFrames.java`, without the heads, whose stamps go into `PixelguyHeads.java`, and
into the tests' `PixelguyLooks.java` check sums of what it puts together. Change a pose or a stamp there and run it
again; never edit the Java sources, which `tools/test_pixelguy_author.py` checks against the tool.
`tools/pixelguy/parachute.py` writes his parachute's frames into `ParachuteFrames.java` in the same way, checked by
`tools/test_pixelguy_parachute.py`. `tools/pixelguy/sports_car.py` and `tools/pixelguy/tire_smoke.py` write the sports
car's frames, its wreck's and the orange car's too, and its smoke's into `SportsCarFrames.java` and `TireSmokeFrames.java`, laid out as few rectangles by
`tools/pixelguy/layers.py`, which takes minutes; `tools/test_sports_car.py` checks both.

## Install a ZIP

For testing, you can install a self-built ZIP (`dist/casita-skin-<version>-dev.zip`) directly under
**Plugin Manager > Developer tools > Install from ZIP**. It cannot replace a Casita installed from GitHub; that one has
to be uninstalled first, and its settings are lost.

## Structure

| Package | Job |
| --- | --- |
| `animation` | plain Java, without Android: how Casita moves and what the screensaver plays, [by topic](#animation) |
| `render` | draws it through the `Painter` interface, independent of the drawing library, [by topic](#render) |
| `skin` | `VoiceSkinSession` follows Voice Satellite through the plugin SDK, holds the current state and shows or hides the overlay; `SkinFrameSource` hands both looks the same house, its pose, how far it has stepped aside and the sun that lights it, so switching between them keeps it where it is; `SpeechOnset` tells from the level when the answer can be heard; `ResultPanelExpectation` decides in one place from the turn's events whether a result panel is expected; `ResultPanelForecast` predicts from a turn's tools whether Kiosk Satellite will show a result; `SkinSettings` holds color, gestures and soft light, and the color and soft light apply to the screensaver too |
| `screensaver` | without Android: offers the screensaver to Kiosk Satellite, without crashing on older versions; `ShowSettings` reads its settings, `NightHours` holds the night rest hours, `DeviceClock` reads the device's time, `Surroundings` follows the chosen weather entity, sun entity and media player (each named by an `EntityChoice`, which ignores entities of another domain; all through `EntityFeed`, which reads each state as an `EntityState`) and decides where the sun stands, for the screensaver and for the voice skin's light: by the sun entity, else by day or night as the weather or the clock tells, `WeatherConditions` names the weather of each Home Assistant condition, `SunReading` holds what the sun entity says and places the sun at any moment by the day's course (`SolarCurve`, times read by `IsoInstant`), `LunarCurve` works out the moon's phase from the device's clock, `YearClock` reads the time of year off its date, `ShowFrameSource` passes everything on to its animation |
| `android` | `Painter` on an Android `Canvas`, the views and the two overlay looks, the screensaver's view |

`CasitaPlugin` only wires the parts together. The tests under `tests/` run without a device.

How the motion follows the craft of animation (squash that keeps the area, a body that bends, anticipation, holds,
overshoot, slow in and slow out, eyes that lead) is in [animation.md](animation.md), with the research behind
it in [research/](research/animation-principles.md) and the decisions in [adr/](adr/).

### animation

- **Gestures.** The states and the gestures per state; blinking (`GestureBlink` for the blinks that come with darts of
  the eyes), hops, perking up at a follow-up question (`PerkUp`), nodding, breaths and sways that never repeat exactly
  (`Loop`) and the wandering eyes (`Glance`).
- **Voice.** The level envelope, artificial syllables, and the voices of a pretend conversation, heard and answering, in
  the chat act and the README's animation of a voice turn (`PretendVoice`).
- **The pose of a frame.** `CasitaAnimator` yields a `Pose` per frame, blended from phase to phase by `PoseSmoother`. In
  the pose
  - the extras (sound waves, thought bubbles, "z", notes, hearts, tear, sparkles, steam, sweat, light bulb) are each an
    `Accent`;
  - the skateboard is a `Skateboard`;
  - the disguise's glasses, nose, eyebrows and moustache are a `Disguise`;
  - the legs the house dances on are `Legs` with a `Foot` each;
  - the lashes are how far they have grown, 0 to 1.
- **Stepping aside and trailing.** `StepAside` lets the voice skin glide smoothly aside and back. `BodyTrail` lets the
  body trail fast motion on two `Spring`s, `RoofDip` dips the roof's tip on a hard stop and `TurnTrail` twists and
  stretches a spinning house; `FollowThrough` lays these three over the finished pose, in the voice skin and the
  screensaver.
- **The show and its acts.** For the screensaver:
  - `Act` has the acts with the key of their switch, one for all of Pixelguy's. Each is played by a `Choreography`; the
    acts switched on and the pause between them are a `ShowProgram`.
  - `ShowSchedule` says what plays when: pauses and random acts, which acts the weather, the night sky and the kind of
    show allow, the usual show, the dances to music or the night rest, and how long its pauses last, the night rest's
    dozing, peeking and morning hop with `NightRest`, the sun's glide with `SunGlide`, and the show's clock.
  - `MusicRole` says whether an act is a dance or needs music.
  - `ShowAnimator` yields a `ShowFrame` per frame from the schedule's cue, with Pixelguy as a `Pixelguy`, his rope as a
    `Rope`, his parachute as a `Parachute`, his spell as a `Spell`, and the sports car he drives in with and the one
    that runs into it each as a `SportsCar`.
  - `SkateRide` is the ride both board tricks share, `Idea` Ponder's timing that its drawing shares, and `PixelTurn` how
    the house turns into pixel Casita and back in the two acts that show it.
  - `ActStage` plays one act on its own for the tests and the preview.
- **Dances.** The dance party's moves (`DanceMove`) on the shared beat (`DanceBeat`). The way of the moonwalk and of the
  dance party's moonwalk (`MoonwalkRoute`): glides with `MoonwalkStep`, which says where each foot steps from its hip
  (`Stride`), spins with `SpinTurn`, which the dance party's spin shares, and, in the act alone, a hold and a toe stand.
  `MusicBop` is for bopping to the music between the dances.
- **Pixelguy.** The boy who runs, tumbles and waves in front of the house, climbs its roof, comes down on it on a rope
  and casts a spell on it, skates past it, comes down beside it on a parachute and runs into it as a crash test dummy
  (`Pixelguy`).
  - His way through each of his acts (`PixelguyRoute`), leg by leg: gaits, stunts, the climb, the way down his rope and
    the roof, the flights in which he makes several moves, the face he wears on each and his blinks, his ride on the
    skateboard, floating on his parachute, and the run and the jog, which have one pace each.
  - His rope, how low it hangs and how it swings (`Rope`); his parachute, where it is and whether it is open, falling, a
    heap or being gathered (`Parachute`); the sparks of his spell (`Spell`); his hair swinging after his head
    (`HairSwing`).
  - The line of the house's roof (`RoofLine`), which he climbs. By it `render` draws the eaves and keeps him on the
    moving roof, and by its tip the body trails and the roof dips.
  - How the house turns its eyes and its body to him, starts and gives under him (`PixelguyWatch`).
- **Pixelguy's cars.** His sports car (`SportsCar`), what the crash test makes of it (`CarCrash`), its way and his face
  at the wheel (`SportsCarRide`) and the smoke of its burnout (`TireSmoke`); the ways of the yellow car and the orange
  one in the crash test (`CrashTestRide`).
- **Weather.** `Mood` is how each `Weather` makes the house feel, which the happy and the sad act wait for;
  `WeatherOverlay` is the flinch at lightning and the happy act's gaze at the snowflakes; `Lightning` is for the
  flashes. What the weather leaves:
  - `Wetness`, how wet the rain has made the scene, which `WetnessFollower` carries from frame to frame, and
    `SnowCover`, the snow that lies on it, carried by `SnowFollower`, both by how fast the house moves (`HouseMotion`).
  - `Bouts`, when it hailed and when it was windy last, and `MistFollower`, how much mist and dew the fog has left.
- **Sun, moon and seasons.** `SunPosition` is the sun's elevation and course and what follows from it (`Daylight` for
  day or night, the day's light, the starlight and whether the night sky is out for the shooting star), `MoonPhase` the
  moon's phase and the hemisphere it is seen from, `TimeOfYear` how much of each `Season` there is on a day, in the
  north or in the south, and `SkyBodyMotion` the motion of sun and moon.
- **Irregularity.** `Salt` is for the numbers that give everything irregular, from the lightning to the snowflakes, a
  pattern of its own.

### render

- **The house.** `CasitaRenderer` draws a `Pose`.
  - It draws the outline with the roof's tip as far down as it dips, its walls bowed by a squash (`WallBulge`) and its
    body bent along its spine (`BentAxis`), all three in `HouseShape`, and turned about its upright axis as a
    `SolidHouse` with walls, a roof and a back, as deep as `SolidForm` says and twisted as its roof trails.
  - `FaceRenderer` draws the eyes, the mouth and the lashes that hang on the eyes' lids.
  - `BodyFrame` is the house's leaning, bending, stretching body, in which the house, its face and its accents are drawn
    and the legs reach up to their hips.
  - `VoiceHouse` draws the voice skin's house in the light of the hour.
- **Light.** `CasitaRenderer` draws in a `HouseLight` when the `CasitaStyle` has a soft light.
  - `LightTint` tints the body's color by the light. `Shading` fills the body shaded and lays the golden `Sheen` of the
    screensaver's low sun in the same fill, faded by `LitBlend`.
  - `PropLight` gives the props a lit and a shade color for each of their materials in the light, and them, the accents
    and Pixelguy with what comes with him the slight gold of the screensaver's low sun (`Gilding`).
  - `HourLight` is the key light by the sun's elevation, from which `SkyLight` makes the screensaver's light in its sky
    and weather and `VoiceLight` the voice skin's, without the sheen.
  - `RestingLight` keeps the light on Pixelguy and what comes with him, on pixel Casita and on the disguise while
    nothing changes it.
- **Accents.** `CasitaRenderer` draws the house with
  - the sound waves, "z" and, for the screensaver, music notes, all in Casita's color, and hearts, sparkles, the tear
    and sweat (`AccentRenderer`);
  - the thought bubbles (`ThoughtBubbles`), flat discs in Casita's color, the color the "z" take;
  - Ponder's steam (`SteamPlume`) and Ponder's light bulb (`IdeaBulb`), painted as a cloud's lobe is (`CloudLobe`), as
    the board and the shoes are.
- **Board, legs and disguise.**
  - `SkateboardRenderer` draws the board seen a little from above, its plies, trucks and bolts, its wheels turning as it
    rolls, also mid-kickflip or tilted in the ollie, with the outlines for each degree of its roll in `BoardView`.
  - `LegsRenderer` draws the legs in black trousers and white socks under the house, the knee curving out, and `Shoe`
    the shoes, which bend at the ball as the heel comes up.
  - `DisguiseRenderer` draws the disguise on the face as pixel art, its parts sampled into a `PixelGrid` in the body
    that a `DisguiseSprite` holds, which shades them on a `PixelRamp` per material, as pixel Casita is shaded, and fills
    them in runs along each row (`PixelRuns`, which Pixelguy and his parachute share).
- **Pixel Casita.** `PixelCasita` draws the house as pixel Casita for the Pixel act and under Pixelguy's spell, its face
  sampled into a `PixelGrid`.
- **Pixelguy.** All of it is drawn in the same cells, on the `PixelguyGrid`.
  - `PixelguyRenderer` draws Pixelguy on the house's floor line, as high above it as he is on his rope, on his parachute
    or in the air, or where the roof takes him while he holds on to it, a cell at a time. `PixelguySprite` picks his
    frames and they are painted in the `LightBands` of the scene's light, once `PixelguyFigure` has put each body from
    `PixelguyFrames` together with a head, a face and hair from `PixelguyHeads`, which `tools/pixelguy/author.py`
    writes.
  - `RopeRenderer` draws his rope, `ParachuteRenderer` his parachute and `SpellRenderer` the sparks of his spell behind
    him. The parachute is from `ParachuteFrames`, which `tools/pixelguy/parachute.py` writes and `PixelFrames` reads and
    paints, under a low sun in `LightBands` too.
- **Pixelguy's cars.** All of it but the glass is left out where the screen's `Edges` hide it.
  - `SportsCarRenderer` draws his sports car, the smoke of its burnout and the orange car, on the `PixelguyGrid` too,
    from `SportsCarFrames` and `TireSmokeFrames`. Their rectangles, laid out ahead by the tools that write them,
    `PixelLayers` reads and paints over each other in `LayerColors`, tinted by the light and, under a low sun, gilded
    and shaded across (`PropLight.across`).
  - `SportsCarDriver` puts Pixelguy's head or the crash test dummy's at its window, `TumblingCarRenderer` draws the
    wreck in the air and `BrokenGlass` the glass of the windscreen.
- **The scene and its sky.** `ShowScene` draws the screensaver on a `Screen` from its `ShowLayout` (where the house, the
  sun, the moon and the shooting star sit on the screen, clear of each other), with
  - the sky by the sun's elevation (`SkyGradient`, its color script in `SkyPalette`, leaning toward the `SeasonTone` of
    the time of year); `SteppedSky` keeps its colors and the clouds' light while the sun stays within a `SunStep`, a
    twentieth of a degree;
  - the low sun's light along the horizon (`HorizonGlow`) and the stars (`StarField`);
  - the sun (`Sun`, its colors by how low and how veiled it is in `VeiledSun`) on its way up and down and the moon
    (`Moon`, its lit side, shade and maria by its phase in `MoonShape`), both placed by `SkyBodyPlace`;
  - the shooting star (`ShootingStar`).
- **The weather's look and light.** `WeatherLook` says in one table how each weather looks by day and by night,
  `WeatherTint` gives its colors, blended between day and night through twilight, and `CloudLight` works out the one
  light that clouds, fog, hail and all traces but the wind's share (with `SunOnClouds`, the sun's light on clouds before
  it, and `MoonOnCeiling`, the moon behind a closed sky). `WeatherLayers` draws the weather: all that the next three
  points name.
- **Clouds and fog.** The clouds (`Clouds` with their shapes in `CloudShape` and `CloudLobe`, the overcast ceiling
  `CloudDeck`), the far cloud bank (`CloudBank`) and the haze before it in autumn (`AutumnHaze`), and fog (`FogBands`).
- **Rain, snow and hail.** Rain (`Rain`, `RainVeil`, `RainSheets`, by its `Rainfall`), snow (`Snow`, `SnowDust`,
  `SnowCrystal`), sleet's wet flakes (`WetFlakes`) and hail (`Hail`). Rain, wet flakes and hail lean with the gusts
  (`LeaningFall`, `Gusts`), the snow drifts on a faint breeze. Fine things far off are a `PatchField`, how many fall,
  how fast and how large is a `Swarm`, and what the ice and snow share is in `IceLight`.
- **Wind and lightning.** Wind (`WindRibbons` along a `WindPath`, `Leaves`) and the single leaf of a calm, dry day or
  night (`LoneLeaf`), the wind's leaves and the single one both of a kind the season lets fly (`SeasonLeaf`); lightning
  (`LightningBolt`, `BoltShape`).
- **Traces of the weather.** `WeatherTraces` is what a weather leaves on the glass and on the things in the scene, all
  of them held by `AllTraces`. They lie on the house as it was drawn (`HouseSurface`), on pixel Casita in its
  `HouseCells`, and on the sprites' cells as they were painted (`SpriteSurface`). What comes again and again goes by the
  rounds of `Rounds`, and many small shapes of one color are gathered in a `ShapeBatch`. Water of every kind, dew and
  melted flakes too, is in the colors of `WaterLook`. What falls off the roof, the snow's lumps, hailstones and dew, is
  on its own once `OffTheEave`. `LooseDrops` keeps where drops have let go of a sprite or the rope and where hailstones
  are about to hit a sprite. `SpentRounds` keeps which hailstones and dew drops have found nothing to land on or have
  ended early, which water on a car ended as that flew, which bursts it did not carry yet once it was down, and which
  runs along a car and drops on the rope began before there was water enough for them.
  - Rain, in `RainTraces`: the drops on the glass (`GlassDrops`, each that runs along a `GlassRunner`), the water on the
    house (`RainOnHouse`, `WallRuns`, on pixel Casita `PixelCasitaRain`), with a `ShapeBatch` for each layer of
    `WaterShapes`, and on Pixelguy and what comes with him (`RainOnSprites`).
  - Snow, in `SnowTraces`: the cap on the roof (`SnowOnHouse`), the slab that slides off it (`SnowSlide`), the patches
    on the sprites (`SnowOnSprites`) and the flakes on the glass (`SnowOnGlass`), in the colors of `SnowLook`.
  - Hail, in `HailTraces`: the stones that hop off the roof (`HailOnHouse`), the sprites (`HailOnSprites`) and the glass
    (`HailOnGlass`), in the colors of `HailLook`.
  - Fog, in `FogTraces`: the dew on the house (`DewOnHouse`) and on the sprites (`DewOnSprites`) and the mist on the
    glass (`MistOnGlass`), through which `GlassDrops` wipe their way.
  - Wind, in `WindTraces`: what sticks to the roof and the glass (`StuckLeaf`) and to the sprites (`LeavesOnSprites`).
- **Helpers.** `KeptBlends` keeps the color blends a painter draws with, so a steady frame makes none anew, and
  `Standpoint` moves the canvas from one thing to the next without saving it for each; `FigureFit` fits Casita into a
  frame, `PanelClearance` knows the room beside Kiosk Satellite's result, and `FaceClearance` keeps the near snowflakes
  and the drops, snow and hail on the glass away from the face.
