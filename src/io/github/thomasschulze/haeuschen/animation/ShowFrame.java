// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.haeuschen.animation;

import java.util.Optional;

/**
 * One frame of the screensaver: the act playing, the house's pose, its sway, the sky's shooting star and the weather
 * with its lightning. Immutable.
 */
public final class ShowFrame {
    private final Trick trick;
    private final Pose pose;
    private final float sway;
    private final float shootingStar;
    private final float seconds;
    private final Weather weather;
    private final float lightning;

    /**
     * A frame, as {@link ShowAnimator} makes them; also for drawing a chosen moment.
     *
     * @param trick the act playing, or null while the house rests
     * @param sway where the whole house sways to, -1 (left) to 1 (right), so it does not burn into the screen
     * @param shootingStar how far a shooting star has crossed the sky, 0 to 1, or negative for none
     * @param seconds seconds since the screensaver's animation started, 0 or more
     */
    public ShowFrame(Trick trick, Pose pose, float sway, float shootingStar, float seconds) {
        this(trick, pose, sway, shootingStar, seconds, Weather.UNKNOWN, 0);
    }

    /**
     * A frame with weather.
     *
     * @param weather the weather the sky shows; {@link Weather#UNKNOWN} for the plain night sky
     * @param lightning how bright a flash of lightning lights the sky, 0 (none) to 1
     */
    public ShowFrame(Trick trick, Pose pose, float sway, float shootingStar, float seconds, Weather weather, float lightning) {
        if (pose == null) throw new IllegalArgumentException("pose is required");
        if (weather == null) throw new IllegalArgumentException("weather is required");
        if (!(lightning >= 0 && lightning <= 1)) throw new IllegalArgumentException("lightning must be 0 to 1, was " + lightning);
        if (!(sway >= -1 && sway <= 1)) throw new IllegalArgumentException("sway must be -1 to 1, was " + sway);
        if (!(shootingStar <= 1)) throw new IllegalArgumentException("shootingStar must be at most 1, was " + shootingStar);
        if (!(seconds >= 0)) throw new IllegalArgumentException("seconds must not be negative, was " + seconds);
        this.trick = trick;
        this.pose = pose;
        this.sway = sway;
        this.shootingStar = shootingStar;
        this.seconds = seconds;
        this.weather = weather;
        this.lightning = lightning;
    }

    /** The act playing, or empty while the house rests between acts. */
    public Optional<Trick> trick() { return Optional.ofNullable(trick); }
    public Pose pose() { return pose; }
    /** Where the whole house sways to, -1 (left) to 1 (right). */
    public float sway() { return sway; }
    /** Whether a shooting star crosses the sky in this frame. */
    public boolean hasShootingStar() { return shootingStar >= 0; }
    /** How far the shooting star has crossed the sky, 0 to 1. Only meaningful with {@link #hasShootingStar()}. */
    public float shootingStar() { return shootingStar; }
    /** Seconds since the screensaver's animation started, for the sky's slow motion and the stars' twinkle. */
    public float seconds() { return seconds; }
    /** The weather the sky shows. */
    public Weather weather() { return weather; }
    /** How brightly lightning lights the sky in this frame, 0 (none) to 1. */
    public float lightning() { return lightning; }
}
