#!/usr/bin/env python3
"""Exercise Casita against the SDK without a device."""
import argparse
import os
import sys
from pathlib import Path
import subprocess
from concurrent.futures import ThreadPoolExecutor
import tempfile

sys.path.insert(0, str(Path(__file__).resolve().parent))
from android_sdk import android_platform, java_tool as tool, sdk_root
from javac import compile_java

root = Path(__file__).resolve().parents[1]


def named(tests, name):
    """The {tests} that {name} means: a full class name or its end, from a package on."""
    return [test for test in tests if f'.{test}'.endswith(f'.{name}')]


def main(arguments=None):
    # Every test is found by its name, so none can be forgotten.
    tests = ['.'.join(path.relative_to(root / 'tests').with_suffix('').parts) for path in sorted((root / 'tests').rglob('*Test.java'))]
    scripts = [path.name for path in sorted((root / 'tools').glob('test_*.py'))]
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('names', nargs='*', metavar='class',
                        help='Java test class to run alone and show the output of, such as RainTest or render.RainTest; without one, every test runs')
    names = parser.parse_args(arguments).names
    if names:
        unknown = [name for name in names if not named(tests, name)]
        if unknown:
            parser.error(f'no test class under tests/ named: {", ".join(unknown)}')
        wanted = {test for name in names for test in named(tests, name)}
        tests, scripts = [test for test in tests if test in wanted], []
    # The SDK's overlay classes use Android views. The tests never draw one,
    # so the platform's stub classes are enough to compile and load them.
    try:
        platform = str(android_platform(sdk_root()))
    except ValueError as error:
        raise SystemExit(str(error)) from error
    # The preview tools are compiled too, so they keep to Java 8 and follow the code they draw.
    sources = [*sorted((root / 'sdk/src').rglob('*.java')), *sorted((root / 'src').rglob('*.java')), *sorted((root / 'tests').rglob('*.java')),
               *sorted((root / 'tools/preview').rglob('*.java'))]
    with tempfile.TemporaryDirectory(prefix='kiosk-plugin-test-') as directory:
        compile_java(sources, directory, [platform])

        def run(command):
            return subprocess.run(command, capture_output=True, text=True, errors='replace', cwd=root)

        # Each test class runs in its own JVM, as its static state needs, but they all run at once, the scripts too.
        java = [tool('java'), '-ea', '-cp', os.pathsep.join([directory, platform])]
        commands = [[*java, test] for test in tests] + [[sys.executable, str(root / 'tools' / script)] for script in scripts]
        with ThreadPoolExecutor(max_workers=os.cpu_count()) as pool:
            results = list(zip(tests + scripts, pool.map(run, commands), strict=True))
        # The results come in the order of the names, whichever finished first; the output only of the scripts, of the classes named and of those that failed.
        failed = [test for test, result in results if result.returncode != 0]
        for test, result in results:
            print(('FAIL ' if result.returncode else 'ok   ') + test)
            if (names or test in scripts) and not result.returncode:
                print(result.stdout, end='')
        for test, result in results:
            if result.returncode:
                print(f'\n===== {test} (exit {result.returncode}) =====')
                print(result.stdout, end='')
                print(result.stderr, end='', file=sys.stderr)
        if failed:
            raise SystemExit(f'{len(failed)} of {len(results)} tests failed.')


if __name__ == '__main__':
    main()
