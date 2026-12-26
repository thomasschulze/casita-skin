// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.ShowFrame;
import io.github.thomasschulze.casita.animation.SnowCover;

/**
 * What snow leaves: a cap on Casita's roof that slides off it, patches on the pixel sprites, and flakes that melt on the
 * glass. In sleet it is slush, beside what the rain in it leaves ({@link RainTraces}). It follows the {@link SnowCover}, so
 * it gathers as it snows and goes after it; only the flakes that settle stop with the snowfall. Main thread only.
 */
final class SnowTraces implements WeatherTraces {
    private final SnowLook look = new SnowLook();
    private final WaterLook water = new WaterLook();
    private final SnowOnHouse house = new SnowOnHouse();
    private final SnowOnSprites sprites = new SnowOnSprites();
    private final SnowOnGlass glass = new SnowOnGlass();
    private boolean falling;

    @Override public boolean prepare(ShowFrame frame, SteppedSky sky) {
        if (!frame.snowCover().showing()) return false;
        falling = sky.look().snow;
        look.update(sky);
        water.update(sky, frame.lightningFlash());
        return true;
    }

    @Override public void onHouse(Painter painter, ShowFrame frame, HouseSurface surface) { house.draw(painter, surface, frame.seconds(), frame.snowCover(), falling, look); }

    @Override public void onSprite(Painter painter, ShowFrame frame, SpriteSurface sprite) {
        // As a parachute falls in, it sheds what lay on it.
        if (sprite.kind() == SpriteSurface.Kind.PARACHUTE && !frame.parachute().sheltering()) return;
        SnowCover snow = frame.snowCover();
        float share = snow.amount() * (sprite.kind() == SpriteSurface.Kind.PIXELGUY ? snow.onPixelguy() : sprite.carries());
        if (share > 0) sprites.draw(painter, sprite, frame.seconds(), share, snow.slushShare(), falling, look);
    }

    @Override public void offSprite(Painter painter, ShowFrame frame, SpriteSurface sprite) { sprites.miss(sprite, frame.seconds()); }

    @Override public void onGlass(Painter painter, ShowFrame frame, Screen screen, FigureFit fit) { glass.draw(painter, screen, fit, frame.seconds(), frame.snowCover(), look, water); }
}
