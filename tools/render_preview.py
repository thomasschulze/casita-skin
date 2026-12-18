#!/usr/bin/env python3
"""Render the skin off the kiosk: contact sheet, animated GIF, the skin picker thumbnail, the plugin icon and the screensaver."""
import argparse
from pathlib import Path
import shutil
import subprocess
import tempfile

from android_sdk import java_tool as tool

ROOT = Path(__file__).resolve().parents[1]
parser = argparse.ArgumentParser(description=__doc__)
parser.add_argument('--out', default=str(ROOT / 'dist/preview'), help='Folder for the sheet, frames and GIF')
args = parser.parse_args()
out = Path(args.out).resolve()
out.mkdir(parents=True, exist_ok=True)
base = ROOT / 'src/io/github/thomasschulze/casita'
# The animation and drawing code have no Android dependency, so plain Java renders them.
sources = [*sorted((base / 'animation').rglob('*.java')), *sorted((base / 'render').rglob('*.java')), *sorted((ROOT / 'tools/preview').rglob('*.java'))]
with tempfile.TemporaryDirectory(prefix='casita-preview-') as classes:
    subprocess.run([tool('javac'), '-encoding', 'UTF-8', '--release', '8', '-d', classes, *map(str, sources)], check=True)
    frames = out / 'frames'
    shutil.rmtree(frames, ignore_errors=True)
    shutil.rmtree(out / 'screensaver-frames', ignore_errors=True)
    shutil.rmtree(out / 'new-acts-frames', ignore_errors=True)
    shutil.rmtree(out / 'sun-day-frames', ignore_errors=True)
    shutil.rmtree(out / 'readme-show-frames', ignore_errors=True)
    shutil.rmtree(out / 'solid-spin-frames', ignore_errors=True)
    shutil.rmtree(out / 'readme-solid-frames', ignore_errors=True)
    subprocess.run([tool('java'), '-Djava.awt.headless=true', '-cp', classes, 'io.github.thomasschulze.casita.preview.RenderPreview', str(out), str(ROOT / 'assets')], check=True)

from PIL import Image  # noqa: E402  Pillow is needed only for WebP and GIF.

Image.open(out / 'skin.png').convert('RGB').save(ROOT / 'assets/skin.webp', 'WEBP', quality=88, method=6)


def gif(frame_folder, target):
    """Joins the numbered frames in {frame_folder} into a looping 25 fps GIF of 64 colours."""
    images = [Image.open(path).convert('RGB').quantize(colors=64, method=Image.Quantize.MEDIANCUT) for path in sorted(frame_folder.glob('f*.png'))]
    images[0].save(target, save_all=True, append_images=images[1:], duration=40, loop=0, optimize=True)


gif(frames, out / 'casita.gif')
# The README's GIFs are for that page only, so they stay out of assets/, which goes into the package.
(ROOT / 'docs').mkdir(exist_ok=True)
shutil.copyfile(out / 'casita.gif', ROOT / 'docs/casita.gif')
gif(out / 'readme-show-frames', ROOT / 'docs/screensaver.gif')
gif(out / 'readme-solid-frames', ROOT / 'docs/solid.gif')
gif(out / 'screensaver-frames', out / 'screensaver.gif')
gif(out / 'new-acts-frames', out / 'new-acts.gif')
gif(out / 'sun-day-frames', out / 'sun-day.gif')
gif(out / 'solid-spin-frames', out / 'solid-spin.gif')
print(f'Sheet: {out / "casita-sheet.png"}\nGIF: {out / "casita.gif"}\nThumbnail: {ROOT / "assets/skin.webp"}\nIcon: {ROOT / "assets/icon.png"}')
print(f'README GIFs: {ROOT / "docs/casita.gif"}, {ROOT / "docs/screensaver.gif"}, {ROOT / "docs/solid.gif"}\nScreensaver GIF: {out / "screensaver.gif"}\nScreensaver acts: {out / "screensaver-acts.png"}\nScreensaver weather: {out / "screensaver-weather.png"}\nNew acts GIF: {out / "new-acts.gif"}\nSun states: {out / "screensaver-sun.png"}\nA day of the sun: {out / "sun-day.gif"}')
print(f'Solid look: {out / "solid-casita-sheet.png"}, {out / "solid-docked.png"}, {out / "solid-screensaver-acts.png"}, {out / "solid-spin.gif"}')
