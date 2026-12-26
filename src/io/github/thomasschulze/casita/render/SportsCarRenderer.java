// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.CarCrash.Driver;
import io.github.thomasschulze.casita.animation.SportsCar;
import io.github.thomasschulze.casita.animation.TireSmoke;

/**
 * Draws Pixelguy's {@link SportsCar} upright on the house's resting floor line, in his cells and on his grid, moved a
 * whole cell at a time: the smoke that billows up behind it, a wheel at each axle, the body over them, him at its window, and
 * the low smoke before its rear tire. A low sun gilds the car, him in it, as one thing and the smoke as another. In the crash
 * test it draws either car as its {@link io.github.thomasschulze.casita.animation.CarCrash} says: the orange one mirrored and in
 * its own paint, the dummy at the window or nobody, the wreck, in the air by {@link TumblingCarRenderer}, and its {@link
 * BrokenGlass}. Reused from frame to frame on the main thread.
 */
final class SportsCarRenderer {
    /** The canvas row the car's middle lies in, and how many cells the way across the light is laid out for: shorter than the car, so its nose and tail take the full of it, and higher, so it runs mostly along the car. */
    static final float MIDDLE_ROW = 32, HALF_LENGTH = 80, HALF_HEIGHT = 60;
    /** The middle of his head on the canvas. */
    private static final float HEAD_COLUMN = 106, HEAD_ROW = 18;
    /** The middle of the smoke at its fullest on its canvas, and how many cells it reaches from there. */
    private static final float SMOKE_COLUMN = 70, SMOKE_ROW = 60, SMOKE_HALF_WIDTH = 58, SMOKE_HALF_HEIGHT = 36;

    /** The frames, read on first use. */
    private static final class Frames {
        static final PixelLayers CAR = new PixelLayers(SportsCarFrames.PALETTE, SportsCarFrames.RECTANGLES);
        static final PixelLayers SMOKE = new PixelLayers(TireSmokeFrames.PALETTE, TireSmokeFrames.RECTANGLES);
    }

    private final SportsCarDriver driver = new SportsCarDriver();
    private final SpriteSurface surface;

    /** Draws the car whose surface is of that {@code kind}. */
    SportsCarRenderer(SpriteSurface.Kind kind) { surface = new SpriteSurface(kind); }

    /** The car's body as {@link #draw} last drew it, for the weather to land on; he, the wheels and the smoke do not count. Good until the next frame. */
    SpriteSurface surface() { return surface; }

    /** Draws {@code car} beside the house that {@code fit} places, in {@code light}. */
    void draw(Painter painter, SportsCar car, FigureFit fit, PropLight light) {
        surface.clear();
        float cell = PixelguyGrid.cell(fit);
        if (!(cell > 0)) return;
        float floor = PixelguyGrid.floor(fit);
        int column = PixelguyGrid.column(fit, car.x()) - SportsCarFrames.MIDDLE_COLUMN;
        if (car.crash().isInTheAir()) {
            TumblingCarRenderer.draw(painter, Frames.CAR, car.crash(), (column + SportsCarFrames.MIDDLE_COLUMN) * cell, floor, cell, light);
            BrokenGlass.draw(painter, car.crash(), fit, light);
            return;
        }
        float top = floor - (SportsCarFrames.FLOOR_ROW + 1 + PixelguyGrid.cells(car.crash().lift())) * cell, bodyTop = top + (car.shakenDown() ? cell : 0);
        if (car.crash().isOrange()) {
            drawOrange(painter, car, (column + SportsCarFrames.MIDDLE_COLUMN) * cell, top, bodyTop, cell, light);
            place(body(car), true, column * cell, bodyTop, cell, floor);
            return;
        }
        LayerColors colors = Frames.CAR.colors(light, SportsCarFrames.MIDDLE_COLUMN, MIDDLE_ROW, HALF_LENGTH, HALF_HEIGHT);
        LayerColors ofSmoke = car.smoke().showing() ? Frames.SMOKE.colors(light, SMOKE_COLUMN, SMOKE_ROW, SMOKE_HALF_WIDTH, SMOKE_HALF_HEIGHT) : null;
        drawSmoke(painter, car.smoke(), 0, fit, floor, cell, ofSmoke);
        drawWheel(painter, wheel(car, car.rearSpins()), SportsCarFrames.REAR_AXLE, column, top, cell, colors);
        drawWheel(painter, wheel(car, car.frontSpins()), SportsCarFrames.FRONT_AXLE, column, top, cell, colors);
        int body = body(car);
        boolean dummy = car.crash().driver() == Driver.DUMMY;
        LayerColors ofBody = dummy ? LayerColors.of(SportsCarFrames.DUMMYS, light, SportsCarFrames.MIDDLE_COLUMN, MIDDLE_ROW, HALF_LENGTH, HALF_HEIGHT) : colors;
        Frames.CAR.paint(painter, body, column * cell, bodyTop, cell, ofBody);
        if (car.crash().driver() != Driver.NOBODY) {
            // The wreck's window is the level car's.
            driver.paint(painter, car.crash().isWrecked() ? SportsCarFrames.LEVEL : body, view(car), car.crash().risen(), car.face(), car.hair(),
                    column * cell, bodyTop, cell, light, colors.shareAt(HEAD_COLUMN, HEAD_ROW));
        }
        BrokenGlass.draw(painter, car.crash(), fit, light);
        place(body, false, column * cell, bodyTop, cell, floor);
        drawSmoke(painter, car.smoke(), TireSmokeFrames.COUNT, fit, floor, cell, ofSmoke);
    }

    /** Draws the orange car, its middle at {@code x} on the screen: the same one mirrored, in its own paint. */
    private static void drawOrange(Painter painter, SportsCar car, float x, float top, float bodyTop, float cell, PropLight light) {
        LayerColors colors = LayerColors.of(SportsCarFrames.ORANGE, light, 0, MIDDLE_ROW, HALF_LENGTH, HALF_HEIGHT);
        // Forward is to the left.
        for (int axle : new int[] {SportsCarFrames.REAR_AXLE, SportsCarFrames.FRONT_AXLE}) {
            int frame = wheel(car, axle == SportsCarFrames.REAR_AXLE ? car.rearSpins() : car.frontSpins());
            Frames.CAR.paintMirrored(painter, frame, SportsCarFrames.MIDDLE_COLUMN - axle, 0, x, top, cell, colors);
        }
        Frames.CAR.paintMirrored(painter, body(car), SportsCarFrames.MIDDLE_COLUMN, 0, x, bodyTop, cell, colors);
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
        Frames.SMOKE.paint(painter, first + (int) frame, column * cell, floor - (TireSmokeFrames.FLOOR_ROW + 1) * cell, cell, colors);
    }

    /** The frame of the body: pitched to the nearest cell, but always level as the wreck's or the orange car's. */
    static int body(SportsCar car) {
        if (car.crash().isWrecked()) return SportsCarFrames.WRECK;
        return car.crash().isOrange() ? SportsCarFrames.DARK : SportsCarFrames.LEVEL + Math.round(car.pitch());
    }

    /** The view of his head as he turns it from the road to us; the dummy's never turns. */
    static int view(SportsCar car) {
        if (car.crash().driver() == Driver.DUMMY) return SportsCarDriver.DUMMY;
        return car.turnedToUs() > 0.75f ? SportsCarDriver.FRONT : car.turnedToUs() > 0.25f ? SportsCarDriver.QUARTER : SportsCarDriver.SIDE;
    }

    /** The frame of a wheel: spinning, or rolled as far as the car has gone, its holes coming round every fifth of a turn. */
    static int wheel(SportsCar car, boolean spins) {
        if (spins) return SportsCarFrames.SPINNING + (int) (car.spin() % SportsCarFrames.SPINS);
        float gone = car.crash().isOrange() ? -car.x() : car.x(), turns = gone * PixelguyGrid.cells(1) / SportsCarFrames.AROUND_WHEEL;
        return SportsCarFrames.ROLLING + Math.floorMod((int) Math.floor(turns * 5 * SportsCarFrames.ROLLS), SportsCarFrames.ROLLS);
    }
}
