// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Bouts;
import io.github.thomasschulze.casita.animation.Easing;

/**
 * Something that comes again and again, such as a drop that falls, read off the clock: which round it is in and how far
 * into it. Each round has a seed of its own for the noise that makes it differ from the last. Reused for one thing after
 * the other on the main thread.
 */
final class Rounds {
    private int number;
    private float period, share;

    /** Looks at {@code seconds} on the clock of what comes every {@code period} seconds, {@code ahead} rounds ahead. */
    void at(double seconds, float period, double ahead) {
        double at = seconds / period + ahead;
        number = (int) Math.floor(at);
        share = (float) (at - number);
        this.period = period;
    }

    /** Which round it is. */
    int number() { return number; }
    /** How far into it, 0 to 1, and how many seconds. */
    float share() { return share; }
    float age() { return share * period; }
    /** Whether it began, {@code seconds} being now, in one of {@code bouts}. */
    boolean beganIn(Bouts bouts, float seconds) { return bouts.during(seconds - age()); }
    /** The noise's number for the {@code i}th thing of a kind in this round. */
    int seed(int i) { return i * 7919 + number; }

    /** How strongly the {@code i}th of {@code count} things shows, counted from 0: the last one only as far as the count reaches into it. */
    static float shown(float count, int i) { return Easing.clamp01(count - i); }
}
