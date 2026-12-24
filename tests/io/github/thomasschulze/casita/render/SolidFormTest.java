// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

/** The solid house's form, whatever numbers it is given: as deep as it says, and the resting house seen from the front. */
public final class SolidFormTest {
    public static void main(String[] args) {
        edgeOnItIsAsDeepAsItSays();
        facingYouItsDepthDoesNotShow();
        System.out.println("SolidFormTest passed");
    }

    static void edgeOnItIsAsDeepAsItSays() {
        float across = 2 * (SolidForm.HALF_DEPTH + SolidForm.swell(CasitaGeometry.HALF_WIDTH, 0, 1));
        assert Math.abs(across - SolidForm.DEPTH) < 1e-6f : across;
        assert SolidForm.ROUNDING < SolidForm.HALF_DEPTH : "the front's and the back's edges do not meet";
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
