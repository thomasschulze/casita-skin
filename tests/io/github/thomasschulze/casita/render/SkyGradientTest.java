// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.SunPosition;
import io.github.thomasschulze.casita.animation.TimeOfYear;
import io.github.thomasschulze.casita.animation.Weather;

/** The sky's colors through the day, as the color script wants them: never flat, never black, never muddy. */
public final class SkyGradientTest {
    /** How bright the deep night may be on average, in every weather all year, as it lights a bedroom for hours. */
    private static final float NIGHT_MEAN = 0.12f;
    /** How bright its horizon may be, without a season or with one in full. A storm's and that of some days between two seasons are a little brighter. */
    private static final float NIGHT_HORIZON = 0.22f;

    public static void main(String[] args) {
        everySkyBlendsThroughAtLeastFourColors();
        theNightIsDimAndBlue();
        theColorsAreTrueToWhatIsDrawn();
        theGlowIsRichestInABandAboveTheHorizon();
        blueNeverMeetsOrangeInAMuddyGrey();
        morningIsCoolerAndPinkerThanEvening();
        overcastAndStormHaveHuesOfTheirOwn();
        aBarelyMovingSunMakesFewBlends();
        System.out.println("SkyGradientTest passed");
    }

    /** Keeps the blend the sky paints with, and checks that it fills the screen. */
    private static final class Screen extends CasitaRendererTest.Recorder {
        int[] argbs;
        float[] shares;
        @Override public void fillVerticalGradient(float left, float top, float right, float bottom, int[] argbs, float[] shares) {
            super.fillVerticalGradient(left, top, right, bottom, argbs, shares);
            assert left == 0 && top == 0 && right == 400 && bottom == 300 : "the sky fills the screen";
            this.argbs = argbs;
            this.shares = shares;
        }
    }

    private static Screen drawn(SkyGradient sky) {
        Screen screen = new Screen();
        sky.draw(screen, 400, 300);
        assert screen.calls.size() == 1 : "one fill: " + screen.calls;
        return screen;
    }

    /** The clear skies of a whole day, by morning and by evening. */
    private interface Look { void at(SunPosition sun, SkyGradient sky); }

    private static void everyClearSky(Look look) { everyClearSky(TimeOfYear.NONE, look); }

    private static void everyClearSky(TimeOfYear year, Look look) {
        for (float e = -30; e <= 60; e += 0.5f) {
            for (SunPosition sun : new SunPosition[] {SunPosition.rising(e), SunPosition.setting(e)}) look.at(sun, SkyGradient.at(sun, 1, false, year));
        }
    }

    static void everySkyBlendsThroughAtLeastFourColors() {
        everyClearSky((sun, sky) -> {
            for (float skyLight : new float[] {1, 0.35f, 0.2f}) {
                int[] colors = drawn(SkyGradient.at(sun, skyLight)).argbs;
                assert java.util.Arrays.stream(colors).distinct().count() >= 4 : "flat at " + sun + ": " + colors.length;
                for (int argb : colors) assert argb >>> 24 == 255 : "opaque";
            }
        });
    }

    static void theNightIsDimAndBlue() {
        assertDimAndBlueInEveryWeather(TimeOfYear.NONE, "without a season");
        for (float skyLight : new float[] {1, 0.35f, 0.2f}) {
            SkyGradient night = SkyGradient.at(SunPosition.TYPICAL_NIGHT, skyLight);
            assertDimHorizon(night, "with a sky light of " + skyLight);
            assert Colors.luminance(night.bottom()) > Colors.luminance(night.top()) + 0.05f : "lighter toward the horizon";
        }
    }

    /** Holds the sky of every weather at {@code year}'s time to a dim, deep blue, where the deep night starts and far into it. */
    static void assertDimAndBlueInEveryWeather(TimeOfYear year, String when) {
        for (SunPosition sun : new SunPosition[] {SunPosition.setting(-18), SunPosition.TYPICAL_NIGHT}) {
            for (Weather weather : Weather.values()) {
                WeatherLook look = WeatherLook.of(weather, sun);
                assertDimAndBlue(SkyGradient.at(sun, look.skyLight, look.storm, year), "in " + weather + " at " + sun + " " + when);
            }
        }
    }

    private static void assertDimAndBlue(SkyGradient night, String when) {
        for (int i = 0; i <= 100; i++) {
            int argb = night.colorAt(i / 100f);
            assert blue(argb) > red(argb) + 8 && blue(argb) > green(argb) + 8 : "a deep blue, not black, " + i + " % down " + when + ": " + Integer.toHexString(argb);
        }
        assertDim(meanLuminance(night), when);
    }

    static void assertDimHorizon(SkyGradient night, String when) {
        assert Colors.luminance(night.bottom()) <= NIGHT_HORIZON : "a dim horizon too " + when + ": " + Colors.luminance(night.bottom());
    }

    /** Holds a night's {@code mean} luminance to what one can sleep by. */
    static void assertDim(float mean, String when) { assert mean <= NIGHT_MEAN : "dim enough to sleep by " + when + ": " + mean; }

    /** How bright {@code sky} is on average. */
    static float meanLuminance(SkyGradient sky) {
        float sum = 0;
        for (int i = 0; i <= 100; i++) sum += Colors.luminance(sky.colorAt(i / 100f));
        return sum / 101;
    }

    static void theColorsAreTrueToWhatIsDrawn() {
        everyClearSky((sun, sky) -> {
            Screen screen = drawn(sky);
            assert sky.top() == screen.argbs[0] && sky.bottom() == screen.argbs[screen.argbs.length - 1] : "the ends";
            for (int i = 0; i < screen.argbs.length; i++) assert sky.colorAt(screen.shares[i]) == screen.argbs[i] : "on a stop, its color";
            for (int i = 1; i < screen.argbs.length; i++) {
                int between = sky.colorAt((screen.shares[i - 1] + screen.shares[i]) / 2);
                for (int shift = 0; shift <= 16; shift += 8) {
                    int above = (screen.argbs[i - 1] >> shift) & 0xFF, below = (screen.argbs[i] >> shift) & 0xFF;
                    assert Math.abs(((between >> shift) & 0xFF) - (above + below) / 2f) <= 1 : "half way between two stops, half of each";
                }
            }
        });
    }

    static void theGlowIsRichestInABandAboveTheHorizon() {
        for (SunPosition sun : new SunPosition[] {SunPosition.setting(-6), SunPosition.setting(0), SunPosition.rising(0), SunPosition.setting(6)}) {
            SkyGradient sky = SkyGradient.at(sun, 1);
            float richest = 0;
            for (float share = 0.5f; share <= 1; share += 0.01f) {
                if (warmth(sky.colorAt(share)) > warmth(sky.colorAt(richest))) richest = share;
            }
            assert richest > 0.75f : "the warmest color low down at " + sun + ": " + richest;
            assert warmth(sky.colorAt(richest)) > 40 && warmth(sky.top()) < -40 : "warm low down, blue above at " + sun;
        }
    }

    /** Anything close to a grey is either as light as cream or not there: no dull middle between the blue and the glow. */
    static void blueNeverMeetsOrangeInAMuddyGrey() { assertNeverMuddy(TimeOfYear.NONE, 0.75f); }

    /** No color of {@code year}'s clear skies is close to a grey unless it is lighter than {@code light}. */
    static void assertNeverMuddy(TimeOfYear year, float light) {
        everyClearSky(year, (sun, sky) -> {
            for (float share = 0; share <= 1; share += 0.02f) {
                int argb = sky.colorAt(share);
                assert saturation(argb) >= 0.12f || Colors.luminance(argb) > light : "muddy at " + sun + ", " + share + " down, " + year + ": " + Integer.toHexString(argb);
            }
        });
    }

    static void morningIsCoolerAndPinkerThanEvening() {
        for (float e : new float[] {-9, -6, -3, 0, 3, 6}) {
            SkyGradient dawn = SkyGradient.at(SunPosition.rising(e), 1), dusk = SkyGradient.at(SunPosition.setting(e), 1);
            for (float share : new float[] {0.8f, 0.9f, 1}) {
                assert warmth(dawn.colorAt(share)) < warmth(dusk.colorAt(share)) : "cooler at " + e + ", " + share + " down";
            }
        }
    }

    static void overcastAndStormHaveHuesOfTheirOwn() {
        SkyGradient overcast = SkyGradient.at(SunPosition.TYPICAL_DAY, 0.2f), storm = SkyGradient.at(SunPosition.TYPICAL_DAY, 0.2f, true, TimeOfYear.NONE);
        assert warmth(overcast.bottom()) > warmth(overcast.top()) + 30 : "a little warmth low down under an overcast sky";
        assert warmth(overcast.top()) < -20 : "blue-grey above, never dead grey";
        for (float share = 0; share <= 1; share += 0.1f) {
            assert Colors.luminance(storm.colorAt(share)) < Colors.luminance(overcast.colorAt(share)) - 0.08f : "a storm is darker, " + share + " down";
        }
        int low = storm.colorAt(0.6f);
        assert green(low) > red(low) + 15 && blue(low) > red(low) + 15 : "teal: " + Integer.toHexString(low);
        for (boolean stormy : new boolean[] {false, true}) {
            float last = 1;
            for (float e = 6; e >= -12; e -= 1) {
                float light = Colors.luminance(SkyGradient.at(SunPosition.setting(e), 0, stormy, TimeOfYear.NONE).colorAt(0.5f));
                assert light < last : "darker as the sun sinks, at " + e;
                last = light;
            }
        }
    }

    /** A blend made anew costs memory and time, so a slow sunset makes one only when a color really turns, not each frame. */
    static void aBarelyMovingSunMakesFewBlends() {
        int[] made = {0};
        KeptBlends<Object> blends = new KeptBlends<>(new KeptBlends.Maker<Object>() {
            @Override public Object down(int[] argbs, float[] shares) { made[0]++; return new Object(); }
            @Override public Object around(float centerX, float radius, int[] argbs, float[] shares) { throw new AssertionError("not in the sky"); }
        });
        CasitaRendererTest.Recorder painter = new CasitaRendererTest.Recorder() {
            @Override public void fillVerticalGradient(float left, float top, float right, float bottom, int[] argbs, float[] shares) { blends.down(argbs, shares); }
        };
        int frames = 60 * 60;
        for (int i = 0; i < frames; i++) SkyGradient.at(SunPosition.setting(1 - 0.25f * i / frames), 1).draw(painter, 400, 300);
        assert made[0] <= frames / 40 : "blends made in a minute of sunset: " + made[0];
    }

    static int red(int argb) { return (argb >> 16) & 0xFF; }
    static int green(int argb) { return (argb >> 8) & 0xFF; }
    static int blue(int argb) { return argb & 0xFF; }

    /** How far two colors are apart, their channels' differences added up. */
    static int apart(int a, int b) { return Math.abs(red(a) - red(b)) + Math.abs(green(a) - green(b)) + Math.abs(blue(a) - blue(b)); }
    /** The widest step of any channel, alpha included, from one color to the other. */
    static int step(int a, int b) {
        int most = 0;
        for (int shift = 0; shift <= 24; shift += 8) most = Math.max(most, Math.abs(((a >>> shift) & 0xFF) - ((b >>> shift) & 0xFF)));
        return most;
    }
    /** Red minus blue: how warm a color is. */
    private static int warmth(int argb) { return red(argb) - blue(argb); }
    /** A color's hue in degrees: 0 red, 60 yellow, 120 green, 240 blue. */
    static float hue(int argb) {
        float r = red(argb), g = green(argb), b = blue(argb);
        float most = Math.max(r, Math.max(g, b)), span = most - Math.min(r, Math.min(g, b));
        if (span == 0) return 0;
        float hue = most == r ? (g - b) / span : most == g ? 2 + (b - r) / span : 4 + (r - g) / span;
        return (60 * hue + 360) % 360;
    }
    /** How far a color is from grey, 0 to 1: the gap between its strongest and its weakest channel, as a share of the strongest. */
    static float saturation(int argb) {
        int most = Math.max(red(argb), Math.max(green(argb), blue(argb))), least = Math.min(red(argb), Math.min(green(argb), blue(argb)));
        return (most - least) / (float) most;
    }
}
