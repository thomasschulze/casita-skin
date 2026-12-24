"""Check what render_preview.py makes of the name of an act, without drawing one."""
import subprocess
import sys
import tempfile
import unittest
from pathlib import Path

SCRIPT = Path(__file__).resolve().parent / 'render_preview.py'


class RenderActTest(unittest.TestCase):
    def test_a_wrong_name_lists_the_acts_and_draws_nothing(self):
        with tempfile.TemporaryDirectory() as out:
            result = subprocess.run([sys.executable, str(SCRIPT), '--act', 'winc', '--out', out], capture_output=True, text=True, errors='replace')
            self.assertNotEqual(result.returncode, 0)
            self.assertIn('winc', result.stderr)
            self.assertIn('WINK', result.stderr)
            self.assertNotIn('Traceback', result.stderr)
            self.assertEqual(list(Path(out).iterdir()), [])


if __name__ == '__main__':
    unittest.main()
