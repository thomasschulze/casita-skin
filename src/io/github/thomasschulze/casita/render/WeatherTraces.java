// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.ShowFrame;

/**
 * What one kind of weather leaves in the scene: what lands, clings, runs down or lies on the house, on the pixel sprites
 * before it and on the glass before it all. {@link ShowScene} asks for each right after it has drawn the thing itself. An
 * implementation reads how much there is from its own value in the frame, such as {@link ShowFrame#wetness()}, not from
 * the weather alone, as what a weather leaves outlasts it. Together all of them share the calls that {@code SkyBudgetTest}
 * allows a frame. {@link RainTraces} is one, and {@link AllTraces} holds them all.
 */
interface WeatherTraces {
    /** Gets ready for {@code frame} under {@code sky}. False if it leaves nothing there: then nothing else is asked of it in this frame. */
    boolean prepare(ShowFrame frame, SteppedSky sky);

    /** Draws what is on the house, whose {@code house} surface is as it was just drawn. */
    void onHouse(Painter painter, ShowFrame frame, HouseSurface house);

    /** Draws what is on the rope that hangs over the house {@code fit} places: most kinds leave nothing on it, as it swings. */
    default void onRope(Painter painter, ShowFrame frame, FigureFit fit) {}

    /** Draws what is on a sprite that shows, one of {@link SpriteSurface.Kind}. {@link AllTraces} asks for none on Pixelguy while his open parachute is above him: no weather reaches him there. */
    void onSprite(Painter painter, ShowFrame frame, SpriteSurface sprite);

    /** Draws what has let go of a sprite that is {@link SpriteSurface#gone gone} and still falls, if anything does, and ends what was still on its way to it. */
    default void offSprite(Painter painter, ShowFrame frame, SpriteSurface sprite) {}

    /** Draws what is on the glass of {@code screen}, before all else, clear of the face of the house that {@code fit} places at rest. */
    void onGlass(Painter painter, ShowFrame frame, Screen screen, FigureFit fit);
}
