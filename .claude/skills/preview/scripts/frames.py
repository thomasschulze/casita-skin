#!/usr/bin/env python3
"""Put single frames of an animated WebP side by side in one picture, to look at a moving act.

Usage: python3 .claude/skills/preview/scripts/frames.py ANIMATION OUT.png [MS ...]

With times it shows the frame at each, in the order given; without, 12 moments evenly from the first frame to the last.
It goes by time, not by frame number: the encoder joins equal neighbouring frames into one longer one. Needs Pillow.
"""
import argparse
import bisect

from PIL import Image

COLUMNS = 4
SHEET_WIDTH = 1920
MOMENTS = 12


def frame_starts(animation):
    """When each frame of {animation} starts, and when the last one ends, in ms."""
    starts = [0]
    for index in range(animation.n_frames):
        animation.seek(index)
        animation.load()  # Only then is the duration this frame's.
        starts.append(starts[-1] + animation.info['duration'])
    return starts


def sheet_of(animation, frames):
    """The {frames} of {animation}, by index, row by row in the order given."""
    columns = min(COLUMNS, len(frames))
    width = animation.width if columns == 1 else min(animation.width, SHEET_WIDTH // columns)
    height = round(animation.height * width / animation.width)
    sheet = Image.new('RGB', (width * columns, height * -(-len(frames) // columns)))
    # In ascending order, as going back would decode from the start again.
    for frame, place in sorted((frame, place) for place, frame in enumerate(frames)):
        animation.seek(frame)
        cell = animation.convert('RGB').resize((width, height), Image.Resampling.LANCZOS)
        sheet.paste(cell, (place % columns * width, place // columns * height))
    return sheet


def main():
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument('animation', metavar='ANIMATION')
    parser.add_argument('out', metavar='OUT.png')
    parser.add_argument('times', metavar='MS', nargs='*', type=int, help='a moment to show, in ms from the start')
    args = parser.parse_args()
    with Image.open(args.animation) as animation:
        starts = frame_starts(animation)
        last, end = starts[-2:]
        times = args.times or [last * i // (MOMENTS - 1) for i in range(MOMENTS)]
        for time in times:
            if not 0 <= time < end:
                parser.error(f'There is no frame at {time} ms: the animation is {end} ms long.')
        sheet_of(animation, [bisect.bisect_right(starts, time) - 1 for time in times]).save(args.out)
    print(f'Frames: {args.out}')
    for row in range(0, len(times), COLUMNS):
        print(f'Row {row // COLUMNS + 1}: {", ".join(map(str, times[row:row + COLUMNS]))} ms')


if __name__ == '__main__':
    main()
