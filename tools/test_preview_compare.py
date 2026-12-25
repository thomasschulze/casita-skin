"""Check that the preview skill's compare script says rightly how two pictures differ."""
import contextlib
import importlib.util
import io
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


@unittest.skipUnless(importlib.util.find_spec('PIL'), 'needs Pillow, as the preview does')
class ActListTests(unittest.TestCase):
    """What the script reads from a checkout before it renders the acts."""

    def checkout(self, name, text):
        """A folder that holds only the source file {name}."""
        directory = tempfile.TemporaryDirectory()
        self.addCleanup(directory.cleanup)
        path = Path(directory.name) / name
        path.parent.mkdir(parents=True)
        path.write_text(text, encoding='utf-8')
        return Path(directory.name)

    def test_the_acts_come_in_the_order_of_the_enum(self):
        root = self.checkout('src/io/github/thomasschulze/casita/animation/Act.java',
                             'public enum Act {\n    /** Winks. */\n    WINK("actWink", new WinkAct()),\n    NAP_2("actNap", new NapAct());\n\n'
                             '    Act(String settingsKey, Choreography choreography) {}\n}\n')
        self.assertEqual(compare_module().acts(root), ['WINK', 'NAP_2'])
        self.assertIn('WINK', compare_module().acts(SCRIPT.parents[4]))

    def test_no_acts_found_is_an_error(self):
        root = self.checkout('src/io/github/thomasschulze/casita/animation/Act.java', 'public enum Act {}\n')
        with self.assertRaises(SystemExit) as stopped:
            compare_module().acts(root)
        self.assertIn('Act.java', str(stopped.exception))

    def test_a_base_that_cannot_render_one_act_is_refused(self):
        name = 'tools/preview/io/github/thomasschulze/casita/preview/RenderPreview.java'
        old = self.checkout(name, 'class RenderPreview { /* new File(args[0]) */ }\n')
        for root in (old, old / 'without a preview'):
            with self.subTest(root.name), self.assertRaises(SystemExit) as stopped:
                compare_module().check_renders_single_acts(root)
            self.assertIn('older than --act', str(stopped.exception))
        compare_module().check_renders_single_acts(self.checkout(name, 'if (args[0].equals("--act")) {}\n'))
        compare_module().check_renders_single_acts(SCRIPT.parents[4])


@unittest.skipUnless(importlib.util.find_spec('PIL'), 'needs Pillow, as the preview does')
class CompareActsTests(unittest.TestCase):
    """compare_acts with a renderer that writes one small picture of one color for each frame."""

    def setUp(self):
        directory = tempfile.TemporaryDirectory()
        self.addCleanup(directory.cleanup)
        self.scratch, self.diffs = Path(directory.name) / 'scratch', Path(directory.name) / 'dist/acts'
        self.scratch.mkdir()
        self.rendered = []

    def compare(self, before, after):
        """The lines printed for two sides, each a dict of its acts and the color of each of their frames."""
        from PIL import Image

        def render(side, act, folder):
            self.rendered.append((side, act))
            folder.mkdir(parents=True)
            for index, color in enumerate({'base': before, 'new': after}[side][act]):
                Image.new('RGB', (40, 30), color).save(folder / f'f{index:04d}.png')

        said = io.StringIO()
        with contextlib.redirect_stdout(said):
            compare_module().compare_acts(list(before), list(after), render, self.scratch, self.diffs)
        self.assertEqual(list(self.scratch.iterdir()), [], 'the frames are deleted')
        return said.getvalue().splitlines()

    def test_equal_acts_are_only_counted(self):
        acts = {'WINK': ['red', 'blue'], 'NAP': ['green']}
        self.assertEqual(self.compare(acts, acts), ['Compared 2 acts, every 40 ms, against the base: 0 differ.'])
        self.assertFalse(self.diffs.exists())

    def test_a_changed_act_is_named_with_its_frames_times_and_picture(self):
        from PIL import Image
        same = {'WINK': ['red'] * 2, 'PIXELGUY_SPELL': ['red'] * 8, 'NAP': ['red'] * 2}
        changed = {**same, 'PIXELGUY_SPELL': ['red', 'red', 'blue', 'red', 'green', 'gray', 'red', 'red']}
        picture = self.diffs / 'pixelguy-spell.png'
        self.assertEqual(self.compare(same, changed), [
            f'PIXELGUY_SPELL: 3 of 8 frames differ, from 80 to 200 ms; {picture} shows 160 ms (x 0-40, y 0-30)',
            'Compared 3 acts, every 40 ms, against the base: 1 differ.'])
        with Image.open(picture) as image:
            self.assertEqual(image.size, (120, 30))
            self.assertEqual([image.getpixel((x, 15)) for x in (20, 60, 100)], [(255, 0, 0), (0, 128, 0), (255, 0, 0)])
        self.assertEqual(list(self.diffs.iterdir()), [picture])

    def test_an_act_of_another_length_differs(self):
        before = {'OLLIE': ['red'] * 3, 'MOONWALK': ['red'] * 3}
        after = {'OLLIE': ['red'] * 5, 'MOONWALK': ['red', 'blue']}
        self.assertEqual(self.compare(before, after), [
            'OLLIE: 3 frames before, 5 now; 0 of the shared 3 differ',
            f'MOONWALK: 3 frames before, 2 now; 1 of the shared 2 differ, from 40 to 40 ms; '
            f'{self.diffs / "moonwalk.png"} shows 40 ms (x 0-40, y 0-30)',
            'Compared 2 acts, every 40 ms, against the base: 2 differ.'])
        self.assertEqual([path.name for path in self.diffs.iterdir()], ['moonwalk.png'])

    def test_an_act_on_one_side_only_is_named_and_not_rendered(self):
        self.assertEqual(self.compare({'OLD_ACT': [], 'WINK': ['red']}, {'WINK': ['red'], 'NEW_ACT': [], 'NEWER_ACT': []}), [
            'Only in the base: OLD_ACT',
            'Only in the working tree: NEW_ACT, NEWER_ACT',
            'Compared 1 acts, every 40 ms, against the base: 0 differ.'])
        self.assertEqual(self.rendered, [('base', 'WINK'), ('new', 'WINK')])

    def test_pictures_of_an_earlier_run_go_away(self):
        self.compare({'WINK': ['red'], 'NAP': ['red']}, {'WINK': ['blue'], 'NAP': ['red']})
        self.compare({'WINK': ['red'], 'NAP': ['red']}, {'WINK': ['red'], 'NAP': ['blue']})
        self.assertEqual([path.name for path in self.diffs.iterdir()], ['nap.png'])


if __name__ == '__main__':
    unittest.main()
