// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import static io.github.thomasschulze.casita.animation.Easing.mix;

public final class BentAxisTest {
    private static final float FLOOR = CasitaGeometry.FLOOR_Y, TIP = CasitaGeometry.ROOF_TIP_Y;

    public static void main(String[] args) {
        straightLeavesEveryPointWhereItIs();
        theFloorStaysWhereItIs();
        bendsTheTopTowardItsTurn();
        keepsTheAreaAtEveryBend();
        theLocalFrameTurnsWithTheBodyAndStaysUpright();
        aBodyWithoutCounterBendIsTheEvenCurveToTheBit();
        theCounterBendCurvesTheBodyIntoAnS();
        anUnevenSpineIsAsLongAndRunsWhereItsTurnsTakeIt();
        keepsTheAreaAtEveryCounterBend();
        System.out.println("BentAxisTest passed");
    }

    static void straightLeavesEveryPointWhereItIs() {
        BentAxis straight = BentAxis.STRAIGHT;
        assert straight.straight();
        for (float y = TIP; y <= FLOOR; y += 0.1f) {
            assert straight.x(0.3f, y) == 0.3f && straight.y(0.3f, y) == y && straight.turnDegrees(y) == 0;
        }
    }

    static void theFloorStaysWhereItIs() {
        BentAxis bent = new BentAxis(25);
        for (float x = -0.5f; x <= 0.5f; x += 0.05f) {
            assert Math.abs(bent.x(x, FLOOR) - x) < 1e-6f && Math.abs(bent.y(x, FLOOR) - FLOOR) < 1e-6f : "floor at " + x;
        }
    }

    /** A positive bend turns the body clockwise, as a positive tilt does: the tip goes right and the body curves. */
    static void bendsTheTopTowardItsTurn() {
        BentAxis right = new BentAxis(20), left = new BentAxis(-20);
        assert right.x(0, TIP) > 0.1f && Math.abs(left.x(0, TIP) + right.x(0, TIP)) < 1e-6f : "the tip moves: " + right.x(0, TIP);
        assert Math.abs(right.turnDegrees(TIP) - 20) < 1e-4f && Math.abs(right.turnDegrees(0) - 10) < 1e-4f : "turning evenly up the body";
        float spineLength = 0, px = right.x(0, FLOOR), py = right.y(0, FLOOR);
        for (int i = 1; i <= 1000; i++) {
            float y = FLOOR + (TIP - FLOOR) * i / 1000f, nx = right.x(0, y), ny = right.y(0, y);
            spineLength += (float) Math.hypot(nx - px, ny - py);
            px = nx;
            py = ny;
        }
        assert Math.abs(spineLength - (FLOOR - TIP)) < 1e-4f : "the spine keeps its length: " + spineLength;
    }

    static void keepsTheAreaAtEveryBend() {
        float rest = area(CasitaGeometry.HOUSE_POINTS, BentAxis.STRAIGHT);
        for (float bend = -40; bend <= 40; bend += 1) {
            float area = area(CasitaGeometry.HOUSE_POINTS, new BentAxis(bend));
            assert Math.abs(area / rest - 1) < 1e-3f : "area at " + bend + "°: " + area / rest;
        }
    }

    static void aBodyWithoutCounterBendIsTheEvenCurveToTheBit() {
        for (float bend = -20; bend <= 20; bend += 2.5f) {
            BentAxis even = new BentAxis(bend), same = new BentAxis(bend, 0);
            assert even.straight() == same.straight();
            for (float y = TIP; y <= FLOOR; y += 0.05f) {
                assert even.x(0.3f, y) == same.x(0.3f, y) && even.y(0.3f, y) == same.y(0.3f, y) && even.turnDegrees(y) == same.turnDegrees(y);
            }
        }
    }

    /** Upright at the floor and at the tip, turned a quarter of the counter bend half way up. */
    static void theCounterBendCurvesTheBodyIntoAnS() {
        BentAxis s = new BentAxis(0, 20);
        assert !s.straight();
        assert s.turnDegrees(FLOOR) == 0 && Math.abs(s.turnDegrees(TIP)) < 1e-4f && Math.abs(s.turnDegrees((FLOOR + TIP) / 2) - 5) < 1e-4f;
        assert s.x(0, TIP) > 0.04f && Math.abs(new BentAxis(0, -20).x(0, TIP) + s.x(0, TIP)) < 1e-6f : "carried to the side it curves to first: " + s.x(0, TIP);
        BentAxis both = new BentAxis(12, 8);
        assert Math.abs(both.turnDegrees(TIP) - 12) < 1e-4f && Math.abs(both.turnDegrees((FLOOR + TIP) / 2) - 8) < 1e-4f : "added to a bend";
        for (float x = -0.5f; x <= 0.5f; x += 0.05f) {
            assert Math.abs(both.x(x, FLOOR) - x) < 1e-6f && Math.abs(both.y(x, FLOOR) - FLOOR) < 1e-6f : "floor at " + x;
        }
    }

    /** Against a spine walked in 4000 small steps, each the way the body turns there, also above the tip, where glints and steam ride. */
    static void anUnevenSpineIsAsLongAndRunsWhereItsTurnsTakeIt() {
        float length = FLOOR - TIP;
        for (float bend : new float[] {-20, 0, 7, 20}) {
            for (float counterBend : new float[] {-20, -3, 20}) {
                BentAxis axis = new BentAxis(bend, counterBend);
                double x = 0, up = 0, step = 1.2 * length / 4000;
                for (int i = 1; i <= 4000; i++) {
                    double turn = Math.toRadians(axis.turnDegrees((float) (FLOOR - (i - 0.5) * step)));
                    x += Math.sin(turn) * step;
                    up += Math.cos(turn) * step;
                    if (i % 400 != 0) continue;
                    float y = (float) (FLOOR - i * step);
                    assert Math.abs(axis.x(0, y) - x) < 1e-5 && Math.abs(FLOOR - axis.y(0, y) - up) < 1e-5
                            : bend + "°, " + counterBend + "° at " + y + ": " + axis.x(0, y) + " for " + x;
                }
            }
        }
    }

    static void keepsTheAreaAtEveryCounterBend() {
        float rest = area(CasitaGeometry.HOUSE_POINTS, BentAxis.STRAIGHT);
        for (float bend = -20; bend <= 20; bend += 5) {
            for (float counterBend = -20; counterBend <= 20; counterBend += 5) {
                float area = area(CasitaGeometry.HOUSE_POINTS, new BentAxis(bend, counterBend));
                assert Math.abs(area / rest - 1) < 1e-3f : "area at " + bend + "°, " + counterBend + "°: " + area / rest;
            }
        }
    }

    /** One step across in the local frame is one step across the bent body, and one step up is one step along it. */
    static void theLocalFrameTurnsWithTheBodyAndStaysUpright() {
        BentAxis bent = new BentAxis(30);
        float y = 0.1f, h = 1e-3f, turn = (float) Math.toRadians(bent.turnDegrees(y));
        float acrossX = (bent.x(h, y) - bent.x(-h, y)) / (2 * h), acrossY = (bent.y(h, y) - bent.y(-h, y)) / (2 * h);
        assert Math.abs(acrossX - Math.cos(turn)) < 1e-3f && Math.abs(acrossY - Math.sin(turn)) < 1e-3f : acrossX + ", " + acrossY;
    }

    /** The area of the outline through {@code points} as {@code axis} bends it, each edge cut in 16 so the bent edges' curves count. */
    private static float area(float[] points, BentAxis axis) {
        double sum = 0;
        int n = points.length / 2, cuts = 16;
        for (int i = 0; i < n; i++) {
            int j = (i + 1) % n;
            for (int k = 0; k < cuts; k++) {
                float x0 = mix(points[2 * i], points[2 * j], k / (float) cuts), y0 = mix(points[2 * i + 1], points[2 * j + 1], k / (float) cuts);
                float x1 = mix(points[2 * i], points[2 * j], (k + 1) / (float) cuts), y1 = mix(points[2 * i + 1], points[2 * j + 1], (k + 1) / (float) cuts);
                sum += (double) axis.x(x0, y0) * axis.y(x1, y1) - (double) axis.x(x1, y1) * axis.y(x0, y0);
            }
        }
        return (float) Math.abs(sum / 2);
    }

}
