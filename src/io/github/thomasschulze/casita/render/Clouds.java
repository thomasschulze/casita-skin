// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Easing;

/**
 * Rounded, shaded clouds drifting slowly across the sky at three depths and coming round again off the screen: the far
 * ones small, pale and slow. In fair weather a few of them leave the sky open; an overcast sky closes with a ceiling
 * ({@link CloudDeck}), below which a few larger clouds hang lower, darker and faster, and in a storm thunderheads tower
 * up into it. Each floats up and down a little and its billows swell and settle, each at a pace of its own. They are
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
    /** The most clouds a fair, an overcast and a stormy sky has, and an overcast sky that does not pour. */
    static final int FAIR_MAX = FAIR.length, COVER_MAX = COVER.length, STORM_MAX = STORM.length, COVER_CALM = COVER_MAX - 1;

    /** Seconds a cloud takes for its track, by depth; each takes a little longer than the one before it, so they never meet the same way again. */
    private static final float[] LAP_SECONDS = {620, 400, 260};
    /** How much of the light a cloud's lit side takes under a closed sky, against the rest of its shade. */
    private static final float CLOSED_LIT = 0.6f;
    /** How far a billow swells and settles. */
    private static final float SWELL = 0.03f;

    private final CloudDeck deck = new CloudDeck();

    /** Draws the ceiling of an overcast sky and as many clouds as {@code look} has before it, drifting at its pace. */
    void draw(Painter painter, float width, float height, float seconds, WeatherLook look, CloudLight light) {
        deck.draw(painter, width, height, seconds, look, light);
        // Under a closed sky the clouds hang below its ceiling, measured in the shorter side, as large as they are.
        boolean closed = look.ceiling > 0;
        Place[] places = look.storm ? STORM : closed ? COVER : FAIR;
        float side = Math.min(width, height);
        for (int depth = 0; depth < CloudLight.DEPTHS; depth++) {
            for (int i = 0; i < look.clouds; i++) {
                Place place = places[i];
                if (place.depth != depth) continue;
                float size = place.size * side, reach = place.shape.reach * (1 + 2 * SWELL) * size, lap = LAP_SECONDS[depth] * (1 + 0.06f * i);
                float x = Easing.fraction(place.start + seconds * look.cloudPace / lap) * (width + 2 * reach) - reach;
                float y = look.ceiling * side + place.y * (closed ? side : height) + 0.04f * size * Easing.wave(seconds, 31 + 5 * i);
                // Under a closed sky the light comes from everywhere, so no edge catches it.
                drawCloud(painter, place, i, x, y, size, height, seconds, light, !closed);
            }
        }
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
