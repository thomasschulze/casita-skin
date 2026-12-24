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

    /** None stays on a rope that swings. */
    @Override public void onRope(Painter painter, ShowFrame frame, FigureFit fit) {}

    @Override public void onSprite(Painter painter, ShowFrame frame, SpriteSurface sprite) {
        SnowCover snow = frame.snowCover();
        float share = snow.amount();
        switch (sprite.kind()) {
            case PIXELGUY:
                share *= snow.onPixelguy();
                break;
            case PARACHUTE:
                // As it falls in, it sheds what lay on it.
                if (!frame.parachute().sheltering()) return;
                break;
            default:
                break;
        }
        if (share > 0) sprites.draw(painter, sprite, frame.seconds(), share, snow, falling && !(sprite.kind() == SpriteSurface.Kind.PIXELGUY && frame.parachute().sheltering()), look);
    }

    @Override public void onGlass(Painter painter, ShowFrame frame, Screen screen, FigureFit fit) { glass.draw(painter, screen, fit, frame.seconds(), frame.snowCover(), look, water); }
}
