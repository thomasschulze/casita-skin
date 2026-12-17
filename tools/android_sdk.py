"""Locate the Android SDK, its platform and the JDK tools, without assuming integer platform directory names."""
import os
import re
from pathlib import Path


def sdk_root():
    """The Android SDK named by ANDROID_HOME or ANDROID_SDK_ROOT, else ~/android-sdk."""
    return Path(os.environ.get('ANDROID_HOME', os.environ.get('ANDROID_SDK_ROOT', str(Path.home() / 'android-sdk'))))


def java_tool(name):
    """The JDK tool from JAVA_HOME if it is set, else the one on the PATH."""
    java_home = os.environ.get('JAVA_HOME')
    return str(Path(java_home) / 'bin' / name) if java_home else name


def android_platform(sdk_root, requested=None):
    platforms = Path(sdk_root) / 'platforms'
    if requested is not None:
        if not re.fullmatch(r'[0-9]+(?:\.[0-9]+)*', requested):
            raise ValueError('Android platform must be a numeric version such as 35 or 37.0.')
        jar = platforms / f'android-{requested}' / 'android.jar'
        if not jar.is_file():
            raise ValueError(f'Install Android platform android-{requested} before building.')
        return jar

    candidates = []
    for jar in platforms.glob('android-*/android.jar'):
        version = jar.parent.name.removeprefix('android-')
        if jar.is_file() and re.fullmatch(r'[0-9]+(?:\.[0-9]+)*', version):
            candidates.append((tuple(int(part) for part in version.split('.')), jar))
    if not candidates:
        raise ValueError('Install a numbered Android SDK platform before building.')
    return max(candidates, key=lambda candidate: candidate[0])[1]
