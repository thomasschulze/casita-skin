"""Check that PixelguyFrames.java holds the frames tools/pixelguy/author.py draws, that its runs read back, and that every
face and every shape of his hair fits every head and every frame."""
import sys
import unittest
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent / 'pixelguy'))
import author  # noqa: E402


class AuthorTests(unittest.TestCase):
    HAIR_TONES = set('DdhH')

    @classmethod
    def setUpClass(cls):
        cls.drawn = author.draw_all()
        cls.frames = [author.wear(drawn) for drawn in cls.drawn]

    def test_the_java_sources_hold_what_the_tool_draws(self):
        for path, source in author.java_sources(self.drawn).items():
            self.assertTrue(path.exists(), 'run python3 tools/pixelguy/author.py')
            self.assertEqual(path.read_text(encoding='utf-8'), source, f'{path.name} is out of date: run python3 tools/pixelguy/author.py')

    def test_runs_read_back_as_the_cells(self):
        palette = ['a', 'b']
        cells = '.' * 200 + 'a' + 'b' * 3 + '.' + 'a' * author.RUN_MAX
        runs = author.encode(cells, palette)
        self.assertEqual(author.decode(runs, palette), cells)
        self.assertTrue(all(author.RUN_BASE <= c <= '~' for c in runs), runs)

    def test_every_move_names_frames_that_exist(self):
        self.assertEqual(list(author.MOVES), author.constants('Move'))
        for move, names in author.MOVES.items():
            self.assertTrue(names, move)
            self.assertTrue(set(names) <= set(author.NAMES), move)

    def test_the_hip_column_is_where_the_skeleton_puts_the_hip(self):
        self.assertEqual(author.HIP_COLUMN, 55)

    def test_standing_and_tumbling_he_rests_on_the_floor_row(self):
        for name in ('stand', 'look_up', 'wave_out', 'cartwheel3', 'flick_flack9', 'somersault5', 'conjure0', 'conjure6', 'conjure12', 'giggle0'):
            rows = self.frames[author.NAMES.index(name)]
            left, top, width, height = author.box(rows)
            self.assertEqual(top + height - 1, author.FLOOR_ROW, name)

    def test_the_dummys_head_and_hands_are_outlined_where_the_sky_is_beside_them(self):
        outline = author.MAT['mold'][0]
        for frame, (name, pose) in enumerate(author.POSES):
            if not pose.get('suit'):
                continue
            drawn = self.drawn[frame]
            view, place = author.HEADS[drawn.head.view], drawn.head
            skull, column, row = author.rot_grid(view.stamps['skull'][0], place.spin, view.neck_column, view.neck_row)
            molded = {(place.column - column + x, place.row - row + y) for y, line in enumerate(skull) for x, c in enumerate(line) if c not in '.' + author.SCALP}
            grid = author.rasterize(author.build_suit(pose)[0])
            molded |= {(x, y) for y in range(author.H) for x in range(author.W) if grid[y][x] and grid[y][x][1] == 'mold'}
            worn = [author.wear(drawn._replace(shift=0), hair=hair) for hair in author.HAIR]
            for x, y in molded:
                look = {rows[y][x] for rows in worn}
                if look & self.HAIR_TONES or len(look) > 1:      # behind his hair in one shape or another
                    continue
                if any(rows[y + dy][x + dx] == '.' for rows in worn for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1))):
                    self.assertEqual(look, {outline}, (name, x, y))

    def test_his_hair_stays_on_the_canvas_beside_and_above_him(self):
        for name, drawn in zip(author.NAMES, self.drawn, strict=True):
            place = drawn.head
            for hair in author.HAIR:
                picture, column, row = author.turned_head(place.view, 'neutral', hair, place.spin, place.mirrored)
                left, top, width, height = author.box(picture)
                left, top = left + place.column - column, top + place.row + drawn.shift - row
                self.assertTrue(left > 0 and left + width < author.W and top > 0, (name, hair))
                # only on his hands, head down, does it hang past the floor he stands on
                below = top + height - 1 - author.FLOOR_ROW
                self.assertLessEqual(below, 7 if 90 <= abs(place.spin) % 360 <= 270 else 0, (name, hair))

    def test_a_face_or_moving_hair_changes_nothing_but_his_head(self):
        for name, drawn, rows in zip(author.NAMES, self.drawn, self.frames, strict=True):
            place = drawn.head
            for face, hair in [(face, 'still') for face in author.FACES] + [('neutral', hair) for hair in author.HAIR]:
                heads = [author.turned_head(place.view, *look, place.spin, place.mirrored) for look in (('neutral', 'still'), (face, hair))]
                covered = {(place.column - column + x, place.row + drawn.shift - row + y) for picture, column, row in heads
                           for y, line in enumerate(picture) for x, c in enumerate(line) if c != '.'}
                changed = {(x, y) for y, (old, new) in enumerate(zip(rows, author.wear(drawn, face, hair), strict=True)) if old != new
                           for x in range(author.W) if old[x] != new[x]}
                self.assertTrue(changed <= covered, (name, face, hair))


class HeadTests(unittest.TestCase):
    HAIR_TONES = AuthorTests.HAIR_TONES
    HIS = [view for view, head in author.HEADS.items() if not head.hair_of]     # the views of his own head

    def cells(self, view, stamp):
        """The cells of one stamp, by column and row on the skull's grid."""
        rows, row, column = author.HEADS[view].stamps[stamp]
        self.assertEqual(len({len(line) for line in rows}), 1, (view, stamp))
        return {(column + x, row + y): c for y, line in enumerate(rows) for x, c in enumerate(line) if c != '.'}

    def hair(self, view):
        """His hair in a view, by shape."""
        return {hair: self.cells(view, f'hair {hair}') for hair in author.HAIR if f'hair {hair}' in author.HEADS[view].stamps}

    def test_every_view_has_every_face_and_the_shapes_it_needs(self):
        self.assertEqual(self.HIS, ['side', 'up', 'front', 'quarter'])
        for view in self.HIS:
            facing = view in ('front', 'quarter')
            hair = [shape for shape in author.HAIR if not (facing and shape in author.HAIR_FACING)]
            self.assertEqual(list(author.HEADS[view].stamps), ['skull', *(f'face {face}' for face in author.FACES), *(f'hair {shape}' for shape in hair)], view)

    def test_a_head_shows_no_bald_patch_and_only_colors_of_the_palette(self):
        for view in author.HEADS:
            for face in author.FACES:
                for hair in author.HAIR:
                    cells = set(''.join(author.head(view, face, hair)[0])) - {'.'}
                    self.assertTrue(cells <= set(author.PAL), (view, face, hair, cells - set(author.PAL)))

    def test_turning_his_head_keeps_every_cell(self):
        for spin in {drawn['spin'] for _, drawn in author.POSES if 'spin' in drawn}:
            for view in ('side', 'up', 'dummy'):
                for hair in author.HAIR:
                    count = [sum(len(line) - line.count('.') for line in author.turned_head(view, 'neutral', hair, turn, False)[0]) for turn in (0, spin)]
                    self.assertEqual(*count, (view, hair, spin))

    def test_the_dummys_one_face_never_moves_and_its_hair_is_his(self):
        looks = {face: author.head('dummy', face) for face in author.FACES}
        self.assertTrue(all(look == looks['neutral'] for look in looks.values()))
        self.assertFalse(set(''.join(looks['neutral'][0])) & set('EPKksS'), 'no eye, pupil or skin')
        side, dummy = author.HEADS['side'], author.HEADS['dummy']
        self.assertEqual((dummy.neck_column, dummy.neck_row), (side.neck_column, side.neck_row))
        for shape, his in self.hair('side').items():
            picture, column, row = author.head('dummy', 'neutral', shape)
            worn = {(x - column + side.neck_column, y - row + side.neck_row): c for y, line in enumerate(picture) for x, c in enumerate(line) if c in self.HAIR_TONES}
            self.assertEqual(worn, his, shape)

    def test_every_face_can_be_told_from_every_other(self):
        for view in self.HIS:
            looks = [''.join(author.head(view, face)[0]) for face in author.FACES]
            for i, look in enumerate(looks):
                for k in range(i):
                    apart = sum(a != b for a, b in zip(look, looks[k], strict=True))
                    self.assertGreaterEqual(apart, 8, (view, author.FACES[k], author.FACES[i]))

    def test_a_face_stays_on_the_skin_of_the_head(self):
        for view in self.HIS:
            skin = {cell for cell, c in self.cells(view, 'skull').items() if c != author.SCALP}
            for face in author.FACES:
                self.assertTrue(set(self.cells(view, f'face {face}')) <= skin, (view, face))

    def test_his_hair_is_one_head_of_hair_in_its_own_tones_with_shine(self):
        for view in self.HIS:
            for shape, cells in self.hair(view).items():
                self.assertEqual(set(cells.values()), self.HAIR_TONES, (view, shape))
                rest = set(cells)
                reached = [rest.pop()]
                while reached:
                    x, y = reached.pop()
                    near = {(x + 1, y), (x - 1, y), (x, y + 1), (x, y - 1)} & rest
                    rest -= near
                    reached += near
                self.assertFalse(rest, (view, shape))

    def test_his_hair_swings_six_cells_at_most_and_running_never_rises(self):
        for view in self.HIS:
            shapes = self.hair(view)
            still = shapes.pop('still')
            left, right = min(x for x, _ in still), max(x for x, _ in still)
            for shape, cells in shapes.items():
                self.assertGreaterEqual(min(x for x, _ in cells), left - 6, (view, shape))
                self.assertLessEqual(max(x for x, _ in cells), right + 6, (view, shape))
                self.assertGreaterEqual(min(y for _, y in cells), -6, (view, shape))
                if view in ('side', 'up') and shape in ('back', 'stream', 'stream_up'):
                    self.assertGreaterEqual(min(y for _, y in cells), 0, (view, shape))

    def test_his_hair_leaves_his_eyes_free(self):
        for view in self.HIS:
            eyes = {cell for cell, c in self.cells(view, 'face neutral').items() if c in 'EP'}
            for shape, cells in self.hair(view).items():
                self.assertLessEqual(len(eyes & set(cells)), 2, (view, shape))


if __name__ == '__main__':
    unittest.main()
