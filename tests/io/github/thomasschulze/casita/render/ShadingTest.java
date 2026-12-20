// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Pose;

public final class ShadingTest {
    public static void main(String[] args) {
        theBlendRunsAcrossTheWholeHouseTowardTheLight();
        aClearDayShadesFullyAndNothingShadesMore();
        theLitSideIsLighterAndTheFarSideDarker();
        followsTheLightThroughTheLeanAndSquash();
        shadesTheBodyAndLaysNoRim();
        aFlatBodyIsFilledPlain();
        System.out.println("ShadingTest passed");
    }

    /**
     * It starts at the body's farthest point toward the light and ends at its farthest point away, along the light, the
     * body standing straight or bent either way.
     */
    static void theBlendRunsAcrossTheWholeHouseTowardTheLight() {
        for (float bend : new float[] {0, 18, -18}) {
            HouseShape shape = HouseShape.of(Pose.NEUTRAL.toBuilder().bend(bend).build());
            float[] outline = shape.points();
            for (int degrees = 0; degrees < 360; degrees++) {
                double r = Math.toRadians(degrees);
                float dx = (float) Math.cos(r), dy = (float) Math.sin(r);
                float[] ends = Shading.ends(shape, degrees, new float[4]);
                float from = ends[0] * dx + ends[1] * dy, to = ends[2] * dx + ends[3] * dy;
                assert Math.abs(ends[0] * dy - ends[1] * dx) < 1e-5f && Math.abs(ends[2] * dy - ends[3] * dx) < 1e-5f : "along the light through the middle, for " + degrees;
                for (int i = 0; i < outline.length; i += 2) {
                    float along = outline[i] * dx + outline[i + 1] * dy;
                    assert along <= from + 1e-5f && along >= to - 1e-5f : "the whole house lies between the ends, for " + degrees + " bent " + bend;
                }
                assert from - to > 0.9f : "across the whole house, for " + degrees + ": " + (from - to);
            }
        }
        float[] fromTopRight = Shading.ends(HouseShape.REST, 315, new float[4]);
        assert fromTopRight[0] > 0 && fromTopRight[1] < 0 && fromTopRight[2] < 0 && fromTopRight[3] > 0 : "lit at the top right, dark at the bottom left";
    }

    static void aClearDayShadesFullyAndNothingShadesMore() {
        assert Shading.depth(light(HourLight.DAY_STRENGTH)) == Shading.DEPTH : "a clear day shades fully";
        assert Shading.depth(light(0.9f)) == Shading.DEPTH : "a lightning flash shades no more";
        float night = Shading.depth(light(HourLight.NIGHT_STRENGTH));
        assert night > 0.6f * Shading.DEPTH && night < 0.7f * Shading.DEPTH : "about two thirds by night: " + night;
        assert Shading.depth(light(0)) == 0;
    }

    static void theLitSideIsLighterAndTheFarSideDarker() {
        // A blue in a blue fill too: the fill alone would leave its blue channel, so the far side must still darken.
        for (int body : new int[] {0xFF336699, CasitaStyle.SLEEPING_BODY_COLOR, 0xFFF0F0F0, 0xFF0000FF, 0xFF2040FF}) {
            CasitaRendererTest.Recorder recorder = new CasitaRendererTest.Recorder();
            new Shading().fill(recorder, frame(Pose.NEUTRAL), body, light(HourLight.DAY_STRENGTH));
            String[] call = recorder.calls.get(0).split(" ");
            int lit = (int) Long.parseLong(call[1], 16), far = (int) Long.parseLong(call[2], 16);
            assert lit == Colors.mix(body, 0xFFFFFFFF, 0.08f) && far == Shading.farColor(body, light(HourLight.DAY_STRENGTH)) : recorder.calls;
            assert brightness(lit) > brightness(body) && brightness(far) < brightness(body) : "lighter toward the light, darker away: " + recorder.calls;
        }
    }

    static void followsTheLightThroughTheLeanAndSquash() {
        HouseLight right = HouseLight.toward(1, 0, 0xFFFFFFFF, 0.5f, 1, 0xFFFFFFFF);
        assert Shading.degreesInBody(frame(Pose.NEUTRAL), right) == 0;
        assert Shading.degreesInBody(frame(Pose.NEUTRAL), HouseLight.toward(0, -1, 0xFFFFFFFF, 0.5f, 1, 0xFFFFFFFF)) == 270 : "from above";
        BodyFrame leaning = frame(Pose.NEUTRAL.toBuilder().tilt(30).build());
        assert Shading.degreesInBody(leaning, right) == 330 : "leaning right, the light falls further up its side: " + Shading.degreesInBody(leaning, right);
        BodyFrame mirrored = frame(Pose.NEUTRAL.toBuilder().scale(-0.5f, 1).build());
        assert Shading.degreesInBody(mirrored, right) == 180 : "turned to its mirror side, the light falls on its other wall";
        assert Shading.degreesInBody(frame(Pose.NEUTRAL.toBuilder().scale(0, 0).build()), right) == -1;
    }

    /** The tint and the shading are the light; nothing is laid over the body. */
    static void shadesTheBodyAndLaysNoRim() {
        CasitaRendererTest.Recorder recorder = new CasitaRendererTest.Recorder();
        new Shading().fill(recorder, frame(Pose.NEUTRAL), 0xFF336699, HouseLight.TOP_RIGHT);
        assert recorder.calls.size() == 1 && recorder.calls.get(0).startsWith("shaded ") : "one shaded fill: " + recorder.calls;
    }

    /** Squeezed flat, the body has no direction to be lit from: one plain fill, as without a soft light. */
    static void aFlatBodyIsFilledPlain() {
        CasitaRendererTest.Recorder recorder = new CasitaRendererTest.Recorder();
        new Shading().fill(recorder, frame(Pose.NEUTRAL.toBuilder().scale(0, 0).build()), 0xFF336699, HouseLight.TOP_RIGHT);
        assert recorder.calls.size() == 1 && recorder.calls.get(0).equals("outline FF336699") : recorder.calls;
    }

    private static BodyFrame frame(Pose pose) { return new BodyFrame(pose, 0, 0, 1); }

    private static HouseLight light(float strength) { return HouseLight.toward(1, -1, HouseLight.WARM_WHITE, strength, 1, HouseLight.VOICE_FILL); }

    private static int brightness(int argb) { return ((argb >> 16) & 0xFF) + ((argb >> 8) & 0xFF) + (argb & 0xFF); }
}
