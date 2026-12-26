// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/**
 * What gives each irregular thing a pattern of its own in {@link Easing#noise(int, Salt)}. Every number taken is listed
 * here, as two things on the same number would move in lockstep: a new thing adds a constant with numbers still free,
 * which SaltTest checks. Changing a number changes the picture.
 */
public enum Salt {
    /** The clouds of light in the Milky Way's band. */
    BAND_CLOUD_PLACE(1), BAND_CLOUD_SIZE(2), BAND_CLOUD_LIGHT(27),
    /** How far the shooting star's sparks fly. */
    SPARK_FLIGHT(5),
    /** When lightning strikes, and the shape of its bolt. */
    STRIKE(7),
    BOLT_ZIGZAG(9), BOLT_WANDER(10), BOLT_SIDE(11), BOLT_PLACE(12), BOLT_JAG(13), BOLT_LEAN(14), BOLT_LENGTH(15), BOLT_FORK(16),
    /** The sun's and the moon's moments. */
    SKY_MOMENT_TIMING(17), SKY_MOMENT_DIRECTION(18), SKY_MOMENT_STRENGTH(19),
    /** The raindrops' falls and sizes, and the fine rain far off. */
    RAIN_FALLS(21, 3), RAIN_SIZE(24), RAIN_VEIL(31, 3, 3),
    /** How the clouds' billows swell. */
    CLOUD_SWELL(25),
    /** How the sun's rays breathe. */
    SUN_BREATH(26),
    /** The snowflakes, and the two fields of dust far off. */
    SNOW_X(41), SNOW_START(42), SNOW_PACE(43), SNOW_SIZE(44), SNOW_SWAY(45), FAR_DUST(51, 2, 3), NEAR_DUST(53, 2, 3),
    /** The hailstones, and the pellets far off. */
    HAIL_SIZE(61), HAIL_TUMBLE(62), HAIL_PHASE(65), HAIL_FALLS(66, 3), HAIL_PELLETS(63, 2, 3),
    /** Sleet's wet flakes, and the specks far off. */
    WET_FLAKE_SIZE(71), WET_FLAKE_TURN(72), WET_FLAKE_FALLS(75, 3), WET_SPECKS(73, 2, 3),
    /** The ribbons of wind. */
    RIBBON_PLACE(81), RIBBON_HEIGHT(82), RIBBON_SHAPE(83),
    /** The leaves in the wind. */
    LEAF_START(91), LEAF_LANE(92), LEAF_SIZE(93), LEAF_TUMBLE(94),
    /** Which season each of them is of, which of that season's kinds it is, and which of them fly at all in autumn and in winter. */
    LEAF_SEASON(601), LEAF_KIND(602), LEAF_FLIES(603),
    /** The season of the single leaf on a calm day, and where it falls. */
    LONE_LEAF(605, 2),
    /** Where the eyes wander while Casita is idle, and their blinks. */
    IDLE_GLANCE(0x1D1E, 5),
    /** How the breaths and the sways of a house at rest come unevenly, each {@link Loop} its own way. */
    IDLE_BREATH(101, 2), IDLE_SWAY(103, 2), LISTENING_SWAY(105, 2), THINKING_SWAY(107, 2), SPEAKING_SWAY(109, 2),
    SLEEPING_BREATH(111, 2), DOZING_BREATH(113, 2), DOZING_SWAY(115, 2),
    /** Where the sparks of Pixelguy's spell trail his hands, gather in a ball and burst on the house. */
    SPELL_TRAIL(121), SPELL_BALL(123, 2), SPELL_BURST(125),
    /** The drops that cling to the glass, and those that run down it with their stops. */
    GLASS_CLING(401, 5), GLASS_RUN(411, 6), GLASS_STOP(421, 4),
    /** The rain on the scene: its splashes, the beads and the runs on the house, its drips and the water on pixel sprites. */
    WET_SPLASH(431, 7), WET_BEAD(441, 2), WET_RUN(451, 6), WET_DRIP(461, 4), WET_SPRITE(471, 7),
    /** When the snow slips off the roof, how it falls apart, the flakes on the roof and on the glass, and the patches on pixel sprites. */
    SNOW_SLIPS(501), SNOW_LUMP(502, 7), SNOW_ROOF(509, 2), SNOW_GLASS(511, 6), SNOW_SPRITE(521),
    /** The hailstones that hop off the roof, off the glass and off pixel sprites. */
    HAIL_ROOF(531, 5), HAIL_GLASS(541, 5), HAIL_SPRITE(551, 5),
    /** The fog: its dew on the house and on pixel sprites, and the drops on the misted glass. */
    DEW(561, 6), MIST(571, 5),
    /** The leaves that stick to the house and the glass, and those on pixel sprites. */
    STUCK_LEAF(581, 5);

    /** How far apart the rows of one constant are. */
    private static final int ROW = 100;

    private final int first, count, rows;

    Salt(int first) { this(first, 1); }

    /** Takes {@code count} numbers from {@code first} on. */
    Salt(int first, int count) { this(first, count, 1); }

    /** Takes {@code count} numbers from {@code first} on, and as many again 100 higher for each further one of {@code rows}. */
    Salt(int first, int count, int rows) {
        this.first = first;
        this.count = count;
        this.rows = rows;
    }

    /** How many numbers it takes in each row. */
    public int count() { return count; }
    int rows() { return rows; }

    /** Its {@code k}th number in {@code row}, both counted from 0. */
    int number(int k, int row) {
        if (k < 0 || k >= count || row < 0 || row >= rows) throw new IllegalArgumentException(this + " has no number " + k + " in row " + row);
        return first + k + ROW * row;
    }
}
