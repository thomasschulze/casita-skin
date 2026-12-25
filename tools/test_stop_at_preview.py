"""Check that the hook ends Claude's turn when a preview was shown, and only then."""
import json
import shutil
import subprocess
import unittest
from pathlib import Path

HOOK = Path(__file__).resolve().parent.parent / '.claude/hooks/stop-at-preview.sh'
SHOW = '.claude/skills/preview/scripts/show.py'
SHOWN = 'Preview: /casita/dist/preview/act-wink.webp\n'


@unittest.skipUnless(shutil.which('bash'), 'the hooks need bash')
class StopAtPreviewTest(unittest.TestCase):
    def hook(self, command, stdout=SHOWN, **fields):
        """What the hook answers to a Bash call that ran {command} and printed {stdout}: the JSON, or None."""
        call = {'hook_event_name': 'PostToolUse', 'tool_name': 'Bash', 'tool_input': {'command': command},
                'tool_response': {'stdout': stdout, 'stderr': '', 'interrupted': False, 'isImage': False}, **fields}
        result = subprocess.run(['bash', str(HOOK)], input=json.dumps(call).encode(), capture_output=True)
        self.assertEqual((result.returncode, result.stderr), (0, b''))
        return json.loads(result.stdout) if result.stdout else None

    def test_showing_a_preview_ends_the_turn(self):
        for command in (f'python3 {SHOW} dist/preview/act-wink.webp',
                        f'cd /casita && python {SHOW} a.webp b.png 2>&1 | tail -5',
                        f'~/.local/share/casita-venv/bin/python -u {SHOW} a.webp',
                        f'env -u DISPLAY "$PY" "$CLAUDE_PROJECT_DIR"/{SHOW} a.webp',
                        f'python3 "/home/a b/casita/{SHOW}" a.webp',
                        f'python3 tools/render_preview.py --act wink\npython3 {SHOW} a.webp'):
            with self.subTest(command):
                answer = self.hook(command)
                self.assertIs(answer['continue'], False)
                self.assertIn('/casita/dist/preview/act-wink.webp', answer['stopReason'])
                self.assertIn('questions', answer['stopReason'])

    def test_commands_that_only_mention_the_script_go_on(self):
        for command in (f'cat {SHOW}', f'grep -n Preview {SHOW}', f'git add {SHOW} && git commit -m "Add show.py"',
                        f'sed -i s/a/b/ {SHOW}', f'python3 -m py_compile {SHOW}', 'python3 tools/test_preview_show.py',
                        'python3 tools/test.py', 'ls'):
            with self.subTest(command):
                self.assertIsNone(self.hook(command))

    def test_a_run_that_showed_nothing_goes_on(self):
        self.assertIsNone(self.hook(f'python3 {SHOW} gone.webp || true', stdout=''))
        self.assertIsNone(self.hook(f'python3 {SHOW} --help', stdout='usage: show.py [-h] files [files ...]\n'))
        # A failed call comes with the error as a string, where the hook runs after one at all.
        self.assertIsNone(self.hook(f'python3 {SHOW} gone.webp', tool_response='Exit code 1\ngone.webp does not exist.'))

    def test_a_subagent_is_told_to_report_instead_of_being_stopped(self):
        answer = self.hook(f'python3 {SHOW} a.webp', agent_id='a1', agent_type='general-purpose')
        self.assertNotIn('continue', answer)
        self.assertEqual(answer['decision'], 'block')
        self.assertIn('main session', answer['reason'])
        self.assertIn('your report with the paths', answer['reason'])


if __name__ == '__main__':
    unittest.main()
