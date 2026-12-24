// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Easing;
import io.github.thomasschulze.casita.animation.Season;
import io.github.thomasschulze.casita.animation.TimeOfYear;

/**
 * The tone one season gives the open sky: the colors it leans toward by day, with a low sun and at night, each as five
 * colors from the top down, as in the {@link SkyPalette}. At night they are as dim as the sky without a season, by which one
 * sleeps. Immutable.
 */
final class SeasonTone {
    /** How far the sky leans toward them. */
    private static final float DAY = 0.85f, LOW = 0.6f, NIGHT = 0.8f;
    private static final Season[] SEASONS = Season.values();
    /** By {@link Season}. Nobody writes to it. */
    private static final SeasonTone[] TONES = {
        // Spring: mild, with a breath of blossom low down.
        new SeasonTone(new int[] {0xFF5AAEEE, 0xFF8ACBF3, 0xFFBCE0F5, 0xFFE4ECF2, 0xFFFDEBE8}, new int[] {0xFF4E78C0, 0xFF8A7CC4, 0xFFD286B4, 0xFFFBA08C, 0xFFFFD08A},
                new int[] {0xFF080D26, 0xFF0E1435, 0xFF181C49, 0xFF282659, 0xFF3B315F}),
        // Summer: a deep blue over a warm, creamy horizon, and a teal light low in the night.
        new SeasonTone(new int[] {0xFF2A8EE4, 0xFF5CB3F0, 0xFF9CD6F3, 0xFFDDEEE6, 0xFFFFF0C6}, new int[] {0xFF4470B8, 0xFF8070B4, 0xFFDC7890, 0xFFFF8E4A, 0xFFFFC440},
                new int[] {0xFF050C21, 0xFF081430, 0xFF0E2542, 0xFF15344E, 0xFF1C3E5C}),
        // Autumn: paler, golden low down, and a plum night.
        new SeasonTone(new int[] {0xFF529FE0, 0xFF88BEEC, 0xFFC0DBF0, 0xFFF6E4D2, 0xFFFFDDA4}, new int[] {0xFF3E5CA0, 0xFF7A5C9C, 0xFFC4607E, 0xFFEE7444, 0xFFF8A63C},
                new int[] {0xFF0A0B21, 0xFF12102E, 0xFF211941, 0xFF36244B, 0xFF482D4C}),
        // Winter: clear and cool, ice and lavender low down.
        new SeasonTone(new int[] {0xFF3A8ADA, 0xFF74B2EC, 0xFFB2D5F5, 0xFFDBE8FA, 0xFFF3F3FE}, new int[] {0xFF3A66B4, 0xFF6C78C4, 0xFFB08CCC, 0xFFF0A0B4, 0xFFFFD8A8},
                new int[] {0xFF050A23, 0xFF071437, 0xFF0D214E, 0xFF163162, 0xFF1E3C6E})};

    /** The colors at the sky's {@link SkyGradient#SHARES}. */
    private final int[] day, low, night;

    private SeasonTone(int[] day, int[] low, int[] night) {
        this.day = spread(day);
        this.low = spread(low);
        this.night = spread(night);
    }

    /** Leans the open sky's {@code colors}, at its {@link SkyGradient#SHARES} with the sun at {@code elevation}, toward the tones of {@code year}'s seasons. */
    static void lean(int[] colors, float elevation, TimeOfYear year) {
        if (year.equals(TimeOfYear.NONE)) return;
        float day = Easing.smooth((elevation - 4) / 8), night = 1 - Easing.smooth((elevation + 14) / 8), low = 1 - day - night;
        for (int i = 0; i < colors.length; i++) {
            // In a passing the tones of the two seasons are mixed first, or the sky would come back half way to where it leans from.
            int byDay = 0, withLowSun = 0, atNight = 0;
            float mixed = 0;
            for (Season season : SEASONS) {
                float share = year.share(season);
                if (share == 0) continue;
                mixed += share;
                SeasonTone tone = TONES[season.ordinal()];
                byDay = Colors.mix(byDay, tone.day[i], share / mixed);
                withLowSun = Colors.mix(withLowSun, tone.low[i], share / mixed);
                atNight = Colors.mix(atNight, tone.night[i], share / mixed);
            }
            colors[i] = Colors.mix(Colors.mix(Colors.mix(colors[i], byDay, DAY * day), withLowSun, LOW * low), atNight, NIGHT * night);
        }
    }

    /** The five colors of a tone at each of the sky's shares, each eased into the next. */
    private static int[] spread(int[] tone) {
        int[] colors = new int[SkyGradient.SHARES.length];
        float[] at = SkyGradient.PALETTE_SHARES;
        for (int i = 0, below = 1; i < colors.length; i++) {
            float share = SkyGradient.SHARES[i];
            while (below < at.length - 1 && at[below] < share) below++;
            colors[i] = Colors.mix(tone[below - 1], tone[below], Easing.smooth((share - at[below - 1]) / (at[below] - at[below - 1])));
        }
        return colors;
    }
}
