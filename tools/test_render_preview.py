"""Check what render_preview.py makes of the name of an act, its weather, its date and its times, without drawing one, and that
SHEETS.md of the preview skill has a row for every picture of a full render."""
import re
import subprocess
import sys
import tempfile
import unittest
from pathlib import Path

SCRIPT = Path(__file__).resolve().parent / 'render_preview.py'
RENDERER = SCRIPT.parent / 'preview/io/github/thomasschulze/casita/preview/RenderPreview.java'
SHEETS = SCRIPT.parents[1] / '.claude/skills/preview/SHEETS.md'


class RenderActTest(unittest.TestCase):
    def refusal(self, *arguments):
        """What the script says when it refuses {arguments}, having drawn nothing."""
        with tempfile.TemporaryDirectory() as out:
            result = subprocess.run([sys.executable, str(SCRIPT), *arguments, '--out', out], capture_output=True, text=True, errors='replace')
            self.assertNotEqual(result.returncode, 0)
            self.assertNotIn('Traceback', result.stderr)
            self.assertNotIn('Exception', result.stderr)
            self.assertEqual(list(Path(out).iterdir()), [])
            return result.stderr

    def test_a_wrong_name_lists_the_acts_and_draws_nothing(self):
        said = self.refusal('--act', 'winc')
        self.assertIn('winc', said)
        self.assertIn('WINK', said)

    def test_a_wrong_weather_lists_the_weathers_and_draws_nothing(self):
        said = self.refusal('--act', 'wink', '--weather', 'rian')
        self.assertIn('There is no weather rian.', said)
        self.assertIn('RAIN', said)

    def test_an_act_that_does_not_play_in_the_weather_says_where_it_does(self):
        self.assertIn('HAPPY does not play in RAIN. It plays in SUNNY, SNOW.', self.refusal('--act', 'happy', '--weather', 'rain'))

    def test_a_wrong_date_is_refused(self):
        self.assertIn('There is no date 02-30. A date is MM-DD, from 01-01 to 12-31.', self.refusal('--act', 'wink', '--date', '02-30'))

    def test_a_time_after_the_end_is_refused(self):
        self.assertIn('There is no frame at 90000 ms: WINK', self.refusal('--act', 'wink', '--night', '--at', '40', '90000'))

    def test_a_time_too_large_for_java_is_refused_like_any_other(self):
        self.assertIn('There is no frame at 9223372036854775808 ms.', self.refusal('--act', 'wink', '--at', '9223372036854775808'))

    def test_a_second_at_adds_to_the_first(self):
        self.assertIn('There is no frame at 90000 ms: WINK', self.refusal('--act', 'wink', '--at', '90000', '--at', '40'))

    def test_weather_night_date_and_times_need_an_act(self):
        for option in (['--weather', 'rain'], ['--night'], ['--date', '10-27'], ['--at', '40']):
            with self.subTest(option):
                self.assertIn('--weather, --night, --date and --at need --act', self.refusal(*option))


class SheetsTest(unittest.TestCase):
    def test_every_file_of_a_full_render_has_a_row_and_every_row_a_file(self):
        written = {*re.findall(r'new File\(previews, "([^"]+)"\)', RENDERER.read_text(encoding='utf-8')),
                   *re.findall(r"^animation\(.*out / '([^']+)'\)", SCRIPT.read_text(encoding='utf-8'), re.MULTILINE)}
        self.assertLessEqual({'casita-sheet.png', 'frames', 'casita.webp'}, written)
        first_cells = re.findall(r'^\|([^|]+)\|', SHEETS.read_text(encoding='utf-8'), re.MULTILINE)
        # A folder's name ends at its slash, also when a pattern for the folders in it follows.
        described = {name.split('/')[0] for cell in first_cells for name in re.findall(r'`([^`]+)`', cell)}
        self.assertEqual(described, written)


if __name__ == '__main__':
    unittest.main()
