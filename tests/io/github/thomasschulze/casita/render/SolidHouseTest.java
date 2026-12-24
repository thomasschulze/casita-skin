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

    /** How far a spin twists the house at the most, and less. */
    private static final float[] TWISTS = {-32, -18, -3, 3, 32};

    public static void main(String[] args) {
        neverASliverAndAlwaysOnTheFloor();
        facingYouItIsTheRestingHouse();
        leavesAndReachesTheRestingHouseWithoutAJump();
        noPartJumpsOnTheWayRound();
        theFrontReachesTheFloorAndTheFarEdge();
        turnsToTheRightAndShowsItsLeftWallFirst();
        theFaceStaysOnTheFrontAndTheBackHasNone();
        everySideShowsInItsOwnTone();
        aTwistLeavesTheFloorWhereItIs();
        aTwistedHouseIsNoSliverAndKeepsItsFace();
        noPartJumpsAsATwistedHouseTurns();
        aTwistStartsWithoutAJump();
        System.out.println("SolidHouseTest passed");
    }

    static void neverASliverAndAlwaysOnTheFloor() {
        for (int degrees = 1; degrees < 360; degrees++) {
            float[] box = draw(turned(degrees).build(), SOFT, HouseLight.TOP_RIGHT).box();
            assert box[2] - box[0] > 0.98f * SolidForm.DEPTH && box[2] - box[0] < Math.hypot(1, SolidForm.DEPTH) : "width at " + degrees + ": " + (box[2] - box[0]);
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
        float shift = SolidForm.frontShift((float) Math.cos(Math.toRadians(20)), (float) Math.sin(Math.toRadians(20)));
        assert shift > 0 && Math.abs(between(right.eyes) - shift) < 1e-3f && Math.abs(between(left.eyes) + shift) < 1e-3f
                : "the face moves with the front by " + shift + ": " + between(right.eyes) + ", " + between(left.eyes);
    }

    /** Where the middle between both eyes lies. */
    private static float between(List<float[]> eyes) { return (middle(eyes.get(0)) + middle(eyes.get(1))) / 2; }

    static void theFaceStaysOnTheFrontAndTheBackHasNone() {
        for (float bend : new float[] {0, -20, 20}) {
            for (int degrees = 0; degrees < 360; degrees++) {
                double cos = Math.cos(Math.toRadians(degrees));
                Parts parts = draw(turned(degrees).bend(bend).look((float) Math.sin(Math.toRadians(degrees)), 0).build(), SOFT, HouseLight.TOP_RIGHT);
                if (cos <= BodyFrame.NARROWEST_FACE) assert parts.calls.stream().noneMatch(call -> call.endsWith(CasitaRendererTest.Recorder.hex(CasitaStyle.FEATURE_COLOR))) : "no face at " + degrees;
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

    /** The roof's tip turns farther than the floor, which turns only as far as the house does. */
    static void aTwistLeavesTheFloorWhereItIs() {
        for (int degrees = 0; degrees < 360; degrees += 5) {
            float[] straight = floor(draw(turned(degrees + 0.01f).build(), SOFT, HouseLight.TOP_RIGHT));
            for (float twist : TWISTS) {
                float[] floor = floor(draw(turned(degrees + 0.01f).twist(twist).build(), SOFT, HouseLight.TOP_RIGHT));
                assert Math.abs(floor[0] - straight[0]) < 1e-5f && Math.abs(floor[1] - straight[1]) < 1e-5f
                        : "the floor at " + degrees + ", twisted " + twist + ": " + floor[0] + " to " + floor[1] + ", not " + straight[0] + " to " + straight[1];
            }
        }
        Parts parts = draw(turned(0).twist(-30).build(), SOFT, HouseLight.TOP_RIGHT);
        assert box(parts.points.get(0))[0] > 0 : "with its floor facing you and its tip turned left, the right wall shows";
    }

    static void aTwistedHouseIsNoSliverAndKeepsItsFace() {
        for (float bend : new float[] {0, -12, 12}) {
            for (float twist : TWISTS) {
                int faces = 0;
                for (float degrees = 0.5f; degrees < 360; degrees++) {
                    Parts parts = draw(turned(degrees).twist(twist).bend(bend).look((float) Math.sin(Math.toRadians(degrees)), 0).build(), SOFT, HouseLight.TOP_RIGHT);
                    float[] box = parts.box();
                    if (bend == 0) {
                        assert box[2] - box[0] > 0.9f * SolidForm.DEPTH && box[2] - box[0] < Math.hypot(1, SolidForm.DEPTH) : "width at " + degrees + ", twisted " + twist + ": " + (box[2] - box[0]);
                        assert Math.abs(box[3] - CasitaGeometry.FLOOR_Y) < 1e-3f && Math.abs(box[1] - restingTop()) < 2e-3f : "from floor to top at " + degrees + ", twisted " + twist;
                    }
                    if (!parts.eyes.isEmpty()) faces++;
                    for (float[] eye : parts.eyes) {
                        for (int i = 0; i < eye.length; i += 2) assert parts.inAFace(eye[i], eye[i + 1]) : "the eye stays on the front at " + degrees + ", twisted " + twist + ", bent " + bend;
                    }
                }
                assert faces > 165 && faces < 180 : "its face shows nearly half the way round, twisted " + twist + ": " + faces;
            }
        }
    }

    /** Where the twist takes a part of the house past a quarter or a half turn before the rest, one side gives way to the next row by row. */
    static void noPartJumpsAsATwistedHouseTurns() {
        for (float twist : TWISTS) {
            double before = 0;
            for (int step = 0; step <= 1440; step++) {
                double now = 0;
                for (float[] part : draw(turned(step * 0.25f).twist(twist).build(), SOFT, HouseLight.TOP_RIGHT).points) now += CasitaRendererTest.area(part);
                assert step == 0 || Math.abs(now - before) < 7e-3 : "the house in all at " + step * 0.25f + ", twisted " + twist + ": " + before + " to " + now;
                before = now;
            }
        }
    }

    static void aTwistStartsWithoutAJump() {
        float[] rest = HouseShape.REST.points();
        Parts parts = draw(turned(0).twist(0.01f).build(), SOFT, SUNSET);
        float[] front = parts.points.get(parts.points.size() - 1);
        for (int i = 0; i < front.length; i += 2) assert Math.abs(CasitaRendererTest.gap(rest, front[i], front[i + 1])) < 2e-3f : "the front is the house";
        assert mostApart(draw(turned(0).build(), SOFT, SUNSET).whole, parts.colors.get(parts.colors.size() - 1)) <= 1 : "in its colors";
    }

    /** How far the lowest edge of a house that is not bent reaches to the left and to the right. */
    private static float[] floor(Parts parts) {
        float[] floor = {Float.MAX_VALUE, -Float.MAX_VALUE};
        for (float[] part : parts.points) {
            for (int i = 0; i < part.length; i += 2) {
                if (part[i + 1] < CasitaGeometry.FLOOR_Y - 1e-4f) continue;
                floor[0] = Math.min(floor[0], part[i]);
                floor[1] = Math.max(floor[1], part[i]);
            }
        }
        return floor;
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

        /** Whether the point lies on the front or the back, which have the most corners, as they reach from the floor to the roof's tip. */
        boolean inAFace(float x, float y) {
            int most = 0;
            for (float[] part : points) most = Math.max(most, part.length);
            for (float[] part : points) if (part.length == most && PixelGrid.inside(part, x, y)) return true;
            return false;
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
