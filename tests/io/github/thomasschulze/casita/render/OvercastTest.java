// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.SunPosition;
import io.github.thomasschulze.casita.animation.Weather;
import java.util.ArrayList;
import java.util.List;

/** An overcast sky: a layered ceiling high up, larger clouds drifting before it, and a mood of its own for each weather. */
public final class OvercastTest {
    /** The weathers that close the sky with clouds. */
    private static final Weather[] OVERCAST = {Weather.CLOUDY, Weather.RAIN, Weather.POURING, Weather.HAIL, Weather.SLEET, Weather.SNOW, Weather.STORM};
    private static final float[] MOMENTS = {0, 37, 333, 1234.5f, 40_000};

    public static void main(String[] args) {
        theCeilingClosesTheTopAboveTheRoof();
        eachWeatherHasItsMood();
        theMoonLightsTheCeilingFaintly();
        theLowSunWarmsTheCeilingsUnderside();
        theCloudsBeforeTheCeilingAreLowerLargerAndFaster();
        noEmptyBandAboveTheRoof();
        System.out.println("OvercastTest passed");
    }

    static PlacedFills draw(Weather weather, SunPosition sun, float seconds, float width, float height) {
        PlacedFills recorder = new PlacedFills();
        new Clouds().draw(recorder, Screen.of(width, height), seconds, WeatherLook.of(weather, sun), CloudsTest.light(weather, sun, 0, width, height));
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
        for (PlacedFills.Fill fill : ceiling) lowest = Math.max(lowest, fill.lowestAt(x));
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

    /** How much bluer than red the ceiling is on average. */
    static float coldness(List<PlacedFills.Fill> ceiling) {
        float sum = 0;
        for (PlacedFills.Fill fill : ceiling) sum += SkyGradientTest.blue(fill.from) - SkyGradientTest.red(fill.from) + SkyGradientTest.blue(fill.to) - SkyGradientTest.red(fill.to);
        return sum / ceiling.size() / 2;
    }

    /** How far down the fills reach at their deepest. */
    static float deepest(List<PlacedFills.Fill> fills) {
        float deepest = 0;
        for (PlacedFills.Fill fill : fills) deepest = Math.max(deepest, fill.bottom);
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
            assert CloudsTest.luminance(rain) < CloudsTest.luminance(cloudy) && CloudsTest.luminance(pouring) < CloudsTest.luminance(rain) && CloudsTest.luminance(storm) < CloudsTest.luminance(pouring) : "and the darker"
                    + when + ": " + CloudsTest.luminance(cloudy) + ", " + CloudsTest.luminance(rain) + ", " + CloudsTest.luminance(pouring) + ", " + CloudsTest.luminance(storm);
            for (PlacedFills.Fill fill : storm) {
                assert SkyGradientTest.blue(fill.to) > SkyGradientTest.red(fill.to) + 20 && SkyGradientTest.green(fill.to) > SkyGradientTest.red(fill.to) : "a teal storm" + when + ": " + fill;
            }
            for (Weather cold : new Weather[] {Weather.HAIL, Weather.SLEET}) {
                assert coldness(ceiling(cold, sun)) > coldness(cloudy) + 6 : cold + " is cold" + when;
            }
            float fair = CloudsTest.luminance(CloudsTest.billows(Weather.PARTLY_CLOUDY, sun, 40));
            assert CloudsTest.luminance(snow) > CloudsTest.luminance(cloudy) && CloudsTest.luminance(snow) < fair : "snow's clouds are pale, but not as bright as fair ones" + when
                    + ": " + CloudsTest.luminance(snow) + " between " + CloudsTest.luminance(cloudy) + " and " + fair;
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
            sum += SkyGradientTest.red(fill.from) - SkyGradientTest.blue(fill.from);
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
            float widest = 0;
            for (PlacedFills.Fill fill : clouds) widest = Math.max(widest, fill.height());
            assert deepest(clouds) > deepest(ceiling) + 0.05f * 800 : weather + ": the clouds hang below the ceiling";
            assert widest > 0.12f * 800 : weather + ": and are large";
        }
    }

    /** Portrait screens, a phone's and a tablet's. */
    private static final float[][] PORTRAITS = {{800, 1280}, {1080, 1920}, {600, 1024}};
    /**
     * How much of the band between the ceiling and the roof clouds cover over a while, at least on average and in every
     * eighth of it: about what a landscape screen's band shows (0.31 under a cloudy sky), and no strip of it left bare.
     */
    private static final float BAND_COVER = 0.3f, BAND_ROW_COVER = 0.2f;
    /** Into how many rows and columns the band is sampled, and every how many seconds over 20 minutes. */
    private static final int BAND_ROWS = 8, BAND_COLUMNS = 32, BAND_STEP = 20, BAND_SECONDS = 1200;

    /**
     * On a portrait screen the overcast reads as one deep, layered sky from the top to the roof: the deck hangs deeper
     * and the clouds before it spread down over the band, so no strip of plain sky lies between the ceiling and the house.
     */
    static void noEmptyBandAboveTheRoof() {
        for (float[] screen : PORTRAITS) {
            float width = screen[0], height = screen[1];
            FigureFit house = ShowLayout.of(width, height).houseAt(0);
            float roof = house.centerY() + CasitaGeometry.ROOF_TIP_Y * house.houseWidth();
            for (Weather weather : OVERCAST) {
                // From where the ceiling ends on a wide screen: the deeper deck of a tall one counts as cover.
                float top = WeatherLook.of(weather, SunPosition.TYPICAL_DAY).ceiling * width;
                int[] covered = new int[BAND_ROWS];
                for (int seconds = 0; seconds < BAND_SECONDS; seconds += BAND_STEP) {
                    List<PlacedFills.Fill> clouds = draw(weather, SunPosition.TYPICAL_DAY, seconds, width, height).of(PlacedFills.Kind.SHADED);
                    for (int row = 0; row < BAND_ROWS; row++) {
                        float y = top + (roof - top) * (row + 0.5f) / BAND_ROWS;
                        for (int column = 0; column < BAND_COLUMNS; column++) if (covers(clouds, width * (column + 0.5f) / BAND_COLUMNS, y)) covered[row]++;
                    }
                }
                int samples = BAND_COLUMNS * BAND_SECONDS / BAND_STEP;
                float sum = 0;
                for (int row = 0; row < BAND_ROWS; row++) {
                    float cover = covered[row] / (float) samples;
                    sum += cover;
                    assert cover >= BAND_ROW_COVER : weather + " on " + width + "x" + height + ": bare at " + row + "/8 of the band: " + cover;
                }
                assert sum / BAND_ROWS >= BAND_COVER : weather + " on " + width + "x" + height + ": the band covered " + sum / BAND_ROWS;
            }
        }
    }

    private static boolean covers(List<PlacedFills.Fill> fills, float x, float y) {
        for (PlacedFills.Fill fill : fills) if (fill.covers(x, y)) return true;
        return false;
    }
}
