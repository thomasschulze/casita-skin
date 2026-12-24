// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/**
 * What goes on a finished pose last, driven by how it moved: the roof's tip dips on a hard stop ({@link RoofDip}), the
 * body trails its fast motion ({@link BodyTrail}) and a solid house its turn ({@link TurnTrail}). Keeps state between frames: ask for frames in time order. The same
 * moment twice adds the same; after a gap of more than {@link CasitaAnimator#FRESH_START_AFTER_MS} it starts at rest.
 * Not thread safe.
 */
final class FollowThrough {
    private final RoofDip roofDip = new RoofDip();
    private final BodyTrail bodyTrail = new BodyTrail();
    private final TurnTrail turnTrail = new TurnTrail();

    /** Forgets the motion so far: the next frame starts at rest, as after a gap. */
    void reset() {
        roofDip.reset();
        bodyTrail.reset();
        turnTrail.reset();
    }

    /** Lays the follow-through over {@code pose}, everything else on it already, at {@code nowMillis}. */
    void apply(long nowMillis, Pose.Builder pose) { apply(nowMillis, pose, 0, 0); }

    /**
     * As {@link #apply(long, Pose.Builder)}, with the whole figure shifted {@code shiftX} to the right and {@code shiftY}
     * down on screen, in house widths, as while the voice skin steps aside.
     */
    void apply(long nowMillis, Pose.Builder pose, float shiftX, float shiftY) {
        roofDip.apply(nowMillis, pose, shiftX, shiftY);
        bodyTrail.apply(nowMillis, pose, shiftX, shiftY);
        // Last, so neither of the others takes its stretch for a motion of the body.
        turnTrail.apply(nowMillis, pose);
    }

    /** Whether a frame at {@code nowMillis} starts at rest, the last one having been at {@code lastFrameAt}. */
    static boolean startsAtRest(long lastFrameAt, long nowMillis) {
        return lastFrameAt == Long.MIN_VALUE || nowMillis < lastFrameAt || nowMillis - lastFrameAt > CasitaAnimator.FRESH_START_AFTER_MS;
    }
}
