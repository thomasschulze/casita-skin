"""Check that SportsCarFrames.java and TireSmokeFrames.java paint, cell for cell, the frames tools/pixelguy/sports_car.py
and tire_smoke.py draw, without a seam between their rectangles, and that body, wheels and driver fit together."""
import sys
import unittest
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent / 'pixelguy'))
import author  # noqa: E402
import layers  # noqa: E402
import sports_car  # noqa: E402
import tire_smoke  # noqa: E402

OFFSET = (sports_car.W - sports_car.LENGTH) // 2


def seams(rectangles, frame, palette):
    """The borders between two cells through which something else shows: no rectangle covers the border
    from both sides, or the last that does is of neither color."""
    # Four times as fine as the cells: a reach is one step, and a border runs between two steps.
    fine = {}
    for i, (_, left, top, width, height, reach) in enumerate(rectangles):
        for y in range(4 * top - (reach & layers.UP != 0), 4 * (top + height) + (reach & layers.DOWN != 0)):
            for x in range(4 * left - (reach & layers.LEFT != 0), 4 * (left + width) + (reach & layers.RIGHT != 0)):
                fine.setdefault((x, y), []).append(i)

    def alike(one, other):
        return all(abs(a - b) <= layers.ALIKE for a, b in zip(palette[one], palette[other], strict=True))

    found = []
    for y, row in enumerate(frame):
        for x, char in enumerate(row):
            for dx, dy in ((1, 0), (0, 1)):
                if char == '.' or x + dx == len(row) or y + dy == len(frame) or frame[y + dy][x + dx] == '.':
                    continue
                for along in (1, 2):
                    here = (4 * x + 3, 4 * y + along) if dx else (4 * x + along, 4 * y + 3)
                    there = (here[0] + dx, here[1] + dy)
                    # What lies on both sides of the border seals it, and the last fill that does shows through it.
                    sealing = [i for i in fine[here] if i in fine[there]]
                    shows = rectangles[sealing[-1]][0] if sealing else None
                    if not sealing or not (alike(shows, char) or alike(shows, frame[y + dy][x + dx])):
                        found.append((x, y, dx))
    return found


class SportsCarTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.frames = dict(zip(sports_car.NAMES, sports_car.render_all(), strict=True))

    def test_the_java_source_paints_the_frames_the_tool_draws(self):
        frames = list(self.frames.values())
        chars = layers.used(frames, sports_car.PAL)
        layouts = layers.java_layouts(sports_car.JAVA, chars)
        self.assert_paints(layouts, frames, sports_car.PAL)
        self.assertEqual(sports_car.JAVA.read_text(encoding='utf-8'), sports_car.java_source(layouts, chars), sports_car.JAVA.name)

    def test_the_java_source_paints_the_smoke_the_tool_draws(self):
        layouts = layers.java_layouts(tire_smoke.JAVA, list(tire_smoke.PAL))
        self.assert_paints(layouts, tire_smoke.render_all(), tire_smoke.PAL)
        self.assertEqual(tire_smoke.JAVA.read_text(encoding='utf-8'), tire_smoke.java_source(layouts), tire_smoke.JAVA.name)

    def assert_paints(self, layouts, frames, palette):
        self.assertEqual(len(layouts), len(frames))
        for i, (rectangles, frame) in enumerate(zip(layouts, frames, strict=True)):
            self.assertEqual(layers.painted(rectangles, len(frame[0]), len(frame)), frame, f'frame {i} is out of date: run the tool')
            self.assertEqual(seams(rectangles, frame, palette), [], f'frame {i} shows seams')

    def test_the_body_keeps_to_its_208_cells_and_clears_the_floor(self):
        for name in sports_car.BODIES:
            left, top, width, height = author.box(self.frames[name])
            self.assertGreaterEqual(left, OFFSET, name)
            self.assertLessEqual(left + width, OFFSET + sports_car.LENGTH, name)
            self.assertGreater(top, 0, name)
            self.assertLess(top + height - 1, sports_car.FLOOR_ROW - 1, name)

    def test_standing_level_it_is_208_by_58_cells_with_its_wheels(self):
        left, top, width, _ = author.box(self.frames['body2'])
        self.assertEqual((left, width), (OFFSET, 208))
        self.assertAlmostEqual(sports_car.FLOOR_ROW + 1 - top, 58, delta=1)

    def test_every_wheel_stands_on_the_floor(self):
        for name in sports_car.WHEELS:
            _, top, _, height = author.box(self.frames[name])
            self.assertEqual(top + height - 1, sports_car.FLOOR_ROW, name)

    def test_no_sky_shows_in_an_arch_and_no_wheel_above_the_body(self):
        wheel = self.frames['roll0']
        for name in sports_car.BODIES:
            body = self.frames[name]
            for axle, half in ((sports_car.REAR_AXLE, 16), (sports_car.FRONT_AXLE, 16)):
                for x in range(axle + OFFSET - half, axle + OFFSET + half):
                    behind = [r[x - axle - OFFSET + sports_car.MIDDLE_COLUMN] for r in wheel]
                    arch = next(y for y in range(sports_car.FLOOR_ROW - sports_car.TIRE, 0, -1) if body[y][x] != '.')
                    self.assertNotIn('.', behind[arch + 1:sports_car.FLOOR_ROW - sports_car.TIRE], f'{name}: sky in column {x}')
                    fender = next(y for y in range(arch, 0, -1) if body[y][x] == '.')
                    self.assertEqual(set(behind[:fender + 1]), {'.'}, f'{name}: the wheel shows over column {x}')

    def test_his_head_shows_at_the_window_in_every_look(self):
        for name, pitch in sports_car.BODIES.items():
            for view in ('side', 'quarter', 'front'):
                still = sports_car.driven(self.frames[name], pitch, view, 'neutral', 'still')
                self.assertGreaterEqual(sum(r.count('P') for r in still), 4, f'his eye, {name}, {view}')
                for face, hair in author.LOOKS:
                    driven = sports_car.driven(self.frames[name], pitch, view, face, hair)
                    changed = sum(a != b for now, empty in zip(driven, self.frames[name], strict=True) for a, b in zip(now, empty, strict=True))
                    self.assertGreater(changed, 200, f'{name}, {view}, {face}, {hair}')
                    if (face, hair) != ('neutral', 'still') and face != 'neutral':
                        self.assertNotEqual(driven, still, f'{face} shows, {name}, {view}')

    def test_the_cars_own_colors_come_first_and_he_has_none_of_them(self):
        chars = layers.used(self.frames.values(), sports_car.PAL)
        self.assertEqual(set(chars[:len(sports_car.OWN)]), set(sports_car.OWN))
        heads = {c for view in author.HEADS for look in author.LOOKS for row in author.head(view, *look)[0] for c in row}
        self.assertEqual(heads & set(sports_car.OWN), set())

    def test_the_palette_has_at_most_24_colors(self):
        self.assertLessEqual(len({c for rows in self.frames.values() for r in rows for c in r} - {'.'}), 24)


if __name__ == '__main__':
    unittest.main()
