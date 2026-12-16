// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.haeuschen.screensaver;

import io.github.thomasschulze.haeuschen.animation.ShowAnimator;
import io.github.thomasschulze.haeuschen.animation.ShowFrame;
import java.util.function.Supplier;

/**
 * Feeds the screensaver's settings into its animator and hands out the frame to draw, so changed settings apply at
 * once. It outlives the views, which KS builds anew each time the screensaver shows, so the show goes on where it
 * was. Main thread only.
 */
public final class ShowFrameSource {
    private final Supplier<ShowSettings> settings;
    private final ShowAnimator animator;

    public ShowFrameSource(Supplier<ShowSettings> settings, ShowAnimator animator) {
        this.settings = settings;
        this.animator = animator;
    }

    public ShowFrame frameAt(long nowMillis) {
        animator.setProgram(settings.get().program());
        return animator.frameAt(nowMillis);
    }
}
