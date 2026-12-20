// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

/**
 * Fills the house's body in a {@link HouseLight}: its color, already tinted by the light (see {@link LightTint#lit}),
 * shaded across the whole body (see {@link Shading}) along the light's direction in the body, in whole degrees, so
 * what is drawn for a direction can be made once and kept. Main thread only.
 */
final class SoftLight {
    private final Shading shading = new Shading();

    /**
     * Fills the body {@code frame}, already entered (see {@link BodyFrame#enter}), showing {@code body} in the light and
     * lit by {@code light}.
     */
    void fill(Painter painter, BodyFrame frame, int body, HouseLight light) {
        HouseShape shape = frame.shape();
        int degrees = degreesInBody(frame, light);
        if (degrees < 0) {
            painter.fillOutline(shape.outline(), body);
            return;
        }
        shading.fill(painter, degrees, body, light, shape);
    }

    /**
     * The light's direction in the body {@code frame}, in whole degrees from 0 to 359 (0 is right, 90 down), or -1 if
     * the body is squeezed flat (see {@link BodyFrame#angleInBody}).
     */
    static int degreesInBody(BodyFrame frame, HouseLight light) {
        double radians = frame.angleInBody(light.towardX(), light.towardY());
        if (Double.isNaN(radians)) return -1;
        return (int) Math.floorMod(Math.round(Math.toDegrees(radians)), 360L);
    }
}
