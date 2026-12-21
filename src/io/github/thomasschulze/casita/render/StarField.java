// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Easing;
import io.github.thomasschulze.casita.animation.Salt;
import java.util.Random;

/**
 * The stars of the screensaver's sky, in three depths: far ones, tiny and faint, most of them gathered along a milky
 * band that winds across the sky; nearer ones; and a few bright ones with a soft glow, of which some now and then
 * sparkle. All drift slowly to the left, the nearer the faster, and come round again beyond the screen's edge, so none
 * stays on one spot. Each twinkles calmly at its own uneven pace. Toward the horizon there are fewer and the haze dims
 * them; around the moon they fade, so none shines through it. The same sky every time. Immutable.
 */
final class StarField {
    /** One depth of the sky: how many stars, how long they take to come round, and how far beyond either edge, as a share of the width. */
    private enum Depth {
        FAR(66, 1500, 0.28f), MIDDLE(25, 1000, 0.05f), NEAR(BRIGHT.length, 700, 0.05f);

        final int stars;
        final float lapSeconds;
        final float margin;

        Depth(int stars, float lapSeconds, float margin) {
            this.stars = stars;
            this.lapSeconds = lapSeconds;
            this.margin = margin;
        }

        /** Where something {@code along} its track, 0 to 1, stands across the screen after {@code seconds}, as a share of the width. */
        float across(float along, float seconds) { return Easing.fraction(along - seconds / lapSeconds) * (1 + 2 * margin) - margin; }
    }

    /** The bright stars, placed by hand: how far along their track, how far down the screen, and how large, 1 for the largest. */
    private static final float[][] BRIGHT = {{0.1f, 0.13f, 1}, {0.2f, 0.47f, 0.72f}, {0.34f, 0.07f, 0.66f}, {0.62f, 0.2f, 0.85f}, {0.71f, 0.35f, 0.64f}, {0.86f, 0.56f, 0.95f}, {0.95f, 0.24f, 0.7f}};
    /** Which stars sparkle: every so many of the bright ones, counted from the first. */
    private static final int SPARKLES_EVERY = 2;
    private static final long SEED = 20261216L;

    /** The stars' radii, as shares of the screen's shorter side: the smallest far one, and how much larger they get. */
    private static final float FAR_RADIUS = 0.0009f, FAR_SPREAD = 0.0006f, MIDDLE_RADIUS = 0.0016f, MIDDLE_SPREAD = 0.0011f, NEAR_RADIUS = 0.0038f;
    /** How strongly each depth shines at most. */
    private static final float FAR_LIGHT = 0.8f, MIDDLE_LIGHT = 0.92f, NEAR_LIGHT = 1;
    /** How much of a star's light its twinkle takes at most. */
    private static final float TWINKLE = 0.4f;
    /** The glow of a bright star and the sparkle at its peak, in star radii. */
    private static final float GLOW = 8, GLOW_OPACITY = 0.28f, SPARKLE = 5.5f, SPARKLE_OPACITY = 0.8f, SPARKLE_FROM = 0.45f;
    /** A star of four slim points, from the middle 1 to each tip. */
    private static final Outline FOUR_POINTS = Outline.roundedPolygon(
            new float[] {0, -1, 0.1f, -0.1f, 1, 0, 0.1f, 0.1f, 0, 1, -0.1f, 0.1f, -1, 0, -0.1f, -0.1f},
            new float[] {0.02f, 0.25f, 0.02f, 0.25f, 0.02f, 0.25f, 0.02f, 0.25f});

    /** The milky band winds around this height, so far up and down, as shares of the screen; it joins up with itself as it comes round. */
    private static final float BAND_Y = 0.27f, BAND_SWING = 0.15f, BAND_TURN = 0.45f, BAND_SCATTER = 0.05f;
    /** The share of the far stars that keep to the band. */
    private static final float IN_BAND = 0.68f;
    /** The band's light: clouds of it along the track, their radius as a share of the width, how flat they are and how strong. */
    private static final int BAND_CLOUDS = 10;
    private static final float CLOUD_RADIUS = 0.17f, CLOUD_FLATNESS = 0.6f, CLOUD_OPACITY = 0.13f;

    /** Where the haze over the horizon starts, as a share of the way down, and how much it takes at the horizon. */
    private static final float HAZE_FROM = 0.38f, HAZE = 0.75f;
    /** Within how many moon radii of its middle no star shows, and from where on it shines fully. */
    private static final float MOON_HIDES = 1.15f, MOON_CLEARS = 2.6f;
    /** Below this a star is not worth drawing: some three steps of color. */
    private static final float INVISIBLE = 0.012f;

    private static final Depth[] DEPTHS = Depth.values();
    private static final int STARS = Depth.FAR.stars + Depth.MIDDLE.stars + Depth.NEAR.stars;

    /** Each star's way along its track and down the screen, radius, strongest light, color, twinkle period in seconds and phase as a share of it. */
    private final float[] along = new float[STARS], y = new float[STARS], radius = new float[STARS], light = new float[STARS];
    private final float[] period = new float[STARS], phase = new float[STARS];
    private final int[] color = new int[STARS];

    StarField() {
        Random random = new Random(SEED);
        int star = 0;
        for (int i = 0; i < Depth.FAR.stars; i++, star++) {
            boolean inBand = random.nextFloat() < IN_BAND;
            float where = random.nextFloat();
            float height = inBand ? bandY(where) + BAND_SCATTER * (float) random.nextGaussian() : height(random);
            place(star, where, height, FAR_RADIUS + FAR_SPREAD * random.nextFloat(), FAR_LIGHT * (0.6f + 0.4f * random.nextFloat()), random);
        }
        for (int i = 0; i < Depth.MIDDLE.stars; i++, star++) {
            // Spread over the track, so they leave no hole, but not evenly.
            float size = random.nextFloat();
            place(star, (i + random.nextFloat()) / Depth.MIDDLE.stars, height(random), MIDDLE_RADIUS + MIDDLE_SPREAD * size * size, MIDDLE_LIGHT, random);
        }
        for (float[] bright : BRIGHT) place(star++, bright[0], bright[1], NEAR_RADIUS * bright[2], NEAR_LIGHT, random);
    }

    private void place(int star, float where, float height, float size, float strongest, Random random) {
        along[star] = where;
        y[star] = height;
        radius[star] = size;
        light[star] = strongest * (1 - HAZE * Easing.smooth((height - HAZE_FROM) / (1 - HAZE_FROM)));
        float temperature = random.nextFloat();
        color[star] = temperature < 0.2f ? NightPalette.WARM_STAR : temperature < 0.55f ? NightPalette.BLUE_STAR : NightPalette.WHITE_STAR;
        period[star] = 4 + 5 * random.nextFloat();
        phase[star] = random.nextFloat();
    }

    /** A height down the screen, as a share of it: the farther down, the rarer. */
    private static float height(Random random) { return 0.02f + 0.94f * (float) Math.pow(random.nextFloat(), 1.6); }

    private static float bandY(float along) { return BAND_Y + BAND_SWING * Easing.wave(along + BAND_TURN, 1); }

    /**
     * Draws the stars on {@code screen}.
     *
     * @param starlight how much of them shows through the weather and the twilight, 0 to 1
     * @param moon where the moon stands, around which they fade
     */
    void draw(Painter painter, Screen screen, float seconds, float starlight, SkyBodyPlace moon) {
        if (starlight <= 0) return;
        drawBand(painter, screen, seconds, starlight);
        float width = screen.width, height = screen.height, side = screen.side;
        int star = 0;
        for (Depth depth : DEPTHS) {
            for (int i = 0; i < depth.stars; i++, star++) {
                float x = depth.across(along[star], seconds) * width, cy = y[star] * height, r = radius[star] * side, reach = depth == Depth.NEAR ? GLOW * r : r;
                if (x < -reach || x > width + reach) continue;
                float bright = light[star] * starlight, beside = besideMoon(x, cy, moon);
                // The twinkle only dims, so a star too faint without it stays unseen.
                if (bright * beside < INVISIBLE) continue;
                float twinkle = twinkle(star, seconds);
                float shown = bright * (1 - TWINKLE * (0.5f - 0.5f * twinkle)) * beside;
                if (shown < INVISIBLE) continue;
                if (depth == Depth.NEAR) drawGlow(painter, x, cy, r, shown, i % SPARKLES_EVERY == 0 ? twinkle : 0, color[star]);
                painter.fillCircle(x, cy, r, Colors.fade(color[star], shown));
            }
        }
    }

    /** The faint light behind the far stars, drifting with them. */
    private static void drawBand(Painter painter, Screen screen, float seconds, float starlight) {
        float width = screen.width, height = screen.height;
        painter.save();
        painter.scale(1, CLOUD_FLATNESS);
        for (int i = 0; i < BAND_CLOUDS; i++) {
            float along = (i + 0.5f * Easing.noise(i, Salt.BAND_CLOUD_PLACE)) / BAND_CLOUDS;
            float x = Depth.FAR.across(along, seconds) * width, r = CLOUD_RADIUS * width * (0.75f + 0.5f * Easing.noise(i, Salt.BAND_CLOUD_SIZE));
            if (x < -r || x > width + r) continue;
            painter.fillGlow(x, bandY(along) * height / CLOUD_FLATNESS, r, Colors.fade(NightPalette.MILKY_BAND, CLOUD_OPACITY * (0.6f + 0.4f * Easing.noise(i, Salt.BAND_CLOUD_LIGHT)) * starlight));
        }
        painter.restore();
    }

    /** A bright star's soft glow, and its four points while {@code twinkle} peaks. */
    private static void drawGlow(Painter painter, float x, float y, float r, float shown, float twinkle, int color) {
        painter.fillGlow(x, y, GLOW * r, Colors.fade(color, GLOW_OPACITY * shown));
        float sparkle = Easing.smooth((twinkle - SPARKLE_FROM) / (1 - SPARKLE_FROM));
        if (sparkle <= 0) return;
        painter.save();
        painter.translate(x, y);
        painter.scale(SPARKLE * r * (0.4f + 0.6f * sparkle), SPARKLE * r * (0.4f + 0.6f * sparkle));
        painter.fillOutline(FOUR_POINTS, Colors.fade(color, SPARKLE_OPACITY * sparkle * shown));
        painter.restore();
    }

    /** A star's twinkle, -1 to 1: two waves that never quite meet, so it keeps no beat. */
    private float twinkle(int star, float seconds) {
        float at = seconds + phase[star] * period[star];
        return 0.62f * Easing.wave(at, period[star]) + 0.38f * Easing.wave(at, 0.43f * period[star]);
    }

    /** How much of a star at {@code x}, {@code y} the moon and its glow leave, 0 on the moon to 1 well beside it. */
    private static float besideMoon(float x, float y, SkyBodyPlace moon) {
        float dx = (x - moon.centerX()) / moon.radius(), dy = (y - moon.centerY()) / moon.radius();
        if (Math.abs(dx) > MOON_CLEARS || Math.abs(dy) > MOON_CLEARS) return 1;
        return Easing.smooth(((float) Math.sqrt(dx * dx + dy * dy) - MOON_HIDES) / (MOON_CLEARS - MOON_HIDES));
    }
}
