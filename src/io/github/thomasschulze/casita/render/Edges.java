// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

/** The left and the right edge of the screen: what lies wholly beside them need not be painted. Immutable. */
final class Edges {
    /** No edges, so all is painted. */
    static final Edges NONE = new Edges(Float.NEGATIVE_INFINITY, Float.POSITIVE_INFINITY);

    private final float left, right;

    private Edges(float left, float right) {
        this.left = left;
        this.right = right;
    }

    /** Those of a screen from 0 to {@code width}. */
    static Edges of(float width) { return new Edges(0, width); }

    /** Whether what reaches from {@code left} to {@code right} touches no pixel of the screen. */
    boolean hide(float left, float right) { return right <= this.left || left >= this.right; }
}
