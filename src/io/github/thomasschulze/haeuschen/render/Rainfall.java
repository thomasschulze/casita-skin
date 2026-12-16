// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.haeuschen.render;

/** How hard it rains: heavy rain falls in longer, thicker streaks. */
enum Rainfall {
    LIGHT(0.045f, 0.0026f),
    HEAVY(0.065f, 0.0034f);

    /** A streak's length and width, as shares of the screen's shorter side. */
    final float length;
    final float width;

    Rainfall(float length, float width) {
        this.length = length;
        this.width = width;
    }
}
