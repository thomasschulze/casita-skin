// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/**
 * How wet the rain has made the scene and the glass before it in a frame, and which rain did: every weather that rains
 * holds a share of it, together 1 when wet through and 0 when dry, so what a rain leaves is mixed from what each would
 * ({@link #mix}) and a change of weather never jumps. It carries the clocks of what runs down: the glass's, which runs
 * faster the harder it rains, and the house's, which also runs ahead while the house moves and so shakes the water off.
 * Neither ever runs back. {@link WetnessFollower} carries it from frame to frame. Immutable.
 */
public final class Wetness {
    /** All dry. */
    public static final Wetness DRY = new Wetness(0, 0, 0, 0, 0, 0);

    private final float sleet, rain, pouring, storm;
    private final double glassSeconds, houseSeconds;

    Wetness(float sleet, float rain, float pouring, float storm, double glassSeconds, double houseSeconds) {
        this.sleet = sleet;
        this.rain = rain;
        this.pouring = pouring;
        this.storm = storm;
        this.glassSeconds = glassSeconds;
        this.houseSeconds = houseSeconds;
    }

    /** As wet as {@code weather} makes it in the end, {@code seconds} into a show that has seen no other and a house that has not moved. */
    public static Wetness settled(Weather weather, float seconds) {
        Wetness wet = of(weather);
        return wet.showing() ? wet.at((double) seconds * wet.glassPace(), (double) seconds * wet.housePace()) : DRY;
    }

    /** Wet through by {@code weather}, or {@link #DRY} if it does not rain. */
    static Wetness of(Weather weather) {
        switch (weather) {
            case SLEET: return new Wetness(1, 0, 0, 0, 0, 0);
            case RAIN: return new Wetness(0, 1, 0, 0, 0, 0);
            case POURING: return new Wetness(0, 0, 1, 0, 0, 0);
            case STORM: return new Wetness(0, 0, 0, 1, 0, 0);
            default: return DRY;
        }
    }

    /** The same wetness with its clocks there. */
    Wetness at(double glass, double house) { return new Wetness(sleet, rain, pouring, storm, glass, house); }

    /** What each rain leaves, mixed as each has a share in the wetness: that of one that has rained long enough, less while it comes or dries, 0 when dry. */
    public float mix(float inSleet, float inRain, float inPouring, float inStorm) {
        return sleet * inSleet + rain * inRain + pouring * inPouring + storm * inStorm;
    }

    /** How wet it is, 0 (dry) to 1. */
    public float amount() { return mix(1, 1, 1, 1); }

    /** Whether there is any water left to see. */
    public boolean showing() { return amount() > 0; }

    /** The seconds on the clock of what runs down the glass. */
    public double glassSeconds() { return glassSeconds; }

    /** The seconds on the clock of what clings to the house. */
    public double houseSeconds() { return houseSeconds; }

    /** How many seconds the glass's clock runs in one, and the house's at rest. */
    float glassPace() { return showing() ? mix(1, 1, 1.5f, 1.4f) / amount() : 1; }
    float housePace() { return showing() ? mix(0.7f, 1, 1.6f, 1.5f) / amount() : 1; }
}
