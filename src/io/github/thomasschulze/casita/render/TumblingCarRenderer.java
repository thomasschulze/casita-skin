// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.CarCrash;

/**
 * Draws the wreck of the {@link SportsCarRenderer sports car} in the air, turned to one of twelve ways: level and drawn
 * anew at 30 degrees either way, and those three turned on by quarters, so its cells always lie on the grid. A low sun gilds
 * it as it stands to the light at each of them.
 */
final class TumblingCarRenderer {
    private static final int[] AXLES = {SportsCarFrames.REAR_AXLE, SportsCarFrames.FRONT_AXLE};
    private static final int STEP_DEGREES = 30;
    /** The canvas row of the level car under the point it turns about. */
    private static final int MIDDLE_ROW = SportsCarFrames.FLOOR_ROW + 1 - SportsCarFrames.TURNS_ABOUT;

    private TumblingCarRenderer() {}

    /** Draws the wreck from the {@code frames} of the car, its middle at {@code x} and, were it level and not raised, its wheels on the {@code floor}, in the colors {@code ofCar}, worked out in {@code light}. */
    static void draw(Painter painter, PixelLayers frames, CarCrash crash, float x, float floor, float cell, PropLight light, LayerColors ofCar) {
        float y = floor - (SportsCarFrames.TURNS_ABOUT + PixelguyGrid.cells(crash.lift())) * cell;
        LayerColors colors = turned(ofCar, light, crash.twelfths());
        // The nearest quarter turn, and what is left to it: none or 30 degrees either way.
        int quarters = (crash.twelfths() + 1) / 3, left = crash.twelfths() - 3 * quarters;
        if (left == 0) {
            for (int axle : AXLES) frames.paintTurned(painter, SportsCarFrames.ROLLING, quarters, SportsCarFrames.MIDDLE_COLUMN - axle, MIDDLE_ROW, x, y, cell, colors);
            frames.paintTurned(painter, SportsCarFrames.WRECK, quarters, SportsCarFrames.MIDDLE_COLUMN, MIDDLE_ROW, x, y, cell, colors);
            return;
        }
        int upper = left > 0 ? SportsCarFrames.NOSE_UP : SportsCarFrames.NOSE_DOWN;
        frames.paintTurned(painter, upper, quarters, SportsCarFrames.MIDDLE_COLUMN, SportsCarFrames.HALF_ROWS, x, y, cell, colors);
        frames.paintTurned(painter, upper + 1, quarters, SportsCarFrames.MIDDLE_COLUMN, 0, x, y, cell, colors);
    }

    /** The car's colors, the light laid across its length and its height as across the standing car's, from where it falls on the turned one. */
    private static LayerColors turned(LayerColors ofCar, PropLight light, int twelfths) {
        int degrees = STEP_DEGREES * twelfths;
        return ofCar.laid(light.onTurned(-degrees), 0, SportsCarRenderer.MIDDLE_ROW - MIDDLE_ROW, SportsCarRenderer.HALF_LENGTH, SportsCarRenderer.HALF_HEIGHT).turned(degrees);
    }
}
