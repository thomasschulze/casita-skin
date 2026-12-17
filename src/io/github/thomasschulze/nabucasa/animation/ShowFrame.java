// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.nabucasa.animation;

import java.util.Optional;

/**
 * One frame of the screensaver: the act playing, the house's pose, its sway, the sky by day or at night with the
 * motion of its sun or moon and its shooting star, and the weather with its lightning. Immutable; {@link ShowAnimator}
 * makes them, and {@link Builder} makes one for a chosen moment.
 */
public final class ShowFrame {
    /** The shooting star's progress in a frame without one. */
    public static final float NO_SHOOTING_STAR = -1;

    private final Trick trick;
    private final Pose pose;
    private final float sway;
    private final float shootingStar;
    private final SkyBodyMotion skyBodyMotion;
    private final float seconds;
    private final Weather weather;
    private final Daylight daylight;
    private final float lightningFlash;
    private final int lightningStrike;

    private ShowFrame(Builder b) {
        trick = b.trick;
        pose = b.pose;
        sway = b.sway;
        shootingStar = b.shootingStar;
        skyBodyMotion = b.skyBodyMotion;
        seconds = b.seconds;
        weather = b.weather;
        daylight = b.daylight;
        lightningFlash = b.lightningFlash;
        lightningStrike = b.lightningStrike;
    }

    /** The act playing, or empty while the house rests between acts. */
    public Optional<Trick> trick() { return Optional.ofNullable(trick); }
    public Pose pose() { return pose; }
    /** Where the whole house sways to, -1 (left) to 1 (right), so it does not burn into the screen. */
    public float sway() { return sway; }
    /** Whether a shooting star crosses the sky in this frame. */
    public boolean hasShootingStar() { return shootingStar >= 0; }
    /** How far the shooting star has crossed the sky, 0 to 1; {@link #NO_SHOOTING_STAR} without one. */
    public float shootingStarProgress() { return shootingStar; }
    /** How the sun by day, or the moon at night, moves in this frame. */
    public SkyBodyMotion skyBodyMotion() { return skyBodyMotion; }
    /** Seconds since the screensaver's animation started, for the sky's slow motion and the stars' twinkle. */
    public float seconds() { return seconds; }
    /** The weather the sky shows. */
    public Weather weather() { return weather; }
    /** Whether the sky is the day's or the night's. */
    public Daylight daylight() { return daylight; }
    /** How brightly lightning lights the sky in this frame, 0 (none) to 1. */
    public float lightningFlash() { return lightningFlash; }
    /** Which strike of lightning the flash belongs to, so each strike can be drawn a bolt of its own. */
    public int lightningStrike() { return lightningStrike; }

    /**
     * Builds a {@link ShowFrame}. Starts with no act, no sway, no shooting star, the sun or moon at rest, at 0 seconds
     * and with no weather at night; the pose is required. {@link #build()} refuses values out of range.
     */
    public static final class Builder {
        private Trick trick;
        private Pose pose;
        private float sway;
        private float shootingStar = NO_SHOOTING_STAR;
        private SkyBodyMotion skyBodyMotion = SkyBodyMotion.REST;
        private float seconds;
        private Weather weather = Weather.UNKNOWN;
        private Daylight daylight = Daylight.NIGHT;
        private float lightningFlash;
        private int lightningStrike;

        /** The act playing; null while the house rests. */
        public Builder trick(Trick trick) { this.trick = trick; return this; }
        public Builder pose(Pose pose) { this.pose = pose; return this; }
        /** Where the whole house sways to, -1 (left) to 1 (right). */
        public Builder sway(float sway) { this.sway = sway; return this; }
        /** How far a shooting star has crossed the sky, 0 to 1, or {@link #NO_SHOOTING_STAR}. */
        public Builder shootingStar(float progress) { this.shootingStar = progress; return this; }
        /** How the sun or the moon moves. */
        public Builder skyBodyMotion(SkyBodyMotion motion) { this.skyBodyMotion = motion; return this; }
        /** Seconds since the animation started, 0 or more. */
        public Builder seconds(float seconds) { this.seconds = seconds; return this; }
        public Builder weather(Weather weather) { this.weather = weather; return this; }
        public Builder daylight(Daylight daylight) { this.daylight = daylight; return this; }
        /** A flash of lightning, 0 (none) to 1, and the strike it belongs to. */
        public Builder lightning(float flash, int strike) { this.lightningFlash = flash; this.lightningStrike = strike; return this; }

        public ShowFrame build() {
            if (pose == null) throw new IllegalArgumentException("pose is required");
            if (weather == null) throw new IllegalArgumentException("weather is required");
            if (daylight == null) throw new IllegalArgumentException("daylight is required");
            if (skyBodyMotion == null) throw new IllegalArgumentException("skyBodyMotion is required");
            if (!(sway >= -1 && sway <= 1)) throw new IllegalArgumentException("sway must be -1 to 1, was " + sway);
            if (shootingStar != NO_SHOOTING_STAR && !(shootingStar >= 0 && shootingStar <= 1)) {
                throw new IllegalArgumentException("shootingStar must be 0 to 1 or NO_SHOOTING_STAR, was " + shootingStar);
            }
            if (!(seconds >= 0)) throw new IllegalArgumentException("seconds must not be negative, was " + seconds);
            if (!(lightningFlash >= 0 && lightningFlash <= 1)) throw new IllegalArgumentException("lightning must be 0 to 1, was " + lightningFlash);
            return new ShowFrame(this);
        }
    }
}
