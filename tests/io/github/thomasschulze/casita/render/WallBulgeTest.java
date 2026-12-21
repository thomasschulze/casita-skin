// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Pose;

public final class WallBulgeTest {
    public static void main(String[] args) {
        onlyARealSquashBowsTheWalls();
        bowsMoreTheFlatterItIsUpToTheCap();
        survivesAMirroredOrFlatHouse();
        System.out.println("WallBulgeTest passed");
    }

    /** At rest, on a stretch, on a uniform scale and through a breath or a nod, the walls stay straight. */
    static void onlyARealSquashBowsTheWalls() {
        assert WallBulge.of(Pose.NEUTRAL) == 0;
        assert WallBulge.of(scaled(1 / 1.1f, 1.1f)) == 0 : "a stretch runs straight";
        assert WallBulge.of(scaled(0.84f, 0.84f)) == 0 : "a uniform scale is no squash";
        assert WallBulge.of(scaled(1.006f, 0.985f)) == 0 : "the idle breath";
        assert WallBulge.of(scaled(1 / 0.975f, 0.975f)) == 0 : "a gentle squash, such as a nod's";
        assert WallBulge.of(scaled(1 / 0.9f, 0.9f)) > 0 : "the landing's squash bows them";
    }

    static void bowsMoreTheFlatterItIsUpToTheCap() {
        float previous = 0;
        for (float squash = 0.04f; squash < 0.4f; squash += 0.01f) {
            float bow = WallBulge.of(scaled(1 / (1 - squash), 1 - squash));
            assert bow >= previous && bow <= WallBulge.MAX : squash + ": " + bow;
            previous = bow;
        }
        assert previous == WallBulge.MAX : "capped: " + previous;
    }

    static void survivesAMirroredOrFlatHouse() {
        assert WallBulge.of(scaled(1 / 0.9f, 0.9f).toBuilder().turnWidth(-1).build()) == WallBulge.of(scaled(1 / 0.9f, 0.9f)) : "a mirrored house bows alike";
        assert WallBulge.of(scaled(0, 1)) == 0 && WallBulge.of(scaled(1, 0)) == 0 && WallBulge.of(scaled(1, -1)) == 0;
    }

    private static Pose scaled(float x, float y) {
        return Pose.NEUTRAL.toBuilder().scale(x, y).build();
    }
}
