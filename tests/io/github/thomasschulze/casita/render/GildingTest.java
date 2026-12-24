// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import static io.github.thomasschulze.casita.render.SkyGradientTest.apart;
import static io.github.thomasschulze.casita.render.SkyGradientTest.blue;
import static io.github.thomasschulze.casita.render.SkyGradientTest.red;

/** The slight gold a low sun lays on the props and accents, as the owner approved it. */
public final class GildingTest {
    private static final Sheen SUNSET = Sheen.of(0xFFFFD097, 1);
    private static final int WHITE = 0xFFF0F0F0, BLACK = 0xFF181818, RED = CasitaStyle.HEART_COLOR, BLUE = 0xFF16A3D2;

    public static void main(String[] args) {
        withoutASheenNoColorChanges();
        itIsSlightestFarFromTheLight();
        aWhiteWarmsAndABlackStaysBlack();
        aColorKeepsItsOwnHue();
        itKeepsTheAlpha();
        System.out.println("GildingTest passed");
    }

    static void withoutASheenNoColorChanges() {
        for (int color : new int[] {WHITE, BLACK, RED, BLUE}) assert Gilding.at(color, Sheen.NONE, 0) == color : Integer.toHexString(color);
    }

    static void itIsSlightestFarFromTheLight() {
        for (int color : new int[] {WHITE, RED, BLUE}) {
            int last = Integer.MAX_VALUE;
            for (float share = 0; share < Gilding.REACH; share += 0.125f) {
                int laid = apart(Gilding.at(color, SUNSET, share), color);
                assert laid <= last : "ever fainter, at " + share;
                last = laid;
            }
            for (float share = Gilding.REACH; share <= 1; share += 0.125f) assert Gilding.at(color, SUNSET, share) == color : "none past its reach, at " + share;
            assert apart(Gilding.at(color, Sheen.of(SUNSET.color(), 0.5f), 0), color) < apart(Gilding.at(color, SUNSET, 0), color) : "half a sheen lays less";
        }
    }

    static void aWhiteWarmsAndABlackStaysBlack() {
        int white = Gilding.at(WHITE, SUNSET, 0), black = Gilding.at(BLACK, SUNSET, 0);
        assert red(white) - blue(white) >= 35 && red(white) - blue(white) <= 55 : "a slight cream, no gold: " + Integer.toHexString(white);
        assert apart(black, BLACK) <= 6 : "never brown: " + Integer.toHexString(black);
    }

    static void aColorKeepsItsOwnHue() {
        assert Math.abs(SkyGradientTest.hue(Gilding.at(RED, SUNSET, 0)) - 360) < 12 || SkyGradientTest.hue(Gilding.at(RED, SUNSET, 0)) < 12 : "still red";
        int blue = Gilding.at(BLUE, SUNSET, 0);
        assert blue(blue) > red(blue) + 80 : "still blue: " + Integer.toHexString(blue);
    }

    static void itKeepsTheAlpha() {
        assert Gilding.at(WHITE & 0xFFFFFF | 0x40000000, SUNSET, 0) == (Gilding.at(WHITE, SUNSET, 0) & 0xFFFFFF | 0x40000000) : "a fading thing fades on";
    }
}
