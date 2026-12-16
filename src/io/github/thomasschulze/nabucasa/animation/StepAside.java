// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.nabucasa.animation;

/**
 * How far the house has stepped aside, from 0 in place to 1 fully aside, gliding over {@link #DURATION_MS} in either
 * direction with no jump in speed at the ends. A change of mind halfway turns back from where it is. Starts in place.
 * Not thread safe: call it from the drawing thread only, with frames in time order.
 */
public final class StepAside {
    /** Long enough to follow, short enough to be clear before the panel has faded in. */
    public static final long DURATION_MS = 450;

    /** Linear progress, eased only on the way out, so turning back keeps the position. */
    private float progress;
    private long lastFrameAt = Long.MIN_VALUE;

    /** The eased amount at {@code nowMillis}, moving toward aside when {@code aside} and back otherwise. */
    public float amountAt(long nowMillis, boolean aside) {
        float step = lastFrameAt == Long.MIN_VALUE ? 0 : Math.max(0, nowMillis - lastFrameAt) / (float) DURATION_MS;
        lastFrameAt = nowMillis;
        progress = Easing.clamp01(progress + (aside ? step : -step));
        return Easing.smooth(progress);
    }
}
