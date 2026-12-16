// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.haeuschen.animation;

/** A big yawn: stretches tall with the eyes shut and the mouth wide and round, then shakes off the sleepiness. */
final class YawnAct implements Act {
    static final long DURATION_MS = 4200;
    static final long STRETCH_UNTIL_MS = 3400;

    @Override public long durationMillis() { return DURATION_MS; }

    @Override public void shape(long ms, Pose.Builder pose) {
        float stretch = Easing.window(ms, STRETCH_UNTIL_MS, 1400, 800);
        long after = ms - STRETCH_UNTIL_MS;
        float shake = after > 0 ? 3 * Easing.wave(after / 1000f, 0.2f) * (1 - Easing.smooth(after / 800f)) : 0;
        pose.tilt(pose.tilt() - 4 * stretch + shake);
        pose.scale(pose.scaleX() * (1 - 0.035f * stretch), pose.scaleY() * (1 + 0.09f * stretch));
        pose.look(pose.lookX(), Easing.mix(pose.lookY(), -0.4f, stretch));
        if (stretch > 0.1f) {
            pose.eyeOpenness(Math.min(pose.eyeOpenness(), 1 - stretch));
            pose.mouth(MouthShape.OPEN).mouthOpenness(stretch).mouthWidth(0.72f);
        }
    }
}
