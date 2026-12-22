// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Act;
import io.github.thomasschulze.casita.animation.ActStage;
import io.github.thomasschulze.casita.animation.Foot;
import io.github.thomasschulze.casita.animation.Legs;
import io.github.thomasschulze.casita.animation.Pose;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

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
        theGleamStaysOnTheShoe();
        theShoeGivesWhereItSteps();
        theSockIsPlainWhite();
        nothingJumpsWhileItMoonwalks();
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

    /** However the shoe bends, stands or turns, the leg's end at its ankle is well inside it, so the shoe hides it. */
    static void theAnkleStaysInsideTheShoe() {
        float[] ankle = new float[2];
        for (float lift = 0; lift <= 1; lift += 0.25f) {
            for (float tip : new float[] {0, 0.5f, 1}) {
                for (float facing : new float[] {-1, -0.5f, -0.1f, 0, 0.3f, 0.7f, 1}) {
                    for (float squash : new float[] {0, -0.1f}) {
                        Foot foot = Foot.of(0, lift, tip, squash);
                        new Shoe().ankle(foot, facing, 1, ankle);
                        float x = ankle[0] * SCALE, y = ankle[1] * SCALE;
                        PlacedFills.Fill shoe = outside(foot, facing);
                        assert shoe.covers(x, y) && shoe.distanceTo(x, y) > 0.4f * LegsRenderer.ANKLE / 2 * SCALE
                                : "the ankle inside the shoe at " + lift + ", " + tip + ", " + facing + ", " + squash + ": " + x + ", " + y + " in " + shoe;
                    }
                }
            }
        }
    }

    static void theShoeDarkensByNight() {
        PropLight moon = PropLight.of(STYLE.withSoftLight(true), LightTintTest.moonlight(HourLight.NIGHT_EXPOSURE));
        PlacedFills.Fill day = shoe(Foot.AT_REST, 1, LIGHT).fills.get(1), night = shoe(Foot.AT_REST, 1, moon).fills.get(1);
        assert Colors.luminance(night.from) < Colors.luminance(day.from) : "the leather's lit side by moonlight: " + night + " against " + day;
        assert shoe(Foot.AT_REST, 1, moon).fills.get(0).isIn(CasitaStyle.SHOE_RIM) : "the rim keeps its grey to show on the night sky";
    }

    /** A low loafer, its leather painted as a cloud's lobe is, lit toward the light, with one soft gleam on its toe and no shine. */
    static void theShoeIsASlimGlossyLoafer() {
        PlacedFills drawn = shoe(Foot.AT_REST, 1, LIGHT);
        assert drawn.fills.size() == 3 : "its sole and rim, its leather and a gleam: " + drawn.fills;
        PlacedFills.Fill outer = drawn.fills.get(0), upper = drawn.fills.get(1), gleam = drawn.only(PlacedFills.Kind.GLOW);
        assert outer.height() < 0.32f * Shoe.LENGTH * SCALE : "slim and low: " + outer.height() / (Shoe.LENGTH * SCALE) + " of its length";
        assert upper.kind == PlacedFills.Kind.SHADED && upper.from != upper.to && (upper.startX - upper.endX) * LIGHT.towardX() > 0 && upper.startY < upper.endY
                : "the leather lit toward the light: " + upper;
        assert gleam.x() > upper.x() && upper.covers(gleam.x(), gleam.y()) : "the gleam on the toe: " + gleam + " on " + upper;
        assert Colors.luminance(gleam.from) > Colors.luminance(upper.from) : "brighter than the lit leather";
    }

    /** However the shoe bends, stands or turns, its gleam lies on it: as a glow has no edge, it would light the sky beside the toe. */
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

    /** The sock is plain white up the shin, without folds, fading out only at its top. */
    static void theSockIsPlainWhite() {
        Pose pose = Pose.NEUTRAL.toBuilder().legs(Legs.of(1, 1, Foot.AT_REST, Foot.AT_REST)).build();
        CasitaRendererTest.Recorder recorder = new CasitaRendererTest.Recorder();
        new LegsRenderer().draw(recorder, pose.legs(), new BodyFrame(pose, 0, 0, 1), LIGHT);
        int white = LIGHT.lit(CasitaStyle.SOCK_COLOR);
        List<String[]> socks = new ArrayList<>();
        for (String call : recorder.calls) {
            String[] parts = call.split(" ");
            if (parts[0].equals("shaded") && color(parts[1]) == white) socks.add(parts);
        }
        assert socks.size() == 2 : "a sock on each leg: " + recorder.calls;
        for (String[] sock : socks) {
            for (int i = 1; i < sock.length - 1; i += 2) assert color(sock[i]) == white : "plain white, no folds: " + String.join(" ", sock);
            assert color(sock[sock.length - 1]) >>> 24 == 0 : "fading out at its top: " + String.join(" ", sock);
        }
    }

    private static int color(String hex) { return (int) Long.parseLong(hex, 16); }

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
