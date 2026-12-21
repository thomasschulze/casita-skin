// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import static io.github.thomasschulze.casita.render.SkyGradientTest.blue;
import static io.github.thomasschulze.casita.render.SkyGradientTest.green;
import static io.github.thomasschulze.casita.render.SkyGradientTest.red;

import io.github.thomasschulze.casita.animation.SkyBodyMotion;
import io.github.thomasschulze.casita.animation.SunPosition;
import io.github.thomasschulze.casita.render.PlacedFills.Fill;
import io.github.thomasschulze.casita.render.PlacedFills.Kind;
import java.util.List;
import java.util.stream.Collectors;

/** A luminous sun with soft, uneven rays, low and orange at the horizon, a warm glow behind clouds. */
public final class SunTest {
    private static final int[][] SCREENS = {{1280, 800}, {800, 480}, {1920, 1080}, {1024, 768}, {800, 800}, {480, 800}, {800, 1280}, {1080, 1920}, {600, 1024}};
    private static final SunPosition LOW = SunPosition.setting(0);

    public static void main(String[] args) {
        aHotCoreWithinABrightDisc();
        bloomsWithoutARim();
        itsRaysAreUnevenAndTaper();
        theRaysTurnAndReachAsItMoves();
        theRaysStayOnTheScreen();
        aLowSunIsRedderAndGlowsWider();
        itsGlowSetsWithIt();
        behindCloudsItIsAWarmGlowWithoutAnEdge();
        underDenseCloudItMeltsIntoThem();
        itsLightLiesOverTheCloudsBeforeIt();
        aLowSunBehindCloudsStaysWarm();
        overDenseCloudItsLightLeansToPeachNotYellow();
        System.out.println("SunTest passed");
    }

    private static PlacedFills sun(SunPosition at, SkyBodyMotion motion, float sunlight) { return sun(at, motion, sunlight, 1280, 800); }

    private static PlacedFills sun(SunPosition at, SkyBodyMotion motion, float sunlight, float width, float height) {
        PlacedFills painter = new PlacedFills();
        SkyBodyPlace place = ShowLayout.of(width, height).sunAt(at);
        new Sun().draw(painter, place, at, motion, Screen.of(width, height), sunlight);
        new Sun().drawThroughClouds(painter, place, at, motion, Screen.of(width, height), sunlight);
        assert painter.depth == 0 : "every save is restored";
        return painter;
    }

    /** The streaks of light around the disc. */
    private static List<Fill> rays(PlacedFills sun) { return sun.of(Kind.GLOW).stream().filter(glow -> !glow.isRound()).collect(Collectors.toList()); }

    /** The round glows behind the disc, the widest first. */
    private static List<Fill> halos(PlacedFills sun) {
        return sun.of(Kind.GLOW).stream().filter(glow -> glow.isRound() && glow.width() > 3 * radius()).sorted((a, b) -> Float.compare(b.width(), a.width())).collect(Collectors.toList());
    }

    private static PlacedFills day() { return sun(SunPosition.TYPICAL_DAY, SkyBodyMotion.REST, 1); }

    static void aHotCoreWithinABrightDisc() {
        Fill disc = day().only(Kind.BALL);
        SkyBodyPlace corner = SkyBodyPlace.inCorner(1280, 800);
        assert near(disc.x(), corner.centerX()) && near(disc.y(), corner.centerY()) && near(disc.width() / 2, corner.radius()) : "in its place: " + disc;
        assert Colors.luminance(disc.from) > Colors.luminance(disc.to) + 0.1f : "hotter in the middle: " + disc;
        assert disc.alpha() == 1 && red(disc.to) > 240 && blue(disc.to) < 120 : "a golden rim: " + disc;
    }

    static void bloomsWithoutARim() {
        List<Fill> glows = halos(day());
        float disc = SkyBodyPlace.RADIUS * 800;
        Fill widest = glows.get(0), tightest = glows.get(glows.size() - 1);
        assert widest.width() / 2 > 4 * disc && widest.alpha() < 0.5f : "a wide, faint bloom: " + widest;
        assert tightest.width() / 2 < 3 * disc && tightest.alpha() > widest.alpha() : "a tighter, brighter corona: " + tightest;
        PlacedFills moving = sun(SunPosition.TYPICAL_DAY, SkyBodyMotion.of(1, 1), 1);
        assert halos(moving).get(0).width() > widest.width() : "it swells as the sun moves";
        assert moving.only(Kind.BALL).width() == day().only(Kind.BALL).width() : "the disc does not";
    }

    static void itsRaysAreUnevenAndTaper() {
        List<Fill> rays = rays(day());
        assert rays.size() == Sun.RAYS : "its rays: " + rays.size();
        long lengths = rays.stream().map(ray -> Math.round(reach(ray))).distinct().count();
        assert lengths >= 5 : "of many lengths: " + lengths;
        for (Fill ray : rays) {
            assert reach(ray) < Sun.farthestReach() * radius() && reach(ray) > 1.4f * radius() : "each shows outside the disc: " + ray;
            assert ray.nearest(ray.x(), ray.y()) < 0.35f * ray.farthest(ray.x(), ray.y()) : "a slim streak that fades to its tip: " + ray;
        }
    }

    static void theRaysTurnAndReachAsItMoves() {
        List<Fill> still = rays(day()), moving = rays(sun(SunPosition.TYPICAL_DAY, SkyBodyMotion.of(1, 1), 1));
        long stretches = 0;
        java.util.Set<Integer> shares = new java.util.HashSet<>();
        for (int i = 0; i < still.size(); i++) {
            assert Math.hypot(moving.get(i).x() - still.get(i).x(), moving.get(i).y() - still.get(i).y()) > 5 : "ray " + i + " turns";
            float share = reach(moving.get(i)) / reach(still.get(i));
            if (share > 1.02f) stretches++;
            shares.add(Math.round(100 * share));
        }
        assert stretches == still.size() && shares.size() >= 3 : "they breathe, each in its own measure: " + shares;
    }

    static void theRaysStayOnTheScreen() {
        for (int[] screen : SCREENS) {
            for (float swing = -1; swing <= 1; swing += 0.125f) {
                for (Fill ray : rays(sun(SunPosition.TYPICAL_DAY, SkyBodyMotion.of(swing, 1), 1, screen[0], screen[1]))) {
                    assert ray.right <= screen[0] && ray.top >= 0 : "a ray leaves the screen at " + screen[0] + "x" + screen[1] + ": " + ray;
                }
            }
        }
    }

    static void aLowSunIsRedderAndGlowsWider() {
        PlacedFills low = sun(LOW, SkyBodyMotion.REST, 1), high = day();
        assert halos(low).get(0).width() > 1.2f * halos(high).get(0).width() : "a wider bloom";
        Fill lowDisc = low.only(Kind.BALL), highDisc = high.only(Kind.BALL);
        assert green(lowDisc.to) < green(highDisc.to) - 60 && red(lowDisc.to) > 230 : "deep orange: " + lowDisc;
        assert blue(lowDisc.from) < blue(highDisc.from) : "red gold within: " + lowDisc;
        assert VeiledSun.lowness(SunPosition.TYPICAL_DAY.elevation()) == 0 && VeiledSun.lowness(0) == 1 && VeiledSun.lowness(5) > 0 && VeiledSun.lowness(5) < 1;
    }

    /** The glow is much wider than the sun, so it must be gone by the time the sun is, not vanish with it. */
    static void itsGlowSetsWithIt() {
        float last = 0;
        for (float e = -5; e <= 1; e += 0.05f) {
            float glow = 0;
            for (Fill fill : sun(SunPosition.setting(e), SkyBodyMotion.REST, 1).of(Kind.GLOW)) if (fill.isRound() && fill.width() > 4 * radius()) glow = Math.max(glow, fill.alpha());
            assert Math.abs(glow - last) < 0.06f : "no jump at " + e + ": " + last + " to " + glow;
            last = glow;
        }
        assert last > 0.4f : "full above the horizon: " + last;
    }

    /** Thin clouds and haze take the sun's rays and its edge, never its warmth: more glow than disc, nothing like the moon. */
    static void behindCloudsItIsAWarmGlowWithoutAnEdge() {
        PlacedFills veiled = sun(SunPosition.TYPICAL_DAY, SkyBodyMotion.REST, 0.35f);
        assert rays(veiled).isEmpty() && veiled.of(Kind.BALL).isEmpty() : "no rays and no hard rim: " + veiled.fills;
        for (Fill glow : veiled.of(Kind.GLOW)) assert red(glow.from) - blue(glow.from) >= 25 : "warm, not cool: " + glow;
        Fill core = brightest(veiled);
        assert core.alpha() > 0.9f && core.width() / 2 < 2 * radius() && Colors.luminance(core.from) > 0.9f : "a bright, warm white core: " + core;
        assert halos(veiled).get(0).width() / 2 > 4 * radius() : "in a wide glow";
        assert sun(SunPosition.TYPICAL_DAY, SkyBodyMotion.REST, 0).fills.isEmpty() : "gone behind a closed sky";
        float lastRays = 1.01f, lastDisc = 1.01f;
        for (float light = 1; light >= 0.05f; light -= 0.05f) {
            PlacedFills at = sun(SunPosition.TYPICAL_DAY, SkyBodyMotion.REST, light);
            List<Fill> rays = rays(at), disc = at.of(Kind.BALL);
            float alpha = rays.isEmpty() ? 0 : rays.get(0).alpha(), edge = disc.isEmpty() ? 0 : disc.get(0).alpha();
            assert alpha <= lastRays && lastRays - alpha < 0.25f : "the rays go smoothly at " + light;
            assert edge <= lastDisc && lastDisc - edge < 0.3f : "the edge melts smoothly at " + light + ": " + lastDisc + " to " + edge;
            lastRays = alpha;
            lastDisc = edge;
        }
    }

    /** The denser the cloud, the more the disc melts, until only a brighter patch shows where the sun stands. */
    static void underDenseCloudItMeltsIntoThem() {
        Fill veiled = brightest(sun(SunPosition.TYPICAL_DAY, SkyBodyMotion.REST, 0.35f)), dense = brightest(sun(SunPosition.TYPICAL_DAY, SkyBodyMotion.REST, 0.2f));
        assert dense.alpha() < 0.6f && dense.alpha() < veiled.alpha() - 0.3f : "no disc left: " + dense;
        for (Fill glow : sun(SunPosition.TYPICAL_DAY, SkyBodyMotion.REST, 0.2f).of(Kind.GLOW)) {
            assert glow.width() / 2 > 2 * radius() : "only a wide, soft patch: " + glow;
            assert red(glow.from) - blue(glow.from) >= 25 : "and warm: " + glow;
        }
    }

    /**
     * What clouds pass before, the sun's light lies over: the clear sun's hot core, behind thicker ones its bloom and a
     * sheen of its light. Split so, the clear sun is the same as before, its hot core drawn last.
     */
    static void itsLightLiesOverTheCloudsBeforeIt() {
        for (float light : new float[] {1, 0.8f, 0.35f, 0.2f}) {
            for (SunPosition at : new SunPosition[] {SunPosition.TYPICAL_DAY, LOW}) {
                SkyBodyPlace place = ShowLayout.of(1280, 800).sunAt(at);
                PlacedFills behind = new PlacedFills(), over = new PlacedFills();
                new Sun().draw(behind, place, at, SkyBodyMotion.REST, Screen.of(1280, 800), light);
                new Sun().drawThroughClouds(over, place, at, SkyBodyMotion.REST, Screen.of(1280, 800), light);
                Fill sheen = brightest(over);
                assert sheen.kind == Kind.GLOW && near(sheen.x(), place.centerX()) && near(sheen.y(), place.centerY()) && sheen.width() / 2 > place.radius()
                        : "over the clouds, a glow round the sun wider than its disc at " + light + ": " + sheen;
                Fill last = over.fills.get(over.fills.size() - 1);
                assert last.width() / 2 > place.radius() && last.width() / 2 < 4 * place.radius() : "its hot core or sheen last, over all else: " + last;
                if (light >= 0.8f) {
                    assert over.fills.size() == 1 && !behind.of(Kind.BALL).isEmpty() : "the clear sun's disc and bloom behind the clouds, only its core over them";
                } else {
                    assert halos(over).get(0).width() / 2 > 4 * radius() && halos(behind).stream().noneMatch(glow -> glow.width() / 2 > 4 * radius()) : "behind them, its bloom over them";
                }
            }
        }
    }

    static void aLowSunBehindCloudsStaysWarm() {
        Fill high = brightest(sun(SunPosition.TYPICAL_DAY, SkyBodyMotion.REST, 0.35f));
        for (Fill glow : sun(SunPosition.setting(2), SkyBodyMotion.REST, 0.35f).of(Kind.GLOW)) {
            assert green(glow.from) < green(high.from) - 10 && blue(glow.from) < blue(high.from) - 30 : "golden, as the clear low sun: " + glow;
        }
    }

    /**
     * Over the dark teal and blue-grey of dense cloud a yellow light would turn olive, so what of the sun lies over
     * them there leans to a peach cream instead: no more green over blue than red over green, and still warm.
     */
    static void overDenseCloudItsLightLeansToPeachNotYellow() {
        SkyBodyPlace place = ShowLayout.of(1280, 800).sunAt(SunPosition.TYPICAL_DAY);
        PlacedFills over = new PlacedFills();
        new Sun().drawThroughClouds(over, place, SunPosition.TYPICAL_DAY, SkyBodyMotion.REST, Screen.of(1280, 800), 0.2f);
        for (Fill glow : over.of(Kind.GLOW)) {
            int r = red(glow.from), g = green(glow.from), b = blue(glow.from);
            assert g - b <= r - g && r - b >= 25 : "peach, not yellow: " + glow;
        }
    }

    /** The strongest glow round the sun. */
    private static Fill brightest(PlacedFills sun) {
        return sun.of(Kind.GLOW).stream().filter(Fill::isRound).max((a, b) -> Float.compare(a.alpha(), b.alpha())).get();
    }

    private static float radius() { return SkyBodyPlace.RADIUS * 800; }
    /** How far from the sun's middle a ray's tip lies. */
    private static float reach(Fill ray) {
        SkyBodyPlace corner = SkyBodyPlace.inCorner(1280, 800);
        return ray.farthest(corner.centerX(), corner.centerY());
    }
    private static boolean near(float a, float b) { return Math.abs(a - b) < 0.5f; }
}
