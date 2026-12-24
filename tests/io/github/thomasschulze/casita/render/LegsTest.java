// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Act;
import io.github.thomasschulze.casita.animation.ActStage;
import io.github.thomasschulze.casita.animation.Foot;
import io.github.thomasschulze.casita.animation.Legs;
import io.github.thomasschulze.casita.animation.Pose;
import io.github.thomasschulze.casita.animation.ShowFrame;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Random;
import java.util.Set;

/** The legs the house dances on and their shoes: how a shoe bends, stands on its toes and turns, and that nothing jumps. */
public final class LegsTest {
    private static final CasitaStyle STYLE = CasitaStyle.of(CasitaRendererTest.BODY);
    private static final PropLight LIGHT = PropLight.of(STYLE, HouseLight.TOP_RIGHT);
    /** Pixels to a house width, and where the floor lies on the screen. */
    private static final float SCALE = 1000, FLOOR = CasitaGeometry.FLOOR_Y * SCALE;

    public static void main(String[] args) {
        theToesStayOnTheFloorAsTheHeelComesUp();
        onItsToesItStandsOnItsTip();
        theShoeTurnsWithoutAJump();
        theAnkleStaysInsideTheShoe();
        theShoeDarkensByNight();
        theShoeIsASlimGlossyLoafer();
        theSoleStaysBlackAsTheHeelComesUp();
        theVampFallsFromTheTongueToTheToe();
        theGleamStaysOnTheShoe();
        theShoeGivesWhereItSteps();
        theSockIsWhite();
        theTrousersEndAtAHem();
        aStripeRunsDownTheOuterSeam();
        theStripeStaysOutsideAsTheHouseTurns();
        theClothesStayBlackAndWhiteInAnyLight();
        aLowSunGildsTheSocksAndLeavesTheTrousersBlack();
        nothingJumpsWhileItMoonwalks();
        throughASpinTheFeetStayUnderTheHips();
        eachFrameHandsThePainterTheSameOutlines();
        System.out.println("LegsTest passed");
    }

    /** The shoe for {@code foot}, pointing {@code facing}, as its fills land on a screen {@link #SCALE} pixels to a house width. */
    private static PlacedFills shoe(Foot foot, float facing, PropLight light) {
        PlacedFills fills = new PlacedFills();
        fills.scale(SCALE, SCALE);
        new Shoe().draw(fills, foot, facing, 1, 1, light);
        assert fills.depth == 0 : "every save is restored";
        return fills;
    }

    /** The shoe's sole and rim, around all of it. */
    private static PlacedFills.Fill outside(Foot foot, float facing) { return shoe(foot, facing, LIGHT).fills.get(0); }

    static void theToesStayOnTheFloorAsTheHeelComesUp() {
        PlacedFills.Fill flat = outside(Foot.of(0, 0), 1);
        assert Math.abs(flat.bottom - FLOOR) < 0.5f : "a flat shoe stands on the floor: " + flat;
        float heelBefore = FLOOR;
        for (float lift = 0; lift <= 1.001f; lift += 0.05f) {
            PlacedFills.Fill shoe = outside(Foot.of(0, lift), 1);
            assert Math.abs(shoe.bottom - FLOOR) < 0.5f : "the toes stay on the floor at " + lift + ": " + shoe;
            assert Math.abs(shoe.right - flat.right) < 0.5f : "and the toe stays put at " + lift + ": " + shoe;
            float heel = shoe.lowestAt(shoe.left + 2);
            assert heel <= heelBefore + 0.5f : "the heel comes up at " + lift + ": " + heel;
            heelBefore = heel;
        }
        assert FLOOR - heelBefore > 0.25f * Shoe.LENGTH * SCALE : "all the way up, the heel is well off the floor: " + (FLOOR - heelBefore);
    }

    static void onItsToesItStandsOnItsTip() {
        PlacedFills.Fill flat = outside(Foot.of(0, 0), 1), up = outside(Foot.of(0, 1, 1), 1);
        assert up.bottom <= FLOOR + 0.5f && up.bottom > FLOOR - 3 : "on its tip, nothing below the floor: " + up;
        // Its rounded toe rolls over the tip a little as the shoe turns up.
        assert up.right <= flat.right + 0.06f * Shoe.LENGTH * SCALE : "it turns up about its tip: " + up + " from " + flat;
        assert up.top < flat.top - 0.4f * Shoe.LENGTH * SCALE : "the heel high up: " + up;
    }

    /** From pointing right through toe on to pointing left, flat or with its heels up as in a spin, the outline never jumps. */
    static void theShoeTurnsWithoutAJump() {
        for (float lift : new float[] {0, 0.8f}) {
            PlacedFills.Fill before = null;
            for (float facing = 1; facing >= -1.0001f; facing -= 0.005f) {
                PlacedFills.Fill now = outside(Foot.of(0, lift), facing);
                if (before != null) {
                    assert Math.abs(now.left - before.left) < 3 && Math.abs(now.right - before.right) < 3 && Math.abs(now.top - before.top) < 3
                            : "turning at " + facing + " with the heel " + lift + " up: " + before + " to " + now;
                }
                before = now;
            }
            PlacedFills.Fill right = outside(Foot.of(0, lift), 1e-4f), left = outside(Foot.of(0, lift), -1e-4f);
            assert Math.abs(right.left + left.right) < 0.5f && Math.abs(right.right + left.left) < 0.5f : "toe on it looks the same from either side: " + right + ", " + left;
        }
    }

    /**
     * The leg's end stays hidden in the shoe however it bends, stands or turns: its ankle, and the sock's two ends
     * farther inside the shoe's edge than the sock's grey rim reaches past them.
     */
    static void theAnkleStaysInsideTheShoe() {
        float[] ankle = new float[2], ends = new float[4];
        for (float lift = 0; lift <= 1; lift += 0.25f) {
            for (float tip : new float[] {0, 0.5f, 1}) {
                for (float facing : new float[] {-1, -0.5f, -0.1f, 0, 0.3f, 0.7f, 1}) {
                    for (float squash : new float[] {0, -0.1f}) {
                        Foot foot = Foot.of(0, lift, tip, squash);
                        Shoe shoe = new Shoe();
                        shoe.ankle(foot, facing, 1, ankle);
                        shoe.sockEnds(foot, facing, 1, ends);
                        PlacedFills.Fill drawn = outside(foot, facing);
                        String at = " at " + lift + ", " + tip + ", " + facing + ", " + squash + " in " + drawn;
                        assert drawn.covers(ankle[0] * SCALE, ankle[1] * SCALE) : "the ankle inside the shoe" + at;
                        for (int i = 0; i < 4; i += 2) {
                            float x = ends[i] * SCALE, y = ends[i + 1] * SCALE;
                            assert drawn.covers(x, y) && drawn.distanceTo(x, y) > 1.5f * LegsRenderer.RIM * SCALE
                                    : "the sock's end deeper in the shoe than its rim reaches: " + drawn.distanceTo(x, y) / SCALE + " at " + x + ", " + y + at;
                        }
                    }
                }
            }
        }
    }

    static void theShoeDarkensByNight() {
        PropLight moon = PropLight.of(STYLE.withSoftLight(true), LightTintTest.moonlight(HourLight.NIGHT_EXPOSURE));
        PlacedFills.Fill day = shoe(Foot.AT_REST, 1, LIGHT).fills.get(2), night = shoe(Foot.AT_REST, 1, moon).fills.get(2);
        assert Colors.luminance(night.from) < Colors.luminance(day.from) : "the leather's lit side by moonlight: " + night + " against " + day;
        assert shoe(Foot.AT_REST, 1, moon).fills.get(1).isIn(CasitaStyle.SHOE_RIM) : "the rim keeps its grey to show on the night sky";
    }

    /** A low loafer, its leather painted as a cloud's lobe is, lit toward the light, with one soft gleam on its toe and no shine. */
    static void theShoeIsASlimGlossyLoafer() {
        PlacedFills drawn = shoe(Foot.AT_REST, 1, LIGHT);
        assert drawn.fills.size() == 4 : "its sole, its rim, its leather and a gleam: " + drawn.fills;
        PlacedFills.Fill outer = drawn.fills.get(0), upper = drawn.fills.get(2), gleam = drawn.only(PlacedFills.Kind.GLOW);
        assert outer.height() < 0.36f * Shoe.LENGTH * SCALE : "a loafer, about a third as tall as long: " + outer.height() / (Shoe.LENGTH * SCALE) + " of its length";
        assert upper.kind == PlacedFills.Kind.SHADED && upper.from != upper.to && (upper.startX - upper.endX) * LIGHT.towardX() > 0 && upper.startY < upper.endY
                : "the leather lit toward the light: " + upper;
        assert gleam.x() > upper.x() && upper.covers(gleam.x(), gleam.y()) : "the gleam on the toe: " + gleam + " on " + upper;
        assert Colors.luminance(gleam.from) > Colors.luminance(upper.from) : "brighter than the lit leather";
    }

    /** However far the heel comes up, the sole and heel under the grey rim stay black, as they are standing flat. */
    static void theSoleStaysBlackAsTheHeelComesUp() {
        for (float lift = 0; lift <= 1; lift += 0.25f) {
            for (float tip : new float[] {0, 1}) {
                PlacedFills drawn = shoe(Foot.of(0, lift, tip), 1, LIGHT);
                PlacedFills.Fill outer = drawn.fills.get(0), rim = drawn.fills.get(1);
                String at = " at " + lift + ", " + tip + ": ";
                assert outer.kind == PlacedFills.Kind.OUTLINE && Colors.luminance(outer.from) < 0.15f : "the whole shoe black under its rim" + at + outer;
                assert rim.area() < 0.92f * outer.area() : "the rim leaves the sole and heel showing" + at + rim.area() / outer.area();
            }
        }
    }

    /**
     * However far the heel comes up and the shoe stands on its toes, the instep shows no notch: the vamp lies hardly
     * inside the line from the toe box to the tongue, as it does standing flat, rather than the tongue tipping over it.
     */
    static void theVampFallsFromTheTongueToTheToe() {
        for (float heel = 0; heel <= 1; heel += 0.125f) {
            for (float tip = 0; tip <= 1; tip += 0.25f) {
                float[] side = Shoe.sideCorners(heel, tip);
                float chordX = side[6] - side[2], chordY = side[7] - side[3], vampX = side[4] - side[2], vampY = side[5] - side[3];
                float inside = (vampX * chordY - vampY * chordX) / (float) Math.hypot(chordX, chordY);
                assert inside < 0.05f : "the vamp " + inside + " shoe lengths inside the instep at " + heel + ", " + tip;
            }
        }
    }

    /** However far the heel comes up and the shoe stands on its toes, its gleam lies on it: as a glow has no edge, it would light the sky beside the toe. */
    static void theGleamStaysOnTheShoe() {
        for (float lift = 0; lift <= 1; lift += 0.25f) {
            for (float tip : new float[] {0, 0.5f, 1}) {
                for (float facing : new float[] {-1, -0.5f, -0.1f, 0, 0.3f, 0.7f, 1}) {
                    PlacedFills drawn = shoe(Foot.of(0, lift, tip), facing, LIGHT);
                    PlacedFills.Fill outer = drawn.fills.get(0), gleam = drawn.only(PlacedFills.Kind.GLOW);
                    // Three quarters of the way out a glow has faded to a tenth.
                    for (int i = 0; i < 12; i++) {
                        double angle = Math.PI * i / 6;
                        float x = gleam.x() + 0.75f * gleam.width() / 2 * (float) Math.cos(angle), y = gleam.y() + 0.75f * gleam.height() / 2 * (float) Math.sin(angle);
                        assert outer.covers(x, y) : "the gleam on the shoe at " + lift + ", " + tip + ", " + facing + ": " + gleam + " on " + outer;
                    }
                }
            }
        }
    }

    /** Squashed, a shoe is flatter and wider by as much, so it keeps its area, and still stands on the floor. */
    static void theShoeGivesWhereItSteps() {
        PlacedFills.Fill firm = outside(Foot.of(0, 0, 0, 0), 1), given = outside(Foot.of(0, 0, 0, -0.1f), 1);
        assert Math.abs(given.area() / firm.area() - 1) < 0.01 : "it keeps its area: " + given.area() / firm.area();
        assert given.width() > 1.05f * firm.width() && given.top > firm.top + 3 : "flatter and wider: " + given + " from " + firm;
        assert Math.abs(given.bottom - FLOOR) < 0.5f : "still on the floor: " + given;
    }

    /** The legs standing on flat feet, pointing {@code facing}, as their fills land on a screen {@link #SCALE} pixels to a house width. */
    private static PlacedFills standing(float facing) { return standing(facing, Foot.of(Legs.hipX(-1, 1, 0), 0), Foot.of(Legs.hipX(1, 1, 0), 0), LIGHT); }

    /**
     * The legs hand the painter the same kept outlines on every frame, so a canvas makes each one's path once; only
     * the sock, which follows the shoe, comes as corners, filled as they lie.
     */
    static void eachFrameHandsThePainterTheSameOutlines() {
        final Set<Outline> first = Collections.newSetFromMap(new IdentityHashMap<Outline, Boolean>());
        final int[] polygons = new int[1];
        final boolean[] again = new boolean[1];
        CasitaRendererTest.Recorder painter = new CasitaRendererTest.Recorder() {
            @Override public void fillOutline(Outline outline, int argb) { check(outline); }
            @Override public void fillOutlineGradient(Outline outline, float fromX, float fromY, int fromArgb, float toX, float toY, int toArgb) { check(outline); }
            @Override public void fillRoundedPolygon(float[] points, float[] cornerCuts, int argb) { polygons[0]++; }
            @Override public void fillRoundedPolygonGradient(float[] points, float[] cornerCuts, float fromX, float fromY, int fromArgb, float toX, float toY, int toArgb) {
                polygons[0]++;
            }
            private void check(Outline outline) {
                if (again[0]) assert first.contains(outline) : "a new outline on the second frame";
                else first.add(outline);
            }
        };
        Pose pose = Pose.NEUTRAL.toBuilder().offset(0, -Legs.liftAt(1)).legs(Legs.of(1, 1, Foot.of(Legs.hipX(-1, 1, 0), 0.3f), Foot.of(Legs.hipX(1, 1, 0), 0))).build();
        LegsRenderer renderer = new LegsRenderer();
        renderer.draw(painter, pose.legs(), new BodyFrame(pose, 0, 0, 1), LIGHT);
        assert polygons[0] == 4 : "each sock and its rim as corners: " + polygons[0];
        again[0] = true;
        renderer.draw(painter, pose.legs(), new BodyFrame(pose, 0, 0, 1), LIGHT);
        assert polygons[0] == 8;
    }

    /** The legs on {@code left} and {@code right}, pointing {@code facing} in {@code light}, as their fills land on a screen {@link #SCALE} pixels to a house width. */
    private static PlacedFills standing(float facing, Foot left, Foot right, PropLight light) { return standing(facing, 0, left, right, light); }

    /** The same under a house turned by {@code turn} degrees. */
    private static PlacedFills standing(float facing, float turn, Foot left, Foot right, PropLight light) {
        Pose pose = Pose.NEUTRAL.toBuilder().offset(0, -Legs.liftAt(1)).turn(turn)
                .legs(Legs.of(1, facing, left, right)).build();
        PlacedFills fills = new PlacedFills();
        fills.scale(SCALE, SCALE);
        new LegsRenderer().draw(fills, pose.legs(), new BodyFrame(pose, 0, 0, 1), light);
        assert fills.depth == 0 : "every save is restored";
        return fills;
    }

    /** The fills of {@code kind} in {@code legs} whose colors lie between {@code material}'s shade {@code depth} deep and its lit color, left leg first. */
    private static List<PlacedFills.Fill> in(PlacedFills legs, PlacedFills.Kind kind, int material, float depth) {
        return in(legs, kind, LIGHT.neutralLit(material), LIGHT.neutralShade(material, depth));
    }

    /** The fills of {@code kind} in {@code legs} whose colors lie between {@code lit} and {@code shade}, left leg first. */
    private static List<PlacedFills.Fill> in(PlacedFills legs, PlacedFills.Kind kind, int lit, int shade) {
        List<PlacedFills.Fill> found = new ArrayList<>();
        for (PlacedFills.Fill fill : legs.of(kind)) if (between(fill.from, lit, shade) && between(fill.to, lit, shade)) found.add(fill);
        return found;
    }

    /** Whether each of {@code argb}'s channels lies between those of {@code a} and {@code b}. */
    private static boolean between(int argb, int a, int b) {
        for (int shift = 0; shift < 24; shift += 8) {
            int c = argb >> shift & 0xFF, x = a >> shift & 0xFF, y = b >> shift & 0xFF;
            if (c < Math.min(x, y) || c > Math.max(x, y)) return false;
        }
        return true;
    }

    /** The trousers of {@code legs}: shaded across from their sheen to their shade, left leg first. */
    private static List<PlacedFills.Fill> trousers(PlacedFills legs) {
        return in(legs, PlacedFills.Kind.SHADED, LIGHT.neutralLit(CasitaStyle.TROUSERS_SHEEN), LIGHT.neutralShade(CasitaStyle.TROUSERS));
    }

    /**
     * A white sock under each trouser leg, softly shaded across, reaching up under the hem and down into the shoe: toe on
     * a little narrower than the hem, from the side widening down to fill the shoe's opening, its back down into the heel
     * counter and its front forward to the tongue.
     */
    static void theSockIsWhite() {
        for (float facing : new float[] {1, -1, 0}) {
            PlacedFills legs = standing(facing);
            int white = LIGHT.neutralLit(CasitaStyle.SOCK_COLOR);
            List<PlacedFills.Fill> socks = in(legs, PlacedFills.Kind.SHADED, white, LIGHT.neutralShade(CasitaStyle.SOCK_COLOR, LegsRenderer.SOCK_SHADE)), trousers = trousers(legs);
            assert socks.size() == 2 && trousers.size() == 2 : "a white sock in each black trouser leg, facing " + facing + ": " + legs.calls;
            assert LegsRenderer.SOCK_SHADE < 0.25f : "white, its shade soft";
            for (int i = 0; i < 2; i++) {
                PlacedFills.Fill sock = socks.get(i), leg = trousers.get(i);
                String at = " facing " + facing + ": ";
                assert sock.from != sock.to : "shaded across" + at + sock;
                for (int argb : new int[] {sock.from, sock.to}) {
                    assert blueOverRed(argb) <= blueOverRed(white) + 2 : "no bluer in its shade than lit" + at + sock;
                }
                float hem = widthAt(leg, leg.bottom - 0.006f * SCALE);
                if (facing == 0) {
                    float under = widthAt(sock, leg.bottom + 0.006f * SCALE);
                    assert under < hem - 0.002f * SCALE && under > 0.75f * hem : "toe on, under the hem a little narrower than it" + at + under + " and " + hem;
                }
                assert sock.top < leg.bottom - 0.01f * SCALE : "the sock reaches up into the trousers" + at + sock + " in " + leg;
                assert legs.fills.indexOf(sock) < legs.fills.indexOf(leg) : "the trousers over the sock";
                assert sock.bottom > FLOOR - 0.06f * SCALE : "down into the shoe" + at + sock;
                if (facing != 0) {
                    float widest = 0;
                    for (float y = sock.top + 1; y < sock.bottom; y += 2) widest = Math.max(widest, widthAt(sock, y));
                    assert widest > 1.5f * hem : "from the side, widening down to fill the shoe's opening" + at + widest + " against the hem's " + hem;
                }
            }
        }
    }

    /**
     * Black trousers, white socks, a pale grey stripe and black shoes stay black, white and grey under the blue moon and
     * a warm light without a sheen, with soft light on: the light makes them brighter or darker, never colored.
     */
    static void theClothesStayBlackAndWhiteInAnyLight() {
        CasitaStyle soft = STYLE.withSoftLight(true);
        for (HouseLight light : new HouseLight[] {LightTintTest.moonlight(HourLight.NIGHT_EXPOSURE), LightTintTest.sunset(0)}) {
            PropLight lit = PropLight.of(soft, light);
            for (float facing : new float[] {1, 0.4f}) {
                PlacedFills legs = standing(facing, Foot.of(Legs.hipX(-1, 1, 0), 1, 1), Foot.of(Legs.hipX(1, 1, 0), 0), lit);
                for (PlacedFills.Fill fill : legs.fills) {
                    for (int argb : new int[] {fill.from, fill.to}) {
                        assert colorfulness(argb) <= 3 : "black, white and grey in any light, facing " + facing + ": " + fill;
                    }
                }
            }
        }
    }

    /**
     * A low sun's slight gold lies on the white socks' side toward it and fades across them; trousers and shoes stay
     * black, never brown.
     */
    static void aLowSunGildsTheSocksAndLeavesTheTrousersBlack() {
        PropLight sunset = PropLight.of(STYLE.withSoftLight(true), LightTintTest.sunset(1));
        PlacedFills legs = standing(1, Foot.of(Legs.hipX(-1, 1, 0), 0), Foot.of(Legs.hipX(1, 1, 0), 0), sunset);
        int socks = 0;
        for (PlacedFills.Fill fill : legs.of(PlacedFills.Kind.SHADED)) {
            if (Colors.luminance(fill.from) < 0.4f) {
                assert colorfulness(fill.from) <= 12 && colorfulness(fill.to) <= 12 : "black cloth and leather: " + fill;
                continue;
            }
            if (fill.isIn(CasitaStyle.SHOE_RIM)) continue;
            socks++;
            assert blueOverRed(fill.from) <= -12 && blueOverRed(fill.from) >= -45 : "a slight gold toward the sun: " + fill;
            assert blueOverRed(fill.to) > blueOverRed(fill.from) + 10 : "less of it on the far side: " + fill;
        }
        assert socks == 2 : "both socks: " + legs.fills;
    }

    /** How far apart {@code argb}'s brightest and darkest channels are: 0 for grey. */
    private static int colorfulness(int argb) {
        int red = argb >> 16 & 0xFF, green = argb >> 8 & 0xFF, blue = argb & 0xFF;
        return Math.max(red, Math.max(green, blue)) - Math.min(red, Math.min(green, blue));
    }

    /** How much more blue than red {@code argb} has. */
    private static int blueOverRed(int argb) { return (argb & 0xFF) - (argb >> 16 & 0xFF); }

    /** The trousers end at a hem, the sock's length up the shin from the ankle, wider there than at the hip. Seen toe on, the legs hang straight. */
    static void theTrousersEndAtAHem() {
        PlacedFills legs = standing(0);
        float ankle = FLOOR - Shoe.ankleHeight() * SCALE;
        for (PlacedFills.Fill leg : trousers(legs)) {
            assert Math.abs(ankle - leg.bottom - LegsRenderer.SOCK_LENGTH * SCALE) < 0.004f * SCALE
                    : "the hem the sock's length above the ankle: " + leg + " ankle at " + ankle;
            float hem = widthAt(leg, leg.bottom - 0.004f * SCALE), hip = widthAt(leg, leg.top + 0.02f * SCALE);
            assert hem > hip + 0.004f * SCALE : "wider at the hem than at the hip: " + hem + " and " + hip;
        }
    }

    /** How wide {@code fill} is across the screen at height {@code y}. */
    private static float widthAt(PlacedFills.Fill fill, float y) {
        float[] span = spanAt(fill, y);
        return span[1] - span[0];
    }

    /** Where the middle of {@code fill} lies across the screen at height {@code y}. */
    private static float middleAt(PlacedFills.Fill fill, float y) {
        float[] span = spanAt(fill, y);
        return (span[0] + span[1]) / 2;
    }

    /** From where to where {@code fill} reaches across the screen at height {@code y}. */
    private static float[] spanAt(PlacedFills.Fill fill, float y) {
        float left = Float.MAX_VALUE, right = -Float.MAX_VALUE;
        for (float x = fill.left - 1; x <= fill.right + 1; x += 0.05f) {
            if (fill.covers(x, y)) {
                left = Math.min(left, x);
                right = Math.max(right, x);
            }
        }
        return new float[] {left, right};
    }

    /** A pale stripe down each trouser leg's outer seam: down its middle seen from the side, toward its outer edge seen toe on. */
    static void aStripeRunsDownTheOuterSeam() {
        for (float facing : new float[] {1, 0, -1}) {
            PlacedFills legs = standing(facing);
            List<PlacedFills.Fill> trousers = trousers(legs), stripes = in(legs, PlacedFills.Kind.OUTLINE, CasitaStyle.TROUSER_STRIPE, 0.3f);
            assert stripes.size() == 2 : "a pale stripe on each leg, facing " + facing + ": " + legs.calls;
            for (int i = 0; i < 2; i++) {
                PlacedFills.Fill stripe = stripes.get(i), leg = trousers.get(i);
                float y = (leg.top + leg.bottom) / 2, across = widthAt(leg, y);
                assert widthAt(stripe, y) < 0.25f * across : "a thin stripe: " + stripe + " on " + leg;
                // The hem lies square across the slanting shin, so its outer corner hangs lower than the stripe's end.
                assert Math.abs(stripe.bottom - leg.bottom) < 0.006f * SCALE + LegsRenderer.HEM / 4 * SCALE && stripe.top < leg.top + 0.01f * SCALE : "from the hip to the hem: " + stripe + " on " + leg;
                assert legs.fills.indexOf(stripe) > legs.fills.indexOf(leg) : "on the trousers";
                float aside = (middleAt(stripe, y) - middleAt(leg, y)) / (across / 2), out = i == 0 ? -1 : 1;
                if (facing == 0) assert aside * out > 0.4f : "toward the outer edge, toe on: " + aside;
                else assert Math.abs(aside) < 0.15f : "down the middle, from the side: " + aside;
            }
        }
    }

    /** With the house's back to you its hips have changed sides, and each stripe with them, so it still runs down the outer edge. */
    static void theStripeStaysOutsideAsTheHouseTurns() {
        PlacedFills legs = standing(0, 180, Foot.of(Legs.hipX(-1, 1, 180), 0), Foot.of(Legs.hipX(1, 1, 180), 0), LIGHT);
        List<PlacedFills.Fill> trousers = trousers(legs), stripes = in(legs, PlacedFills.Kind.OUTLINE, CasitaStyle.TROUSER_STRIPE, 0.3f);
        assert trousers.size() == 2 && stripes.size() == 2 : legs.calls;
        for (int i = 0; i < 2; i++) {
            float y = (trousers.get(i).top + trousers.get(i).bottom) / 2, leg = middleAt(trousers.get(i), y);
            assert (middleAt(stripes.get(i), y) - leg) * leg > 0 : "away from the house's middle: " + stripes.get(i) + " on " + trousers.get(i);
        }
    }

    /** Through every spin the hips swing round with the house and the feet stay under them, but for the little the lean moves them. */
    static void throughASpinTheFeetStayUnderTheHips() {
        int turned = 0;
        float leastApart = 1, mostApart = -1;
        for (ShowFrame frame : new ActStage(Act.MOONWALK, new Random(3), 10).actFrames()) {
            Pose pose = frame.pose();
            if (pose.turn() == 0) continue;
            turned++;
            BodyFrame body = new BodyFrame(pose, 0, 0, 1);
            float left = body.sceneX(Legs.hipBodyX(-1), Legs.HIP_UP), right = body.sceneX(Legs.hipBodyX(1), Legs.HIP_UP);
            assert Math.abs(left - pose.legs().left().x()) < 0.02f && Math.abs(right - pose.legs().right().x()) < 0.02f
                    : "at " + pose.turn() + "°: " + left + ", " + right + " over " + pose.legs();
            leastApart = Math.min(leastApart, right - left);
            mostApart = Math.max(mostApart, right - left);
        }
        assert turned > 60 : "spins: " + turned;
        assert leastApart < -1.7f * Legs.HIP_X * 0.88f && mostApart > 1.7f * Legs.HIP_X * 0.88f : "they change sides and come back: " + leastApart + ", " + mostApart;
    }

    /** Through the whole moonwalk, its glides, spins and toe stand, no part of the legs or shoes jumps from one frame to the next. */
    static void nothingJumpsWhileItMoonwalks() {
        ActStage stage = new ActStage(Act.MOONWALK, new Random(3), 10);
        // In a spin the feet swing past each other at about 2.6 house widths a second: on a house this size, 8 pixels a frame.
        float width = 1280, height = 800, house = 320;
        LegsRenderer legs = new LegsRenderer();
        Marks.assertNothingJumps("the moonwalk's legs", (painter, seconds) -> {
            Pose pose = stage.frameInto(Math.round(1000 * seconds)).pose();
            if (pose.legs().showing()) {
                legs.draw(painter, pose.legs(), new BodyFrame(pose, width / 2, height / 2, house), LIGHT);
            }
        }, 0.4f, Act.MOONWALK.durationMillis() / 1000f - 0.5f, 9, width, height);
    }
}
