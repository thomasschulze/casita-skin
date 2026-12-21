// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/**
 * Happy about the sun or the snow: grins with its eyes squeezed shut for joy and hops twice; in snow its eyes follow the
 * flakes (see {@link WeatherOverlay}). Plays only in weather that makes the house happy.
 */
final class HappyAct implements Choreography {
    static final long DURATION_MS = 6500;
    /** How long the joy takes to come and to go; it goes as fast as the house dozes off, should its night begin. */
    static final long IN_MS = 800, OUT_MS = NightRest.DOZE_MS;
    static final long FIRST_HOP_AT_MS = 1200, SECOND_HOP_AT_MS = 3800;

    @Override public long durationMillis() { return DURATION_MS; }

    @Override public Mood mood() { return Mood.HAPPY; }

    @Override public void shape(long ms, Pose.Builder pose) {
        float joy = joyAt(ms);
        if (Mood.turnsMouth(pose, joy)) pose.mouth(MouthShape.OPEN).mouthOpenness(0.45f).mouthWidth(1.08f);
        pose.eyeSmile(joy);
        Hop.shape(ms - FIRST_HOP_AT_MS, pose);
        Hop.shape(ms - SECOND_HOP_AT_MS, pose);
    }

    @Override public float flakeGazeAt(long ms) { return joyAt(ms); }

    private static float joyAt(long ms) { return Easing.window(ms, DURATION_MS, IN_MS, OUT_MS); }
}
