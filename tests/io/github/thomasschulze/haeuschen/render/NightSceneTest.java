// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.haeuschen.render;

import io.github.thomasschulze.haeuschen.animation.NapAnimator;
import io.github.thomasschulze.haeuschen.animation.NapFrame;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public final class NightSceneTest {
    /** Records the operations, and the circles and rectangles drawn outside any transform. */
    static final class Recorder extends CasitaRendererTest.Recorder {
        final List<float[]> circles = new ArrayList<>();
        final List<Integer> circleColors = new ArrayList<>();
        float[] firstRect;
        @Override public void fillCircle(float cx, float cy, float radius, int argb) {
            super.fillCircle(cx, cy, radius, argb);
            if (depth == 0) {
                circles.add(new float[] {cx, cy, radius});
                circleColors.add(argb);
            }
        }
        @Override public void fillRoundRect(float left, float top, float right, float bottom, float radius, int argb) {
            super.fillRoundRect(left, top, right, bottom, radius, argb);
            if (firstRect == null) firstRect = new float[] {left, top, right, bottom};
        }
    }

    public static void main(String[] args) {
        drawsSkyStarsMoonAndHouse();
        keepsTheHouseOnScreen();
        starsTwinkleAndScroll();
        System.out.println("NightSceneTest passed");
    }

    static NapFrame frameAt(long ms) {
        NapAnimator animator = new NapAnimator(new Random(4));
        NapFrame frame = null;
        for (long t = 0; t <= ms; t += 50) frame = animator.frameAt(t);
        return frame;
    }

    static void drawsSkyStarsMoonAndHouse() {
        Recorder recorder = new Recorder();
        new NightScene().draw(recorder, 800, 480, frameAt(1000), CasitaStyle.withBodyColor(0xFF112233));
        assert recorder.depth == 0 : "every save is restored";
        assert recorder.calls.get(0).equals("roundRect " + CasitaRendererTest.Recorder.hex(NightPalette.SKY)) : recorder.calls.get(0);
        assert recorder.firstRect[0] == 0 && recorder.firstRect[1] == 0 && recorder.firstRect[2] == 800 && recorder.firstRect[3] == 480;
        assert recorder.circles.size() == StarField.STARS + 2 : "stars, then the moon and its shadow: " + recorder.circles.size();
        int last = recorder.circleColors.size() - 1;
        assert recorder.circleColors.get(last) == NightPalette.SKY && recorder.circleColors.get(last - 1) == NightPalette.MOON : "a crescent";
        for (float[] star : recorder.circles) assert star[0] >= 0 && star[0] <= 800 && star[1] >= 0 && star[1] <= 480 : "inside";
        assert recorder.count("outline " + CasitaRendererTest.Recorder.hex(CasitaStyle.SLEEPING_BODY_COLOR)) == 1 : "the sleeping house";
    }

    static void keepsTheHouseOnScreen() {
        NightScene scene = new NightScene();
        NapAnimator animator = new NapAnimator(new Random(1));
        for (long ms = 0; ms < 300_000; ms += 1000) {
            NapFrame frame = animator.frameAt(ms);
            Recorder recorder = new Recorder();
            scene.draw(recorder, 1280, 800, frame, CasitaStyle.withBodyColor(CasitaStyle.DEFAULT_BODY_COLOR));
            // The house's first move puts the middle of its floor in place; the whole figure fits the drifting box.
            float box = 800 * NightScene.FIGURE_SHARE;
            assert recorder.firstX >= box * 0.3f && recorder.firstX <= 1280 - box * 0.3f : recorder.firstX;
            assert recorder.firstY >= box * 0.3f && recorder.firstY <= 800 : recorder.firstY;
        }
    }

    static void starsTwinkleAndScroll() {
        NapFrame early = frameAt(0), later = frameAt(1500);
        Recorder a = new Recorder(), b = new Recorder();
        new NightScene().draw(a, 800, 480, early, CasitaStyle.withBodyColor(0xFF112233));
        new NightScene().draw(b, 800, 480, later, CasitaStyle.withBodyColor(0xFF112233));
        int twinkled = 0;
        for (int i = 0; i < StarField.STARS; i++) if (!a.circleColors.get(i).equals(b.circleColors.get(i))) twinkled++;
        assert twinkled > StarField.STARS / 2 : "stars twinkle: " + twinkled;
        assert a.circles.get(0)[0] != b.circles.get(0)[0] : "the sky moves";
        assert a.circles.get(0)[1] == b.circles.get(0)[1] : "sideways only";
    }
}
