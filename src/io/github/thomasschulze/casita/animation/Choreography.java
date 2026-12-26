// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/**
 * How one of the screensaver's acts plays. Over its length it tells the house's own animator which phase to
 * play, then shapes the resulting pose on top. The shaping eases in and out, so the act starts and ends with the
 * house at rest. Stateless: everything follows from how far into the act a frame is.
 */
interface Choreography {
    long durationMillis();

    /** The phase the house's animator plays {@code ms} into the act. Awake and content unless the act says more. */
    default Phase phaseAt(long ms) { return Phase.IDLE; }

    /** The pretend voice level {@code ms} into the act, for listening and speaking. */
    default float levelAt(long ms) { return 0; }

    /** Shapes the animator's pose {@code ms} into the act. */
    default void shape(long ms, Pose.Builder pose) {}

    /** How far a shooting star has crossed the sky {@code ms} into the act, 0 to 1, or {@link ShowFrame#NO_SHOOTING_STAR}. */
    default float shootingStarAt(long ms) { return ShowFrame.NO_SHOOTING_STAR; }

    /** Pixelguy in front of the house {@code ms} into the act, or {@link Pixelguy#NONE}. */
    default Pixelguy pixelguyAt(long ms) { return Pixelguy.NONE; }

    /** The rope hanging over the house {@code ms} into the act, or {@link Rope#NONE}. */
    default Rope ropeAt(long ms) { return Rope.NONE; }

    /** Pixelguy's parachute {@code ms} into the act, or {@link Parachute#NONE}. */
    default Parachute parachuteAt(long ms) { return Parachute.NONE; }

    /** The spell Pixelguy casts on the house {@code ms} into the act, or {@link Spell#NONE}. */
    default Spell spellAt(long ms) { return Spell.NONE; }

    /** Pixelguy's sports car in front of the house {@code ms} into the act, or {@link SportsCar#NONE}. */
    default SportsCar sportsCarAt(long ms) { return SportsCar.NONE; }

    /** The other sports car, in front of all else in the scene, {@code ms} into the act, or {@link SportsCar#NONE}. */
    default SportsCar otherCarAt(long ms) { return SportsCar.NONE; }

    /**
     * How far the house's eyes follow the flakes {@code ms} into the act while it snows, 0 to 1 (see {@link
     * WeatherOverlay}); 0 leaves them to the act.
     */
    default float flakeGazeAt(long ms) { return 0; }

    /** The mood the act shows: it plays only in weather that brings that mood, or in any weather if it is neutral. */
    default Mood mood() { return Mood.NEUTRAL; }

    /** Whether the act needs the night sky, as one about a shooting star does; until the stars are out ({@link SunPosition#hasNightSky()}) it is not played. */
    default boolean needsNightSky() { return false; }

    /** Whether the act plays during the night rest, when the house mostly sleeps and wakes only for such quiet acts. */
    default boolean playsDuringNightRest() { return false; }

    /** How the act goes with music: whether it is a dance, and whether it plays only while music plays. */
    default MusicRole musicRole() { return MusicRole.NOT_A_DANCE; }
}
