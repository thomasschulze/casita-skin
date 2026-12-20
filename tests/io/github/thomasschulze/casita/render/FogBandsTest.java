// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.SunPosition;
import io.github.thomasschulze.casita.animation.Weather;
import java.util.List;

/** The fog: it swallows the horizon, leaves the house's face clear and rolls without a jump. */
public final class FogBandsTest {
    private static final SunPosition[] SUNS = {SunPosition.TYPICAL_DAY, SunPosition.rising(3), SunPosition.TYPICAL_NIGHT};
    private static final float[] MOMENTS = {0, 13, 47, 100, 222, 1000};

    public static void main(String[] args) {
        itSwallowsTheHorizonAndLeavesTheSkyAbove();
        itVeilsTheFeetAndLeavesTheFaceClear();
        theSunAndTheMoonGlowInIt();
        itRollsWithoutAJump();
        System.out.println("FogBandsTest passed");
    }

    static PlacedFills draw(SunPosition sun, Layer layer, float seconds, float width, float height) {
        PlacedFills recorder = new PlacedFills();
        new FogBands().draw(recorder, width, height, seconds, layer, CloudsTest.light(Weather.FOG, sun, 0, width, height), ShowLayout.of(width, height).houseAt(0).floorY());
        return recorder;
    }

    /** How much of what lies behind shows no more at the point, by the glows alone. */
    static float veil(PlacedFills fog, float x, float y) {
        float clear = 1;
        for (PlacedFills.Fill glow : fog.of(PlacedFills.Kind.GLOW)) clear *= 1 - glow.glowAt(x, y);
        return 1 - clear;
    }

    static void itSwallowsTheHorizonAndLeavesTheSkyAbove() {
        for (float[] screen : SkyBudgetTest.SCREENS) {
            for (SunPosition sun : SUNS) {
                PlacedFills fog = draw(sun, Layer.BEHIND_HOUSE, 30, screen[0], screen[1]);
                List<PlacedFills.Fill> depths = fog.of(PlacedFills.Kind.GRADIENT);
                assert depths.size() == 1 : "one deep bank over the whole width";
                PlacedFills.Fill deep = depths.get(0);
                assert deep.left <= 0 && deep.right >= screen[0] && Math.abs(deep.bottom - screen[1]) < 1 : "down to the bottom edge";
                assert deep.from >>> 24 == 0 && deep.to >>> 24 > 200 : "from nothing to thick";
                assert deep.top > 0.25 * screen[1] : "the sky above stays";
            }
        }
    }

    static void itVeilsTheFeetAndLeavesTheFaceClear() {
        for (float[] screen : SkyBudgetTest.SCREENS) {
            FigureFit house = ShowLayout.of(screen[0], screen[1]).houseAt(0);
            float size = house.houseWidth(), feet = house.floorY(), eyes = house.centerY() + CasitaGeometry.EYE_Y * size;
            float mean = 0;
            for (float seconds : MOMENTS) {
                PlacedFills veil = draw(SunPosition.TYPICAL_DAY, Layer.IN_FRONT, seconds, screen[0], screen[1]);
                for (float x = -0.3f; x <= 0.3f; x += 0.1f) {
                    assert veil(veil, house.centerX() + x * size, eyes) < 0.02 : "clear eyes after " + seconds + " s";
                    assert veil(veil, house.centerX() + x * size, eyes + 0.2f * size) < 0.1 : "a clear smile after " + seconds + " s";
                    mean += veil(veil, house.centerX() + x * size, feet) / 7 / MOMENTS.length;
                }
            }
            assert mean > 0.15 && mean < 0.7 : "a faint veil before the feet: " + mean;
        }
    }

    static void theSunAndTheMoonGlowInIt() {
        for (SunPosition sun : SUNS) {
            ShowLayout layout = ShowLayout.of(1280, 800);
            SkyBodyPlace body = sun == SunPosition.TYPICAL_NIGHT ? layout.moon() : layout.sunAt(sun);
            boolean glows = false;
            for (PlacedFills.Fill glow : draw(sun, Layer.BEHIND_HOUSE, 30, 1280, 800).of(PlacedFills.Kind.GLOW)) {
                glows |= Math.hypot(glow.x() - body.centerX(), glow.y() - body.centerY()) < 2 && glow.width() > 5 * body.radius();
            }
            assert glows : "a wide glow with the sun at " + sun.elevation();
        }
    }

    static void itRollsWithoutAJump() {
        for (Layer layer : Layer.values()) {
            List<PlacedFills.Fill> first = draw(SunPosition.TYPICAL_DAY, layer, 0, 1280, 800).of(PlacedFills.Kind.GLOW), before = first;
            float moved = 0, breathed = 0;
            for (float seconds = 0.5f; seconds < 900; seconds += 0.5f) {
                List<PlacedFills.Fill> now = draw(SunPosition.TYPICAL_DAY, layer, seconds, 1280, 800).of(PlacedFills.Kind.GLOW);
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
}
