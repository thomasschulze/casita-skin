// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Pose;
import java.util.ArrayList;
import java.util.List;

/**
 * The house turned about its upright axis: a solid thing with a front, a back without a face, walls and a roof, that starts
 * and ends as the resting house and never jumps on its way round.
 */
public final class SolidHouseTest {
    private static final int BLUE = CasitaStyle.DEFAULT_BODY_COLOR;
    private static final CasitaStyle SOFT = CasitaStyle.of(BLUE).withSoftLight(true), FLAT = CasitaStyle.of(BLUE);
    private static final HouseLight SUNSET = HouseLight.toward(1, -0.2f, 0xFFFFC080, 0.5f, 1, HouseLight.VOICE_FILL, Sheen.of(0xFFFFB040, 0.8f));
    private static final HouseLight DARK_NIGHT = HouseLight.toward(1, -1.25f, 0xFFB8C8FF, 0.25f * Shading.FULL_AT_STRENGTH, 0.5f, 0xFF405080);
    private static final HouseLight[] LIGHTS = {HouseLight.TOP_RIGHT, SUNSET, DARK_NIGHT};
    private static final FigureFit ONE_WIDE = FigureFit.within(0, 0, 1.7f, 1.7f, 0);

    public static void main(String[] args) {
        neverASliverAndAlwaysOnTheFloor();
        facingYouItIsTheRestingHouse();
        leavesAndReachesTheRestingHouseWithoutAJump();
        noPartJumpsOnTheWayRound();
        theFrontReachesTheFloorAndTheFarEdge();
        turnsToTheRightAndShowsItsLeftWallFirst();
        theFaceStaysOnTheFrontAndTheBackHasNone();
        everySideShowsInItsOwnTone();
        System.out.println("SolidHouseTest passed");
    }

    static void neverASliverAndAlwaysOnTheFloor() {
        for (int degrees = 1; degrees < 360; degrees++) {
            float[] box = draw(turned(degrees).build(), SOFT, HouseLight.TOP_RIGHT).box();
            assert box[2] - box[0] > SolidForm.DEPTH - 1e-3f && box[2] - box[0] < Math.hypot(1, SolidForm.DEPTH) : "width at " + degrees + ": " + (box[2] - box[0]);
            assert Math.abs(box[3] - CasitaGeometry.FLOOR_Y) < 1e-3f : "stands on the floor at " + degrees + ": " + box[3];
            assert Math.abs(box[1] - restingTop()) < 2e-3f : "as high as at rest at " + degrees + ": " + box[1];
        }
    }

    static void facingYouItIsTheRestingHouse() {
        for (CasitaStyle style : new CasitaStyle[] {SOFT, FLAT}) {
            Parts rest = draw(Pose.NEUTRAL, style, SUNSET);
            for (float degrees : new float[] {360, -360}) assert draw(turned(degrees).build(), style, SUNSET).calls.equals(rest.calls) : "at " + degrees;
        }
    }

    static void leavesAndReachesTheRestingHouseWithoutAJump() {
        for (float bend : new float[] {0, 12}) {
            Pose.Builder pose = turned(0).bend(bend);
            float[] rest = HouseShape.of(pose.build()).points();
            for (HouseLight light : LIGHTS) {
                for (CasitaStyle style : new CasitaStyle[] {SOFT, FLAT}) {
                    int[] expected = style.hasSoftLight() ? draw(pose.build(), style, light).whole : new int[] {BLUE};
                    for (float degrees : new float[] {0.01f, 359.99f}) {
                        Parts parts = draw(pose.turn(degrees).build(), style, light);
                        float[] front = parts.points.get(parts.points.size() - 1);
                        for (int i = 0; i < front.length; i += 2) {
                            assert Math.abs(CasitaRendererTest.gap(rest, front[i], front[i + 1])) < 2e-3f : "the front is the house at " + degrees + ", bent " + bend + ": " + CasitaRendererTest.gap(rest, front[i], front[i + 1]);
                        }
                        assert mostApart(expected, parts.colors.get(parts.colors.size() - 1)) <= 1 : "in its colors at " + degrees;
                    }
                    pose.turn(0);
                }
            }
        }
    }

    static void noPartJumpsOnTheWayRound() {
        float area = -1;
        for (int step = 1; step < 7200; step++) {
            Parts parts = draw(turned(step * 0.05f).build(), SOFT, HouseLight.TOP_RIGHT);
            float now = parts.points.size() == 2 ? 0 : (float) CasitaRendererTest.area(parts.points.get(parts.points.size() - 1));
            assert area < 0 || Math.abs(now - area) < 1.5e-3f : "the front or back grows and shrinks smoothly at " + step * 0.05f + ": " + area + " to " + now;
            area = now;
        }
        for (HouseLight light : LIGHTS) {
            for (int part = 0; part < 3; part++) {
                int[] before = null;
                for (int step = 1; step < 720; step++) {
                    // At a quarter turn the front gives way to the back, at a half one wall to the other, each of no width.
                    Parts parts = draw(turned(step * 0.5f).build(), SOFT, light);
                    boolean changes = part == 2 ? step % 360 == 180 || step % 360 == 181 : step % 360 <= 1;
                    int[] now = parts.colors.size() < 3 ? null : parts.colors.get(part);
                    if (before != null && now != null && !changes) assert mostApart(before, now) <= 3 : "tone of part " + part + " at " + step * 0.5f + ": " + mostApart(before, now);
                    before = now;
                }
            }
        }
    }

    /** No strip of the wall shows below the front or the back, or past its far edge. */
    static void theFrontReachesTheFloorAndTheFarEdge() {
        for (int degrees : new int[] {30, 60, 75, 88, 120, 150, 210, 285, 300, 330}) {
            Parts parts = draw(turned(degrees).build(), SOFT, HouseLight.TOP_RIGHT);
            float[] front = box(parts.points.get(2)), whole = parts.box();
            assert Math.abs(front[3] - whole[3]) < 1e-5f && Math.abs(front[1] - whole[1]) < 1e-5f : "from floor to top at " + degrees;
            boolean toTheRight = degrees < 90 || degrees > 180 && degrees < 270;
            assert toTheRight ? front[2] == whole[2] : front[0] == whole[0] : "out to the far edge at " + degrees;
        }
    }

    static void turnsToTheRightAndShowsItsLeftWallFirst() {
        Parts right = draw(turned(20).build(), SOFT, HouseLight.TOP_RIGHT), left = draw(turned(-20).build(), SOFT, HouseLight.TOP_RIGHT);
        assert box(right.points.get(0))[2] < 0 && box(left.points.get(0))[0] > 0 : "the wall it turns away from shows";
        for (int eye = 0; eye < 2; eye++) {
            float rest = (2 * eye - 1) * CasitaGeometry.EYE_X;
            assert middle(right.eyes.get(eye)) > rest + 0.05f && middle(left.eyes.get(eye)) < rest - 0.05f : "both eyes move with the front";
        }
    }

    static void theFaceStaysOnTheFrontAndTheBackHasNone() {
        for (float bend : new float[] {0, -20, 20}) {
            for (int degrees = 0; degrees < 360; degrees++) {
                double cos = Math.cos(Math.toRadians(degrees));
                Parts parts = draw(turned(degrees).bend(bend).look((float) Math.sin(Math.toRadians(degrees)), 0).build(), SOFT, HouseLight.TOP_RIGHT);
                if (cos < 0.02) assert parts.calls.stream().noneMatch(call -> call.endsWith(CasitaRendererTest.Recorder.hex(CasitaStyle.FEATURE_COLOR))) : "no face at " + degrees;
                else assert parts.eyes.size() == 2 : "two eyes at " + degrees;
                if (degrees == 0) continue;
                float[] front = parts.points.get(parts.points.size() - 1);
                for (float[] eye : parts.eyes) {
                    for (int i = 0; i < eye.length; i += 2) assert PixelGrid.inside(front, eye[i], eye[i + 1]) : "the eye stays on the front at " + degrees + ", bent " + bend;
                }
            }
        }
    }

    /** The front keeps bright enough for its face, and front, wall and roof tell apart in any light, and without one. */
    static void everySideShowsInItsOwnTone() {
        for (int light = 0; light <= LIGHTS.length; light++) {
            CasitaStyle style = light < LIGHTS.length ? SOFT : FLAT;
            HouseLight from = light < LIGHTS.length ? LIGHTS[light] : HouseLight.TOP_RIGHT;
            float rest = brightness(draw(turned(0.01f).build(), style, from).colors.get(2));
            for (int degrees : new int[] {45, 120, 300, 330}) {
                Parts parts = draw(turned(degrees).build(), style, from);
                float wall = brightness(parts.colors.get(0)), front = brightness(parts.colors.get(2));
                assert Math.abs(front - wall) > 0.05f * rest : "wall and front at " + degrees + " in light " + light + ": " + wall + ", " + front;
                assert front > 0.86f * rest : "the front is not too dark at " + degrees + " in light " + light + ": " + front + " of " + rest;
            }
        }
    }

    private static Pose.Builder turned(float degrees) { return Pose.NEUTRAL.toBuilder().turn(degrees); }

    private static float restingTop() { return box(CasitaGeometry.HOUSE_POINTS)[1]; }

    private static Parts draw(Pose pose, CasitaStyle style, HouseLight light) {
        Parts parts = new Parts();
        new CasitaRenderer().draw(parts, pose, style, ONE_WIDE, light);
        return parts;
    }

    private static float brightness(int[] colors) {
        float sum = 0;
        for (int color : colors) sum += Colors.luminance(color);
        return sum / colors.length;
    }

    private static int mostApart(int[] a, int[] b) {
        assert a.length == b.length : a.length + " and " + b.length;
        int most = 0;
        for (int i = 0; i < a.length; i++) {
            for (int shift = 0; shift < 24; shift += 8) most = Math.max(most, Math.abs((a[i] >> shift & 255) - (b[i] >> shift & 255)));
        }
        return most;
    }

    private static float middle(float[] points) { return (box(points)[0] + box(points)[2]) / 2; }

    /** The box around {@code points}: left, top, right, bottom. */
    private static float[] box(float[] points) {
        float[] box = {Float.MAX_VALUE, Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE};
        for (int i = 0; i < points.length; i++) {
            box[i % 2] = Math.min(box[i % 2], points[i]);
            box[2 + i % 2] = Math.max(box[2 + i % 2], points[i]);
        }
        return box;
    }

    /** Keeps the parts of a turned house in the order they are drawn, wall, roof, then front or back, and its eyes, in body lengths. */
    private static final class Parts extends CasitaRendererTest.Recorder {
        final List<float[]> points = new ArrayList<>(), eyes = new ArrayList<>();
        final List<int[]> colors = new ArrayList<>();
        /** The colors of a house drawn whole. */
        int[] whole;
        private final MovedCanvas canvas = new MovedCanvas();
        private java.awt.geom.AffineTransform body;

        @Override public void save() { super.save(); canvas.save(); }
        @Override public void restore() { super.restore(); canvas.restore(); }
        @Override public void translate(float dx, float dy) { super.translate(dx, dy); canvas.translate(dx, dy); }
        @Override public void rotate(float degrees) { canvas.rotate(degrees); }
        @Override public void scale(float sx, float sy) { canvas.scale(sx, sy); }

        @Override public void fillRoundedPolygon(float[] corners, float[] cuts, int argb) {
            super.fillRoundedPolygon(corners, cuts, argb);
            part(corners, argb);
        }
        @Override public void fillRoundedPolygonGradient(float[] corners, float[] cuts, float fromX, float fromY, int fromArgb, float toX, float toY, int toArgb) {
            super.fillRoundedPolygonGradient(corners, cuts, fromX, fromY, fromArgb, toX, toY, toArgb);
            part(corners, fromArgb, toArgb);
        }
        @Override public void fillRoundedPolygonGradient(float[] corners, float[] cuts, float fromX, float fromY, float toX, float toY, int[] argbs, float[] shares) {
            super.fillRoundedPolygonGradient(corners, cuts, fromX, fromY, toX, toY, argbs, shares);
            part(corners, argbs.clone());
        }
        @Override public void fillOutlineGradient(Outline outline, float fromX, float fromY, int fromArgb, float toX, float toY, int toArgb) {
            super.fillOutlineGradient(outline, fromX, fromY, fromArgb, toX, toY, toArgb);
            whole = new int[] {fromArgb, toArgb};
        }
        @Override public void fillOutlineGradient(Outline outline, float fromX, float fromY, float toX, float toY, int[] argbs, float[] shares) {
            super.fillOutlineGradient(outline, fromX, fromY, toX, toY, argbs, shares);
            whole = argbs.clone();
        }
        @Override public void fillOval(float left, float top, float right, float bottom, int argb) {
            super.fillOval(left, top, right, bottom, argb);
            if (body == null) body = new java.awt.geom.AffineTransform(canvas.toScreen());
            float[] rim = new float[2 * 24];
            for (int i = 0; i < 24; i++) {
                rim[2 * i] = (left + right) / 2 + (right - left) / 2 * (float) Math.cos(Math.PI * i / 12);
                rim[2 * i + 1] = (top + bottom) / 2 + (bottom - top) / 2 * (float) Math.sin(Math.PI * i / 12);
            }
            canvas.toScreen().transform(rim, 0, rim, 0, 24);
            try {
                body.createInverse().transform(rim, 0, rim, 0, 24);
            } catch (java.awt.geom.NoninvertibleTransformException e) {
                throw new AssertionError(e);
            }
            eyes.add(rim);
        }

        private void part(float[] corners, int... argbs) {
            if (body == null) body = new java.awt.geom.AffineTransform(canvas.toScreen());
            points.add(corners.clone());
            colors.add(argbs);
        }

        float[] box() {
            float[] all = new float[0];
            for (float[] part : points) {
                int from = all.length;
                all = java.util.Arrays.copyOf(all, from + part.length);
                System.arraycopy(part, 0, all, from, part.length);
            }
            return SolidHouseTest.box(all);
        }
    }
}
