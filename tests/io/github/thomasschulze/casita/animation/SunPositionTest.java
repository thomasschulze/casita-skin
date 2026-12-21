// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

public final class SunPositionTest {
    public static void main(String[] args) {
        dayWhileAboveTheHorizon();
        typicalDayAndNight();
        refusesImpossibleElevations();
        theDaysLightAndTheStarsFollowTheElevation();
        theFrameRefusesANullDaylightAtOnce();
        glidesToANewSunWithinSeconds();
        carriesTheDaysNoon();
        System.out.println("SunPositionTest passed");
    }

    static void dayWhileAboveTheHorizon() {
        assert SunPosition.rising(-0.8f).daylight() == Daylight.DAY : "the upper edge is up";
        assert SunPosition.rising(SunPosition.SUNRISE_DEGREES).daylight() == Daylight.NIGHT;
        assert SunPosition.rising(-3.32f).daylight() == Daylight.NIGHT && SunPosition.setting(15).daylight() == Daylight.DAY;
        SunPosition sun = SunPosition.rising(5);
        assert sun.atElevation(7).equals(SunPosition.rising(7)) && !sun.equals(SunPosition.setting(5)) && sun.equals(SunPosition.rising(5))
                && sun.hashCode() == SunPosition.rising(5).hashCode();
    }

    static void typicalDayAndNight() {
        assert SunPosition.typical(Daylight.DAY) == SunPosition.TYPICAL_DAY && SunPosition.TYPICAL_DAY.daylight() == Daylight.DAY;
        assert SunPosition.typical(Daylight.NIGHT) == SunPosition.TYPICAL_NIGHT && SunPosition.TYPICAL_NIGHT.daylight() == Daylight.NIGHT;
    }

    static void refusesImpossibleElevations() {
        for (float elevation : new float[] {-90.5f, 91, Float.NaN, Float.POSITIVE_INFINITY}) {
            try {
                SunPosition.rising(elevation);
                assert false : elevation;
            } catch (IllegalArgumentException expected) {
                // as it should
            }
        }
    }

    static void theDaysLightAndTheStarsFollowTheElevation() {
        assert SunPosition.rising(5).isRising() && !SunPosition.setting(5).isRising() && SunPosition.rising(5).elevation() == 5;
        assert SunPosition.setting(SunPosition.DARK_DEGREES).dayness() == 0 && SunPosition.setting(SunPosition.FULL_DAY_DEGREES).dayness() == 1;
        assert Math.abs(SunPosition.setting(-3).dayness() - 0.5f) < 1e-6f : "half the day's light half way";
        assert SunPosition.setting(SunPosition.STARS_FROM_DEGREES).starlight() == 0 && SunPosition.setting(SunPosition.STARS_FULL_DEGREES).starlight() == 1;
        float last = 0;
        for (float e = 0; e >= -12; e -= 0.25f) {
            float starlight = SunPosition.setting(e).starlight();
            assert starlight >= last : "the stars only brighten as the sun sinks, at " + e;
            last = starlight;
        }
        assert !SunPosition.setting(-1.5f).hasNightSky() && !SunPosition.setting(-5.9f).hasNightSky() : "not yet at dusk";
        assert SunPosition.setting(-6).hasNightSky() && SunPosition.TYPICAL_NIGHT.hasNightSky() && !SunPosition.TYPICAL_DAY.hasNightSky()
                : "out from -6 degrees, when the stars shine at half";
    }

    static void theFrameRefusesANullDaylightAtOnce() {
        try {
            new ShowFrame.Builder().daylight(null);
            assert false : "daylight is required";
        } catch (IllegalArgumentException expected) {
            assert expected.getMessage().equals("daylight is required") : expected.getMessage();
        }
    }

    static void glidesToANewSunWithinSeconds() {
        SunGlide glide = new SunGlide();
        SunPosition night = SunPosition.TYPICAL_NIGHT, morning = SunPosition.rising(20);
        glide.reset(night);
        assert glide.follow(night, 0.016f) == night : "still";
        SunPosition after = glide.follow(morning, SunGlide.TIME_CONSTANT_SECONDS);
        float share = (after.elevation() - night.elevation()) / (morning.elevation() - night.elevation());
        assert Math.abs(share - (1 - Math.exp(-1))) < 0.01 && after.isRising() : "two thirds in one time constant, already rising: " + after;
        SunPosition sixtyFps = SunPosition.TYPICAL_NIGHT;
        glide.reset(night);
        for (int i = 0; i < 300; i++) sixtyFps = glide.follow(morning, 1f / 60);
        assert Math.abs(sixtyFps.elevation() - morning.elevation()) < 0.5f : "there within five seconds: " + sixtyFps;
        glide.reset(morning);
        assert glide.follow(morning, -1) == morning : "a clock running back moves nothing";
    }

    static void carriesTheDaysNoon() {
        assert !SunPosition.rising(5).noonElevation().isPresent() && !SunPosition.TYPICAL_DAY.noonElevation().isPresent() : "unknown by default";
        SunPosition winter = SunPosition.rising(5).withNoonElevation(15.5f);
        assert winter.noonElevation().getAsDouble() == 15.5f && winter.elevation() == 5 && winter.isRising();
        assert winter.atElevation(7).noonElevation().getAsDouble() == 15.5f : "kept at another elevation";
        assert winter.onSameCourse(winter.atElevation(7)) && !winter.onSameCourse(SunPosition.rising(5)) && !winter.onSameCourse(SunPosition.setting(5).withNoonElevation(15.5f))
                && SunPosition.rising(5).onSameCourse(SunPosition.rising(9)) : "the same course and noon, at any elevation";
        assert !winter.equals(SunPosition.rising(5)) && winter.equals(SunPosition.rising(5).withNoonElevation(15.5f))
                && winter.hashCode() == SunPosition.rising(5).withNoonElevation(15.5f).hashCode();
        try {
            SunPosition.rising(5).withNoonElevation(Float.NaN);
            assert false : "NaN";
        } catch (IllegalArgumentException expected) {
            // as it should
        }
        SunGlide glide = new SunGlide();
        glide.reset(SunPosition.TYPICAL_NIGHT);
        assert glide.follow(winter, 0.5f).noonElevation().getAsDouble() == 15.5f : "the glide takes the target's noon";
    }
}
