// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.haeuschen.animation;

/** The screensaver's acts. Each can be turned on or off in the settings; the screensaver picks among those on. */
public enum Trick {
    /** Listens, thinks and talks, as in a voice turn. */
    CHAT(new ChatAct()),
    /** Falls asleep, dozes and wakes with a hop. */
    NAP(new NapAct()),
    /** Breathes in, sneezes and shakes it off. */
    SNEEZE(new SneezeAct()),
    /** Sways and bounces to the beat with music notes. */
    DANCE(new DanceAct()),
    /** Stretches with a big yawn. */
    YAWN(new YawnAct()),
    /** Crouches, jumps a somersault and lands. */
    FLIP(new FlipAct()),
    /** Winks and sends hearts. */
    WINK(new WinkAct()),
    /** Watches a shooting star cross the sky and makes a wish. */
    SHOOTING_STAR(new ShootingStarAct()),
    /** Hiccups a few times. */
    HICCUP(new HiccupAct());

    private final Act act;

    Trick(Act act) { this.act = act; }

    /** How long the act takes. */
    public long durationMillis() { return act.durationMillis(); }

    Act act() { return act; }
}
