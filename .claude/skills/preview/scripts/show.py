#!/usr/bin/env python3
"""Open pictures or animated WebPs in the desktop's image viewer, for the owner to look at.

Usage: python3 .claude/skills/preview/scripts/show.py FILE...

It names every file as "Preview: <absolute path>". The hook .claude/hooks/stop-at-preview.sh reads these lines and ends
Claude's turn. Without a display, as in a cloud session, the files are named but not opened, and the turn ends as well.
"""
import argparse
import os
from pathlib import Path
import shutil
import subprocess
import sys
import time

# An opener that finds no viewer fails at once; one that has become the viewer itself runs on.
FAILS_WITHIN_S = 2


def open_files(paths):
    """Opens {paths} in viewers that outlive this script; raises an OSError if that is not possible."""
    if sys.platform == 'win32':
        for path in paths:
            os.startfile(path)
        return
    opener = 'open' if sys.platform == 'darwin' else 'xdg-open'
    if opener == 'xdg-open' and not (os.environ.get('DISPLAY') or os.environ.get('WAYLAND_DISPLAY')):
        raise OSError('there is no display')
    if not shutil.which(opener):
        raise OSError(f'{opener} is missing')
    viewers = [subprocess.Popen([opener, str(path)], stdin=subprocess.DEVNULL, stdout=subprocess.DEVNULL,
                                stderr=subprocess.DEVNULL, start_new_session=True) for path in paths]
    deadline = time.monotonic() + FAILS_WITHIN_S
    for viewer in viewers:
        try:
            status = viewer.wait(max(0, deadline - time.monotonic()))
        except subprocess.TimeoutExpired:
            continue
        if status:
            raise OSError(f'{opener} failed with exit code {status}')


def main():
    parser = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    parser.add_argument('files', nargs='+', type=Path)
    paths = [path.resolve() for path in parser.parse_args().files]
    missing = [str(path) for path in paths if not path.is_file()]
    if missing:
        sys.exit(f'Nothing was opened, as there is no such file: {", ".join(missing)}')
    for path in paths:
        print(f'Preview: {path}')
    try:
        open_files(paths)
    except OSError as error:
        print(f'The files could not be opened here: {error}.', file=sys.stderr)


if __name__ == '__main__':
    main()
