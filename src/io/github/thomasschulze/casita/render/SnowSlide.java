// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Easing;
import io.github.thomasschulze.casita.animation.Salt;
import io.github.thomasschulze.casita.animation.SnowCover;

/**
 * The slab of snow that slid off a slope of the roof last: how far it has come, the powder that flies up as it lets go, and the
 * lumps it breaks into over the eave, which fall and crumble. All of it follows from the time since it let go. Slush
 * creeps and throws up no powder. Main thread only.
 */
final class SnowSlide {
    /** After how many seconds all of the slab is over the eave. */
    static final float GONE_S = 3;
    private static final int LUMPS = 6, PUFFS = 5;
    /** How fast dry snow gathers speed down the slope and how fast slush does at first, and how fast a lump falls, in house widths a second squared. */
    private static final float SLIDES = 2.1f, CREEPS = 0.16f, GRAVITY = 2.6f;
    /** How long it hangs before it moves, in seconds. */
    private static final float HANGS_S = 0.05f;
    /** Where lumps leave the roof, across and down, in house widths. */
    private static final float EAVE_X = 0.49f, EAVE_Y = CasitaGeometry.EAVE_Y - 0.02f;

    private final ShapeBatch light, shade;
    private HouseSurface house;
    private HouseCells cells;
    private SnowCover snow;
    private int side;

    /** Adds to {@code light} and {@code shade}. */
    SnowSlide(ShapeBatch light, ShapeBatch shade) {
        this.light = light;
        this.shade = shade;
    }

    /** How far down the slope a slab is {@code since} seconds after it let go, in house widths across. */
    static float slid(float since, boolean slushy) {
        float t = Math.max(0, since - HANGS_S);
        return slushy ? CREEPS * t * t * (1 + 0.6f * t) : 0.5f * SLIDES * t * t;
    }

    /** When what lay {@code gap} above the eave goes over it, in seconds after the slab let go. */
    static float leavesAfter(float gap, boolean slushy) {
        if (!slushy) return HANGS_S + (float) Math.sqrt(2 * gap / SLIDES);
        float t = 0;
        while (t < GONE_S && slid(t, true) < gap) t += 0.02f;
        return t;
    }

    /** Adds what slides off either slope of {@code house}, in {@code cells} on Pixel Casita. */
    void add(HouseSurface house, HouseCells cells, SnowCover snow) {
        this.house = house;
        this.cells = cells;
        this.snow = snow;
        for (side = 0; side < 2; side++) {
            if (snow.since(side) >= SnowCover.SLIDES_S || snow.slab(side) == 0) continue;
            if (!snow.slushy(side)) powder();
            for (int k = 0; k < LUMPS; k++) lump(k);
        }
    }

    private float noise(int k, int which) { return Easing.noise((snow.gone(side) * 31 + k) * 2 + side, Salt.SNOW_LUMP, which); }

    /** Puffs along the slope that rise as the slab lets go. */
    private void powder() {
        float since = snow.since(side), way = side == 0 ? -1 : 1, left = 1 - since / 0.5f, wide = house.reachAt(CasitaGeometry.EAVE_Y) / 0.5f;
        for (int k = 0; k < PUFFS && left > 0; k++) {
            if (!house.roofAt(wide * way * (0.08f + 0.085f * k))) continue;
            float up = SnowOnHouse.THICK * snow.slab(side) + (0.16f + 0.12f * noise(k, 0)) * since - 0.2f * since * since;
            addPuff(house.edgeX() + way * 0.1f * since, house.edgeY() - up, 0.0065f * left * (0.7f + 0.6f * noise(k, 1)));
        }
    }

    private void lump(int k) {
        boolean slushy = snow.slushy(side);
        float way = side == 0 ? -1 : 1, leaves = leavesAfter(EAVE_X - (0.45f - 0.068f * k - 0.03f * noise(k, 2)), slushy), fall = snow.since(side) - leaves;
        float reach = house.reachAt(CasitaGeometry.EAVE_Y);
        if (fall < 0 || !house.roofAt(way * 0.97f * reach)) return;
        float speed = slushy ? 0.12f : Math.min(0.75f, SLIDES * leaves);
        // Loose, it goes with the house less and less.
        float held = 1 - Easing.smooth(fall / 0.25f), restX = way * EAVE_X / 0.5f * reach;
        float x = Easing.mix(restX, house.edgeX(), held) + way * (0.012f + 0.62f * speed * fall), y = Easing.mix(EAVE_Y, house.edgeY(), held) + 0.5f * speed * fall + 0.5f * GRAVITY * fall * fall;
        float whole = 1 - Easing.smooth((fall - 0.22f) / (0.5f + 0.2f * noise(k, 3)));
        if (whole > 0.02f) {
            float r = (0.017f + 0.013f * noise(k, 4)) * (float) Math.sqrt(snow.slab(side) * whole), turn = 6.28f * noise(k, 5) + 5 * way * fall;
            float dx = (float) Math.cos(turn), dy = (float) Math.sin(turn);
            addRound(shade, x, y + 0.12f * r, 1.05f * r, 0.9f * r, dx, dy);
            addRound(shade, x + 0.75f * r * dx, y + 0.75f * r * dy, 0.6f * r, 0.6f * r, 1, 0);
            addRound(light, x + 0.06f * r, y - 0.14f * r, 0.88f * r, 0.72f * r, dx, dy);
            addRound(light, x + 0.78f * r * dx, y + 0.75f * r * dy - 0.1f * r, 0.45f * r, 0.45f * r, 1, 0);
        }
        // The crumbs it sheds hang back.
        float sheds = Easing.smooth(fall / 0.15f) * (1 - Easing.smooth((fall - 0.35f) / 0.65f));
        for (int j = 0; j < 3 && sheds > 0.02f; j++) {
            addPuff(x + way * (0.025f * (j - 1) + 0.05f * fall * (noise(k, 6) - 0.3f)), Easing.mix(EAVE_Y, y, 0.75f - 0.16f * j) - 0.01f * j, (0.0055f - 0.0009f * j) * sheds);
        }
    }

    private void addRound(ShapeBatch batch, float x, float y, float along, float across, float dirX, float dirY) {
        if (house.cell() > 0) cells.addLoose(batch, x, y);
        else batch.round(house.px(x), house.py(y), along * house.unit(), across * house.unit(), dirX, dirY);
    }

    /** Adds a small puff of snow around {@code x}, {@code y} in the scene, nothing if it is too small to see. */
    void addPuff(float x, float y, float r) {
        if (r > 0.0008f) addRound(light, x, y, r, r, 1, 0);
    }
}
