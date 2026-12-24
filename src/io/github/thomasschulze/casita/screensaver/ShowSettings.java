// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.screensaver;

import io.github.thomasschulze.casita.animation.ShowProgram;
import io.github.thomasschulze.casita.animation.Act;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/** The screensaver's settings, as the manifest declares them in the group Screensaver. Immutable. */
public final class ShowSettings {
    /** The manifest key of the pause between two acts, in seconds. */
    public static final String PAUSE_KEY = "saverPause";
    public static final int DEFAULT_PAUSE_SECONDS = 15;
    public static final int MIN_PAUSE_SECONDS = 5;
    public static final int MAX_PAUSE_SECONDS = 120;
    /** The manifest keys of the night rest: whether the house mostly sleeps at night, and from and until which hour. */
    public static final String NIGHT_REST_KEY = "nightRest";
    public static final String NIGHT_FROM_KEY = "nightFrom";
    public static final String NIGHT_UNTIL_KEY = "nightUntil";
    public static final int DEFAULT_NIGHT_FROM_HOUR = 22;
    public static final int DEFAULT_NIGHT_UNTIL_HOUR = 7;
    /** The manifest key of the switch that shows the moon as it is seen south of the equator and has the seasons half a year on. */
    public static final String SOUTHERN_HEMISPHERE_KEY = "southernHemisphere";

    /**
     * Every act on and the default pause, the same program as {@link ShowProgram#DEFAULT}, the night rest from 22 until
     * 7 o'clock and the moon and the seasons as the north has them: what an empty settings map gives.
     */
    public static final ShowSettings DEFAULT = from(Collections.<String, Object>emptyMap());

    private final ShowProgram program;
    private final NightHours nightRest;
    private final boolean southernHemisphere;

    private ShowSettings(ShowProgram program, NightHours nightRest, boolean southernHemisphere) {
        this.program = program;
        this.nightRest = nightRest;
        this.southernHemisphere = southernHemisphere;
    }

    /**
     * From the settings map KS passes to {@code start} and {@code configure}. A missing or bad pause keeps the
     * default and one out of range is held to the range; an act is on unless its switch, under
     * {@link Act#settingsKey()}, is false. The night rest is on unless switched off; a missing or bad hour keeps
     * its default, and a fraction is rounded. The moon and the seasons are the north's unless the switch for the south is true. No
     * map at all, {@code null}, gives {@link #DEFAULT}.
     */
    public static ShowSettings from(Map<String, Object> settings) {
        if (settings == null) return DEFAULT;
        Set<Act> acts = EnumSet.noneOf(Act.class);
        for (Act act : Act.values()) {
            if (!Boolean.FALSE.equals(settings.get(act.settingsKey()))) acts.add(act);
        }
        NightHours nightRest = Boolean.FALSE.equals(settings.get(NIGHT_REST_KEY)) ? NightHours.NONE
                : NightHours.between(hour(settings.get(NIGHT_FROM_KEY), DEFAULT_NIGHT_FROM_HOUR), hour(settings.get(NIGHT_UNTIL_KEY), DEFAULT_NIGHT_UNTIL_HOUR));
        return new ShowSettings(new ShowProgram(acts, pauseSeconds(settings.get(PAUSE_KEY)) * 1000L), nightRest,
                Boolean.TRUE.equals(settings.get(SOUTHERN_HEMISPHERE_KEY)));
    }

    /** What the screensaver may play: the acts that are on and the pause between them. */
    public ShowProgram program() { return program; }

    /** The hours of the night rest, when the house mostly sleeps: {@link NightHours#NONE} with the night rest off. */
    public NightHours nightRest() { return nightRest; }

    /** Whether the moon is shown as it is seen south of the equator, and the seasons are half a year on. */
    public boolean southernHemisphere() { return southernHemisphere; }

    private static int hour(Object value, int fallback) {
        if (!(value instanceof Number)) return fallback;
        double hour = ((Number) value).doubleValue();
        if (Double.isNaN(hour) || hour < 0 || hour > 23.5) return fallback;
        return (int) Math.min(23, Math.round(hour));
    }

    private static int pauseSeconds(Object value) {
        if (!(value instanceof Number)) return DEFAULT_PAUSE_SECONDS;
        double seconds = ((Number) value).doubleValue();
        if (Double.isNaN(seconds)) return DEFAULT_PAUSE_SECONDS;
        return (int) Math.round(Math.max(MIN_PAUSE_SECONDS, Math.min(MAX_PAUSE_SECONDS, seconds)));
    }
}
