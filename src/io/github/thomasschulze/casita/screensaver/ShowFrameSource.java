// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.screensaver;

import io.github.thomasschulze.casita.animation.Daylight;
import io.github.thomasschulze.casita.animation.ShowAnimator;
import io.github.thomasschulze.casita.animation.ShowFrame;
import io.github.thomasschulze.casita.animation.Weather;
import java.util.function.BooleanSupplier;
import java.util.function.IntSupplier;
import java.util.function.Supplier;

/**
 * Feeds the screensaver's settings, the weather, whether the sky is the day's or the night's, whether music plays and
 * whether it is the night rest into its animator and hands out the frame to
 * draw, so changes apply at once. It outlives the views, which KS builds anew each time the screensaver shows, so the show goes on
 * where it was. Main thread only.
 */
public final class ShowFrameSource {
    private final Supplier<ShowSettings> settings;
    private final Supplier<Weather> weather;
    private final Supplier<Daylight> daylight;
    private final BooleanSupplier musicPlaying;
    private final IntSupplier minuteOfDay;
    private final ShowAnimator animator;

    /**
     * @param settings the screensaver's settings, read every frame, so a change applies at once
     * @param weather the weather to show, such as a {@link WeatherFeed}'s
     * @param daylight the day's or the night's sky, such as a {@link DaylightSource}
     * @param musicPlaying whether music plays, such as a {@link MusicFeed}'s
     * @param minuteOfDay the time of day for the night rest, in minutes since local midnight, such as a {@link DeviceClock}
     * @param animator the show's animation, which outlives the views and keeps the show going where it was
     */
    public ShowFrameSource(Supplier<ShowSettings> settings, Supplier<Weather> weather, Supplier<Daylight> daylight,
            BooleanSupplier musicPlaying, IntSupplier minuteOfDay, ShowAnimator animator) {
        this.settings = settings;
        this.weather = weather;
        this.daylight = daylight;
        this.musicPlaying = musicPlaying;
        this.minuteOfDay = minuteOfDay;
        this.animator = animator;
    }

    public ShowFrame frameAt(long nowMillis) {
        ShowSettings now = settings.get();
        animator.setProgram(now.program());
        animator.setWeather(weather.get());
        animator.setDaylight(daylight.get());
        animator.setMusicPlaying(musicPlaying.getAsBoolean());
        animator.setNightRest(now.nightRest().contains(minuteOfDay.getAsInt()));
        return animator.frameAt(nowMillis);
    }
}
