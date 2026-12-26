// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import static io.github.thomasschulze.casita.render.SkyGradientTest.apart;
import static io.github.thomasschulze.casita.render.SkyGradientTest.blue;
import static io.github.thomasschulze.casita.render.SkyGradientTest.green;
import static io.github.thomasschulze.casita.render.SkyGradientTest.red;

public final class LightTintTest {
    private static final int RED = 0xFFE94F37;

    public static void main(String[] args) {
        colorArithmetic();
        aWhiteLightAtFullBrightnessLeavesTheColor();
        aWarmLightWarmsAndTheVoiceSkinStaysNearTheColor();
        moonlightDimsAndCoolsButKeepsTheColorRecognizable();
        theLightsHueMovesTheColorOnlySoFar();
        theLightsColorSetsTheHueNotTheBrightness();
        theShadowSideTakesTheFillsCoolColor();
        underTheSheenACoolColorKeepsItsOwnHue();
        aLightCanSpareACoolColorWithoutASheen();
        System.out.println("LightTintTest passed");
    }

    static void colorArithmetic() {
        assert Colors.multiply(0xFF8040FF, 0xFF808080) == 0xFF402080 : Integer.toHexString(Colors.multiply(0xFF8040FF, 0xFF808080));
        assert Colors.multiply(0x80FFFFFF, 0xFF808080) == 0x80808080 : "keeps the first color's alpha";
        assert Colors.normalized(0xFF804020) == 0xFFFF8040 : Integer.toHexString(Colors.normalized(0xFF804020));
        assert Colors.normalized(0xFF000000) == 0xFF000000 : "black stays black";
        assert Colors.scaled(0xFF804020, 2) == 0xFFFF8040 && Colors.scaled(0xFFC08040, 2) == 0xFFFFFF80 : "doubled, full at most";
        assert Math.abs(Colors.luminance(0xFFFFFFFF) - 1) < 1e-6f && Colors.luminance(0xFF000000) == 0;
        assert Colors.luminance(0xFF00FF00) > Colors.luminance(0xFFFF0000) && Colors.luminance(0xFFFF0000) > Colors.luminance(0xFF0000FF);
    }

    static void aWhiteLightAtFullBrightnessLeavesTheColor() {
        HouseLight white = HouseLight.toward(1, -1, 0xFFFFFFFF, 0.5f, 1, 0xFFFFFFFF);
        for (int body : new int[] {CasitaStyle.DEFAULT_BODY_COLOR, RED, CasitaStyle.SLEEPING_BODY_COLOR, 0xFF000000, 0xFFFFFFFF}) {
            assert LightTint.lit(body, white) == body : Integer.toHexString(body);
            assert LightTint.shadow(body, white) == body : "a white fill does not cool the shadow side";
        }
    }

    static void aWarmLightWarmsAndTheVoiceSkinStaysNearTheColor() {
        int body = CasitaStyle.DEFAULT_BODY_COLOR, lit = LightTint.lit(body, HouseLight.TOP_RIGHT);
        assert blue(lit) / (float) blue(body) < red(lit) / (float) red(body) : "warm white takes from the blue, gives to the red: " + Integer.toHexString(lit);
        assert Math.abs(Colors.luminance(lit) / Colors.luminance(body) - 1) < 0.03f : "the voice skin keeps the color's brightness: " + Integer.toHexString(lit);
        for (int shift = 0; shift <= 16; shift += 8) {
            assert Math.abs(((lit >>> shift) & 0xFF) - ((body >>> shift) & 0xFF)) <= 20 : "and stays near the color: " + Integer.toHexString(lit);
        }
    }

    static void moonlightDimsAndCoolsButKeepsTheColorRecognizable() {
        for (float exposure : new float[] {HourLight.NIGHT_EXPOSURE, HourLight.NIGHT_EXPOSURE * SkyLight.OVERCAST_EXPOSURE}) {
            HouseLight moon = moonlight(exposure);
            int lit = LightTint.lit(RED, moon);
            assert Colors.luminance(lit) >= LightTint.MIN_LUMINANCE * Colors.luminance(RED) - 0.005f
                    : "never darker than its floor: " + Colors.luminance(lit) / Colors.luminance(RED);
            assert Colors.luminance(lit) < 0.95f * Colors.luminance(RED) : "but darker than by day";
            assert red(lit) > 2 * green(lit) : "still red, not brown: " + Integer.toHexString(lit);
            int asleep = LightTint.lit(CasitaStyle.SLEEPING_BODY_COLOR, moon);
            assert blue(asleep) > red(asleep) : "the sleeping grey turns a cool grey: " + Integer.toHexString(asleep);
        }
    }

    static void theLightsHueMovesTheColorOnlySoFar() {
        int white = LightTint.lit(0xFFFFFFFF, HouseLight.toward(1, 0, 0xFFFF8030, 0.55f, 1, 0xFFFFFFFF));
        assert Math.min(red(white), Math.min(green(white), blue(white))) >= Math.round(LightTint.TINT_FLOOR * 255) - 1
                : "an orange light leaves a white house at least its floor in every channel: " + Integer.toHexString(white);
        assert red(white) == 255 && blue(white) <= green(white) && green(white) < 255 : "and warms it: " + Integer.toHexString(white);
    }

    /** As in a renderer, the light's color is divided by its own luminance: it moves the hue, and only the exposure dims. */
    static void theLightsColorSetsTheHueNotTheBrightness() {
        int grey = 0xFF606060; // dark enough that no channel clips at full
        for (int color : new int[] {0xFFFF8030, HouseLight.WARM_WHITE, HourLight.MOONLIGHT, 0xFF3060FF}) {
            int lit = LightTint.lit(grey, HouseLight.toward(1, 0, color, 0.55f, 1, 0xFFFFFFFF));
            assert Colors.luminance(lit) >= Colors.luminance(grey) - 0.01f : "a grey keeps its brightness in " + Integer.toHexString(color) + ": " + Integer.toHexString(lit);
            assert lit != grey : "but takes the hue of " + Integer.toHexString(color);
        }
    }

    static void theShadowSideTakesTheFillsCoolColor() {
        int body = CasitaStyle.DEFAULT_BODY_COLOR;
        int shadow = LightTint.shadow(body, HouseLight.TOP_RIGHT);
        assert red(shadow) <= red(body) && green(shadow) <= green(body) && blue(shadow) <= blue(body) : "never brighter than the lit color";
        assert blue(shadow) / (float) blue(body) > red(shadow) / (float) Math.max(1, red(body)) - 1e-3f : "cooler: " + Integer.toHexString(shadow);
        assert shadow != body;
    }

    /**
     * The sheen carries a low sun's warmth to a blue, so its orange light no longer turns the whole house teal; a red or
     * a yellow glows in that light as before, and the scene dims either.
     */
    static void underTheSheenACoolColorKeepsItsOwnHue() {
        HouseLight plain = sunset(0), sheen = sunset(1);
        int blue = CasitaStyle.DEFAULT_BODY_COLOR, lit = LightTint.lit(blue, sheen);
        assert Math.abs(blue(lit) / (float) green(lit) - blue(blue) / (float) green(blue)) < 0.05f && red(lit) < red(blue) + 8 : "its own blue: " + Integer.toHexString(lit);
        assert Math.abs(Colors.luminance(lit) - 0.85f * Colors.luminance(blue)) < 0.02f : "as dim as the scene: " + Integer.toHexString(lit);
        assert blue(LightTint.lit(blue, plain)) < green(LightTint.lit(blue, plain)) : "and teal without the sheen";
        for (int warm : new int[] {RED, 0xFFF4C430}) {
            assert apart(LightTint.lit(warm, sheen), LightTint.lit(warm, plain)) <= 6 : "glowing as before: " + Integer.toHexString(warm);
        }
        HouseLight half = sunset(0.5f);
        int between = LightTint.lit(blue, half), teal = LightTint.lit(blue, plain);
        assert apart(between, teal) > 10 && apart(between, lit) > 10 : "half way with half a sheen";
    }

    /** The voice skin's light lays no sheen, yet spares a blue the orange as far as one would; a sheen brings its own sparing. */
    static void aLightCanSpareACoolColorWithoutASheen() {
        int blue = CasitaStyle.DEFAULT_BODY_COLOR;
        HouseLight spared = sunset(0).sparingCool(1);
        assert spared.sheen().strength() == 0 && LightTint.lit(blue, spared) == LightTint.lit(blue, sunset(1)) : "the same blue: " + Integer.toHexString(LightTint.lit(blue, spared));
        assert LightTint.lit(blue, sunset(1).sparingCool(0)) == LightTint.lit(blue, sunset(0)) : "teal when it spares nothing, sheen or not";
        for (float sheen : new float[] {0, 0.5f, 1}) assert sunset(sheen).coolSpared() == sheen : "as far as the sheen is strong: " + sheen;
        assert sunset(0).sparingCool(2).coolSpared() == 1 && sunset(0).sparingCool(-1).coolSpared() == 0 : "between nothing and all of it";
        HouseLight from = sunset(0.5f), same = from.sparingCool(1);
        assert same.towardX() == from.towardX() && same.towardY() == from.towardY() && same.color() == from.color() && same.strength() == from.strength()
                && same.exposure() == from.exposure() && same.fill() == from.fill() && same.sheen() == from.sheen() : "else the same light";
    }

    /** A setting sun's light from the top right, its sheen {@code sheen} strong. */
    static HouseLight sunset(float sheen) { return HouseLight.toward(1, -1, 0xFFF9A060, 0.5f, 0.85f, 0xFF4268B2, Sheen.of(0xFFFDC070, sheen)); }


    /** The moon's light from the top right, in a scene {@code exposure} bright, the night sky filling its shade. */
    static HouseLight moonlight(float exposure) {
        return HouseLight.toward(1, -1, HourLight.MOONLIGHT, HourLight.NIGHT_STRENGTH, exposure, 0xFF0E1733);
    }

}
