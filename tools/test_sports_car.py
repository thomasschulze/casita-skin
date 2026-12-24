"""Check that SportsCarFrames.java holds the frames tools/pixelguy/sports_car.py draws, and that body, wheels and driver
fit together."""
import sys
import unittest
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent / 'pixelguy'))
import author  # noqa: E402
import sports_car  # noqa: E402

OFFSET = (sports_car.W - sports_car.LENGTH) // 2


class SportsCarTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.frames = dict(zip(sports_car.NAMES, sports_car.render_all(), strict=True))

    def test_the_java_source_holds_the_frames_the_tool_draws(self):
        self.assertTrue(sports_car.JAVA.exists(), 'run python3 tools/pixelguy/sports_car.py')
        self.assertEqual(sports_car.JAVA.read_text(encoding='utf-8'), sports_car.java_source(list(self.frames.values())),
                         'SportsCarFrames.java is out of date: run python3 tools/pixelguy/sports_car.py')

    def test_the_body_keeps_to_its_208_cells_and_clears_the_floor(self):
        for name in sports_car.BODIES:
            left, top, width, height = author.box(self.frames[name])
            self.assertGreaterEqual(left, OFFSET, name)
            self.assertLessEqual(left + width, OFFSET + sports_car.LENGTH, name)
            self.assertGreater(top, 0, name)
            self.assertLess(top + height - 1, sports_car.FLOOR_ROW - 1, name)

    def test_standing_level_it_is_208_by_58_cells_with_its_wheels(self):
        left, top, width, _ = author.box(self.frames['to_us'])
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

    def test_his_eye_shows_at_the_window(self):
        for name in sports_car.BODIES:
            eyes = sum(r.count('P') for r in self.frames[name])
            self.assertGreaterEqual(eyes, 4, name)

    def test_the_palette_has_at_most_24_colors(self):
        self.assertLessEqual(len({c for rows in self.frames.values() for r in rows for c in r} - {'.'}), 24)


if __name__ == '__main__':
    unittest.main()
