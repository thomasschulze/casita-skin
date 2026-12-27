#!/usr/bin/env python3
"""Render the previews of a base ref and of the working tree, and say which pictures differ.

Usage: python3 .claude/skills/preview/scripts/compare.py [--acts [OPTIONS]] [BASE_REF]

The default base is where the branch left origin/main.

The base is rendered in a temporary git worktree, the working tree into dist/preview/ as usual. Every PNG is
compared byte for byte (rendering is deterministic, so equal code gives equal bytes). For each differing sheet, a
side-by-side image (before | after | differences in red) goes to dist/preview-diff/. Needs a JDK and Pillow.

With --acts it compares every frame of every act instead, as render_preview.py --act draws them, and leaves
dist/preview/, assets/ and docs/ alone. For each act with differing frames, one such image goes to
dist/preview-diff-acts/; an act that only got longer or shorter has none. Neither mode deletes the images of the other.
The options for how the acts are drawn are passed on to both sides, so the base must know them. Each set of them has a folder of
its own in dist/preview-diff-acts/, named after it, whose images only the next run with the same options replaces. An act that
does not play in the weather or under the sun is named and not counted.
"""
import argparse
from concurrent.futures import ThreadPoolExecutor
import contextlib
import functools
import os
from pathlib import Path
import re
import shutil
import signal
import subprocess
import sys
import tempfile

from PIL import Image, ImageChops

ROOT = Path(__file__).resolve().parents[4]
sys.path.append(str(ROOT / 'tools'))
from android_sdk import java_tool  # noqa: E402  They lie in tools/.
from javac import compile_java  # noqa: E402
from preview_act import add_look_options, look_of  # noqa: E402
from preview_webp import FRAME_MS  # noqa: E402

CODE = 'src/io/github/thomasschulze/casita'
# RenderPreview's exit code for an act that does not play in the weather or under the sun asked for.
DOES_NOT_PLAY = 2
# A single frame that render_preview.py --act --at leaves beside the sheets, of which none is named like this.
SINGLE_FRAME = re.compile(r'act-.+-\d+ms\.png')


def merge_base(root):
    """The commit where {root}'s branch left origin/main, so what others merged since is no difference."""
    result = subprocess.run(['git', 'merge-base', 'origin/main', 'HEAD'], cwd=root, capture_output=True, text=True)
    if result.returncode == 0:
        return result.stdout.strip()

    def git(*arguments):
        return subprocess.run(['git', *arguments], cwd=root, capture_output=True, text=True).stdout.strip()
    # A clone of one branch has no origin/main, a shallow one no older commits, and `clone --depth 1` has neither.
    unshallow = ' --unshallow' if git('rev-parse', '--is-shallow-repository') == 'true' else ''
    main_too = '' if git('rev-parse', '--verify', '--quiet', 'origin/main') else ' main:refs/remotes/origin/main'
    fetch = f', or fetch what is missing with `git fetch{unshallow} origin{main_too}`' if unshallow or main_too else ''
    sys.exit(f'No common commit of origin/main and HEAD is known here. Name a BASE_REF{fetch}.\n{result.stderr}'.rstrip())


@contextlib.contextmanager
def worktree_of(ref, folder):
    """A temporary git worktree of {ref} at {folder}."""
    subprocess.run(['git', 'worktree', 'add', '--quiet', '--detach', str(folder), ref], cwd=ROOT, check=True)
    try:
        yield folder
    finally:
        subprocess.run(['git', 'worktree', 'remove', '--force', str(folder)], cwd=ROOT, check=True)


def render(root, out):
    """Runs {root}'s own preview script into {out}; the Java noise goes away, errors stay."""
    result = subprocess.run([sys.executable, str(root / 'tools/render_preview.py'), '--out', str(out)],
                            cwd=root, capture_output=True, text=True, errors='replace')  # javac may not speak UTF-8
    if result.returncode:
        sys.exit(f'render_preview.py failed in {root}:\n{result.stdout}{result.stderr}')


def pngs(folder):
    """The pictures of a full render in {folder}, by their path in it."""
    return {path.relative_to(folder): path for path in folder.rglob('*.png')
            if path.parent != folder or not SINGLE_FRAME.fullmatch(path.name)}


def side_by_side(before, after, target):
    """Writes before | after | changes in red to {target}; returns where they differ, in words."""
    with Image.open(before) as old, Image.open(after) as new:
        a, b = old.convert('RGBA'), new.convert('RGBA')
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


def acts(root):
    """The acts of the checkout {root}, in the order of its Act enum."""
    source = root / CODE / 'animation/Act.java'
    found = re.findall(r'^    ([A-Z][A-Z0-9_]*)\("\w+",', source.read_text(encoding='utf-8'), re.M)
    if not found:
        sys.exit(f'No acts found in {source}')
    return found


def compare_act(act, render, scratch, diff_dir):
    """Renders {act} of both sides; returns whether it plays on either, and how they differ in words, or None if they do not.

    Its frames are gone afterwards.
    """
    # All frames of all acts would be some gigabytes, so each act's go once it is compared.
    with tempfile.TemporaryDirectory(dir=scratch) as folder:
        folders = [Path(folder) / side for side in ('base', 'new')]
        for frames in folders:
            render(frames.name, act, frames)
        before, after = (sorted(frames.glob('f*.png')) for frames in folders)
        if not before and not after:
            return False, None
        shared = min(len(before), len(after))
        differing = [i for i in range(shared) if before[i].read_bytes() != after[i].read_bytes()]
        if len(before) != len(after):
            said = f'{act}: {len(before)} frames before, {len(after)} now; {len(differing)} of the shared {shared} differ'
        elif differing:
            said = f'{act}: {len(differing)} of {shared} frames differ'
        else:
            return True, None
        if differing:
            middle = differing[len(differing) // 2]
            picture = diff_dir / f'{act.lower().replace("_", "-")}.png'
            diff_dir.mkdir(parents=True, exist_ok=True)
            where = side_by_side(before[middle], after[middle], picture)
            said += (f', from {differing[0] * FRAME_MS} to {differing[-1] * FRAME_MS} ms; '
                     f'{picture} shows {middle * FRAME_MS} ms ({where})')
        return True, said


def compare_acts(before, after, render, scratch, diff_dir):
    """Prints how the acts that both {before} and {after} name differ, in {after}'s order.

    {render} takes a side, 'base' or 'new', an act and a folder, and writes the act's frames there, or none if
    it does not play. It is called from several threads at once. The pictures of the last run go from {diff_dir}, not the
    folders in it, which hold those of other options.
    """
    for picture in diff_dir.glob('*.png'):
        picture.unlink()
    shared = [act for act in after if act in before]
    differing, unplayed = 0, []
    with ThreadPoolExecutor(max_workers=max(1, (os.cpu_count() or 2) // 2)) as pool:
        for act, (plays, said) in zip(shared, pool.map(lambda act: compare_act(act, render, scratch, diff_dir), shared), strict=True):
            if not plays:
                unplayed.append(act)
            if said:
                differing += 1
                print(said, flush=True)
    for label, one, other in (('Only in the base', before, after), ('Only in the working tree', after, before)):
        only = [act for act in one if act not in other]
        if only:
            print(f'{label}: {", ".join(only)}')
    if unplayed:
        print(f'Played on neither side: {", ".join(unplayed)}')
    print(f'Compared {len(shared) - len(unplayed)} acts, every {FRAME_MS} ms, against the base: {differing} differ.')


def preview_knows(root, option):
    """Whether the preview of the checkout {root} knows {option}."""
    source = root / 'tools/preview/io/github/thomasschulze/casita/preview/RenderPreview.java'
    return source.is_file() and f'"{option}"' in source.read_text(encoding='utf-8')


def check_renders_single_acts(root):
    """Stops if the preview of the checkout {root} cannot render one act: it would take --act for a folder and render everything."""
    if not preview_knows(root, '--act'):
        sys.exit('The base is older than --act (1848ed6); compare the sheets instead, without --acts.')


def check_knows(root, options):
    """Stops if the preview of the checkout {root} does not know one of {options}: it would draw every act without it and say nothing."""
    for option in options:
        if option.startswith('--') and not preview_knows(root, option):
            sys.exit(f'The base is older than {option}; compare without it, or name a later BASE_REF.')


def compile_preview(root, classes):
    """Compiles the preview of the checkout {root} and all it draws into the folder {classes}."""
    folders = (root / CODE / 'animation', root / CODE / 'render', root / 'tools/preview')
    compile_java([path for folder in folders for path in sorted(folder.rglob('*.java'))], classes)


def compare_every_act(base_ref, scratch, options, diff_dir):
    """Compares the acts of {base_ref} with those of the working tree, frame by frame, in the folder {scratch}.

    {options} go to the preview of both sides, the pictures of what differs into {diff_dir}.
    """
    classes = {'base': scratch / 'base-classes', 'new': scratch / 'new-classes'}
    with worktree_of(base_ref, scratch / 'base') as worktree:
        check_renders_single_acts(worktree)
        check_knows(worktree, options)
        before, after = acts(worktree), acts(ROOT)
        compile_preview(worktree, classes['base'])
        compile_preview(ROOT, classes['new'])

    def render_act(side, act, folder, *times):
        """Each act has a JVM of its own, as HouseShape keeps its last shape in a static field."""
        result = subprocess.run([java_tool('java'), '-Xmx512m', '-Djava.awt.headless=true', '-cp', str(classes[side]),
                                 'io.github.thomasschulze.casita.preview.RenderPreview', '--act', act, str(folder), *options, *times],
                                capture_output=True, text=True, errors='replace')
        if result.returncode not in (0, DOES_NOT_PLAY):
            sys.exit(f'Rendering {act} of the {"base" if side == "base" else "working tree"} failed:\n{result.stdout}{result.stderr}')

    if options:
        # A wrong value ends the script here, before the pictures of the right one go: both can have the same folder.
        render_act('new', after[0], scratch / 'check', '--at', '0')
        print(f'Acts with {" ".join(options)}:', flush=True)
    compare_acts(before, after, render_act, scratch, diff_dir)


def main():
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument('base_ref', nargs='?', metavar='BASE_REF', help='the commit to compare with')
    parser.add_argument('--acts', action='store_true', help='compare every frame of every act instead of the sheets')
    add_look_options(parser)
    args = parser.parse_args()
    options, look_name = look_of(args)
    if options and not args.acts:
        parser.error(f'{options[0]} needs --acts')
    # A time limit ends the script by SIGTERM. As an exception it still clears the worktree and the frames away.
    signal.signal(signal.SIGTERM, lambda *_: sys.exit(143))
    base_ref = args.base_ref or merge_base(ROOT)
    subprocess.run(['git', '--no-pager', 'log', '-1', '--format=Base: %h %s', base_ref, '--'], cwd=ROOT, check=True)
    if not args.base_ref and base_ref == subprocess.check_output(['git', 'rev-parse', 'HEAD'], cwd=ROOT, text=True).strip():
        print('The base is HEAD itself, so only uncommitted changes are compared. Name a BASE_REF for more.', flush=True)
    with tempfile.TemporaryDirectory(prefix='casita-compare-') as scratch:
        if args.acts:
            compare_every_act(base_ref, Path(scratch), options, ROOT / 'dist/preview-diff-acts' / look_name)
            return
        base_out, new_out = Path(scratch) / 'base-out', ROOT / 'dist/preview'
        # Each render has its own sources and its own folder, so both run at once.
        with worktree_of(base_ref, Path(scratch) / 'base') as worktree, ThreadPoolExecutor(max_workers=2) as pool:
            list(pool.map(render, (worktree, ROOT), (base_out, new_out)))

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
