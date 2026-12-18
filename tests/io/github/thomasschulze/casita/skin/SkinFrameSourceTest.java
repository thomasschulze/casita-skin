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
        theGlideAsideDragsTheRoof();
        switchingLooksMidAsideMovesNothing();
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

    /** Gliding left full screen, the roof trails to the right; docked, where the house stays put, it does not drag. */
    static void theGlideAsideDragsTheRoof() {
        LiveSkinState state = new LiveSkinState();
        SkinFrameSource full = new SkinFrameSource(state, new CasitaAnimator(new Random(4)));
        SkinFrameSource docked = new SkinFrameSource(state, new CasitaAnimator(new Random(4)));
        full.frameAt(0, -0.6f, 0);
        docked.frameAt(0);
        state.setResultPanelExpected(true);
        float most = 0;
        for (long t = 16; t <= StepAside.DURATION_MS; t += 16) {
            most = Math.max(most, full.frameAt(t, -0.6f, 0).pose().roofDragX());
            assert docked.frameAt(t).pose().roofDragX() == 0 : "docked at " + t;
        }
        assert most > 0.01f : "the roof trails the glide: " + most;
    }

    /**
     * Once aside, the house stands at a different place in each look and each size of screen; switching between them
     * is no glide, so the roof keeps still.
     */
    static void switchingLooksMidAsideMovesNothing() {
        LiveSkinState state = new LiveSkinState();
        state.setResultPanelExpected(true);
        SkinFrameSource source = new SkinFrameSource(state, new CasitaAnimator(new Random(5)));
        long t = 0;
        for (; t <= StepAside.DURATION_MS + 500; t += 16) source.frameAt(t, -0.6f, 0);
        assert source.frameAt(t, -0.6f, 0).pose().roofDragX() == 0 : "settled aside";
        for (int i = 0; i < 30; i++) {
            t += 16;
            SkinFrame frame = i % 3 == 0 ? source.frameAt(t) : i % 3 == 1 ? source.frameAt(t, 0.01f, 0.3f)
                    : source.frameAt(t, -0.6f, 0);
            assert frame.pose().roofDragX() == 0 && frame.pose().roofDragY() == 0 : "no kick at " + t;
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
