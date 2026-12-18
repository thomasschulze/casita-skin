---
name: preview
description: Render Casita without a device and look at it, or prove a change left every picture identical. Use after any change under animation/ or render/ (an act, a gesture, a weather, colours), for a refactor that must not change pixels, or when asked to show how the voice skin or the screensaver looks.
argument-hint: "[compare [BASE_REF]]"
---

# Preview Casita

Request: $ARGUMENTS

Rendering runs on plain Java2D (`tools/render_preview.py`, about 15 s), needs no Android SDK, only a JDK and Pillow.
It is **deterministic**: the same code gives the same bytes. So an unchanged picture means unchanged drawing, and a
checked-in image that changes means the look really changed.

## Pick the mode

- **Look** (a new act, a visual fix, "how does it look"): render, then read the sheets that matter.
- **Compare** (a refactor, a performance change, "nothing should change", or to see exactly what a visual change did):
  render the base and the working tree and diff every PNG. With `compare` in the arguments, or whenever the work is
  supposed to leave the picture alone, use this mode.

## Look

```bash
python3 tools/render_preview.py
```

Then read only what the change touches. All under `dist/preview/`:

| File | What it shows |
| --- | --- |
| `casita-sheet.png` (1600×1000) | Voice skin. Rows: IDLE, LISTENING, THINKING, SPEAKING, SLEEPING, on light and dark backdrops in turn; 8 moments 150 ms apart. 200 px cells. |
| `screensaver-acts.png` (1920×2400) | One row per act in `Trick` order, then a last row for the night rest; 8 moments spread over each act. 240×150 px cells, so row *n* (from 0) is y = 150·n to 150·n+150. |
| `screensaver-weather.png` (960×1800) | Rows: SUNNY, SNOW, RAIN, STORM, CLOUDY, FOG, PARTLY_CLOUDY, POURING, HAIL, SLEET, WINDY, CLEAR_NIGHT. Columns: day resting, day at its best moment, night resting, night at its best. 240×150 px cells. |
| `screensaver-sky.png` (1920×780) | Sun and moon through one of their random moments, 8 frames 0.5 s apart. Rows: day and night at 240×150, then day and night at 150×240 (portrait, left part of each 240 px column). |
| `screensaver-sun.png` (2400×540) | The sky through the sun's states, the house resting. Columns: −20° rising (night), −9° (nautical dawn), −4° (civil dawn), 0° (sunrise), 6°, 20°, 55° (noon), 1° setting (sunset), −4° (dusk), −14° (night). Rows: clear at 240×150, clear at 150×240 (portrait, left part of each 240 px column), partly cloudy at 240×150. |
| `sun-day-frames/` → `sun-day.gif` | A whole day in 10 s, 250 frames at 320×200: midnight, sunrise, noon at 55°, sunset, midnight at −25°. |
| `screensaver.png`, `skin.png` | 640×400 stills: the wink under the stars; the full-screen look while it answers. |
| `new-acts-frames/` | Every frame of the one act `RenderPreview.writeNewActsFrames` names (the latest act). |
| `screensaver-frames/`, `frames/` | 900 frames of several acts with short rests; a whole voice turn. |
| `solid-casita-sheet.png` (1600×1000) | The solid look (ADR 0001, the **3D look** setting): the voice skin's rows as in `casita-sheet.png`. |
| `solid-docked.png` (896×560) | The solid look on the docked skin's card, same rows at 112 px, the size where a face must still read. |
| `solid-screensaver-acts.png` (1920×2400) | The solid look through every act, laid out as `screensaver-acts.png`. |
| `solid-spin-frames/` → `solid-spin.gif` | The moonwalk, then the kickflip, by day, solid, every 40 ms at 480×300: the spins show the side and back walls, the legs and shoes turn and tip, the board rolls over. |
| `readme-solid-frames/` → `docs/solid.gif` | The README's GIF of the 3D look: the kickflip by day, solid, every 40 ms at 400×250. |

Large sheets get scaled down when you read them. For detail, crop first and read the crop, e.g. the fifth act row:

```bash
python3 -c "from PIL import Image; Image.open('dist/preview/screensaver-acts.png').crop((0, 600, 1920, 750)).save('<scratchpad>/row.png')"
```

(Put the session's scratchpad path in place of `<scratchpad>`.) What to check: nothing clipped at the cell edges, accents
(hearts, notes, steam, bulb…) above the roof and not cut off, the house never sinking into a prop such as the
skateboard, the first and last column of an act at rest, colours readable on both day and night skies.

## Compare

```bash
git fetch origin main
python3 .claude/skills/preview/scripts/compare.py            # against origin/main
python3 .claude/skills/preview/scripts/compare.py HEAD~1     # or any ref
```

It renders the base in a temporary git worktree and the working tree into `dist/preview/`, compares every PNG (about 1300)
byte for byte, and prints:

- `0 differ`: the drawing is unchanged. Say so, with the base commit it names.
- Each differing sheet with the changed area in sheet pixels, and a side-by-side image in `dist/preview-diff/`
  (before | after | changes in red). Crop to that area (on the diff image, add the sheet width to x for the "after"
  third, twice for the red third) and read it. Map the y range to a row with the table above.
- Differing frame ranges per folder, and frames only in one side (an act got longer or shorter).

Default base is `origin/main`, not `main`: in cloud sessions the local `main` branch is often far behind.

## Afterwards

Rendering rewrites five checked-in files: `assets/skin.webp`, `assets/icon.png`, `docs/casita.gif`, `docs/screensaver.gif`, `docs/solid.gif`.
Check `git status`:

- They stay unchanged when the pictures they show did not change. Nothing to do.
- If one changed and the change was meant to alter that picture (a new look for the voice turn, the moonwalk, the thumbnail
  or the icon), commit it with the change.
- Otherwise restore it: `git checkout -- assets/skin.webp assets/icon.png docs/casita.gif docs/screensaver.gif docs/solid.gif`.

`dist/` is ignored by git; leave it.

Report what you looked at and what you saw, in a sentence or two per sheet, and name any problem with its row and
column. If something looks wrong, fix it and render again before calling the work done.
