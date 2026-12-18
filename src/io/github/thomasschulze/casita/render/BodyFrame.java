// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Pose;

/**
 * Where the house's body is in a pose, for the house drawn with its middle at a given place and size: its floor's
 * middle shifted by the pose's offset, leaning by its tilt about that point and squashed or stretched by its scale.
 * The house, its face and accents are drawn inside it, and the legs reach up to their hips in it. Body lengths are in
 * house widths at the resting size, before the squash or stretch. Immutable.
 */
final class BodyFrame {
    private final Pose pose;
    private final float centerX;
    private final float centerY;
    private final float houseWidth;
    private final float cos;
    private final float sin;

    /** The body of the house in {@code pose}, drawn with its middle at {@code centerX}, {@code centerY} and {@code houseWidth} wide. */
    BodyFrame(Pose pose, float centerX, float centerY, float houseWidth) {
        this.pose = pose;
        this.centerX = centerX;
        this.centerY = centerY;
        this.houseWidth = houseWidth;
        double tilt = Math.toRadians(pose.tilt());
        cos = (float) Math.cos(tilt);
        sin = (float) Math.sin(tilt);
    }

    /** Moves {@code painter} into the body: afterwards it draws in body lengths, the house's middle at 0, 0. */
    void enter(Painter painter) {
        painter.translate(centerX + pose.offsetX() * houseWidth, centerY + (pose.offsetY() + CasitaGeometry.FLOOR_Y) * houseWidth);
        painter.rotate(pose.tilt());
        painter.scale(pose.scaleX() * houseWidth, pose.scaleY() * houseWidth);
        painter.translate(0, -CasitaGeometry.FLOOR_Y);
    }

    /**
     * Moves {@code painter} into the scene around the body: afterwards it draws in house widths, upright and at the
     * resting size, the house's resting middle at 0, 0. {@link #sceneX} and {@link #sceneY} say where the body's points
     * lie in it.
     */
    void enterScene(Painter painter) {
        painter.translate(centerX, centerY);
        painter.scale(houseWidth, houseWidth);
    }

    /**
     * The direction in the body, in radians (0 is right, pi / 2 down), in which its farthest point is the one that
     * reaches farthest along {@code screenDx}, {@code screenDy} on screen, or NaN if the body is squeezed flat. It is
     * that direction turned back by the lean, then through the squash or stretch: the transpose of the body's own turn
     * and scale.
     */
    double angleInBody(float screenDx, float screenDy) {
        double dx = (screenDx * cos + screenDy * sin) * pose.scaleX();
        double dy = (-screenDx * sin + screenDy * cos) * pose.scaleY();
        return Math.hypot(dx, dy) > 0 ? Math.atan2(dy, dx) : Double.NaN;
    }

    /**
     * Where the body's point {@code bodyX} to the right of its floor's middle and {@code aboveFloor} up from the floor
     * lies in the scene ({@link #enterScene}), sideways from the house's resting middle, as the body leans, squashes and
     * stretches.
     */
    float sceneX(float bodyX, float aboveFloor) {
        float across = bodyX * pose.scaleX(), down = -aboveFloor * pose.scaleY();
        return pose.offsetX() + across * cos - down * sin;
    }

    /** Where that point lies in the scene below the house's resting middle. */
    float sceneY(float bodyX, float aboveFloor) {
        float across = bodyX * pose.scaleX(), down = -aboveFloor * pose.scaleY();
        return pose.offsetY() + CasitaGeometry.FLOOR_Y + across * sin + down * cos;
    }
}
