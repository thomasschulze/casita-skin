// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/**
 * Carries the {@link SnowCover} from frame to frame. It comes and goes within {@link #COMES} seconds of a change of
 * weather, and the cap on the roof grows as long as it snows. A slope lets go of its cap when the house hops, shakes or
 * turns, when it leans to that side, and of itself after a while; soon after, it starts to grow again. Only when a slab lets
 * go depends on the frames before it: how it slides follows from the time since then. Not thread safe.
 */
final class SnowFollower {
    /** How many seconds a change of weather takes to show in how much falls and lies. */
    static final float COMES = 8;
    /** How fast the cap grows, as the seconds it takes to about two thirds of its thickness, and how long a full one melts. */
    private static final float GROWS = 13, MELTS = 10;
    /** How long a slope stays bare after a slab, in seconds, and the least of a cap that slides. */
    private static final float BARE_S = 0.8f, LEAST_SLAB = 0.14f;
    /** How fast the house moves, in house widths a second, and how far it leans, in degrees, when the snow lets go. */
    private static final float SHAKEN = 0.55f, LEANS = 7.5f;
    /** How much of its bend counts as a lean. */
    private static final float BEND = 0.7f;
    /** How long slush and dry snow lie at least before they slip of themselves, and how much longer at the most, in seconds. */
    private static final float SLUSH_LIES = 7, SLUSH_LONGER = 7, SNOW_LIES = 50, SNOW_LONGER = 40;
    /** How fast a tumble shakes the snow off Pixelguy, in shares a second, and how fast it gathers on him again, in seconds. */
    private static final float SHAKES_OFF = 5, GATHERS = 2.5f;

    private final SnowCover.Slope[] slopes = {new SnowCover.Slope(), new SnowCover.Slope()};
    /** How long each slope's cap has lain. */
    private final float[] lain = new float[2];
    private float snow, slush, onPixelguy = 1;
    private Pose last;

    /** The snow {@code step} seconds after the last frame, {@code seconds} into the show, the house in {@code pose} and {@code guy} before it, {@code sheltered} under his parachute; as the show starts, all that {@code weather} leaves. */
    SnowCover follow(Weather weather, float seconds, float step, Pose pose, Pixelguy guy, boolean sheltered) {
        float toSnow = weather == Weather.SNOW ? 1 : 0, toSlush = weather == Weather.SLEET ? 1 : 0;
        if (last == null || seconds == 0 && step == 0) {
            snow = toSnow;
            slush = toSlush;
            onPixelguy = sheltered ? 0 : 1;
            for (int side = 0; side < 2; side++) {
                slopes[side] = new SnowCover.Slope();
                slopes[side].load = SnowCover.STARTS_AT * SnowCover.thickest(snow, slush);
                // The two do not slip together.
                lain[side] = side == 0 ? SLUSH_LIES / 2 : 0;
            }
        } else {
            step = Math.max(0, step);
            snow = toward(snow, toSnow, step / COMES);
            slush = toward(slush, toSlush, step / COMES);
            float speed = HouseMotion.speed(last, pose, step), lean = pose.tilt() + BEND * pose.bend();
            for (int side = 0; side < 2; side++) follow(side, step, speed > SHAKEN || (side == 0 ? -lean : lean) > LEANS);
            // Under it he is as bare as he is dry.
            if (sheltered) onPixelguy = 0;
            else if (!guy.showing()) onPixelguy = 1;
            else if (tumbles(guy.move())) onPixelguy = Math.max(0, onPixelguy - SHAKES_OFF * step);
            else onPixelguy += (1 - onPixelguy) * Math.min(1, step / GATHERS);
        }
        last = pose;
        SnowCover cover = new SnowCover(snow, slush, slopes[0].copy(), slopes[1].copy(), onPixelguy);
        return cover.showing() ? cover : SnowCover.NONE;
    }

    private void follow(int side, float step, boolean shaken) {
        SnowCover.Slope slope = slopes[side];
        float thickest = SnowCover.thickest(snow, slush);
        boolean slushy = slush > snow;
        slope.since = Math.min(SnowCover.LONG_AGO, slope.since + step);
        lain[side] += step;
        float noise = Easing.noise(2 * slope.gone + side, Salt.SNOW_SLIPS), lies = slushy ? SLUSH_LIES + SLUSH_LONGER * noise : SNOW_LIES + SNOW_LONGER * noise;
        if (slope.load > LEAST_SLAB && (shaken || lain[side] > lies)) {
            slope.slab = slope.load;
            slope.slushy = slushy;
            slope.load = slope.since = lain[side] = 0;
            slope.gone++;
        }
        if (slope.load > thickest) slope.load = Math.max(thickest, slope.load - step / MELTS);
        else if (!shaken && slope.since > BARE_S) slope.load += (thickest - slope.load) * Math.min(1, step / GROWS);
    }

    private static float toward(float from, float to, float by) { return from < to ? Math.min(to, from + by) : Math.max(to, from - by); }

    /** Whether he throws himself about so that no snow stays on him. */
    private static boolean tumbles(Pixelguy.Move move) {
        switch (move) {
            case CARTWHEEL: case FLICK_FLACK: case SOMERSAULT: case TOSSED: case LEAP: case LAND: case SKID: case HEELFLIP: return true;
            default: return false;
        }
    }
}
