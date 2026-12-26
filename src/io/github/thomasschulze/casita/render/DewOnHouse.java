// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Easing;
import io.github.thomasschulze.casita.animation.Salt;

/**
 * The fog's dew on Casita: fine beads just under the roof's edge that swell slowly, and now and then a drop on each slope that
 * runs down it, taking those in its way along, and falls from the eave. On Pixel Casita both are cells. Two fills. Main thread only.
 */
final class DewOnHouse {
    private static final int BEADS = 54;
    /** How long a round lasts in which each slope is wiped once; in it, when its drop starts to grow, when it runs, when it is at the eave and when it falls, in seconds. */
    private static final float ROUND_S = 13, GROWS_S = 5, RUNS_S = 7, HANGS_S = 10.4f, FALLS_S = 11.3f;
    /** Where on the roof the drop gathers and where it leaves it, in house widths from its tip. */
    private static final float FROM = 0.06f, TO = 0.485f;
    /** How large the drop is, how far beside the eave it hangs, in house widths, and how fast it falls, in those a second squared. */
    private static final float DROP = 0.0068f, ASIDE = 0.02f, GRAVITY = 3.2f;
    /** On Pixel Casita, one in how many beads is a cell. */
    private static final int CELLS = 5;

    private final ShapeBatch light = new ShapeBatch(), shade = new ShapeBatch();
    private final HouseCells cells = new HouseCells();
    private final OffTheEave loose = new OffTheEave(2);
    private final Rounds rounds = new Rounds();
    /** The sides whose drop found no eave to hang from. */
    private final SpentRounds missed = new SpentRounds(2);
    private HouseSurface house;

    /** Draws the dew on {@code house}, {@code seconds} into the show, with {@code mist} of all there can be. */
    void draw(Painter painter, HouseSurface house, float seconds, float mist, WaterLook look) {
        this.house = house;
        boolean pixels = house.cell() > 0;
        if (pixels) cells.on(house);
        light.start();
        shade.start();
        for (int side = 0; side < 2; side++) drop(seconds, side, mist);
        for (int side = 0; side < 2; side++) {
            float t = timeOn(seconds, side), ran = t > RUNS_S ? ranTo(t) : 0;
            for (int i = side; i < BEADS; i += 2) if (!pixels || i % CELLS == 0) bead(i, t, ran, mist);
        }
        shade.paint(painter, true, look.dark(0.3f));
        light.paint(painter, !pixels, look.light(0.66f));
    }

    /** How far from the tip the drop is {@code t} seconds into its round: it runs in fits and starts, faster and faster. */
    private static float ranTo(float t) {
        float p = Easing.clamp01((t - RUNS_S) / (HANGS_S - RUNS_S));
        return Easing.mix(FROM, TO, p * (0.3f + 0.7f * p * p)) + 0.012f * (float) Math.sin(21 * p) * p * (1 - p);
    }

    private float timeOn(float seconds, int side) {
        rounds.at(seconds, ROUND_S, 0.5 * side);
        return rounds.age();
    }

    /** The {@code i}th bead, {@code t} seconds into the round of its side, whose drop has {@code ran} that far. */
    private void bead(int i, float t, float ran, float mist) {
        int side = i % 2;
        float lane = (i / 2 + 0.7f * Easing.noise(i, Salt.DEW)) / (BEADS / 2f), out = FROM + 0.005f + 0.41f * lane;
        // The drop takes it along; after that it starts anew, in its own time.
        float wiped = RUNS_S + (HANGS_S - RUNS_S) * lane, age = ran > out ? t - wiped : t + ROUND_S - wiped;
        float grown = Easing.smooth((age - 2.5f * Easing.noise(i, Salt.DEW, 2)) / 6) * Easing.smooth(mist * 1.4f - 0.4f * Easing.noise(i, Salt.DEW, 1));
        if (house.cell() > 0) {
            if (grown > 0.5f) cell(side == 0 ? -out : out, i / CELLS % 2);
            return;
        }
        float big = Easing.noise(i, Salt.DEW, 3), deep = Easing.noise(i, Salt.DEW, 1), r = (0.0015f + 0.0026f * big * big) * grown;
        if (r < 0.0007f || !house.overRoof(side == 0 ? -out : out)) return;
        float in = 0.007f + 0.05f * deep * deep;
        round(house.edgeX() - in * house.alongY(), house.edgeY() + in * house.alongX(), r, r);
    }

    private void drop(float seconds, int side, float mist) {
        float t = timeOn(seconds, side), way = side == 0 ? -1 : 1, r = DROP * Easing.smooth((t - GROWS_S) / 1.8f) * Easing.smooth(mist);
        if (r < 0.0007f) return;
        if (t < HANGS_S) {
            run(way * ranTo(t), way, r, t > RUNS_S);
            return;
        }
        if (t < FALLS_S && (!house.upright() || !house.overRoof(way * TO))) missed.spend(side, rounds.number());
        if (missed.isSpent(side, rounds.number())) return;
        // It hangs beside the eave, then falls from where it left it.
        float sinks = Easing.smooth((t - HANGS_S) / 0.4f), aside = way * sinks * (ASIDE + 0.6f * r), under = 0.02f * sinks;
        if (t < FALLS_S) {
            fall(house.edgeX() + aside, house.edgeY() + under, r, sinks);
            return;
        }
        loose.left(side, rounds.number(), seconds, house, (int) way);
        float fall = t - FALLS_S, y = loose.y() + under + 0.5f * GRAVITY * fall * fall;
        fall(loose.x() + loose.way() * (ASIDE + 0.6f * r), y, r * (1 - Easing.smooth((y - 0.3f) / 0.4f)), 1);
    }

    /** The drop on the slope at {@code out}, long along the roof's edge, with a thin tail as it {@code runs}. */
    private void run(float out, float way, float r, boolean runs) {
        if (house.cell() > 0) {
            cell(out, 0);
            return;
        }
        if (!house.overRoof(out)) return;
        float ax = house.alongX(), ay = house.alongY(), x = house.edgeX() - 0.006f * ay, y = house.edgeY() + 0.006f * ax, tail = way * 2.4f * r, unit = house.unit();
        shade.round(house.px(x), house.py(y + 0.0012f), 1.5f * r * unit, 1.1f * r * unit, ax, ay);
        light.round(house.px(x), house.py(y), 1.25f * r * unit, 0.85f * r * unit, ax, ay);
        if (runs) light.round(house.px(x - tail * ax), house.py(y - tail * ay), 1.5f * r * unit, 0.3f * r * unit, ax, ay);
    }

    private void fall(float x, float y, float r, float longer) {
        if (r < 0.0007f) return;
        if (house.cell() > 0) cells.addLoose(light, x, y);
        else round(x, y, r, r * (1 + 0.35f * longer));
    }

    /** Adds the house's cell {@code under} rows below the two left free under the roof's edge there. */
    private void cell(float out, int under) {
        int column = cells.columnAt(out), rows = cells.rowsIn(column);
        if (rows > under + 3) cells.add(light, column, rows - 3 - under);
    }

    private void round(float x, float y, float wide, float high) {
        shade.round(house.px(x), house.py(y + 0.0012f), 1.3f * wide * house.unit(), 1.25f * high * house.unit(), 1, 0);
        light.round(house.px(x - 0.0006f), house.py(y - 0.0006f), wide * house.unit(), high * house.unit(), 1, 0);
    }
}
