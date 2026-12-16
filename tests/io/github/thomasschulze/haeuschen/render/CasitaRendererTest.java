// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.haeuschen.render;

import io.github.thomasschulze.haeuschen.animation.MouthShape;
import io.github.thomasschulze.haeuschen.animation.Pose;
import java.util.ArrayList;
import java.util.List;

public final class CasitaRendererTest {
    /** Records what is drawn, by operation and color, and the first translation. */
    static class Recorder implements Painter {
        final List<String> calls = new ArrayList<>();
        float firstX = Float.NaN, firstY = Float.NaN;
        int depth;
        public void save() { depth++; }
        public void restore() { depth--; }
        public void translate(float dx, float dy) { if (Float.isNaN(firstX)) { firstX = dx; firstY = dy; } }
        public void rotate(float degrees) {}
        public void scale(float sx, float sy) {}
        public void fillOutline(Outline outline, int argb) { calls.add("outline " + hex(argb)); }
        public void fillCircle(float cx, float cy, float radius, int argb) { calls.add("circle " + hex(argb)); }
        public void fillOval(float left, float top, float right, float bottom, int argb) { calls.add("oval " + hex(argb)); }
        public void fillRoundRect(float left, float top, float right, float bottom, float radius, int argb) { calls.add("roundRect " + hex(argb)); }
        public void fillArc(float left, float top, float right, float bottom, float startDegrees, float sweepDegrees, int argb) { calls.add("arc " + hex(argb)); }
        public void strokeArc(float left, float top, float right, float bottom, float startDegrees, float sweepDegrees, float width, int argb) { calls.add("strokeArc " + hex(argb)); }
        public void strokeLine(float x1, float y1, float x2, float y2, float width, int argb) { calls.add("line " + hex(argb)); }
        public void fillVerticalGradient(float left, float top, float right, float bottom, int topArgb, int bottomArgb) { calls.add("gradient " + hex(topArgb) + " " + hex(bottomArgb)); }
        static String hex(int argb) { return String.format("%08X", argb); }
        long count(String prefix) { return calls.stream().filter(c -> c.startsWith(prefix)).count(); }
    }

    public static void main(String[] args) {
        drawsEachPart();
        drawsTheScreensaversExtras();
        drawsTheWeathersMoods();
        fitsTheFigureInsideThePadding();
        tracesTheHouseOutline();
        mixesColors();
        System.out.println("CasitaRendererTest passed");
    }

    static void drawsEachPart() {
        CasitaRenderer renderer = new CasitaRenderer();
        CasitaStyle style = CasitaStyle.withBodyColor(0xFF112233);

        Recorder neutral = new Recorder();
        renderer.draw(neutral, Pose.NEUTRAL, style, 100, 100, 50);
        assert neutral.depth == 0 : "every save is restored";
        assert neutral.calls.get(0).equals("outline FF112233") : neutral.calls;
        assert neutral.count("oval") == 2 && neutral.count("strokeArc") == 1 : neutral.calls;

        Recorder thinking = new Recorder();
        renderer.draw(thinking, Pose.NEUTRAL.toBuilder().mouth(MouthShape.HMM).thoughts(1, 0).build(), style, 0, 0, 10);
        assert thinking.count("circle") == 3 && thinking.count("roundRect") == 1 && thinking.count("arc") == 1 : thinking.calls;

        Recorder asleep = new Recorder();
        renderer.draw(asleep, Pose.NEUTRAL.toBuilder().sleepiness(1).eyeOpenness(0).snore(1, 0.4f).build(), style, 0, 0, 10);
        assert asleep.calls.get(0).equals("outline " + Recorder.hex(CasitaStyle.SLEEPING_BODY_COLOR));
        assert asleep.count("roundRect") == 2 : "closed eyes are lines";
        assert asleep.count("line") == 9 : "three z's of three strokes";

        Recorder listening = new Recorder();
        renderer.draw(listening, Pose.NEUTRAL.toBuilder().soundWaves(1, 0.5f, 0.2f).build(), style, 0, 0, 10);
        assert listening.count("strokeArc") == 1 + 6 : "three ripples on each side";
    }

    static void drawsTheScreensaversExtras() {
        CasitaRenderer renderer = new CasitaRenderer();
        CasitaStyle style = CasitaStyle.withBodyColor(0xFF112233);

        Recorder winking = new Recorder();
        renderer.draw(winking, Pose.NEUTRAL.toBuilder().wink(1).build(), style, 0, 0, 10);
        assert winking.count("oval") == 1 && winking.count("roundRect") == 1 : "one eye open, one shut: " + winking.calls;

        Recorder music = new Recorder();
        renderer.draw(music, Pose.NEUTRAL.toBuilder().notes(1, 0.3f).build(), style, 0, 0, 10);
        assert music.count("oval") == 2 + 3 && music.count("line") == 3 * 2 : "three notes, each a head, a stem and a flag";

        Recorder love = new Recorder();
        renderer.draw(love, Pose.NEUTRAL.toBuilder().hearts(1, 0.3f).build(), style, 0, 0, 10);
        String heart = Recorder.hex(CasitaStyle.HEART_COLOR).substring(2);
        assert love.calls.stream().filter(c -> c.startsWith("outline") && c.endsWith(heart)).count() == 3 : "three hearts, each one shape";
        assert love.depth == 0;
    }

    static void drawsTheWeathersMoods() {
        CasitaRenderer renderer = new CasitaRenderer();
        CasitaStyle style = CasitaStyle.withBodyColor(0xFF112233);
        String feature = Recorder.hex(CasitaStyle.FEATURE_COLOR);

        Recorder sad = new Recorder();
        renderer.draw(sad, Pose.NEUTRAL.toBuilder().mouth(MouthShape.FROWN).tear(1, 0.5f).build(), style, 0, 0, 10);
        assert sad.count("strokeArc " + feature) == 1 && sad.count("oval") == 2 : "a frown under round eyes: " + sad.calls;
        assert sad.count("outline " + Recorder.hex(CasitaStyle.TEAR_COLOR)) == 1 : "a tear: " + sad.calls;
        Recorder gone = new Recorder();
        renderer.draw(gone, Pose.NEUTRAL.toBuilder().tear(1, 1).build(), style, 0, 0, 10);
        assert gone.count("outline") == 1 : "a tear that has run down is gone";

        Recorder happy = new Recorder();
        renderer.draw(happy, Pose.NEUTRAL.toBuilder().eyeSmile(1).build(), style, 0, 0, 10);
        assert happy.count("oval") == 0 && happy.count("strokeArc " + feature) == 3 : "two happy arcs and the smile: " + happy.calls;
        Recorder blinking = new Recorder();
        renderer.draw(blinking, Pose.NEUTRAL.toBuilder().eyeSmile(1).eyeOpenness(0).build(), style, 0, 0, 10);
        assert blinking.count("roundRect") == 2 : "it still blinks";
        Recorder starting = new Recorder();
        renderer.draw(starting, Pose.NEUTRAL.toBuilder().eyeSmile(0.3f).build(), style, 0, 0, 10);
        assert starting.count("oval") == 2 : "round eyes until the smile is half in";
    }

    static void fitsTheFigureInsideThePadding() {
        // Wide box: the height limits the figure.
        // The box runs from left, top to right, bottom, like Painter: 1000 by 400 here.
        FigureFit wide = FigureFit.within(10, 20, 1010, 420, FigureFit.FULL_SCREEN_PADDING);
        float inner = 400 - 2 * 400 * FigureFit.FULL_SCREEN_PADDING;
        assert near(wide.houseWidth(), inner / CasitaGeometry.FIGURE_HEIGHT) : wide.houseWidth();
        assert near(wide.centerX(), 510) && wide.centerY() > 220 : "centered, the house a little low: " + wide.centerY();
        assert near(wide.centerY(), 220 + CasitaGeometry.FIGURE_DROP * wide.houseWidth());
        // Tall box: the width limits it, and the whole figure stays inside the padding.
        FigureFit tall = FigureFit.within(0, 0, 300, 900, FigureFit.DOCKED_PADDING);
        assert near(tall.houseWidth() * CasitaGeometry.FIGURE_WIDTH, 300 - 2 * 300 * FigureFit.DOCKED_PADDING);
        assert FigureFit.within(0, 0, 10, 10, 0.6f).houseWidth() == 0 : "no room, no house";
        assert FigureFit.within(50, 50, 10, 10, FigureFit.FULL_SCREEN_PADDING).houseWidth() == 0 : "an inverted box has no room";
        try {
            FigureFit.within(0, 0, 100, 100, -0.1f);
            assert false : "a negative padding is refused";
        } catch (IllegalArgumentException expected) {
            assert expected.getMessage().contains("-0.1") : expected.getMessage();
        }

        Recorder fitted = new Recorder();
        new CasitaRenderer().draw(fitted, Pose.NEUTRAL, CasitaStyle.withBodyColor(0xFF000000), wide);
        assert near(fitted.firstX, wide.centerX()) && near(fitted.firstY, wide.centerY() + CasitaGeometry.FLOOR_Y * wide.houseWidth());
    }

    static void tracesTheHouseOutline() {
        StringBuilder steps = new StringBuilder();
        CasitaGeometry.HOUSE.trace(new PathSink() {
            public void moveTo(float x, float y) { steps.append('M'); }
            public void lineTo(float x, float y) { steps.append('L'); }
            public void quadTo(float controlX, float controlY, float x, float y) { steps.append('Q'); }
            public void close() { steps.append('Z'); }
        });
        assert steps.toString().equals("MQLQLQLQLQZ") : steps;
        try {
            Outline.roundedPolygon(new float[] {0, 0, 1, 0, 1, 1}, new float[] {0.1f});
            assert false : "a missing corner cut is refused";
        } catch (IllegalArgumentException expected) {
            assert expected.getMessage().contains("6 coordinates and 1 corner cuts") : expected.getMessage();
        }
    }

    static void mixesColors() {
        assert Colors.mix(0xFF000000, 0xFFFFFFFF, 0.5f) == 0xFF808080;
        assert Colors.mix(0x00102030, 0xFF102030, 1) == 0xFF102030;
        assert Colors.fade(0xFF123456, 0) == 0x00123456;
        assert CasitaStyle.withBodyColor(0xFF112233).bodyColorAt(1) == CasitaStyle.SLEEPING_BODY_COLOR;
    }

    static boolean near(float a, float b) { return Math.abs(a - b) < 1e-3f; }
}
