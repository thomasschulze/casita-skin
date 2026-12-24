"""Check that the preview skill's show script opens pictures without holding on to the viewer, or says why it cannot."""
import os
import signal
import subprocess
import sys
import tempfile
import time
import unittest
from pathlib import Path

SCRIPT = Path(__file__).resolve().parent.parent / '.claude/skills/preview/scripts/show.py'
OPENER = 'open' if sys.platform == 'darwin' else 'xdg-open'


@unittest.skipIf(sys.platform == 'win32', 'Windows opens files itself, without a command to stand in for')
class ShowTest(unittest.TestCase):
    """The PATH holds nothing but the opener a test puts there, so no test opens a window."""

    def setUp(self):
        directory = tempfile.TemporaryDirectory()
        self.addCleanup(directory.cleanup)
        self.folder = Path(directory.name).resolve()
        self.log = self.folder / 'opened'
        self.pictures = [self.folder / name for name in ('sheet.png', 'an act.webp')]
        for picture in self.pictures:
            picture.touch()

    def show(self, *files, opener=None, display=':fake'):
        """Runs show.py in the folder, with a shell script {opener} as the desktop's opener."""
        commands = self.folder / 'bin'
        commands.mkdir()
        if opener:
            (commands / OPENER).write_text(f'#!/bin/sh\necho "$$ $1" >>"{self.log}"\n{opener}\n')
            (commands / OPENER).chmod(0o755)
        env = {name: value for name, value in os.environ.items() if name not in ('DISPLAY', 'WAYLAND_DISPLAY')}
        env.update({'PATH': str(commands)}, **({'DISPLAY': display} if display else {}))
        return subprocess.run([sys.executable, str(SCRIPT), *map(str, files)], cwd=self.folder, env=env, capture_output=True, text=True)

    def opened(self):
        """The process ID of the opener and the path it got, for each file; the viewers start on their own, so it waits."""
        deadline = time.monotonic() + 10
        while time.monotonic() < deadline:
            lines = self.log.read_text().splitlines() if self.log.exists() else []
            if len(lines) == len(self.pictures):
                break
            time.sleep(0.05)
        return [(int(line.split(' ', 1)[0]), line.split(' ', 1)[1]) for line in lines]

    def assert_names_the_pictures(self, result):
        self.assertEqual(result.returncode, 0, result.stderr)
        self.assertEqual(result.stdout.splitlines(), [f'Preview: {picture}' for picture in self.pictures])

    def test_every_file_is_opened_and_named_by_its_absolute_path(self):
        result = self.show('sheet.png', self.pictures[1], opener='exit 0')
        self.assert_names_the_pictures(result)
        self.assertEqual(result.stderr, '')
        self.assertCountEqual([path for _, path in self.opened()], map(str, self.pictures))

    def test_the_viewer_stays_open_in_a_session_of_its_own(self):
        self.assert_names_the_pictures(self.show(*self.pictures, opener='exec /bin/sleep 60'))
        for viewer, _ in self.opened():
            self.assertEqual(os.getsid(viewer), viewer)
            os.kill(viewer, signal.SIGTERM)

    def test_a_missing_file_is_an_error_and_nothing_opens(self):
        result = self.show('sheet.png', 'gone.webp', opener='exit 0')
        self.assertNotEqual(result.returncode, 0)
        self.assertIn(str(self.folder / 'gone.webp'), result.stderr)
        self.assertEqual(result.stdout, '')
        self.assertFalse(self.log.exists())

    @unittest.skipIf(sys.platform == 'darwin', 'macOS has no display variable')
    def test_without_a_display_it_names_the_files_only(self):
        result = self.show(*self.pictures, opener='exit 0', display=None)
        self.assert_names_the_pictures(result)
        self.assertIn('could not be opened', result.stderr)
        self.assertFalse(self.log.exists())

    def test_without_an_opener_it_names_the_files_only(self):
        result = self.show(*self.pictures)
        self.assert_names_the_pictures(result)
        self.assertIn('could not be opened', result.stderr)

    def test_an_opener_that_fails_is_reported(self):
        result = self.show(*self.pictures, opener='exit 3')
        self.assert_names_the_pictures(result)
        self.assertIn('could not be opened', result.stderr)


if __name__ == '__main__':
    unittest.main()
