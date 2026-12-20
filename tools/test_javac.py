"""Check that javac reads its sources from a file, so a deep checkout stays under Windows' command line limit."""
import subprocess
import tempfile
import unittest
from pathlib import Path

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


if __name__ == '__main__':
    unittest.main()
