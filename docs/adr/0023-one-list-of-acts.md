# The code holds the one list of acts

Which acts there are, and in what order, was written out by hand in the `Act` enum, in the manifest's switches, in the
acts table of `docs/screensaver.md`, in a list in `docs/settings.md` and in the manifest's description. Only the switches'
keys were checked against the code. A new act had to reach every list, and one that was missed, or stood in another
order, went unnoticed.

The `Act` enum is the one list. Two copies have to exist beside it, and `tools/test_casita_manifest.py` compares both
with it, act by act and in order: the manifest's switches, which Kiosk Satellite reads from the file, and the acts table, which says
what each act does. There are no other lists: `docs/settings.md` points to the table, and the description names only the
acts that matter to someone choosing the plugin.

## Consequences

- An act's title and short description live in the manifest, its full description in the acts table, whose titles are the
  manifest's.
- `SilhouetteTest.KEY_MOMENTS` names every act, as it holds a moment for each. It fails for one that is missing.
- Texts that name some acts for a reason, such as the dances that play to music or the quiet acts of the night rest, are
  not checked. The `docs-sync-reviewer` agent reads them.

## Considered options

- **One object for the rules that say when an act may play**, in place of `Act`'s `needsNightSky`, `playsDuringNightRest`,
  `musicRole` and `suits`. Not taken: they only pass on what the act's `Choreography` says, and the show's schedule
  alone picks by them, so it would gain nothing.
- **The manifest as the list.** Rejected: an act needs its class, and the plugin would have to read its own manifest to
  find the acts.
- **Titles and descriptions in `Act`.** Rejected: user-facing texts live in the manifest, and the plugin itself never
  shows them.
- **Generate the switches and the table from the code.** Rejected: their texts are written by hand, so a generator would
  only copy the names, at the price of a step to run and to check. A test gives the same certainty.
