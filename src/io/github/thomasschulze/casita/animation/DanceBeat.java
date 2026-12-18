// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/** The beat the house dances to, shared by its dances and its bop to music: 120 beats a minute. */
final class DanceBeat {
    /** One beat. */
    static final long BEAT_MS = 500;
    /** How long the music notes take to rise once while the house dances. */
    static final long NOTES_CYCLE_MS = 1800;

    private DanceBeat() {}
}
