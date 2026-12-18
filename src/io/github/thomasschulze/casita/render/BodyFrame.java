// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Pose;

/**
 * Where the house's body is in a pose: its floor's middle shifted by the pose's offset, leaning by its tilt about that
 * point and squashed or stretched by its scale. The house, its face and accents are drawn inside it, and the legs
 * reach up to their hips in it. Lengths are in house widths. Immutable.
 */
final class BodyFrame {
    private final Pose pose;
    private final float cos;
    private final float sin;

    BodyFrame(Pose pose) {
        this.pose = pose;
        double tilt = Math.toRadians(pose.tilt());
        cos = (float) Math.cos(tilt);
        sin = (float) Math.sin(tilt);
    }

    /**
     * Moves {@code painter} into the body of the house drawn with its middle at {@code centerX}, {@code centerY} and
     * {@code houseWidth} wide: afterwards it draws in the house's own lengths, the house's middle at 0, 0.
     */
    void enter(Painter painter, float centerX, float centerY, float houseWidth) {
        painter.translate(centerX + pose.offsetX() * houseWidth, centerY + (pose.offsetY() + CasitaGeometry.FLOOR_Y) * houseWidth);
        painter.rotate(pose.tilt());
        painter.scale(pose.scaleX() * houseWidth, pose.scaleY() * houseWidth);
        painter.translate(0, -CasitaGeometry.FLOOR_Y);
    }

    /** How far the house is squashed or stretched sideways, 1 at its resting width. */
    float scaleX() { return pose.scaleX(); }

    /** How far the house is squashed or stretched up and down, 1 at its resting height. */
    float scaleY() { return pose.scaleY(); }

    /**
     * Where a point of the body lies sideways from the house's resting middle: {@code across} to the right of the floor's
     * middle and {@code down} below it, both measured on the squashed or stretched house before it leans.
     */
    float x(float across, float down) { return pose.offsetX() + across * cos - down * sin; }

    /** Where that point lies below the house's resting middle. */
    float y(float across, float down) { return pose.offsetY() + CasitaGeometry.FLOOR_Y + across * sin + down * cos; }
}
