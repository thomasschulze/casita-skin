// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.haeuschen.animation;

/** Hiccups: a few sudden little jumps, each with wide eyes, and a surprised small mouth between them. */
final class HiccupAct implements Act {
    static final long DURATION_MS = 4600;
    static final long[] HICCUPS_AT_MS = {600, 1700, 2500, 3600};
    static final long HICCUP_MS = 240;

    @Override public long durationMillis() { return DURATION_MS; }

    @Override public void shape(long ms, Pose.Builder pose) {
        float on = Easing.window(ms, DURATION_MS, 400, 600);
        float hic = 0;
        for (long at : HICCUPS_AT_MS) hic = Math.max(hic, Easing.bump((ms - at) / (float) HICCUP_MS));
        pose.offset(pose.offsetX(), pose.offsetY() - 0.08f * hic);
        pose.scale(pose.scaleX() * (1 - 0.03f * hic), pose.scaleY() * (1 + 0.07f * hic));
        pose.tilt(pose.tilt() + 3 * hic);
        pose.eyeSize(pose.eyeSize() * (1 + 0.3f * hic));
        if (hic > 0.1f) pose.eyeOpenness(1);
        pose.look(pose.lookX(), Easing.mix(pose.lookY(), -0.3f, on));
        if (on > 0.3f) pose.mouth(MouthShape.OPEN).mouthOpenness(0.15f + 0.4f * hic).mouthWidth(0.5f);
    }
}
