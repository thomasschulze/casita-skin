// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/**
 * Where a step puts one foot, before the house carries it onto the floor: how far its shoe stands sideways from the
 * foot's own hip, in house widths, and how far its heel is up, 0 flat to 1 on its toe. {@link MoonwalkRoute} turns it
 * into a {@link Foot} on the floor of the scene. Immutable.
 */
final class Stride {
    final float fromHip;
    final float heelLift;

    Stride(float fromHip, float heelLift) {
        this.fromHip = fromHip;
        this.heelLift = heelLift;
    }

    /** A foot right under its hip, its heel {@code heelLift} up. */
    static Stride underHip(float heelLift) { return new Stride(0, heelLift); }
}
