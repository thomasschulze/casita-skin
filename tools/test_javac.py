"""Check that javac reads its sources from a file, so a deep checkout stays under Windows' command line limit,
and that it warns of the code, not of Java 8."""
import subprocess
import sys
import tempfile
import unittest
from pathlib import Path
from unittest import mock

from javac import argfile_text, compile_java

# CreateProcess on Windows takes at most 32767 characters of command line.
WINDOWS_LIMIT = 32767


class JavacTests(unittest.TestCase):
    def test_each_source_is_one_quoted_line_with_backslashes_and_quotes_escaped(self):
        self.assertEqual(argfile_text(['a b/One.java', 'C:\\x\\Two.java', 'say "hi".java']),
                         '"a b/One.java"\n"C:\\\\x\\\\Two.java"\n"say \\"hi\\".java"\n')

    def test_javac_compiles_more_sources_than_one_command_line_holds(self):
        with tempfile.TemporaryDirectory() as directory:
            sources, classes = Path(directory) / 'deep sources with spaces', Path(directory) / 'classes'
            sources.mkdir()
            classes.mkdir()
            names = [f'SourceNumber{n:03d}WithANameLongEnoughToFillTheCommandLineQuickly' for n in range(300)]
            files = [sources / f'{name}.java' for name in names]
            for name, file in zip(names, files, strict=True):
                file.write_text(f'class {name} {{}}\n', encoding='utf-8')
            self.assertGreater(len(subprocess.list2cmdline(map(str, files))), WINDOWS_LIMIT)
            compile_java(files, classes)
            self.assertEqual(sorted(path.name for path in classes.iterdir()), sorted(f'{name}.class' for name in names))

    def test_javac_reads_the_file_in_utf8_whatever_its_default_charset(self):
        # Before JDK 18 javac read the file in the platform's charset, windows-1252 on a German or English Windows.
        with tempfile.TemporaryDirectory() as directory, \
                mock.patch.dict('os.environ', {'JAVA_TOOL_OPTIONS': '-Dfile.encoding=COMPAT'}):
            sources, classes = Path(directory) / 'Jörg', Path(directory) / 'classes'
            sources.mkdir()
            classes.mkdir()
            (sources / 'Umlaut.java').write_text('class Umlaut {}\n', encoding='utf-8')
            compile_java([sources / 'Umlaut.java'], classes)
            self.assertTrue((classes / 'Umlaut.class').is_file())

    def test_javac_warns_of_the_code_but_not_that_java_8_is_old(self):
        with tempfile.TemporaryDirectory() as directory:
            source = Path(directory) / 'Source.java'
            source.write_text('class Source { String s = String.format("%s", null); }\n', encoding='utf-8')
            # javac writes past sys.stderr, so only a process of its own shows what it says. Its words are in the system's language.
            compiled = subprocess.run([sys.executable, '-c', 'import sys, javac; javac.compile_java(sys.argv[1:2], sys.argv[2])', str(source), directory],
                                      cwd=Path(__file__).resolve().parent, check=True, stderr=subprocess.PIPE, text=True, errors='replace')
            self.assertIn('Source.java:1:', compiled.stderr)
            self.assertNotIn('[options]', compiled.stderr)


if __name__ == '__main__':
    unittest.main()
