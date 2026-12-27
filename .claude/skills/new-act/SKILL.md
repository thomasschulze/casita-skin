---
name: new-act
description: Add a new act to the Casita screensaver, through every file an act touches. Use when asked for a new act or trick of the house.
argument-hint: "<Name> – <what the house does>"
---

# Add a screensaver act

Request: $ARGUMENTS

An act is a short performance the screensaver plays between pauses. It is stateless: every frame follows from how many
milliseconds into the act it is. Work through the steps in order; each names the file and the existing example to copy.

## 1. Settle the design

Take it from the request, ask the user for what is missing, and state it in one short list before writing code:

- **Names.** English enum constant and class (`OLLIE`, `OllieAct`), settings key `act<Name>` (`actOllie`), title for the
  manifest and docs (`Ollie`, `Ponder`, `Wow`). An act with Pixelguy is a `PIXELGUY_<WHAT>` under the key all his acts
  share, `actPixelguy`, and its title, for the docs alone, begins with his name and holds every word of the constant
  (`PIXELGUY_DROP_IN`, `Pixelguy drops in`).
- **Beats.** What happens when, in milliseconds, and the total duration. Most acts run 3 to 11 seconds.
- **Key pose.** The one moment that tells the act's story, and what changes the house's outline there: a lean or bend of
  at least 5°, a squash or stretch of 8 %, or a shift of 0.05 house widths. Eyes and accents alone do not count.
- **Drawing.** Usually the existing levers, the setters of `Pose.Builder`, suffice. If the act needs a new accent or
  prop, read [NEW-DRAWING.md](NEW-DRAWING.md) now.
- **Night.** Does it play during the night rest (quiet acts only), and does it need the night sky? Usually neither.
- **Weather.** Its `Mood`: `NEUTRAL` (the default) plays in any weather, `HAPPY` or `SAD` only in weather that brings that
  mood (`Weather.mood()`), and never without a weather entity.
- **Music.** Its `MusicRole`: not a dance (the default), a dance, or a dance only to music.

Done when every beat has a time and all seven points are stated.

## 2. Tests – `tests/io/github/thomasschulze/casita/animation/ShowAnimatorTest.java`

- Add a method named for the behaviour in plain English (`ollieLeapsWithTheBoardUnderItsFeet`) and call it from `main`
  next to the other act tests.
- Two patterns exist: drive `Act.<NAME>.choreography().shape(ms, builder)` over the whole duration (see `ollieLeaps…`), or
  play it through the animator with `play(Act.<NAME>)` and inspect the `ShowFrame`s (see `ponderStrains…`).
- Assert every beat of the design, with messages that say what should happen, and finish with the settings key, the
  music role and the night flags.
- `everyActStartsAndEndsAtRest` covers the new act by itself, but for one with lashes: name it there.
- Add the key pose's moment to `KEY_MOMENTS` in `SilhouetteTest.java`.
- Hand-written lists that name acts: a dance joins the one in `dancePartyDancesEveryMoveOfItsRoutine`; an act for the
  night rest joins the ones in `ShowScheduleTest.java`; an act with a mood joins `moodActsPlayOnlyInTheirWeather` there and
  the weather check in `theStagePlaysAnyActOnItsOwn`; an act in which Pixelguy winks joins `heWinksAtUs`, one in which his
  hair is never still `HairSwingTest.theShowHasIt`; an act that spins joins `onlyTheSpinsTwistTheHouse`; one whose
  stretching roof leaves the figure's room, as off a board, `roomAbove` in `CasitaRendererTest`, as its Javadoc says.
- List the act in `JumpTest`: in `JUMPS` with its jumps, or why it has none, if it jumps or leaves the floor, else in
  `STAYS`. A new board trick's beats go into `BoardTrick.java`, Pixelguy's expressions into `PixelguyFacesTest`. Each fails
  until the act is there. The other tests of music notes, the skateboard, Pixelguy and moods find the act by themselves.

The tests are red, as they do not compile, until step 4.

## 3. The act class – `src/io/github/thomasschulze/casita/animation/<Name>Act.java`

- Package-private `final class <Name>Act implements Choreography`, with a Javadoc sentence saying what the house does. Override
  only what the design needs; `Choreography.java` documents each method.
- Timing as `static final long` constants (`DURATION_MS`, `<BEAT>_AT_MS`) so tests can refer to them.
- Fade the act in and out so it starts and ends at rest: `Easing.window(ms, DURATION_MS, inMs, outMs)`. The other
  curves live in `Easing`.
- Shape on top of the incoming pose, adding to what the phase already set: `pose.tilt(pose.tilt() + 5 * on)`,
  `pose.look(Easing.mix(pose.lookX(), 0, on), …)`.
- Squash and stretch with `pose.squashOrStretch(amount)`: it keeps the area and the phase's breathing, which
  `scale(x, y)` would wipe out. A smaller house multiplies `size` and a turned one adds to `turn` instead (ADR 0016, ADR 0033).
- Building blocks and models: `Hop` for hops, `SkateRide` for skateboard acts, `DanceBeat` for dances, `WinkAct` as the
  smallest complete example, `PonderAct` and `WowAct` for accent-heavy acts, `OllieAct` for many beats with a prop.

## 4. Register it – `animation/Act.java`

Append `NAME("act<Name>", new <Name>Act())`, with Pixelguy `PIXELGUY_<WHAT>("actPixelguy", …)`, as the last constant, with a one-line Javadoc like its neighbours. This is
the one list of acts (ADR 0023): its order is the order in the settings, the docs and the acts sheet, and the last act is
the one the preview draws alone.

## 5. Manifest – `kiosk-satellite-plugin.json`

- With Pixelguy, add nothing: the switch `actPixelguy` covers the act. Its description speaks of all his visits; reword
  it only if the act makes it wrong.
- Any other act: add a setting after the last `act…` entry, copying its shape, with a `description` of one or two sentences in the
  style of the others.
- Name the act in the top-level `description` if it is important for someone choosing the plugin.
- Leave `version` alone.

## 6. Docs – `docs/`

- `screensaver.md`, the acts table: a new last row `| <Title> | <what happens> |`, as vivid as its neighbours.
- `screensaver.md`, "Music", for a dance: the number and names of the dances.
- `sky.md`, "Weather", for an act with a mood: the table of moods.
- `sky.md`, "Weather", and ADR 0015, for an act that plays by day without music: roughly how often a mood comes, which is the
  number of acts to pick from × (their mean length + 15 seconds of pause). ADR 0015 also states that number: all acts but
  those that need the night sky or music, and only one of the two moods.
- `screensaver.md`, "Night rest", for an act that plays then: the quiet acts named there.
- `development.md`, "Structure", for new classes other than the act itself: the point on their topic in the package's list, or a
  new point if none fits.

Done when `tools/test_casita_manifest.py` passes, which checks only the acts table here, and the other bullets that fit
the act are done.

## 7. Check

1. `python3 tools/test.py` passes. `ShowFrameSourceTest` plays the whole default program, so a new act can shift what
   its long runs see: if it fails, check the act's night flags and music role before you touch its numbers.
2. Look at the act with the `preview` skill: `python3 tools/render_preview.py --act <NAME>` and a few frames of its
   `act-<name>.webp`, then, after a full render, its row of `screensaver-acts.png` (the second to last; the last is the
   night rest). Fix and render again until it passes that skill's "What to check".
3. Run `/preview compare`. Expected to differ: `screensaver-acts.png` (one row taller, reported as "size changed"),
   `new-acts-frames/` (the new act) and `screensaver-frames/` (the random choice now includes it, unless it has a mood or needs music: that show has neither weather nor music). Find the cause of any
   other difference before committing.
4. Show the owner the finished act, `act-<name>.webp`, as the `preview` skill's "Show the owner" says: the turn ends
   there. Go on once the owner has agreed.

Then simplify your own changes without changing what the house does, and finish as `CLAUDE.md` says under "Workflow", with
the commit title `Screensaver: <Title>`. The body says what the house does, names the new switch `act<Name>` (on by default; none
with Pixelguy) and what the tests measure.
