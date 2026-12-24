"""Check that the manifest, and the acts table in the docs, match the keys, acts and defaults in the Java code."""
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
SURROUNDINGS = 'screensaver/Surroundings.java'
# The settings group that holds everything of the screensaver, as Kiosk Satellite shows it.
SCREENSAVER_GROUP = 'Screensaver'


def acts():
    """The screensaver's acts in order as (name, settings key), from the one list of them: NAME("key", ...) in Act."""
    found = re.findall(r'^    ([A-Z][A-Z0-9_]*)\("(\w+)",', (CODE / 'animation/Act.java').read_text(encoding='utf-8'), re.M)
    if not found:
        raise AssertionError('no acts found in Act.java')
    return found


def act_keys():
    """The settings keys of the acts' switches, each once, in the order of the first act of each."""
    return list(dict.fromkeys(key for _, key in acts()))


def documented_acts():
    """The titles in the acts table of docs/screensaver.md, in order."""
    page = (ROOT / 'docs/screensaver.md').read_text(encoding='utf-8')
    table = re.search(r'^\| Act \| What happens \|\n\| --- \| --- \|\n((?:\|.*\n)+)', page, re.M)
    if not table:
        raise AssertionError('no acts table found in docs/screensaver.md')
    return [row.split('|')[1].strip() for row in table.group(1).splitlines()]


class ManifestTests(unittest.TestCase):
    def setUp(self):
        self.manifest = json.loads((ROOT / 'kiosk-satellite-plugin.json').read_text(encoding='utf-8'))
        self.settings = {setting['key']: setting for setting in self.manifest['settings']}

    def test_declares_exactly_the_keys_the_code_reads(self):
        keys = {java_constant('skin/SkinSettings.java', 'HOUSE_COLOR_KEY'), java_constant('skin/SkinSettings.java', 'BODY_MOTION_KEY'),
                java_constant('skin/SkinSettings.java', 'SOFT_LIGHT_KEY'),
                java_constant(SHOW, 'PAUSE_KEY'), *act_keys(), java_constant(SURROUNDINGS, 'WEATHER_ENTITY_KEY'), java_constant(SURROUNDINGS, 'SUN_ENTITY_KEY'),
                java_constant(SURROUNDINGS, 'MUSIC_ENTITY_KEY'),
                java_constant(SHOW, 'NIGHT_REST_KEY'), java_constant(SHOW, 'NIGHT_FROM_KEY'), java_constant(SHOW, 'NIGHT_UNTIL_KEY'),
                java_constant(SHOW, 'SOUTHERN_HEMISPHERE_KEY')}
        self.assertEqual(set(self.settings), keys)

    def test_every_act_has_a_switch_that_starts_on(self):
        for key in act_keys():
            setting = self.settings[key]
            self.assertEqual((setting['type'], setting['default'], setting['group']), ('boolean', True, SCREENSAVER_GROUP), key)

    def test_act_switches_come_once_each_in_the_order_of_the_code(self):
        keys = act_keys()
        self.assertEqual([setting['key'] for setting in self.manifest['settings'] if setting['key'] in keys], keys)

    def test_pixelguys_acts_share_one_switch(self):
        self.assertEqual({key for name, key in acts() if name.startswith('PIXELGUY')}, {'actPixelguy'})
        self.assertEqual(self.settings['actPixelguy']['title'], 'Pixelguy')

    def test_docs_table_holds_every_act_in_the_order_of_the_code(self):
        """An act with a switch of its own has the switch's title. Acts that share one have titles of their own, which
        begin with the switch's and hold every word of the act's name: PIXELGUY_DROP_IN is "Pixelguy drops in"."""
        titles, keys = documented_acts(), [key for _, key in acts()]
        self.assertEqual(len(titles), len(keys), titles)
        self.assertEqual(len(set(titles)), len(titles), 'every act has a title of its own')
        for title, (name, key) in zip(titles, acts(), strict=True):
            switch = self.settings[key]['title']
            if keys.count(key) == 1:
                self.assertEqual(title, switch, name)
            else:
                self.assertTrue(title.startswith(switch), f'{name} is listed as "{title}"')
                for word in name.lower().split('_'):
                    self.assertIn(word, title.lower(), name)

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

    def test_southern_hemisphere_is_a_switch_that_starts_off(self):
        setting = self.settings[java_constant(SHOW, 'SOUTHERN_HEMISPHERE_KEY')]
        self.assertEqual((setting['type'], setting['default'], setting['group']), ('boolean', False, SCREENSAVER_GROUP))

    def test_weather_entity_picks_only_weather_entities(self):
        setting = self.settings[java_constant(SURROUNDINGS, 'WEATHER_ENTITY_KEY')]
        self.assertEqual((setting['type'], setting['default'], setting['group']), ('entity', '', SCREENSAVER_GROUP))
        self.assertEqual(setting['domains'], ['weather'])
        self.assertIn('host.read', self.manifest['capabilities'], 'reading an entity needs host.read')

    def test_sun_entity_picks_sun_entities_and_starts_on_sun_sun(self):
        setting = self.settings[java_constant(SURROUNDINGS, 'SUN_ENTITY_KEY')]
        self.assertEqual((setting['type'], setting['default'], setting['group']), ('entity', java_constant(SURROUNDINGS, 'DEFAULT_SUN_ENTITY_ID'), SCREENSAVER_GROUP))
        self.assertEqual(setting['default'], 'sun.sun')
        self.assertEqual(setting['domains'], ['sun'])
        hours = re.search(r'day from (\d+):00 to (\d+):00', setting['description'])
        self.assertIsNotNone(hours, 'the description names the clock fallback')
        self.assertEqual((int(hours.group(1)), int(hours.group(2))), (java_constant(SURROUNDINGS, 'DAWN_HOUR'), java_constant(SURROUNDINGS, 'DUSK_HOUR')))

    def test_music_entity_picks_only_media_players(self):
        setting = self.settings[java_constant(SURROUNDINGS, 'MUSIC_ENTITY_KEY')]
        self.assertEqual((setting['type'], setting['default'], setting['group']), ('entity', '', SCREENSAVER_GROUP))
        self.assertEqual(setting['domains'], ['media_player'])
        pause = re.search(r'a quarter as long \(at least (\d+) seconds on average\)', setting['description'])
        self.assertIsNotNone(pause, 'the description names the pause while music plays')
        schedule = (CODE / 'animation/ShowSchedule.java').read_text(encoding='utf-8')
        self.assertIn('MUSIC_PAUSE_DIVISOR = 4;', schedule)
        self.assertEqual(int(pause.group(1)) * 1000, int(re.search(r'MIN_MUSIC_PAUSE_MS = ([\d_]+);', schedule).group(1).replace('_', '')))

    def test_soft_light_is_a_switch_that_starts_on(self):
        setting = self.settings[java_constant('skin/SkinSettings.java', 'SOFT_LIGHT_KEY')]
        self.assertEqual((setting['type'], setting['default']), ('boolean', True))
        self.assertNotIn('group', setting, 'it lights the voice skin and the screensaver alike')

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
