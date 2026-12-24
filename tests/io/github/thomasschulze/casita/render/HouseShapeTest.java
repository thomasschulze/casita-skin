// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Pose;
import java.util.Arrays;

/**
 * The house's shape: its roof's tip dipped, its body bent along its spine and its walls bowed by a squash, each in
 * steps up to its cap. At rest it is the resting outline itself; bent or bowed it keeps its area and its floor.
 */
public class HouseShapeTest {
    public static void main(String[] args) {
        atRestItIsTheRestingHouse();
        theTipMovesInStepsUpToItsCap();
        onlyTheRoofMovesWhenItDips();
        bendsInStepsUpToItsCap();
        aBentOrBowedHouseKeepsItsAreaAndItsFloor();
        aBentHouseStaysOneClosedOutline();
        theEyesStayInsideTheBentHouse();
        theTipIsWhereTheBendAndTheDipTakeIt();
        aMirroredHouseBendsTheSameWayOnScreen();
        straightenedItKeepsItsDipAndItsBow();
        anSCurveKeepsTheHouseWhole();
        everyChannelHasShapesOfItsOwn();
        shapesComeBackAlikeAfterBeingLetGo();
        System.out.println("HouseShapeTest passed");
    }

    static void atRestItIsTheRestingHouse() {
        assert HouseShape.of(Pose.NEUTRAL) == HouseShape.REST && HouseShape.REST.outline() == CasitaGeometry.HOUSE;
        assert HouseShape.REST.points() == CasitaGeometry.HOUSE_POINTS && HouseShape.REST.tipX() == 0 && HouseShape.REST.tipY() == 0;
        assert HouseShape.REST.axis().straight() && HouseShape.REST.heightScale() == 1;
        assert dipped(0.001f) == HouseShape.REST : "less than half a step is rest";
        assert bent(0.1f) == HouseShape.REST : "less than half a step of bend is rest";
        assert HouseShape.of(squashed(-0.025f)) == HouseShape.REST : "a breath or a nod leaves the walls straight";
    }

    static void theTipMovesInStepsUpToItsCap() {
        HouseShape shape = dipped(0.0101f);
        assert shape.tipX() == 0 && Math.abs(shape.tipY() - 4 * HouseShape.STEP) < 1e-6 : shape.tipX() + ", " + shape.tipY();
        assert dipped(0.0101f) == shape : "one shape per step, kept";
        HouseShape far = dipped(-1);
        assert Math.abs(far.tipY() + HouseShape.MAX_STEPS * HouseShape.STEP) < 1e-6;
        assert Math.abs(HouseShape.MAX_STEPS * HouseShape.STEP - Pose.MAX_ROOF_DIP) < 1e-6 : "the cap is the dip's";
        assert far != shape && far != HouseShape.REST;
    }

    /** Below the eaves the outline is the same; the roof's tip is where the dip put it. */
    static void onlyTheRoofMovesWhenItDips() {
        HouseShape shape = dipped(0.03f);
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
        float highest = Float.MAX_VALUE;
        for (int i = 0; i < moved.length; i += 2) highest = Math.min(highest, moved[i + 1]);
        assert highest > CasitaGeometry.ROOF_TIP_Y + 0.02f : "the tip moved down: " + highest;
    }

    static void bendsInStepsUpToItsCap() {
        assert bent(5.1f) == bent(4.9f) : "one shape per step of bend: 5°";
        assert bent(5) != bent(-5) && bent(5) != dipped(0.0025f);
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

    /** Bent as far as it goes, bowed and its tip thrown up or down, the outline still runs once around the house without crossing itself. */
    static void aBentHouseStaysOneClosedOutline() {
        for (float bend : new float[] {-Pose.MAX_BEND, Pose.MAX_BEND}) {
            for (float dip : new float[] {-Pose.MAX_ROOF_DIP, Pose.MAX_ROOF_DIP}) {
                Pose pose = squashed(-0.3f).toBuilder().bend(bend).roofDip(dip).build();
                assertSimple(HouseShape.of(pose).points(), bend + "°, dip " + dip);
            }
        }
    }

    /** The outline through {@code p} is closed and runs once around without crossing itself. */
    private static void assertSimple(float[] p, String at) {
        int n = p.length / 2;
        assert Math.hypot(p[0] - p[2 * n - 2], p[1] - p[2 * n - 1]) < 0.05f : "closed: it ends near where it starts, at " + at;
        for (int i = 0; i < n; i++) {
            for (int j = i + 2; j < n; j++) {
                if (i == 0 && j == n - 1) continue;
                assert !crosses(p, i, (i + 1) % n, j, (j + 1) % n) : "edges " + i + " and " + j + " cross at " + at;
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

    static void theTipIsWhereTheBendAndTheDipTakeIt() {
        HouseShape shape = HouseShape.of(Pose.NEUTRAL.toBuilder().bend(12).roofDip(0.01f).build());
        BentAxis axis = shape.axis();
        float dip = 4 * HouseShape.STEP;
        assert Math.abs(shape.tipX() - axis.x(0, CasitaGeometry.ROOF_TIP_Y + dip)) < 1e-6f;
        assert Math.abs(shape.tipY() - (axis.y(0, CasitaGeometry.ROOF_TIP_Y + dip) - CasitaGeometry.ROOF_TIP_Y)) < 1e-6f;
        // The dip's own share of that, for what hangs on the roof and rides the bend by itself: none when only bent.
        assert Math.abs(shape.dipX() - (shape.tipX() - axis.x(0, CasitaGeometry.ROOF_TIP_Y))) < 1e-6f;
        assert Math.abs(shape.dipY() - (shape.tipY() + CasitaGeometry.ROOF_TIP_Y - axis.y(0, CasitaGeometry.ROOF_TIP_Y))) < 1e-6f;
        HouseShape bentOnly = bent(12), dippedOnly = dipped(0.01f);
        assert bentOnly.dipX() == 0 && bentOnly.dipY() == 0 : bentOnly.dipX() + ", " + bentOnly.dipY();
        assert dippedOnly.dipX() == 0 && dippedOnly.dipY() == dippedOnly.tipY();
    }

    /** The house before it bends, for whoever turns it first. */
    static void straightenedItKeepsItsDipAndItsBow() {
        Pose upright = squashed(-0.1f).toBuilder().roofDip(0.02f).build();
        HouseShape bent = HouseShape.of(upright.toBuilder().bend(12).counterBend(-5).build());
        assert bent.straight() == HouseShape.of(upright) && bent.straight().axis().straight() : "the same dip and bow";
        assert bent.straight().straight() == bent.straight() && bent(12).straight() == HouseShape.REST;
    }

    /** Drawn mirrored, as in the moonwalk's spin, the body bends the other way in its own frame, so on screen it bends as asked. */
    static void aMirroredHouseBendsTheSameWayOnScreen() {
        HouseShape mirrored = HouseShape.of(Pose.NEUTRAL.toBuilder().turnWidth(-1).bend(10).build());
        assert mirrored == bent(-10) : "mirrored, the bend turns over";
        Pose curved = Pose.NEUTRAL.toBuilder().bend(10).counterBend(6).build();
        assert HouseShape.of(curved.toBuilder().turnWidth(-1).build()) == HouseShape.of(curved.toBuilder().bend(-10).counterBend(-6).build())
                : "and so does the counter bend";
    }

    /** Over all of both bends, bowed or not: its area and one closed outline, with the eyes well inside. */
    static void anSCurveKeepsTheHouseWhole() {
        float rest = area(HouseShape.REST);
        for (float bend = -Pose.MAX_BEND; bend <= Pose.MAX_BEND; bend += 10) {
            for (float counterBend = -Pose.MAX_COUNTER_BEND; counterBend <= Pose.MAX_COUNTER_BEND; counterBend += 5) {
                for (float squash : new float[] {0, -0.3f}) {
                    String at = bend + "°, " + counterBend + "°, squash " + squash;
                    HouseShape shape = HouseShape.of(squashed(squash).toBuilder().bend(bend).counterBend(counterBend).build());
                    float area = area(shape) * shape.heightScale();
                    assert Math.abs(area / rest - 1) < 1e-3f : "area at " + at + ": " + area / rest;
                    if (!shape.axis().straight()) assertSimple(shape.points(), at);
                    for (float side : new float[] {-1, 1}) {
                        float eyeX = side * CasitaGeometry.EYE_X, x = shape.axis().x(eyeX, CasitaGeometry.EYE_Y), y = shape.axis().y(eyeX, CasitaGeometry.EYE_Y);
                        assert distanceToOutline(shape.points(), x, y) > CasitaGeometry.EYE_RADIUS + CasitaGeometry.STROKE : "eye at " + at;
                    }
                }
            }
        }
        HouseShape far = HouseShape.of(Pose.NEUTRAL.toBuilder().counterBend(100).build());
        assert far == HouseShape.of(Pose.NEUTRAL.toBuilder().counterBend(Pose.MAX_COUNTER_BEND).build()) : "capped at the most it curves back";
        assert HouseShape.of(Pose.NEUTRAL.toBuilder().counterBend(0.2f).build()) == HouseShape.REST : "less than half a step is rest";
    }

    /** At the ends of every channel at once, so no two poses share a place among the kept shapes. */
    static void everyChannelHasShapesOfItsOwn() {
        java.util.Set<HouseShape> shapes = java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());
        int poses = 0;
        for (float bend : new float[] {-Pose.MAX_BEND, 0.25f, Pose.MAX_BEND}) {
            for (float counterBend : new float[] {-Pose.MAX_COUNTER_BEND, 0.5f, Pose.MAX_COUNTER_BEND}) {
                for (float dip : new float[] {-Pose.MAX_ROOF_DIP, HouseShape.STEP, Pose.MAX_ROOF_DIP}) {
                    for (float squash : new float[] {0, -0.3f}) {
                        shapes.add(HouseShape.of(squashed(squash).toBuilder().bend(bend).counterBend(counterBend).roofDip(dip).build()));
                        poses++;
                    }
                }
            }
        }
        assert shapes.size() == poses : shapes.size() + " shapes for " + poses + " poses";
    }

    static void shapesComeBackAlikeAfterBeingLetGo() {
        float[] first = bent(7).points().clone();
        // More shapes than are kept, each curved and bent its own way, so the bent one is let go.
        for (int i = 0; i < HouseShape.KEPT + 10; i++) {
            HouseShape.of(Pose.NEUTRAL.toBuilder().counterBend(0.5f * (i % 25 - 12)).bend(-Pose.MAX_BEND + 0.25f * (i / 25)).build());
        }
        assert Arrays.equals(first, bent(7).points()) : "a shape made again is the same shape";
    }

    private static HouseShape dipped(float down) { return HouseShape.of(Pose.NEUTRAL.toBuilder().roofDip(down).build()); }
    private static HouseShape bent(float degrees) { return HouseShape.of(Pose.NEUTRAL.toBuilder().bend(degrees).build()); }
    private static Pose squashed(float amount) { return Pose.NEUTRAL.toBuilder().scale(1 / (1 + amount), 1 + amount).build(); }

    private static float area(HouseShape shape) {
        return (float) CasitaRendererTest.area(shape.outline().points(64, 0.002f));
    }

    private static boolean crosses(float[] p, int a, int b, int c, int d) {
        double d1 = side(p, c, d, a), d2 = side(p, c, d, b), d3 = side(p, a, b, c), d4 = side(p, a, b, d);
        return d1 * d2 < 0 && d3 * d4 < 0;
    }

    private static double side(float[] p, int from, int to, int point) {
        return (double) (p[2 * to] - p[2 * from]) * (p[2 * point + 1] - p[2 * from + 1])
                - (double) (p[2 * to + 1] - p[2 * from + 1]) * (p[2 * point] - p[2 * from]);
    }

    static float distanceToOutline(float[] p, float x, float y) {
        float nearest = Float.MAX_VALUE;
        for (int i = 0, n = p.length / 2; i < n; i++) nearest = Math.min(nearest, (float) Math.hypot(p[2 * i] - x, p[2 * i + 1] - y));
        return nearest;
    }
}
