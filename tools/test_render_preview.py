"""Check what render_preview.py makes of the name of an act, the options for its look and its times, without drawing one, that
ended by SIGTERM it clears up after itself, and that SHEETS.md of the preview skill has a row for every picture of a full
render."""
import os
import re
import signal
import subprocess
import sys
import tempfile
import time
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

    def test_an_act_that_needs_the_night_sky_is_refused_under_a_sun_that_hides_it(self):
        self.assertIn('SHOOTING_STAR does not play with the sun at 5.0 degrees. It needs the night sky, from -6 degrees down.',
                      self.refusal('--act', 'shooting_star', '--sun', '5'))

    def test_a_wrong_argument_is_named_before_an_act_that_does_not_play(self):
        said = self.refusal('--act', 'shooting_star', '--sun', '5', '--size', '0x5')
        self.assertIn('There is no size 0x5.', said)
        self.assertNotIn('does not play', said)

    def test_an_animation_that_could_need_more_memory_than_there_is_is_refused(self):
        # A wrong act, so that nothing is drawn if the limit goes.
        said = self.refusal('--act', 'winc', '--size', '3840x2160')
        self.assertIn('error: --size 3840x2160 is too large for an animation: it may have no more pixels than 1200x1920. Use --at for single frames.', said)
        for allowed in (['1200x1920'], ['3840x2160', '--at', '0']):
            with self.subTest(allowed):
                self.assertIn('There is no act winc.', self.refusal('--act', 'winc', '--size', *allowed))

    def test_a_time_after_the_end_is_refused(self):
        self.assertIn('There is no frame at 90000 ms: WINK', self.refusal('--act', 'wink', '--night', '--at', '40', '90000'))

    def test_a_time_too_large_for_java_is_refused_like_any_other(self):
        self.assertIn('There is no frame at 9223372036854775808 ms.', self.refusal('--act', 'wink', '--at', '9223372036854775808'))

    def test_a_second_at_adds_to_the_first(self):
        self.assertIn('There is no frame at 90000 ms: WINK', self.refusal('--act', 'wink', '--at', '90000', '--at', '40'))

    def test_the_options_of_an_act_need_one(self):
        for option in (['--weather', 'rain'], ['--night'], ['--sun', '-5'], ['--date', '10-27'], ['--size', '1080x1920'], ['--no-soft-light'], ['--at', '40']):
            with self.subTest(option):
                self.assertIn(f'error: {option[0]} needs --act', self.refusal(*option))


class ClearUpTest(unittest.TestCase):
    @unittest.skipIf(os.name == 'nt', 'Windows ends a process without a signal')
    def test_ended_by_sigterm_it_leaves_nothing_behind(self):
        with tempfile.TemporaryDirectory() as directory:
            temp, out = Path(directory) / 'temp', Path(directory) / 'out'
            temp.mkdir()
            run = subprocess.Popen([sys.executable, str(SCRIPT), '--act', 'wink', '--out', str(out)],
                                   env={**os.environ, 'TMPDIR': str(temp)},
                                   stdout=subprocess.PIPE, stderr=subprocess.STDOUT, text=True, errors='replace')
            # Once javac writes the first classes, its own folder and the script's are both there.
            deadline = time.monotonic() + 60
            while not list(temp.glob('casita-preview-*/io')) and run.poll() is None and time.monotonic() < deadline:
                time.sleep(0.05)
            run.send_signal(signal.SIGTERM)
            said = run.communicate(timeout=30)[0]
            self.assertEqual(run.returncode, 143, said)
            self.assertEqual([*temp.iterdir(), *out.iterdir()], [])


class SheetsTest(unittest.TestCase):
    def test_every_file_of_a_full_render_has_a_row_and_every_row_a_file(self):
        written = {*re.findall(r'\(previews,\s*"([^"]+)"', RENDERER.read_text(encoding='utf-8')),
                   *re.findall(r"out / '([^']+\.webp)'", SCRIPT.read_text(encoding='utf-8'))}
        first_cells = re.findall(r'^\|([^|]+)\|', SHEETS.read_text(encoding='utf-8'), re.MULTILINE)
        # A folder's name ends at its slash, also when a pattern for the folders in it follows.
        described = {name.split('/')[0] for cell in first_cells for name in re.findall(r'`([^`]+)`', cell)}
        self.assertEqual(described, written)


if __name__ == '__main__':
    unittest.main()
