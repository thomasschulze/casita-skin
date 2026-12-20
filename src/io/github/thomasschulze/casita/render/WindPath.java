// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Easing;
import java.util.Arrays;

/**
 * One way the wind takes through the air, and the ribbon it draws along it: a gentle wave to the right that may curl once
 * over itself. The ribbon is cut into {@link #STEPS} moments, each an outline made the first time it is drawn and kept: some hundred small ones in all.
 * Main thread only.
 */
final class WindPath {
    /** An outline's units in the screen's shorter side, about a tablet's pixels, so a painter that makes it an image makes a sharp one. */
    static final float UNITS = 800;
    /** Into how many moments a gust is cut: at 30 frames a second hardly two frames show the same. */
    private static final int STEPS = 150;
    /** Points along either side of a ribbon: enough for a round curl. */
    private static final int POINTS = 30;
    /** A ribbon's width in the middle, in shorter sides. */
    private static final float WIDTH = 0.012f;
    /** The head runs the path in the first part of a gust, the tail starts later and runs it to the end. */
    private static final float HEAD_ENDS = 0.72f, TAIL_STARTS = 0.28f;
    /** How much of the path the curl takes, and how much the way to the right slows in its middle. */
    private static final float CURL_SHARE = 0.36f, CURL_SLOWS = 0.95f;
    private static final WindPath[] ALL = {new WindPath(1.15f, 0.045f, 0.1f, 0.6f, 0.075f), new WindPath(1.3f, 0.055f, 0.55f, 0, 0), new WindPath(1.05f, 0.035f, 0.8f, 0.42f, 0.055f)};

    /** How far the path runs, how high its wave is and where in the wave it starts; where it curls, 0 for nowhere, and the curl's radius; in shorter sides. */
    private final float length, wave, phase, curlAt, curl;
    private final Outline[] ribbons = new Outline[STEPS];

    private WindPath(float length, float wave, float phase, float curlAt, float curl) {
        this.length = length;
        this.wave = wave;
        this.phase = phase;
        this.curlAt = curlAt;
        this.curl = curl;
    }

    /** One of the paths the wind takes, picked by {@code share}, 0 to below 1. */
    static WindPath pick(float share) { return ALL[(int) (share * ALL.length)]; }

    /** The ribbon {@code through} a gust, 0 to 1: short at either end and longest in the middle. */
    Outline ribbonAt(float through) {
        int step = Math.max(1, Math.min(STEPS - 1, Math.round(through * STEPS)));
        if (ribbons[step] == null) ribbons[step] = ribbon(step / (float) STEPS);
        return ribbons[step];
    }

    private Outline ribbon(float through) {
        float head = Easing.smooth(through / HEAD_ENDS), tail = Easing.smooth((through - TAIL_STARTS) / (1 - TAIL_STARTS));
        // A ribbon just coming or almost gone is thin too.
        float widest = WIDTH * Math.min(1, 3.2f * (head - tail));
        float[] points = new float[4 * POINTS], cuts = new float[2 * POINTS];
        for (int i = 0; i < POINTS; i++) {
            float along = i / (POINTS - 1f), at = Easing.mix(tail, head, along);
            float dx = x(at + 0.002f) - x(at - 0.002f), dy = y(at + 0.002f) - y(at - 0.002f), steep = (float) Math.hypot(dx, dy);
            // Thickest a little behind the head, and to nothing at both ends.
            float half = 0.5f * widest * (float) Math.pow(Math.sin(Math.PI * Math.pow(along, 1.25)), 0.8), across = half * -dy / steep, down = half * dx / steep;
            set(points, i, x(at) + across, y(at) + down);
            set(points, 2 * POINTS - 1 - i, x(at) - across, y(at) - down);
        }
        // Each corner is cut back to the middle of its edges, which leaves one smooth curve.
        Arrays.fill(cuts, UNITS);
        return Outline.roundedPolygon(points, cuts);
    }

    private static void set(float[] points, int i, float x, float y) {
        points[2 * i] = x * UNITS;
        points[2 * i + 1] = y * UNITS;
    }

    /** How far around the curl the path is {@code at} its length, 0 before it to 1 after it. */
    private float around(float at) { return Easing.smooth((at - curlAt) / CURL_SHARE + 0.5f); }

    private float x(float at) {
        double turn = 2 * Math.PI * around(at);
        float in = Easing.clamp01((at - curlAt) / CURL_SHARE + 0.5f);
        // What the way to the right loses as it slows into the curl and speeds up out of it.
        float lost = curl == 0 ? 0 : CURL_SLOWS * CURL_SHARE * (float) (in / 2 - Math.sin(2 * Math.PI * in) / (4 * Math.PI));
        return length * (at - lost) + curl * (float) Math.sin(turn);
    }

    private float y(float at) {
        double turn = 2 * Math.PI * around(at);
        return wave * Easing.wave(at + phase, 0.85f) - curl * (1 - (float) Math.cos(turn));
    }
}
