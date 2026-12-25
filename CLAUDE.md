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
- `python3 tools/build.py` – packages `dist/casita-skin-<version>.zip` for a local check. Also needs build-tools.
- `python3 tools/render_preview.py` – draws the figure with a JDK and Pillow alone. Run it through the `preview`
  skill.

The scripts find the Android SDK under `ANDROID_HOME`, else `~/android-sdk`.

`tools/test.py` always runs every class. To iterate on one, compile as it does (`javac --release 8` with the Android
platform jar on the classpath) and run `java -ea -cp <out>:<platform jar> <fully qualified class>`; finish with the
full suite.

**In a cloud session** there is no SDK yet: before the first `test.py` or `build.py`, install it with the commands in
`docs/cloud-setup.md`.

**On Windows** run the scripts with `python` (`python3` is the Microsoft Store stub) and, from Git Bash, point them at
what Android Studio installed:

```bash
export ANDROID_HOME="$LOCALAPPDATA/Android/Sdk" JAVA_HOME="$PROGRAMFILES/Android/Android Studio/jbr"
```

To run one test class there, call `"$JAVA_HOME/bin/javac"` and `"$JAVA_HOME/bin/java"`, as neither is on the PATH, and
join the classpath with `;` in quotes, using `C:/...` paths.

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
  `GLOSSARY.md`, its package's row in the Structure table of `docs/development.md` and every ADR that states it. Then
  have the `docs-sync-reviewer` agent check them; it reads only README.md, the spec pages, `docs/development.md` and
  the manifest. Give it the list of known issues (see Issues), which it cannot read itself.
- **The `Act` enum is the one list of acts.** The manifest's switches and the acts table in `docs/screensaver.md` follow it,
  which `tools/test_casita_manifest.py` checks, and no other text lists them all (ADR 0023).
- **README.md stays short.** Details and numbers go to the page in `docs/` that covers them, and the README links there.
- **Decisions and research.** A design decision gets an ADR, `docs/adr/NNNN-<decision>.md`: the context, then
  `## Consequences` and `## Considered options`. Research notes go in `docs/research/`, with every claim citing its
  source.
- **An ADR states its decision as the code holds it now**, and is the one place that says so. When a change revises a
  decision, edit that ADR in place and move the replaced choice into its Considered options; never note the change in
  another ADR. The body and Consequences give today's numbers only, with no "instead of", "before" or "since ADR
  NNNN". An ADR whose decision is wholly gone is deleted, and the later ones are renumbered with every reference.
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

- What stays open is a GitHub issue of this repo, never a file in it. File a finding (a real error, risk or limit
  somebody would notice) at once, without asking, unless an open or closed issue covers it: where, what, the effect,
  why it was left.
- Known already are the open issues and the closed ones labelled `wontfix`, which are accepted. Read both before a
  simplify, a review or a docs check.
- Labels: `bug`, `enhancement`, `documentation`, `question` for what the user has to decide or try, `wontfix`.
- The repo is public: a security hole that can be exploited, private paths or names, and anything about a private repo
  go to the user instead.
- Cloud sessions refuse `gh issue` and `gh pr`: use `gh api repos/thomasschulze/casita-skin/issues` there. It lists
  pull requests too.

## Versions and releases

- The version lives only in `kiosk-satellite-plugin.json`. **Never raise it on your own**, not per feature, act or
  fix. Ask the user when to raise it, e.g. before a release or a package for their device, and propose the step: minor
  if the unreleased changes add a feature or act, patch if they only fix. One raise covers everything since the last
  release. Docs name a version only once it is raised.
- **Whenever something is merged into `main`, ask the user whether to publish a release**, and show the draft release
  notes (English) with the question. Publish only after a yes to that question.
- A release is a GitHub release on tag `v<version>` from `main`, matching the manifest version. Publishing it makes
  Actions build and attach the package; KS rejects hand-attached files.
