// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.haeuschen.animation;

/** Dances to a beat it hears in its head: sways and bounces on every beat, eyes happily shut, music notes rising. */
final class DanceAct implements Act {
    static final long BEAT_MS = 500;
    static final long DURATION_MS = 6000;

    @Override public long durationMillis() { return DURATION_MS; }

    @Override public void shape(long ms, Pose.Builder pose) {
        float on = Easing.window(ms, DURATION_MS, 600, 600);
        double beats = ms / (double) BEAT_MS;
        float sway = (float) Math.sin(Math.PI * beats);
        float bounce = Math.abs(sway);
        pose.tilt(pose.tilt() + 11 * on * sway);
        pose.offset(pose.offsetX() + 0.05f * on * sway, pose.offsetY() - 0.06f * on * bounce);
        pose.scale(pose.scaleX() * (1 + 0.03f * on * (1 - bounce)), pose.scaleY() * (1 - 0.04f * on * (1 - bounce)));
        pose.look(Easing.mix(pose.lookX(), 0.5f * sway, on), pose.lookY());
        if (on > 0.5f) pose.eyeOpenness(0).mouth(MouthShape.SMILE);
        pose.notes(on, ms / 1800f);
    }
}
