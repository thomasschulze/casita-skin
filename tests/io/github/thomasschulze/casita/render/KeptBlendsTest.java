// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Act;
import io.github.thomasschulze.casita.animation.ActStage;
import io.github.thomasschulze.casita.animation.ShowFrame;
import io.github.thomasschulze.casita.animation.SunPosition;
import io.github.thomasschulze.casita.animation.Weather;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

public final class KeptBlendsTest {
    /** A painter that makes its blends as plain records of what it was asked for. */
    static final class Made implements KeptBlends.Maker<Made.Blend> {
        static final class Blend {
            final float centerX, radius;
            final int[] argbs;
            final float[] shares;
            Blend(float centerX, float radius, int[] argbs, float[] shares) {
                this.centerX = centerX;
                this.radius = radius;
                this.argbs = argbs;
                this.shares = shares;
            }
        }

        final List<Blend> blends = new ArrayList<>();
        @Override public Blend down(int[] argbs, float[] shares) { return made(new Blend(0, 0, argbs, shares)); }
        @Override public Blend around(float centerX, float radius, int[] argbs, float[] shares) { return made(new Blend(centerX, radius, argbs, shares)); }
        private Blend made(Blend blend) {
            blends.add(blend);
            return blend;
        }
    }

    public static void main(String[] args) {
        aGlowFadesOutAlongASmoothCurve();
        aFadingGlowKeepsItsBlend();
        aBallIsLitWhereTheLightFalls();
        aTurningLightKeepsTheBallsBlend();
        aFadingBallKeepsItsBlend();
        aSkyThatStandsStillKeepsItsBlend();
        aFadingGradientKeepsItsBlend();
        outlinesAndBoxesDoNotShareABlend();
        anOutlineOfSeveralColorsKeepsItsBlend();
        aBendingHouseKeepsItsBlends();
        onlyTheBlendsDrawnLatelyAreKept();
        aFrameOfPixelguysParachuteAtSunsetKeepsItsBlends();
        System.out.println("KeptBlendsTest passed");
    }

    static KeptBlends<Made.Blend> kept(Made made) { return new KeptBlends<>(made); }

    static int alpha(int argb) { return argb >>> 24; }

    /** Full in the middle, clear at the rim, half as strong half way, always falling, and flat at both ends so no core and no rim shows. */
    static void aGlowFadesOutAlongASmoothCurve() {
        Made.Blend glow = kept(new Made()).glow(0xFF336699);
        int last = glow.argbs.length - 1;
        assert glow.centerX == 0 && glow.radius == 1 : "around the middle, out to the rim";
        assert glow.argbs[0] == 0xFF336699 && glow.argbs[last] == 0x00336699 : "from its color to clear, in its own hue";
        assert glow.shares[0] == 0 && glow.shares[last] == 1;
        assert Math.abs(alpha(glow.argbs[last / 2]) - 128) <= 1 && glow.shares[last / 2] == 0.5f : "half way, half the light";
        int steepest = 0;
        for (int i = 1; i <= last; i++) {
            assert glow.shares[i] > glow.shares[i - 1] && alpha(glow.argbs[i]) < alpha(glow.argbs[i - 1]) : "falls all the way out";
            steepest = Math.max(steepest, alpha(glow.argbs[i - 1]) - alpha(glow.argbs[i]));
        }
        assert 255 - alpha(glow.argbs[1]) < steepest / 4 && alpha(glow.argbs[last - 1]) < steepest / 4 : "gently at the middle and at the rim";
    }

    static void aFadingGlowKeepsItsBlend() {
        Made made = new Made();
        KeptBlends<Made.Blend> blends = kept(made);
        Made.Blend full = blends.glow(0xFFFFE0A0);
        assert blends.alpha() == 255;
        for (int alpha = 254; alpha >= 0; alpha--) {
            assert blends.glow(alpha << 24 | 0xFFE0A0) == full && blends.alpha() == alpha : "the fade is the paint's, at " + alpha;
        }
        assert made.blends.size() == 1;
        assert blends.glow(0xFFFFE0A1) != full && made.blends.size() == 2 : "another color, another blend";
    }

    /** The blend runs from the lit color, set off toward the light, which comes from the right, to the shade on the rim far from it. */
    static void aBallIsLitWhereTheLightFalls() {
        Made.Blend ball = kept(new Made()).ball(1, 0, 0xFFFFFFFF, 0xFF203040);
        assert ball.centerX > 0 && ball.centerX < 1 : "the lit spot, inside the ball toward the light: " + ball.centerX;
        assert Math.abs(ball.centerX - ball.radius + 1) < 1e-6 : "and the shade right on the far rim: " + ball.radius;
        assert ball.argbs[0] == 0xFFFFFFFF && ball.argbs[ball.argbs.length - 1] == 0xFF203040;
        Made.Blend front = kept(new Made()).ball(0, 0, 0xFFFFFFFF, 0xFF203040);
        assert front.centerX == 0 && front.radius == 1 : "lit from the front, the middle is lit and the whole rim in the shade";
        Made.Blend aslant = kept(new Made()).ball(0.3f, 0.4f, 0xFFFFFFFF, 0xFF203040);
        assert aslant.centerX > 0 && aslant.centerX < ball.centerX : "half way to the side, half as far off";
    }

    /** The painters turn the ball, not its blend, so a light that wanders round makes nothing new. */
    static void aTurningLightKeepsTheBallsBlend() {
        Made made = new Made();
        KeptBlends<Made.Blend> blends = kept(made);
        for (int degrees = 0; degrees < 360; degrees++) {
            double angle = Math.toRadians(degrees);
            blends.ball((float) Math.cos(angle), (float) Math.sin(angle), 0xFFFFFFFF, 0xFF203040);
        }
        assert made.blends.size() == 1 : "one for every direction: " + made.blends.size();
        for (int i = 0; i <= 1000; i++) blends.ball(i / 1000f, 0, 0xFFFFFFFF, 0xFF203040);
        assert made.blends.size() <= 20 : "and a few for a light that comes round from the front: " + made.blends.size();
        Made.Blend full = blends.ball(0, 1, 0xFFFFFFFF, 0xFF203040);
        assert blends.ball(0, 3, 0xFFFFFFFF, 0xFF203040) == full : "a light longer than 1 counts as 1";
    }

    static void aFadingBallKeepsItsBlend() {
        Made made = new Made();
        KeptBlends<Made.Blend> blends = kept(made);
        Made.Blend solid = blends.ball(1, 0, 0xFFFFFFFF, 0xFF203040);
        assert blends.ball(1, 0, 0x80FFFFFF, 0x80203040) == solid && blends.alpha() == 0x80 : "both colors as translucent";
        Made.Blend glassy = blends.ball(1, 0, 0xFFFFFFFF, 0x66203040);
        assert glassy != solid && alpha(glassy.argbs[glassy.argbs.length - 1]) == 0x66 && blends.alpha() == 255 : "a shade more translucent than the light";
        assert blends.ball(1, 0, 0x80FFFFFF, 0x33203040) == glassy && blends.alpha() == 0x80 : "fades as a whole";
        for (int alpha = 254; alpha > 0; alpha--) blends.ball(1, 0, alpha << 24 | 0xFFFFFF, Math.round(0.4f * alpha) << 24 | 0x203040);
        assert made.blends.size() < 40 : "far fewer than steps of the fade, as the rounded shade wavers: " + made.blends.size();
        blends.ball(1, 0, 0x00FFFFFF, 0x00203040);
        assert blends.alpha() == 0 : "faded out";
    }

    static void aSkyThatStandsStillKeepsItsBlend() {
        Made made = new Made();
        KeptBlends<Made.Blend> blends = kept(made);
        int[] colors = {0xFF101030, 0xFF404080, 0xFFF0A060};
        float[] shares = {0, 0.6f, 1};
        Made.Blend dusk = blends.down(colors, shares);
        assert Arrays.equals(dusk.argbs, colors) && Arrays.equals(dusk.shares, shares);
        assert blends.down(colors.clone(), shares.clone()) == dusk : "the same stops, whichever arrays they come in";
        // A sky may keep its stops in arrays it writes anew each frame.
        colors[2] = 0xFFE09050;
        Made.Blend later = blends.down(colors, shares);
        assert later != dusk && later.argbs[2] == 0xFFE09050 && dusk.argbs[2] == 0xFFF0A060 : "other colors, another blend";
        shares[1] = 0.5f;
        assert blends.down(colors, shares) != later && later.shares[1] == 0.6f : "other shares, another blend";
        assert blends.down(new int[] {0xFF101030, 0xFF404080}, new float[] {0, 1}) != dusk && made.blends.size() == 4;
    }

    static void aFadingGradientKeepsItsBlend() {
        Made made = new Made();
        KeptBlends<Made.Blend> blends = kept(made);
        float[] shares = {0, 0.5f, 1};
        Made.Blend bank = blends.down(new int[] {0x00FFFFFF, 0xFFFFFFFF, 0x66FFFFFF}, shares);
        assert blends.down(new int[] {0x00FFFFFF, 0x80FFFFFF, 0x33FFFFFF}, shares) == bank && blends.alpha() == 0x80;
        assert made.blends.size() == 1 && Arrays.equals(bank.argbs, new int[] {0x00FFFFFF, 0xFFFFFFFF, 0x66FFFFFF});
    }

    /** A painter may move the blend of an outline about, so a box in the same colors needs its own. */
    static void outlinesAndBoxesDoNotShareABlend() {
        KeptBlends<Made.Blend> blends = kept(new Made());
        Made.Blend outline = blends.outline(0xFFFFFFFF, 0xFF000000);
        assert blends.outline(0xFFFFFFFF, 0xFF000000) == outline;
        assert blends.outline(new int[] {0xFFFFFFFF, 0xFF000000}, new float[] {0, 1}) == outline : "two colors are a blend through two stops";
        assert blends.down(new int[] {0xFFFFFFFF, 0xFF000000}, new float[] {0, 1}) != outline;
        assert Arrays.equals(outline.argbs, new int[] {0xFFFFFFFF, 0xFF000000}) && Arrays.equals(outline.shares, new float[] {0, 1});
    }

    /** A house lit the same way frame after frame makes its blend of several colors once, whichever arrays they come in. */
    static void anOutlineOfSeveralColorsKeepsItsBlend() {
        Made made = new Made();
        KeptBlends<Made.Blend> blends = kept(made);
        int[] colors = {0xFFFFD080, 0xFF80A0E0, 0xFF2080C0, 0xFF104060};
        float[] shares = {0, 0.3f, 0.6f, 1};
        Made.Blend lit = blends.outline(colors, shares);
        assert Arrays.equals(lit.argbs, colors) && Arrays.equals(lit.shares, shares) && blends.alpha() == 255;
        assert blends.outline(colors.clone(), shares.clone()) == lit && made.blends.size() == 1 : "kept";
        assert blends.down(colors, shares) != lit : "not shared with a box";
        colors[0] = 0xFFFFC070;
        assert blends.outline(colors, shares) != lit && lit.argbs[0] == 0xFFFFD080 : "another sheen, another blend, the first untouched";
    }

    /**
     * The painter lays an outline's blend onto its ends at every draw, so ends that move each frame, as a bending house's,
     * share the blend of their colors.
     */
    static void aBendingHouseKeepsItsBlends() {
        Made made = new Made();
        KeptBlends<Made.Blend> blends = kept(made);
        int[] colors = {0xFFFFD080, 0xFF80A0E0, 0xFF104060};
        float[] shares = {0, 0.5f, 1};
        Made.Blend shaded = blends.outline(0xFFFFFFFF, 0xFF000000), sheen = blends.outline(colors, shares);
        for (int frame = 1; frame <= 2 * KeptBlends.KEPT; frame++) {
            assert blends.outline(0xFFFFFFFF, 0xFF000000) == shaded : "the shade, in frame " + frame;
            assert blends.outline(colors, shares) == sheen : "the sheen, in frame " + frame;
        }
        assert made.blends.size() == 2 : "made once each: " + made.blends.size();
    }

    /** A kiosk shows the sky for weeks: the colors of skies gone by do not pile up, and those in use stay. */
    static void onlyTheBlendsDrawnLatelyAreKept() {
        KeptBlends<Made.Blend> blends = kept(new Made());
        Made.Blend moon = blends.glow(0xFFFFFFFF), old = blends.glow(0xFF000000);
        for (int i = 1; i <= 2 * KeptBlends.KEPT; i++) {
            blends.glow(0xFF000000 | i);
            assert blends.glow(0xFFFFFFFF) == moon : "drawn every frame, it stays";
        }
        assert blends.glow(0xFF000000) != old : "not drawn for long, it went";
    }

    /**
     * Pixelguy on his parachute before a low sun draws the most blends, the steps of its light's bands among them. All of a
     * frame's are kept, so the next one does not make them anew.
     */
    static void aFrameOfPixelguysParachuteAtSunsetKeepsItsBlends() {
        final KeptBlends<Made.Blend> blends = kept(new Made());
        final Set<Made.Blend> drawn = new HashSet<>();
        Painter painter = new CasitaRendererTest.Recorder() {
            @Override public void fillOutlineGradient(Outline outline, float fromX, float fromY, int from, float toX, float toY, int to) { drawn.add(blends.outline(from, to)); }
            @Override public void fillOutlineGradient(Outline outline, float fromX, float fromY, float toX, float toY, int[] argbs, float[] shares) { drawn.add(blends.outline(argbs, shares)); }
            @Override public void fillVerticalGradient(float l, float t, float r, float b, int[] argbs, float[] shares) { drawn.add(blends.down(argbs, shares)); }
            @Override public void fillGlow(float cx, float cy, float r, int argb) { drawn.add(blends.glow(argb)); }
            @Override public void fillBall(float cx, float cy, float r, float lightX, float lightY, int lit, int shade) { drawn.add(blends.ball(lightX, lightY, lit, shade)); }
        };
        ActStage stage = new ActStage(Act.PIXELGUY_PARACHUTE, new Random(5), 40);
        stage.animator().setSun(SunPosition.setting(0));
        stage.animator().setWeather(Weather.PARTLY_CLOUDY);
        ShowScene scene = new ShowScene();
        CasitaStyle style = CasitaStyle.of(CasitaStyle.DEFAULT_BODY_COLOR).withSoftLight(true);
        int most = 0;
        for (ShowFrame frame : stage.actFrames()) {
            drawn.clear();
            scene.draw(painter, frame, style, 1280, 800);
            most = Math.max(most, drawn.size());
        }
        assert most > 80 && most <= KeptBlends.KEPT - 10 : most + " different blends in a frame";
    }
}
