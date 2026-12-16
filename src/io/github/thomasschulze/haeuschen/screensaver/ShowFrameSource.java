// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.haeuschen.screensaver;

import io.github.thomasschulze.haeuschen.animation.ShowAnimator;
import io.github.thomasschulze.haeuschen.animation.ShowFrame;
import io.github.thomasschulze.haeuschen.animation.Weather;
import java.util.function.IntSupplier;
import java.util.function.Supplier;

/**
 * Feeds the screensaver's settings, the weather and whether it is night into its animator and hands out the frame to
 * draw, so changes apply at once. It outlives the views, which KS builds anew each time the screensaver shows, so the show goes on
 * where it was. Main thread only.
 */
public final class ShowFrameSource {
    private final Supplier<ShowSettings> settings;
    private final Supplier<Weather> weather;
    private final IntSupplier minuteOfDay;
    private final ShowAnimator animator;

    /** @param minuteOfDay the time of day, in minutes since local midnight, such as a {@link DeviceClock} */
    public ShowFrameSource(Supplier<ShowSettings> settings, Supplier<Weather> weather, IntSupplier minuteOfDay, ShowAnimator animator) {
        this.settings = settings;
        this.weather = weather;
        this.minuteOfDay = minuteOfDay;
        this.animator = animator;
    }

    public ShowFrame frameAt(long nowMillis) {
        ShowSettings now = settings.get();
        animator.setProgram(now.program());
        animator.setWeather(weather.get());
        animator.setNightRest(now.nightRest().contains(minuteOfDay.getAsInt()));
        return animator.frameAt(nowMillis);
    }
}
