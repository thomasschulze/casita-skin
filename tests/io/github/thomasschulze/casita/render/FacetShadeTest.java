// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

public final class FacetShadeTest {
    public static void main(String[] args) {
        pinsTheLight();
        theRestingFrontShowsThePickedColor();
        shadesTowardADeepShadeNotBlack();
        System.out.println("FacetShadeTest passed");
    }

    /** The numbers ADR 0001 decided: 0.6 for every facet and 0.4 more for one turned to a light aimed at the front. */
    static void pinsTheLight() {
        assert FacetShade.AMBIENT == 0.6f && FacetShade.DIFFUSE == 0.4f;
        float x = FacetShade.LIGHT_X, y = FacetShade.LIGHT_Y, z = FacetShade.LIGHT_Z;
        assert Math.abs(x * x + y * y + z * z - 1) < 1e-6f : "unit length";
        float[] front = new float[3];
        OrthoCamera.restingDirection(0, 0, 1, front);
        assert near(x, front[0]) && near(y, front[1]) && near(z, front[2]) : "straight at the resting front wall";
        assert near(FacetShade.brightness(x, y, z), 1) : "a facet turned to the light is lit fully";
        assert FacetShade.brightness(-x, -y, -z) == FacetShade.AMBIENT : "one turned away keeps the ambient light";
    }

    /** At rest the front shows the house's color as picked; every side facet seen, all at right angles to it, the ambient shade. */
    static void theRestingFrontShowsThePickedColor() {
        PartPlacement place = new PartPlacement().pivotAt(0, CasitaGeometry.FLOOR_Y, 0);
        Mesh house = SolidCasitaRenderer.HOUSE_MESH;
        ProjectedMesh seen = new ProjectedMesh(house);
        new OrthoCamera(house, 0, CasitaGeometry.FLOOR_Y, 0).project(place, seen);
        CasitaStyle style = CasitaStyle.withBodyColor(CasitaStyle.DEFAULT_BODY_COLOR);
        for (float sleepiness : new float[] {0, 0.5f, 1}) {
            int body = style.bodyColorAt(sleepiness);
            assert FacetShade.of(body, seen, Extrusion.FRONT) == body : "the front as picked at sleepiness " + sleepiness;
        }
        int blue = CasitaStyle.DEFAULT_BODY_COLOR;
        int ambient = Colors.mix(Colors.mix(blue, FacetShade.SHADOW, FacetShade.SHADOW_SHARE), blue, FacetShade.AMBIENT);
        int sides = 0;
        for (int f = 2; f < house.facetCount(); f++) {
            if (!seen.isFacing(f) || Math.abs(house.normal(f, 2)) > 1e-6f) continue;
            sides++;
            assert near(FacetShade.brightness(seen.normal(f, 0), seen.normal(f, 1), seen.normal(f, 2)), FacetShade.AMBIENT) : "facet " + f;
            assert FacetShade.of(blue, seen, f) == ambient : "facet " + f + ": " + Integer.toHexString(FacetShade.of(blue, seen, f));
        }
        assert sides >= 3 : "at least the left wall and both roof slopes: " + sides;
    }

    static void shadesTowardADeepShadeNotBlack() {
        int blue = CasitaStyle.DEFAULT_BODY_COLOR;
        assert FacetShade.of(blue, FacetShade.LIGHT_X, FacetShade.LIGHT_Y, FacetShade.LIGHT_Z) == blue : "fully lit, the color as it is";
        int dark = FacetShade.of(blue, -FacetShade.LIGHT_X, -FacetShade.LIGHT_Y, -FacetShade.LIGHT_Z);
        assert dark == Colors.mix(Colors.mix(blue, FacetShade.SHADOW, FacetShade.SHADOW_SHARE), blue, FacetShade.AMBIENT) : Integer.toHexString(dark);
        assert dark != blue && blue(dark) > red(dark) && blue(dark) > 0x80 : "still clearly blue: " + Integer.toHexString(dark);
        assert (dark >>> 24) == 0xFF : "opaque";
        int grey = FacetShade.of(CasitaStyle.SLEEPING_BODY_COLOR, 1, 0, 0);
        assert grey != CasitaStyle.SLEEPING_BODY_COLOR && red(grey) > 0x30 : "the sleepy grey shades too, not to black";
    }

    private static boolean near(float a, float b) { return Math.abs(a - b) < 1e-5f; }

    private static int red(int argb) { return (argb >> 16) & 0xFF; }

    private static int blue(int argb) { return argb & 0xFF; }
}
