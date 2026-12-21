// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Easing;

import java.util.HashSet;
import java.util.Set;

/** Lightning as it shows on the screen: a bolt of its own for each strike beside the house, and light no stronger than is easy on the eyes. */
public final class LightningBoltTest {
    /** The light of the flat flash this one took the place of: at its height, this much over the sky and this much over everything. */
    private static final double SKY_WAS = 0.42, FRONT_WAS = 0.12;

    public static void main(String[] args) {
        nothingShowsBetweenStrikes();
        eachStrikeHasABoltOfItsOwn();
        theBoltStaysBesideTheHouse();
        theSkyLightsUpFromTheBolt();
        theFlashIsNeverBrighterThanItWas();
        itStaysCheap();
        System.out.println("LightningBoltTest passed");
    }

    private static Marks sky(float flash, int strike, float width, float height) {
        return Marks.of((painter, seconds) -> new LightningBolt().drawSky(painter, Screen.of(width, height), flash, strike), 0, width, height);
    }

    private static Marks front(float flash, int strike, float width, float height) {
        return Marks.of((painter, seconds) -> new LightningBolt().drawFront(painter, Screen.of(width, height), flash, strike), 0, width, height);
    }

    /** The bolt itself, the first and broadest of its outlines. */
    private static Marks.Mark bolt(int strike, float width, float height) { return sky(1, strike, width, height).of("outline").get(0); }

    static void nothingShowsBetweenStrikes() {
        assert sky(0, 3, 1280, 800).all.isEmpty() && front(0, 3, 1280, 800).all.isEmpty() : "no light without a flash";
    }

    static void eachStrikeHasABoltOfItsOwn() {
        Set<String> bolts = new HashSet<>();
        for (int strike = 0; strike < 20; strike++) {
            bolts.add(bolt(strike, 1280, 800).toString());
            assert bolt(strike, 1280, 800).toString().equals(bolt(strike, 1280, 800).toString()) : "the same strike keeps its bolt";
            assert sky(1, strike, 1280, 800).of("outline").size() >= 4 : "it branches";
        }
        assert bolts.size() == 20 : "each of a shape of its own: " + bolts.size();
    }

    static void theBoltStaysBesideTheHouse() {
        for (float[] screen : SnowTest.SCREENS) {
            for (int strike = 0; strike < 40; strike++) {
                Marks.Mark bolt = bolt(strike, screen[0], screen[1]);
                assert bolt.x < 0.36f * screen[0] || bolt.x > 0.64f * screen[0] : "left or right of the house: " + bolt;
                assert bolt.top < 0 && bolt.bottom <= screen[1] && bolt.tall() > 0.4f * screen[1] : "from the clouds far down the sky: " + bolt + " on " + screen[0] + "x" + screen[1];
            }
        }
    }

    /** How opaque the light is at a place, of all the glows over it. */
    private static double lightAt(Marks marks, float x, float y, float least) {
        double dark = 1;
        for (Marks.Mark glow : marks.of("glow")) {
            float radius = glow.wide() / 2;
            if (radius < least) continue;
            double out = Math.min(1, Math.hypot(x - glow.x, y - glow.y) / radius);
            dark *= 1 - glow.alpha() * (1 - Easing.smooth((float) out));
        }
        return 1 - dark;
    }

    static void theSkyLightsUpFromTheBolt() {
        for (int strike = 0; strike < 20; strike++) {
            Marks flash = sky(1, strike, 1280, 800);
            Marks.Mark bolt = flash.of("outline").get(0);
            float far = bolt.x < 640 ? 1270 : 10;
            assert lightAt(flash, bolt.x, 300, 0) > 2 * lightAt(flash, far, 300, 0) : "brightest at the bolt, and fading away from it";
        }
    }

    /** Photosensitive eyes: the light over the whole screen is at most as strong as the even flash it replaced, at its height and as it fades, and nowhere stronger but close by the bolt. */
    static void theFlashIsNeverBrighterThanItWas() {
        for (float[] screen : SnowTest.SCREENS) {
            float width = screen[0], height = screen[1];
            for (int strike = 0; strike < 12; strike++) {
                for (float flash : new float[] {1, 0.65f, 0.3f}) {
                    Marks sky = sky(flash, strike, width, height), front = front(flash, strike, width, height);
                    double skySum = 0, frontSum = 0;
                    int places = 0;
                    for (float x = width / 48; x < width; x += width / 24) {
                        for (float y = height / 48; y < height; y += height / 24, places++) {
                            double light = lightAt(sky, x, y, 0.3f * Math.min(width, height)), before = lightAt(front, x, y, 0);
                            assert light <= SKY_WAS * flash + 0.01 && before <= FRONT_WAS * flash + 0.01 : light + " and " + before + " at " + x + ", " + y + " for " + flash;
                            skySum += lightAt(sky, x, y, 0);
                            frontSum += before;
                        }
                    }
                    assert skySum / places <= SKY_WAS * flash && frontSum / places <= FRONT_WAS * flash : "on average " + skySum / places + " and " + frontSum / places;
                }
            }
        }
    }

    /** A strike in a storm's rain, of every shape: few calls, and soft light enough that the whole frame stays within SkyBudgetTest's cap. */
    static void itStaysCheap() {
        for (float[] screen : SnowTest.SCREENS) {
            for (int strike = 0; strike < 12; strike++) {
                Marks sky = sky(1, strike, screen[0], screen[1]), front = front(1, strike, screen[0], screen[1]), rain = RainTest.rain(Rainfall.DRIVEN, Layer.BEHIND_HOUSE, 5, screen[0], screen[1]),
                        near = RainTest.rain(Rainfall.DRIVEN, Layer.IN_FRONT, 5, screen[0], screen[1]);
                int calls = sky.cost.calls + front.cost.calls + rain.cost.calls + near.cost.calls;
                double cover = sky.cost.cover() + front.cost.cover() + rain.cost.cover() + near.cost.cover();
                assert calls <= 145 && cover <= 1.9 : "a strike in its rain: " + calls + " calls and " + cover + " screens, of them " + rain.cost.cover() + " of rain";
            }
        }
    }
}
