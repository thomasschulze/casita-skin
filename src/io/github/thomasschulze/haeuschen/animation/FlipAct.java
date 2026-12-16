// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.haeuschen.animation;

/** A somersault: crouches, jumps and turns a full circle about its middle in the air, lands squashed and wobbles. */
final class FlipAct implements Act {
    static final long CROUCH_MS = 600;
    static final long TAKE_OFF_MS = 520;
    static final long AIR_MS = 1000;
    static final long LAND_MS = 380;
    static final float LIFT = 0.14f;
    /** The house draws itself a little smaller in the air, so its corners stay inside the figure's room as it turns. */
    static final float AIR_SHRINK = 0.1f;

    @Override public long durationMillis() { return 2600; }

    @Override public void shape(long ms, Pose.Builder pose) {
        float crouch = Easing.bump(ms / (float) CROUCH_MS);
        float air = (ms - TAKE_OFF_MS) / (float) AIR_MS;
        boolean flying = air > 0 && air < 1;
        float lift = flying ? LIFT * Easing.bump(air) : 0;
        float shrink = flying ? AIR_SHRINK * Easing.bump(air) : 0;
        float squash = Easing.bump((ms - TAKE_OFF_MS - AIR_MS) / (float) LAND_MS);
        long after = ms - TAKE_OFF_MS - AIR_MS - LAND_MS;
        float wobble = after > 0 ? 3 * Easing.wave(after / 1000f, 0.25f) * (1 - Easing.smooth(after / 650f)) : 0;
        float turn = flying ? 360 * Easing.smooth(air) : 0;

        pose.tilt(pose.tilt() + turn + wobble);
        pose.scale(pose.scaleX() * (1 + 0.08f * crouch + 0.08f * squash - shrink),
                pose.scaleY() * (1 - 0.13f * crouch - 0.12f * squash - shrink));
        // The drawing turns around the middle of the floor; shift it so the turn goes round the house's middle instead.
        double radians = Math.toRadians(turn);
        float middle = Pose.MIDDLE_ABOVE_FLOOR * pose.scaleY();
        float aroundMiddleX = (float) (-middle * Math.sin(radians));
        float aroundMiddleY = (float) (middle * Math.cos(radians)) - middle;
        pose.offset(pose.offsetX() + aroundMiddleX, pose.offsetY() + aroundMiddleY - lift);
        if (flying) pose.eyeSize(1.2f).mouth(MouthShape.OPEN).mouthOpenness(0.45f).mouthWidth(0.6f);
    }
}
