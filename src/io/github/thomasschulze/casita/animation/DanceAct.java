// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/** Dances to a beat it hears in its head: sways, hips first, and bounces on every beat, eyes happily shut, music notes rising. */
final class DanceAct implements Act {
    static final long DURATION_MS = 6000;

    @Override public long durationMillis() { return DURATION_MS; }

    /** A dance, so it takes turns with the other dances while music plays. */
    @Override public MusicRole musicRole() { return MusicRole.DANCE; }

    @Override public void shape(long ms, Pose.Builder pose) {
        float on = Easing.window(ms, DURATION_MS, 600, 600);
        double beats = ms / (double) DanceBeat.BEAT_MS;
        float sway = (float) Math.sin(Math.PI * beats);
        float bounce = Math.abs(sway);
        DanceMove.sway(pose, on * sway, 4, 9, on * (float) Math.cos(Math.PI * beats), 14);
        pose.offset(pose.offsetX() + 0.05f * on * sway, pose.offsetY() - 0.06f * on * bounce);
        pose.squashOrStretch(-0.04f * on * (1 - bounce));
        pose.look(Easing.mix(pose.lookX(), 0.5f * sway, on), pose.lookY());
        if (on > DanceMove.FACE_FROM_STRENGTH) pose.eyeOpenness(0).mouth(MouthShape.SMILE);
        pose.notes(on, ms / (float) DanceBeat.NOTES_CYCLE_MS);
    }
}
