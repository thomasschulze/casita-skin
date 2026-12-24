#!/usr/bin/env python3
"""Exercise Casita against the SDK without a device."""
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
# The SDK's overlay classes use Android views. The tests never draw one,
# so the platform's stub classes are enough to compile and load them.
try:
    platform = str(android_platform(sdk_root()))
except ValueError as error:
    raise SystemExit(str(error)) from error
# The preview tools are compiled too, so they keep to Java 8 and follow the code they draw.
sources = [*sorted((root / 'sdk/src').rglob('*.java')), *sorted((root / 'src').rglob('*.java')), *sorted((root / 'tests').rglob('*.java')),
           *sorted((root / 'tools/preview').rglob('*.java'))]
tests = [
    'io.github.thomasschulze.casita.animation.PoseTest',
    'io.github.thomasschulze.casita.animation.EasingTest',
    'io.github.thomasschulze.casita.animation.LoopTest',
    'io.github.thomasschulze.casita.animation.SaltTest',
    'io.github.thomasschulze.casita.animation.RoofDipTest',
    'io.github.thomasschulze.casita.animation.HopTest',
    'io.github.thomasschulze.casita.animation.JumpTest',
    'io.github.thomasschulze.casita.animation.FlipActTest',
    'io.github.thomasschulze.casita.animation.LandingWobbleTest',
    'io.github.thomasschulze.casita.animation.BoardTakeOffTest',
    'io.github.thomasschulze.casita.animation.ActAreaTest',
    'io.github.thomasschulze.casita.animation.WowActTest',
    'io.github.thomasschulze.casita.animation.SneezeActTest',
    'io.github.thomasschulze.casita.animation.PerkUpTest',
    'io.github.thomasschulze.casita.animation.SpringTest',
    'io.github.thomasschulze.casita.animation.PoseSmootherTest',
    'io.github.thomasschulze.casita.animation.BodyTrailTest',
    'io.github.thomasschulze.casita.animation.SCurveTest',
    'io.github.thomasschulze.casita.animation.PropSquashTest',
    'io.github.thomasschulze.casita.animation.SilhouetteTest',
    'io.github.thomasschulze.casita.animation.GlanceTest',
    'io.github.thomasschulze.casita.animation.BlinkerTest',
    'io.github.thomasschulze.casita.animation.CasitaAnimatorTest',
    'io.github.thomasschulze.casita.animation.ShowAnimatorTest',
    'io.github.thomasschulze.casita.animation.MoonwalkStepTest',
    'io.github.thomasschulze.casita.animation.WeatherOverlayTest',
    'io.github.thomasschulze.casita.animation.ShowScheduleTest',
    'io.github.thomasschulze.casita.animation.StepAsideTest',
    'io.github.thomasschulze.casita.animation.SkyBodyMotionTest',
    'io.github.thomasschulze.casita.animation.SunPositionTest',
    'io.github.thomasschulze.casita.animation.MoonPhaseTest',
    'io.github.thomasschulze.casita.render.CasitaRendererTest',
    'io.github.thomasschulze.casita.render.PixelGridTest',
    'io.github.thomasschulze.casita.render.OutlineTest',
    'io.github.thomasschulze.casita.render.PixelCasitaTest',
    'io.github.thomasschulze.casita.render.PixelguyTest',
    'io.github.thomasschulze.casita.render.PixelguyClimbTest',
    'io.github.thomasschulze.casita.render.ShadingTest',
    'io.github.thomasschulze.casita.render.LightTintTest',
    'io.github.thomasschulze.casita.render.PropLightTest',
    'io.github.thomasschulze.casita.render.SkateboardTest',
    'io.github.thomasschulze.casita.render.IdeaTest',
    'io.github.thomasschulze.casita.render.DisguiseTest',
    'io.github.thomasschulze.casita.render.LegsTest',
    'io.github.thomasschulze.casita.render.SnoreTest',
    'io.github.thomasschulze.casita.render.HouseShapeTest',
    'io.github.thomasschulze.casita.render.BentAxisTest',
    'io.github.thomasschulze.casita.render.WallBulgeTest',
    'io.github.thomasschulze.casita.render.KeptBlendsTest',
    'io.github.thomasschulze.casita.render.SkyLightTest',
    'io.github.thomasschulze.casita.render.SkyGradientTest',
    'io.github.thomasschulze.casita.render.HorizonGlowTest',
    'io.github.thomasschulze.casita.render.SunTest',
    'io.github.thomasschulze.casita.render.MoonTest',
    'io.github.thomasschulze.casita.render.StarFieldTest',
    'io.github.thomasschulze.casita.render.ShootingStarTest',
    'io.github.thomasschulze.casita.render.VoiceLightTest',
    'io.github.thomasschulze.casita.render.VoiceHouseTest',
    'io.github.thomasschulze.casita.render.SteppedSkyTest',
    'io.github.thomasschulze.casita.render.CloudsTest',
    'io.github.thomasschulze.casita.render.CloudBankTest',
    'io.github.thomasschulze.casita.render.OvercastTest',
    'io.github.thomasschulze.casita.render.FogBandsTest',
    'io.github.thomasschulze.casita.render.ShowSceneTest',
    'io.github.thomasschulze.casita.render.SkyBudgetTest',
    'io.github.thomasschulze.casita.render.RainTest',
    'io.github.thomasschulze.casita.render.SnowTest',
    'io.github.thomasschulze.casita.render.HailTest',
    'io.github.thomasschulze.casita.render.WindTest',
    'io.github.thomasschulze.casita.render.LightningBoltTest',
    'io.github.thomasschulze.casita.render.PanelClearanceTest',
    'io.github.thomasschulze.casita.screensaver.ShowScreensaverTest',
    'io.github.thomasschulze.casita.screensaver.ShowSettingsTest',
    'io.github.thomasschulze.casita.screensaver.ShowFrameSourceTest',
    'io.github.thomasschulze.casita.screensaver.EntityFeedTest',
    'io.github.thomasschulze.casita.screensaver.SurroundingsTest',
    'io.github.thomasschulze.casita.screensaver.WeatherConditionsTest',
    'io.github.thomasschulze.casita.screensaver.SunReadingTest',
    'io.github.thomasschulze.casita.screensaver.SolarCurveTest',
    'io.github.thomasschulze.casita.screensaver.LunarCurveTest',
    'io.github.thomasschulze.casita.screensaver.IsoInstantTest',
    'io.github.thomasschulze.casita.android.CasitaOverlayLooksTest',
    'io.github.thomasschulze.casita.skin.VoiceSkinSessionTest',
    'io.github.thomasschulze.casita.skin.SkinSettingsTest',
    'io.github.thomasschulze.casita.skin.SpeechOnsetTest',
    'io.github.thomasschulze.casita.skin.ResultPanelForecastTest',
    'io.github.thomasschulze.casita.skin.ResultPanelExpectationTest',
    'io.github.thomasschulze.casita.skin.SkinFrameSourceTest',
    'io.github.thomasschulze.casita.preview.Java2DPainterTest',
    'io.github.thomasschulze.casita.CasitaPluginTest',
    'io.github.thomasschulze.casita.preview.VoiceTurnScriptTest',
    'io.github.thomasschulze.casita.preview.FogFrameTest',
    'io.github.thomasschulze.casita.preview.MoonFrameTest',
]
with tempfile.TemporaryDirectory(prefix='kiosk-plugin-test-') as directory:
    compile_java(sources, directory, [platform])

    # Each test class runs in its own JVM, as its static state needs, but they all run at once.
    def run(test):
        return subprocess.run([tool('java'), '-ea', '-cp', os.pathsep.join([directory, platform]), test],
                              capture_output=True, text=True, errors='replace', cwd=root)

    with ThreadPoolExecutor(max_workers=os.cpu_count()) as pool:
        results = list(zip(tests, pool.map(run, tests), strict=True))
    # The results come in the list's order, whichever finished first; the output only of those that failed.
    failed = [test for test, result in results if result.returncode != 0]
    for test, result in results:
        print(('FAIL ' if result.returncode else 'ok   ') + test)
    for test, result in results:
        if result.returncode:
            print(f'\n===== {test} (exit {result.returncode}) =====')
            print(result.stdout, end='')
            print(result.stderr, end='', file=sys.stderr)
    if failed:
        raise SystemExit(f'{len(failed)} of {len(tests)} test classes failed.')

for script in ('test_android_sdk.py', 'test_javac.py', 'test_lint.py', 'test_plugin_manifest.py', 'test_plugin_assets.py', 'test_casita_manifest.py', 'test_preview_webp.py', 'test_preview_compare.py', 'test_pixelguy_author.py'):
    subprocess.run([sys.executable, str(root / 'tools' / script)], check=True)
