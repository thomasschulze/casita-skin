"""Check that the compile hook compiles the checkout the edited file is in, and reports what javac says of it."""
import json
import os
import shutil
import subprocess
import tempfile
import unittest
from pathlib import Path

HOOK = Path(__file__).resolve().parent.parent / '.claude/hooks/compile-pure-java.sh'
CODE = 'src/io/github/thomasschulze/casita'
FILES = {f'{CODE}/animation/Wink.java': 'package io.github.thomasschulze.casita.animation;\npublic class Wink {}\n',
         f'{CODE}/render/Eye.java': 'package io.github.thomasschulze.casita.render;\n'
                                    'import io.github.thomasschulze.casita.animation.Wink;\nclass Eye { Wink wink; }\n'}
# Its maintenance, which a commit starts in the background, can delete a worktree that is just being added.
GIT = ('git', '-c', 'user.name=Casita', '-c', 'user.email=casita@example.org', '-c', 'commit.gpgsign=false',
       '-c', 'maintenance.auto=false')


@unittest.skipUnless(shutil.which('bash'), 'the hooks need bash')
class CompilePureJavaTest(unittest.TestCase):
    """Two checkouts of one small repository: the main one, where the session runs, and a worktree of it."""

    def setUp(self):
        directory = tempfile.TemporaryDirectory()
        self.addCleanup(directory.cleanup)
        folder = Path(directory.name).resolve()
        self.main, self.worktree = folder / 'main', folder / 'a worktree'
        for name, text in FILES.items():
            path = self.main / name
            path.parent.mkdir(parents=True)
            path.write_text(text, encoding='utf-8')
        self.git('init', '--quiet')
        self.git('add', '.')
        self.git('commit', '--quiet', '-m', 'Wink')
        self.git('worktree', 'add', '--quiet', '--detach', str(self.worktree))

    def git(self, *arguments):
        subprocess.run([*GIT, *arguments], cwd=self.main, check=True, stdout=subprocess.DEVNULL)

    def break_wink(self, checkout):
        (checkout / CODE / 'animation/Wink.java').write_text('class Wink { broken }\n', encoding='utf-8')

    def hook(self, edited, **env):
        """The hook's exit code and its message to Claude after an edit of {edited}, with {env} in its environment."""
        call = {'hook_event_name': 'PostToolUse', 'tool_name': 'Edit', 'cwd': str(self.main), 'tool_input': {'file_path': str(edited)}}
        result = subprocess.run(['bash', str(HOOK)], input=json.dumps(call).encode(), capture_output=True, cwd=self.main,
                                env={**os.environ, 'CLAUDE_PROJECT_DIR': str(self.main), **env})
        return result.returncode, result.stderr.decode(errors='replace')

    def test_an_error_in_the_worktree_is_reported_after_an_edit_there(self):
        self.break_wink(self.worktree)
        code, message = self.hook(self.worktree / CODE / 'render/Eye.java')
        self.assertEqual(code, 2, message)
        self.assertIn('Wink.java', message)

    def test_an_error_in_the_main_checkout_does_not_stop_an_edit_in_the_worktree(self):
        self.break_wink(self.main)
        self.assertEqual(self.hook(self.worktree / CODE / 'animation/Wink.java'), (0, ''))

    def test_an_error_in_the_main_checkout_is_reported_after_an_edit_there(self):
        self.break_wink(self.main)
        code, message = self.hook(self.main / CODE / 'animation/Wink.java')
        self.assertEqual(code, 2, message)
        self.assertIn('Wink.java', message)

    def test_a_checkout_whose_path_has_an_umlaut_is_compiled(self):
        checkout = self.main.parent / 'Jörg'
        self.main.rename(checkout)
        self.main.mkdir()
        self.break_wink(checkout)
        # Python on Windows writes its code page into a pipe, not UTF-8.
        code, message = self.hook(checkout / CODE / 'animation/Wink.java', PYTHONIOENCODING='cp1252')
        self.assertEqual(code, 2, message)
        self.assertIn('Wink.java', message)

    def test_a_checkout_it_cannot_enter_is_reported(self):
        code, message = self.hook(self.main.parent / 'gone' / CODE / 'animation/Wink.java')
        self.assertEqual(code, 2, message)
        self.assertIn('nothing was compiled', message)
        self.assertIn(f'gone/{CODE}', message)

    def test_an_edit_outside_the_two_packages_compiles_nothing(self):
        self.break_wink(self.main)
        self.break_wink(self.worktree)
        for checkout in (self.main, self.worktree):
            for name in (f'{CODE}/skin/CasitaSkin.java', 'tools/preview/RenderPreview.java', 'README.md'):
                with self.subTest(f'{checkout.name}/{name}'):
                    self.assertEqual(self.hook(checkout / name), (0, ''))


if __name__ == '__main__':
    unittest.main()
