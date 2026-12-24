// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/**
 * The line of the resting house's roof, for who climbs it: from the eaves at the walls up to the rounded tip in the
 * middle. In house widths, sideways from the house's middle and up from its floor.
 */
public final class RoofLine {
    /** How far from the middle the eaves lie. */
    public static final float EAVE_X = 0.5f;
    /** How far below the house's middle the eaves lie. */
    public static final float EAVE_BELOW_MIDDLE = 0.0125f;
    /** How high the eaves lie above the floor. */
    public static final float EAVE = Pose.MIDDLE_ABOVE_FLOOR - EAVE_BELOW_MIDDLE;
    /** How high the roof's two slopes would meet above the floor, were its tip not rounded. */
    public static final float TIP = 2 * Pose.MIDDLE_ABOVE_FLOOR;
    /** How far from the middle the tip's rounding starts: the 0.075 cut off each slope there, seen from the front. */
    private static final float ROUNDING = 0.053f;

    private RoofLine() {}

    /** How high the roof is {@code x} from the house's middle; beside the house, as high as the eaves. */
    public static float heightAt(float x) {
        float aside = Math.min(EAVE_X, Math.abs(x));
        float below = aside < ROUNDING ? (ROUNDING + aside * aside / ROUNDING) / 2 : aside;
        return TIP - below * (TIP - EAVE) / EAVE_X;
    }
}
