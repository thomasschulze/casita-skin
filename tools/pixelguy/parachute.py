#!/usr/bin/env python3
"""Author the frames of Pixelguy's parachute: the open parachute with its lines, turned about his hands, then the same
falling, lying in a heap and gathered up. The runs are author.py's, the colors its own.

Writes src/.../render/ParachuteFrames.java, which the screensaver draws from. Run it again after changing a frame;
tools/test_pixelguy_parachute.py fails while the Java source is out of date.

    python3 tools/pixelguy/parachute.py
"""
import concurrent.futures
import math

import author

JAVA = author.JAVA.with_name('ParachuteFrames.java')

# The canvas in cells. His hip's column and the floor's row lie on those of his own canvas, so both sprites placed alike
# meet at his hands.
W, H = 160, 182
HIP_COLUMN = 80
FLOOR_ROW = H - 2
HANDS = (HIP_COLUMN + 0.5 + author.RISERS[0] * author.SCALE,
         FLOOR_ROW + 1 - (author.FLOOR - author.HIP_Y + 1 - author.RISERS[1]) * author.SCALE)

# Palette: char -> RGB. Red and white cloth, each from the outline to the lightest; the lines take the whites' greys.
PAL = {
    'X': (0x5E, 0x14, 0x24), 'v': (0x8F, 0x1D, 0x2E), 'V': (0xCB, 0x34, 0x3D), 'R': (0xE4, 0x55, 0x50), 'P': (0xF6, 0x82, 0x72),
    'O': (0x66, 0x6E, 0x86), 'G': (0x9C, 0xA6, 0xBC), 'g': (0xC6, 0xCD, 0xDB), 'w': (0xE8, 0xEC, 0xF2), 'W': (0xFF, 0xFF, 0xFF),
}

# material: its chars from the outline's to the lightest
CLOTH = {'red': 'XvVRP', 'white': 'OGgwW'}
LIGHT = (0.48, 0.70, 0.53)     # toward the light, up and toward us positive: top right, as he is lit

GORES = ('red', 'white', 'red', 'white', 'red')     # of the half that faces us, left to right


# --- the open parachute: a dome seen a little from below, its near hem scalloped, its inside dark behind it ---

class Dome:
    """A dome `half` cells to either side and `high` from the hem to the top, its hem `line` cells from where its lines
    meet, `hold`, and seen as an ellipse `rim` cells up and down, turned by `angle` degrees about `hold`, the top to the
    right. Losing its air, its cloth ripples by `limp` cells and its lines sag by `slack`."""
    def __init__(self, angle, half=47.5, high=34.0, rim=5.0, line=44.0, scallop=2.6, hold=HANDS, limp=0.0, slack=0.0):
        self.angle, self.half, self.high, self.rim, self.line, self.scallop = angle, half, high, rim, line, scallop
        self.hold, self.limp, self.slack = hold, limp, slack
        a = math.radians(angle)
        lx, ly, lz = LIGHT
        self.light = (lx * math.cos(a) - ly * math.sin(a), lx * math.sin(a) + ly * math.cos(a), lz)

    @staticmethod
    def gore(longitude):
        """The gore at a longitude of -90 to 90 degrees, and where in it, -1 to 1."""
        at = (longitude + 90) / 36
        i = min(4, max(0, int(at)))
        return i, 2 * (at - i) - 1

    def hem(self, u):
        """How high the near and the far hem lie at u cells from the middle."""
        longitude = math.degrees(math.asin(max(-1, min(1, u / self.half))))
        _, across = self.gore(longitude)
        depth = self.rim * math.cos(math.radians(longitude))
        arch = self.scallop * (1 - across * across)
        return depth + arch - 1.0, -depth + 0.5 * arch

    def seam(self, h):
        """How far from the middle the two middle lines hang at height h, which part the colors inside."""
        return self.half * math.sin(math.radians(18)) * (self.line + h) / (self.line + self.rim)

    def cell(self, x, y):
        """The material and the tone, 0 the outline's, of the cloth at a cell's centre, or None."""
        u, v = author.rot(x, y, *self.hold, -self.angle)
        u, h = u - self.hold[0], self.hold[1] - v - self.line
        u, h = u + self.limp * math.sin(h / 5.0 + 1.0), h + self.limp * math.sin(u / 5.5)
        if abs(u) >= self.half:
            return None
        near, far = self.hem(u)
        if h >= near:
            up = max(0, h) / self.high
            if up >= 1:
                return None
            wide = self.half * (1 - up ** 2.1) ** (1 / 2.1)
            if abs(u) >= wide:
                return None
            longitude = math.degrees(math.asin(u / wide))
            i, across = self.gore(longitude)
            # each gore is blown out between its seams, so it turns farther aside than the dome does
            turned = math.radians(-72 + 36 * i + 18 * across * 1.7)
            raised = math.asin(min(1, up)) * 0.9
            normal = (math.cos(raised) * math.sin(turned), math.sin(raised), math.cos(raised) * math.cos(turned))
            lit = sum(n * towards for n, towards in zip(normal, self.light, strict=True))
            tone = 1 if lit < 0.16 else 2 if lit < 0.62 else 3 if lit < 0.90 else 4
            return GORES[i], tone
        if h >= far:
            i, _ = self.gore(math.degrees(math.asin(u / self.half)))
            if 0 < i < 4:
                i = 2 if abs(u) < self.seam(h) else 1
            return GORES[i], 0 if h > near - 2.5 or i in (0, 4) else 1
        return None

    def render(self):
        cloth = [[self.cell(x + 0.5, y + 0.5) for x in range(W)] for y in range(H)]
        out = [['.'] * W for _ in range(H)]
        for y in range(H):
            for x in range(W):
                if cloth[y][x]:
                    material, tone = cloth[y][x]
                    bare = any(not (0 <= x + dx < W and 0 <= y + dy < H and cloth[y + dy][x + dx]) for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)))
                    out[y][x] = CLOTH[material][0 if bare else tone]
        out = author.tidy(out)
        for side in (-1, 1):
            self.draw_line(out, side * self.half * 0.985, 0.5)
            self.draw_line(out, side * self.seam(self.rim - 1.5), self.rim - 1.5)
        return out

    def draw_line(self, out, u, h):
        """A line from the hem to where the lines meet, a cell wide."""
        u, h = u - self.limp * math.sin(h / 5.0 + 1.0), h - self.limp * math.sin(u / 5.5)
        x0, y0 = author.rot(self.hold[0] + u, self.hold[1] - self.line - h, *self.hold, self.angle)
        draw_line(out, (x0, y0), self.hold, self.slack)


def draw_line(out, start, end, slack=0.0):
    """A line one cell wide that sags by `slack` cells in its middle."""
    (x0, y0), (x1, y1) = start, end
    steps = 2 * math.ceil(max(abs(x1 - x0), abs(y1 - y0)))
    cells = []
    for k in range(steps + 1):
        t = k / steps
        at = math.floor(x0 + (x1 - x0) * t), math.floor(y0 + (y1 - y0) * t + 4 * slack * t * (1 - t))
        if not cells or cells[-1] != at:
            cells.append(at)
    for k, (x, y) in enumerate(cells):
        # no corner cell where the line takes a diagonal step
        if 0 < k < len(cells) - 1 and abs(cells[k + 1][0] - cells[k - 1][0]) == 1 and abs(cells[k + 1][1] - cells[k - 1][1]) == 1:
            cells[k] = cells[k - 1]
            continue
        if 0 <= y < H and 0 <= x < W:
            out[y][x] = 'O'


def at(x, y):
    """A point from his hip and up from the floor, on the canvas."""
    return HIP_COLUMN + 0.5 + x, FLOOR_ROW + 1 - y


# --- the cloth without air: folds hanging from ridges, in cells from his hip and up from the floor ---

class Folds:
    """A sheet of cloth in folds. `edges` run from a ridge down to the hem, each (ridge x, ridge y, hem x, hem y), bowed
    to the right by a last number if there is one; between each two lies a face in one color of PAL."""
    def __init__(self, edges, faces):
        assert len(faces) == len(edges) - 1, 'a face between each two edges'
        self.edges, self.faces = edges, faces

    @staticmethod
    def curve(edge):
        x0, y0, x1, y1, bow = (*edge, 0)[:5]
        return [(x0 + (x1 - x0) * t / 8 + 4 * bow * t / 8 * (1 - t / 8), y0 + (y1 - y0) * t / 8) for t in range(9)]

    def color(self, x, y):
        for (left, right), face in zip(zip(self.edges, self.edges[1:], strict=False), self.faces, strict=True):
            if within(self.curve(left) + self.curve(right)[::-1], x, y):
                return face
        return None


def within(outline, x, y):
    """Whether a point lies inside a closed polygon."""
    inside = False
    for (xa, ya), (xb, yb) in zip(outline, outline[1:] + outline[:1], strict=True):
        if (ya > y) != (yb > y) and x < xa + (y - ya) * (xb - xa) / (yb - ya):
            inside = not inside
    return inside


class Cloth:
    """Sheets of folded cloth, the later ones in front, and the lines that lie before them, each from a point to another
    with its sag."""
    def __init__(self, *sheets, lines=()):
        self.sheets, self.lines = sheets, lines

    def render(self):
        sheet_at = [[None] * W for _ in range(H)]
        out = [['.'] * W for _ in range(H)]
        for y in range(FLOOR_ROW + 1):
            for x in range(W):
                for i, sheet in enumerate(self.sheets):
                    color = sheet.color(x - HIP_COLUMN, FLOOR_ROW + 0.5 - y)
                    if color:
                        sheet_at[y][x], out[y][x] = i, color
        edged = [row[:] for row in out]
        for y in range(1, H - 1):
            for x in range(1, W - 1):
                if out[y][x] == '.':
                    continue
                around = [(x + 1, y), (x - 1, y), (x, y + 1), (x, y - 1)]
                if any(out[b][a] == '.' for a, b in around):
                    edged[y][x] = 'X' if out[y][x] in CLOTH['red'] else 'O'
                elif any(sheet_at[b][a] > sheet_at[y][x] for a, b in around):     # in the shadow of the sheet in front
                    edged[y][x] = 'v' if out[y][x] in CLOTH['red'] else 'G'
        out = author.tidy(edged)
        for (xa, ya), (xb, yb), slack in self.lines:
            draw_line(out, at(xa, ya), at(xb, yb), slack)
        return out


FRAMES = {f'open{i}': Dome(-12 + 3 * i) for i in range(9)}
FRAMES['fall0'] = Dome(-15, half=42, high=28, rim=7, line=58, scallop=3.4, hold=at(-2, 48), limp=0.8, slack=3)
FRAMES['fall1'] = Dome(-32, half=35, high=27, rim=9, line=50, scallop=4, hold=at(-2, 46), limp=1.6, slack=6)
FRAMES['fall2'] = Dome(-56, half=27, high=25, rim=9, line=34, scallop=4, hold=at(-2, 40), limp=2.2, slack=9)
FRAMES['fall3'] = Cloth(
    # the inside, gaping toward him, behind the outside that comes down over it
    Folds([(-38, 40, -44, 6), (-24, 37, -30, 0), (-13, 30, -18, 0), (-7, 17, -8, 3)], 'vGv'),
    Folds([(-61, 7, -61, 0), (-57, 21, -55, 0, 1), (-51, 30, -46, 0, 2), (-45, 38, -39, 2, 3), (-38, 41, -31, 4, 4), (-32, 38, -26, 7, 4),
           (-25, 38, -19, 12, 3), (-17, 33, -13, 17, 2), (-12, 31, -9, 20, 1)], 'vVgwVRwW'),
    lines=[((-9, 20), (-2, 40), 5)])
FRAMES['fall4'] = Cloth(
    Folds([(-30, 20, -34, 0), (-20, 21, -20, 0), (-11, 13, -10, 0), (-5, 3, -4, 0)], 'vGv'),
    Folds([(-61, 3, -61, 0), (-55, 12, -57, 0), (-49, 15, -50, 0, 1), (-44, 21, -45, 0, 2), (-38, 25, -36, 0, 3), (-33, 21, -29, 0, 3),
           (-27, 23, -24, 3, 3), (-20, 21, -17, 5, 2), (-13, 16, -11, 7, 1)], 'vVgwVRwW'))
FRAMES['heap'] = Cloth(
    Folds([(-34, 8, -36, 0), (-22, 13, -22, 0), (-12, 8, -12, 0), (-3, 1, -2, 0)], 'vGG'),
    Folds([(-61, 1, -61, 0), (-54, 7, -57, 0), (-49, 8, -51, 0, 1), (-43, 14, -46, 0, 1), (-38, 11, -37, 0, 2), (-32, 12, -31, 0, 2),
           (-26, 16, -25, 0, 3), (-20, 11, -17, 0, 2), (-13, 8, -10, 1, 1)], 'vVgwVRgW'))
FRAMES['gather0'] = Cloth(
    Folds([(-57, 1, -57, 0), (-50, 7, -53, 0), (-45, 7, -46, 0, 1), (-37, 11, -40, 0, 1), (-26, 20, -32, 0, 2), (-22, 21, -23, 0, 2),
           (-18, 17, -17, 0, 1), (-13, 5, -11, 0)], 'vVgwVRv'))
FRAMES['gather1'] = Cloth(
    Folds([(-50, 1, -50, 0), (-45, 8, -47, 0), (-40, 9, -41, 0, 1), (-33, 14, -36, 0, 1), (-24, 20, -29, 0, 2), (-20, 20, -21, 0, 2),
           (-16, 16, -15, 0, 1), (-12, 5, -11, 0)], 'vVgwVRv'))
FRAMES['gather2'] = Cloth(
    Folds([(-43, 3, -42, 0), (-40, 11, -39, 0, -1), (-35, 14, -34, 0), (-29, 19, -30, 0, 1), (-22, 20, -24, 0, 2), (-17, 18, -18, 0, 2),
           (-13, 12, -13, 0, 2), (-11, 5, -11, 0)], 'vVgwVRv'))
FRAMES['gather3'] = Cloth(
    Folds([(-28, 17, -36, 2), (-22, 20, -22, 6), (-15, 17, -11, 4)], 'Vv'),
    Folds([(-40, 1, -40, 0), (-34, 9, -36, 0, -1), (-31, 12, -30, 0, -2), (-28, 17, -24, 0, -2), (-23, 15, -19, 0, -1), (-18, 18, -14, 0, 1),
           (-13, 13, -10, 1, 1)], 'vgwVRv'))


NAMES = list(FRAMES)

# The frames of each state of Parachute.State, in its order; its progress goes through them once.
STATES = {'OPEN': 'open', 'FALLING': 'fall', 'HEAP': 'heap', 'GATHERED': 'gather'}


def render(f):
    """Frame f as H rows of W chars, '.' for no cell."""
    return [''.join(r) for r in FRAMES[NAMES[f]].render()]


def render_all():
    """Every frame, in the order of NAMES, drawn in parallel."""
    with concurrent.futures.ProcessPoolExecutor() as pool:
        return list(pool.map(render, range(len(NAMES))))


def java_source(frames):
    """The source of ParachuteFrames for the frames render_all() drew."""
    return '\n'.join([
        '// SPDX-License-Identifier: Apache-2.0',
        '// Generated by tools/pixelguy/parachute.py; do not edit. Change the frames there and run it again.',
        'package io.github.thomasschulze.casita.render;',
        '',
        'import io.github.thomasschulze.casita.animation.Parachute;',
        '',
        '/**',
        " * The frames of Pixelguy's parachute, as {@link PixelFrames} reads them: open with its lines, turned about",
        f' * his hands, falling, the heap and the heap gathered up. The canvas is {W} by {H} cells; column {HIP_COLUMN} is his hip',
        f' * and row {FLOOR_ROW} the row his soles fill, as on his own canvas. They are lit from the top right and never mirrored.',
        ' */',
        'final class ParachuteFrames {',
        '    /** The canvas the frames are cut from, in cells. */',
        f'    static final int CANVAS_WIDTH = {W};',
        f'    static final int CANVAS_HEIGHT = {H};',
        "    /** The canvas column of Pixelguy's hip. */",
        f'    static final int HIP_COLUMN = {HIP_COLUMN};',
        '    /** The canvas row his soles fill when he stands, its bottom on the floor. */',
        f'    static final int FLOOR_ROW = {FLOOR_ROW};',
        *author.java_tables(frames, NAMES, PAL),
        '    /** The frames of each state, in the order of {@link Parachute.State}. */',
        '    private static final int[][] STATES = {',
        *[f'        {{{", ".join(str(i) for i, n in enumerate(NAMES) if n.startswith(prefix))}}}, // {state}' for state, prefix in STATES.items()],
        '    };',
        '',
        '    private ParachuteFrames() { }',
        '',
        '    /** The frames of a state, as indices into the arrays above; shared, so only to read. */',
        '    static int[] of(Parachute.State state) { return STATES[state.ordinal()]; }',
        '}',
        '',
    ])


def main():
    JAVA.write_text(java_source(render_all()), encoding='utf-8', newline='\n')
    print(f'{len(NAMES)} frames written to {JAVA.relative_to(author.ROOT)}')


if __name__ == '__main__':
    main()
