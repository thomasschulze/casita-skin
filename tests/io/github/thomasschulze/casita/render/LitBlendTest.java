// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import static io.github.thomasschulze.casita.render.SkyGradientTest.apart;
import static io.github.thomasschulze.casita.render.SkyGradientTest.blue;
import static io.github.thomasschulze.casita.render.SkyGradientTest.green;
import static io.github.thomasschulze.casita.render.SkyGradientTest.red;

/** The blend from the lit side to the far one, with a low sun's sheen over it. */
public final class LitBlendTest {
    private static final int NEAR = 0xFF2CC2F3, FAR = 0xFF14779E, GOLD = 0xFFF5CC8E;

    public static void main(String[] args) {
        withoutASheenItIsTheStraightBlend();
        theSheenIsStrongestTowardTheLightAndGoneHalfWay();
        aFainterSheenKeepsNearerTheLight();
        aColorTakesOnlyItsShareOfTheSheen();
        fromTheGoldToTheBlueItNeverTurnsGreen();
        System.out.println("LitBlendTest passed");
    }

    static void withoutASheenItIsTheStraightBlend() {
        for (float share = 0; share <= 1; share += 0.125f) {
            assert LitBlend.at(NEAR, FAR, Sheen.NONE, 1, share) == plain(share) : "no sheen, at " + share;
        }
    }

    static void theSheenIsStrongestTowardTheLightAndGoneHalfWay() {
        Sheen full = Sheen.of(GOLD, 1);
        assert LitBlend.at(NEAR, FAR, full, 1, 0) == Colors.mix(NEAR, GOLD, 0.8f) : "four fifths of the gold at the far point toward the light";
        int last = Integer.MAX_VALUE;
        for (float share = 0; share < LitBlend.SHEEN_REACH; share += 0.0625f) {
            int laid = apart(LitBlend.at(NEAR, FAR, full, 1, share), plain(share));
            assert laid < last : "ever fainter, at " + share;
            last = laid;
        }
        for (float share = LitBlend.SHEEN_REACH; share <= 1; share += 0.125f) {
            assert LitBlend.at(NEAR, FAR, full, 1, share) == plain(share) : "none past its reach, at " + share;
        }
    }

    static void aFainterSheenKeepsNearerTheLight() {
        Sheen faint = Sheen.of(GOLD, 0.05f);
        assert LitBlend.at(NEAR, FAR, faint, 1, 0) != plain(0) : "a faint one still shows toward the light";
        assert LitBlend.at(NEAR, FAR, faint, 1, 0.6f * LitBlend.SHEEN_REACH) == plain(0.6f * LitBlend.SHEEN_REACH) : "but reaches less far";
    }

    static void aColorTakesOnlyItsShareOfTheSheen() {
        Sheen full = Sheen.of(GOLD, 1);
        assert LitBlend.at(NEAR, FAR, full, 0, 0) == plain(0) : "none taken, none shown";
        assert LitBlend.at(NEAR, FAR, full, 0.25f, 0) == Colors.mix(NEAR, GOLD, 0.2f) : "a quarter taken";
    }

    /** On its way from the gold to the blue, green is nowhere the strongest channel by more than 16 steps, a grey and no green. */
    static void fromTheGoldToTheBlueItNeverTurnsGreen() {
        for (float share = 0; share < LitBlend.SHEEN_REACH; share += 0.015625f) {
            int color = LitBlend.at(NEAR, FAR, Sheen.of(GOLD, 1), 1, share);
            assert green(color) - Math.max(red(color), blue(color)) <= 16 : "green at " + share + ": " + Integer.toHexString(color);
        }
    }

    private static int plain(float share) { return Colors.mix(NEAR, FAR, share); }
}
