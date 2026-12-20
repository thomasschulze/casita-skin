// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.render.PlacedFills.Fill;
import io.github.thomasschulze.casita.render.PlacedFills.Kind;
import java.util.List;
import java.util.stream.Collectors;

/** A shooting star: a glowing head on its path, one smooth tapering tail behind it and a few sparks that fall back. */
public final class ShootingStarTest {
    private static final float WIDTH = 1280, HEIGHT = 800;
    private static final ShowLayout LAYOUT = ShowLayout.of(WIDTH, HEIGHT);

    public static void main(String[] args) {
        theHeadGlowsOnItsPath();
        oneTailTapersAwayBehindIt();
        aFewSparksFallBehind();
        itComesAndGoesSmoothlyAndDimly();
        System.out.println("ShootingStarTest passed");
    }

    private static PlacedFills star(float progress, float starlight) {
        PlacedFills painter = new PlacedFills();
        new ShootingStar().draw(painter, LAYOUT, progress, starlight, WIDTH, HEIGHT);
        assert painter.depth == 0 : "every save is restored";
        return painter;
    }

    private static Fill head(PlacedFills star) {
        return star.of(Kind.CIRCLE).stream().filter(fill -> fill.isIn(NightPalette.SHOOTING_STAR)).findFirst().get();
    }

    private static List<Fill> sparks(PlacedFills star) {
        return star.of(Kind.CIRCLE).stream().filter(fill -> fill.isIn(NightPalette.SPARK)).collect(Collectors.toList());
    }

    static void theHeadGlowsOnItsPath() {
        for (float progress : new float[] {0.1f, 0.5f, 0.9f}) {
            PlacedFills star = star(progress, 1);
            Fill head = head(star);
            ShowLayout.Spot spot = LAYOUT.shootingStarAt(progress);
            assert near(head.x(), spot.x()) && near(head.y(), spot.y()) && near(head.width() / 2, ShootingStar.HEAD * HEIGHT) : "on its path: " + head;
            Fill glow = star.only(Kind.GLOW);
            assert near(glow.x(), spot.x()) && near(glow.y(), spot.y()) && glow.width() > 4 * head.width() && glow.alpha() < head.alpha() : "with a soft glow: " + glow;
        }
    }

    static void oneTailTapersAwayBehindIt() {
        PlacedFills star = star(0.5f, 1);
        Fill head = head(star);
        float widest = Float.MAX_VALUE, faintest = 0;
        for (Fill layer : star.of(Kind.SHADED)) {
            assert layer.to >>> 24 == 0 : "fades to nothing: " + layer;
            assert layer.right > head.x() + 0.2f * HEIGHT && layer.top < head.y() - 0.02f * HEIGHT : "trails up and back to the right: " + layer;
            assert layer.left > head.left - head.width() && layer.bottom < head.bottom + head.width() : "nothing of it runs ahead: " + layer;
            assert layer.height() < widest && layer.alpha() > faintest : "the slimmer the brighter, so its edge is soft: " + layer;
            widest = layer.height();
            faintest = layer.alpha();
        }
        assert faintest > 0.5f : "bright at the head: " + faintest;
    }

    static void aFewSparksFallBehind() {
        int most = 0;
        for (float progress = 0.1f; progress <= 0.9f; progress += 0.05f) {
            PlacedFills star = star(progress, 1);
            for (Fill spark : sparks(star)) {
                assert spark.x() > head(star).x() && spark.width() < head(star).width() : "behind the head and smaller: " + spark;
                ShowLayout.Spot start = LAYOUT.shootingStarAt(0), end = LAYOUT.shootingStarAt(1);
                float path = start.y() + (end.y() - start.y()) * (spark.x() - start.x()) / (end.x() - start.x());
                assert spark.y() > path - 0.01f * HEIGHT : "falling off the path, not rising: " + spark;
            }
            most = Math.max(most, sparks(star).size());
        }
        assert most >= 3 && most <= 6 : "a few: " + most;
        // Once let go, a spark lags: its head start on the star only grows.
        float lag = head(star(0.5f, 1)).x() - sparks(star(0.5f, 1)).get(0).x(), later = head(star(0.52f, 1)).x() - sparks(star(0.52f, 1)).get(0).x();
        assert later < lag : "left behind: " + lag + ", " + later;
    }

    static void itComesAndGoesSmoothlyAndDimly() {
        for (float end : new float[] {0, 1}) {
            for (Fill fill : star(end, 1).fills) assert fill.alpha() < 0.02f : "faded at the end of its path: " + fill;
        }
        assert head(star(0.5f, 0.3f)).alpha() < 0.4f * head(star(0.5f, 1)).alpha() : "dimmed like the stars";
        for (float progress = 0; progress < 1; progress += 0.005f) {
            for (Fill spark : sparks(star(progress, 1))) {
                boolean stays = sparks(star(Math.min(1, progress + 0.005f), 1)).stream().anyMatch(other -> Math.hypot(other.x() - spark.x(), other.y() - spark.y()) < 8);
                assert stays || spark.alpha() < 0.12f : "no spark pops at " + progress + ": " + spark;
            }
        }
    }

    private static boolean near(float a, float b) { return Math.abs(a - b) < 0.5f; }
}
