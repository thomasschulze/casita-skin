// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

/** The grid that samples drawing at its cells' middles, through every move of the canvas. */
public final class PixelGridTest {
    private static final int RED = 0xFFFF0000, BLUE = 0xFF0000FF;

    public static void main(String[] args) {
        aShapeColorsTheCellsWhoseMiddleItCovers();
        theCanvasMovesTurnsAndScales();
        arcsAreWedgesAndRings();
        translucentPaintBlendsOver();
        blendsAreFlat();
        thinStrokesAndBoxesKeepAtLeastOneCell();
        theGridMayStartAnywhere();
        roundShapesComeOutEvenWhereverTheyStand();
        System.out.println("PixelGridTest passed");
    }

    /** A grid of 10 by 10 cells, one wide each, from 0, 0. */
    private static PixelGrid grid() {
        PixelGrid grid = new PixelGrid();
        grid.reset(10, 10, 0, 0, 1);
        return grid;
    }

    static void aShapeColorsTheCellsWhoseMiddleItCovers() {
        PixelGrid grid = grid();
        grid.fillCircle(5, 5, 2, RED);
        assert grid.color(5, 5) == RED && grid.color(3, 5) == RED : "the middles within 2 of 5, 5";
        assert grid.color(2, 5) == 0 && grid.color(7, 7) == 0 : "and none farther: 2.55 and 3.54 away";
        grid.fillRoundRect(0, 0, 2, 2, 0, BLUE);
        assert grid.color(0, 0) == BLUE && grid.color(1, 1) == BLUE && grid.color(2, 2) == 0;
        grid.fillOval(6, 0, 10, 4, BLUE);
        assert grid.color(7, 0) == BLUE && grid.color(9, 0) == 0 : "the oval's corner stays empty";
        grid.fillOutline(Outline.roundedPolygon(new float[] {0, 6, 4, 6, 0, 10}, new float[] {0, 0, 0}), RED);
        assert grid.color(0, 6) == RED && grid.color(1, 7) == RED && grid.color(3, 8) == 0 : "the triangle's corner and not past its slope";
        grid.reset(10, 10, 0, 0, 1);
        assert grid.color(5, 5) == 0 : "a reset grid is empty";
    }

    static void theCanvasMovesTurnsAndScales() {
        PixelGrid grid = grid();
        grid.save();
        grid.translate(5.5f, 2.5f);
        grid.rotate(90);
        grid.strokeLine(0, 0, 4, 0, 0.5f, RED);
        grid.restore();
        for (int row = 2; row <= 6; row++) assert grid.color(5, row) == RED : "turned to run down, row " + row;
        assert grid.color(6, 4) == 0 && grid.color(4, 4) == 0 && grid.color(5, 7) == 0;
        grid.save();
        grid.scale(2, 1);
        grid.fillCircle(0.5f, 1, 0.6f, BLUE);
        grid.restore();
        assert grid.color(0, 0) == BLUE && grid.color(1, 0) == BLUE : "drawn twice as wide";
        grid.fillCircle(9, 9, 0.8f, BLUE);
        assert grid.color(9, 9) == BLUE : "and back where it was after the restore";
    }

    static void arcsAreWedgesAndRings() {
        PixelGrid grid = grid();
        grid.fillArc(1, 1, 9, 9, 0, 180, RED);
        assert grid.color(5, 7) == RED && grid.color(5, 2) == 0 : "from the right through the bottom: a lower half";
        grid = grid();
        grid.strokeArc(1, 1, 9, 9, 0, 360, 1, BLUE);
        assert grid.color(4, 4) == 0 && grid.color(5, 5) == 0 : "a ring is empty in the middle";
        assert grid.color(1, 4) == BLUE && grid.color(8, 5) == BLUE && grid.color(4, 1) == BLUE && grid.color(5, 8) == BLUE : "and whole all round";
        grid = grid();
        grid.strokeArc(1, 1, 9, 9, 0, 90, 1, BLUE);
        assert grid.color(8, 5) == BLUE && grid.color(5, 8) == BLUE && grid.color(4, 8) == 0 && grid.color(1, 4) == 0 && grid.color(4, 1) == 0 : "a quarter from the right down";
    }

    static void translucentPaintBlendsOver() {
        PixelGrid grid = grid();
        grid.fillRoundRect(0, 0, 10, 10, 0, 0xFF000000);
        grid.fillCircle(5, 5, 1, 0x80FFFFFF);
        assert grid.color(5, 5) == 0xFF808080 : Integer.toHexString(grid.color(5, 5));
        grid.fillGlow(0.5f, 0.5f, 0.5f, 0x00FFFFFF);
        assert grid.color(0, 0) == 0xFF000000 : "an invisible glow leaves it";
    }

    /** A sprite has no blends: each is drawn in the color half way along it. */
    static void blendsAreFlat() {
        Outline square = Outline.roundedPolygon(new float[] {0, 0, 10, 0, 10, 10, 0, 10}, new float[] {0, 0, 0, 0});
        PixelGrid grid = grid();
        grid.fillOutlineGradient(square, 0, 0, 0xFF000000, 10, 0, 0xFFFFFFFF);
        assert grid.color(0, 0) == 0xFF808080 && grid.color(9, 9) == 0xFF808080;
        grid.fillOutlineGradient(square, 0, 0, 10, 0, new int[] {RED, BLUE, 0xFF00FF00}, new float[] {0, 0.5f, 1});
        assert grid.color(3, 3) == BLUE;
        grid.fillVerticalGradient(0, 0, 10, 10, new int[] {RED, 0xFF00FF00}, new float[] {0, 1});
        assert grid.color(9, 0) == 0xFF808000 : Integer.toHexString(grid.color(9, 0));
        grid.fillBall(5, 5, 1, 0.5f, -0.5f, 0xFFFFFFFF, 0xFF000000);
        assert grid.color(5, 5) == 0xFF808080;
    }

    /** What is thinner than a cell is drawn a cell thick, so the face's lines never break up or vanish. */
    static void thinStrokesAndBoxesKeepAtLeastOneCell() {
        PixelGrid grid = grid();
        grid.strokeLine(0.5f, 4.2f, 9.5f, 4.2f, 0.05f, RED);
        for (int column = 0; column < 10; column++) assert grid.color(column, 4) == RED : "unbroken at " + column;
        grid.fillRoundRect(2, 7.1f, 8, 7.3f, 0.1f, BLUE);
        assert grid.color(5, 7) == BLUE : "a shut eye's line";
        grid.save();
        grid.scale(0.1f, 0.1f);
        grid.strokeArc(10, 10, 90, 90, 0, 360, 0.5f, RED);
        grid.restore();
        assert grid.color(1, 5) == RED && grid.color(8, 4) == RED : "a thin ring, scaled down, still a cell thick";
    }

    /**
     * A disc or a ring lands with its middle on the nearest corner of a cell, so it comes out the same on either side of
     * it, up and down, as a pixel artist draws one, wherever between the cells it was drawn and however the canvas moved.
     */
    static void roundShapesComeOutEvenWhereverTheyStand() {
        for (float x = 4; x < 5.01f; x += 0.13f) {
            for (float y = 4; y < 5.01f; y += 0.17f) {
                PixelGrid disc = grid();
                disc.save();
                disc.translate(0.3f, 0);
                disc.fillCircle(x - 0.3f, y, 1.7f, RED);
                disc.restore();
                assert even(disc) : "a disc at " + x + ", " + y;
                PixelGrid ring = grid();
                ring.strokeArc(x - 2.3f, y - 2.3f, x + 2.3f, y + 2.3f, 0, 360, 1.2f, BLUE);
                assert even(ring) : "a ring at " + x + ", " + y;
            }
        }
    }

    /** Whether what is drawn in the grid is the same mirrored left to right and top to bottom about one middle. */
    private static boolean even(PixelGrid grid) {
        int left = 10, right = -1, top = 10, bottom = -1;
        for (int row = 0; row < 10; row++) {
            for (int column = 0; column < 10; column++) {
                if (grid.color(column, row) == 0) continue;
                left = Math.min(left, column);
                right = Math.max(right, column);
                top = Math.min(top, row);
                bottom = Math.max(bottom, row);
            }
        }
        for (int row = top; row <= bottom; row++) {
            for (int column = left; column <= right; column++) {
                boolean drawn = grid.color(column, row) != 0;
                if (drawn != (grid.color(left + right - column, row) != 0) || drawn != (grid.color(column, top + bottom - row) != 0)) return false;
            }
        }
        return true;
    }

    static void theGridMayStartAnywhere() {
        PixelGrid grid = new PixelGrid();
        grid.reset(4, 2, -1, 0.5f, 0.5f);
        assert grid.columns() == 4 && grid.rows() == 2 && grid.cell() == 0.5f;
        assert grid.middleX(0) == -0.75f && grid.middleY(1) == 1.25f;
        grid.fillCircle(0.5f, 1, 0.4f, RED);
        assert grid.color(3, 1) == RED;
    }
}
