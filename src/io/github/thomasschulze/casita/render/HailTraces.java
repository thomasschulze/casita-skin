// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.ShowFrame;

/**
 * What hail leaves: stones that hop off the house, off the pixel sprites and off the glass. Each is thrown while it hails
 * ({@link ShowFrame#hailing}) and ends its fall also after that. None stays lying. Main thread only.
 */
final class HailTraces implements WeatherTraces {
    /** The longest a stone takes from its throw to its end, in seconds: one on the roof. */
    static final float LASTS_S = HailOnHouse.LASTS_S;

    private final HailLook look = new HailLook();
    private final HailOnHouse house = new HailOnHouse();
    private final HailOnSprites sprites = new HailOnSprites();
    private final HailOnGlass glass = new HailOnGlass();
    private SteppedSky sky;

    @Override public boolean prepare(ShowFrame frame, SteppedSky sky) {
        this.sky = sky;
        return frame.hailing().leaves(frame.seconds(), LASTS_S);
    }

    @Override public void onHouse(Painter painter, ShowFrame frame, HouseSurface surface) {
        look.update(sky, surface.px(0), surface.py(0));
        house.draw(painter, surface, frame.seconds(), frame.hailing(), look);
    }

    @Override public void onSprite(Painter painter, ShowFrame frame, SpriteSurface sprite) {
        // One that falls in gives way under them.
        boolean hit = sprite.kind() != SpriteSurface.Kind.PARACHUTE || frame.parachute().sheltering();
        sprites.draw(painter, sprite, hit, frame.seconds(), frame.hailing(), look);
    }

    @Override public void offSprite(Painter painter, ShowFrame frame, SpriteSurface sprite) { sprites.draw(painter, sprite, false, frame.seconds(), frame.hailing(), look); }

    @Override public void onGlass(Painter painter, ShowFrame frame, Screen screen, FigureFit fit) {
        look.update(sky, screen.width / 2, screen.height / 2);
        glass.draw(painter, screen, fit, frame.seconds(), frame.hailing(), look);
    }
}
