"""Check that PixelguyFrames.java holds the frames tools/pixelguy/author.py draws, and that its runs read back."""
import sys
import unittest
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent / 'pixelguy'))
import author  # noqa: E402


class AuthorTests(unittest.TestCase):
    def test_the_java_source_holds_the_frames_the_tool_draws(self):
        self.assertTrue(author.JAVA.exists(), 'run python3 tools/pixelguy/author.py')
        written = author.JAVA.read_text(encoding='utf-8')
        self.assertEqual(written, author.java_source(author.render_all()),
                         'PixelguyFrames.java is out of date: run python3 tools/pixelguy/author.py')

    def test_runs_read_back_as_the_cells(self):
        palette = ['a', 'b']
        cells = '.' * 200 + 'a' + 'b' * 3 + '.' + 'a' * author.RUN_MAX
        runs = author.encode(cells, palette)
        self.assertEqual(author.decode(runs, palette), cells)
        self.assertTrue(all(author.RUN_BASE <= c <= '~' for c in runs), runs)

    def test_every_move_names_frames_that_exist(self):
        self.assertEqual(list(author.MOVES), author.move_names())
        for move, names in author.MOVES.items():
            self.assertTrue(names, move)
            self.assertTrue(set(names) <= set(author.NAMES), move)

    def test_the_hip_column_is_where_the_skeleton_puts_the_hip(self):
        self.assertEqual(author.HIP_COLUMN, 55)


if __name__ == '__main__':
    unittest.main()
