// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Easing;


/** A low sun's golden sheen on the side of the house facing it: its color and how strong it is, 0 (none) to 1. Immutable. */
final class Sheen {
    /** No sheen, as by day, by night, under dense clouds and in the voice skin. */
    static final Sheen NONE = new Sheen(HouseLight.WARM_WHITE, 0);

    private final int color;
    private final float strength;

    private Sheen(int color, float strength) {
        this.color = color;
        this.strength = strength;
    }

    static Sheen of(int color, float strength) { return new Sheen(color, Easing.clamp01(strength)); }

    int color() { return color; }
    float strength() { return strength; }
}
