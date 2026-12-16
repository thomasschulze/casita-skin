// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.haeuschen.screensaver;

import io.github.thomasschulze.haeuschen.animation.NapAnimator;
import io.github.thomasschulze.haeuschen.animation.NapFrame;
import io.github.thomasschulze.haeuschen.skin.SkinSettings;
import java.util.Collections;
import java.util.Random;

public final class NapFrameSourceTest {
    public static void main(String[] args) {
        gesturesOffStillsTheBodyButKeepsTheFloat();
        System.out.println("NapFrameSourceTest passed");
    }

    static void gesturesOffStillsTheBodyButKeepsTheFloat() {
        SkinSettings[] settings = {SkinSettings.from(Collections.<String, Object>singletonMap(SkinSettings.BODY_MOTION_KEY, false))};
        NapFrameSource frames = new NapFrameSource(() -> settings[0], new NapAnimator(new Random(3)));
        NapFrame first = frames.frameAt(0), frame = first;
        for (long ms = 0; ms <= 10_000; ms += 16) {
            frame = frames.frameAt(ms);
            assert frame.pose().scaleY() == 1 && frame.pose().tilt() == 0 : "no breathing or lean";
        }
        assert Math.abs(frame.driftX() - first.driftX()) > 0.05f : "still floats";
        // Gestures back on: it breathes again.
        settings[0] = SkinSettings.DEFAULT;
        float tallest = 1;
        for (long ms = 10_016; ms <= 20_000; ms += 16) tallest = Math.max(tallest, frames.frameAt(ms).pose().scaleY());
        assert tallest > 1.01f : "breathes: " + tallest;
    }
}
