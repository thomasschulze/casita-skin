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

    public SkinFrameSource(LiveSkinState state, CasitaAnimator animator) {
        this.state = state;
        this.animator = animator;
    }

    public SkinFrame frameAt(long nowMillis) {
        animator.setBodyMotionEnabled(state.settings().isBodyMotionEnabled());
        return new SkinFrame(animator.poseAt(nowMillis, state.phase(), state.level(), state.appearance().mouthDrive()),
                stepAside.amountAt(nowMillis, state.isResultPanelExpected()));
    }
}
