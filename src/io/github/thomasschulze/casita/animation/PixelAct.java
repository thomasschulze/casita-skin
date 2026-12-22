// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/**
 * "Huh?": the house ducks, then turns into a pixel sprite step by step as it pops up tall, its eyes widening, gapes
 * with a round "O", looks left leaning after its eyes, right leaning the other way and down at itself, blinking twice, and turns
 * smooth again as the "O" closes into a smile.
 */
final class PixelAct implements Choreography {
    static final long DURATION_MS = 6200;
    /** When the house starts turning into pixels, and how long it takes to turn, either way. */
    static final long PIXELATE_AT_MS = 250, MORPH_MS = 600;
    /** When the mouth falls open into its "O". */
    static final long GAPE_AT_MS = 950;
    static final long LOOK_LEFT_AT_MS = 1400, LOOK_RIGHT_AT_MS = 2400, LOOK_DOWN_AT_MS = 3400;
    /** When it starts turning smooth again. */
    static final long SMOOTH_AT_MS = 4600;
    /** When the closing "O" turns into the smile. */
    static final long SMILE_AT_MS = 5150;
    /**
     * How far the house leans after its eyes, in degrees: mostly a bend, as a big lean is curved, and a little tilt, so
     * its floor's corners keep to the figure's room.
     */
    static final float BEND = 6, TILT = 1.5f;
    /** How much wider the eyes grow in the sprite. */
    static final float EYES_GROW = 0.2f;
    /** The blinks while it looks itself over, and how long each lasts. */
    private static final long[] BLINKS_AT_MS = {3800, 4050};
    private static final long BLINK_MS = 160;
    private static final float[] LOOK_X_AT = {1200, LOOK_LEFT_AT_MS, 2150, LOOK_RIGHT_AT_MS, 3150, LOOK_DOWN_AT_MS};
    private static final float[] LOOK_X = {0, -1, -1, 1, 1, 0};
    private static final float[] LOOK_Y_AT = {3150, LOOK_DOWN_AT_MS, 4250, 4500};
    private static final float[] LOOK_Y = {0, 0.8f, 0.8f, 0};
    /** The lean follows the eyes a little later, as the body follows the gaze (ADR 0019). */
    private static final float[] LEAN_AT = {1250, 1650, 2250, 2700, 3250, 3600};
    private static final float[] LEANS = LOOK_X;

    @Override public long durationMillis() { return DURATION_MS; }

    @Override public void shape(long ms, Pose.Builder pose) {
        float on = Easing.window(ms, DURATION_MS, 300, 900);
        float pixelation = Math.min(Easing.clamp01((ms - PIXELATE_AT_MS) / (float) MORPH_MS), 1 - Easing.clamp01((ms - SMOOTH_AT_MS) / (float) MORPH_MS));
        pose.pixelation(pixelation);

        // A duck before each change and a stretch through it, the first the bigger one.
        float squash = -0.09f * Easing.bump(ms / 300f) + 0.11f * Easing.bump((ms - PIXELATE_AT_MS) / 500f)
                - 0.06f * Easing.bump((ms - SMOOTH_AT_MS + 150) / 300f) + 0.06f * Easing.bump((ms - SMOOTH_AT_MS) / 500f);
        pose.squashOrStretch(squash);
        float lean = Easing.keyed(LEAN_AT, LEANS, ms);
        pose.tilt(pose.tilt() + TILT * lean);
        pose.bend(pose.bend() + BEND * lean);

        pose.look(Easing.mix(pose.lookX(), Easing.keyed(LOOK_X_AT, LOOK_X, ms), on),
                Easing.mix(pose.lookY(), Easing.keyed(LOOK_Y_AT, LOOK_Y, ms), on));
        // The eyes widen as the house turns into pixels, to a size that makes round pixel eyes.
        pose.eyeSize(pose.eyeSize() * (1 + EYES_GROW * pixelation));
        float gape = Easing.smooth((ms - GAPE_AT_MS) / 200f);
        float blink = 0;
        for (long at : BLINKS_AT_MS) blink = Math.max(blink, Easing.bump((ms - at) / (float) BLINK_MS));
        pose.eyeOpenness(pose.eyeOpenness() * (1 - blink));

        float open = gape * (1 - 0.8f * Easing.smooth((ms - SMILE_AT_MS + 400) / 400f));
        if (ms < SMILE_AT_MS && open > 0.1f) {
            pose.mouth(MouthShape.ROUND).mouthOpenness(open);
        } else if (ms >= SMILE_AT_MS) {
            pose.mouth(MouthShape.SMILE);
        }
        float happy = Easing.window(ms - SMILE_AT_MS, DURATION_MS - SMILE_AT_MS, 250, 450);
        pose.eyeSmile(Math.max(pose.eyeSmile(), 0.7f * happy));
    }
}
