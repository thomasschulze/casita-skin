// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import static io.github.thomasschulze.casita.render.SkyGradientTest.apart;

import io.github.thomasschulze.casita.animation.Pose;
import io.github.thomasschulze.casita.animation.SunPosition;
import io.github.thomasschulze.casita.animation.TimeOfYear;
import io.github.thomasschulze.casita.animation.Weather;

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
        aLowSunGildsTheSideTowardIt();
        byDayByNightAndWithoutASoftLightNothingIsGilded();
        theGoldComesAndGoesWithoutAJump();
        aLowSunLightsAPixelSpriteAcross();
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
     * while the house leans a little.
     */
    static void inTheBodyTheLeanTurnsTheLightInSteps() {
        PropLight light = PropLight.of(FLAT, HouseLight.TOP_RIGHT);
        Pose upright = Pose.NEUTRAL;
        assert light.inBody(upright) == light : "upright, the light is the scene's";
        assert light.inBody(upright.toBuilder().tilt(7).build()) == light : "a lean of less than half a step leaves it alone";
        PropLight leaning = light.inBody(upright.toBuilder().tilt(8).build()), turned = light.onTurned(15);
        assert leaning.towardX() == turned.towardX() && leaning.towardY() == turned.towardY() : "past half a step, it turns back a whole step";
    }

    static void aLowSunGildsTheSideTowardIt() {
        PropLight sunset = PropLight.of(SOFT, LightTintTest.sunset(1));
        int sock = sunset.lit(CasitaStyle.SOCK_COLOR);
        assert sunset.gilds();
        assert apart(sunset.gilded(sock, 0), sock) > apart(sunset.gildedWhole(sock), sock) && sunset.gildedWhole(sock) != sock : "less on a thing without sides";
        assert sunset.gilded(sock, 1) == sock : "none on the far side";
        assert SkyGradientTest.blue(sunset.gleam()) < SkyGradientTest.red(sunset.gleam()) - 10 : "a gleam a little golden";
    }

    /** From 15° up, by night and without a soft light every color stays what it was. */
    static void byDayByNightAndWithoutASoftLightNothingIsGilded() {
        PropLight[] lights = {at(SOFT, 15), at(SOFT, 40), at(SOFT, -12), at(SOFT, -30), at(FLAT, 0), PropLight.of(SOFT, HouseLight.TOP_RIGHT)};
        for (PropLight light : lights) {
            assert !light.gilds() && light.gleam() == 0xFFFFFFFF;
            for (int material : MATERIALS) assert light.gilded(material, 0) == material && light.gildedWhole(material) == material : Integer.toHexString(material);
        }
        assert at(SOFT, 0).gilds() && at(SOFT, 10).gilds() && at(SOFT, -5).gilds() : "a low sun and the dusk gild";
    }

    /** As the sun sinks a twentieth of a degree at a time, no color steps by more than the eye can see. */
    static void theGoldComesAndGoesWithoutAJump() {
        for (int material : MATERIALS) {
            int last = 0;
            for (float elevation = 16; elevation > -13; elevation -= 0.05f) {
                int now = at(SOFT, elevation).gilded(material, 0);
                assert last == 0 || apart(now, last) <= 4 : Integer.toHexString(material) + " at " + elevation + "°: " + Integer.toHexString(last) + " to " + Integer.toHexString(now);
                last = now;
            }
        }
    }

    /** Its shading drawn in, it is only tinted by day and by night; a low sun turns it lighter and golden toward itself and dimmer away from it. */
    static void aLowSunLightsAPixelSpriteAcross() {
        for (int material : MATERIALS) {
            for (PropLight light : new PropLight[] {at(SOFT, 15), at(SOFT, -12), at(FLAT, 0)}) {
                for (float share : new float[] {0, 0.5f, 1}) assert light.across(material, share) == light.lit(material) : "only tinted";
            }
            PropLight sunset = PropLight.of(SOFT, LightTintTest.sunset(1));
            float lit = Colors.luminance(sunset.lit(material));
            assert Colors.luminance(sunset.across(material, 0)) >= lit && Colors.luminance(sunset.across(material, 1)) <= lit : "lighter toward the sun";
            int last = at(SOFT, 16).across(material, 0);
            for (float elevation = 16; elevation > -13; elevation -= 0.05f) {
                int now = at(SOFT, elevation).across(material, 0);
                assert apart(now, last) <= 5 : "without a jump at " + elevation + "°";
                last = now;
            }
        }
    }

    /** The light on the props of the screensaver under a clear sky, the sun setting at {@code elevation} degrees. */
    private static PropLight at(CasitaStyle style, float elevation) {
        SteppedSky colors = new SteppedSky();
        ShowLayout layout = ShowLayout.of(1280, 800);
        colors.update(SunPosition.setting(elevation), Weather.UNKNOWN, TimeOfYear.NONE, layout, 0);
        return PropLight.of(style, SkyLight.at(colors.sun(), layout, layout.houseAt(0), colors.sky(), colors.look().skyLight, 0));
    }
}
