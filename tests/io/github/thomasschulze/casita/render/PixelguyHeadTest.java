// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Pixelguy;
import io.github.thomasschulze.casita.animation.Pixelguy.Face;
import io.github.thomasschulze.casita.animation.Pixelguy.Hair;
import io.github.thomasschulze.casita.animation.Pixelguy.Move;
import io.github.thomasschulze.casita.animation.Pose;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.zip.CRC32;

/** Pixelguy's head: any face and any shape of his hair on any of his frames, put together before the light. */
public final class PixelguyHeadTest {
    private static final CasitaStyle STYLE = CasitaStyle.of(CasitaStyle.DEFAULT_BODY_COLOR).withSoftLight(true);
    private static final FigureFit FIT = FigureFit.within(0, 0, 1280, 800, FigureFit.FULL_SCREEN_PADDING);
    private static final PropLight DAY = PropLight.of(STYLE, HouseLight.TOP_RIGHT);
    /** The most rectangles he takes, but as he pops the skateboard, his busiest frame, with his hair on end. */
    private static final int MOST_RECTANGLES = 850, MOST_POPPING = 876;
    /** Every pixel of his frames before the head was a layer of its own, the {@link #FRAMES_THEN} there were. */
    private static final long NEUTRAL_THEN = 0x7D6E36F8L;
    private static final int FRAMES_THEN = 169;
    /** The crash test dummy's frames and the view of its head, by their places in {@link PixelguyFrames} and {@link PixelguyHeads}. */
    private static final int DUMMY_FRAMES = 16, DUMMY_VIEW = 4;

    public static void main(String[] args) {
        hisMovesTurnAsTheyAreDrawn();
        heLooksNeutralWithStillHairUnlessTold();
        withANeutralFaceAndStillHairNoFrameChanges();
        everyLookIsPutTogetherAsTheToolDoes();
        noLookIsCutOff();
        noLookTakesTooManyRectangles();
        facingLeftEveryLookIsMirrored();
        onHisHandsHisHairHangsBelowTheFloorLine();
        asADummyHeHasTheMoldedHeadInHisOwnHair();
        noExpressionMovesTheDummysFace();
        nothingFindsHoldOnTheDummysHead();
        System.out.println("PixelguyHeadTest passed");
    }

    static void heLooksNeutralWithStillHairUnlessTold() {
        Pixelguy guy = Pixelguy.of(0.5f, 0, false, Move.RUN, 0.2f), glad = guy.looking(Face.JOY, Hair.STREAM);
        assert guy.face() == Face.NEUTRAL && guy.hair() == Hair.STILL && Pixelguy.NONE.face() == Face.NEUTRAL : "neutral: " + guy;
        assert glad.face() == Face.JOY && glad.hair() == Hair.STREAM && glad.move() == Move.RUN && glad.x() == 0.5f : "he only looks different: " + glad;
        assert glad.holding(1).face() == Face.JOY && glad.holding(1).hair() == Hair.STREAM : "holding on to the house he keeps his look";
        assert !glad.equals(guy) && !glad.equals(guy.looking(Face.JOY, Hair.STILL)) && !glad.equals(guy.looking(Face.SMILE, Hair.STREAM)) : "a look is part of him";
        assert glad.looking(Face.NEUTRAL, Hair.STILL).equals(guy) && glad.looking(Face.NEUTRAL, Hair.STILL).hashCode() == guy.hashCode();
        for (Runnable faceless : new Runnable[] {() -> guy.looking(null, Hair.STILL), () -> guy.looking(Face.JOY, null)}) {
            boolean refused = false;
            try { faceless.run(); } catch (IllegalArgumentException expected) { refused = true; }
            assert refused : "always a face and hair";
        }
    }

    /** The frames there were are, cell by cell and color by color, as they were with their heads drawn in. */
    static void withANeutralFaceAndStillHairNoFrameChanges() {
        CRC32 sum = new CRC32();
        for (int frame = 0; frame < FRAMES_THEN; frame++) {
            for (int row = 0; row < PixelguyFrames.CANVAS_HEIGHT; row++) {
                for (int column = 0; column < PixelguyFrames.CANVAS_WIDTH; column++) {
                    int color = PixelguySprite.colorAt(frame, column, row);
                    for (int at = 0; at < 32; at += 8) sum.update(color >>> at);
                }
            }
        }
        assert sum.getValue() == NEUTRAL_THEN : "his neutral frames have changed: " + Long.toHexString(sum.getValue());
    }

    /** The sprite turns, mirrors and layers the heads exactly as tools/pixelguy/author.py, which rests each pose on the floor. */
    static void everyLookIsPutTogetherAsTheToolDoes() {
        PixelguyFigure figure = new PixelguyFigure();
        byte[] cells = new byte[PixelguyFigure.WIDTH * PixelguyFigure.HEIGHT];
        for (int frame = 0; frame < PixelguyFrames.NAMES.length; frame++) {
            CRC32 sum = new CRC32();
            for (Face face : Face.values()) sum.update(cellsOf(figure, frame, face, Hair.STILL, cells));
            for (Hair hair : Hair.values()) sum.update(cellsOf(figure, frame, Face.NEUTRAL, hair, cells));
            assert (int) sum.getValue() == PixelguyLooks.SUMS[frame] : PixelguyFrames.NAMES[frame] + " is put together differently";
        }
    }

    private static byte[] cellsOf(PixelguyFigure figure, int frame, Face face, Hair hair, byte[] cells) {
        figure.compose(frame, face, hair);
        for (int i = 0; i < cells.length; i++) cells[i] = (byte) figure.indexAt(i % PixelguyFigure.WIDTH, i / PixelguyFigure.WIDTH);
        return cells;
    }

    /** No look reaches the edge of the room it is put together in, so none is cut off or wraps round. */
    static void noLookIsCutOff() {
        PixelguyFigure figure = new PixelguyFigure();
        for (int frame = 0; frame < PixelguyFrames.NAMES.length; frame++) {
            for (Hair hair : Hair.values()) {
                figure.compose(frame, Face.NEUTRAL, hair);
                assert figure.left() > 0 && figure.top() > 0 && figure.left() + figure.columns() < PixelguyFigure.WIDTH
                        && figure.top() + figure.rows() < PixelguyFigure.HEIGHT : PixelguyFrames.NAMES[frame] + " with " + hair;
            }
        }
    }

    static void noLookTakesTooManyRectangles() {
        PixelguySprite sprite = new PixelguySprite();
        for (int frame = 0; frame < PixelguyFrames.NAMES.length; frame++) {
            for (Face face : Face.values()) {
                for (Hair hair : Hair.values()) {
                    PixelguyTest.Cells cells = new PixelguyTest.Cells();
                    sprite.paint(cells, frame, face, hair, false, 0, 0, 1, DAY);
                    boolean busiest = "pop".equals(PixelguyFrames.NAMES[frame]) && (hair == Hair.LIFTED || hair == Hair.FLYING);
                    assert cells.rects.size() <= (busiest ? MOST_POPPING : MOST_RECTANGLES) : PixelguyFrames.NAMES[frame] + ", " + face + ", " + hair + " takes " + cells.rects.size() + " rectangles";
                }
            }
        }
    }

    static void facingLeftEveryLookIsMirrored() {
        PixelguySprite sprite = new PixelguySprite();
        for (Move move : new Move[] {Move.RUN, Move.CARTWHEEL, Move.LOOK_LEFT}) {
            int frame = PixelguyFrames.of(move)[1];
            for (Hair hair : Hair.values()) {
                Map<Long, Integer> right = grid(sprite, frame, hair, false), left = grid(sprite, frame, hair, true);
                Map<Long, Integer> mirrored = new HashMap<>();
                for (Map.Entry<Long, Integer> cell : right.entrySet()) {
                    long column = cell.getKey() >> 32;
                    mirrored.put(PixelguyFrames.CANVAS_WIDTH - 1 - column << 32 | cell.getKey() & 0xFFFFFFFFL, cell.getValue());
                }
                assert left.equals(mirrored) : move + " with " + hair;
            }
        }
    }

    private static Map<Long, Integer> grid(PixelguySprite sprite, int frame, Hair hair, boolean facingLeft) {
        PixelguyTest.Cells cells = new PixelguyTest.Cells();
        sprite.paint(cells, frame, Face.SMILE, hair, facingLeft, 0, 0, 1, PixelguyTest.PLAIN);
        return cells.grid(1, PixelguyFigure.HEIGHT);
    }

    /** His flying hair hangs down as he stands on his hands, all of it, below the line his hands rest on. */
    static void onHisHandsHisHairHangsBelowTheFloorLine() {
        float cell = FIT.houseWidth() / Pixelguy.CELLS_PER_HOUSE;
        Pixelguy onHisHands = Pixelguy.of(0, 0.2f, false, Move.CARTWHEEL, 6.5f / PixelguyFrames.of(Move.CARTWHEEL).length);
        float still = bottom(onHisHands), flying = bottom(onHisHands.looking(Face.JOY, Hair.FLYING));
        int below = Math.round((flying - still) / cell);
        assert below == 5 : "five rows below his hands: " + below;
        assert "cartwheel6".equals(PixelguyFrames.NAMES[PixelguySprite.frameOf(onHisHands)]);
    }

    private static float bottom(Pixelguy guy) {
        PixelguyTest.Cells cells = new PixelguyTest.Cells();
        new PixelguyRenderer().draw(cells, guy, Pose.NEUTRAL, FIT, DAY);
        return cells.bottom();
    }

    /** The frames of the dummy's moves, and no others, wear its head, turned with the body as one piece, in the hair of the side view. */
    static void asADummyHeHasTheMoldedHeadInHisOwnHair() {
        Set<Integer> dummys = dummyFrames();
        assert dummys.size() == DUMMY_FRAMES : "the dummy's frames: " + dummys;
        for (int frame = 0; frame < PixelguyFrames.NAMES.length; frame++) {
            assert PixelguyFrames.HEADS[frame][0] == DUMMY_VIEW == dummys.contains(frame) : PixelguyFrames.NAMES[frame] + " wears view " + PixelguyFrames.HEADS[frame][0];
        }
        assert Arrays.equals(PixelguyHeads.HAIR[DUMMY_VIEW], PixelguyHeads.HAIR[SportsCarDriver.SIDE]) : "his own hair, not a copy";
    }

    /** Whatever expression a move, an act or a blink asks for, not a cell of the dummy changes, in any shape of his hair. */
    static void noExpressionMovesTheDummysFace() {
        PixelguyFigure figure = new PixelguyFigure();
        byte[] still = new byte[PixelguyFigure.WIDTH * PixelguyFigure.HEIGHT], other = new byte[still.length];
        for (int frame : dummyFrames()) {
            for (Hair hair : Hair.values()) {
                cellsOf(figure, frame, Face.NEUTRAL, hair, still);
                for (Face face : Face.values()) {
                    assert Arrays.equals(still, cellsOf(figure, frame, face, hair, other)) : PixelguyFrames.NAMES[frame] + " with " + face + ", " + hair;
                }
            }
        }
    }

    /** However the dummy's head is turned and its hair swings, each column of the head begins with hair or with the outline, on which no snow, hail or dew lies. */
    static void nothingFindsHoldOnTheDummysHead() {
        PixelguyFigure figure = new PixelguyFigure();
        byte[][] bodies = PixelFrames.read(PixelguyFrames.NAMES, PixelguyFrames.BOXES, PixelguyFrames.RUN_BASE, PixelguyFrames.RUNS);
        for (int frame : dummyFrames()) {
            int[] box = PixelguyFrames.BOXES[frame];
            for (Hair hair : Hair.values()) {
                figure.compose(frame, Face.NEUTRAL, hair);
                int outlined = 0;
                for (int column = figure.left(); column < figure.left() + figure.columns(); column++) {
                    int row = figure.top();
                    while (row < figure.top() + figure.rows() && figure.indexAt(column, row) == 0) row++;
                    int x = column - box[0], y = row - box[1];
                    boolean body = x >= 0 && x < box[2] && y >= 0 && y < box[3] && bodies[frame][y * box[2] + x] != 0;
                    int color = figure.indexAt(column, row);
                    if (body || PixelguyFigure.isHair(color)) continue;
                    assert PixelguyFigure.isSkin(color) : PixelguyFrames.NAMES[frame] + ", " + hair + ": color " + color + " on top at " + column + ", " + row;
                    outlined++;
                }
                if ("dummy_lie1".equals(PixelguyFrames.NAMES[frame])) assert outlined > 0 : "on his back his face lies open to the sky";
            }
        }
    }

    private static Set<Integer> dummyFrames() {
        Set<Integer> frames = new TreeSet<>();
        for (Move move : Move.values()) if (move.name().startsWith("DUMMY_")) for (int frame : PixelguyFrames.of(move)) frames.add(frame);
        return frames;
    }

    /** Each move turns by as much as its frames do, in the middle of each: his hair, which swings after his head, relies on it. */
    static void hisMovesTurnAsTheyAreDrawn() {
        for (Move move : Move.values()) {
            int[] frames = PixelguyFrames.of(move);
            for (int i = 0; i < frames.length; i++) {
                int[] head = PixelguyFrames.HEADS[frames[i]];
                double drawn = 90 * head[4] + Math.toDegrees(2 * Math.atan(-PixelguyFrames.SHEARS[head[5]][0]));
                double off = move.turnAt((i + 0.5f) / frames.length) - drawn;
                assert Math.abs(off - 360 * Math.rint(off / 360)) < 0.1 : move + " " + i + " is drawn turned by " + drawn + ", off by " + off;
            }
        }
    }
}
