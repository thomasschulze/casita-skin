// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Easing;
import io.github.thomasschulze.casita.animation.Salt;
import io.github.thomasschulze.casita.animation.ShowFrame;

/**
 * What the wind leaves: now and then a thing it carries sticks to the windward slope of Casita's roof, to the glass, to
 * Pixelguy's hair or to his parachute, flutters and is torn off again. Each sets out while it is windy ({@link
 * ShowFrame#blowing}) and flies on also after that. Main thread only.
 */
final class WindTraces implements WeatherTraces {
    /** The longest a leaf takes from when it sets out until it is gone, in seconds. */
    static final float LASTS_S = 6.5f;
    /** How long from one to the next on the roof and on the glass, in seconds, and how long each is, in screens' shorter sides. */
    private static final float ROOF_EVERY_S = 9.5f, GLASS_EVERY_S = 10.7f, ON_ROOF = 0.052f, ON_GLASS = 0.075f;
    /** The shorter side of a screen, in house widths, for the leaf at the house, which knows no screen. */
    private static final float SIDE = 1.45f;

    private final Rounds rounds = new Rounds();
    private final StuckLeaf roof = new StuckLeaf(), glass = new StuckLeaf();
    private final LeavesOnSprites sprites = new LeavesOnSprites();
    private int light;

    @Override public boolean prepare(ShowFrame frame, SteppedSky sky) {
        light = sky.look().tint.leafLight;
        return frame.blowing().leaves(frame.seconds(), LASTS_S);
    }

    @Override public void onHouse(Painter painter, ShowFrame frame, HouseSurface house) {
        rounds.at(frame.seconds(), ROOF_EVERY_S, 0.55);
        float t = rounds.age();
        if (!frame.blowing().during(frame.seconds() - t)) return;
        int n = 2 * rounds.number();
        roof.sets(n, frame.timeOfYear(), 2.1f + 1.4f * Easing.noise(n, Salt.STUCK_LEAF));
        float side = SIDE * house.unit(), size = ON_ROOF * side;
        if (roof.holds(t)) {
            if (house.upright() && house.overRoof(-0.4f + 0.26f * Easing.noise(n, Salt.STUCK_LEAF, 1)) && house.catches()) {
                // Its stem lies down the slope, against the wind.
                float up = 0.18f * size, lies = (float) Math.toDegrees(Math.atan2(house.alongY(), house.alongX())) + 12;
                roof.at(house.px(house.edgeX()) + up * house.alongY(), house.py(house.edgeY()) - up * house.alongX(), lies);
            } else {
                roof.letGo(t);
            }
        }
        roof.draw(painter, t, size, side, 1, light);
    }

    /** It swings too much for any to stick. */
    @Override public void onRope(Painter painter, ShowFrame frame, FigureFit fit) {}

    @Override public void onSprite(Painter painter, ShowFrame frame, SpriteSurface sprite) { sprites.draw(painter, sprite, frame, light); }

    @Override public void onGlass(Painter painter, ShowFrame frame, Screen screen, FigureFit fit) {
        rounds.at(frame.seconds(), GLASS_EVERY_S, 0.1);
        float t = rounds.age();
        if (!frame.blowing().during(frame.seconds() - t)) return;
        int n = 2 * rounds.number() + 1;
        glass.sets(n, frame.timeOfYear(), 2.3f + 1.6f * Easing.noise(n, Salt.STUCK_LEAF));
        // High up or low down in turn, so that it neither comes nor goes across the face.
        boolean low = Math.floorMod(rounds.number(), 2) == 1;
        float high = Easing.noise(n, Salt.STUCK_LEAF, 2), y = low ? 0.9f + 0.03f * high : 0.09f + 0.13f * high;
        glass.at(screen.width * (0.08f + 0.78f * Easing.noise(n, Salt.STUCK_LEAF, 1)), screen.height * y, -50 + 100 * Easing.noise(n, Salt.STUCK_LEAF, 3));
        glass.draw(painter, t, ON_GLASS * screen.side, screen.side, low ? 0.35f : 1, light);
    }
}
