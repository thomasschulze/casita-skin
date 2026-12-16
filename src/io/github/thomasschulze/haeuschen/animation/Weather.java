// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.haeuschen.animation;

/**
 * The weather the screensaver shows, as Home Assistant's weather entities report it. The sky draws it and the house
 * feels it: rain makes it sad, sun and snow make it happy.
 */
public enum Weather {
    /** No weather to show: none chosen, or its state is not known. The plain night sky. */
    UNKNOWN(Mood.NEUTRAL),
    CLEAR_NIGHT(Mood.NEUTRAL),
    SUNNY(Mood.HAPPY),
    PARTLY_CLOUDY(Mood.NEUTRAL),
    CLOUDY(Mood.NEUTRAL),
    FOG(Mood.NEUTRAL),
    WINDY(Mood.NEUTRAL),
    RAIN(Mood.SAD),
    POURING(Mood.SAD),
    /** Thunder and lightning, with or without rain. */
    STORM(Mood.SAD),
    HAIL(Mood.SAD),
    /** Rain and snow together. */
    SLEET(Mood.SAD),
    SNOW(Mood.HAPPY);

    private final Mood mood;

    Weather(Mood mood) { this.mood = mood; }

    /** How the house feels about this weather. */
    Mood mood() { return mood; }
}
