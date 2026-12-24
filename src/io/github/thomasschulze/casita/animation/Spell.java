// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

import static io.github.thomasschulze.casita.animation.PixelguyRoute.CELL;

/**
 * The spell Pixelguy casts on the house, facing it from its right, as the sparks that show it: they trail both his hands
 * as he sweeps them round, gather in a ball between them as he coils, stream across to the house as he thrusts them ahead
 * and burst all over its front. Each spark follows from the clock alone. Like him the spell belongs to the scene, not to
 * the house. In house widths, up from the floor and to the right of the house's middle. Immutable.
 */
public final class Spell {
    /** No spell at all. */
    public static final Spell NONE = new Spell(false, 0, 0);
    /** How many colors the sparks have. */
    public static final int HUES = 6;

    /** How long he sweeps his arms and how long he coils, in milliseconds; then he thrusts his hands at the house. */
    static final long SWEEP_MS = 900, COIL_MS = 220, THRUSTS_AT_MS = SWEEP_MS + COIL_MS;
    /** How long a spark flies, and when the first ones hit. */
    private static final long FLIGHT_MS = 380;
    static final long HITS_AT_MS = THRUSTS_AT_MS + FLIGHT_MS;

    /**
     * The way his hands go round his shoulder, from picture to picture of the sweep and on to the coil, in degrees, 0 toward
     * the house and 90 up: the far hand forward over his head, the near one back over it. In cells from his hip and the floor.
     */
    private static final float[] FAR_HAND = {-42, -16, 18, 59, 83, 126, 173, 211, 225}, NEAR_HAND = {-82, -139, -183, -224, -247, -331, -373, -419, -465};
    private static final float SHOULDER_X = 1, SHOULDER_UP = 61, ARM = 31;
    /** The trails: how often each hand leaves a spark, and how long that glows. */
    private static final long TRAIL_EVERY_MS = 22, TRAIL_MS = 450;
    /** The ball between his hands behind his hip: its sparks, one after another, how long they come in from around, where and how wide it is. */
    private static final int BALL = 36;
    private static final long BALL_EVERY_MS = 3, BALL_IN_MS = 100;
    private static final float BALL_X = -18, BALL_UP = 35, BALL_RADIUS = 11, DRAWN_FROM = 34;
    /** The stream: a volley from the ball, then a steady flow while he holds his hands out. */
    private static final int VOLLEY = 16, SHOTS = VOLLEY + 38;
    private static final long VOLLEY_EVERY_MS = 5, SHOT_EVERY_MS = 20, BURST_MS = 260;
    private static final float HANDS_X = 42, LOW_HAND_UP = 46, HIGH_HAND_UP = 58;
    /** Where on the house the sparks burst, in cells from its middle and up from the floor: from its near side to the far one, clear of its eyes and mouth. */
    private static final int[][] BURSTS = {{114, 74}, {116, 104}, {102, 138}, {88, 44}, {62, 164}, {50, 34}, {32, 188}, {12, 208}, {2, 140}, {6, 26},
        {-30, 182}, {-34, 38}, {-62, 160}, {-90, 52}, {-100, 136}, {-114, 98}};
    /** When all is over. */
    static final long LENGTH_MS = bornAt(SHOTS - 1) + FLIGHT_MS + BURST_MS;

    private final boolean showing;
    private final float x;
    private final long ms;

    private Spell(boolean showing, float x, long ms) {
        this.showing = showing;
        this.x = x;
        this.ms = ms;
    }

    /** The spell {@code ms} after Pixelguy, his hip {@code x} right of the house's middle, begins to sweep his arms; {@link #NONE} before and after it. */
    static Spell of(float x, long ms) {
        return ms < 0 || ms >= LENGTH_MS ? NONE : new Spell(true, x, ms);
    }

    /** Takes a square spark: its middle in house widths, how many of Pixelguy's cells it is wide, and which color it has, 0 to {@link #HUES} - 1. */
    public interface Sparks {
        void spark(float x, float up, int cells, int hue);
    }

    /** Whether there is a spell to draw. */
    public boolean showing() { return showing; }

    /** Hands each spark to {@code sparks}, the ones in front last. */
    public void each(Sparks sparks) {
        if (!showing) return;
        trails(sparks);
        ball(sparks);
        stream(sparks);
    }

    private void trails(Sparks sparks) {
        int first = (int) Math.max(0, (ms - TRAIL_MS) / TRAIL_EVERY_MS), last = (int) (Math.min(ms, SWEEP_MS - 1) / TRAIL_EVERY_MS);
        for (int i = first; i <= last; i++) {
            float age = (ms - i * TRAIL_EVERY_MS) / (float) TRAIL_MS;
            if (age >= 1) continue;
            for (int hand = 0; hand < 2; hand++) {
                int n = 2 * i + hand;
                double at = Math.toRadians(handAt(hand == 0 ? FAR_HAND : NEAR_HAND, i * TRAIL_EVERY_MS));
                float reach = ARM + 8 * (Easing.noise(n, Salt.SPELL_TRAIL) - 0.5f);
                float forward = SHOULDER_X + reach * (float) Math.cos(at), up = SHOULDER_UP + reach * (float) Math.sin(at);
                sparks.spark(x - forward * CELL, (up - 10 * age * age) * CELL, age < 0.35f ? 4 : age < 0.7f ? 3 : 2, hue(n));
            }
        }
    }

    /** Where on its way a hand is {@code atMs} into the sweep, just reaching each picture's place halfway through it. */
    private static float handAt(float[] way, long atMs) {
        float along = Math.max(0, atMs * (way.length - 1) / (float) SWEEP_MS - 0.5f);
        int from = (int) along;
        return Easing.mix(way[from], way[from + 1], along - from);
    }

    private void ball(Sparks sparks) {
        if (ms < SWEEP_MS || ms >= THRUSTS_AT_MS) return;
        for (int i = 0; i < BALL; i++) {
            long age = ms - SWEEP_MS - i * BALL_EVERY_MS;
            if (age < 0) break;
            float in = Easing.smooth(age / (float) BALL_IN_MS);
            float radius = Easing.mix(DRAWN_FROM, BALL_RADIUS * (float) Math.sqrt(Easing.noise(i, Salt.SPELL_BALL)), in);
            double at = 2 * Math.PI * (Easing.noise(i, Salt.SPELL_BALL, 1) + age / 400f);
            sparks.spark(x - (BALL_X + radius * (float) Math.cos(at)) * CELL, (BALL_UP + radius * (float) Math.sin(at)) * CELL,
                    in < 0.4f ? 2 : in < 1 ? 3 : 4 + i % 2, hue(i));
        }
    }

    private void stream(Sparks sparks) {
        for (int i = 0; i < SHOTS; i++) {
            long age = ms - bornAt(i);
            if (age < 0) break;
            if (age >= FLIGHT_MS + BURST_MS) continue;
            int[] target = BURSTS[i < VOLLEY ? i * BURSTS.length / VOLLEY : (i * 7 + i / BURSTS.length) % BURSTS.length];
            if (age < FLIGHT_MS) {
                float along = age / (float) FLIGHT_MS, way = (float) Math.pow(along, 1.5);
                float weave = 9 * Easing.wave(way + i / 2f, 0.8f) * Easing.bump(way);
                sparks.spark(Easing.mix(x - HANDS_X * CELL, target[0] * CELL, way),
                        Easing.mix(i % 2 == 0 ? LOW_HAND_UP : HIGH_HAND_UP, target[1], way * way) * CELL + weave * CELL,
                        along < 0.25f ? 3 : along < 0.55f ? 4 : along < 0.8f ? 5 : 6, hue(i));
                continue;
            }
            float burst = (age - FLIGHT_MS) / (float) BURST_MS, radius = 4 + 18 * burst * (2 - burst);
            int pieces = i < VOLLEY ? 2 : 3;
            for (int k = 0; k < pieces; k++) {
                double at = 2 * Math.PI * (k / (float) pieces + Easing.noise(i, Salt.SPELL_BURST));
                sparks.spark((target[0] + radius * (float) Math.cos(at)) * CELL, (target[1] + radius * (float) Math.sin(at)) * CELL,
                        burst < 0.35f ? 5 : burst < 0.7f ? 4 : 2, hue(i + k));
            }
        }
    }

    /** When the {@code i}th spark of the stream leaves his hands. */
    private static long bornAt(int i) {
        return THRUSTS_AT_MS + (i < VOLLEY ? i * VOLLEY_EVERY_MS : VOLLEY * VOLLEY_EVERY_MS + (i - VOLLEY) * SHOT_EVERY_MS);
    }

    private static int hue(int i) { return i % HUES; }

    @Override public String toString() { return showing ? "Spell(" + ms + " ms, cast from " + x + ")" : "Spell.NONE"; }
}
