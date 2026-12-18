// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/**
 * While music plays, the house bops along between its acts: it rocks a little from side to side and bounces on
 * every beat, at the dance's tempo ({@link DanceBeat}). The bop fades in and out over about a second when the
 * music starts or stops, and gives way to an act as the act takes over, so nothing jumps. Not thread safe.
 */
final class MusicBop {
    /** How fast the bop comes and goes: this share of the way every 1/60 second, so about a second in all. */
    static final float RATE_PER_FRAME = 0.06f;
    /** How far the house rocks, in degrees, and how high it bounces, in house widths. */
    static final float ROCK_DEGREES = 3, BOUNCE_HOUSE_WIDTHS = 0.012f;

    private float groove;

    /** Moves the bop toward on while {@code musicPlaying}, toward off otherwise, {@code dtSeconds} later. */
    void follow(boolean musicPlaying, float dtSeconds) {
        groove = Easing.approach(groove, musicPlaying ? 1 : 0, RATE_PER_FRAME, Math.max(0, dtSeconds));
    }

    /** How much the house bops now, 0 to 1. */
    float groove() { return groove; }

    /**
     * Lays the bop over the pose at {@code seconds} of the show. {@code calm} is 1 while the house rests and falls to 0
     * while an act is in full swing; {@code asleep} while it sleeps or dozes, when it does not bop.
     */
    void shape(Pose.Builder pose, float seconds, float calm, boolean asleep) {
        float amount = groove * calm;
        if (asleep || amount < 0.001f) return;
        double beats = seconds * 1000.0 / DanceBeat.BEAT_MS;
        float rock = (float) Math.sin(Math.PI * beats);
        float bounce = Math.abs(rock);
        pose.tilt(pose.tilt() + ROCK_DEGREES * amount * rock);
        pose.offset(pose.offsetX(), pose.offsetY() - BOUNCE_HOUSE_WIDTHS * amount * bounce);
    }
}
