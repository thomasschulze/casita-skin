// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.SunPosition;
import io.github.thomasschulze.casita.animation.Weather;
import java.util.List;

/** The fog: it swallows the horizon, glows where the sun or the moon stands and rolls without a jump. */
public final class FogBandsTest {
    private static final SunPosition[] SUNS = {SunPosition.TYPICAL_DAY, SunPosition.rising(3), SunPosition.TYPICAL_NIGHT};

    public static void main(String[] args) {
        itSwallowsTheHorizonAndLeavesTheSkyAbove();
        theSunAndTheMoonGlowInIt();
        itRollsWithoutAJump();
        System.out.println("FogBandsTest passed");
    }

    static PlacedFills draw(SunPosition sun, float seconds, float width, float height) {
        PlacedFills recorder = new PlacedFills();
        new FogBands().draw(recorder, Screen.of(width, height), seconds, CloudsTest.light(Weather.FOG, sun, 0, width, height));
        return recorder;
    }

    static void itSwallowsTheHorizonAndLeavesTheSkyAbove() {
        for (float[] screen : SkyBudgetTest.SCREENS) {
            for (SunPosition sun : SUNS) {
                PlacedFills fog = draw(sun, 30, screen[0], screen[1]);
                List<PlacedFills.Fill> depths = fog.of(PlacedFills.Kind.GRADIENT);
                assert depths.size() == 1 : "one deep bank over the whole width";
                PlacedFills.Fill deep = depths.get(0);
                assert deep.left <= 0 && deep.right >= screen[0] && Math.abs(deep.bottom - screen[1]) < 1 : "down to the bottom edge";
                assert deep.from >>> 24 == 0 && deep.to >>> 24 > 200 : "from nothing to thick";
                assert deep.top > 0.25 * screen[1] : "the sky above stays";
            }
        }
    }

    static void theSunAndTheMoonGlowInIt() {
        for (SunPosition sun : SUNS) {
            ShowLayout layout = ShowLayout.of(1280, 800);
            SkyBodyPlace body = sun == SunPosition.TYPICAL_NIGHT ? layout.moon() : layout.sunAt(sun);
            boolean glows = false;
            for (PlacedFills.Fill glow : draw(sun, 30, 1280, 800).of(PlacedFills.Kind.GLOW)) {
                glows |= Math.hypot(glow.x() - body.centerX(), glow.y() - body.centerY()) < 2 && glow.width() > 5 * body.radius();
            }
            assert glows : "a wide glow with the sun at " + sun.elevation();
        }
    }

    static void itRollsWithoutAJump() {
        List<PlacedFills.Fill> first = draw(SunPosition.TYPICAL_DAY, 0, 1280, 800).of(PlacedFills.Kind.GLOW), before = first;
        float moved = 0, breathed = 0;
        for (float seconds = 0.5f; seconds < 900; seconds += 0.5f) {
            List<PlacedFills.Fill> now = draw(SunPosition.TYPICAL_DAY, seconds, 1280, 800).of(PlacedFills.Kind.GLOW);
            for (int i = 0; i < now.size(); i++) {
                PlacedFills.Fill a = before.get(i), b = now.get(i);
                moved = Math.max(moved, Math.abs(b.x() - first.get(i).x()));
                breathed = (float) Math.max(breathed, Math.abs(b.height() / first.get(i).height() - 1));
                if (Math.hypot(a.x() - b.x(), a.y() - b.y()) > 20) assert !a.reachesInto(1280, 800, CloudsTest.STEP_PIXELS) && !b.reachesInto(1280, 800, CloudsTest.STEP_PIXELS) : "a jump in sight at " + seconds;
            }
            before = now;
        }
        assert moved > 300 && breathed > 0.05 : "it rolls and breathes: " + moved + ", " + breathed;
    }
}
