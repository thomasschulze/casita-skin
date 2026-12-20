// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

/** The soft tail a small round thing draws after it as it falls: as wide as the thing, narrowing to a point above and fading out on the way. Immutable. */
final class Tail {
    /** The outline's units in the thing's radius, about a tablet's pixels. */
    static final float UNITS = 10;

    private final float length;
    private final Outline outline;

    /** A tail {@code radii} of the thing's radius long. */
    Tail(float radii) {
        length = radii * UNITS;
        float wide = 0.66f * UNITS;
        outline = Outline.roundedPolygon(new float[] {0, -length, 0.55f * wide, -0.45f * length, wide, 0, 0, 0.8f * wide, -wide, 0, -0.55f * wide, -0.45f * length},
                new float[] {0, 0.3f * length, 0.5f * wide, 0.5f * wide, 0.5f * wide, 0.3f * length});
    }

    /** Draws the tail of a thing around 0, 0 whose radius is {@link #UNITS}, as strong as {@code color} where it leaves the thing. */
    void draw(Painter painter, int color) { painter.fillOutlineGradient(outline, 0, 0, color, 0, -length, color & 0xFFFFFF); }
}
