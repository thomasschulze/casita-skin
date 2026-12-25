// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.ShowFrame;

/**
 * What the fog leaves: mist on the glass, and dew on the house and on the pixel sprites. All of it follows {@link
 * ShowFrame#mist}, so it comes with the fog and goes after it. Main thread only.
 */
final class FogTraces implements WeatherTraces {
    private final WaterLook look = new WaterLook();
    private final DewOnHouse house = new DewOnHouse();
    private final DewOnSprites sprites = new DewOnSprites();
    private final MistOnGlass glass = new MistOnGlass();
    private SteppedSky sky;

    @Override public boolean prepare(ShowFrame frame, SteppedSky sky) {
        if (!(frame.mist() > 0)) return false;
        this.sky = sky;
        look.update(sky, frame.lightningFlash());
        return true;
    }

    @Override public void onHouse(Painter painter, ShowFrame frame, HouseSurface surface) { house.draw(painter, surface, frame.seconds(), frame.mist(), look); }

    /** It dries as he climbs it. */
    @Override public void onRope(Painter painter, ShowFrame frame, FigureFit fit) {}

    @Override public void onSprite(Painter painter, ShowFrame frame, SpriteSurface sprite) { sprites.draw(painter, sprite, frame.seconds(), frame.mist(), look); }

    @Override public void onGlass(Painter painter, ShowFrame frame, Screen screen, FigureFit fit) { glass.draw(painter, screen, fit, frame.seconds(), frame.mist(), sky, look); }
}
