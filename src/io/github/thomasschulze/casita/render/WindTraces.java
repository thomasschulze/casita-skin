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
    /** How long one sticks to the roof and to the glass at least and how much longer at the most, in seconds. */
    private static final float ON_ROOF_S = 2.1f, ON_ROOF_LONGER_S = 1.4f, ON_GLASS_S = 2.3f, ON_GLASS_LONGER_S = 1.6f;
    /** The longest one takes from when it sets out until it is gone, in seconds: one on the glass. */
    static final float LASTS_S = StuckLeaf.COMES_S + ON_GLASS_S + ON_GLASS_LONGER_S + StuckLeaf.GOES_S;
    /** How long from one to the next on the roof and on the glass, in seconds, and how long each is, in screens' shorter sides. */
    private static final float ROOF_EVERY_S = 9.5f, GLASS_EVERY_S = 10.7f, ON_ROOF = 0.052f, ON_GLASS = 0.075f;
    /** The shorter side of a screen, in house widths, for the leaf at the house, which knows no screen. */
    private static final float SIDE = 1.45f;
    /** How far to the left of its place one sets out at least, in screens' shorter sides: from the roof that is off the screen. */
    private static final float FROM = 0.75f;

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
        if (!rounds.beganIn(frame.blowing(), frame.seconds())) return;
        int n = 2 * rounds.number();
        roof.sets(n, frame.timeOfYear(), ON_ROOF_S + ON_ROOF_LONGER_S * Easing.noise(n, Salt.STUCK_LEAF));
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
        roof.draw(painter, t, size, side, FROM * side, 1, light);
    }

    @Override public void onSprite(Painter painter, ShowFrame frame, SpriteSurface sprite) { sprites.draw(painter, sprite, frame, light); }

    @Override public void onGlass(Painter painter, ShowFrame frame, Screen screen, FigureFit fit) {
        rounds.at(frame.seconds(), GLASS_EVERY_S, 0.1);
        float t = rounds.age();
        if (!rounds.beganIn(frame.blowing(), frame.seconds())) return;
        int n = 2 * rounds.number() + 1;
        glass.sets(n, frame.timeOfYear(), ON_GLASS_S + ON_GLASS_LONGER_S * Easing.noise(n, Salt.STUCK_LEAF));
        // High up or low down in turn, so that it neither comes nor goes across the face.
        boolean low = Math.floorMod(rounds.number(), 2) == 1;
        float high = Easing.noise(n, Salt.STUCK_LEAF, 2), y = low ? 0.9f + 0.03f * high : 0.09f + 0.13f * high;
        float x = screen.width * (0.08f + 0.78f * Easing.noise(n, Salt.STUCK_LEAF, 1)), size = ON_GLASS * screen.side;
        glass.at(x, screen.height * y, -50 + 100 * Easing.noise(n, Salt.STUCK_LEAF, 3));
        glass.draw(painter, t, size, screen.side, Math.max(FROM * screen.side, x + size), low ? 0.35f : 1, light);
    }
}
