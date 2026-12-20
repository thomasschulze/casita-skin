// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Easing;

/**
 * The far bank of clouds low on the horizon, behind the house, which floats over it: three rows of billows, the nearer
 * the larger, lower and faster, their feet melting into the horizon's color. It is always there, soft and low in clear
 * weather, so the sun rises out of it and sets into it, and higher and darker the worse the weather ({@link
 * WeatherLook#cloudBank}). Each row breathes and drifts to the right, coming round again far off the screen, and the low
 * sun shines through it ({@link CloudLight#shineLow}). The same billows every time. Immutable.
 */
final class CloudBank {
    /** One row of billows. */
    private static final class Row {
        /** The billows over one stretch, in two parts, as Android 7 draws no path wider than its largest texture. */
        final CloudLobe[] parts;
        /** How far the row runs until it repeats, in the bank's heights, longer than a screen, and the seconds it drifts for that. */
        final float stretch, lapSeconds;
        /** How much of a cloud's color shows on its crowns and at its feet; the rest is the horizon's. */
        final float crowns, feet;
        /** How far the low sun's light reaches over the row, as a share of the screen's shorter side, and how strong it is there. */
        final float shineReach, shine;

        Row(float stretch, float lapSeconds, float crowns, float feet, float shineReach, float shine, CloudLobe... parts) {
            this.parts = parts;
            this.stretch = stretch;
            this.lapSeconds = lapSeconds;
            this.crowns = crowns;
            this.feet = feet;
            this.shineReach = shineReach;
            this.shine = shine;
        }
    }

    /**
     * The farthest row first. A mound is its middle, its height and half its width, in the bank's heights. The low sun
     * shines wide behind the second row, gathered behind the nearest and faintly before them all.
     */
    private static final Row[] ROWS = {
        new Row(17.2f, 2600, 0.42f, 0, 0.42f, 0.3f,
                mounds(0.6f, 0.62f, 1.0f, 2.3f, 0.98f, 1.5f, 4.3f, 0.70f, 0.95f, 5.7f, 0.50f, 0.8f, 7.2f, 0.80f, 1.2f),
                mounds(8.9f, 0.52f, 0.9f, 10.2f, 0.66f, 0.8f, 11.9f, 1.00f, 1.35f, 13.6f, 0.74f, 1.0f, 15.0f, 0.5f, 0.9f, 16.2f, 0.60f, 0.8f)),
        new Row(18.4f, 1700, 0.66f, 0.14f, 0.2f, 0.65f,
                mounds(0.9f, 0.62f, 1.7f, 3.4f, 0.40f, 1.3f, 5.6f, 0.74f, 1.9f, 8.0f, 0.42f, 1.3f),
                mounds(10.0f, 0.34f, 1.3f, 12.2f, 0.66f, 1.6f, 14.6f, 0.50f, 1.5f, 16.8f, 0.38f, 1.3f)),
        new Row(20.6f, 1100, 0.8f, 0.28f, 0.26f, 0.4f,
                mounds(1.4f, 0.30f, 2.3f, 5.0f, 0.46f, 2.8f, 8.6f, 0.24f, 2.2f),
                mounds(12.0f, 0.40f, 2.7f, 15.6f, 0.22f, 2.2f, 18.6f, 0.34f, 2.2f))};
    /** How far a row sinks as it breathes out, as a share of its height. */
    private static final float BREATH = 0.1f;
    /** The highest screen, in its widths, that the bank still grows with: on a portrait one it stays as flat as on a square one. */
    private static final float TALLEST = 1.1f;

    /** A big billow on each mound, a smaller one on either side and one trailing off, to the right and to the left in turn. */
    private static CloudLobe mounds(float... mounds) {
        float[] puffs = new float[4 * mounds.length];
        for (int m = 0; m < mounds.length; m += 3) {
            float x = mounds[m], top = mounds[m + 1], half = mounds[m + 2], aside = m % 2 == 0 ? half : -half;
            puff(puffs, 4 * m, x, top, 0.6f * half);
            puff(puffs, 4 * m + 3, x - 0.62f * aside, 0.74f * top, 0.42f * half);
            puff(puffs, 4 * m + 6, x + 0.66f * aside, 0.6f * top, 0.36f * half);
            puff(puffs, 4 * m + 9, x + 1.02f * aside, 0.34f * top, 0.3f * half);
        }
        return new CloudLobe(puffs);
    }

    private static void puff(float[] puffs, int at, float x, float top, float radius) {
        puffs[at] = x;
        puffs[at + 1] = radius - top;
        puffs[at + 2] = radius;
    }

    void draw(Painter painter, float width, float height, float seconds, WeatherLook look, CloudLight light) {
        float unit = look.cloudBank * Math.min(height, TALLEST * width);
        for (int i = 0; i < ROWS.length; i++) {
            Row row = ROWS[i];
            float stretch = row.stretch * unit, breath = 1 - BREATH * (0.5f - 0.5f * Easing.wave(seconds, 23 + 8 * i));
            int crown = light.farCrown(row.crowns), foot = light.farFoot(row.feet);
            // A stretch further to the left than it seems to need, as the last billows reach over into the next stretch.
            float from = (Easing.fraction(seconds * look.cloudPace / row.lapSeconds + 0.37f * i) - 2) * stretch;
            for (; from < width + unit; from += stretch) {
                for (CloudLobe part : row.parts) {
                    float x = from + part.middle * unit, half = part.half * unit;
                    if (x + half < 0 || x - half > width) continue;
                    painter.save();
                    painter.translate(x, height);
                    painter.scale(unit / CloudLobe.DRAWN, unit * breath / CloudLobe.DRAWN);
                    part.fillDown(painter, crown, foot);
                    painter.restore();
                }
            }
            light.shineLow(painter, row.shineReach, row.shine);
        }
    }
}
