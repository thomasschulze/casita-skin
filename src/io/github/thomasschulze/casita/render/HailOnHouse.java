// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Bouts;
import io.github.thomasschulze.casita.animation.Easing;
import io.github.thomasschulze.casita.animation.Salt;

/**
 * Hailstones on Casita's roof: each hits it where it is drawn, throws up a few chips, hops up to three times, lower each time,
 * while it runs down the slope faster and faster, and falls over the eave. On Pixel Casita a stone is one cell. Three fills. Main
 * thread only.
 */
final class HailOnHouse {
    private static final int STONES = 7;
    /** How often one is thrown at least, how much later at the most, and so the longest one takes to its end, in seconds. */
    private static final float EVERY_S = 1.9f, LATER_S = 0.7f;
    static final float LASTS_S = EVERY_S + LATER_S;
    /** How far below the house's middle one is off any screen, in house widths. */
    private static final float OFF_SCREEN = 2;
    /** How long a stone shows before it hits, in seconds, how fast it comes, in house widths a second, leaning as the hail in the air does. */
    private static final float FALL_S = 0.16f, SPEED = 1.9f;
    /** How long each hop lasts, in seconds, and how high it goes, in house widths, for a stone of middling spring. */
    private static final float[] HOP_S = {0.32f, 0.19f, 0.1f}, HOP = {0.066f, 0.022f, 0.007f};
    /** How fast the hit kicks a stone down the slope, how it then gathers speed there and how it falls, in house widths and seconds. */
    private static final float KICK = 0.16f, ROLLS = 0.75f, GRAVITY = 2.8f;
    /** How far out on the body the slope ends. */
    private static final float REACH = 0.487f;
    private static final float CHIPS_S = 0.16f;

    private final ShapeBatch light = new ShapeBatch(), shade = new ShapeBatch(), spots = new ShapeBatch();
    private final HouseCells cells = new HouseCells();
    private final Rounds rounds = new Rounds();
    private final OffTheEave loose = new OffTheEave(STONES);
    /** Those the roof did not catch. */
    private final SpentRounds missed = new SpentRounds(STONES);
    private HouseSurface house;
    private HailLook look;

    /** Draws the stones on {@code house}, {@code seconds} into the show, that were thrown during {@code hail}. */
    void draw(Painter painter, HouseSurface house, float seconds, Bouts hail, HailLook look) {
        this.house = house;
        this.look = look;
        boolean pixels = house.cell() > 0;
        if (pixels) cells.on(house);
        light.start();
        shade.start();
        spots.start();
        for (int i = 0; i < STONES; i++) stone(seconds, i, hail);
        shade.paint(painter, !pixels, look.shade());
        light.paint(painter, !pixels, look.lit());
        spots.paint(painter, !pixels, look.spot());
    }

    private void stone(float seconds, int i, Bouts hail) {
        float period = EVERY_S + LATER_S * Easing.noise(i, Salt.HAIL_ROOF);
        rounds.at(seconds, period, Easing.noise(i, Salt.HAIL_ROOF, 1));
        if (missed.isSpent(i, rounds.number()) || !rounds.beganIn(hail, seconds)) return;
        int n = rounds.seed(i);
        // Spread over the roof evenly, but none on the very tip.
        float t = rounds.age() - FALL_S, from = 0.94f * (Easing.fraction(i * 0.618f + 0.45f * Easing.noise(n, Salt.HAIL_ROOF, 2)) - 0.5f), way = from < 0 ? -1 : 1;
        from = way * Math.max(0.02f, Math.abs(from));
        float size = 0.0088f + 0.0046f * Easing.noise(n, Salt.HAIL_ROOF, 3), spring = 0.75f + 0.5f * Easing.noise(n, Salt.HAIL_ROOF, 4);
        if (t < 0) {
            if (roofCatches(i, from)) ball(house.edgeX() + house.alongY() * size - Hail.LEAN * SPEED * t, house.edgeY() - house.alongX() * size + SPEED * t, size);
            return;
        }
        float kick = KICK * spring, leaves = ((float) Math.sqrt(kick * kick + 2 * ROLLS * (REACH - Math.abs(from))) - kick) / ROLLS;
        if (t < leaves) {
            if (!roofCatches(i, from + way * (kick * t + 0.5f * ROLLS * t * t))) return;
            float high = hop(t, spring);
            if (t < CHIPS_S && house.cell() == 0) {
                for (int k = -1; k <= 1; k++) {
                    float along = 0.144f * k * t, out = 0.012f + (k == 0 ? 0.26f : 0.17f) * t;
                    spot(house.edgeX() + house.alongX() * along + house.alongY() * out, house.edgeY() + house.alongY() * along - house.alongX() * out, 0.0021f * (1 - t / CHIPS_S));
                }
            }
            // Off the slope, more up than out.
            ball(house.edgeX() + house.alongY() * (size + 0.6f * high), house.edgeY() - house.alongX() * (size + high), size);
            return;
        }
        loose.left(i, rounds.number(), seconds, house, (int) way);
        // One that was in the midst of a hop goes on with it.
        float fall = t - leaves, speed = 0.7f * (kick + ROLLS * leaves), high = hop(leaves, spring), rises = (high - hop(leaves - 0.01f, spring)) / 0.01f;
        float x = loose.x() + loose.outX() * (size + 0.6f * high) + loose.way() * speed * fall, y = loose.y() + loose.outY() * (size + high) + (speed + loose.outY() * rises) * fall + 0.5f * GRAVITY * fall * fall;
        if (y < OFF_SCREEN) ball(x, y, size * Easing.smooth((period - rounds.age()) / 0.15f));
    }

    /** Finds the roof {@code out} from its tip for the {@code i}th stone. Where it catches none, as upside down, the stone is gone for the rest of its round. */
    private boolean roofCatches(int i, float out) {
        if (house.overRoof(out) && house.catches()) return true;
        missed.spend(i, rounds.number());
        return false;
    }

    /** How high a stone of that {@code spring} is over the slope {@code t} seconds after it hit. */
    private static float hop(float t, float spring) {
        for (int k = 0; k < HOP_S.length; k++) {
            float lasts = HOP_S[k] * (float) Math.sqrt(spring), p = t / lasts;
            if (p < 1) return Easing.arc(p) * HOP[k] * spring;
            t -= lasts;
        }
        return 0;
    }

    /** Adds a stone around {@code x}, {@code y} in the scene. */
    private void ball(float x, float y, float r) {
        if (house.cell() > 0) {
            cells.addLoose(light, x, y);
            return;
        }
        shade.circle(house.px(x), house.py(y), r * house.unit());
        light.circle(house.px(x + 0.24f * r * look.towardX()), house.py(y + 0.24f * r * look.towardY()), 0.72f * r * house.unit());
        spot(x + 0.42f * r * look.towardX(), y + 0.42f * r * look.towardY(), 0.27f * r);
    }

    private void spot(float x, float y, float r) { spots.circle(house.px(x), house.py(y), r * house.unit()); }
}
