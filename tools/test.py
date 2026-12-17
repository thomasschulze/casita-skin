#!/usr/bin/env python3
"""Exercise Nabu Casa against the SDK without a device."""
import os
import sys
from pathlib import Path
import subprocess
import tempfile

sys.path.insert(0, str(Path(__file__).resolve().parent))
from android_sdk import android_platform

root = Path(__file__).resolve().parents[1]
java_home = os.environ.get('JAVA_HOME')
def tool(name):
    return str(Path(java_home) / 'bin' / name) if java_home else name
# The SDK's overlay classes use Android views. The tests never draw one,
# so the platform's stub classes are enough to compile and load them.
sdk_root = Path(os.environ.get('ANDROID_HOME', os.environ.get('ANDROID_SDK_ROOT', str(Path.home() / 'android-sdk'))))
try:
    platform = str(android_platform(sdk_root))
except ValueError as error:
    raise SystemExit(str(error)) from error
sources = [*sorted((root / 'sdk/src').rglob('*.java')), *sorted((root / 'src').rglob('*.java')), *sorted((root / 'tests').rglob('*.java'))]
tests = [
    'io.github.thomasschulze.nabucasa.animation.NabuCasaAnimatorTest',
    'io.github.thomasschulze.nabucasa.animation.ShowAnimatorTest',
    'io.github.thomasschulze.nabucasa.animation.WeatherMoodTest',
    'io.github.thomasschulze.nabucasa.animation.NightRestTest',
    'io.github.thomasschulze.nabucasa.animation.StepAsideTest',
    'io.github.thomasschulze.nabucasa.render.NabuCasaRendererTest',
    'io.github.thomasschulze.nabucasa.render.ShowSceneTest',
    'io.github.thomasschulze.nabucasa.render.PanelClearanceTest',
    'io.github.thomasschulze.nabucasa.screensaver.ShowScreensaverTest',
    'io.github.thomasschulze.nabucasa.screensaver.ShowSettingsTest',
    'io.github.thomasschulze.nabucasa.screensaver.ShowFrameSourceTest',
    'io.github.thomasschulze.nabucasa.screensaver.WeatherFeedTest',
    'io.github.thomasschulze.nabucasa.screensaver.SunFeedTest',
    'io.github.thomasschulze.nabucasa.screensaver.DaylightSourceTest',
    'io.github.thomasschulze.nabucasa.skin.VoiceSkinSessionTest',
    'io.github.thomasschulze.nabucasa.skin.SkinSettingsTest',
    'io.github.thomasschulze.nabucasa.skin.SpeechOnsetTest',
    'io.github.thomasschulze.nabucasa.skin.ResultPanelForecastTest',
]
with tempfile.TemporaryDirectory(prefix='kiosk-plugin-test-') as directory:
    subprocess.run([tool('javac'), '-encoding', 'UTF-8', '--release', '8', '-cp', platform, '-d', directory, *map(str, sources)], check=True)
    for test in tests:
        subprocess.run([tool('java'), '-ea', '-cp', os.pathsep.join([directory, platform]), test], check=True, cwd=root)

for script in ('test_android_sdk.py', 'test_plugin_manifest.py', 'test_plugin_assets.py', 'test_nabu_casa_manifest.py'):
    subprocess.run([sys.executable, str(root / 'tools' / script)], check=True)
