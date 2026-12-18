// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.screensaver;

import io.github.thomasschulze.casita.animation.ShowAnimator;
import io.github.thomasschulze.casita.animation.ShowFrame;
import io.github.thomasschulze.casita.animation.SunPosition;
import io.github.thomasschulze.casita.animation.Weather;
import java.util.function.IntSupplier;
import java.util.function.Supplier;

/**
 * Feeds the screensaver's settings, the weather, where the sun stands and whether it is the night rest into its
 * animator and hands out the frame to draw, so changes apply at once. It outlives the views, which KS builds anew each
 * time the screensaver shows, so the show goes on where it was. Main thread only.
 */
public final class ShowFrameSource {
    private final Supplier<ShowSettings> settings;
    private final Supplier<Weather> weather;
    private final Supplier<SunPosition> sun;
    private final IntSupplier minuteOfDay;
    private final ShowAnimator animator;

    /**
     * @param sun where the sun stands, such as a {@link SunPositionSource}
     * @param minuteOfDay the time of day for the night rest, in minutes since local midnight, such as a {@link DeviceClock}
     */
    public ShowFrameSource(Supplier<ShowSettings> settings, Supplier<Weather> weather, Supplier<SunPosition> sun, IntSupplier minuteOfDay,
            ShowAnimator animator) {
        this.settings = settings;
        this.weather = weather;
        this.sun = sun;
        this.minuteOfDay = minuteOfDay;
        this.animator = animator;
    }

    /** The frame at {@code uptimeMillis}, a monotonic clock in milliseconds, not the wall clock (see {@link ShowAnimator#frameAt}). */
    public ShowFrame frameAt(long uptimeMillis) {
        ShowSettings now = settings.get();
        animator.setProgram(now.program());
        animator.setWeather(weather.get());
        animator.setSun(sun.get());
        animator.setNightRest(now.nightRest().contains(minuteOfDay.getAsInt()));
        return animator.frameAt(uptimeMillis);
    }
}
