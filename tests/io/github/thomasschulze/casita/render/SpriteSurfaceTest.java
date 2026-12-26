// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Act;
import io.github.thomasschulze.casita.animation.ActStage;
import io.github.thomasschulze.casita.animation.CarCrash;
import io.github.thomasschulze.casita.animation.ShowFrame;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public final class SpriteSurfaceTest {
    private static final FigureFit FIT = ShowLayout.of(1280, 800).houseAt(0);

    public static void main(String[] args) {
        findsTheTopAndTheGapInEachColumn();
        keepsClearOfTheFace();
        nothingShowsUntilItIsPainted();
        liesOnWhatPixelguyAndHisThingsPaint();
        System.out.println("SpriteSurfaceTest passed");
    }

    /** A sprite as rows of text, a dot where it has no cell. */
    private static SpriteSurface of(String... rows) {
        int columns = rows[0].length();
        int[] cells = new int[columns * rows.length];
        for (int i = 0; i < cells.length; i++) cells[i] = rows[i / columns].charAt(i % columns) == '.' ? 0 : -1;
        SpriteSurface surface = new SpriteSurface(SpriteSurface.Kind.PIXELGUY);
        surface.place(cells, columns, rows.length, 100, 50, 4);
        return surface;
    }

    static void findsTheTopAndTheGapInEachColumn() {
        SpriteSurface surface = of("..x..", ".xx..", ".x...", ".xx..");
        surface.on(82);
        assert surface.showing() && surface.first() == 1 && surface.last() == 2 && surface.highest() == 0 && surface.lowest() == 3;
        assert surface.topAt(0) == -1 && surface.topAt(1) == 1 && surface.topAt(2) == 0 && surface.topAt(-1) == -1 && surface.topAt(9) == -1;
        assert surface.underAt(1) == 4 && surface.underAt(2) == 2 : "the first gap, not the last";
        assert surface.ground() == 8 : surface.ground();
        ShapeBatch batch = new ShapeBatch();
        surface.addCells(batch, 1, 2, 2);
        Marks marks = new Marks(400, 400);
        batch.paint(marks, false, -1);
        Marks.Mark mark = marks.all.get(0);
        assert mark.left == 104 && mark.top == 58 && mark.right == 112 && mark.bottom == 66 : mark;
    }

    static void keepsClearOfTheFace() {
        SpriteSurface surface = of("xxxx", "xxxx", "xxxx", "xxxx", "xxxx", "xxxx");
        assert surface.showing() && !surface.beforeFace(3, 0) : "nothing is a face until told";
        surface.faces(108, false, true);
        assert surface.beforeFace(2, 1) && surface.beforeFace(3, 1) && !surface.beforeFace(1, 1) && !surface.beforeFace(3, 4) && surface.held();
        surface.faces(108, true, false);
        assert surface.beforeFace(1, 1) && !surface.beforeFace(3, 1) && !surface.held();
    }

    static void nothingShowsUntilItIsPainted() {
        assert !new SpriteSurface(SpriteSurface.Kind.PARACHUTE).showing();
        assert !of("...", "...").showing() : "no cell of it";
        SpriteSurface surface = of("x");
        surface.clear();
        assert !surface.showing();
    }

    /** Whatever the frame, the topmost cells are where the topmost paint is, and nothing was painted above them. */
    static void liesOnWhatPixelguyAndHisThingsPaint() {
        int seen = 0;
        for (Act act : Act.values()) {
            PixelguyRenderer guy = new PixelguyRenderer();
            ParachuteRenderer parachute = new ParachuteRenderer();
            SportsCarRenderer car = new SportsCarRenderer(SpriteSurface.Kind.SPORTS_CAR);
            for (ShowFrame frame : new ActStage(act, new Random(3), 230).actFrames()) {
                PropLight light = PropLight.of(ShowSceneTest.STYLE, HouseLight.TOP_RIGHT);
                Boxes boxes = new Boxes();
                if (frame.pixelguy().showing()) guy.draw(boxes, frame.pixelguy(), frame.pose(), FIT, light);
                seen += boxes.lieUnder(guy.surface(), act);
                boxes = new Boxes();
                if (frame.parachute().showing()) parachute.draw(boxes, frame.parachute(), FIT, light);
                seen += boxes.lieUnder(parachute.surface(), act);
                boxes = new Boxes();
                // Smoke and glass fly above the car, and nothing lands on them.
                if (frame.sportsCar().showing() && !frame.sportsCar().smoke().showing() && !hasFlyingGlass(frame.sportsCar().crash())) {
                    car.draw(boxes, frame.sportsCar(), FIT, light);
                    seen += boxes.lieUnder(car.surface(), act);
                }
            }
        }
        assert seen > 100 : "looked at " + seen;
    }

    private static boolean hasFlyingGlass(CarCrash crash) { return crash.hasGlass() && crash.glassMillis() <= BrokenGlass.LASTS_MS; }

    private static final class Boxes extends CasitaRendererTest.Recorder {
        final List<Rectangle2D.Float> all = new ArrayList<>();
        @Override public void fillRoundRect(float left, float top, float right, float bottom, float radius, int argb) { all.add(new Rectangle2D.Float(left, top, right - left, bottom - top)); }
        @Override public void fillVerticalGradient(float left, float top, float right, float bottom, int[] argbs, float[] shares) { fillRoundRect(left, top, right, bottom, 0, 0); }

        /** 1 if it looked at a sprite's surface, which lies on these boxes. */
        int lieUnder(SpriteSurface surface, Act act) {
            if (all.isEmpty() || !surface.showing()) return 0;
            float cell = PixelguyGrid.cell(FIT);
            for (int column = surface.first(); column <= surface.last(); column++) {
                if (surface.topAt(column) < 0) continue;
                ShapeBatch batch = new ShapeBatch();
                surface.addCells(batch, column, surface.topAt(column), 1);
                Marks marks = new Marks(1280, 800);
                batch.paint(marks, false, -1);
                Marks.Mark top = marks.all.get(0);
                float highest = Float.MAX_VALUE;
                for (Rectangle2D.Float box : all) if (box.x < top.x - 0.3f * cell && box.x + box.width > top.x + 0.3f * cell) highest = Math.min(highest, box.y);
                assert Math.abs(highest - top.top) < 0.3f * cell : act + ": " + surface.kind() + " ends at " + highest + " in column " + column + ", not at " + top.top;
            }
            return 1;
        }
    }
}
