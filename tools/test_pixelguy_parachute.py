"""Check that ParachuteFrames.java holds the frames tools/pixelguy/parachute.py draws, and that they fit Pixelguy's own."""
import sys
import unittest
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent / 'pixelguy'))
import author  # noqa: E402
import parachute  # noqa: E402

LANDED = [n for n in parachute.NAMES if n == 'heap' or n.startswith('gather')]


class ParachuteTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.frames = dict(zip(parachute.NAMES, parachute.render_all(), strict=True))

    def test_the_java_source_holds_the_frames_the_tool_draws(self):
        self.assertTrue(parachute.JAVA.exists(), 'run python3 tools/pixelguy/parachute.py')
        self.assertEqual(parachute.JAVA.read_text(encoding='utf-8'), parachute.java_source(list(self.frames.values())),
                         'ParachuteFrames.java is out of date: run python3 tools/pixelguy/parachute.py')

    def test_no_frame_is_cut_off_by_the_canvas(self):
        for name, rows in self.frames.items():
            left, top, width, height = author.box(rows)
            self.assertTrue(left > 0 and top > 0 and left + width < parachute.W and top + height <= parachute.FLOOR_ROW + 1, name)

    def test_the_lines_meet_in_his_hands_however_he_swings(self):
        column, row = int(parachute.HANDS[0]), int(parachute.HANDS[1])
        for name in (n for n in self.frames if n.startswith('open')):
            self.assertIn(self.frames[name][row][column], 'O', name)
        for i in range(5):
            guy = author.wear(author.draw(author.NAMES.index(f'parachute{i}')))
            around = {guy[row - parachute.FLOOR_ROW + author.FLOOR_ROW + dy][column - parachute.HIP_COLUMN + author.HIP_COLUMN + dx]
                      for dx in (-1, 0, 1) for dy in (0, 1, 2)}
            self.assertTrue(around & set('Kks'), f'a hand in parachute{i}: {around}')

    def test_it_lands_on_the_floor_within_61_cells_of_his_hip(self):
        for name in LANDED:
            left, top, width, height = author.box(self.frames[name])
            self.assertEqual(top + height - 1, parachute.FLOOR_ROW, name)
            self.assertGreaterEqual(left, parachute.HIP_COLUMN - 61, name)

    def test_gathered_it_gets_narrower_hand_over_hand(self):
        widths = [author.box(self.frames[name])[2] for name in LANDED]
        self.assertEqual(widths, sorted(widths, reverse=True))
        self.assertLess(widths[-1], widths[0] / 1.8)


if __name__ == '__main__':
    unittest.main()
