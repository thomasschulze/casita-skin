# What is left to do: little, and first of all a look at the newer acts on a kiosk

Research notes, 23 December 2026. The question: what is still open in this repository? The last sections list what was
closed since the first version of this note, of 21 December 2026 at release 3.10.0, and what looks open but is not.

**Decided on 23 December 2026.** Items 4 and 6 and the stretch on the skateboard of item 10 will be done. Items 1, 3, 5 and 8
are done: the owner tested 3.17.0 on the kiosk, and all of it ran well. Item 7 waits until Casita needs something new
from the SDK. Items 2 and 9 and the rest of item 10 are dropped. This note goes once the work left has its GitHub issues.

## How this was researched, and how far to trust it

- **The repository was read at `6f07210`**, the tip of `main` and the commit of release 3.17.0. Every `path:line` below
  means that commit.
- **GitHub was read with `gh`**: the texts of pull requests #82 to #113, and the state of all pull requests, issues,
  milestones, releases and Actions runs. **Kiosk Satellite's (KS) plugin SDK was compared** at `main` (`f7540b3`) and at
  the releases 2026.12.27, 2026.12.29 and 2026.12.32.
- **Each item of the first version was checked against the code again.** The tests and the lint were not run in full for
  this version, as the computer had no Android platform and no Ruff. The `Check` run on `6f07210` passed both [3].
- **Nothing was tried on a device.**
- Three labels tell how firm an item is. **Explicit**: the repository or a pull request says it is left to do or not
  known yet. **Recommended**: a research note proposes it, and nobody has agreed to it or rejected it. **Inferred**: a
  conclusion of this note.

## The short answer

- **Nothing is waiting on GitHub.** There are no issues, open pull requests or milestones [1], and `main` is the only
  branch.
- **Nothing is unreleased.** Tag `v3.17.0` is the tip of `main`, and its package is attached [2]. The latest `Check` and
  `Release` runs passed [3].
- **Of the ten items of the first version, one is half done**, the rename (item 4). The other nine are still open, and
  the look at a kiosk (item 1) has grown, as nine releases came after the last reported device test.
- **What is left is small.** None of it is a known bug.

## Open, in order of importance

| # | What | Label | Since 3.10.0 |
| --- | --- | --- | --- |
| 1 | Look at the dances, the props and the newer acts on a kiosk | Explicit | Grown |
| 2 | Draw at the frame's time | Recommended | Unchanged |
| 3 | Decide on Android's animation scale and write it down | Recommended | Unchanged |
| 4 | Rename "rest" to pause in the code | Explicit | Half done: `Trick` is gone |
| 5 | Correct the status of the shading note and the props note | Inferred | Grown |
| 6 | Run the Pillow tests in CI | Inferred | Unchanged |
| 7 | Refresh the vendored SDK | Inferred | Unchanged |
| 8 | Note the device test in ADRs 0016 to 0021 | Inferred | Unchanged |
| 9 | Group the flags that say when an act may play | Explicit | Unchanged |
| 10 | Three small motion refinements | Recommended | Unchanged |

### 1. Look at the dances, the props and the newer acts on a kiosk

- **The dances' cost.** The outline changes 62 times a second in the plain dance, and only about a third of the shapes
  come back from the cache. "How a kiosk copes has not been measured"
  (`docs/adr/0021-s-curves-on-the-board-and-in-the-dances.md:21-25`). The ADR names the way out if it stutters: fade the
  calm sway out while an act plays.
- **The props' cost.** A frame with a prop draws several fills. How smooth that runs "can only be judged on the device"
  (`docs/adr/0024-props-stand-in-the-scenes-light.md:35`). A frame with the board draws 25 shaded parts (ADR 0026).
- **Asked for by pull requests:** the shoes and the light bulb, as Android 7 smears scaled paths (#93), and the moonwalk's
  socks, whose Android drawing path the preview does not cover (#102) [4].
- **Not reported as seen on a device:** Mini Casita (#84 says so), Pixel, Zak Casita and Pixelguy [4]. The last pull
  request that reports a device test is #81, for 3.10.0 [5].
- Two older device questions are open as well: how many late frames the opaque voice skin saves, and whether a full-screen
  Casita can set off KS's freeze on an Android 10 device with a weak GPU
  (`docs/research/android-animation-framework.md:273-274`).

### 2. Draw at the frame's time

- Both views read `SystemClock.uptimeMillis()` as they draw (`CasitaSkinView.java:58` and `ShowScreensaverView.java:32` in
  `src/io/github/thomasschulze/casita/android/`). The research proposes the time Android gives the frame, for less jitter
  (`docs/research/android-animation-framework.md:246-257`), and its status says that this is not built.
- How visible the gain is needs a device, so it fits with item 1.

### 3. Decide on Android's animation scale and write it down

- Casita ignores *Remove animations*. The research asks for an ADR that says so and why
  (`docs/research/android-animation-framework.md:259-260`). No ADR mentions it.
- Whether that setting should calm the house is left to the owner (`docs/research/physics-based-animation.md:269-271`).

### 4. Rename "rest" to pause in the code

- **`Trick` is done**: pull request #87 renamed it to `Act` [6]. What is left of the word means a skateboard trick, which is
  right.
- "Rest" for a pause is still in `ShowSchedule`, `ShowProgram`, `NightRest`, `ActStage` and `ShowAnimator` with their tests,
  in `RenderPreview.java` and in `.claude/skills/new-act/SKILL.md:11`. `CLAUDE.md:70` says so too, and that sentence goes
  with the rename.
- "Night rest" and "at rest" are not part of it. Nothing changes for users.

### 5. Correct the status of the shading note and the props note

- `docs/research/shading-and-lighting.md:13` says "Nothing in this note is built in a commit yet". Line 476 of the same note
  and ADR 0008 describe the tint as built, and `LightTint` is in use.
- `docs/research/comic-props.md:14` says "Nothing in this note is built", and its nine open questions read as if they waited
  for an answer. The owner has decided against its look; only the proportions of its mild version were kept
  (`docs/adr/0025-props-are-painted-as-the-clouds-are.md`, Considered options).

### 6. Run the Pillow tests in CI

- `tools/test_preview_webp.py:22` and `tools/test_preview_compare.py:18` skip their tests without Pillow, and the `Check`
  action installs only Ruff (`.github/workflows/check.yml:25`, `requirements-lint.txt`). Nobody has asked for a change.

### 7. Refresh the vendored SDK

- The copy equals KS 2026.12.27. Since then `PluginHost.java` and `KsTheme.java` have changed, and `MicrophoneFrame`,
  `KsViewContext`, `KsViewHeader` and `PluginViewFactory` are new, so `tools/check-sdk.py` would fail against a newer KS.
  The SDK's files are the same in 2026.12.29, 2026.12.32 and `main` [7].
- **Casita needs none of it now.** The changes serve the `microphone` and `view` capabilities [8], which its manifest does
  not ask for. A refresh would only make the check pass again.

### 8. Note the device test in ADRs 0016 to 0021

- ADRs 0012 to 0015 each record a test on a device. ADRs 0016 to 0021 do not, though #81 reports the test [5].

### 9. Group the flags that say when an act may play

- `Act` still has four separate methods, `needsNightSky`, `playsDuringNightRest`, `musicRole` and `suits`
  (`src/io/github/thomasschulze/casita/animation/Act.java:64-79`), a refactor that pull request #33 put off [9]. They now
  only pass on what each act's `Choreography` says, and `ShowSchedule` alone picks by them, so it could just as well be
  dropped.

### 10. Three small motion refinements

- **The glide aside keeps its speed when it turns back halfway** (`docs/research/physics-based-animation.md:205-224`). The
  note says it is "worth little in daily use". `StepAside` still turns at once.
- **A corrected sun gathers speed** (lines 241 to 248 there, "low value"). `SunGlide` still eases as before.
- **A stretch as the board tricks take off.** `docs/research/animation-principles.md:287` records that only the somersault got
  one, and `SkateRide` still only squashes. No ADR rejects it for the board.

## Closed since 3.10.0

| What | How |
| --- | --- |
| Rename `Trick` to act | #87 [6] |
| Pixel's tones flip as the house tilts, "Left for later" in #99 | #102: the lean turns the light only in 15° steps [4] |
| `PixelGrid` traces every outline anew each frame, there too | #102: fixed outlines are flattened once, and the house's shapes are kept [4] |
| Each pixel sprite fills its runs with its own code, there too | The disguise and Pixelguy share `PixelRuns`; Pixel Casita keeps its own |

## Looks open, but is not

| What | Why it is closed |
| --- | --- |
| The Community Plugins listing | Approved on 18 December 2026; `README.md:37` says so |
| "Not tested on a device yet" in #77 to #79 | #81 reports the test [5] |
| The open questions in `docs/research/character-design.md` | They describe the walking figure that Pixelguy replaced (ADR 0030); the note's status says so |
| The open questions in `docs/research/comic-props.md` | Decided by ADRs 0024 to 0026; only the note's status is behind (item 5) |
| Smears on fast motion | Dropped by the owner (`docs/adr/0020-the-body-trails-its-motion.md:29`) |
| S curves for the dances and the board, "Later" in `docs/research/bending-body.md:474` | Built (ADR 0021) |
| The 3D look, #42, closed without a merge | No reason is given on GitHub; 3.5.0 shipped the lit look instead (#45). Nothing asks for it back |
| A back light, "Rejected for now" | The sky has no light behind the house (`docs/adr/0009-no-rim-light.md:27`) |
| A cap on how far light turns a hue; linear light | Not taken (`docs/adr/0008-soft-light-tints-the-body.md`, Considered options) |
| Overshoot in the listening lean | Overshoot belongs to acts and cues (ADR 0004) |
| Clouds' edges move in whole pixels on some renderers | Known and accepted (`docs/adr/0014-no-rim-on-the-clouds.md:25`) |
| Reading the moon from Home Assistant | Rejected for the device's clock (ADR 0013) |

## Not verified

- **Frame times, or anything else on a device.** A device test that nobody wrote down on GitHub or in an ADR would not show
  up here.
- **Whether README and manifest match the code in every number.** The `docs-sync-reviewer` was not run.

## Sources

All **primary**, read on 23 December 2026, but for 8 and 9, read on 21 December 2026.

1. [Issues](https://github.com/thomasschulze/casita-skin/issues?q=is%3Aissue),
   [pull requests](https://github.com/thomasschulze/casita-skin/pulls?q=is%3Apr) and
   [milestones](https://github.com/thomasschulze/casita-skin/milestones) of this repository. #42 is the only one of 113 not
   merged.
2. [Release 3.17.0](https://github.com/thomasschulze/casita-skin/releases/tag/v3.17.0), tag on `6f07210`.
3. Actions runs [51169955955](https://github.com/thomasschulze/casita-skin/actions/runs/51169955955) (`Check`) and
   [51170001213](https://github.com/thomasschulze/casita-skin/actions/runs/51170001213) (`Release`).
4. Pull requests [#84](https://github.com/thomasschulze/casita-skin/pull/84),
   [#93](https://github.com/thomasschulze/casita-skin/pull/93),
   [#97](https://github.com/thomasschulze/casita-skin/pull/97),
   [#99](https://github.com/thomasschulze/casita-skin/pull/99),
   [#102](https://github.com/thomasschulze/casita-skin/pull/102) and
   [#109](https://github.com/thomasschulze/casita-skin/pull/109).
5. [#81](https://github.com/thomasschulze/casita-skin/pull/81): "The changes were tested on a device."
6. [#87](https://github.com/thomasschulze/casita-skin/pull/87), "Rename".
7. KS, the SDK's folder at
   [2026.12.27](https://github.com/jxlarrea/kiosk-satellite/tree/2026.12.27/app/android/app/src/main/java/me/jxl/kiosk/plugins) and
   [2026.12.32](https://github.com/jxlarrea/kiosk-satellite/tree/2026.12.32/app/android/app/src/main/java/me/jxl/kiosk/plugins),
   compared by Git's file hashes.
8. KS plugins, [`CHANGELOG.md`](https://github.com/jxlarrea/kiosk-satellite-plugins/blob/main/CHANGELOG.md), "Added".
9. [#33](https://github.com/thomasschulze/casita-skin/pull/33), "Deferred".
