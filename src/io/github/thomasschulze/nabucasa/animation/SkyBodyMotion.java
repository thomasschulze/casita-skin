// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.nabucasa.animation;

/**
 * How the sun or the moon moves in one frame of the screensaver. Both sway very slowly all the time, and now and then,
 * every 30 seconds give or take 18, comes a moment of 4 seconds: the sun turns its rays to and fro while they
 * reach out and its glow swells, the moon rocks its crescent and swells a little. The moments are read off the
 * screensaver's clock (see {@link Beats}), so they need no state and look random but are the same every time.
 * Immutable.
 */
public final class SkyBodyMotion {
    /** Still: no swing and no flare, as frames built for a chosen moment have it. */
    public static final SkyBodyMotion REST = new SkyBodyMotion(0, 0);
    static final float SLOT_SECONDS = 30f;
    static final float JITTER_SECONDS = 18f;
    static final float MOMENT_SECONDS = 4f;
    /** The slow sway between moments, as a share of the full swing, and its period. */
    static final float DRIFT_SHARE = 0.15f;
    static final float DRIFT_SECONDS = 47f;
    /** The weakest moment's swing, as a share of the full swing; each moment's strength lies between it and 1. */
    static final float WEAKEST_MOMENT = 0.6f;
    /** The salts that give the moments' timing, direction and strength each a pattern of their own. */
    private static final int TIMING_SALT = 17, DIRECTION_SALT = 18, STRENGTH_SALT = 19;

    private final float swing;
    private final float flare;

    private SkyBodyMotion(float swing, float flare) {
        this.swing = swing;
        this.flare = flare;
    }

    /**
     * A motion of its own, such as for a preview.
     *
     * @param swing how far it turns or rocks, -1 (fully one way) to 1 (fully the other)
     * @param flare how strongly it flares, 0 (not at all) to 1: the sun's rays reach out and its glow swells, the
     *     moon swells
     */
    public static SkyBodyMotion of(float swing, float flare) {
        if (!(swing >= -1 && swing <= 1)) throw new IllegalArgumentException("swing must be -1 to 1, was " + swing);
        if (!(flare >= 0 && flare <= 1)) throw new IllegalArgumentException("flare must be 0 to 1, was " + flare);
        return new SkyBodyMotion(swing, flare);
    }

    /** The motion at {@code seconds} on the screensaver's clock. */
    static SkyBodyMotion at(float seconds) {
        float drift = DRIFT_SHARE * Easing.wave(seconds, DRIFT_SECONDS);
        float since = Beats.sinceBeat(seconds, SLOT_SECONDS, JITTER_SECONDS, TIMING_SALT);
        if (since < 0 || since >= MOMENT_SECONDS) return new SkyBodyMotion(drift, 0);
        int slot = Beats.slotAt(seconds, SLOT_SECONDS);
        float direction = Easing.noise(slot, DIRECTION_SALT) < 0.5f ? -1 : 1;
        float strength = Easing.mix(WEAKEST_MOMENT, 1, Easing.noise(slot, STRENGTH_SALT));
        float in = Easing.bump(since / MOMENT_SECONDS);
        // To and fro, starting and ending at rest, while the drift gives way to it.
        float rock = direction * strength * Easing.wave(since, MOMENT_SECONDS) * in;
        return new SkyBodyMotion(drift * (1 - in) + (1 - DRIFT_SHARE) * rock, strength * in);
    }

    /** How far it turns or rocks, -1 to 1. */
    public float swing() { return swing; }
    /** How strongly it flares, 0 to 1: the sun's rays reach out and its glow swells, the moon swells. */
    public float flare() { return flare; }

    @Override public boolean equals(Object other) {
        if (!(other instanceof SkyBodyMotion)) return false;
        SkyBodyMotion that = (SkyBodyMotion) other;
        return Float.compare(swing, that.swing) == 0 && Float.compare(flare, that.flare) == 0;
    }

    @Override public int hashCode() { return 31 * Float.hashCode(swing) + Float.hashCode(flare); }

    @Override public String toString() { return "SkyBodyMotion(" + swing + ", " + flare + ")"; }
}
