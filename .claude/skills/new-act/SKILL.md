---
name: new-act
description: Add a new act to the Casita screensaver, wired through Trick, the manifest switch, README and manifest text, tests, the preview and a minor version bump. Use when asked for a new act, trick or performance of the house in the screensaver.
argument-hint: "<Name> – <what the house does>"
---

# Add a screensaver act

Request: $ARGUMENTS

An act is a short performance the screensaver plays between rests. It is stateless: every frame follows from how many
milliseconds into the act it is. Work through the steps in order; each names the file and the existing example to copy.
Read `CLAUDE.md` first if it is not already in context.

## 0. Settle the design

Before writing code, pin down with the user (or from the request) and state in one short list:

- **Names.** English enum constant and class (`OLLIE`, `OllieAct`), settings key `act<Name>` (`actOllie`), English
  title for the manifest and README (`Ollie`, `Ponder`, `Wow`).
- **Beats.** What happens when, in milliseconds, and the total duration. Existing acts run about 3 to 11 seconds.
- **What it needs from the pose.** Usually existing levers suffice (see step 1). A new visual element (a new floating
  accent or prop) is a bigger change: see "If the act needs something new to draw".
- **Night.** Does it play during the night rest (only quiet acts: `YAWN`, `SHOOTING_STAR`)? Does it need the night
  sky (`SHOOTING_STAR`)? Most acts: neither.

## 1. The act class – `src/io/github/thomasschulze/casita/animation/<Name>Act.java`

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
  `"key": "act<Name>"`, `"type": "boolean"`, `"title": "<Title>"`, `"group": "Screensaver"`,
  `"default": true`, `"description"`: one or two sentences in the style of the others.
- Add the act to the list in the top-level `"description"` ("…, ponder, kickflip and ollie."): move the "and".
- Bump `"version"` by a minor step (`2.4.0` → `2.5.0`), unless the user says otherwise.

## 4. Manifest test – `tools/test_casita_manifest.py`

Raise the count in `self.assertEqual(len(keys), N)` by one.

## 5. Tests – `tests/io/github/thomasschulze/casita/animation/ShowAnimatorTest.java`

- Add a method named for the behaviour in plain English (`ollieLeapsWithTheBoardUnderItsFeet`) and call it from `main`
  next to the other act tests.
- Two patterns exist: drive `Trick.<NAME>.act().shape(ms, builder)` over the whole duration (see `ollieLeaps…`), or
  play it through the animator with `play(Trick.<NAME>)` and inspect the `ShowFrame`s (see `ponderStrains…`).
  `play` puts the act on an `ActStage` (`animation/ActStage.java`), the one way the tests and the preview play a
  single act: it switches the music on for an act that needs it and fails rather than hangs if the act cannot start.
  To play an act from the start, use a stage rather than stepping a one-act `ShowProgram` by hand; only a test that
  changes the night rest or the music while the act plays drives the animator itself.
- Assert each beat the design promises (with messages that say what should happen), and finish with
  `Trick.<NAME>.settingsKey().equals("act<Name>")` and the night flags.
- If the act draws something new, add a test in `tests/.../render/CasitaRendererTest.java` that the drawing stays
  inside the figure's frame (see the loop over `Trick.KICKFLIP, Trick.OLLIE, Trick.MOONWALK`, which plays each on an `ActStage`).
- `tests/.../screensaver/ShowFrameSourceTest.java` plays the whole default program through the screensaver's frame
  source, by day, at night and to music. It derives the dances from `MusicRole.dances()`, so a new dance needs no
  edit there, but a new act can shift what its long runs see (how much the house sleeps at night, which acts played):
  if it fails, check the act's night and music flags before you touch its numbers.
- No new test class is needed. If you do add one, register it in the `tests` list in `tools/test.py`.

## 6. Preview – `tools/preview/io/github/thomasschulze/casita/preview/RenderPreview.java`

Point `writeNewActsFrames(new File(previews, "new-acts-frames"), Trick.<NAME>)` at the new act. The acts sheet picks it
up from `Trick.values()` by itself.

## 7. README – `README.md`

- Acts table under "## Screensaver": a new last row `| <Title> | <what happens> |`, as vivid as its neighbours.
- Settings table: add the title to the "Chat, Nap, …" list (move the last comma).
- "## Build and test": the sentence "a GIF of the <act> alone (`dist/preview/new-acts.gif`)" names the new act.
- "### Night rest": only if the act plays during the night rest, add it to the quiet acts named there.
- "## Structure": only if new classes or drawing were added, mention them in the package rows.

## 8. Check

1. Tests: `python3 tools/test.py` must pass. If it cannot find an Android platform, fetch one as `CLAUDE.md`
   describes under "Build and test" (takes seconds), then run it.
2. Look at it with the `preview` skill: render, read the new act's row of `dist/preview/screensaver-acts.png` (the
   second-to-last row; the last is the night rest) and a few frames of `dist/preview/new-acts-frames/`. Check that
   nothing is clipped, the house never sinks into a prop, and the act starts and ends at rest. Fix and repeat. Run
   `/preview compare` too. Expected: the acts sheet is one row taller (reported as "size changed"), the new-acts
   frames show the new act, and the screensaver frames may change because the random choice of acts now includes it.
   The skin sheet (`casita-sheet.png`), the weather sheet and the two stills must not differ.
3. Rendering rewrites `assets/skin.webp`, `assets/icon.png`, `docs/casita.gif` and `docs/screensaver.gif`; for a new act they
   should come out unchanged. If one changed, find out why before committing it.
4. Search for the previous last act's title in `README.md` and the manifest to catch any list you missed.

## 9. Commit

Title with the new version: `Screensaver: <Title> (<version>)`. Body: a short paragraph describing
what the house does, the new switch `act<Name>` (on by default) and what the tests measure. Follow the session's
attribution rules for trailers.

## If the act needs something new to draw

A new accent or prop touches more than the steps above. Follow the Kickflip commit (`git show 98fc432 --stat`) as the
model: a field and builder method in `animation/Pose.java` (an `Accent` for floating things, an own value class like
`Skateboard` for props), drawing in `render/AccentRenderer.java` or an own renderer called from
`render/CasitaRenderer.java`, colours in `render/CasitaStyle.java`, and a renderer test. The tests find a new accent by
themselves through `PoseTest.accentsOf`: it must have a public getter and a builder setter taking an `Accent`, it is
checked to draw something and stay inside the figure's room, and as an act's accent to be hidden as the act starts and
ends. Only an accent the house's own phases show (as `ListeningGesture` shows the sound waves) belongs in
`ShowAnimatorTest.PHASE_ACCENTS`, and a test fails until it is there.
Propose this to the user before building it, and build it the `mattpocock-skills:implement` way (`:tdd`, commit, then `:code-review`), with
`mattpocock-skills:codebase-design` for its interface.
