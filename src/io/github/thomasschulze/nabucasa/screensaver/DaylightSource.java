// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.nabucasa.screensaver;

import io.github.thomasschulze.nabucasa.animation.Daylight;
import io.github.thomasschulze.nabucasa.animation.Weather;
import java.util.Optional;
import java.util.function.IntSupplier;
import java.util.function.Supplier;

/**
 * Tells whether the screensaver's sky is the day's or the night's, from the best it knows: the sun entity if it says,
 * else the weather if it says (sunny or clear at night), else the device's clock, by which it is dark from
 * {@link #DUSK_HOUR} until {@link #DAWN_HOUR}. Reads its sources each time it is asked.
 */
public final class DaylightSource implements Supplier<Daylight> {
    /** Without the sun or the weather to tell, the night lasts from 19 until 7 o'clock on the device's clock. */
    static final int DUSK_HOUR = 19;
    static final int DAWN_HOUR = 7;
    private static final NightHours DARK = NightHours.between(DUSK_HOUR, DAWN_HOUR);

    private final Supplier<Optional<Daylight>> sun;
    private final Supplier<Weather> weather;
    private final IntSupplier minuteOfDay;

    /**
     * @param sun whether the sun is up, such as a {@link SunFeed}'s; empty when unknown
     * @param minuteOfDay the time of day, in minutes since local midnight, such as a {@link DeviceClock}
     */
    public DaylightSource(Supplier<Optional<Daylight>> sun, Supplier<Weather> weather, IntSupplier minuteOfDay) {
        this.sun = sun;
        this.weather = weather;
        this.minuteOfDay = minuteOfDay;
    }

    @Override public Daylight get() {
        Optional<Daylight> told = sun.get();
        if (!told.isPresent()) told = weather.get().daylight();
        if (told.isPresent()) return told.get();
        return DARK.contains(minuteOfDay.getAsInt()) ? Daylight.NIGHT : Daylight.DAY;
    }
}
