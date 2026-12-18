// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Accent;
import io.github.thomasschulze.casita.animation.ActStage;
import io.github.thomasschulze.casita.animation.Pose;
import io.github.thomasschulze.casita.animation.ShowFrame;
import io.github.thomasschulze.casita.animation.Trick;
import java.util.Random;

public final class SolidCasitaRendererTest {
    private static final CasitaStyle STYLE = CasitaStyle.withBodyColor(0xFF112233);

    public static void main(String[] args) {
        drawsTheHouseSolidWithItsFace();
        turnedRoundItShowsNoFace();
        everyActStaysUnderTheCapAndInsideTheFigure();
        showSceneTakesEitherLook();
        System.out.println("SolidCasitaRendererTest passed");
    }

    static void drawsTheHouseSolidWithItsFace() {
        CasitaRendererTest.Recorder rest = new CasitaRendererTest.Recorder();
        new SolidCasitaRenderer().draw(rest, Pose.NEUTRAL, STYLE, 100, 100, 50);
        assert rest.depth == 0 : "every save is restored";
        assert rest.count("outline") == 0 : "no flat house: " + rest.calls;
        assert rest.calls.get(0).startsWith("polygon") : rest.calls;
        long polygons = rest.count("polygon");
        assert polygons >= 4 && polygons <= SolidCasitaRenderer.POLYGON_CAP : "silhouette, front, left wall and roof: " + polygons;
        assert rest.count("oval") == 2 && rest.count("strokeArc") == 1 : "two eyes and a smile: " + rest.calls;
        int lastPolygon = 0, firstOval = -1;
        for (int i = 0; i < rest.calls.size(); i++) {
            if (rest.calls.get(i).startsWith("polygon")) lastPolygon = i;
            if (firstOval < 0 && rest.calls.get(i).startsWith("oval")) firstOval = i;
        }
        assert firstOval > lastPolygon
                : "the face goes on top of the walls";

        CasitaRendererTest.Recorder crying = new CasitaRendererTest.Recorder();
        new SolidCasitaRenderer().draw(crying, Pose.NEUTRAL.toBuilder().tear(1, 0.5f).build(), STYLE, 0, 0, 10);
        assert tears(crying) == 1 : "a tear runs down the front wall: " + crying.calls;
    }

    /** From behind, the back wall is plain: no eyes, no mouth, no tear; the sound waves around the house still show. */
    static void turnedRoundItShowsNoFace() {
        CasitaRendererTest.Recorder back = new CasitaRendererTest.Recorder();
        Pose pose = Pose.NEUTRAL.toBuilder().turn(180).tear(1, 0.5f).soundWaves(Accent.of(1, 0.2f), 0.5f).build();
        new SolidCasitaRenderer().draw(back, pose, STYLE, 0, 0, 10);
        assert back.depth == 0;
        assert back.count("oval") == 0 && tears(back) == 0 : back.calls;
        assert back.count("strokeArc") == 6 : "three ripples on each side, no smile: " + back.calls;
    }

    /** How much more room than the flat house the solid one may take over an act, in house widths. */
    private static final float SOLID_MARGIN = 0.02f;

    /**
     * In every frame of every act the solid house fills at most {@link SolidCasitaRenderer#POLYGON_CAP} polygons and, with
     * its board and its legs, takes hardly more room over the act than the flat house does; in the skateboard acts,
     * which the flat house fits into the figure's room in every frame, it fits too.
     */
    static void everyActStaysUnderTheCapAndInsideTheFigure() {
        SolidCasitaRenderer solid = new SolidCasitaRenderer();
        CasitaRenderer flat = new CasitaRenderer();
        float halfWidth = CasitaGeometry.FIGURE_WIDTH / 2, middle = -CasitaGeometry.FIGURE_DROP, halfHeight = CasitaGeometry.FIGURE_HEIGHT / 2;
        for (Trick trick : Trick.values()) {
            boolean skateboard = trick == Trick.KICKFLIP || trick == Trick.OLLIE || trick == Trick.MOONWALK;
            float[] solidRoom = {Float.MAX_VALUE, Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE}, flatRoom = solidRoom.clone();
            for (ShowFrame frame : new ActStage(trick, new Random(4), 16).act()) {
                HouseExtent extent = new HouseExtent();
                solid.draw(extent, frame.pose(), STYLE, 0, 0, 1);
                assert extent.polygons <= SolidCasitaRenderer.POLYGON_CAP : trick + ": " + extent.polygons + " polygons";
                CasitaRendererTest.TurnedExtent seen = extent.seen, flatSeen = new CasitaRendererTest.TurnedExtent();
                flat.draw(flatSeen, frame.pose(), STYLE, 0, 0, 1);
                grow(solidRoom, seen);
                grow(flatRoom, flatSeen);
                if (!skateboard) continue;
                assert seen.left >= -halfWidth && seen.right <= halfWidth : trick + " inside sideways: " + seen.left + ", " + seen.right;
                assert seen.top >= middle - halfHeight && seen.bottom <= middle + halfHeight : trick + " inside up and down: " + seen.top + ", " + seen.bottom;
            }
            assert solidRoom[0] >= flatRoom[0] - SOLID_MARGIN && solidRoom[1] >= flatRoom[1] - SOLID_MARGIN
                    && solidRoom[2] <= flatRoom[2] + SOLID_MARGIN && solidRoom[3] <= flatRoom[3] + SOLID_MARGIN
                    : trick + " takes about the flat house's room: " + java.util.Arrays.toString(solidRoom) + " against " + java.util.Arrays.toString(flatRoom);
        }
    }

    /** Widens {@code room}, left, top, right and bottom, to take in what {@code seen} measured. */
    private static void grow(float[] room, CasitaRendererTest.TurnedExtent seen) {
        room[0] = Math.min(room[0], seen.left);
        room[1] = Math.min(room[1], seen.top);
        room[2] = Math.max(room[2], seen.right);
        room[3] = Math.max(room[3], seen.bottom);
    }

    static void showSceneTakesEitherLook() {
        try {
            new ShowScene(null);
            assert false : "a scene needs a figure";
        } catch (IllegalArgumentException expected) {
            // As it should.
        }
        new ShowScene(new SolidCasitaRenderer());
    }

    private static long tears(CasitaRendererTest.Recorder recorder) {
        String tear = CasitaRendererTest.Recorder.hex(CasitaStyle.TEAR_COLOR).substring(2);
        return recorder.calls.stream().filter(c -> c.startsWith("outline") && c.endsWith(tear)).count();
    }

    /**
     * Measures the house's polygons and whatever is drawn before them (the board and the legs) on the page, and counts
     * the polygons; the face and the accents after them are left out.
     */
    private static final class HouseExtent implements Painter {
        final CasitaRendererTest.TurnedExtent seen = new CasitaRendererTest.TurnedExtent();
        int polygons;
        public void save() { seen.save(); }
        public void restore() { seen.restore(); }
        public void translate(float dx, float dy) { seen.translate(dx, dy); }
        public void rotate(float degrees) { seen.rotate(degrees); }
        public void scale(float sx, float sy) { seen.scale(sx, sy); }
        public void fillPolygon(float[] xy, int pointCount, int argb) { polygons++; seen.fillPolygon(xy, pointCount, argb); }
        public void fillOutline(Outline outline, int argb) { if (polygons == 0) seen.fillOutline(outline, argb); }
        public void fillCircle(float cx, float cy, float r, int argb) { if (polygons == 0) seen.fillCircle(cx, cy, r, argb); }
        public void fillOval(float l, float t, float r, float b, int argb) { if (polygons == 0) seen.fillOval(l, t, r, b, argb); }
        public void fillRoundRect(float l, float t, float r, float b, float radius, int argb) { if (polygons == 0) seen.fillRoundRect(l, t, r, b, radius, argb); }
        public void fillArc(float l, float t, float r, float b, float start, float sweep, int argb) { if (polygons == 0) seen.fillArc(l, t, r, b, start, sweep, argb); }
        public void strokeArc(float l, float t, float r, float b, float start, float sweep, float w, int argb) { if (polygons == 0) seen.strokeArc(l, t, r, b, start, sweep, w, argb); }
        public void strokeLine(float x1, float y1, float x2, float y2, float w, int argb) { if (polygons == 0) seen.strokeLine(x1, y1, x2, y2, w, argb); }
        public void fillVerticalGradient(float l, float t, float r, float b, int topArgb, int bottomArgb) {}
    }
}
