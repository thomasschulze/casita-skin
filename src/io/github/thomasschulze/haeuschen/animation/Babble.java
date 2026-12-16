// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.haeuschen.animation;

import java.util.Random;

/**
 * Pseudo-syllables for a talking mouth when no voice level arrives, such as with the Reactive activity bar turned
 * off: about five syllables a second of random strength, with an occasional short pause.
 */
final class Babble {
    static final long SYLLABLE_MS = 190;
    private final Random random;
    private long syllableStartedAt = Long.MIN_VALUE;
    private float strength;

    Babble(Random random) { this.random = random; }

    /** The mouth opening, 0 to 1. */
    float openness(long nowMillis) {
        if (syllableStartedAt == Long.MIN_VALUE || nowMillis - syllableStartedAt >= SYLLABLE_MS) {
            syllableStartedAt = nowMillis;
            // One syllable in six is a pause.
            strength = random.nextInt(6) == 0 ? 0 : 0.35f + 0.65f * random.nextFloat();
        }
        return strength * Easing.bump((nowMillis - syllableStartedAt) / (float) SYLLABLE_MS);
    }
}
