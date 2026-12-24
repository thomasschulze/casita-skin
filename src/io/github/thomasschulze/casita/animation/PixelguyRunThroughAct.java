// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

import static io.github.thomasschulze.casita.animation.PixelguyRoute.run;

/**
 * Pixelguy runs through the scene from the left to the right. The house suspects nothing until he is in view: it starts
 * with a little "oh", its eyes and then its body turn with him as he runs past, and it looks after him, blinking, once he is gone.
 */
final class PixelguyRunThroughAct implements Choreography {
    static final PixelguyRoute ROUTE = new PixelguyRoute(run(-PixelguyRoute.OFF, PixelguyRoute.OFF));

    /** When the house sees him: he comes into view on a landscape screen. */
    static final long NOTICES_AT_MS = 800;
    static final long GONE_AT_MS = ROUTE.length();
    static final long DURATION_MS = GONE_AT_MS + 1650;
    /** How long the body takes to swing across after him; it is upright {@link PixelguyWatch#BODY_BEHIND_MS} after he has passed the middle. */
    private static final float SWING_MS = 1200;
    /** When it blinks after him, and for how long each time. */
    private static final long[] BLINKS_AT_MS = {GONE_AT_MS + 100, GONE_AT_MS + 350};
    private static final long BLINK_MS = 200;

    @Override public long durationMillis() { return DURATION_MS; }

    @Override public Pixelguy pixelguyAt(long ms) { return ROUTE.at(ms); }

    @Override public void shape(long ms, Pose.Builder pose) {
        long seen = ms - NOTICES_AT_MS;
        if (seen <= 0) return;
        float on = Easing.window(ms, DURATION_MS, 500, 700);
        float noticed = Easing.smooth(seen / 160f) * on;
        float bodyNoticed = Easing.smooth((seen - PixelguyWatch.BODY_BEHIND_MS) / 250f) * on;
        float startled = PixelguyWatch.startled(seen);
        // Once he is gone it keeps looking and bending to where he went until the act lets go.
        PixelguyWatch.lookAt(pose, ROUTE.lastSeenAt(ms), noticed);
        // He is too fast for the body to turn as the eyes do without starting and stopping hard, so it eases across.
        float side = 2 * Easing.smooth((ms - GONE_AT_MS / 2 - PixelguyWatch.BODY_BEHIND_MS) / SWING_MS + 0.5f) - 1;
        PixelguyWatch.leanToward(pose, side * bodyNoticed);
        pose.brows(noticed).browLift(startled);
        pose.eyeSize(pose.eyeSize() * (1 + 0.15f * startled));
        if (startled > 0.3f) pose.mouth(MouthShape.ROUND).mouthOpenness(0.3f + 0.3f * startled);
        pose.eyeOpenness(pose.eyeOpenness() * (1 - Easing.bumps(ms, BLINKS_AT_MS, BLINK_MS)));
        // Tall enough to keep its widened eyes clear of his head as he runs past below them.
        pose.squashOrStretch(0.06f * startled);
    }
}
