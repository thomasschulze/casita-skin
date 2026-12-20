// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Daylight;
import io.github.thomasschulze.casita.animation.Pose;
import io.github.thomasschulze.casita.animation.ShowFrame;
import io.github.thomasschulze.casita.animation.SkyBodyMotion;
import io.github.thomasschulze.casita.animation.SunPosition;
import io.github.thomasschulze.casita.animation.Weather;
import java.util.ArrayList;
import java.util.List;

public final class ShowSceneTest {
    /** Records the operations, and the circles and ovals drawn outside any transform. */
    static class Recorder extends CasitaRendererTest.Recorder {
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

    static final CasitaStyle STYLE = CasitaStyle.of(0xFF112233);

    public static void main(String[] args) {
        drawsSkyStarsMoonAndHouse();
        theHouseIsAsLargeAsTheVoiceSkinsAndSways();
        theSceneDrawsWhereTheLayoutSays();
        theHouseFloatsWithoutGround();
        drawsAShootingStarOnlyWhileOneCrosses();
        starsTwinkleAndScroll();
        sunAndMoonStayPut();
        sunAndMoonShareOnePlace();
        sunAndMoonMoveAsTheFrameSays();
        theSunsRaysStayOnTheScreen();
        sunAndMoonClearTheRoofAndTheShootingStar();
        sunshineIsADaySkyWithTheSun();
        theSkyFollowsTheTimeOfDayWhateverTheWeather();
        cloudsGreyTheDayAndHideTheSun();
        rainFallsBehindAndInFrontOfTheHouse();
        snowFalls();
        cloudsDriftAcross();
        aStormLightsUpWithItsLightning();
        fogHailAndWindShow();
        everyWeatherDrawsOnTheScreenAndRestoresTheCanvas();
        theSkyLightensAndDarkensWithTheSun();
        dawnAndDuskGlowInTheirOwnColors();
        theSunClimbsFromTheHorizonToItsCorner();
        aWinterSunReachesItsCornerAtNoon();
        theLowSunTurnsOrange();
        starsAndMoonFadeInWithTwilight();
        twilightCloudsGreyTheSkyDarker();
        theTypicalSunIsTheOldDayAndNight();
        theWeathersColorsBlendThroughTwilight();
        theHouseIsLitByTheSkyWithASoftLight();
        System.out.println("ShowSceneTest passed");
    }

    /** With a soft light, the house's shaded body takes the sky's light: the moon's by night, the sun's by day. */
    static void theHouseIsLitByTheSkyWithASoftLight() {
        CasitaStyle lit = STYLE.withSoftLight(true);
        ShowFrame night = frame(Pose.NEUTRAL, 0.5f, -1, 1);
        ShowFrame day = new ShowFrame.Builder().pose(Pose.NEUTRAL).sway(-0.5f).weather(Weather.SUNNY).daylight(Daylight.DAY).build();
        String[] bodies = new String[2];
        int k = 0;
        for (ShowFrame frame : new ShowFrame[] {night, day}) {
            Recorder recorder = new Recorder();
            new ShowScene().draw(recorder, frame, lit, 800, 480);
            int body = -1;
            for (int i = 0; i < recorder.calls.size() && body < 0; i++) if (recorder.calls.get(i).startsWith("shaded ")) body = i;
            assert body >= 0 : "the house's shaded body";
            ShowLayout layout = ShowLayout.of(800, 480);
            WeatherLook look = WeatherLook.of(frame.weather(), frame.sun());
            HouseLight expected = SkyLight.at(frame.sun(), layout, layout.houseAt(frame.sway()), SkyGradient.at(frame.sun(), look.skyLight),
                    look.skyLight, frame.lightningFlash());
            int shows = LightTint.lit(0xFF112233, expected);
            bodies[k++] = recorder.calls.get(body);
            assert bodies[k - 1].equals("shaded " + Recorder.hex(Colors.mix(shows, 0xFFFFFFFF, Shading.depth(expected))) + " "
                    + Recorder.hex(Shading.farColor(shows, expected))) : "the sky's light on the body: " + bodies[k - 1];
            assert !recorder.calls.get(body + 1).startsWith("outline ") : "and no rim over it";
        }
        assert !bodies[0].equals(bodies[1]) : "moonlight is not daylight";
    }

    static ShowFrame frame(Pose pose, float sway, float shootingStar, float seconds) {
        return new ShowFrame.Builder().pose(pose).sway(sway).shootingStar(shootingStar).seconds(seconds).build();
    }

    static void drawsSkyStarsMoonAndHouse() {
        Recorder recorder = new Recorder();
        new ShowScene().draw(recorder, frame(Pose.NEUTRAL, 0, -1, 1), STYLE, 800, 480);
        assert recorder.depth == 0 : "every save is restored";
        assert recorder.calls.get(0).equals("roundRect " + CasitaRendererTest.Recorder.hex(NightPalette.SKY)) : recorder.calls.get(0);
        assert recorder.firstRect[0] == 0 && recorder.firstRect[1] == 0 && recorder.firstRect[2] == 800 && recorder.firstRect[3] == 480;
        assert recorder.circles.size() == StarField.STAR_COUNT + 2 : "stars, then the moon and its shadow: " + recorder.circles.size();
        int last = recorder.circleColors.size() - 1;
        assert recorder.circleColors.get(last) == NightPalette.SKY && recorder.circleColors.get(last - 1) == NightPalette.MOON : "a crescent";
        for (float[] star : recorder.circles) assert star[0] >= 0 && star[0] <= 800 && star[1] >= 0 && star[1] <= 480 : "inside";
        assert recorder.count("outline FF112233") == 1 : "the awake house in its own color";
    }

    static void theHouseIsAsLargeAsTheVoiceSkinsAndSways() {
        for (float[] size : new float[][] {{1280, 800}, {800, 1280}, {600, 600}}) {
            ShowLayout layout = ShowLayout.of(size[0], size[1]);
            FigureFit voiceSkin = PanelClearance.fullScreenFit(size[0], size[1], 1, 0);
            float swayRoom = Math.min(size[0], size[1]) * FigureFit.FULL_SCREEN_PADDING * ShowLayout.SWAY_SHARE;
            for (float sway : new float[] {-1, 0, 1}) {
                FigureFit house = layout.houseAt(sway);
                assert near(house.centerX(), voiceSkin.centerX() + sway * swayRoom) : "sways by half the padding: " + house.centerX();
                assert house.centerY() == voiceSkin.centerY() && house.houseWidth() == voiceSkin.houseWidth() : "same place and size as the voice skin";
            }
        }
    }

    /** The house, the sun's disc, the moon and the shooting star's head are drawn where the layout puts them. */
    static void theSceneDrawsWhereTheLayoutSays() {
        for (float[] size : new float[][] {{1280, 800}, {800, 1280}}) {
            float w = size[0], h = size[1];
            ShowLayout layout = ShowLayout.of(w, h);
            for (float sway : new float[] {-1, 0.4f}) {
                Recorder night = drawAt(frame(Pose.NEUTRAL, sway, 0.5f, 0), w, h);
                FigureFit house = layout.houseAt(sway);
                assert near(night.firstX, house.centerX()) && near(night.firstY, house.centerY() + CasitaGeometry.FLOOR_Y * house.houseWidth())
                        : "the house where the layout puts it: " + night.firstX + ", " + night.firstY;
                assert java.util.Arrays.equals(circle(night, NightPalette.MOON), place(layout.moon())) : "the moon in its place";
                float[] head = circle(night, NightPalette.SHOOTING_STAR);
                ShowLayout.Spot spot = layout.shootingStarAt(0.5f);
                assert head[0] == spot.x() && head[1] == spot.y() : "the shooting star's head on its path";
                Recorder day = drawAt(new ShowFrame.Builder().pose(Pose.NEUTRAL).sway(sway).weather(Weather.SUNNY).daylight(Daylight.DAY).build(), w, h);
                assert java.util.Arrays.equals(circle(day, WeatherPalette.SUN), place(layout.sunAt(SunPosition.TYPICAL_DAY))) : "the sun in its corner";
                // Below its corner, so a sun drawn in the moon's place shows.
                SunPosition low = SunPosition.rising(Sun.YELLOW_DEGREES);
                float[] lowDisc = circle(drawAt(atSun(low, Weather.UNKNOWN), w, h), WeatherPalette.SUN);
                assert lowDisc[1] > layout.moon().centerY() && java.util.Arrays.equals(lowDisc, place(layout.sunAt(low))) : "the low sun in its place";
            }
        }
        ShowScene scene = new ShowScene();
        for (float[] size : new float[][] {{1280, 800}, {800, 1280}, {1280, 800}}) {
            Recorder recorder = new Recorder();
            scene.draw(recorder, frame(Pose.NEUTRAL, 0, -1, 0), STYLE, size[0], size[1]);
            assert near(recorder.firstX, ShowLayout.of(size[0], size[1]).houseAt(0).centerX()) : "one scene follows the screen's size: " + recorder.firstX;
        }
    }

    /** A place as {@link #circle} gives a circle: its middle and its radius. */
    static float[] place(SkyBodyPlace place) {
        return new float[] {place.centerX(), place.centerY(), place.radius()};
    }

    static void theHouseFloatsWithoutGround() {
        for (Weather w : Weather.values()) {
            Recorder recorder = draw(weather(w, 0, 5));
            assert recorder.ovals.isEmpty() : w + ": no hill and no shadow, " + recorder.ovals.size();
        }
        Recorder resting = new Recorder(), up = new Recorder();
        new ShowScene().draw(resting, frame(Pose.NEUTRAL, 0, -1, 0), STYLE, 1280, 800);
        new ShowScene().draw(up, frame(Pose.NEUTRAL.toBuilder().offset(0, -0.2f).build(), 0, -1, 0), STYLE, 1280, 800);
        assert up.firstY < resting.firstY && up.calls.size() == resting.calls.size() : "it rises as in the voice skin, nothing else changes";
    }

    static void drawsAShootingStarOnlyWhileOneCrosses() {
        Recorder none = new Recorder(), star = new Recorder();
        new ShowScene().draw(none, frame(Pose.NEUTRAL, 0, -1, 0), STYLE, 1280, 800);
        new ShowScene().draw(star, frame(Pose.NEUTRAL, 0, 0.5f, 0), STYLE, 1280, 800);
        String head = "circle " + CasitaRendererTest.Recorder.hex(NightPalette.SHOOTING_STAR);
        assert none.count("line") == star.count("line") - 8 : "a tail of eight pieces";
        assert star.count(head) == 1 && none.count(head) == 0;
        Recorder clear = draw(new ShowFrame.Builder().pose(Pose.NEUTRAL).shootingStar(0.5f).weather(Weather.CLEAR_NIGHT).build());
        Recorder cloudy = draw(new ShowFrame.Builder().pose(Pose.NEUTRAL).shootingStar(0.5f).weather(Weather.POURING).build());
        assert brightness(cloudy, NightPalette.SHOOTING_STAR) < brightness(clear, NightPalette.SHOOTING_STAR) : "dimmer behind heavy clouds";
    }

    static void starsTwinkleAndScroll() {
        Recorder a = new Recorder(), b = new Recorder();
        new ShowScene().draw(a, frame(Pose.NEUTRAL, 0, -1, 0), STYLE, 800, 480);
        new ShowScene().draw(b, frame(Pose.NEUTRAL, 0, -1, 1.5f), STYLE, 800, 480);
        int twinkled = 0;
        for (int i = 0; i < StarField.STAR_COUNT; i++) if (!a.circleColors.get(i).equals(b.circleColors.get(i))) twinkled++;
        assert twinkled > StarField.STAR_COUNT / 2 : "stars twinkle: " + twinkled;
        assert a.circles.get(0)[0] != b.circles.get(0)[0] : "the stars move";
        assert a.circles.get(0)[1] == b.circles.get(0)[1] : "sideways only";
    }

    /** Built for a chosen moment, a frame has the sun and the moon at rest: they stay put whatever the time. */
    static void sunAndMoonStayPut() {
        for (Weather weather : new Weather[] {Weather.CLEAR_NIGHT, Weather.SUNNY}) {
            Recorder first = draw(weather(weather, 0, 0));
            for (float seconds : new float[] {1.5f, 45, 300, 3000, 60000}) {
                Recorder later = draw(weather(weather, 0, seconds));
                int body = weather == Weather.SUNNY ? WeatherPalette.SUN : NightPalette.MOON;
                assert circle(first, body) != null && java.util.Arrays.equals(circle(first, body), circle(later, body)) : weather + " at " + seconds;
                assert lines(first).equals(lines(later)) : "the rays stay still too";
            }
            Recorder night = draw(weather(Weather.CLEAR_NIGHT, 0, 300));
            int last = night.circleColors.size() - 1;
            float[] moon = night.circles.get(last - 1), cut = night.circles.get(last);
            assert night.circleColors.get(last) == NightPalette.SKY && cut[0] > moon[0] && cut[1] < moon[1] && cut[2] < moon[2]
                    : "the crescent's cut stays on the upper right";
        }
    }

    /** The sun's disc and the moon are the same size in the same place, as far from the top edge as from the right one. */
    static void sunAndMoonShareOnePlace() {
        for (float[] screen : new float[][] {{1280, 800}, {800, 1280}, {1920, 1080}}) {
            float w = screen[0], h = screen[1];
            ShowLayout layout = ShowLayout.of(w, h);
            float[] sun = place(layout.sunAt(SunPosition.TYPICAL_DAY)), moon = place(layout.moon());
            assert java.util.Arrays.equals(sun, moon) : "one place and size: " + java.util.Arrays.toString(sun) + " " + java.util.Arrays.toString(moon);
            assert near(w - sun[0], sun[1]) : "as far from the right as from the top at " + w + "x" + h;
            assert near(sun[2], SkyBodyPlace.RADIUS * Math.min(w, h)) : "the radius follows the shorter side";
        }
    }

    /** As the frame's motion says, the sun turns and stretches its rays and swells its glow, and the moon rocks and swells. */
    static void sunAndMoonMoveAsTheFrameSays() {
        ShowFrame.Builder sunny = new ShowFrame.Builder().pose(Pose.NEUTRAL).weather(Weather.SUNNY).daylight(Daylight.DAY);
        Recorder still = draw(sunny.build()), moving = draw(sunny.skyBodyMotion(SkyBodyMotion.of(1, 1)).build());
        assert java.util.Arrays.equals(circle(still, WeatherPalette.SUN), circle(moving, WeatherPalette.SUN)) : "the disc stays put";
        assert circle(moving, WeatherPalette.SUN_GLOW)[2] > circle(still, WeatherPalette.SUN_GLOW)[2] : "the glow swells";
        float[] stillRay = firstRay(sunny.skyBodyMotion(SkyBodyMotion.REST).build()), movingRay = firstRay(sunny.skyBodyMotion(SkyBodyMotion.of(1, 1)).build());
        assert inColor(moving, "line", WeatherPalette.SUN_RAY) == Sun.RAYS && Math.abs(stillRay[1] - movingRay[1]) > 1 : "the rays turn";
        assert Math.hypot(movingRay[0] - stillRay[2], movingRay[1] - stillRay[3]) > Math.hypot(stillRay[0] - stillRay[2], stillRay[1] - stillRay[3])
                : "and reach further";
        ShowFrame.Builder night = new ShowFrame.Builder().pose(Pose.NEUTRAL).weather(Weather.CLEAR_NIGHT);
        Recorder calm = draw(night.build()), rocking = draw(night.skyBodyMotion(SkyBodyMotion.of(1, 1)).build());
        int last = rocking.circles.size() - 1;
        float[] moon = rocking.circles.get(last - 1), cut = rocking.circles.get(last);
        float[] restingMoon = calm.circles.get(calm.circles.size() - 2), restingCut = calm.circles.get(calm.circles.size() - 1);
        assert moon[0] == restingMoon[0] && moon[1] == restingMoon[1] && moon[2] > restingMoon[2] : "the moon swells in its place";
        float distance = (float) Math.hypot(cut[0] - moon[0], cut[1] - moon[1]), restingDistance = (float) Math.hypot(restingCut[0] - moon[0], restingCut[1] - moon[1]);
        assert near(distance / moon[2], restingDistance / restingMoon[2]) && Math.abs(Math.atan2(cut[1] - moon[1], cut[0] - moon[0])
                - Math.atan2(restingCut[1] - moon[1], restingCut[0] - moon[0])) > 0.1 : "the crescent rocks about the moon's middle";
    }

    /** The sun's rays, turned and stretched as far as they go, stay on every usual screen. */
    static void theSunsRaysStayOnTheScreen() {
        int[][] screens = {{1280, 800}, {800, 480}, {1920, 1080}, {1024, 768}, {800, 800}, {480, 800}, {800, 1280}, {1080, 1920}, {600, 1024}};
        for (int[] screen : screens) {
            for (float swing : new float[] {-1, -0.5f, 0, 0.5f, 1}) {
                Recorder recorder = new Recorder() {
                    @Override public void strokeLine(float x1, float y1, float x2, float y2, float width, int argb) {
                        super.strokeLine(x1, y1, x2, y2, width, argb);
                        if ((argb & 0xFFFFFF) != (WeatherPalette.SUN_RAY & 0xFFFFFF)) return;
                        assert x2 + width / 2 <= screen[0] && y2 - width / 2 >= 0 : "a ray leaves the screen at " + screen[0] + "x" + screen[1];
                    }
                };
                new ShowScene().draw(recorder, new ShowFrame.Builder().pose(Pose.NEUTRAL).weather(Weather.SUNNY).daylight(Daylight.DAY)
                        .skyBodyMotion(SkyBodyMotion.of(swing, 1)).build(), STYLE, screen[0], screen[1]);
            }
        }
    }

    /** The first ray's far end and the sun's middle: x, y, middle x, middle y. */
    static float[] firstRay(ShowFrame frame) {
        float[] ray = new float[2];
        boolean[] seen = {false};
        Recorder recorder = new Recorder() {
            @Override public void strokeLine(float x1, float y1, float x2, float y2, float width, int argb) {
                super.strokeLine(x1, y1, x2, y2, width, argb);
                if (seen[0] || (argb & 0xFFFFFF) != (WeatherPalette.SUN_RAY & 0xFFFFFF)) return;
                seen[0] = true;
                ray[0] = x2;
                ray[1] = y2;
            }
        };
        new ShowScene().draw(recorder, frame, STYLE, 1280, 800);
        float[] sun = circle(recorder, WeatherPalette.SUN);
        return new float[] {ray[0], ray[1], sun[0], sun[1]};
    }

    static List<String> lines(Recorder recorder) {
        return recorder.calls.stream().filter(c -> c.startsWith("line")).collect(java.util.stream.Collectors.toList());
    }

    /** At every usual screen shape, the sun with its rays, the moon and the shooting star keep off the roof, also as the house sways, and the shooting star off the moon. */
    static void sunAndMoonClearTheRoofAndTheShootingStar() {
        int[][] screens = {{1280, 800}, {800, 480}, {1920, 1080}, {1024, 768}, {800, 800}, {480, 800}, {800, 1280}, {1080, 1920}, {600, 1024}};
        for (int[] screen : screens) {
            float w = screen[0], h = screen[1];
            ShowLayout layout = ShowLayout.of(w, h);
            float[] sun = place(layout.sunAt(SunPosition.TYPICAL_DAY)), moon = place(layout.moon());
            for (float sway : new float[] {-1, 0, 1}) {
                FigureFit fit = layout.houseAt(sway);
                assert offTheRoof(fit, sun[0], sun[1]) > sun[2] * Sun.farthestReach() : "the sun's rays clear the roof at " + w + "x" + h;
                assert offTheRoof(fit, moon[0], moon[1]) > moon[2] : "the moon clears the roof at " + w + "x" + h;
            }
            float headRadius = ShowScene.STAR_HEAD * Math.min(w, h);
            for (int step = 0; step <= 50; step++) {
                ShowLayout.Spot head = layout.shootingStarAt(step / 50f);
                for (float sway : new float[] {-1, 0, 1}) {
                    assert offTheRoof(layout.houseAt(sway), head.x(), head.y()) > headRadius : "the shooting star passes over the roof at " + w + "x" + h;
                }
                // 1.4 radii: the crescent's cut reaches that far toward the path.
                assert Math.hypot(head.x() - moon[0], head.y() - moon[1]) > moon[2] * 1.4f + headRadius : "the shooting star passes the moon at " + w + "x" + h;
            }
        }
    }

    /** How far the point is from the roof's two slopes. */
    static double offTheRoof(FigureFit fit, float x, float y) {
        float house = fit.houseWidth();
        float tipX = fit.centerX(), tipY = fit.centerY() + CasitaGeometry.ROOF_TIP_Y * house, eaveY = fit.centerY() + CasitaGeometry.EAVE_Y * house;
        float half = CasitaGeometry.HALF_WIDTH * house;
        return Math.min(toSegment(x, y, tipX, tipY, tipX - half, eaveY), toSegment(x, y, tipX, tipY, tipX + half, eaveY));
    }

    static double toSegment(float px, float py, float ax, float ay, float bx, float by) {
        float dx = bx - ax, dy = by - ay;
        float t = Math.max(0, Math.min(1, ((px - ax) * dx + (py - ay) * dy) / (dx * dx + dy * dy)));
        return Math.hypot(px - ax - t * dx, py - ay - t * dy);
    }

    /** The first circle drawn in {@code color}, whatever its opacity, or null. */
    static float[] circle(Recorder recorder, int color) {
        for (int i = 0; i < recorder.circles.size(); i++) {
            if ((recorder.circleColors.get(i) & 0xFFFFFF) == (color & 0xFFFFFF)) return recorder.circles.get(i);
        }
        return null;
    }

    /** {@code weather} in the sky it tells, sunny by day, and at night otherwise. */
    static ShowFrame weather(Weather weather, float lightning, float seconds) {
        return weather(weather, weather.daylight().orElse(Daylight.NIGHT), lightning, seconds);
    }

    static ShowFrame weather(Weather weather, Daylight daylight, float lightning, float seconds) {
        return new ShowFrame.Builder().pose(Pose.NEUTRAL).seconds(seconds).weather(weather).daylight(daylight).lightning(lightning, 3).build();
    }

    static Recorder draw(ShowFrame frame) {
        return drawAt(frame, 1280, 800);
    }

    static Recorder drawAt(ShowFrame frame, float width, float height) {
        Recorder recorder = new Recorder();
        new ShowScene().draw(recorder, frame, STYLE, width, height);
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
        assert day.calls.get(0).equals("gradient " + CasitaRendererTest.Recorder.hex(WeatherPalette.DAY_SKY) + " "
                + CasitaRendererTest.Recorder.hex(WeatherPalette.DAY_SKY_LOW)) : "one smooth blue: " + day.calls.get(0);
        assert day.count("gradient") == 1;
        assert inColor(day, "circle", WeatherPalette.SUN) == 1 && inColor(day, "line", WeatherPalette.SUN_RAY) == Sun.RAYS : "the sun and its rays";
        assert inColor(day, "circle", NightPalette.STAR) == 0 && inColor(day, "circle", NightPalette.MOON) == 0 : "no stars, no moon";
        assert day.count("outline FF112233") == 1 : "the house";
        Recorder star = draw(new ShowFrame.Builder().pose(Pose.NEUTRAL).shootingStar(0.5f).seconds(10).weather(Weather.SUNNY).daylight(Daylight.DAY).build());
        assert inColor(star, "circle", NightPalette.SHOOTING_STAR) == 0 : "no shooting star by day";
    }

    /** Every weather comes by day and at night: the sky is the day's or the night's as the frame says, not as the weather does. */
    static void theSkyFollowsTheTimeOfDayWhateverTheWeather() {
        for (Weather w : Weather.values()) {
            Recorder day = draw(weather(w, Daylight.DAY, 0, 10)), night = draw(weather(w, Daylight.NIGHT, 0, 10));
            assert day.calls.get(0).startsWith("gradient ") && inColor(day, "circle", NightPalette.STAR) == 0 : w + " by day: a day sky, no stars";
            assert inColor(day, "circle", WeatherPalette.SUN) == 1 && inColor(day, "circle", NightPalette.MOON) == 0 : w + " by day: the sun, no moon";
            assert night.count("gradient") == 0 && inColor(night, "circle", NightPalette.STAR) == StarField.STAR_COUNT : w + " at night: the stars";
            assert inColor(night, "circle", WeatherPalette.SUN) == 0 : w + " at night: no sun";
            WeatherLook byDay = WeatherLook.of(w, SunPosition.TYPICAL_DAY), atNight = WeatherLook.of(w, SunPosition.TYPICAL_NIGHT);
            assert byDay.tint == WeatherTint.DAY && atNight.tint == WeatherTint.NIGHT && byDay.rainStreaks == atNight.rainStreaks && byDay.snowflakes == atNight.snowflakes
                    && byDay.hailstones == atNight.hailstones && byDay.fog == atNight.fog && byDay.wind == atNight.wind && byDay.clouds == atNight.clouds
                    : w + " falls and drifts the same by day";
        }
        Recorder rainyDay = draw(weather(Weather.RAIN, Daylight.DAY, 0, 3));
        assert inColor(rainyDay, "line", WeatherPalette.DAY_RAIN) == WeatherLook.RAIN_STREAKS : "rain falls by day too, darker to show";
        assert inColor(draw(weather(Weather.HAIL, Daylight.DAY, 0, 3)), "circle", WeatherPalette.DAY_HAIL) == WeatherLook.HAILSTONES : "hail by day";
        assert inColor(draw(weather(Weather.SNOW, Daylight.DAY, 0, 3)), "circle", WeatherPalette.DAY_SNOW) == WeatherLook.SNOWFLAKES : "snow by day";
        assert inColor(draw(weather(Weather.FOG, Daylight.DAY, 0, 3)), "roundRect", WeatherPalette.DAY_FOG) == FogBands.BANDS * FogBands.PILLS : "fog by day";
        assert inColor(draw(weather(Weather.WINDY, Daylight.DAY, 0, 30)), "line", WeatherPalette.DAY_WIND) == WindStreaks.STREAKS * WindStreaks.PIECES : "wind by day";
        Recorder stormyDay = draw(weather(Weather.STORM, Daylight.DAY, 1, 12));
        assert inColor(stormyDay, "line", WeatherPalette.BOLT) == 2 * LightningBolt.PIECES : "and lightning strikes";
        Recorder clearNight = draw(weather(Weather.SUNNY, Daylight.NIGHT, 0, 3));
        assert inColor(clearNight, "circle", NightPalette.MOON) == 1 : "a sunny report after sunset shows the clear night";
    }

    static void cloudsGreyTheDayAndHideTheSun() {
        Recorder clear = draw(weather(Weather.UNKNOWN, Daylight.DAY, 0, 20)), rain = draw(weather(Weather.POURING, Daylight.DAY, 0, 20));
        assert clear.calls.get(0).equals(draw(weather(Weather.SUNNY, 0, 20)).calls.get(0)) : "a clear day is the sunny blue";
        assert !rain.calls.get(0).equals(clear.calls.get(0)) : "pouring rain greys the sky: " + rain.calls.get(0);
        assert brightness(rain, WeatherPalette.SUN) < brightness(clear, WeatherPalette.SUN) : "and hides the sun";
        Recorder cloudy = draw(weather(Weather.CLOUDY, Daylight.DAY, 0, 20)), partly = draw(weather(Weather.PARTLY_CLOUDY, Daylight.DAY, 0, 20));
        assert inColor(cloudy, "circle", WeatherPalette.DAY_HEAVY_CLOUD) > 0 && inColor(cloudy, "circle", WeatherPalette.HEAVY_CLOUD) == 0 : "grey day clouds";
        assert inColor(partly, "circle", WeatherPalette.DAY_LIGHT_CLOUD) > 0 : "white ones when partly cloudy";
        Recorder storm = draw(weather(Weather.STORM, Daylight.DAY, 0, 20));
        assert inColor(storm, "circle", WeatherPalette.DAY_STORM_CLOUD) > 0 : "dark thunderclouds";
    }

    static void rainFallsBehindAndInFrontOfTheHouse() {
        for (Weather rainy : new Weather[] {Weather.RAIN, Weather.POURING, Weather.STORM, Weather.SLEET}) {
            Recorder rain = draw(weather(rainy, 0, 3));
            long streaks = inColor(rain, "line", WeatherPalette.RAIN);
            int expected = WeatherLook.of(rainy, SunPosition.TYPICAL_NIGHT).rainStreaks;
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

    static void snowFalls() {
        Recorder snow = draw(weather(Weather.SNOW, 0, 4));
        assert inColor(snow, "circle", WeatherPalette.SNOW) == WeatherLook.SNOWFLAKES : "flakes";
        float[] before = draw(weather(Weather.SNOW, 0, 4)).circles.get(StarField.STAR_COUNT + 2 + 30);
        float[] after = draw(weather(Weather.SNOW, 0, 5)).circles.get(StarField.STAR_COUNT + 2 + 30);
        assert after[1] != before[1] : "flakes fall";
        Recorder sleet = draw(weather(Weather.SLEET, 0, 4));
        assert inColor(sleet, "circle", WeatherPalette.SNOW) == WeatherLook.SLEET_SNOWFLAKES : "rain and snow together";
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
        assert boltStart(3) != boltStart(4) : "each strike has a bolt of its own";
        assert boltStart(3) == boltStart(3) : "the same strike keeps its bolt";
    }

    /** Where the bolt of {@code strike} starts across the screen. */
    static float boltStart(int strike) {
        float[] x = {Float.NaN};
        Recorder recorder = new Recorder() {
            @Override public void strokeLine(float x1, float y1, float x2, float y2, float width, int argb) {
                super.strokeLine(x1, y1, x2, y2, width, argb);
                if (Float.isNaN(x[0]) && (argb & 0xFFFFFF) == (WeatherPalette.BOLT & 0xFFFFFF)) x[0] = x1;
            }
        };
        new ShowScene().draw(recorder, new ShowFrame.Builder().pose(Pose.NEUTRAL).weather(Weather.STORM).lightning(1, strike).build(), STYLE, 1280, 800);
        return x[0];
    }

    static void fogHailAndWindShow() {
        Recorder fog = draw(weather(Weather.FOG, 0, 30));
        assert inColor(fog, "roundRect", WeatherPalette.FOG) == FogBands.BANDS * FogBands.PILLS : "soft bands of fog";
        int house = fog.calls.indexOf("outline FF112233");
        assert fog.calls.subList(house, fog.calls.size()).stream().filter(c -> c.endsWith("A4ADBF")).count() == FogBands.PILLS : "one in front";
        Recorder hail = draw(weather(Weather.HAIL, 0, 30));
        assert inColor(hail, "circle", WeatherPalette.HAIL) == WeatherLook.HAILSTONES : "hailstones";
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

    static ShowFrame atSun(SunPosition sun, Weather weather) {
        return new ShowFrame.Builder().pose(Pose.NEUTRAL).seconds(10).weather(weather).sun(sun).build();
    }

    /** The sky's top and bottom colors with the sun at {@code sun}, from the first call that paints it. */
    static int[] skyAt(SunPosition sun, Weather weather) {
        String first = draw(atSun(sun, weather)).calls.get(0);
        String[] parts = first.split(" ");
        int top = (int) Long.parseLong(parts[1], 16);
        return new int[] {top, parts[0].equals("gradient") ? (int) Long.parseLong(parts[2], 16) : top};
    }

    static int light(int argb) { return ((argb >> 16) & 0xFF) + ((argb >> 8) & 0xFF) + (argb & 0xFF); }

    /** The morning's and the evening's sun at {@code elevation}. */
    static SunPosition[] bothWays(float elevation) { return new SunPosition[] {SunPosition.rising(elevation), SunPosition.setting(elevation)}; }

    /** From the deep night up to the plain day sky, the sky only brightens; it is the old night and day at either end. */
    static void theSkyLightensAndDarkensWithTheSun() {
        for (int way = 0; way < 2; way++) {
            int last = 0;
            for (float e = -30; e <= 30; e += 0.5f) {
                int top = skyAt(bothWays(e)[way], Weather.UNKNOWN)[0];
                assert light(top) >= last : "the top only lightens as the sun climbs, at " + e;
                last = light(top);
            }
            assert java.util.Arrays.equals(skyAt(bothWays(-18)[way], Weather.UNKNOWN), new int[] {NightPalette.SKY, NightPalette.SKY}) : "the night";
            assert java.util.Arrays.equals(skyAt(bothWays(12)[way], Weather.UNKNOWN), new int[] {WeatherPalette.DAY_SKY, WeatherPalette.DAY_SKY_LOW})
                    : "the day";
            assert java.util.Arrays.equals(skyAt(bothWays(60)[way], Weather.UNKNOWN), new int[] {TwilightPalette.NOON_SKY, TwilightPalette.NOON_SKY_LOW})
                    : "noon";
        }
        assert draw(atSun(SunPosition.rising(-25), Weather.UNKNOWN)).calls.get(0).equals("roundRect " + CasitaRendererTest.Recorder.hex(NightPalette.SKY))
                : "the deep night is one color, as before";
        assert light(TwilightPalette.NOON_SKY) < light(WeatherPalette.DAY_SKY) : "a high sun deepens the blue";
    }

    /** The typical sun of a day or a night, as frames without a sun entity have it, is exactly the old day and night. */
    static void theTypicalSunIsTheOldDayAndNight() {
        SkyGradient day = SkyGradient.at(SunPosition.TYPICAL_DAY, 1), night = SkyGradient.at(SunPosition.TYPICAL_NIGHT, 1);
        assert day.top() == WeatherPalette.DAY_SKY && day.bottom() == WeatherPalette.DAY_SKY_LOW : "the plain day sky";
        assert night.top() == NightPalette.SKY && night.bottom() == NightPalette.SKY : "the flat night sky";
        for (float[] screen : new float[][] {{1280, 800}, {800, 1280}}) {
            SkyBodyPlace corner = SkyBodyPlace.inCorner(screen[0], screen[1]), sun = SkyBodyPlace.ofSun(screen[0], screen[1], SunPosition.TYPICAL_DAY);
            assert sun.centerX() == corner.centerX() && sun.centerY() == corner.centerY() && sun.radius() == corner.radius() : "the sun in its corner";
        }
        assert SunPosition.TYPICAL_DAY.starlight() == 0 && SunPosition.TYPICAL_DAY.dayness() == 1 && Sun.lowness(SunPosition.TYPICAL_DAY.elevation()) == 0
                : "no stars, the day's colors, a yellow sun";
        assert SunPosition.TYPICAL_NIGHT.starlight() == 1 && SunPosition.TYPICAL_NIGHT.dayness() == 0 : "every star, the night's colors";
        for (Weather w : Weather.values()) {
            assert WeatherLook.of(w, SunPosition.TYPICAL_DAY).tint == WeatherTint.DAY && WeatherLook.of(w, SunPosition.TYPICAL_NIGHT).tint == WeatherTint.NIGHT : w;
        }
    }

    static void dawnAndDuskGlowInTheirOwnColors() {
        for (float e : new float[] {-9, -6, -3, 0, 3}) {
            int[] dawn = skyAt(SunPosition.rising(e), Weather.UNKNOWN), dusk = skyAt(SunPosition.setting(e), Weather.UNKNOWN);
            assert dawn[0] == dusk[0] && dawn[1] != dusk[1] : "the same blue above, another glow below at " + e;
            assert light(dawn[1]) > light(dawn[0]) : "brighter at the horizon at " + e;
        }
        int[] sunset = skyAt(SunPosition.setting(0), Weather.UNKNOWN);
        assert sunset[1] == TwilightPalette.HORIZON_LOW_EVENING && skyAt(SunPosition.rising(0), Weather.UNKNOWN)[1] == TwilightPalette.HORIZON_LOW_MORNING;
        assert ((sunset[1] >> 16) & 0xFF) > (sunset[1] & 0xFF) : "the evening's glow is warm";
    }

    /** The morning sun's disc at {@code elevation}, drawn in its color there, or null if it is not drawn. */
    static float[] sunDisc(float elevation, float width, float height) {
        int color = Colors.mix(WeatherPalette.SUN, TwilightPalette.SUN_LOW, Sun.lowness(elevation));
        return circle(drawAt(atSun(SunPosition.rising(elevation), Weather.UNKNOWN), width, height), color);
    }

    static void theSunClimbsFromTheHorizonToItsCorner() {
        float[][] screens = {{1280, 800}, {800, 1280}};
        for (float[] screen : screens) {
            float w = screen[0], h = screen[1];
            SkyBodyPlace corner = SkyBodyPlace.inCorner(w, h);
            float[] rising = sunDisc(0, w, h);
            assert rising != null && near(rising[1], h) && near(rising[0], corner.centerX()) : "half up on the bottom edge at sunrise";
            float last = h + 1;
            for (float e = 0; e <= SkyBodyPlace.SUN_IN_CORNER_DEGREES; e += 1) {
                float[] disc = sunDisc(e, w, h);
                assert disc[1] < last && near(disc[0], corner.centerX()) : "straight up at " + e;
                last = disc[1];
            }
            for (float e : new float[] {SkyBodyPlace.SUN_IN_CORNER_DEGREES, 45, 89}) {
                float[] disc = sunDisc(e, w, h);
                assert disc[0] == corner.centerX() && disc[1] == corner.centerY() : "in its corner from 30 degrees on: " + e;
            }
            for (float e : new float[] {-4, -10, -60}) {
                Recorder below = drawAt(atSun(SunPosition.setting(e), Weather.UNKNOWN), w, h);
                assert inColor(below, "circle", TwilightPalette.SUN_LOW) == 0 && inColor(below, "line", TwilightPalette.SUN_LOW_RAY) == 0 : "set at " + e;
                assert !Sun.reachesScreen(SkyBodyPlace.ofSun(w, h, SunPosition.setting(e)), h);
            }
            assert Sun.reachesScreen(SkyBodyPlace.ofSun(w, h, SunPosition.setting(-1)), h) : "its rays still show just after sunset";
        }
    }

    /** A day whose noon stands below 30 degrees, as in a German December, brings the sun to its corner by noon all the same. */
    static void aWinterSunReachesItsCornerAtNoon() {
        for (float[] screen : new float[][] {{1280, 800}, {800, 1280}}) {
            float w = screen[0], h = screen[1];
            SkyBodyPlace corner = SkyBodyPlace.inCorner(w, h);
            float noon = 15.6f;
            SkyBodyPlace atNoon = SkyBodyPlace.ofSun(w, h, SunPosition.setting(noon).withNoonElevation(noon));
            assert atNoon.centerX() == corner.centerX() && atNoon.centerY() == corner.centerY() : "in its corner at a winter noon";
            SkyBodyPlace morning = SkyBodyPlace.ofSun(w, h, SunPosition.rising(4.8f).withNoonElevation(noon));
            SkyBodyPlace unknownNoon = SkyBodyPlace.ofSun(w, h, SunPosition.rising(4.8f));
            assert morning.centerY() < unknownNoon.centerY() : "higher at 9 in the morning than by the 30 degrees of an unknown day";
            assert (h - morning.centerY()) / (h - corner.centerY()) > 0.4f : "nearly half way up an hour after sunrise";
            assert near(SkyBodyPlace.ofSun(w, h, SunPosition.rising(0).withNoonElevation(noon)).centerY(), h) : "sunrise stays on the bottom edge";
            for (float e : new float[] {-1, -3, -8}) {
                assert SkyBodyPlace.ofSun(w, h, SunPosition.setting(e).withNoonElevation(noon)).centerY() == SkyBodyPlace.ofSun(w, h, SunPosition.setting(e)).centerY()
                        : "it sets out of sight as on any day, at " + e;
            }
            SkyBodyPlace summer = SkyBodyPlace.ofSun(w, h, SunPosition.rising(20).withNoonElevation(62));
            assert summer.centerY() == SkyBodyPlace.ofSun(w, h, SunPosition.rising(20)).centerY() : "a high noon changes nothing: the corner at 30 degrees";
        }
        assert SkyBodyPlace.cornerDegrees(SunPosition.rising(1).withNoonElevation(2)) == SkyBodyPlace.SUN_LOWEST_CORNER_DEGREES : "a noon barely up";
        assert SkyBodyPlace.cornerDegrees(SunPosition.TYPICAL_DAY) == SkyBodyPlace.SUN_IN_CORNER_DEGREES : "an unknown noon";
    }

    static void theLowSunTurnsOrange() {
        Recorder sunrise = draw(atSun(SunPosition.rising(0), Weather.UNKNOWN)), day = draw(atSun(SunPosition.rising(Sun.YELLOW_DEGREES), Weather.UNKNOWN));
        assert inColor(sunrise, "circle", TwilightPalette.SUN_LOW) == 1 && inColor(sunrise, "line", TwilightPalette.SUN_LOW_RAY) == Sun.RAYS
                : "orange on the horizon";
        assert inColor(day, "circle", WeatherPalette.SUN) == 1 && inColor(day, "line", WeatherPalette.SUN_RAY) == Sun.RAYS : "yellow from 10 degrees";
        assert Sun.lowness(5) > 0 && Sun.lowness(5) < 1;
    }

    static long stars(Recorder recorder) {
        return recorder.calls.stream().filter(c -> c.startsWith("circle ") && c.endsWith(CasitaRendererTest.Recorder.hex(NightPalette.STAR).substring(2))).count();
    }

    static void starsAndMoonFadeInWithTwilight() {
        assert stars(draw(atSun(SunPosition.setting(-1), Weather.UNKNOWN))) == 0 : "no stars at sunset";
        assert stars(draw(atSun(SunPosition.setting(-12), Weather.UNKNOWN))) == StarField.STAR_COUNT : "all of them at nightfall";
        Recorder dusk = draw(atSun(SunPosition.setting(-6), Weather.UNKNOWN)), night = draw(atSun(SunPosition.setting(-20), Weather.UNKNOWN));
        assert stars(dusk) == StarField.STAR_COUNT && brightness(dusk, NightPalette.MOON) < brightness(night, NightPalette.MOON) : "fainter at dusk";
        int last = dusk.circleColors.size() - 1;
        SkyBodyPlace corner = SkyBodyPlace.inCorner(1280, 800);
        int sky = SkyGradient.at(SunPosition.setting(-6), 1).colorAt(corner.centerY() / 800);
        assert dusk.circleColors.get(last) == sky : "the crescent's cut in the sky's color at the moon's height";
        Recorder wish = draw(new ShowFrame.Builder().pose(Pose.NEUTRAL).shootingStar(0.5f).seconds(10).sun(SunPosition.setting(-1)).build());
        assert inColor(wish, "circle", NightPalette.SHOOTING_STAR) == 0 : "no shooting star while the sky is still light";
    }

    static void twilightCloudsGreyTheSkyDarker() {
        int[] cloudyDay = skyAt(SunPosition.setting(20), Weather.CLOUDY), cloudyDusk = skyAt(SunPosition.setting(-6), Weather.CLOUDY);
        int[] clearDusk = skyAt(SunPosition.setting(-6), Weather.UNKNOWN);
        assert light(cloudyDusk[0]) < light(cloudyDay[0]) && light(cloudyDusk[1]) < light(cloudyDay[1]) : "an overcast dusk is darker than an overcast day";
        assert cloudyDusk[1] != clearDusk[1] : "and greys the glow";
        assert java.util.Arrays.equals(skyAt(SunPosition.setting(-25), Weather.CLOUDY), new int[] {NightPalette.SKY, NightPalette.SKY}) : "the night stays dark";
    }

    /** Through twilight the clouds and what falls turn smoothly from the day's colors to the night's, as the sky does. */
    static void theWeathersColorsBlendThroughTwilight() {
        int last = Integer.MAX_VALUE;
        for (float e = SunPosition.FULL_DAY_DEGREES; e >= SunPosition.DARK_DEGREES; e -= 0.5f) {
            WeatherTint tint = WeatherLook.of(Weather.CLOUDY, SunPosition.setting(e)).tint;
            int cloud = tint.cloud(CloudTone.HEAVY);
            assert light(cloud) <= last : "the clouds darken as the sun sinks, at " + e;
            last = light(cloud);
        }
        assert WeatherTint.blended(1) == WeatherTint.DAY && WeatherTint.blended(0) == WeatherTint.NIGHT : "exactly the day's and the night's at either end";
        WeatherTint half = WeatherTint.blended(0.5f);
        assert half.rain == Colors.mix(WeatherPalette.RAIN, WeatherPalette.DAY_RAIN, 0.5f) && half.cloud(CloudTone.LIGHT)
                == Colors.mix(WeatherPalette.LIGHT_CLOUD, WeatherPalette.DAY_LIGHT_CLOUD, 0.5f) : "half way between";
        Recorder dusk = draw(atSun(SunPosition.setting(-3), Weather.CLOUDY));
        int blended = WeatherTint.blended(SunPosition.setting(-3).dayness()).cloud(CloudTone.HEAVY);
        assert inColor(dusk, "circle", blended) > 0 && inColor(dusk, "circle", WeatherPalette.DAY_HEAVY_CLOUD) == 0
                && inColor(dusk, "circle", WeatherPalette.HEAVY_CLOUD) == 0 : "the clouds at dusk in a blend";
    }
}
