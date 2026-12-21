// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Easing;


/** How many things of one kind fall on one side of the house at a time, how fast and how large. Immutable. */
final class Swarm {
    final int count;
    /** How fast they fall, in screen heights a second. */
    final float pace;
    /** The smallest and largest radius, as shares of the screen's shorter side. */
    private final float smallest, largest;

    /** How much longer than wide one shows along its path. */
    final float stretch;

    Swarm(int count, float pace, float smallest, float largest, float stretch) {
        this.count = count;
        this.pace = pace;
        this.smallest = smallest;
        this.largest = largest;
        this.stretch = stretch;
    }

    /** The radius on {@code screen} of one as large as {@code size}, from 0 for the smallest to 1 for the largest. */
    float radius(float size, Screen screen) { return screen.side * Easing.mix(smallest, largest, size); }
}
