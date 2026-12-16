// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.haeuschen.screensaver;

import io.github.thomasschulze.haeuschen.animation.ShowProgram;
import io.github.thomasschulze.haeuschen.animation.Trick;
import java.util.Collections;
import java.util.EnumMap;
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
    /** The manifest keys of the switches, one per act. Each is on unless set to false. */
    public static final String CHAT_KEY = "actChat";
    public static final String NAP_KEY = "actNap";
    public static final String SNEEZE_KEY = "actSneeze";
    public static final String DANCE_KEY = "actDance";
    public static final String YAWN_KEY = "actYawn";
    public static final String FLIP_KEY = "actFlip";
    public static final String WINK_KEY = "actWink";
    public static final String SHOOTING_STAR_KEY = "actShootingStar";
    public static final String HICCUP_KEY = "actHiccup";

    /** Every act's switch. Kept complete: the class does not load if an act has no key. */
    static final Map<Trick, String> KEYS;
    static {
        Map<Trick, String> keys = new EnumMap<>(Trick.class);
        keys.put(Trick.CHAT, CHAT_KEY);
        keys.put(Trick.NAP, NAP_KEY);
        keys.put(Trick.SNEEZE, SNEEZE_KEY);
        keys.put(Trick.DANCE, DANCE_KEY);
        keys.put(Trick.YAWN, YAWN_KEY);
        keys.put(Trick.FLIP, FLIP_KEY);
        keys.put(Trick.WINK, WINK_KEY);
        keys.put(Trick.SHOOTING_STAR, SHOOTING_STAR_KEY);
        keys.put(Trick.HICCUP, HICCUP_KEY);
        if (keys.size() != Trick.values().length) throw new IllegalStateException("Every act needs a settings key");
        KEYS = Collections.unmodifiableMap(keys);
    }

    public static final ShowSettings DEFAULT = from(Collections.<String, Object>emptyMap());

    private final ShowProgram program;

    private ShowSettings(ShowProgram program) { this.program = program; }

    /**
     * From the settings map KS passes to {@code start} and {@code configure}. A missing or bad pause keeps the
     * default and one out of range is held to the range; an act is on unless its switch is false.
     */
    public static ShowSettings from(Map<String, Object> settings) {
        Set<Trick> tricks = EnumSet.noneOf(Trick.class);
        for (Map.Entry<Trick, String> act : KEYS.entrySet()) {
            if (!Boolean.FALSE.equals(settings.get(act.getValue()))) tricks.add(act.getKey());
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
