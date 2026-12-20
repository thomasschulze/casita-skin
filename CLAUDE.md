# Casita – Kiosk Satellite plugin

A voice skin and screensaver for [Kiosk Satellite](https://github.com/jxlarrea/kiosk-satellite) (KS): an animated house
drawn entirely in code. README.md is the user-facing spec; read the relevant section before changing behaviour.

## Build and test

- `python3 tools/test.py` – the full suite: every Java test, then the Python tests of the tools. Needs a JDK and an
  Android platform.
- `python3 tools/lint.py` – Checkstyle over our Java, Ruff over our Python. Needs Java 21 and
  `pip install -r requirements-lint.txt`; the first run downloads Checkstyle. Rules: `config/checkstyle/`, `ruff.toml`.
- `python3 tools/build.py` – packages `dist/casita-skin-<version>.zip` for a local check. Also needs build-tools.
- `python3 tools/render_preview.py` – draws the figure with a JDK and Pillow alone. Run it through `/preview`, which
  says how to read the pictures; `/preview compare` proves a change left every picture identical.

The scripts find the Android SDK under `ANDROID_HOME`, else `~/android-sdk`.

`tools/test.py` always runs every class. To iterate on one, compile as it does (`javac --release 8` with the Android
platform jar on the classpath) and run `java -ea -cp <out>:<platform jar> <fully qualified class>`; finish with the
full suite.

**Cloud sessions** start without an SDK. Fetch the platform, and the build-tools only for `build.py`:

```bash
mkdir -p ~/android-sdk/platforms ~/android-sdk/build-tools && cd "$(mktemp -d)"
curl -sSfLO https://dl.google.com/android/repository/platform-35_r01.zip \
  && unzip -q platform-35_r01.zip && mv android-35 ~/android-sdk/platforms/
curl -sSfLO https://dl.google.com/android/repository/build-tools_r35_linux.zip \
  && unzip -q build-tools_r35_linux.zip && mv android-15 ~/android-sdk/build-tools/35.0.0
```

**On Windows** run the scripts with `python` (`python3` is the Microsoft Store stub) and, from Git Bash, point them at
what Android Studio installed:

```bash
export ANDROID_HOME="$LOCALAPPDATA/Android/Sdk" JAVA_HOME="$PROGRAMFILES/Android/Android Studio/jbr"
```

## Code

- **Java 8** language and library everywhere: no `var`, records, switch expressions, `List.of`, text blocks.
- **Layers.** `animation/` and `render/` are plain Java, so the preview can compile them alone; they draw through the
  `Painter` interface. `android/` is the only package that imports `android.*`. `skin/` and `screensaver/` reach the app
  through the SDK interfaces in `me.jxl.kiosk.plugins`. `CasitaPlugin` only wires parts together.
  `animation/` imports none of the others; `render/`, `skin/` and `screensaver/` import only `animation/`. From the JDK,
  `src/` uses `java.util` alone. The lint enforces all this, for imports only.
- **`sdk/` is vendored**, byte for byte from KS (`tools/check-sdk.py`); a hook blocks edits to it. SDK changes go
  upstream. Another hook compiles `animation/` and `render/` for Java 8 after each edit and reports errors at once.
- **Tests are plain `main` methods with `assert`**, no JUnit. Add each new test class to the `tests` list in
  `tools/test.py`, or it silently never runs.
- **Generated images** (`assets/*.webp`, `assets/icon.png`, `docs/*.gif`) come from `render_preview.py`; regenerate them
  there. `assets/` ships in the package, `docs/` stays out.
- Classes are small, single-purpose and named for what they are (`StepAside`, `SunFeed`, `WeatherTint`).
- Every Java file starts with `// SPDX-License-Identifier: Apache-2.0`.

## Texts

- **Everything is English**: docs, manifest, commit messages, code, comments and identifiers.
- **User-facing text lives in `kiosk-satellite-plugin.json`.** KS shows its titles, descriptions, groups and units, and
  offers plugins no localization and no Android resources. The only on-screen string in Java is
  `ShowScreensaver.TITLE`, the mode's name in KS's screensaver list. Log notes stay next to the code that writes them.
  KS refuses to install a plugin whose texts are too long: the top-level `description` is at most 1000 characters,
  each setting's `description` at most 400. `tools/test_casita_manifest.py` checks them.
- **Docs describe behaviour in numbers.** README and manifest state durations, defaults and the lists of acts and
  weathers. Update them with every behaviour change, then have the `docs-sync-reviewer` agent check them.
- **Decisions and research.** A design decision gets an ADR, `docs/adr/NNNN-<decision>.md`: the context, then
  `## Consequences` and `## Considered options`. Research notes go in `docs/research/`, with every claim citing its
  source. `docs/animation.md` maps each animation principle to its code and the test that holds it.
- **Community Plugins listing rules** (kiosksatellite.com/plugins, *Browse plugins* in the app):
  - The plugin ID stays `casita-skin` forever; a new ID means a new submission and a reinstall for every user.
  - The name is free of trademarks.
  - README.md keeps the Installation section with the **Install in Kiosk Satellite** button.
  - `minAppVersion` names a published KS release.

## Workflow

- **Build a feature in this order**: design it with the `Plan` agent when it adds or reshapes a class, write each test
  before its code, run `simplify` on the changed code, run `tools/lint.py` and `tools/test.py`, commit, run
  `code-review` on the session's commits, and commit any fixes on top.
- **Use Claude Code's built-in tooling** beside the project's own: `Plan`, `simplify` and `code-review` are the built-in
  ones.
- **GitHub goes through `gh api` (REST)**: cloud sessions refuse `gh issue`, `gh pr` and GraphQL.
- **Commit title**: short summary, e.g. `Screensaver: Ollie on a skateboard`, with the new version in parentheses only
  on the commit that raises it. The body explains the behaviour in prose.

## Versions and releases

- The version lives only in `kiosk-satellite-plugin.json`. **Never raise it on your own**, not per feature, act or
  fix. Ask the user when to raise it, e.g. before a release or a package for their device, and propose the step: minor
  if the unreleased changes add a feature or act, patch if they only fix. One raise covers everything since the last
  release. Docs name a version only once it is raised.
- **Whenever something is merged into `main`, ask the user whether to publish a release**, and show the draft release
  notes (English) with the question. Publish only after a yes to that question.
- A release is a GitHub release on tag `v<version>` from `main`, matching the manifest version. Publishing it makes
  Actions build and attach the package; KS rejects hand-attached files.
