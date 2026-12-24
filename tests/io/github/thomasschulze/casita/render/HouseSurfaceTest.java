// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Pose;
import io.github.thomasschulze.casita.animation.Skateboard;
import java.awt.geom.AffineTransform;
import java.awt.geom.Point2D;

public final class HouseSurfaceTest {
    private static final FigureFit FIT = DrawnHouse.FIT;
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

    /** A pixel and a half out of the edge nothing of the house is left, and as far into it there is. */
    static void theRoofsEdgeIsWhereTheHouseEnds() {
        int[] seen = {0};
        DrawnHouse.inEveryAct((pose, surface, house, at) -> {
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
        DrawnHouse.place(surface, Pose.NEUTRAL);
        assert surface.roofAt(0) && !surface.roofAt(0.53f) && !surface.roofAt(-0.53f);
        DrawnHouse.check(Pose.NEUTRAL.toBuilder().turn(90).build(), "edge-on", (pose, side, house, at) -> {
            assert side.roofAt(0.2f) && !side.roofAt(0.45f) : "edge-on it is as wide as it is deep";
        });
    }

    static void theFrontIsWhereTheFaceIs() {
        DrawnHouse.inEveryAct((pose, surface, house, at) -> {
            BodyFrame frame = new BodyFrame(pose, FIT.centerX(), FIT.centerY(), FIT.houseWidth());
            for (float x = -0.4f; x < 0.5f; x += 0.4f) {
                DrawnHouse painter = new DrawnHouse();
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
        DrawnHouse.place(surface, Pose.NEUTRAL);
        assert surface.ground(0) == CasitaGeometry.FLOOR_Y && !surface.onDeck();
        DrawnHouse.place(surface, Pose.NEUTRAL.toBuilder().skateboard(Skateboard.of(1, 0.1f, 0, 0, 0)).build());
        assert surface.onDeck() && surface.ground(0.6f) < CasitaGeometry.FLOOR_Y - Skateboard.STANDING_HEIGHT && surface.ground(0.7f) == CasitaGeometry.FLOOR_Y : "as far as the deck reaches";
        DrawnHouse.place(surface, Pose.NEUTRAL.toBuilder().skateboard(Skateboard.of(1, 0.1f, 0, 12, 0)).build());
        assert !surface.onDeck() : "nothing lies still on a tilted one";
    }

    static void pixelCasitaTellsItsCells() {
        HouseSurface surface = new HouseSurface(new SolidHouse(new Shading()));
        DrawnHouse.place(surface, Pose.NEUTRAL.toBuilder().pixelation(1).build());
        assert surface.cell() == 1f / 32 : surface.cell();
        DrawnHouse.place(surface, Pose.NEUTRAL.toBuilder().pixelation(0.01f).build());
        assert surface.cell() == 0 : "still smooth as the cells only fade in";
    }
}
