# The code holds the one list of acts

Which acts there are, and in what order, was written out by hand in the `Act` enum, in the manifest's switches, in the
acts table of `docs/screensaver.md`, in a list in `docs/settings.md` and in the manifest's description. Only the switches'
keys were checked against the code. A new act had to reach every list, and one that was missed, or stood in another
order, went unnoticed.

The `Act` enum is the one list. Two copies have to exist beside it, and `tools/test_casita_manifest.py` compares both
with it in order: the manifest's switches, key by key, which Kiosk Satellite reads from the file, and the acts table, act
by act, which says what each act does. There are no other lists: `docs/settings.md` points to the table, and the
description names only the acts that matter to someone choosing the plugin.

Each act names the key of its switch. An act of the house has a switch of its own; the acts a visitor comes in share
one, so all of Pixelguy's are under `actPixelguy`, titled Pixelguy and on by default. Off, none of them plays; on, each is
picked as often as any other act. The user asked for a single switch: whoever does not want to see him wants none of his
acts, and with each new one the settings would grow by another switch for the same boy.

## Consequences

- An act's title and short description live in the manifest, its full description in the acts table, whose titles are the
  manifest's. An act that shares its switch has its title in the acts table alone. It begins with the switch's and holds
  every word of the act's name in the code, which is how the test knows its row.
- A new act with Pixelguy adds no switch, and the switch's description gives examples of what he does, not a list of
  his acts.
- A switch that is gone from the manifest is no longer read. Values stored for `actPixelguyClimb` and
  `actPixelguyDropIn`, which 3.21.0 had, change nothing: `actPixelguy` alone decides.
- With Pixelguy on, a single act of his cannot be left out.
- Two tests name every act, and fail for one that is missing: `SilhouetteTest` in `KEY_MOMENTS`, as it holds a moment for
  each, and `JumpTest` in `JUMPS` or `STAYS`, as it tells the acts that jump or leave the floor from those that do not.
- Texts that name some acts for a reason, such as the dances that play to music or the quiet acts of the night rest, are
  not checked. The `docs-sync-reviewer` agent reads them.

## Considered options

- **A switch for each act of Pixelguy's.** Replaced: eight switches for one character, more with every new act, and
  someone who wants him gone had to find them all.
- **Off if any of his stored switches is off.** Not taken: whoever left out only the climb would lose him altogether,
  and the keys would have to be read for ever.
- **A character as a type of its own that holds the key, or a second list of characters beside `Act`.** Not taken: the
  shared key says all the settings need to know.
- **One object for the rules that say when an act may play**, in place of `Act`'s `needsNightSky`, `playsDuringNightRest`,
  `musicRole` and `suits`. Not taken: they only pass on what the act's `Choreography` says, and the show's schedule
  alone picks by them, so it would gain nothing.
- **The manifest as the list.** Rejected: an act needs its class, and the plugin would have to read its own manifest to
  find the acts.
- **Titles and descriptions in `Act`.** Rejected: user-facing texts live in the manifest, and the plugin itself never
  shows them.
- **Generate the switches and the table from the code.** Rejected: their texts are written by hand, so a generator would
  only copy the names, at the price of a step to run and to check. A test gives the same certainty.
