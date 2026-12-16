#!/usr/bin/env python3
"""Render the skin off the kiosk: contact sheet, animated GIF, the skin picker thumbnail, the plugin icon and the screensaver."""
import argparse
import os
from pathlib import Path
import shutil
import subprocess
import tempfile

ROOT = Path(__file__).resolve().parents[1]
parser = argparse.ArgumentParser(description=__doc__)
parser.add_argument('--out', default=str(ROOT / 'dist/preview'), help='Folder for the sheet, frames and GIF')
args = parser.parse_args()
out = Path(args.out).resolve()
out.mkdir(parents=True, exist_ok=True)
java_home = os.environ.get('JAVA_HOME')
def tool(name):
    return str(Path(java_home) / 'bin' / name) if java_home else name
base = ROOT / 'src/io/github/thomasschulze/haeuschen'
# The animation and drawing code have no Android dependency, so plain Java renders them.
sources = [*sorted((base / 'animation').rglob('*.java')), *sorted((base / 'render').rglob('*.java')), *sorted((ROOT / 'tools/preview').rglob('*.java'))]
with tempfile.TemporaryDirectory(prefix='haeuschen-preview-') as classes:
    subprocess.run([tool('javac'), '-encoding', 'UTF-8', '-d', classes, *map(str, sources)], check=True)
    frames = out / 'frames'
    shutil.rmtree(frames, ignore_errors=True)
    shutil.rmtree(out / 'screensaver-frames', ignore_errors=True)
    shutil.rmtree(out / 'new-acts-frames', ignore_errors=True)
    subprocess.run([tool('java'), '-Djava.awt.headless=true', '-cp', classes, 'io.github.thomasschulze.haeuschen.preview.RenderPreview', str(out), str(ROOT / 'assets')], check=True)

from PIL import Image  # noqa: E402  Pillow is needed only for WebP and GIF.

Image.open(out / 'voice-skin.png').convert('RGB').save(ROOT / 'assets/voice-skin.webp', 'WEBP', quality=88, method=6)
images = [Image.open(path).convert('RGB').quantize(colors=64, method=Image.Quantize.MEDIANCUT) for path in sorted(frames.glob('f*.png'))]
images[0].save(out / 'haeuschen.gif', save_all=True, append_images=images[1:], duration=40, loop=0, optimize=True)
# The screensaver's picture is for the README only, so it stays out of assets/, which goes into the package.
(ROOT / 'docs').mkdir(exist_ok=True)
Image.open(out / 'screensaver.png').convert('RGB').save(ROOT / 'docs/screensaver.webp', 'WEBP', quality=88, method=6)
night = [Image.open(path).convert('RGB').quantize(colors=64, method=Image.Quantize.MEDIANCUT) for path in sorted((out / 'screensaver-frames').glob('f*.png'))]
night[0].save(out / 'screensaver.gif', save_all=True, append_images=night[1:], duration=40, loop=0, optimize=True)
newest = [Image.open(path).convert('RGB').quantize(colors=64, method=Image.Quantize.MEDIANCUT) for path in sorted((out / 'new-acts-frames').glob('f*.png'))]
newest[0].save(out / 'new-acts.gif', save_all=True, append_images=newest[1:], duration=40, loop=0, optimize=True)
print(f'Sheet: {out / "haeuschen-sheet.png"}\nGIF: {out / "haeuschen.gif"}\nThumbnail: {ROOT / "assets/voice-skin.webp"}\nIcon: {ROOT / "assets/icon.png"}')
print(f'Screensaver: {ROOT / "docs/screensaver.webp"}\nScreensaver GIF: {out / "screensaver.gif"}\nScreensaver acts: {out / "screensaver-acts.png"}\nScreensaver weather: {out / "screensaver-weather.png"}\nNew acts GIF: {out / "new-acts.gif"}')
