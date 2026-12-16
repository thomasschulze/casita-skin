// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.haeuschen.screensaver;

import io.github.thomasschulze.haeuschen.animation.Trick;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;

public final class ShowSettingsTest {
    public static void main(String[] args) {
        defaultsPlayEveryActEvery15Seconds();
        switchesTurnActsOff();
        holdsThePauseToItsRange();
        System.out.println("ShowSettingsTest passed");
    }

    static Map<String, Object> map(Object... pairs) {
        Map<String, Object> value = new HashMap<>();
        for (int i = 0; i < pairs.length; i += 2) value.put((String) pairs[i], pairs[i + 1]);
        return value;
    }

    static void defaultsPlayEveryActEvery15Seconds() {
        assert ShowSettings.DEFAULT.program().tricks().equals(EnumSet.allOf(Trick.class));
        assert ShowSettings.DEFAULT.program().pauseMillis() == 15_000;
        assert ShowSettings.KEYS.keySet().equals(EnumSet.allOf(Trick.class));
    }

    static void switchesTurnActsOff() {
        ShowSettings some = ShowSettings.from(map(ShowSettings.FLIP_KEY, false, ShowSettings.SNEEZE_KEY, false, ShowSettings.WINK_KEY, true,
                ShowSettings.DANCE_KEY, "nonsense"));
        assert some.program().tricks().equals(EnumSet.complementOf(EnumSet.of(Trick.FLIP, Trick.SNEEZE))) : some.program().tricks();
        Map<String, Object> allOff = new HashMap<>();
        for (String key : ShowSettings.KEYS.values()) allOff.put(key, false);
        assert ShowSettings.from(allOff).program().tricks().isEmpty();
    }

    static void holdsThePauseToItsRange() {
        assert ShowSettings.from(map(ShowSettings.PAUSE_KEY, 40.0)).program().pauseMillis() == 40_000;
        assert ShowSettings.from(map(ShowSettings.PAUSE_KEY, 2)).program().pauseMillis() == ShowSettings.MIN_PAUSE_SECONDS * 1000L;
        assert ShowSettings.from(map(ShowSettings.PAUSE_KEY, 999)).program().pauseMillis() == ShowSettings.MAX_PAUSE_SECONDS * 1000L;
        assert ShowSettings.from(map(ShowSettings.PAUSE_KEY, Double.NaN)).program().pauseMillis() == 15_000;
        assert ShowSettings.from(map(ShowSettings.PAUSE_KEY, "30")).program().pauseMillis() == 15_000;
        assert ShowSettings.from(Collections.<String, Object>emptyMap()).program().pauseMillis() == 15_000;
    }
}
