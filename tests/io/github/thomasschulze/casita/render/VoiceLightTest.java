// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import static io.github.thomasschulze.casita.render.SkyGradientTest.apart;
import static io.github.thomasschulze.casita.render.SkyGradientTest.blue;
import static io.github.thomasschulze.casita.render.SkyGradientTest.green;
import static io.github.thomasschulze.casita.render.SkyGradientTest.red;

import io.github.thomasschulze.casita.animation.SunPosition;

public final class VoiceLightTest {
    /** The default blue, a red and a yellow: the house must show the hour in each. */
    private static final int[] BODIES = {CasitaStyle.DEFAULT_BODY_COLOR, 0xFFE94F37, 0xFFF4C430};

    public static void main(String[] args) {
        aClearDayKeepsTheWarmWhite();
        itAlwaysComesFromTheTopRight();
        itWarmsTowardSunsetAndGlowsThroughTwilight();
        theSettingSunIsOrangeNotYellow();
        itDimsAndCoolsByNight();
        theLowSunLaysAGoldenSheen();
        theSheenStaysGoldOverACoolColor();
        theAfterglowLaysAWarmerGold();
        theSheenComesAndGoesWithoutAJump();
        everyHourShowsOnTheHouseAtAGlance();
        theHouseKeepsAColorOneRecognizes();
        itNeverJumps();
        System.out.println("VoiceLightTest passed");
    }

    /** From 15 degrees up the voice skin looks as it did before its light followed the sun. */
    static void aClearDayKeepsTheWarmWhite() {
        for (SunPosition sun : new SunPosition[] {SunPosition.TYPICAL_DAY, SunPosition.setting(15), SunPosition.rising(15), SunPosition.rising(62)}) {
            HouseLight light = VoiceLight.at(sun);
            assert light.color() == 0xFFFFF3DC && light.fill() == 0xFF9DB4E0 : "a warm white, the shade a cool blue, at " + sun;
            assert light.strength() == 0.5f && light.exposure() == 1 : "as strong and as bright as ever, at " + sun;
        }
    }

    static void itAlwaysComesFromTheTopRight() {
        for (float degrees = -90; degrees <= 90; degrees += 3) {
            HouseLight light = VoiceLight.at(SunPosition.setting(degrees));
            assert Math.abs(light.towardX() - 0.6247f) < 1e-3f && Math.abs(light.towardY() + 0.7809f) < 1e-3f : "the skin shows no sun that sinks, at " + degrees;
        }
    }

    /** The low sun's gold grows into the ember and rose of dusk and dawn, and only the night takes it away. */
    static void itWarmsTowardSunsetAndGlowsThroughTwilight() {
        int noon = warmth(SunPosition.TYPICAL_DAY), night = warmth(SunPosition.TYPICAL_NIGHT);
        assert warmth(SunPosition.setting(6)) > noon && warmth(SunPosition.setting(0)) > noon + 60 : "warmer at sunset: " + warmth(SunPosition.setting(0));
        assert warmth(SunPosition.setting(-6)) > noon + 20 && warmth(SunPosition.setting(-6)) > night + 60 : "an ember at dusk: " + warmth(SunPosition.setting(-6));
        int dawn = VoiceLight.at(SunPosition.rising(-6)).color();
        assert red(dawn) > blue(dawn) && blue(dawn) > green(dawn) : "rose at dawn: " + Integer.toHexString(dawn);
        assert warmth(SunPosition.rising(-6)) < warmth(SunPosition.setting(-6)) : "cooler than the evening";
    }

    /** The sky is yellow only on the horizon itself; a light that yellow would turn the default blue a sea green. */
    static void theSettingSunIsOrangeNotYellow() {
        float hue = hue(VoiceLight.at(SunPosition.setting(0)).color());
        assert hue > 18 && hue < 32 : "degrees from red, 30 an orange and 60 a yellow: " + hue;
    }

    /** None by day or by night; full at sunset, a little softer and rosier at sunrise, a pale honey gold, fading through dusk. */
    static void theLowSunLaysAGoldenSheen() {
        for (SunPosition sun : new SunPosition[] {SunPosition.TYPICAL_DAY, SunPosition.setting(15), SunPosition.rising(15), SunPosition.setting(-12), SunPosition.TYPICAL_NIGHT}) {
            assert VoiceLight.at(sun).sheen().strength() == 0 : "no sheen at " + sun;
        }
        HouseLight sunset = VoiceLight.at(SunPosition.setting(0)), sunrise = VoiceLight.at(SunPosition.rising(0));
        assert sunset.sheen().strength() > 0.95f && sunrise.sheen().strength() < sunset.sheen().strength() && sunrise.sheen().strength() > 0.7f : sunset.sheen().strength() + ", " + sunrise.sheen().strength();
        float dusk = VoiceLight.at(SunPosition.setting(-6)).sheen().strength(), late = VoiceLight.at(SunPosition.setting(-10)).sheen().strength();
        assert dusk > 0.5f && dusk < sunset.sheen().strength() && late < 0.3f && late > 0 : "fading through dusk: " + dusk + ", " + late;
        assert VoiceLight.at(SunPosition.setting(10)).sheen().strength() > 0.2f && VoiceLight.at(SunPosition.setting(10)).sheen().strength() < 0.7f : "growing from 15 degrees down";
        float evening = hue(sunset.sheen().color()), morning = hue(sunrise.sheen().color());
        assert evening > 30 && evening < 50 && Colors.luminance(sunset.sheen().color()) > 0.75f : "a light honey gold: " + Integer.toHexString(sunset.sheen().color());
        assert morning < evening : "rosier in the morning: " + Integer.toHexString(sunrise.sheen().color());
        float saturation = SkyGradientTest.saturation(sunset.sheen().color());
        assert saturation <= 0.42f : "a pale gold, not a saturated honey: " + saturation;
    }

    /**
     * The default blue, a navy and a green: cool colors the low sun's sheen turns gold at the top right. A violet is left
     * out, as under the sheen it turns lilac, as it should.
     */
    private static final int[] GOLDEN_UNDER_THE_SHEEN = {CasitaStyle.DEFAULT_BODY_COLOR, 0xFF1F3A8A, 0xFF2E9E5B};

    /**
     * At sunset, the sheen at its full, the top right of the default blue, a navy and a green is a warm gold, not a
     * khaki or a grey: red its strongest channel and blue its weakest, a hue of at most 55 degrees, and its weakest
     * channel at most 85 % of its strongest. A fainter sheen over a blue mixes toward the grey between the two.
     */
    static void theSheenStaysGoldOverACoolColor() {
        for (int body : GOLDEN_UNDER_THE_SHEEN) {
            int top = top(body, SunPosition.setting(0));
            assert red(top) >= green(top) && green(top) >= blue(top) : "warm: " + Integer.toHexString(top);
            float hue = hue(top), saturation = SkyGradientTest.saturation(top);
            assert hue <= 55 && saturation >= 0.15f : Integer.toHexString(top) + ": " + hue + " degrees, " + saturation;
        }
    }

    /**
     * Once the sun has set, the sheen's color is lifted ever less toward the warm white, so the afterglow keeps a warm
     * gold over a blue: at -4 degrees the top right of the default blue, a navy and a green has its weakest channel at
     * most 75 % of its strongest, and at -6 degrees, the sheen fading, the default blue's at most 88 %. At sunset, with
     * the sun on the horizon, the sheen is still the pale gold.
     */
    static void theAfterglowLaysAWarmerGold() {
        for (int body : GOLDEN_UNDER_THE_SHEEN) {
            int top = top(body, SunPosition.setting(-4));
            assert red(top) >= blue(top) && SkyGradientTest.saturation(top) >= 0.25f : "warm at -4 degrees: " + Integer.toHexString(top);
        }
        int dusk = top(CasitaStyle.DEFAULT_BODY_COLOR, SunPosition.setting(-6));
        assert red(dusk) >= blue(dusk) && SkyGradientTest.saturation(dusk) >= 0.12f : "still warm at -6 degrees: " + Integer.toHexString(dusk);
        SkyGradient sunset = SkyGradient.at(SunPosition.setting(0), 1);
        assert HourLight.sheenColor(SunPosition.setting(0), sunset) == HourLight.sheenColor(SunPosition.setting(1), sunset) : "pale while the sun is up";
    }

    /** A tenth of a degree changes the sheen by at most 3 % of its full strength, and its color by at most 3 steps. */
    static void theSheenComesAndGoesWithoutAJump() {
        for (boolean rising : new boolean[] {true, false}) {
            HouseLight last = VoiceLight.at(SunPosition.of(-25, rising));
            for (int tenth = -249; tenth <= 250; tenth++) {
                HouseLight next = VoiceLight.at(SunPosition.of(tenth / 10f, rising));
                assert Math.abs(next.sheen().strength() - last.sheen().strength()) <= 0.03f : "at " + tenth / 10f;
                if (next.sheen().strength() > 0 && last.sheen().strength() > 0) {
                    for (int shift = 0; shift <= 16; shift += 8) assert Math.abs(channel(next.sheen().color(), shift) - channel(last.sheen().color(), shift)) <= 3 : "at " + tenth / 10f;
                }
                last = next;
            }
        }
    }

    /** How far from red toward yellow, in degrees, a warm color's hue lies. */
    private static float hue(int warm) { return 60f * (green(warm) - blue(warm)) / (red(warm) - blue(warm)); }

    static void itDimsAndCoolsByNight() {
        HouseLight day = VoiceLight.at(SunPosition.TYPICAL_DAY), dusk = VoiceLight.at(SunPosition.setting(-4)), night = VoiceLight.at(SunPosition.TYPICAL_NIGHT);
        assert night.color() == 0xFFDCE6FF : "pale moonlight";
        assert night.exposure() == 0.6f && dusk.exposure() > 0.65f && dusk.exposure() < 0.9f : "dimmer step by step: " + dusk.exposure();
        assert night.strength() < dusk.strength() && dusk.strength() < day.strength() : "and softer";
        assert night.fill() == SkyGradient.at(SunPosition.TYPICAL_NIGHT, 1).top() : "the night sky fills the shade";
    }

    /** Between any two of day, sunset, dusk and night the house's color, or the light at its top right, differs at a glance. */
    static void everyHourShowsOnTheHouseAtAGlance() {
        SunPosition[] hours = {SunPosition.TYPICAL_DAY, SunPosition.setting(0), SunPosition.setting(-6), SunPosition.TYPICAL_NIGHT};
        for (int body : BODIES) {
            for (int i = 0; i < hours.length; i++) {
                for (int j = 0; j < i; j++) {
                    int apart = Math.max(apart(lit(body, hours[i]), lit(body, hours[j])), apart(top(body, hours[i]), top(body, hours[j])));
                    assert apart >= 24 : String.format("%08X looks alike at %s and %s: %d", body, hours[i], hours[j], apart);
                }
            }
            assert Colors.luminance(lit(body, SunPosition.TYPICAL_NIGHT)) < 0.8f * Colors.luminance(lit(body, SunPosition.TYPICAL_DAY)) : "darker at night";
        }
    }

    /** At every hour a red stays a red, the blue a blue to teal and the yellow a yellow to gold, none of them dark. */
    static void theHouseKeepsAColorOneRecognizes() {
        for (float degrees = -20; degrees <= 20; degrees += 0.5f) {
            for (boolean rising : new boolean[] {true, false}) {
                SunPosition sun = SunPosition.of(degrees, rising);
                for (int body : BODIES) assert Colors.luminance(lit(body, sun)) >= 0.715f * Colors.luminance(body) : "never darker than its floor at " + sun;
                int blue = lit(BODIES[0], sun), red = lit(BODIES[1], sun), yellow = lit(BODIES[2], sun);
                assert Math.min(green(blue), blue(blue)) > 4 * red(blue) : Integer.toHexString(blue) + " at " + sun;
                assert red(red) > 2 * green(red) : Integer.toHexString(red) + " at " + sun;
                assert green(yellow) > 0.5f * red(yellow) && green(yellow) > 3 * blue(yellow) : Integer.toHexString(yellow) + " at " + sun;
            }
        }
    }

    /** A tenth of a degree, half a minute of sun, never shows as a step, from the lit side to the shade. */
    static void itNeverJumps() {
        for (boolean rising : new boolean[] {true, false}) {
            HouseLight last = VoiceLight.at(SunPosition.of(-25, rising));
            for (int tenth = -249; tenth <= 250; tenth++) {
                HouseLight next = VoiceLight.at(SunPosition.of(tenth / 10f, rising));
                for (int body : BODIES) {
                    int before = LightTint.lit(body, last), after = LightTint.lit(body, next);
                    for (int shift = 0; shift <= 16; shift += 8) {
                        assert Math.abs(channel(before, shift) - channel(after, shift)) <= 3 : "lit, at " + tenth / 10f;
                        assert Math.abs(channel(Shading.nearColor(before, last), shift) - channel(Shading.nearColor(after, next), shift)) <= 3 : "near, at " + tenth / 10f;
                        assert Math.abs(channel(Shading.farColor(before, last), shift) - channel(Shading.farColor(after, next), shift)) <= 3 : "far, at " + tenth / 10f;
                    }
                }
                last = next;
            }
        }
    }

    private static int lit(int body, SunPosition sun) { return LightTint.lit(body, VoiceLight.at(sun)); }

    /** The color at the top right of the resting house, where the light, and a low sun's sheen, falls. */
    private static int top(int body, SunPosition sun) {
        return ShadingTest.blend(lit(body, sun), VoiceLight.at(sun)).argbs[0];
    }

    private static int warmth(SunPosition sun) { return SkyLightTest.warmth(VoiceLight.at(sun).color()); }

    private static int channel(int argb, int shift) { return (argb >>> shift) & 0xFF; }
}
