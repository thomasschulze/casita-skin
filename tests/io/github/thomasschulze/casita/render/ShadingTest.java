// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import static io.github.thomasschulze.casita.render.SkyGradientTest.apart;
import static io.github.thomasschulze.casita.render.SkyGradientTest.blue;
import static io.github.thomasschulze.casita.render.SkyGradientTest.red;

import io.github.thomasschulze.casita.animation.Easing;
import io.github.thomasschulze.casita.animation.Pose;
import io.github.thomasschulze.casita.animation.SunPosition;

public final class ShadingTest {
    public static void main(String[] args) {
        theBlendRunsAcrossTheWholeHouseTowardTheLight();
        aClearDayShadesFullyAndNothingShadesMore();
        theLitSideIsLighterAndTheFarSideDarker();
        followsTheLightThroughTheLeanAndSquash();
        shadesTheBodyAndLaysNoRim();
        aPartTakesTheWholeBodysBlend();
        aFlatBodyIsFilledPlain();
        aLowSunLaysAGoldenSheenOnTheLitSide();
        theSheenFadesSmoothlyToNothingHalfWayAcross();
        warmColorsTakeTheSheenOnlyFaintly();
        aCoolColorStaysRecognizableUnderTheSheen();
        theGoldRisesOutOfTheBlueSoftly();
        theGoldStillShowsAtAGlance();
        System.out.println("ShadingTest passed");
    }

    /**
     * It starts at the body's farthest point toward the light and ends at its farthest point away, along the light, the
     * body standing straight, bent either way or in an S.
     */
    static void theBlendRunsAcrossTheWholeHouseTowardTheLight() {
        for (float[] bends : new float[][] {{0, 0}, {18, 0}, {-18, 0}, {0, 18}, {-10, 14}}) {
            HouseShape shape = HouseShape.of(Pose.NEUTRAL.toBuilder().bend(bends[0]).counterBend(bends[1]).build());
            float[] outline = shape.points();
            for (int degrees = 0; degrees < 360; degrees++) {
                double r = Math.toRadians(degrees);
                float dx = (float) Math.cos(r), dy = (float) Math.sin(r);
                float[] ends = Shading.ends(shape, degrees, new float[4]);
                float from = ends[0] * dx + ends[1] * dy, to = ends[2] * dx + ends[3] * dy;
                assert Math.abs(ends[0] * dy - ends[1] * dx) < 1e-5f && Math.abs(ends[2] * dy - ends[3] * dx) < 1e-5f : "along the light through the middle, for " + degrees;
                for (int i = 0; i < outline.length; i += 2) {
                    float along = outline[i] * dx + outline[i + 1] * dy;
                    assert along <= from + 1e-5f && along >= to - 1e-5f : "the whole house lies between the ends, for " + degrees + " bent " + bends[0] + ", " + bends[1];
                }
                assert from - to > 0.9f : "across the whole house, for " + degrees + ": " + (from - to);
            }
        }
        float[] fromTopRight = Shading.ends(HouseShape.REST, 315, new float[4]);
        assert fromTopRight[0] > 0 && fromTopRight[1] < 0 && fromTopRight[2] < 0 && fromTopRight[3] > 0 : "lit at the top right, dark at the bottom left";
    }

    /** A part in the body's own color shows just the piece of the blend the whole body has there, by day and in the low sun, bent or not. */
    static void aPartTakesTheWholeBodysBlend() {
        HouseLight sunset = HouseLight.toward(1, -0.2f, 0xFFFFC080, 0.5f, 1, HouseLight.VOICE_FILL, Sheen.of(0xFFFFB040, 0.8f));
        for (HouseLight light : new HouseLight[] {HouseLight.TOP_RIGHT, sunset}) {
            for (float bend : new float[] {0, 14}) {
                BodyFrame frame = frame(Pose.NEUTRAL.toBuilder().bend(bend).build());
                Blends whole = new Blends(), part = new Blends();
                new Shading().fill(whole, frame, 0xFF336699, light);
                new Shading().fillPart(part, frame, new float[] {0, 0, 0.2f, 0, 0, 0.2f}, new float[3], 0xFF336699, light);
                assert whole.blends.size() == 1 && whole.blends.equals(part.blends) && whole.calls.equals(part.calls) : whole.blends + " and " + part.blends;
            }
        }
    }

    /** Keeps where each blend runs from and to. */
    private static final class Blends extends CasitaRendererTest.Recorder {
        final java.util.List<String> blends = new java.util.ArrayList<>();
        @Override public void fillOutlineGradient(Outline outline, float fromX, float fromY, int fromArgb, float toX, float toY, int toArgb) {
            super.fillOutlineGradient(outline, fromX, fromY, fromArgb, toX, toY, toArgb);
            blends.add(fromX + " " + fromY + " " + toX + " " + toY);
        }
        @Override public void fillOutlineGradient(Outline outline, float fromX, float fromY, float toX, float toY, int[] argbs, float[] shares) {
            super.fillOutlineGradient(outline, fromX, fromY, toX, toY, argbs, shares);
            blends.add(fromX + " " + fromY + " " + toX + " " + toY);
        }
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
        BodyFrame mirrored = frame(Pose.NEUTRAL.toBuilder().turnWidth(-0.5f).build());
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

    /** The default blue, a navy, a green and a violet: cool colors a low sun's red light would only grey. */
    private static final int[] COOL = {CasitaStyle.DEFAULT_BODY_COLOR, 0xFF1F3A8A, 0xFF2E9E5B, 0xFF7A4FD0};
    /** The sheen's color at sunset, as the voice skin's light gives it, so the tests see the gold Casita is shown in. */
    private static final int SUNSET_GOLD = VoiceLight.at(SunPosition.setting(0)).sheen().color();

    /** Still one fill: at the top right a warm gold over the blue, which becomes the plain shading further on. */
    static void aLowSunLaysAGoldenSheenOnTheLitSide() {
        for (int body : COOL) {
            HouseLight light = sunset(1);
            Blend blend = blend(body, light);
            assert blend.calls == 1 && blend.argbs.length > 4 : "one fill through several colors";
            int near = Shading.nearColor(body, light);
            int first = blend.argbs[0];
            assert red(first) - blue(first) > red(near) - blue(near) + 80 && red(first) > blue(first) : "warm at the top right: " + hex(first) + " over " + hex(near);
            assert blend.argbs[blend.argbs.length - 1] == Shading.farColor(body, light) : "the far side as ever";
        }
        Blend none = blend(CasitaStyle.DEFAULT_BODY_COLOR, sunset(0));
        assert none.argbs.length == 2 : "no sheen, the plain blend";
    }

    /** Falling all the way, without a step, to the plain shading by the middle of the blend, which it keeps from there. */
    static void theSheenFadesSmoothlyToNothingHalfWayAcross() {
        HouseLight light = sunset(1);
        int body = CasitaStyle.DEFAULT_BODY_COLOR, near = Shading.nearColor(body, light), far = Shading.farColor(body, light);
        Blend blend = blend(body, light);
        float lastLift = Float.MAX_VALUE, lastStep = 0;
        for (int i = 0; i < blend.argbs.length; i++) {
            float share = blend.shares[i];
            int plain = Colors.mix(near, far, share);
            float lift = red(blend.argbs[i]) - red(plain);
            assert lift <= lastLift + 1 : "always falling, at " + share;
            if (share >= 0.5f) assert apart(blend.argbs[i], plain) <= 3 : "the plain shading from the middle of the blend on, at " + share;
            if (i > 0) {
                float step = (lastLift - lift) / (share - blend.shares[i - 1]);
                assert i < 3 || step >= 0 : "no edge";
                if (i == 1) assert step < 300 : "it starts softly: " + step;
                lastStep = step;
            }
            lastLift = lift;
        }
        assert lastStep < 50 : "and ends softly: " + lastStep;
    }

    /** A red, an orange and a yellow glow in the low sun already: a touch brighter at most. The sleeping grey turns faintly warm. */
    static void warmColorsTakeTheSheenOnlyFaintly() {
        for (int body : new int[] {0xFFE94F37, 0xFFFF8C1A, 0xFFF4C430, CasitaStyle.SLEEPING_BODY_COLOR, 0xFFF0F0F0}) {
            HouseLight light = sunset(1);
            int near = Shading.nearColor(body, light), first = blend(body, light).argbs[0];
            assert apart(first, near) <= 60 && Colors.luminance(first) <= Colors.luminance(near) + 0.08f : hex(body) + ": " + hex(near) + " to " + hex(first);
        }
        int grey = blend(CasitaStyle.SLEEPING_BODY_COLOR, sunset(1)).argbs[0];
        assert red(grey) > blue(grey) && red(grey) - blue(grey) < 40 : "a faint warmth: " + hex(grey);
    }

    /**
     * Where the sheen shows strongly, more than 90 steps from the house's own shaded color, its channels' differences
     * added up, it covers at most 26 % of the house, and at least 60 % of the house stays within 30 steps of that color.
     */
    static void aCoolColorStaysRecognizableUnderTheSheen() {
        for (int body : COOL) {
            float changed = share(body, 90), kept = 1 - share(body, 30);
            assert changed <= 0.26f && kept >= 0.6f : hex(body) + ": " + changed + " changed, " + kept + " kept";
        }
    }

    /**
     * Where the gold rises out of the blue, in the outer half of the sheen (less than half as far from the plain shading
     * as at the far point), no neighbouring samples 4 % of the way apart differ by more than 9.5 steps for each 1 %: a
     * reach of half the blend keeps the gold small, at an edge still too soft to see as a line.
     */
    static void theGoldRisesOutOfTheBlueSoftly() {
        for (int body : COOL) {
            HouseLight light = sunset(1);
            int near = Shading.nearColor(body, light), far = Shading.farColor(body, light);
            Blend blend = blend(body, light);
            int strongest = apart(blend.at(0), near);
            float steepest = 0;
            for (int k = 4; k <= 100; k++) {
                float from = (k - 4) / 100f;
                if (apart(blend.at(from), Colors.mix(near, far, from)) * 2 > strongest) continue;
                steepest = Math.max(steepest, apart(blend.at(k / 100f), blend.at(from)) / 4f);
            }
            assert steepest <= 9.5f : hex(body) + ": " + steepest + " steps for each 1 % where it rises out of the blue";
        }
    }

    /**
     * Turned down a little, the gold still shows at a glance on the default blue: strongly on at least a fifth of the
     * house, at the far point between 250 and 285 steps from the plain shading.
     */
    static void theGoldStillShowsAtAGlance() {
        int body = CasitaStyle.DEFAULT_BODY_COLOR;
        HouseLight light = sunset(1);
        float strong = share(body, 90);
        int peak = apart(blend(body, light).argbs[0], Shading.nearColor(body, light));
        assert strong >= 0.2f && peak >= 250 && peak <= 285 : strong + " strong, " + peak + " steps at the far point";
    }

    /** The share of the resting house where the sheen at sunset lies more than {@code steps} from the plain shading on {@code body}. */
    private static float share(int body, int steps) {
        float[] outline = CasitaGeometry.HOUSE_POINTS;
        HouseLight light = sunset(1);
        float[] ends = Shading.ends(HouseShape.REST, Shading.degreesInBody(frame(Pose.NEUTRAL), light), new float[4]);
        float dx = ends[2] - ends[0], dy = ends[3] - ends[1], length2 = dx * dx + dy * dy;
        int near = Shading.nearColor(body, light), far = Shading.farColor(body, light);
        Blend blend = blend(body, light);
        int inside = 0, over = 0;
        for (float x = -0.5f; x <= 0.5f; x += 0.01f) {
            for (float y = -0.5f; y <= 0.5f; y += 0.01f) {
                if (!PixelGrid.inside(outline, x, y)) continue;
                float along = Easing.clamp01(((x - ends[0]) * dx + (y - ends[1]) * dy) / length2);
                inside++;
                if (apart(blend.at(along), Colors.mix(near, far, along)) > steps) over++;
            }
        }
        return (float) over / inside;
    }

    /** A low sun's light from the top right, its sheen {@code sheen} strong. */
    private static HouseLight sunset(float sheen) {
        return HouseLight.toward(1, -1.25f, 0xFFF9A060, 0.5f, 0.85f, 0xFF4268B2, Sheen.of(SUNSET_GOLD, sheen));
    }

    /** The colors and shares of the one blend {@link Shading#fill} lays on a resting house showing {@code body} in {@code light}. */
    static Blend blend(int body, HouseLight light) {
        Blend blend = new Blend();
        new Shading().fill(blend, frame(Pose.NEUTRAL), body, light);
        return blend;
    }

    /** Keeps the colors and shares of every blend laid on an outline. */
    static final class Blend extends CasitaRendererTest.Recorder {
        int[] argbs;
        float[] shares;
        int calls;
        @Override public void fillOutlineGradient(Outline outline, float fromX, float fromY, int fromArgb, float toX, float toY, int toArgb) {
            fillOutlineGradient(outline, fromX, fromY, toX, toY, new int[] {fromArgb, toArgb}, new float[] {0, 1});
        }
        @Override public void fillOutlineGradient(Outline outline, float fromX, float fromY, float toX, float toY, int[] argbs, float[] shares) {
            super.fillOutlineGradient(outline, fromX, fromY, toX, toY, argbs, shares);
            this.argbs = argbs.clone();
            this.shares = shares.clone();
            calls++;
        }
        /** The color {@code share} of the way along the blend. */
        int at(float share) {
            int i = 1;
            while (shares[i] < share) i++;
            return Colors.mix(argbs[i - 1], argbs[i], (share - shares[i - 1]) / (shares[i] - shares[i - 1]));
        }
    }

    private static String hex(int argb) { return CasitaRendererTest.Recorder.hex(argb); }

    private static BodyFrame frame(Pose pose) { return new BodyFrame(pose, 0, 0, 1); }

    private static HouseLight light(float strength) { return HouseLight.toward(1, -1, HouseLight.WARM_WHITE, strength, 1, HouseLight.VOICE_FILL); }

    private static int brightness(int argb) { return ((argb >> 16) & 0xFF) + ((argb >> 8) & 0xFF) + (argb & 0xFF); }
}
