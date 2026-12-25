# Raise the version and publish a release

## Raise the version

Ask the user when to raise it, e.g. before a release or a package for their device, and propose the step: minor if the
unreleased changes add a feature or act, patch if they only fix. One raise covers everything since the last release.

After the yes, change `version` in `kiosk-satellite-plugin.json` on a branch `release-<version>`, and nothing else. The commit
is `Release: <what stands out> (<version>)`. It reaches `main` through a pull request like any other change.

## Publish

A release is a GitHub release on tag `v<version>` from `main`, matching the manifest version. Once the user has agreed to
the notes and the raise is merged:

```bash
git fetch origin
gh release create v<version> --target "$(git rev-parse origin/main)" --title "Casita <version>" --notes-file <notes>
```

Publishing it makes the `Release` action (`.github/workflows/build.yml`) test, build and attach the package. Never attach
files by hand: KS installs only what GitHub Actions attached.

Done when `gh release view v<version> --json assets` lists the ZIP, its `.sha256` and `kiosk-satellite-plugin.json`.
