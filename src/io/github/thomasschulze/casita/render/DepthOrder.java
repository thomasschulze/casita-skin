// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

/**
 * A fixed group of {@link SeenPart}s drawn far to near, the painter's way of hiding what lies behind: right for parts
 * that do not reach round one another, such as two shoes or the wheels under a board. Sorts its own array in place,
 * so a frame allocates nothing. Main thread only.
 */
final class DepthOrder {
    private final SeenPart[] parts;

    DepthOrder(SeenPart... parts) {
        if (parts.length == 0) throw new IllegalArgumentException("a group needs a part");
        this.parts = parts.clone();
    }

    /** Draws every part, {@code opacity} visible, the farthest first; parts at the same depth keep the order they were last drawn in. */
    void drawFarToNear(Painter painter, float opacity) {
        // Insertion sort: a handful of parts, mostly in last frame's order already.
        for (int i = 1; i < parts.length; i++) {
            SeenPart part = parts[i];
            float depth = part.depth();
            int j = i - 1;
            while (j >= 0 && parts[j].depth() > depth) {
                parts[j + 1] = parts[j];
                j--;
            }
            parts[j + 1] = part;
        }
        for (SeenPart part : parts) part.draw(painter, opacity);
    }
}
