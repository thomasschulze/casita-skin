# What is left to do: little, and first of all a measurement on a kiosk

Research notes, 21 December 2026. The question: what is still open in this repository? The last section lists what looks
open but is done or was decided against.

## How this was researched, and how far to trust it

- **The repository was read at `47ec051`**, the tip of `main` and the commit of release 3.10.0. Every `path:line` below
  means that commit. README.md, CLAUDE.md, `docs/animation.md` and the agent docs were being edited in the checkout
  meanwhile, so use `git show 47ec051:<path>` for them. That edit is not covered here.
- **GitHub was read with `gh`**: all 81 pull requests (the texts of older ones partly by keyword), issues, milestones,
  releases, Actions runs and branches. **Kiosk Satellite's (KS) plugin SDK was read** at `main` (`b1d65dd`) and at the
  releases 2026.12.27 to 2026.12.29.
- **Each candidate was checked against the code.** `tools/lint.py` passes, and so does `tools/test.py`: 79 Java classes and
  8 Python scripts, with one test skipped on Windows.
- **Nothing was tried on a device.** "Computed here" marks a sum made for this note.
- Three labels tell how firm an item is. **Explicit**: the repository or a pull request says it is left to do or not
  known yet. **Recommended**: a research note proposes it, and nobody has agreed to it or rejected it. **Inferred**: a
  conclusion of this note.

## The short answer

- **Nothing is waiting on GitHub.** There are no issues, open pull requests, milestones or review threads [1], and no
  branch or stash holds unmerged work.
- **Nothing is unreleased.** Tag `v3.10.0` is the tip of `main`, and its package is attached [2]. The latest `Check` and
  `Release` runs passed [3].
- **The code holds no `TODO`, `FIXME`, `XXX` or `HACK`**, and every test in the tree is in the lists of `tools/test.py`.
- **What is left is small:** one measurement on a kiosk, two choices about Android's clock and animation settings, one
  rename, and some upkeep. None is a known bug.

## Open, in order of importance

| # | What | Label |
| --- | --- | --- |
| 1 | Measure what the dances cost on a kiosk | Explicit |
| 2 | Draw at the frame's time | Recommended |
| 3 | Decide on Android's animation scale and write it down | Recommended |
| 4 | Rename `Trick` to act and "rest" to pause in the code | Explicit |
| 5 | Correct the status of the shading note | Inferred |
| 6 | Run the Pillow tests in CI | Inferred |
| 7 | Refresh the vendored SDK | Inferred |
| 8 | Note the device test in ADRs 0016 to 0021 | Inferred |
| 9 | Group the flags that say when an act may play | Explicit |
| 10 | Three small motion refinements | Recommended |

### 1. Measure what the dances cost on a kiosk

- The outline now changes 62 times a second in the plain dance instead of 45, and only about a third of the shapes come
  back from the cache. "How a kiosk copes has not been measured"
  (`docs/adr/0021-s-curves-on-the-board-and-in-the-dances.md:21-25`). Pull request #79 asks to watch it [4].
- The ADR names the way out if it stutters: fade the calm sway out while an act plays.
- Pull request #81 says that the changes were tested on a device [5]. It gives no frame times, so the measurement is
  still missing, though no stutter is reported.
- Two more device questions are written down as open: how many late frames the opaque voice skin saves, and whether a
  full-screen Casita can set off KS's freeze on an Android 10 device with a weak GPU
  (`docs/research/android-animation-framework.md:273-274`).

### 2. Draw at the frame's time

- Both views read `SystemClock.uptimeMillis()` as they draw (`src/io/github/thomasschulze/casita/android/CasitaSkinView.java:58`,
  `ShowScreensaverView.java:32` beside it). The research proposes the time Android gives the frame, for less jitter
  (`docs/research/android-animation-framework.md:246-258`), and its status says that this is not built (lines 8 to 10).
- How visible the gain is needs a device (line 250), so it fits with item 1.

### 3. Decide on Android's animation scale and write it down

- Casita ignores *Remove animations*. The research asks for an ADR that says so and why
  (`docs/research/android-animation-framework.md:259-260`). No ADR mentions it.
- Whether that setting should calm the house is left to the owner (`docs/research/physics-based-animation.md:269-271`).

### 4. Rename `Trick` to act and "rest" to pause in the code

- `CLAUDE.md:66` says that older code still uses both words, and pull request #67 left the code out on purpose [6].
- `Trick` stands on 297 lines of 26 Java and Python files (counted here). "Rest" for a pause is mostly in `ShowSchedule`,
  `ShowProgram`, `NightRest` and `ActStage`, and in `.claude/skills/new-act/SKILL.md:11`.
- "Night rest" and "at rest" are not part of it. Nothing changes for users.

### 5. Correct the status of the shading note

- `docs/research/shading-and-lighting.md:13` says "Nothing in this note is built in a commit yet". Line 476 of the same note
  and ADR 0008 describe the tint as built, and `LightTint` is in use
  (`src/io/github/thomasschulze/casita/render/CasitaRenderer.java:32`). The other notes had their status brought up to date [7].

### 6. Run the Pillow tests in CI

- `tools/test_preview_webp.py:10` and `tools/test_preview_compare.py:18` skip their tests without Pillow, and the `Check`
  action installs only Ruff (`.github/workflows/check.yml:25`, `requirements-lint.txt`). Pull requests #58 and #61 mention
  the skip [8]. Nobody has asked for a change.

### 7. Refresh the vendored SDK

- `tools/check-sdk.py` fails against KS `main`. The copy equals 2026.12.27. Since then `PluginHost.java` and `KsTheme.java`
  have changed, and `MicrophoneFrame`, `KsViewContext`, `KsViewHeader` and `PluginViewFactory` are new [9].
- **Casita needs none of it now.** The changes serve the `microphone` and `view` capabilities [10], which its manifest does
  not ask for. A refresh would only make the check pass again.

### 8. Note the device test in ADRs 0016 to 0021

- ADRs 0012 to 0015 each record a test on a device, and #74 and #76 were made only to add that line. ADRs 0016 to
  0021 do not say it, though #81 reports the test [5].

### 9. Group the flags that say when an act may play

- Pull request #33 put off three refactors [11]. Two are done: `Surroundings` took over the entity feeds and shortened the
  constructor of `ShowFrameSource` (#62).
- The third is not: `Act` still has four separate methods, `mood`, `needsNightSky`, `playsDuringNightRest` and `musicRole`
  (`src/io/github/thomasschulze/casita/animation/Act.java:31-40`). It matters less now, as `ShowSchedule` alone applies them
  (`ShowSchedule.java:273` beside it). It could just as well be dropped.

### 10. Three small motion refinements

- **The glide aside keeps its speed when it turns back halfway** (`docs/research/physics-based-animation.md:205-224`). The
  note says it is "worth little in daily use". `StepAside.java:21` still turns at once.
- **A corrected sun gathers speed** (lines 241 to 248 there, "low value"). `SunGlide.java:21` still eases as before.
- **A stretch as the board tricks take off.** `docs/research/animation-principles.md:287` records that only the somersault got
  one. No ADR rejects it for the board.

## Looks open, but is not

| What | Why it is closed |
| --- | --- |
| The Community Plugins listing, "awaits review" in #30 | Approved on 18 December 2026 and in the directory's list [12]; `README.md:392` says so |
| "Not tested on a device yet" in #77 to #79 | #81 reports the test [5] |
| The "Not done yet" list in `docs/animation.md` | Closed by #80 [7]; the page now has only "Left out on purpose" (line 86) |
| Smears on fast motion | Dropped by the owner (`docs/adr/0020-the-body-trails-its-motion.md:30-31`) |
| S curves for the dances and the board, "Later" in `docs/research/bending-body.md:474` | Built (ADR 0021) |
| Uneven curvature, "Left for later" in `docs/adr/0006-body-bends-along-its-spine.md:44` | Built as `Pose.counterBend` (ADR 0020) |
| The 3D look, #42, closed without a merge | No reason is given on GitHub; 3.5.0 shipped the lit look instead (#45). Nothing asks for it back |
| A back light, "Rejected for now" | The sky has no light behind the house (`docs/adr/0009-no-rim-light.md:25-26`) |
| A cap on how far light turns a hue; linear light | Not taken; the cap only if a device shows a color that reads wrong (`docs/adr/0008-soft-light-tints-the-body.md:61-68`) |
| Overshoot in the listening lean | Overshoot belongs to acts and cues (ADR 0004) |
| No hold when the board tricks land | The squash stays within 10 % of its deepest for about 63 ms (computed here), more than the 33 ms the research asks (`docs/research/animation-principles.md:360`) |
| Clouds' edges move in whole pixels on some renderers | Known and accepted (`docs/adr/0014-no-rim-on-the-clouds.md:25-26`) |
| Wow, the dance party and a loud wake-up hop leave the figure's room, noted in #57 | Still so, by up to 0.054 house widths (computed here). That is less than the padding around the figure, at least 0.11 full screen and 0.15 docked, so nothing is cut off |
| Reading the moon from Home Assistant | Rejected for the device's clock (ADR 0013) |

## Not verified

- **Frame times, or anything else on a device.**
- **Early pull requests that say "not tested on a device"** (such as #2, #22, #33 and #68). No later note names those changes
  one by one. Later versions were tested on a device as a whole.
- **Whether README and manifest match the code in every number.** The `docs-sync-reviewer` was not run.
- **The plugin page on kiosksatellite.com.** Its HTML does not name Casita when fetched without a browser. The listing
  rests on the directory's own list [12].

## Sources

All **primary**, read on 21 December 2026.

1. [Issues](https://github.com/thomasschulze/casita-skin/issues?q=is%3Aissue),
   [pull requests](https://github.com/thomasschulze/casita-skin/pulls?q=is%3Apr) and
   [milestones](https://github.com/thomasschulze/casita-skin/milestones) of this repository. #42 is the only one of 81 not
   merged.
2. [Release 3.10.0](https://github.com/thomasschulze/casita-skin/releases/tag/v3.10.0), tag on `47ec051`.
3. Actions runs [50824842519](https://github.com/thomasschulze/casita-skin/actions/runs/50824842519) (`Check`) and
   [50825242565](https://github.com/thomasschulze/casita-skin/actions/runs/50825242565) (`Release`).
4. [#79](https://github.com/thomasschulze/casita-skin/pull/79), "Please watch on the kiosk".
5. [#81](https://github.com/thomasschulze/casita-skin/pull/81): "The changes were tested on a device."
6. [#67](https://github.com/thomasschulze/casita-skin/pull/67), "Not in this PR".
7. [#80](https://github.com/thomasschulze/casita-skin/pull/80), "The list is closed".
8. [#58](https://github.com/thomasschulze/casita-skin/pull/58) and
   [#61](https://github.com/thomasschulze/casita-skin/pull/61), under "Evidence".
9. KS, the SDK's folder at
   [2026.12.27](https://github.com/jxlarrea/kiosk-satellite/tree/2026.12.27/app/android/app/src/main/java/me/jxl/kiosk/plugins) and
   [2026.12.29](https://github.com/jxlarrea/kiosk-satellite/tree/2026.12.29/app/android/app/src/main/java/me/jxl/kiosk/plugins),
   compared by Git's file hashes.
10. KS plugins, [`CHANGELOG.md`](https://github.com/jxlarrea/kiosk-satellite-plugins/blob/main/CHANGELOG.md), "Added".
11. [#33](https://github.com/thomasschulze/casita-skin/pull/33), "Deferred"; done in part by
    [#62](https://github.com/thomasschulze/casita-skin/pull/62).
12. KS plugins, [submission #104](https://github.com/jxlarrea/kiosk-satellite-plugins/issues/104) and
    [`community/plugins.json`](https://github.com/jxlarrea/kiosk-satellite-plugins/blob/main/community/plugins.json).
