// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.haeuschen.render;

import io.github.thomasschulze.haeuschen.animation.Pose;
import io.github.thomasschulze.haeuschen.animation.ShowFrame;
import io.github.thomasschulze.haeuschen.animation.Weather;
import java.util.ArrayList;
import java.util.List;

public final class NightSceneTest {
    /** Records the operations, and the circles and ovals drawn outside any transform. */
    static final class Recorder extends CasitaRendererTest.Recorder {
        final List<float[]> circles = new ArrayList<>();
        final List<Integer> circleColors = new ArrayList<>();
        final List<float[]> ovals = new ArrayList<>();
        float[] firstRect;
        @Override public void fillCircle(float cx, float cy, float radius, int argb) {
            super.fillCircle(cx, cy, radius, argb);
            if (depth == 0) {
                circles.add(new float[] {cx, cy, radius});
                circleColors.add(argb);
            }
        }
        @Override public void fillOval(float left, float top, float right, float bottom, int argb) {
            super.fillOval(left, top, right, bottom, argb);
            if (depth == 0) ovals.add(new float[] {left, top, right, bottom});
        }
        @Override public void fillRoundRect(float left, float top, float right, float bottom, float radius, int argb) {
            super.fillRoundRect(left, top, right, bottom, radius, argb);
            if (firstRect == null) firstRect = new float[] {left, top, right, bottom};
        }
    }

    static final CasitaStyle STYLE = CasitaStyle.withBodyColor(0xFF112233);

    public static void main(String[] args) {
        drawsSkyStarsMoonHillShadowAndHouse();
        theHouseIsAsLargeAsTheVoiceSkinsAndSways();
        theHouseStandsOnTheHill();
        theShadowShrinksAsItJumps();
        drawsAShootingStarOnlyWhileOneCrosses();
        starsTwinkleAndScroll();
        sunshineIsADaySkyWithTheSun();
        rainFallsBehindAndInFrontOfTheHouse();
        snowFallsOnASnowyHill();
        cloudsDriftAcross();
        aStormLightsUpWithItsLightning();
        fogHailAndWindShow();
        everyWeatherDrawsOnTheScreenAndRestoresTheCanvas();
        System.out.println("NightSceneTest passed");
    }

    static ShowFrame frame(Pose pose, float sway, float shootingStar, float seconds) {
        return new ShowFrame(null, pose, sway, shootingStar, seconds);
    }

    static void drawsSkyStarsMoonHillShadowAndHouse() {
        Recorder recorder = new Recorder();
        new NightScene().draw(recorder, frame(Pose.NEUTRAL, 0, -1, 1), STYLE, 800, 480);
        assert recorder.depth == 0 : "every save is restored";
        assert recorder.calls.get(0).equals("roundRect " + CasitaRendererTest.Recorder.hex(NightPalette.SKY)) : recorder.calls.get(0);
        assert recorder.firstRect[0] == 0 && recorder.firstRect[1] == 0 && recorder.firstRect[2] == 800 && recorder.firstRect[3] == 480;
        assert recorder.circles.size() == StarField.STAR_COUNT + 2 : "stars, then the moon and its shadow: " + recorder.circles.size();
        int last = recorder.circleColors.size() - 1;
        assert recorder.circleColors.get(last) == NightPalette.SKY && recorder.circleColors.get(last - 1) == NightPalette.MOON : "a crescent";
        for (float[] star : recorder.circles) assert star[0] >= 0 && star[0] <= 800 && star[1] >= 0 && star[1] <= 480 : "inside";
        assert recorder.count("oval " + CasitaRendererTest.Recorder.hex(NightPalette.HILL)) == 1 : "the hill";
        assert recorder.ovals.size() == 2 : "the hill and the shadow";
        assert recorder.count("outline FF112233") == 1 : "the awake house in its own color";
    }

    static void theHouseIsAsLargeAsTheVoiceSkinsAndSways() {
        for (float[] size : new float[][] {{1280, 800}, {800, 1280}, {600, 600}}) {
            FigureFit voiceSkin = FigureFit.within(0, 0, size[0], size[1], FigureFit.FULL_SCREEN_PADDING);
            float floor = voiceSkin.centerY() + CasitaGeometry.FLOOR_Y * voiceSkin.houseWidth();
            float swayRoom = Math.min(size[0], size[1]) * FigureFit.FULL_SCREEN_PADDING * NightScene.SWAY_SHARE;
            for (float sway : new float[] {-1, 0, 1}) {
                Recorder recorder = new Recorder();
                new NightScene().draw(recorder, frame(Pose.NEUTRAL, sway, -1, 0), STYLE, size[0], size[1]);
                assert near(recorder.firstX, voiceSkin.centerX() + sway * swayRoom) : recorder.firstX;
                assert near(recorder.firstY, floor) : "same place and size as the voice skin: " + recorder.firstY + " vs " + floor;
            }
        }
    }

    static void theHouseStandsOnTheHill() {
        Recorder recorder = new Recorder();
        new NightScene().draw(recorder, frame(Pose.NEUTRAL, 0, -1, 0), STYLE, 1280, 800);
        float[] hill = recorder.ovals.get(0);
        assert near(hill[1], recorder.firstY) : "the hill's top is the floor";
        assert hill[0] < 0 && hill[2] > 1280 && hill[3] > 800 : "it fills the bottom";
    }

    static void theShadowShrinksAsItJumps() {
        Recorder standing = new Recorder(), jumping = new Recorder();
        new NightScene().draw(standing, frame(Pose.NEUTRAL, 0, -1, 0), STYLE, 1280, 800);
        new NightScene().draw(jumping, frame(Pose.NEUTRAL.toBuilder().offset(0, -0.2f).build(), 0, -1, 0), STYLE, 1280, 800);
        float[] low = standing.ovals.get(1), high = jumping.ovals.get(1);
        assert high[2] - high[0] < 0.8f * (low[2] - low[0]) : "smaller in the air";
        assert near((low[0] + low[2]) / 2, standing.firstX) : "under the house";
    }

    static void drawsAShootingStarOnlyWhileOneCrosses() {
        Recorder none = new Recorder(), star = new Recorder();
        new NightScene().draw(none, frame(Pose.NEUTRAL, 0, -1, 0), STYLE, 1280, 800);
        new NightScene().draw(star, frame(Pose.NEUTRAL, 0, 0.5f, 0), STYLE, 1280, 800);
        String head = "circle " + CasitaRendererTest.Recorder.hex(NightPalette.SHOOTING_STAR);
        assert none.count("line") == star.count("line") - 8 : "a tail of eight pieces";
        assert star.count(head) == 1 && none.count(head) == 0;
    }

    static void starsTwinkleAndScroll() {
        Recorder a = new Recorder(), b = new Recorder();
        new NightScene().draw(a, frame(Pose.NEUTRAL, 0, -1, 0), STYLE, 800, 480);
        new NightScene().draw(b, frame(Pose.NEUTRAL, 0, -1, 1.5f), STYLE, 800, 480);
        int twinkled = 0;
        for (int i = 0; i < StarField.STAR_COUNT; i++) if (!a.circleColors.get(i).equals(b.circleColors.get(i))) twinkled++;
        assert twinkled > StarField.STAR_COUNT / 2 : "stars twinkle: " + twinkled;
        assert a.circles.get(0)[0] != b.circles.get(0)[0] : "the sky moves";
        assert a.circles.get(0)[1] == b.circles.get(0)[1] : "sideways only";
    }

    static ShowFrame weather(Weather weather, float lightning, float seconds) {
        return new ShowFrame(null, Pose.NEUTRAL, 0, -1, seconds, weather, lightning);
    }

    static Recorder draw(ShowFrame frame) {
        Recorder recorder = new Recorder();
        new NightScene().draw(recorder, frame, STYLE, 1280, 800);
        assert recorder.depth == 0 : "every save is restored";
        return recorder;
    }

    /** How many calls of {@code operation} drew in {@code color}, whatever its opacity. */
    static long inColor(Recorder recorder, String operation, int color) {
        String rgb = CasitaRendererTest.Recorder.hex(color).substring(2);
        return recorder.calls.stream().filter(c -> c.startsWith(operation + " ") && c.endsWith(rgb)).count();
    }

    static void sunshineIsADaySkyWithTheSun() {
        Recorder day = draw(weather(Weather.SUNNY, 0, 10));
        assert day.calls.get(0).equals("roundRect " + CasitaRendererTest.Recorder.hex(WeatherPalette.DAY_SKY)) : day.calls.get(0);
        assert inColor(day, "circle", WeatherPalette.SUN) == 1 && inColor(day, "line", WeatherPalette.SUN_RAY) == DaySky.RAYS : "the sun and its rays";
        assert inColor(day, "circle", NightPalette.STAR) == 0 && inColor(day, "circle", NightPalette.MOON) == 0 : "no stars, no moon";
        assert inColor(day, "oval", WeatherPalette.DAY_HILL) == 1 && inColor(day, "oval", NightPalette.HILL) == 0 : "a green hill";
        assert day.count("outline FF112233") == 1 : "the house";
        Recorder star = draw(new ShowFrame(null, Pose.NEUTRAL, 0, 0.5f, 10, Weather.SUNNY, 0));
        assert inColor(star, "circle", NightPalette.SHOOTING_STAR) == 0 : "no shooting star by day";
    }

    static void rainFallsBehindAndInFrontOfTheHouse() {
        for (Weather rainy : new Weather[] {Weather.RAIN, Weather.POURING, Weather.STORM, Weather.SLEET}) {
            Recorder rain = draw(weather(rainy, 0, 3));
            long streaks = inColor(rain, "line", WeatherPalette.RAIN);
            int expected = rainy == Weather.RAIN ? WeatherLayers.RAIN : rainy == Weather.POURING ? WeatherLayers.POURING
                    : rainy == Weather.STORM ? WeatherLayers.STORM_RAIN : WeatherLayers.SLEET_RAIN;
            assert streaks == expected : rainy + ": " + streaks;
            int house = rain.calls.indexOf("outline FF112233");
            long behind = rain.calls.subList(0, house).stream().filter(c -> c.startsWith("line") && c.endsWith("A9C8F0")).count();
            assert behind > 0 && behind < streaks : "most behind the house, some in front: " + behind;
            assert inColor(rain, "circle", NightPalette.STAR) == StarField.STAR_COUNT : "the stars still there";
        }
        Recorder rain = draw(weather(Weather.RAIN, 0, 3)), clear = draw(weather(Weather.CLEAR_NIGHT, 0, 3));
        assert brightness(rain, NightPalette.MOON) < brightness(clear, NightPalette.MOON) : "dimmer behind the rain";
        assert inColor(clear, "line", WeatherPalette.RAIN) == 0 && clear.calls.size() == draw(weather(Weather.UNKNOWN, 0, 3)).calls.size()
                : "a clear night is the plain night sky";
    }

    static int brightness(Recorder recorder, int color) {
        String rgb = CasitaRendererTest.Recorder.hex(color).substring(2);
        for (String call : recorder.calls) if (call.startsWith("circle ") && call.endsWith(rgb)) return Integer.parseInt(call.substring(7, 9), 16);
        throw new AssertionError("not drawn");
    }

    static void snowFallsOnASnowyHill() {
        Recorder snow = draw(weather(Weather.SNOW, 0, 4));
        assert inColor(snow, "circle", WeatherPalette.SNOW) == WeatherLayers.SNOW : "flakes";
        assert inColor(snow, "oval", WeatherPalette.SNOW_HILL) == 1 && inColor(snow, "oval", NightPalette.HILL) == 0 : "a snowy hill";
        float[] before = draw(weather(Weather.SNOW, 0, 4)).circles.get(StarField.STAR_COUNT + 2 + 30);
        float[] after = draw(weather(Weather.SNOW, 0, 5)).circles.get(StarField.STAR_COUNT + 2 + 30);
        assert after[1] != before[1] : "flakes fall";
        Recorder sleet = draw(weather(Weather.SLEET, 0, 4));
        assert inColor(sleet, "circle", WeatherPalette.SNOW) == WeatherLayers.SLEET_SNOW : "rain and snow together";
    }

    static void cloudsDriftAcross() {
        Recorder partly = draw(weather(Weather.PARTLY_CLOUDY, 0, 20)), cloudy = draw(weather(Weather.CLOUDY, 0, 20));
        long few = inColor(partly, "circle", WeatherPalette.LIGHT_CLOUD), many = inColor(cloudy, "circle", WeatherPalette.HEAVY_CLOUD);
        assert few > 0 && many > 2 * few : "cloudy has more clouds: " + few + " vs " + many;
        assert inColor(cloudy, "circle", WeatherPalette.LIGHT_CLOUD) == 0 : "and darker ones";
        Recorder later = draw(weather(Weather.CLOUDY, 0, 40));
        int firstCloud = StarField.STAR_COUNT + 2;
        assert cloudy.circles.get(firstCloud)[0] != later.circles.get(firstCloud)[0] : "they drift";
        assert cloudy.circles.get(firstCloud)[1] == later.circles.get(firstCloud)[1] : "sideways";
    }

    static void aStormLightsUpWithItsLightning() {
        Recorder dark = draw(weather(Weather.STORM, 0, 12)), flash = draw(weather(Weather.STORM, 1, 12));
        assert inColor(dark, "line", WeatherPalette.BOLT) == 0 && inColor(dark, "roundRect", WeatherPalette.LIGHTNING_SKY) == 0 : "no bolt between strikes";
        assert inColor(flash, "line", WeatherPalette.BOLT) == 2 * LightningBolt.PIECES : "a bolt with its glow";
        assert inColor(flash, "roundRect", WeatherPalette.LIGHTNING_SKY) == 2 : "the sky lights up, and a little in front too";
        assert inColor(flash, "circle", WeatherPalette.STORM_CLOUD) > 0 : "storm clouds";
    }

    static void fogHailAndWindShow() {
        Recorder fog = draw(weather(Weather.FOG, 0, 30));
        assert inColor(fog, "roundRect", WeatherPalette.FOG) == FogBands.BANDS * FogBands.LAYERS : "soft bands of fog";
        int house = fog.calls.indexOf("outline FF112233");
        assert fog.calls.subList(house, fog.calls.size()).stream().filter(c -> c.endsWith("A4ADBF")).count() == FogBands.LAYERS : "one in front";
        Recorder hail = draw(weather(Weather.HAIL, 0, 30));
        assert inColor(hail, "circle", WeatherPalette.HAIL) == WeatherLayers.HAIL : "hailstones";
        Recorder wind = draw(weather(Weather.WINDY, 0, 30));
        assert inColor(wind, "line", WeatherPalette.WIND) == WindStreaks.STREAKS * WindStreaks.PIECES : "wind streaks";
    }

    static void everyWeatherDrawsOnTheScreenAndRestoresTheCanvas() {
        for (Weather w : Weather.values()) {
            for (float seconds : new float[] {0, 7.3f, 333, 4000}) {
                Recorder recorder = draw(weather(w, w == Weather.STORM ? 0.7f : 0, seconds));
                // Clouds come in from just off the side; nothing goes further.
                float margin = 0.2f * 800;
                for (float[] c : recorder.circles) {
                    assert c[0] + c[2] >= -margin && c[0] - c[2] <= 1280 + margin && c[1] + c[2] >= -1 && c[1] - c[2] <= 801 : w + " draws on the screen";
                }
            }
        }
    }

    static boolean near(float a, float b) { return Math.abs(a - b) < 0.01f; }
}
