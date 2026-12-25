// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/**
 * When a weather held, on the show's clock: the last time and the one before. What comes again and again in it, such as a
 * hailstone, asks whether it began {@link #during} one of them. So nothing switches with the weather: what began in it
 * ends as it would have, and nothing shows that had not begun. Immutable.
 */
public final class Bouts {
    private static final float NEVER_S = Float.NEGATIVE_INFINITY, STILL = Float.POSITIVE_INFINITY;
    private static final Bouts NONE = new Bouts(NEVER_S, NEVER_S, NEVER_S, NEVER_S), ALWAYS = new Bouts(NEVER_S, STILL, NEVER_S, NEVER_S);

    private final float from, until, earlierFrom, earlierUntil;

    private Bouts(float from, float until, float earlierFrom, float earlierUntil) {
        this.from = from;
        this.until = until;
        this.earlierFrom = earlierFrom;
        this.earlierUntil = earlierUntil;
    }

    /** Those of a weather that has always held, or never. */
    public static Bouts settled(boolean holds) { return holds ? ALWAYS : NONE; }

    /** These, {@code step} seconds after the last frame and {@code seconds} into the show, now that the weather {@code holds} or not; as the show starts over or its clock comes round again, settled ones. */
    Bouts then(boolean holds, float seconds, float step) {
        if (seconds == 0 && step == 0 || seconds < from || until != STILL && seconds < until) return settled(holds);
        if (holds == (until == STILL)) return this;
        return holds ? new Bouts(seconds, STILL, from, until) : new Bouts(from, seconds, earlierFrom, earlierUntil);
    }

    /** Whether the weather held at {@code moment}, in seconds of the show. */
    public boolean during(float moment) { return moment >= from && moment < until || moment >= earlierFrom && moment < earlierUntil; }

    /** Whether, {@code seconds} into the show, anything can be left of what lasts {@code lasts} seconds at the most. */
    public boolean leaves(float seconds, float lasts) { return seconds - until <= lasts; }
}
