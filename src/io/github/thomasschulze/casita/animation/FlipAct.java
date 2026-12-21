// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/**
 * A somersault: crouches and stays crouched until it springs off tall, turns a full circle about its middle in the
 * air, lands squashed, holds it a moment as the impact, and wobbles from the touchdown on.
 */
final class FlipAct implements Act {
    /** How long the crouch takes to reach its deepest; it holds there until take-off. */
    private static final long CROUCH_MS = 380;
    static final long TAKE_OFF_MS = 520;
    static final long AIR_MS = 1000;
    static final long LAND_MS = 380;
    static final float LIFT = 0.14f;
    /** The house draws itself a little smaller in the air, so its corners stay inside the figure's room as it turns; upright it is its own size. */
    static final float AIR_SHRINK = 0.16f;
    /** How far from upright, in degrees, the house is as small as it gets: on the diagonal, where its corners reach farthest. */
    private static final float SMALLEST_FROM_DEGREES = 45;
    /** The share of the air at either end the house spends upright: it rises before it turns and lands after. */
    private static final float TURN_MARGIN = 0.15f;
    /**
     * The squash's keys, in ms: crouched and held until take-off, sprung tall early in the air, natural at the top,
     * tall again as it comes down, squashed just after landing and held so, and at rest.
     */
    private static final float[] SQUASH_AT = {
        0, CROUCH_MS, TAKE_OFF_MS, TAKE_OFF_MS + 120, TAKE_OFF_MS + AIR_MS / 2, TAKE_OFF_MS + AIR_MS - 120, TAKE_OFF_MS + AIR_MS,
        TAKE_OFF_MS + AIR_MS + 60, TAKE_OFF_MS + AIR_MS + 100, TAKE_OFF_MS + AIR_MS + LAND_MS};
    private static final float[] SQUASH = {0, -0.13f, -0.13f, 0.07f, 0, 0, 0.05f, -0.12f, -0.12f, 0};

    @Override public long durationMillis() { return 2600; }

    @Override public void shape(long ms, Pose.Builder pose) {
        float air = (ms - TAKE_OFF_MS) / (float) AIR_MS;
        boolean flying = air > 0 && air < 1;
        float lift = flying ? LIFT * Easing.bump(air) : 0;
        float wobble = Easing.settle(ms - TAKE_OFF_MS - AIR_MS, 3, 0.25f, 650);
        float turn = flying ? 360 * Easing.smooth((air - TURN_MARGIN) / (1 - 2 * TURN_MARGIN)) : 0;

        pose.tilt(pose.tilt() + turn + wobble);
        pose.squashOrStretch(Easing.keyed(SQUASH_AT, SQUASH, ms));
        pose.size(pose.size() * sizeTurned(turn));
        // The drawing turns around the middle of the floor; shift it so the turn goes round the house's middle instead.
        double radians = Math.toRadians(turn);
        float middle = Pose.MIDDLE_ABOVE_FLOOR * pose.drawnScaleY();
        float aroundMiddleX = (float) (-middle * Math.sin(radians));
        float aroundMiddleY = (float) (middle * Math.cos(radians)) - middle;
        pose.offset(pose.offsetX() + aroundMiddleX, pose.offsetY() + aroundMiddleY - lift);
        if (flying) pose.eyeSize(1.2f).mouth(MouthShape.OPEN).mouthOpenness(0.45f).mouthWidth(0.6f);
    }

    /** How large the house is drawn when it has turned {@code degrees} of its somersault, 0 to 360. */
    static float sizeTurned(float degrees) {
        float fromUpright = Math.min(degrees, 360 - degrees);
        return 1 - AIR_SHRINK * Easing.smooth(fromUpright / SMALLEST_FROM_DEGREES);
    }
}
