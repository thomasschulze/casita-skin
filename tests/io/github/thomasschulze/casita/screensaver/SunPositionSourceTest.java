// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.screensaver;

import io.github.thomasschulze.casita.animation.Daylight;
import io.github.thomasschulze.casita.animation.SunPosition;
import io.github.thomasschulze.casita.animation.Weather;

public final class SunPositionSourceTest {
    static final SunReading UNKNOWN = SunReading.UNKNOWN, UP = reading("above_horizon"), DOWN = reading("below_horizon");

    public static void main(String[] args) {
        theSunEntityTellsFirst();
        itsAttributesPlaceTheSunAtTheTimeNow();
        thenTheWeatherIfItTells();
        elseTheClock();
        readsItsSourcesEachTime();
        System.out.println("SunPositionSourceTest passed");
    }

    /** What the sun entity says with only its state. */
    static SunReading reading(String state) {
        return SunReading.of(EntityState.of(WeatherFeedTest.state("available", state)));
    }

    static Daylight daylight(SunReading sun, Weather weather, int hour, int minute) {
        return new SunPositionSource(() -> sun, () -> weather, () -> hour * 60 + minute, () -> 0L).get().daylight();
    }

    static void theSunEntityTellsFirst() {
        for (Weather weather : Weather.values()) {
            assert daylight(UP, weather, 23, 0) == Daylight.DAY : weather;
            assert daylight(DOWN, weather, 12, 0) == Daylight.NIGHT : weather;
        }
        assert new SunPositionSource(() -> UP, () -> Weather.UNKNOWN, () -> 0, () -> 0L).get() == SunPosition.TYPICAL_DAY : "only the state: a typical day";
    }

    /** With the attributes, the sun stands where it does at the wall clock's time, not the device's minute of the day. */
    static void itsAttributesPlaceTheSunAtTheTimeNow() {
        SunReading full = SunReading.of(EntityState.of(SunReadingTest.payload(SunReadingTest.SNAPSHOT_MILLIS)));
        long[] now = {SunReadingTest.SNAPSHOT_MILLIS};
        SunPositionSource source = new SunPositionSource(() -> full, () -> Weather.CLEAR_NIGHT, () -> 12 * 60, () -> now[0]);
        SunPosition before = source.get();
        assert Math.abs(before.elevation() - SunReadingTest.SNAPSHOT_ELEVATION) < 0.01 && before.isRising() : before;
        now[0] = SunReadingTest.at("2026-12-18T11:06:52Z");
        SunPosition noon = source.get();
        assert noon.elevation() > 10 && noon.daylight() == Daylight.DAY : "the clear-night weather does not overrule the sun: " + noon;
    }

    static void thenTheWeatherIfItTells() {
        assert daylight(UNKNOWN, Weather.SUNNY, 21, 0) == Daylight.DAY : "sunny says day, a long summer evening";
        assert daylight(UNKNOWN, Weather.CLEAR_NIGHT, 16, 30) == Daylight.NIGHT : "clear-night says night, a winter afternoon";
        for (Weather weather : Weather.values()) {
            if (weather != Weather.SUNNY && weather != Weather.CLEAR_NIGHT) assert !weather.daylight().isPresent() : weather;
        }
    }

    /** The case from the field: cloudy at 10:48 and no sun entity was the night sky; now it is day. */
    static void elseTheClock() {
        for (Weather weather : new Weather[] {Weather.UNKNOWN, Weather.CLOUDY, Weather.RAIN, Weather.SNOW, Weather.FOG}) {
            assert daylight(UNKNOWN, weather, 10, 48) == Daylight.DAY : weather + " at 10:48";
            assert daylight(UNKNOWN, weather, SunPositionSource.DAWN_HOUR, 0) == Daylight.DAY : "from dawn";
            assert daylight(UNKNOWN, weather, SunPositionSource.DUSK_HOUR - 1, 59) == Daylight.DAY : "until dusk";
            assert daylight(UNKNOWN, weather, SunPositionSource.DUSK_HOUR, 0) == Daylight.NIGHT : "dark from dusk";
            assert daylight(UNKNOWN, weather, 0, 0) == Daylight.NIGHT && daylight(UNKNOWN, weather, SunPositionSource.DAWN_HOUR - 1, 59) == Daylight.NIGHT
                    : "through midnight until dawn";
        }
    }

    static void readsItsSourcesEachTime() {
        SunReading[] sun = {UNKNOWN};
        Weather[] weather = {Weather.RAIN};
        int[] minute = {22 * 60};
        SunPositionSource source = new SunPositionSource(() -> sun[0], () -> weather[0], () -> minute[0], () -> 0L);
        assert source.get() == SunPosition.TYPICAL_NIGHT;
        weather[0] = Weather.SUNNY;
        assert source.get() == SunPosition.TYPICAL_DAY;
        sun[0] = DOWN;
        assert source.get() == SunPosition.TYPICAL_NIGHT;
        sun[0] = UNKNOWN;
        weather[0] = Weather.UNKNOWN;
        minute[0] = 9 * 60;
        assert source.get() == SunPosition.TYPICAL_DAY;
    }
}
