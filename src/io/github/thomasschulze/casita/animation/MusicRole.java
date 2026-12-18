// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/** How an act goes with music: whether it is a dance the show plays while music plays, and whether it needs music at all. */
public enum MusicRole {
    /** Not a dance: plays in the usual show, and waits while the show plays the dances to music. */
    NOT_A_DANCE,
    /** A dance: plays in the usual show, and while music plays it is one of the acts the show takes turns with. */
    DANCE,
    /** A dance only to music: plays only while music plays; the usual show leaves it out. */
    DANCE_ONLY_TO_MUSIC;

    /** Whether the act is a dance, which the show plays while music plays. */
    public boolean dances() { return this != NOT_A_DANCE; }

    /** Whether the act plays only while music plays. */
    public boolean needsMusic() { return this == DANCE_ONLY_TO_MUSIC; }
}
