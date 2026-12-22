// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/**
 * Glances left and right to see that nobody is watching, crouches with its eyes squeezed shut and, pop, grows a novelty
 * disguise, glasses, nose, bushy eyebrows and moustache, stretching tall as it springs on a little past its size. Then
 * it leans in smugly, waggles its eyebrows twice and looks about this way and that, until the disguise pops off again
 * and it smiles.
 */
final class ZakCasitaAct implements Choreography {
    static final long DURATION_MS = 5800;
    /** When it crouches for the pop, and when the disguise pops on, taking this long to spring past its size and settle. */
    static final long CROUCH_AT_MS = 1000, POP_AT_MS = 1350, POP_MS = 300;
    /** When each waggle of the eyebrows starts, and how long it takes to raise them and let them down. */
    static final long[] WAGGLES_AT_MS = {2100, 2420};
    static final long WAGGLE_MS = 300;
    /** When the disguise pops off, and how long it takes to swell a little and shrink to nothing. */
    static final long OFF_AT_MS = 4700, OFF_MS = 250;
    /** How long after the pop the eyes open again, behind lenses grown over them. */
    private static final long EYES_OPEN_AFTER_MS = 120;
    /** When it smiles, once the disguise is gone. */
    static final long SMILE_AT_MS = 4950;

    /** Its glance left, then right, before it disguises itself. */
    private static final float[] GLANCE_AT = {150, 260, 560, 640, 900, 1000}, GLANCE = {0, -0.85f, -0.85f, 0.85f, 0.85f, 0};
    /** Its smug lean, then its look about, this way and that, in degrees of bend. */
    private static final float[] BEND_AT = {1500, 1800, 2800, 3150, 3550, 3900, 4300, 4600}, BEND = {0, 7, 7, -7, -7, 7, 7, 0};
    /** How far it crouches for the pop, and how far it stretches as the disguise springs on. */
    private static final float CROUCH = 0.1f, STRETCH = 0.14f;

    @Override public long durationMillis() { return DURATION_MS; }

    @Override public void shape(long ms, Pose.Builder pose) {
        long sincePop = ms - POP_AT_MS, sinceOff = ms - OFF_AT_MS;
        float glance = Easing.keyed(GLANCE_AT, GLANCE, ms);
        float crouch = Easing.smooth((ms - CROUCH_AT_MS) / 250f) * (1 - Easing.smooth(sincePop / 60f));
        // The eyes stay shut until the lenses have grown over them, and shut again while the lenses shrink away.
        float shut = Math.max(Easing.smooth((ms - CROUCH_AT_MS - 50) / 120f) * (1 - Easing.smooth((sincePop - EYES_OPEN_AFTER_MS) / 80f)),
                Easing.bump((sinceOff + 60) / (float) (OFF_MS + 180)));
        float stretch = Easing.bump(sincePop / 350f);
        // On with an overshoot past its size, off with a little swell before it shrinks away: the same curve run backward.
        float size = sinceOff < 0 ? Easing.backOut(sincePop / (float) POP_MS) : Easing.backOut(1 - sinceOff / (float) OFF_MS);
        float masked = Easing.smooth(sincePop / 80f) * (1 - Easing.smooth(sinceOff / (float) OFF_MS));
        float brows = 0;
        for (long at : WAGGLES_AT_MS) brows = Math.max(brows, Easing.bump((ms - at) / (float) WAGGLE_MS));
        float bend = Easing.keyed(BEND_AT, BEND, ms);
        float off = Easing.bump(sinceOff / 300f);
        float happy = Easing.window(ms - SMILE_AT_MS, DURATION_MS - SMILE_AT_MS, 250, 400);

        pose.tilt(pose.tilt() + 1.5f * glance + 0.3f * bend + Easing.settle(sincePop - 200, 1.5f, 0.3f, 600));
        pose.bend(pose.bend() + bend);
        pose.offset(pose.offsetX(), pose.offsetY() - 0.03f * stretch - 0.012f * brows);
        pose.squashOrStretch(-CROUCH * crouch + STRETCH * stretch - 0.06f * off);
        pose.look(Easing.mix(pose.lookX(), glance, Easing.window(ms, CROUCH_AT_MS, 150, 100)) * (1 - masked), pose.lookY() * (1 - masked));
        pose.eyeOpenness(Easing.mix(pose.eyeOpenness(), 0.05f, shut));
        if (shut > 0.3f && sinceOff < 0) pose.mouth(MouthShape.HMM);
        else if (masked > 0 || happy > 0.05f) pose.mouth(MouthShape.SMILE);
        pose.eyeSmile(Math.max(pose.eyeSmile(), 0.8f * happy));
        pose.disguise(Disguise.of(Math.max(0, size), masked > 0 ? brows : 0));
    }
}
