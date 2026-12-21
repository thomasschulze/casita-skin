// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/**
 * Shy, on long lashes: turns aside as its lids fall, opens them twice to look back at you, flutters them, looks down and
 * away, glances back once more and straightens up. The body holds still while the eyes play. The timing of the slow
 * lash bat was measured in a film of 1928, see docs/research/minnie-mouse-gestures.md.
 */
final class MiniCasitaAct implements Choreography {
    private static final long DURATION_MS = 6200;
    /** The turn aside, with which the lids fall and the lashes grow, and the way back up, with which they go. */
    private static final long TURN_AT_MS = 500, TURN_MS = 300, TURNED_AT_MS = TURN_AT_MS + TURN_MS, BACK_MS = 800;
    /** The quick blinks at the end of the lash bat, one starting every {@link #FLUTTER_EVERY_MS}. */
    private static final long FLUTTER_AT_MS = 3630, FLUTTER_EVERY_MS = 290, FLUTTER_END_MS = FLUTTER_AT_MS + 3 * FLUTTER_EVERY_MS;
    /** How long the lids take to go back to the house once the eyes have played: before it could doze off (see {@link NightRest}). */
    private static final long LIDS_BACK_MS = 200;
    private static final float BEND = 8, TILT = 2;

    /** The two slow bats of the lids. */
    private static final float[] LIDS_AT = {TURN_AT_MS, TURNED_AT_MS, 1130, 1360, 1780, 1930, 2680, 2930};
    private static final float[] LIDS = {1, 0, 0, 1, 1, 0, 0, 1};
    /** Down and away with the turn, back at you behind the shut lids, down and away again, and one glance back. */
    private static final float[] LOOK_AT = {TURN_AT_MS, TURNED_AT_MS, 1130, 1360, 4500, 4750, 5200, 5280};
    private static final float[] LOOK_X = {0, 0.6f, 0.6f, -0.5f, -0.5f, 0.6f, 0.6f, -0.4f};
    private static final float[] LOOK_Y = {0, 0.6f, 0.6f, 0, 0, 0.7f, 0.7f, 0};

    @Override public long durationMillis() { return DURATION_MS; }

    @Override public void shape(long ms, Pose.Builder pose) {
        float on = Easing.window(ms, DURATION_MS, 300, 600);
        float turned = Easing.window(ms - TURN_AT_MS, DURATION_MS - TURN_AT_MS, TURN_MS, BACK_MS);
        float ownsLids = Easing.window(ms - TURN_AT_MS, FLUTTER_END_MS + LIDS_BACK_MS - TURN_AT_MS, TURN_MS, LIDS_BACK_MS);

        // In place of the idle sway, not on top of it, so the body rests.
        pose.bend(Easing.mix(pose.bend(), BEND, turned));
        pose.tilt(pose.tilt() + TILT * turned);
        pose.lashes(turned);
        pose.eyeOpenness(Easing.mix(pose.eyeOpenness(), 1, ownsLids) * Easing.keyed(LIDS_AT, LIDS, ms) * flutter(ms));
        pose.look(Easing.mix(pose.lookX(), Easing.keyed(LOOK_AT, LOOK_X, ms), on), Easing.mix(pose.lookY(), Easing.keyed(LOOK_AT, LOOK_Y, ms), on));
        if (on >= 0.5f) pose.mouth(MouthShape.SOFT_SMILE);
    }

    /** How open the quick blinks leave the eyes, 0 to 1: blinks like the house's own, but three in a row. */
    private static float flutter(long ms) {
        if (ms < FLUTTER_AT_MS || ms >= FLUTTER_END_MS) return 1;
        return Blinker.shape((ms - FLUTTER_AT_MS) % FLUTTER_EVERY_MS);
    }
}
