// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/** What kind of show plays: the usual one, the dances to music, or the night rest. {@link ShowRepertoire} decides it. */
enum ShowMode {
    /** The usual show: every act that is on but those that need music, with the usual rests. */
    USUAL,
    /** Music plays and a dance is on: only the dances, with short rests, the house bopping in between. */
    MUSIC,
    /** The night rest: the house mostly sleeps, through music too, and wakes only for the quiet acts. */
    NIGHT_REST
}
