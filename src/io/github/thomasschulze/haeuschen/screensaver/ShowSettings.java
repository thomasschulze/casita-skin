// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.haeuschen.screensaver;

import io.github.thomasschulze.haeuschen.animation.ShowProgram;
import io.github.thomasschulze.haeuschen.animation.Trick;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/** The screensaver's settings, as the manifest declares them in the group Bildschirmschoner. Immutable. */
public final class ShowSettings {
    /** The manifest key of the rest between two acts, in seconds. */
    public static final String PAUSE_KEY = "saverPause";
    public static final int DEFAULT_PAUSE_SECONDS = 15;
    public static final int MIN_PAUSE_SECONDS = 5;
    public static final int MAX_PAUSE_SECONDS = 120;

    /** Every act on and the default pause: the same program as {@link ShowProgram#DEFAULT}. */
    public static final ShowSettings DEFAULT = from(Collections.<String, Object>emptyMap());

    private final ShowProgram program;

    private ShowSettings(ShowProgram program) { this.program = program; }

    /**
     * From the settings map KS passes to {@code start} and {@code configure}. A missing or bad pause keeps the
     * default and one out of range is held to the range; an act is on unless its switch, under
     * {@link Trick#settingsKey()}, is false.
     */
    public static ShowSettings from(Map<String, Object> settings) {
        Set<Trick> tricks = EnumSet.noneOf(Trick.class);
        for (Trick act : Trick.values()) {
            if (!Boolean.FALSE.equals(settings.get(act.settingsKey()))) tricks.add(act);
        }
        return new ShowSettings(new ShowProgram(tricks, pauseSeconds(settings.get(PAUSE_KEY)) * 1000L));
    }

    /** What the screensaver may play: the acts that are on and the rest between them. */
    public ShowProgram program() { return program; }

    private static int pauseSeconds(Object value) {
        if (!(value instanceof Number)) return DEFAULT_PAUSE_SECONDS;
        double seconds = ((Number) value).doubleValue();
        if (Double.isNaN(seconds)) return DEFAULT_PAUSE_SECONDS;
        return (int) Math.round(Math.max(MIN_PAUSE_SECONDS, Math.min(MAX_PAUSE_SECONDS, seconds)));
    }
}
