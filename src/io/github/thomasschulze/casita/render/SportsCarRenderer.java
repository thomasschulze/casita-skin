// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.SportsCar;
import io.github.thomasschulze.casita.animation.TireSmoke;

/**
 * Draws Pixelguy's {@link SportsCar} upright on the house's resting floor line, in his cells and on his grid, moved a
 * whole cell at a time: the smoke that billows up behind it, a wheel at each axle, the body over them, him at its window, and
 * the low smoke before its rear tire. A low sun gilds the car, him in it, as one thing and the smoke as another. Reused
 * from frame to frame on the main thread.
 */
final class SportsCarRenderer {
    /** The canvas row the car's middle lies in, and how many cells the way across the light is laid out for: shorter than the car, so its nose and tail take the full of it, and higher, so it runs mostly along the car. */
    private static final float MIDDLE_ROW = 32, HALF_LENGTH = 80, HALF_HEIGHT = 60;
    /** The middle of his head on the canvas. */
    private static final float HEAD_COLUMN = 106, HEAD_ROW = 18;
    /** The middle of the smoke at its fullest on its canvas, and how many cells it reaches from there. */
    private static final float SMOKE_COLUMN = 70, SMOKE_ROW = 60, SMOKE_HALF_WIDTH = 58, SMOKE_HALF_HEIGHT = 36;

    /** The frames, read on first use. */
    private static final class Frames {
        static final PixelLayers CAR = new PixelLayers(SportsCarFrames.PALETTE, SportsCarFrames.RECTANGLES);
        static final PixelLayers SMOKE = new PixelLayers(TireSmokeFrames.PALETTE, TireSmokeFrames.RECTANGLES);
    }

    /** The body's cells in each of its frames, found the first time a frame is drawn; he, the wheels and the smoke do not count. */
    private final int[][] bodies = new int[SportsCarFrames.ROLLING][];
    private final SportsCarDriver driver = new SportsCarDriver();
    private final SpriteSurface surface = new SpriteSurface(SpriteSurface.Kind.SPORTS_CAR);

    /** The car's body as {@link #draw} last drew it, for the weather to land on. Good until the next frame. */
    SpriteSurface surface() { return surface; }

    /** Draws {@code car} beside the house that {@code fit} places, in {@code light}. */
    void draw(Painter painter, SportsCar car, FigureFit fit, PropLight light) {
        surface.clear();
        float cell = PixelguyGrid.cell(fit);
        if (!(cell > 0)) return;
        float floor = PixelguyGrid.floor(fit);
        int column = PixelguyGrid.column(fit, car.x()) - SportsCarFrames.MIDDLE_COLUMN;
        float top = floor - (SportsCarFrames.FLOOR_ROW + 1) * cell;
        LayerColors colors = Frames.CAR.colors(light, SportsCarFrames.MIDDLE_COLUMN, MIDDLE_ROW, HALF_LENGTH, HALF_HEIGHT);
        LayerColors ofSmoke = car.smoke().showing() ? Frames.SMOKE.colors(light, SMOKE_COLUMN, SMOKE_ROW, SMOKE_HALF_WIDTH, SMOKE_HALF_HEIGHT) : null;
        drawSmoke(painter, car.smoke(), 0, fit, floor, cell, ofSmoke);
        drawWheel(painter, wheel(car, car.rearSpins()), SportsCarFrames.REAR_AXLE, column, top, cell, colors);
        drawWheel(painter, wheel(car, car.frontSpins()), SportsCarFrames.FRONT_AXLE, column, top, cell, colors);
        int body = body(car), columns = 2 * SportsCarFrames.MIDDLE_COLUMN + 1, rows = SportsCarFrames.FLOOR_ROW + 1;
        float bodyTop = top + (car.shakenDown() ? cell : 0);
        Frames.CAR.paint(painter, body, column * cell, bodyTop, cell, colors);
        driver.paint(painter, body, view(car), car.face(), car.hair(), column * cell, bodyTop, cell, light, colors.shareAt(HEAD_COLUMN, HEAD_ROW));
        if (bodies[body] == null) bodies[body] = Frames.CAR.cells(body, columns, rows);
        surface.place(bodies[body], columns, rows, column * cell, bodyTop, cell);
        surface.on(floor);
        drawSmoke(painter, car.smoke(), TireSmokeFrames.COUNT, fit, floor, cell, ofSmoke);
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

    /** The frame of the body, pitched to the nearest cell. */
    static int body(SportsCar car) { return SportsCarFrames.LEVEL + Math.round(car.pitch()); }

    /** The view of his head as he turns it from the road to us. */
    static int view(SportsCar car) {
        return car.turnedToUs() > 0.75f ? SportsCarDriver.FRONT : car.turnedToUs() > 0.25f ? SportsCarDriver.QUARTER : SportsCarDriver.SIDE;
    }

    /** The frame of a wheel: spinning, or rolled as far as the car has gone, its holes coming round every fifth of a turn. */
    static int wheel(SportsCar car, boolean spins) {
        if (spins) return SportsCarFrames.SPINNING + (int) (car.spin() % SportsCarFrames.SPINS);
        float turns = car.x() * PixelguyGrid.cells(1) / SportsCarFrames.AROUND_WHEEL;
        return SportsCarFrames.ROLLING + Math.floorMod((int) Math.floor(turns * 5 * SportsCarFrames.ROLLS), SportsCarFrames.ROLLS);
    }
}
