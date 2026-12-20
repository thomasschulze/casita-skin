// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.SkyBodyMotion;
import io.github.thomasschulze.casita.animation.SunPosition;
import io.github.thomasschulze.casita.render.PlacedFills.Fill;
import io.github.thomasschulze.casita.render.PlacedFills.Kind;
import java.util.List;
import java.util.stream.Collectors;

/** A luminous sun with soft, uneven rays, low and orange at the horizon, pale behind clouds. */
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
        behindCloudsItIsAPaleDiscWithAHalo();
        System.out.println("SunTest passed");
    }

    private static PlacedFills sun(SunPosition at, SkyBodyMotion motion, float sunlight) { return sun(at, motion, sunlight, 1280, 800); }

    private static PlacedFills sun(SunPosition at, SkyBodyMotion motion, float sunlight, float width, float height) {
        PlacedFills painter = new PlacedFills();
        new Sun().draw(painter, SkyBodyPlace.ofSun(width, height, at), at, motion, width, height, sunlight);
        assert painter.depth == 0 : "every save is restored";
        return painter;
    }

    /** The streaks of light around the disc. */
    private static List<Fill> rays(PlacedFills sun) { return sun.of(Kind.GLOW).stream().filter(glow -> !glow.isRound()).collect(Collectors.toList()); }

    /** The round glows behind the disc, the widest first. */
    private static List<Fill> halos(PlacedFills sun) {
        return sun.of(Kind.GLOW).stream().filter(glow -> glow.isRound() && glow.width() > 1.5f * sun.only(Kind.BALL).width()).collect(Collectors.toList());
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
        assert Sun.lowness(SunPosition.TYPICAL_DAY.elevation()) == 0 && Sun.lowness(0) == 1 && Sun.lowness(5) > 0 && Sun.lowness(5) < 1;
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

    static void behindCloudsItIsAPaleDiscWithAHalo() {
        PlacedFills veiled = sun(SunPosition.TYPICAL_DAY, SkyBodyMotion.REST, 0.35f), closed = sun(SunPosition.TYPICAL_DAY, SkyBodyMotion.REST, 0.2f);
        Fill disc = veiled.only(Kind.BALL);
        assert rays(veiled).isEmpty() : "no rays through the clouds";
        assert red(disc.to) - blue(disc.to) < 60 : "pale, not yellow: " + disc;
        assert disc.alpha() < 0.8f && disc.alpha() > 0.3f && closed.only(Kind.BALL).alpha() < disc.alpha() : "fainter the thicker the clouds: " + disc;
        assert !halos(veiled).isEmpty() && !halos(closed).isEmpty() : "with a halo";
        assert sun(SunPosition.TYPICAL_DAY, SkyBodyMotion.REST, 0).fills.isEmpty() : "gone behind a closed sky";
        float last = 1.01f;
        for (float light = 1; light >= 0.05f; light -= 0.05f) {
            List<Fill> rays = rays(sun(SunPosition.TYPICAL_DAY, SkyBodyMotion.REST, light));
            float alpha = rays.isEmpty() ? 0 : rays.get(0).alpha();
            assert alpha <= last && last - alpha < 0.25f : "the rays go smoothly at " + light;
            last = alpha;
        }
    }

    private static float radius() { return SkyBodyPlace.RADIUS * 800; }
    /** How far from the sun's middle a ray's tip lies. */
    private static float reach(Fill ray) {
        SkyBodyPlace corner = SkyBodyPlace.inCorner(1280, 800);
        return ray.farthest(corner.centerX(), corner.centerY());
    }
    private static boolean near(float a, float b) { return Math.abs(a - b) < 0.5f; }
    private static int red(int argb) { return (argb >> 16) & 0xFF; }
    private static int green(int argb) { return (argb >> 8) & 0xFF; }
    private static int blue(int argb) { return argb & 0xFF; }
}
