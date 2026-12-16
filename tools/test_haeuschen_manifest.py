"""Check that the manifest's settings match the keys and default color the Java code uses."""
import json
import re
import unittest
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
CODE = ROOT / 'src/io/github/thomasschulze/haeuschen'


def java_constant(path, name):
    match = re.search(rf'\b{name}\s*=\s*("[^"]*"|0x[0-9A-Fa-f]+)\s*;', (CODE / path).read_text(encoding='utf-8'))
    if not match:
        raise AssertionError(f'{name} not found in {path}')
    value = match.group(1)
    return json.loads(value) if value.startswith('"') else int(value, 16)


class ManifestTests(unittest.TestCase):
    def setUp(self):
        self.manifest = json.loads((ROOT / 'kiosk-satellite-plugin.json').read_text(encoding='utf-8'))
        self.settings = {setting['key']: setting for setting in self.manifest['settings']}

    def test_declares_exactly_the_keys_the_code_reads(self):
        keys = {java_constant('skin/SkinSettings.java', 'HOUSE_COLOR_KEY'), java_constant('skin/SkinSettings.java', 'BODY_MOTION_KEY')}
        self.assertEqual(set(self.settings), keys)

    def test_house_color_default_is_the_drawings_default(self):
        key = java_constant('skin/SkinSettings.java', 'HOUSE_COLOR_KEY')
        default = int(self.settings[key]['default'].lstrip('#'), 16) | 0xFF000000
        self.assertEqual(default, java_constant('render/CasitaStyle.java', 'DEFAULT_BODY_COLOR'))

    def test_declares_the_screensaver(self):
        self.assertIn('screensaver', self.manifest['capabilities'])

    def test_entry_class_exists(self):
        entry = self.manifest['entryClass'].replace('.', '/') + '.java'
        self.assertTrue((ROOT / 'src' / entry).is_file(), entry)


if __name__ == '__main__':
    unittest.main()
