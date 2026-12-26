// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/** What Pixelguy's acts share of how the house takes him: where it looks to see him, how it starts, leans toward him and gives under him. */
final class PixelguyWatch {
    /** How long the body lags behind the eyes as they follow him. */
    static final long BODY_BEHIND_MS = 150;
    /** How far aside or below the eyes, in house widths, he must be for them to look fully that way. */
    private static final float LOOK_REACH = 0.5f;
    /** How far his head lies below the house's eyes while he stands, in house widths. */
    private static final float HEAD_BELOW_EYES = 0.16f;

    /** How far it bends and leans toward him at most as he climbs it, runs past or jogs off, in degrees. */
    private static final float BEND = 6, LEAN = 1.5f;
    /** How the house gives under him as he sits down: milliseconds after it, and the squash. It holds the deepest one. */
    private static final float[] GIVES_AT_MS = {0, 70, 110, 330, 600}, GIVES = {0, -0.09f, -0.09f, 0.025f, 0};

    private PixelguyWatch() {}

    /** How startled it is {@code afterMs} after he, or his rope, has touched it or it has seen him: popping a little past 1, then calming down. */
    static float startled(long afterMs) {
        return Easing.backOut(afterMs / 250f) * (1 - Easing.smooth((afterMs - 700) / 600f));
    }

    /** How far its body has turned to him {@code afterMs} after its eyes began to, 0 to 1. */
    static float bodyNoticed(long afterMs) { return Easing.smooth((afterMs - BODY_BEHIND_MS) / 250f); }

    /** How far the house is squashed {@code afterMs} after he has sat down on its roof. */
    static float givesUnderHim(long afterMs) { return Easing.keyed(GIVES_AT_MS, GIVES, afterMs); }

    /** Bends and leans {@code pose} toward him, {@code side} from -1 (left) to 1 (right), or a little past them where it swings after him. */
    static void leanToward(Pose.Builder pose, float side) {
        pose.bend(pose.bend() + BEND * side);
        pose.tilt(pose.tilt() + LEAN * side);
    }

    /** Turns the eyes of {@code pose} to {@code guy} by {@code amount}, 0 to 1. */
    static void lookAt(Pose.Builder pose, Pixelguy guy, float amount) {
        pose.look(Easing.mix(pose.lookX(), aside(guy), amount), Easing.mix(pose.lookY(), down(guy), amount));
    }

    /** How far the body turns to him on {@code route} {@code ms} into the act, -1 (left) to 1 (right): as far as the eyes, a moment behind them. */
    static float bodySide(PixelguyRoute route, long ms) { return aside(route.lastSeenAt(ms - BODY_BEHIND_MS)); }

    /** How far aside the eyes look to see {@code guy}, -1 (left) to 1 (right). */
    static float aside(Pixelguy guy) { return aside(guy.x()); }

    /** How far aside they look to see what is {@code x} house widths from the middle. */
    static float aside(float x) { return clampUnit(x / LOOK_REACH); }

    /** How far down they look, -1 (up) to 1. */
    static float down(Pixelguy guy) { return clampUnit((HEAD_BELOW_EYES - guy.lift()) / LOOK_REACH); }

    private static float clampUnit(float value) { return Math.max(-1, Math.min(1, value)); }
}
