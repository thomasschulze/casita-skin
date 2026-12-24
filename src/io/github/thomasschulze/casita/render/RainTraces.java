// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Easing;
import io.github.thomasschulze.casita.animation.Parachute;
import io.github.thomasschulze.casita.animation.ShowFrame;
import io.github.thomasschulze.casita.animation.Wetness;

/**
 * What the rain leaves: drops that burst on the house and on what stands before it, and stop when the rain does; water that
 * runs off them; and drops on the glass. The water follows the {@link Wetness}, so it comes with the rain and dries after
 * it. Main thread only.
 */
final class RainTraces implements WeatherTraces {
    private final WaterLook look = new WaterLook();
    private final RainOnHouse house = new RainOnHouse();
    private final RainOnSprites sprites = new RainOnSprites();
    private final GlassDrops glass = new GlassDrops();
    private Rainfall rainfall;

    @Override public boolean prepare(ShowFrame frame, SteppedSky sky) {
        if (!frame.wetness().showing()) return false;
        rainfall = sky.look().rainfall;
        look.update(sky, frame.lightningFlash());
        return true;
    }

    @Override public void onHouse(Painter painter, ShowFrame frame, HouseSurface surface) {
        house.draw(painter, surface, frame.seconds(), frame.wetness(), rainfall, look);
    }

    @Override public void onRope(Painter painter, ShowFrame frame, FigureFit fit) {
        sprites.drawOnRope(painter, frame.rope(), fit, frame.seconds(), frame.wetness(), look);
    }

    @Override public void onSprite(Painter painter, ShowFrame frame, SpriteSurface sprite) {
        boolean open = frame.parachute().showing() && frame.parachute().state() == Parachute.State.OPEN;
        // Under his open parachute he stays dry.
        if (sprite.kind() == SpriteSurface.Kind.PIXELGUY && open) return;
        // From one that has come down nothing drips, as it lies on the floor.
        sprites.draw(painter, sprite, sprite.kind() != SpriteSurface.Kind.PARACHUTE || open, frame.seconds(), frame.wetness(), rainfall, look);
    }

    @Override public void onGlass(Painter painter, ShowFrame frame, Screen screen, FigureFit fit) {
        glass.draw(painter, screen, fit, frame.wetness(), look);
    }

    /** How strongly the {@code i}th of {@code count} things shows, counted from 0: the last one only as far as the count reaches into it. */
    static float shown(float count, int i) { return Easing.clamp01(count - i); }
}
