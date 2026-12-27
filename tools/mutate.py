#!/usr/bin/env python3
"""Show which errors in the code the tests miss: put each error of a list into a copy of the repo and run the tests named for it.

The copy is of the checkout this script lies in, as it is on disk, also what is not committed. The list is TOML, as in
this made-up example; nothing is escaped in '...' and in '''...''', which may have several lines:

  [[error]]
  file = 'src/io/github/thomasschulze/casita/render/Drop.java'  # from the root of the repo
  old = 'speed * seconds'    # must be there exactly once
  new = 'speed'              # '' deletes it
  test = 'render.RainTest'   # Java classes as for test.py, or a script in tools/ and its cases: 'test_lint.py CheckstyleJarTest'

First each test runs once without an error and has to be green. Then the errors run one after the other, about 5 to 20 seconds
each for a Java class, and of each it says:

  noticed   a test turned red; the lines below tell whether for the right reason
  MISSED    the tests ran and stayed green; it says if some were skipped
  NOT RUN   the tests did not run to their end, as with code that does not compile, or all were skipped, as some are
            without Pillow

The exit code is 0 if all errors were noticed, 1 if one was missed, 2 if not all could be checked.

An error is code that runs with your rights: write none that reaches outside the repo. There is no time limit, so one that
makes a loop endless hangs the script until you end it; a Java test that runs at that moment goes on and has to be ended too,
and if Java is just being compiled, a folder casita-mutate-* may stay behind among the temporary files.
A script that compiles Java itself, such as test_render_preview.py, may turn red over code that does not compile, and so may
one that uses the code in its setUpClass over code that does not load: that counts as noticed, even if no test ran.
A script has to end with the exit code of unittest and print nothing like the last lines of unittest, or the verdict may be wrong.
Needs Python 3.11 or newer.
"""
import argparse
import os
import re
import shutil
import signal
import subprocess
import sys
import tempfile
import time
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
# How unittest ends, and how test.py names each class.
ENDED = re.compile(r'^Ran (\d+) tests? in .*\n\n(OK|FAILED|NO TESTS RAN)(?: \(.*?(?:skipped=(\d+).*)?\))?$', re.MULTILINE)
CLASS = re.compile(r'^(?:ok  |FAIL) [\w.]+$', re.MULTILINE)
RED = re.compile(r'^(?:(?:FAIL|ERROR): |Exception in thread |[\w.]*Error\b).*', re.MULTILINE)
# What follows the place in javac's line is in the system's language.
JAVAC = re.compile(r'^.+\.java:\d+: .*', re.MULTILINE)


def fail(text):
    print(f'Could not check: {text}')
    sys.exit(2)


def read(name):
    """The errors of the list {name}, or of stdin if it is -."""
    try:
        import tomllib
        text = sys.stdin.buffer.read() if name == '-' else Path(name).read_bytes()
        errors = tomllib.loads(text.decode()).get('error')
    except ImportError:  # Python 3.10
        fail('this needs Python 3.11 or newer')
    except (OSError, ValueError) as error:
        fail(f'{name}: {error}')
    if not errors or not isinstance(errors, list) or not all(isinstance(error, dict) for error in errors):
        fail(f'{name}: no [[error]] in it')
    return errors


def script_of(test):
    """The name of the script in tools/ that {test} begins with, or None if it names Java classes."""
    script = test.split()[0].removeprefix('tools/')
    return script if script.endswith('.py') else None


def fault_in(error, original):
    """What is wrong with an {error} of the list, or None."""
    if error.keys() != {'file', 'old', 'new', 'test'} or not all(isinstance(value, str) for value in error.values()):
        return 'it needs the texts file, old, new and test, and nothing else'
    # An absolute path would reach the real file, and so would one that climbs out of the copy.
    path = (original / error['file']).resolve()
    if '..' in Path(error['file']).parts or not path.is_relative_to(original):
        return 'the file must lie in the repo, with no .. in its path'
    if not path.is_file():
        return 'there is no such file'
    old, text = error['old'].encode(), path.read_bytes()
    if not old:
        return 'old is empty'
    if error['old'] == error['new']:
        return 'old and new are the same'
    if old not in text:
        return 'old is not there'
    if text.find(old) != text.rfind(old):
        return 'old is there more than once'
    if not error['test'].strip():
        return 'test is empty'
    script = script_of(error['test'])
    if script and script not in os.listdir(original / 'tools'):
        return f'there is no script {script} in tools/'
    return None


def verdict(said, code, script):
    """What came of a run of a {script}, or of Java classes, that said {said} and ended with exit code {code}: noticed, MISSED or
    NOT RUN, and the lines that show why."""
    last = said.strip().splitlines()[-5:]
    if script:
        ran, word, skipped = (ENDED.findall(said) or [('0', '', '')])[-1]
    else:
        ran, skipped = len(CLASS.findall(said)), ''
        word = 'OK' if ran else ''
    # Only the exit code tells red from green: what a test prints may look like the end of unittest and comes after it.
    if code and word in ('OK', 'FAILED'):
        return 'noticed', RED.findall(said)[:6] or last
    skips = [f'{skipped} of {ran} tests skipped'] if skipped else []
    if int(ran) <= int(skipped or 0):
        return 'NOT RUN', skips or JAVAC.findall(said)[:6] or last
    return 'MISSED', skips


def run(original, test, error=None):
    """Runs {test} in a fresh copy of {original}, with {error} in it. Returns the verdict on it and all that was said."""
    copy, temp = original.with_name('copy'), original.with_name('temp')
    shutil.copytree(original, copy, symlinks=True)
    if error:
        path = copy / error['file']
        path.write_bytes(path.read_bytes().replace(error['old'].encode(), error['new'].encode()))
    script, words = script_of(test), test.split()
    command = [str(copy / 'tools' / script), *words[1:]] if script else [str(copy / 'tools/test.py'), *words]
    # What the tests leave in their temp folder goes with the copies.
    temp.mkdir(exist_ok=True)
    # Bytecode may be kept outside the copy, where the next error would find it, and colors would hide how unittest ends.
    env = {**os.environ, **dict.fromkeys(('TMPDIR', 'TEMP', 'TMP'), str(temp)), 'PYTHONDONTWRITEBYTECODE': '1', 'PYTHON_COLORS': '0'}
    ended = subprocess.run([sys.executable, *command], cwd=copy, env=env, stdin=subprocess.DEVNULL,
                           stdout=subprocess.PIPE, stderr=subprocess.STDOUT, text=True, errors='replace')
    shutil.rmtree(copy)
    said = ended.stdout.replace(f'{copy}{os.sep}', '')
    return verdict(said, ended.returncode, script), said


def attempt(original, number, error):
    """Runs the test of an {error} with it in place and prints what came of it. Returns the result."""
    (result, why), _ = run(original, error['test'], error)
    text, old = (original / error['file']).read_bytes(), error['old']
    # The line of the text it shows, which may come after line breaks.
    line = text[:text.index(old.strip().encode(), text.index(old.encode()))].count(b'\n') + 1
    print(f'{number:3} {result:8} {error["file"]}:{line}  {(old.strip() or repr(old)).splitlines()[0]}')
    for reason in why:
        print(f'{"":13}{reason.strip()[:150]}')
    return result


def check(errors, original):
    """Tries all {errors} on copies of the repo, beside the folder {original}, the copy without one. Returns the exit code."""
    began = time.monotonic()
    print(f'Tests a copy of {ROOT}')
    shutil.copytree(ROOT, original, symlinks=True, ignore=shutil.ignore_patterns('.git', 'dist', '__pycache__'))
    faults = [f'\n  error {number}: {fault}' for number, error in enumerate(errors, 1) if (fault := fault_in(error, original))]
    if faults:
        fail(f'the list has faults{"".join(faults)}')
    for test in dict.fromkeys(error['test'] for error in errors):
        (result, _), said = run(original, test)
        if result != 'MISSED':
            print(said)
            fail(f'without an error, {test} must run at least one test and be green')
    results = [attempt(original, number, error) for number, error in enumerate(errors, 1)]
    noticed, missed, left = map(results.count, ('noticed', 'MISSED', 'NOT RUN'))
    print(f'{len(errors)} error{"s" * (len(errors) != 1)}: {noticed} noticed, {missed} missed, {left} not run, {time.monotonic() - began:.0f} s.')
    return 2 if left else 1 if missed else 0


def main():
    # Each line is there at once, also in a file, and none fails over a character that Windows' code page lacks.
    sys.stdout.reconfigure(line_buffering=True, errors='replace')
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument('list', help='the TOML file with the errors, or - for stdin')
    errors = read(parser.parse_args().list)
    if Path(tempfile.gettempdir()).resolve().is_relative_to(ROOT):
        fail('the folder for temporary files must lie outside the repo, or the copy would copy itself')
    # A time limit ends the script by SIGTERM. As an exception it still clears the copies away, but for what a javac that goes on writes.
    signal.signal(signal.SIGTERM, lambda *_: sys.exit(143))
    try:
        with tempfile.TemporaryDirectory(prefix='casita-mutate-', ignore_cleanup_errors=True) as folder:
            sys.exit(check(errors, Path(folder).resolve() / 'original'))
    except OSError as error:  # Such as a full disk: exit code 1 would mean that an error was missed.
        fail(error)


if __name__ == '__main__':
    main()
