// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.nabucasa.screensaver;

import io.github.thomasschulze.nabucasa.animation.Daylight;
import io.github.thomasschulze.nabucasa.animation.ShowAnimator;
import io.github.thomasschulze.nabucasa.animation.ShowFrame;
import io.github.thomasschulze.nabucasa.animation.Weather;
import java.util.function.IntSupplier;
import java.util.function.Supplier;

/**
 * Feeds the screensaver's settings, the weather, whether the sky is the day's or the night's and whether it is the
 * night's rest into its animator and hands out the frame to
 * draw, so changes apply at once. It outlives the views, which KS builds anew each time the screensaver shows, so the show goes on
 * where it was. Main thread only.
 */
public final class ShowFrameSource {
    private final Supplier<ShowSettings> settings;
    private final Supplier<Weather> weather;
    private final Supplier<Daylight> daylight;
    private final IntSupplier minuteOfDay;
    private final ShowAnimator animator;

    /**
     * @param daylight the day's or the night's sky, such as a {@link DaylightSource}
     * @param minuteOfDay the time of day for the night's rest, in minutes since local midnight, such as a {@link DeviceClock}
     */
    public ShowFrameSource(Supplier<ShowSettings> settings, Supplier<Weather> weather, Supplier<Daylight> daylight, IntSupplier minuteOfDay,
            ShowAnimator animator) {
        this.settings = settings;
        this.weather = weather;
        this.daylight = daylight;
        this.minuteOfDay = minuteOfDay;
        this.animator = animator;
    }

    public ShowFrame frameAt(long nowMillis) {
        ShowSettings now = settings.get();
        animator.setProgram(now.program());
        animator.setWeather(weather.get());
        animator.setDaylight(daylight.get());
        animator.setNightRest(now.nightRest().contains(minuteOfDay.getAsInt()));
        return animator.frameAt(nowMillis);
    }
}
