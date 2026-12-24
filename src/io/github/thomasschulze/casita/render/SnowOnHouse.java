// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Easing;
import io.github.thomasschulze.casita.animation.Salt;
import io.github.thomasschulze.casita.animation.SnowCover;
import java.util.Arrays;

/**
 * The snow on Casita's roof: a soft, uneven cap that follows the drawn edge, the slab that slides down a slope, what
 * goes over the eave ({@link SnowSlide}) and the few flakes that settle. On Pixel Casita it is whole cells. At most five
 * fills. Main thread only.
 */
final class SnowOnHouse {
    /** How far out on the body the cap reaches, and how thick it gets, in house widths. */
    static final float REACH = 0.488f, THICK = 0.038f;
    /** At how many places across the roof the cap is measured. */
    private static final int ACROSS = 49;
    /** How much of the way out of the roof the cap grows goes straight up instead. */
    private static final float UPWARD = 0.45f;
    /** How many flakes come down on the roof in turn. */
    private static final int FLAKES = 4;
    private static final float[] ROUND = new float[2 * ACROSS];
    static { Arrays.fill(ROUND, Float.MAX_VALUE); }

    private final ShapeBatch light = new ShapeBatch(), shade = new ShapeBatch();
    private final Rounds rounds = new Rounds();
    private final SnowSlide slide = new SnowSlide(light, shade);
    private final HouseCells cells = new HouseCells();
    private final float[] points = new float[4 * ACROSS];
    /** The roof's edge at each place across, the way the snow grows out of it and how thick it lies there, as a share of {@link #THICK}. */
    private final float[] edgeX = new float[ACROSS], edgeY = new float[ACROSS], outX = new float[ACROSS], outY = new float[ACROSS], thick = new float[ACROSS];
    private HouseSurface house;
    private SnowCover snow;
    /** How far the roof reaches to either side, 1 for a house that is not turned. */
    private float wide;

    /** Draws {@code snow} on {@code house}, {@code seconds} into the show, with flakes that settle while any are {@code falling}. */
    void draw(Painter painter, HouseSurface house, float seconds, SnowCover snow, boolean falling, SnowLook look) {
        this.house = house;
        this.snow = snow;
        wide = house.reachAt(CasitaGeometry.EAVE_Y) / 0.5f;
        float slush = snow.amount() > 0 ? snow.mix(0, 1) / snow.amount() : 0;
        boolean pixels = house.cell() > 0;
        light.start();
        shade.start();
        if (pixels) {
            cells.on(house);
            addCells();
        } else if (measure() > 0.02f) {
            fill(painter, 0.006f, 0.2f, look.shadow(0.24f));
            fill(painter, 0.001f, 1, look.shade());
            fill(painter, Easing.mix(-0.0035f, -0.0045f, slush), 1, look.lit(slush));
        }
        slide.add(house, cells, snow);
        if (falling && house.upright()) for (int i = 0; i < FLAKES; i++) settle(seconds, i);
        shade.paint(painter, !pixels, look.shade());
        light.paint(painter, !pixels, look.lit(slush));
    }

    /** How uneven the top of the {@code n}th cap is over {@code x}, about 1. */
    private static float uneven(float x, int n) {
        float turn = 2.4f * n;
        return 1 + 0.2f * (float) Math.sin(19 * x + 1.3 + turn) + 0.12f * (float) Math.sin(37 * x + 0.4 + 1.7 * turn);
    }

    /** How far the cap hangs over the roof's edge before the house, in soft tongues. */
    private static float hangs(float x) {
        float wave = 0.5f + 0.5f * (float) Math.sin(31 * x + 0.7), small = 0.5f + 0.5f * (float) Math.sin(53 * x + 2.1);
        return 0.005f + 0.011f * wave * wave + 0.006f * small * wave;
    }

    private static float acrossAt(int i) { return REACH * (2f * i / (ACROSS - 1) - 1); }

    /** How thick the snow lies {@code x} from the middle: the cap that grows and, over it, the slab that slid off last. */
    private float thickAt(float x) {
        int side = x < 0 ? 0 : 1;
        float out = Math.abs(x), cap = lying(x, towardTip(snow.load(side), side, out), snow.gone(side));
        // Rounded off over the eave.
        float end = Easing.clamp01((REACH - out) / 0.06f), round = (float) Math.sqrt(end * (2 - end)), since = snow.since(side);
        if (since > SnowSlide.GONE_S || snow.slab(side) == 0) return cap * round;
        // It lets go as it lay, tears off a little below the tip and gets shorter as it goes over the eave.
        float from = out - SnowSlide.slid(since, snow.slushy(side)), torn = Easing.mix(1, Easing.smooth(from / 0.07f), Easing.smooth(since / 0.15f));
        float slab = from < 0 ? 0 : torn * lying(Math.copySign(from, x), towardTip(snow.slab(side), side, from), snow.gone(side) - 1);
        return Math.max(cap, slab * (1 + 0.25f * Easing.smooth(since / 0.4f))) * round;
    }

    /** The {@code load} of {@code side}, {@code out} from the tip, on which it meets the other slope's, which a slab there leaves gradually. */
    private float towardTip(float load, int side, float out) {
        int other = 1 - side;
        float beyond = Math.max(snow.load(other), snow.slab(other) * (1 - Easing.smooth(snow.since(other) / 0.3f)));
        return Easing.mix(beyond, load, Easing.smooth(0.5f + out / 0.12f));
    }

    /** How thick the {@code n}th cap lies over {@code x} with {@code load} of the snow it can carry: in small drifts at first, which grow together, and a little thinner over the tip. */
    private static float lying(float x, float load, int n) {
        float out = Math.abs(x), gaps = 0.5f + 0.3f * (float) Math.sin(29 * x + 0.9 + 2.1 * n) + 0.2f * (float) Math.sin(47 * x + 2.6);
        return load * Easing.smooth((1.9f * load - 0.85f * gaps + 0.1f) / 0.45f) * (0.75f + 0.35f * Easing.smooth(out / 0.12f) - 0.25f * Easing.smooth((out - 0.25f) / 0.2f)) * uneven(x, n);
    }

    /** Looks up the roof's edge and how thick the snow lies on it. Returns the most of that. */
    private float measure() {
        float most = 0;
        for (int i = 0; i < ACROSS; i++) {
            float x = acrossAt(i);
            // Upside down, as in a somersault, it turns its floor up, where none lies.
            boolean lies = house.roofAt(wide * x) && house.alongX() > 0;
            thick[i] = lies ? thickAt(x) : 0;
            if (!lies && i > 0) {
                edgeX[i] = edgeX[i - 1];
                edgeY[i] = edgeY[i - 1];
                outX[i] = outX[i - 1];
                outY[i] = outY[i - 1];
                continue;
            }
            edgeX[i] = house.edgeX();
            edgeY[i] = house.edgeY();
            float x1 = (1 - UPWARD) * house.alongY(), y1 = -(1 - UPWARD) * house.alongX() - UPWARD, length = (float) Math.hypot(x1, y1);
            outX[i] = x1 / length;
            outY[i] = y1 / length;
            most = Math.max(most, thick[i]);
        }
        return most;
    }

    /** Fills the cap from {@code under} its lower edge up to {@code share} of its thickness. */
    private void fill(Painter painter, float under, float share, int argb) {
        for (int i = 0; i < ACROSS; i++) {
            float high = THICK * thick[i] * share, low = -(under + hangs(acrossAt(i)) * Math.min(1, thick[i])) * Easing.clamp01(5 * thick[i]);
            int back = 2 * ACROSS - 1 - i;
            points[2 * i] = house.px(edgeX[i] + outX[i] * high);
            points[2 * i + 1] = house.py(edgeY[i] + outY[i] * high);
            points[2 * back] = house.px(edgeX[i] + outX[i] * low);
            points[2 * back + 1] = house.py(edgeY[i] + outY[i] * low);
        }
        painter.fillRoundedPolygon(points, ROUND, argb);
    }

    /** On Pixel Casita: up to two cells on top of each column. */
    private void addCells() {
        int half = (int) Math.floor(REACH / cells.size());
        for (int column = -half; column < half; column++) {
            int row = cells.rowsIn(column);
            float lies = thickAt(cells.middleOf(column));
            if (row < 0 || lies < 0.25f) continue;
            cells.add(shade, column, row - 1);
            if (lies > 0.55f) cells.add(light, column, row);
        }
    }

    /** A flake comes down on the roof and sinks into the cap. */
    private void settle(double seconds, int i) {
        float period = 3.4f + 1.4f * Easing.noise(i, Salt.SNOW_ROOF);
        rounds.at(seconds, period, 0.27 * i);
        int n = rounds.seed(i);
        float left = period - rounds.age(), x = 0.46f * (2 * Easing.fraction(0.618f * i + 0.37f * rounds.number()) - 1);
        if (left > 2.2f || !house.roofAt(wide * x)) return;
        float up = Math.max(0, left - 0.35f), sway = 0.018f * (float) Math.sin(3.1f * up + n) * Easing.smooth(up / 0.4f);
        float r = (0.005f + 0.0025f * Easing.noise(n, Salt.SNOW_ROOF, 1)) * Easing.smooth(left / 0.35f) * Easing.smooth((2.2f - left) / 0.4f);
        slide.addPuff(house.edgeX() + sway, house.edgeY() - 0.8f * THICK * snow.load(x < 0 ? 0 : 1) - 0.002f - 0.105f * up, r);
    }
}
