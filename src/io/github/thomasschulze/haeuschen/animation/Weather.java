// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.haeuschen.animation;

/**
 * The weather the screensaver shows, as Home Assistant's weather entities report it. The sky draws it and the house
 * feels it: rain makes it sad, sun and snow make it happy.
 */
public enum Weather {
    /** No weather to show: none chosen, or its state is not known. The plain night sky. */
    UNKNOWN(Mood.NEUTRAL, Sky.NIGHT),
    CLEAR_NIGHT(Mood.NEUTRAL, Sky.NIGHT),
    SUNNY(Mood.HAPPY, Sky.DAY),
    PARTLY_CLOUDY(Mood.NEUTRAL, Sky.NIGHT),
    CLOUDY(Mood.NEUTRAL, Sky.NIGHT),
    FOG(Mood.NEUTRAL, Sky.NIGHT),
    WINDY(Mood.NEUTRAL, Sky.NIGHT),
    RAIN(Mood.SAD, Sky.NIGHT),
    POURING(Mood.SAD, Sky.NIGHT),
    /** Thunder and lightning, drawn with rain whether Home Assistant reports rain or not. */
    STORM(Mood.SAD, Sky.LIGHTNING),
    HAIL(Mood.SAD, Sky.NIGHT),
    /** Rain and snow together. */
    SLEET(Mood.SAD, Sky.NIGHT),
    /** Snowflakes the house watches drift down. */
    SNOW(Mood.HAPPY, Sky.FLAKES);

    /**
     * The sky beyond the house's mood: a plain night, the day, or a night with something the house reacts to.
     * Lightning and snowflakes come at night only.
     */
    private enum Sky { NIGHT, DAY, LIGHTNING, FLAKES }

    private final Mood mood;
    private final Sky sky;

    Weather(Mood mood, Sky sky) {
        this.mood = mood;
        this.sky = sky;
    }

    /** How the house feels about this weather. */
    Mood mood() { return mood; }

    /** Whether it is day: a blue sky with the sun, and no stars, moon or shooting stars. Night otherwise. */
    public boolean daytime() { return sky == Sky.DAY; }

    /** Whether lightning strikes now and then; the house flinches at each flash. */
    boolean hasLightning() { return sky == Sky.LIGHTNING; }

    /** Whether the house looks up to follow snowflakes drifting down. */
    boolean gazesUp() { return sky == Sky.FLAKES; }
}
