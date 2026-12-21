// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import java.util.List;

/** Snow as it shows on the screen: near and far, drifting without a jump, and never long over the house's face. */
public final class SnowTest {
    private static final int COLOR = 0xFFABCDEF;
    static final float[][] SCREENS = {{1280, 800}, {800, 1280}, {800, 480}, {480, 480}};

    public static void main(String[] args) {
        itIsFullOfFlakesButFewAreNear();
        itFallsGentlyAndNothingJumps();
        nearFlakesPassAroundTheFace();
        itStaysCheap();
        System.out.println("SnowTest passed");
    }

    static Marks snow(Layer layer, float seconds, float width, float height) {
        Snow snow = new Snow();
        return Marks.of((painter, s) -> snow.draw(painter, Screen.of(width, height), s, layer, COLOR), seconds, width, height);
    }

    static void itIsFullOfFlakesButFewAreNear() {
        for (float[] screen : SCREENS) {
            List<Marks.Mark> near = snow(Layer.IN_FRONT, 9, screen[0], screen[1]).visible(), behind = snow(Layer.BEHIND_HOUSE, 9, screen[0], screen[1]).visible();
            assert near.size() >= 8 && 3 * near.size() / 2 <= behind.size() : "a few near, each with a halo: " + near.size() / 2 + " before and " + behind.size() + " behind the house";
            double nearSize = near.stream().mapToDouble(Marks.Mark::wide).average().orElse(0);
            double middleSize = behind.stream().filter(m -> m.kind.equals("ball")).mapToDouble(Marks.Mark::wide).average().orElse(0);
            assert nearSize > 2 * middleSize : "near flakes are larger: " + nearSize + " and " + middleSize;
        }
    }

    static void itFallsGentlyAndNothingJumps() {
        for (Layer layer : Layer.values()) {
            Snow snow = new Snow();
            // A hundredth of a second moves a flake at most two pixels: slower than a quarter of the screen a second.
            Marks.assertNothingJumps("snow " + layer, (painter, s) -> snow.draw(painter, Screen.of(1280, 800), s, layer, COLOR), 700, 12, 2, 1280, 800);
        }
    }

    /** Whatever the screen, no flake before the house hangs over its eyes and mouth as it stands at rest. */
    static void nearFlakesPassAroundTheFace() {
        for (float[] screen : SCREENS) {
            float width = screen[0], height = screen[1];
            FigureFit house = ShowLayout.of(width, height).houseAt(0);
            float unit = house.houseWidth(), halfWidth = (CasitaGeometry.EYE_X + CasitaGeometry.EYE_RADIUS) * unit;
            float top = house.centerY() + (CasitaGeometry.EYE_Y - CasitaGeometry.EYE_RADIUS) * unit, bottom = house.centerY() + (CasitaGeometry.MOUTH_Y + 0.1f) * unit;
            for (float seconds = 0; seconds < 300; seconds += 0.7f) {
                for (Marks.Mark flake : snow(Layer.IN_FRONT, seconds, width, height).visible()) {
                    assert flake.y < top || flake.y > bottom || Math.abs(flake.x - house.centerX()) > halfWidth : flake + " over the face after " + seconds + " s on " + width + "x" + height;
                }
            }
        }
    }

    static void itStaysCheap() {
        for (float[] screen : SCREENS) {
            Marks front = snow(Layer.IN_FRONT, 5, screen[0], screen[1]), behind = snow(Layer.BEHIND_HOUSE, 5, screen[0], screen[1]);
            int calls = front.cost.calls + behind.cost.calls;
            assert calls <= 155 && front.cost.cover() + behind.cost.cover() < 0.2 : calls + " calls, " + front.cost.cover() + " and " + behind.cost.cover() + " screens";
        }
    }
}
