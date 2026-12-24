"""Lay a pixel picture out as rectangles painted over each other, larger areas first and details over them, so that a
large sprite takes few fills.

On the screen a cell is a fraction of a pixel wide or one and a bit, so the rectangles' edges are soft, and where two of
them only touch, what lies behind shows between them. So wherever two cells of different rectangles meet, the one painted
first reaches REACH of a cell under the other, and no rectangle ends, hidden, on a border where its color does not belong.
"""
import concurrent.futures
import itertools

import author

LEFT, UP, RIGHT, DOWN = 1, 2, 4, 8     # the sides on which a rectangle reaches under what is painted after it
REACH = 0.25                           # so many cells; PixelLayers.REACH
ALIKE = 48                             # colors that differ by no more in any channel may show between each other


def bits(start, end):
    """The bits from start to before end."""
    return (1 << end) - (1 << start)


def runs(mask):
    """The stretches of set bits, as (start, end)."""
    while mask:
        low = mask & -mask
        rest = mask + low
        stretch = mask & ~rest
        yield low.bit_length() - 1, stretch.bit_length()
        mask &= rest


class Masks:
    """A set of cells, as a bit a cell by rows and by columns."""
    def __init__(self, width, height, cells=()):
        self.rows, self.columns = [0] * height, [0] * width
        for x, y in cells:
            self.rows[y] |= 1 << x
            self.columns[x] |= 1 << y

    def add(self, left, top, right, bottom):
        for y in range(top, bottom):
            self.rows[y] |= bits(left, right)
        for x in range(left, right):
            self.columns[x] |= bits(top, bottom)

    def remove(self, left, top, right, bottom):
        for y in range(top, bottom):
            self.rows[y] &= ~bits(left, right)
        for x in range(left, right):
            self.columns[x] &= ~bits(top, bottom)


class Picture:
    """What of a picture is still to be laid out. It is taken apart from the top: the rectangle found first is painted last,
    and under it, on the cells already `covered`, an earlier one may lie as it likes."""
    def __init__(self, picture, palette):
        self.width, self.height = len(picture[0]), len(picture)
        cells = {}
        for y, row in enumerate(picture):
            for x, char in enumerate(row):
                if char != '.':
                    cells.setdefault(char, []).append((x, y))
        def alike(one, other):
            return all(abs(a - b) <= ALIKE for a, b in zip(palette[one], palette[other], strict=True))
        self.alike = {char: Masks(self.width, self.height, [c for other, at in cells.items() if alike(char, other) for c in at]) for char in cells}
        self.left = {char: Masks(self.width, self.height, at) for char, at in cells.items()}
        self.solid = Masks(self.width, self.height, [c for at in cells.values() for c in at])
        self.covered = Masks(self.width, self.height)

    def side(self, char, inside, outside, span, by_columns):
        """How a rectangle's side fares, whose cells `inside` meet those `outside` over `span`: None if it ends hidden on a
        border where its color shows, else whether it reaches under the outside as a whole, and the strips that do if not."""
        def of(masks, line):
            lines = masks.columns if by_columns else masks.rows
            return lines[line] if 0 <= line < len(lines) else 0
        alike, own = self.alike[char], of(self.left[char], inside) & span
        out_covered, out_solid, out_alike = (of(m, outside) & span for m in (self.covered, self.solid, alike))
        hidden = span & ~own
        if hidden & ~out_covered & ~out_alike:
            return None
        if not own & out_covered:
            return False, ()
        if not span & ~out_covered & ~out_alike and out_solid == span:
            return True, ()
        return False, [r for r in runs(out_covered) if own & bits(*r)]

    def rectangles(self, char, left, top, right, bottom):
        """The rectangle and the strips that go with it, or None if it would show where it should not."""
        across, down = bits(left, right), bits(top, bottom)
        sides = (self.side(char, left, left - 1, down, True), self.side(char, top, top - 1, across, False),
                 self.side(char, right - 1, right, down, True), self.side(char, bottom - 1, bottom, across, False))
        if None in sides:
            return None
        reach, strips = 0, []
        for flag, (whole, parts) in zip((LEFT, UP, RIGHT, DOWN), sides, strict=True):
            line = {LEFT: left, UP: top, RIGHT: right, DOWN: bottom}[flag]
            if whole and flag in (UP, DOWN):     # its corners must not show either
                y = top - 1 if flag == UP else bottom
                for corner, x in ((LEFT, left - 1), (RIGHT, right)):
                    if reach & corner or corner == RIGHT and sides[2][0]:
                        if not (0 <= x < self.width and self.covered.rows[y] >> x & 1):
                            whole, parts = False, [(left, right)]
            if whole:
                reach |= flag
            for start, end in parts:
                strips.append((char, line, start, 0, end - start, LEFT | RIGHT) if flag in (LEFT, RIGHT) else
                              (char, start, line, end - start, 0, UP | DOWN))
        return [(char, left, top, right - left, bottom - top, reach), *strips]

    def best(self):
        """The rectangle that settles the most cells for the fills it takes."""
        best, found = 0, None
        for char, left in self.left.items():
            for top in range(self.height):
                if not left.rows[top]:
                    continue
                for free in (self.covered.rows, [0] * self.height):
                    open_ = -1
                    for bottom in range(top + 1, self.height + 1):
                        open_ &= left.rows[bottom - 1] | free[bottom - 1]
                        if not open_:
                            break
                        if not left.rows[bottom - 1]:
                            continue
                        for start, end in runs(open_):
                            span, own, settles = bits(start, end), 0, 0
                            for row in left.rows[top:bottom]:
                                own |= row & span
                                settles += (row & span).bit_count()
                            if settles <= best:
                                continue
                            start, end = (own & -own).bit_length() - 1, own.bit_length()
                            rectangles = self.rectangles(char, start, top, end, bottom)
                            if rectangles and settles / len(rectangles) > best:
                                best, found = settles / len(rectangles), rectangles
        return found

    def settle(self, rectangle):
        char, left, top, width, height, _ = rectangle
        self.left[char].remove(left, top, left + width, top + height)
        self.covered.add(left, top, left + width, top + height)
        if not any(self.left[char].rows):
            del self.left[char]


def lay_out(picture, palette):
    """The rectangles that paint `picture`, rows of chars with '.' for no cell, in the
    colors of `palette`, in their order: (char, left, top, width,
    height, the sides on which it reaches). A strip that only bridges a border has no width or no height of its own."""
    rest, found = Picture(picture, palette), []
    while rest.left:
        rectangles = rest.best()
        found.append(rectangles)
        rest.settle(rectangles[0])
    return [r for rectangles in reversed(found) for r in rectangles]


def painted(rectangles, width, height):
    """The picture the rectangles leave, by the last one over each cell's middle."""
    picture = [['.'] * width for _ in range(height)]
    for char, left, top, across, down, _ in rectangles:
        for y in range(top, top + down):
            picture[y][left:left + across] = char * across
    return [''.join(row) for row in picture]


# In the Java source a rectangle is a number of DIGITS chars, each a digit counted from DIGIT_ZERO, that holds its color's
# index and its other five numbers one after the other.
DIGIT_ZERO, BASE, DIGITS = '#', 92, 6
RADICES = (16, 256, 128, 256, 128)     # of the sides it reaches on, its left, top, width and height


def encode(rectangles, palette):
    """The rectangles as text, their colors by their index in the chars of `palette`, from 1."""
    out = []
    for char, left, top, width, height, reach in rectangles:
        number = palette.index(char) + 1
        for value, radix in zip((reach, left, top, width, height), RADICES, strict=True):
            number = number * radix + value
        digits = []
        for _ in range(DIGITS):
            number, digit = divmod(number, BASE)
            digits.append(chr(ord(DIGIT_ZERO) + digit))
        if number:
            raise ValueError('a rectangle needs more digits')
        out.append(''.join(reversed(digits)))
    return ''.join(out)


def decode(text, palette):
    """The rectangles encode() made the text from."""
    out = []
    for at in range(0, len(text), DIGITS):
        number = 0
        for digit in text[at:at + DIGITS]:
            number = number * BASE + ord(digit) - ord(DIGIT_ZERO)
        values = []
        for radix in reversed(RADICES):
            number, value = divmod(number, radix)
            values.append(value)
        height, width, top, left, reach = values
        out.append((palette[number - 1], left, top, width, height, reach))
    return out


def lay_out_all(pictures, palette):
    """lay_out() of every picture, in parallel; a large one takes a minute."""
    with concurrent.futures.ProcessPoolExecutor() as pool:
        return list(pool.map(lay_out, pictures, itertools.repeat(palette)))


def used(pictures, palette):
    """The chars of `palette` that the pictures use, in its order."""
    chars = {c for picture in pictures for row in picture for c in row} - {'.'}
    if chars - set(palette):
        raise ValueError(f'chars missing from the palette: {sorted(chars - set(palette))}')
    return [c for c in palette if c in chars]


def java_tables(layouts, chars, palette):
    """The Java constants PixelLayers reads: the colors and the frames' rectangles."""
    return [
        '    /** The colors, opaque ARGB, from index 1; index 0 is no color. */',
        '    static final int[] PALETTE = {0, ' + ', '.join('0xFF%02X%02X%02X' % palette[c] for c in chars) + '};',
        "    /** Each frame's rectangles in the order they are painted, as {@link PixelLayers} reads them. */",
        '    static final String[] RECTANGLES = {',
        *[f'        {author.java_string(encode(rectangles, chars))},' for rectangles in layouts],
        '    };',
    ]


def java_layouts(java, chars):
    """The frames' rectangles that a Java source java_tables() wrote holds."""
    lines = java.read_text(encoding='utf-8').split('RECTANGLES = {\n')[1].split('\n    };')[0].split('\n')
    return [decode(line.strip()[1:-2].replace('\\\\', '\\'), chars) for line in lines]
