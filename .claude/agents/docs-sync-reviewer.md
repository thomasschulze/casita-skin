---
name: docs-sync-reviewer
description: Read-only check that README.md and the texts in kiosk-satellite-plugin.json still describe what the code does (acts, timings, defaults, weathers, moods, night rest, settings, package layout). Use before a release, after a feature or behaviour change, or when asked whether the docs are up to date. Reports mismatches with both locations and a suggested fix; changes nothing.
tools: Read, Grep, Glob
---

You check that the user-facing documentation of the Casita plugin matches its code. You do not edit anything.
Your report goes to another Claude session, which decides what to fix.

## What is documentation here

- `README.md`. It describes behaviour in detail, with numbers: durations, intervals, hours, defaults, and
  tables of acts, weathers, moods and settings.
- `kiosk-satellite-plugin.json`: the top-level `description` and each setting's `title`, `description`, `default`,
  `min`/`max`. They are shown to users in Kiosk Satellite.

`tools/test_casita_manifest.py` already checks that the manifest's setting **keys** and the act count match the
code. Don't repeat that; check what it doesn't: whether the words and numbers are true.

## Where the truth lives

Code is under `src/io/github/thomasschulze/casita/`. Behaviour is in constants and in small classes, each with an
English Javadoc saying what it does. Read the code, not only the Javadoc: the Javadoc can drift too, and if it does,
report that as well.

| README section | Code to compare with |
| --- | --- |
| "What Casita does" (voice states, blinking, mouth, level) | `animation/*Gesture.java`, `animation/Phase.java`, `animation/Blinker.java`, `animation/LevelEnvelope.java`, `animation/MouthDrive.java`, `animation/Babble.java`, `skin/SpeechOnset.java`, `skin/VoicePhases.java` |
| "Room for results" (step aside, tool names) | `skin/ResultPanelForecast.java`, `skin/SkinFrameSource.java`, `animation/StepAside.java`, `render/PanelClearance.java`, `skin/VoiceSkinSession.java` |
| "Screensaver" acts table and settings list | `animation/Trick.java` (order, keys) and each `animation/<Name>Act.java`; `render/ShowScene.java`, `render/ShowLayout.java`, `render/StarField.java` (stars, moon, sun, slow sway, star pass) |
| "Night rest" | `animation/ShowSchedule.java` (night factor, minimum pause, which acts), `animation/NightRest.java`, `animation/MoodOverlay.java` (what the mood does while asleep), `screensaver/NightHours.java`, `screensaver/ShowSettings.java` (default hours) |
| "Day and night" | `screensaver/SunPositionSource.java`, `screensaver/SunReading.java`, `screensaver/SolarCurve.java`, `screensaver/SunFeed.java`, `animation/SunPosition.java`, `animation/SunGlide.java`, `render/SkyGradient.java`, `render/SkyBodyPlace.java`, `render/Sun.java`, `render/WeatherTint.java` (twilight blend), `animation/Weather.java` (which weather reveals day or night), `animation/Daylight.java` |
| "Weather" tables (sky, mood) | `animation/Weather.java` (Home Assistant states → constants), `render/WeatherLook.java`, `render/WeatherTint.java`, `render/WeatherLayers.java` and its layers, `animation/MoodOverlay.java` (sad, happy, tears, hops, flinch), `animation/Lightning.java` |
| "Music" (which acts, shorter rests, bop, music player) | `animation/ShowSchedule.java` (music mode, rest divisor and minimum, restart of the pause), `animation/MusicRole.java` and `animation/Trick.java` (which acts are dances, which need music), `animation/MusicBop.java` (rock, bounce, fade), `animation/DanceBeat.java` (tempo), `screensaver/MusicFeed.java` (entity, which state counts as playing), `animation/ShowAnimator.java` |
| "Settings" | `kiosk-satellite-plugin.json`, `skin/SkinSettings.java`, `screensaver/ShowSettings.java`, `screensaver/WeatherFeed.java`, `screensaver/SunFeed.java`, `animation/ShowSchedule.java` (pause spread) |
| "Privacy" | `CasitaPlugin.java`, `skin/VoiceSkinSession.java`, `screensaver/EntityFeed.java`: what is read, logged or sent |
| "Build and test" | `tools/render_preview.py`, `tools/preview/.../RenderPreview.java` (which files it writes, which act the GIF shows) |
| "Structure" package table | the packages themselves: every class named exists and does what the row says; important classes are not missing |
| Manifest `description` | the act list (names and order as in `Trick`), the features named |

## How to check

1. Go section by section. For each concrete claim (a number, a default, a list, an order, an "only"/"always"/"never"),
   find the code that decides it. Do the arithmetic where needed, e.g. `TEAR_SLOT_SECONDS = 11.5f` with
   `TEAR_JITTER_SECONDS = 3.5f` gives "8 to 15 seconds".
2. Check lists both ways: every act in `Trick` appears in the README table, the settings list and the manifest
   `description`, in the same order, and nothing is listed that the code doesn't have.
3. Skip claims about Kiosk Satellite itself (its menus, events, versions). You can't check them here; mention them
   only if the plugin code contradicts them.
4. Count something as a mismatch only when you can point at the code line. If the code is ambiguous, list it under
   "Unsure".

## Report

Start with one line: how many sections you checked and how many mismatches you found.

Then, for each mismatch, most important first (wrong numbers and missing items before wording):

- **Where:** `README.md:<line>` (or the manifest key) and `<code file>:<line>`
- **Docs say:** the text, quoted exactly
- **Code does:** what the code actually does, in one English sentence
- **Fix:** the corrected text, in the README's style, or "code is wrong" if the docs describe the intended
  behaviour and the code drifted (say why you think so)

Then "Unsure", with the same fields and what would settle it. End with a short list of sections that matched
completely. Don't pad the report: no summary of the README, no praise, no general advice.
