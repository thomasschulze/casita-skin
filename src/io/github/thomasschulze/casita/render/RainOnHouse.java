// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import static io.github.thomasschulze.casita.render.CasitaGeometry.EAVE_Y;

import io.github.thomasschulze.casita.animation.Easing;
import io.github.thomasschulze.casita.animation.Salt;
import io.github.thomasschulze.casita.animation.Wetness;

/**
 * The rain on Casita: drops that burst on its roof, beads that run down its slopes, drops that fall from its eaves, {@link
 * WallRuns} down its front, and splashes on the deck it stands on. All of it lies where the house is drawn, whatever it
 * does; on Pixel Casita it is whole cells ({@link PixelCasitaRain}). Main thread only.
 */
final class RainOnHouse {
    /** How long a drop's burst lasts and how long before it the drop is seen to come down, in seconds. */
    static final float SPLASH_S = 0.3f, FALL_S = 0.07f;
    /** How fast a drop comes down, in house widths a second. */
    static final float FALLS = 2.4f;
    /** How fast what bursts up falls again and how fast a drop falls from the house, in house widths a second squared. */
    static final float GRAVITY = 2.6f, DROP_GRAVITY = 3.2f;
    /** How long after it lets go a drop still goes up and down with the house, less and less, in seconds. */
    private static final float RELEASED_S = 0.2f;
    /** How long a bead takes down the slope and how often a drop falls from an eave, in seconds on the house's clock. */
    private static final float BEAD_S = 3.1f, DRIP_S = 2.3f, NOSE_DRIP_S = 4.2f;
    /** Where the drops hang under the eaves. */
    private static final float DRIP_Y = EAVE_Y + 0.045f;

    private final WaterShapes water = new WaterShapes();
    private final WallRuns runs = new WallRuns(water);
    private final PixelCasitaRain cells = new PixelCasitaRain(water);
    private final Rounds rounds = new Rounds();
    private HouseSurface house;
    private float lean;

    /** Draws the rain on {@code house}, {@code seconds} into the show: what {@code wet} has left on it and, as long as any {@code rainfall} falls, what lands on it. */
    void draw(Painter painter, HouseSurface house, float seconds, Wetness wet, Rainfall rainfall, WaterLook look) {
        this.house = house;
        lean = rainfall.lean;
        water.start();
        boolean pixels = house.cell() > 0;
        if (pixels) cells.on(house);
        float splashes = rainfall == Rainfall.NONE ? 0 : wet.mix(2, 5, 11, 9);
        if (pixels) splashes /= 2;
        for (int i = 0; i < splashes; i++) splash(seconds, i, RainTraces.shown(splashes, i));
        float beads = pixels ? 0 : wet.mix(2, 4, 6, 6);
        for (int i = 0; i < beads; i++) bead(wet.houseSeconds(), i, RainTraces.shown(beads, i));
        float walls = wet.mix(1, 3, 4, 4);
        for (int i = 0; i < walls; i++) {
            if (pixels) runs.addCells(house, cells, wet.houseSeconds(), i);
            else runs.add(house, wet.houseSeconds(), i, RainTraces.shown(walls, i));
        }
        if (house.upright()) {
            for (int side = -1; side <= 1; side += 2) drip(wet.houseSeconds(), side, wet.amount());
            if (house.pose().disguise().size() > 0.9f && house.frontWidth(0) > 0) dripFromNose(wet.houseSeconds(), wet.amount());
        }
        if (house.onDeck() && !pixels) for (int i = 0; i < splashes / 4; i++) splashOnDeck(seconds, i);
        water.paint(painter, pixels, look);
    }

    private void splash(double seconds, int i, float shown) {
        rounds.at(seconds, 0.62f + 0.4f * Easing.noise(i, Salt.WET_SPLASH, 0), Easing.noise(i, Salt.WET_SPLASH, 1));
        float age = rounds.age() - FALL_S;
        if (age > SPLASH_S) return;
        // Spread over the roof evenly, whatever the noise.
        int n = rounds.seed(i);
        float x = 0.97f * (Easing.fraction(i * 0.618f + 0.5f * Easing.noise(n, Salt.WET_SPLASH, 2)) - 0.5f);
        if (house.cell() > 0) cells.addSplash(x, age);
        // Upside down it turns its floor to the rain.
        else if (house.roofAt(x) && house.alongX() > 0) burst(n, age, house.edgeX(), house.edgeY(), house.alongX(), house.alongY(), shown);
    }

    /** Adds a drop that comes down to {@code x}, {@code y} in the scene before age 0 and bursts there on what runs along {@code alongX}, {@code alongY}. */
    private void burst(int n, float age, float x, float y, float alongX, float alongY, float size) {
        float big = size * (0.8f + 0.5f * Easing.noise(n, Salt.WET_SPLASH, 3)), unit = house.unit();
        if (age < 0) {
            float up = -age * FALLS + 0.028f * big, down = 1 / (float) Math.sqrt(1 + lean * lean), left = -lean * down;
            water.light.round(house.px(x - left * up), house.py(y - down * up), 0.028f * big * unit, 0.0034f * unit, left, down);
            return;
        }
        float left = 1 - age / SPLASH_S;
        // The film it leaves for a moment.
        water.light.round(house.px(x), house.py(y), 0.018f * big * (0.5f + 0.5f * Easing.smooth(age / 0.08f)) * left * unit, 0.0034f * left * unit, alongX, alongY);
        for (int k = 0; k < 3; k++) {
            boolean middle = k == 1;
            float side = 0.42f * (k - 1 + 0.5f * (Easing.noise(n, Salt.WET_SPLASH, 4 + k) - 0.5f)), out = (middle ? 0.52f : 0.34f) + 0.2f * Easing.noise(n, Salt.WET_SPLASH, 6 - k);
            float way = big * (middle ? 0.95f : 0.8f) * age, dx = (alongX * side + alongY * out) * way, dy = (alongY * side - alongX * out) * way + 0.5f * GRAVITY * age * age;
            // None comes down through what it bursts on.
            if (dy * alongX - dx * alongY > 0) continue;
            water.light.circle(house.px(x + dx), house.py(y + dy), (middle ? 0.0052f : 0.0064f) * big * (float) Math.sqrt(left) * unit);
        }
    }

    /** A bead runs down the slope faster and faster, clinging to the edge a little into the house, with a thin tail behind it. */
    private void bead(double clock, int i, float shown) {
        rounds.at(clock, BEAD_S, 0.618 * i);
        float p = rounds.share(), way = p * (0.35f + 0.65f * p * p);
        float reach = house.reachAt(EAVE_Y) / 0.5f;
        float x = (i % 2 == 0 ? -1 : 1) * Easing.mix(0.05f + 0.28f * Easing.noise(rounds.seed(i), Salt.WET_BEAD, 0), 0.478f, way) * reach;
        if (!house.roofAt(x)) return;
        float grow = shown * Easing.smooth(p / 0.25f) * Easing.smooth((1 - p) / 0.06f), unit = house.unit();
        float ax = house.alongX(), ay = house.alongY(), along = (0.0085f + 0.0045f * way) * grow, high = 0.0048f * grow, tail = 1.5f * along * Math.signum(x);
        float left = house.px(house.edgeX()), top = house.py(house.edgeY()), in = 0.0006f * unit;
        water.shade.round(left - 3 * in * ay, top + 3 * in * ax, (along + 0.0025f) * unit, (high + 0.0022f) * unit, ax, ay);
        water.light.round(left - in * ay, top + in * ax, along * unit, high * unit, ax, ay);
        water.light.round(left - in * ay - tail * ax * unit, top + in * ax - tail * ay * unit, 1.1f * along * unit, 0.45f * high * unit, ax, ay);
    }

    /** A drop gathers under the eave on {@code side}, lets go and bursts on the ground. */
    private void drip(double clock, int side, float shown) {
        rounds.at(clock, DRIP_S, 0.37 * (side + 1) + 0.1);
        float t = rounds.age();
        int n = rounds.seed(side);
        float hang = 1.35f + 0.3f * Easing.noise(n, Salt.WET_DRIP, 0), r = (0.0078f + 0.0018f * Easing.noise(n, Salt.WET_DRIP, 1)) * shown;
        float reach = house.reachAt(DRIP_Y), eaveX = house.bodyX(0.992f * side * reach, DRIP_Y) + side * 0.6f * r, eaveY = house.bodyY(0.992f * side * reach, DRIP_Y);
        if (t < hang) {
            float grow = Easing.smooth(t / hang);
            addDrop(eaveX, eaveY + 0.006f * grow, r * grow, r * (0.8f + 0.5f * grow) * grow);
            return;
        }
        // Once loose it goes with the house less and less, and soon falls from where the eave of a house at rest is.
        float fall = t - hang, from = Easing.mix(eaveY, DRIP_Y, Easing.smooth(fall / RELEASED_S)), y = from + 0.006f + 0.5f * DROP_GRAVITY * fall * fall;
        float x = Easing.mix(eaveX, side * (reach + 0.6f * r) + 0.5f * (eaveX - side * reach), Easing.clamp01((y - from) / 0.25f)), ground = house.ground(x);
        if (y < ground - r) {
            addDrop(x, y, 0.88f * r, 1.35f * r);
            return;
        }
        float age = fall - (float) Math.sqrt(2 * Math.max(0, ground - from) / DROP_GRAVITY);
        if (age >= 0 && age < SPLASH_S && house.cell() == 0) burst(n, age, x, ground, 1, 0, 0.85f * shown);
    }

    private void addDrop(float x, float y, float halfWidth, float halfHeight) {
        if (halfWidth < 0.002f) return;
        if (house.cell() > 0) {
            cells.addDrop(x, y);
            return;
        }
        float unit = house.unit();
        water.shade.round(house.px(x), house.py(y + 0.0015f), (halfWidth + 0.0022f) * unit, (halfHeight + 0.0022f) * unit, 1, 0);
        water.light.round(house.px(x), house.py(y), halfWidth * unit, halfHeight * unit, 1, 0);
    }

    /** Now and then a drop falls from the tip of the disguise's nose, a cell of its pixel art. */
    private void dripFromNose(double clock, float shown) {
        rounds.at(clock, NOSE_DRIP_S, 0.3);
        float t = rounds.age() - 2.6f, half = DisguiseSprite.CELL / 2 * shown, fall = Math.max(0, t - 0.8f), y = 0.352f + 0.5f * DROP_GRAVITY * fall * fall;
        if (t < 0 || y > CasitaGeometry.FLOOR_Y - half) return;
        float x = house.px(house.frontX(0, y)), middle = house.py(house.frontY(0, y)), size = half * Math.min(1, 0.5f + t) * house.unit();
        water.light.box(x - size, middle - size, x + size, middle + size);
    }

    /** Beside the house the deck catches a drop now and then. */
    private void splashOnDeck(double seconds, int i) {
        rounds.at(seconds, 1.3f + 0.5f * Easing.noise(i, Salt.WET_DRIP, 2), 0.4 * i);
        float age = rounds.age() - FALL_S;
        if (age > SPLASH_S) return;
        int n = rounds.seed(i) + 50_021;
        float spread = 2 * Easing.noise(n, Salt.WET_DRIP, 3), side = spread < 1 ? -1 : 1, x = house.pose().skateboard().offsetX() + side * (0.525f + 0.03f * (spread % 1));
        burst(n, age, x, house.ground(x) - 0.023f, 1, 0, 0.8f);
    }
}
