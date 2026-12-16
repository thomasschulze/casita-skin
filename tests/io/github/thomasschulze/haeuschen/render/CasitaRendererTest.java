// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.haeuschen.render;

import io.github.thomasschulze.haeuschen.animation.MouthShape;
import io.github.thomasschulze.haeuschen.animation.Pose;
import java.util.ArrayList;
import java.util.List;

public final class CasitaRendererTest {
    /** Records what is drawn, by operation and color. */
    static final class Recorder implements Painter {
        final List<String> calls = new ArrayList<>();
        int depth;
        public void save() { depth++; }
        public void restore() { depth--; }
        public void translate(float dx, float dy) {}
        public void rotate(float degrees) {}
        public void scale(float sx, float sy) {}
        public void fillOutline(Outline outline, int argb) { calls.add("outline " + hex(argb)); }
        public void fillCircle(float cx, float cy, float radius, int argb) { calls.add("circle " + hex(argb)); }
        public void fillOval(float l, float t, float r, float b, int argb) { calls.add("oval " + hex(argb)); }
        public void fillRoundRect(float l, float t, float r, float b, float radius, int argb) { calls.add("roundRect " + hex(argb)); }
        public void fillArc(float l, float t, float r, float b, float start, float sweep, int argb) { calls.add("arc " + hex(argb)); }
        public void strokeArc(float l, float t, float r, float b, float start, float sweep, float width, int argb) { calls.add("strokeArc " + hex(argb)); }
        public void strokeLine(float x1, float y1, float x2, float y2, float width, int argb) { calls.add("line " + hex(argb)); }
        static String hex(int argb) { return String.format("%08X", argb); }
        long count(String prefix) { return calls.stream().filter(c -> c.startsWith(prefix)).count(); }
    }

    public static void main(String[] args) {
        CasitaRenderer renderer = new CasitaRenderer();
        CasitaStyle style = CasitaStyle.withBody(0xFF112233);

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
        assert asleep.calls.get(0).equals("outline " + Recorder.hex(CasitaStyle.SLEEP_BODY));
        assert asleep.count("roundRect") == 2 : "closed eyes are lines";
        assert asleep.count("line") == 9 : "three z's of three strokes";

        Recorder listening = new Recorder();
        renderer.draw(listening, Pose.NEUTRAL.toBuilder().soundWaves(1, 0.5f, 0.2f).build(), style, 0, 0, 10);
        assert listening.count("strokeArc") == 1 + 6 : "three ripples on each side";

        assert Colors.mix(0xFF000000, 0xFFFFFFFF, 0.5f) == 0xFF808080;
        assert Colors.fade(0xFF123456, 0) == 0x00123456;
        assert CasitaGeometry.houseWidthToFit(170, 1000) == 100;
        System.out.println("CasitaRendererTest passed");
    }
}
