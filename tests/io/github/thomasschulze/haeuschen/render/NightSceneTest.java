// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.haeuschen.render;

import io.github.thomasschulze.haeuschen.animation.Pose;
import io.github.thomasschulze.haeuschen.animation.ShowFrame;
import java.util.ArrayList;
import java.util.List;

public final class NightSceneTest {
    /** Records the operations, and the circles and ovals drawn outside any transform. */
    static final class Recorder extends CasitaRendererTest.Recorder {
        final List<float[]> circles = new ArrayList<>();
        final List<Integer> circleColors = new ArrayList<>();
        final List<float[]> ovals = new ArrayList<>();
        float[] firstRect;
        @Override public void fillCircle(float cx, float cy, float radius, int argb) {
            super.fillCircle(cx, cy, radius, argb);
            if (depth == 0) {
                circles.add(new float[] {cx, cy, radius});
                circleColors.add(argb);
            }
        }
        @Override public void fillOval(float left, float top, float right, float bottom, int argb) {
            super.fillOval(left, top, right, bottom, argb);
            if (depth == 0) ovals.add(new float[] {left, top, right, bottom});
        }
        @Override public void fillRoundRect(float left, float top, float right, float bottom, float radius, int argb) {
            super.fillRoundRect(left, top, right, bottom, radius, argb);
            if (firstRect == null) firstRect = new float[] {left, top, right, bottom};
        }
    }

    static final CasitaStyle STYLE = CasitaStyle.withBodyColor(0xFF112233);

    public static void main(String[] args) {
        drawsSkyStarsMoonHillShadowAndHouse();
        theHouseIsAsLargeAsTheVoiceSkinsAndSways();
        theHouseStandsOnTheHill();
        theShadowShrinksAsItJumps();
        drawsAShootingStarOnlyWhileOneCrosses();
        starsTwinkleAndScroll();
        System.out.println("NightSceneTest passed");
    }

    static ShowFrame frame(Pose pose, float sway, float shootingStar, float seconds) {
        return new ShowFrame(null, pose, sway, shootingStar, seconds);
    }

    static void drawsSkyStarsMoonHillShadowAndHouse() {
        Recorder recorder = new Recorder();
        new NightScene().draw(recorder, frame(Pose.NEUTRAL, 0, -1, 1), STYLE, 800, 480);
        assert recorder.depth == 0 : "every save is restored";
        assert recorder.calls.get(0).equals("roundRect " + CasitaRendererTest.Recorder.hex(NightPalette.SKY)) : recorder.calls.get(0);
        assert recorder.firstRect[0] == 0 && recorder.firstRect[1] == 0 && recorder.firstRect[2] == 800 && recorder.firstRect[3] == 480;
        assert recorder.circles.size() == StarField.STAR_COUNT + 2 : "stars, then the moon and its shadow: " + recorder.circles.size();
        int last = recorder.circleColors.size() - 1;
        assert recorder.circleColors.get(last) == NightPalette.SKY && recorder.circleColors.get(last - 1) == NightPalette.MOON : "a crescent";
        for (float[] star : recorder.circles) assert star[0] >= 0 && star[0] <= 800 && star[1] >= 0 && star[1] <= 480 : "inside";
        assert recorder.count("oval " + CasitaRendererTest.Recorder.hex(NightPalette.HILL)) == 1 : "the hill";
        assert recorder.ovals.size() == 2 : "the hill and the shadow";
        assert recorder.count("outline FF112233") == 1 : "the awake house in its own color";
    }

    static void theHouseIsAsLargeAsTheVoiceSkinsAndSways() {
        for (float[] size : new float[][] {{1280, 800}, {800, 1280}, {600, 600}}) {
            FigureFit voiceSkin = FigureFit.within(0, 0, size[0], size[1], FigureFit.FULL_SCREEN_PADDING);
            float floor = voiceSkin.centerY() + CasitaGeometry.FLOOR_Y * voiceSkin.houseWidth();
            float swayRoom = Math.min(size[0], size[1]) * FigureFit.FULL_SCREEN_PADDING * NightScene.SWAY_SHARE;
            for (float sway : new float[] {-1, 0, 1}) {
                Recorder recorder = new Recorder();
                new NightScene().draw(recorder, frame(Pose.NEUTRAL, sway, -1, 0), STYLE, size[0], size[1]);
                assert near(recorder.firstX, voiceSkin.centerX() + sway * swayRoom) : recorder.firstX;
                assert near(recorder.firstY, floor) : "same place and size as the voice skin: " + recorder.firstY + " vs " + floor;
            }
        }
    }

    static void theHouseStandsOnTheHill() {
        Recorder recorder = new Recorder();
        new NightScene().draw(recorder, frame(Pose.NEUTRAL, 0, -1, 0), STYLE, 1280, 800);
        float[] hill = recorder.ovals.get(0);
        assert near(hill[1], recorder.firstY) : "the hill's top is the floor";
        assert hill[0] < 0 && hill[2] > 1280 && hill[3] > 800 : "it fills the bottom";
    }

    static void theShadowShrinksAsItJumps() {
        Recorder standing = new Recorder(), jumping = new Recorder();
        new NightScene().draw(standing, frame(Pose.NEUTRAL, 0, -1, 0), STYLE, 1280, 800);
        new NightScene().draw(jumping, frame(Pose.NEUTRAL.toBuilder().offset(0, -0.2f).build(), 0, -1, 0), STYLE, 1280, 800);
        float[] low = standing.ovals.get(1), high = jumping.ovals.get(1);
        assert high[2] - high[0] < 0.8f * (low[2] - low[0]) : "smaller in the air";
        assert near((low[0] + low[2]) / 2, standing.firstX) : "under the house";
    }

    static void drawsAShootingStarOnlyWhileOneCrosses() {
        Recorder none = new Recorder(), star = new Recorder();
        new NightScene().draw(none, frame(Pose.NEUTRAL, 0, -1, 0), STYLE, 1280, 800);
        new NightScene().draw(star, frame(Pose.NEUTRAL, 0, 0.5f, 0), STYLE, 1280, 800);
        String head = "circle " + CasitaRendererTest.Recorder.hex(NightPalette.SHOOTING_STAR);
        assert none.count("line") == star.count("line") - 8 : "a tail of eight pieces";
        assert star.count(head) == 1 && none.count(head) == 0;
    }

    static void starsTwinkleAndScroll() {
        Recorder a = new Recorder(), b = new Recorder();
        new NightScene().draw(a, frame(Pose.NEUTRAL, 0, -1, 0), STYLE, 800, 480);
        new NightScene().draw(b, frame(Pose.NEUTRAL, 0, -1, 1.5f), STYLE, 800, 480);
        int twinkled = 0;
        for (int i = 0; i < StarField.STAR_COUNT; i++) if (!a.circleColors.get(i).equals(b.circleColors.get(i))) twinkled++;
        assert twinkled > StarField.STAR_COUNT / 2 : "stars twinkle: " + twinkled;
        assert a.circles.get(0)[0] != b.circles.get(0)[0] : "the sky moves";
        assert a.circles.get(0)[1] == b.circles.get(0)[1] : "sideways only";
    }

    static boolean near(float a, float b) { return Math.abs(a - b) < 0.01f; }
}
