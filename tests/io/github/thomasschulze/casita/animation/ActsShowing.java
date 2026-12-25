// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

import java.util.EnumSet;
import java.util.Set;

/** The acts that show a thing, found by playing every act, so that a test of that thing misses none. */
public final class ActsShowing {
    private static final long STEP_MS = 10;

    /** Whether {@code act} shows it {@code ms} in. */
    private interface Sight {
        boolean at(Act act, long ms);
    }

    private ActsShowing() {}

    /** Those with music notes. */
    public static Set<Act> notes() { return showing("music notes", (act, ms) -> ShowAnimatorTest.shaped(act, ms).notes().showing()); }

    /** Those with the skateboard under the house. */
    static Set<Act> skateboard() { return showing("the skateboard", (act, ms) -> ShowAnimatorTest.shaped(act, ms).skateboard().showing()); }

    /** Those with Pixelguy, on foot or at the wheel. */
    static Set<Act> pixelguy() {
        return showing("Pixelguy", (act, ms) -> act.choreography().pixelguyAt(ms).showing() || act.choreography().sportsCarAt(ms).showing());
    }

    /** Those with Pixelguy out of his car. */
    public static Set<Act> pixelguyOnFoot() { return showing("Pixelguy on foot", (act, ms) -> act.choreography().pixelguyAt(ms).showing()); }

    private static Set<Act> showing(String what, Sight sight) {
        Set<Act> acts = EnumSet.noneOf(Act.class);
        for (Act act : Act.values()) {
            for (long ms = 0; ms <= act.durationMillis() && !acts.contains(act); ms += STEP_MS) if (sight.at(act, ms)) acts.add(act);
        }
        assert !acts.isEmpty() : "no act shows " + what;
        return acts;
    }
}
