# The pictures of a full render

`python3 tools/render_preview.py` writes them to `dist/preview/`. This is the one place that says what each shows: change its
row together with `RenderPreview.java` or `render_preview.py`. `tools/test_render_preview.py` checks that every file has a
row, not what the row says.

| File | What it shows |
| --- | --- |
| `casita-sheet.png` (1600×1000) | Voice skin. Rows: IDLE, LISTENING, THINKING, SPEAKING, SLEEPING, on light and dark backdrops in turn; 8 moments 150 ms apart. 200 px cells. |
| `voice-light.png` (2400×1350) | The voice skin's light through the day, the house at rest. Columns: the sun's states as in `screensaver-sun.png`. Rows: the default blue on the dark backdrop, on the light one, and docked (dark card left, light card right); the same three for a red (from y = 450) and a yellow (from y = 900). 240×150 px cells. |
| `screensaver-acts.png` (1920 × 150·(acts + 1)) | One row per act in the order of the `Act` enum, then a last row for the night rest; 8 moments spread over each act. 240×150 px cells, so row *n* (from 0) is y = 150·n to 150·n+150. |
| `screensaver-weather.png` (960×1800) | Rows: SUNNY, SNOW, RAIN, STORM, CLOUDY, FOG, PARTLY_CLOUDY, POURING, HAIL, SLEET, WINDY, CLEAR_NIGHT. Columns: day in a pause, day at its best moment, night in a pause, night at its best: a hop of the happy act, the tear of the sad one, the flinch at lightning, or else a dance. 240×150 px cells. |
| `screensaver-weather-hours.png` (1200×2880) | The same rows, the house in a pause, through the hours and the portrait screen the weather sheet leaves out. Columns: sunset (1°, setting) and dusk (−5°) at 240×150, then day, sunset and night at 150×240 (portrait, left part of each 240 px column). Rows 240 px high, so row *n* (from 0) is y = 240·n. |
| `screensaver-sky.png` (1920×780) | Sun and moon through one of their random moments, 8 frames 0.5 s apart. Rows: day and night at 240×150, then day and night at 150×240 (portrait, left part of each 240 px column). |
| `screensaver-moon.png` (1920×960) | The moon through a month, 240 px around it at the size a 1280×800 screen shows it. Columns: 0° (new, a thin crescent), 45°, 90° (first quarter), 135°, 180° (full), 225°, 270° (last quarter), 315°. Rows, 240 px each: from the north, from the south, then from the north in fog and at dusk (−4°), when it is faint. Every other sheet has a waning crescent, a third lit. |
| `screensaver-sun.png` (2400×540) | The sky through the sun's states, the house in a pause. Columns: −20° rising (night), −9° (nautical dawn), −4° (civil dawn), 0° (sunrise), 6°, 20°, 55° (noon), 1° setting (sunset), −4° (dusk), −14° (night). Rows: clear at 240×150, clear at 150×240 (portrait, left part of each 240 px column), partly cloudy at 240×150. |
| `screensaver-seasons.png` (1920×990) | The year in the north, the only sheet with a date. Columns: 25 April, 1 June, 19 July, 21 September, 27 October, 1 December, 20 January, 15 March, so each season in full is followed by the middle of the passing to the next. Rows: a calm, clear day with the lone leaf, a windy day, a windy sunset, a clear night with the lone leaf and a windy night at 240×150, then the windy day at 150×240 (portrait, left part of each 240 px column). |
| `sun-day-frames/` → `sun-day.webp` | A whole day in 10 s, 250 frames at 320×200: midnight, sunrise, noon at 55°, sunset, midnight at −25°. |
| `screensaver.png`, `skin.png` | 640×400 stills: the wink under the stars; the full-screen look while it answers, which becomes `assets/skin.webp`. |
| `new-acts-frames/` → `new-acts.webp` | Every 40 ms of the newest act, the last in the `Act` enum. |
| `screensaver-frames/` → `screensaver.webp`, `frames/` → `casita.webp` | Several acts with short pauses; a whole voice turn, the house centred, for the README as `docs/casita.webp`. |
| `readme-acts/<animation name>/` | At 320×200, each for the README and the screensaver page as `docs/<animation name>.webp`: the kickflip in snow by day, Pixelguy at sunset, the dance party in a night storm with lightning, the shooting star on a clear night. |
