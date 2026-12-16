// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.haeuschen.animation;

/**
 * The weather the screensaver shows, as Home Assistant's weather entities report it. The sky draws it and the house
 * feels it: rain makes it sad, sun and snow make it happy.
 */
public enum Weather {
    /** No weather to show: none chosen, or its state is not known. The plain night sky. */
    UNKNOWN(Mood.NEUTRAL, Sky.CALM),
    CLEAR_NIGHT(Mood.NEUTRAL, Sky.CALM),
    SUNNY(Mood.HAPPY, Sky.CALM),
    PARTLY_CLOUDY(Mood.NEUTRAL, Sky.CALM),
    CLOUDY(Mood.NEUTRAL, Sky.CALM),
    FOG(Mood.NEUTRAL, Sky.CALM),
    WINDY(Mood.NEUTRAL, Sky.CALM),
    RAIN(Mood.SAD, Sky.CALM),
    POURING(Mood.SAD, Sky.CALM),
    /** Thunder and lightning, drawn with rain whether Home Assistant reports rain or not. */
    STORM(Mood.SAD, Sky.LIGHTNING),
    HAIL(Mood.SAD, Sky.CALM),
    /** Rain and snow together. */
    SLEET(Mood.SAD, Sky.CALM),
    /** Snowflakes the house watches drift down. */
    SNOW(Mood.HAPPY, Sky.FLAKES);

    /** What in the sky the house reacts to, beyond its mood. */
    private enum Sky { CALM, LIGHTNING, FLAKES }

    private final Mood mood;
    private final Sky sky;

    Weather(Mood mood, Sky sky) {
        this.mood = mood;
        this.sky = sky;
    }

    /** How the house feels about this weather. */
    Mood mood() { return mood; }

    /** Whether lightning strikes now and then; the house flinches at each flash. */
    public boolean hasLightning() { return sky == Sky.LIGHTNING; }

    /** Whether the house looks up to follow snowflakes drifting down. */
    boolean gazesUp() { return sky == Sky.FLAKES; }
}
