#!/usr/bin/env python3
"""Render the previews of a base ref and of the working tree, and say which pictures differ.

Usage: python3 .claude/skills/preview/scripts/compare.py [BASE_REF]   (default: where the branch left origin/main)

The base is rendered in a temporary git worktree, the working tree into dist/preview/ as usual. Every PNG is
compared byte for byte (rendering is deterministic, so equal code gives equal bytes). For each differing sheet, a
side-by-side image (before | after | differences in red) goes to dist/preview-diff/. Needs a JDK and Pillow.
"""
import argparse
from concurrent.futures import ThreadPoolExecutor
import functools
from pathlib import Path
import shutil
import subprocess
import sys
import tempfile

from PIL import Image, ImageChops

ROOT = Path(__file__).resolve().parents[4]


def merge_base(root):
    """The commit where {root}'s branch left origin/main, so what others merged since is no difference."""
    result = subprocess.run(['git', 'merge-base', 'origin/main', 'HEAD'], cwd=root, capture_output=True, text=True)
    if result.returncode:
        sys.exit(f'No common commit of origin/main and HEAD is known here. Name a BASE_REF, or fetch the history with '
                 f'`git fetch --unshallow origin`.\n{result.stderr}'.rstrip())
    return result.stdout.strip()


def render(root, out):
    """Runs {root}'s own preview script into {out}; the Java noise goes away, errors stay."""
    result = subprocess.run([sys.executable, str(root / 'tools/render_preview.py'), '--out', str(out)],
                            cwd=root, capture_output=True, text=True, errors='replace')  # javac may not speak UTF-8
    if result.returncode:
        sys.exit(f'render_preview.py failed in {root}:\n{result.stdout}{result.stderr}')


def pngs(folder):
    return {path.relative_to(folder): path for path in folder.rglob('*.png')}


def side_by_side(before, after, target):
    """Writes before | after | changes in red to {target}; returns where they differ, in words."""
    a, b = Image.open(before).convert('RGBA'), Image.open(after).convert('RGBA')
    if a.size != b.size:
        canvas = Image.new('RGB', (a.width + b.width, max(a.height, b.height)), 'white')
        canvas.paste(a.convert('RGB'), (0, 0))
        canvas.paste(b.convert('RGB'), (a.width, 0))
        canvas.save(target)
        return f'size changed from {a.width}x{a.height} to {b.width}x{b.height}'
    # The largest step in any channel, alpha included, so one step of one color still counts.
    mask = functools.reduce(ImageChops.lighter, ImageChops.difference(a, b).split()).point(lambda v: 255 if v else 0)
    a, b = a.convert('RGB'), b.convert('RGB')
    diff = Image.composite(Image.new('RGB', a.size, (255, 0, 0)), a.point(lambda v: v // 3), mask)
    canvas = Image.new('RGB', (a.width * 3, a.height))
    for i, image in enumerate((a, b, diff)):
        canvas.paste(image, (a.width * i, 0))
    canvas.save(target)
    box = mask.getbbox()
    return f'x {box[0]}-{box[2]}, y {box[1]}-{box[3]}' if box else 'the same pixels'


def main():
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument('base_ref', nargs='?', metavar='BASE_REF', help='the commit to compare with')
    base_ref = parser.parse_args().base_ref or merge_base(ROOT)
    base_commit = subprocess.run(['git', 'log', '-1', '--format=%h %s', base_ref, '--'], cwd=ROOT, check=True,
                                 capture_output=True, text=True).stdout.strip()
    print(f'Base: {base_commit}')
    with tempfile.TemporaryDirectory(prefix='casita-compare-') as scratch:
        worktree, base_out, new_out = Path(scratch) / 'base', Path(scratch) / 'base-out', ROOT / 'dist/preview'
        subprocess.run(['git', 'worktree', 'add', '--quiet', '--detach', str(worktree), base_ref], cwd=ROOT, check=True)
        try:
            # Each render has its own sources and its own folder, so both run at once.
            with ThreadPoolExecutor(max_workers=2) as pool:
                list(pool.map(render, (worktree, ROOT), (base_out, new_out)))
        finally:
            subprocess.run(['git', 'worktree', 'remove', '--force', str(worktree)], cwd=ROOT, check=True)

        before, after = pngs(base_out), pngs(new_out)
        differing = sorted(p for p in before.keys() & after.keys() if before[p].read_bytes() != after[p].read_bytes())
        only_base, only_new = sorted(before.keys() - after.keys()), sorted(after.keys() - before.keys())
        print(f'Compared {len(before.keys() & after.keys())} PNGs against the base: {len(differing)} differ.')

        diff_dir = ROOT / 'dist/preview-diff'
        shutil.rmtree(diff_dir, ignore_errors=True)
        sheets = [p for p in differing if len(p.parts) == 1]
        if sheets:
            diff_dir.mkdir(parents=True)
            print('Differing sheets (before | after | changes in red), with the changed area in sheet pixels:')
            for sheet in sheets:
                where = side_by_side(before[sheet], after[sheet], diff_dir / sheet.name)
                print(f'  {diff_dir / sheet.name}  ({where})')
        frames = {}
        for path in differing:
            if len(path.parts) > 1:
                frames.setdefault(path.parts[0], []).append(path.name)
        for folder, names in sorted(frames.items()):
            print(f'Differing frames in {folder}/: {len(names)}, from {names[0]} to {names[-1]}')
        for label, paths in (('Only in the base', only_base), ('Only in the working tree', only_new)):
            by_folder = {}
            for path in paths:
                by_folder.setdefault(str(path.parent), []).append(path.name)
            for folder, names in sorted(by_folder.items()):
                print(f'{label}: {len(names)} in {folder}/, from {names[0]} to {names[-1]}')


if __name__ == '__main__':
    main()
