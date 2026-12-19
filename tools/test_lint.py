"""Check what the linter decides before it starts Checkstyle, without the network."""
import tempfile
import unittest
from pathlib import Path

from lint import checkstyle_jar, require_java

# The published SHA-256 test vector for the three bytes "abc".
ABC_SHA256 = 'ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad'


class CheckstyleJarTest(unittest.TestCase):
    def setUp(self):
        self.directory = tempfile.TemporaryDirectory()
        self.addCleanup(self.directory.cleanup)
        self.cache = Path(self.directory.name) / 'cache'
        self.release = Path(self.directory.name) / 'checkstyle-all.jar'

    def jar(self):
        return checkstyle_jar(self.cache, self.release.as_uri(), ABC_SHA256)

    def test_a_cached_jar_with_another_hash_is_refused(self):
        self.release.write_bytes(b'abc')
        self.jar().write_bytes(b'tampered')
        with self.assertRaisesRegex(ValueError, 'SHA-256'):
            self.jar()

    def test_a_download_with_another_hash_never_reaches_the_cache(self):
        self.release.write_bytes(b'cut off')
        with self.assertRaisesRegex(ValueError, 'SHA-256'):
            self.jar()
        self.assertFalse((self.cache / self.release.name).exists())
        self.release.write_bytes(b'abc')
        self.assertEqual(self.jar().read_bytes(), b'abc')


class RequireJavaTest(unittest.TestCase):
    def test_java_21_and_newer_are_accepted(self):
        for version in ('openjdk version "21" 2023-09-19',
                        'openjdk version "25.0.4" 2026-07-21',
                        'openjdk version "26-ea" 2026-03-17',
                        'Picked up JAVA_TOOL_OPTIONS: -Xmx1g\nopenjdk version "21.0.5" 2024-10-15'):
            with self.subTest(version):
                require_java(version)

    def test_older_java_is_named_in_the_error(self):
        for version, name in (('openjdk version "17.0.9" 2023-10-17', '17.0.9'),
                              ('java version "1.8.0_392"', '1.8.0_392')):
            with self.subTest(version), self.assertRaisesRegex(ValueError, f'needs Java 21 or newer.*{name}'):
                require_java(version)


if __name__ == '__main__':
    unittest.main()
