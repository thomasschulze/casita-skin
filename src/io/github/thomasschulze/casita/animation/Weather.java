// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

import java.util.Optional;

/**
 * The weather the screensaver shows, as Home Assistant's weather entities report it. The sky draws it by day and at
 * night (see {@link Daylight}) and the house feels it: rain makes it sad, sun and snow make it happy,
 * which it shows in an act now and then (see {@link Trick#suits}).
 */
public enum Weather {
    /** No weather to show: none chosen, or its state is not known. The plain sky. */
    UNKNOWN(Mood.NEUTRAL, Sky.PLAIN),
    /** A clear sky, which Home Assistant reports only at night. */
    CLEAR_NIGHT(Mood.NEUTRAL, Sky.PLAIN, Daylight.NIGHT),
    /** A clear sky, which Home Assistant reports only by day. */
    SUNNY(Mood.HAPPY, Sky.PLAIN, Daylight.DAY),
    PARTLY_CLOUDY(Mood.NEUTRAL, Sky.PLAIN),
    CLOUDY(Mood.NEUTRAL, Sky.PLAIN),
    FOG(Mood.NEUTRAL, Sky.PLAIN),
    WINDY(Mood.NEUTRAL, Sky.PLAIN),
    RAIN(Mood.SAD, Sky.PLAIN),
    POURING(Mood.SAD, Sky.PLAIN),
    /** Thunder and lightning, drawn with rain whether Home Assistant reports rain or not. */
    STORM(Mood.SAD, Sky.LIGHTNING),
    HAIL(Mood.SAD, Sky.PLAIN),
    /** Rain and snow together. */
    SLEET(Mood.SAD, Sky.PLAIN),
    /** Snowflakes the happy house watches drift down. */
    SNOW(Mood.HAPPY, Sky.FLAKES);

    /** The sky beyond the house's mood: plain, or with something the house reacts to. */
    private enum Sky { PLAIN, LIGHTNING, FLAKES }

    private final Mood mood;
    private final Sky sky;
    /** The time of day the weather tells, or null for weather that comes by day and at night alike. */
    private final Daylight daylight;

    Weather(Mood mood, Sky sky) { this(mood, sky, null); }

    Weather(Mood mood, Sky sky, Daylight daylight) {
        this.mood = mood;
        this.sky = sky;
        this.daylight = daylight;
    }

    /** How the house feels about this weather. */
    Mood mood() { return mood; }

    /**
     * The time of day the weather itself tells: day when sunny, night when clear at night, as Home Assistant reports
     * them by the sun. Empty for every other weather, which comes by day and at night alike.
     */
    public Optional<Daylight> daylight() { return Optional.ofNullable(daylight); }

    /** Whether lightning strikes now and then; the house flinches at each flash. */
    boolean hasLightning() { return sky == Sky.LIGHTNING; }

    /** Whether there are snowflakes for the house to look up at, as far as its act lets it. */
    boolean gazesUp() { return sky == Sky.FLAKES; }
}
