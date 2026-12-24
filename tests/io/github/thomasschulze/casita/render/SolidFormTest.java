// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

/** The solid house's form, whatever numbers it is given: as deep as it says, no deeper up its roof, and the resting house seen from the front. */
public final class SolidFormTest {
    public static void main(String[] args) {
        edgeOnItIsAsDeepAsItSays();
        theRoofNeverGetsDeeperAndItsEdgesFit();
        facingYouItsDepthDoesNotShow();
        System.out.println("SolidFormTest passed");
    }

    static void edgeOnItIsAsDeepAsItSays() {
        float across = 2 * (SolidForm.halfDepthAt(CasitaGeometry.FLOOR_Y) + SolidForm.swell(CasitaGeometry.HALF_WIDTH, 0, 1));
        assert Math.abs(across - SolidForm.DEPTH) < 1e-6f : across;
    }

    static void theRoofNeverGetsDeeperAndItsEdgesFit() {
        float below = SolidForm.halfDepthAt(CasitaGeometry.FLOOR_Y);
        for (float y = CasitaGeometry.FLOOR_Y; y >= CasitaGeometry.ROOF_TIP_Y; y -= 0.005f) {
            float half = SolidForm.halfDepthAt(y), rounding = SolidForm.roundingAt(y);
            assert half > 0 && half <= below : "at " + y + ": " + half + " after " + below;
            assert y < CasitaGeometry.EAVE_Y || half == below : "the walls stand upright at " + y;
            assert rounding > 0 && rounding <= half : "the front's and the back's edges do not meet at " + y + ": " + rounding + " of " + half;
            below = half;
        }
    }

    static void facingYouItsDepthDoesNotShow() {
        assert SolidForm.swell(CasitaGeometry.HALF_WIDTH, 1, 0) == 0 && SolidForm.swell(CasitaGeometry.HALF_WIDTH, -1, 0) == 0;
        assert SolidForm.frontShift(1, 0) == 0 : SolidForm.frontShift(1, 0);
        for (int degrees = 1; degrees <= 90; degrees++) {
            float cos = (float) Math.cos(Math.toRadians(degrees)), sin = (float) Math.sin(Math.toRadians(degrees));
            assert SolidForm.frontShift(cos, sin) > 0 && SolidForm.frontShift(cos, -sin) == -SolidForm.frontShift(cos, sin) : "the front goes to the side it turns to at " + degrees;
        }
    }
}
