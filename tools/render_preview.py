#!/usr/bin/env python3
"""Render the skin off the kiosk: contact sheet, animations, the skin picker thumbnail, the plugin icon and the screensaver.

With --act NAME it renders that act alone, into act-<name>.webp, and leaves assets/, docs/ and the other pictures as they are.
--weather, --night and --date change what it plays in, and --at takes single frames of it as PNGs; the names of the files say so.
"""
import argparse
from pathlib import Path
import shutil
import signal
import subprocess
import sys
import tempfile

from android_sdk import java_tool as tool
from javac import compile_java
from preview_webp import FRAME_MS, write_webp

ROOT = Path(__file__).resolve().parents[1]
parser = argparse.ArgumentParser(description=__doc__)
parser.add_argument('--out', default=str(ROOT / 'dist/preview'), help='Folder for the sheets, frames and animations')
parser.add_argument('--act', metavar='NAME', help='Render only this act, a constant of the Act enum in any case, at 1280x800')
parser.add_argument('--weather', metavar='NAME', help='The weather of the act, a constant of the Weather enum in any case; none by default, or for an act that shows a mood the first that brings it')
parser.add_argument('--night', action='store_true', help='Render the act at night; by default only one that needs the night sky, or any in CLEAR_NIGHT')
parser.add_argument('--date', metavar='MM-DD', help='Render the act in the season of this day in the north; in no season by default')
parser.add_argument('--at', metavar='MS', nargs='+', type=int, action='extend', help='Write only the frames shown at these times, in ms from the start of the animation')
args = parser.parse_args()
if not args.act and (args.weather is not None or args.night or args.date is not None or args.at):
    parser.error('--weather, --night, --date and --at need --act')
out = Path(args.out).resolve()
out.mkdir(parents=True, exist_ok=True)


def animation(frame_folder, target):
    """Joins the numbered frames in {frame_folder} into a looping animated WebP."""
    from PIL import Image  # Pillow is needed only for WebP.
    write_webp([Image.open(path).convert('RGB') for path in sorted(frame_folder.glob('f*.png'))], target)


base = ROOT / 'src/io/github/thomasschulze/casita'
# The animation and drawing code have no Android dependency, so plain Java renders them.
sources = [*sorted((base / 'animation').rglob('*.java')), *sorted((base / 'render').rglob('*.java')), *sorted((ROOT / 'tools/preview').rglob('*.java'))]
# A time limit ends the script by SIGTERM. As an exception it still clears the classes and the frames away.
signal.signal(signal.SIGTERM, lambda *_: sys.exit(143))
with tempfile.TemporaryDirectory(prefix='casita-preview-') as classes:
    compile_java(sources, classes)
    java = [tool('java'), '-Djava.awt.headless=true', '-cp', classes, 'io.github.thomasschulze.casita.preview.RenderPreview']
    if args.act:
        act_frames = Path(classes) / 'act-frames'
        command, name = [*java, '--act', args.act, str(act_frames)], f'act-{args.act}'
        if args.weather is not None:
            command += ['--weather', args.weather]
            name += f'-{args.weather}'
        if args.night:
            command.append('--night')
            name += '-night'
        if args.date is not None:
            command += ['--date', args.date]
            name += f'-{args.date}'
        if args.at:
            command += ['--at', *map(str, args.at)]
        if subprocess.run(command).returncode:
            raise SystemExit(1)
        name = name.lower().replace('_', '-')
        if args.at:
            for frame in sorted(act_frames.glob('f*.png')):
                target = out / f'{name}-{int(frame.stem[1:]) * FRAME_MS}ms.png'
                shutil.copyfile(frame, target)
                print(f'Act frame: {target}')
            raise SystemExit
        target = out / f'{name}.webp'
        animation(act_frames, target)
        print(f'Act animation: {target}')
        raise SystemExit
    frames = out / 'frames'
    for folder in ('frames', 'screensaver-frames', 'new-acts-frames', 'sun-day-frames', 'readme-acts'):
        shutil.rmtree(out / folder, ignore_errors=True)
    subprocess.run([*java, str(out), str(ROOT / 'assets')], check=True)

from PIL import Image  # noqa: E402  Pillow is needed only for WebP.

Image.open(out / 'skin.png').convert('RGB').save(ROOT / 'assets/skin.webp', 'WEBP', quality=88, method=6)
animation(frames, out / 'casita.webp')
# The README's animations are for that page only, so they stay out of assets/, which goes into the package.
(ROOT / 'docs').mkdir(exist_ok=True)
shutil.copyfile(out / 'casita.webp', ROOT / 'docs/casita.webp')
readme_acts = []
for folder in sorted((out / 'readme-acts').iterdir()):
    readme_acts.append(ROOT / 'docs' / f'{folder.name}.webp')
    animation(folder, readme_acts[-1])
animation(out / 'screensaver-frames', out / 'screensaver.webp')
animation(out / 'new-acts-frames', out / 'new-acts.webp')
animation(out / 'sun-day-frames', out / 'sun-day.webp')
print(f'Sheet: {out / "casita-sheet.png"}\nAnimation: {out / "casita.webp"}\nThumbnail: {ROOT / "assets/skin.webp"}\nIcon: {ROOT / "assets/icon.png"}')
print(f'README animations: {", ".join(str(path) for path in [ROOT / "docs/casita.webp", *readme_acts])}\nScreensaver animation: {out / "screensaver.webp"}\nScreensaver acts: {out / "screensaver-acts.png"}\nScreensaver weather: {out / "screensaver-weather.png"}\nNew acts animation: {out / "new-acts.webp"}\nMoon phases: {out / "screensaver-moon.png"}\nSun states: {out / "screensaver-sun.png"}\nA day of the sun: {out / "sun-day.webp"}')
