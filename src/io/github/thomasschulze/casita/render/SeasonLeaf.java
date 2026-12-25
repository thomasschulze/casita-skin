// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Easing;
import io.github.thomasschulze.casita.animation.Salt;
import io.github.thomasschulze.casita.animation.Season;
import io.github.thomasschulze.casita.animation.TimeOfYear;
import java.util.Arrays;

/**
 * One kind of thing a season lets fly: petals and young leaves in spring, green leaves and dandelion seeds in summer, maple
 * and other leaves in red, amber and rust in autumn, dry, curled ones in winter. {@link #of} picks one for the time of
 * year. Immutable.
 */
final class SeasonLeaf {
    /** The outlines' units in a leaf's length, about a tablet's pixels. */
    private static final float UNITS = 30;
    /** A pointed leaf with a short stem, and a petal, notched at its tip; lying along x around 0, 0. */
    static final Outline LEAF = shape(0.16f, -0.5f, -0.03f, -0.36f, -0.04f, -0.16f, -0.25f, 0.16f, -0.2f, 0.5f, 0, 0.16f, 0.2f, -0.16f, 0.25f, -0.36f, 0.04f, -0.5f, 0.03f);
    static final Outline PETAL = shape(0.16f, -0.45f, 0, -0.1f, -0.3f, 0.3f, -0.3f, 0.44f, -0.1f, 0.34f, 0, 0.44f, 0.1f, 0.3f, 0.3f, -0.1f, 0.3f);
    /** A maple leaf, its stem to the left. */
    static final Outline MAPLE = shape(0.03f, -0.62f, -0.02f, -0.3f, -0.025f, -0.36f, -0.24f, -0.2f, -0.2f, -0.16f, -0.5f, -0.02f, -0.36f, 0.1f, -0.44f, 0.12f, -0.2f, 0.3f, -0.24f, 0.32f, -0.12f,
            0.56f, 0, 0.32f, 0.12f, 0.3f, 0.24f, 0.12f, 0.2f, 0.1f, 0.44f, -0.02f, 0.36f, -0.16f, 0.5f, -0.2f, 0.2f, -0.36f, 0.24f, -0.3f, 0.025f, -0.62f, 0.02f);
    /** A dry leaf, curled up. */
    static final Outline DRY = shape(0.1f, -0.5f, 0.1f, -0.3f, 0.02f, -0.1f, -0.2f, 0.2f, -0.2f, 0.46f, -0.02f, 0.5f, 0.14f, 0.3f, 0.02f, 0.1f, 0.08f, -0.14f, 0.12f, -0.3f, 0.08f);
    /** A dandelion's seed to the left, its hairs spread to the right. */
    static final Outline SEED = seed();

    /** Its hairs stand all round, so it shows nearly as broad from any side, and being white they need a shade on a light sky, as snow does. */
    static final SeasonLeaf DANDELION = new SeasonLeaf(SEED, 0xFFFFFFFF, 0xFFF1F3FA, 1.25f, 0.8f, 0.45f);
    /** What each season lets fly, by {@link Season}, each kind as often as it is listed. Nobody writes to it. */
    private static final SeasonLeaf[][] KINDS = {
        {new SeasonLeaf(PETAL, 0xFFFFC4D6, 0xFFEB8FB2, 0.86f), new SeasonLeaf(PETAL, 0xFFFFE9EE, 0xFFF0B4C8, 0.8f), new SeasonLeaf(PETAL, 0xFFFFB2CB, 0xFFE07BA2, 0.9f),
            new SeasonLeaf(LEAF, 0xFFCFE486, 0xFF93BC52, 0.72f)},
        {new SeasonLeaf(LEAF, 0xFF8CC653, 0xFF4F9140, 1), new SeasonLeaf(LEAF, 0xFFB2D65E, 0xFF74A544, 0.9f), new SeasonLeaf(LEAF, 0xFF66AC58, 0xFF3A7C48, 1), DANDELION},
        {new SeasonLeaf(MAPLE, 0xFFE95B32, 0xFFB0342E, 1.2f), new SeasonLeaf(LEAF, 0xFFF6BC42, 0xFFCF7E2A, 1), new SeasonLeaf(MAPLE, 0xFFF3A236, 0xFFC96A26, 1.15f),
            new SeasonLeaf(LEAF, 0xFFC2703A, 0xFF87482C, 1), new SeasonLeaf(MAPLE, 0xFFCB4034, 0xFF8F2A36, 1.1f)},
        {new SeasonLeaf(DRY, 0xFFA98463, 0xFF75573F, 0.95f), new SeasonLeaf(DRY, 0xFF94735A, 0xFF664B3A, 0.85f)}};

    /** Its shape, its colors by daylight, on the side that turns to the light and in the shade, and its size against the others'. */
    final Outline outline;
    final int lit, shade;
    private final float size;
    /** How broad it still shows from its edge, as a share of its breadth, and how strong a shade lies around it. */
    private final float edge, glow;

    private SeasonLeaf(Outline outline, int lit, int shade, float size) { this(outline, lit, shade, size, 0.22f, 0); }

    private SeasonLeaf(Outline outline, int lit, int shade, float size, float edge, float glow) {
        this.outline = outline;
        this.lit = lit;
        this.shade = shade;
        this.size = size;
        this.edge = edge;
        this.glow = glow;
    }

    /**
     * What the thing numbered {@code n} is in {@code year}: the same for the same number, as often of a season as that has
     * its share of the year. Of all four seasons alike where no date is told.
     */
    static SeasonLeaf of(TimeOfYear year, int n) {
        float number = Easing.noise(n, Salt.LEAF_SEASON);
        Season season = year.seasonAt(number);
        return of(season == null ? (int) (KINDS.length * number) : season.ordinal(), n);
    }

    /** One of the kinds of {@code season}, picked by {@code n}. */
    static SeasonLeaf of(Season season, int n) { return of(season.ordinal(), n); }

    private static SeasonLeaf of(int season, int n) { return KINDS[season][(int) (KINDS[season].length * Easing.noise(n, Salt.LEAF_KIND))]; }

    /**
     * Draws it around {@code x}, {@code y}, turned by {@code degrees}: {@code length} long, times its own size, and as broad
     * as {@code tumble} shows of it, from -1, its one side, over its edge at 0 to 1, its other side. {@code light} falls on it,
     * and it shows by {@code opacity}, 0 to 1.
     */
    void draw(Painter painter, float x, float y, float length, float degrees, float tumble, int light, float opacity) {
        float scale = size * length / UNITS, broad = edge + (1 - edge) * Math.abs(tumble);
        int bright = Colors.fade(Colors.multiply(lit, light), opacity), dark = Colors.fade(Colors.multiply(shade, light), opacity);
        boolean upright = tumble > 0;
        painter.save();
        painter.translate(x, y);
        painter.rotate(degrees);
        painter.scale(scale, broad * scale);
        if (glow > 0) painter.fillGlow(0.2f * UNITS, 0, 0.55f * UNITS, Colors.fade(Colors.multiply(WeatherPalette.SNOW_SHADE, light), glow * opacity));
        painter.fillOutlineGradient(outline, 0, -0.25f * UNITS, upright ? bright : dark, 0, 0.25f * UNITS, upright ? dark : bright);
        painter.restore();
    }

    private static Outline seed() {
        // From the hub down the stalk, around the seed and back, then from hair to hair.
        float hub = 0.06f, hair = 0.44f, notch = 0.2f, stalk = 0.014f;
        float[] stem = {hub, stalk, -0.36f, stalk, -0.42f, 0.036f, -0.62f, 0, -0.42f, -0.036f, -0.36f, -stalk, hub, -stalk};
        int hairs = 9, points = 2 * hairs - 1;
        float[] corners = Arrays.copyOf(stem, stem.length + 2 * points);
        for (int i = 0; i < points; i++) {
            double angle = Math.toRadians(-76 + 152.0 * i / (points - 1));
            float reach = i % 2 == 0 ? hair : notch;
            corners[stem.length + 2 * i] = hub + reach * (float) Math.cos(angle);
            corners[stem.length + 2 * i + 1] = reach * (float) Math.sin(angle);
        }
        return shape(0, corners);
    }

    /** The polygon through {@code corners}, given in leaf's lengths, each corner rounded from {@code cut} away on. */
    private static Outline shape(float cut, float... corners) {
        return Outline.scaled(corners, cut, UNITS);
    }
}
