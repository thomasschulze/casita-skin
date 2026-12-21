// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.SunPosition;
import java.util.List;

/** The warm light a low sun spreads along the horizon, and the belt of it that outlasts the sunset. */
public final class HorizonGlowTest {
    public static void main(String[] args) {
        spreadsWideAlongTheHorizonWhereTheSunStands();
        outlastsSunsetAndIsGoneByNightAndByDay();
        weatherHidesIt();
        eveningIsWarmerThanMorning();
        System.out.println("HorizonGlowTest passed");
    }

    private static List<PlacedFills.Fill> glows(SunPosition sun, float skyLight, float width, float height) {
        PlacedFills painter = new PlacedFills();
        new HorizonGlow().draw(painter, ShowLayout.of(width, height).sunAt(sun), sun, Screen.of(width, height), skyLight);
        assert painter.depth == 0 : "every save is restored";
        return painter.fills;
    }

    /** How strong all of the glow is together. */
    private static float strength(SunPosition sun, float skyLight) {
        float sum = 0;
        for (PlacedFills.Fill glow : glows(sun, skyLight, 1280, 800)) sum += glow.alpha();
        return sum;
    }

    static void spreadsWideAlongTheHorizonWhereTheSunStands() {
        for (float[] screen : new float[][] {{1280, 800}, {800, 1280}, {480, 480}}) {
            List<PlacedFills.Fill> glows = glows(SunPosition.setting(0), 1, screen[0], screen[1]);
            assert !glows.isEmpty();
            float widest = 0;
            for (PlacedFills.Fill glow : glows) {
                assert glow.kind == PlacedFills.Kind.GLOW : "light without a rim: " + glow;
                assert Math.abs(glow.x() - SkyBodyPlace.inCorner(screen[0], screen[1]).centerX()) < 1 : "around the sun: " + glow;
                assert Math.abs(glow.y() - screen[1]) < 1 : "on the horizon: " + glow;
                widest = Math.max(widest, glow.width() / screen[0]);
            }
            assert widest > 1.5f : "reaches across the screen: " + widest;
        }
    }

    static void outlastsSunsetAndIsGoneByNightAndByDay() {
        for (boolean rising : new boolean[] {true, false}) {
            assert strength(SunPosition.of(-6, rising), 1) > 0.25f * strength(SunPosition.of(0, rising), 1) : "a belt of light in civil dusk and dawn";
            for (float e : new float[] {-30, -16, 16, 50}) assert glows(SunPosition.of(e, rising), 1, 1280, 800).isEmpty() : "none at " + e;
            float before = 0;
            for (float e = -16; e <= 16; e += 0.25f) {
                float now = strength(SunPosition.of(e, rising), 1);
                assert Math.abs(now - before) < 0.06f : "comes and goes smoothly, at " + e + ": " + before + " to " + now;
                before = now;
            }
        }
    }

    static void weatherHidesIt() {
        SunPosition sunset = SunPosition.setting(0);
        assert strength(sunset, 0.35f) < 0.4f * strength(sunset, 1) && strength(sunset, 0.2f) < strength(sunset, 0.35f) : "fainter behind clouds";
        assert glows(sunset, 0, 1280, 800).isEmpty() : "none through a closed sky";
    }

    static void eveningIsWarmerThanMorning() {
        for (float e : new float[] {-6, 0, 5}) {
            List<PlacedFills.Fill> dawn = glows(SunPosition.rising(e), 1, 1280, 800), dusk = glows(SunPosition.setting(e), 1, 1280, 800);
            for (int i = 0; i < dawn.size(); i++) assert (dawn.get(i).from & 0xFF) > (dusk.get(i).from & 0xFF) : "pinker by morning at " + e;
        }
    }
}
