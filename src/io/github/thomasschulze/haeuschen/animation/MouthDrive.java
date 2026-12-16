// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.haeuschen.animation;

/** What moves the mouth while the house speaks. */
public enum MouthDrive {
    /** The voice level KS sends: the mouth opens with the answer's syllables. */
    VOICE_LEVEL,
    /**
     * Pseudo-syllables, for when KS sends no level because Reactive activity bar is off. Any level passed in is
     * ignored then, by the mouth and by the listening sound waves alike.
     */
    BABBLE
}
