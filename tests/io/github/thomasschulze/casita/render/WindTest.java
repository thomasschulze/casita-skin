// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import java.util.List;

/** The wind's ribbons and leaves as they show on the screen: they come and go in clusters, blow to the right and stay off the face. */
public final class WindTest {
    private static final int COLOR = 0xFFABCDEF;

    public static void main(String[] args) {
        ribbonsGrowInAndShrinkAway();
        gustsComeInClustersWithRests();
        leavesTumbleAcrossToTheRight();
        leavesInFrontPassBelowTheFace();
        leavesAreDimAtNight();
        nothingJumps();
        itStaysCheap();
        System.out.println("WindTest passed");
    }

    private static Marks ribbons(float seconds, float width, float height) {
        return Marks.of((painter, s) -> new WindRibbons().draw(painter, Screen.of(width, height), s, COLOR), seconds, width, height);
    }

    private static Marks leaves(Layer layer, float seconds, float width, float height, int light) {
        return Marks.of((painter, s) -> new Leaves().draw(painter, Screen.of(width, height), s, layer, light), seconds, width, height);
    }

    /** A ribbon is never cut on or off: from nothing it grows long, then shrinks to nothing. */
    static void ribbonsGrowInAndShrinkAway() {
        WindRibbons ribbons = new WindRibbons();
        float before = 0, longest = 0;
        for (float seconds = 0; seconds < 40; seconds += 0.02f) {
            float wide = 0;
            for (Marks.Mark mark : Marks.of((painter, s) -> ribbons.draw(painter, Screen.of(1280, 800), s, COLOR), seconds, 1280, 800).all) wide += mark.wide() * mark.alpha();
            assert Math.abs(wide - before) < 90 || seconds == 0 : "grows and shrinks smoothly, after " + seconds + " s from " + before + " to " + wide;
            before = wide;
            longest = Math.max(longest, wide);
        }
        assert longest > 400 : "long flowing ribbons: " + longest;
    }

    static void gustsComeInClustersWithRests() {
        int still = 0, blowing = 0;
        for (float seconds = 0; seconds < 120; seconds += 0.25f) {
            if (ribbons(seconds, 1280, 800).visible().isEmpty()) still++; else blowing++;
        }
        assert still > 10 && blowing > 2 * still : "mostly blowing, with rests: " + blowing + " and " + still;
    }

    static void leavesTumbleAcrossToTheRight() {
        for (Layer layer : Layer.values()) {
            Marks now = leaves(layer, 20, 1280, 800, 0xFFFFFFFF), next = leaves(layer, 22, 1280, 800, 0xFFFFFFFF);
            assert !now.all.isEmpty() : "leaves " + layer;
            int right = 0;
            for (int i = 0; i < now.all.size(); i++) {
                float moved = next.all.get(i).x - now.all.get(i).x;
                // One that left on the right comes in again on the left.
                if (moved > 0 || moved < -1000) right++;
            }
            assert right == now.all.size() : "they blow to the right: " + right + " of " + now.all.size();
        }
    }

    static void leavesInFrontPassBelowTheFace() {
        for (float[] screen : SnowTest.SCREENS) {
            FigureFit house = ShowLayout.of(screen[0], screen[1]).houseAt(0);
            float chin = house.centerY() + (CasitaGeometry.MOUTH_Y + 0.1f) * house.houseWidth();
            for (float seconds = 0; seconds < 200; seconds += 0.4f) {
                for (Marks.Mark leaf : leaves(Layer.IN_FRONT, seconds, screen[0], screen[1], 0xFFFFFFFF).visible()) {
                    assert leaf.top > chin : leaf + " over the face after " + seconds + " s on " + screen[0] + "x" + screen[1];
                }
            }
        }
    }

    static void leavesAreDimAtNight() {
        List<Marks.Mark> day = leaves(Layer.BEHIND_HOUSE, 20, 1280, 800, WeatherTint.DAY.leafLight).all, night = leaves(Layer.BEHIND_HOUSE, 20, 1280, 800, WeatherTint.NIGHT.leafLight).all;
        for (int i = 0; i < day.size(); i++) {
            assert Colors.luminance(night.get(i).argb) < 0.5f * Colors.luminance(day.get(i).argb) : "by day " + day.get(i) + ", at night " + night.get(i);
        }
    }

    static void nothingJumps() {
        WindRibbons ribbons = new WindRibbons();
        Marks.assertNothingJumps("wind", (painter, s) -> ribbons.draw(painter, Screen.of(1280, 800), s, COLOR), 100, 30, 24, 1280, 800);
        for (Layer layer : Layer.values()) {
            Leaves leaves = new Leaves();
            Marks.assertNothingJumps("leaves " + layer, (painter, s) -> leaves.draw(painter, Screen.of(1280, 800), s, layer, 0xFFFFFFFF), 100, 40, 6, 1280, 800);
        }
    }

    static void itStaysCheap() {
        for (float seconds = 0; seconds < 60; seconds += 0.5f) {
            int calls = ribbons(seconds, 1280, 800).cost.calls;
            for (Layer layer : Layer.values()) calls += leaves(layer, seconds, 1280, 800, 0xFFFFFFFF).cost.calls;
            assert calls <= 120 : calls + " calls after " + seconds;
        }
    }
}
