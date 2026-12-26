// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.ShowFrame;

/** The {@link WeatherTraces} of every kind of weather that leaves some, drawn in this order. Main thread only. */
final class AllTraces implements WeatherTraces {
    private final WeatherTraces[] all = {new RainTraces(), new SnowTraces(), new HailTraces(), new FogTraces(), new WindTraces()};
    /** Those that leave something in this frame, from the first on. */
    private final WeatherTraces[] showing = new WeatherTraces[all.length];
    private int count;

    @Override public boolean prepare(ShowFrame frame, SteppedSky sky) {
        count = 0;
        for (WeatherTraces traces : all) if (traces.prepare(frame, sky)) showing[count++] = traces;
        return count > 0;
    }

    @Override public void onHouse(Painter painter, ShowFrame frame, HouseSurface house) {
        for (int i = 0; i < count; i++) showing[i].onHouse(painter, frame, house);
    }

    @Override public void onRope(Painter painter, ShowFrame frame, FigureFit fit) {
        for (int i = 0; i < count; i++) showing[i].onRope(painter, frame, fit);
    }

    @Override public void onSprite(Painter painter, ShowFrame frame, SpriteSurface sprite) {
        if (sprite.gone()) offSprite(painter, frame, sprite);
        if (!sprite.showing() || sprite.kind() == SpriteSurface.Kind.PIXELGUY && frame.parachute().sheltering()) return;
        for (int i = 0; i < count; i++) showing[i].onSprite(painter, frame, sprite);
    }

    @Override public void offSprite(Painter painter, ShowFrame frame, SpriteSurface sprite) {
        for (int i = 0; i < count; i++) showing[i].offSprite(painter, frame, sprite);
    }

    @Override public void onGlass(Painter painter, ShowFrame frame, Screen screen, FigureFit fit) {
        for (int i = 0; i < count; i++) showing[i].onGlass(painter, frame, screen, fit);
    }
}
