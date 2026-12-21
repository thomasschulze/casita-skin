// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/**
 * Where a step puts one foot, before the house carries it onto the floor: how far its shoe stands sideways from the
 * foot's own hip, in house widths, how far its heel is up and how far it stands on the tips of its toes, each 0 to 1 (see
 * {@link Foot}). {@link MoonwalkRoute} turns it into a {@link Foot} on the floor of the scene. Immutable.
 */
final class Stride {
    final float fromHip;
    final float heelLift;
    final float onTip;

    Stride(float fromHip, float heelLift) { this(fromHip, heelLift, 0); }

    Stride(float fromHip, float heelLift, float onTip) {
        this.fromHip = fromHip;
        this.heelLift = heelLift;
        this.onTip = onTip;
    }

    /** A foot right under its hip, its heel {@code heelLift} up and {@code onTip} on the tips of its toes. */
    static Stride underHip(float heelLift, float onTip) { return new Stride(0, heelLift, onTip); }
}
