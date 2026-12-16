// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.haeuschen.animation;

/** A somersault: crouches, jumps and turns a full circle about its middle in the air, lands squashed and wobbles. */
final class FlipAct implements Act {
    /** How far the house's middle sits above its floor, in house widths, as the drawing has it. */
    static final float MIDDLE_ABOVE_FLOOR = 0.4875f;
    static final long CROUCH_MS = 600;
    static final long TAKE_OFF_MS = 520;
    static final long AIR_MS = 1000;
    static final long LAND_MS = 380;
    static final float LIFT = 0.3f;

    @Override public long durationMillis() { return 2600; }

    @Override public void shape(long ms, Pose.Builder pose) {
        float crouch = Easing.bump(ms / (float) CROUCH_MS);
        float air = (ms - TAKE_OFF_MS) / (float) AIR_MS;
        boolean flying = air > 0 && air < 1;
        float lift = flying ? LIFT * Easing.bump(air) : 0;
        float stretch = flying ? 0.07f * Easing.bump(air) : 0;
        float squash = Easing.bump((ms - TAKE_OFF_MS - AIR_MS) / (float) LAND_MS);
        long after = ms - TAKE_OFF_MS - AIR_MS - LAND_MS;
        float wobble = after > 0 ? 3 * Easing.wave(after / 1000f, 0.25f) * (1 - Easing.smooth(after / 650f)) : 0;
        float turn = flying ? 360 * Easing.smooth(air) : 0;

        // The drawing leans around the middle of the floor; shift so the turn goes round the house's middle instead.
        double radians = Math.toRadians(turn);
        float aroundMiddleX = (float) (-MIDDLE_ABOVE_FLOOR * Math.sin(radians));
        float aroundMiddleY = (float) (-MIDDLE_ABOVE_FLOOR * (1 - Math.cos(radians)));

        pose.tilt(pose.tilt() + turn + wobble);
        pose.offset(pose.offsetX() + aroundMiddleX, pose.offsetY() + aroundMiddleY - lift);
        pose.scale(pose.scaleX() * (1 + 0.08f * crouch - 0.03f * stretch + 0.08f * squash),
                pose.scaleY() * (1 - 0.13f * crouch + stretch - 0.12f * squash));
        if (flying) pose.eyeSize(1.2f).mouth(MouthShape.OPEN).mouthOpenness(0.45f).mouthWidth(0.6f);
    }
}
