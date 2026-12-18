// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Pose;

public final class RimLightTest {
    private static final float[] OUTLINE = RimLight.OUTLINE;

    public static void main(String[] args) {
        theCrescentStaysInsideTheHouse();
        theRimIsWidestTowardTheLightAndGoneOnTheFarSide();
        followsTheLightThroughTheLeanAndSquash();
        theVoiceSkinsLightLeavesTheLeftSideUnlit();
        System.out.println("RimLightTest passed");
    }

    static void theCrescentStaysInsideTheHouse() {
        for (int degrees = 0; degrees < 360; degrees++) {
            float[] crescent = RimLight.crescent(degrees);
            for (int i = 0; i < crescent.length; i += 2) {
                assert insideOutline(crescent[i], crescent[i + 1]) : "inside at " + crescent[i] + ", " + crescent[i + 1] + " for " + degrees;
            }
        }
    }

    static void theRimIsWidestTowardTheLightAndGoneOnTheFarSide() {
        for (int degrees = 0; degrees < 360; degrees++) {
            double r = Math.toRadians(degrees);
            float dx = (float) Math.cos(r), dy = (float) Math.sin(r);
            float outerFar = -Float.MAX_VALUE;
            for (int i = 0; i < OUTLINE.length; i += 2) {
                float along = OUTLINE[i] * dx + OUTLINE[i + 1] * dy;
                outerFar = Math.max(outerFar, along);
            }
            float[] crescent = RimLight.crescent(degrees);
            int turnedAway = 0;
            for (int i = 0; i < OUTLINE.length / 2; i++) {
                if (turnedAway(i, dx, dy) && contains(crescent, OUTLINE[2 * i], OUTLINE[2 * i + 1])) turnedAway++;
            }
            assert turnedAway <= 2 : "no rim where the outline turns away from the light, but its two ends, for " + degrees + ": " + turnedAway;
            float width = outerFar - farthestInner(crescent, dx, dy);
            assert width > 0.9f * RimLight.WIDTH && width < 1.1f * RimLight.WIDTH : "the rim's width toward the light, for " + degrees + ": " + width;
        }
    }

    static void followsTheLightThroughTheLeanAndSquash() {
        HouseLight right = HouseLight.toward(1, 0, 0xFFFFFFFF, 0.5f);
        assert RimLight.degreesInBody(body(Pose.NEUTRAL), right) == 0;
        assert RimLight.degreesInBody(body(Pose.NEUTRAL), HouseLight.toward(0, -1, 0xFFFFFFFF, 0.5f)) == 270 : "from above";
        BodyFrame leaning = body(Pose.NEUTRAL.toBuilder().tilt(30).build());
        assert RimLight.degreesInBody(leaning, right) == 330 : "leaning right, the light falls further up its side: " + RimLight.degreesInBody(leaning, right);
        BodyFrame mirrored = body(Pose.NEUTRAL.toBuilder().scale(-0.5f, 1).build());
        assert RimLight.degreesInBody(mirrored, right) == 180 : "turned to its mirror side, the rim is on its other wall";
        assert RimLight.degreesInBody(body(Pose.NEUTRAL.toBuilder().scale(0, 0).build()), right) == -1;
    }

    /** Its light from the top right lights the right slope and wall; the left slope barely faces it and stays unlit. */
    static void theVoiceSkinsLightLeavesTheLeftSideUnlit() {
        float[] crescent = RimLight.crescent(RimLight.degreesInBody(body(Pose.NEUTRAL), HouseLight.TOP_RIGHT));
        float leftmost = Float.MAX_VALUE, rightmost = -Float.MAX_VALUE;
        for (int i = 0; i < crescent.length; i += 2) {
            leftmost = Math.min(leftmost, crescent[i]);
            rightmost = Math.max(rightmost, crescent[i]);
        }
        assert leftmost > -0.1f && rightmost > 0.49f : "from the roof's tip to the right wall: " + leftmost + " to " + rightmost;
    }

    private static BodyFrame body(Pose pose) { return new BodyFrame(pose, 0, 0, 1); }

    /** How far the crescent's inner side reaches toward the light: its farthest point that is not on the outline. */
    private static float farthestInner(float[] crescent, float dx, float dy) {
        float farthest = -Float.MAX_VALUE;
        for (int i = 0; i < crescent.length; i += 2) {
            if (onOutline(crescent[i], crescent[i + 1])) continue;
            farthest = Math.max(farthest, crescent[i] * dx + crescent[i + 1] * dy);
        }
        return farthest;
    }

    /**
     * Whether the outline turns away from {@code dx}, {@code dy} at its point {@code i}: both edges that meet there
     * face away. The outline runs clockwise on screen (y down), so an edge from a to b faces out along (b - a) turned
     * a quarter left.
     */
    private static boolean turnedAway(int i, float dx, float dy) {
        int n = OUTLINE.length / 2;
        return edgeFacing((i + n - 1) % n, i, dx, dy) < 0 && edgeFacing(i, (i + 1) % n, dx, dy) < 0;
    }

    private static float edgeFacing(int a, int b, float dx, float dy) {
        float ex = OUTLINE[2 * b] - OUTLINE[2 * a], ey = OUTLINE[2 * b + 1] - OUTLINE[2 * a + 1];
        return ey * dx - ex * dy;
    }

    private static boolean contains(float[] points, float x, float y) {
        for (int i = 0; i < points.length; i += 2) if (points[i] == x && points[i + 1] == y) return true;
        return false;
    }

    private static boolean onOutline(float x, float y) {
        for (int i = 0; i < OUTLINE.length; i += 2) if (OUTLINE[i] == x && OUTLINE[i + 1] == y) return true;
        return false;
    }

    /** Whether the point is inside the sampled outline, which is convex and lies inside the house's curves. */
    private static boolean insideOutline(float x, float y) {
        int n = OUTLINE.length / 2;
        float sign = 0;
        for (int i = 0; i < n; i++) {
            float ax = OUTLINE[2 * i], ay = OUTLINE[2 * i + 1], bx = OUTLINE[2 * ((i + 1) % n)], by = OUTLINE[2 * ((i + 1) % n) + 1];
            float edge = (float) Math.hypot(bx - ax, by - ay);
            if (edge < 1e-6f) continue;
            float cross = ((bx - ax) * (y - ay) - (by - ay) * (x - ax)) / edge;
            if (sign == 0 && Math.abs(cross) > 1e-6f) sign = Math.signum(cross);
            if (cross * sign < -1e-5f) return false;
        }
        return true;
    }
}
