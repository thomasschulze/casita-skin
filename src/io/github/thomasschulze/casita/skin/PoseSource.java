// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.skin;

import io.github.thomasschulze.casita.animation.CasitaAnimator;
import io.github.thomasschulze.casita.animation.Pose;

/**
 * Feeds the live state into one animator and hands out the pose for a frame. Both looks share it, so switching
 * between full screen and docked keeps the house's motion going. Main thread only.
 */
public final class PoseSource {
    private final LiveSkinState state;
    private final CasitaAnimator animator;

    public PoseSource(LiveSkinState state, CasitaAnimator animator) {
        this.state = state;
        this.animator = animator;
    }

    public Pose poseAt(long nowMillis) {
        animator.setBodyMotionEnabled(state.settings().isBodyMotionEnabled());
        return animator.poseAt(nowMillis, state.phase(), state.level(), state.appearance().mouthDrive());
    }
}
