// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Easing;
import io.github.thomasschulze.casita.animation.Salt;
import io.github.thomasschulze.casita.animation.Wetness;
import java.util.Arrays;

/**
 * Water on the glass of the screen, before all else, that rain has left there or mist. Of rain, small drops that land, cling and dry, and a few larger ones that run down it
 * by stops and starts ({@link GlassRunner}), joining the drops on their way and leaving a wet trail and smaller drops. A
 * drop shows the scene upside down, dark at its top and light at its foot. The house's face stays free of them. In
 * mist, beads swell and two drops wipe a way clear. Main thread only.
 */
final class GlassDrops {
    /** The corners of a drop, and of each side of a trail. */
    private static final int CORNERS = 14, TRAIL_POINTS = 6;
    /** How many places across the glass the runners have, more than ever run at once. */
    private static final int LANES = 11;
    /** In how many steps a drop comes and dries, so that it asks for few blends ({@link KeptBlends}); its gleam goes smoothly. */
    private static final int FADES = 16;
    /** Below this size, as a share of the shorter side, a drop is a plain ball; a clinging one gleams more and more between the others. */
    private static final float SMALL = 0.0062f, GLEAMS = 0.007f, GLEAMS_FULLY = 0.0085f;
    /** How the way behind a runner looks. */
    private static final class Way {
        /** How long it takes to dry or to mist over, in seconds; half its width at its end and how much more at its foot, in the runner's radii; and how strong it is half way down and at its foot. */
        final float lasts, narrow, widens, half, foot;

        Way(float lasts, float narrow, float widens, float half, float foot) {
            this.lasts = lasts;
            this.narrow = narrow;
            this.widens = widens;
            this.half = half;
            this.foot = foot;
        }
    }
    private static final Way WET = new Way(2.4f, 0.1f, 0.4f, 0.14f, 0.26f), WIPED = new Way(5.6f, 0.55f, 0.2f, 0.34f, 0.54f);
    /** In the mist: how many beads swell, how fast a drop runs, and how long before the end of its round the last of the way it has wiped goes, in seconds on its clock. */
    private static final int MIST_BEADS = 12;
    private static final float MIST_PACE = 0.62f, MISTS_OVER_S = 1.5f;
    /** How far beside the middle of the face no drop runs, in house widths. */
    private static final float FACE_LANE = 0.45f;
    /** All corners cut as far as they go, so the shapes are round. */
    private static final float[] ROUND = all(CORNERS), ROUND_TRAIL = all(2 * TRAIL_POINTS);
    /** The runners' shape, water that gathers low, and those of the clinging drops, no two of a kind alike. */
    private static final float[] RUNNER = shape(1, 0, 0.74f, 1.08f, 0.16f);
    private static final float[][] CLINGING = {shape(1, 0.05f, 1.04f, 0.94f, 0.06f), shape(2, 0.1f, 0.92f, 1.02f, 0.1f), shape(3, 0.12f, 1.1f, 0.86f, 0.04f)};
    private static final float[] SHARES = {0, 0.3f, 0.58f, 0.86f, 1}, TRAIL_SHARES = {0, 0.6f, 1};

    private final GlassRunner runner = new GlassRunner();
    private final Rounds rounds = new Rounds();
    private final float[] points = new float[2 * CORNERS], trail = new float[4 * TRAIL_POINTS];
    private final ShapeBatch gleams = new ShapeBatch();
    private final int[] body = new int[SHARES.length], faded = new int[SHARES.length], trailColors = new int[TRAIL_SHARES.length];
    private Painter painter;
    private WaterLook look;
    private FigureFit fit;
    private float side, width, height;
    /** What shows where a drop has wiped the mist off, 0 on glass without any. */
    private int clear;

    /** Draws what {@code wet} has left on the glass of {@code screen}, clear of the house's face where {@code fit} places it. */
    void draw(Painter painter, Screen screen, FigureFit fit, Wetness wet, WaterLook look) {
        start(painter, screen, fit, look);
        clear = 0;
        float clinging = wet.mix(10, 18, 18, 10), running = wet.mix(1, 3, 5, 3);
        for (int i = 0; i < clinging; i++) cling(wet.glassSeconds(), i, Rounds.shown(clinging, i));
        for (int i = 0; i < running; i++) run(wet.glassSeconds(), i, Rounds.shown(running, i));
        gleams.paint(painter, true, look.light(0.9f));
    }

    /**
     * Draws what gathers in {@code shown} of all the mist there can be on that glass, {@code seconds} into the show: beads that swell near
     * the edges, and a drop at either side that slowly wipes a way clear, where {@code clear} shows.
     */
    void drawInMist(Painter painter, Screen screen, FigureFit fit, float seconds, float shown, WaterLook look, int clear) {
        start(painter, screen, fit, look);
        this.clear = clear;
        // The gleams of each side in a fill of their own, as one across the whole screen costs more.
        for (int at = 0; at < 2; at++) {
            gleams.start();
            wipe(MIST_PACE * (double) seconds, at, shown);
            for (int i = at; i < MIST_BEADS; i += 2) swell(seconds, i, shown);
            gleams.paint(painter, true, look.light(0.9f));
        }
    }

    private void start(Painter painter, Screen screen, FigureFit fit, WaterLook look) {
        this.painter = painter;
        this.look = look;
        side = screen.side;
        width = screen.width;
        height = screen.height;
        this.fit = fit;
        body[0] = look.dark(0.36f);
        body[1] = look.dark(0.15f);
        body[2] = look.between(0.8f, 0.14f);
        body[3] = look.light(0.72f);
        body[4] = look.light(0.4f);
        gleams.start();
    }

    /** A small drop on the glass, a plain ball, {@code shown} in {@link #FADES} steps. */
    static void small(Painter painter, float x, float y, float r, float shown, WaterLook look) {
        float step = (float) Math.ceil(shown * FADES) / FADES;
        painter.fillBall(x, y, r, 0, 0.8f, look.light(0.68f * step), look.dark(0.3f * step));
    }

    private void cling(double seconds, int i, float shown) {
        float period = 15 + 16 * Easing.noise(i, Salt.GLASS_CLING, 0);
        rounds.at(seconds, period, Easing.noise(i, Salt.GLASS_CLING, 1));
        int n = rounds.seed(i);
        float age = rounds.age(), left = period - age;
        // Spread evenly, so some always lie before the house.
        float size = Easing.noise(n, Salt.GLASS_CLING, 4);
        float x = width * Easing.fraction(i * 0.618f + 0.4f * Easing.noise(n, Salt.GLASS_CLING, 2)), y = height * Easing.noise(n, Salt.GLASS_CLING, 3), r = side * (0.0032f + 0.0085f * size * size * size);
        if (FaceClearance.near(fit, x, y)) return;
        // It lands at once and dries from its edge in.
        float grown = Easing.mix(0.6f, 1, Easing.smooth(age / 0.16f)) * Easing.mix(0.55f, 1, Easing.smooth(left / 5));
        drop(x, y, r * grown, 1, CLINGING[Math.floorMod(n, CLINGING.length)], shown * Easing.smooth(age / 0.1f) * Easing.smooth(left / 2.5f), false);
    }

    /** How many rounds the {@code i}th runner is ahead of the clock. */
    static double ahead(int i) { return 0.618 * i + 0.1 * Easing.noise(i, Salt.GLASS_RUN, 1); }

    /** The place across the glass where the {@code i}th runner comes down in its round of number {@code round}, never that of another that runs at the same time, nor its last one. */
    static int lane(int i, int round) { return Math.floorMod(5 * i + 3 * round, LANES); }

    private void run(double seconds, int i, float shown) {
        float period = GlassRunner.roundSeconds(height / side);
        rounds.at(seconds, period, ahead(i));
        int n = rounds.seed(i);
        float age = rounds.age();
        // Its place lies beside the face, which stays free.
        float free = FACE_LANE * fit.houseWidth(), lane = (lane(i, rounds.number()) + 0.15f + 0.7f * Easing.noise(n, Salt.GLASS_RUN, 2)) / LANES;
        float x0 = 0.03f * width + lane * (0.94f * width - 2 * free), y0 = height * (0.03f + 0.32f * Easing.noise(n, Salt.GLASS_RUN, 4));
        if (x0 > fit.centerX() - free) x0 += 2 * free;
        runDown(n, age, x0, y0, shown);
    }

    /** The drop at the left side of misted glass, or for 1 at its right one. */
    private void wipe(double seconds, int i, float shown) {
        rounds.at(seconds, GlassRunner.roundSeconds(height / side), ahead(i));
        int n = rounds.seed(i);
        float in = side * (0.03f + 0.11f * Easing.noise(n, Salt.GLASS_RUN, 2));
        runDown(n, rounds.age(), i == 0 ? in : width - in, 0.3f * height, shown);
    }

    /** A bead in the mist, near a side, more often near its edge. */
    private void swell(double seconds, int i, float shown) {
        float period = 21 + 11 * Easing.noise(i, Salt.MIST);
        rounds.at(seconds, period, 0.618 * i);
        int n = rounds.seed(i);
        float age = rounds.age(), in = 0.012f + 0.15f * Easing.noise(n, Salt.MIST, 1) * Easing.noise(n, Salt.MIST, 2);
        float x = i % 2 == 0 ? side * in : width - side * in, y = height * (0.25f + 0.72f * Easing.noise(n, Salt.MIST, 3));
        if (FaceClearance.near(fit, x, y)) return;
        float r = side * (0.0028f + 0.0042f * Easing.noise(n, Salt.MIST, 4)) * Easing.smooth(age / 9);
        drop(x, y, r, 1, CLINGING[Math.floorMod(n, CLINGING.length)], shown * Easing.smooth(age / 3) * Easing.smooth((period - age) / 3), false);
    }

    /** The drop of number {@code n} that landed at {@code x0}, {@code y0} {@code age} seconds ago, with its trail and the drops on its way. */
    private void runDown(int n, float age, float x0, float y0, float shown) {
        float r = side * (0.0088f + 0.0042f * Easing.noise(n, Salt.GLASS_RUN, 5));
        runner.on(n, height / side);
        runner.at(age);
        float x = x0 + runner.x() * side, y = y0 + runner.y() * side, joined = runner.joined();
        dropsOnItsWay(n, age, x0, y0, y, r, shown);
        if (clear == 0 && y - 3 * r > height + 0.2f * side) return;
        trail(age, x0, y0, x, y, r, shown);
        runner.at(age - 0.06f);
        float speed = (y - y0 - runner.y() * side) / 0.06f / side, stretch = 1 + Math.min(0.34f, 0.7f * Math.max(0, speed));
        drop(x, y, r * (1 + 0.03f * joined) * Easing.mix(0.55f, 1, Easing.smooth(age / 0.18f)), stretch, RUNNER, shown * Easing.smooth(age / 0.12f), true);
    }

    /** The drops the runner, now at {@code y}, will join where it stops, and the smaller ones it leaves between two stops, which dry. */
    private void dropsOnItsWay(int n, float age, float x0, float y0, float y, float r, float shown) {
        for (int k = 0; k < GlassRunner.STOPS - 1; k++) {
            float x = x0 + runner.aside(k) * side, stop = y0 + runner.leaves(k) * side, small = r * (0.3f + 0.3f * Easing.noise(n * 31 + k, Salt.GLASS_STOP, 3));
            float between = stop - 0.6f * runner.far(k) * side;
            if (stop > height + r) break;
            if (y + 0.95f * r < stop - small) {
                if (k % 2 == 0) drop(x, stop + 0.3f * r, small, 1, CLINGING[k % CLINGING.length], shown * Easing.smooth(age / 0.4f), false);
            } else if (y - 1.6f * r > between) {
                float past = (y - between) / side;
                drop(x, between, 0.6f * small * Easing.mix(1, 0.4f, Easing.clamp01(past * 1.6f)), 1, CLINGING[(k + 1) % CLINGING.length], shown * (1 - Easing.smooth(past * 1.9f)), false);
            }
        }
    }

    /** The wet way behind the runner at {@code x}, {@code y}, as far as it has come while a trail dries: narrow and clear at its end. */
    private void trail(float age, float x0, float y0, float x, float y, float r, float shown) {
        Way way = clear == 0 ? WET : WIPED;
        runner.at(age - way.lasts);
        float topX = x0 + runner.x() * side, topY = y0 + runner.y() * side, bottom = y - 0.95f * r;
        if (bottom - topY < 0.8f * r) return;
        int last = 2 * TRAIL_POINTS - 1;
        for (int k = 0; k < TRAIL_POINTS; k++) {
            float share = k / (TRAIL_POINTS - 1f), half = r * (way.narrow + way.widens * share);
            boolean foot = k == TRAIL_POINTS - 1;
            if (k > 0 && !foot) runner.at(age - way.lasts * (1 - share));
            float middle = foot ? x : x0 + runner.x() * side, at = foot ? bottom : Math.max(topY + 0.05f * k * r, Math.min(bottom, y0 + runner.y() * side));
            trail[2 * k] = middle + half;
            trail[2 * k + 1] = at;
            trail[2 * (last - k)] = middle - half;
            trail[2 * (last - k) + 1] = at;
        }
        float strength = shown * Easing.smooth((bottom - topY) / (5 * r));
        // Its next round begins on misted glass.
        if (clear != 0) strength *= Easing.smooth((GlassRunner.roundSeconds(height / side) - age) / MISTS_OVER_S);
        trailColors[0] = trailColor(0);
        trailColors[1] = trailColor(way.half * strength);
        trailColors[2] = trailColor(way.foot * strength);
        painter.fillRoundedPolygonGradient(trail, ROUND_TRAIL, topX, topY, topX, bottom, trailColors, TRAIL_SHARES);
    }

    private int trailColor(float opacity) { return clear == 0 ? look.light(opacity) : Colors.fade(clear, opacity); }

    /** One drop with its middle at {@code x}, {@code y} and {@code r} large, {@code stretch} as long and as much narrower, {@code shown} strong; one that {@code runs} darkens what is behind it. */
    private void drop(float x, float y, float r, float stretch, float[] shape, float shown, boolean runs) {
        if (shown <= 0.01f || y - 2 * r > height) return;
        if (runs) painter.fillGlow(x, y + 0.25f * r, 1.5f * r * stretch, look.dark(0.26f * shown));
        float step = (float) Math.ceil(shown * FADES) / FADES;
        if (r < SMALL * side) {
            small(painter, x, y, r, shown, look);
            return;
        }
        float wide = r / (float) Math.sqrt(stretch), high = r * stretch;
        for (int k = 0; k < CORNERS; k++) {
            points[2 * k] = x + wide * shape[2 * k];
            points[2 * k + 1] = y + high * shape[2 * k + 1];
        }
        for (int k = 0; k < body.length; k++) faded[k] = Colors.fade(body[k], step);
        painter.fillRoundedPolygonGradient(points, ROUND, x, y - 1.05f * high, x, y + 1.05f * high, faded, SHARES);
        float gleam = runs ? 1 : Easing.smooth((r / side - GLEAMS) / (GLEAMS_FULLY - GLEAMS));
        // All gleams take one color, so a weak one is smaller, not paler.
        float size = (float) Math.sqrt(gleam * shown);
        gleams.round(x - 0.31f * wide, y - 0.46f * high, 0.19f * wide * size, 0.16f * high * size, 1, 0);
    }

    private static float[] all(int corners) {
        float[] cuts = new float[corners];
        Arrays.fill(cuts, Float.MAX_VALUE);
        return cuts;
    }

    /** A drop's corners around its middle, {@code wide} and {@code tall} in radii, uneven by {@code uneven} in the way {@code turn} gives and {@code low} fuller at its foot. */
    private static float[] shape(float turn, float uneven, float wide, float tall, float low) {
        float[] corners = new float[2 * CORNERS];
        for (int k = 0; k < CORNERS; k++) {
            double angle = 2 * Math.PI * k / CORNERS, down = Math.sin(angle);
            double out = 1.03 * (1 + uneven * (0.6 * Math.sin(2 * angle + 1.7 * turn) + 0.4 * Math.sin(3 * angle + 2.9 * turn)));
            corners[2 * k] = (float) (wide * out * Math.cos(angle) * (1 + low * down));
            corners[2 * k + 1] = (float) (tall * out * down);
        }
        return corners;
    }
}
