// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.SunPosition;
import io.github.thomasschulze.casita.animation.TimeOfYear;
import io.github.thomasschulze.casita.animation.Weather;
import java.util.ArrayList;
import java.util.List;

/** Hail and sleet's wet flakes as they show on the screen: hail fast, round and glassy, wet flakes slower than rain and faster than snow, neither with a trail. */
public final class HailTest {
    private static final int COLOR = 0xFFABCDEF;

    public static void main(String[] args) {
        hailstonesAreBallsWithoutATail();
        eachStoneCatchesTheLightOnItsLitSideAndTumbles();
        theyTakeTheLightOfTheirSky();
        theFarPelletsShowAtNightAndStayBehindTheStones();
        sleetsFarSpecksShowAtNightAndStayBehindTheFlakes();
        wetFlakesFallFasterThanSnowAndSlowerThanHail();
        wetFlakesSpreadEvenlyWithoutClumps();
        nothingJumps();
        bothStayCheap();
        System.out.println("HailTest passed");
    }

    private static Marks hail(Layer layer, float seconds) { return hail(layer, seconds, SunPosition.TYPICAL_DAY); }

    private static Marks hail(Layer layer, float seconds, SunPosition sun) { return Marks.of(hail(layer, sun), seconds, 1280, 800); }

    private static Marks.Scene hail(Layer layer, SunPosition sun) {
        CloudLight light = CloudsTest.light(Weather.HAIL, sun, 0, 1280, 800);
        int own = WeatherLook.of(Weather.HAIL, sun).tint.hail;
        return (painter, s) -> new Hail().draw(painter, Screen.of(1280, 800), s, layer, own, light);
    }

    private static Marks wetFlakes(Layer layer, float seconds) { return wetFlakes(layer, seconds, 1280, 800); }

    private static Marks wetFlakes(Layer layer, float seconds, float width, float height) {
        return Marks.of((painter, s) -> new WetFlakes().draw(painter, Screen.of(width, height), s, Rainfall.THIN, layer, COLOR, 1), seconds, width, height);
    }

    static void hailstonesAreBallsWithoutATail() {
        for (Layer layer : Layer.values()) {
            Marks marks = hail(layer, 5);
            assert marks.of("shaded").isEmpty() && marks.of("line").isEmpty() : "no trail behind a stone in " + layer;
            assert wetFlakes(layer, 5).of("shaded").isEmpty() : "nor behind a wet flake in " + layer;
            for (Marks.Mark ball : marks.of("ball")) {
                float along = ball.tall() / ball.wide();
                assert along >= 1 && along <= 1.35f : "round, a little longer than wide at most as it falls: " + ball;
            }
        }
        long front = balls(hail(Layer.IN_FRONT, 5)), behind = balls(hail(Layer.BEHIND_HOUSE, 5));
        assert front > 0 && 5 * front <= behind : "at most every sixth in front: " + front + " and " + behind;
    }

    /** The lit side and the bright spot face the sun or the moon where it stands, as the clouds' do, however the wind leans the hail. */
    static void eachStoneCatchesTheLightOnItsLitSideAndTumbles() {
        double turnedMost = 0;
        for (SunPosition sun : new SunPosition[] {SunPosition.TYPICAL_DAY, SunPosition.setting(2), SunPosition.rising(0), SunPosition.TYPICAL_NIGHT}) {
            double toward = towardLight(sun);
            for (Layer layer : Layer.values()) {
                List<Marks.Mark> now = hail(layer, 5, sun).all, later = hail(layer, 5.15f, sun).all;
                for (int i = 0; i < now.size(); i++) {
                    if (!now.get(i).kind.equals("ball")) continue;
                    Marks.Mark ball = now.get(i), spot = now.get(i + 1);
                    assert spot.kind.equals("circle") && spot.wide() < ball.wide() / 3 : "a small bright spot on each stone: " + spot + " on " + ball;
                    assert Colors.luminance(spot.argb) > Colors.luminance(ball.argb) : "brighter than the stone: " + spot + " on " + ball;
                    assert Math.abs(ball.lightDegrees - toward) < 5 : "lit from " + toward + " degrees by the sun at " + sun + ", not " + ball.lightDegrees;
                    double angle = spotAngle(ball, spot);
                    assert Math.abs(angle - toward) < 35 : "the spot about there, at " + toward + ": " + angle + " degrees, " + spot + " on " + ball;
                    turnedMost = Math.max(turnedMost, Math.abs(angle - spotAngle(later.get(i), later.get(i + 1))));
                }
            }
        }
        assert turnedMost > 8 : "the spot wanders as the stones tumble, at most " + turnedMost + " degrees";
        assert towardLight(SunPosition.TYPICAL_DAY) > 40 && towardLight(SunPosition.TYPICAL_NIGHT) > 40 : "from the top right by a high sun and by the moon";
        assert towardLight(SunPosition.setting(2)) < 10 : "from the right by a low sun, the sky's own light from above keeping it off the undersides";
    }

    /** Where the light on the clouds comes from as seen from the middle of the screen, in degrees counterclockwise from the right. */
    private static double towardLight(SunPosition sun) { return -CloudsTest.light(Weather.HAIL, sun, 0, 1280, 800).degreesToward(640, 400); }

    static void theyTakeTheLightOfTheirSky() {
        float[] day = meanStone(SunPosition.TYPICAL_DAY), sunset = meanStone(SunPosition.setting(2)), night = meanStone(SunPosition.TYPICAL_NIGHT);
        assert night[0] < 0.7f * day[0] : "dimmer at night: " + night[0] + " against " + day[0] + " by day";
        assert sunset[1] > day[1] + 0.015f : "warmer at sunset: red over blue " + sunset[1] + " against " + day[1] + " by day";
    }

    /**
     * Fine hail far off shows at night at least as well as by day, and yet so much fainter than the stones before it that in a
     * still its pellets read as ice far off rather than as stars.
     */
    static void theFarPelletsShowAtNightAndStayBehindTheStones() {
        assertShowsAtNightAndStaysBehind("pellets", hail(Layer.BEHIND_HOUSE, 5, SunPosition.TYPICAL_DAY), hail(Layer.BEHIND_HOUSE, 5, SunPosition.TYPICAL_NIGHT), Weather.HAIL);
    }

    /** Sleet's fine specks far off keep the same rule against its flakes. */
    static void sleetsFarSpecksShowAtNightAndStayBehindTheFlakes() {
        assertShowsAtNightAndStaysBehind("specks", sleet(SunPosition.TYPICAL_DAY), sleet(SunPosition.TYPICAL_NIGHT), Weather.SLEET);
    }

    private static void assertShowsAtNightAndStaysBehind(String fineIce, Marks byDay, Marks atNight, Weather weather) {
        float day = contrast(byDay, "outline", weather, SunPosition.TYPICAL_DAY), night = contrast(atNight, "outline", weather, SunPosition.TYPICAL_NIGHT);
        float larger = contrast(atNight, "ball", weather, SunPosition.TYPICAL_NIGHT);
        assert day > 0.05f : fineIce + " far off by day: " + day;
        assert night > day : fineIce + " as clear against the night sky: " + night + " against " + day + " by day";
        assert night <= 0.4f * larger : fineIce + " far behind the larger ice: " + night + " against " + larger;
    }

    /** Sleet's wet flakes behind the house in the colors of the sun at {@code sun}. */
    private static Marks sleet(SunPosition sun) {
        WeatherLook look = WeatherLook.of(Weather.SLEET, sun);
        float daylight = CloudsTest.light(Weather.SLEET, sun, 0, 1280, 800).daylight();
        return Marks.of((painter, s) -> new WetFlakes().draw(painter, Screen.of(1280, 800), s, look.rainfall, Layer.BEHIND_HOUSE, look.tint.snow, daylight), 5, 1280, 800);
    }

    /** How much brighter than the sky of {@code weather} half way down the first of {@code marks} of {@code kind} shows: {@code outline} is the fine ice far off, {@code ball} a larger piece's lit side. */
    private static float contrast(Marks marks, String kind, Weather weather, SunPosition sun) {
        WeatherLook look = WeatherLook.of(weather, sun);
        int argb = marks.of(kind).get(0).argb;
        return (argb >>> 24) / 255f * (Colors.luminance(argb) - Colors.luminance(SkyGradient.at(sun, look.skyLight, look.storm, TimeOfYear.NONE).colorAt(0.5f)));
    }

    /** The stones' mean brightness, and how much redder than blue they are, as their lit sides show. */
    private static float[] meanStone(SunPosition sun) {
        float bright = 0, warm = 0;
        List<Marks.Mark> balls = hail(Layer.BEHIND_HOUSE, 5, sun).of("ball");
        for (Marks.Mark ball : balls) {
            bright += Colors.luminance(ball.argb);
            warm += (SkyGradientTest.red(ball.argb) - SkyGradientTest.blue(ball.argb)) / 255f;
        }
        return new float[] {bright / balls.size(), warm / balls.size()};
    }

    /** Where on {@code ball} its {@code spot} sits, in degrees counterclockwise from the right. */
    private static double spotAngle(Marks.Mark ball, Marks.Mark spot) {
        assert Math.hypot(spot.x - ball.x, spot.y - ball.y) < ball.wide() / 2 : "on the stone: " + spot + " on " + ball;
        return Math.toDegrees(Math.atan2(ball.y - spot.y, spot.x - ball.x));
    }

    private static long balls(Marks marks) { return marks.of("ball").size(); }

    /** How fast its balls fall, in screen heights a second. */
    private static double speed(Marks.Scene scene) {
        List<Marks.Mark> now = Marks.of(scene, 5, 1280, 800).of("ball"), next = Marks.of(scene, 5.01f, 1280, 800).of("ball");
        double down = 0;
        int count = 0;
        for (int i = 0; i < now.size(); i++) {
            double moved = next.get(i).y - now.get(i).y;
            if (moved > 0) {
                down += moved;
                count++;
            }
        }
        return down / count / 0.01 / 800;
    }

    static void wetFlakesFallFasterThanSnowAndSlowerThanHail() {
        double hail = speed(hail(Layer.BEHIND_HOUSE, SunPosition.TYPICAL_DAY));
        double wet = speed((painter, s) -> new WetFlakes().draw(painter, Screen.of(1280, 800), s, Rainfall.THIN, Layer.BEHIND_HOUSE, COLOR, 1));
        double snow = speed((painter, s) -> new Snow().draw(painter, Screen.of(1280, 800), s, Layer.BEHIND_HOUSE, COLOR));
        assert hail > 2 * wet && wet > 3 * snow : "hail " + hail + ", wet flakes " + wet + ", snow " + snow + " screens a second";
    }

    /**
     * Over time each part of the screen gets its share of wet flakes, those in the top right, by the sun or moon, are no
     * larger or brighter, and no two ever stand side by side, where they would fall together as one bright clump.
     */
    static void wetFlakesSpreadEvenlyWithoutClumps() {
        for (float[] screen : new float[][] {{1280, 800}, {800, 1280}}) {
            float width = screen[0], height = screen[1], side = Math.min(width, height);
            int[] counts = new int[9];
            float[] corner = new float[3], elsewhere = new float[3];
            for (Layer layer : Layer.values()) {
                float closest = Float.MAX_VALUE;
                for (int frame = 0; frame < 600; frame++) {
                    List<Marks.Mark> seen = new ArrayList<>();
                    for (Marks.Mark ball : wetFlakes(layer, 1.83f * frame, width, height).of("ball")) {
                        if (ball.x < 0 || ball.x >= width || ball.y < 0 || ball.y >= height) continue;
                        for (Marks.Mark other : seen) closest = Math.min(closest, (float) Math.hypot(ball.x - other.x, ball.y - other.y));
                        seen.add(ball);
                        int column = (int) (3 * ball.x / width), row = (int) (3 * ball.y / height);
                        counts[3 * row + column]++;
                        float[] sums = column == 2 && row == 0 ? corner : elsewhere;
                        sums[0]++;
                        sums[1] += ball.wide();
                        sums[2] = Math.max(sums[2], Colors.luminance(ball.argb));
                    }
                }
                // Well over the largest flake's width apart.
                assert closest > (layer == Layer.IN_FRONT ? 0.06f : 0.03f) * side : "two flakes " + closest + " px apart in " + layer + " on " + width + " by " + height;
            }
            float all = corner[0] + elsewhere[0];
            for (int cell = 0; cell < 9; cell++) {
                assert Math.abs(9 * counts[cell] / all - 1) < 0.1f : "part " + cell + " of " + width + " by " + height + " holds " + counts[cell] + " of " + all + " flakes";
            }
            float cornerSize = corner[1] / corner[0], size = elsewhere[1] / elsewhere[0];
            assert cornerSize < 1.05f * size : "larger by the moon: " + cornerSize + " against " + size + " on " + width + " by " + height;
            assert corner[2] <= elsewhere[2] : "brighter by the moon: " + corner[2] + " against " + elsewhere[2];
        }
    }

    static void nothingJumps() {
        for (Layer layer : Layer.values()) {
            Marks.assertNothingJumps("hail " + layer, hail(layer, SunPosition.TYPICAL_DAY), 300, 3, 24, 1280, 800);
            Marks.assertNothingJumps("wet flakes " + layer, (painter, s) -> new WetFlakes().draw(painter, Screen.of(1280, 800), s, Rainfall.THIN, layer, COLOR, 1), 300, 6, 8, 1280, 800);
        }
    }

    static void bothStayCheap() {
        int hail = hail(Layer.BEHIND_HOUSE, 5).cost.calls + hail(Layer.IN_FRONT, 5).cost.calls;
        int sleet = wetFlakes(Layer.BEHIND_HOUSE, 5).cost.calls + wetFlakes(Layer.IN_FRONT, 5).cost.calls
                + RainTest.rain(Rainfall.THIN, Layer.BEHIND_HOUSE, 5, 1280, 800).cost.calls + RainTest.rain(Rainfall.THIN, Layer.IN_FRONT, 5, 1280, 800).cost.calls;
        assert hail <= 132 && sleet <= 160 : "hail in " + hail + " calls, sleet in " + sleet;
    }
}
