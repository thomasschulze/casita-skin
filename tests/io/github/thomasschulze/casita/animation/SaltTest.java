// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class SaltTest {
    public static void main(String[] args) {
        noNumberIsTakenTwice();
        eachNumberGivesAPatternOfItsOwn();
        refusesNumbersItDoesNotTake();
        System.out.println("SaltTest passed");
    }

    static void noNumberIsTakenTwice() {
        Map<Integer, Salt> taken = new HashMap<>();
        for (Salt salt : Salt.values()) {
            for (int row = 0; row < salt.rows(); row++) {
                for (int k = 0; k < salt.count(); k++) {
                    Salt other = taken.put(salt.number(k, row), salt);
                    assert other == null : salt + " and " + other + " both take " + salt.number(k, row);
                }
            }
        }
    }

    /** So the noise heeds the salt, the number within it and the row. */
    static void eachNumberGivesAPatternOfItsOwn() {
        Set<List<Float>> patterns = new HashSet<>();
        for (Salt salt : Salt.values()) {
            for (int row = 0; row < salt.rows(); row++) {
                for (int k = 0; k < salt.count(); k++) {
                    List<Float> pattern = new ArrayList<>();
                    for (int n = 0; n < 8; n++) pattern.add(Easing.noise(n, salt, k, row));
                    assert patterns.add(pattern) : salt + " repeats another pattern at " + k + " in row " + row;
                }
            }
        }
    }

    static void refusesNumbersItDoesNotTake() {
        assertRefused(Salt.STRIKE, 1, 0);
        assertRefused(Salt.RAIN_FALLS, 3, 0);
        assertRefused(Salt.RAIN_FALLS, -1, 0);
        assertRefused(Salt.RAIN_FALLS, 0, 1);
        assertRefused(Salt.RAIN_VEIL, 0, 3);
    }

    private static void assertRefused(Salt salt, int k, int row) {
        try {
            Easing.noise(0, salt, k, row);
        } catch (IllegalArgumentException expected) {
            return;
        }
        throw new AssertionError(salt + " should refuse " + k + " in row " + row);
    }
}
