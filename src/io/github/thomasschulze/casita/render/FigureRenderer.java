// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Pose;

/**
 * Draws the little house in a {@link Pose} with any {@link Painter}: flat, as {@link CasitaRenderer} does, or solid,
 * as {@link SolidCasitaRenderer} does. The caller picks one and may pick the other from one frame to the next; the
 * drawing itself never reads settings. An implementation may reuse its own buffers from one call to the next, so one instance may serve several views drawn
 * one after another, never two at once. Main thread only.
 */
public interface FigureRenderer {
    /**
     * Draws the house with its middle at {@code centerX}, {@code centerY} and {@code houseWidth} wide, leaving out the
     * room the figure's accents need. The pose's lean, squash and stretch turn around the middle of the floor, so the
     * house stays planted while it moves.
     */
    void draw(Painter painter, Pose pose, CasitaStyle style, float centerX, float centerY, float houseWidth);

    /** Draws the house where {@code fit} places it, such as {@code FigureFit.within(0, 0, width, height, FigureFit.FULL_SCREEN_PADDING)}. */
    default void draw(Painter painter, Pose pose, CasitaStyle style, FigureFit fit) {
        draw(painter, pose, style, fit.centerX(), fit.centerY(), fit.houseWidth());
    }
}
