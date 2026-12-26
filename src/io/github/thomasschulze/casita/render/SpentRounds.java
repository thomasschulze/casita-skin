// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import java.util.Arrays;

/**
 * Of a few things that each come round after round ({@link Rounds}), the last round of each in which nothing more is to
 * come of it, as it found nothing to land on or to hang from, has ended early or came before a car carried it again or
 * before the rain had water enough for it. Main thread only.
 */
final class SpentRounds {
    private final int[] spent;

    /** Room for things of the numbers from 0 to under {@code count}. */
    SpentRounds(int count) {
        spent = new int[count];
        Arrays.fill(spent, Integer.MIN_VALUE);
    }

    /** Nothing more comes of thing {@code i} in its {@code round}. */
    void spend(int i, int round) { spent[i] = round; }

    boolean isSpent(int i, int round) { return spent[i] == round; }
}
