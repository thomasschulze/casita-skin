# Nabu Casa – Kiosk Satellite plugin

A voice skin and screensaver for [Kiosk Satellite](https://github.com/jxlarrea/kiosk-satellite): an animated house drawn
entirely in code. README.md (German) is the user-facing spec; read the relevant section before changing behaviour.

## Build and test

- `python3 tools/test.py` – compiles everything with `--release 8` against `android.jar`, runs every Java test, then
  the Python manifest/asset tests. Needs `ANDROID_HOME` with a platform installed; cloud sessions usually lack it.
- `python3 tools/build.py --android-platform 35` – packages `dist/nabu-casa-voice-skin-<version>.zip`.
- `python3 tools/render_preview.py` – draws the figure with Java2D, **no Android SDK needed** (needs Pillow). Writes
  contact sheets and GIFs to `dist/preview/` and regenerates `assets/voice-skin.webp`, `assets/icon.png` and
  `docs/screensaver.webp`. Use it to check visual changes: read `dist/preview/nabu-casa-sheet.png`,
  `screensaver-acts.png` and `screensaver-weather.png`.
- Without Android: `animation/` and `render/` compile on their own. A PostToolUse hook does exactly that after each
  edit there and reports errors.
- Python tools only: `python3 tools/test_nabu_casa_manifest.py` etc. run without the SDK.

## Rules that are easy to miss

- **Java 8.** Everything ships with `--release 8`: no `var`, records, switch expressions, `List.of`, text blocks.
- **Tests are plain `main` methods with `assert`** (run with `-ea`), no JUnit. A new test class must be added by hand
  to the `tests` list in `tools/test.py`, or it never runs.
- **Never edit `sdk/`.** It must equal Kiosk Satellite's SDK byte for byte (`tools/check-sdk.py`); a PreToolUse hook
  blocks it.
- **Only `android/` imports `android.*`.** `animation/` and `render/` are plain Java (that is what lets the preview
  and the hook compile them alone); `skin/` and `screensaver/` reach the app only through the SDK interfaces in
  `me.jxl.kiosk.plugins`. Drawing goes through the `Painter` interface. `NabuCasaPlugin` only wires parts together.
- **Manifest and code must agree.** `tools/test_nabu_casa_manifest.py` checks that every settings key in
  `kiosk-satellite-plugin.json` matches a Java constant (`*_KEY`), and it hard-codes the number of acts.
- Generated images (`assets/*.webp`, `assets/icon.png`, `docs/screensaver.webp`) come from `render_preview.py`;
  regenerate rather than hand-edit. `docs/` stays out of the package, `assets/` goes in.

## Language and style

- README, manifest titles/descriptions and **commit messages are German**; code, comments and identifiers English.
- Every source file starts with `// SPDX-License-Identifier: Apache-2.0`.
- Commit title: short German summary, with the new version in parentheses when it changes, e.g.
  `Nabu-Casa-Show: Ollie auf dem Skateboard (2.3.0)`. Body explains the behaviour in German prose.
- Small, single-purpose classes named for what they are (`StepAside`, `SunFeed`, `WeatherTint`).

## Versioning

The version lives only in `kiosk-satellite-plugin.json` (`major.minor.patch`). Bump it with each user-visible change:
minor for a new feature or act, patch for a fix. The release workflow (`.github/workflows/build.yml`) builds from a
`v<version>` tag.

## Adding a screensaver act

Recent acts (Kickflip, Ollie) each touched the same places:

1. `animation/<Name>Act.java` implementing `Act` (reuse `SkateRide`, `Hop`, `Easing` and friends where they fit).
2. An entry `NAME("act<Name>", new <Name>Act())` in `animation/Trick.java`.
3. A boolean setting `act<Name>` (default `true`) in `kiosk-satellite-plugin.json`, and the act named in its
   `description`.
4. The act count in `tools/test_nabu_casa_manifest.py`.
5. Tests in `ShowAnimatorTest` (and `NabuCasaRendererTest` if it draws something new).
6. `RenderPreview.java` (under `tools/preview/`): point `writeNewActsFrames(…, Trick.<NAME>)` at the new act so
   `dist/preview/new-acts.gif` shows it; the acts sheet picks it up from `Trick` by itself.
7. README: a row in the acts table, its name in the settings table, and the night rules if it may play at night.
8. Version bump (minor).
