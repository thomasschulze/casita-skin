// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Act;
import io.github.thomasschulze.casita.animation.ActStage;
import io.github.thomasschulze.casita.animation.Pose;
import io.github.thomasschulze.casita.animation.ShowFrame;
import io.github.thomasschulze.casita.animation.Skateboard;
import java.awt.geom.AffineTransform;
import java.awt.geom.Area;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.util.Random;

public final class HouseSurfaceTest {
    private static final FigureFit FIT = ShowLayout.of(1280, 800).houseAt(0);
    /** A pixel on that screen, in house widths. */
    private static final float PIXEL = 1 / FIT.houseWidth();

    public static void main(String[] args) {
        theRoofsEdgeIsWhereTheHouseEnds();
        noRoofLiesBesideTheHouse();
        theFrontIsWhereTheFaceIs();
        theFloorLiesUnderTheHouseAndItsDeck();
        pixelCasitaTellsItsCells();
        System.out.println("HouseSurfaceTest passed");
    }

    /** All that a house is filled with, as one shape on the screen. */
    private static final class Silhouette extends CasitaRendererTest.Recorder {
        final MovedCanvas canvas = new MovedCanvas();
        final Area filled = new Area();
        @Override public void save() { canvas.save(); }
        @Override public void restore() { canvas.restore(); }
        @Override public void translate(float dx, float dy) { canvas.translate(dx, dy); }
        @Override public void rotate(float degrees) { canvas.rotate(degrees); }
        @Override public void scale(float sx, float sy) { canvas.scale(sx, sy); }
        @Override public void fillOutline(Outline outline, int argb) {
            float[] points = outline.points(8, Float.MAX_VALUE);
            Path2D.Float path = new Path2D.Float();
            path.moveTo(points[0], points[1]);
            for (int i = 2; i < points.length; i += 2) path.lineTo(points[i], points[i + 1]);
            path.closePath();
            filled.add(new Area(canvas.toScreen().createTransformedShape(path)));
        }
    }

    interface Drawn { void check(Pose pose, HouseSurface surface, Silhouette house, String at); }

    /** Hands over the bare house in poses of every act, turned ones and all, with its surface. */
    private static void inEveryAct(Drawn drawn) {
        for (Act act : Act.values()) {
            int[] at = {0};
            for (ShowFrame frame : new ActStage(act, new Random(3), 610).actFrames()) check(frame.pose(), act + " in frame " + at[0]++, drawn);
        }
        for (int turn = 0; turn < 360; turn += 15) check(Pose.NEUTRAL.toBuilder().turn(turn).build(), "turned " + turn, drawn);
    }

    private static void check(Pose pose, String at, Drawn drawn) {
        SolidHouse solid = new SolidHouse(new Shading());
        BodyFrame frame = new BodyFrame(pose, FIT.centerX(), FIT.centerY(), FIT.houseWidth());
        Silhouette house = new Silhouette();
        house.save();
        frame.enter(house);
        if (frame.turned()) solid.draw(house, frame, -1, false, HouseLight.TOP_RIGHT);
        else house.fillOutline(frame.shape().outline(), -1);
        house.restore();
        HouseSurface surface = new HouseSurface(solid);
        surface.place(pose, FIT);
        if (surface.cell() == 0) drawn.check(pose, surface, house, at);
    }

    /** A pixel and a half out of the edge nothing of the house is left, and as far into it there is. */
    static void theRoofsEdgeIsWhereTheHouseEnds() {
        int[] seen = {0};
        inEveryAct((pose, surface, house, at) -> {
            if (Math.abs(pose.drawnScaleX()) < 0.3f || pose.drawnScaleY() < 0.3f) return;
            for (float x = -0.42f; x < 0.43f; x += 0.06f) {
                if (!surface.roofAt(x)) continue;
                seen[0]++;
                assert Math.abs(Math.hypot(surface.alongX(), surface.alongY()) - 1) < 1e-3 : at + " runs along " + surface.alongX() + ", " + surface.alongY();
                float outX = surface.alongY() * 2 * PIXEL, outY = -surface.alongX() * 2 * PIXEL;
                assert !house.filled.contains(surface.px(surface.edgeX() + outX), surface.py(surface.edgeY() + outY)) : at + " is house outside its edge at " + x;
                assert house.filled.contains(surface.px(surface.edgeX() - outX), surface.py(surface.edgeY() - outY)) : at + " is no house inside its edge at " + x;
            }
        });
        assert seen[0] > 1000 : "looked at " + seen[0];
    }

    static void noRoofLiesBesideTheHouse() {
        HouseSurface surface = new HouseSurface(new SolidHouse(new Shading()));
        surface.place(Pose.NEUTRAL, FIT);
        assert surface.roofAt(0) && !surface.roofAt(0.53f) && !surface.roofAt(-0.53f);
        check(Pose.NEUTRAL.toBuilder().turn(90).build(), "edge-on", (pose, side, house, at) -> {
            assert side.roofAt(0.2f) && !side.roofAt(0.45f) : "edge-on it is as wide as it is deep";
        });
    }

    static void theFrontIsWhereTheFaceIs() {
        inEveryAct((pose, surface, house, at) -> {
            BodyFrame frame = new BodyFrame(pose, FIT.centerX(), FIT.centerY(), FIT.houseWidth());
            for (float x = -0.4f; x < 0.5f; x += 0.4f) {
                Silhouette painter = new Silhouette();
                frame.enter(painter);
                frame.enterOnFront(painter, x, 0.1f);
                AffineTransform there = painter.canvas.toScreen();
                Point2D point = there.transform(new Point2D.Float(x, 0.1f), null);
                assert point.distance(surface.px(surface.frontX(x, 0.1f)), surface.py(surface.frontY(x, 0.1f))) < 0.01 : at + " has " + x + " at " + point;
            }
        });
    }

    static void theFloorLiesUnderTheHouseAndItsDeck() {
        HouseSurface surface = new HouseSurface(new SolidHouse(new Shading()));
        surface.place(Pose.NEUTRAL, FIT);
        assert surface.ground(0) == CasitaGeometry.FLOOR_Y && !surface.onDeck();
        surface.place(Pose.NEUTRAL.toBuilder().skateboard(Skateboard.of(1, 0.1f, 0, 0, 0)).build(), FIT);
        assert surface.onDeck() && surface.ground(0.6f) < CasitaGeometry.FLOOR_Y - Skateboard.STANDING_HEIGHT && surface.ground(0.7f) == CasitaGeometry.FLOOR_Y : "as far as the deck reaches";
        surface.place(Pose.NEUTRAL.toBuilder().skateboard(Skateboard.of(1, 0.1f, 0, 12, 0)).build(), FIT);
        assert !surface.onDeck() : "nothing lies still on a tilted one";
    }

    static void pixelCasitaTellsItsCells() {
        HouseSurface surface = new HouseSurface(new SolidHouse(new Shading()));
        surface.place(Pose.NEUTRAL.toBuilder().pixelation(1).build(), FIT);
        assert surface.cell() == 1f / 32 : surface.cell();
        surface.place(Pose.NEUTRAL.toBuilder().pixelation(0.01f).build(), FIT);
        assert surface.cell() == 0 : "still smooth as the cells only fade in";
    }
}
