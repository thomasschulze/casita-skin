// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Pose;
import io.github.thomasschulze.casita.animation.RoofLine;

/**
 * Where the house's body is in a pose, for the house drawn with its middle at a given place and size: its floor's
 * middle shifted by the pose's offset, leaning by its tilt about that point, squashed or stretched by its scale, a
 * little lower as the walls bow ({@link HouseShape#heightScale()}) and bent along its spine ({@link HouseShape#axis()}).
 * The house, its face and accents are drawn inside it, and the legs reach up to their hips in it. Body lengths are in
 * house widths at the resting size, before the squash or stretch. Immutable.
 */
final class BodyFrame {
    /** The cosine of a turn below which what sits on the front is no longer drawn, too narrow to keep off its edge. */
    static final float NARROWEST_FACE = 0.06f;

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
    /** The turn of the floor about the upright axis ({@link Pose#turn()}): its cosine, how squarely the front faces you, and its sine. */
    private final float turnCos, turnSin;
    private final boolean turned;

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
        turned = pose.turn() % 360 != 0 || pose.twist() != 0;
        double turn = turned ? Math.toRadians(pose.turn()) : 0;
        turnCos = (float) Math.cos(turn);
        turnSin = (float) Math.sin(turn);
    }

    /** Whether the house is turned or twisted about its upright axis, so it is drawn as a {@link SolidHouse}. */
    boolean turned() { return turned; }
    float turnCos() { return turnCos; }
    float turnSin() { return turnSin; }
    /** How far the house has turned at height {@code y}, in radians: the floor by its turn alone, the roof's tip by all of its twist more. */
    double turnAt(float y) { return Math.toRadians(pose.turn() + pose.twist() * (CasitaGeometry.FLOOR_Y - y) / BentAxis.LENGTH); }
    /** Whether its front shows from height {@code top} down to {@code bottom}, wide enough for what sits on it there. */
    boolean showsFront(float top, float bottom) {
        return !turned || Math.min(Math.cos(turnAt(top)), Math.cos(turnAt(bottom))) > NARROWEST_FACE;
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
        if (!axis.straight()) ride(painter, x, y, x, 1);
    }

    /** Carries the body's point {@code x}, {@code y} to {@code across} at its height, then along the bend, all around it drawn {@code width} as wide. */
    private void ride(Painter painter, float x, float y, float across, float width) {
        painter.save();
        painter.translate(axis.x(across, y), axis.y(across, y));
        painter.rotate(axis.turnDegrees(y));
        if (width != 1) painter.scale(width, 1);
        painter.translate(-x, -y);
    }

    /** Undoes {@link #enterAt}. */
    void leaveAt(Painter painter) {
        if (!axis.straight()) painter.restore();
    }

    /**
     * {@link #enterAt} for what sits on the house's front, which goes with it as the house turns: the point {@code x},
     * {@code y} is first carried to where the turned front has it and then rides the bend there, what is drawn around it as
     * narrow as the front looks at that height. Undo it with {@link #leaveFront}.
     */
    void enterOnFront(Painter painter, float x, float y) {
        if (turned) ride(painter, x, y, acrossOnFront(x, y), frontWidth(y));
        else enterAt(painter, x, y);
    }

    /** How wide the front looks at height {@code y}: 1 facing you, 0 edge-on, less than 0 turned away. */
    float frontWidth(float y) { return turned ? (float) Math.cos(turnAt(y)) : 1; }

    /** Where the turned front has its point {@code x}, {@code y} across the body, before the bend. */
    float acrossOnFront(float x, float y) {
        if (!turned) return x;
        float across = frontWidth(y);
        return x * across + SolidForm.frontShift(across, (float) Math.sin(turnAt(y)));
    }

    /** Undoes {@link #enterOnFront}. */
    void leaveFront(Painter painter) {
        if (turned) painter.restore();
        else leaveAt(painter);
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
     * Where the body's point, in the middle of its depth, {@code bodyX} to the right of its floor's middle and {@code aboveFloor} up from the floor
     * lies in the scene ({@link #enterScene}), sideways from the house's resting middle, as the body turns, bends,
     * leans, squashes and stretches.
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
        return toSceneX(hungAcross(x, y, 1), hungDown(x, y, 1));
    }

    /** Where that point lies in the scene below the house's resting middle. */
    float hungY(float x, float y) {
        return toSceneY(hungAcross(x, y, 1), hungDown(x, y, 1));
    }

    /**
     * How far the roof {@code x} from the house's middle, or the eave beside it, has moved to the right in the scene from
     * where it is on the resting house, in house widths, as the house moves, bends, leans, squashes and dips its tip.
     */
    float roofShiftX(float x) {
        float at = onRoof(x), y = roofY(at), dip = dipShare(at);
        return toSceneX(hungAcross(at, y, dip), hungDown(at, y, dip)) - at;
    }

    /** How far it has moved down. */
    float roofShiftY(float x) {
        float at = onRoof(x), y = roofY(at), dip = dipShare(at);
        return toSceneY(hungAcross(at, y, dip), hungDown(at, y, dip)) - y;
    }

    private static float onRoof(float x) { return Math.max(-RoofLine.EAVE_X, Math.min(RoofLine.EAVE_X, x)); }

    private static float roofY(float x) { return CasitaGeometry.FLOOR_Y - RoofLine.heightAt(x); }

    /** How much of the dip the roof takes part in there: the tip all of it, the eaves none. */
    private static float dipShare(float x) { return (RoofLine.heightAt(x) - RoofLine.EAVE) / (RoofLine.TIP - RoofLine.EAVE); }

    /**
     * Where a point of the outline as it is drawn, bent already, {@code x}, {@code y} in {@link #enter}'s body lengths, lies
     * in the scene ({@link #enterScene}), sideways from the house's resting middle.
     */
    float drawnX(float x, float y) { return toSceneX(x * pose.drawnScaleX(), (y - CasitaGeometry.FLOOR_Y) * scaleY); }

    /** Where that point lies in the scene below the house's resting middle. */
    float drawnY(float x, float y) { return toSceneY(x * pose.drawnScaleX(), (y - CasitaGeometry.FLOOR_Y) * scaleY); }

    /** How far the house has moved sideways in the scene, in house widths. */
    float floorX() { return pose.offsetX(); }

    /** Where a point {@code across} the house's axis and {@code down} from its floor's middle lies in the scene, as the house leans. */
    private float toSceneX(float across, float down) { return pose.offsetX() + across * cos - down * sin; }

    private float toSceneY(float across, float down) { return pose.offsetY() + CasitaGeometry.FLOOR_Y + across * sin + down * cos; }

    /** Where the body's point lies across its axis, {@code dip} of the roof's dip carrying it, 0 to 1. */
    private float hungAcross(float x, float y, float dip) {
        return (axis.x(x, y) + dip * shape.dipX()) * pose.drawnScaleX();
    }

    private float hungDown(float x, float y, float dip) {
        return (axis.y(x, y) + dip * shape.dipY() - CasitaGeometry.FLOOR_Y) * scaleY;
    }

    private float across(float bodyX, float aboveFloor) {
        return hungAcross(bodyX * turnCos, CasitaGeometry.FLOOR_Y - aboveFloor, 0);
    }

    private float down(float bodyX, float aboveFloor) {
        return hungDown(bodyX * turnCos, CasitaGeometry.FLOOR_Y - aboveFloor, 0);
    }
}
