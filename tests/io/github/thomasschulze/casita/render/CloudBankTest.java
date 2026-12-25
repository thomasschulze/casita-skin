// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.SunPosition;
import io.github.thomasschulze.casita.animation.TimeOfYear;
import io.github.thomasschulze.casita.animation.Weather;
import java.util.ArrayList;
import java.util.List;

/** The far cloud bank low on the horizon: where it lies, how it drifts and how the low sun shines through it. */
public final class CloudBankTest {
    /** The most of the screen's height it may take, so the house floats over it. */
    static final float HIGHEST = 0.14f;

    public static void main(String[] args) {
        itLiesLowAlongTheWholeHorizon();
        itMeltsIntoTheHorizon();
        worseWeatherThickensAndDarkensIt();
        theNearRowsDriftFaster();
        itNeverJumps();
        theLowSunShinesThroughIt();
        neverOlive();
        System.out.println("CloudBankTest passed");
    }

    static PlacedFills draw(Weather weather, SunPosition sun, float seconds, float width, float height) {
        PlacedFills recorder = new PlacedFills();
        new CloudBank().draw(recorder, Screen.of(width, height), seconds, WeatherLook.of(weather, sun), CloudsTest.light(weather, sun, 0, width, height));
        return recorder;
    }

    static void itLiesLowAlongTheWholeHorizon() {
        for (float[] screen : new float[][] {{1280, 800}, {800, 1280}, {800, 480}, {480, 480}, {2560, 1080}}) {
            float width = screen[0], height = screen[1];
            for (Weather weather : Weather.values()) {
                for (float seconds : new float[] {0, 17, 333, 1500, 40_000}) {
                    List<PlacedFills.Fill> billows = draw(weather, SunPosition.TYPICAL_DAY, seconds, width, height).of(PlacedFills.Kind.SHADED);
                    String where = weather + " after " + seconds + " s on " + width + "x" + height;
                    double highest = height;
                    for (PlacedFills.Fill billow : billows) {
                        highest = Math.min(highest, billow.top);
                        assert Math.abs(billow.bottom - height) < 0.01 * height : "it stands on the bottom edge: " + where;
                        assert billow.right > -0.02 * height && billow.left < width + 0.02 * height : "nothing is drawn out of sight: " + where;
                    }
                    assert highest >= (1 - HIGHEST) * height : "too high, at " + highest + ": " + where;
                    assert highest < 0.97 * height : "too low, at " + highest + ": " + where;
                    for (float x = 0; x <= width; x += width / 100) {
                        int at = 0;
                        for (PlacedFills.Fill billow : billows) if (billow.left <= x && billow.right >= x) at++;
                        assert at >= 3 : "every row reaches all the way across, at " + x + ": " + where;
                    }
                }
            }
        }
    }

    /** Its feet are the horizon's color, the farthest row's exactly, so it has no lower edge and never reads as ground. */
    static void itMeltsIntoTheHorizon() {
        for (SunPosition sun : new SunPosition[] {SunPosition.TYPICAL_DAY, SunPosition.setting(0), SunPosition.TYPICAL_NIGHT}) {
            int horizon = SkyGradient.at(sun, 1).bottom();
            List<PlacedFills.Fill> billows = draw(Weather.UNKNOWN, sun, 5, 1280, 800).of(PlacedFills.Kind.SHADED);
            assert billows.get(0).to == horizon : "the farthest row's feet in the horizon's color";
            for (PlacedFills.Fill billow : billows) {
                assert CloudsTest.contrast(billow.to, horizon) < 0.12 : "soft at its feet with the sun at " + sun.elevation();
                assert billow.from != billow.to : "crowns that catch the light";
            }
        }
    }

    static void worseWeatherThickensAndDarkensIt() {
        for (SunPosition sun : new SunPosition[] {SunPosition.TYPICAL_DAY, SunPosition.TYPICAL_NIGHT}) {
            List<PlacedFills.Fill> clear = draw(Weather.UNKNOWN, sun, 5, 1280, 800).of(PlacedFills.Kind.SHADED), storm = draw(Weather.STORM, sun, 5, 1280, 800).of(PlacedFills.Kind.SHADED);
            assert storm.get(0).top < clear.get(0).top : "higher in a storm";
            assert CloudsTest.luminance(storm) < CloudsTest.luminance(clear) : "and darker";
        }
    }

    static void theNearRowsDriftFaster() {
        List<PlacedFills.Fill> now = draw(Weather.UNKNOWN, SunPosition.TYPICAL_DAY, 20, 1280, 800).of(PlacedFills.Kind.SHADED);
        List<PlacedFills.Fill> later = draw(Weather.UNKNOWN, SunPosition.TYPICAL_DAY, 24, 1280, 800).of(PlacedFills.Kind.SHADED);
        float far = later.get(0).x() - now.get(0).x(), near = later.get(later.size() - 1).x() - now.get(now.size() - 1).x();
        assert far > 0 && near > 1.5 * far : "the near row " + near + ", the far one " + far + " pixels in 4 s";
    }

    /** Each billow in sight was there half a second before, or comes in over the left edge. */
    static void itNeverJumps() {
        for (float[] screen : SkyBudgetTest.SCREENS) {
            List<PlacedFills.Fill> before = new ArrayList<>();
            for (float seconds = 0; seconds < 3600; seconds += 0.5f) {
                List<PlacedFills.Fill> now = draw(Weather.CLOUDY, SunPosition.TYPICAL_DAY, seconds, screen[0], screen[1]).of(PlacedFills.Kind.SHADED);
                for (PlacedFills.Fill billow : now) {
                    boolean known = seconds == 0 || billow.right < 0.02 * screen[0];
                    for (PlacedFills.Fill old : before) known |= Math.abs(old.x() - billow.x()) < 3 && Math.abs(old.width() - billow.width()) < 1;
                    assert known : "a billow from nowhere at " + seconds + " s, " + billow;
                }
                before = now;
            }
        }
    }

    static void theLowSunShinesThroughIt() {
        for (float[] screen : SkyBudgetTest.SCREENS) {
            SunPosition low = SunPosition.setting(0);
            SkyBodyPlace sun = ShowLayout.of(screen[0], screen[1]).sunAt(low);
            PlacedFills sunset = draw(Weather.UNKNOWN, low, 5, screen[0], screen[1]);
            float light = 0;
            for (PlacedFills.Fill glow : sunset.of(PlacedFills.Kind.GLOW)) light += glow.glowAt(sun.centerX(), sun.centerY() - sun.radius());
            assert light > 0.6 : "its light where its upper edge stands behind the bank: " + light;
            assert sunset.fills.get(sunset.fills.size() - 1).kind == PlacedFills.Kind.GLOW : "over the nearest billows too";
        }
        assert draw(Weather.UNKNOWN, SunPosition.TYPICAL_DAY, 5, 1280, 800).of(PlacedFills.Kind.GLOW).isEmpty() : "a high sun is the sky's own";
        assert draw(Weather.UNKNOWN, SunPosition.TYPICAL_NIGHT, 5, 1280, 800).of(PlacedFills.Kind.GLOW).isEmpty() : "and the night has none";
        float clear = 0, overcast = 0;
        for (PlacedFills.Fill glow : draw(Weather.UNKNOWN, SunPosition.setting(0), 5, 1280, 800).of(PlacedFills.Kind.GLOW)) clear += glow.from >>> 24;
        for (PlacedFills.Fill glow : draw(Weather.RAIN, SunPosition.setting(0), 5, 1280, 800).of(PlacedFills.Kind.GLOW)) overcast += glow.from >>> 24;
        assert overcast < 0.6 * clear : "rain dims it";
    }

    /**
     * Where the blue or teal of a grey sky meets the warm light low down, the horizon and the bank pass through rose,
     * peach or violet, never through a muddy olive: no yellow-green hue unless it is so faint it reads as grey, or as light as the day's turquoise and cream.
     */
    static void neverOlive() {
        for (TimeOfYear year : WindTest.YEAR) {
            for (Weather weather : Weather.values()) {
                for (float e : new float[] {25, 6, 1, -3, -6}) {
                    SunPosition sun = SunPosition.setting(e);
                    WeatherLook look = WeatherLook.of(weather, sun);
                    SkyGradient sky = SkyGradient.at(sun, look.skyLight, look.storm, year);
                    CloudLight light = CloudsTest.light(weather, sun, year, 0, 1280, 800);
                    int[] low = {sky.colorAt(0.84f), sky.colorAt(0.92f), sky.bottom(), light.farCrown(0.42f), light.farCrown(0.8f), light.farFoot(0.28f)};
                    for (int argb : low) {
                        float hue = SkyGradientTest.hue(argb);
                        assert hue <= 45 || hue >= 170 || SkyGradientTest.saturation(argb) < 0.04f || Colors.luminance(argb) > 0.75f : weather + " at " + e + " degrees in " + year + ": olive " + Integer.toHexString(argb);
                    }
                }
            }
        }
    }
}
