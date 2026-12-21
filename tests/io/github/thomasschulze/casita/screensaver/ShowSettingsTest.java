// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.screensaver;

import io.github.thomasschulze.casita.animation.ShowProgram;
import io.github.thomasschulze.casita.animation.Trick;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;

public final class ShowSettingsTest {
    public static void main(String[] args) {
        defaultsPlayEveryActEvery15Seconds();
        switchesTurnActsOff();
        holdsThePauseToItsRange();
        readsTheNightsRest();
        nightHoursMayWrapMidnight();
        seesTheMoonFromTheNorthUnlessSwitched();
        System.out.println("ShowSettingsTest passed");
    }

    static Map<String, Object> map(Object... pairs) {
        Map<String, Object> value = new HashMap<>();
        for (int i = 0; i < pairs.length; i += 2) value.put((String) pairs[i], pairs[i + 1]);
        return value;
    }

    static void defaultsPlayEveryActEvery15Seconds() {
        assert ShowSettings.DEFAULT.program().tricks().equals(EnumSet.allOf(Trick.class));
        assert ShowSettings.DEFAULT.program().restMillis() == 15_000;
        assert ShowSettings.DEFAULT.program().tricks().equals(ShowProgram.DEFAULT.tricks())
                && ShowSettings.DEFAULT.program().restMillis() == ShowProgram.DEFAULT.restMillis() : "the settings' default is the animator's";
        assert ShowSettings.DEFAULT_PAUSE_SECONDS * 1000L == ShowProgram.DEFAULT.restMillis();
        java.util.Set<String> keys = new java.util.HashSet<>();
        for (Trick act : Trick.values()) assert act.settingsKey().matches("act[A-Z][A-Za-z]+") && keys.add(act.settingsKey()) : act;
    }

    static void switchesTurnActsOff() {
        ShowSettings some = ShowSettings.from(map(Trick.FLIP.settingsKey(), false, Trick.SNEEZE.settingsKey(), false, Trick.WINK.settingsKey(), true,
                Trick.DANCE.settingsKey(), "nonsense"));
        assert some.program().tricks().equals(EnumSet.complementOf(EnumSet.of(Trick.FLIP, Trick.SNEEZE))) : some.program().tricks();
        Map<String, Object> allOff = new HashMap<>();
        for (Trick act : Trick.values()) allOff.put(act.settingsKey(), false);
        assert ShowSettings.from(allOff).program().tricks().isEmpty();
    }

    static void holdsThePauseToItsRange() {
        assert ShowSettings.from(map(ShowSettings.PAUSE_KEY, 40.0)).program().restMillis() == 40_000;
        assert ShowSettings.from(map(ShowSettings.PAUSE_KEY, 2)).program().restMillis() == ShowSettings.MIN_PAUSE_SECONDS * 1000L;
        assert ShowSettings.from(map(ShowSettings.PAUSE_KEY, 999)).program().restMillis() == ShowSettings.MAX_PAUSE_SECONDS * 1000L;
        assert ShowSettings.from(map(ShowSettings.PAUSE_KEY, Double.NaN)).program().restMillis() == 15_000;
        assert ShowSettings.from(map(ShowSettings.PAUSE_KEY, "30")).program().restMillis() == 15_000;
        assert ShowSettings.from(Collections.<String, Object>emptyMap()).program().restMillis() == 15_000;
        assert ShowSettings.from(null) == ShowSettings.DEFAULT : "no map, the defaults";
    }

    static void readsTheNightsRest() {
        assert ShowSettings.DEFAULT.nightRest().equals(NightHours.between(22, 7)) : ShowSettings.DEFAULT.nightRest();
        assert ShowSettings.from(map(ShowSettings.NIGHT_REST_KEY, false)).nightRest() == NightHours.NONE;
        assert ShowSettings.from(map(ShowSettings.NIGHT_FROM_KEY, 23.0, ShowSettings.NIGHT_UNTIL_KEY, 6)).nightRest().equals(NightHours.between(23, 6));
        assert ShowSettings.from(map(ShowSettings.NIGHT_FROM_KEY, 20.6)).nightRest().fromHour() == 21 : "rounded";
        assert ShowSettings.from(map(ShowSettings.NIGHT_FROM_KEY, 30, ShowSettings.NIGHT_UNTIL_KEY, "5")).nightRest().equals(NightHours.between(22, 7))
                : "bad hours keep their defaults";
        assert ShowSettings.from(map(ShowSettings.NIGHT_FROM_KEY, -1, ShowSettings.NIGHT_UNTIL_KEY, Double.NaN)).nightRest().equals(NightHours.between(22, 7));
        assert ShowSettings.from(map(ShowSettings.NIGHT_FROM_KEY, 5, ShowSettings.NIGHT_UNTIL_KEY, 5)).nightRest() == NightHours.NONE : "the same hour twice: no night";
    }

    static void seesTheMoonFromTheNorthUnlessSwitched() {
        assert !ShowSettings.DEFAULT.southernHemisphere() && !ShowSettings.from(null).southernHemisphere();
        assert ShowSettings.from(map(ShowSettings.SOUTHERN_HEMISPHERE_KEY, true)).southernHemisphere();
        for (Object other : new Object[] {false, null, "true", 1, "nonsense"}) {
            assert !ShowSettings.from(map(ShowSettings.SOUTHERN_HEMISPHERE_KEY, other)).southernHemisphere() : "only true turns it on, not " + other;
        }
    }

    static void nightHoursMayWrapMidnight() {
        NightHours late = NightHours.between(22, 7);
        assert late.contains(22 * 60) && late.contains(23 * 60 + 59) && late.contains(0) && late.contains(6 * 60 + 59);
        assert !late.contains(7 * 60) && !late.contains(12 * 60) && !late.contains(21 * 60 + 59);
        NightHours afternoon = NightHours.between(13, 15);
        assert afternoon.contains(13 * 60) && afternoon.contains(14 * 60 + 30) && !afternoon.contains(15 * 60) && !afternoon.contains(23 * 60);
        for (int minute = 0; minute < NightHours.MINUTES_PER_DAY; minute++) assert !NightHours.NONE.contains(minute);
        try {
            NightHours.between(24, 7);
            assert false : "hours stop at 23";
        } catch (IllegalArgumentException expected) {
            // as it should
        }
    }
}
