// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Accent;
import io.github.thomasschulze.casita.animation.ActStage;
import io.github.thomasschulze.casita.animation.Idea;
import io.github.thomasschulze.casita.animation.Pose;
import io.github.thomasschulze.casita.animation.Act;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;

/** What rises from the roof as the house thinks hard: the steam, the thought bubbles and the bulb they become. */
public final class IdeaTest {
    private static final CasitaStyle STYLE = CasitaStyle.of(CasitaRendererTest.BODY);
    private static final PropLight LIGHT = PropLight.of(STYLE, HouseLight.TOP_RIGHT);
    /** The house's color as the thought bubbles are handed it. */
    private static final int BUBBLE = CasitaRendererTest.BODY;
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
        theBulbShinesGentlyWithOneHalo();
        theColdGlassIsWhite();
        noSkyShowsBetweenTheBubbleAndTheGlass();
        theGlassSwellsUnderTheBubble();
        theCapWaitsForTheBubbleToGiveWay();
        theBubblesAreFlatDiscsInTheHousesColor();
        theSteamIsPaintedAsTheClouds();
        aLowSunGildsTheSteamAndTheCapButNotTheGlass();
        aLowSunGildsTheBubbles();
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
        new SteamPlume().draw(painter, pose.steam(), frame, LIGHT);
        new IdeaBulb().draw(painter, pose.bulb(), frame, LIGHT);
        new ThoughtBubbles().draw(painter, pose, frame, BUBBLE, LIGHT);
    }

    private static PlacedFills steam(float cycle) { return steam(cycle, LIGHT); }

    private static PlacedFills steam(float cycle, PropLight light) {
        PlacedFills fills = new PlacedFills();
        new SteamPlume().draw(fills, Accent.of(1, cycle), frame(Pose.NEUTRAL), light);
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
            assert now.fills.size() <= 4 : "two bursts at once at most, each a billow and its gleam: " + now.fills.size();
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
        int house = whole.fills.indexOf(whole.fills.stream().filter(f -> f.isIn(CasitaRendererTest.BODY)).findFirst().get());
        assert whole.fills.get(0).kind == PlacedFills.Kind.SHADED && house > 0 : "the house stands before it: " + whole.fills;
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

    /** Each thought bubble as x, y, how far its edge reaches from its middle and alpha, the smallest first. */
    private static List<float[]> bubbles(Pose pose) {
        PlacedFills fills = new PlacedFills();
        new ThoughtBubbles().draw(fills, pose, frame(pose), BUBBLE, LIGHT);
        List<float[]> bubbles = new ArrayList<>();
        for (PlacedFills.Fill disc : fills.fills) {
            if (disc.isIn(BUBBLE)) bubbles.add(new float[] {disc.x(), disc.y(), disc.farthest(disc.x(), disc.y()), disc.alpha()});
        }
        return bubbles;
    }

    private static double apart(float[] a, float[] b) { return Math.hypot(a[0] - b[0], a[1] - b[1]); }

    /** How strong the bulb's halo and its glass are {@code ms} into the act. */
    private static float[] halo(int ms) {
        PlacedFills fills = bulb(ms);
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
    private static float glassWidth(int ms) { return glass(bulb(ms)).get().width(); }

    /** The bulb drawn {@code ms} into the act. */
    private static PlacedFills bulb(int ms) {
        Pose pose = poseAt(ms);
        PlacedFills fills = new PlacedFills();
        new IdeaBulb().draw(fills, pose.bulb(), frame(pose), LIGHT);
        assert fills.depth == 0 : "every save is restored";
        return fills;
    }

    /** The bulb's glass among what was drawn: its white, cold glass. */
    private static Optional<PlacedFills.Fill> glass(PlacedFills drawn) {
        return drawn.of(PlacedFills.Kind.SHADED).stream().filter(f -> f.isIn(CasitaStyle.BULB_WHITE)).findFirst();
    }

    /**
     * Lit, the bulb shines gently: one soft halo a little beyond its glass, no rays and no bloom, breathing slowly with
     * the bulb, so it reads as a lit bulb and not as a second sun.
     */
    static void theBulbShinesGentlyWithOneHalo() {
        float least = Float.MAX_VALUE, most = 0, before = Float.NaN;
        for (int ms = AHA + 400; ms < AHA + 1450; ms += STEP) {
            PlacedFills drawn = bulb(ms);
            List<PlacedFills.Fill> halos = new ArrayList<>();
            for (PlacedFills.Fill glow : drawn.of(PlacedFills.Kind.GLOW)) {
                assert !glow.isIn(CasitaStyle.BULB_COLOR) : "no rays, at " + ms;
                if (glow.isIn(CasitaStyle.BULB_GLOW)) halos.add(glow);
            }
            assert halos.size() == 1 : "one halo, at " + ms + ": " + halos;
            float glass = glass(drawn).get().width();
            float reach = halos.get(0).width() / glass;
            assert reach > 1.6f && reach < 2 : "a little beyond the glass, at " + ms + ": " + reach;
            assert Float.isNaN(before) || Math.abs(reach - before) < 0.01f * reach : "it breathes slowly, at " + ms + ": " + before + " to " + reach;
            least = Math.min(least, reach);
            most = Math.max(most, reach);
            before = reach;
        }
        assert most > 1.03f * least : "and it does breathe: " + least + " to " + most;
    }

    /** Cold, the glass is white; lit, warm glass is laid over it. */
    static void theColdGlassIsWhite() {
        PlacedFills cold = bulb(AHA - 2 * STEP), warm = bulb(AHA + 500);
        assert cold.of(PlacedFills.Kind.SHADED).stream().anyMatch(f -> f.isIn(CasitaStyle.BULB_WHITE)) : "white glass: " + cold.fills;
        assert cold.fills.stream().noneMatch(f -> f.isIn(CasitaStyle.BULB_COLOR)) : "no warmth yet: " + cold.fills;
        int white = -1, lit = -1;
        for (int i = 0; i < warm.fills.size(); i++) {
            PlacedFills.Fill fill = warm.fills.get(i);
            if (fill.kind == PlacedFills.Kind.SHADED && fill.isIn(CasitaStyle.BULB_WHITE)) white = i;
            if (fill.kind == PlacedFills.Kind.SHADED && fill.isIn(CasitaStyle.BULB_COLOR) && (fill.to & 0xFFFFFF) == (CasitaStyle.BULB_AMBER & 0xFFFFFF)) lit = i;
        }
        assert white >= 0 && lit > white : "yellow to amber laid over the white glass: " + warm.fills;
    }

    /**
     * As the large bubble clears, the glass has already come in under it, as large as the bubble: between the two, the
     * sky never shows through, neither where the bubble is nor in a ring round the glass, which would flash grey for a
     * few frames.
     */
    static void noSkyShowsBetweenTheBubbleAndTheGlass() {
        boolean clearing = false;
        for (int ms = LETS_GO; ms <= AHA + 50; ms += STEP) {
            Pose pose = poseAt(ms);
            PlacedFills bubbles = new PlacedFills();
            new ThoughtBubbles().draw(bubbles, pose, frame(pose), BUBBLE, LIGHT);
            PlacedFills.Fill large = bubbles.fills.stream().filter(f -> f.isIn(BUBBLE)).reduce((a, b) -> b).orElse(null);
            Optional<PlacedFills.Fill> glass = glass(bulb(ms));
            float bubble = large == null ? 0 : large.alpha(), seen = glass.map(PlacedFills.Fill::alpha).orElse(0f);
            assert 1 - (1 - bubble) * (1 - seen) >= 0.97f : "the sky shows through at " + ms + ": the bubble " + bubble + ", the glass " + seen;
            // A tenth of the sky through the bubble would show; less does not.
            if (large == null || bubble > 0.9f) continue;
            PlacedFills.Fill under = glass.get();
            assert under.left <= large.left + 1 && under.right >= large.right - 1 && under.top <= large.top + 1
                    : "the glass as large as the clearing bubble at " + ms + ": " + under + " under " + large;
            clearing = true;
        }
        assert clearing : "the bubble clears to glass";
    }

    /**
     * While the thoughts gather, the glass coming in under the large bubble swells with it, smaller at first, so no white
     * shows past the bubble's edge as it bobs, and the glass's neck stays hidden behind it until the bubble clears.
     */
    static void theGlassSwellsUnderTheBubble() {
        boolean under = false;
        for (int ms = LETS_GO; ms < AHA; ms += STEP) {
            Pose pose = poseAt(ms);
            PlacedFills bubbles = new PlacedFills();
            new ThoughtBubbles().draw(bubbles, pose, frame(pose), BUBBLE, LIGHT);
            PlacedFills.Fill large = bubbles.fills.stream().filter(f -> f.isIn(BUBBLE)).reduce((a, b) -> b).orElse(null);
            PlacedFills.Fill glass = glass(bulb(ms)).orElse(null);
            if (large == null || glass == null || large.alpha() < 0.1f) continue;
            // Once the bubble clears, the glass's neck may run on below it, as the cap comes in.
            boolean whole = large.alpha() > 0.99f;
            assert glass.left >= large.left - 1 && glass.right <= large.right + 1 && glass.top >= large.top - 1 && (!whole || glass.bottom <= large.bottom + 1)
                    : "the glass inside the bubble at " + ms + ": " + glass + " in " + large;
            under = true;
        }
        assert under : "the glass comes in under the bubble";
    }

    /**
     * No cap hangs under a whole bubble: the bulb's cap comes in only as the large bubble starts to give way to the glass,
     * so a bubble turns into a bulb rather than growing a socket.
     */
    static void theCapWaitsForTheBubbleToGiveWay() {
        boolean whole = false;
        for (int ms = LETS_GO; ms <= AHA; ms += STEP) {
            Pose pose = poseAt(ms);
            PlacedFills bubbles = new PlacedFills();
            new ThoughtBubbles().draw(bubbles, pose, frame(pose), BUBBLE, LIGHT);
            float bubble = bubbles.fills.stream().filter(f -> f.isIn(BUBBLE)).reduce((a, b) -> b).map(PlacedFills.Fill::alpha).orElse(0f);
            PlacedFills drawn = bulb(ms);
            float cap = cap(drawn);
            if (bubble < 0.99f || !glass(drawn).isPresent()) continue;
            assert cap < 0.02f : "no cap under the whole bubble at " + ms + ": " + cap;
            whole = true;
        }
        assert whole : "the glass comes in under the whole bubble";
        assert cap(bulb(AHA)) > 0.95f : "the cap is there once the bulb lights up";
    }

    /** How strongly the bulb's cap shows among what was drawn. */
    private static float cap(PlacedFills drawn) {
        return drawn.of(PlacedFills.Kind.SHADED).stream().filter(f -> !f.isIn(CasitaStyle.BULB_WHITE) && !f.isIn(CasitaStyle.BULB_COLOR))
                .map(PlacedFills.Fill::alpha).reduce(0f, Math::max);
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
     * The thought bubbles are flat round discs in the house's color as its light tints it, as on the ESP32-S3-Box casita:
     * no ink, no shading, the large one round as the bulb's glass it swells into.
     */
    static void theBubblesAreFlatDiscsInTheHousesColor() {
        Pose thinking = Pose.NEUTRAL.toBuilder().thoughts(1, 0.25f).build();
        CasitaStyle style = CasitaStyle.of(0xFFE94F37);
        FigureFit fit = FigureFit.within(0, 0, 400, 400, FigureFit.FULL_SCREEN_PADDING);
        for (HouseLight light : new HouseLight[] {HouseLight.TOP_RIGHT, LightTintTest.moonlight(HourLight.NIGHT_EXPOSURE)}) {
            for (CasitaStyle each : new CasitaStyle[] {style, style.withSoftLight(true)}) {
                PlacedFills drawn = new PlacedFills();
                new CasitaRenderer().draw(drawn, thinking, each, fit, light);
                int house = PropLight.of(each, light).lit(each.bodyColor());
                List<PlacedFills.Fill> discs = drawn.of(PlacedFills.Kind.CIRCLE);
                assert discs.size() == 3 : "three discs: " + drawn.fills;
                for (PlacedFills.Fill disc : discs) assert disc.from == house && disc.isRound() : "flat, in the house's color " + CasitaRendererTest.Recorder.hex(house) + ": " + disc;
            }
        }
    }

    /**
     * A burst of steam is a small cloud billow, painted as the sky's clouds are: one blend lit toward the light, a gleam
     * inside it and no ink. It is nearly white in any light, but takes the light's tint.
     */
    static void theSteamIsPaintedAsTheClouds() {
        float cycle = 1.2f / Idea.STEAM_PRESSES;
        int byDay = 0;
        for (int side = -1; side <= 1; side += 2) {
            PlacedFills burst = steam(cycle, PropLight.of(STYLE.withSoftLight(true), HouseLight.toward(side, -1, 0xFFFFFFFF, 1, 1, 0xFF9DB4E0)));
            assert burst.fills.size() == 2 : "a billow and its gleam: " + burst.fills;
            PlacedFills.Fill billow = burst.only(PlacedFills.Kind.SHADED), gleam = burst.only(PlacedFills.Kind.GLOW);
            assert !billow.isRound() && billow.covers(gleam.x(), gleam.y()) : "a billow, its gleam on it: " + burst.fills;
            assert (billow.startX - billow.endX) * side > 0 && billow.startY < billow.endY : "lit toward the light from " + side + ": " + billow;
            assert Colors.luminance(billow.from) > 0.9f && Colors.luminance(billow.to) < Colors.luminance(billow.from) : "nearly white, a little shaded: " + billow;
            byDay = billow.from;
        }
        PlacedFills.Fill moonlit = steam(cycle, PropLight.of(STYLE.withSoftLight(true), LightTintTest.moonlight(HourLight.NIGHT_EXPOSURE))).only(PlacedFills.Kind.SHADED);
        assert Colors.luminance(moonlit.from) > 0.8f && moonlit.from != byDay : "nearly white by moonlight too, in its tint: " + moonlit;
    }

    /** A low sun's slight gold lies on the bubbles' side toward it, in the one fill each has anyway. */
    static void aLowSunGildsTheBubbles() {
        PropLight sunset = PropLight.of(STYLE.withSoftLight(true), LightTintTest.sunset(1));
        int house = sunset.lit(STYLE.bodyColor());
        Pose thinking = Pose.NEUTRAL.toBuilder().thoughts(1, 0.25f).build();
        PlacedFills bubbles = new PlacedFills();
        new ThoughtBubbles().draw(bubbles, thinking, frame(thinking), house, sunset);
        assert bubbles.fills.size() == 3 : "three discs: " + bubbles.fills;
        for (PlacedFills.Fill disc : bubbles.fills) {
            assert disc.kind == PlacedFills.Kind.SHADED && disc.isRound() : "round: " + disc;
            assert disc.from == sunset.gilded(house, 0) && disc.to == house && disc.from != house : "golden toward the sun, in the house's color away from it: " + disc;
            assert disc.startX > disc.endX && disc.startY < disc.endY : "from the top right: " + disc;
        }
    }

    /** The steam and the bulb's cap take a low sun's slight gold; the glass is a light itself. */
    static void aLowSunGildsTheSteamAndTheCapButNotTheGlass() {
        PropLight sunset = PropLight.of(STYLE.withSoftLight(true), LightTintTest.sunset(1));
        PlacedFills.Fill billow = steam(1.2f / Idea.STEAM_PRESSES, sunset).only(PlacedFills.Kind.SHADED);
        assert SkyGradientTest.red(billow.from) - SkyGradientTest.blue(billow.from) > 15 : "cream steam: " + billow;
        Pose lit = poseAt(AHA + 500);
        PlacedFills bulb = new PlacedFills();
        new IdeaBulb().draw(bulb, lit.bulb(), frame(lit), sunset);
        int cap = sunset.gilded(sunset.lit(CasitaStyle.BULB_CAP), 0);
        assert bulb.fills.stream().anyMatch(f -> f.isIn(cap)) && cap != sunset.lit(CasitaStyle.BULB_CAP) : "a gilded cap: " + bulb.fills;
        assert bulb.fills.stream().anyMatch(f -> f.isIn(CasitaStyle.BULB_WHITE)) && bulb.fills.stream().anyMatch(f -> f.isIn(CasitaStyle.BULB_COLOR)) : "the glass in its own light: " + bulb.fills;
    }
}
