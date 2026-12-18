// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Pose;

/** The roof drag moves only the roof's tip, in steps, up to its cap, and gives back the resting outline at rest. */
public class HouseShapeTest {
    public static void main(String[] args) {
        atRestItIsTheRestingHouse();
        theTipMovesInStepsUpToItsCap();
        onlyTheRoofMoves();
        theRimFollowsTheDraggedRoof();
        System.out.println("HouseShapeTest passed");
    }

    private static HouseShape dragged(float x, float y) {
        return HouseShape.of(Pose.NEUTRAL.toBuilder().roofDrag(x, y).build());
    }

    static void atRestItIsTheRestingHouse() {
        assert HouseShape.of(Pose.NEUTRAL) == HouseShape.REST && HouseShape.REST.outline() == CasitaGeometry.HOUSE;
        assert HouseShape.REST.points() == CasitaGeometry.HOUSE_POINTS && HouseShape.REST.tipX() == 0 && HouseShape.REST.tipY() == 0;
        assert dragged(0.001f, -0.001f) == HouseShape.REST : "less than half a step is rest";
    }

    static void theTipMovesInStepsUpToItsCap() {
        HouseShape shape = dragged(0.0101f, -0.0049f);
        assert Math.abs(shape.tipX() - 4 * HouseShape.STEP) < 1e-6 && Math.abs(shape.tipY() + 2 * HouseShape.STEP) < 1e-6
                : shape.tipX() + ", " + shape.tipY();
        assert dragged(0.0101f, -0.0049f) == shape : "one shape per step, kept";
        HouseShape far = dragged(1, -1);
        assert far.tipX() == HouseShape.MAX_STEPS * HouseShape.STEP && far.tipY() == -HouseShape.MAX_STEPS * HouseShape.STEP;
        assert Math.abs(HouseShape.MAX_STEPS * HouseShape.STEP - Pose.MAX_ROOF_DRAG) < 1e-6 : "the cap is the roof drag's";
        assert far.index() != shape.index() && far.index() < HouseShape.COUNT && HouseShape.REST.index() >= 0;
    }

    /** Below the eaves the outline is the same; the roof's tip is where the drag put it. */
    static void onlyTheRoofMoves() {
        HouseShape shape = dragged(0.03f, 0.03f);
        float[] rest = HouseShape.REST.points(), moved = shape.points();
        int same = 0;
        for (int i = 0; i < moved.length; i += 2) {
            if (moved[i + 1] < CasitaGeometry.EAVE_Y + 0.1f) continue;
            boolean found = false;
            for (int j = 0; j < rest.length && !found; j += 2) found = moved[i] == rest[j] && moved[i + 1] == rest[j + 1];
            assert found : "a wall or floor point moved: " + moved[i] + ", " + moved[i + 1];
            same++;
        }
        assert same > 20 : "the walls and floor were checked: " + same;
        float highest = Float.MAX_VALUE, highestX = 0;
        for (int i = 0; i < moved.length; i += 2) if (moved[i + 1] < highest) { highest = moved[i + 1]; highestX = moved[i]; }
        assert highest > CasitaGeometry.ROOF_TIP_Y + 0.02f && highestX > 0.01f : "the tip moved right and down: " + highestX + ", " + highest;
    }

    static void theRimFollowsTheDraggedRoof() {
        float[] rest = RimLight.crescent(315), moved = RimLight.crescent(dragged(-0.03f, 0).points(), 315);
        assert rest.length != moved.length || !java.util.Arrays.equals(rest, moved) : "a dragged roof has its own rim";
    }
}
