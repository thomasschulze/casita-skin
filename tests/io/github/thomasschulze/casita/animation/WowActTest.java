// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

public final class WowActTest {
    private static final WowAct WOW = new WowAct();

    public static void main(String[] args) {
        theEyesPopPastTheirSizeAndSettle();
        System.out.println("WowActTest passed");
    }

    /** Follow-through: the eyes grow past their amazed size, come back to it and hold it. */
    static void theEyesPopPastTheirSizeAndSettle() {
        float largest = 0;
        long largestAt = 0;
        for (long ms = WowAct.GASP_AT_MS; ms < WowAct.GASP_AT_MS + 500; ms += 5) {
            if (growthAt(ms) > largest) { largest = growthAt(ms); largestAt = ms; }
        }
        float past = largest / WowAct.EYES_GROW - 1;
        assert past >= 0.05f && past <= 0.15f : "the pop passes the size by " + past;
        for (long ms = largestAt + 300; ms < WowAct.GASP_AT_MS + WowAct.AMAZED_MS - 600; ms += 5) {
            assert Math.abs(growthAt(ms) / WowAct.EYES_GROW - 1) < 0.01f : "settled and held at " + ms + ": " + growthAt(ms);
        }
    }

    private static float growthAt(long ms) {
        Pose.Builder pose = new Pose.Builder();
        WOW.shape(ms, pose);
        return pose.eyeSize() - 1;
    }
}
