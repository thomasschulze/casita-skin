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
        aSecondViewFindsTheHouseWhereItWas();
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
        StepAside stepAside = new StepAside();
        for (long t = 0; t < 2000; t += 37) {
            SkinFrame frame = source.frameAt(t);
            assert PoseTest.floatsOf(frame.pose()).equals(PoseTest.floatsOf(
                    animator.poseAt(t, state.phase(), state.level(), state.appearance().mouthDrive()))) : "pose at " + t;
            assert frame.amountAside() == stepAside.amountAt(t, true) : "amount aside at " + t;
        }
    }

    /** Both looks and every new view draw from one source, so a view that comes later picks up the glide mid-way. */
    static void aSecondViewFindsTheHouseWhereItWas() {
        LiveSkinState state = new LiveSkinState();
        state.setResultPanelExpected(true);
        SkinFrameSource source = new SkinFrameSource(state, new CasitaAnimator(new Random(3)));
        for (long t = 0; t <= StepAside.DURATION_MS; t += 16) source.frameAt(t);
        float aside = source.frameAt(StepAside.DURATION_MS + 16).amountAside();
        assert aside == 1 : "the first view saw the house glide aside: " + aside;
        // The docked card draws the next frames, then a new full screen view takes over.
        source.frameAt(StepAside.DURATION_MS + 32);
        assert source.frameAt(StepAside.DURATION_MS + 48).amountAside() == 1 : "the new view finds the house aside";
    }
}
