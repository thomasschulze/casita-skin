// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.screensaver;

import static io.github.thomasschulze.casita.screensaver.SunReadingTest.at;

import io.github.thomasschulze.casita.animation.SunPosition;
import java.util.Optional;

public final class SolarCurveTest {
    static final long NOON = at("2026-12-18T11:06:52Z"), RISING = at("2026-12-18T07:11:20Z"), DAWN = at("2026-12-19T06:31:08Z");

    public static void main(String[] args) {
        passesThroughSunriseAndDawnAndMirrorsTheAfternoon();
        risesBeforeNoonAndSetsAfter();
        servesTheNextDaysToo();
        refusesMomentsThatTellNoCurve();
        System.out.println("SolarCurveTest passed");
    }

    static SolarCurve fieldDay() {
        Optional<SolarCurve> curve = SolarCurve.fit(NOON, RISING, SunPosition.SUNRISE_DEGREES, DAWN, SunReading.CIVIL_TWILIGHT_DEGREES);
        assert curve.isPresent();
        return curve.get();
    }

    static void passesThroughSunriseAndDawnAndMirrorsTheAfternoon() {
        SolarCurve day = fieldDay();
        assert Math.abs(day.elevationAt(RISING) - SunPosition.SUNRISE_DEGREES) < 0.05 : day.elevationAt(RISING);
        assert Math.abs(day.elevationAt(DAWN) - SunReading.CIVIL_TWILIGHT_DEGREES) < 0.05 : day.elevationAt(DAWN);
        double setting = day.elevationAt(at("2026-12-18T15:02:49Z")), dusk = day.elevationAt(at("2026-12-18T15:43:38Z"));
        assert Math.abs(setting - SunPosition.SUNRISE_DEGREES) < 0.5 : "sunset: " + setting;
        assert Math.abs(dusk - SunReading.CIVIL_TWILIGHT_DEGREES) < 0.5 : "dusk: " + dusk;
        double noon = day.elevationAt(NOON), midnight = day.elevationAt(at("2026-12-18T23:07:37Z"));
        assert noon > 10 && noon < 20 : "noon: " + noon;
        assert midnight < -50 : "midnight: " + midnight;
        assert day.elevationAt(NOON - 60_000) < noon && day.elevationAt(NOON + 60_000) < noon : "highest at noon";
    }

    static void risesBeforeNoonAndSetsAfter() {
        SolarCurve day = fieldDay();
        assert day.risingAt(at("2026-12-18T07:00:00Z")) && day.risingAt(NOON - 1000) : "climbs before noon";
        assert !day.risingAt(at("2026-12-18T14:00:00Z")) && !day.risingAt(at("2026-12-18T23:00:00Z")) : "sinks after";
        assert day.risingAt(at("2026-12-18T23:30:00Z")) : "and climbs again from midnight";
    }

    static void servesTheNextDaysToo() {
        SolarCurve day = fieldDay();
        assert Math.abs(day.elevationAt(RISING + 2 * SolarCurve.DAY_MS) - day.elevationAt(RISING)) < 1e-9;
        assert Math.abs(day.elevationAt(RISING - SolarCurve.DAY_MS) - day.elevationAt(RISING)) < 1e-9;
    }

    static void refusesMomentsThatTellNoCurve() {
        assert !SolarCurve.fit(NOON, RISING, -0.833, RISING, -6).isPresent() : "the same moment twice";
        assert !SolarCurve.fit(NOON, RISING, -0.833, RISING + SolarCurve.DAY_MS, -6).isPresent() : "the same time of day";
        assert !SolarCurve.fit(NOON, RISING, -0.833, DAWN, 5).isPresent() : "a sun that sinks toward noon";
    }
}
