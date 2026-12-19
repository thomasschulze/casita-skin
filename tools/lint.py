#!/usr/bin/env python3
"""Lint the Java code with Checkstyle and the Python code with Ruff."""
import hashlib
import importlib.util
import re
import subprocess
import sys
import urllib.request
from pathlib import Path

from android_sdk import java_tool

ROOT = Path(__file__).resolve().parents[1]
CHECKSTYLE_VERSION = '14.5.0'
CHECKSTYLE_SHA256 = '7c0244e749b5265b0ee0c5af17b9eedfe89cb67224b7b25403953d0fa98f2b01'
CHECKSTYLE_URL = ('https://github.com/checkstyle/checkstyle/releases/download/'
                  f'checkstyle-{CHECKSTYLE_VERSION}/checkstyle-{CHECKSTYLE_VERSION}-all.jar')
CHECKSTYLE_JAVA = 21


def checkstyle_jar(cache, url=CHECKSTYLE_URL, sha256=CHECKSTYLE_SHA256):
    """The Checkstyle jar in the cache, downloaded on first use; its hash is checked every time."""
    def check(data, source):
        if hashlib.sha256(data).hexdigest() != sha256:
            raise ValueError(f'{source} does not have the expected SHA-256 {sha256}.')

    jar = Path(cache) / url.rsplit('/', 1)[-1]
    if jar.is_file():
        check(jar.read_bytes(), jar)
        return jar
    with urllib.request.urlopen(url) as response:
        data = response.read()
    check(data, url)
    jar.parent.mkdir(parents=True, exist_ok=True)
    # Renamed once complete, so an interrupted run leaves no broken jar behind.
    partial = jar.with_suffix('.part')
    partial.write_bytes(data)
    partial.replace(jar)
    return jar


def require_java(version_output):
    """Raise a ValueError unless the output of java -version names a Java that can run Checkstyle."""
    version = re.search(r'version "(([0-9]+)[^"]*)"', version_output)
    if not version or int(version[2]) < CHECKSTYLE_JAVA:
        found = f'found {version[1]}' if version else 'its version could not be read'
        raise ValueError(f'Checkstyle {CHECKSTYLE_VERSION} needs Java {CHECKSTYLE_JAVA} or newer; {found}. Set JAVA_HOME.')


def checkstyle():
    """Run Checkstyle over our own Java code; sdk/ is vendored and left alone. True if it found nothing."""
    java = java_tool('java')
    require_java(subprocess.run([java, '-version'], capture_output=True, text=True, errors='replace').stderr)
    jar = checkstyle_jar(Path.home() / '.cache/casita-lint')
    # The messages would otherwise follow the system's language.
    return subprocess.run([java, '-Duser.language=en', '-jar', str(jar), '-c', 'config/checkstyle/checkstyle.xml',
                           'src', 'tests', 'tools/preview'], cwd=ROOT).returncode == 0


def ruff():
    """Run Ruff over our Python code. True if it found nothing."""
    if importlib.util.find_spec('ruff') is None:
        raise ValueError(f'Ruff is missing. Install it with: "{sys.executable}" -m pip install -r requirements-lint.txt')
    return subprocess.run([sys.executable, '-m', 'ruff', 'check', 'tools', '.claude/skills'], cwd=ROOT).returncode == 0


def main():
    # Both always run, so one call shows every finding.
    failed = []
    for name, linter in (('Checkstyle', checkstyle), ('Ruff', ruff)):
        print(f'== {name}', flush=True)
        try:
            passed = linter()
        except (OSError, ValueError) as error:
            print(error, file=sys.stderr, flush=True)
            passed = False
        if not passed:
            failed.append(name)
    if failed:
        raise SystemExit(f'Lint failed: {", ".join(failed)}.')


if __name__ == '__main__':
    main()
