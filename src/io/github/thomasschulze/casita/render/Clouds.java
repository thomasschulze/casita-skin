// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Easing;

/**
 * Rounded, shaded clouds drifting slowly across the sky at three depths and coming round again off the screen: the far
 * ones small, pale and slow. In fair weather a few of them leave the sky open; an overcast sky closes with a ceiling
 * ({@link CloudDeck}), below which a few larger clouds hang lower, darker and faster, and in a storm thunderheads tower
 * up into it. On a portrait screen they spread lower and two more join them, so the overcast reaches from the top down to
 * the roof. Each floats up and down a little and its billows swell and settle, each at a pace of its own. They are
 * opaque, lit by the frame's {@link CloudLight}. The same clouds every time. Immutable.
 */
final class Clouds {
    /** One cloud's place: where it starts on its track, its base's height and its size as shares of the screen and of its shorter side. */
    private static final class Place {
        final CloudShape shape;
        final int depth;
        /** 1, or -1 for the shape's mirror image. */
        final int facing;
        final float start, y, size;

        Place(CloudShape shape, int depth, int facing, float start, float y, float size) {
            this.shape = shape;
            this.depth = depth;
            this.facing = facing;
            this.start = start;
            this.y = y;
            this.size = size;
        }
    }

    /** A fair sky's clouds; the first few are drawn, so any number of them looks arranged. */
    private static final Place[] FAIR = {
        new Place(CloudShape.HEAP, 2, 1, 0.16f, 0.35f, 0.21f),
        new Place(CloudShape.LONG, 1, 1, 0.68f, 0.17f, 0.13f),
        new Place(CloudShape.STREAK, 0, -1, 0.42f, 0.10f, 0.10f),
        new Place(CloudShape.PUFF, 1, -1, 0.90f, 0.44f, 0.12f),
        new Place(CloudShape.STREAK, 0, 1, 0.05f, 0.55f, 0.11f),
    };
    /**
     * An overcast sky's, before its ceiling: fewer than a fair sky's, larger and lower, big, medium and small. Their base
     * lies below the top edge by the ceiling's depth and this share of the screen's shorter side.
     */
    private static final Place[] COVER = {
        new Place(CloudShape.HEAP, 2, 1, 0.08f, 0.17f, 0.30f),
        new Place(CloudShape.LONG, 1, -1, 0.56f, 0.10f, 0.22f),
        new Place(CloudShape.PUFF, 1, 1, 0.86f, 0.19f, 0.14f),
        new Place(CloudShape.HEAP, 2, -1, 0.38f, 0.14f, 0.25f),
    };
    /** A storm's: thunderheads towering up into a low, dark ceiling, and heavy clouds before it. */
    private static final Place[] STORM = {
        new Place(CloudShape.TOWER, 1, 1, 0.12f, 0.17f, 0.19f),
        new Place(CloudShape.HEAP, 2, -1, 0.44f, 0.16f, 0.30f),
        new Place(CloudShape.TOWER, 1, -1, 0.70f, 0.15f, 0.17f),
        new Place(CloudShape.LONG, 2, 1, 0.90f, 0.06f, 0.30f),
    };
    /**
     * On a portrait screen, an overcast sky's clouds lower down, over the band between the ceiling and the roof: their base
     * lies this share of the screen's height down, about the height of the roof's tip.
     */
    private static final Place[] TALL = {
        new Place(CloudShape.LONG, 1, 1, 0.30f, 0.36f, 0.26f),
        new Place(CloudShape.PUFF, 2, -1, 0.74f, 0.38f, 0.22f),
    };
    /** From how much taller than wide, as a share of its width, a screen is a portrait one that gets them. */
    private static final float TALL_FROM = 0.25f;
    /** The most clouds a fair, an overcast and a stormy sky has, and an overcast sky that does not pour. */
    static final int FAIR_MAX = FAIR.length, COVER_MAX = COVER.length, STORM_MAX = STORM.length, COVER_CALM = COVER_MAX - 1;

    /** Seconds a cloud takes for its track, by depth; each takes a little longer than the one before it, so they never meet the same way again. */
    private static final float[] LAP_SECONDS = {620, 400, 260};
    /** How much of the light a cloud's lit side takes under a closed sky, against the rest of its shade. */
    private static final float CLOSED_LIT = 0.6f;
    /** How far a billow swells and settles. */
    private static final float SWELL = 0.03f;
    /**
     * On a screen taller than wide, how much of its height beyond its width the clouds under a closed sky hang lower, by
     * depth: the nearer the lower, so with the clouds of {@link #TALL} they fill the band between the ceiling and the roof.
     */
    private static final float[] TALL_DROP = {0.02f, 0.04f, 0.22f};

    private final CloudDeck deck = new CloudDeck();

    /** Draws the ceiling of an overcast sky and as many clouds as {@code look} has before it, drifting at its pace. */
    void draw(Painter painter, float width, float height, float seconds, WeatherLook look, CloudLight light) {
        deck.draw(painter, width, height, seconds, look, light);
        // Under a closed sky the clouds hang below its ceiling, measured in the shorter side, as large as they are; on a
        // tall screen from where the ceiling ends on a wide one, so the deck, hanging deeper there, overlaps their crowns.
        boolean closed = look.ceiling > 0;
        Place[] places = look.storm ? STORM : closed ? COVER : FAIR;
        float side = Math.min(width, height), ceiling = look.ceiling * side, taller = closed ? height - side : 0;
        boolean tall = taller > TALL_FROM * side;
        for (int depth = 0; depth < CloudLight.DEPTHS; depth++) {
            for (int i = 0; i < look.clouds; i++) {
                Place place = places[i];
                if (place.depth == depth) drawPlaced(painter, place, i, ceiling + TALL_DROP[depth] * taller + place.y * (closed ? side : height), side, width, height, seconds, look, light);
            }
            if (!tall) continue;
            // Counted on from the most clouds any sky has, so they keep their pace when the rain grows heavier.
            for (int k = 0; k < TALL.length; k++) {
                if (TALL[k].depth == depth) drawPlaced(painter, TALL[k], COVER_MAX + k, TALL[k].y * height, side, width, height, seconds, look, light);
            }
        }
    }

    /** The cloud at {@code place}, the {@code index}th, drifting along its track with its base {@code base} down from the top edge. */
    private static void drawPlaced(Painter painter, Place place, int index, float base, float side, float width, float height, float seconds, WeatherLook look,
            CloudLight light) {
        float size = place.size * side, reach = place.shape.reach * (1 + 2 * SWELL) * size, lap = LAP_SECONDS[place.depth] * (1 + 0.06f * index);
        float x = Easing.fraction(place.start + seconds * look.cloudPace / lap) * (width + 2 * reach) - reach;
        float y = base + 0.04f * size * Easing.wave(seconds, 31 + 5 * index);
        // Under a closed sky the light comes from everywhere, so no edge catches it.
        drawCloud(painter, place, index, x, y, size, height, seconds, light, look.ceiling <= 0);
    }

    /**
     * One cloud; under an {@code open} sky its near crowns catch the light on their edge and gather it, under a closed
     * one its lit side is dimmer, so it stands darker before the ceiling.
     */
    private static void drawCloud(Painter painter, Place place, int index, float x, float y, float size, float height, float seconds, CloudLight light, boolean open) {
        int depth = place.depth, facing = place.facing;
        boolean rimmed = open && depth > 0;
        float down = y / height, middle = y - 0.4f * size, scale = size / CloudLobe.DRAWN;
        double toward = Math.toRadians(light.degreesToward(x, middle));
        float dx = facing * (float) Math.cos(toward), dy = (float) Math.sin(toward);
        int shade = light.shade(depth, down);
        CloudLobe[] lobes = place.shape.lobes;
        for (int i = 0; i < lobes.length; i++) {
            CloudLobe lobe = lobes[i];
            float swell = 1 + SWELL * Easing.wave(seconds, 9 + 7 * Easing.noise(index * 8 + i, 21));
            painter.save();
            painter.translate(x + facing * lobe.middle * size, y);
            painter.scale(facing * scale * swell, scale * swell);
            if (i == 0 && rimmed) lobe.rim(painter, dx, dy, light.rim(depth, down));
            // About the billow's middle.
            float nearSun = light.nearSun(x + facing * lobe.middle * size, y - 0.3f * size, lobe.half * size);
            int lit = i == 0 ? light.crown(depth, down, nearSun) : light.billow(depth, down, nearSun);
            lobe.fill(painter, dx, dy, open ? lit : Colors.mix(shade, lit, CLOSED_LIT), shade);
            // The far ones are too small and pale for it to show, and under a closed sky no light gathers.
            if (i == 0 && rimmed) lobe.gleam(painter, dx, dy, light.gleam(depth, down));
            painter.restore();
        }
    }
}
