// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Daylight;
import io.github.thomasschulze.casita.animation.Disguise;
import io.github.thomasschulze.casita.animation.MoonPhase;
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
        theMoonShowsTheFramesPhase();
        sunAndMoonClearTheRoofAndTheShootingStar();
        sunshineIsADaySkyWithTheSun();
        theSkyFollowsTheTimeOfDayWhateverTheWeather();
        cloudsGreyTheDayAndHideTheSun();
        theSunShinesOverTheCloudsBeforeIt();
        rainFallsBehindAndInFrontOfTheHouse();
        snowFalls();
        cloudsDriftAcross();
        aStormLightsUpWithItsLightning();
        fogHailAndWindShow();
        everyWeatherDrawsOnTheScreenAndRestoresTheCanvas();
        theSkyLightensAndDarkensWithTheSun();
        dawnAndDuskGlowInTheirOwnColors();
        theSunClimbsFromTheHorizonToItsCorner();
        theSkyStepsWhileTheSunMovesSmoothly();
        aWinterSunReachesItsCornerAtNoon();
        theLowSunTurnsOrange();
        starsAndMoonFadeInWithTwilight();
        twilightCloudsGreyTheSkyDarker();
        theTypicalSunIsThePlainDayAndTheDarkNight();
        theWeathersColorsBlendThroughTwilight();
        theHouseIsLitByTheSkyWithASoftLight();
        itsPixelSpritesHoldTheirTonesWhileItSways();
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
            ShowLayout layout = ShowLayout.of(800, 480);
            WeatherLook look = WeatherLook.of(frame.weather(), frame.sun());
            HouseLight expected = SkyLight.at(frame.sun(), layout, layout.houseAt(frame.sway()), SkyGradient.at(frame.sun(), look.skyLight),
                    look.skyLight, frame.lightningFlash());
            int shows = LightTint.lit(0xFF112233, expected);
            bodies[k] = "shaded " + Recorder.hex(Shading.nearColor(shows, expected)) + " " + Recorder.hex(Shading.farColor(shows, expected));
            int body = recorder.calls.indexOf(bodies[k++]);
            assert body >= 0 : "the sky's light on the body: " + bodies[k - 1];
            assert !recorder.calls.get(body + 1).startsWith("outline ") : "and no rim over it";
        }
        assert !bodies[0].equals(bodies[1]) : "moonlight is not daylight";
    }

    /**
     * Pixel Casita and the disguise take the light as on the house at rest, so no slope, wall or floor of theirs lights up or
     * goes dark because the house sways, on any shape of screen and however high the sun stands, by night in the moon's light.
     */
    static void itsPixelSpritesHoldTheirTonesWhileItSways() {
        Pose[] poses = {Pose.NEUTRAL.toBuilder().pixelation(1).build(), Pose.NEUTRAL.toBuilder().disguise(Disguise.of(1, 0)).build()};
        float[][] screens = {{1280, 800}, {2400, 1080}, {720, 720}, {800, 1280}, {1080, 1920}, {1080, 2400}};
        for (Pose pose : poses) {
            for (float[] screen : screens) {
                for (float elevation : new float[] {30, 8, -30}) {
                    List<String> atRest = cells(pose, 0, elevation, screen[0], screen[1]);
                    assert atRest.size() > 50 : "the sprite shows: " + atRest.size() + " runs of cells";
                    for (float sway : new float[] {-1, -0.5f, 0.5f, 1}) {
                        assert cells(pose, sway, elevation, screen[0], screen[1]).equals(atRest) : "the tones of "
                                + (pose.pixelation() > 0 ? "pixel Casita" : "the disguise") + " on " + screen[0] + "x" + screen[1]
                                + ", the sun at " + elevation + "°, swayed to " + sway;
                    }
                }
            }
        }
    }

    /** The cells of the pixel sprite the house shows in {@code pose}, each run's place in the body and color: nothing else in the scene fills a square rectangle then. */
    private static List<String> cells(Pose pose, float sway, float elevation, float width, float height) {
        List<String> cells = new ArrayList<>();
        ShowFrame frame = new ShowFrame.Builder().pose(pose).sway(sway).sun(SunPosition.rising(elevation)).build();
        new ShowScene().draw(new Recorder() {
            @Override public void fillRoundRect(float left, float top, float right, float bottom, float radius, int argb) {
                if (radius == 0) cells.add(left + " " + top + " " + right + " " + bottom + " " + hex(argb));
            }
        }, frame, STYLE.withSoftLight(true), width, height);
        return cells;
    }

    static ShowFrame frame(Pose pose, float sway, float shootingStar, float seconds) {
        return new ShowFrame.Builder().pose(pose).sway(sway).shootingStar(shootingStar).seconds(seconds).build();
    }

    static void drawsSkyStarsMoonAndHouse() {
        Recorder recorder = new Recorder();
        new ShowScene().draw(recorder, frame(Pose.NEUTRAL, 0, -1, 1), STYLE, 800, 480);
        assert recorder.depth == 0 : "every save is restored";
        assert recorder.calls.get(0).startsWith("gradient " + CasitaRendererTest.Recorder.hex(SkyPalette.NIGHT[0])) : recorder.calls.get(0);
        assert recorder.circles.size() == stars(recorder) && stars(recorder) > 40 : "a sky full of stars: " + recorder.circles.size();
        assert moons(recorder) == 1 && CasitaRendererTest.inColor(recorder, "ball", SunPalette.RIM) == 0 : "the moon, no sun";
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
                PlacedFills.Fill body = body(new ShowScene(), frame(Pose.NEUTRAL, sway, 0.5f, 0), w, h);
                FigureFit house = layout.houseAt(sway);
                assert near(body.x(), house.centerX()) && near(body.bottom, house.centerY() + Pose.MIDDLE_ABOVE_FLOOR * house.houseWidth())
                        : "the house where the layout puts it: " + body;
                assert isAt(disc(frame(Pose.NEUTRAL, sway, 0.5f, 0), w, h), layout.moon()) : "the moon in its place";
                float[] head = circle(night, NightPalette.SHOOTING_STAR);
                ShowLayout.Spot spot = layout.shootingStarAt(0.5f);
                assert head[0] == spot.x() && head[1] == spot.y() : "the shooting star's head on its path";
                ShowFrame day = new ShowFrame.Builder().pose(Pose.NEUTRAL).sway(sway).weather(Weather.SUNNY).daylight(Daylight.DAY).build();
                assert isAt(disc(day, w, h), layout.sunAt(SunPosition.TYPICAL_DAY)) : "the sun in its corner";
                // Below its corner, so a sun drawn in the moon's place shows.
                SunPosition low = SunPosition.rising(VeiledSun.YELLOW_DEGREES);
                PlacedFills.Fill lowDisc = disc(atSun(low, Weather.UNKNOWN), w, h);
                assert lowDisc.y() > layout.moon().centerY() && isAt(lowDisc, layout.sunAt(low)) : "the low sun in its place";
            }
        }
        ShowScene scene = new ShowScene();
        for (float[] size : new float[][] {{1280, 800}, {800, 1280}, {1280, 800}}) {
            PlacedFills.Fill body = body(scene, frame(Pose.NEUTRAL, 0, -1, 0), size[0], size[1]);
            assert near(body.x(), ShowLayout.of(size[0], size[1]).houseAt(0).centerX()) : "one scene follows the screen's size: " + body;
        }
    }

    /** The house's body as {@code scene} draws it. */
    static PlacedFills.Fill body(ShowScene scene, ShowFrame frame, float width, float height) {
        PlacedFills painter = new PlacedFills();
        scene.draw(painter, frame, STYLE, width, height);
        return painter.fills.stream().filter(fill -> fill.kind == PlacedFills.Kind.OUTLINE && fill.from == 0xFF112233).findFirst().get();
    }

    /** The disc of the sun or the moon in a clear sky, whichever stands there, or null. */
    static PlacedFills.Fill disc(ShowFrame frame, float width, float height) {
        PlacedFills painter = new PlacedFills();
        new ShowScene().draw(painter, frame, STYLE, width, height);
        List<PlacedFills.Fill> balls = painter.of(PlacedFills.Kind.BALL);
        assert balls.size() <= 1 : "one at a time: " + balls;
        return balls.isEmpty() ? null : balls.get(0);
    }

    static boolean isAt(PlacedFills.Fill disc, SkyBodyPlace place) {
        return Math.abs(disc.x() - place.centerX()) < 0.1f && Math.abs(disc.y() - place.centerY()) < 0.1f && Math.abs(disc.width() / 2 - place.radius()) < 0.1f;
    }

    /** How many moons the frame has: a moon is the one ball in earthshine. */
    static long moons(Recorder recorder) { return CasitaRendererTest.inColor(recorder, "ball", NightPalette.EARTHSHINE_SHADE); }

    /** A place as {@link #circle} gives a circle: its middle and its radius. */
    static float[] place(SkyBodyPlace place) {
        return new float[] {place.centerX(), place.centerY(), place.radius()};
    }

    static void theHouseFloatsWithoutGround() {
        for (Weather w : Weather.values()) {
            Recorder recorder = draw(weather(w, 0, 5));
            assert recorder.ovals.isEmpty() : w + ": no hill and no shadow, " + recorder.ovals.size();
        }
        ShowFrame resting = frame(Pose.NEUTRAL, 0, -1, 0), up = frame(Pose.NEUTRAL.toBuilder().offset(0, -0.2f).build(), 0, -1, 0);
        assert body(new ShowScene(), up, 1280, 800).y() < body(new ShowScene(), resting, 1280, 800).y() && draw(up).calls.size() == draw(resting).calls.size() : "it rises as in the voice skin, nothing else changes";
    }

    static void drawsAShootingStarOnlyWhileOneCrosses() {
        Recorder none = new Recorder(), star = new Recorder();
        new ShowScene().draw(none, frame(Pose.NEUTRAL, 0, -1, 0), STYLE, 1280, 800);
        new ShowScene().draw(star, frame(Pose.NEUTRAL, 0, 0.5f, 0), STYLE, 1280, 800);
        String head = "circle " + CasitaRendererTest.Recorder.hex(NightPalette.SHOOTING_STAR);
        assert star.count("shaded") > none.count("shaded") : "a tail";
        assert star.count(head) == 1 && none.count(head) == 0;
        Recorder clear = draw(new ShowFrame.Builder().pose(Pose.NEUTRAL).shootingStar(0.5f).weather(Weather.CLEAR_NIGHT).build());
        Recorder cloudy = draw(new ShowFrame.Builder().pose(Pose.NEUTRAL).shootingStar(0.5f).weather(Weather.POURING).build());
        assert brightness(cloudy, NightPalette.SHOOTING_STAR) < brightness(clear, NightPalette.SHOOTING_STAR) : "dimmer behind heavy clouds";
    }

    static void starsTwinkleAndScroll() {
        Recorder a = new Recorder(), b = new Recorder();
        new ShowScene().draw(a, frame(Pose.NEUTRAL, 0, -1, 0), STYLE, 800, 480);
        new ShowScene().draw(b, frame(Pose.NEUTRAL, 0, -1, 1.5f), STYLE, 800, 480);
        int twinkled = 0, stars = Math.min(a.circles.size(), b.circles.size());
        for (int i = 0; i < stars; i++) if (!a.circleColors.get(i).equals(b.circleColors.get(i))) twinkled++;
        assert twinkled > stars / 2 : "stars twinkle: " + twinkled;
        assert a.circles.get(0)[0] != b.circles.get(0)[0] : "the stars move";
        assert a.circles.get(0)[1] == b.circles.get(0)[1] : "sideways only";
    }

    /** Built for a chosen moment, a frame has the sun and the moon at rest: they stay put whatever the time. */
    static void sunAndMoonStayPut() {
        for (Weather weather : new Weather[] {Weather.CLEAR_NIGHT, Weather.SUNNY}) {
            SkyBodyPlace corner = SkyBodyPlace.inCorner(1280, 800);
            for (float seconds : new float[] {0, 1.5f, 45, 300, 3000, 60000}) {
                assert isAt(disc(weather(weather, 0, seconds), 1280, 800), corner) : weather + " at " + seconds;
            }
        }
        assert glows(0).equals(glows(300)) && !glows(0).isEmpty() : "the rays stay still too";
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

    /** The frame's motion reaches the sun by day and the moon at night; how each moves, SunTest and MoonTest say. */
    static void sunAndMoonMoveAsTheFrameSays() {
        ShowFrame.Builder sunny = new ShowFrame.Builder().pose(Pose.NEUTRAL).weather(Weather.SUNNY).daylight(Daylight.DAY);
        float still = widestGlow(sunny.build()), moving = widestGlow(sunny.skyBodyMotion(SkyBodyMotion.of(1, 1)).build());
        assert moving > still : "the sun's glow swells: " + still + " to " + moving;
        ShowFrame.Builder night = new ShowFrame.Builder().pose(Pose.NEUTRAL).weather(Weather.CLEAR_NIGHT);
        PlacedFills.Fill calm = disc(night.build(), 1280, 800), swollen = disc(night.skyBodyMotion(SkyBodyMotion.of(1, 1)).build(), 1280, 800);
        assert swollen.width() > calm.width() && near(swollen.x(), calm.x()) && near(swollen.y(), calm.y()) : "the moon swells in its place";
    }

    /** The frame's phase reaches the moon, and a scene that goes on shows a new one at once; what each looks like, MoonTest says. */
    static void theMoonShowsTheFramesPhase() {
        ShowScene scene = new ShowScene();
        double before = 0;
        for (double degrees : new double[] {20, 90, 180}) {
            PlacedFills painter = new PlacedFills();
            scene.draw(painter, new ShowFrame.Builder().pose(Pose.NEUTRAL).weather(Weather.CLEAR_NIGHT).moon(MoonPhase.at(degrees)).build(), STYLE, 1280, 800);
            double lit = painter.of(PlacedFills.Kind.SHADED).stream().filter(f -> f.isIn(NightPalette.MOON)).mapToDouble(PlacedFills.Fill::area).max().orElse(0);
            assert lit > 1.5 * before : "more of it is lit at " + degrees + " degrees: " + lit + " after " + before;
            before = lit;
        }
    }

    private static float widestGlow(ShowFrame frame) {
        PlacedFills painter = new PlacedFills();
        new ShowScene().draw(painter, frame, STYLE, 1280, 800);
        return (float) painter.of(PlacedFills.Kind.GLOW).stream().mapToDouble(PlacedFills.Fill::width).max().orElse(0);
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
            float headRadius = ShootingStar.HEAD * Math.min(w, h);
            for (int step = 0; step <= 50; step++) {
                ShowLayout.Spot head = layout.shootingStarAt(step / 50f);
                for (float sway : new float[] {-1, 0, 1}) {
                    assert offTheRoof(layout.houseAt(sway), head.x(), head.y()) > headRadius : "the shooting star passes over the roof at " + w + "x" + h;
                }
                // 1.4 radii, so it keeps well clear of the moon's edge.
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

    /** The {@code n}th circle drawn in {@code color}, from 0, whatever its opacity. */
    static float[] nth(Recorder recorder, int color, int n) {
        for (int i = 0; i < recorder.circles.size(); i++) {
            if ((recorder.circleColors.get(i) & 0xFFFFFF) == (color & 0xFFFFFF) && n-- == 0) return recorder.circles.get(i);
        }
        throw new AssertionError("not drawn");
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

    /** The sunny day's glows, the sun's and its rays'. */
    static String glows(float seconds) {
        PlacedFills painter = new PlacedFills();
        new ShowScene().draw(painter, weather(Weather.SUNNY, 0, seconds), STYLE, 1280, 800);
        return painter.of(PlacedFills.Kind.GLOW).toString();
    }

    static Recorder drawAt(ShowFrame frame, float width, float height) {
        Recorder recorder = new Recorder();
        new ShowScene().draw(recorder, frame, STYLE, width, height);
        assert recorder.depth == 0 : "every save is restored";
        return recorder;
    }

    static void sunshineIsADaySkyWithTheSun() {
        Recorder day = draw(weather(Weather.SUNNY, 0, 10));
        assert day.calls.get(0).startsWith("gradient ") && day.count("gradient") == 1 : "one smooth blue: " + day.calls.get(0);
        assert CasitaRendererTest.inColor(day, "ball", SunPalette.RIM) == 1 && CasitaRendererTest.inColor(day, "glow", SunPalette.RAY) == Sun.RAYS : "the sun and its rays";
        assert stars(day) == 0 && moons(day) == 0 : "no stars, no moon";
        assert day.count("outline FF112233") == 1 : "the house";
        Recorder star = draw(new ShowFrame.Builder().pose(Pose.NEUTRAL).shootingStar(0.5f).seconds(10).weather(Weather.SUNNY).daylight(Daylight.DAY).build());
        assert CasitaRendererTest.inColor(star, "circle", NightPalette.SHOOTING_STAR) == 0 : "no shooting star by day";
    }

    /** Every weather comes by day and at night: the sky is the day's or the night's as the frame says, not as the weather does. */
    static void theSkyFollowsTheTimeOfDayWhateverTheWeather() {
        for (Weather w : Weather.values()) {
            Recorder day = draw(weather(w, Daylight.DAY, 0, 10)), night = draw(weather(w, Daylight.NIGHT, 0, 10));
            assert light(skyOf(day)[0]) > light(skyOf(night)[0]) + 100 && stars(day) == 0 : w + " by day: a day sky, no stars";
            assert sunshine(weather(w, Daylight.DAY, 0, 10)) > 0.3f && moons(day) == 0 : w + " by day: the sun, no moon";
            assert stars(night) == stars(draw(weather(Weather.CLEAR_NIGHT, Daylight.NIGHT, 0, 10))) : w + " at night: the stars";
            assert cornerAlpha(weather(w, Daylight.NIGHT, 0, 10)) > 0 && moons(night) == 1 : w + " at night: the moon in its place";
            WeatherLook byDay = WeatherLook.of(w, SunPosition.TYPICAL_DAY), atNight = WeatherLook.of(w, SunPosition.TYPICAL_NIGHT);
            assert byDay.tint == WeatherTint.DAY && atNight.tint == WeatherTint.NIGHT && byDay.rainfall == atNight.rainfall && byDay.snow == atNight.snow
                    && byDay.hail == atNight.hail && byDay.fog == atNight.fog && byDay.wind == atNight.wind && byDay.clouds == atNight.clouds
                    : w + " falls and drifts the same by day";
        }
        Recorder rainyDay = draw(weather(Weather.RAIN, Daylight.DAY, 0, 3));
        assert rainyDay.count("oval ") > 30 && CasitaRendererTest.inColor(rainyDay, "oval", WeatherPalette.DAY_RAIN) > 5 : "rain falls by day too, bluer low down";
        assert stones(Daylight.DAY, 3) > 20 : "hail by day";
        assert flakes(draw(weather(Weather.SNOW, Daylight.DAY, 0, 3)), WeatherPalette.DAY_SNOW) > 20 : "snow by day";
        assert draw(weather(Weather.FOG, Daylight.DAY, 0, 3)).count("glow") > 0 : "fog by day";
        assert CasitaRendererTest.inColor(draw(weather(Weather.WINDY, Daylight.DAY, 0, 36)), "outline", WeatherPalette.DAY_WIND) > 0 : "wind by day";
        Recorder stormyDay = draw(weather(Weather.STORM, Daylight.DAY, 1, 12));
        assert CasitaRendererTest.inColor(stormyDay, "outline", WeatherPalette.BOLT) > 1 : "and lightning strikes";
        Recorder clearNight = draw(weather(Weather.SUNNY, Daylight.NIGHT, 0, 3));
        assert moons(clearNight) == 1 : "a sunny report after sunset shows the clear night";
    }

    /** How many billows of cloud are drawn: every blended outline but the house's own, which is plain in {@link #STYLE}. */
    static long billows(Recorder recorder) { return recorder.count("shaded "); }

    static void cloudsGreyTheDayAndHideTheSun() {
        Recorder clear = draw(weather(Weather.UNKNOWN, Daylight.DAY, 0, 20)), rain = draw(weather(Weather.POURING, Daylight.DAY, 0, 20));
        assert clear.calls.get(0).equals(draw(weather(Weather.SUNNY, 0, 20)).calls.get(0)) : "a clear day is the sunny blue";
        assert !rain.calls.get(0).equals(clear.calls.get(0)) : "pouring rain greys the sky: " + rain.calls.get(0);
        assert sunshine(weather(Weather.POURING, Daylight.DAY, 0, 20)) < sunshine(weather(Weather.UNKNOWN, Daylight.DAY, 0, 20)) - 0.3f && CasitaRendererTest.inColor(rain, "glow", SunPalette.RAY) == 0 : "and hides the sun and its rays";
        Recorder cloudy = draw(weather(Weather.CLOUDY, Daylight.DAY, 0, 20)), partly = draw(weather(Weather.PARTLY_CLOUDY, Daylight.DAY, 0, 20));
        assert billows(cloudy) > billows(partly) && billows(partly) > billows(clear) && billows(clear) > 0 : "more clouds the worse it gets, and a bank of them always";
    }

    /**
     * The sun's light lies over the clouds that drift before it, so one never cuts it into a crescent; the far cloud bank
     * stays before it, as under a clear sky, where nothing of the sun comes after any cloud.
     */
    static void theSunShinesOverTheCloudsBeforeIt() {
        SkyBodyPlace corner = SkyBodyPlace.inCorner(1280, 800);
        for (Weather w : new Weather[] {Weather.PARTLY_CLOUDY, Weather.CLOUDY, Weather.RAIN, Weather.STORM, Weather.SUNNY}) {
            PlacedFills painter = new PlacedFills();
            new ShowScene().draw(painter, weather(w, Daylight.DAY, 0, 150), STYLE, 1280, 800);
            List<PlacedFills.Fill> fills = painter.fills;
            int firstBillow = -1, lastSunlight = -1, firstBank = -1;
            for (int i = 0; i < fills.size(); i++) {
                PlacedFills.Fill fill = fills.get(i);
                if (fill.kind == PlacedFills.Kind.SHADED && firstBillow < 0) firstBillow = i;
                if (fill.kind == PlacedFills.Kind.SHADED && fill.top > 0.8f * 800 && firstBank < 0) firstBank = i;
                if (fill.kind == PlacedFills.Kind.GLOW && near(fill.x(), corner.centerX()) && near(fill.y(), corner.centerY())) lastSunlight = i;
            }
            if (w == Weather.SUNNY) {
                assert lastSunlight < firstBillow : "under a clear sky, all of the sun behind the cloud bank";
            } else {
                assert firstBillow < lastSunlight && lastSunlight < firstBank : w + ": the sun's light over the clouds, under the far bank";
            }
        }
    }

    static void rainFallsBehindAndInFrontOfTheHouse() {
        for (Weather rainy : new Weather[] {Weather.RAIN, Weather.POURING, Weather.STORM, Weather.SLEET}) {
            Recorder rain = draw(weather(rainy, 0, 3));
            // The drops turn bluer low down, so only the higher ones keep the rain's color itself.
            long drops = rain.count("oval "), behind = rain.calls.subList(0, rain.calls.indexOf("outline FF112233")).stream().filter(c -> c.startsWith("oval ")).count();
            assert CasitaRendererTest.inColor(rain, "oval", WeatherPalette.RAIN) > 0 && behind > drops / 2 && behind < drops : "most behind the house, some in front: " + behind + " of " + drops;
            assert stars(rain) == stars(draw(weather(Weather.CLEAR_NIGHT, 0, 3))) : "the stars still there";
        }
        Recorder clear = draw(weather(Weather.CLEAR_NIGHT, 0, 3));
        assert cornerAlpha(weather(Weather.RAIN, 0, 3)) < cornerAlpha(weather(Weather.CLEAR_NIGHT, 0, 3)) : "dimmer behind the rain";
        assert CasitaRendererTest.inColor(clear, "oval", WeatherPalette.RAIN) == 0 && clear.calls.size() == draw(weather(Weather.UNKNOWN, 0, 3)).calls.size()
                : "a clear night is the plain night sky";
    }

    static int brightness(Recorder recorder, int color) {
        String rgb = CasitaRendererTest.Recorder.hex(color).substring(2);
        for (String call : recorder.calls) if (call.startsWith("circle ") && call.endsWith(rgb)) return Integer.parseInt(call.substring(7, 9), 16);
        throw new AssertionError("not drawn");
    }

    static void snowFalls() {
        Recorder snow = draw(weather(Weather.SNOW, 0, 4));
        assert flakes(snow, WeatherPalette.SNOW) > 20 && CasitaRendererTest.inColor(snow, "outline", WeatherPalette.SNOW) > 0 : "flakes, and crystals among them";
        Recorder sleet = draw(weather(Weather.SLEET, 0, 4));
        assert flakes(sleet, WeatherPalette.SNOW) > 10 && sleet.count("oval ") > 5 : "rain and snow together";
    }

    /** How many round flakes or hailstones are drawn whose lit side has {@code color}. */
    static long flakes(Recorder recorder, int color) {
        String rgb = CasitaRendererTest.Recorder.hex(color).substring(2);
        return recorder.calls.stream().filter(c -> c.startsWith("ball ") && c.startsWith(rgb, 7)).count();
    }

    /** How many hailstones show at {@code seconds}: they take the clouds' light, so they are the balls hail draws over a cloudy sky's. */
    static long stones(Daylight daylight, float seconds) {
        return draw(weather(Weather.HAIL, daylight, 0, seconds)).count("ball ") - draw(weather(Weather.CLOUDY, daylight, 0, seconds)).count("ball ");
    }

    static void cloudsDriftAcross() {
        PlacedFills now = new PlacedFills(), later = new PlacedFills();
        new ShowScene().draw(now, weather(Weather.CLOUDY, Daylight.DAY, 0, 20), STYLE, 1280, 800);
        new ShowScene().draw(later, weather(Weather.CLOUDY, Daylight.DAY, 0, 40), STYLE, 1280, 800);
        PlacedFills.Fill cloud = now.of(PlacedFills.Kind.SHADED).get(0), drifted = later.of(PlacedFills.Kind.SHADED).get(0);
        assert drifted.x() > cloud.x() + 5 : "they drift";
        assert Math.abs(drifted.y() - cloud.y()) < 0.05 * 800 : "sideways, floating a little";
    }

    static void aStormLightsUpWithItsLightning() {
        Recorder dark = draw(weather(Weather.STORM, 0, 12)), flash = draw(weather(Weather.STORM, 1, 12));
        assert CasitaRendererTest.inColor(dark, "outline", WeatherPalette.BOLT) == 0 && CasitaRendererTest.inColor(dark, "glow", WeatherPalette.LIGHTNING_SKY) == 0 : "no bolt between strikes";
        assert CasitaRendererTest.inColor(flash, "outline", WeatherPalette.BOLT) > 1 : "a branching bolt";
        assert CasitaRendererTest.inColor(flash, "glow", WeatherPalette.LIGHTNING_SKY) == 2 : "the sky lights up, and a little in front too";
        // By day, as the moon's lit side is a blended outline too and stays as it is.
        Recorder darkDay = draw(weather(Weather.STORM, Daylight.DAY, 0, 12)), flashDay = draw(weather(Weather.STORM, Daylight.DAY, 1, 12));
        assert billows(flashDay) > 0 && flashDay.calls.stream().noneMatch(c -> c.startsWith("shaded ") && darkDay.calls.contains(c)) : "and every cloud with it";
    }

    static void fogHailAndWindShow() {
        // Without the mist on the glass: that lies before the house, see FogTracesTest.
        Recorder fog = draw(new ShowFrame.Builder().pose(Pose.NEUTRAL).seconds(30).weather(Weather.FOG).daylight(Daylight.NIGHT).mist(0).build());
        int house = fog.calls.indexOf("outline FF112233");
        long behind = fog.calls.subList(0, house).stream().filter(c -> c.startsWith("glow ")).count(), before = fog.count("glow ") - behind;
        assert behind > 0 && before == 0 : "soft banks of fog, all behind the house: " + behind + ", " + before;
        assert draw(weather(Weather.FOG, 0, 30)).count("glow ") > behind : "and mist on the glass before it";
        assert stones(Daylight.NIGHT, 30) > 20 : "hailstones";
        Recorder wind = draw(weather(Weather.WINDY, 0, 36));
        assert CasitaRendererTest.inColor(wind, "outline", WeatherPalette.WIND) > 0 && wind.count("shaded") > 2 : "ribbons of wind, and leaves in it";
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
        return skyOf(draw(atSun(sun, weather)));
    }

    /** The top and bottom colors of the sky a frame paints first. */
    static int[] skyOf(Recorder recorder) {
        String[] parts = recorder.calls.get(0).split(" ");
        assert parts[0].equals("gradient") : "the sky first: " + recorder.calls.get(0);
        return new int[] {(int) Long.parseLong(parts[1], 16), (int) Long.parseLong(parts[parts.length - 1], 16)};
    }

    static int light(int argb) { return ((argb >> 16) & 0xFF) + ((argb >> 8) & 0xFF) + (argb & 0xFF); }

    /** The morning's and the evening's sun at {@code elevation}. */
    static SunPosition[] bothWays(float elevation) { return new SunPosition[] {SunPosition.rising(elevation), SunPosition.setting(elevation)}; }

    /** From the deep night up to the plain day sky, the sky only brightens. */
    static void theSkyLightensAndDarkensWithTheSun() {
        for (int way = 0; way < 2; way++) {
            int last = 0;
            for (float e = -30; e <= 30; e += 0.5f) {
                int top = skyAt(bothWays(e)[way], Weather.UNKNOWN)[0];
                assert light(top) >= last : "the top only lightens as the sun climbs, at " + e;
                last = light(top);
            }
            assert java.util.Arrays.equals(skyAt(bothWays(-18)[way], Weather.UNKNOWN), ends(SkyPalette.NIGHT)) : "the night";
            assert java.util.Arrays.equals(skyAt(bothWays(12)[way], Weather.UNKNOWN), ends(SkyPalette.DAY)) : "the day";
            assert java.util.Arrays.equals(skyAt(bothWays(60)[way], Weather.UNKNOWN), ends(SkyPalette.NOON)) : "noon";
        }
        assert light(SkyPalette.NOON[0]) < light(SkyPalette.DAY[0]) : "a high sun deepens the blue";
    }

    /** The sky's colors follow the sun in steps of a twentieth of a degree, its disc stands just where the sun does. */
    static void theSkyStepsWhileTheSunMovesSmoothly() {
        SunPosition sun = SunPosition.setting(1.01f), on = SunPosition.setting(1.02f), step = SunPosition.setting(1);
        SkyGradient stepSky = SkyGradient.at(step, 1);
        assert java.util.Arrays.equals(skyAt(sun, Weather.UNKNOWN), skyAt(on, Weather.UNKNOWN))
                && java.util.Arrays.equals(skyAt(on, Weather.UNKNOWN), new int[] {stepSky.top(), stepSky.bottom()}) : "the step's sky";
        PlacedFills.Fill disc = disc(atSun(on, Weather.UNKNOWN), 1280, 800);
        assert isAt(disc, ShowLayout.of(1280, 800).sunAt(on)) && !isAt(disc, ShowLayout.of(1280, 800).sunAt(step)) : "the sun itself, not its step: " + disc;
    }

    /** The first and the last of a sky's colors. */
    static int[] ends(int[] colors) { return new int[] {colors[0], colors[colors.length - 1]}; }

    /** The typical sun of a day or a night, as frames without a sun entity have it, is exactly the plain day's and the dark night's. */
    static void theTypicalSunIsThePlainDayAndTheDarkNight() {
        SkyGradient day = SkyGradient.at(SunPosition.TYPICAL_DAY, 1), night = SkyGradient.at(SunPosition.TYPICAL_NIGHT, 1);
        assert day.top() == SkyPalette.DAY[0] && day.bottom() == SkyPalette.DAY[4] : "the plain day sky";
        assert night.top() == SkyPalette.NIGHT[0] && night.bottom() == SkyPalette.NIGHT[4] : "the dark night sky";
        for (float[] screen : new float[][] {{1280, 800}, {800, 1280}}) {
            SkyBodyPlace corner = SkyBodyPlace.inCorner(screen[0], screen[1]), sun = ShowLayout.of(screen[0], screen[1]).sunAt(SunPosition.TYPICAL_DAY);
            assert sun.centerX() == corner.centerX() && sun.centerY() == corner.centerY() && sun.radius() == corner.radius() : "the sun in its corner";
        }
        assert SunPosition.TYPICAL_DAY.starlight() == 0 && SunPosition.TYPICAL_DAY.dayness() == 1 && VeiledSun.lowness(SunPosition.TYPICAL_DAY.elevation()) == 0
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
        assert sunset[1] == SkyPalette.SUNSET[4] && skyAt(SunPosition.rising(0), Weather.UNKNOWN)[1] == SkyPalette.SUNRISE[4];
        assert ((sunset[1] >> 16) & 0xFF) > (sunset[1] & 0xFF) : "the evening's glow is warm";
    }

    /** The morning sun's disc at {@code elevation}, as {@link #place} gives it, or null if it is not drawn. */
    static float[] sunDisc(float elevation, float width, float height) {
        PlacedFills.Fill disc = disc(atSun(SunPosition.rising(elevation), Weather.UNKNOWN), width, height);
        return disc == null ? null : new float[] {disc.x(), disc.y(), disc.width() / 2};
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
                assert near(disc[0], corner.centerX()) && near(disc[1], corner.centerY()) : "in its corner from 30 degrees on: " + e;
            }
            for (float e : new float[] {-4, -10, -60}) {
                Recorder below = drawAt(atSun(SunPosition.setting(e), Weather.UNKNOWN), w, h);
                assert CasitaRendererTest.inColor(below, "ball", SunPalette.LOW_RIM) == 0 && CasitaRendererTest.inColor(below, "glow", SunPalette.LOW_RAY) == 0 : "set at " + e;
                assert !Sun.reachesScreen(ShowLayout.of(w, h).sunAt(SunPosition.setting(e)), h);
            }
            assert Sun.reachesScreen(ShowLayout.of(w, h).sunAt(SunPosition.setting(-1)), h) : "its rays still show just after sunset";
        }
    }

    /** A day whose noon stands below 30 degrees, as in a German December, brings the sun to its corner by noon all the same. */
    static void aWinterSunReachesItsCornerAtNoon() {
        for (float[] screen : new float[][] {{1280, 800}, {800, 1280}}) {
            float w = screen[0], h = screen[1];
            SkyBodyPlace corner = SkyBodyPlace.inCorner(w, h);
            float noon = 15.6f;
            SkyBodyPlace atNoon = ShowLayout.of(w, h).sunAt(SunPosition.setting(noon).withNoonElevation(noon));
            assert atNoon.centerX() == corner.centerX() && atNoon.centerY() == corner.centerY() : "in its corner at a winter noon";
            SkyBodyPlace morning = ShowLayout.of(w, h).sunAt(SunPosition.rising(4.8f).withNoonElevation(noon));
            SkyBodyPlace unknownNoon = ShowLayout.of(w, h).sunAt(SunPosition.rising(4.8f));
            assert morning.centerY() < unknownNoon.centerY() : "higher at 9 in the morning than by the 30 degrees of an unknown day";
            assert (h - morning.centerY()) / (h - corner.centerY()) > 0.4f : "nearly half way up an hour after sunrise";
            assert near(ShowLayout.of(w, h).sunAt(SunPosition.rising(0).withNoonElevation(noon)).centerY(), h) : "sunrise stays on the bottom edge";
            for (float e : new float[] {-1, -3, -8}) {
                assert ShowLayout.of(w, h).sunAt(SunPosition.setting(e).withNoonElevation(noon)).centerY() == ShowLayout.of(w, h).sunAt(SunPosition.setting(e)).centerY()
                        : "it sets out of sight as on any day, at " + e;
            }
            SkyBodyPlace summer = ShowLayout.of(w, h).sunAt(SunPosition.rising(20).withNoonElevation(62));
            assert summer.centerY() == ShowLayout.of(w, h).sunAt(SunPosition.rising(20)).centerY() : "a high noon changes nothing: the corner at 30 degrees";
        }
        assert SkyBodyPlace.cornerDegrees(SunPosition.rising(1).withNoonElevation(2)) == SkyBodyPlace.SUN_LOWEST_CORNER_DEGREES : "a noon barely up";
        assert SkyBodyPlace.cornerDegrees(SunPosition.TYPICAL_DAY) == SkyBodyPlace.SUN_IN_CORNER_DEGREES : "an unknown noon";
    }

    static void theLowSunTurnsOrange() {
        Recorder sunrise = draw(atSun(SunPosition.rising(0), Weather.UNKNOWN)), day = draw(atSun(SunPosition.rising(VeiledSun.YELLOW_DEGREES), Weather.UNKNOWN));
        assert CasitaRendererTest.inColor(sunrise, "ball", SunPalette.LOW_RIM) == 1 && CasitaRendererTest.inColor(sunrise, "glow", SunPalette.LOW_RAY) > 0 : "orange on the horizon";
        assert CasitaRendererTest.inColor(day, "ball", SunPalette.RIM) == 1 && CasitaRendererTest.inColor(day, "glow", SunPalette.RAY) == Sun.RAYS : "golden from 10 degrees";
    }

    /** How many stars a frame has, of every color. */
    static long stars(Recorder recorder) {
        return CasitaRendererTest.inColor(recorder, "circle", NightPalette.WHITE_STAR) + CasitaRendererTest.inColor(recorder, "circle", NightPalette.BLUE_STAR) + CasitaRendererTest.inColor(recorder, "circle", NightPalette.WARM_STAR);
    }

    /** How strongly the sun shines in its corner of a 1280 by 800 screen: its strongest glow there. */
    static float sunshine(ShowFrame frame) {
        PlacedFills painter = new PlacedFills();
        new ShowScene().draw(painter, frame, STYLE, 1280, 800);
        SkyBodyPlace corner = SkyBodyPlace.inCorner(1280, 800);
        return (float) painter.of(PlacedFills.Kind.GLOW).stream().filter(glow -> near(glow.x(), corner.centerX()) && near(glow.y(), corner.centerY()))
                .mapToDouble(PlacedFills.Fill::alpha).max().orElse(0);
    }

    /** How opaque the sun or the moon is in the corner of a 1280 by 800 screen in {@code frame}, 0 (none there) to 1. */
    static float cornerAlpha(ShowFrame frame) {
        PlacedFills painter = new PlacedFills();
        new ShowScene().draw(painter, frame, STYLE, 1280, 800);
        SkyBodyPlace corner = SkyBodyPlace.inCorner(1280, 800);
        return (float) painter.of(PlacedFills.Kind.BALL).stream().filter(ball -> isAt(ball, corner)).mapToDouble(PlacedFills.Fill::alpha).sum();
    }

    static void starsAndMoonFadeInWithTwilight() {
        assert stars(draw(atSun(SunPosition.setting(-1), Weather.UNKNOWN))) == 0 : "no stars at sunset";
        Recorder dusk = draw(atSun(SunPosition.setting(-6), Weather.UNKNOWN)), night = draw(atSun(SunPosition.setting(-20), Weather.UNKNOWN));
        assert stars(draw(atSun(SunPosition.setting(-12), Weather.UNKNOWN))) == stars(night) : "all of them at nightfall";
        assert stars(dusk) > 0.9f * stars(night) && cornerAlpha(atSun(SunPosition.setting(-6), Weather.UNKNOWN)) < cornerAlpha(atSun(SunPosition.setting(-20), Weather.UNKNOWN)) : "fainter at dusk";
        Recorder wish = draw(new ShowFrame.Builder().pose(Pose.NEUTRAL).shootingStar(0.5f).seconds(10).sun(SunPosition.setting(-1)).build());
        assert CasitaRendererTest.inColor(wish, "circle", NightPalette.SHOOTING_STAR) == 0 : "no shooting star while the sky is still light";
    }

    static void twilightCloudsGreyTheSkyDarker() {
        int[] cloudyDay = skyAt(SunPosition.setting(20), Weather.CLOUDY), cloudyDusk = skyAt(SunPosition.setting(-6), Weather.CLOUDY);
        int[] clearDusk = skyAt(SunPosition.setting(-6), Weather.UNKNOWN);
        assert light(cloudyDusk[0]) < light(cloudyDay[0]) && light(cloudyDusk[1]) < light(cloudyDay[1]) : "an overcast dusk is darker than an overcast day";
        assert cloudyDusk[1] != clearDusk[1] : "and greys the glow";
        int[] cloudyNight = skyAt(SunPosition.setting(-25), Weather.CLOUDY), clearNight = skyAt(SunPosition.setting(-25), Weather.UNKNOWN);
        assert light(cloudyNight[0]) < light(clearNight[0]) + 20 && light(cloudyNight[1]) < light(clearNight[1]) + 20 : "the night stays dark";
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
    }
}
