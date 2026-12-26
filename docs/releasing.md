# Raise the version and publish a release

## Raise the version

Ask the user when to raise it, e.g. before a release or a package for their device, and propose the step: minor if the
unreleased changes add a feature or act, patch if they only fix. One raise covers everything since the last release.

Before you show the user the draft notes, have a subagent check them against the diff of the package (`src/`, `assets/`,
`kiosk-satellite-plugin.json`, `LICENSE`) since the last release and against the spec pages, and correct them.

After the yes, change `version` in `kiosk-satellite-plugin.json` on a branch `release-<version>`, and nothing else. The commit
is `Release: <what stands out> (<version>)`. It reaches `main` through a pull request like any other change.

The raise needs no simplify, review or docs check by agents. Look at it yourself instead, after a `git fetch origin`:

- `git diff -U0 origin/main...HEAD` shows only the `version` line, with the version agreed to.
- `git ls-remote --tags origin v<version>` prints nothing.

Merge once the user has agreed to the merge and `Check` is green. Wait for it yourself: GitHub would merge without it.

## Publish

Once the user has agreed to the notes and the raise is merged, look at what was merged into the package since the commit
the notes were written for:

```bash
git fetch origin
git log --first-parent --oneline <commit>..origin/main -- :/src :/assets :/kiosk-satellite-plugin.json :/LICENSE
```

If it lists more than the raise, add that to the notes, have them checked as above and ask the user again. Then:

```bash
gh release create v<version> --target "$(git rev-parse origin/main)" --title "Casita <version>" --notes-file <notes>
```

Publishing it makes the `Release` action (`.github/workflows/build.yml`) test, build and attach the package. Never attach
files by hand: KS installs only what GitHub Actions attached.

The action takes up to 3 minutes. Wait for it in the background; the first command prints nothing until the run has started:

```bash
gh run list --workflow build.yml --branch v<version> --limit 1 --json databaseId --jq '.[].databaseId'
gh run watch <id> --exit-status
```

If it fails, tell the user at once, as the release is already public without its package. `gh run rerun <id> --failed` helps
only when the cause was not in the code.

Done when `gh release view v<version> --json assets` lists the ZIP, its `.sha256` and `kiosk-satellite-plugin.json`.
