// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import static io.github.thomasschulze.casita.render.SkyGradientTest.apart;
import static io.github.thomasschulze.casita.render.SkyGradientTest.blue;
import static io.github.thomasschulze.casita.render.SkyGradientTest.channel;
import static io.github.thomasschulze.casita.render.SkyGradientTest.green;
import static io.github.thomasschulze.casita.render.SkyGradientTest.hue;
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
        noGoldenSheenLiesOnTheHouse();
        aCoolColorKeepsItsOwnHueInTheLowSun();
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

    /** The skin shows no sun that would explain a gold on one side: at any hour its body is one straight blend of two colors. */
    static void noGoldenSheenLiesOnTheHouse() {
        for (boolean rising : new boolean[] {true, false}) {
            for (int tenth = -250; tenth <= 250; tenth++) {
                SunPosition sun = SunPosition.of(tenth / 10f, rising);
                HouseLight light = VoiceLight.at(sun);
                assert light.sheen().strength() == 0 : "no sheen at " + sun;
                for (int body : BODIES) assert ShadingTest.blend(LightTint.lit(body, light), light).argbs.length == 2 : "a plain blend at " + sun;
            }
        }
    }

    /**
     * With the sun on the horizon the default blue is a dimmer blue and no teal, #15A3D2 by evening and #15A2CE by morning,
     * and it and a navy turn by less than 6 degrees in hue.
     */
    static void aCoolColorKeepsItsOwnHueInTheLowSun() {
        int evening = lit(CasitaStyle.DEFAULT_BODY_COLOR, SunPosition.setting(0)), morning = lit(CasitaStyle.DEFAULT_BODY_COLOR, SunPosition.rising(0));
        assert evening == 0xFF15A3D2 : "the default blue at sunset: " + Integer.toHexString(evening);
        assert morning == 0xFF15A2CE : "the default blue at sunrise: " + Integer.toHexString(morning);
        for (SunPosition sun : new SunPosition[] {SunPosition.setting(0), SunPosition.rising(0)}) {
            for (int body : new int[] {CasitaStyle.DEFAULT_BODY_COLOR, 0xFF1F3A8A}) {
                int lit = lit(body, sun);
                float turned = Math.abs(hue(lit) - hue(body));
                assert turned < 6 : Integer.toHexString(body) + " to " + Integer.toHexString(lit) + ": " + turned + " degrees at " + sun;
            }
        }
    }

    static void itDimsAndCoolsByNight() {
        HouseLight day = VoiceLight.at(SunPosition.TYPICAL_DAY), dusk = VoiceLight.at(SunPosition.setting(-4)), night = VoiceLight.at(SunPosition.TYPICAL_NIGHT);
        assert night.color() == 0xFFDCE6FF : "pale moonlight";
        assert night.exposure() == 0.6f && dusk.exposure() > 0.65f && dusk.exposure() < 0.9f : "dimmer step by step: " + dusk.exposure();
        assert night.strength() < dusk.strength() && dusk.strength() < day.strength() : "and softer";
        assert night.fill() == SkyGradient.at(SunPosition.TYPICAL_NIGHT, 1).top() : "the night sky fills the shade";
    }

    /**
     * Between any two of day, sunset, dusk and night the house's color or its lit top right differs at a glance. Only a blue
     * shows late dusk mainly in its shade: from -6 degrees to the night its lit side hardly changes, so there the shade counts.
     */
    static void everyHourShowsOnTheHouseAtAGlance() {
        SunPosition[] hours = {SunPosition.TYPICAL_DAY, SunPosition.setting(0), SunPosition.setting(-6), SunPosition.TYPICAL_NIGHT};
        for (int body : BODIES) {
            for (int i = 0; i < hours.length; i++) {
                for (int j = 0; j < i; j++) {
                    int apart = Math.max(apart(lit(body, hours[i]), lit(body, hours[j])), apart(top(body, hours[i]), top(body, hours[j])));
                    boolean blueInLateDusk = body == CasitaStyle.DEFAULT_BODY_COLOR && j == 2 && i == 3;
                    if (blueInLateDusk) apart = apart(far(body, hours[i]), far(body, hours[j]));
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

    /** The color at the top right of the resting house, where the light falls. */
    private static int top(int body, SunPosition sun) {
        return ShadingTest.blend(lit(body, sun), VoiceLight.at(sun)).argbs[0];
    }

    /** The color at the bottom left of the house, its side away from the light. */
    private static int far(int body, SunPosition sun) { return Shading.farColor(lit(body, sun), VoiceLight.at(sun)); }

    private static int warmth(SunPosition sun) { return SkyLightTest.warmth(VoiceLight.at(sun).color()); }
}
