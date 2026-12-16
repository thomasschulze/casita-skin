// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.haeuschen.screensaver;

import io.github.thomasschulze.haeuschen.animation.NapAnimator;
import io.github.thomasschulze.haeuschen.animation.NapFrame;
import io.github.thomasschulze.haeuschen.skin.SkinSettings;
import java.util.function.Supplier;

/**
 * Feeds the plugin's settings into the screensaver's animator and hands out the frame to draw. It outlives the
 * views, which KS builds anew each time the screensaver shows, so the house sleeps on where it was. Main thread only.
 */
public final class NapFrameSource {
    private final Supplier<SkinSettings> settings;
    private final NapAnimator animator;

    public NapFrameSource(Supplier<SkinSettings> settings, NapAnimator animator) {
        this.settings = settings;
        this.animator = animator;
    }

    public NapFrame frameAt(long nowMillis) {
        animator.setBodyMotionEnabled(settings.get().isBodyMotionEnabled());
        return animator.frameAt(nowMillis);
    }
}
