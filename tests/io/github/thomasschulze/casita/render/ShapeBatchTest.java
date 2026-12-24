// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import java.util.List;

public final class ShapeBatchTest {
    public static void main(String[] args) {
        roundsKeepTheirSizeAndTurn();
        boxesKeepTheirCorners();
        everyShapeRunsClockwise();
        anEmptyOneCostsNothingAndAFullOneLeavesTheRestOut();
        System.out.println("ShapeBatchTest passed");
    }

    private static List<Marks.Mark> drawn(ShapeBatch batch, boolean soft) {
        Marks marks = new Marks(1000, 1000);
        batch.paint(marks, soft, 0xFFABCDEF);
        assert marks.cost.calls <= 1 : "one call for all: " + marks.cost.calls;
        return marks.of("shape");
    }

    static void roundsKeepTheirSizeAndTurn() {
        ShapeBatch batch = new ShapeBatch();
        batch.round(100, 200, 30, 10, 1, 0);
        batch.round(400, 200, 30, 10, 0, 1);
        batch.circle(600, 200, 20);
        List<Marks.Mark> marks = drawn(batch, true);
        assert marks.size() == 3 && Math.abs(marks.get(0).wide() - 60) < 2 && Math.abs(marks.get(0).tall() - 20) < 1 : "as long and as wide as asked: " + marks.get(0);
        assert Math.abs(marks.get(1).wide() - 20) < 1 && Math.abs(marks.get(1).tall() - 60) < 2 : "turned upright: " + marks.get(1);
        assert Math.hypot(marks.get(2).x - 600, marks.get(2).y - 200) < 0.1 && Math.abs(marks.get(2).wide() - 40) < 1.5 : "a circle: " + marks.get(2);
    }

    static void boxesKeepTheirCorners() {
        ShapeBatch batch = new ShapeBatch();
        batch.box(10, 20, 14, 26);
        Marks.Mark box = drawn(batch, false).get(0);
        assert box.left == 10 && box.top == 20 && box.right == 14 && box.bottom == 26 : box;
    }

    /** One path fills by its winding, so shapes that ran against each other would cut holes where they overlap. */
    static void everyShapeRunsClockwise() {
        ShapeBatch batch = new ShapeBatch();
        batch.round(100, 200, 30, 10, 0.6f, -0.8f);
        batch.box(10, 20, 14, 26);
        batch.paint(new CasitaRendererTest.Recorder() {
            @Override public void fillShapes(float[] points, int corners, int count, boolean soft, int argb) {
                for (int shape = 0; shape < count; shape++) {
                    double area = 0;
                    for (int k = 0; k < corners; k++) {
                        int a = 2 * (shape * corners + k), b = 2 * (shape * corners + (k + 1) % corners);
                        area += points[a] * points[b + 1] - points[b] * points[a + 1];
                    }
                    assert area > 0 : "shape " + shape + " runs clockwise, y down";
                }
            }
        }, true, -1);
    }

    static void anEmptyOneCostsNothingAndAFullOneLeavesTheRestOut() {
        ShapeBatch batch = new ShapeBatch();
        batch.circle(5, 5, 0);
        assert drawn(batch, true).isEmpty() : "nothing without a size";
        for (int i = 0; i < ShapeBatch.MOST + 5; i++) batch.box(i, 0, i + 1, 1);
        assert batch.count() == ShapeBatch.MOST && drawn(batch, false).size() == ShapeBatch.MOST;
        batch.start();
        assert batch.count() == 0 && drawn(batch, true).isEmpty() : "emptied for the next frame";
    }
}
