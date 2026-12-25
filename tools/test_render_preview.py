"""Check what render_preview.py makes of the name of an act, its weather and its times, without drawing one."""
import subprocess
import sys
import tempfile
import unittest
from pathlib import Path

SCRIPT = Path(__file__).resolve().parent / 'render_preview.py'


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

    def test_a_time_after_the_end_is_refused(self):
        self.assertIn('There is no frame at 90000 ms: WINK', self.refusal('--act', 'wink', '--night', '--at', '40', '90000'))

    def test_weather_night_and_times_need_an_act(self):
        for option in (['--weather', 'rain'], ['--night'], ['--at', '40']):
            with self.subTest(option):
                self.assertIn('--weather, --night and --at need --act', self.refusal(*option))


if __name__ == '__main__':
    unittest.main()
