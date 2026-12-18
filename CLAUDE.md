# Casita – Kiosk Satellite plugin

A voice skin and screensaver for [Kiosk Satellite](https://github.com/jxlarrea/kiosk-satellite): an animated house drawn
entirely in code. README.md is the user-facing spec; read the relevant section before changing behaviour.

## Build and test

- `python3 tools/test.py` – compiles everything with `--release 8` against `android.jar`, runs every Java test, then
  the Python manifest/asset tests (about 5 s). It finds the platform under `ANDROID_HOME`, else `~/android-sdk`. Cloud
  sessions have none, but only `platforms/android-35/android.jar` is needed, and dl.google.com is reachable:
  ```bash
  mkdir -p ~/android-sdk/platforms && cd "$(mktemp -d)" && curl -sSfLO https://dl.google.com/android/repository/platform-35_r01.zip \
  && unzip -q platform-35_r01.zip && mv android-35 ~/android-sdk/platforms/
  ```
- `python3 tools/build.py --android-platform 35` – packages `dist/casita-skin-<version>.zip`. It also needs
  build-tools (`d8`); in a cloud session (the zip unpacks to `android-15`):
  ```bash
  mkdir -p ~/android-sdk/build-tools && cd "$(mktemp -d)" && curl -sSfLO https://dl.google.com/android/repository/build-tools_r35_linux.zip \
  && unzip -q build-tools_r35_linux.zip && mv android-15 ~/android-sdk/build-tools/35.0.0
  ```
- `python3 tools/render_preview.py` – draws the figure with Java2D, **no Android SDK needed** (needs Pillow). Writes
  contact sheets and GIFs to `dist/preview/` and regenerates `assets/skin.webp`, `assets/icon.png` and
  the README's GIFs `docs/casita.gif` and `docs/screensaver.gif`. Rendering is deterministic. The project skill `/preview` says which sheet shows what,
  and `/preview compare` diffs every picture against `origin/main`: use it for any visual change, and to prove a
  refactor changed no pixels.
- Without Android: `animation/` and `render/` compile on their own. A PostToolUse hook does exactly that after each
  edit there and reports errors.

## Rules that are easy to miss

- **Java 8.** Everything ships with `--release 8`: no `var`, records, switch expressions, `List.of`, text blocks.
- **Tests are plain `main` methods with `assert`** (run with `-ea`), no JUnit. A new test class must be added by hand
  to the `tests` list in `tools/test.py`, or it never runs.
- **Never edit `sdk/`.** It must equal Kiosk Satellite's SDK byte for byte (`tools/check-sdk.py`); a PreToolUse hook
  blocks it.
- **Only `android/` imports `android.*`.** `animation/` and `render/` are plain Java (that is what lets the preview
  and the hook compile them alone); `skin/` and `screensaver/` reach the app only through the SDK interfaces in
  `me.jxl.kiosk.plugins`. Drawing goes through the `Painter` interface. `CasitaPlugin` only wires parts together.
- **Manifest and code must agree.** `tools/test_casita_manifest.py` checks that every settings key in
  `kiosk-satellite-plugin.json` matches a Java constant (`*_KEY`), and it hard-codes the number of acts.
- Generated images (`assets/*.webp`, `assets/icon.png`, `docs/*.gif`) come from `render_preview.py`;
  regenerate rather than hand-edit. `docs/` stays out of the package, `assets/` goes in.
- **Community Plugins listing rules** (kiosksatellite.com/plugins, *Browse plugins* in the app): the plugin ID
  `casita-skin` must never change (a new ID needs a new submission and a reinstall for every user); no
  trademark as the name; README.md keeps the Installation section with the **Install in Kiosk Satellite** button;
  releases only from the Actions workflow (KS rejects hand-attached files); `minAppVersion` names a published KS release.
- **Docs describe behaviour in numbers.** README and manifest texts state durations, defaults and lists of acts and
  weathers. After a behaviour change, update them; the `docs-sync-reviewer` agent (`.claude/agents/`) checks them
  against the code.
- **Workflow skills: only `mattpocock-skills:*`.** Build features the `mattpocock-skills:implement` way: `:tdd` at
  agreed seams, the full suite at the end, commit, then `:code-review` on the session's commits and commit the fixes on
  top (the skill itself runs only when typed as `/mattpocock-skills:implement`; otherwise follow these steps). Design
  goes through `:codebase-design`, PR bodies through `:pr`. The project's own skills (`/preview`, `/new-act`) and
  agents (`docs-sync-reviewer`) stay.

## Language and style

- Everything is English: README, manifest titles/descriptions, commit messages, code, comments and identifiers.
- **User-facing text lives in the manifest.** `kiosk-satellite-plugin.json` is the plugin's string resource: KS shows
  its titles, descriptions, groups and units, and offers plugins no localization and no Android resources (the
  package carries only dex). The only on-screen string in Java is `ShowScreensaver.TITLE`, the mode's name in KS's
  screensaver list; log notes stay next to the code that writes them.
- Every source file starts with `// SPDX-License-Identifier: Apache-2.0`.
- Commit title: short summary, with the new version in parentheses when it changes, e.g.
  `Screensaver: Ollie on a skateboard (2.3.0)`. Body explains the behaviour in prose.
- Small, single-purpose classes named for what they are (`StepAside`, `SunFeed`, `WeatherTint`).

## Versioning

The version lives only in `kiosk-satellite-plugin.json` (`major.minor.patch`). Bump it with each user-visible change:
minor for a new feature or act, patch for a fix. Publishing a GitHub release on tag `v<version>` runs
`.github/workflows/build.yml`; the tag's version overrides the manifest's in the package, so they must match.

**Whenever something is merged into `main`, ask the user whether to publish a release** on tag `v<version>` from
`main`, and show the draft release notes (English) with the question. Never publish one without that yes.

## Adding a screensaver act

Use the project skill `/new-act <Name> – <what the house does>` (`.claude/skills/new-act/SKILL.md`). It walks through
every place an act touches: the act class, `Trick`, the manifest switch and description, the act count in
`tools/test_casita_manifest.py`, `ShowAnimatorTest`, `RenderPreview`, the README tables and GIF sentence, and the
version bump.

## Agent skills

### Issue tracker

GitHub Issues on `thomasschulze/casita-skin`, driven through `gh api` (REST) only. See `docs/agents/issue-tracker.md`.

### Triage labels

The five default labels: `needs-triage`, `needs-info`, `ready-for-agent`, `ready-for-human`, `wontfix`. See
`docs/agents/triage-labels.md`.

### Domain docs

Single-context: `GLOSSARY.md` and `docs/adr/` at the repo root. See `docs/agents/domain.md`.
