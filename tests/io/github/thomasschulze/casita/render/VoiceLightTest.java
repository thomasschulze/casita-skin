// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.SunPosition;

public final class VoiceLightTest {
    /** The default blue, a red and a yellow: the house must show the hour in each. */
    private static final int[] BODIES = {CasitaStyle.DEFAULT_BODY_COLOR, 0xFFE94F37, 0xFFF4C430};

    public static void main(String[] args) {
        aClearDayKeepsTheWarmWhite();
        itAlwaysComesFromTheTopRight();
        itWarmsTowardSunsetAndGlowsThroughTwilight();
        itDimsAndCoolsByNight();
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
        assert channel(dawn, 16) > channel(dawn, 0) && channel(dawn, 0) > channel(dawn, 8) : "rose at dawn: " + Integer.toHexString(dawn);
        assert warmth(SunPosition.rising(-6)) < warmth(SunPosition.setting(-6)) : "cooler than the evening";
    }

    static void itDimsAndCoolsByNight() {
        HouseLight day = VoiceLight.at(SunPosition.TYPICAL_DAY), dusk = VoiceLight.at(SunPosition.setting(-4)), night = VoiceLight.at(SunPosition.TYPICAL_NIGHT);
        assert night.color() == 0xFFDCE6FF : "pale moonlight";
        assert night.exposure() == 0.6f && dusk.exposure() > 0.65f && dusk.exposure() < 0.9f : "dimmer step by step: " + dusk.exposure();
        assert night.strength() < dusk.strength() && dusk.strength() < day.strength() : "and softer";
        assert night.fill() == SkyGradient.at(SunPosition.TYPICAL_NIGHT, 1).top() : "the night sky fills the shade";
    }

    static void everyHourShowsOnTheHouseAtAGlance() {
        SunPosition[] hours = {SunPosition.TYPICAL_DAY, SunPosition.setting(0), SunPosition.setting(-6), SunPosition.TYPICAL_NIGHT};
        for (int body : BODIES) {
            for (int i = 0; i < hours.length; i++) {
                for (int j = 0; j < i; j++) {
                    int apart = apart(lit(body, hours[i]), lit(body, hours[j]));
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
                assert Math.min(channel(blue, 8), channel(blue, 0)) > 4 * channel(blue, 16) : Integer.toHexString(blue) + " at " + sun;
                assert channel(red, 16) > 2 * channel(red, 8) : Integer.toHexString(red) + " at " + sun;
                assert channel(yellow, 8) > 0.5f * channel(yellow, 16) && channel(yellow, 8) > 3 * channel(yellow, 0) : Integer.toHexString(yellow) + " at " + sun;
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

    private static int warmth(SunPosition sun) { return SkyLightTest.warmth(VoiceLight.at(sun).color()); }

    /** How far two colors are apart, their channels' differences added up. */
    private static int apart(int a, int b) {
        int sum = 0;
        for (int shift = 0; shift <= 16; shift += 8) sum += Math.abs(channel(a, shift) - channel(b, shift));
        return sum;
    }

    private static int channel(int argb, int shift) { return (argb >>> shift) & 0xFF; }
}
