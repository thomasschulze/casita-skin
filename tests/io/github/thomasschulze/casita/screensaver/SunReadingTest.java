// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.screensaver;

import io.github.thomasschulze.casita.animation.Daylight;
import io.github.thomasschulze.casita.animation.SunPosition;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public final class SunReadingTest {
    /** A morning from the field, 18 December 2026 in Germany, as sun.sun reported it before sunrise. */
    static final long SNAPSHOT_MILLIS = at("2026-12-18T06:52:00Z");
    static final float SNAPSHOT_ELEVATION = -3.32f;

    public static void main(String[] args) {
        followsTheReportedElevationAndMovesOnByTheCurve();
        theTimesAloneTellTheElevation();
        theElevationAloneHoldsStill();
        theStateAloneIsATypicalDayOrNight();
        nothingWhenUnavailable();
        ignoresWhatIsNoSunReading();
        aCurveThatStraysTooFarIsNotTrusted();
        takesTheTimeKioskSatelliteSentWithoutLastUpdated();
        System.out.println("SunReadingTest passed");
    }

    static long at(String iso) { return Instant.parse(iso).toEpochMilli(); }

    /** sun.sun's state and attributes from the field, updated at {@code updatedMillis}. */
    static Map<String, Object> payload(long updatedMillis) {
        Map<String, Object> attributes = new HashMap<>();
        attributes.put("next_dawn", "2026-12-19T06:31:08+00:00");
        attributes.put("next_dusk", "2026-12-18T15:43:38+00:00");
        attributes.put("next_midnight", "2026-12-18T23:07:37+00:00");
        attributes.put("next_noon", "2026-12-18T11:06:52+00:00");
        attributes.put("next_rising", "2026-12-18T07:11:20+00:00");
        attributes.put("next_setting", "2026-12-18T15:02:49+00:00");
        attributes.put("elevation", (double) SNAPSHOT_ELEVATION);
        attributes.put("azimuth", 124.17);
        attributes.put("rising", true);
        attributes.put("friendly_name", "Sun");
        Map<String, Object> payload = WeatherFeedTest.state("available", "below_horizon");
        payload.put("attributes", attributes);
        payload.put("lastUpdated", Instant.ofEpochMilli(updatedMillis).toString());
        payload.put("time", Instant.ofEpochMilli(updatedMillis + 40).toString());
        return payload;
    }

    @SuppressWarnings("unchecked")
    static Map<String, Object> attributes(Map<String, Object> payload) { return (Map<String, Object>) payload.get("attributes"); }

    static SunReading read(Map<String, Object> payload) { return SunReading.of(EntityState.of(payload)); }

    static SunPosition position(SunReading reading, long millis) {
        Optional<SunPosition> position = reading.positionAt(millis);
        assert position.isPresent() : "a position at " + Instant.ofEpochMilli(millis);
        return position.get();
    }

    static void followsTheReportedElevationAndMovesOnByTheCurve() {
        SunReading reading = read(payload(SNAPSHOT_MILLIS));
        SunPosition now = position(reading, SNAPSHOT_MILLIS);
        assert Math.abs(now.elevation() - SNAPSHOT_ELEVATION) < 0.01 && now.isRising() && now.daylight() == Daylight.NIGHT : now;
        SunPosition sunrise = position(reading, at("2026-12-18T07:11:20Z"));
        assert Math.abs(sunrise.elevation() - SunPosition.SUNRISE_DEGREES) < 0.5 : "up at sunrise: " + sunrise;
        float last = now.elevation();
        for (long ms = SNAPSHOT_MILLIS; ms < at("2026-12-18T11:00:00Z"); ms += 60_000) {
            SunPosition sun = position(reading, ms);
            assert sun.elevation() >= last && sun.isRising() : "climbs all morning, minute by minute, at " + Instant.ofEpochMilli(ms);
            assert sun.elevation() - last < 0.3f : "smoothly: " + (sun.elevation() - last);
            last = sun.elevation();
        }
        SunPosition noon = position(reading, at("2026-12-18T11:06:52Z"));
        assert noon.elevation() > 10 && noon.elevation() < 20 && noon.daylight() == Daylight.DAY : "a low winter noon: " + noon;
        assert Math.abs(noon.noonElevation().getAsDouble() - noon.elevation()) < 0.01 : "the noon's own elevation: " + noon;
        assert position(reading, at("2026-12-18T08:08:00Z")).noonElevation().equals(noon.noonElevation()) : "known all day";
        SunPosition afternoon = position(reading, at("2026-12-18T14:00:00Z"));
        assert !afternoon.isRising() && afternoon.elevation() < noon.elevation() : afternoon;
        assert position(reading, at("2026-12-18T15:43:38Z")).elevation() < -5 : "dusk";
        assert position(reading, at("2026-12-18T23:07:37Z")).elevation() < -50 : "midnight";
    }

    static void theTimesAloneTellTheElevation() {
        Map<String, Object> payload = payload(SNAPSHOT_MILLIS);
        attributes(payload).remove("elevation");
        SunReading reading = read(payload);
        assert Math.abs(position(reading, at("2026-12-18T07:11:20Z")).elevation() - SunPosition.SUNRISE_DEGREES) < 0.05 : "sunrise";
        assert Math.abs(position(reading, at("2026-12-18T06:31:08Z")).elevation() - SunReading.CIVIL_TWILIGHT_DEGREES) < 0.05 : "dawn";
        attributes(payload).remove("next_noon");
        assert Math.abs(position(read(payload), at("2026-12-18T07:11:20Z")).elevation() - SunPosition.SUNRISE_DEGREES) < 0.05 : "noon from midnight";
        attributes(payload).remove("next_rising");
        SunPosition sunset = position(read(payload), at("2026-12-18T15:02:49Z"));
        assert Math.abs(sunset.elevation() - SunPosition.SUNRISE_DEGREES) < 0.05 && !sunset.isRising() : "by sunset and dusk: " + sunset;
    }

    static void theElevationAloneHoldsStill() {
        Map<String, Object> payload = payload(SNAPSHOT_MILLIS);
        attributes(payload).remove("next_noon");
        attributes(payload).remove("next_midnight");
        SunReading reading = read(payload);
        assert position(reading, SNAPSHOT_MILLIS).equals(position(reading, SNAPSHOT_MILLIS + 3_600_000)) : "no curve: it holds still";
        assert position(reading, 0).equals(SunPosition.rising(SNAPSHOT_ELEVATION));
        attributes(payload).remove("rising");
        assert !position(read(payload), 0).isRising() : "setting unless it says";
    }

    static void theStateAloneIsATypicalDayOrNight() {
        assert position(read(WeatherFeedTest.state("available", "above_horizon")), 0) == SunPosition.TYPICAL_DAY;
        assert position(read(WeatherFeedTest.state("available", "below_horizon")), 0) == SunPosition.TYPICAL_NIGHT;
        assert !read(WeatherFeedTest.state("available", "Above_Horizon")).positionAt(0).isPresent();
    }

    static void nothingWhenUnavailable() {
        for (String status : new String[] {"unknown", "unavailable", "missing", "disconnected", null}) {
            Map<String, Object> payload = payload(SNAPSHOT_MILLIS);
            payload.put("status", status);
            assert read(payload) == SunReading.UNKNOWN : status;
        }
        assert !SunReading.UNKNOWN.positionAt(SNAPSHOT_MILLIS).isPresent();
    }

    static void ignoresWhatIsNoSunReading() {
        Map<String, Object> payload = payload(SNAPSHOT_MILLIS);
        Map<String, Object> attributes = attributes(payload);
        for (String key : new String[] {"next_noon", "next_midnight", "next_rising", "next_dawn", "next_setting", "next_dusk"}) attributes.put(key, "soon");
        attributes.put("elevation", 200.0);
        attributes.put("rising", "yes");
        assert position(read(payload), 0) == SunPosition.TYPICAL_NIGHT : "back to the state";
        payload.put("attributes", "none");
        assert position(read(payload), 0) == SunPosition.TYPICAL_NIGHT;
        attributes.put("elevation", Double.NaN);
        payload.put("attributes", attributes);
        assert position(read(payload), 0) == SunPosition.TYPICAL_NIGHT;
    }

    static void aCurveThatStraysTooFarIsNotTrusted() {
        Map<String, Object> payload = payload(SNAPSHOT_MILLIS);
        attributes(payload).put("elevation", 30.0);
        SunReading reading = read(payload);
        SunPosition sun = position(reading, SNAPSHOT_MILLIS + 3_600_000);
        assert sun.elevation() == 30f && sun.isRising() : "the reported elevation wins: " + sun;
        assert sun.noonElevation().isPresent() && Math.abs(sun.noonElevation().getAsDouble() - 15.5) < 1 : "the curve still tells the noon: " + sun;
    }

    static void takesTheTimeKioskSatelliteSentWithoutLastUpdated() {
        Map<String, Object> payload = payload(SNAPSHOT_MILLIS);
        payload.remove("lastUpdated");
        SunPosition sun = position(read(payload), SNAPSHOT_MILLIS + 40);
        assert Math.abs(sun.elevation() - SNAPSHOT_ELEVATION) < 0.01 : sun;
    }
}
