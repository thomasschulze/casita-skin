---
name: preview
description: Render Casita without a device and look at it, or prove a change left every picture identical. Use after a change under animation/ or render/, for a refactor that must leave pixels alone, or when asked how the voice skin or screensaver looks.
argument-hint: "[compare [--acts [OPTIONS]] [BASE_REF]]"
---

# Preview Casita

Request: $ARGUMENTS

Rendering is **deterministic**: the same code gives the same bytes. So an unchanged picture means unchanged drawing, and
a checked-in image that changes means the look really changed.

That holds for one thread per process: `HouseShape` keeps its last shape in a static field, so threads that draw at once
hand each other the wrong house and report false differences. A program of your own draws on one thread; to be faster,
start several processes. To compare every act, use `compare.py --acts`.

## Pick the mode

- **Look** (a new act, a visual fix, "how does it look"): render, then read the sheets that matter.
- **Compare** (`compare` in the arguments, work that should leave the picture alone, or to see exactly what a visual
  change did): render the base and the working tree and diff every PNG.

Both end with "Afterwards", "Report" and, if a picture is new or changed, "Show the owner", in this order.

## Look

```bash
python3 tools/render_preview.py
```

Then read every picture the change touches, and only those. Before you pick or crop a sheet, read
[SHEETS.md](SHEETS.md): it says which sheet shows what, and in which rows and columns. `--act` does not need it.

For one act alone, large and in motion:

```bash
python3 tools/render_preview.py --act PIXELGUY_DROP_IN                          # act-pixelguy-drop-in.webp
python3 tools/render_preview.py --act PIXELGUY_DROP_IN --weather rain --night   # act-pixelguy-drop-in-rain-night.webp
python3 tools/render_preview.py --act PIXELGUY_DROP_IN --night --at 1200 5600   # act-pixelguy-drop-in-night-1200ms.png, …-5600ms.png
python3 tools/render_preview.py --act PIXELGUY_DROP_IN --date 10-27             # act-pixelguy-drop-in-10-27.webp
python3 tools/render_preview.py --act PIXELGUY_DROP_IN --sun 5                  # act-pixelguy-drop-in-sun5.webp
python3 tools/render_preview.py --act PIXELGUY_DROP_IN --size 1080x1920         # act-pixelguy-drop-in-1080x1920.webp
```

Each writes only the files named, in `dist/preview/`. The animation is the act and 0.6 s of the pause after it at 25 fps.
For an act of 11 s it takes half a minute, at 1080x1920 a whole one. The name is the act's constant in the `Act` enum, in
any case; a wrong one lists them all.

- `--weather` takes a constant of the `Weather` enum in the same way. Without it there is no weather, but sun for `HAPPY`
  and rain for `SAD`, which play only in weather of their mood; in any other the script names those they play in.
- `--night` puts the sun at −30°, as in the night columns of the weather sheet. It is not the night rest, which only
  `screensaver-acts.png` shows. Without it and without `--sun`, it is day, but night for an act that needs the night sky and in
  `CLEAR_NIGHT`.
- `--sun` puts the setting sun at so many degrees, -90 to 90: 30 is the day without it, 1 the sunset, -5 dusk; the light on the
  house changes most below 15. Not with `--night`. Morning light is only on the sheets. An act that needs the night sky plays
  from -6 down.
- `--date` takes a day as MM-DD and shows its season in the north, 02-29 as 02-28. Without it there is
  none: no lone leaf, and in `WINDY` petals and leaves of all four seasons at once. It moves neither the sun nor the moon.
  It shows most under an open sky (no weather, `SUNNY`, `CLEAR_NIGHT`, `PARTLY_CLOUDY`) and in `WINDY`; a closed sky leaves
  little of its tone, and only `CLOUDY` the lone leaf.
- `--size` draws on another screen, such as `1080x1920`; without it 1280x800. An animation of the longest act takes about
  4 GB of memory at 1200x1920, so a screen with more pixels than that is refused without `--at`.
- `--no-soft-light` draws as with the setting Soft light off.
- `--at` writes the frames shown at these times in ms as lossless PNGs instead of the animation. A file is named by when
  its frame starts, one every 40 ms: 1210 gives `…-1200ms.png`. The times are those that `frames.py` takes and
  `compare.py --acts` prints.

Read frames of the animation by their time in ms, one every 40 ms. `<own-folder>`, here and below, is a new folder of your own
in the scratchpad (`mktemp -d -p <scratchpad>`): agents of one session share the scratchpad and would overwrite each other's
pictures.

```bash
python3 .claude/skills/preview/scripts/frames.py dist/preview/act-pixelguy-drop-in.webp <own-folder>/frames.png            # 12 moments
python3 .claude/skills/preview/scripts/frames.py dist/preview/act-pixelguy-drop-in.webp <own-folder>/frame.png 5600        # one, full size
```

Without times it shows 12 moments, evenly from the first frame to the last, four in a row; with several, the frame at each
in the order given. It prints the times of each row.

Large sheets get scaled down when you read them. For detail, crop first and read the crop, e.g. the fifth act row:

```bash
python3 -c "from PIL import Image; Image.open('dist/preview/screensaver-acts.png').crop((0, 600, 1920, 750)).save('<own-folder>/row.png')"
```

What to check, in every picture you read:

- nothing is clipped at the cell edges;
- accents (hearts, notes, steam, bulb…) are whole and clear of the roof;
- the house stands on a prop such as the skateboard, never sunk into it;
- an act is at rest in its first and last frame (the sheet's columns lie inside the act, so use the frames);
- colours are readable on both day and night skies.

Done when every picture the change touches passes all five.

## Compare

```bash
python3 .claude/skills/preview/scripts/compare.py            # against where the branch left origin/main
python3 .claude/skills/preview/scripts/compare.py HEAD~1     # or any ref
```

The default base is where the branch left `origin/main` (`git merge-base origin/main HEAD`), so what others merged since
shows no differences. Once the branch is merged and fetched, that is `HEAD` itself: the script says that it compares only
uncommitted changes, and a `0 differ` then says nothing about the commits. Name a ref instead.

The script renders the base in a temporary git worktree and the working tree into `dist/preview/`, and prints:

- `0 differ`: the drawing is unchanged. Say so, with the base commit it names.
- Each differing sheet with the changed area in sheet pixels, and a side-by-side image in `dist/preview-diff/`
  (before | after | changes in red). Crop to that area (on the diff image, add the sheet width to x for the "after"
  third, twice for the red third) and read it. Map the y range to a row with [SHEETS.md](SHEETS.md). A step of one level
  in one channel counts. Instead of an area it may say `size changed from WxH to WxH`, or `the same pixels` when only
  the file's bytes differ.
- Differing frame ranges per folder, and frames only in one side (an act got longer or shorter).

The sheets show eight moments of each act. For a change that should leave the acts alone, compare every frame of them as
well:

```bash
python3 .claude/skills/preview/scripts/compare.py --acts            # or --acts HEAD~1, or any ref
```

It renders each act of both sides as `--act` does, every 40 ms, and touches neither `dist/preview/` nor the checked-in
images, nor the images of a comparison of the sheets, so one of each can run at once. It takes 2 minutes with 16
processor threads and longer with fewer, and up to 0.7 GB in the temp folder. Run it with `run_in_background`. Meanwhile go on
with work that leaves `src/` and `tools/preview/` alone, as an edit there can get into the comparison. A notification brings
the result, so do not wait for it with `sleep`. The script prints:

- `Compared N acts, … 0 differ`: no act changed.
- Each differing act with the number of its differing frames, the time of the first and the last in ms, and one image in
  `dist/preview-diff-acts/`, as above, of the middle one, with its time and the changed area. An act of another length
  counts as differing, with the number of frames on both sides; if the frames that both have are equal, it gets no times
  and no image.
- Acts on one side only: a renamed act is in both lists.

For a change that shows only in some weather, at night or in a season, name it; the options are those of
`render_preview.py --act`, except `--at`:

```bash
python3 .claude/skills/preview/scripts/compare.py --acts --weather snow --night     # and a BASE_REF, if any
python3 .claude/skills/preview/scripts/compare.py --acts --date 10-27
```

**For a change to the light**, run it twice more: with a low sun, `--sun 5`, and on a portrait screen, `--size 1080x1920`, where
the light falls more steeply. Add `--night`, a weather or `--no-soft-light` only if the change touches just that.

Each set of options has its own folder, such as `dist/preview-diff-acts/snow-night/`, and a run replaces only the pictures of
the last one with the same options, whatever its base. So several can go into one background command, one line after the
other: each starts with its `Base:` line, followed by its options, if any, such as `Acts with --weather snow --night:`. Never
run two with `--acts` at the same time, for time and memory.

In rain or snow it takes 3 minutes instead of 2, and up to 1.3 GB in the temp folder; at 1080x1920 it takes 4 minutes, and
up to 0.9 GB. `Played on neither side: HAPPY` names the acts that do not play in this weather or under this sun, which are
not counted. The script refuses a base that does not know an option, and names that option.

Done when every difference is explained by the change, or fixed.

## Afterwards

Rendering rewrites checked-in files: `assets/skin.webp`, `assets/icon.png` and the README's animations, `docs/*.webp`.
Check `git status`:

- They stay unchanged when the pictures they show did not change. Nothing to do.
- If one changed and the change was meant to alter that picture (a new look for the voice turn, one of the README's acts, the
  thumbnail or the icon), commit it with the change.
- Otherwise restore it: `git checkout -- assets/skin.webp assets/icon.png 'docs/*.webp'`.

## Report

If something looks wrong, fix it and render again first. Then say what you looked at and what you saw, in a sentence or
two per sheet, and name any problem left with its row and column. If the owner has something to decide, add your
recommendation with its reasons, and ask each open question and each further suggestion as a question of its own.

## Show the owner

Once you have looked at a new or changed picture yourself and fixed what you saw, open it on the owner's screen:

```bash
python3 .claude/skills/preview/scripts/show.py dist/preview/act-pixelguy-drop-in.webp
```

- Pass everything the owner should judge in one call, and end the turn with it. Write the "Report" as text to the owner in
  the same message, before the call: a hook (`.claude/hooks/stop-at-preview.sh`) ends the turn right after it, so nothing
  later reaches them.
- Go on only with the owner's answer. A yes that does not name a further suggestion or question is a yes to the picture
  only: go on with that, ask the rest again, and do none of it before it is answered.
- For an act, show the `--act` animation. For new sprites or drawings, show them before anything is built on them.
- Without a display (a cloud session, SSH) it only names the files, and the turn ends all the same.
- **A subagent never runs `show.py`.** It writes its "Report" into the file its brief names, or without one into its answer,
  and gives the main session the absolute paths of the pictures. The main session shows them and writes the report out, as
  the owner sees neither a subagent's report nor your thinking.
- An agent with a task from another that runs in a session of its own does not run `show.py` either, as the hook would end its
  turn before it reports, but names the absolute paths of the pictures in its report.
