"""Check what the preview's scripts pass on of the options for how an act looks, and how they name its pictures after them."""
import argparse
import contextlib
import io
import unittest

from preview_act import add_look_options, look_of


def look(*arguments):
    """What look_of makes of {arguments}: the options for RenderPreview and the name."""
    parser = argparse.ArgumentParser()
    add_look_options(parser)
    return look_of(parser.parse_args(arguments))


class LookTest(unittest.TestCase):
    def test_without_options_there_is_nothing_to_pass_on_and_no_name(self):
        self.assertEqual(look(), ([], ''))

    def test_every_option_is_passed_on_and_named_in_one_order(self):
        options = ['--weather', 'SNOW', '--sun', '5', '--date', '10-27', '--size', '1080x1920', '--no-soft-light']
        shuffled = ['--no-soft-light', '--size', '1080x1920', '--sun', '5', '--date', '10-27', '--weather', 'SNOW']
        for typed in (options, shuffled):
            with self.subTest(typed):
                self.assertEqual(look(*typed), (options, 'snow-sun5-10-27-1080x1920-no-soft-light'))
        self.assertEqual(look('--night', '--weather', 'rain'), (['--weather', 'rain', '--night'], 'rain-night'))

    def test_one_sun_has_one_name(self):
        for degrees, name in (('5', 'sun5'), ('5.0', 'sun5'), ('-5', 'sun-5'), ('26.7', 'sun26.7'), ('0', 'sun0'), ('-0', 'sun0')):
            with self.subTest(degrees):
                self.assertEqual(look('--sun', degrees), (['--sun', name[3:]], name))

    def test_a_constant_has_one_name_in_any_case(self):
        self.assertEqual(look('--weather', 'PARTLY_CLOUDY')[1], 'partly-cloudy')
        self.assertEqual(look('--weather', 'Partly_Cloudy')[1], 'partly-cloudy')

    def test_no_name_leads_to_another_folder(self):
        for typed in ('../..', '..', '.', '/etc', 'a/../../b', '..\\..', 'c:\\x', '~'):
            for option in ('--weather', '--date', '--size'):
                with self.subTest(typed, option=option):
                    self.assertRegex(look(option, typed)[1], r'\A[a-z-]+\Z')

    def test_night_and_a_sun_exclude_each_other(self):
        said = io.StringIO()
        with contextlib.redirect_stderr(said), self.assertRaises(SystemExit):
            look('--night', '--sun', '5')
        self.assertIn('--sun: not allowed with argument --night', said.getvalue())


if __name__ == '__main__':
    unittest.main()
