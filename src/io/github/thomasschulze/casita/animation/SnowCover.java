// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/**
 * The snow that has gathered on the scene in a frame: on each slope of the roof how thick the cap lies, and the slab that
 * slid off it last with how long ago that was, which is all there is to know to draw the slide; how much of it Pixelguy
 * carries; and how much there is of it elsewhere, by whether it is snow or sleet's slush, so a change of weather never
 * jumps ({@link #slushShare}). Side 0 is the left slope. {@link SnowFollower} carries it from frame to frame. Immutable.
 */
public final class SnowCover {
    /** The seconds since a slab went that never did. */
    static final float LONG_AGO = 1000;
    /** How long after it let go the last of a slab is gone, in seconds. */
    public static final float SLIDES_S = 4;
    /** How thick the cap lies as a show starts, of the thickest it gets, and how thick slush gets, of dry snow. */
    static final float STARTS_AT = 0.8f, SLUSH = 0.5f;
    /** No snow anywhere. */
    public static final SnowCover NONE = new SnowCover(0, 0, new Slope(), new Slope(), 1);

    /** One slope of the roof. Written only as it is made and by the follower, which hands out a copy. */
    static final class Slope {
        float load, slab, since = LONG_AGO;
        int gone;
        boolean slushy;

        /** Whether any lies on it or still slides off it. */
        boolean showing() { return load > 0 || since < SLIDES_S; }

        Slope copy() {
            Slope slope = new Slope();
            slope.load = load;
            slope.slab = slab;
            slope.since = since;
            slope.gone = gone;
            slope.slushy = slushy;
            return slope;
        }
    }

    private final float snow, slush, onPixelguy;
    private final Slope left, right;

    SnowCover(float snow, float slush, Slope left, Slope right, float onPixelguy) {
        this.snow = snow;
        this.slush = slush;
        this.left = left;
        this.right = right;
        this.onPixelguy = onPixelguy;
    }

    /** What {@code weather} leaves on a house that has stood still for a while. */
    public static SnowCover settled(Weather weather) {
        float snow = weather == Weather.SNOW ? 1 : 0, slush = weather == Weather.SLEET ? 1 : 0;
        if (snow + slush == 0) return NONE;
        Slope slope = new Slope();
        slope.load = STARTS_AT * thickest(snow, slush);
        return new SnowCover(snow, slush, slope, slope, 1);
    }

    /** How thick the cap gets, 0 to 1, where there is so much of either. */
    static float thickest(float snow, float slush) { return snow + SLUSH * slush; }

    /** How much dry snow there is and how much slush, 0 to 1 each: less while either comes or goes. */
    public float snow() { return snow; }
    public float slush() { return slush; }
    /** How much of all of it is slush, 0 to 1. */
    public float slushShare() { return amount() > 0 ? slush / amount() : 0; }

    /** How much snow of either kind there is, 0 to 1. */
    public float amount() { return snow + slush; }

    /** Whether there is any left to see. */
    public boolean showing() { return amount() > 0 || left.showing() || right.showing(); }

    /** How thick the cap lies on the slope of {@code side}, 0 (bare) to 1. */
    public float load(int side) { return slope(side).load; }
    /** How thick the slab was that slid off it last. */
    public float slab(int side) { return slope(side).slab; }
    /** How many seconds ago that let go. */
    public float since(int side) { return slope(side).since; }
    /** How many have gone before and with it, so that no two look the same. */
    public int gone(int side) { return slope(side).gone; }
    /** Whether it was heavy slush, which creeps, rather than dry snow. */
    public boolean slushy(int side) { return slope(side).slushy; }

    /** How much of what falls on Pixelguy he still carries, 0 to 1: a tumble shakes it off. */
    public float onPixelguy() { return onPixelguy; }

    private Slope slope(int side) { return side == 0 ? left : right; }
}
