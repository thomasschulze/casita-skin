// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Pose;

public final class SoftLightTest {
    public static void main(String[] args) {
        followsTheLightThroughTheLeanAndSquash();
        shadesTheBodyThenLaysTheRim();
        aFlatBodyIsFilledPlain();
        System.out.println("SoftLightTest passed");
    }

    static void followsTheLightThroughTheLeanAndSquash() {
        HouseLight right = HouseLight.toward(1, 0, 0xFFFFFFFF, 0.5f);
        assert SoftLight.degreesInBody(body(Pose.NEUTRAL), right) == 0;
        assert SoftLight.degreesInBody(body(Pose.NEUTRAL), HouseLight.toward(0, -1, 0xFFFFFFFF, 0.5f)) == 270 : "from above";
        BodyFrame leaning = body(Pose.NEUTRAL.toBuilder().tilt(30).build());
        assert SoftLight.degreesInBody(leaning, right) == 330 : "leaning right, the light falls further up its side: " + SoftLight.degreesInBody(leaning, right);
        BodyFrame mirrored = body(Pose.NEUTRAL.toBuilder().scale(-0.5f, 1).build());
        assert SoftLight.degreesInBody(mirrored, right) == 180 : "turned to its mirror side, the rim is on its other wall";
        assert SoftLight.degreesInBody(body(Pose.NEUTRAL.toBuilder().scale(0, 0).build()), right) == -1;
    }

    static void shadesTheBodyThenLaysTheRim() {
        CasitaRendererTest.Recorder recorder = new CasitaRendererTest.Recorder();
        new SoftLight().fill(recorder, body(Pose.NEUTRAL), HouseShape.REST, 0xFF336699, HouseLight.TOP_RIGHT);
        assert recorder.calls.size() == 2 : recorder.calls;
        assert recorder.calls.get(0).startsWith("shaded ") : "the shading first: " + recorder.calls;
        assert recorder.calls.get(1).equals("outline " + CasitaRendererTest.Recorder.hex(HouseLight.TOP_RIGHT.rimColor(0xFF336699))) : "then the rim";
    }

    /** Squeezed flat, the body has no direction to be lit from: one plain fill, as without a soft light. */
    static void aFlatBodyIsFilledPlain() {
        CasitaRendererTest.Recorder recorder = new CasitaRendererTest.Recorder();
        new SoftLight().fill(recorder, body(Pose.NEUTRAL.toBuilder().scale(0, 0).build()), HouseShape.REST, 0xFF336699, HouseLight.TOP_RIGHT);
        assert recorder.calls.size() == 1 && recorder.calls.get(0).equals("outline FF336699") : recorder.calls;
    }

    private static BodyFrame body(Pose pose) { return new BodyFrame(pose, 0, 0, 1); }
}
