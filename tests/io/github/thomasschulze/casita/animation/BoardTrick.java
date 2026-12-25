// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

import java.util.ArrayList;
import java.util.List;

/** The beats of an act on the skateboard: when it crouches for its trick, pops, lands and hops off. A new board trick's belong in here. */
final class BoardTrick {
    final Act act;
    final long crouchAtMs, popAtMs, airMs, landedAtMs, hopOffAtMs;

    private BoardTrick(Act act, long crouchAtMs, long popAtMs, long airMs, long hopOffAtMs) {
        this.act = act;
        this.crouchAtMs = crouchAtMs;
        this.popAtMs = popAtMs;
        this.airMs = airMs;
        this.landedAtMs = popAtMs + airMs;
        this.hopOffAtMs = hopOffAtMs;
    }

    /** The beats of {@code act}. Fails for one that is not listed. */
    static BoardTrick of(Act act) {
        switch (act) {
            case KICKFLIP: return new BoardTrick(act, KickflipAct.CROUCH_AT_MS, KickflipAct.POP_AT_MS, KickflipAct.AIR_MS, KickflipAct.HOP_OFF_AT_MS);
            case OLLIE: return new BoardTrick(act, OllieAct.CROUCH_AT_MS, OllieAct.POP_AT_MS, OllieAct.AIR_MS, OllieAct.HOP_OFF_AT_MS);
            default: throw new AssertionError("add the beats of " + act + " to BoardTrick");
        }
    }

    /** Those of every act that shows the skateboard. */
    static List<BoardTrick> all() {
        List<BoardTrick> tricks = new ArrayList<>();
        for (Act act : ActsShowing.skateboard()) tricks.add(of(act));
        return tricks;
    }
}
