// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.SunPosition;
import io.github.thomasschulze.casita.animation.Weather;
import java.util.ArrayList;
import java.util.List;

/** An overcast sky: a layered ceiling high up, larger clouds drifting before it, and a mood of its own for each weather. */
public final class OvercastTest {
    /** The weathers that close the sky with clouds. */
    static final Weather[] OVERCAST = {Weather.CLOUDY, Weather.RAIN, Weather.POURING, Weather.HAIL, Weather.SLEET, Weather.SNOW, Weather.STORM};
    private static final float[] MOMENTS = {0, 37, 333, 1234.5f, 40_000};

    public static void main(String[] args) {
        theCeilingClosesTheTopAboveTheRoof();
        eachWeatherHasItsMood();
        theMoonLightsTheCeilingFaintly();
        theLowSunWarmsTheCeilingsUnderside();
        theCloudsBeforeTheCeilingAreLowerLargerAndFaster();
        System.out.println("OvercastTest passed");
    }

    static PlacedFills draw(Weather weather, SunPosition sun, float seconds, float width, float height) {
        PlacedFills recorder = new PlacedFills();
        new Clouds().draw(recorder, width, height, seconds, WeatherLook.of(weather, sun), CloudsTest.light(weather, sun, 0, width, height));
        return recorder;
    }

    /** The billows that hang from the top edge: the ceiling. */
    static List<PlacedFills.Fill> ceiling(PlacedFills drawn) {
        List<PlacedFills.Fill> ceiling = new ArrayList<>();
        for (PlacedFills.Fill fill : drawn.of(PlacedFills.Kind.SHADED)) if (fill.top <= 0) ceiling.add(fill);
        return ceiling;
    }

    /** How far down the ceiling reaches at {@code x}: 0 if it leaves the top edge open there. */
    static float ceilingAt(List<PlacedFills.Fill> ceiling, float x) {
        float lowest = 0;
        for (PlacedFills.Fill fill : ceiling) {
            float y = fill.lowestAt(x);
            if (y > lowest) lowest = y;
        }
        return lowest;
    }

    /** Under every overcast sky a ceiling hangs from the whole top edge, never down over the roof; a fair sky leaves the top open. */
    static void theCeilingClosesTheTopAboveTheRoof() {
        for (float[] screen : SkyBudgetTest.SCREENS) {
            float width = screen[0], height = screen[1], side = Math.min(width, height);
            FigureFit house = ShowLayout.of(width, height).houseAt(0);
            float roof = house.centerY() + CasitaGeometry.ROOF_TIP_Y * house.houseWidth();
            for (Weather weather : OVERCAST) {
                for (SunPosition sun : new SunPosition[] {SunPosition.TYPICAL_DAY, SunPosition.setting(1), SunPosition.TYPICAL_NIGHT}) {
                    for (float seconds : MOMENTS) {
                        List<PlacedFills.Fill> ceiling = ceiling(draw(weather, sun, seconds, width, height));
                        String where = weather + " after " + seconds + " s on " + width + "x" + height;
                        float deepest = 0;
                        for (float x = 0; x <= width; x += width / 64) {
                            float down = ceilingAt(ceiling, x);
                            assert down >= 0.04f * side : "the ceiling closes the top at " + x + ", down to " + down + ": " + where;
                            deepest = Math.max(deepest, down);
                        }
                        assert deepest < roof - 0.01f * side : "and stays above the roof, at " + roof + ", down to " + deepest + ": " + where;
                    }
                }
            }
            for (Weather fair : new Weather[] {Weather.PARTLY_CLOUDY, Weather.WINDY}) {
                for (float seconds : MOMENTS) {
                    List<PlacedFills.Fill> ceiling = ceiling(draw(fair, SunPosition.TYPICAL_DAY, seconds, width, height));
                    int open = 0;
                    for (float x = 0; x <= width; x += width / 64) if (ceilingAt(ceiling, x) == 0) open++;
                    assert open > 32 : fair + " leaves the top open: " + open;
                }
            }
        }
    }

    /** How bright the ceiling is on average, its upper and lower colors alike. */
    static float brightness(List<PlacedFills.Fill> ceiling) {
        float sum = 0;
        for (PlacedFills.Fill fill : ceiling) sum += Colors.luminance(fill.from) + Colors.luminance(fill.to);
        return sum / ceiling.size() / 2;
    }

    /** How much bluer than red the ceiling is on average. */
    static float coldness(List<PlacedFills.Fill> ceiling) {
        float sum = 0;
        for (PlacedFills.Fill fill : ceiling) sum += CloudsTest.blue(fill.from) - CloudsTest.red(fill.from) + CloudsTest.blue(fill.to) - CloudsTest.red(fill.to);
        return sum / ceiling.size() / 2;
    }

    /** How far down the ceiling reaches at its deepest. */
    static float deepest(List<PlacedFills.Fill> ceiling) {
        float deepest = 0;
        for (PlacedFills.Fill fill : ceiling) deepest = Math.max(deepest, fill.bottom);
        return deepest;
    }

    static List<PlacedFills.Fill> ceiling(Weather weather, SunPosition sun) { return ceiling(draw(weather, sun, 40, 1280, 800)); }

    /** Rain hangs lower and darker than a cloudy sky, pouring rain lower and darker still, a storm darkest and teal; hail and sleet are cold, snow pale. */
    static void eachWeatherHasItsMood() {
        for (SunPosition sun : new SunPosition[] {SunPosition.TYPICAL_DAY, SunPosition.TYPICAL_NIGHT}) {
            List<PlacedFills.Fill> cloudy = ceiling(Weather.CLOUDY, sun), rain = ceiling(Weather.RAIN, sun), pouring = ceiling(Weather.POURING, sun);
            List<PlacedFills.Fill> storm = ceiling(Weather.STORM, sun), snow = ceiling(Weather.SNOW, sun);
            String when = " with the sun at " + sun.elevation();
            assert deepest(rain) > deepest(cloudy) && deepest(pouring) > deepest(rain) : "the worse the rain the lower" + when;
            assert brightness(rain) < brightness(cloudy) && brightness(pouring) < brightness(rain) && brightness(storm) < brightness(pouring) : "and the darker"
                    + when + ": " + brightness(cloudy) + ", " + brightness(rain) + ", " + brightness(pouring) + ", " + brightness(storm);
            for (PlacedFills.Fill fill : storm) {
                assert CloudsTest.blue(fill.to) > CloudsTest.red(fill.to) + 20 && (fill.to >> 8 & 0xFF) > CloudsTest.red(fill.to) : "a teal storm" + when + ": " + fill;
            }
            for (Weather cold : new Weather[] {Weather.HAIL, Weather.SLEET}) {
                assert coldness(ceiling(cold, sun)) > coldness(cloudy) + 6 : cold + " is cold" + when;
            }
            float fair = CloudsTest.luminance(CloudsTest.billows(Weather.PARTLY_CLOUDY, sun, 40));
            assert brightness(snow) > brightness(cloudy) && brightness(snow) < fair : "snow's clouds are pale, but not as bright as fair ones" + when
                    + ": " + brightness(snow) + " between " + brightness(cloudy) + " and " + fair;
        }
    }

    /** By night the moon behind the ceiling shows as a faint, wide patch of light on it, and by day it does not. */
    static void theMoonLightsTheCeilingFaintly() {
        for (float[] screen : SkyBudgetTest.SCREENS) {
            float width = screen[0], height = screen[1];
            SkyBodyPlace moon = ShowLayout.of(width, height).moon();
            for (Weather weather : OVERCAST) {
                List<PlacedFills.Fill> glows = draw(weather, SunPosition.TYPICAL_NIGHT, 40, width, height).of(PlacedFills.Kind.GLOW);
                assert glows.size() == 1 : weather + ": one patch of moonlight, " + glows;
                PlacedFills.Fill patch = glows.get(0);
                assert Math.abs(patch.x() - moon.centerX()) < 1 && Math.abs(patch.y() - moon.centerY()) < 1 : "where the moon stands";
                assert patch.width() > 6 * moon.radius() && patch.alpha() < 0.5f : "wide and faint: " + patch;
                assert draw(weather, SunPosition.TYPICAL_DAY, 40, width, height).of(PlacedFills.Kind.GLOW).isEmpty() : "none by day";
            }
        }
    }

    /** How much redder than blue the ceiling's lowest billows are on average, on the left half of the screen, away from the sun. */
    static float warmth(List<PlacedFills.Fill> ceiling) {
        float sum = 0;
        int count = 0;
        for (PlacedFills.Fill fill : ceiling) {
            if (fill.x() > 640) continue;
            sum += CloudsTest.red(fill.from) - CloudsTest.blue(fill.from);
            count++;
        }
        return sum / count;
    }

    /** At sunset the ceiling's underside catches the low sun's color, even far from it, more than in the afternoon. */
    static void theLowSunWarmsTheCeilingsUnderside() {
        for (Weather weather : new Weather[] {Weather.CLOUDY, Weather.RAIN, Weather.SNOW}) {
            float sunset = warmth(ceiling(weather, SunPosition.setting(1))), afternoon = warmth(ceiling(weather, SunPosition.setting(20)));
            assert sunset > afternoon + 30 : weather + ": " + sunset + " at sunset against " + afternoon;
        }
    }

    /** The slowest or the fastest any of the fills drifts from one moment to the next, those coming round off the screen left out. */
    static float drift(List<PlacedFills.Fill> before, List<PlacedFills.Fill> after, boolean fastest) {
        float found = fastest ? 0 : Float.MAX_VALUE;
        assert before.size() == after.size() : "the same fills a moment later";
        for (int i = 0; i < before.size(); i++) {
            float drift = after.get(i).x() - before.get(i).x();
            if (drift < 0 || drift > 40) continue;
            found = fastest ? Math.max(found, drift) : Math.min(found, drift);
        }
        return found;
    }

    /**
     * Three depths: the ceiling far off and slow, its near row faster than its far one, and below it larger clouds that
     * hang lower and drift faster still.
     */
    static void theCloudsBeforeTheCeilingAreLowerLargerAndFaster() {
        for (Weather weather : OVERCAST) {
            PlacedFills now = draw(weather, SunPosition.TYPICAL_DAY, 100, 1280, 800), later = draw(weather, SunPosition.TYPICAL_DAY, 102, 1280, 800);
            List<PlacedFills.Fill> ceiling = ceiling(now), ceilingLater = ceiling(later), clouds = new ArrayList<>(), cloudsLater = new ArrayList<>();
            for (PlacedFills.Fill fill : now.of(PlacedFills.Kind.SHADED)) if (fill.top > 0) clouds.add(fill);
            for (PlacedFills.Fill fill : later.of(PlacedFills.Kind.SHADED)) if (fill.top > 0) cloudsLater.add(fill);
            assert !clouds.isEmpty() : weather + ": clouds before the ceiling";
            float far = drift(ceiling, ceilingLater, false), near = drift(ceiling, ceilingLater, true), cloud = drift(clouds, cloudsLater, true);
            assert far > 0 && near > 1.2f * far && cloud > 1.2f * near : weather + " drifts by depth: " + far + ", " + near + ", " + cloud + " px in 2 s";
            float lowest = 0, widest = 0;
            for (PlacedFills.Fill fill : clouds) lowest = Math.max(lowest, fill.bottom);
            for (PlacedFills.Fill fill : clouds) widest = Math.max(widest, fill.height());
            assert lowest > deepest(ceiling) + 0.05f * 800 : weather + ": the clouds hang below the ceiling";
            assert widest > 0.12f * 800 : weather + ": and are large";
        }
    }
}
