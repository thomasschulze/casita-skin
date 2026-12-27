# Casita – Kiosk Satellite plugin

A voice skin and screensaver for [Kiosk Satellite](https://github.com/jxlarrea/kiosk-satellite) (KS): an animated house
drawn entirely in code. The user-facing spec is `docs/voice-skin.md`, `docs/screensaver.md`, `docs/sky.md`,
`docs/settings.md` and `docs/privacy.md`; read the relevant section before changing behaviour.

Before changing how Casita moves, bends, squashes or is lit, or how the sky is painted, and before designing an act,
read `docs/animation.md`, which maps each animation principle to its code and the test that holds it, and every ADR in
`docs/adr/` whose title touches the change. The ADRs record what was already tried and rejected. Say so when a change
contradicts one.

## Build and test

- `python3 tools/test.py` – the full suite: every Java test, then the Python tests of the tools. Needs a JDK and an
  Android platform. Without Pillow (`pip install -r requirements-test.txt`) it skips the tests of the preview tools.
- `python3 tools/lint.py` – Checkstyle over our Java, Ruff over our Python. Needs Java 21 and
  `pip install -r requirements-lint.txt`; the first run downloads Checkstyle.
- `python3 tools/build.py --version <version>-dev` – packages `dist/casita-skin-<version>-dev.zip` for a local
  check. Without `-dev` the ZIP would have a release's name. Also needs build-tools.
- `python3 tools/render_preview.py` – draws the figure with a JDK and Pillow alone. Run it through the `preview`
  skill.

The scripts find the Android SDK under `ANDROID_HOME`, else `~/android-sdk`.

To iterate on one test class, name it, as in `python3 tools/test.py render.RainTest`; finish with the full suite.

To see whether the tests notice an error, do not break the code by hand: `python3 tools/mutate.py <list>` puts each error of a
list into a copy of the repo, runs the test named for it and says which were missed. `--help` shows the list's format.

To measure something in the code, put a `ProbeTest` that prints it to `System.out` into `tests/` of a copy of the repo
and run it by name, which also shows that output. In the project itself it would join the full suite.

**In a cloud session** there is no SDK yet: before the first `test.py` or `build.py`, install it with the commands in
`docs/cloud-setup.md`.

**On Windows**, read `docs/windows.md` before you run the first script.

## Code

- **Java 8 on Android 7.** Write the Java 8 language and only library classes that API 24 (`minAndroidSdk`) has.
  `--release 8` rejects newer Java, but nothing rejects a class Android added later, such as `java.util.Base64`
  (API 26).
- **Layers.** `animation/` and `render/` are plain Java, so the preview can compile them alone; they draw through the
  `Painter` interface. `android/` is the only package that imports `android.*`. `skin/` and `screensaver/` reach the app
  through the SDK interfaces in `me.jxl.kiosk.plugins`. `CasitaPlugin` only wires parts together.
  `animation/` imports none of the others; `render/`, `skin/` and `screensaver/` import only `animation/`. From the JDK,
  `src/` uses `java.util` alone. The lint enforces all this, for imports only.
- **`sdk/` is vendored**, byte for byte from KS (`tools/check-sdk.py`); a hook blocks edits to it. SDK changes go
  upstream, and a newer SDK is taken over only once Casita needs something from it. Another hook compiles
  `animation/` and `render/` for Java 8 after each edit and reports errors at once.
- **Tests are plain `main` methods with `assert`**, no JUnit. `tools/test.py` finds them by name: a Java class under
  `tests/` whose name ends in `Test`, or a `tools/test_*.py` script. Under any other name a test silently never runs.
- **Generated images** (`assets/*.webp`, `assets/icon.png`, `docs/*.webp`) come from `render_preview.py`; regenerate them
  there. `assets/` ships in the package, `docs/` stays out.
- **Generated frames** (`render/*Frames.java`, `render/PixelguyHeads.java` and their check sums in the tests,
  `render/PixelguyLooks.java`): the header of each names its tool in `tools/pixelguy/`; change that and run it again,
  never the Java source. `PixelFrames.java` is the exception: it is written by hand and reads some of them.
- Classes are small, single-purpose and named for what they are (`StepAside`, `SunReading`, `WeatherTint`).

## Texts

- **Everything is English**: docs, manifest, commit messages, code, comments and identifiers.
- **User-facing text lives in `kiosk-satellite-plugin.json`.** KS shows its titles, descriptions, groups and units, and
  offers plugins no localization and no Android resources. The only on-screen string in Java is
  `ShowScreensaver.TITLE`, the mode's name in KS's screensaver list. Log notes stay next to the code that writes them.
  KS refuses to install a plugin whose texts are too long: the top-level `description` is at most 1000 characters,
  each setting's `description` at most 400. `tools/test_casita_manifest.py` checks them.
- **Terms come from `GLOSSARY.md`.** Read it before naming a class, a setting or a behaviour, or writing a text, and
  avoid the words it lists under _Avoid_.
- **Docs describe behaviour in numbers.** The spec pages and the manifest state durations, defaults and the list of
  weathers. Update them with every behaviour change, and with them its row in `docs/animation.md`, its entry in
  `GLOSSARY.md`, its entry under "Structure" in `docs/development.md` and every ADR that states it. Then
  have the `docs-sync-reviewer` agent check them, and check `docs/animation.md`, `GLOSSARY.md` and the ADRs yourself, as it
  does not read those. Give it the list of known issues (see Issues), which it cannot read itself.
- **The `Act` enum is the one list of acts.** The manifest's switches and the acts table in `docs/screensaver.md` follow it,
  which `tools/test_casita_manifest.py` checks, and no other text lists them all (ADR 0023).
- **README.md stays short.** Details and numbers go to the page in `docs/` that covers them, and the README links there.
- **Decisions and research.** A design decision gets an ADR, `docs/adr/NNNN-<decision>.md`: the context, then
  `## Consequences` and `## Considered options`. Research notes go in `docs/research/`, with every claim citing its
  source. When Casita's code, tools or rules change, correct what the notes say about them.
- **An ADR states its decision as the code holds it now**, and is the one place that says so. When a change revises a
  decision, edit that ADR in place and move the replaced choice into its Considered options; never note the change in
  another ADR. The body and Consequences give today's numbers only, with no "instead of", "before" or "since ADR
  NNNN". An ADR whose decision is wholly gone is deleted, and the later ones are renumbered with every reference.
  Under Considered options, give a measured value only as an order of magnitude ("dozens of cells"), unless a test holds
  it; what defines an option, such as its strength or its color, stays exact.
- **Community Plugins listing.** Before changing the plugin's ID, name or `minAppVersion`, or the README's Installation
  section, read `docs/listing-rules.md`.

## Workflow

- **Changes reach `main` only through a pull request.** Start a branch before the first commit. The `Check` action runs
  the lint, the tests and the build on each pull request.
- **Commit a feature before its code review**, once `tools/lint.py` and `tools/test.py` are both green, and commit any
  fixes from the review on top.
- **Commit title**: short summary, e.g. `Screensaver: Ollie on a skateboard`, with the new version in parentheses only
  on the commit that raises it. The body explains the behaviour in prose.

## Issues

- Open points are GitHub issues of this repo, never a file in it; known are the open ones and the closed ones labelled
  `wontfix`, which are accepted.
- The repo is public: a security hole that can be exploited, private paths or names, and anything about a private repo
  go to the user, never into an issue, a commit or a pull request.
- Cloud sessions refuse `gh issue` and `gh pr`: use `gh api` there, as in `gh api repos/thomasschulze/casita-skin/issues`,
  which lists pull requests too.

## Versions and releases

- The version lives only in `kiosk-satellite-plugin.json`. **Never raise it on your own**, not per feature, act or fix: ask
  the user. Docs name a version only once it is raised.
- **Whenever a merge into `main` changes what the package holds** (`src/`, `assets/`, `kiosk-satellite-plugin.json`,
  `LICENSE`), visible or not, **ask the user whether to publish a release**, and show the draft release notes (English)
  with the question. Publish only after a yes to that question. Any other merge needs no release and no question.
  The raise for a release already agreed to sets off no second release question, but merging it and publishing each
  still need the user's yes.
- Before you ask about a release, or propose, raise or publish a version, read `docs/releasing.md`.
