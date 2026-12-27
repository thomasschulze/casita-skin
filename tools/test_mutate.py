"""Check what mutate.py says of errors that the tests of a small scratch repo notice or miss, and that it leaves the repo as it is."""
import os
import shutil
import signal
import subprocess
import sys
import tempfile
import time
import unittest
from pathlib import Path

TOOLS = Path(__file__).resolve().parent
SUMS = """READY = True


def add(a, b):
    return a + b


def double(a):
    a = 2 * a
    return a
"""
TEST_SUMS = """import os
import unittest

import sums

with open(os.environ['STARTS'], 'a') as starts:
    print('started', file=starts)


class AddTest(unittest.TestCase):
    def test_two_and_two_are_four(self):
        self.assertEqual(sums.add(2, 2), 4)


@unittest.skipUnless(sums.READY, 'not ready')
class DoubleTest(unittest.TestCase):
    def test_twice_three_is_six(self):
        self.assertEqual(sums.double(3), 6)


if __name__ == '__main__':
    unittest.main()
"""


def error(old, new, test='test_sums.py', file='tools/sums.py'):
    """One error of a list, as TOML."""
    return f"[[error]]\nfile = '{file}'\nold = '''{old}'''\nnew = '''{new}'''\ntest = '{test}'\n"


@unittest.skipIf(sys.version_info < (3, 11), 'mutate.py needs Python 3.11')
class MutateTest(unittest.TestCase):
    def setUp(self):
        directory = tempfile.TemporaryDirectory()
        self.addCleanup(directory.cleanup)
        self.folder = Path(directory.name).resolve()
        self.repo, self.temp = self.folder / 'repo', self.folder / 'temp'
        self.temp.mkdir()
        self.env = {}
        self.write('tools/sums.py', SUMS)
        self.write('tools/test_sums.py', TEST_SUMS)
        shutil.copy(TOOLS / 'mutate.py', self.repo / 'tools')

    def write(self, name, text):
        path = self.repo / name
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_text(text, encoding='utf-8', newline='\n')

    def start(self, *errors, name='-'):
        """Starts the script with a list of {errors} on its stdin, or with the file {name}."""
        self.starts = self.folder / 'starts'
        self.starts.write_text('')
        # Asked for colors, unittest gives them from Python 3.14 on, also to its last line.
        env = {**os.environ, **dict.fromkeys(('TMPDIR', 'TEMP', 'TMP'), str(self.temp)), 'STARTS': str(self.starts), 'FORCE_COLOR': '1', **self.env}
        # The script has to set these itself.
        for variable in ('PYTHONDONTWRITEBYTECODE', 'PYTHON_COLORS'):
            env.pop(variable, None)
        run = subprocess.Popen([sys.executable, str(self.repo / 'tools/mutate.py'), name], env=env,
                               stdin=subprocess.PIPE, stdout=subprocess.PIPE, stderr=subprocess.STDOUT)
        run.stdin.write('\n'.join(errors).encode())
        run.stdin.close()
        run.stdin = None
        return run

    def mutate(self, *errors, name='-'):
        """What the script says to that list, and its exit code."""
        run = self.start(*errors, name=name)
        # Windows ends each line with \r\n.
        return run.communicate()[0].decode(errors='replace').replace('\r\n', '\n'), run.returncode

    def files(self):
        """Every file of the repo with what is in it."""
        return {path: path.read_bytes() for path in self.repo.rglob('*') if path.is_file()}

    def test_an_error_that_turns_a_test_red_is_noticed_and_the_test_is_named(self):
        # What a test prints comes after the end of unittest, and may look like it.
        self.write('tools/test_sums.py', "print('Ran 1 test in 0.1s\\n\\nOK')\n" + TEST_SUMS)
        said, code = self.mutate(error('a + b', 'a - b'))
        self.assertRegex(said, r'noticed +tools/sums\.py:5  a \+ b\n.*FAIL: test_two_and_two_are_four .*\n.*AssertionError: 0 != 4')
        self.assertIn('\n1 error: 1 noticed, 0 missed, 0 not run, ', said)
        self.assertEqual(code, 0)

    def test_an_error_that_leaves_the_tests_green_is_missed(self):
        said, code = self.mutate(error('a + b', 'a * b'))
        self.assertRegex(said, r'MISSED +tools/sums\.py:5  a \+ b\n1 error: 0 noticed, 1 missed, 0 not run, ')
        self.assertEqual(code, 1)

    def test_an_error_with_which_no_test_runs_is_not_run_and_its_last_words_are_shown(self):
        said, code = self.mutate(error('a + b', 'a +'), error('a + b', 'a * b'))
        self.assertRegex(said, r'1 NOT RUN  tools/sums\.py:5  a \+ b\n(.*\n)* +SyntaxError: ')
        self.assertIn('\n2 errors: 0 noticed, 1 missed, 1 not run, ', said)
        self.assertEqual(code, 2)

    def test_tests_skipped_with_the_error_are_said_and_do_not_count_as_run(self):
        off = 'READY = True', 'READY = False'
        said, code = self.mutate(error(*off), error(*off, test='test_sums.py DoubleTest'))
        self.assertRegex(said, r'1 MISSED .*\n +1 of 2 tests skipped\n')
        self.assertRegex(said, r'2 NOT RUN .*\n +1 of 1 tests skipped\n')
        self.assertEqual(code, 2)

    def test_the_words_after_a_script_pick_its_cases(self):
        wrong = 'a + b', 'a - b'
        said, code = self.mutate(error(*wrong, test='test_sums.py DoubleTest'), error(*wrong, test='tools/test_sums.py AddTest'))
        self.assertRegex(said, r'1 MISSED (.*\n)*.*2 noticed ')
        self.assertEqual(code, 1)

    def test_each_error_is_judged_by_its_own_code_also_with_bytecode_outside_the_copy(self):
        self.env = {'PYTHONPYCACHEPREFIX': str(self.folder / 'bytecode')}
        # Python tells a changed file by its size and time alone, and here both stay the same.
        self.write('tools/test_sums.py', "import os\nos.utime('tools/sums.py', (0, 0))\n" + TEST_SUMS)
        said, _ = self.mutate(error('a + b', 'a - b'), error('a + b', 'a * b'))
        self.assertRegex(said, r'1 noticed (.*\n)*  2 MISSED ')

    def test_an_empty_new_deletes_the_old(self):
        # TOML drops the first line break, so the old begins with the second. Without them its text is there twice.
        said, code = self.mutate(error('\n\n    return a\n', ''))
        self.assertRegex(said, r'noticed +tools/sums\.py:10  return a\n.*FAIL: test_twice_three_is_six .*\n.*AssertionError: None != 6')
        self.assertEqual(code, 0)

    def test_a_list_with_a_fault_is_refused_before_any_test_runs(self):
        outside = self.folder / 'outside.py'
        outside.write_text(SUMS)
        self.write('overlap.txt', 'aaa')
        fine = error('a + b', 'a - b')
        keys = 'it needs the texts file, old, new and test, and nothing else'
        place = 'the file must lie in the repo, with no .. in its path'
        faults, wrong = zip(
                ('old is not there', error('a / b', 'a')),
                ('old is there more than once', error('return a', 'return')),
                ('old is there more than once', error('aa', 'a', file='overlap.txt')),
                ('old is empty', error('', 'a')),
                ('old and new are the same', error('a + b', 'a + b')),
                ('there is no such file', error('a', 'b', file='tools/gone.py')),
                (place, error('a + b', 'a - b', file=str(outside))),
                (place, error('a + b', 'a - b', file='../outside.py')),
                (place, error('a + b', 'a - b', file='../original/tools/sums.py')),
                ('there is no script gone.py in tools/', error('a + b', 'a - b', test='gone.py')),
                # From tools/ in the copy this leads to the file outside.
                ('there is no script ../../../../outside.py in tools/', error('a + b', 'a - b', test='../../../../outside.py')),
                (f'there is no script {outside} in tools/', error('a + b', 'a - b', test=str(outside))),
                ('test is empty', error('a + b', 'a - b', test=' ')),
                (keys, fine.replace("test = 'test_sums.py'", '')),
                (keys, fine + "why = 'a wrong sum'"),
                (keys, fine.replace("'test_sums.py'", '1')), strict=True)
        said, code = self.mutate(fine, *wrong)
        self.assertEqual(said.splitlines()[2:], [f'  error {number}: {fault}' for number, fault in enumerate(faults, 2)])
        self.assertEqual((code, self.starts.read_text(), outside.read_text()), (2, '', SUMS))

    def test_a_list_that_cannot_be_read_is_refused(self):
        for wrong in ('', '[[error', "[[errors]]\nfile = 'tools/sums.py'", 'error = 1', 'error = [1]'):
            with self.subTest(wrong):
                said, code = self.mutate(wrong)
                self.assertRegex(said, '^Could not check: ')
                self.assertEqual((code, len(said.splitlines())), (2, 1), said)
        said, code = self.mutate(name=str(self.folder / 'gone.toml'))
        self.assertRegex(said, '^Could not check: .*gone.toml')
        self.assertEqual(code, 2)

    def test_the_list_can_be_a_file(self):
        path = self.folder / 'list.toml'
        path.write_text(error('a + b', 'a - b'))
        said, code = self.mutate(name=str(path))
        self.assertIn('1 error: 1 noticed', said)
        self.assertEqual(code, 0)

    def test_tests_that_are_red_without_an_error_are_shown_and_no_error_is_tried(self):
        self.write('tools/sums.py', SUMS.replace('a + b', 'a - b'))
        said, code = self.mutate(error('2 * a', '3 * a'))
        self.assertIn('FAIL: test_two_and_two_are_four', said)
        self.assertIn('Could not check: without an error, test_sums.py must run at least one test and be green', said)
        self.assertEqual((code, self.starts.read_text()), (2, 'started\n'))

    def test_tests_that_do_not_run_without_an_error_are_no_check(self):
        self.write('tools/test_none.py', 'import unittest\nunittest.main()\n')
        self.write('tools/sums.py', SUMS.replace('True', 'False'))
        for test in ('test_none.py', 'test_sums.py DoubleTest', 'sums.py'):
            with self.subTest(test):
                said, code = self.mutate(error('a + b', 'a - b', test=test))
                self.assertIn(f'Could not check: without an error, {test} must run at least one test and be green', said)
                self.assertEqual(code, 2)

    def test_each_test_of_the_list_runs_once_without_an_error(self):
        said, code = self.mutate(error('a + b', 'a - b'), error('2 * a', '3 * a'))
        self.assertEqual((code, self.starts.read_text()), (0, 3 * 'started\n'), said)

    def test_java_classes_run_through_the_real_suite(self):
        for name in ('test.py', 'javac.py', 'android_sdk.py'):
            shutil.copy(TOOLS / name, self.repo / 'tools')
        self.write('src/sums/Sums.java', 'package sums;\n\nfinal class Sums {\n    static int add(int a, int b) { return a + b; }\n}\n')
        self.write('tests/sums/SumsTest.java', 'package sums;\n\npublic final class SumsTest {\n    public static void main(String[] args) {\n'
                   '        assert Sums.add(2, 2) == 4 : "two and two are " + Sums.add(2, 2);\n    }\n}\n')
        java = {'test': 'sums.SumsTest', 'file': 'src/sums/Sums.java'}
        said, code = self.mutate(error('a + b', 'a - b', **java), error('a + b', 'a + c', **java))
        self.assertRegex(said, r'1 noticed  src/sums/Sums\.java:4  a \+ b\n +Exception in thread "main" java\.lang\.AssertionError: two and two are 0\n')
        # The path in javac's line has the system's separators, and the rest of it follows the system's language.
        self.assertRegex(said, r'\n  2 NOT RUN  src/sums/Sums\.java:4  a \+ b\n +src.sums.Sums\.java:4: .*\n2 errors: ')
        self.assertEqual(code, 2)

    def test_the_help_shows_a_list_that_works(self):
        help_text = subprocess.run([sys.executable, str(self.repo / 'tools/mutate.py'), '--help'], capture_output=True, text=True).stdout
        self.assertIn('[[error]]', help_text)
        lines = help_text[help_text.index('[[error]]'):].split('\n\n')[0]
        # Only the file it names is not there, and nothing else is wrong with it.
        said, _ = self.mutate(lines)
        self.assertIn('error 1: there is no such file', said)

    def test_the_repo_stays_as_it_is_and_nothing_is_left_behind(self):
        before = self.files()
        said, _ = self.mutate(error('a + b', 'a - b'), error('a + b', 'a * b'), error('a + b', 'a +'))
        self.assertTrue(said.startswith(f'Tests a copy of {self.repo}\n'), said)
        self.assertEqual(self.files(), before)
        self.assertEqual(list(self.temp.iterdir()), [])

    def test_what_a_test_leaves_in_its_temp_folder_goes_too(self):
        self.write('tools/sums.py', SUMS + '\n\nimport tempfile\ntempfile.mkdtemp()\n')
        said, code = self.mutate(error('a + b', 'a - b'))
        self.assertEqual((code, list(self.temp.iterdir())), (0, []), said)

    def test_git_builds_and_bytecode_are_not_copied(self):
        files = [f'{folder}/sums.py' for folder in ('.git', 'dist', 'tools/__pycache__')]
        for file in files:
            self.write(file, SUMS)
        said, code = self.mutate(*(error('a + b', 'a - b', file=file) for file in files))
        self.assertEqual((code, said.count(': there is no such file')), (2, 3), said)

    def test_a_temp_folder_in_the_repo_is_refused(self):
        self.temp = self.repo / 'temp'
        self.temp.mkdir()
        said, code = self.mutate(error('a + b', 'a - b'))
        self.assertIn('Could not check: the folder for temporary files must lie outside the repo', said)
        self.assertEqual((code, list(self.temp.iterdir())), (2, []))

    @unittest.skipIf(os.name == 'nt', 'Windows has no such files')
    def test_a_repo_that_cannot_be_copied_is_not_taken_for_a_missed_error(self):
        os.mkfifo(self.repo / 'pipe')
        said, code = self.mutate(error('a + b', 'a - b'))
        self.assertRegex(said, 'Could not check: .*pipe')
        self.assertEqual((code, list(self.temp.iterdir())), (2, []))

    @unittest.skipIf(os.name == 'nt', 'Windows ends a process without a signal')
    def test_ended_by_sigterm_it_leaves_nothing_behind(self):
        before = self.files()
        run = self.start(error('a + b', '__import__("time").sleep(60)'))
        # The second start is the one with the error, which sleeps.
        deadline = time.monotonic() + 30
        while self.starts.read_text() != 2 * 'started\n' and time.monotonic() < deadline:
            time.sleep(0.05)
        run.send_signal(signal.SIGTERM)
        said = run.communicate(timeout=30)[0]
        self.assertEqual(run.returncode, 143, said)
        self.assertEqual((self.files(), list(self.temp.iterdir())), (before, []))


class WithoutTomllibTest(unittest.TestCase):
    def test_a_python_without_tomllib_is_told_in_one_line(self):
        with tempfile.TemporaryDirectory() as folder:
            shutil.copy(TOOLS / 'mutate.py', folder)
            # What Python 3.10 says, as the script's own folder comes first.
            (Path(folder) / 'tomllib.py').write_text("raise ModuleNotFoundError('No module named tomllib')\n")
            run = subprocess.run([sys.executable, str(Path(folder) / 'mutate.py'), '-'], input='', text=True, errors='replace',
                                 stdout=subprocess.PIPE, stderr=subprocess.STDOUT)
        self.assertEqual((run.returncode, run.stdout), (2, 'Could not check: this needs Python 3.11 or newer\n'))


if __name__ == '__main__':
    unittest.main()
