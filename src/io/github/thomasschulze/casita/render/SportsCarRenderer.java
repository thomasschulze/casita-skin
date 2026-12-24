// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.SportsCar;
import io.github.thomasschulze.casita.animation.TireSmoke;

/**
 * Draws Pixelguy's {@link SportsCar} upright on the house's resting floor line, in his cells and on his grid, moved a
 * whole cell at a time: the smoke that billows up behind it, a wheel at each axle, the body over them, him at its window, and
 * the low smoke before its rear tire. Reused from frame to frame on the main thread.
 */
final class SportsCarRenderer {
    /** The frames, read on first use. */
    private static final class Frames {
        static final PixelLayers CAR = new PixelLayers(SportsCarFrames.PALETTE, SportsCarFrames.RECTANGLES);
        static final PixelLayers SMOKE = new PixelLayers(TireSmokeFrames.PALETTE, TireSmokeFrames.RECTANGLES);
    }

    private final SportsCarDriver driver = new SportsCarDriver();

    /** Draws {@code car} beside the house that {@code fit} places, in {@code light}. */
    void draw(Painter painter, SportsCar car, FigureFit fit, PropLight light) {
        float cell = PixelguyGrid.cell(fit);
        if (!(cell > 0)) return;
        float floor = PixelguyGrid.floor(fit);
        int column = PixelguyGrid.column(fit, car.x()) - SportsCarFrames.MIDDLE_COLUMN;
        float top = floor - (SportsCarFrames.FLOOR_ROW + 1) * cell;
        int[] lit = Frames.CAR.lit(light), litSmoke = car.smoke().showing() ? Frames.SMOKE.lit(light) : null;
        drawSmoke(painter, car.smoke(), 0, fit, floor, cell, litSmoke);
        Frames.CAR.paint(painter, wheel(car, car.rearSpins()), (column + SportsCarFrames.REAR_AXLE) * cell, top, cell, lit);
        Frames.CAR.paint(painter, wheel(car, car.frontSpins()), (column + SportsCarFrames.FRONT_AXLE) * cell, top, cell, lit);
        float bodyTop = top + (car.shakenDown() ? cell : 0);
        Frames.CAR.paint(painter, body(car), column * cell, bodyTop, cell, lit);
        driver.paint(painter, body(car), view(car), car.face(), car.hair(), column * cell, bodyTop, cell, light);
        drawSmoke(painter, car.smoke(), TireSmokeFrames.COUNT, fit, floor, cell, litSmoke);
    }

    /** Draws the smoke behind the car or, from the frame {@code first} on, before it, if there is any left. */
    private static void drawSmoke(Painter painter, TireSmoke smoke, int first, FigureFit fit, float floor, float cell, int[] lit) {
        long frame = smoke.showing() ? smoke.millis() / TireSmokeFrames.FRAME_MS : TireSmokeFrames.COUNT;
        if (frame >= TireSmokeFrames.COUNT) return;
        int column = PixelguyGrid.column(fit, smoke.carX()) + SportsCarFrames.REAR_AXLE - TireSmokeFrames.TIRE_COLUMN;
        Frames.SMOKE.paint(painter, first + (int) frame, column * cell, floor - (TireSmokeFrames.FLOOR_ROW + 1) * cell, cell, lit);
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
