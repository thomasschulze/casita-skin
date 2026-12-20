// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.screensaver;

import io.github.thomasschulze.casita.animation.Daylight;
import io.github.thomasschulze.casita.animation.SunPosition;
import io.github.thomasschulze.casita.animation.Weather;
import java.util.Optional;
import java.util.function.IntSupplier;
import java.util.function.LongSupplier;
import java.util.function.Supplier;

/**
 * Tells where the sun stands, for the screensaver's sky and the voice skin's light, from the best it knows: the sun entity if it says (see {@link
 * SunReading}), else the weather if it gives away day or night (sunny or clear at night), else the device's clock, by
 * which it is dark from {@link #DUSK_HOUR} until {@link #DAWN_HOUR}. Without the sun entity the sun is the {@link
 * SunPosition#typical typical} one of a day or a night. Reads its sources each time it is asked.
 */
public final class SunPositionSource implements Supplier<SunPosition> {
    /** Without the sun or the weather to tell, the night lasts from 19 until 7 o'clock on the device's clock. */
    static final int DUSK_HOUR = 19;
    static final int DAWN_HOUR = 7;
    private static final NightHours DARK = NightHours.between(DUSK_HOUR, DAWN_HOUR);

    private final Supplier<SunReading> sun;
    private final Supplier<Weather> weather;
    private final IntSupplier minuteOfDay;
    private final LongSupplier wallMillis;

    /**
     * @param sun what the sun entity says, such as a {@link SunFeed}'s
     * @param weather the weather, such as a {@link WeatherFeed}'s, which may give away day or night
     * @param minuteOfDay the time of day, in minutes since local midnight, such as a {@link DeviceClock}
     * @param wallMillis the time now, in milliseconds since 1970 UTC, as {@link System#currentTimeMillis()} gives it
     */
    public SunPositionSource(Supplier<SunReading> sun, Supplier<Weather> weather, IntSupplier minuteOfDay, LongSupplier wallMillis) {
        this.sun = sun;
        this.weather = weather;
        this.minuteOfDay = minuteOfDay;
        this.wallMillis = wallMillis;
    }

    @Override public SunPosition get() {
        Optional<SunPosition> told = sun.get().positionAt(wallMillis.getAsLong());
        if (told.isPresent()) return told.get();
        Optional<Daylight> guessed = weather.get().daylight();
        if (guessed.isPresent()) return SunPosition.typical(guessed.get());
        return SunPosition.typical(DARK.contains(minuteOfDay.getAsInt()) ? Daylight.NIGHT : Daylight.DAY);
    }
}
