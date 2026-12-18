// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.skin;

import io.github.thomasschulze.casita.animation.CasitaAnimator;
import io.github.thomasschulze.casita.animation.StepAside;

/**
 * Feeds the live state into one animator and one step aside and hands out the frame for a moment. Both looks and every
 * new view share it, so switching between full screen and docked keeps the house's motion going and leaves it as far
 * aside as it was. The step aside runs on while docked: the source does not know which look draws. While no view
 * draws, nothing moves; the first frame after the gap covers it in one step, so the house is at once where the state
 * says. As the session clears the expected panel when the overlay hides, a new turn's first frame finds it in place.
 * Main thread only, with frames in time order.
 */
public final class SkinFrameSource {
    private final LiveSkinState state;
    private final CasitaAnimator animator;
    private final StepAside stepAside = new StepAside();
    /**
     * How far the glide has carried the figure so far, in house widths, and the amount aside it had reached: only the
     * glide's motion adds to it, so switching looks or turning the screen mid-glide moves nothing.
     */
    private float glideX, glideY, lastAmountAside;

    public SkinFrameSource(LiveSkinState state, CasitaAnimator animator) {
        this.state = state;
        this.animator = animator;
    }

    /** The frame at {@code nowMillis} for a look in which the house does not step aside, such as the docked card. */
    public SkinFrame frameAt(long nowMillis) { return frameAt(nowMillis, 0, 0); }

    /**
     * The frame at {@code nowMillis} for a look in which the house's middle moves {@code asideX} to the right and
     * {@code asideY} down, in house widths, once fully aside: the glide drags the roof (see {@link
     * CasitaAnimator#setFigureShift}). Only the glide since the last frame counts, in the look that draws now.
     */
    public SkinFrame frameAt(long nowMillis, float asideX, float asideY) {
        float amountAside = stepAside.amountAt(nowMillis, state.isResultPanelExpected());
        glideX += (amountAside - lastAmountAside) * asideX;
        glideY += (amountAside - lastAmountAside) * asideY;
        lastAmountAside = amountAside;
        animator.setBodyMotionEnabled(state.settings().isBodyMotionEnabled());
        animator.setFigureShift(glideX, glideY);
        return new SkinFrame(animator.poseAt(nowMillis, state.phase(), state.level(), state.appearance().mouthDrive()), amountAside);
    }
}
