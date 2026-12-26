"""Check which tests the suite runs for the names it is given and whose output it shows, without starting one: a real run would start this file again."""
import contextlib
import io
from pathlib import Path
import subprocess
import unittest
from unittest import mock

import test as suite

ROOT = Path(__file__).resolve().parents[1]
RAIN = 'io.github.thomasschulze.casita.render.RainTest'


class NamedTestsTest(unittest.TestCase):
    def setUp(self):
        self.exit_code = 0
        self.platform = self.replace(suite, 'android_platform', return_value=Path('android.jar'))
        self.compile = self.replace(suite, 'compile_java')
        self.run = self.replace(suite.subprocess, 'run', side_effect=self.finished)

    def replace(self, target, name, **answer):
        patch = mock.patch.object(target, name, **answer)
        self.addCleanup(patch.stop)
        return patch.start()

    def finished(self, command, **_):
        return subprocess.CompletedProcess(command, self.exit_code, stdout=f'output of {command[-1]}\n', stderr='')

    def started(self, *names):
        """What the suite starts for {names}: the last word of each command, a test class or the path of a script."""
        self.run.reset_mock()
        self.output, self.errors = io.StringIO(), io.StringIO()
        with contextlib.redirect_stdout(self.output), contextlib.redirect_stderr(self.errors):
            suite.main(list(names))
        return sorted(call.args[0][-1] for call in self.run.call_args_list)

    def test_a_class_is_named_by_its_full_name_or_its_end(self):
        for name in ('RainTest', 'render.RainTest', RAIN):
            with self.subTest(name):
                self.assertEqual(self.started(name), [RAIN])

    def test_several_names_run_each_class_once_and_no_script(self):
        self.assertEqual(self.started('RainTracesTest', 'RainTest', 'render.RainTest'),
                         [RAIN, 'io.github.thomasschulze.casita.render.RainTracesTest'])

    def test_an_unknown_name_is_an_error_and_nothing_runs(self):
        # A typo, half a word, a helper without tests, a script and an empty name, each beside one that exists.
        for name in ('render.RainTst', 'ainTest', 'DrawnHouse', 'test_lint.py', ''):
            with self.subTest(name):
                with self.assertRaises(SystemExit) as stopped:
                    self.started('RainTest', name)
                self.assertEqual(stopped.exception.code, 2)
                self.assertIn(name, self.errors.getvalue())
                for step in (self.platform, self.compile, self.run):
                    step.assert_not_called()

    def test_without_a_name_every_class_and_every_script_runs(self):
        classes, scripts = list((ROOT / 'tests').rglob('*Test.java')), list((ROOT / 'tools').glob('test_*.py'))
        started = self.started()
        self.assertEqual(len(started), len(classes) + len(scripts))
        self.assertEqual({name.rsplit('.', 1)[-1] for name in started if not name.endswith('.py')}, {path.stem for path in classes})
        self.assertEqual({name for name in started if name.endswith('.py')}, {str(path) for path in scripts})

    def test_a_passed_class_shows_its_output_only_if_it_was_named(self):
        self.started('RainTest')
        self.assertEqual(self.output.getvalue(), f'ok   {RAIN}\noutput of {RAIN}\n')
        self.started()
        self.assertIn(f'ok   {RAIN}\n', self.output.getvalue())
        self.assertNotIn(f'output of {RAIN}\n', self.output.getvalue())

    def test_a_named_class_that_fails_fails_the_run(self):
        self.exit_code = 1
        with self.assertRaises(SystemExit) as stopped:
            self.started('RainTest')
        self.assertEqual(stopped.exception.code, '1 of 1 tests failed.')
        self.assertEqual(self.output.getvalue().count(f'output of {RAIN}\n'), 1)


if __name__ == '__main__':
    unittest.main()
