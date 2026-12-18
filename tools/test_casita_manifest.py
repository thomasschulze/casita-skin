"""Check that the manifest's settings match the keys and default color the Java code uses."""
import json
import re
import unittest
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
CODE = ROOT / 'src/io/github/thomasschulze/casita'


def java_constant(path, name):
    match = re.search(rf'\b{name}\s*=\s*("[^"]*"|0x[0-9A-Fa-f]+|[0-9]+)\s*;', (CODE / path).read_text(encoding='utf-8'))
    if not match:
        raise AssertionError(f'{name} not found in {path}')
    value = match.group(1)
    if value.startswith('"'):
        return json.loads(value)
    return int(value, 16) if value.startswith('0x') else int(value)


SHOW = 'screensaver/ShowSettings.java'
WEATHER = 'screensaver/WeatherFeed.java'
SUN = 'screensaver/SunFeed.java'
MUSIC = 'screensaver/MusicFeed.java'
SUN_POSITION = 'screensaver/SunPositionSource.java'
# The settings group that holds everything of the screensaver, as Kiosk Satellite shows it.
SCREENSAVER_GROUP = 'Screensaver'


def act_keys():
    """The settings keys of the screensaver's acts, as each Trick declares it: NAME("key", new SomeAct())."""
    keys = re.findall(r'^\s*[A-Z_]+\("(\w+)", new \w+Act\(\)\)', (CODE / 'animation/Trick.java').read_text(encoding='utf-8'), re.M)
    if not keys:
        raise AssertionError('no act keys found in Trick.java')
    return keys


class ManifestTests(unittest.TestCase):
    def setUp(self):
        self.manifest = json.loads((ROOT / 'kiosk-satellite-plugin.json').read_text(encoding='utf-8'))
        self.settings = {setting['key']: setting for setting in self.manifest['settings']}

    def test_declares_exactly_the_keys_the_code_reads(self):
        keys = {java_constant('skin/SkinSettings.java', 'HOUSE_COLOR_KEY'), java_constant('skin/SkinSettings.java', 'BODY_MOTION_KEY'),
                java_constant('skin/SkinSettings.java', 'SOLID_KEY'),
                java_constant(SHOW, 'PAUSE_KEY'), *act_keys(), java_constant(WEATHER, 'ENTITY_KEY'), java_constant(SUN, 'ENTITY_KEY'),
                java_constant(MUSIC, 'ENTITY_KEY'),
                java_constant(SHOW, 'NIGHT_REST_KEY'), java_constant(SHOW, 'NIGHT_FROM_KEY'), java_constant(SHOW, 'NIGHT_UNTIL_KEY')}
        self.assertEqual(set(self.settings), keys)

    def test_every_act_is_a_switch_that_starts_on(self):
        keys = act_keys()
        self.assertEqual(len(keys), len(set(keys)))
        self.assertEqual(len(keys), 15)
        for key in keys:
            setting = self.settings[key]
            self.assertEqual((setting['type'], setting['default'], setting['group']), ('boolean', True, SCREENSAVER_GROUP), key)

    def test_pause_range_and_default_match_the_code(self):
        pause = self.settings[java_constant(SHOW, 'PAUSE_KEY')]
        self.assertEqual(pause['type'], 'number')
        self.assertEqual(pause['default'], java_constant(SHOW, 'DEFAULT_PAUSE_SECONDS'))
        self.assertEqual(pause['min'], java_constant(SHOW, 'MIN_PAUSE_SECONDS'))
        self.assertEqual(pause['max'], java_constant(SHOW, 'MAX_PAUSE_SECONDS'))
        self.assertEqual((pause['default'] - pause['min']) % pause['step'], 0)

    def test_night_rest_is_on_from_22_until_7_by_default(self):
        rest = self.settings[java_constant(SHOW, 'NIGHT_REST_KEY')]
        self.assertEqual((rest['type'], rest['default'], rest['group']), ('boolean', True, SCREENSAVER_GROUP))
        for key, default in (('NIGHT_FROM_KEY', 'DEFAULT_NIGHT_FROM_HOUR'), ('NIGHT_UNTIL_KEY', 'DEFAULT_NIGHT_UNTIL_HOUR')):
            hour = self.settings[java_constant(SHOW, key)]
            self.assertEqual((hour['type'], hour['min'], hour['max'], hour['step'], hour['group']), ('number', 0, 23, 1, SCREENSAVER_GROUP), key)
            self.assertEqual(hour['default'], java_constant(SHOW, default), key)
        self.assertEqual((self.settings['nightFrom']['default'], self.settings['nightUntil']['default']), (22, 7))

    def test_weather_entity_picks_only_weather_entities(self):
        setting = self.settings[java_constant(WEATHER, 'ENTITY_KEY')]
        self.assertEqual((setting['type'], setting['default'], setting['group']), ('entity', '', SCREENSAVER_GROUP))
        self.assertEqual(setting['domains'], ['weather'])
        self.assertIn('host.read', self.manifest['capabilities'], 'reading an entity needs host.read')

    def test_sun_entity_picks_sun_entities_and_starts_on_sun_sun(self):
        setting = self.settings[java_constant(SUN, 'ENTITY_KEY')]
        self.assertEqual((setting['type'], setting['default'], setting['group']), ('entity', java_constant(SUN, 'DEFAULT_ENTITY_ID'), SCREENSAVER_GROUP))
        self.assertEqual(setting['default'], 'sun.sun')
        self.assertEqual(setting['domains'], ['sun'])
        hours = re.search(r'day from (\d+):00 to (\d+):00', setting['description'])
        self.assertIsNotNone(hours, 'the description names the clock fallback')
        self.assertEqual((int(hours.group(1)), int(hours.group(2))), (java_constant(SUN_POSITION, 'DAWN_HOUR'), java_constant(SUN_POSITION, 'DUSK_HOUR')))

    def test_music_entity_picks_only_media_players(self):
        setting = self.settings[java_constant(MUSIC, 'ENTITY_KEY')]
        self.assertEqual((setting['type'], setting['default'], setting['group']), ('entity', '', SCREENSAVER_GROUP))
        self.assertEqual(setting['domains'], ['media_player'])
        rest = re.search(r'a quarter as long \(at least (\d+) seconds on average\)', setting['description'])
        self.assertIsNotNone(rest, 'the description names the rest while music plays')
        schedule = (CODE / 'animation/ShowSchedule.java').read_text(encoding='utf-8')
        self.assertIn('MUSIC_REST_DIVISOR = 4;', schedule)
        self.assertEqual(int(rest.group(1)) * 1000, int(re.search(r'MIN_MUSIC_REST_MS = ([\d_]+);', schedule).group(1).replace('_', '')))

    def test_the_3d_look_is_a_switch_that_starts_off(self):
        setting = self.settings[java_constant('skin/SkinSettings.java', 'SOLID_KEY')]
        self.assertEqual((setting['type'], setting['default']), ('boolean', False))
        self.assertNotIn('group', setting, 'it applies to the voice skin and the screensaver alike')
        camera = (CODE / 'render/OrthoCamera.java').read_text(encoding='utf-8')
        for constant in ('REST_YAW', 'PITCH'):
            found = re.search(constant + r' = ([\d.]+)f?;', camera)
            self.assertIsNotNone(found, f'{constant} is a number in OrthoCamera')
            degrees = found.group(1).removesuffix('.0')
            self.assertIn(degrees + ' degrees', setting['description'], f'the description names {constant}')

    def test_house_color_default_is_the_drawings_default(self):
        key = java_constant('skin/SkinSettings.java', 'HOUSE_COLOR_KEY')
        default = int(self.settings[key]['default'].lstrip('#'), 16) | 0xFF000000
        self.assertEqual(default, java_constant('render/CasitaStyle.java', 'DEFAULT_BODY_COLOR'))

    def test_texts_fit_kiosk_satellites_limits(self):
        """KS refuses to install or update a plugin ("Invalid <field>") whose texts are blank or too long.

        The limits are those of Kiosk Satellite's PluginManifest.kt (validate and validateFields).
        """
        def check(where, obj, field, limit):
            value = obj[field]
            self.assertTrue(isinstance(value, str) and value.strip(), f'{where}.{field} is blank')
            self.assertLessEqual(len(value), limit, f'{where}.{field} has {len(value)} characters, KS allows {limit}')

        for field, limit in (('id', 64), ('name', 80), ('version', 40), ('entryClass', 200),
                             ('description', 1000), ('author', 120), ('license', 120)):
            check('manifest', self.manifest, field, limit)
        for key, setting in self.settings.items():
            check(key, setting, 'key', 64)
            check(key, setting, 'title', 80)
            for field, limit in (('description', 400), ('group', 80)):
                if field in setting:
                    check(key, setting, field, limit)

    def test_declares_the_screensaver(self):
        self.assertIn('screensaver', self.manifest['capabilities'])

    def test_texts_name_the_screensaver_as_the_code_publishes_it(self):
        """The mode's title is the one on-screen string in Java; the manifest and the install steps must use it."""
        title = java_constant('screensaver/ShowScreensaver.java', 'TITLE')
        self.assertIn(title, self.manifest['description'])
        listed = f"**{title}** under **Screensaver > Screensaver mode**"
        self.assertIn(listed, (ROOT / 'README.md').read_text(encoding='utf-8'), 'the README names the mode as KS lists it')

    def test_reads_the_tool_lines_for_the_result_panel(self):
        self.assertIn('voice.text', self.manifest['capabilities'], 'the tool lines of a turn come with voice.text')
        self.assertIn('host.read', self.manifest['capabilities'], 'voice.text needs host.read')

    def test_entry_class_exists(self):
        entry = self.manifest['entryClass'].replace('.', '/') + '.java'
        self.assertTrue((ROOT / 'src' / entry).is_file(), entry)


if __name__ == '__main__':
    unittest.main()
