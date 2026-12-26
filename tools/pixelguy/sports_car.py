#!/usr/bin/env python3
"""Author the frames of Pixelguy's sports car: its body, pitched nose up and nose down, and its wheel, rolling and
spinning, and the window at which his head shows, which is author.py's and put on as the car is drawn. The body is flat
panels, each in the tone its slant gives it toward the light, with a dark edge around it. For the crash test there are
the wreck it becomes, level and tumbling, and the body behind whose dark windows nobody is seen, for the orange car.

Writes src/.../render/SportsCarFrames.java, which the screensaver draws from. Run it again after changing a frame;
tools/test_sports_car.py fails while the Java source is out of date.

    python3 tools/pixelguy/sports_car.py
"""
import math

import author
import layers

JAVA = author.JAVA.with_name('SportsCarFrames.java')

# The canvas in cells. The car's middle lies on the left edge of MIDDLE_COLUMN, and the wheels stand on the bottom of FLOOR_ROW.
LENGTH, HEIGHT = 208, 58
W, H = LENGTH + 4, HEIGHT + 6
MIDDLE_COLUMN = W // 2
FLOOR_ROW = H - 2
PITCH = 2              # as many cells as the nose dives or rises, the tail the other way

# Below, x runs from the tail to the nose and y up from the floor, in cells.
REAR_AXLE, FRONT_AXLE = 39, 155
TIRE, RIM = 16, 11     # radii

# Palette: char -> RGB. The paint from the edge to the glint, and the lamps; the rest are Pixelguy's own: his hair's
# tones make the black parts, his hoodie's the metal.
PAL = {
    'X': (0x4A, 0x2C, 0x0C), 'b': (0x9C, 0x62, 0x10), 'c': (0xD6, 0x92, 0x14), 'y': (0xF6, 0xBE, 0x1E), 'Y': (0xFF, 0xDC, 0x48), 'Z': (0xFF, 0xF4, 0xA8),
    'a': (0xF0, 0x7C, 0x22), 'r': (0xC8, 0x2A, 0x32),
    'm': (0x2B, 0x3A, 0x55), 'M': (0x6F, 0x8F, 0xB4),
    **{c: author.PAL[c] for c in 'KksSDdhHEPOGgwW'},
}
PAINT = 'XbcyYZr'
# The orange car's colors: its own six tones of paint and a pale lamp, the rest as on the yellow one.
ORANGE = {**PAL, 'X': (0x3E, 0x12, 0x0A), 'b': (0x8A, 0x2A, 0x10), 'c': (0xBC, 0x44, 0x12), 'y': (0xE0, 0x5E, 0x18), 'Y': (0xF6, 0x7E, 0x30), 'Z': (0xFF, 0xB8, 0x7C),
          'a': (0xFF, 0xF4, 0xA8)}
# The colors of a body with the crash test dummy at its wheel: his suit shows where Pixelguy's hood does, the only white of the body.
DUMMYS = {**PAL, 'w': author.PAL['b']}
# The tones of the windscreen's glass as it bursts.
GLASS = 'wMg'


def inside(points, x, y):
    """Whether a point lies in a polygon."""
    odd = False
    for (xa, ya), (xb, yb) in zip(points, points[1:] + points[:1], strict=True):
        if (ya > y) != (yb > y) and x < xa + (y - ya) * (xb - xa) / (yb - ya):
            odd = not odd
    return odd


BODY = [(12, 7), (5, 12), (3, 25), (8, 28), (1, 40), (4, 42), (34, 43.5), (60, 47.5), (82, 55), (89, 57), (109, 57),
        (138, 44.5), (204, 19.5), (208, 16), (207, 10), (201, 6), (178, 5), (60, 5), (20, 6)]
WINDOW = [(139, 37), (109.5, 53), (90, 53), (80, 37)]
REAR_ARCH = [(21, 0), (21, 20), (31, 33), (46, 33), (57.4, 21), (58, 0)]     # cut square, as the front one is round

# The panels, painted over each other: a char and a polygon.
PANELS = [
    # the lower side, tucked in below the crease that runs from nose to tail
    ('c', [(0, 26), (60, 24.5), (208, 15.5), (208, 0), (0, 0)]),
    ('b', [(0, 15), (208, 10), (208, 0), (0, 0)]),
    # the tops, which face the light
    ('Y', [(4, 43), (34, 45), (60, 49), (82, 56), (89, 58), (109, 58), (138, 46), (208, 20), (208, 15.5), (138, 41), (108, 53), (88, 53),
           (82, 52), (60, 45), (34, 41), (2, 39.6)]),
    ('Z', [(89, 58), (109, 58), (138, 46), (204, 21), (204, 17.4), (138, 42.6), (109, 55), (89, 55)]),
    # the windscreen's edge
    ('m', [(138, 45), (109, 58), (107, 54.6), (134, 43)]),
    ('M', [(131, 49), (121, 53), (119, 50), (129, 45)]),
    # the headlamp's lid
    ('c', [(172, 27), (190, 20.2), (190, 24), (188.6, 24), (188.6, 22), (173, 28), (173, 31), (172, 31)]),
    # the tail under its overhang
    ('c', [(0, 40), (16, 40), (12, 28), (0, 28)]),
    ('b', [(0, 38.6), (8, 38.6), (11, 28), (0, 28)]),
    ('r', [(0, 36.5), (8, 36.5), (10, 31), (0, 31)]),
    # the black sills, the lip under the nose and the diffuser
    ('d', [(50, 9), (150, 9), (150, 0), (50, 0)]),
    ('h', [(50, 9), (150, 9), (150, 8), (50, 8)]),
    ('d', [(165, 8), (208, 8.6), (208, 0), (165, 0)]),
    ('d', [(0, 13), (24, 11), (24, 0), (0, 0)]),
    # the bumper's black strip and the lamp in it
    ('d', [(186, 15.4), (208, 14), (208, 11), (188, 12)]),
    ('a', [(192, 14.4), (201, 14), (201, 12), (193, 12.4)]),
    # the side intake, cut into the door and widening to the rear
    ('b', [(136, 25), (96, 33), (76, 34), (70, 18), (94, 18)]),
    ('D', [(130, 25), (96, 31.6), (79, 32.4), (73, 19.5), (94, 19.5)]),
    ('h', [(94, 31.6), (90, 32), (86, 19.5), (90, 19.5)]),
    ('Y', [(136, 25), (94, 17.6), (70, 17.6), (70, 19.4), (94, 19.4)]),
    # the air box on the shoulder, behind the window, with its slats
    ('D', [(76, 37), (87, 53), (80, 51.4), (60, 44.4), (55, 37)]),
    *[('y', [(59 + 5 * i, 37), (69 + 5 * i, 53), (71 + 5 * i, 53), (61 + 5 * i, 37)]) for i in range(4)],
    ('b', [(87.4, 53), (77.4, 37), (75, 37), (85, 53)]),
    ('m', WINDOW),
    # the door's seams
    ('b', [(134, 37), (131, 25), (130, 25), (133, 37)]),
    ('b', [(127.6, 21), (125, 13), (124, 13), (126.6, 21)]),
    ('b', [(82, 18), (83, 13), (84, 13), (83, 18)]),
    ('d', [(83, 37), (90, 48.4), (93, 48.4), (92, 37)]),      # his seat
    ('M', [(119, 53), (131, 37), (127, 37), (112, 53)]),
    ('D', [(118, 37), (123, 43), (124.4, 42.4), (120, 37)]),      # the steering wheel
    ('y', [(109.5, 53), (104, 55), (109, 55.6), (139, 40), (139, 37)]),      # the pillar beside the windscreen
    ('w', [(86, 37), (88, 40.4), (93, 41.4), (99, 39), (99, 37)]),      # his hood
]
HEAD_AT = (90, 37)     # the head's left edge and its bottom, from the tail and from the floor
WING = [      # on its strut, over the deck
    ('D', [(12, 41), (17, 52), (21, 52), (17, 41)]),
    ('X', [(0, 50), (2, 56), (27, 53), (26, 49.8)]),
    ('y', [(1, 51), (3, 55), (26, 52), (25, 51)]),
    ('Z', [(2.4, 54), (3, 55), (26, 52), (26, 51.4)]),
]
MIRROR = [('X', [(129, 37), (129, 42.4), (139, 39.6), (139, 37)]), ('Y', [(130, 38), (130, 41.4), (138, 39), (138, 38)])]


def middle(x, y, pitch=0):
    """Where the middle of a canvas cell lies in the car, from the tail and from the floor, the nose raised by pitch."""
    u = x + 0.5 - (W - LENGTH) / 2
    return u, FLOOR_ROW - y + 0.5 - pitch * (2 * u / LENGTH - 1)


def fill(grid, pitch, char, points):
    for y in range(H):
        for x in range(W):
            if inside(points, *middle(x, y, pitch)):
                grid[y][x] = char


def in_an_arch(u, v, front):
    """Whether a point, so far from the front axle, lies in a wheel's arch, where the body is open."""
    return front < TIRE + 1 or inside(REAR_ARCH, u, v)


def flare(u, v, rear, front):
    """The char of the arches' flares at a point so far from the rear and the front axle, or None beside them."""
    if front < TIRE + 3.6 and v > 9 or rear < TIRE + 6 and v > (9 if u > REAR_AXLE else 30):
        return 'Y' if u - (FRONT_AXLE if front < rear else REAR_AXLE) + v - TIRE > 6 else 'y' if v > TIRE + 2 else 'c'
    return None


def edge_of(char):
    """The char of the dark edge around the body where it ends in this one."""
    return 'X' if char in PAINT else 'D'


def body(pitch):
    """The body, his seat empty, slanted by the pitch: every column stays upright."""
    grid = [['.'] * W for _ in range(H)]
    fill(grid, pitch, 'y', BODY)
    car = {(x, y) for y in range(H) for x in range(W) if grid[y][x] != '.'}
    for char, points in PANELS:
        fill(grid, pitch, char, points)
    for char, points in MIRROR:
        fill(grid, pitch, char, points)
    for x, y in car:
        u, v = middle(x, y, pitch)
        rear, front = math.hypot(u - REAR_AXLE, v - TIRE), math.hypot(u - FRONT_AXLE, v - TIRE)
        if in_an_arch(u, v, front):
            grid[y][x] = '.'
        else:
            grid[y][x] = flare(u, v, rear, front) or grid[y][x]
    out = [['.'] * W for _ in range(H)]
    for x, y in car:
        edge = any((a, b) not in car or grid[b][a] == '.' for a, b in ((x + 1, y), (x - 1, y), (x, y + 1), (x, y - 1)))
        if grid[y][x] != '.':
            out[y][x] = edge_of(grid[y][x]) if edge else grid[y][x]
    for char, points in WING:
        fill(out, pitch, char, points)
    return out


def neck(view):
    """The canvas cell his neck is in, column and row. He sits so near the car's middle that it stays as the car pitches."""
    head, column, row = author.head(view)
    return HEAD_AT[0] + (W - LENGTH) // 2 + column, FLOOR_ROW + 1 - HEAD_AT[1] - len(head) + 1 + row


def window(pitch):
    """The rows of the window, from the top: the first column of each and the one after its last."""
    rows = [[x for x in range(W) if inside(WINDOW, *middle(x, y, pitch))] for y in range(H)]
    return next(y for y, row in enumerate(rows) if row), [(row[0], row[-1] + 1) for row in rows if row]


def driven(rows, pitch, view, face, hair):
    """A body of render() with him at the wheel: his head behind the window, where the roof and the door leave it to be seen."""
    grid, (top, spans) = [list(r) for r in rows], window(pitch)
    picture, head_column, head_row = author.head(view, face, hair)
    left, first = neck(view)[0] - head_column, neck(view)[1] - head_row
    for i, line in enumerate(picture):
        for j, c in enumerate(line):
            x, y = left + j, first + i
            if c != '.' and 0 <= y - top < len(spans) and spans[y - top][0] <= x < spans[y - top][1]:
                grid[y][x] = c
    return [''.join(r) for r in grid]


# --- the wheel: five round holes in a flat disc, and the dark of the arch behind it ---

def rim(u, v, turn):
    """The char of the disc at a point from its middle, up positive, turned by so many degrees."""
    r, light = math.hypot(u, v), u + v
    if r > RIM - 1.1 or 1 < r < 2:
        return 'O'
    if any(math.hypot(u - 6.5 * math.cos(a), v - 6.5 * math.sin(a)) < 2.6 for a in (math.radians(turn + 18 + 72 * k) for k in range(5))):
        return 'D'
    return 'w' if light > 5 or r < 2 else 'g' if light > -7 else 'G'


def blurred_rim(u, v, turn):
    """The same, spinning too fast to see its holes: they smear into a ring with a few streaks in it."""
    r, light = math.hypot(u, v), u + v
    streak = (math.degrees(math.atan2(v, u)) - turn) % 72 < 24
    if r > RIM - 1.1 or 4.6 < r < 8.2 and not (streak and r > 6.2):
        return 'O'
    if 3.6 < r < 9:
        return 'G'
    return 'w' if light > 7 else 'g'


def wheel(face, turn):
    grid = [['.'] * W for _ in range(H)]
    for y in range(H):
        for x in range(W):
            u, v = x + 0.5 - MIDDLE_COLUMN, FLOOR_ROW + 1 - TIRE - (y + 0.5)
            r = math.hypot(u, v)
            if r <= RIM:
                grid[y][x] = face(u, v, turn)
            elif r <= TIRE:
                grid[y][x] = 'D' if r > TIRE - 1 else 'H' if TIRE - 3.6 < r <= TIRE - 2 and u + v > 9 else 'd'
            elif r <= TIRE + 4 and -10 < v < TIRE + 1.6 and u + v < 26:
                grid[y][x] = 'D'
    return grid


# --- the wreck: its nose crumpled, its windscreen gone, nobody in it ---

CRUMPLES_AT, CRUMPLED = 172, 22       # from where on its nose is crumpled, and how long that part then is
FOLDS_UP, FOLD_ENDS = 7, 0.7          # how high the bonnet is folded up in the middle of the fold, and how far along the crumpled part the fold goes
TIP_DROOPS = 3                        # how far the tip hangs down in front of the fold
STAYS_FLAT = 12                       # below it nothing is folded, so the nose keeps clear of the floor
SCREEN = [(109.5, 53), (112, 60), (142, 48), (139, 37)]     # where the windscreen was
SPLINTERS = [[(109, 53), (109, 58), (113, 53)], [(139, 37), (139, 46), (133, 41)], [(127, 44), (130, 50), (131, 42)]]     # what sticks in its frame
# No hood shows and nothing glints, and all of the window is dark.
WRECK_PANELS = [('D' if points is WINDOW else char, points) for char, points in PANELS if char not in 'wM']

# Tumbling it is drawn anew at these angles, in degrees counterclockwise; quarter turns of them and of the level one give the others.
TUMBLES = (30, -30)
# Such a picture is higher than the 128 rows a frame may have, so it is laid out in two halves. The upper one goes on for
# one row under the lower, so no seam shows between them.
HALVES = ('upper', 'lower')
HALF_ROWS = 78
TALL = 2 * HALF_ROWS


def crumple(u, v):
    """The point of the whole car that lies at a point of the wreck."""
    if u <= CRUMPLES_AT:
        return u, v
    along = (u - CRUMPLES_AT) / CRUMPLED
    if along < FOLD_ENDS:
        up = FOLDS_UP * (1 - abs(2 * along - FOLD_ENDS) / FOLD_ENDS)
    else:
        up = -TIP_DROOPS * (along - FOLD_ENDS) / (1 - FOLD_ENDS)
    return CRUMPLES_AT + along * (LENGTH - CRUMPLES_AT), v - (up if v > STAYS_FLAT else 0)


def wreck_at(u, v, wheels):
    """The char of the wreck at a point, from the tail and from the floor, before its edge is drawn, and whether that is its body."""
    rear, front = math.hypot(u - REAR_AXLE, v - TIRE), math.hypot(u - FRONT_AXLE, v - TIRE)
    whole = crumple(u, v)
    solid = inside(BODY, *whole) and not inside(SCREEN, *whole)
    if solid and not in_an_arch(u, v, front):
        return flare(u, v, rear, front) or next((char for char, points in reversed(WRECK_PANELS) if inside(points, *whole)), 'y'), True
    for char, points in [('M', splinter) for splinter in SPLINTERS] + WING[::-1]:
        if inside(points, u, v):
            return char, False
    if wheels:
        for axle, r in ((REAR_AXLE, rear), (FRONT_AXLE, front)):
            if r <= TIRE:
                return rim(u - axle, v - TIRE, 0) if r <= RIM else 'D' if r > TIRE - 1 else 'd', False
        if solid and v > 9:
            return 'D', False     # the dark of the arch behind the wheel
    return '.', False


def wreck(turn=0):
    """The wreck as rows of chars: level on the car's canvas, its wheels left out, or turned by so many degrees
    counterclockwise about its middle, wheels and all, that point in the middle of a canvas of TALL rows."""
    rows = TALL if turn else H
    cos, sin = math.cos(math.radians(turn)), math.sin(math.radians(turn))
    cells = {}
    for y in range(rows):
        for x in range(W):
            right, up = x + 0.5 - W / 2, rows / 2 - (y + 0.5)
            point = (LENGTH / 2 + right * cos + up * sin, HEIGHT / 2 - right * sin + up * cos) if turn else middle(x, y)
            cells[x, y] = wreck_at(*point, wheels=turn != 0)
    out = [['.'] * W for _ in range(rows)]
    for (x, y), (char, is_body) in cells.items():
        edge = is_body and not all(cells.get(near, ('.', False))[1] for near in ((x + 1, y), (x - 1, y), (x, y + 1), (x, y - 1)))
        out[y][x] = edge_of(char) if edge else char
    return [''.join(r) for r in author.tidy(out)]


def tumbling(turn, half):
    """The name of a half of the picture of the wreck turned by so many degrees."""
    return f'tumbling{turn:+d}_{half}'


# --- the orange car: the level body, in whose dark windows nobody is seen ---

GLINT = 4           # how many cells wide the glint in them is
GLINT_BACK = 34     # how many cells it begins behind the window's front end in the first row, one less in each row below
GLINT_ENDS = 4      # over how many rows at the bottom there is none


def dark():
    """The level body as rows of chars, its windows dark but for the glint."""
    grid, (top, spans) = author.tidy(body(0)), window(0)
    for i, (start, end) in enumerate(spans):
        glint = end - GLINT_BACK + i
        for x in range(start, end):
            grid[top + i][x] = 'h' if glint <= x < glint + GLINT and i < len(spans) - GLINT_ENDS else 'D'
    return [''.join(r) for r in grid]


BODIES = {f'body{i}': i - PITCH for i in range(2 * PITCH + 1)}
ROLLS, SPINS = 4, 2     # frames of the wheel's way through a fifth of a turn, after which its five holes look alike
WHEELS = {f'roll{i}': (rim, -72 / ROLLS * i) for i in range(ROLLS)}
WHEELS.update({f'blur{i}': (blurred_rim, -72 / SPINS * i) for i in range(SPINS)})
NAMES = [*BODIES, *WHEELS, 'wreck', *(tumbling(turn, half) for turn in TUMBLES for half in HALVES), 'dark']


def render_all():
    """Every frame, in the order of NAMES, as rows of W chars, '.' for no cell: H of them, or those of a half."""
    grids = [*map(body, BODIES.values()), *(wheel(*of) for of in WHEELS.values())]
    whole = [[''.join(r) for r in author.tidy(grid)] for grid in grids]
    halves = [half for picture in map(wreck, TUMBLES) for half in (picture[:HALF_ROWS + 1], picture[HALF_ROWS:])]
    return [*whole, wreck(), *halves, dark()]


def java_colors(palette, chars):
    return '{0, ' + ', '.join('0xFF%02X%02X%02X' % palette[c] for c in chars) + '}'


def java_source(layouts, chars):
    """The source of SportsCarFrames for the rectangles of the frames render_all() drew, their colors named by `chars`."""
    return '\n'.join([
        '// SPDX-License-Identifier: Apache-2.0',
        '// Generated by tools/pixelguy/sports_car.py; do not edit. Change the frames there and run it again.',
        'package io.github.thomasschulze.casita.render;',
        '',
        '/**',
        " * The frames of Pixelguy's sports car, as {@link PixelLayers} reads them: its body, from nose down to nose up, and its wheel,",
        ' * rolling and spinning. A wheel is painted at each axle before the body, which covers its top, and his head over the body, at',
        f' * the window. The canvas is {W} by {H} cells. They are lit from the top right. After them come the wreck, level and tumbling,',
        ' * and the body of the orange car.',
        ' */',
        'final class SportsCarFrames {',
        "    /** The canvas column on whose left edge the car's middle lies, or a wheel's. */",
        f'    static final int MIDDLE_COLUMN = {MIDDLE_COLUMN};',
        '    /** The width of the canvas in cells. */',
        f'    static final int WIDTH = {W};',
        '    /** The canvas row the wheels stand in, its bottom on the floor. */',
        f'    static final int FLOOR_ROW = {FLOOR_ROW};',
        "    /** The axles, in cells from the car's middle, forward positive, and how many cells the wheels are around. */",
        f'    static final int REAR_AXLE = {REAR_AXLE - LENGTH // 2};',
        f'    static final int FRONT_AXLE = {FRONT_AXLE - LENGTH // 2};',
        f'    static final float AROUND_WHEEL = {2 * math.pi * TIRE:.1f}f;',
        '    /** The frame of the level body, those with the nose a cell or two up after it and down before it. */',
        f"    static final int LEVEL = {NAMES.index(f'body{PITCH}')};",
        '    /** The cell his neck is in, column and row, for each view of his head in the order of {@link PixelguyHeads}. */',
        f"    static final int[][] NECKS = {{{', '.join('{%d, %d}' % neck(view) for view in author.HEADS)}}};",
        "    /** For each body, the window's first row, then for each row the first column of the window and the one after its last. */",
        f"    static final int[][] WINDOWS = {{{', '.join('{%s}' % ', '.join(map(str, [top, *sum(spans, ())])) for top, spans in map(window, BODIES.values()))}}};",
        '    /** The first frames of the wheel, rolling through a fifth of a turn and spinning, and how many there are of each. */',
        f"    static final int ROLLING = {NAMES.index('roll0')}, ROLLS = {ROLLS}, SPINNING = {NAMES.index('blur0')}, SPINS = {SPINS};",
        '    /** The wreck, level and without its wheels, and the body whose dark windows show nobody. */',
        f"    static final int WRECK = {NAMES.index('wreck')}, DARK = {NAMES.index('dark')};",
        '    /** The wreck with its wheels, turned 30 degrees counterclockwise and clockwise about the middle of its canvas. Each is two frames, its upper and its lower half. */',
        f"    static final int NOSE_UP = {NAMES.index(tumbling(30, 'upper'))}, NOSE_DOWN = {NAMES.index(tumbling(-30, 'upper'))};",
        '    /** The row of the whole picture in which its lower half begins, which is its middle. */',
        f'    static final int HALF_ROWS = {HALF_ROWS};',
        '    /** How many cells above the floor the middle lies about which the wreck is turned. */',
        f'    static final int TURNS_ABOUT = {HEIGHT // 2};',
        '    /** The colors of the orange car, in the order of {@link #PALETTE}. */',
        f'    static final int[] ORANGE = {java_colors(ORANGE, chars)};',
        "    /** The same of a body with the crash test dummy at its wheel, whose suit shows where Pixelguy's hood does. */",
        f'    static final int[] DUMMYS = {java_colors(DUMMYS, chars)};',
        '    /** The colors of the glass of its windscreen, by their index in {@link #PALETTE}. */',
        f"    static final int[] GLASS = {{{', '.join(str(chars.index(c) + 1) for c in GLASS)}}};",
        *layers.java_tables(layouts, chars, PAL),
        '',
        '    private SportsCarFrames() { }',
        '}',
        '',
    ])


def main():
    frames = render_all()
    JAVA.write_text(java_source(layers.lay_out_all(frames, PAL), layers.used(frames, PAL)), encoding='utf-8', newline='\n')
    print(f'{len(NAMES)} frames written to {JAVA.relative_to(author.ROOT)}')


if __name__ == '__main__':
    main()
