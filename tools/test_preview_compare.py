"""Check that the preview skill's compare script says rightly how two pictures differ."""
import importlib.util
import subprocess
import tempfile
import unittest
from pathlib import Path

SCRIPT = Path(__file__).resolve().parent.parent / '.claude/skills/preview/scripts/compare.py'


def compare_module():
    """The compare script as a module, without running it."""
    spec = importlib.util.spec_from_file_location('preview_compare', SCRIPT)
    module = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(module)
    return module


@unittest.skipUnless(importlib.util.find_spec('PIL'), 'needs Pillow, as the preview does')
class PreviewCompareTests(unittest.TestCase):
    def describe(self, before, after):
        """What side_by_side says of two pictures, and whether it wrote its image."""
        with tempfile.TemporaryDirectory() as folder:
            paths = [Path(folder) / name for name in ('before.png', 'after.png', 'diff.png')]
            before.save(paths[0])
            after.save(paths[1])
            said = compare_module().side_by_side(paths[0], paths[1], paths[2])
            return said, paths[2].exists()

    def sky(self, size=(40, 30)):
        from PIL import Image
        return Image.new('RGBA', size, (60, 120, 200, 255))

    def test_one_step_in_one_channel_is_a_change_where_it_is(self):
        for channel in range(4):
            after = self.sky()
            pixel = list(after.getpixel((12, 7)))
            pixel[channel] -= 1
            after.putpixel((12, 7), tuple(pixel))
            self.assertEqual(self.describe(self.sky(), after), ('x 12-13, y 7-8', True), f'channel {channel}')

    def test_a_new_size_is_named(self):
        self.assertEqual(self.describe(self.sky(), self.sky((50, 30))), ('size changed from 40x30 to 50x30', True))

    def test_the_same_pixels_in_other_bytes_are_named(self):
        self.assertEqual(self.describe(self.sky(), self.sky().convert('RGB')), ('the same pixels', True))


@unittest.skipUnless(importlib.util.find_spec('PIL'), 'needs Pillow, as the preview does')
class DefaultBaseTests(unittest.TestCase):
    """A small repository with a branch of one commit; never the project's own, of which CI has the last commit only."""

    def setUp(self):
        directory = tempfile.TemporaryDirectory()
        self.addCleanup(directory.cleanup)
        self.root = Path(directory.name).resolve()
        self.git('init', '--quiet')
        self.branch_point = self.commit('Where the branch left')
        self.commit('On the branch')

    def git(self, *arguments):
        return subprocess.run(['git', '-c', 'user.name=Casita', '-c', 'user.email=casita@example.org', '-c', 'commit.gpgsign=false', *arguments],
                              cwd=self.root, check=True, capture_output=True, text=True).stdout.strip()

    def commit(self, title):
        self.git('commit', '--quiet', '--allow-empty', '-m', title)
        return self.git('rev-parse', 'HEAD')

    def test_what_others_merged_since_does_not_move_the_base(self):
        branch = self.git('rev-parse', 'HEAD')
        self.git('checkout', '--quiet', '--detach', self.branch_point)
        merged = self.commit('Merged by others')
        self.git('checkout', '--quiet', '--detach', branch)
        self.git('update-ref', 'refs/remotes/origin/main', merged)
        self.assertEqual(compare_module().merge_base(self.root), self.branch_point)

    def test_without_a_common_commit_it_says_what_to_do(self):
        with self.assertRaises(SystemExit) as stopped:
            compare_module().merge_base(self.root)
        self.assertIn('BASE_REF', str(stopped.exception))
        self.assertIn('git fetch --unshallow origin', str(stopped.exception))


if __name__ == '__main__':
    unittest.main()
