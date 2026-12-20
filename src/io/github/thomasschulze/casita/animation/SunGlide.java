// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/**
 * Lets the sun that lights the screensaver and the voice skin glide to where it should stand instead of jumping there:
 * when Home Assistant's first reading replaces the guess by the clock, or a setting changes the sun entity, the sun
 * rises or sets within a few seconds. The real course of the sun, a quarter of a degree a minute, it follows without visible lag. Not thread
 * safe: the drawing thread only.
 */
public final class SunGlide {
    /** How long the sun takes to cover about two thirds of the way to its target, in seconds. */
    static final float TIME_CONSTANT_SECONDS = 1f;

    private SunPosition shown = SunPosition.TYPICAL_NIGHT;

    /** Stands the sun at {@code target} at once, as when the show (re)starts or the voice skin comes up. */
    public void reset(SunPosition target) { shown = target; }

    /** Moves the sun toward {@code target} for {@code dtSeconds} and returns where it stands now; its course follows the target at once. */
    public SunPosition follow(SunPosition target, float dtSeconds) {
        float keep = (float) Math.exp(-Math.max(0, dtSeconds) / TIME_CONSTANT_SECONDS);
        float elevation = Easing.approachKeeping(shown.elevation(), target.elevation(), keep);
        shown = elevation == target.elevation() && shown.isRising() == target.isRising() ? target : target.atElevation(elevation);
        return shown;
    }
}
