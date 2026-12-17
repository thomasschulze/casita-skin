---
name: new-act
description: Add a new act to the Nabu Casa screensaver show (Nabu-Casa-Show), wired through Trick, the manifest switch, German README and manifest text, tests, the preview and a minor version bump. Use when asked for a new Auftritt, trick or performance of the house in the screensaver.
argument-hint: "<Name> – <what the house does>"
---

# Add a screensaver act

Request: $ARGUMENTS

An act is a short performance the screensaver plays between rests. It is stateless: every frame follows from how many
milliseconds into the act it is. Work through the steps in order; each names the file and the existing example to copy.
Read `CLAUDE.md` first if it is not already in context.

## 0. Settle the design

Before writing code, pin down with the user (or from the request) and state in one short list:

- **Names.** English enum constant and class (`OLLIE`, `OllieAct`), settings key `act<Name>` (`actOllie`), German
  title for the manifest and README (`Ollie`, `Grübeln`, `Staunen`).
- **Beats.** What happens when, in milliseconds, and the total duration. Existing acts run about 3 to 11 seconds.
- **What it needs from the pose.** Usually existing levers suffice (see step 1). A new visual element (a new floating
  accent or prop) is a bigger change: see "If the act needs something new to draw".
- **Night.** Does it play during the night rest (only quiet acts: `YAWN`, `SHOOTING_STAR`)? Does it need the night
  sky (`SHOOTING_STAR`)? Most acts: neither.

## 1. The act class – `src/io/github/thomasschulze/nabucasa/animation/<Name>Act.java`

- Package-private `final class <Name>Act implements Act`, starting with `// SPDX-License-Identifier: Apache-2.0` and an
  English Javadoc sentence saying what the house does.
- Timing as `static final long` constants (`DURATION_MS`, `<BEAT>_AT_MS`) so tests can refer to them.
- Implement `durationMillis()` and `shape(long ms, Pose.Builder pose)`; override `phaseAt`, `levelAt`,
  `needsNightSky`, `playsDuringNightRest` only when needed (see `Act.java`).
- Fade the act in and out so it starts and ends at rest: `Easing.window(ms, DURATION_MS, inMs, outMs)`.
  Other helpers in `Easing`: `smooth`, `bump`, `settle`, `mix`, `wave`, `clamp01`, `fraction`, `noise`.
- Shape on top of the incoming pose, don't overwrite it blindly: `pose.tilt(pose.tilt() + 5 * on)`,
  `pose.look(Easing.mix(pose.lookX(), 0, on), …)`.
- To squash or stretch the house, use `pose.stretch(fx, fy)`: it multiplies the scale so far, so it composes with
  what the phase gesture already did (breathing, for instance). `PonderAct` presses itself flat with
  `pose.stretch(1 + 0.045f * press, 1 - 0.07f * press)`. `scale(x, y)` sets the size outright and wipes that out.
- Pose levers (`Pose.Builder`): `tilt`, `offset`, `scale`, `stretch`, `eyeSize`, `eyeOpenness`, `eyeSmile`, `wink`,
  `look`, `mouth(MouthShape…)`, `mouthOpenness`, `mouthWidth`, `sleepiness`, and accents `thoughts`, `snore`, `notes`,
  `hearts`, `tear`, `sparkles`, `steam`, `sweat`, `bulb` (visibility, cycle), plus `skateboard(Skateboard)`.
- Reuse building blocks: `Hop` for hops, `SkateRide` for skateboard acts, `WinkAct` as the smallest complete example,
  `PonderAct` and `WowAct` for accent-heavy acts, `OllieAct` for a multi-beat act with a prop.
- Java 8 only. The PostToolUse hook compiles `animation/` and `render/` after every edit; fix what it reports.

## 2. Register it – `animation/Trick.java`

Append `NAME("act<Name>", new <Name>Act())` as the last constant, with a one-line English Javadoc like its neighbours.
The order is the order in settings and in the acts sheet.

## 3. Manifest – `kiosk-satellite-plugin.json`

- Add a setting after the last `act…` entry, copying its shape exactly:
  `"key": "act<Name>"`, `"type": "boolean"`, `"title": "<German title>"`, `"group": "Bildschirmschoner"`,
  `"default": true`, `"description"`: one or two German sentences in the style of the others.
- Add the act to the list in the top-level `"description"` ("…, grübeln, Kickflip und Ollie."): move the "und".
- Bump `"version"` by a minor step (`2.4.0` → `2.5.0`), unless the user says otherwise.

## 4. Manifest test – `tools/test_nabu_casa_manifest.py`

Raise the count in `self.assertEqual(len(keys), N)` by one.

## 5. Tests – `tests/io/github/thomasschulze/nabucasa/animation/ShowAnimatorTest.java`

- Add a method named for the behaviour in plain English (`ollieLeapsWithTheBoardUnderItsFeet`) and call it from `main`
  next to the other act tests.
- Two patterns exist: drive `Trick.<NAME>.act().shape(ms, builder)` over the whole duration (see `ollieLeaps…`), or
  play it through the animator with `play(Trick.<NAME>)` and inspect the `ShowFrame`s (see `ponderStrains…`).
- Assert each beat the design promises (with messages that say what should happen), and finish with
  `Trick.<NAME>.settingsKey().equals("act<Name>")` and the night flags.
- If the act draws something new, add a test in `tests/.../render/NabuCasaRendererTest.java` that the drawing stays
  inside the figure's frame (see the loop over `Trick.KICKFLIP, Trick.OLLIE`).
- No new test class is needed. If you do add one, register it in the `tests` list in `tools/test.py`.

## 6. Preview – `tools/preview/io/github/thomasschulze/nabucasa/preview/RenderPreview.java`

Point `writeNewActsFrames(new File(previews, "new-acts-frames"), Trick.<NAME>)` at the new act. The acts sheet picks it
up from `Trick.values()` by itself.

## 7. README (German) – `README.md`

- Acts table under "## Bildschirmschoner": a new last row `| <Titel> | <was passiert> |`, as vivid as its neighbours.
- Settings table: add the title to the "Plaudern, Nickerchen, …" list (move the last comma).
- "## Bauen und testen": the sentence "ein GIF nur vom <Akt> (`dist/preview/new-acts.gif`)" names the new act.
- "### Nachtruhe": only if the act plays during the night rest, add it to the quiet acts named there.
- "## Aufbau": only if new classes or drawing were added, mention them in the package rows.

## 8. Check

1. Tests: `python3 tools/test.py` must pass. If it cannot find an Android platform, fetch one as `CLAUDE.md`
   describes under "Build and test" (takes seconds), then run it.
2. Look at it with the `preview` skill: render, read the new act's row of `dist/preview/screensaver-acts.png` (the
   second-to-last row; the last is the night rest) and a few frames of `dist/preview/new-acts-frames/`. Check that
   nothing is clipped, the house never sinks into a prop, and the act starts and ends at rest. Fix and repeat. Run
   `/preview compare` too. Expected: the acts sheet is one row taller (reported as "size changed"), the new-acts
   frames show the new act, and the screensaver frames may change because the random choice of acts now includes it.
   The voice-skin sheet, the weather sheet and the two stills must not differ.
3. Rendering rewrites `assets/voice-skin.webp`, `assets/icon.png` and `docs/screensaver.webp`; for a new act they
   should come out unchanged. If one changed, find out why before committing it.
4. Search for the previous last act's title in `README.md` and the manifest to catch any list you missed.

## 9. Commit

German title with the new version: `Nabu-Casa-Show: <Titel> (<version>)`. Body: a short German paragraph describing
what the house does, the new switch `act<Name>` (Standard an) and what the tests measure. Follow the session's
attribution rules for trailers.

## If the act needs something new to draw

A new accent or prop touches more than the steps above. Follow the Kickflip commit (`git show 98fc432 --stat`) as the
model: a field and builder method in `animation/Pose.java` (an `Accent` for floating things, an own value class like
`Skateboard` for props), drawing in `render/AccentRenderer.java` or an own renderer called from
`render/NabuCasaRenderer.java`, colours in `render/NabuCasaStyle.java`, and a renderer test. Propose this to the user
before building it, and consider running the `arxitect:architect` review loop for it.
