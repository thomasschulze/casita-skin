// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.CarCrash;
import io.github.thomasschulze.casita.animation.CarCrash.Driver;
import io.github.thomasschulze.casita.animation.SportsCar;
import io.github.thomasschulze.casita.animation.TireSmoke;
import java.util.IdentityHashMap;
import java.util.Map;

/**
 * Draws Pixelguy's {@link SportsCar} upright on the house's resting floor line, in his cells and on his grid, moved a
 * whole cell at a time: the smoke that billows up behind it, a wheel at each axle, the body over them, him at its window, and
 * the low smoke before its rear tire. A low sun gilds the car, him in it, as one thing and the smoke as another. In the crash
 * test it draws either car as its {@link CarCrash} says: the orange one mirrored and in
 * its own paint, the dummy at the window or nobody, the wreck, in the air by {@link TumblingCarRenderer}, and its {@link
 * BrokenGlass}. What lies beside the screen is not painted; the glass never lies there. Reused from frame to frame on the main thread.
 */
final class SportsCarRenderer {
    /** The canvas row the car's middle lies in, and how many cells the way across the light is laid out for: shorter than the car, so its nose and tail take the full of it, and higher, so it runs mostly along the car. */
    static final float MIDDLE_ROW = 32, HALF_LENGTH = 80, HALF_HEIGHT = 60;
    /** The middle of his head on the canvas. */
    private static final float HEAD_COLUMN = 106, HEAD_ROW = 18;
    /** The middle of the smoke at its fullest on its canvas, and how many cells it reaches from there. */
    private static final float SMOKE_COLUMN = 70, SMOKE_ROW = 60, SMOKE_HALF_WIDTH = 58, SMOKE_HALF_HEIGHT = 36;

    /** The car's frames, on first use. */
    private static final class Frames {
        static final PixelLayers CAR = new PixelLayers(SportsCarFrames.PALETTE, SportsCarFrames.RECTANGLES);
    }

    /** The smoke's, which the crash test does without. */
    private static final class Smoke {
        static final PixelLayers FRAMES = new PixelLayers(TireSmokeFrames.PALETTE, TireSmokeFrames.RECTANGLES);
    }

    private final SpriteSurface surface;
    /** Whoever is at the window, once somebody is. */
    private SportsCarDriver driver;
    /** The colors of each of the car's palettes that was asked for in the light {@link #coloredIn}. */
    private final Map<int[], LayerColors> colors = new IdentityHashMap<>();
    private PropLight coloredIn;

    /** Draws the car whose surface is of that {@code kind}. */
    SportsCarRenderer(SpriteSurface.Kind kind) { surface = new SpriteSurface(kind); }

    /** The car's body as {@link #draw} last drew it, for the weather to land on; he, the wheels and the smoke do not count. Good until the next frame. */
    SpriteSurface surface() { return surface; }

    /** Draws {@code car} beside the house that {@code fit} places, in {@code light}, as far as it is within the {@code edges} of the screen. */
    void draw(Painter painter, SportsCar car, FigureFit fit, PropLight light, Edges edges) {
        surface.clear();
        float cell = PixelguyGrid.cell(fit);
        if (!(cell > 0)) return;
        CarCrash crash = car.crash();
        float floor = PixelguyGrid.floor(fit);
        int middle = PixelguyGrid.column(fit, car.x()), column = middle - SportsCarFrames.MIDDLE_COLUMN;
        if (crash.isInTheAir()) {
            TumblingCarRenderer.draw(painter, Frames.CAR, crash, middle * cell, floor, cell, light, colors(SportsCarFrames.PALETTE, light, edges));
            BrokenGlass.draw(painter, crash, fit, light);
            // Nothing lands on it there, but what has let go of it falls on.
            surface.leave(column * cell, floor - (SportsCarFrames.FLOOR_ROW + 1) * cell, cell);
            surface.on(floor);
            return;
        }
        float top = floor - (SportsCarFrames.FLOOR_ROW + 1 + PixelguyGrid.cells(crash.lift())) * cell;
        if (crash.isOrange()) {
            drawOrange(painter, wheel(car, true), middle * cell, top, cell, colors(SportsCarFrames.ORANGE, light, edges));
            place(SportsCarFrames.DARK, true, column * cell, top, cell, floor);
            return;
        }
        float bodyTop = top + (car.shakenDown() ? cell : 0);
        LayerColors ofCar = colors(SportsCarFrames.PALETTE, light, edges);
        LayerColors ofSmoke = car.smoke().showing() ? Smoke.FRAMES.colors(light, SMOKE_COLUMN, SMOKE_ROW, SMOKE_HALF_WIDTH, SMOKE_HALF_HEIGHT).within(edges) : null;
        drawSmoke(painter, car.smoke(), 0, fit, floor, cell, ofSmoke);
        drawWheel(painter, wheel(car, car.rearSpins()), SportsCarFrames.REAR_AXLE, column, top, cell, ofCar);
        drawWheel(painter, wheel(car, car.frontSpins()), SportsCarFrames.FRONT_AXLE, column, top, cell, ofCar);
        int body = body(car);
        Frames.CAR.paint(painter, body, column * cell, bodyTop, cell, crash.driver() == Driver.DUMMY ? colors(SportsCarFrames.DUMMYS, light, edges) : ofCar);
        if (crash.driver() != Driver.NOBODY) {
            if (driver == null) driver = new SportsCarDriver();
            // The wreck's window is the level car's.
            driver.paint(painter, crash.isWrecked() ? SportsCarFrames.LEVEL : body, view(car), crash.risen(), car.face(), car.hair(),
                    column * cell, bodyTop, cell, light, ofCar.shareAt(HEAD_COLUMN, HEAD_ROW), edges);
        }
        BrokenGlass.draw(painter, crash, fit, light);
        place(body, false, column * cell, bodyTop, cell, floor);
        surface.carry(crash.carries());
        drawSmoke(painter, car.smoke(), TireSmokeFrames.COUNT, fit, floor, cell, ofSmoke);
    }

    /** The car's colors from {@code palette} in {@code light}, worked out anew only for another light. */
    private LayerColors colors(int[] palette, PropLight light, Edges edges) {
        if (light != coloredIn) colors.clear();
        coloredIn = light;
        LayerColors known = colors.get(palette);
        if (known == null) {
            known = LayerColors.of(palette, light, SportsCarFrames.MIDDLE_COLUMN, MIDDLE_ROW, HALF_LENGTH, HALF_HEIGHT);
            colors.put(palette, known);
        }
        return known.within(edges);
    }

    /** Draws the orange car, its middle at {@code x} on the screen: the same one mirrored, in its own paint. It never brakes, so both its wheels show the spinning frame {@code wheel}, and its engine never shakes it. */
    private static void drawOrange(Painter painter, int wheel, float x, float top, float cell, LayerColors colors) {
        // Its cells are counted from its middle, and forward is to the left.
        LayerColors fromMiddle = colors.forPartAt(SportsCarFrames.MIDDLE_COLUMN);
        Frames.CAR.paintMirrored(painter, wheel, SportsCarFrames.MIDDLE_COLUMN - SportsCarFrames.REAR_AXLE, x, top, cell, fromMiddle);
        Frames.CAR.paintMirrored(painter, wheel, SportsCarFrames.MIDDLE_COLUMN - SportsCarFrames.FRONT_AXLE, x, top, cell, fromMiddle);
        Frames.CAR.paintMirrored(painter, SportsCarFrames.DARK, SportsCarFrames.MIDDLE_COLUMN, x, top, cell, fromMiddle);
    }

    /** Gives the weather the frame of the body, its canvas's top left corner there on the screen. */
    private void place(int body, boolean mirrored, float left, float top, float cell, float floor) {
        surface.place(Frames.CAR, body, mirrored, SportsCarFrames.WIDTH, SportsCarFrames.FLOOR_ROW + 1, left, top, cell);
        surface.on(floor);
    }

    private static void drawWheel(Painter painter, int frame, int axle, int column, float top, float cell, LayerColors colors) {
        Frames.CAR.paint(painter, frame, (column + axle) * cell, top, cell, colors.forPartAt(axle));
    }

    /** Draws the smoke behind the car or, from the frame {@code first} on, before it, if there is any left. */
    private static void drawSmoke(Painter painter, TireSmoke smoke, int first, FigureFit fit, float floor, float cell, LayerColors colors) {
        long frame = smoke.showing() ? smoke.millis() / TireSmokeFrames.FRAME_MS : TireSmokeFrames.COUNT;
        if (frame >= TireSmokeFrames.COUNT) return;
        int column = PixelguyGrid.column(fit, smoke.carX()) + SportsCarFrames.REAR_AXLE - TireSmokeFrames.TIRE_COLUMN;
        Smoke.FRAMES.paint(painter, first + (int) frame, column * cell, floor - (TireSmokeFrames.FLOOR_ROW + 1) * cell, cell, colors);
    }

    /** The frame of the yellow car's body: pitched to the nearest cell, but always level as a wreck. */
    static int body(SportsCar car) {
        return car.crash().isWrecked() ? SportsCarFrames.WRECK : SportsCarFrames.LEVEL + Math.round(car.pitch());
    }

    /** The view of his head as he turns it from the road to us; the dummy's never turns. */
    static int view(SportsCar car) {
        if (car.crash().driver() == Driver.DUMMY) return SportsCarDriver.DUMMY;
        return car.turnedToUs() > 0.75f ? SportsCarDriver.FRONT : car.turnedToUs() > 0.25f ? SportsCarDriver.QUARTER : SportsCarDriver.SIDE;
    }

    /** The frame of a wheel: spinning, or rolled as far as the car has gone, its holes coming round every fifth of a turn. */
    static int wheel(SportsCar car, boolean spins) {
        if (spins) return SportsCarFrames.SPINNING + (int) (car.spin() % SportsCarFrames.SPINS);
        float turns = car.x() * PixelguyGrid.cells(1) / SportsCarFrames.AROUND_WHEEL;
        return SportsCarFrames.ROLLING + Math.floorMod((int) Math.floor(turns * 5 * SportsCarFrames.ROLLS), SportsCarFrames.ROLLS);
    }
}
