#!/usr/bin/env python3
"""Render the skin off the kiosk: contact sheet, animations, the skin picker thumbnail, the plugin icon and the screensaver."""
import argparse
from pathlib import Path
import shutil
import subprocess
import tempfile

from android_sdk import java_tool as tool
from javac import compile_java

ROOT = Path(__file__).resolve().parents[1]
parser = argparse.ArgumentParser(description=__doc__)
parser.add_argument('--out', default=str(ROOT / 'dist/preview'), help='Folder for the sheets, frames and animations')
args = parser.parse_args()
out = Path(args.out).resolve()
out.mkdir(parents=True, exist_ok=True)
base = ROOT / 'src/io/github/thomasschulze/casita'
# The animation and drawing code have no Android dependency, so plain Java renders them.
sources = [*sorted((base / 'animation').rglob('*.java')), *sorted((base / 'render').rglob('*.java')), *sorted((ROOT / 'tools/preview').rglob('*.java'))]
with tempfile.TemporaryDirectory(prefix='casita-preview-') as classes:
    compile_java(sources, classes)
    frames = out / 'frames'
    shutil.rmtree(frames, ignore_errors=True)
    shutil.rmtree(out / 'screensaver-frames', ignore_errors=True)
    shutil.rmtree(out / 'new-acts-frames', ignore_errors=True)
    shutil.rmtree(out / 'sun-day-frames', ignore_errors=True)
    shutil.rmtree(out / 'readme-acts', ignore_errors=True)
    subprocess.run([tool('java'), '-Djava.awt.headless=true', '-cp', classes, 'io.github.thomasschulze.casita.preview.RenderPreview', str(out), str(ROOT / 'assets')], check=True)

from PIL import Image  # noqa: E402  Pillow is needed only for WebP.
from preview_webp import write_webp  # noqa: E402

Image.open(out / 'skin.png').convert('RGB').save(ROOT / 'assets/skin.webp', 'WEBP', quality=88, method=6)


def animation(frame_folder, target):
    """Joins the numbered frames in {frame_folder} into a looping animated WebP."""
    write_webp([Image.open(path).convert('RGB') for path in sorted(frame_folder.glob('f*.png'))], target)


animation(frames, out / 'casita.webp')
# The README's animations are for that page only, so they stay out of assets/, which goes into the package.
(ROOT / 'docs').mkdir(exist_ok=True)
shutil.copyfile(out / 'casita.webp', ROOT / 'docs/casita.webp')
# RenderPreview names each README act's folder for its animation.
readme_acts = [ROOT / 'docs' / f'{folder.name}.webp' for folder in sorted((out / 'readme-acts').iterdir())]
for target in readme_acts:
    animation(out / 'readme-acts' / target.stem, target)
animation(out / 'screensaver-frames', out / 'screensaver.webp')
animation(out / 'new-acts-frames', out / 'new-acts.webp')
animation(out / 'sun-day-frames', out / 'sun-day.webp')
print(f'Sheet: {out / "casita-sheet.png"}\nAnimation: {out / "casita.webp"}\nThumbnail: {ROOT / "assets/skin.webp"}\nIcon: {ROOT / "assets/icon.png"}')
print(f'README animations: {", ".join(str(path) for path in [ROOT / "docs/casita.webp", *readme_acts])}\nScreensaver animation: {out / "screensaver.webp"}\nScreensaver acts: {out / "screensaver-acts.png"}\nScreensaver weather: {out / "screensaver-weather.png"}\nNew acts animation: {out / "new-acts.webp"}\nMoon phases: {out / "screensaver-moon.png"}\nSun states: {out / "screensaver-sun.png"}\nA day of the sun: {out / "sun-day.webp"}')
