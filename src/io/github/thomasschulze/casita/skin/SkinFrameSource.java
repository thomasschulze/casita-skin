// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.skin;

import io.github.thomasschulze.casita.animation.CasitaAnimator;
import io.github.thomasschulze.casita.animation.StepAside;
import io.github.thomasschulze.casita.animation.SunGlide;
import io.github.thomasschulze.casita.animation.SunPosition;
import java.util.function.Supplier;

/**
 * Feeds the live state into one animator, one step aside and one sun and hands out the frame for a moment. Both looks
 * and every new view share it, so switching between full screen and docked keeps the house's motion going and leaves it
 * as far aside as it was. The step aside runs on while docked: the source does not know which look draws. While no view
 * draws, nothing moves; the first frame after the gap covers it in one step, so the house is at once where the state
 * says. As the session clears the expected panel when the overlay hides, a new turn's first frame finds it in place.
 * The sun glides to where it should stand (see {@link SunGlide}), but stands there at once on the first frame and after
 * a gap of more than {@link CasitaAnimator#FRESH_START_AFTER_MS}. Main thread only, with frames in time order.
 */
public final class SkinFrameSource {
    private final LiveSkinState state;
    private final Supplier<SunPosition> sun;
    private final CasitaAnimator animator;
    private final StepAside stepAside = new StepAside();
    private final SunGlide sunGlide = new SunGlide();
    private long lastFrameAt = Long.MIN_VALUE;
    /**
     * How far the glide has carried the figure so far, in house widths, and the amount aside it had reached: only the
     * glide's motion adds to it, so switching looks or turning the screen mid-glide moves nothing.
     */
    private float glideX, glideY, lastAmountAside;

    /**
     * @param state what the skin draws right now, read every frame
     * @param sun where the sun stands, whose light falls on the house, read every frame
     * @param animator the house's animation, which outlives the views
     */
    public SkinFrameSource(LiveSkinState state, Supplier<SunPosition> sun, CasitaAnimator animator) {
        this.state = state;
        this.sun = sun;
        this.animator = animator;
    }

    /** The frame at {@code nowMillis} for a look in which the house does not step aside, such as the docked card. */
    public SkinFrame frameAt(long nowMillis) { return frameAt(nowMillis, 0, 0); }

    /**
     * The frame at {@code nowMillis} for a look in which the house's middle moves {@code asideX} to the right and
     * {@code asideY} down, in house widths, once fully aside: the body trails the glide (see {@link
     * CasitaAnimator#setFigureShift}). Only the glide since the last frame counts, in the look that draws now.
     */
    public SkinFrame frameAt(long nowMillis, float asideX, float asideY) {
        float amountAside = stepAside.amountAt(nowMillis, state.isResultPanelExpected());
        glideX += (amountAside - lastAmountAside) * asideX;
        glideY += (amountAside - lastAmountAside) * asideY;
        lastAmountAside = amountAside;
        animator.setBodyMotionEnabled(state.settings().isBodyMotionEnabled());
        animator.setFigureShift(glideX, glideY);
        return new SkinFrame(animator.poseAt(nowMillis, state.phase(), state.level(), state.appearance().mouthDrive()), amountAside, sunAt(nowMillis));
    }

    /** Where the sun stands as shown at {@code nowMillis}: on its way to where it should, or there after a gap. */
    private SunPosition sunAt(long nowMillis) {
        SunPosition target = sun.get();
        if (lastFrameAt == Long.MIN_VALUE || nowMillis - lastFrameAt > CasitaAnimator.FRESH_START_AFTER_MS) sunGlide.reset(target);
        float stepSeconds = (nowMillis - lastFrameAt) / 1000f;
        lastFrameAt = nowMillis;
        return sunGlide.follow(target, stepSeconds);
    }
}
