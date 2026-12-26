"""Check that the hook blocks every edit under a checkout's sdk/, in whichever checkout, and no other."""
import json
import os
import shutil
import subprocess
import tempfile
import unittest
from pathlib import Path

HOOK = Path(__file__).resolve().parent.parent / '.claude/hooks/protect-sdk.sh'
# Its maintenance, which a commit starts in the background, can delete a worktree that is just being added.
GIT = ('git', '-c', 'user.name=Casita', '-c', 'user.email=casita@example.org', '-c', 'commit.gpgsign=false',
       '-c', 'maintenance.auto=false')


@unittest.skipUnless(shutil.which('bash'), 'the hooks need bash')
class ProtectSdkTest(unittest.TestCase):
    """Two checkouts of one small repository, the main one and a worktree of it, and a folder beside them."""

    def setUp(self):
        directory = tempfile.TemporaryDirectory()
        self.addCleanup(directory.cleanup)
        self.folder = Path(directory.name).resolve()
        self.main, self.worktree, self.elsewhere = (self.folder / name for name in ('main', 'a worktree', 'elsewhere'))
        for name in ('sdk/src/Plugin.java', 'sdk-notes/Plugin.java', 'src/Casita.java', 'tools/check-sdk.py'):
            (self.main / name).parent.mkdir(parents=True, exist_ok=True)
            (self.main / name).touch()
        self.elsewhere.mkdir()
        self.git('init', '--quiet')
        self.git('add', '.')
        self.git('commit', '--quiet', '-m', 'The SDK')
        self.git('worktree', 'add', '--quiet', '--detach', str(self.worktree))

    def git(self, *arguments):
        subprocess.run([*GIT, *arguments], cwd=self.main, check=True, stdout=subprocess.DEVNULL)

    def run_hook(self, sent, project=None, path=None):
        """The hook's exit code and message for {sent} on stdin, in a session that was started in {project}."""
        env = {**os.environ, 'CLAUDE_PROJECT_DIR': str(project or self.main)}
        if path is not None:
            env['PATH'] = path
        result = subprocess.run([shutil.which('bash'), str(HOOK)], input=sent, capture_output=True, cwd=self.main, env=env)
        return result.returncode, result.stderr.decode()

    def edit(self, path, field='file_path', project=None, **fields):
        call = {'hook_event_name': 'PreToolUse', 'tool_name': 'Edit', 'tool_input': {field: str(path)}, **fields}
        return self.run_hook(json.dumps(call).encode(), project)

    def assert_vendored(self, answer):
        self.assertEqual(answer[0], 2, answer)
        self.assertIn('vendored', answer[1])

    def assert_undecided(self, answer):
        self.assertEqual(answer[0], 2, answer)
        self.assertIn('could not tell', answer[1])

    def test_the_sdk_of_every_checkout_is_blocked(self):
        for checkout in (self.main, self.worktree):
            for name in ('sdk/src/Plugin.java', 'sdk', 'sdk/new/folder/Plugin.java', './sdk/src/Plugin.java',
                         'src/../sdk/src/Plugin.java'):
                with self.subTest(f'{checkout.name}/{name}'):
                    self.assert_vendored(self.edit(f'{checkout}/{name}'))

    def test_a_symlink_into_the_sdk_is_blocked(self):
        link = self.elsewhere / 'link'
        try:
            link.symlink_to(self.worktree / 'sdk/src', target_is_directory=True)
        except OSError as error:
            self.skipTest(f'no right to make symlinks: {error}')
        self.assert_vendored(self.edit(link / 'Plugin.java'))

    def test_a_relative_path_starts_at_the_folder_the_session_is_in(self):
        self.assert_vendored(self.edit('sdk/src/Plugin.java', cwd=str(self.worktree)))
        self.assert_vendored(self.edit('Plugin.java', cwd=str(self.worktree / 'sdk/src')))
        self.assert_vendored(self.edit('sdk/src/Plugin.java'))

    def test_a_notebook_is_blocked_too(self):
        self.assert_vendored(self.edit(self.worktree / 'sdk/notes.ipynb', field='notebook_path'))

    def test_a_session_started_in_another_folder_gets_the_same_answers(self):
        self.assert_vendored(self.edit(self.main / 'sdk/src/Plugin.java', project=self.elsewhere))
        self.assertEqual(self.edit(self.main / 'src/Casita.java', project=self.elsewhere), (0, ''))

    def test_other_files_are_allowed(self):
        (self.elsewhere / 'sdk').mkdir()
        for path in (self.main / 'src/Casita.java', self.worktree / 'src/Casita.java', self.worktree / 'sdk-notes/Plugin.java',
                     self.worktree / 'sdk/../src/Casita.java', self.elsewhere / 'notes.md', self.elsewhere / 'sdk/Other.java'):
            with self.subTest(str(path.relative_to(self.folder))):
                self.assertEqual(self.edit(path), (0, ''))

    def test_an_edit_that_cannot_be_understood_is_blocked(self):
        for sent in (b'{broken', b'', b'{}', b'{"tool_input": {}}', b'{"tool_input": {"file_path": ""}}'):
            with self.subTest(sent):
                self.assert_undecided(self.run_hook(sent))

    def test_without_python_everything_is_blocked(self):
        sent = json.dumps({'tool_input': {'file_path': str(self.main / 'src/Casita.java')}}).encode()
        self.assert_undecided(self.run_hook(sent, path=str(self.elsewhere)))

    @unittest.skipUnless(os.name == 'nt', 'only Git Bash spells C:/ as /c/')
    def test_a_path_as_git_bash_spells_it_is_blocked(self):
        drive, rest = (self.worktree / 'sdk/src/Plugin.java').as_posix().split(':', 1)
        self.assert_vendored(self.edit(f'/{drive.lower()}{rest}'))


if __name__ == '__main__':
    unittest.main()
