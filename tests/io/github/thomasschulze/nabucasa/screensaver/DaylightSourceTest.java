// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.nabucasa.screensaver;

import io.github.thomasschulze.nabucasa.animation.Daylight;
import io.github.thomasschulze.nabucasa.animation.Weather;
import java.util.Optional;

public final class DaylightSourceTest {
    static final Optional<Daylight> UNKNOWN = Optional.empty(), UP = Optional.of(Daylight.DAY), DOWN = Optional.of(Daylight.NIGHT);

    public static void main(String[] args) {
        theSunEntityTellsFirst();
        thenTheWeatherIfItTells();
        elseTheClock();
        readsItsSourcesEachTime();
        System.out.println("DaylightSourceTest passed");
    }

    static Daylight daylight(Optional<Daylight> sun, Weather weather, int hour, int minute) {
        return new DaylightSource(() -> sun, () -> weather, () -> hour * 60 + minute).get();
    }

    static void theSunEntityTellsFirst() {
        for (Weather weather : Weather.values()) {
            assert daylight(UP, weather, 23, 0) == Daylight.DAY : weather;
            assert daylight(DOWN, weather, 12, 0) == Daylight.NIGHT : weather;
        }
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
            assert daylight(UNKNOWN, weather, DaylightSource.DAWN_HOUR, 0) == Daylight.DAY : "from dawn";
            assert daylight(UNKNOWN, weather, DaylightSource.DUSK_HOUR - 1, 59) == Daylight.DAY : "until dusk";
            assert daylight(UNKNOWN, weather, DaylightSource.DUSK_HOUR, 0) == Daylight.NIGHT : "dark from dusk";
            assert daylight(UNKNOWN, weather, 0, 0) == Daylight.NIGHT && daylight(UNKNOWN, weather, DaylightSource.DAWN_HOUR - 1, 59) == Daylight.NIGHT
                    : "through midnight until dawn";
        }
    }

    static void readsItsSourcesEachTime() {
        @SuppressWarnings("unchecked") Optional<Daylight>[] sun = new Optional[] {UNKNOWN};
        Weather[] weather = {Weather.RAIN};
        int[] minute = {22 * 60};
        DaylightSource source = new DaylightSource(() -> sun[0], () -> weather[0], () -> minute[0]);
        assert source.get() == Daylight.NIGHT;
        weather[0] = Weather.SUNNY;
        assert source.get() == Daylight.DAY;
        sun[0] = DOWN;
        assert source.get() == Daylight.NIGHT;
        sun[0] = UNKNOWN;
        weather[0] = Weather.UNKNOWN;
        minute[0] = 9 * 60;
        assert source.get() == Daylight.DAY;
    }
}
