"""Check that the preview skill's frames script shows the frames of an animation at the right times."""
import importlib.util
import subprocess
import sys
import tempfile
import unittest
from pathlib import Path

SCRIPT = Path(__file__).resolve().parent.parent / '.claude/skills/preview/scripts/frames.py'
SIZE = (640, 400)
# One color a frame, 40 ms each. The encoder joins the four blue ones, so from there on a frame's index is not its time.
COLORS = ['red', 'blue', 'blue', 'blue', 'blue', 'lime', 'yellow', 'black', 'white', 'cyan', 'magenta', 'gray']


@unittest.skipUnless(importlib.util.find_spec('PIL'), 'needs Pillow, as the preview does')
class PreviewFramesTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        from PIL import Image

        from preview_webp import write_webp
        directory = tempfile.TemporaryDirectory()
        cls.addClassCleanup(directory.cleanup)
        cls.animation, cls.sheet = Path(directory.name) / 'act.webp', Path(directory.name) / 'frames.png'
        write_webp([Image.new('RGB', SIZE, color) for color in COLORS], cls.animation)

    def frames(self, *times):
        self.sheet.unlink(missing_ok=True)
        return subprocess.run([sys.executable, str(SCRIPT), str(self.animation), str(self.sheet), *map(str, times)],
                              capture_output=True, text=True)

    def assert_sheet(self, result, size, colors):
        """The sheet is {size} large and its cells, up to four in a row, show {colors}."""
        from PIL import Image, ImageColor
        self.assertEqual(result.returncode, 0, result.stderr)
        columns = min(4, len(colors))
        with Image.open(self.sheet) as sheet:
            self.assertEqual(sheet.size, size)
            width, height = size[0] / columns, size[1] / -(-len(colors) // columns)
            for index, color in enumerate(colors):
                shown = sheet.convert('RGB').getpixel((int(width * (index % columns + 0.5)), int(height * (index // columns + 0.5))))
                for channel, wanted in zip(shown, ImageColor.getrgb(color), strict=True):
                    self.assertAlmostEqual(channel, wanted, delta=12, msg=f'cell {index} is {shown}, not {color}')  # WebP is lossy.

    def test_one_time_gives_the_frame_shown_then_at_full_size(self):
        for time, color in ((0, 'red'), (39, 'red'), (40, 'blue'), (199, 'blue'), (200, 'lime'), (479, 'gray')):
            with self.subTest(time):
                self.assert_sheet(self.frames(time), SIZE, [color])

    def test_one_frame_of_a_wide_screen_keeps_its_size_too(self):
        from PIL import Image

        from preview_webp import write_webp
        wide = self.animation.with_name('wide.webp')
        write_webp([Image.new('RGB', (2560, 100), color) for color in ('red', 'lime')], wide)
        subprocess.run([sys.executable, str(SCRIPT), str(wide), str(self.sheet), '40'], check=True, capture_output=True)
        with Image.open(self.sheet) as sheet:
            self.assertEqual(sheet.size, (2560, 100))

    def test_the_sheet_has_up_to_four_columns_and_never_enlarges_a_frame(self):
        self.assert_sheet(self.frames(0, 200), (1280, 400), ['red', 'lime'])
        self.assert_sheet(self.frames(0, 200, 240, 280), (1920, 300), ['red', 'lime', 'yellow', 'black'])
        self.assert_sheet(self.frames(0, 200, 240, 280, 320), (1920, 600), ['red', 'lime', 'yellow', 'black', 'white'])

    def test_given_times_keep_their_order(self):
        result = self.frames(440, 0, 200, 0, 100)
        self.assert_sheet(result, (1920, 600), ['gray', 'red', 'lime', 'red', 'blue'])
        self.assertEqual(result.stdout.splitlines(), [f'Frames: {self.sheet}', 'Row 1: 440, 0, 200, 0 ms', 'Row 2: 100 ms'])

    def test_without_times_it_shows_twelve_moments_from_the_first_frame_to_the_last(self):
        result = self.frames()
        self.assert_sheet(result, (1920, 900), COLORS)
        self.assertEqual(result.stdout.splitlines()[1:],
                         ['Row 1: 0, 40, 80, 120 ms', 'Row 2: 160, 200, 240, 280 ms', 'Row 3: 320, 360, 400, 440 ms'])

    def test_a_time_outside_the_animation_is_an_error_that_names_its_length(self):
        for time in (480, 5000, -1):
            with self.subTest(time):
                result = self.frames(0, time)
                self.assertEqual(result.returncode, 2, result.stderr)
                self.assertIn(f'{time} ms', result.stderr)
                self.assertIn('480 ms long', result.stderr)
                self.assertFalse(self.sheet.exists())


if __name__ == '__main__':
    unittest.main()
