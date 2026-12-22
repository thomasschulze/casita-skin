// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Pose;

/** The props stand in the scene's light, as the house does. */
public final class PropLightTest {
    static final CasitaStyle FLAT = CasitaStyle.of(CasitaStyle.DEFAULT_BODY_COLOR), SOFT = FLAT.withSoftLight(true);
    private static final int[] MATERIALS = {CasitaStyle.BOARD_EDGE, CasitaStyle.BOARD_WHEEL, CasitaStyle.SOCK_COLOR, CasitaStyle.DEFAULT_BODY_COLOR};

    public static void main(String[] args) {
        theNightDarkensEveryMaterial();
        theShadeIsDarkerThanTheLitSide();
        withoutASoftLightAPropKeepsItsColorAndItsForm();
        aTurnedCanvasSeesTheLightFromWhereItStands();
        inTheBodyTheLeanTurnsTheLightInSteps();
        System.out.println("PropLightTest passed");
    }

    static void theNightDarkensEveryMaterial() {
        PropLight day = PropLight.of(SOFT, HouseLight.TOP_RIGHT), night = PropLight.of(SOFT, LightTintTest.moonlight(HourLight.NIGHT_EXPOSURE));
        for (int material : MATERIALS) {
            assert Colors.luminance(night.lit(material)) < 0.9f * Colors.luminance(day.lit(material)) : "darker by night: " + Integer.toHexString(night.lit(material));
            assert Colors.luminance(night.shade(material)) < Colors.luminance(day.shade(material)) : "its shade too";
            assert day.lit(material) == LightTint.lit(material, HouseLight.TOP_RIGHT) : "tinted as the house is";
        }
    }

    static void theShadeIsDarkerThanTheLitSide() {
        for (PropLight light : new PropLight[] {PropLight.of(FLAT, HouseLight.TOP_RIGHT), PropLight.of(SOFT, HouseLight.TOP_RIGHT), PropLight.of(SOFT, LightTintTest.moonlight(HourLight.NIGHT_EXPOSURE))}) {
            for (int material : MATERIALS) {
                float lit = Colors.luminance(light.lit(material)), shade = Colors.luminance(light.shade(material));
                assert shade < 0.85f * lit && shade > 0.3f * lit : "a soft form: " + shade + " against " + lit;
                assert Colors.luminance(light.shade(material, 0.1f)) > shade : "a shallower shade is lighter";
            }
        }
    }

    static void withoutASoftLightAPropKeepsItsColorAndItsForm() {
        PropLight flat = PropLight.of(FLAT, LightTintTest.moonlight(HourLight.NIGHT_EXPOSURE));
        for (int material : MATERIALS) assert flat.lit(material) == material : "no tint";
        assert flat.towardX() == HouseLight.TOP_RIGHT.towardX() && flat.towardY() == HouseLight.TOP_RIGHT.towardY() : "lit from the top right";
    }

    static void aTurnedCanvasSeesTheLightFromWhereItStands() {
        PropLight light = PropLight.of(SOFT, HouseLight.toward(1, 0, 0xFFFFFFFF, 0.5f, 1, 0xFFFFFFFF));
        PropLight turned = light.onTurned(90);
        assert Math.abs(turned.towardX()) < 1e-6f && Math.abs(turned.towardY() + 1) < 1e-6f : "on a canvas turned clockwise the light from the right comes from its top";
        MovedCanvas canvas = new MovedCanvas();
        canvas.rotate(33);
        PropLight tipped = light.onTurned(33);
        java.awt.geom.Point2D.Float onScreen = new java.awt.geom.Point2D.Float();
        canvas.toScreen().deltaTransform(new java.awt.geom.Point2D.Float(tipped.towardX(), tipped.towardY()), onScreen);
        assert Math.abs(onScreen.x - 1) < 1e-5f && Math.abs(onScreen.y) < 1e-5f : "from the right on the screen: " + onScreen;
        assert light.onTurned(0) == light && light.onMirrored().towardX() == -1;
    }

    /**
     * In the body of a pose the light is turned back by the lean in steps of 15°, so a pixel sprite's tones hold still
     * while the house sways, and mirrored with the house.
     */
    static void inTheBodyTheLeanTurnsTheLightInSteps() {
        PropLight light = PropLight.of(FLAT, HouseLight.TOP_RIGHT);
        Pose upright = Pose.NEUTRAL;
        assert light.inBody(upright) == light : "upright, the light is the scene's";
        assert light.inBody(upright.toBuilder().tilt(7).build()) == light : "a lean of less than half a step leaves it alone";
        PropLight leaning = light.inBody(upright.toBuilder().tilt(8).build()), turned = light.onTurned(15);
        assert leaning.towardX() == turned.towardX() && leaning.towardY() == turned.towardY() : "past half a step, it turns back a whole step";
        PropLight mirrored = light.inBody(upright.toBuilder().turnWidth(-1).build());
        assert mirrored.towardX() == -light.towardX() && mirrored.towardY() == light.towardY() : "mirrored with the house";
    }
}
