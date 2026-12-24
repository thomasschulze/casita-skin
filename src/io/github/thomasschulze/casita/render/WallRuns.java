// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import static io.github.thomasschulze.casita.render.CasitaGeometry.EAVE_Y;
import static io.github.thomasschulze.casita.render.CasitaGeometry.ROOF_TIP_Y;

import io.github.thomasschulze.casita.animation.Easing;
import io.github.thomasschulze.casita.animation.Salt;

/**
 * Runs of water down Casita's front: from under the edge of the roof a small bead creeps down beside the face and lets go
 * by turns, and behind it lies a wet track, hardly lighter than the wall, that fades upward. They never cross the
 * face or its disguise, and never leave the front, however the house is bent or turned. Main thread only.
 */
final class WallRuns {
    /** Where the runs come down beside the face and beside the disguise at the least and at the most, from the front's middle; and where they start. */
    private static final float BESIDE_FACE = 0.35f, BESIDE_DISGUISE = 0.425f, MOST = 0.43f, STARTS_FROM = 0.1f;
    /** How far under the roof's edge they start, and where above the floor they end. */
    private static final float UNDER_EDGE = 0.025f, ENDS_AT = 0.445f;
    /** The corners along one side of a track. */
    private static final int ALONG = ShapeBatch.CORNERS / 2;
    /** How far up the track each film reaches, as shares of its length: all lie over each other only near the bead. */
    private static final float[] REACHES = {1, 0.66f, 0.36f};
    /** How narrow a front may look before the runs on it fade, and before they are gone. */
    private static final float NARROW = 0.65f, NARROWEST = 0.35f;

    private final WaterShapes water;
    private final Rounds rounds = new Rounds();
    /** The corners of the track being added. */
    private final float[] track = new float[2 * ShapeBatch.CORNERS];
    private HouseSurface house;
    /** The run looked at: its side, where it starts and passes the face, its wiggle, where it starts at the top and its bead now is, how much of it shows and how long its track is. */
    private float side, start, beside, wiggle, top, y, shown, length;

    /** Runs that add their water to {@code water}. */
    WallRuns(WaterShapes water) { this.water = water; }

    /** Adds the {@code i}th run, {@code clock} seconds on the house's clock, {@code most} strong at the most. */
    void add(HouseSurface house, double clock, int i, float most) {
        if (!place(house, clock, i)) return;
        shown *= most;
        float x = laneAt(y), unit = house.unit(), flat = Math.max(0, house.frontWidth(y));
        for (int film = 0; film < WaterShapes.FILMS; film++) addTrack(water.films[film], length * REACHES[film], 0.0046f * shown);
        // The bead: its shade under it, its body as pale as the track and the light it gathers.
        float left = house.px(house.frontX(x, y)), middle = house.py(house.frontY(x, y));
        water.shade.round(left, middle + 0.0032f * shown * unit, 0.0064f * shown * flat * unit, 0.0086f * shown * unit, 1, 0);
        for (ShapeBatch film : water.films) film.round(left, middle, 0.0066f * shown * flat * unit, 0.009f * shown * unit, 1, 0);
        water.light.round(left - 0.0022f * shown * flat * unit, middle - 0.0034f * shown * unit, 0.0018f * shown * flat * unit, 0.0026f * shown * unit, 1, 0);
    }

    /** Adds the {@code i}th run on Pixel Casita, as cells of {@code cells}. */
    void addCells(HouseSurface house, PixelCasitaRain cells, double clock, int i) {
        if (place(house, clock, i)) cells.addRun(laneAt(y), y);
    }

    /** Finds the run's place at that time. False if nothing of it shows. */
    private boolean place(HouseSurface house, double clock, int i) {
        this.house = house;
        float period = 7.5f + 2 * Easing.noise(i, Salt.WET_RUN, 0);
        rounds.at(clock, period, 0.618 * i + 0.3 * Easing.noise(i, Salt.WET_RUN, 1));
        int n = rounds.seed(i);
        float p = rounds.share();
        side = (i + rounds.number()) % 2 == 0 ? -1 : 1;
        // As the disguise grows, the runs beside the face fade before those beside the disguise come.
        float worn = Easing.clamp01(house.pose().disguise().size());
        boolean disguised = worn >= 0.5f;
        start = disguised ? BESIDE_DISGUISE : Easing.mix(STARTS_FROM, MOST, Easing.noise(n, Salt.WET_RUN, 2));
        beside = disguised ? BESIDE_DISGUISE : Easing.mix(BESIDE_FACE, MOST, 0.6f * Easing.noise(n, Salt.WET_RUN, 4));
        wiggle = 6.28f * Easing.noise(n, Salt.WET_RUN, 3);
        findTop();
        float creeps = Easing.clamp01(p * 1.06f + 0.036f * Easing.wave(1.06f * p, 0.25f));
        y = Easing.mix(top, ENDS_AT, creeps);
        shown = Easing.smooth(Math.abs(2 * worn - 1)) * Easing.smooth(p / 0.06f) * Easing.smooth((ENDS_AT - y) / 0.05f) * Easing.smooth((house.frontWidth(y) - NARROWEST) / (NARROW - NARROWEST));
        length = Math.min(0.12f + 0.08f * Easing.noise(n, Salt.WET_RUN, 5), y - top);
        return shown > 0.02f;
    }

    /** Finds where in its lane the run comes out from under the edge of the roof, wherever that is on a bent house. */
    private void findTop() {
        top = ROOF_TIP_Y;
        for (int k = 0; k < 4; k++) {
            float share = Math.abs(laneAt(top)) / CasitaGeometry.HALF_WIDTH;
            top = ROOF_TIP_Y + share * (EAVE_Y - ROOF_TIP_Y) + 0.05f + (1 - share) * Math.max(0, house.pose().roofDip());
        }
        for (int k = 0; k < 6; k++) {
            float missing = UNDER_EDGE - house.underRoof(laneAt(top), top);
            if (missing <= 0) return;
            top += Math.max(0.004f, missing);
        }
    }

    /** The run's way across the front: from where it starts toward the wall, so that it passes beside the eye, but no faster than the roof leaves room for it. */
    private float laneAt(float y) {
        float lane = Easing.mix(start, Math.max(start, beside), Easing.smooth((y + 0.27f) / 0.2f)) + 0.006f * (float) Math.sin(17 * y + wiggle);
        return side * Math.min(lane, Math.max(start, room(y)));
    }

    /** How far from its middle the front reaches at height {@code y}, less a margin. */
    private float room(float y) {
        float under = y - ROOF_TIP_Y - UNDER_EDGE - 0.02f - Math.max(0, house.pose().roofDip());
        return CasitaGeometry.HALF_WIDTH * under / (EAVE_Y - ROOF_TIP_Y);
    }

    /** Adds the wet track over the bead, {@code up} high and {@code half} as wide to either side at its foot, narrower up. */
    private void addTrack(ShapeBatch film, float up, float half) {
        if (up < 0.01f) return;
        for (int k = 0; k < ALONG; k++) {
            float share = k / (ALONG - 1f), height = y - up * (1 - share), x = laneAt(height), wide = half * (0.35f + 0.65f * share);
            // Down its right side, then up its left.
            corner(k, x + wide, height);
            corner(2 * ALONG - 1 - k, x - wide, height);
        }
        film.shape(track);
    }

    private void corner(int k, float x, float y) {
        track[2 * k] = house.px(house.frontX(x, y));
        track[2 * k + 1] = house.py(house.frontY(x, y));
    }
}
