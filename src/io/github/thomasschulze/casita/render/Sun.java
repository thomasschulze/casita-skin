// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Easing;
import io.github.thomasschulze.casita.animation.SkyBodyMotion;
import io.github.thomasschulze.casita.animation.SunPosition;

/**
 * The sun: a disc with a hot core in a tight corona and a wide bloom, and twelve soft rays of uneven length that taper
 * and fade toward their tips, in the place its elevation gives it (see {@link SkyBodyPlace#ofSun}), which {@link
 * ShowLayout#sunAt} hands it. As it moves, the rays turn a little to and fro and breathe, each in its own measure, and
 * the glow swells. Near the horizon it turns red gold and glows wider, and below it, it sinks off the bottom edge of
 * the screen. Behind clouds, fog or rain it loses its rays and its edge but keeps its warmth: a bright, soft core in a
 * wide glow, which melts into a warm patch the thicker they are. Clouds that drift before it never cut it: its core,
 * and behind thicker ones its bloom, lie over them ({@link #drawThroughClouds}). Immutable.
 */
final class Sun {
    static final int RAYS = 12;
    /** How far the rays turn at a full swing, in degrees: half the gap between two rays. */
    private static final float RAY_TURN_DEGREES = 15f;
    /** How much longer the rays reach at most and how much wider the glow swells at a full flare, as a share of their rest size. */
    private static final float RAY_REACH = 0.14f, GLOW_SWELL = 0.12f;
    /** Where the longest ray ends at rest, in disc radii. */
    private static final float LONGEST_RAY = 2.2f;
    /** Each ray's length as a share of the longest's, so no two beside each other match. */
    private static final float[] RAY_LENGTHS = {1, 0.84f, 0.93f, 0.79f, 0.98f, 0.87f, 0.8f, 0.96f, 0.82f, 1, 0.86f, 0.91f};
    /** How far, in degrees, each ray stands off its even place. */
    private static final float[] RAY_OFFSETS = {0, 2.5f, -2, 1.5f, 3, -2.5f, 1, -1.5f, 2, -3, 0.5f, -1};
    /** Where a ray starts, under the disc, and how wide it is to either side, as shares of its length: a streak of light without an edge. */
    private static final float RAY_START = 0.3f, RAY_HALF_WIDTH = 0.12f;
    /** How much of a ray's length can be seen before it has faded out. */
    private static final float RAY_SHOWS = 0.95f;
    /** How far the hot core shines, a little past the disc's edge, in disc radii. */
    private static final float CORE = 1.25f;
    /** How far the corona and the bloom reach, in disc radii, and how strong they are; the low sun's bloom is wider. */
    private static final float CORONA = 2.5f, CORONA_OPACITY = 0.7f, BLOOM = 6.5f, LOW_BLOOM = 9f, BLOOM_OPACITY = 0.42f;

    /** The sun is fully orange at and below the first elevation, in degrees, and its plain gold from the second on. */
    private static final float ORANGE_DEGREES = 0f;
    static final float YELLOW_DEGREES = 10f;
    /** How much sunlight leaves the sun its rays and its hard edge, below how much it has lost both and from how much down it melts into the clouds, to a mere glow at the last. */
    private static final float CLEAR_LIGHT = 0.8f, VEILED_LIGHT = 0.4f, MELTS_FROM = 0.36f, DENSE_LIGHT = 0.2f;
    /** How the disc shows behind clouds: this many times the light they let through, less what the thickest keep to themselves. */
    private static final float DISC_SHOWS = 2, DISC_HIDDEN = 0.12f;
    /**
     * Behind clouds, in disc radii, before it melts and after: how far the soft core shines, the corona and the sheen over
     * the clouds reach; and the bloom's share of the clear sun's. No larger together than the clear sun's light behind clouds was.
     */
    private static final float SOFT_CORE = 1.3f, MELTED_CORE = 2.1f, VEILED_CORONA = 2.6f, MELTED_CORONA = 2.4f, SHEEN = 2f, MELTED_SHEEN = 3f;
    private static final float VEILED_BLOOM = 0.95f, MELTED_BLOOM = 0.86f;
    /** How strong they are, and the bloom over the clouds, the first two of each before it melts and the last after. */
    private static final float SOFT_CORE_OPACITY = 1, MELTED_CORE_OPACITY = 0.2f, VEILED_CORONA_OPACITY = 0.8f, MELTED_CORONA_OPACITY = 0.35f;
    private static final float SHEEN_OPACITY = 0.4f, MELTED_SHEEN_OPACITY = 0.45f, VEILED_BLOOM_OPACITY = 0.26f, MELTED_BLOOM_OPACITY = 0.2f;

    /** How far the rays reach at most, flare included, in disc radii. */
    static float farthestReach() { return LONGEST_RAY * (1 + RAY_REACH); }

    /** How orange the sun is at {@code elevationDegrees}: 1 on the horizon and below, 0 from {@link #YELLOW_DEGREES} up. */
    static float lowness(float elevationDegrees) {
        return Easing.clamp01((YELLOW_DEGREES - elevationDegrees) / (YELLOW_DEGREES - ORANGE_DEGREES));
    }

    /** Whether any of the sun in {@code place}, its rays at their farthest included, shows above the bottom edge at {@code height}. */
    static boolean reachesScreen(SkyBodyPlace place, float height) {
        return place.centerY() - place.radius() * farthestReach() < height;
    }

    /**
     * Draws what of the sun in {@code place} lies behind any clouds, on a screen from 0, 0 to {@code width}, {@code
     * height}, if any of it shows there, as orange as {@code sun}'s elevation makes it; {@link #drawThroughClouds} draws
     * the rest after them. With no clouds between, the two make the whole sun.
     *
     * @param sunlight how much of the sun shows through the weather, 0 to 1
     */
    void draw(Painter painter, SkyBodyPlace place, SunPosition sun, SkyBodyMotion motion, float width, float height, float sunlight) {
        if (sunlight <= 0 || !reachesScreen(place, height)) return;
        float lowness = lowness(sun.elevation()), veil = veil(sunlight), melted = melted(sunlight);
        float r = place.radius(), cx = place.centerX(), cy = place.centerY();
        float shown = shown(sunlight), swell = 1 + GLOW_SWELL * motion.flare(), risen = risen(place, height);
        // Behind clouds the bloom lies over them, but never over the clear sun's disc.
        if (veil == 0) drawBloom(painter, place, lowness, veil, melted, swell, shown * risen);
        float coronaOpacity = veiled(CORONA_OPACITY * shown, VEILED_CORONA_OPACITY, MELTED_CORONA_OPACITY, veil, melted);
        painter.fillGlow(cx, cy, r * veiled(CORONA, VEILED_CORONA, MELTED_CORONA, veil, melted) * swell, Colors.fade(corona(lowness, veil), coronaOpacity * risen));
        if (veil < 1) drawRays(painter, cx, cy, r, motion, Colors.fade(Colors.mix(SunPalette.RAY, SunPalette.LOW_RAY, lowness), 1 - veil), height);
        if (cy - r * CORE >= height) return;
        int core = core(lowness, veil);
        if (veil < 1) {
            int rim = color(SunPalette.RIM, SunPalette.LOW_RIM, SunPalette.VEILED_CORE, SunPalette.LOW_VEILED_CORE, lowness, veil);
            float edge = shown * (1 - veil);
            painter.fillBall(cx, cy, r, 0, 0, Colors.fade(core, edge), Colors.fade(rim, edge));
        }
        if (veil > 0) painter.fillGlow(cx, cy, r * Easing.mix(SOFT_CORE, MELTED_CORE, melted), Colors.fade(core, veil * Easing.mix(SOFT_CORE_OPACITY, MELTED_CORE_OPACITY, melted)));
    }

    /**
     * What of the sun shines through and over the clouds that pass before it, drawn after them: its hot core, behind
     * thick clouds a wider sheen of its light and its bloom.
     */
    void drawThroughClouds(Painter painter, SkyBodyPlace place, SunPosition sun, SkyBodyMotion motion, float height, float sunlight) {
        if (sunlight <= 0 || !reachesScreen(place, height)) return;
        float lowness = lowness(sun.elevation()), veil = veil(sunlight), melted = melted(sunlight), shown = shown(sunlight);
        if (veil > 0) drawBloom(painter, place, lowness, veil, melted, 1 + GLOW_SWELL * motion.flare(), risen(place, height));
        if (place.centerY() - place.radius() * CORE >= height) return;
        // Behind thicker clouds the sheen takes some of the corona's gold, behind dense ones their peach cream.
        int sheen = meltedInto(Colors.mix(core(lowness, veil), corona(lowness, veil), melted), lowness, melted);
        float radius = veiled(CORE, SHEEN, MELTED_SHEEN, veil, melted), opacity = veiled(shown, SHEEN_OPACITY, MELTED_SHEEN_OPACITY, veil, melted);
        painter.fillGlow(place.centerX(), place.centerY(), place.radius() * radius, Colors.fade(sheen, opacity));
    }

    /** The light of a sun as low as {@code lowness} behind clouds, which gathers on those that drift before it. */
    static int veiledLight(float lowness) { return core(lowness, 1); }

    private static void drawBloom(Painter painter, SkyBodyPlace place, float lowness, float veil, float melted, float swell, float strength) {
        int bloom = meltedInto(color(SunPalette.BLOOM, SunPalette.LOW_BLOOM, SunPalette.VEILED_GLOW, SunPalette.LOW_VEILED_GLOW, lowness, veil), lowness, melted);
        float opacity = veiled(BLOOM_OPACITY, VEILED_BLOOM_OPACITY, MELTED_BLOOM_OPACITY, veil, melted);
        float radius = place.radius() * Easing.mix(BLOOM, LOW_BLOOM, lowness) * veiled(1, VEILED_BLOOM, MELTED_BLOOM, veil, melted) * swell;
        painter.fillGlow(place.centerX(), place.centerY(), radius, Colors.fade(bloom, opacity * strength));
    }

    /** The clear sun's {@code clear}, mixed by {@code veil} into its value behind clouds, which goes from {@code veiled} to {@code melted} as it melts into them. */
    private static float veiled(float clear, float veiled, float melted, float veil, float melting) { return Easing.mix(clear, Easing.mix(veiled, melted, melting), veil); }

    /** {@code color} turned, as far as the sun has {@code melted} into dense clouds, to the peach cream of its light over them. */
    private static int meltedInto(int color, float lowness, float melted) {
        if (melted <= 0) return color;
        return Colors.mix(color, Colors.mix(SunPalette.MELTED_GLOW, SunPalette.LOW_MELTED_GLOW, lowness), melted);
    }

    private static int core(float lowness, float veil) { return color(SunPalette.CORE, SunPalette.LOW_CORE, SunPalette.VEILED_CORE, SunPalette.LOW_VEILED_CORE, lowness, veil); }

    private static int corona(float lowness, float veil) { return color(SunPalette.CORONA, SunPalette.LOW_CORONA, SunPalette.VEILED_GLOW, SunPalette.LOW_VEILED_GLOW, lowness, veil); }

    /** The clear sun's color, high or low, mixed by {@code veil} into the veiled sun's, as low. */
    private static int color(int high, int low, int veiledHigh, int veiledLow, float lowness, float veil) {
        return Colors.mix(Colors.mix(high, low, lowness), Colors.mix(veiledHigh, veiledLow, lowness), veil);
    }

    /** How far the weather has taken the sun's rays and its hard edge, 0 to 1. */
    private static float veil(float sunlight) { return 1 - Easing.smooth((sunlight - VEILED_LIGHT) / (CLEAR_LIGHT - VEILED_LIGHT)); }

    /** How far the sun has melted into the clouds, 0 to 1. */
    private static float melted(float sunlight) { return Easing.smooth((MELTS_FROM - sunlight) / (MELTS_FROM - DENSE_LIGHT)); }

    private static float shown(float sunlight) { return Easing.clamp01(DISC_SHOWS * sunlight - DISC_HIDDEN); }

    /** How far the sun in {@code place} has risen above the bottom edge at {@code height}, 0 to 1: its glow is wider than its rays, so it goes down to nothing as the last of them does. */
    static float risen(SkyBodyPlace place, float height) { return Easing.smooth((height - place.centerY()) / (place.radius() * farthestReach()) + 1); }

    /** The rays that show above the bottom edge at {@code height}. */
    private static void drawRays(Painter painter, float cx, float cy, float r, SkyBodyMotion motion, int color, float height) {
        for (int i = 0; i < RAYS; i++) {
            float degrees = 360f * i / RAYS + RAY_OFFSETS[i] + RAY_TURN_DEGREES * motion.swing();
            // Each ray reaches out in its own measure.
            float breath = motion.flare() * (0.65f + 0.35f * Easing.noise(i, RAYS)) * RAY_REACH;
            float length = r * LONGEST_RAY * RAY_LENGTHS[i] * (1 + breath);
            if (cy > height && cy + RAY_SHOWS * length * (float) Math.sin(Math.toRadians(degrees)) > height) continue;
            painter.save();
            painter.translate(cx, cy);
            painter.rotate(degrees);
            painter.scale((1 - RAY_START) / 2 * length, RAY_HALF_WIDTH * length);
            painter.fillGlow((1 + RAY_START) / (1 - RAY_START), 0, 1, color);
            painter.restore();
        }
    }
}
