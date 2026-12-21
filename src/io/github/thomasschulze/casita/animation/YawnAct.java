// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/**
 * A big yawn: stretches tall, arching over to the left, with the eyes shut and the mouth wide and round, then shakes off
 * the sleepiness.
 */
final class YawnAct implements Choreography {
    static final long DURATION_MS = 4200;
    static final long STRETCH_UNTIL_MS = 3400;

    @Override public long durationMillis() { return DURATION_MS; }

    @Override public boolean playsDuringNightRest() { return true; }

    @Override public void shape(long ms, Pose.Builder pose) {
        float stretch = Easing.window(ms, STRETCH_UNTIL_MS, 1400, 800);
        float shake = Easing.settle(ms - STRETCH_UNTIL_MS, 3, 0.2f, 800);
        pose.tilt(pose.tilt() - 1.5f * stretch + shake);
        pose.bend(pose.bend() - 8 * stretch);
        pose.squashOrStretch(0.08f * stretch);
        pose.look(pose.lookX(), Easing.mix(pose.lookY(), -0.4f, stretch));
        if (stretch > 0.1f) {
            pose.eyeOpenness(Math.min(pose.eyeOpenness(), 1 - stretch));
            pose.mouth(MouthShape.OPEN).mouthOpenness(stretch).mouthWidth(0.72f);
        }
    }
}
