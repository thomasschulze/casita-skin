// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Pose;
import java.util.Arrays;

/**
 * The house's shape: its roof's tip dragged, its body bent along its spine and its walls bowed by a squash, each in
 * steps up to its cap. At rest it is the resting outline itself; bent or bowed it keeps its area and its floor.
 */
public class HouseShapeTest {
    public static void main(String[] args) {
        atRestItIsTheRestingHouse();
        theTipMovesInStepsUpToItsCap();
        onlyTheRoofMovesWhenDragged();
        theRimFollowsTheDraggedRoof();
        bendsInStepsUpToItsCap();
        aBentOrBowedHouseKeepsItsAreaAndItsFloor();
        aBentHouseStaysOneClosedOutline();
        theEyesStayInsideTheBentHouse();
        theTipIsWhereTheBendAndTheDragTakeIt();
        aMirroredHouseBendsTheSameWayOnScreen();
        shapesComeBackAlikeAfterBeingLetGo();
        System.out.println("HouseShapeTest passed");
    }

    static void atRestItIsTheRestingHouse() {
        assert HouseShape.of(Pose.NEUTRAL) == HouseShape.REST && HouseShape.REST.outline() == CasitaGeometry.HOUSE;
        assert HouseShape.REST.points() == CasitaGeometry.HOUSE_POINTS && HouseShape.REST.tipX() == 0 && HouseShape.REST.tipY() == 0;
        assert HouseShape.REST.axis().straight() && HouseShape.REST.heightScale() == 1;
        assert dragged(0.001f, -0.001f) == HouseShape.REST : "less than half a step is rest";
        assert bent(0.1f) == HouseShape.REST : "less than half a step of bend is rest";
        assert HouseShape.of(squashed(-0.025f)) == HouseShape.REST : "a breath or a nod leaves the walls straight";
    }

    static void theTipMovesInStepsUpToItsCap() {
        HouseShape shape = dragged(0.0101f, -0.0049f);
        assert Math.abs(shape.tipX() - 4 * HouseShape.STEP) < 1e-6 && Math.abs(shape.tipY() + 2 * HouseShape.STEP) < 1e-6
                : shape.tipX() + ", " + shape.tipY();
        assert dragged(0.0101f, -0.0049f) == shape : "one shape per step, kept";
        HouseShape far = dragged(1, -1);
        assert Math.abs(far.tipX() - HouseShape.MAX_STEPS * HouseShape.STEP) < 1e-6 && Math.abs(far.tipY() + HouseShape.MAX_STEPS * HouseShape.STEP) < 1e-6;
        assert Math.abs(HouseShape.MAX_STEPS * HouseShape.STEP - Pose.MAX_ROOF_DRAG) < 1e-6 : "the cap is the roof drag's";
        assert far.key() != shape.key() && far.key() != HouseShape.REST.key();
    }

    /** Below the eaves the outline is the same; the roof's tip is where the drag put it. */
    static void onlyTheRoofMovesWhenDragged() {
        HouseShape shape = dragged(0.03f, 0.03f);
        float[] rest = HouseShape.REST.points(), moved = shape.points();
        int same = 0;
        for (int i = 0; i < moved.length; i += 2) {
            if (moved[i + 1] < CasitaGeometry.EAVE_Y + 0.1f) continue;
            boolean found = false;
            for (int j = 0; j < rest.length && !found; j += 2) found = moved[i] == rest[j] && moved[i + 1] == rest[j + 1];
            assert found : "a wall or floor point moved: " + moved[i] + ", " + moved[i + 1];
            same++;
        }
        assert same > 20 : "the walls and floor were checked: " + same;
        float highest = Float.MAX_VALUE, highestX = 0;
        for (int i = 0; i < moved.length; i += 2) if (moved[i + 1] < highest) { highest = moved[i + 1]; highestX = moved[i]; }
        assert highest > CasitaGeometry.ROOF_TIP_Y + 0.02f && highestX > 0.01f : "the tip moved right and down: " + highestX + ", " + highest;
    }

    static void theRimFollowsTheDraggedRoof() {
        float[] rest = RimLight.crescent(315), moved = RimLight.crescent(dragged(-0.03f, 0).points(), 315);
        assert rest.length != moved.length || !Arrays.equals(rest, moved) : "a dragged roof has its own rim";
    }

    static void bendsInStepsUpToItsCap() {
        assert bent(5.1f) == bent(4.9f) : "one shape per step of bend: 5°";
        assert bent(5).key() != bent(-5).key() && bent(5).key() != dragged(0.0025f, 0).key();
        assert bent(100).tipX() == bent(Pose.MAX_BEND).tipX() : "capped at the most it bends";
        assert bent(Pose.MAX_BEND).tipX() > 0.1f : "a full bend moves the tip: " + bent(Pose.MAX_BEND).tipX();
    }

    static void aBentOrBowedHouseKeepsItsAreaAndItsFloor() {
        float rest = area(HouseShape.REST);
        for (float bend = -Pose.MAX_BEND; bend <= Pose.MAX_BEND; bend += 1) {
            for (float squash : new float[] {0, -0.1f, -0.3f}) {
                HouseShape shape = HouseShape.of(squashed(squash).toBuilder().bend(bend).build());
                float area = area(shape) * shape.heightScale();
                assert Math.abs(area / rest - 1) < 1e-3f : "area at " + bend + "°, squash " + squash + ": " + area / rest;
                for (float x = -0.4f; x <= 0.4f; x += 0.1f) {
                    assert Math.abs(shape.axis().x(x, CasitaGeometry.FLOOR_Y) - x) < 1e-6f
                            && Math.abs(shape.axis().y(x, CasitaGeometry.FLOOR_Y) - CasitaGeometry.FLOOR_Y) < 1e-6f : "floor planted";
                }
            }
        }
        assert HouseShape.of(squashed(-0.3f)).heightScale() < 1 : "bowed walls are paid for in height";
    }

    /** Bent as far as it goes, bowed and dragged, the outline still runs once around the house without crossing itself. */
    static void aBentHouseStaysOneClosedOutline() {
        for (float bend : new float[] {-Pose.MAX_BEND, Pose.MAX_BEND}) {
            Pose pose = squashed(-0.3f).toBuilder().bend(bend).roofDrag(Pose.MAX_ROOF_DRAG, -Pose.MAX_ROOF_DRAG).build();
            float[] p = HouseShape.of(pose).points();
            int n = p.length / 2;
            assert Math.hypot(p[0] - p[2 * n - 2], p[1] - p[2 * n - 1]) < 0.05f : "closed: it ends near where it starts";
            for (int i = 0; i < n; i++) {
                for (int j = i + 2; j < n; j++) {
                    if (i == 0 && j == n - 1) continue;
                    assert !crosses(p, i, (i + 1) % n, j, (j + 1) % n) : "edges " + i + " and " + j + " cross at " + bend + "°";
                }
            }
        }
    }

    static void theEyesStayInsideTheBentHouse() {
        for (float bend : new float[] {-Pose.MAX_BEND, Pose.MAX_BEND}) {
            HouseShape shape = bent(bend);
            for (float side : new float[] {-1, 1}) {
                float x = shape.axis().x(side * CasitaGeometry.EYE_X, CasitaGeometry.EYE_Y);
                float y = shape.axis().y(side * CasitaGeometry.EYE_X, CasitaGeometry.EYE_Y);
                assert distanceToOutline(shape.points(), x, y) > CasitaGeometry.EYE_RADIUS + CasitaGeometry.STROKE : "eye at " + bend + "°";
            }
        }
    }

    static void theTipIsWhereTheBendAndTheDragTakeIt() {
        HouseShape shape = HouseShape.of(Pose.NEUTRAL.toBuilder().bend(12).roofDrag(0.02f, 0.01f).build());
        BentAxis axis = shape.axis();
        float dragX = 8 * HouseShape.STEP, dragY = 4 * HouseShape.STEP;
        assert Math.abs(shape.tipX() - axis.x(dragX, CasitaGeometry.ROOF_TIP_Y + dragY)) < 1e-6f;
        assert Math.abs(shape.tipY() - (axis.y(dragX, CasitaGeometry.ROOF_TIP_Y + dragY) - CasitaGeometry.ROOF_TIP_Y)) < 1e-6f;
        // The drag's own share of that, for what hangs on the roof and rides the bend by itself: none when only bent.
        assert Math.abs(shape.dragX() - (shape.tipX() - axis.x(0, CasitaGeometry.ROOF_TIP_Y))) < 1e-6f;
        assert Math.abs(shape.dragY() - (shape.tipY() + CasitaGeometry.ROOF_TIP_Y - axis.y(0, CasitaGeometry.ROOF_TIP_Y))) < 1e-6f;
        HouseShape bentOnly = bent(12), draggedOnly = dragged(0.02f, 0.01f);
        assert bentOnly.dragX() == 0 && bentOnly.dragY() == 0 : bentOnly.dragX() + ", " + bentOnly.dragY();
        assert draggedOnly.dragX() == draggedOnly.tipX() && draggedOnly.dragY() == draggedOnly.tipY();
    }

    /** Drawn mirrored, as in the spin, the body bends the other way in its own frame, so on screen it bends as asked. */
    static void aMirroredHouseBendsTheSameWayOnScreen() {
        HouseShape mirrored = HouseShape.of(Pose.NEUTRAL.toBuilder().scale(-1, 1).bend(10).build());
        assert mirrored == bent(-10) : "mirrored, the bend turns over";
    }

    static void shapesComeBackAlikeAfterBeingLetGo() {
        float[] first = bent(7).points().clone();
        for (int i = 0; i < HouseShape.KEPT + 10; i++) dragged(HouseShape.STEP * (i % 25 - 12), HouseShape.STEP * (i / 25 - 6));
        for (int i = 0; i < HouseShape.KEPT + 10; i++) bent(-Pose.MAX_BEND + 0.25f * i);
        assert Arrays.equals(first, bent(7).points()) : "a shape made again is the same shape";
    }

    private static HouseShape dragged(float x, float y) { return HouseShape.of(Pose.NEUTRAL.toBuilder().roofDrag(x, y).build()); }
    private static HouseShape bent(float degrees) { return HouseShape.of(Pose.NEUTRAL.toBuilder().bend(degrees).build()); }
    private static Pose squashed(float amount) { return Pose.NEUTRAL.toBuilder().scale(1 / (1 + amount), 1 + amount).build(); }

    private static float area(HouseShape shape) {
        float[] p = shape.outline().points(64, 0.002f);
        double sum = 0;
        for (int i = 0, n = p.length / 2; i < n; i++) {
            int j = (i + 1) % n;
            sum += (double) p[2 * i] * p[2 * j + 1] - (double) p[2 * j] * p[2 * i + 1];
        }
        return (float) Math.abs(sum / 2);
    }

    private static boolean crosses(float[] p, int a, int b, int c, int d) {
        double d1 = side(p, c, d, a), d2 = side(p, c, d, b), d3 = side(p, a, b, c), d4 = side(p, a, b, d);
        return d1 * d2 < 0 && d3 * d4 < 0;
    }

    private static double side(float[] p, int from, int to, int point) {
        return (double) (p[2 * to] - p[2 * from]) * (p[2 * point + 1] - p[2 * from + 1])
                - (double) (p[2 * to + 1] - p[2 * from + 1]) * (p[2 * point] - p[2 * from]);
    }

    private static float distanceToOutline(float[] p, float x, float y) {
        float nearest = Float.MAX_VALUE;
        for (int i = 0, n = p.length / 2; i < n; i++) nearest = Math.min(nearest, (float) Math.hypot(p[2 * i] - x, p[2 * i + 1] - y));
        return nearest;
    }
}
