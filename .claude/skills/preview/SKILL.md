---
name: preview
description: Render Casita without a device and look at it, or prove a change left every picture identical. Use after a change under animation/ or render/, for a refactor that must leave pixels alone, or when asked how the voice skin or screensaver looks.
argument-hint: "[compare [--acts [--weather NAME] [--night] [--date MM-DD]] [BASE_REF]]"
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

Both end with "Afterwards" and "Report"; Look has "Show the owner" before them.

## Look

```bash
python3 tools/render_preview.py
```

Then read every picture the change touches, and only those. All under `dist/preview/`:

| File | What it shows |
| --- | --- |
| `casita-sheet.png` (1600×1000) | Voice skin. Rows: IDLE, LISTENING, THINKING, SPEAKING, SLEEPING, on light and dark backdrops in turn; 8 moments 150 ms apart. 200 px cells. |
| `voice-light.png` (2400×1350) | The voice skin's light through the day, the house at rest. Columns: the sun's states as in `screensaver-sun.png`. Rows: the default blue on the dark backdrop, on the light one, and docked (dark card left, light card right); the same three for a red (from y = 450) and a yellow (from y = 900). 240×150 px cells. |
| `screensaver-acts.png` (1920 × 150·(acts + 1)) | One row per act in the order of the `Act` enum, then a last row for the night rest; 8 moments spread over each act. 240×150 px cells, so row *n* (from 0) is y = 150·n to 150·n+150. |
| `screensaver-weather.png` (960×1800) | Rows: SUNNY, SNOW, RAIN, STORM, CLOUDY, FOG, PARTLY_CLOUDY, POURING, HAIL, SLEET, WINDY, CLEAR_NIGHT. Columns: day in a pause, day at its best moment, night in a pause, night at its best. 240×150 px cells. |
| `screensaver-weather-hours.png` (1200×2880) | The same rows, the house in a pause, through the hours and the portrait screen the weather sheet leaves out. Columns: sunset (1°, setting) and dusk (−5°) at 240×150, then day, sunset and night at 150×240 (portrait, left part of each 240 px column). Rows 240 px high, so row *n* (from 0) is y = 240·n. |
| `screensaver-sky.png` (1920×780) | Sun and moon through one of their random moments, 8 frames 0.5 s apart. Rows: day and night at 240×150, then day and night at 150×240 (portrait, left part of each 240 px column). |
| `screensaver-moon.png` (1920×960) | The moon through a month, 240 px around it at the size a 1280×800 screen shows it. Columns: 0° (new, a thin crescent), 45°, 90° (first quarter), 135°, 180° (full), 225°, 270° (last quarter), 315°. Rows, 240 px each: from the north, from the south, then from the north in fog and at dusk (−4°), when it is faint. Every other sheet has a waning crescent, a third lit. |
| `screensaver-sun.png` (2400×540) | The sky through the sun's states, the house in a pause. Columns: −20° rising (night), −9° (nautical dawn), −4° (civil dawn), 0° (sunrise), 6°, 20°, 55° (noon), 1° setting (sunset), −4° (dusk), −14° (night). Rows: clear at 240×150, clear at 150×240 (portrait, left part of each 240 px column), partly cloudy at 240×150. |
| `screensaver-seasons.png` (1920×990) | The year in the north, the only sheet with a date. Columns: 25 April, 1 June, 19 July, 21 September, 27 October, 1 December, 20 January, 15 March, so each season in full is followed by the middle of the passing to the next. Rows: a calm, clear day with the lone leaf, a windy day, a windy sunset, a clear night with the lone leaf and a windy night at 240×150, then the windy day at 150×240 (portrait, left part of each 240 px column). |
| `sun-day-frames/` → `sun-day.webp` | A whole day in 10 s, 250 frames at 320×200: midnight, sunrise, noon at 55°, sunset, midnight at −25°. |
| `screensaver.png`, `skin.png` | 640×400 stills: the wink under the stars; the full-screen look while it answers. |
| `new-acts-frames/` | Every 40 ms of the newest act, the last in the `Act` enum. |
| `screensaver-frames/`, `frames/` | Several acts with short pauses; a whole voice turn, the house centred, for the README. |
| `readme-acts/<animation name>/` | For the README, at 320×200: the kickflip in snow by day, Pixelguy at sunset, the dance party in a night storm with lightning, the shooting star. |

For one act alone, large and in motion:

```bash
python3 tools/render_preview.py --act PIXELGUY_DROP_IN                          # act-pixelguy-drop-in.webp
python3 tools/render_preview.py --act PIXELGUY_DROP_IN --weather rain --night   # act-pixelguy-drop-in-rain-night.webp
python3 tools/render_preview.py --act PIXELGUY_DROP_IN --night --at 1200 5600   # act-pixelguy-drop-in-night-1200ms.png, …-5600ms.png
python3 tools/render_preview.py --act PIXELGUY_DROP_IN --date 10-27             # act-pixelguy-drop-in-10-27.webp
```

Each writes only the files named, in `dist/preview/`. The animation is the act and 0.6 s of the pause after it at
1280×800, 25 fps, in half a minute for an act of 11 s. The name is the act's constant in the `Act` enum, in any case; a
wrong one lists them all.

- `--weather` takes a constant of the `Weather` enum in the same way. Without it there is no weather, but sun for `HAPPY`
  and rain for `SAD`, which play only in weather of their mood; in any other the script names those they play in.
- `--night` puts the sun at −30°, as in the night columns of the weather sheet. It is not the night rest, which only
  `screensaver-acts.png` shows. Without it, it is day, but night for an act that needs the night sky and in `CLEAR_NIGHT`.
- `--date` takes a day as MM-DD and shows its season in the north, 02-29 as 02-28. Without it there is
  none: no lone leaf, and in `WINDY` petals and leaves of all four seasons at once. It moves neither the sun nor the moon.
  It shows most under an open sky (no weather, `SUNNY`, `CLEAR_NIGHT`, `PARTLY_CLOUDY`) and in `WINDY`; a closed sky leaves
  little of its tone, and only `CLOUDY` the lone leaf.
- `--at` writes the frames shown at these times in ms as lossless PNGs instead of the animation. A file is named by when
  its frame starts, one every 40 ms: 1210 gives `…-1200ms.png`. The times are those that `frames.py` takes and
  `compare.py --acts` prints.

Read frames of the animation by their time in ms, one every 40 ms:

```bash
python3 .claude/skills/preview/scripts/frames.py dist/preview/act-pixelguy-drop-in.webp <scratchpad>/frames.png            # 12 moments
python3 .claude/skills/preview/scripts/frames.py dist/preview/act-pixelguy-drop-in.webp <scratchpad>/frame.png 5600        # one, full size
```

Without times it shows 12 moments, evenly from the first frame to the last, four in a row; with several, the frame at each
in the order given. It prints the times of each row.

Large sheets get scaled down when you read them. For detail, crop first and read the crop, e.g. the fifth act row:

```bash
python3 -c "from PIL import Image; Image.open('dist/preview/screensaver-acts.png').crop((0, 600, 1920, 750)).save('<scratchpad>/row.png')"
```

What to check, in every picture you read:

- nothing is clipped at the cell edges;
- accents (hearts, notes, steam, bulb…) are whole and clear of the roof;
- the house stands on a prop such as the skateboard, never sunk into it;
- an act is at rest in its first and last frame (the sheet's columns lie inside the act, so use the frames);
- colours are readable on both day and night skies.

Done when every picture the change touches passes all five.

## Show the owner

Once you have looked at a new or changed picture yourself and fixed what you saw, open it on the owner's screen:

```bash
python3 .claude/skills/preview/scripts/show.py dist/preview/act-pixelguy-drop-in.webp
```

- Pass everything the owner should judge in one call, and make it the last call of the turn: a hook
  (`.claude/hooks/stop-at-preview.sh`) then ends the turn. Before it, do "Afterwards" and write the "Report". Go on
  only with the owner's answer.
- For an act, show the `--act` animation. For new sprites or drawings, show them before anything is built on them.
- Without a display (a cloud session, SSH) it only names the files, and the turn ends all the same.
- **A subagent never runs `show.py`.** It reports the absolute paths to the main session, which shows them.
- A compare run that proves nothing changed needs no stop.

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
  third, twice for the red third) and read it. Map the y range to a row with the table above. A step of one level in
  one channel counts. Instead of an area it may say `size changed from WxH to WxH`, or `the same pixels` when only
  the file's bytes differ.
- Differing frame ranges per folder, and frames only in one side (an act got longer or shorter).

The sheets show eight moments of each act. For a change that should leave the acts alone, compare every frame of them as
well:

```bash
python3 .claude/skills/preview/scripts/compare.py --acts            # or --acts HEAD~1, or any ref
```

It renders each act of both sides as `--act` does, 1280×800 every 40 ms, and touches neither `dist/preview/` nor the
checked-in images, nor the images of a comparison of the sheets, so both can run at once. It takes 2 minutes with 16
processor threads and longer with fewer, and up to 0.7 GB in the temp folder. Bash stops a command after 2 minutes by
default, so run it in the background or with a timeout of 10 minutes. It prints:

- `Compared 28 acts, … 0 differ`: no act changed.
- Each differing act with the number of its differing frames, the time of the first and the last in ms, and one image in
  `dist/preview-diff-acts/`, as above, of the middle one, with its time and the changed area. An act of another length
  counts as differing, with the number of frames on both sides; if the frames that both have are equal, it gets no times
  and no image.
- Acts on one side only: a renamed act is in both lists.

For a change that shows only in some weather, at night or in a season, name it; the options are those of `render_preview.py`:

```bash
python3 .claude/skills/preview/scripts/compare.py --acts --weather snow --night     # and a BASE_REF, if any
python3 .claude/skills/preview/scripts/compare.py --acts --date 10-27
```

In rain or snow it takes 3 minutes instead of 2, and up to 1.3 GB in the temp folder. `Played on neither side: HAPPY`
names the acts that do not play in this weather, which are not counted. The script refuses a base that does not
know an option, and names that option.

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
two per sheet, and name any problem left with its row and column.
