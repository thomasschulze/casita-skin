// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Act;
import io.github.thomasschulze.casita.animation.MoonPhase;
import io.github.thomasschulze.casita.animation.Pose;
import io.github.thomasschulze.casita.animation.ShowAnimator;
import io.github.thomasschulze.casita.animation.ShowFrame;
import io.github.thomasschulze.casita.animation.ShowProgram;
import io.github.thomasschulze.casita.animation.SkyBodyMotion;
import io.github.thomasschulze.casita.animation.SunPosition;
import io.github.thomasschulze.casita.animation.TimeOfYear;
import io.github.thomasschulze.casita.animation.Weather;
import java.awt.geom.Rectangle2D;
import java.lang.reflect.Proxy;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.Random;

/** The screensaver animates all day on slow wall tablets, so what a frame of its sky and weather may cost is capped here. */
public final class SkyBudgetTest {
    /** The most calls of the painter a frame's sky and weather may make, those that only move the canvas included. */
    static final int MOST_CALLS = 420;
    /** How many times over a frame's translucent fills together may cover the screen. */
    static final float MOST_COVER = 5;

    /** What the clear sky alone, its sun, moon, stars and a shooting star without the far cloud bank and the lone leaf, may take of that, so the weather has the rest. */
    static final int MOST_CLEAR_CALLS = 150;
    static final float MOST_CLEAR_COVER = 2;

    static final float[][] SCREENS = {{1280, 800}, {800, 1280}, {800, 480}, {480, 480}};
    private static final SunPosition[] SUNS = {SunPosition.TYPICAL_DAY, SunPosition.setting(3), SunPosition.rising(0), SunPosition.setting(-2.5f), SunPosition.setting(-3), SunPosition.setting(-3.5f), SunPosition.setting(-4),
        SunPosition.rising(-9), SunPosition.TYPICAL_NIGHT};
    /** A full moon shows all its maria, so it costs the most. */
    private static final MoonPhase MOON = MoonPhase.at(180);
    /** Autumn costs the most: more leaves fly in the wind and a haze lies over the horizon. */
    private static final TimeOfYear AUTUMN = WindTest.AUTUMN;
    private static final float[] MOMENTS = {0, 7.3f, 61, 1234.5f, 40_000};

    public static void main(String[] args) {
        theMeterMeasuresWhatItCovers();
        theCloudsAndTheFogKeepToTheirShare();
        double mostCover = everySkyStaysWithinItsBudget();
        int mostCalls = noMomentOfAnySkyTakesMoreCalls();
        mostCalls = Math.max(mostCalls, theLoneLeafAtNightFitsIn());
        mostCalls = Math.max(mostCalls, noChangeOfWeatherTakesMoreCalls());
        System.out.println("SkyBudgetTest passed: at most " + mostCalls + " calls and " + Math.round(100 * mostCover) / 100.0 + " screens of translucent fills");
    }

    /** Counts every call and adds up how much of the screen the translucent fills cover, what lies off the screen left out. */
    static final class Meter implements Painter {
        private final float width, height;
        final MovedCanvas canvas = new MovedCanvas();
        int calls;
        /** The translucent fills' area in pixels. */
        private double area;

        Meter(float width, float height) {
            this.width = width;
            this.height = height;
        }

        /** How many times over the translucent fills cover the screen. */
        double cover() { return area / (width * height); }

        public void save() { calls++; canvas.save(); }
        public void restore() { calls++; canvas.restore(); }
        public void translate(float dx, float dy) { calls++; canvas.translate(dx, dy); }
        public void rotate(float degrees) { calls++; canvas.rotate(degrees); }
        public void scale(float sx, float sy) { calls++; canvas.scale(sx, sy); }

        /** A fill of {@code shapeArea} in the box, in the canvas's units; of one partly off the screen, the share its box has on it. */
        private void fill(float left, float top, float right, float bottom, double shapeArea, int... argbs) {
            calls++;
            boolean translucent = false;
            for (int argb : argbs) translucent |= argb >>> 24 < 255;
            if (!translucent) return;
            Rectangle2D box = canvas.toScreen().createTransformedShape(new Rectangle2D.Float(left, top, right - left, bottom - top)).getBounds2D();
            area += shapeArea * Math.abs(canvas.toScreen().getDeterminant()) * shareWithin(box.getMinX(), box.getMaxX(), width) * shareWithin(box.getMinY(), box.getMaxY(), height);
        }

        private static double shareWithin(double from, double to, double size) {
            return to <= from ? 0 : Math.max(0, Math.min(to, size) - Math.max(from, 0)) / (to - from);
        }

        public void fillOutline(Outline outline, int argb) { fillOutlineGradient(outline, 0, 0, argb, 0, 1, argb); }
        public void fillOutlineGradient(Outline outline, float fromX, float fromY, int fromArgb, float toX, float toY, int toArgb) {
            fillOutlineGradient(outline, fromX, fromY, toX, toY, new int[] {fromArgb, toArgb}, new float[] {0, 1});
        }
        public void fillOutlineGradient(Outline outline, float fromX, float fromY, float toX, float toY, int[] argbs, float[] shares) {
            float left = Float.MAX_VALUE, top = Float.MAX_VALUE, right = -Float.MAX_VALUE, bottom = -Float.MAX_VALUE;
            float[] points = outline.points(8, Float.MAX_VALUE);
            for (int i = 0; i < points.length; i += 2) {
                left = Math.min(left, points[i]);
                right = Math.max(right, points[i]);
                top = Math.min(top, points[i + 1]);
                bottom = Math.max(bottom, points[i + 1]);
            }
            fill(left, top, right, bottom, CasitaRendererTest.area(points), argbs);
        }
        /** One call, which covers what its shapes do. */
        public void fillShapes(float[] points, int corners, int count, boolean soft, int argb) {
            for (int shape = 0; shape < count; shape++) {
                float[] one = Arrays.copyOfRange(points, 2 * corners * shape, 2 * corners * (shape + 1));
                fillOutline(Outline.roundedPolygon(one, new float[corners]), argb);
            }
            calls -= count - 1;
        }
        public void fillCircle(float cx, float cy, float r, int argb) { fill(cx - r, cy - r, cx + r, cy + r, Math.PI * r * r, argb); }
        public void fillOval(float l, float t, float r, float bt, int argb) { fill(l, t, r, bt, Math.PI / 4 * (r - l) * (bt - t), argb); }
        public void fillRoundRect(float l, float t, float r, float bt, float radius, int argb) { fill(l, t, r, bt, (r - l) * (bt - t) - (4 - Math.PI) * radius * radius, argb); }
        public void fillArc(float l, float t, float r, float bt, float start, float sweep, int argb) { fill(l, t, r, bt, Math.PI / 4 * (r - l) * (bt - t) * Math.abs(sweep) / 360, argb); }
        public void strokeArc(float l, float t, float r, float bt, float start, float sweep, float w, int argb) {
            fill(l - w / 2, t - w / 2, r + w / 2, bt + w / 2, Math.PI * (r - l + bt - t) / 2 * Math.abs(sweep) / 360 * w, argb);
        }
        public void strokeLine(float x1, float y1, float x2, float y2, float w, int argb) {
            fill(Math.min(x1, x2) - w / 2, Math.min(y1, y2) - w / 2, Math.max(x1, x2) + w / 2, Math.max(y1, y2) + w / 2,
                    Math.hypot(x2 - x1, y2 - y1) * w + Math.PI / 4 * w * w, argb);
        }
        public void fillVerticalGradient(float l, float t, float r, float bt, int[] argbs, float[] shares) { fill(l, t, r, bt, (r - l) * (bt - t), argbs); }
        public void fillGlow(float cx, float cy, float r, int argb) { fill(cx - r, cy - r, cx + r, cy + r, Math.PI * r * r, argb, 0); }
        public void fillBall(float cx, float cy, float r, float lightX, float lightY, int litArgb, int shadeArgb) {
            fill(cx - r, cy - r, cx + r, cy + r, Math.PI * r * r, litArgb, shadeArgb);
        }
    }

    static void theMeterMeasuresWhatItCovers() {
        Meter meter = new Meter(100, 100);
        meter.fillRoundRect(0, 0, 100, 100, 0, 0xFF000000);
        meter.fillVerticalGradient(0, 0, 100, 100, new int[] {0xFF000000, 0xFFFFFFFF}, new float[] {0, 1});
        assert meter.calls == 2 && meter.cover() == 0 : "opaque fills cost a call and no blending";
        meter.fillRoundRect(0, 0, 100, 50, 0, 0x80000000);
        assert Math.abs(meter.cover() - 0.5) < 1e-6 : "half the screen: " + meter.cover();
        meter.fillGlow(0, 50, 10, 0xFFFFFFFF);
        assert Math.abs(meter.cover() - 0.5 - Math.PI * 100 / 2 / 1e4) < 1e-6 : "half a glow on the screen, half off it: " + meter.cover();
        meter.fillBall(500, 50, 10, 1, 0, 0x80FFFFFF, 0xFFFFFFFF);
        assert Math.abs(meter.cover() - 0.5 - Math.PI * 100 / 2 / 1e4) < 1e-6 : "nothing off the screen";
        Meter moved = new Meter(100, 100);
        moved.save();
        moved.translate(50, 50);
        moved.rotate(90);
        moved.scale(20, 10);
        moved.fillVerticalGradient(-1, -1, 1, 1, new int[] {0xFF000000, 0}, new float[] {0, 1});
        moved.restore();
        moved.strokeLine(0, 99, 100, 99, 2, 0x80FFFFFF);
        assert moved.calls == 7 && Math.abs(moved.cover() - 0.08 - 0.02) < 1e-3 : "moved, turned and stretched: " + moved.cover();
        Meter outlined = new Meter(100, 100);
        outlined.fillOutline(Outline.roundedPolygon(new float[] {0, 0, 40, 0, 0, 50}, new float[] {0, 0, 0}), 0x80000000);
        assert Math.abs(outlined.cover() - 0.1) < 1e-6 : "half of a box 40 by 50: " + outlined.cover();
    }

    /** The clouds, the cloud bank and the fog leave most of the budget to the sky and to what falls. */
    static void theCloudsAndTheFogKeepToTheirShare() {
        for (float[] screen : SCREENS) {
            float width = screen[0], height = screen[1];
            for (Weather weather : Weather.values()) {
                for (SunPosition sun : SUNS) {
                    CloudLight light = CloudsTest.light(weather, sun, weather == Weather.STORM ? 1 : 0, width, height);
                    WeatherLook look = WeatherLook.of(weather, sun);
                    for (float seconds : MOMENTS) {
                        Meter meter = new Meter(width, height);
                        new Clouds().draw(meter, Screen.of(width, height), seconds, look, light);
                        new CloudBank().draw(meter, Screen.of(width, height), seconds, look, light);
                        if (look.fog) new FogBands().draw(meter, Screen.of(width, height), seconds, light);
                        assert meter.calls <= 150 && meter.cover() <= 2 : weather + " with the sun at " + sun.elevation() + " on " + width + "x" + height + ": "
                                + meter.calls + " calls, " + meter.cover() + " screens";
                    }
                }
            }
        }
    }

    /**
     * Over all weathers, times of day, screens and moments, with a shooting star and lightning, what a frame draws besides
     * the house. Returns the most cover it found, to see how near the cap a change comes.
     */
    static double everySkyStaysWithinItsBudget() {
        double mostCover = 0;
        for (float[] screen : SCREENS) {
            float width = screen[0], height = screen[1];
            ShowScene scene = new ShowScene();
            for (Weather weather : Weather.values()) {
                for (SunPosition sun : SUNS) {
                    for (int i = 0; i < MOMENTS.length; i++) {
                        float seconds = MOMENTS[i];
                        TimeOfYear year = WindTest.YEAR[i];
                        ShowFrame frame = new ShowFrame.Builder().pose(Pose.NEUTRAL).weather(weather).sun(sun).moon(MOON).timeOfYear(year).seconds(seconds)
                                .skyBodyMotion(SkyBodyMotion.of(1, 1)).shootingStar(0.5f).lightning(weather == Weather.STORM ? 1 : 0, 3).build();
                        Meter all = new Meter(width, height), house = new Meter(width, height);
                        scene.draw(all, frame, ShowSceneTest.STYLE, width, height);
                        new CasitaRenderer().draw(house, frame.pose(), ShowSceneTest.STYLE, ShowLayout.of(width, height).houseAt(frame.sway()), HouseLight.TOP_RIGHT);
                        int calls = all.calls - house.calls;
                        double cover = all.cover() - house.cover();
                        String where = weather + " with the sun at " + sun.elevation() + " after " + seconds + " s in " + year + " on " + width + "x" + height;
                        assert calls <= MOST_CALLS : where + ": " + calls + " calls";
                        if (weather == Weather.UNKNOWN) {
                            Meter others = new Meter(width, height);
                            new CloudBank().draw(others, Screen.of(width, height), seconds, WeatherLook.of(weather, sun), CloudsTest.light(weather, sun, 0, width, height));
                            new LoneLeaf().draw(others, Screen.of(width, height), seconds, year, 0xFFFFFFFF);
                            assert calls - others.calls <= MOST_CLEAR_CALLS && cover - others.cover() <= MOST_CLEAR_COVER : where + ": " + (calls - others.calls) + " calls, " + (cover - others.cover()) + " screens";
                        }
                        assert cover <= MOST_COVER : where + ": the translucent fills cover the screen " + cover + " times";
                        mostCover = Math.max(mostCover, cover);
                    }
                }
            }
        }
        return mostCover;
    }

    /** The usual screens, portrait ones included, whose tall skies hold the most rain. */
    static final float[][] USUAL_SCREENS = {{1280, 800}, {800, 1280}, {800, 480}, {480, 800}, {480, 480}, {1024, 600}, {600, 1024}, {1920, 1080}, {1080, 1920}, {1920, 1200}, {1200, 1920}, {2560, 1080}};

    /**
     * How many clouds, drops and stars show changes from moment to moment, so the calls are counted over many of them, and
     * over the most of a stormy night's, with lightning while all three sparks of a shooting star fly. Returns the most it found.
     */
    static int noMomentOfAnySkyTakesMoreCalls() {
        int most = 0;
        for (float[] screen : USUAL_SCREENS) {
            for (Weather weather : Weather.values()) {
                for (float elevation : new float[] {8, -3, -7, -20}) {
                    int moments = weather == Weather.STORM && elevation < -3 ? 1500 : 60;
                    most = Math.max(most, mostCalls(weather, SunPosition.setting(elevation), AUTUMN, 0, 5.31f, moments, screen[0], screen[1]));
                }
            }
        }
        return most;
    }

    /** With the stars out, each time the lone leaf is on its way in the weathers it flies in: a dandelion seed, which takes the most calls, and autumn's. Returns the most it found. */
    static int theLoneLeafAtNightFitsIn() {
        int most = 0;
        for (float[] screen : USUAL_SCREENS) {
            for (Weather weather : LoneLeafTest.CALM_AND_DRY) {
                for (TimeOfYear year : new TimeOfYear[] {WindTest.SUMMER, AUTUMN}) {
                    for (float elevation : new float[] {-7, -20}) most = Math.max(most, mostCalls(weather, SunPosition.setting(elevation), year, 5, 40, 60, screen[0], screen[1]));
                }
            }
        }
        return most;
    }

    /**
     * After a rain its water, and after snow its cap and flakes, are still there while the next weather is drawn in full: each giving way to each weather,
     * looked at again and again until all of it is gone, on nights when the stars are out too. Returns the most it found.
     */
    static int noChangeOfWeatherTakesMoreCalls() {
        int most = 0;
        for (float[] screen : new float[][] {{1280, 800}, {800, 1280}, {1920, 1080}, {1080, 1920}}) {
            for (Weather from : new Weather[] {Weather.SLEET, Weather.RAIN, Weather.POURING, Weather.STORM, Weather.SNOW, Weather.HAIL, Weather.FOG, Weather.WINDY}) {
                for (Weather to : Weather.values()) {
                    for (float elevation : new float[] {8, -7, -20}) most = Math.max(most, mostCallsAfter(from, to, SunPosition.setting(elevation), screen[0], screen[1]));
                }
            }
        }
        return most;
    }

    private static int mostCallsAfter(Weather from, Weather to, SunPosition sun, float width, float height) {
        int most = 0;
        for (int start = 0; start < 6; start++) {
            ShowAnimator animator = new ShowAnimator(new Random(start));
            animator.setProgram(new ShowProgram(EnumSet.noneOf(Act.class), 60_000));
            animator.setSun(sun);
            animator.setMoon(MOON);
            animator.setTimeOfYear(AUTUMN);
            animator.setWeather(from);
            Counter counter = new Counter();
            ShowScene scene = new ShowScene();
            long changes = 8000 + 777 * start;
            for (long ms = 0; ms < changes + 13_000; ms += 40) {
                if (ms >= changes) animator.setWeather(to);
                ShowFrame frame = animator.frameAt(ms);
                if (ms < changes || ms % 480 != 0) continue;
                counter.calls = 0;
                new CasitaRenderer().draw(counter.painter, frame.pose(), ShowSceneTest.STYLE, ShowLayout.of(width, height).houseAt(0), HouseLight.TOP_RIGHT);
                int house = counter.calls;
                scene.draw(counter.painter, frame, ShowSceneTest.STYLE, width, height);
                int calls = counter.calls - 2 * house;
                assert calls <= MOST_CALLS : (ms - changes) + " ms after " + from + " turned to " + to + " on " + width + "x" + height + ": " + calls + " calls";
                most = Math.max(most, calls);
            }
        }
        return most;
    }

    /** Counts every call of a painter, a default one as one. */
    private static final class Counter {
        int calls;
        final Painter painter = (Painter) Proxy.newProxyInstance(Painter.class.getClassLoader(), new Class<?>[] {Painter.class}, (proxy, method, args) -> {
            calls++;
            return null;
        });
    }

    /** The most calls {@code weather} takes at {@code moments} moments in {@code year}, {@code every} so many seconds {@code from} one on. */
    private static int mostCalls(Weather weather, SunPosition sun, TimeOfYear year, float from, float every, int moments, float width, float height) {
        Counter counter = new Counter();
        new CasitaRenderer().draw(counter.painter, Pose.NEUTRAL, ShowSceneTest.STYLE, ShowLayout.of(width, height).houseAt(0), HouseLight.TOP_RIGHT);
        int house = counter.calls, most = 0;
        ShowScene scene = new ShowScene();
        for (int i = 0; i < moments; i++) {
            float seconds = from + every * i;
            counter.calls = -house;
            scene.draw(counter.painter, new ShowFrame.Builder().pose(Pose.NEUTRAL).weather(weather).sun(sun).moon(MOON).timeOfYear(year).seconds(seconds).skyBodyMotion(SkyBodyMotion.of(1, 1))
                    .shootingStar(0.55f).lightning(weather == Weather.STORM ? 1 : 0, i).build(), ShowSceneTest.STYLE, width, height);
            assert counter.calls <= MOST_CALLS : weather + " with the sun at " + sun.elevation() + " after " + seconds + " s on " + width + "x" + height + ": " + counter.calls + " calls";
            most = Math.max(most, counter.calls);
        }
        return most;
    }
}
