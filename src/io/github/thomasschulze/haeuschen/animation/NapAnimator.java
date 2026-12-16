// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.haeuschen.animation;

import java.util.Random;

/**
 * Animates the screensaver: the house sleeps, dozes now and then and floats slowly across the screen. Pure Java and
 * deterministic for a given {@link Random}. It keeps state between frames, so ask it for frames in time order. Not
 * thread safe: call it from the drawing thread only.
 */
public final class NapAnimator {
    private final CasitaAnimator casita;
    private final NapSchedule schedule;
    private long startedAt = Long.MIN_VALUE;

    public NapAnimator(Random random) {
        casita = new CasitaAnimator(random);
        schedule = new NapSchedule(random);
    }

    /**
     * Whether the body moves: lean, stretch and breathing. It stays as set for every following frame until set again.
     * The house floats either way, because the float keeps it from burning into the screen. On by default.
     */
    public void setBodyMotionEnabled(boolean enabled) { casita.setBodyMotionEnabled(enabled); }

    /** The frame at {@code nowMillis}. Advances the animation to that moment. */
    public NapFrame frameAt(long nowMillis) {
        if (startedAt == Long.MIN_VALUE) startedAt = nowMillis;
        float seconds = Math.max(0, nowMillis - startedAt) / 1000f;
        Pose pose = casita.poseAt(nowMillis, schedule.phaseAt(nowMillis), 0, MouthDrive.VOICE_LEVEL);
        return new NapFrame(pose, DriftPath.xAt(seconds), DriftPath.yAt(seconds), seconds);
    }
}
