"""Check that the preview skill's compare script takes the right base, says rightly how pictures and acts differ, and
clears up after itself."""
import contextlib
import importlib.util
import io
import os
import re
import shutil
import signal
import subprocess
import sys
import tempfile
import time
import unittest
from pathlib import Path

SCRIPT = Path(__file__).resolve().parent.parent / '.claude/skills/preview/scripts/compare.py'
# Its maintenance, which a commit starts in the background, can delete a worktree that is just being added.
GIT = ('git', '-c', 'user.name=Casita', '-c', 'user.email=casita@example.org', '-c', 'commit.gpgsign=false',
       '-c', 'maintenance.auto=false')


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
        return subprocess.run([*GIT, *arguments], cwd=self.root, check=True, stdout=subprocess.PIPE, text=True).stdout.strip()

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

    def hint(self, root):
        """What the script says when it finds no base in {root}."""
        with self.assertRaises(SystemExit) as stopped:
            compare_module().merge_base(root)
        self.assertIn('BASE_REF', str(stopped.exception))
        return str(stopped.exception)

    def test_the_command_it_names_brings_the_missing_base(self):
        self.git('branch', 'main', self.branch_point)
        self.git('branch', 'topic', 'HEAD')
        shallow = ['--depth', '1']
        clones = {'shallow, of the branch alone': [*shallow, '--single-branch'], 'shallow, of all branches': [*shallow, '--no-single-branch'],
                  'whole, of the branch alone': ['--single-branch']}
        for name, options in clones.items():
            with self.subTest(name):
                clone = self.root / name
                self.git('clone', '--quiet', *options, '--branch', 'topic', self.root.as_uri(), str(clone))
                command = re.search('`git (.+)`', self.hint(clone)).group(1)
                subprocess.run([*GIT, *command.split(), '--quiet'], cwd=clone, check=True)
                self.assertEqual(compare_module().merge_base(clone), self.branch_point)

    def test_without_a_common_commit_in_the_whole_history_no_fetch_is_named(self):
        self.git('checkout', '--quiet', '--orphan', 'other')
        self.git('update-ref', 'refs/remotes/origin/main', self.commit('Of another history'))
        self.git('checkout', '--quiet', '--detach', self.branch_point)
        self.assertNotIn('git fetch', self.hint(self.root))


@unittest.skipUnless(importlib.util.find_spec('PIL'), 'needs Pillow, as the preview does')
class WholeRunTests(unittest.TestCase):
    """The script run in a small repository, whose previews are one picture in the color that its only act names."""

    ACT = 'src/io/github/thomasschulze/casita/animation/Act.java'
    PREVIEW = 'tools/preview/io/github/thomasschulze/casita/preview/RenderPreview.java'
    FILES = {
        ACT: 'package io.github.thomasschulze.casita.animation;\npublic enum Act {\n    WINK("actWink", 0xff0000);\n'
             '    public final int color;\n    Act(String key, int color) { this.color = color; }\n}\n',
        PREVIEW:
            'package io.github.thomasschulze.casita.preview;\nimport io.github.thomasschulze.casita.animation.Act;\n'
            'class RenderPreview {\n    public static void main(String[] args) throws Exception {  // "--act" name folder\n'
            '        java.io.File folder = new java.io.File(args[2]);\n        folder.mkdirs();\n'
            '        java.awt.image.BufferedImage image = new java.awt.image.BufferedImage(4, 3, 1);\n'
            '        image.setRGB(1, 1, Act.valueOf(args[1]).color);\n'
            '        javax.imageio.ImageIO.write(image, "png", new java.io.File(folder, "f0000.png"));\n    }\n}\n',
        'tools/render_preview.py':
            'import os, re, sys, time\nfrom pathlib import Path\nfrom PIL import Image\n'
            f'color = re.search("0x(\\\\w+)", Path({ACT!r}).read_text()).group(1)\n'
            'out = Path(sys.argv[2])\nout.mkdir(parents=True, exist_ok=True)\n'
            'Image.new("RGB", (4, 3), "#" + color).save(out / "sheet.png")\n'
            'time.sleep(float(os.environ.get("RENDER_SECONDS", 0)))\n',
    }

    def setUp(self):
        directory = tempfile.TemporaryDirectory()
        self.addCleanup(directory.cleanup)
        self.root, self.temp = (Path(directory.name).resolve() / name for name in ('repo', 'temp'))
        self.temp.mkdir()
        for name, text in self.FILES.items():
            (self.root / name).parent.mkdir(parents=True, exist_ok=True)
            (self.root / name).write_text(text, encoding='utf-8')
        for source in (SCRIPT, *(SCRIPT.parents[4] / 'tools' / name for name in ('android_sdk.py', 'javac.py', 'preview_act.py', 'preview_webp.py'))):
            target = self.root / source.relative_to(SCRIPT.parents[4])
            target.parent.mkdir(parents=True, exist_ok=True)
            shutil.copy(source, target)
        self.git('init', '--quiet')
        self.git('add', '.')
        self.git('commit', '--quiet', '-m', 'Red')
        self.git('update-ref', 'refs/remotes/origin/main', 'HEAD')

    def git(self, *arguments):
        return subprocess.run([*GIT, *arguments], cwd=self.root, check=True, stdout=subprocess.PIPE, text=True).stdout

    def paint_blue(self):
        act = self.root / self.ACT
        act.write_text(act.read_text(encoding='utf-8').replace('ff0000', '0000ff'), encoding='utf-8')

    def start(self, *arguments, **env):
        """The script on its way, with its temporary files in {self.temp}."""
        folders = dict.fromkeys(('TMPDIR', 'TEMP', 'TMP'), str(self.temp))
        return subprocess.Popen([sys.executable, str(self.root / SCRIPT.relative_to(SCRIPT.parents[4])), *arguments], cwd=self.root,
                                env={**os.environ, **folders, **env}, stdout=subprocess.PIPE, stderr=subprocess.STDOUT, text=True)

    def compare(self, *arguments):
        run = self.start(*arguments)
        said = run.communicate()[0]
        self.assertEqual(run.returncode, 0, said)
        return said

    def test_neither_mode_deletes_the_pictures_of_the_other(self):
        self.paint_blue()
        named = []
        for mode in (['--acts'], [], ['--acts']):
            said = self.compare(*mode)
            self.assertIn(' 1 differ', said)
            named += re.findall(r'\S+\.png', said)
            for picture in named:
                self.assertTrue(Path(picture).is_file(), f'{picture} is gone after {mode}')
        self.assertEqual(len(set(named)), 2)

    def test_each_set_of_options_is_said_and_keeps_its_own_pictures(self):
        self.learn_weather_and_night()
        self.paint_blue()
        top, named = self.root / 'dist/preview-diff-acts', {}
        for options, folder in ((['--weather', 'RAIN', '--night'], top / 'rain-night'), ([], top), (['--night'], top / 'night'), ([], top)):
            said = self.compare('--acts', *options, 'HEAD')
            named[folder] = re.findall(r'\S+\.png', said)
            self.assertEqual(named[folder], [str(folder / 'wink.png')])
            self.assertIn(f'\nActs with {" ".join(options)}:\nWINK: ' if options else '\nWINK: ', said)
            self.assertEqual('Acts with' in said, bool(options))
            for picture in sum(named.values(), []):
                self.assertTrue(Path(picture).is_file(), f'{picture} is gone after {options}')

    def test_a_refused_value_leaves_the_pictures_of_the_right_one(self):
        self.learn('Size', ('        java.io.File folder', '        if (java.util.Arrays.asList(args).contains("1080X1920")) {  // "--size"\n'
                            '            System.err.println("There is no size 1080X1920.");\n            System.exit(1);\n        }\n'
                            '        java.io.File folder'))
        self.paint_blue()
        self.compare('--acts', '--size', '1080x1920', 'HEAD')
        said, code = self.refusal('--acts', '--size', '1080X1920', 'HEAD')
        self.assertIn('There is no size 1080X1920.', said)
        self.assertEqual(code, 1)
        self.assertTrue((self.root / 'dist/preview-diff-acts/1080x1920/wink.png').is_file())

    def test_frames_left_by_at_are_no_difference(self):
        left = self.root / 'dist/preview'
        (left / 'frames').mkdir(parents=True)
        for name in ('act-wink-1200ms.png', 'act-wink-rain-night-0ms.png'):
            (left / name).touch()
        self.assertNotIn('Only in', self.compare())
        # Any other picture is still named, however close its name.
        for name in ('act-wink.png', 'frames/act-wink-1200ms.png'):
            (left / name).touch()
        said = self.compare()
        self.assertIn('Only in the working tree: 1 in ./, from act-wink.png to act-wink.png', said)
        self.assertIn('Only in the working tree: 1 in frames/', said)

    def learn(self, title, *changes):
        """Commits a preview with {changes}, each an old text and the new one."""
        preview = self.root / self.PREVIEW
        text = preview.read_text(encoding='utf-8')
        for old, new in changes:
            self.assertIn(old, text)
            text = text.replace(old, new)
        preview.write_text(text, encoding='utf-8')
        self.git('commit', '--quiet', '--all', '-m', title)

    def learn_weather_and_night(self):
        """Commits a preview that knows both options: they move the act's dot, and in the SUNNY weather it does not play."""
        self.learn('Weather and night',
                   ('        java.io.File folder', '        java.util.List<String> options = java.util.Arrays.asList(args);\n'
                    '        if (options.contains("SUNNY")) System.exit(2);\n        java.io.File folder'),
                   ('setRGB(1, 1,', 'setRGB(options.indexOf("--weather") == 3 && options.contains("RAIN") ? 2 : 1, options.contains("--night") ? 2 : 1,'))

    def learn_date(self):
        """Commits a preview that knows the date too: 10-27 moves the act's dot to the top."""
        self.learn('Date', ('options.contains("--night") ?', 'options.indexOf("10-27") == options.indexOf("--date") + 1 ? 0 : options.contains("--night") ?'))

    def test_weather_and_night_reach_both_sides(self):
        self.learn_weather_and_night()
        self.assertIn(' 0 differ', self.compare('--acts', '--weather', 'RAIN', '--night', 'HEAD'))
        self.paint_blue()
        for options, dot in (([], 'x 1-2, y 1-2'), (['--weather', 'RAIN'], 'x 2-3, y 1-2'), (['--night'], 'x 1-2, y 2-3'),
                             (['--weather', 'RAIN', '--night'], 'x 2-3, y 2-3')):
            with self.subTest(options):
                said = self.compare('--acts', *options, 'HEAD')
                self.assertIn(dot, said)
                self.assertIn(' 1 differ', said)

    def test_the_date_reaches_both_sides(self):
        self.learn_weather_and_night()
        self.learn_date()
        self.assertIn(' 0 differ', self.compare('--acts', '--date', '10-27', 'HEAD'))
        self.paint_blue()
        said = self.compare('--acts', '--weather', 'RAIN', '--date', '10-27', 'HEAD')
        self.assertIn('x 2-3, y 0-1', said)
        self.assertIn(' 1 differ', said)

    def test_an_act_that_does_not_play_in_the_weather_is_named(self):
        self.learn_weather_and_night()
        said = self.compare('--acts', '--weather', 'SUNNY', 'HEAD')
        self.assertIn('Played on neither side: WINK\nCompared 0 acts', said)

    EACH_OPTION = (['--weather', 'RAIN'], ['--night'], ['--sun', '-5'], ['--date', '10-27'], ['--size', '1080x1920'], ['--no-soft-light'])

    def refusal(self, *arguments):
        """What the script says when it refuses {arguments}, and its exit code."""
        run = self.start(*arguments)
        said = run.communicate()[0]
        self.assertNotIn('Traceback', said)
        self.assertEqual(list(self.temp.iterdir()), [])
        return said, run.returncode

    def test_a_base_that_does_not_know_an_option_is_refused(self):
        for options in self.EACH_OPTION:
            with self.subTest(options):
                said, code = self.refusal('--acts', *options, 'HEAD')
                self.assertIn(f'The base is older than {options[0]}; compare without it, or name a later BASE_REF.', said)
                self.assertEqual(code, 1)

    def test_a_base_that_knows_the_weather_but_not_the_date_is_refused(self):
        self.learn_weather_and_night()
        said, code = self.refusal('--acts', '--weather', 'RAIN', '--date', '10-27', 'HEAD')
        self.assertIn('The base is older than --date; compare without it, or name a later BASE_REF.', said)
        self.assertEqual(code, 1)

    def test_the_options_of_the_acts_need_them(self):
        for options in self.EACH_OPTION:
            with self.subTest(options):
                said, code = self.refusal(*options)
                self.assertIn(f'error: {options[0]} needs --acts', said)
                self.assertEqual(code, 2)

    def test_a_default_base_that_is_head_is_said(self):
        self.assertIn('only uncommitted changes', self.compare())
        self.assertNotIn('only uncommitted changes', self.compare('HEAD'))
        self.paint_blue()
        self.git('commit', '--quiet', '--all', '-m', 'Blue')
        self.assertNotIn('only uncommitted changes', self.compare())

    @unittest.skipIf(os.name == 'nt', 'Windows ends a process without a signal')
    def test_ended_by_sigterm_it_leaves_nothing_behind(self):
        run = self.start(RENDER_SECONDS='1')
        deadline = time.monotonic() + 30
        while not (self.root / 'dist/preview/sheet.png').exists() and time.monotonic() < deadline:
            time.sleep(0.05)
        run.send_signal(signal.SIGTERM)
        said = run.communicate(timeout=30)[0]
        self.assertEqual(run.returncode, 143, said)
        self.assertEqual(list(self.temp.iterdir()), [])
        self.assertEqual(len(self.git('worktree', 'list').splitlines()), 1)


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

    def test_every_option_passed_on_is_checked_but_not_its_value(self):
        root = self.checkout('tools/preview/io/github/thomasschulze/casita/preview/RenderPreview.java',
                             'options.contains("--weather")\n')
        compare_module().check_knows(root, ['--weather', 'RAIN'])
        with self.assertRaises(SystemExit) as stopped:
            compare_module().check_knows(root, ['--weather', 'RAIN', '--added-later'])
        self.assertIn('older than --added-later', str(stopped.exception))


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

    def test_an_act_that_plays_on_neither_side_is_named_and_not_counted(self):
        acts = {'HAPPY': [], 'WINK': ['red'], 'SHY': []}
        self.assertEqual(self.compare(acts, acts), [
            'Played on neither side: HAPPY, SHY',
            'Compared 1 acts, every 40 ms, against the base: 0 differ.'])

    def test_an_act_that_plays_on_one_side_only_differs(self):
        self.assertEqual(self.compare({'HAPPY': [], 'SAD': ['red'] * 3}, {'HAPPY': ['red'] * 2, 'SAD': []}), [
            'HAPPY: 0 frames before, 2 now; 0 of the shared 0 differ',
            'SAD: 3 frames before, 0 now; 0 of the shared 0 differ',
            'Compared 2 acts, every 40 ms, against the base: 2 differ.'])
        self.assertFalse(self.diffs.exists())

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
        self.compare({'WINK': ['red']}, {'WINK': ['red']})
        self.assertEqual(list(self.diffs.iterdir()), [])


if __name__ == '__main__':
    unittest.main()
