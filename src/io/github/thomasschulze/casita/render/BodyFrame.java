// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Pose;

/**
 * Where the house's body is in a pose, for the house drawn with its middle at a given place and size: its floor's
 * middle shifted by the pose's offset, leaning by its tilt about that point and squashed or stretched by its scale,
 * its width narrowed, and mirrored past a quarter turn, as far as the pose has turned it ({@link Pose#flatWidth()}).
 * The house, its face and accents are drawn inside it, and the legs reach up to their hips in it. Body lengths are
 * in house widths at the resting size, before the squash, stretch and turn. Immutable.
 */
final class BodyFrame {
    private final Pose pose;
    private final float centerX;
    private final float centerY;
    private final float houseWidth;
    /**
     * How wide the body is drawn, as a share of the house's resting width: its stretch as it looks while turned,
     * negative while mirrored.
     */
    private final float width;
    private final float cos;
    private final float sin;

    /**
     * The body of the house in {@code pose} as the flat look draws it, narrowed by its turn, with its middle at
     * {@code centerX}, {@code centerY} and {@code houseWidth} wide.
     */
    BodyFrame(Pose pose, float centerX, float centerY, float houseWidth) {
        this(pose, centerX, centerY, houseWidth, pose.flatWidth());
    }

    /**
     * The body of the house in {@code pose} leaning, squashed and stretched but never narrowed by its turn, for what the
     * solid look lays on in 2D: the accents around the house, which stay flat, and the lean and sideways shift its
     * solid legs' hips take on ({@link #restingFloorX}, {@link #restingFloorY}).
     */
    static BodyFrame withoutTurn(Pose pose, float centerX, float centerY, float houseWidth) {
        return new BodyFrame(pose, centerX, centerY, houseWidth, pose.scaleX());
    }

    private BodyFrame(Pose pose, float centerX, float centerY, float houseWidth, float width) {
        this.pose = pose;
        this.centerX = centerX;
        this.centerY = centerY;
        this.houseWidth = houseWidth;
        this.width = width;
        double tilt = Math.toRadians(pose.tilt());
        cos = (float) Math.cos(tilt);
        sin = (float) Math.sin(tilt);
    }

    /** Moves {@code painter} into the body: afterwards it draws in body lengths, the house's middle at 0, 0. */
    void enter(Painter painter) {
        enterFloor(painter);
        painter.scale(width * houseWidth, pose.scaleY() * houseWidth);
        painter.translate(0, -CasitaGeometry.FLOOR_Y);
    }

    /**
     * Moves {@code painter} onto the middle of the body's floor, shifted and leaning as the pose says, still at the
     * page's size: the point both looks turn the house about, so the solid house and its flat legs and accents stay
     * together. {@link #enter} goes on from here.
     */
    void enterFloor(Painter painter) {
        painter.translate(centerX + pose.offsetX() * houseWidth, centerY + (pose.offsetY() + CasitaGeometry.FLOOR_Y) * houseWidth);
        painter.rotate(pose.tilt());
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
     * Moves {@code painter} onto the middle of the resting floor: afterwards it draws in house widths, upright and at the
     * resting size, where the solid look stands its board and its shoes. {@link #restingFloorX} and {@link
     * #restingFloorY} say where the body's leaning floor lies on it.
     */
    void enterRestingFloor(Painter painter) {
        enterScene(painter);
        painter.translate(0, CasitaGeometry.FLOOR_Y);
    }

    /**
     * Where the point {@code floorX}, {@code floorY} on the body's floor ({@link #enterFloor}, in house widths, y down)
     * lies on the resting floor ({@link #enterRestingFloor}), sideways from its middle, as the body is shifted and leans.
     */
    float restingFloorX(float floorX, float floorY) {
        return pose.offsetX() + floorX * cos - floorY * sin;
    }

    /** Where that point lies on the resting floor below its middle, y down: negative is up. */
    float restingFloorY(float floorX, float floorY) {
        return pose.offsetY() + floorX * sin + floorY * cos;
    }

    /**
     * Where the body's point {@code bodyX} to the right of its floor's middle and {@code aboveFloor} up from the floor
     * lies in the scene ({@link #enterScene}), sideways from the house's resting middle, as the body leans, squashes and
     * stretches.
     */
    float sceneX(float bodyX, float aboveFloor) {
        float across = bodyX * width, down = -aboveFloor * pose.scaleY();
        return pose.offsetX() + across * cos - down * sin;
    }

    /** Where that point lies in the scene below the house's resting middle. */
    float sceneY(float bodyX, float aboveFloor) {
        float across = bodyX * width, down = -aboveFloor * pose.scaleY();
        return pose.offsetY() + CasitaGeometry.FLOOR_Y + across * sin + down * cos;
    }
}
