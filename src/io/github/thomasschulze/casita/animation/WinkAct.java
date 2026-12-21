// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/** Looks straight at you, winks with one eye, leans in a little and sends a few hearts up. */
final class WinkAct implements Choreography {
    static final long DURATION_MS = 3200;
    static final long WINK_AT_MS = 700;
    static final long WINK_HOLD_MS = 900;

    @Override public long durationMillis() { return DURATION_MS; }

    @Override public void shape(long ms, Pose.Builder pose) {
        float on = Easing.window(ms, DURATION_MS, 500, 600);
        float wink = Math.min(Easing.smooth((ms - WINK_AT_MS) / 220f), 1 - Easing.smooth((ms - WINK_AT_MS - WINK_HOLD_MS) / 260f));
        pose.tilt(pose.tilt() + 5 * on);
        pose.look(Easing.mix(pose.lookX(), 0, on), Easing.mix(pose.lookY(), 0, on));
        pose.eyeSize(pose.eyeSize() * (1 + 0.06f * on));
        pose.wink(wink);
        pose.mouth(MouthShape.SMILE);
        pose.hearts(Easing.window(ms, DURATION_MS, WINK_AT_MS + 200, 700), (ms - WINK_AT_MS) / 1600f);
    }
}
