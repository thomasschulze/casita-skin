// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.skin;

import io.github.thomasschulze.casita.animation.CasitaAnimator;
import io.github.thomasschulze.casita.animation.Phase;
import io.github.thomasschulze.casita.animation.PoseTest;
import io.github.thomasschulze.casita.animation.StepAside;
import java.util.Random;

public final class SkinFrameSourceTest {
    public static void main(String[] args) {
        anExpectedPanelGlidesTheHouseAside();
        poseAndPlaceComeFromTheSameMoment();
        aLaterViewCarriesOnMidGlide();
        System.out.println("SkinFrameSourceTest passed");
    }

    static void anExpectedPanelGlidesTheHouseAside() {
        LiveSkinState state = new LiveSkinState();
        SkinFrameSource source = new SkinFrameSource(state, new CasitaAnimator(new Random(1)));
        assert source.frameAt(1000).amountAside() == 0 : "it starts in place";
        state.setResultPanelExpected(true);
        float previous = 0;
        for (long t = 1016; t < 1000 + StepAside.DURATION_MS; t += 16) {
            float amount = source.frameAt(t).amountAside();
            assert amount > previous && amount < 1 : amount + " at " + t;
            previous = amount;
        }
        assert source.frameAt(1000 + StepAside.DURATION_MS).amountAside() == 1 : "fully aside after the glide";
        state.setResultPanelExpected(false);
        assert source.frameAt(5000).amountAside() == 0 : "back in place once the panel is gone";
    }

    /** Each frame is the animator's pose and the step aside's amount at the same moment, as a pair of them alone gives. */
    static void poseAndPlaceComeFromTheSameMoment() {
        LiveSkinState state = new LiveSkinState();
        state.setPhase(Phase.THINKING);
        state.setResultPanelExpected(true);
        SkinFrameSource source = new SkinFrameSource(state, new CasitaAnimator(new Random(2)));
        CasitaAnimator animator = new CasitaAnimator(new Random(2));
        animator.setBodyMotionEnabled(state.settings().isBodyMotionEnabled());
        StepAside stepAside = new StepAside();
        for (long t = 0; t < 2000; t += 37) {
            SkinFrame frame = source.frameAt(t);
            assert PoseTest.floatsOf(frame.pose()).equals(PoseTest.floatsOf(
                    animator.poseAt(t, state.phase(), state.level(), state.appearance().mouthDrive()))) : "pose at " + t;
            assert frame.amountAside() == stepAside.amountAt(t, true) : "amount aside at " + t;
        }
    }

    /**
     * The source keeps the glide between calls, so whichever view draws next carries on from where the last one left
     * the house rather than starting in place. That every view gets the same source is the wiring's job, in
     * CasitaPlugin and CasitaOverlayLooks, which no test here reaches.
     */
    static void aLaterViewCarriesOnMidGlide() {
        LiveSkinState state = new LiveSkinState();
        state.setResultPanelExpected(true);
        SkinFrameSource source = new SkinFrameSource(state, new CasitaAnimator(new Random(3)));
        source.frameAt(0);
        float halfway = source.frameAt(StepAside.DURATION_MS / 2).amountAside();
        assert halfway == 0.5f : "the first view saw the house glide halfway: " + halfway;
        // The next frame comes from another view, docked or a new full screen one, a frame later.
        float next = source.frameAt(StepAside.DURATION_MS / 2 + 16).amountAside();
        assert next > halfway && next < 0.6f : "it carries on from halfway: " + next;
    }
}
