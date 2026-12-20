// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Pose;

/**
 * How far the house's walls bow out when it squashes flat, as a soft body's sides do: worked out from the pose's
 * squash alone, so every squash bows them and none needs to say so. A stretch keeps them straight, and a squash
 * gentler than {@link #FROM}, such as a breath or a nod, too, so the resting outline stays the resting outline. The
 * house drawn with bowed walls is that much lower, so its area stays as it was (see {@link HouseShape#heightScale()}).
 */
final class WallBulge {
    /** The squash, as {@code Pose.Builder.squashOrStretch} takes it, from which the walls start to bow. */
    static final float FROM = 0.03f;
    /** How far the walls' control points lie out per unit of squash past {@link #FROM}, in house widths. */
    private static final float PER_SQUASH = 0.5f;
    /** The most the control points lie out; the walls bulge half of it. */
    static final float MAX = 0.06f;

    private WallBulge() {}

    /**
     * How far out the walls' control points lie in {@code pose}, in house widths: 0 for straight walls, up to
     * {@link #MAX}. The squash is read from the pose's height against its width, whether or not it is mirrored.
     */
    static float of(Pose pose) {
        float width = Math.abs(pose.scaleX()), height = pose.scaleY();
        if (!(width > 1e-3f) || !(height > 0)) return 0;
        float squash = (float) Math.sqrt(height / width) - 1;
        return Math.min(MAX, PER_SQUASH * Math.max(0, -squash - FROM));
    }
}
