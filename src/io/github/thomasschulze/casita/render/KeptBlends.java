// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Easing;
import java.util.Arrays;
import java.util.Map;

/**
 * The color blends behind a {@link Painter}'s glows, balls and gradients, worked out here once for every painter and
 * kept, as making one anew each frame is slow. Each is made for a unit shape, a disc of radius 1 around 0, 0 or a box
 * from 0 to 1, which the painter moves, turns and stretches onto the screen, and as strong as it goes, so the same blend
 * serves a thing that drifts, grows, turns its light or fades: the painter draws it with {@link #alpha()}. Asking
 * again for a blend that is kept allocates nothing. One per painter; not thread safe.
 *
 * @param <S> what the painter draws a blend with, such as an Android shader
 */
public final class KeptBlends<S> {
    /** Makes a painter's blends. The arrays are the blend's own from then on. */
    public interface Maker<S> {
        /** A blend down a box, {@code shares[i]} of the way from y 0 to y 1 in color {@code argbs[i]}, and beyond either end that end's color. */
        S down(int[] argbs, float[] shares);

        /** A blend around {@code centerX}, 0, {@code shares[i]} of the way out to {@code radius} in color {@code argbs[i]}, and beyond it the last color. */
        S around(float centerX, float radius, int[] argbs, float[] shares);
    }

    /** How many blends are kept, the least recently drawn going first: more than any one frame draws. */
    static final int KEPT = 128;
    /** Into how many straight pieces the smooth curve is cut: the most it strays from the curve is less than one step of color. */
    private static final int CURVE_PIECES = 16;
    /** How far from the middle of a ball its lit spot sits, with the light straight from the side, in radii. */
    private static final float LIT_SPOT = 0.5f;
    /** How many places the lit spot takes between the middle and {@link #LIT_SPOT}. */
    private static final int LIT_SPOT_STEPS = 16;
    /**
     * How finely the alphas within a blend are told apart, so one that fades as a whole, its alphas rounded
     * anew each frame, needs only a few.
     */
    private static final int ALPHA_STEP = 3;
    private static final int GLOW = 1, BALL = 2, DOWN = 3, OUTLINE = 4, OUTLINE_STOPS = 5;

    private final Maker<S> maker;
    private final Map<Key, S> blends = new KeptMap<>(KEPT);
    /** The blend asked for, written anew each time, so looking it up allocates nothing. */
    private final Key asked = new Key();
    private int alpha;

    public KeptBlends(Maker<S> maker) { this.maker = maker; }

    /** The blend of {@link Painter#fillGlow} for the unit disc. */
    public S glow(int argb) {
        alpha = argb >>> 24;
        int full = argb | 0xFF000000;
        asked.start(GLOW).add(full);
        S kept = blends.get(asked);
        return kept != null ? kept : keep(maker.around(0, 1, curve(full, full & 0xFFFFFF), curveShares()));
    }

    /** The blend of {@link Painter#fillBall} for the unit disc with its light from the right: turn it toward the light. */
    public S ball(float lightX, float lightY, int litArgb, int shadeArgb) {
        alpha = Math.max(litArgb >>> 24, shadeArgb >>> 24);
        int lit = full(litArgb), shade = full(shadeArgb);
        int step = Math.round(Easing.clamp01((float) Math.sqrt(lightX * lightX + lightY * lightY)) * LIT_SPOT_STEPS);
        asked.start(BALL).add(step).add(lit).add(shade);
        S kept = blends.get(asked);
        if (kept != null) return kept;
        float spot = LIT_SPOT * step / LIT_SPOT_STEPS;
        return keep(maker.around(spot, 1 + spot, curve(lit, shade), curveShares()));
    }

    /** The blend of {@link Painter#fillVerticalGradient} for the box from y 0 to y 1. */
    public S down(int[] argbs, float[] shares) {
        askStops(DOWN, argbs, shares);
        return stops(argbs, shares);
    }

    /**
     * The blend of {@link Painter#fillOutlineGradient} through several colors, from y 0 to y 1, for those ends; with two
     * colors, the same as {@link #outline(float, float, int, float, float, int)}'s.
     */
    public S outline(float fromX, float fromY, float toX, float toY, int[] argbs, float[] shares) {
        if (argbs.length == 2 && shares[0] == 0 && shares[1] == 1) return outline(fromX, fromY, argbs[0], toX, toY, argbs[1]);
        askStops(OUTLINE_STOPS, argbs, shares);
        asked.add(Float.floatToIntBits(fromX)).add(Float.floatToIntBits(fromY)).add(Float.floatToIntBits(toX)).add(Float.floatToIntBits(toY));
        return stops(argbs, shares);
    }

    /** Asks for a blend of {@code kind} through those stops, and finds how opaque it is. */
    private void askStops(int kind, int[] argbs, float[] shares) {
        alpha = 0;
        for (int argb : argbs) alpha = Math.max(alpha, argb >>> 24);
        asked.start(kind);
        for (int i = 0; i < argbs.length; i++) asked.add(full(argbs[i])).add(Float.floatToIntBits(shares[i]));
    }

    /** The blend asked for, through those stops: kept, or made now. */
    private S stops(int[] argbs, float[] shares) {
        S kept = blends.get(asked);
        if (kept != null) return kept;
        int[] full = new int[argbs.length];
        for (int i = 0; i < full.length; i++) full[i] = full(argbs[i]);
        return keep(maker.down(full, shares.clone()));
    }

    /**
     * The blend of {@link Painter#fillOutlineGradient} from y 0 to y 1. No other shape and no other ends get the same one,
     * so a painter may lay it over an outline by moving the blend itself, and need not move it again in the next frame.
     */
    public S outline(float fromX, float fromY, int fromArgb, float toX, float toY, int toArgb) {
        alpha = Math.max(fromArgb >>> 24, toArgb >>> 24);
        int from = full(fromArgb), to = full(toArgb);
        asked.start(OUTLINE).add(from).add(to).add(Float.floatToIntBits(fromX)).add(Float.floatToIntBits(fromY)).add(Float.floatToIntBits(toX)).add(Float.floatToIntBits(toY));
        S kept = blends.get(asked);
        return kept != null ? kept : keep(maker.down(new int[] {from, to}, new float[] {0, 1}));
    }

    /** How opaque to draw the blend last asked for, 0 to 255. */
    public int alpha() { return alpha; }

    private S keep(S blend) {
        blends.put(asked.copy(), blend);
        return blend;
    }

    /** {@code argb} as strong as it is where the whole blend, now at {@link #alpha}, is as strong as it goes. */
    private int full(int argb) {
        int own = argb >>> 24;
        if (own == alpha) return argb | 0xFF000000;
        return Math.round(255f * own / alpha / ALPHA_STEP) * ALPHA_STEP << 24 | argb & 0xFFFFFF;
    }

    /** The one curve all light falls off along: from {@code from} to {@code to}, flat at both ends. */
    private static int[] curve(int from, int to) {
        int[] argbs = new int[CURVE_PIECES + 1];
        for (int i = 0; i <= CURVE_PIECES; i++) argbs[i] = Colors.mix(from, to, Easing.smooth(i / (float) CURVE_PIECES));
        return argbs;
    }

    private static float[] curveShares() {
        float[] shares = new float[CURVE_PIECES + 1];
        for (int i = 0; i <= CURVE_PIECES; i++) shares[i] = i / (float) CURVE_PIECES;
        return shares;
    }

    /** What tells one blend from another: its kind, then its numbers. */
    private static final class Key {
        private int[] words = new int[16];
        private int count;

        Key start(int kind) {
            count = 0;
            return add(kind);
        }

        Key add(int word) {
            if (count == words.length) words = Arrays.copyOf(words, 2 * count);
            words[count++] = word;
            return this;
        }

        Key copy() {
            Key copy = new Key();
            copy.words = Arrays.copyOf(words, count);
            copy.count = count;
            return copy;
        }

        @Override public boolean equals(Object other) {
            if (!(other instanceof Key) || ((Key) other).count != count) return false;
            int[] others = ((Key) other).words;
            for (int i = 0; i < count; i++) if (words[i] != others[i]) return false;
            return true;
        }

        @Override public int hashCode() {
            int hash = 1;
            for (int i = 0; i < count; i++) hash = 31 * hash + words[i];
            return hash;
        }
    }
}
