// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Accent;
import io.github.thomasschulze.casita.animation.ActStage;
import io.github.thomasschulze.casita.animation.Idea;
import io.github.thomasschulze.casita.animation.Pose;
import io.github.thomasschulze.casita.animation.Act;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

/** What rises from the roof as the house thinks hard: the steam, the thought bubbles and the bulb they become. */
public final class IdeaTest {
    private static final CasitaStyle STYLE = CasitaStyle.of(CasitaRendererTest.BODY);
    private static final PropLight LIGHT = PropLight.of(STYLE, HouseLight.TOP_RIGHT);
    /** A house 500 pixels wide in the middle of its screen. */
    private static final float WIDTH = 1280, HEIGHT = 800, HOUSE = 500;
    private static final int STEP = 10;
    private static final ActStage STAGE = new ActStage(Act.PONDER, new Random(3), STEP);
    /**
     * The pondering act, read off its poses: when it lets go, as the bulb's run starts; when it starts to strain, as the
     * steam's run, which lasts until then, starts; and when the bulb lights up. In milliseconds into the act's frames.
     */
    private static final float LETS_GO_EXACT = letsGo();
    private static final int LETS_GO = firstFrameFrom(LETS_GO_EXACT), STRAIN_FROM = firstFrameFrom(strainFrom()),
            AHA = firstFrameFrom(LETS_GO_EXACT + Idea.GATHERED * Idea.BULB_MS), LENGTH = STAGE.actFrames().size() * STEP;

    public static void main(String[] args) {
        everyBurstOfSteamStartsAndEndsUnseen();
        steamRisesFromBehindTheRoofAndCurlsAway();
        nothingJumpsFromTheBubblesToTheBulb();
        theBubblesGatherIntoTheBulb();
        theBulbWarmsUpAndDimsBeforeItFades();
        theBulbClearsTheRoofThroughTheHop();
        theBulbLightsTheRoofBesideIt();
        theBubblesAreInkedInAnyLight();
        theSteamIsInkedInAnyLight();
        theInkFadesBeforeTheWhite();
        System.out.println("IdeaTest passed");
    }

    private static Pose poseAt(int ms) { return STAGE.frameInto(ms).pose(); }

    /** When the bulb's run starts: from the first frame partway into it, as far back as it has run. */
    private static float letsGo() {
        for (int ms = 0; ; ms += STEP) {
            float into = poseAt(ms).bulb().cycle();
            if (into > 0 && into < 1) return ms - into * Idea.BULB_MS;
        }
    }

    /** When the steam's run starts: from the first frame partway into it, which runs on until the house lets go. */
    private static float strainFrom() {
        for (int ms = 0; ; ms += STEP) {
            float into = poseAt(ms).steam().cycle();
            if (into > 0 && into < 1) return (ms - into * LETS_GO_EXACT) / (1 - into);
        }
    }

    /** The first frame on or after {@code ms}, as the act's frames lie one step apart from wherever it started. */
    private static int firstFrameFrom(float ms) { return (int) Math.ceil(ms / STEP - 1e-3f) * STEP; }

    private static BodyFrame frame(Pose pose) { return new BodyFrame(pose, WIDTH / 2, HEIGHT / 2, HOUSE); }

    /** The act's steam, bubbles and bulb {@code seconds} into it, without the house. */
    private static void drawIdea(Painter painter, float seconds) {
        Pose pose = poseAt(Math.round(1000 * seconds));
        BodyFrame frame = frame(pose);
        new SteamPlume().draw(painter, pose.steam(), frame);
        new IdeaBulb().draw(painter, pose.bulb(), frame, LIGHT);
        new ThoughtBubbles().draw(painter, pose, frame);
    }

    private static PlacedFills steam(float cycle) {
        PlacedFills fills = new PlacedFills();
        new SteamPlume().draw(fills, Accent.of(1, cycle), frame(Pose.NEUTRAL));
        assert fills.depth == 0 : "every save is restored";
        return fills;
    }

    private static double strength(PlacedFills fills) { return fills.fills.stream().mapToDouble(PlacedFills.Fill::alpha).sum(); }

    static void everyBurstOfSteamStartsAndEndsUnseen() {
        assert strength(steam(0)) == 0 && strength(steam(1)) == 0 : "none before the first press and none after the last";
        double before = 0, most = 0;
        for (int step = 0; step <= 420; step++) {
            PlacedFills now = steam(step / 420f);
            double strength = strength(now);
            assert Math.abs(strength - before) < 0.7 : "no puff pops in or out, at " + step + ": " + before + " to " + strength;
            assert now.fills.size() <= 4 : "two bursts at once at most, each a white puff in its ink: " + now.fills.size();
            before = strength;
            most = Math.max(most, strength);
        }
        assert most > 1.5 : "and in between it steams: " + most;
        Marks.assertNothingJumps("the steam", IdeaTest::drawIdea, STRAIN_FROM / 1000f, (LETS_GO - STRAIN_FROM) / 1000f, 9, WIDTH, HEIGHT);
    }

    static void steamRisesFromBehindTheRoofAndCurlsAway() {
        // The first burst, alone in the air: just out, and half way through its life.
        PlacedFills young = steam(0.55f / Idea.STEAM_PRESSES), old = steam(1.3f / Idea.STEAM_PRESSES);
        PlacedFills.Fill low = lowest(young), high = highest(old);
        assert low.bottom > HEIGHT / 2 + CasitaGeometry.ROOF_TIP_Y * HOUSE : "it comes from behind the roof's tip: " + low;
        assert high.y() < low.y() - 0.06f * HOUSE && high.x() < WIDTH / 2 : "rises and curls to the left: " + high;
        assert widest(old) > 1.2f * widest(young) : "and swells: " + widest(young) + " to " + widest(old);
        PlacedFills whole = new PlacedFills();
        new CasitaRenderer().draw(whole, Pose.NEUTRAL.toBuilder().steam(1, 0.4f).build(), STYLE, 0, 0, 1);
        PlacedFills.Fill first = whole.fills.get(0);
        assert first.kind == PlacedFills.Kind.OUTLINE && first.isIn(CasitaStyle.COMIC_INK) : "the house stands before it: " + first;
    }

    private static float widest(PlacedFills fills) { return (float) fills.fills.stream().mapToDouble(PlacedFills.Fill::width).max().getAsDouble(); }
    private static PlacedFills.Fill lowest(PlacedFills fills) { return fills.fills.stream().max((a, b) -> Float.compare(a.y(), b.y())).get(); }
    private static PlacedFills.Fill highest(PlacedFills fills) { return fills.fills.stream().min((a, b) -> Float.compare(a.y(), b.y())).get(); }

    static void nothingJumpsFromTheBubblesToTheBulb() {
        Marks.assertNothingJumps("the idea", IdeaTest::drawIdea, (LETS_GO - 500) / 1000f, (LENGTH - 100 - (LETS_GO - 500)) / 1000f, 9, WIDTH, HEIGHT);
    }

    static void theBubblesGatherIntoTheBulb() {
        List<float[]> before = null;
        for (int ms = LETS_GO - 200; ms < AHA; ms += 10) {
            List<float[]> bubbles = bubbles(poseAt(ms));
            assert !bubbles.isEmpty() : "the large bubble is there until the idea, at " + ms;
            if (before != null && ms > LETS_GO + 50 && bubbles.size() == 3 && before.size() == 3) {
                assert apart(bubbles.get(0), bubbles.get(2)) <= apart(before.get(0), before.get(2)) + 0.5f : "the smallest drifts to the largest at " + ms;
            }
            before = bubbles;
        }
        float[] last = before.get(before.size() - 1);
        assert Math.hypot(last[0] - WIDTH / 2 - IdeaBulb.X * HOUSE, last[1] - HEIGHT / 2 - IdeaBulb.Y * HOUSE) < 3 : "to where the bulb hangs: " + last[0] + ", " + last[1];
        assert Math.abs(last[2] - IdeaBulb.RADIUS * HOUSE) < 2 : "as large as its glass: " + last[2];
        assert last[3] < 0.1f : "and clear: " + last[3];
        assert bubbles(poseAt(AHA + 20)).isEmpty() : "then only the bulb is left";
    }

    /** Each thought bubble's white as x, y, how far its edge reaches from its middle and alpha, the smallest first. */
    private static List<float[]> bubbles(Pose pose) {
        PlacedFills fills = new PlacedFills();
        new ThoughtBubbles().draw(fills, pose, frame(pose));
        List<float[]> bubbles = new ArrayList<>();
        for (PlacedFills.Fill white : fills.fills) {
            if (white.isIn(CasitaStyle.COMIC_FILL)) bubbles.add(new float[] {white.x(), white.y(), white.farthest(white.x(), white.y()), white.alpha()});
        }
        return bubbles;
    }

    private static double apart(float[] a, float[] b) { return Math.hypot(a[0] - b[0], a[1] - b[1]); }

    /** How strong the bulb's halo and its glass are {@code ms} into the act. */
    private static float[] halo(int ms) {
        PlacedFills fills = new PlacedFills();
        Pose pose = poseAt(ms);
        new IdeaBulb().draw(fills, pose.bulb(), frame(pose), LIGHT);
        assert fills.depth == 0 : "every save is restored";
        float halo = 0, cap = 0;
        for (PlacedFills.Fill fill : fills.fills) {
            if (fill.kind == PlacedFills.Kind.GLOW && fill.isIn(CasitaStyle.BULB_GLOW) && fill.isRound() && fill.width() > 3 * IdeaBulb.RADIUS * HOUSE) halo = Math.max(halo, fill.alpha());
            if (fill.kind == PlacedFills.Kind.SHADED) cap = Math.max(cap, fill.alpha());
        }
        return new float[] {halo, cap};
    }

    static void theBulbWarmsUpAndDimsBeforeItFades() {
        float cold = halo(AHA)[0], half = halo(AHA + 120)[0], warm = halo(AHA + 300)[0];
        assert cold < 0.02f && half > 0.1f * warm && half < 0.95f * warm && warm > 0.25f : "the filament warms up: " + cold + ", " + half + ", " + warm;
        float[] before = halo(LENGTH - 700), late = halo(LENGTH - 280);
        assert late[0] / before[0] < 0.5f * late[1] / before[1] && late[1] > 0.3f : "its light goes before the glass does: " + late[0] + " of " + before[0] + ", " + late[1] + " of " + before[1];
        assert !poseAt(LENGTH - 90).bulb().showing() : "and it is gone before the act ends";
        float popped = glassWidth(AHA + 200), settled = glassWidth(AHA + 800);
        assert popped > 1.06f * settled && popped < 1.14f * settled : "it swells a tenth past its size as it lights, then settles: " + popped + " to " + settled;
    }

    /** How wide the bulb's glass is {@code ms} into the act, in pixels. */
    private static float glassWidth(int ms) {
        Pose pose = poseAt(ms);
        PlacedFills fills = new PlacedFills();
        new IdeaBulb().draw(fills, pose.bulb(), frame(pose), LIGHT);
        return fills.of(PlacedFills.Kind.SHADED).stream().filter(f -> f.isIn(CasitaStyle.BULB_GLASS)).findFirst().get().width();
    }

    static void theBulbClearsTheRoofThroughTheHop() {
        double nearest = Double.MAX_VALUE;
        for (int ms = LETS_GO; ms < LENGTH; ms += 10) {
            Pose pose = poseAt(ms);
            if (!pose.bulb().showing()) continue;
            PlacedFills house = new PlacedFills(), bulb = new PlacedFills();
            new CasitaRenderer().draw(house, pose.toBuilder().bulb(0, 0).thoughts(0, 0).build(), STYLE, WIDTH / 2, HEIGHT / 2, HOUSE);
            new IdeaBulb().draw(bulb, pose.bulb(), frame(pose), LIGHT);
            PlacedFills.Fill body = house.only(PlacedFills.Kind.OUTLINE);
            for (PlacedFills.Fill part : bulb.of(PlacedFills.Kind.SHADED)) {
                for (float x : new float[] {part.left, part.x(), part.right}) {
                    assert !body.covers(x, part.bottom) : "in the roof at " + ms;
                    nearest = Math.min(nearest, body.distanceTo(x, part.bottom));
                }
            }
        }
        assert nearest > 0.015 * HOUSE : "a gap to the roof even at the top of the hop: " + nearest / HOUSE;
    }

    static void theBulbLightsTheRoofBesideIt() {
        PlacedFills dark = new PlacedFills(), bright = new PlacedFills();
        new CasitaRenderer().draw(dark, Pose.NEUTRAL.toBuilder().bulb(1, 0.1f).build(), STYLE, 0, 0, 1);
        new CasitaRenderer().draw(bright, Pose.NEUTRAL.toBuilder().bulb(1, 0.5f).build(), STYLE, 0, 0, 1);
        assert warmthOnTheHouse(dark) == 0 : "none before it lights up";
        assert warmthOnTheHouse(bright) > 0.15f : "a warm light on the roof: " + warmthOnTheHouse(bright);
    }

    /** How strong the bulb's color lies on the house: a fill as large as the house, in the glow's color. */
    private static float warmthOnTheHouse(PlacedFills drawn) {
        for (PlacedFills.Fill fill : drawn.of(PlacedFills.Kind.SHADED)) if (fill.width() > 0.9f && fill.isIn(CasitaStyle.BULB_GLOW)) return fill.alpha();
        return 0;
    }

    /**
     * The thought bubbles are white comic bubbles inked in black, the same by day, by moonlight and without a soft light:
     * two round ones, each on its ink, and a large one with a cloud's scalloped edge, each fill drawn after its ink.
     */
    static void theBubblesAreInkedInAnyLight() {
        Pose thinking = Pose.NEUTRAL.toBuilder().thoughts(1, 0.25f).build();
        CasitaStyle style = CasitaStyle.of(0xFFE94F37);
        FigureFit fit = FigureFit.within(0, 0, 400, 400, FigureFit.FULL_SCREEN_PADDING);
        String ink = CasitaRendererTest.Recorder.hex(CasitaStyle.COMIC_INK), white = CasitaRendererTest.Recorder.hex(CasitaStyle.COMIC_FILL);
        List<String> inked = Arrays.asList("circle " + ink, "circle " + white, "circle " + ink, "circle " + white, "outline " + ink, "outline " + white);
        for (HouseLight light : new HouseLight[] {HouseLight.TOP_RIGHT, LightTintTest.moonlight(HourLight.NIGHT_EXPOSURE)}) {
            for (CasitaStyle each : new CasitaStyle[] {style, style.withSoftLight(true)}) {
                PlacedFills drawn = new PlacedFills();
                new CasitaRenderer().draw(drawn, thinking, each, fit, light);
                List<String> comic = new ArrayList<>();
                for (String call : drawn.calls) if (call.endsWith(" " + ink) || call.endsWith(" " + white)) comic.add(call);
                assert comic.equals(inked) : "white on black ink, in any light: " + comic;
                PlacedFills.Fill cloud = drawn.fills.stream().filter(f -> f.isIn(CasitaStyle.COMIC_FILL)).reduce((a, b) -> b).get();
                assert !cloud.isRound() : "the large one has a cloud's edge: " + cloud;
            }
        }
    }

    /** A burst of steam is a white puff with a scalloped edge on its black ink, whatever the light. */
    static void theSteamIsInkedInAnyLight() {
        PlacedFills burst = steam(1.2f / Idea.STEAM_PRESSES);
        assert burst.fills.size() == 2 : "one puff: " + burst.fills;
        PlacedFills.Fill ink = burst.fills.get(0), puff = burst.fills.get(1);
        assert ink.isIn(CasitaStyle.COMIC_INK) && puff.isIn(CasitaStyle.COMIC_FILL) : "white on black ink: " + burst.fills;
        assert ink.width() > puff.width() && !puff.isRound() : "inked all round, with a scalloped edge: " + burst.fills;
    }

    /**
     * As the large bubble clears into the bulb's glass, and as a burst of steam dissolves, the ink fades faster than the
     * white, so they go pale rather than grey over the glass and the sky.
     */
    static void theInkFadesBeforeTheWhite() {
        boolean cleared = false;
        for (int ms = LETS_GO; ms < AHA; ms += 10) {
            PlacedFills fills = new PlacedFills();
            Pose pose = poseAt(ms);
            new ThoughtBubbles().draw(fills, pose, frame(pose));
            if (fills.fills.isEmpty()) continue;
            float ink = 0, white = 0;
            for (PlacedFills.Fill fill : fills.of(PlacedFills.Kind.OUTLINE)) {
                if (fill.isIn(CasitaStyle.COMIC_INK)) ink = fill.alpha();
                if (fill.isIn(CasitaStyle.COMIC_FILL)) white = fill.alpha();
            }
            if (white > 0.2f && white < 0.8f) {
                assert ink < 0.6f * white : "the cloud's ink goes first, at " + ms + ": " + ink + " under " + white;
                cleared = true;
            }
        }
        assert cleared : "the cloud clears before the idea";
        PlacedFills dissolving = steam(1.5f / Idea.STEAM_PRESSES);
        PlacedFills.Fill ink = dissolving.fills.get(0), puff = dissolving.fills.get(1);
        assert puff.alpha() > 0.2f && puff.alpha() < 0.8f && ink.alpha() < 0.6f * puff.alpha() : "the puff's ink goes first: " + dissolving.fills;
    }
}
