// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public final class BlinkerTest {
    public static void main(String[] args) {
        shutsFastAndOpensSlowly();
        blinksEveryFewSecondsNowAndThenTwice();
        System.out.println("BlinkerTest passed");
    }

    static void shutsFastAndOpensSlowly() {
        assert Blinker.shape(0) == 1 && Blinker.shape(Blinker.CLOSE_MS) == 0;
        assert Blinker.shape(3 * Blinker.CLOSE_MS - 10) < 1 : "it opens about twice as slowly as it shuts";
        float halfShut = Blinker.shape(Blinker.CLOSE_MS / 2), halfOpen = Blinker.shape(Blinker.CLOSE_MS + Blinker.CLOSE_MS / 2);
        assert halfShut < 0.55f && halfOpen < 0.25f : "the same time after the turn, it is still nearly shut: " + halfShut + " " + halfOpen;
        assert Blinker.shape(Blinker.BLINK_MS - 1) > 0.99f;
    }

    static void blinksEveryFewSecondsNowAndThenTwice() {
        Blinker blinker = new Blinker(new Random(42));
        List<Long> starts = new ArrayList<>();
        boolean wasOpen = true;
        for (long ms = 0; ms < 3_600_000; ms += 5) {
            boolean open = blinker.openness(ms) == 1;
            if (wasOpen && !open) starts.add(ms);
            wasOpen = open;
        }
        int doubles = 0;
        long previousGap = Long.MAX_VALUE;
        for (int i = 1; i < starts.size(); i++) {
            long gap = starts.get(i) - starts.get(i - 1) - Blinker.BLINK_MS;
            boolean twice = gap < 300;
            if (twice) {
                doubles++;
                assert Math.abs(gap - Blinker.DOUBLE_GAP_MS) <= 10 : gap;
                assert previousGap >= 300 : "never three in a row";
            } else {
                assert gap >= Blinker.MIN_GAP_MS - 10 && gap <= Blinker.MAX_GAP_MS + 10 : gap;
            }
            previousGap = gap;
        }
        float share = doubles / (float) (starts.size() - doubles);
        assert share > 0.08f && share < 0.25f : "about one blink in seven comes twice: " + share;
    }
}
