// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Pose;

/**
 * Where the house's body is in a pose, for the house drawn with its middle at a given place and size: its floor's
 * middle shifted by the pose's offset, leaning by its tilt about that point, squashed or stretched by its scale, a
 * little lower as the walls bow ({@link HouseShape#heightScale()}) and bent along its spine ({@link HouseShape#axis()}).
 * The house, its face and accents are drawn inside it, and the legs reach up to their hips in it. Body lengths are in
 * house widths at the resting size, before the squash or stretch. Immutable.
 */
final class BodyFrame {
    private final Pose pose;
    private final HouseShape shape;
    private final BentAxis axis;
    private final float centerX;
    private final float centerY;
    private final float houseWidth;
    /** The pose's height after the walls' bow takes its share. */
    private final float scaleY;
    private final float cos;
    private final float sin;

    /** The body of the house in {@code pose}, drawn with its middle at {@code centerX}, {@code centerY} and {@code houseWidth} wide. */
    BodyFrame(Pose pose, float centerX, float centerY, float houseWidth) {
        this.pose = pose;
        this.shape = HouseShape.of(pose);
        this.axis = shape.axis();
        this.centerX = centerX;
        this.centerY = centerY;
        this.houseWidth = houseWidth;
        this.scaleY = pose.drawnScaleY() * shape.heightScale();
        double tilt = Math.toRadians(pose.tilt());
        cos = (float) Math.cos(tilt);
        sin = (float) Math.sin(tilt);
    }

    /** The house's outline in this pose. */
    HouseShape shape() { return shape; }

    /**
     * Moves {@code painter} into the body: afterwards it draws in body lengths, the house's middle at 0, 0. The body's
     * outline is bent already; a feature that should ride the bend is drawn between {@link #enterAt} and {@link #leaveAt}.
     */
    void enter(Painter painter) {
        painter.translate(centerX + pose.offsetX() * houseWidth, centerY + (pose.offsetY() + CasitaGeometry.FLOOR_Y) * houseWidth);
        painter.rotate(pose.tilt());
        painter.scale(pose.drawnScaleX() * houseWidth, scaleY * houseWidth);
        painter.translate(0, -CasitaGeometry.FLOOR_Y);
    }

    /**
     * Moves {@code painter}, already in the body ({@link #enter}), so that what it draws around the body's point {@code
     * x}, {@code y} keeps its shape and rides the bend: carried to where the spine takes that point and turned as far as
     * the body turns there. Nothing changes while the body is straight. Undo it with {@link #leaveAt}.
     */
    void enterAt(Painter painter, float x, float y) {
        if (axis.straight()) return;
        painter.save();
        painter.translate(axis.x(x, y), axis.y(x, y));
        painter.rotate(axis.turnDegrees(y));
        painter.translate(-x, -y);
    }

    /** Undoes {@link #enterAt}. */
    void leaveAt(Painter painter) {
        if (!axis.straight()) painter.restore();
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
     * and scale. The bend is left out: it turns the top of the body and not its bulk.
     */
    double angleInBody(float screenDx, float screenDy) {
        double dx = (screenDx * cos + screenDy * sin) * pose.drawnScaleX();
        double dy = (-screenDx * sin + screenDy * cos) * scaleY;
        return Math.hypot(dx, dy) > 0 ? Math.atan2(dy, dx) : Double.NaN;
    }

    /**
     * Where the body's point {@code bodyX} to the right of its floor's middle and {@code aboveFloor} up from the floor
     * lies in the scene ({@link #enterScene}), sideways from the house's resting middle, as the body bends, leans,
     * squashes and stretches.
     */
    float sceneX(float bodyX, float aboveFloor) {
        return toSceneX(across(bodyX, aboveFloor), down(bodyX, aboveFloor));
    }

    /** Where that point lies in the scene below the house's resting middle. */
    float sceneY(float bodyX, float aboveFloor) {
        return toSceneY(across(bodyX, aboveFloor), down(bodyX, aboveFloor));
    }

    /**
     * Where something hung at the body's point {@code x}, {@code y} (body lengths, the house's middle at 0, 0) lies in the
     * scene ({@link #enterScene}), sideways from the house's resting middle: carried by the roof's dip and the bend as
     * what hangs on the roof is, then leaning, squashing and stretching with the body.
     */
    float hungX(float x, float y) {
        return toSceneX(hungAcross(x, y), hungDown(x, y));
    }

    /** Where that point lies in the scene below the house's resting middle. */
    float hungY(float x, float y) {
        return toSceneY(hungAcross(x, y), hungDown(x, y));
    }

    /** How far the house has moved sideways in the scene, in house widths. */
    float floorX() { return pose.offsetX(); }

    /** Where a point {@code across} the house's axis and {@code down} from its floor's middle lies in the scene, as the house leans. */
    private float toSceneX(float across, float down) { return pose.offsetX() + across * cos - down * sin; }

    private float toSceneY(float across, float down) { return pose.offsetY() + CasitaGeometry.FLOOR_Y + across * sin + down * cos; }

    private float hungAcross(float x, float y) {
        return (axis.x(x, y) + shape.dipX()) * pose.drawnScaleX();
    }

    private float hungDown(float x, float y) {
        return (axis.y(x, y) + shape.dipY() - CasitaGeometry.FLOOR_Y) * scaleY;
    }

    private float across(float bodyX, float aboveFloor) {
        return axis.x(bodyX, CasitaGeometry.FLOOR_Y - aboveFloor) * pose.drawnScaleX();
    }

    private float down(float bodyX, float aboveFloor) {
        return (axis.y(bodyX, CasitaGeometry.FLOOR_Y - aboveFloor) - CasitaGeometry.FLOOR_Y) * scaleY;
    }
}
