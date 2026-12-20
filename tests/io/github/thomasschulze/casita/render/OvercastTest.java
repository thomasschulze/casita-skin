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
                            assert down >= 0.07f * side : "the ceiling closes the top at " + x + ", down to " + down + ": " + where;
                            deepest = Math.max(deepest, down);
                        }
                        assert deepest < roof - 0.03f * side : "and stays above the roof, at " + roof + ", down to " + deepest + ": " + where;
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
}
