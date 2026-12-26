// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

/** The screen the screensaver draws on, from 0, 0 to its width and height. Immutable. */
final class Screen {
    final float width, height;
    /** How long its shorter side is, which most things in the sky are measured in. */
    final float side;
    final Edges edges;

    private Screen(float width, float height) {
        this.width = width;
        this.height = height;
        side = Math.min(width, height);
        edges = Edges.of(width);
    }

    static Screen of(float width, float height) { return new Screen(width, height); }

    /** Whether this is a screen {@code width} by {@code height}. */
    boolean isSized(float width, float height) { return this.width == width && this.height == height; }
}
