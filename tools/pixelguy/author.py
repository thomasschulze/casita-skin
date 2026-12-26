#!/usr/bin/env python3
"""Author Pixelguy's frames: shapes on a skeleton, sampled at the cells' centres and shaded toward the light, with the
hand-pixeled heads, hood and hands stamped over them. A head is put together from a skull, a face and hair, so each frame
can wear any of FACES and HAIR.

Writes src/.../render/PixelguyFrames.java, his frames without their heads, and PixelguyHeads.java, the stamps of the heads,
which the screensaver puts together, and tests/.../render/PixelguyLooks.java, which holds it to what this tool puts
together. Run it again after changing a pose or a stamp; tools/test_pixelguy_author.py fails while one is out of date.

    python3 tools/pixelguy/author.py
"""
import concurrent.futures
import functools
import math
import re
import zlib
from pathlib import Path
from typing import NamedTuple

HERE = Path(__file__).resolve().parent
ROOT = HERE.parents[1]
JAVA = ROOT / 'src/io/github/thomasschulze/casita/render/PixelguyFrames.java'
HEADS_JAVA = JAVA.with_name('PixelguyHeads.java')
LOOKS_JAVA = ROOT / 'tests/io/github/thomasschulze/casita/render/PixelguyLooks.java'
PIXELGUY = ROOT / 'src/io/github/thomasschulze/casita/animation/Pixelguy.java'

SCALE = 1.5            # cells per unit of the measures below
W, H = 120, 150        # canvas in cells; the floor is the last row
HAIR_ROOM = 8          # rows below the canvas for the hair that hangs down as he stands on his hands
FLOOR = 62             # sole bottom edge, in units
OFFX, OFFY = (W / SCALE - 40) / 2, H / SCALE - 62   # where the 40x62 unit figure sits in the canvas

# Palette: char -> RGB. Per material: tones from deepest to lightest, and the outline.
PAL = {
    # skin
    'K': (0xBC, 0x74, 0x5A), 'k': (0xCF, 0x8B, 0x66), 's': (0xEC, 0xAF, 0x87), 'S': (0xF8, 0xCF, 0xAB),
    # hair
    'D': (0x14, 0x13, 0x1B), 'd': (0x20, 0x1F, 0x2B), 'h': (0x30, 0x30, 0x40), 'H': (0x4B, 0x4E, 0x66),
    # hoodie, white
    'O': (0x66, 0x6E, 0x86), 'G': (0x9C, 0xA6, 0xBC), 'g': (0xC6, 0xCD, 0xDB), 'w': (0xE8, 0xEC, 0xF2), 'W': (0xFF, 0xFF, 0xFF),
    # jeans, black, baggy
    'N': (0x11, 0x11, 0x18), 'n': (0x1C, 0x1F, 0x2E), 'j': (0x29, 0x2D, 0x41), 'J': (0x39, 0x3E, 0x55),
    # sneakers, black on black soles
    'Q': (0x0E, 0x0E, 0x14), 'q': (0x1C, 0x1D, 0x27), 'u': (0x2C, 0x2E, 0x3C),
    # eyes
    'E': (0xF4, 0xF1, 0xEA), 'P': (0x1B, 0x17, 0x26),
    # pack, the red of his parachute
    'v': (0x8F, 0x1D, 0x2E), 'V': (0xCB, 0x34, 0x3D),
    # the crash test dummy: the outline and the orange of its suit, and the outline of its head and hands, a color of its
    # own, as PixelguyFigure.isSkin tells by it where nothing the weather leaves lies
    'A': (0x9A, 0x3D, 0x22), 'a': (0xD9, 0x66, 0x2C), 'b': (0xF5, 0x8F, 0x3C), 'B': (0xFF, 0xB8, 0x66), 'C': (0x86, 0x32, 0x1C),
}

# material: (outline, fill tones deepest..lightest, own tone index)
MAT = {
    'skin': ('K', 'ksS', 1),
    'hoodie': ('O', 'gwW', 1),
    'jeans': ('N', 'njJ', 1),
    'shoe': ('Q', 'qu', 1),
    'sole': ('Q', 'Q', 0),
    # the skateboard, in the colors he wears: black grip, maple deck, grey trucks and white wheels
    'grip': ('Q', 'qu', 1),
    'maple': ('K', 'ksS', 1),
    'truck': ('O', 'G', 0),
    'wheel': ('O', 'gwW', 1),
    'bolt': ('G', 'G', 0),
    'pack': ('v', 'vV', 1),
    'strap': ('Q', 'qu', 1),
    # the crash test dummy: its suit, its molded hands, its joints and neck, and the white and the ticks of its markings
    'suit': ('A', 'abB', 1),
    'mold': ('C', 'abB', 1),
    'steel': ('O', 'Gg', 1),
    'mark': ('W', 'W', 0),
    'tick': ('n', 'n', 0),
}

LIGHT = (0.6, -0.8)    # toward the light, y down: top right


def rot(px, py, cx, cy, deg):
    a = math.radians(deg)
    c, s = math.cos(a), math.sin(a)
    dx, dy = px - cx, py - cy
    return cx + dx * c - dy * s, cy + dx * s + dy * c


class Shape:
    """A membership test in local coordinates, placed by a list of turns about pivots, the last in the list outermost."""
    def __init__(self, test, turns=()):
        self.test, self.turns = test, list(turns)

    def contains(self, x, y):
        for cx, cy, deg in reversed(self.turns):
            x, y = rot(x, y, cx, cy, -deg)
        return self.test(x, y)


def ellipse(cx, cy, rx, ry):
    return lambda x, y: ((x - cx) / rx) ** 2 + ((y - cy) / ry) ** 2 <= 1


def capsule(x0, y0, x1, y1, r0, r1=None):
    r1 = r0 if r1 is None else r1

    def t(x, y):
        dx, dy = x1 - x0, y1 - y0
        length2 = dx * dx + dy * dy or 1e-9
        u = max(0, min(1, ((x - x0) * dx + (y - y0) * dy) / length2))
        px, py = x0 + u * dx, y0 + u * dy
        return math.hypot(x - px, y - py) <= r0 + (r1 - r0) * u
    return t


def rrect(left, top, right, bottom, rad):
    def t(x, y):
        if x < left or x > right or y < top or y > bottom:
            return False
        cx = min(max(x, left + rad), right - rad)
        cy = min(max(y, top + rad), bottom - rad)
        return math.hypot(x - cx, y - cy) <= rad
    return t


def union(*fs):
    return lambda x, y: any(f(x, y) for f in fs)


def ik(hx, hy, ax, ay, l1, l2, bend=1):
    """Knee of a two-bone leg from hip to ankle, the knee forward; with bend -1 the elbow of an arm, bent the other way."""
    dx, dy = ax - hx, ay - hy
    d = max(abs(l1 - l2) + 1e-3, min(math.hypot(dx, dy), l1 + l2 - 1e-3))
    a = math.atan2(dy, dx)
    cos_k = (l1 * l1 + d * d - l2 * l2) / (2 * l1 * d)
    k = math.acos(max(-1, min(1, cos_k)))
    ang = a - bend * k
    return hx + l1 * math.cos(ang), hy + l1 * math.sin(ang)


THIGH, SHIN = 11, 10.5
UPPER, FORE = 7.5, 6.5
CAST_FORE = 8.5        # a bare forearm looks longer than a sleeved one, and more so as he flings it
HIP_X, HIP_Y = 16.5, 35.2
ANKLE_Y = FLOOR - 4.2
HIP_COLUMN = round((HIP_X + OFFX) * SCALE)   # the canvas column the screensaver's x pins down
FLOOR_ROW = H - 2      # the row the soles of a standing pose fill; a toe tipped down may reach the row below

# Each walk frame: (body dy, near ankle (dx, dy, pitch), far ankle (dx, dy, pitch), near arm deg, far arm deg)
# 0 passing, 1 up, 2 contact, 3 down; 4-7 the same with the legs swapped. Pitch: toe down positive.
STEP = [
    (0.0, (1.5, -4.5, 22), (0.5, 0, 0), 4, -4),         # passing: near leg swings under, far planted
    (-1.0, (5.0, -1.6, -8), (-4.0, -0.8, 18), 18, -18),  # up: near reaching forward, far pushing off its toe
    (0.0, (5.6, 0, -14), (-5.6, -1.0, 26), 22, -22),     # contact: near heel strikes, far on its toe
    (1.0, (3.6, 0, 0), (-5.0, -4.2, 44), 26, -26),       # down: near takes the weight, far lifts behind
]

# Each run frame: (body dy, near ankle, far ankle, near arm (upper, fore), far arm). 0 contact, 1 push, 2 flight;
# 3-5 the same with the legs swapped. Arms bent at the elbow, pumping against the legs.
RUN = [
    (0.6, (7.0, 0, -12), (-8.0, -6.0, 50), (-40, 45), (40, 125)),
    (0.0, (1.0, 0, 0), (2.5, -9.5, 30), (-10, 75), (15, 105)),
    (-2.6, (-8.0, -3.5, 45), (7.5, -7.0, -5), (35, 120), (-35, 50)),
]


def walk(i, **kw):
    dy, near, far, na, fa = STEP[i % 4]
    if i >= 4:
        near, far, na, fa = far, near, fa, na
    p = dict(dy=dy, near=near, far=far, near_arm=(-na, -na + 18), far_arm=(-fa, -fa + 18), lean=0)
    p.update(kw)
    return p


def run(i):
    dy, near, far, na, fa = RUN[i % 3]
    if i >= 3:
        near, far, na, fa = far, near, fa, na
    return dict(dy=dy, near=near, far=far, near_arm=na, far_arm=fa, lean=12)


STAND = dict(dy=0, near=(1.6, 0, 0), far=(-1.8, 0, 0), near_arm=(6, 16), far_arm=(-4, 8), lean=0)
UP = (192, 188)                          # both arms straight over the head, just behind it so the face shows
SPLIT = dict(legs='rel', near=(9.5, 19.0, 0), far=(-9.5, 19.0, 0))     # legs straddled, straight
CLOSED = dict(legs='rel', near=(0.8, 21.2, 0), far=(-0.8, 21.2, 0))    # legs together, straight
TUCK = dict(legs='rel', near=(-0.5, 7.5, 20), far=(-1.5, 7.0, 20))     # knees pulled to the chest

POSES = []


def pose(name, **p):
    POSES.append((name, p))


for i in range(8):
    pose(f'walk{i}', **walk(i))
pose('stand', **STAND)
pose('look_up', **dict(STAND, lean=-8, head='up'))
pose('wave_out', **dict(STAND, lean=-6, near_arm=(100, 105), wave=True, head='up'))
pose('wave_in', **dict(STAND, lean=-6, near_arm=(100, 135), wave=True, head='up'))
for i in range(6):
    pose(f'run{i}', **run(i))
# full stop: the front leg braced far forward, the body thrown back, arms flung out for balance
pose('skid', dy=2.2, near=(9.5, 0, -28), far=(-3.0, -0.5, 12), near_arm=(70, 100), far_arm=(-60, -35), lean=-20)
pose('crouch', dy=3.5, near=(3.0, 0, 0), far=(-2.5, 0, 0), near_arm=(40, 70), far_arm=(25, 60), lean=10)
# cartwheel: a lunge with the arms up, then over the hands with the legs straddled, a pose every 30 degrees
pose('cartwheel0', dy=1.5, near=(6.5, 0, -10), far=(-5.5, -1.0, 25), near_arm=(195, 190), far_arm=(190, 186), lean=14)
for k, spin in enumerate(range(30, 360, 30)):
    pose(f'cartwheel{k + 1}', **SPLIT, near_arm=UP, far_arm=UP, spin=spin, grounded=True)
# flick-flack: sit back, then backwards over the hands with the legs together; the act lifts it through two flights
pose('flick_flack0', dy=4.5, near=(3.5, 0, 0), far=(1.0, 0, 0), near_arm=(195, 190), far_arm=(190, 186), lean=-10)
for k, spin in enumerate(range(-30, -360, -30)):
    pose(f'flick_flack{k + 1}', **CLOSED, near_arm=UP, far_arm=UP, lean=-14 if k < 3 else 0, spin=spin, grounded=True)
# forward somersault: a deep crouch, a stretched take-off, tucked turning over every 45 degrees, open, a deep landing
pose('somersault0', dy=5.5, near=(2.5, 0, 0), far=(-1.5, 0, 0), near_arm=(-50, -30), far_arm=(-55, -35), lean=20)
pose('somersault1', **CLOSED, near_arm=(195, 190), far_arm=(190, 186), spin=10, grounded=True)
for k, spin in enumerate(range(55, 330, 45)):
    pose(f'somersault{k + 2}', **TUCK, near_arm=(75, 150), far_arm=(70, 145), spin=spin, grounded=True)
pose('somersault9', **CLOSED, near_arm=(95, 105), far_arm=(90, 100), spin=345, grounded=True)
pose('land', dy=6.0, near=(3.5, 0, 0), far=(-3.0, 0, 0), near_arm=(70, 95), far_arm=(60, 85), lean=22)
# the jog off: the run, upright and lighter
for i in range(6):
    p = run(i)
    pose(f'jog{i}', **dict(p, lean=6, dy=p['dy'] * 0.5))
# the cool stroll back: hands in the hoodie pocket, leaning back a little
for i in range(8):
    pose(f'stroll{i}', **walk(i, near_arm=(-5, 70), far_arm=(-8, 62), lean=-4, pockets=True))

# --- climbing the house: he faces the roof, which rises to the right at 45 degrees ---


def reach(p, x, y, near=True):
    """The angles of the arm whose palm lies at (x, y) from the hip, the elbow below it, under the pose's lean."""
    lean = p.get('lean', 0)
    longer = p.get('stretch', 1)
    shoulder_x, shoulder_y = rot(0.6 + (0.4 if near else -1.0), -14.0, 0, 0, lean)
    elbow_x, elbow_y = ik(shoulder_x, shoulder_y, x, y, UPPER * longer, FORE * longer + 1.3, bend=-1)     # to the middle of the palm
    return (math.degrees(math.atan2(elbow_x - shoulder_x, elbow_y - shoulder_y)) + lean,
            math.degrees(math.atan2(x - elbow_x, y - elbow_y)) + lean)


def on_roof(t, lift=0.0):
    """The ankle, for a leg placed from the floor, of a foot flat on the roof t units ahead of the hip."""
    return t - 2.7 - 0.7 * lift, ROOF_AT_HIP - t - 2.7 - 0.7 * lift - ANKLE_Y, -45


ROOF_AT_HIP = 54       # climbing, the roof's line under his hip, in units; PixelguyClimbAct.CLIMB_DEPTH follows from it


def sneak(i):
    """On tiptoe, knees bent, a step in four frames: the planted foot goes back 14 units, the other is lifted high."""
    def foot(phase):
        if phase < 0.5:
            return 7 - 28 * phase, -1.6, 24
        u = 2 * phase - 1
        return -7 + 14 * u, -1.6 - 8 * math.sin(math.pi * u), 24 - 14 * u
    phase = i / 8
    swing = 8 * math.cos(2 * math.pi * phase)
    return dict(dy=2.2 + 0.8 * math.cos(4 * math.pi * phase), near=foot(phase), far=foot((phase + 0.5) % 1),
                near_arm=(20 - swing, 118 - swing), far_arm=(34 + swing, 128 + swing), lean=16)


def climb(i):
    """On all fours up the roof, a step in three frames: a planted foot or hand goes back 10 units."""
    def along(phase):
        if phase < 0.5:
            return 5 - 20 * phase, 0
        u = 2 * phase - 1
        return -5 + 10 * u, 3 * math.sin(math.pi * u)
    phase = (i + 0.5) / 6
    near, far = along(phase), along((phase + 0.5) % 1)
    p = dict(dy=3.8, near=on_roof(*near), far=on_roof(*far), lean=35)

    def hand(foot):
        t, lift = 17 + 0.6 * foot[0], 1.5 + foot[1]
        return t - 0.7 * lift, ROOF_AT_HIP - t - 0.7 * lift - (HIP_Y + 3.8)
    p['near_arm'] = reach(p, *hand(far))
    p['far_arm'] = reach(p, *hand(near), near=False)
    return p


def at_eave(x, y, **p):
    """A pose holding the eave, which is at (x, y) from the hip, with both hands."""
    p['near_arm'] = reach(p, x, y)
    p['far_arm'] = reach(p, x + 1.5, y - 1.0, near=False)
    return p


for i in range(8):
    pose(f'sneak{i}', **sneak(i))
# the leap to the eave: off the toes, then the knees drawn up behind
pose('leap0', dy=-3.0, near=(-2.0, -1.5, 40), far=(-5.0, -2.0, 45), near_arm=(158, 168), far_arm=(150, 164), lean=6)
pose('leap1', dy=-2.0, legs='rel', near=(1.0, 16.0, 15), far=(-7.0, 17.5, 25), near_arm=(158, 168), far_arm=(150, 164), lean=4)
# hanging from the eave, the legs swinging
pose('hang0', **at_eave(7.0, -28.0, dy=1.8, legs='rel', near=(2.5, 20.2, 12), far=(-1.0, 20.8, 12), lean=0))
pose('hang1', **at_eave(7.0, -28.0, dy=1.8, legs='rel', near=(-1.5, 20.5, 14), far=(3.5, 19.6, 10), lean=0))
# over the eave: arms bend, chest up, hips to the eave, a foot over it, on the roof
pose('pull_up0', **at_eave(5.8, -24.0, dy=2.0, legs='rel', near=(5.0, 15.5, 10), far=(-2.0, 20.0, 15), lean=4))
pose('pull_up1', **at_eave(3.4, -13.7, dy=2.4, legs='rel', near=(7.5, 13.0, 0), far=(-3.0, 19.0, 20), lean=16))
pose('pull_up2', **at_eave(3.0, -3.3, dy=2.8, legs='rel', near=(9.0, 8.5, -10), far=(-5.0, 18.5, 25), lean=30))
pose('pull_up3', **dict(climb(1), near=on_roof(4), far=(-9.0, -2.0, 20)))
# on the roof's tip, facing us, the legs dangling before it by turns; then looking aside, halfway and in profile
KNEE, PROP = (8.9, 8.2, 6.6, 13.6), (9.6, 8.4, 9.0, 14.6)     # elbow and wrist from the middle and the shoulder: a hand on the knee, or beside him
SEATED = dict(front=True, dy=4.0, head='front', arms=(KNEE, KNEE))
pose('sit', **SEATED)
pose('sit_left', **SEATED, swing=(1, 0))
pose('sit_right', **SEATED, swing=(0, 1))
pose('look_right0', **dict(SEATED, head='quarter', twist=0.5))
pose('look_right1', **dict(SEATED, head='side', twist=1, arms=(PROP, KNEE)))
pose('look_left0', **dict(SEATED, head='quarter', twist=-0.5))
pose('look_left1', **dict(SEATED, head='side', twist=-1, arms=(KNEE, PROP)))
for i in range(6):
    pose(f'climb{i}', **climb(i))

# --- dropping in: down a rope onto the roof, down the roof on his seat and off with a bump ---

ROPE = (HIP_COLUMN + 10.5) / SCALE - OFFX - HIP_X   # the middle of the rope before him, from the hip; PixelguyDropInAct.ROPE_BEFORE_HIM follows from it


def rope(i):
    """Down a rope hand under hand, a step in three frames: a hand that holds goes up 10 units as he sinks, the other
    reaches down past it, a little off the rope; the shins clasp the rope, the knees giving by turns."""
    def hand(phase):
        if phase < 0.5:
            return ROPE, -14 - 20 * phase
        u = 2 * phase - 1
        return ROPE - 2 * math.sin(math.pi * u), -24 + 10 * u
    phase = (i + 0.5) / 6
    give = 1.5 * math.cos(2 * math.pi * phase)
    p = dict(dy=0, legs='rel', near=(ROPE - 1.5, 15 + give, 12), far=(ROPE + 0.5, 15 - give, 12), lean=-14)
    p['near_arm'] = reach(p, *hand(phase))
    p['far_arm'] = reach(p, *hand((phase + 0.5) % 1), near=False)
    return p


for i in range(6):
    pose(f'rope{i}', **rope(i))
# on his seat down a roof that falls to the right at 45 degrees, the legs ahead, the arms thrown up and waving
SLIDING = dict(dy=4.0, legs='rel', near=(12.0, 15.0, 0), far=(10.6, 15.6, 0), lean=-14)
pose('slide0', **SLIDING, near_arm=(160, 172), far_arm=(205, 192))
pose('slide1', **SLIDING, near_arm=(138, 152), far_arm=(222, 208))
# bumped from behind: the hips fly ahead, the arms and legs trail, then the arms swing over as he begins to turn
pose('tossed0', dy=0, legs='rel', near=(-6.0, 18.0, 25), far=(-10.5, 15.5, 30), near_arm=(-115, -95), far_arm=(-135, -120), lean=-10, head='up')
pose('tossed1', dy=6.5, legs='rel', near=(-3.0, 16.0, 20), far=(-8.0, 14.0, 25), near_arm=(150, 165), far_arm=(-160, -150), spin=22)

# --- on a skateboard: he rides sideways, his chest to us, and after half a turn his back, looking where he rolls ---

FRONT_X = (HIP_COLUMN + 0.5) / SCALE - OFFX     # the hip facing us: the middle of its column, so both sides match
DECK_LENGTH, DECK_WIDTH = 23.4 / SCALE, 6.2 / SCALE     # half of each
DECK_TOP = 140 / SCALE - OFFY       # rolling, the deck's top row is row 140 and its wheels fill row 148
GRIP, DECK = 1 / SCALE, 3 / SCALE   # the grip tape, and the whole deck with it
KICK_FROM, KICK = 16 / SCALE, 3 / SCALE     # where the nose and the tail begin to rise, and how far they do
AXLE = 13 / SCALE                   # the axles from the board's middle
WHEEL_DOWN, WHEEL = 5 / SCALE, 1.75        # the wheels' middles below the deck's, and their radius
WHEEL_OUT, WHEEL_WIDTH = 5 / SCALE, 1.2     # the wheels' middles from the board's long axis, and half their width
ON_BOARD = DECK_TOP - 3.8           # the ankle of a foot flat on the deck


def aboard(board, along, up=0.0):
    """The ankle of a foot that stands `along` from the middle of a board, tilted as it is, `up` above it."""
    x, y = FRONT_X + board.get('x', 0) + along * math.cos(math.radians(board.get('yaw', 0))), ON_BOARD - up + board.get('dy', 0)
    if 'tilt' in board:
        x, y = rot(x, y, *axle(board), board['tilt'])
    return x, y, board.get('tilt', 0)


def axle(board):
    """What a tilted board turns about: the axle of its back wheels, which keep to the floor."""
    return FRONT_X + board.get('x', 0) - AXLE, DECK_TOP + DECK / 2 + WHEEL_DOWN + board.get('dy', 0)


def ride(board=None, feet=(-7.4, 7.0), up=(0, 0), **p):
    """Standing sideways on the board, the feet over the axles."""
    board = board or {}
    return dict(dict(ride=True, board=board, head='side', dy=0.0, lean=0, twist=0.8, toes=(0.2, 1.6), knees=(1.6, 1.6),
                     feet=tuple(aboard(board, *foot) for foot in zip(feet, up, strict=True))), **p)


def push(k):
    """Pushing off, his front foot on the board and pointing ahead, the near one swinging past it, on the floor for half the cycle."""
    near, dy, lean, arms = PUSH[k]
    x, y, _ = aboard({}, 5.5)
    return dict(board={}, dy=dy, lean=lean, near=near, far=(x - HIP_X - 0.8, y - ANKLE_Y, 0), near_arm=arms[0], far_arm=arms[1])


# Each push frame: (near ankle, body dy, lean, arms). The foot reaches ahead, plants, goes back with the floor, and swings through.
PUSH = [
    ((7.5, -3.5, -8), 0.6, 10, ((-35, 10), (30, 75))),
    ((5.0, 0, 0), 2.6, 16, ((-20, 25), (15, 70))),
    ((-4.5, 0, 0), 3.0, 22, ((15, 60), (-15, 30))),
    ((-13.0, -3.2, 42), 2.0, 23, ((45, 85), (-45, -10))),
    ((-11.5, -8.5, 48), 1.0, 20, ((35, 80), (-35, 5))),
    ((-1.0, -9.0, 20), 0.2, 12, ((-5, 45), (0, 45))),
]
for i in range(6):
    pose(f'push{i}', **push(i))
RELAXED = dict(dy=0.6, lean=3, knees=(2.6, 2.4), hunch=0.4, arms=((44, 26), (50, 68)))
CROUCHED = dict(dy=6.5, lean=8, knees=(4.0, 3.6), hunch=1.8, arms=((66, 50), (56, 84)))
pose('ride0', **ride(**RELAXED))
pose('ride1', **ride(**CROUCHED))
pose('fakie0', **ride(**RELAXED, back=True))
pose('fakie1', **ride(**CROUCHED, back=True))
# the back foot kicks the tail down, the front knee and both arms fly up
pose('pop', **ride(dict(tilt=-35), feet=(-11.0, 5.0), dy=-1.5, lean=-5, knees=(2.0, 2.6), arms=((95, 118), (110, 138))))
# half a turn, his chest toward where he rolls: the board shortens until it points at us, then lengthens again
TURNING = dict(dy=2.0, lean=4, knees=(1.8, 2.4), arms=((85, 105), (80, 110)))
pose('skate_turn0', **ride(dict(yaw=45), **TURNING, twist=1.6))
pose('skate_turn1', board=dict(yaw=90), dy=2.0, lean=10, near=(0.2, -6.0, 0), far=(-0.4, -6.0, 0), near_arm=(75, 100), far_arm=(-70, -95))
pose('skate_turn2', **ride(dict(yaw=135), feet=(7.4, -7.0), **TURNING, twist=-1.2, back=True))
# the front heel kicks out over the toe side, toward us: the grip shows first, then the wheels, then the maple; he
# draws both feet up above it and reaches down for it with them. Each: roll, the feet along and above the board, arms
for i, (roll, feet, up, arms) in enumerate((
        (40, (-7.0, 11.5), (4.0, 3.5), ((80, 100), (98, 126))),
        (90, (-6.8, 11.0), (8.0, 6.5), ((90, 112), (100, 130))),
        (145, (-6.6, 8.4), (9.5, 9.0), ((98, 122), (100, 130))),
        (195, (-6.6, 6.8), (10.0, 10.0), ((100, 126), (100, 128))),
        (265, (-6.8, 6.8), (8.0, 8.0), ((96, 116), (94, 118))),
        (325, (-7.2, 7.0), (4.5, 4.5), ((86, 98), (84, 102))))):
    pose(f'heelflip{i}', **ride(dict(roll=roll, dy=-3.0), feet=feet, up=up, dy=-1.5, lean=(-5, -5, -3, 0, 2, 3)[i], knees=(3.4, 3.4 if i > 1 else 1.4),
                                toes=(0.2, 1.6 if i > 1 else 3.0), arms=arms))
# on the back wheels, his weight over them, the front leg pushed out, the arms see-sawing
for i, (tilt, sway) in enumerate(((-14, 0), (-17, 8), (-20, 0), (-17, -8))):
    pose(f'manual{i}', **ride(dict(x=3.33, tilt=tilt), feet=(-9.6, 6.0), dy=2.4, lean=-11 - 0.5 * (tilt + 17), knees=(3.4, 0.8), hunch=0.6,
                              arms=((74 + sway, 88 + sway), (92 - sway, 112 - sway))))


# --- parachuting in: hanging under the parachute, gathering it and walking off with it packed on his back ---

RISERS = (-0.6, -32.6)      # his hands on the lines, from the hip as he hangs straight; parachute.py's lines end there


def parachute(swing):
    """Hanging by his hands, the body and, a little farther, the legs swung by so many degrees, the feet to the left."""
    x, y = rot(*RISERS, 0, 0, swing)
    p = dict(dx=RISERS[0] - x, dy=-1.0 + RISERS[1] - y, legs='rel', lean=swing, stretch=1.22)
    for leg, ankle, trails in (('near', (1.4, 20.0), 1.7), ('far', (-0.8, 20.6), 1.35)):
        p[leg] = (*rot(*ankle, 0, 0, trails * swing), 16)
    p['near_arm'] = reach(p, x - 0.6, y)
    p['far_arm'] = reach(p, x + 1.6, y + 0.6, near=False)
    return p


def gather(i):
    """On his knees, hauling cloth in hand over hand, a grip in two frames: a hand that holds comes home low, the other
    reaches out over it."""
    def hand(phase):
        home = 0.5 - 0.5 * math.cos(2 * math.pi * phase)
        return 20.0 - 10.0 * home, 1.5 - 3.0 * home + 3.5 * math.sin(2 * math.pi * phase)
    p = dict(dy=11.8, near=(-8.0, -1.0, 62), far=(-9.6, -1.0, 62), lean=30 + 3 * math.cos(math.pi * i))
    p['near_arm'] = reach(p, *hand(i / 4))
    p['far_arm'] = reach(p, *hand((i / 4 + 0.5) % 1), near=False)
    return p


# the pack: a red bag with a white band and a flap, about its middle, and the strap over his shoulder
PACK = [('pack', rrect(-4.4, -6.4, 4.4, 6.6, 2.4)), ('hoodie', rrect(-4.4, 0.6, 4.4, 2.8, 0.2)), ('pack', rrect(-4.8, -7.0, 4.6, -2.2, 2.2))]


for i in range(5):
    pose(f'parachute{i}', **parachute(9 - 4.5 * i))
for i in range(4):
    pose(f'gather{i}', **gather(i))
WORN = dict(pack=(-8.6, -8.0, 0), worn=True)
pose('shoulder0', dy=5.0, near=(3.5, 0, 0), far=(-3.0, 0, 0), near_arm=(50, 80), far_arm=(40, 70), lean=16, pack=(13.0, -4.0, 0))
pose('shoulder1', dy=1.0, near=(3.0, 0, 0), far=(-3.0, 0, 0), near_arm=(-62, -20), far_arm=(35, 130), lean=6, pack=(-12.0, -6.5, 20))
pose('shoulder2', **STAND, **WORN)
for i in range(8):
    pose(f'carry{i}', **walk(i, near_arm=(-5, 70), far_arm=(-8, 62), lean=2, pockets=True, **WORN))


# --- casting a spell: he faces the house, the arms bare to the elbow once each sleeve is pushed back ---

CASTING = dict(sleeves=(1, 1), cast=True)


def push_sleeve(near, bared):
    """One arm held out before him, the other hand on its sleeve, which it has pushed back by bared, 0 to 1."""
    p = dict(dy=0.4, near=(2.6, 0, 0), far=(-2.4, 0, 0), lean=4)
    along = 11.5 - 5.0 * bared
    if near:      # the near arm held out: the far hand comes round over it
        p.update(near_arm=(52, 106), sleeves=(bared, 1), far_over=True)
        p['far_arm'] = reach(p, along, -11.0 + 1.6 * bared, near=False)
    else:
        p.update(far_arm=(60, 112), sleeves=(0, bared))
        p['near_arm'] = reach(p, along - 1, -11.8 + 1.8 * bared)
    return p


for i, (near, bared) in enumerate([(False, 0.1), (False, 1), (True, 0.1), (True, 1)]):
    pose(f'conjure{i}', **push_sleeve(near, bared))
SWEEP = [
    dict(dy=3.4, near=(4.5, 0, 0), far=(-4.0, 0, 0), near_arm=(2, 22), far_arm=(48, 78), lean=12),
    dict(dy=1.8, near=(4.5, 0, 0), far=(-4.0, 0, 0), near_arm=(-42, -58), far_arm=(74, 92), lean=4),
    dict(dy=0.6, near=(4.5, 0, 0), far=(-4.0, 0, 0), near_arm=(-92, -104), far_arm=(98, 112), lean=-3),
    dict(dy=-0.8, near=(4.0, -0.8, 12), far=(-3.6, -0.8, 12), near_arm=(-138, -146), far_arm=(128, 140), lean=-6, head='up'),
    dict(dy=-1.6, near=(3.6, -1.6, 24), far=(-3.2, -1.6, 24), near_arm=(204, 192), far_arm=(164, 160), lean=-4, head='up'),
    dict(dy=-0.4, near=(4.5, -0.5, 8), far=(-4.2, -0.5, 8), near_arm=(108, 130), far_arm=(-140, -148), lean=2),
    dict(dy=1.2, near=(5.0, 0, 0), far=(-5.0, 0, 0), near_arm=(88, 84), far_arm=(-96, -100), lean=4),
    dict(dy=2.4, near=(5.5, 0, 0), far=(-5.5, 0, 0), near_arm=(40, 34), far_arm=(-60, -66), lean=0),
]
for i, p in enumerate(SWEEP):
    pose(f'conjure{4 + i}', **CASTING, **p)
pose('conjure12', **CASTING, dy=5.2, near=(6.5, 0, 0), far=(-6.5, 0, 0), near_arm=(-68, 6), far_arm=(-92, -40), lean=-10)
pose('conjure13', **CASTING, dy=4.4, near=(10.5, 0, 0), far=(-10.0, -1.6, 30), near_arm=(94, 92), far_arm=(120, 114), lean=16)
pose('conjure14', **CASTING, dy=3.8, near=(10.5, 0, 0), far=(-10.0, -1.6, 30), near_arm=(88, 92), far_arm=(114, 114), lean=13)
# giggling, a hand over his mouth and the other on his belly, the shoulders bobbing
for i, (dy, lean) in enumerate([(0.0, 2), (1.3, 7)]):
    p = dict(sleeves=(1, 1), giggle=True, far_over=True, dy=dy, near=(1.8, 0, 0), far=(-2.0, 0, 0), lean=lean)
    p['near_arm'] = reach(p, 7.8, -17.6)
    p['far_arm'] = reach(p, 4.6, -4.4, near=False)
    pose(f'giggle{i}', **p)

# --- as a crash test dummy: trunk, neck and head are one stiff piece, the arms hang straight and never gesture; only what
# hits him, his weight and the ground move him, and his legs, which bring him up again ---


def dummy(name, arms, far_arms, **p):
    """A pose of the dummy, whose arms hang straight at these angles, the near one and the far one."""
    pose(f'dummy_{name}', **p, suit=True, head='dummy', near_arm=(arms, arms), far_arm=(far_arms, far_arms))


HANGING = (0, -5)                        # its arms as it stands, lies or gets up
RIGID = dict(CLOSED, grounded=True)      # straight from head to foot, its lowest cell on the floor row
for k, spin in enumerate(range(60, 181, 30)):       # head first through the air until it stands on its head
    dummy(f'fly{k}', 8, 14, **RIGID, spin=spin)
for k, spin in enumerate((210, 240)):               # like a felled tree, from its head onto its back
    dummy(f'topple{k}', 16, 22, **RIGID, spin=spin)
dummy('lie0', 24, 30, legs='rel', near=(5.0, 20.4, 0), far=(3.6, 20.8, 0), spin=-90, grounded=True)     # knocked up by the fall
dummy('lie1', *HANGING, **RIGID, spin=-90)
# up again, its feet where they were as it lay: it sits, draws them in, crouches and is half up
dummy('get_up0', *HANGING, lean=-14, dx=6, dy=19.0, legs='rel', near=(20.6, 4.2, 0), far=(19.4, 4.6, 0))
dummy('get_up1', *HANGING, lean=4, dx=6, dy=19.0, legs='rel', near=(13.5, 4.2, 0), far=(11.5, 4.6, 0))
dummy('get_up2', *HANGING, lean=18, dx=15, dy=10.0, near=(5.0, 0, 0), far=(1.0, -0.6, 12))
dummy('get_up3', *HANGING, lean=12, dx=17, dy=4.0, near=(3.0, 0, 0), far=(-2.5, 0, 0))
dummy('rock0', *HANGING, **RIGID, spin=-7)          # dazed, tipping back and forth about its feet
dummy('rock1', *HANGING, **RIGID, spin=5)
dummy('stand', *HANGING, dy=0, near=(1.2, 0, 0), far=(-1.2, 0, 0))

NAMES = [n for n, _ in POSES]


def frames_named(prefix):
    return [n for n in NAMES if re.fullmatch(prefix + r'\d+', n)]


# The frames of each move, named as in Pixelguy.Move and in its order. A move that loops plays them over and over.
MOVES = {
    'WALK': frames_named('walk'),
    'RUN': frames_named('run'),
    'JOG': frames_named('jog'),
    'STROLL': frames_named('stroll'),
    'STAND': ['stand'],
    'LOOK_UP': ['look_up'],
    'WAVE': ['wave_out', 'wave_in'],
    'SKID': ['skid'],
    'CROUCH': ['crouch'],
    'LAND': ['land'],
    'CARTWHEEL': frames_named('cartwheel'),
    'FLICK_FLACK': frames_named('flick_flack'),
    'SOMERSAULT': frames_named('somersault'),
    'SNEAK': frames_named('sneak'),
    'LEAP': frames_named('leap'),
    'HANG': frames_named('hang'),
    'PULL_UP': frames_named('pull_up'),
    'CLIMB': frames_named('climb'),
    'SIT': ['sit', 'sit_left', 'sit', 'sit_right'],
    'LOOK_RIGHT': frames_named('look_right'),
    'LOOK_LEFT': frames_named('look_left'),
    'ROPE': frames_named('rope'),
    'SLIDE': frames_named('slide'),
    'TOSSED': frames_named('tossed'),
    'PUSH': frames_named('push'),
    'RIDE': frames_named('ride'),
    'FAKIE': frames_named('fakie'),
    'POP': ['pop'],
    'SKATE_TURN': frames_named('skate_turn'),
    'HEELFLIP': frames_named('heelflip'),
    'MANUAL': frames_named('manual'),
    'PARACHUTE': frames_named('parachute'),
    'GATHER': frames_named('gather'),
    'SHOULDER': frames_named('shoulder'),
    'CARRY': frames_named('carry'),
    'CONJURE': frames_named('conjure'),
    'GIGGLE': frames_named('giggle'),
    'DUMMY_FLY': frames_named('dummy_fly'),
    'DUMMY_TOPPLE': ['dummy_fly4', 'dummy_topple0', 'dummy_topple1'],
    'DUMMY_LIE': frames_named('dummy_lie'),
    'DUMMY_GET_UP': frames_named('dummy_get_up'),
    'DUMMY_ROCK': ['dummy_rock0', 'dummy_stand', 'dummy_rock1', 'dummy_stand'],
}


def hip(p):
    """Where the pose has his hip, which the canvas pins to HIP_COLUMN but for a pose that swings about his hands and for the dummy
    getting up on its feet."""
    return HIP_X + p.get('dx', 0), HIP_Y + p.get('dy', 0)


def pivot(p):
    """The point the whole figure spins about: the middle of the body."""
    hx, hy = hip(p)
    return hx, hy - 6.0


def placing(p):
    """The list of a pose's parts, as (z, material, Shape), empty yet, and what adds one to it: placed by its turns, then by the
    whole figure's spin, outermost."""
    parts = []
    spin = [(*pivot(p), p['spin'])] if p.get('spin') else []

    def add(z, mat, test, turns=()):
        parts.append((z, mat, Shape(test, [*turns, *spin])))
    return parts, add


def leg_bones(p, near):
    """A leg's hip, knee and ankle, each as x, y, and how far its shoe is pitched, toe down positive."""
    hx, hy = hip(p)
    adx, ady, pitch = p['near' if near else 'far']
    sx = hx + (0.6 if near else -0.6)
    rel = p.get('legs') == 'rel'      # the ankle placed from the hip, not from the floor
    ax, ay = hx + adx, (hy if rel else ANKLE_Y) + ady
    kx, ky = ik(sx, hy, ax, ay, THIGH, SHIN)
    if rel:      # the shoe follows the shin's direction
        pitch += math.degrees(math.atan2(-(ax - kx), ay - ky))
    return (sx, hy), (kx, ky), (ax, ay), pitch


def add_shoe(add, z, ankle, pitch, top, front):
    """A sneaker on its sole, which begins `top` above the ankle and goes `front` before it, its toe apart."""
    ax, ay = ankle
    turns = [(ax, ay, pitch)]
    add(z, 'shoe', union(rrect(ax - 3.2, ay - top, ax + front, ay + 3.0, 1.6), ellipse(ax + 3.4, ay + 1.7, 2.6, 1.5)), turns)
    add(z + 0.1, 'sole', rrect(ax - 3.4, ay + 2.6, ax + 6.0, ay + 3.8, 0.5), turns)


def arm_bones(p, near):
    """An arm's shoulder, elbow and wrist, each as x, y before the lean, and the x and y of one unit along its forearm."""
    hx, hy = hip(p)
    up, fore = (math.radians(angle) for angle in p['near_arm' if near else 'far_arm'])
    stretch = p.get('stretch', 1)
    upper_arm, length = UPPER * stretch, (CAST_FORE if p.get('cast') else FORE) * stretch
    ox, oy = hx + 0.6 + (0.4 if near else -1.0), hy - 14.0
    ex, ey = ox + upper_arm * math.sin(up), oy + upper_arm * math.cos(up)
    dx, dy = math.sin(fore), math.cos(fore)
    return (ox, oy), (ex, ey), (ex + length * dx, ey + length * dy), (dx, dy)


def build(p):
    """The figure's shapes, as (z, material, Shape), and the hands to stamp, the far one first, each as its
    wrist in units and the way it points, clockwise from right. `sleeves` says how far each sleeve, the near and the far
    one, is pushed back, 0 to 1 (at the elbow), `cast` spreads both hands' fingers, and `far_over` brings the far hand
    round over the near arm."""
    lean = p.get('lean', 0)
    hx, hy = hip(p)
    parts, add = placing(p)
    hands = []

    def leg(z, near):
        top, knee, (ax, ay), pitch = leg_bones(p, near)
        add(z, 'jeans', union(capsule(*top, *knee, 3.6, 3.4), capsule(*knee, ax, ay - 3.4, 3.4, 3.8)))
        add_shoe(add, z + 0.2, (ax, ay), pitch, 1.0, 4.2)
        add(z + 0.4, 'jeans', capsule(ax - 1.0, ay - 3.2, ax + 0.6, ay - 3.0, 3.6))    # the hem stacks over the top of the shoe

    leg(2, False)
    leg(6, True)

    body = [(hx, hy, lean)]
    sy = hy - 14.0     # shoulder

    def arm(z, near):
        shoulder, (ex, ey), (wx, wy), (dx, dy) = arm_bones(p, near)
        bare = p.get('sleeves', (0, 0))[0 if near else 1]
        hand = ellipse(wx + 1.3 * dx, wy + 1.3 * dy, 1.7, 1.7)
        if bare:
            # the sleeve ends in a bunch of folds, and the bare forearm comes out of it, all one with the hand
            back, girth = 0.15 + 0.8 * bare, 2.2 + 0.6 * bare
            cx, cy = wx + (ex - wx) * back, wy + (ey - wy) * back
            fx, fy = 0.6 * dx, 0.6 * dy
            forearm = capsule(ex, ey, wx, wy, 2.0, 1.4)
            stamped = p.get('cast') or near and p.get('giggle')
            add(z, 'skin', forearm if stamped else union(forearm, hand), body)
            add(z + 0.1, 'hoodie', union(capsule(*shoulder, ex, ey, 2.9, 2.8), capsule(ex, ey, cx, cy, 2.8, girth)), body)
            add(z + 0.2, 'hoodie', capsule(cx - fx, cy - fy, cx + fx, cy + fy, girth), body)
        else:
            add(z, 'hoodie', union(capsule(*shoulder, ex, ey, 2.9, 2.8), capsule(ex, ey, wx, wy, 2.8, 2.6)), body)
            add(z + 0.1, 'hoodie', capsule(wx - dx, wy - dy, wx, wy, 2.1), body)
        if p.get('cast') or near and p.get('wave'):
            hands.append((*rot(wx, wy, hx, hy, lean), 90 - p['near_arm' if near else 'far_arm'][1] + lean))
            return
        if p.get('pockets'):
            return
        if not near and p.get('far_over'):
            add(z + 12, 'skin', hand, body)
        elif not bare:
            add(z + 0.2, 'skin', hand, body)

    arm(1, False)

    # hoodie body: roomy, round over the shoulders, ribbed band at the hips, kangaroo pocket in front
    add(8, 'hoodie', union(ellipse(hx + 0.4, sy + 3.4, 6.4, 5.6), rrect(hx - 6.0, sy + 1.4, hx + 6.6, hy + 0.8, 3.0)), body)
    add(8.1, 'hoodie', rrect(hx + 1.0, hy - 6.6, hx + 6.6, hy - 1.2, 1.4), body)
    add(8.2, 'hoodie', rrect(hx - 5.2, hy + 0.2, hx + 5.8, hy + 2.4, 0.8), body)
    nx, ny = hx + 1.8, sy - 1.6
    add(7.9, 'skin', rrect(nx - 1.2, ny - 3.2, nx + 1.8, ny + 0.6, 0.8), body)
    if p.get('pack'):
        x, y, tilt = p['pack']
        z = 7.5 if p.get('worn') else 11
        for part, (mat, test) in enumerate(PACK):
            add(z + 0.05 * part, mat, lambda px, py, test=test: test(px - hx - x, py - hy - y), [(hx + x, hy + y, tilt)] + (body if p.get('worn') else []))
        if p.get('worn'):
            # the strap over the arm's shoulder and down before it, then back under the arm to the bag
            add(12.6, 'strap', union(capsule(hx - 3.6, sy - 1.2, hx + 1.4, sy - 1.6, 0.9), capsule(hx + 1.4, sy - 1.6, hx + 4.4, sy + 1.2, 0.9),
                                     capsule(hx + 4.4, sy + 1.2, hx + 4.4, sy + 5.0, 0.9)), body)
            add(8.3, 'strap', capsule(hx + 3.0, sy + 7.6, hx - 6.0, sy + 9.4, 0.7), body)
    arm(12, True)
    if 'board' in p:
        add_board(add, p['board'])
    return parts, hands


TAPE_ROWS = 4          # the dummy's belt, a measuring tape: its cells from top to bottom


def build_suit(p):
    """The crash test dummy's shapes, as build() gives them, on the same skeleton: a snug suit with round steel joints, a ring
    on the shoulder and a measuring tape for a belt, a steel neck, and molded hands without fingers, so none to stamp."""
    hx, hy = hip(p)
    parts, add = placing(p)
    body = [(hx, hy, p.get('lean', 0))]
    sy = hy - 14.0     # shoulder

    def leg(z, near):
        top, knee, (ax, ay), pitch = leg_bones(p, near)
        add(z, 'suit', union(capsule(*top, *knee, 3.3, 2.7), capsule(*knee, ax, ay - 1.0, 2.7, 2.3)))
        add(z + 0.1, 'steel', ellipse(*knee, 2.0, 2.0))
        add_shoe(add, z + 0.2, (ax, ay), pitch, 1.8, 3.6)

    def arm(z, near):
        shoulder, elbow, (wx, wy), (dx, dy) = arm_bones(p, near)
        add(z, 'suit', union(capsule(*shoulder, *elbow, 2.6, 2.1), capsule(*elbow, wx, wy, 2.1, 1.9)), body)
        add(z + 0.1, 'steel', ellipse(*elbow, 1.7, 1.7), body)
        add(z + 0.2, 'mold', ellipse(wx + 1.6 * dx, wy + 1.6 * dy, 1.8, 1.8), body)
        if near:     # the ring, the suit showing in its middle
            ox, oy = shoulder[0], shoulder[1] + 0.8
            add(z + 0.3, 'mark', lambda x, y: 1.45 ** 2 < (x - ox) ** 2 + (y - oy) ** 2 <= 3.1 ** 2, body)

    def tape(ticks):
        """The tape's ticks, every third cell, by turns three rows and two high, or the white between them."""
        def test(x, y):
            column, row = math.floor((x - hx) * SCALE), math.floor((y - hy + 2.0) * SCALE)
            tick = column % 3 == 0 and row >= (1 if column % 6 == 0 else 2)
            return hx - 4.8 <= x <= hx + 5.4 and 0 <= row < TAPE_ROWS and tick == ticks
        return test

    leg(2, False)
    leg(6, True)
    arm(1, False)
    nx, ny = hx + 1.8, sy - 1.6
    add(7.9, 'steel', rrect(nx - 1.9, ny - 3.8, nx + 1.5, ny + 1.2, 0.4), body)
    add(8, 'suit', union(ellipse(hx + 0.4, sy + 2.8, 5.4, 5.0), rrect(hx - 4.8, sy + 1.4, hx + 5.4, hy + 2.6, 2.6)), body)
    add(8.3, 'mark', tape(False), body)
    add(8.3, 'tick', tape(True), body)
    arm(12, True)
    return parts, []


class HeadPlace(NamedTuple):
    """Where a frame's head goes: which head, the canvas cell of its neck, turned by `spin` degrees about it, or mirrored."""
    view: str
    row: int
    column: int
    spin: float = 0
    mirrored: bool = False


def add_board(add, board):
    """The skateboard: `x` and `dy` move it, `tilt` turns it on its back wheels, `yaw` about the upright, 90 with its nose
    toward us, and `roll` about its long axis, its grip toward us first. We look at it from the height of its deck."""
    cx, cy = FRONT_X + board.get('x', 0), DECK_TOP + DECK / 2 + board.get('dy', 0)
    c, s = math.cos(math.radians(board.get('roll', 0))), math.sin(math.radians(board.get('roll', 0)))
    cos_yaw, sin_yaw = math.cos(math.radians(board.get('yaw', 0))), math.sin(math.radians(board.get('yaw', 0)))
    turns = [(*axle(board), board['tilt'])] if 'tilt' in board else []

    def slab(low, high, inset=0.0):
        """The deck between two heights in it."""
        def half_width(a):
            end = max(0, (abs(a) - (DECK_LENGTH - DECK_WIDTH)) / DECK_WIDTH)
            return DECK_WIDTH * math.sqrt(max(0, 1 - end * end)) - inset

        def covers(a, y):
            kick = c * KICK * max(0, (abs(a) - KICK_FROM) / (DECK_LENGTH - KICK_FROM))
            reach = abs(s) * half_width(a)
            return abs(a) <= DECK_LENGTH and min(low * c, high * c) - reach < cy - y - kick <= max(low * c, high * c) + reach

        def test(x, y):
            if not sin_yaw:
                return covers(x - cx, y)
            return any(abs((a * cos_yaw - (x - cx)) / sin_yaw) <= half_width(a) and covers(a, y)
                       for a in (DECK_LENGTH * (k / 24 - 1) for k in range(49)))
        return test

    grip_shows = s >= 0 and not sin_yaw
    add(5.0 if grip_shows else 5.1, 'maple', slab(-DECK / 2, DECK / 2 - GRIP), turns)
    add(5.1 if grip_shows else 5.0, 'grip', slab(DECK / 2 - GRIP, DECK / 2), turns)
    for end in (-1, 1):
        x = cx + end * AXLE * cos_yaw
        if s > 0.7:
            for side in (-1, 1):      # the trucks' bolts, two and two
                y = cy - side * 1.3 * s
                add(5.2, 'bolt', rrect(x - 1.5, y - 0.35, x + 1.5, y + 0.35, 0), turns)
        hub = cy + WHEEL_DOWN * c
        half = 0.8 * abs(cos_yaw) + WHEEL_OUT * abs(sin_yaw)
        add(5.15 if s < -0.3 else 4.9, 'truck', union(     # the hanger between the wheels, and what holds it to the deck
            rrect(x - half, hub - 3 * abs(s) - 0.4, x + half, hub + 3 * abs(s) + 0.4, 0),
            rrect(x - half, min(cy, hub), x + half, max(cy, hub), 0)), turns)
        for side in (-1, 1):
            across = side * WHEEL_OUT
            wx, wy = x - across * sin_yaw, cy + WHEEL_DOWN * c + across * s
            hx, hy = WHEEL * abs(cos_yaw) + WHEEL_WIDTH * abs(sin_yaw), WHEEL * abs(c) + WHEEL_WIDTH * abs(s)
            depth = -WHEEL_DOWN * s + across * c
            if turns:       # upright and on the grid, as a wheel looks alike however it is turned
                wx, wy = rot(wx, wy, *turns[0])
                wx, wy = (math.floor((wx + OFFX) * SCALE) + 0.5) / SCALE - OFFX, (math.floor((wy + OFFY) * SCALE) + 0.5) / SCALE - OFFY
            shape = ellipse(wx, wy, WHEEL, WHEEL) if not s and not sin_yaw else rrect(wx - hx, wy - hy, wx + hx, wy + hy, 0.9)
            add(5.3 if depth > 0 else 4.8, 'wheel', shape)


def add_front_body(add, hx, hy, sy, turned):
    """His roomy hoodie facing us, over the hood behind the neck, with the pocket, the ribbed band, the neck and the
    hood's two edges, the chest turned by `turned` to a side."""
    add(7, 'hoodie', ellipse(hx + 0.3 * turned, sy - 0.3, 7.4, 3.5))
    add(8, 'hoodie', union(ellipse(hx, sy + 4, 7.6, 5.4), rrect(hx - 6.9, sy + 2, hx + 6.9, hy + 0.8, 3)))
    pocket = hx + turned
    add(8.1, 'hoodie', union(rrect(pocket - 3.6, hy - 5.6, pocket + 3.6, hy - 0.6, 1), rrect(pocket - 4.8, hy - 3.4, pocket + 4.8, hy - 0.6, 1)))
    add(8.2, 'hoodie', rrect(hx - 6.4, hy + 0.2, hx + 6.4, hy + 2.2, 0.8))
    add(8.4, 'skin', ellipse(hx + 0.6 * turned, sy - 0.6, 2.9, 2.6))
    for side in (-1, 1):
        add(8.6, 'hoodie', capsule(hx + side * 5.4 + 0.5 * turned, sy - 0.2, hx + side * 0.8 + turned, sy + 2.6, 1.5, 1.2))


def build_ride(p):
    """The shapes of him sideways on the board, his chest to us, or his `back`, his head's place and the pictures stamped
    under and over it, as build_front() gives them. `feet` places the left and the right ankle of the picture, `toes` says
    how far each shoe points to the right, `knees` how far each knee is out, `hunch` how far the shoulders sink, and `arms`
    turns the upper arm and the forearm of each side out from hanging down."""
    hx, hy = FRONT_X, HIP_Y + p['dy']
    sy = hy - 14.0 + p.get('hunch', 0)
    turned = 1.6 * p['twist']
    parts = []
    body = [(hx, hy, p['lean'])]

    def add(z, mat, test, turns=()):
        parts.append((z, mat, Shape(test, turns)))

    def add_body(z, mat, test):
        add(z, mat, test, body)

    for side, (ax, ay, pitch), toe, out in zip((-1, 1), p['feet'], p['toes'], p['knees'], strict=True):
        sx, kx, ky = hx + side * 3.2, (hx + side * 3.2 + ax) / 2 + side * out, (hy + ay) / 2 - 0.6
        add(3, 'jeans', union(capsule(sx, hy + 0.4, kx, ky, 3.7, 3.7), capsule(kx, ky, ax, ay - 3.4, 3.7, 3.6)))
        turns = [(ax, ay, pitch)]
        left, right = ax - 2.7 + min(0, toe), ax + 2.7 + max(0, toe)
        add(4.4, 'shoe', rrect(left, ay - 1.4, right, ay + 3.0, 1.6), turns)
        add(4.5, 'sole', rrect(left - 0.1, ay + 2.6, right + 0.1, ay + 3.8, 0.5), turns)
        add(4.6, 'jeans', capsule(ax - 1.4, ay - 2.8, ax + 1.0, ay - 2.8, 3.0), turns)
    add(3.2, 'jeans', rrect(hx - 6.2, hy - 1, hx + 6.2, hy + 3.4, 2.5), body)

    if p.get('back'):
        add_body(8, 'hoodie', union(ellipse(hx, sy + 4, 7.6, 5.4), rrect(hx - 6.9, sy + 2, hx + 6.9, hy + 0.8, 3)))
        add_body(8.2, 'hoodie', rrect(hx - 6.4, hy + 0.2, hx + 6.4, hy + 2.2, 0.8))
    else:
        add_front_body(add_body, hx, hy, sy, turned)
    for side, (up, fore) in zip((-1, 1), p['arms'], strict=True):
        ox, oy = hx + side * 5.6, sy + 2.4
        ex, ey = ox + side * UPPER * math.sin(math.radians(up)), oy + UPPER * math.cos(math.radians(up))
        dx, dy = side * math.sin(math.radians(fore)), math.cos(math.radians(fore))
        wx, wy = ex + FORE * dx, ey + FORE * dy
        add_body(12, 'hoodie', union(capsule(ox, oy, ex, ey, 2.7), capsule(ex, ey, wx, wy, 2.7, 2.4)))
        add_body(12.1, 'hoodie', capsule(wx - dx, wy - dy, wx, wy, 2.0))
        add_body(12.2, 'skin', ellipse(wx + 1.5 * dx, wy + 1.5 * dy, 1.75, 1.75))
    add_board(add, p['board'])

    def cell(x, y):
        x, y = rot(x, y, *body[0])
        return round((y + OFFY) * SCALE), math.floor((x + OFFX) * SCALE)
    head = HeadPlace(p['head'], *cell(hx + 0.5 * abs(turned), sy - 2.2))
    if p.get('back'):
        row, column = cell(hx + turned, sy - 1.8)
        return parts, head, [], [(HOOD_BACK, row, column - len(HOOD_BACK[0]) // 2)]
    row, column = cell(hx + turned, sy + 3.8)
    return parts, head, [(HOOD_STRINGS, row, column - 2)], []


def build_front(p):
    """The shapes of him sitting and facing us, as build() gives them, his head's place, and the pictures stamped under the
    head, the hood's two strings, and over it, none, each with its row and column. `swing` says how far the left and the
    right shin of the picture swing toward us, 0 to 1, and `twist` how far his chest turns, -1 (left, his head mirrored) to
    1 (right); `arms` places the two arms."""
    hx, hy = FRONT_X, HIP_Y + p['dy']
    sy = hy - 14.0     # shoulder
    turned = 1.6 * p.get('twist', 0)
    parts = []

    def add(z, mat, test):
        parts.append((z, mat, Shape(test)))

    def on_grid(v):
        return round(v * SCALE) / SCALE

    def leg(side, swing):
        kx, ky = hx + side * 6.6, hy + 3.4
        ax, ay = on_grid(hx + side * (5.0 + 0.6 * swing)), on_grid(hy + 14.6 - 3.6 * swing)
        half = (4 + swing) / SCALE      # of the shoe's width; it grows and shows its sole as it comes toward us
        add(3, 'jeans', capsule(kx - side * 0.3, ky + 1, ax, ay - 3.2, 3.3, 3.5))
        add(4.4, 'shoe', rrect(ax - half, ay - 1.4, ax + half, ay + 3.4, 1.6))
        add(4.5, 'sole', rrect(ax - half, ay + 4 / SCALE, ax + half, ay + (6 + 2 * swing) / SCALE, 0.5))
        add(4.6, 'jeans', capsule(ax - 1.2, ay - 2.6, ax + 1.2, ay - 2.6, 2.7))
        # the thigh comes toward us, the knee before the hoodie's hem
        add(9, 'jeans', capsule(hx + side * 4.4, hy + 0.6, kx, ky, 3.3, 4.1))

    def arm(side, places):
        ox, oy = hx + side * 6.4, sy + 2.6
        ex, ey, wx, wy = places
        ex, ey, wx, wy = hx + side * ex, sy + ey, hx + side * wx, sy + wy
        length = math.hypot(wx - ex, wy - ey)
        dx, dy = (wx - ex) / length, (wy - ey) / length
        add(12, 'hoodie', union(capsule(ox, oy, ex, ey, 2.7), capsule(ex, ey, wx, wy, 2.7, 2.3)))
        add(12.1, 'hoodie', capsule(wx - dx, wy - dy, wx, wy, 2.0))
        add(12.2, 'skin', ellipse(wx + 1.5 * dx, wy + 1.7 * dy, 1.75, 1.75))

    add(3, 'jeans', rrect(hx - 6.5, hy - 1, hx + 6.5, hy + 3.6, 2.5))
    add_front_body(add, hx, hy, sy, turned)
    for side, swing, places in zip((-1, 1), p.get('swing', (0, 0)), p['arms'], strict=True):
        leg(side, swing)
        arm(side, places)

    def cell(x, y):
        return round((y + OFFY) * SCALE), math.floor((x + OFFX) * SCALE)
    row, column = cell(hx + turned, sy + 3.8)
    head = HeadPlace(p['head'], *cell(hx + 0.5 * turned, sy - 2.2), mirrored=turned < 0)
    return parts, head, [(HOOD_STRINGS, row, column - 2)], []


def rasterize(parts):
    grid = [[None] * W for _ in range(H)]   # (z, mat, part index)
    for i, (z, mat, shape) in enumerate(sorted(parts, key=lambda q: q[0])):
        for y in range(H):
            for x in range(W):
                if shape.contains((x + 0.5) / SCALE - OFFX, (y + 0.5) / SCALE - OFFY):
                    grid[y][x] = (z, mat, i)
    return grid


def shade(grid):
    out = [['.'] * W for _ in range(H)]
    cells = {}
    for y in range(H):
        for x in range(W):
            c = grid[y][x]
            if c:
                cells.setdefault(c[2], []).append((x, y))
    lx, ly = LIGHT
    for pts in cells.values():
        z, mat = grid[pts[0][1]][pts[0][0]][:2]
        outline, tones, own = MAT[mat]
        xs = [q[0] for q in pts]
        ys = [q[1] for q in pts]
        mx, my = (min(xs) + max(xs) + 1) / 2, (min(ys) + max(ys) + 1) / 2
        reach = (max(xs) - min(xs) + 1) / 2 * abs(lx) + (max(ys) - min(ys) + 1) / 2 * abs(ly)
        own_set = set(pts)
        for x, y in pts:
            edge = None
            for ddx, ddy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                nx, ny = x + ddx, y + ddy
                if not (0 <= nx < W and 0 <= ny < H) or grid[ny][nx] is None:
                    edge = 'out'
                    break
                if grid[ny][nx][0] < z:
                    edge = edge or 'line'
            if edge == 'out':
                out[y][x] = outline
                continue
            if edge == 'line':
                out[y][x] = tones[0]
                continue
            t = ((x + 0.5 - mx) * lx + (y + 0.5 - my) * ly) / max(reach, 1)
            t = max(-1, min(1, t))
            # rounding: cells next to the own outline facing the light get lighter, never darker
            near_light = 0 if (x + round(lx * 1.6), y + round(ly * 1.6)) in own_set else 1
            # cast shadow: a part in front within 2 cells toward the light
            shadow = False
            for k in (1, 2):
                sx_, sy_ = x + round(lx * k), y + round(ly * k)
                if mat != 'skin' and 0 <= sx_ < W and 0 <= sy_ < H and grid[sy_][sx_] and grid[sy_][sx_][0] > z + 0.5:
                    shadow = True
            level = own + 1.1 * t + 0.6 * near_light - (1.0 if shadow else 0)
            if mat == 'skin':
                level = max(level, own)
            level = int(round(max(0, min(len(tones) - 1, level))))
            out[y][x] = tones[level]
    return out


def tidy(out):
    """Lone cells: a cell none of whose four neighbours shares its char takes the most common neighbouring char, the
    first of a tie in the order right, left, below, above."""
    keep = {'P', 'E', 'D', '.'}
    for _ in range(2):
        for y in range(1, len(out) - 1):
            for x in range(1, len(out[0]) - 1):
                c = out[y][x]
                if c in keep:
                    continue
                ns = [out[y][x + 1], out[y][x - 1], out[y + 1][x], out[y - 1][x]]
                if c not in ns and '.' not in ns:
                    best = max(ns, key=ns.count)
                    if best not in keep:
                        out[y][x] = best
    return out


def trim(out):
    """Drops the cells that stick out alone, the sky on three sides of them."""
    alone = [(x, y) for y in range(1, H - 1) for x in range(1, W - 1) if out[y][x] != '.'
             and [out[y][x + 1], out[y][x - 1], out[y + 1][x], out[y - 1][x]].count('.') >= 3]
    for x, y in alone:
        out[y][x] = '.'
    return out


def load(name):
    return [r for r in (HERE / name).read_text().split('\n') if r]


# The expressions each view of the head has a face for, and the shapes his hair takes as it moves.
FACES = ('neutral', 'smile', 'joy', 'mischief', 'focus', 'effort', 'fright', 'wink', 'blink')
HAIR = ('still', 'back', 'stream', 'stream_up', 'forward', 'lifted', 'flying', 'pressed')
# Facing us, he runs nowhere: there his hair swings aside, lifts and settles, but does not stream.
HAIR_FACING = {'stream': 'back', 'stream_up': 'back', 'flying': 'lifted'}
SCALP = 'x'               # a cell of the skull that hair must cover


def load_stamps(name):
    """The hand-pixeled pictures of one file, each under a line [name column row] with the cell its top left corner takes."""
    stamps = {}
    for line in load(name):
        if line.startswith('['):
            *words, column, row = line.strip('[]').split()
            rows = []
            stamps[' '.join(words)] = rows, int(row), int(column)
        else:
            rows.append(line)
    return stamps


class HeadView(NamedTuple):
    """A view of the head: its stamps, all placed on the skull's grid, and the skull's cell that sits on the neck, column and
    row. `hair_of` names the view whose hair it wears if it is molded: its one still face, for every expression, is then
    part of its skull, its only stamp."""
    stamps: dict
    neck_column: int
    neck_row: int
    hair_of: str = ''


HEADS = {'side': HeadView(load_stamps('head_side.txt'), 16, 20), 'up': HeadView(load_stamps('head_up.txt'), 17, 19),
         'front': HeadView(load_stamps('head_front.txt'), 12, 21), 'quarter': HeadView(load_stamps('head_quarter.txt'), 12, 21),
         'dummy': HeadView(load_stamps('head_dummy.txt'), 16, 20, hair_of='side')}


def hair_stamp(view, shape):
    """The view that has the hair a view wears in this shape, and the name of its stamp there."""
    view = HEADS[view].hair_of or view
    return view, f'hair {shape if f"hair {shape}" in HEADS[view].stamps else HAIR_FACING[shape]}'


def face_stamp(view, face):
    """The name of a view's stamp that holds this face."""
    return 'skull' if HEADS[view].hair_of else f'face {face}'


@functools.lru_cache(maxsize=None)
def head(view, face='neutral', hair='still'):
    """A head put together: the skull with the ear, the face over it, and over both the hair, its fringe above the brow.
    Returns the picture and the cell of it that sits on the neck, column and row."""
    stamps, neck_column, neck_row, _ = HEADS[view]
    hair_view, hair = hair_stamp(view, hair)
    layers = [stamps['skull'], stamps[face_stamp(view, face)], HEADS[hair_view].stamps[hair]]
    top, left = min(row for _, row, _ in layers), min(column for _, _, column in layers)
    height = max(row + len(rows) for rows, row, _ in layers) - top
    width = max(column + len(rows[0]) for rows, _, column in layers) - left
    out = [['.'] * width for _ in range(height)]
    for rows, row, column in layers:
        stamp(out, rows, row - top, column - left)
    return [''.join(r) for r in out], neck_column - left, neck_row - top


@functools.lru_cache(maxsize=None)
def turned_head(view, face, hair, spin, mirrored):
    """That head turned clockwise by spin degrees about the neck, or mirrored."""
    picture, column, row = head(view, face, hair)
    if mirrored:
        return [line[::-1] for line in picture], len(picture[0]) - 1 - column, row
    return rot_grid(picture, spin, column, row)


HOOD = load('hood.txt')   # lies on the back; its top right cell sits HOOD_AT from the neck
HOOD_AT = (3, -2)
HOOD_BACK = load('hood_back.txt')     # hangs on his back, seen from behind
HOOD_STRINGS = ['G...G'] * 4 + ['G....']      # hang on his chest, seen from the front
HAND_WAVE = load('hand_wave.txt')
HAND_WRIST = (5, 11)      # the waving hand's wrist cell, column and row
# the hand with its fingers spread, pointing right and halfway up from there, each with its wrist cell
HANDS_CAST = ((load('hand_cast.txt'), 1, 5), (load('hand_cast_up.txt'), 2, 9))
HAND_MOUTH = load('hand_mouth.txt')   # over his mouth; its top left cell sits MOUTH_AT from the neck
MOUTH_AT = (2, -7)


def stamp(out, picture, row, column, keep=()):
    for y, line in enumerate(picture):
        for x, c in enumerate(line):
            if c != '.' and (column + x, row + y) not in keep and 0 <= row + y < len(out) and 0 <= column + x < len(out[0]):
                out[row + y][column + x] = c


def rot_grid(lines, deg, pc, pr):
    """Turns a pixel grid clockwise by deg about cell (pc, pr): exact quarter turns, then three shears for the rest,
    so every pixel survives. Returns the grid and where the pivot cell went."""
    g = [list(r) for r in lines]
    q = round(deg / 90) % 4
    for _ in range(q):
        h = len(g)
        g = [[g[h - 1 - y][x] for y in range(h)] for x in range(len(g[0]))]
        pc, pr = h - 1 - pr, pc
    a = math.radians(deg - round(deg / 90) * 90)
    if abs(a) < 1e-6:
        return [''.join(r) for r in g], pc, pr
    pad = 24      # room for the shears, for hair that flies too
    h, w = len(g) + 2 * pad, len(g[0]) + 2 * pad
    big = [['.'] * w for _ in range(h)]
    for y, r in enumerate(g):
        for x, c in enumerate(r):
            big[y + pad][x + pad] = c
    px, py = pc + pad, pr + pad

    def shear_x(g, k):
        out = [['.'] * w for _ in range(h)]
        for y in range(h):
            s = round((y - py) * k)
            for x in range(w):
                if 0 <= x - s < w:
                    out[y][x] = g[y][x - s]
        return out

    def shear_y(g, k):
        out = [['.'] * w for _ in range(h)]
        for x in range(w):
            s = round((x - px) * k)
            for y in range(h):
                if 0 <= y - s < h:
                    out[y][x] = g[y - s][x]
        return out

    t = -math.tan(a / 2)
    big = shear_x(shear_y(shear_x(big, t), math.sin(a)), t)
    return [''.join(r) for r in big], px, py


def cast_hand(hand):
    """The spread hand at its wrist, as a picture with its row and column, pointing on from the forearm, to the nearest
    eighth of a turn, so every cell stays as it was pixeled. A hand pointing left is the mirror image of one pointing right."""
    wx, wy, points = hand
    dx, dy = math.cos(math.radians(points)), math.sin(math.radians(points))
    eighths = round(math.degrees(math.atan2(dy, abs(dx))) / 45)      # down from level, -2 to 2
    picture, column, row = HANDS_CAST[eighths % 2]
    picture, column, row = rot_grid(picture, 90 * math.ceil(eighths / 2), column, row)
    if dx < 0:
        picture, column = [line[::-1] for line in picture], len(picture[0]) - 1 - column
    return picture, math.floor((wy + OFFY) * SCALE) - row, math.floor((wx + OFFX) * SCALE) - column


def place(p, wx, wy):
    """A body point, turned with the lean about the hip and with the spin about the pivot, in canvas units."""
    hx, hy = hip(p)
    wx, wy = rot(wx, wy, hx, hy, p.get('lean', 0))
    if p.get('spin'):
        wx, wy = rot(wx, wy, *pivot(p), p['spin'])
    return wx + OFFX, wy + OFFY


def neck(p):
    """The neck cell the head sits on."""
    hx, hy = hip(p)
    wx, wy = place(p, hx + 1.8, hy - 16.6)
    return round(wx * SCALE) + 1, round(wy * SCALE) - 1


class Headless(NamedTuple):
    """A frame without its head: the cells, the arm's cells the head goes behind, the head's place, and what lies over the
    head as (picture, row, column, cells kept free). `shift` lowers the whole frame by rows onto the floor."""
    cells: list
    arm: set
    head: HeadPlace
    over: list
    shift: int = 0


def draw(f):
    """Frame f without its head."""
    p = POSES[f][1]
    if p.get('front') or p.get('ride'):
        parts, place, under, over = build_ride(p) if p.get('ride') else build_front(p)
        out = tidy(shade(rasterize(parts)))
        if p.get('ride'):
            trim(out)
        for picture, row, column in under:
            stamp(out, picture, row, column)
        return Headless(out, set(), place, [(*s, ()) for s in over])
    suit = p.get('suit')
    parts, hands = build_suit(p) if suit else build(p)
    grid = rasterize(parts)
    out = tidy(shade(grid))
    if 'board' in p:
        trim(out)
    spin = p.get('spin', 0)
    nc, nr = neck(p)
    if p.get('cast'):
        far = {(x, y) for y in range(H) for x in range(W) if grid[y][x] and grid[y][x][0] > 1.5}
        stamp(out, *cast_hand(hands[0]), far)
    arm = {(x, y) for y in range(H) for x in range(W) if grid[y][x] and grid[y][x][0] >= 12}
    # the cuffed hood lies over the top of the shoulder, behind the arm only below it
    hood, hc, hr = rot_grid(HOOD, spin, len(HOOD[0]) - 1 - HOOD_AT[0], -HOOD_AT[1])
    over = [] if suit else [(hood, nr - hr, nc - hc, {c for c in arm if c[1] > nr + 3} if not spin else arm)]
    if p.get('cast'):
        over.append((*cast_hand(hands[1]), ()))
    elif p.get('giggle'):
        over.append((HAND_MOUTH, nr + MOUTH_AT[1], nc + MOUTH_AT[0], ()))
    elif hands:
        wx, wy, _ = hands[0]
        over.append((HAND_WAVE, round((wy + OFFY) * SCALE) - HAND_WRIST[1], round((wx + OFFX) * SCALE) - HAND_WRIST[0], ()))
    turn = spin + p.get('lean', 0) if suit else spin     # the dummy's head is one piece with its trunk
    drawn = Headless(out, arm, HeadPlace(p.get('head', 'side'), nr, nc, turn), over)
    if suit:
        over.extend(outline_gaps(drawn))
    if not p.get('grounded'):
        return drawn
    # a pose turned about its middle rests its lowest cell on the floor row, whatever his hair does
    return drawn._replace(shift=FLOOR_ROW - max(y for y, r in enumerate(wear(drawn)) if r.strip('.')))


def outline_gaps(drawn):
    """What closes the outline of the dummy's head where the turn has torn it, as cells to lay over the head: each of its other
    cells with the sky beside it, but where hair may hang over it."""
    outline, place, view = MAT['mold'][0], drawn.head, HEADS[drawn.head.view]
    skull, column, row = rot_grid(view.stamps['skull'][0], place.spin, view.neck_column, view.neck_row)
    looks = [wear(drawn, hair=hair) for hair in HAIR]
    gaps = []
    for y, line in enumerate(skull, place.row - row):
        for x, c in enumerate(line, place.column - column):
            if c in ('.', SCALP, outline) or (x, y) in drawn.arm or any(look[y][x] != c for look in looks):
                continue
            if any(look[y + dy][x + dx] == '.' for look in looks for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1))):
                gaps.append(([outline], y, x, ()))
    return gaps


def wear(drawn, face='neutral', hair='still'):
    """A frame draw() drew, with a head on: H + HAIR_ROOM rows of W chars, '.' for no cell."""
    out = [list(r) for r in drawn.cells]
    place = drawn.head
    picture, column, row = turned_head(place.view, face, hair, place.spin, place.mirrored)
    stamp(out, picture, place.row - row, place.column - column, drawn.arm)
    for picture, row, column, keep in drawn.over:
        stamp(out, picture, row, column, keep)
    return lowered(out, drawn.shift)


def lowered(cells, shift):
    """Rows of cells moved down by `shift`, in the room there is with the hair's."""
    blank = '.' * W
    return [''.join(cells[y - shift]) if 0 <= y - shift < len(cells) else blank for y in range(H + HAIR_ROOM)]


# The looks a frame is tested in: every face with still hair, then every shape of his hair with a neutral face.
LOOKS = [(face, 'still') for face in FACES] + [('neutral', hair) for hair in HAIR]


@functools.lru_cache(maxsize=None)
def reach(view, spin, mirrored):
    """The cells, from the neck, that a head covers in any of its looks."""
    heads = [turned_head(view, *look, spin, mirrored) for look in LOOKS]
    return {(x - column, y - row) for picture, column, row in heads for y, line in enumerate(picture) for x, c in enumerate(line) if c != '.'}


def over(c):
    """The char of a body's cell of color c that lies over the head."""
    return chr(0xE000 + ord(c))


def body(drawn):
    """A frame draw() drew, without the head: rows of chars as wear() gives them, each cell that lies over the head, where
    any look of it reaches, given by over()."""
    out = [list(r) for r in drawn.cells]
    in_front = set(drawn.arm)
    for picture, row, column, keep in drawn.over:
        stamp(out, picture, row, column, keep)
        in_front |= {(column + x, row + y) for y, line in enumerate(picture) for x, c in enumerate(line)
                     if c != '.' and (column + x, row + y) not in keep}
    place = drawn.head
    for x, y in in_front & {(place.column + dx, place.row + dy) for dx, dy in reach(place.view, place.spin, place.mirrored)}:
        if out[y][x] == '.':
            raise ValueError(f'nothing at {x}, {y} to lie over the head')
        out[y][x] = over(out[y][x])
    return lowered(out, drawn.shift)


def draw_all():
    """Every frame without its head, in the order of NAMES, drawn in parallel."""
    with concurrent.futures.ProcessPoolExecutor() as pool:
        return list(pool.map(draw, range(len(POSES))))


# A frame's cells, row by row through its box, go into the Java source as runs of one color: a char for the color's
# index in the palette, 0 for no cell, then a char for the run's length, 1 to RUN_MAX. Both chars count from RUN_BASE.
RUN_BASE = '#'
RUN_MAX = ord('~') - ord(RUN_BASE) + 1


def box(rows):
    """The smallest box around a frame's cells: left, top, width, height."""
    ys = [y for y, r in enumerate(rows) if r.strip('.')]
    xs = [x for r in rows for x, c in enumerate(r) if c != '.']
    return min(xs), min(ys), max(xs) - min(xs) + 1, max(ys) - min(ys) + 1


def encode(cells, palette):
    """The runs of a string of palette chars, '.' for no cell."""
    out = []
    i = 0
    while i < len(cells):
        n = 1
        while i + n < len(cells) and cells[i + n] == cells[i] and n < RUN_MAX:
            n += 1
        out.append(chr(ord(RUN_BASE) + (0 if cells[i] == '.' else palette.index(cells[i]) + 1)))
        out.append(chr(ord(RUN_BASE) + n - 1))
        i += n
    return ''.join(out)


def decode(runs, palette):
    """The palette chars encode() made the runs from."""
    out = []
    for c, n in zip(runs[::2], runs[1::2], strict=True):
        index = ord(c) - ord(RUN_BASE)
        out.append(('.' if index == 0 else palette[index - 1]) * (ord(n) - ord(RUN_BASE) + 1))
    return ''.join(out)


def constants(enum):
    """The constants of an enum in Pixelguy, in their order."""
    listed = re.search(r'enum ' + enum + r' \{(.*?)[;}]', PIXELGUY.read_text(encoding='utf-8'), re.S).group(1)
    return re.findall(r'(?<![.\w])[A-Z_]+\b', listed)


def check_constants(enum, names):
    """Fails unless the names are those of an enum in Pixelguy, in its order."""
    if [n.upper() for n in names] != constants(enum):
        raise ValueError(f'the names must be the constants of Pixelguy.{enum} in order: {constants(enum)}')


def java_string(s):
    return '"' + s.replace('\\', '\\\\') + '"'


def palette_of(pal, *pictures):
    """The chars of pal that the pictures use, in its order."""
    used = {c for rows in pictures for r in rows for c in r}
    palette = [c for c in pal if c in used]
    if used - set(palette) - {'.'}:
        raise ValueError(f'chars missing from the palette: {sorted(used - set(palette) - {"."})}')
    return palette


def java_array(palette, pal):
    """A Java array of the colors that the chars of `palette` have in `pal`, from index 1; index 0 is no color."""
    return '{0, ' + ', '.join('0xFF%02X%02X%02X' % pal[c] for c in palette) + '}'


def java_colors(palette, pal):
    """The Java constants of the runs' first char and of the colors."""
    return [
        '    /** The first char of a run. */',
        f"    static final char RUN_BASE = '{RUN_BASE}';",
        '    /** The colors, opaque ARGB, from index 1; index 0 is no cell. */',
        f'    static final int[] PALETTE = {java_array(palette, pal)};',
    ]


def java_cells(what, names, boxed, boxes, runs):
    """The Java constants of pictures: their names, their boxes and their cells. `what` they are and where they are `boxed`
    goes into the comments."""
    return [
        f"    /** Each {what}'s name, for messages. */",
        '    static final String[] NAMES = {' + ', '.join(java_string(n) for n in names) + '};',
        f"    /** Each {what}'s box {boxed}: left, top, width, height. */",
        '    static final int[][] BOXES = {' + ', '.join('{%d, %d, %d, %d}' % b for b in boxes) + '};',
        f"    /** Each {what}'s cells, as runs. */",
        '    static final String[] RUNS = {',
        *[f'        {java_string(r)},' for r in runs],
        '    };',
    ]


def boxed_runs(picture, palette):
    """A picture's box and the runs of the cells in it."""
    left, top, w, h = box(picture)
    return (left, top, w, h), encode(''.join(row[left:left + w] for row in picture[top:top + h]), palette)


def java_tables(frames, names, pal):
    """The Java constants PixelFrames reads: the run base, the palette, the frames' names, their boxes and their cells."""
    palette = palette_of(pal, *frames)
    boxes, runs = zip(*(boxed_runs(frame, palette) for frame in frames), strict=True)
    return [*java_colors(palette, pal), *java_cells('frame', names, 'in the canvas', boxes, runs)]


OVER_HEAD = 32         # what a body's cell adds to its color's index where it lies over the head


def head_palette(frames):
    """His colors, for the frames wear() gives, and for the stamps, which use no others."""
    return palette_of(PAL, *frames, *(without_scalp(rows) for view in HEADS.values() for rows, _, _ in view.stamps.values()))


def without_scalp(rows):
    """A skull without the cells that hair always covers."""
    return [line.replace(SCALP, '.') for line in rows]


def shears(spin):
    """How rot_grid() turns by spin degrees: the quarter turns, and how far a row shifts for each row from the pivot, twice,
    and in between a column for each column."""
    quarters = round(spin / 90)
    rest = math.radians(spin - quarters * 90)
    return quarters % 4, 0.0 - math.tan(rest / 2), math.sin(rest)


def java_heads(palette):
    """The source of PixelguyHeads: the skulls, faces and hair of every view of the head."""
    check_constants('Face', FACES)
    check_constants('Hair', HAIR)
    names, boxes, runs = [], [], []
    for view, (stamps, neck_column, neck_row, _) in HEADS.items():
        for name, (rows, row, column) in stamps.items():
            (left, top, w, h), cells = boxed_runs(without_scalp(rows), palette)
            names.append(f'{view} {name}')
            boxes.append((left + column - neck_column, top + row - neck_row, w, h))
            runs.append(cells)

    def index(view, name):
        return names.index(f'{view} {name}')

    def table(rows):
        return '{' + ', '.join('{' + ', '.join(map(str, row)) + '}' for row in rows) + '};'
    return '\n'.join([
        '// SPDX-License-Identifier: Apache-2.0',
        '// Generated by tools/pixelguy/author.py; do not edit. Change the stamps there and run it again.',
        'package io.github.thomasschulze.casita.render;',
        '',
        '/**',
        " * The stamps Pixelguy's head is put together from in each of its views, facing right or us: " + ', '.join(HEADS) + '.',
        ' * The skull comes first, with the ear, the face over it, and over both the hair. The dummy, which faces right, is the',
        " * crash test dummy he once is: it wears the side view's hair, and its one face is part of its skull, which stands for",
        ' * all of them. The cells are runs as in {@link PixelguyFrames}, in its colors, each box counted from the cell that sits',
        ' * on the neck.',
        ' */',
        'final class PixelguyHeads {',
        *java_cells('stamp', names, 'from the neck', boxes, runs),
        "    /** Each view's skull. */",
        '    static final int[] SKULLS = {' + ', '.join(str(index(view, 'skull')) for view in HEADS) + '};',
        "    /** Each view's faces, in the order of {@code Pixelguy.Face}. */",
        '    static final int[][] FACES = ' + table([index(view, face_stamp(view, face)) for face in FACES] for view in HEADS),
        "    /** Each view's shapes of the hair, in the order of {@code Pixelguy.Hair}; some views use one for two. */",
        '    static final int[][] HAIR = ' + table([index(*hair_stamp(view, shape)) for shape in HAIR] for view in HEADS),
        '',
        '    private PixelguyHeads() { }',
        '}',
        '',
    ])


def java_looks(drawn, palette):
    """The source of the tests' PixelguyLooks: a check sum over each frame in all its looks."""
    index = str.maketrans({'.': 0, **{c: i + 1 for i, c in enumerate(palette)}})
    sums = [zlib.crc32(''.join(row for look in LOOKS for row in wear(frame, *look)).translate(index).encode('latin-1')) for frame in drawn]
    rows = [', '.join('0x%08X' % c for c in sums[i:i + 10]) for i in range(0, len(sums), 10)]
    return '\n'.join([
        '// SPDX-License-Identifier: Apache-2.0',
        '// Generated by tools/pixelguy/author.py; do not edit.',
        'package io.github.thomasschulze.casita.render;',
        '',
        "/** What tools/pixelguy/author.py puts together from Pixelguy's frames and heads, as check sums. */",
        'final class PixelguyLooks {',
        '    /**',
        "     * The CRC-32 of each frame: the color index of each cell, row by row through the canvas and the hair's room below",
        '     * it, with every face and still hair, then with a neutral face and every shape of the hair.',
        '     */',
        '    static final int[] SUMS = {',
        *[f'        {row},' for row in rows],
        '    };',
        '',
        '    private PixelguyLooks() { }',
        '}',
        '',
    ])


def java_frames(drawn, palette):
    """The source of PixelguyFrames for the frames draw_all() drew: his bodies, and where each one's head goes."""
    check_constants('Move', MOVES)
    boxes, runs = zip(*(boxed_runs(body(frame), [*palette, *[None] * (OVER_HEAD - len(palette)), *map(over, palette)]) for frame in drawn), strict=True)
    turns = sorted({shears(frame.head.spin)[1:] for frame in drawn})
    heads = [(list(HEADS).index(frame.head.view), frame.head.column, frame.head.row + frame.shift, int(frame.head.mirrored),
              shears(frame.head.spin)[0], turns.index(shears(frame.head.spin)[1:])) for frame in drawn]
    lines = [
        '// SPDX-License-Identifier: Apache-2.0',
        '// Generated by tools/pixelguy/author.py; do not edit. Change the poses or stamps there and run it again.',
        'package io.github.thomasschulze.casita.render;',
        '',
        'import io.github.thomasschulze.casita.animation.Pixelguy;',
        '',
        '/**',
        f" * Pixelguy's frames, facing right, each cut from a canvas {W} by {H} cells whose column {HIP_COLUMN} is his hip and",
        f' * whose row {FLOOR_ROW} his soles fill when he stands, and each without its head, which {{@link PixelguyHeads}} has. A',
        ' * frame keeps the smallest box around its cells, and those cells row by row as runs of one color: a char for the',
        ' * index in {@link #PALETTE}, 0 for no cell, then a char for the length less one, both counted from',
        f" * '{RUN_BASE}'.",
        ' */',
        'final class PixelguyFrames {',
        '    /** The canvas the frames are cut from, in cells. */',
        f'    static final int CANVAS_WIDTH = {W};',
        f'    static final int CANVAS_HEIGHT = {H};',
        "    /** The canvas column of Pixelguy's hip, which his x places. */",
        f'    static final int HIP_COLUMN = {HIP_COLUMN};',
        "    /** The canvas row his soles fill when he stands, its bottom on the floor; a toe tipped down reaches below it. */",
        f'    static final int FLOOR_ROW = {FLOOR_ROW};',
        '    /** How many rows below the canvas his hair may hang down as he stands on his hands. */',
        f'    static final int HAIR_ROOM = {HAIR_ROOM};',
        "    /** What a cell's index is higher by where it lies over the head: an arm, the hood, a hand. */",
        f'    static final int OVER_HEAD = {OVER_HEAD};',
        *java_colors(palette, PAL),
        *java_cells('frame', NAMES, 'in the canvas', boxes, runs),
        '    /**',
        "     * Each frame's head: its view in {@link PixelguyHeads}, the column and row of the neck in the canvas, 1 if it is",
        '     * mirrored, then how it turns about the neck: the quarter turns clockwise and the rest in {@link #SHEARS}.',
        '     */',
        '    static final int[][] HEADS = {' + ', '.join('{%d, %d, %d, %d, %d, %d}' % h for h in heads) + '};',
        '    /** How far a row shifts for each row below the neck, then a column down for each column right of it, then a row again. */',
        '    static final double[][] SHEARS = {' + ', '.join('{%r, %r}' % turn for turn in turns) + '};',
        '    /** The frames of each move, in the order of {@link Pixelguy.Move}. */',
        '    private static final int[][] MOVES = {',
        *[f'        {{{", ".join(str(NAMES.index(n)) for n in names)}}}, // {move}' for move, names in MOVES.items()],
        '    };',
        '',
        '    private PixelguyFrames() { }',
        '',
        '    /** The frames of a move, as indices into the arrays above; shared, so only to read. */',
        '    static int[] of(Pixelguy.Move move) { return MOVES[move.ordinal()]; }',
        '}',
        '',
    ]
    return '\n'.join(lines)


def java_sources(drawn):
    """Every Java file this tool writes, with its source, for the frames draw_all() drew."""
    palette = head_palette([wear(frame) for frame in drawn])
    return {JAVA: java_frames(drawn, palette), HEADS_JAVA: java_heads(palette), LOOKS_JAVA: java_looks(drawn, palette)}


def main():
    for path, source in java_sources(draw_all()).items():
        path.write_text(source, encoding='utf-8', newline='\n')
        print(f'{path.relative_to(ROOT)} written, {len(source)} chars')


if __name__ == '__main__':
    main()
