// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.screensaver;

import io.github.thomasschulze.casita.animation.MoonPhase;
import io.github.thomasschulze.casita.animation.ShowAnimator;
import io.github.thomasschulze.casita.animation.ShowFrame;
import java.util.function.IntSupplier;
import java.util.function.Supplier;

/**
 * Feeds the screensaver's settings, the weather, where the sun stands, the moon's phase, the time of year, whether music
 * plays and whether it is the night rest into its animator and hands out the frame to draw, so changes apply at once. It outlives the
 * views, which KS builds anew each time the screensaver shows, so the show goes on where it was. Main thread only.
 */
public final class ShowFrameSource {
    private final Supplier<ShowSettings> settings;
    private final Surroundings surroundings;
    private final IntSupplier minuteOfDay;
    private final ShowAnimator animator;

    /**
     * @param settings the screensaver's settings, read every frame, so a change applies at once
     * @param surroundings the weather to show, where the sun stands, the moon's phase, the time of year and whether music plays, read every frame
     * @param minuteOfDay the time of day for the night rest, in minutes since local midnight, such as a {@link DeviceClock}
     * @param animator the show's animation, which outlives the views and keeps the show going where it was
     */
    public ShowFrameSource(Supplier<ShowSettings> settings, Surroundings surroundings, IntSupplier minuteOfDay, ShowAnimator animator) {
        this.settings = settings;
        this.surroundings = surroundings;
        this.minuteOfDay = minuteOfDay;
        this.animator = animator;
    }

    /** The frame at {@code uptimeMillis}, a monotonic clock in milliseconds, not the wall clock (see {@link ShowAnimator#frameAt}). */
    public ShowFrame frameAt(long uptimeMillis) {
        ShowSettings now = settings.get();
        animator.setProgram(now.program());
        animator.setWeather(surroundings.weather());
        animator.setSun(surroundings.sun());
        MoonPhase moon = surroundings.moon();
        animator.setMoon(now.southernHemisphere() ? moon.fromSouth() : moon);
        animator.setTimeOfYear(surroundings.timeOfYear(now.southernHemisphere()));
        animator.setMusicPlaying(surroundings.musicPlaying());
        animator.setNightRest(now.nightRest().contains(minuteOfDay.getAsInt()));
        return animator.frameAt(uptimeMillis);
    }
}
