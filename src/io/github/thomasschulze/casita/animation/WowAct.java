// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/**
 * "Wow!": the house dips forward for an instant with its eyes narrowed, as if to take it in, then a quick gasp jerks it
 * back and up in a little hop, its top whipping back further than its floor, it stands tall with huge eyes and a round open mouth while glints burst out around the
 * roof, and settles back with a happy smile. The eyes and the stretch pop a little past their size as the gasp comes,
 * and settle back onto it.
 */
final class WowAct implements Choreography {
    static final long DURATION_MS = 3200;
    static final long GASP_AT_MS = 250;
    /** The forward dip that leads into the gasp, ending as the gasp begins. */
    static final long DIP_MS = 140;
    /** How long the amazement lasts from the gasp on. */
    static final long AMAZED_MS = 2000;
    /** How long the amazement takes to come in at the gasp, and to fade at its end. */
    private static final long AMAZED_IN_MS = 120, AMAZED_OUT_MS = 500;
    static final long SPARKLES_AT_MS = 300;
    static final long SPARKLES_MS = 1500;
    static final long SMILE_AT_MS = 2100;
    /** How much bigger the eyes grow at the height of it. */
    static final float EYES_GROW = 0.5f;
    /** How long the eyes and the stretch take to pop past their size and settle back onto it, from the gasp on. */
    static final long POP_MS = 220;

    @Override public long durationMillis() { return DURATION_MS; }

    @Override public void shape(long ms, Pose.Builder pose) {
        long sinceGasp = ms - GASP_AT_MS;
        float amazed = Easing.window(sinceGasp, AMAZED_MS, AMAZED_IN_MS, AMAZED_OUT_MS);
        // Not through window, which never passes 1: the pop overshoots, then fades as the amazement does.
        float pop = Easing.backOut(sinceGasp / (float) POP_MS) * Easing.smooth((AMAZED_MS - sinceGasp) / (float) AMAZED_OUT_MS);
        float jerk = Easing.bump(sinceGasp / 500f);
        float happy = Easing.window(ms - SMILE_AT_MS, DURATION_MS - SMILE_AT_MS, 300, 400);
        float dip = Easing.bump((ms - (GASP_AT_MS - DIP_MS)) / (float) DIP_MS);

        Hop.shape(sinceGasp, pose);
        pose.tilt(pose.tilt() + 3 * dip - 2 * jerk + Easing.settle(sinceGasp - AMAZED_MS + 300, 2, 0.32f, 700));
        pose.bend(pose.bend() + 2 * dip - 12 * jerk);
        pose.offset(pose.offsetX(), pose.offsetY() + 0.012f * dip);
        pose.squashOrStretch(0.07f * pop);
        pose.look(Easing.mix(pose.lookX(), 0, amazed), Easing.mix(pose.lookY(), -0.15f, amazed));
        pose.eyeSize(pose.eyeSize() * (1 + EYES_GROW * pop));
        pose.eyeOpenness(Easing.mix(pose.eyeOpenness() * (1 - 0.35f * dip), 1, amazed));
        if (amazed > 0.15f) {
            pose.mouth(MouthShape.OPEN).mouthOpenness(Math.max(0.35f, 0.85f * amazed)).mouthWidth(0.5f);
        } else if (happy > 0.05f) {
            pose.mouth(MouthShape.SMILE);
        }
        pose.eyeSmile(Math.max(pose.eyeSmile(), 0.75f * happy));
        pose.sparkles(Easing.window(ms - SPARKLES_AT_MS, SPARKLES_MS, 80, 600), Easing.clamp01((ms - SPARKLES_AT_MS) / (float) SPARKLES_MS));
    }
}
