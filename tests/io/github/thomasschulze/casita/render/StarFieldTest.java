// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.render.PlacedFills.Fill;
import io.github.thomasschulze.casita.render.PlacedFills.Kind;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

/** A calm, deep field of stars: three depths, a faint milky band, fewer toward the horizon, none through the moon. */
public final class StarFieldTest {
    private static final float WIDTH = 1280, HEIGHT = 800;
    /** Moments all through the hours the field takes to come round. */
    private static final float[] MOMENTS = {0, 97, 423, 1234.5f, 5000, 20_011, 86_000};
    private static final StarField STARS = new StarField();

    public static void main(String[] args) {
        bigMediumAndSmallInThreeColors();
        theNearerTheFaster();
        fewerAndFainterTowardTheHorizon();
        theMoonHidesWhatIsBehindIt();
        starsComeAndGoUnseen();
        theyTwinkleCalmlyAndUnevenly();
        aFewBrightOnesGlowAndSparkle();
        aMilkyBandGathersTheFaintOnes();
        starlightDimsThem();
        System.out.println("StarFieldTest passed");
    }

    private static PlacedFills stars(float seconds, float starlight) {
        PlacedFills painter = new PlacedFills();
        STARS.draw(painter, Screen.of(WIDTH, HEIGHT), seconds, starlight, SkyBodyPlace.inCorner(WIDTH, HEIGHT));
        assert painter.depth == 0 : "every save is restored";
        return painter;
    }

    private static List<Fill> points(float seconds) { return stars(seconds, 1).of(Kind.CIRCLE); }

    static void bigMediumAndSmallInThreeColors() {
        float smallest = Float.MAX_VALUE, biggest = 0;
        Set<Integer> colors = new TreeSet<>();
        int small = 0;
        List<Fill> points = points(0);
        for (Fill star : points) {
            smallest = Math.min(smallest, star.width());
            biggest = Math.max(biggest, star.width());
            colors.add(star.from & 0xFFFFFF);
            if (star.width() < 2.2f) small++;
        }
        assert points.size() > 45 && points.size() < 110 : "a rich sky that stays cheap: " + points.size();
        assert biggest > 3 * smallest && small > points.size() / 2 : "most tiny, a few big: " + smallest + " to " + biggest;
        assert colors.size() == 3 : "warm, white and blue ones";
    }

    /** Each star still there a second later, with how far it went. */
    private static List<float[]> drifts(float seconds) {
        List<Fill> before = points(seconds), after = points(seconds + 1);
        List<float[]> drifts = new ArrayList<>();
        for (Fill star : before) {
            for (Fill later : after) {
                float way = star.x() - later.x();
                if (star.y() == later.y() && star.width() == later.width() && way > 0 && way < 5) drifts.add(new float[] {star.width(), way, star.x(), star.y()});
            }
        }
        return drifts;
    }

    static void theNearerTheFaster() {
        Set<Integer> paces = new TreeSet<>();
        float tiny = 0, big = 0;
        for (float[] drift : drifts(0)) {
            paces.add(Math.round(20 * drift[1]));
            if (drift[0] < 2) tiny = drift[1];
            if (drift[0] > 4) big = drift[1];
            assert drift[1] < 4 : "slow: " + drift[1];
        }
        assert paces.size() == 3 : "three depths: " + paces;
        assert big > 1.5f * tiny && tiny > 0.2f : "the big ones are nearer: " + big + " and " + tiny;
    }

    static void fewerAndFainterTowardTheHorizon() {
        int high = 0, low = 0;
        float highLight = 0, lowLight = 0;
        for (float seconds : MOMENTS) {
            for (Fill star : points(seconds)) {
                if (star.y() < HEIGHT / 3) { high++; highLight += star.alpha(); }
                if (star.y() > HEIGHT * 2 / 3) { low++; lowLight += star.alpha(); }
            }
        }
        assert high > 2 * low && low > 0 : "fewer low down: " + high + " and " + low;
        assert highLight / high > 1.3f * lowLight / low : "and fainter in the haze: " + highLight / high + " and " + lowLight / low;
    }

    static void theMoonHidesWhatIsBehindIt() {
        SkyBodyPlace moon = SkyBodyPlace.inCorner(WIDTH, HEIGHT);
        for (float seconds = 0; seconds < 2000; seconds += 10) {
            for (Fill star : points(seconds)) {
                assert Math.hypot(star.x() - moon.centerX(), star.y() - moon.centerY()) > 1.1f * moon.radius() : "no star on the moon after " + seconds + ": " + star;
            }
        }
    }

    /** From one frame to the next no star pops in or out: it fades near the moon, or crosses an edge of the screen. */
    static void starsComeAndGoUnseen() {
        SkyBodyPlace moon = SkyBodyPlace.inCorner(WIDTH, HEIGHT);
        for (float seconds = 0; seconds < 4000; seconds += 3.7f) {
            List<Fill> now = points(seconds), next = points(seconds + 1 / 30f);
            for (List<Fill>[] pair : java.util.Arrays.asList(pair(now, next), pair(next, now))) {
                for (Fill star : pair[0]) {
                    boolean stays = pair[1].stream().anyMatch(other -> other.y() == star.y() && Math.abs(other.x() - star.x()) < 0.5f);
                    boolean atTheSide = star.right < 1 || star.left > WIDTH - 1;
                    assert stays || atTheSide || star.alpha() < 0.05f : "a star pops after " + seconds + ": " + star;
                }
            }
        }
    }

    @SuppressWarnings("unchecked")
    private static List<Fill>[] pair(List<Fill> from, List<Fill> to) { return new List[] {from, to}; }

    static void theyTwinkleCalmlyAndUnevenly() {
        List<Fill> first = points(0);
        for (int i = 0; i < 10; i++) {
            float least = 1, most = 0, last = -1;
            List<Integer> peaks = new ArrayList<>();
            float rising = 0;
            for (int frame = 0; frame < 30 * 60; frame++) {
                Fill star = sameStar(first.get(i), points(frame / 30f));
                if (star == null) break;
                float alpha = star.alpha();
                assert last < 0 || Math.abs(alpha - last) < 0.06f : "calmly: " + last + " to " + alpha;
                if (last >= 0 && alpha < last && rising > 0) peaks.add(frame);
                if (last >= 0 && alpha != last) rising = alpha - last;
                last = alpha;
                least = Math.min(least, alpha);
                most = Math.max(most, alpha);
            }
            if (peaks.size() < 4) continue;
            assert most > least + 0.1f : "it twinkles";
            Set<Integer> gaps = new TreeSet<>();
            for (int k = 1; k < peaks.size(); k++) gaps.add((peaks.get(k) - peaks.get(k - 1)) / 6);
            assert gaps.size() > 1 : "not to a beat: " + gaps;
        }
    }

    private static Fill sameStar(Fill star, List<Fill> later) {
        for (Fill other : later) if (other.y() == star.y() && other.width() == star.width()) return other;
        return null;
    }

    static void aFewBrightOnesGlowAndSparkle() {
        int sparkled = 0;
        for (float seconds = 0; seconds < 60; seconds += 1) {
            PlacedFills sky = stars(seconds, 1);
            List<Fill> halos = sky.of(Kind.GLOW).stream().filter(glow -> glow.width() < 0.1f * HEIGHT).collect(java.util.stream.Collectors.toList());
            assert halos.size() >= 4 && halos.size() <= 10 : "only a few glow: " + halos.size();
            List<Fill> sparkles = sky.of(Kind.OUTLINE);
            sparkled += sparkles.size();
            assert sparkles.size() <= 5 : "and fewer sparkle at once: " + sparkles.size();
            for (Fill sparkle : sparkles) assert sparkle.width() < 0.04f * HEIGHT && sparkle.alpha() < 0.95f : "small and gentle: " + sparkle;
        }
        assert sparkled > 10 : "now and then one sparkles: " + sparkled;
    }

    static void aMilkyBandGathersTheFaintOnes() {
        List<Fill> band = stars(0, 1).of(Kind.GLOW).stream().filter(glow -> glow.width() > 0.1f * HEIGHT).collect(java.util.stream.Collectors.toList());
        assert band.size() >= 4 : "a band of light: " + band.size();
        for (Fill light : band) assert light.alpha() < 0.2f : "very faint: " + light;
    }

    static void starlightDimsThem() {
        List<Fill> clear = stars(0, 1).fills, dim = stars(0, 0.3f).fills;
        float brightest = 0;
        for (Fill fill : dim) brightest = Math.max(brightest, fill.alpha());
        assert brightest <= 0.31f && !clear.isEmpty() : "clouds dim them all: " + brightest;
        assert stars(0, 0).fills.isEmpty() : "gone behind a closed sky";
    }
}
