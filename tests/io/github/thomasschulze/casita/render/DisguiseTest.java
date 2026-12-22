// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Disguise;
import io.github.thomasschulze.casita.animation.Pose;
import java.util.ArrayList;
import java.util.List;

/** The novelty disguise the house grows on its face: glasses, a nose, bushy eyebrows and a moustache. */
public final class DisguiseTest {
    private static final CasitaStyle STYLE = CasitaStyle.of(CasitaRendererTest.BODY);
    private static final PropLight FLAT = PropLight.of(STYLE, HouseLight.TOP_RIGHT);
    private static final Disguise WORN = Disguise.of(1, 0);

    public static void main(String[] args) {
        itsPartsArePaintedAsTheClouds();
        theLensesHideTheEyes();
        theLensesHideTheEyesOfABentHouse();
        theNoseHangsFromTheBridgeAboveTheMoustache();
        theWingsSitBehindTheNosesTip();
        theMoustacheHidesTheMouth();
        itStaysOnTheFace();
        theBrowsRiseAsTheyWaggle();
        itGrowsFromNothing();
        theNightDarkensIt();
        System.out.println("DisguiseTest passed");
    }

    private static Pose wearing(Disguise disguise) { return Pose.NEUTRAL.toBuilder().disguise(disguise).build(); }

    /** The whole house in {@code pose}, a house width of 1 with its middle at 0, 0, so the screen is in house widths. */
    private static PlacedFills house(Pose pose) {
        PlacedFills fills = new PlacedFills();
        new CasitaRenderer().draw(fills, pose, STYLE, 0, 0, 1);
        assert fills.depth == 0 : "every save is restored";
        return fills;
    }

    /** The disguise alone, on the body of a house in {@code pose}, in {@code light}. */
    private static PlacedFills disguise(Pose pose, PropLight light) {
        PlacedFills fills = new PlacedFills();
        BodyFrame frame = new BodyFrame(pose, 0, 0, 1);
        fills.save();
        frame.enter(fills);
        new DisguiseRenderer().draw(fills, pose, frame, light);
        fills.restore();
        assert fills.depth == 0 : "every save is restored";
        return fills;
    }

    private static List<PlacedFills.Fill> in(PlacedFills drawn, int color) {
        List<PlacedFills.Fill> found = new ArrayList<>();
        for (PlacedFills.Fill fill : drawn.fills) if (fill.isIn(color)) found.add(fill);
        return found;
    }

    private static int indexOf(PlacedFills drawn, PlacedFills.Fill fill) { return drawn.fills.indexOf(fill); }

    /**
     * Every part is one soft outline with one blend from its lit color to its shade, as a cloud's lobe is; the nose is
     * shaded across, the lenses mirror a landscape, and they and the nose's tip gleam.
     */
    static void itsPartsArePaintedAsTheClouds() {
        PropLight light = PropLight.of(STYLE.withSoftLight(true), HouseLight.TOP_RIGHT);
        PlacedFills drawn = disguise(wearing(WORN), light);
        List<PlacedFills.Fill> parts = drawn.of(PlacedFills.Kind.SHADED);
        assert parts.size() == 13 : "two eyebrows, the moustache, the nose and its two wings, two rims, the bridge, two temples and two lenses: " + parts;
        for (PlacedFills.Fill part : parts) assert part.from != part.to : "each part blends from its lit side to its shade: " + part;
        assert drawn.of(PlacedFills.Kind.GLOW).size() == 3 : "a gleam on each lens and on the nose's tip: " + drawn.fills;
        assert drawn.fills.size() == parts.size() + 3 : "nothing else, no outline or flat fill: " + drawn.fills;
    }

    static void theLensesHideTheEyes() { assertTheLensesHideTheEyes(wearing(WORN), "upright"); }

    /** The eyes ride the bend each on its own, the glasses with them. */
    static void theLensesHideTheEyesOfABentHouse() {
        assertTheLensesHideTheEyes(Pose.NEUTRAL.toBuilder().bend(15).tilt(4).scale(1 / 1.12f, 1.12f).disguise(WORN).build(), "bent and stretched");
        assertTheLensesHideTheEyes(Pose.NEUTRAL.toBuilder().bend(-15).scale(1 / 0.9f, 0.9f).disguise(WORN).build(), "bent the other way and squashed");
    }

    /** Each eye's edge lies under a lens drawn after it. */
    private static void assertTheLensesHideTheEyes(Pose pose, String what) {
        PlacedFills drawn = new EyesAsDiscs();
        new CasitaRenderer().draw(drawn, pose, STYLE, 0, 0, 1);
        List<PlacedFills.Fill> eyes = in(drawn, CasitaStyle.FEATURE_COLOR), lenses = in(drawn, CasitaStyle.DISGUISE_LENS);
        assert eyes.size() == 2 && lenses.size() == 2 : what + ": two open eyes and two lenses: " + drawn.fills;
        for (PlacedFills.Fill eye : eyes) {
            boolean hidden = false;
            for (PlacedFills.Fill lens : lenses) {
                boolean covers = indexOf(drawn, lens) > indexOf(drawn, eye);
                for (int step = 0; step < 16; step++) {
                    double around = Math.PI * step / 8;
                    covers &= lens.covers(eye.x() + eye.width() / 2 * (float) Math.cos(around), eye.y() + eye.height() / 2 * (float) Math.sin(around));
                }
                hidden |= covers;
            }
            assert hidden : what + ": the eye " + eye + " lies under a lens: " + lenses;
        }
    }

    /** Records each open eye, an oval as round as a disc, as a disc where the canvas puts it. */
    private static final class EyesAsDiscs extends PlacedFills {
        @Override public void fillOval(float left, float top, float right, float bottom, int argb) {
            fillCircle((left + right) / 2, (top + bottom) / 2, (right - left) / 2, argb);
        }
    }

    /** The nose hangs from the bridge, drawn over its root, long and down past the glasses, its tip on the moustache. */
    static void theNoseHangsFromTheBridgeAboveTheMoustache() {
        PlacedFills drawn = house(wearing(WORN));
        PlacedFills.Fill nose = nose(drawn);
        List<PlacedFills.Fill> lenses = in(drawn, CasitaStyle.DISGUISE_LENS), frames = in(drawn, CasitaStyle.DISGUISE_FRAME);
        PlacedFills.Fill moustache = moustache(drawn);
        assert Math.abs(nose.x()) < 0.005f : "the nose in the middle of the face: " + nose;
        assert nose.top < lenses.get(0).bottom && nose.height() > 1.8f * lenses.get(0).height() : "long, from between the lenses well down past them: " + nose;
        assert nose.width() > 0.1f && nose.width() < 0.7f * lenses.get(0).width() : "a column narrower than a lens: " + nose.width();
        for (PlacedFills.Fill frame : frames) assert indexOf(drawn, frame) > indexOf(drawn, nose) : "the bridge goes over the nose's root";
        assert indexOf(drawn, moustache) < indexOf(drawn, nose) && moustache.top > lenses.get(0).bottom && moustache.top < nose.bottom - 0.02f
                : "the moustache under the nose, its tip over the moustache's top: " + moustache;
        assert moustache.width() > 0.4f : "a bushy moustache: " + moustache.width();
    }

    /** The nose's wings stand out either side of its lower half, behind its tip, which reaches lowest. */
    static void theWingsSitBehindTheNosesTip() {
        PlacedFills drawn = house(wearing(WORN));
        PlacedFills.Fill nose = nose(drawn);
        List<PlacedFills.Fill> wings = in(drawn, CasitaStyle.DISGUISE_NOSE_WING);
        assert wings.size() == 2 : "two wings: " + wings;
        for (PlacedFills.Fill wing : wings) {
            assert indexOf(drawn, wing) < indexOf(drawn, nose) : "behind the nose: " + wing;
            assert wing.top > nose.y() - 0.05f && wing.bottom <= nose.bottom : "beside its lower half, the tip reaching lowest: " + wing + " by " + nose;
            assert wing.left < nose.left - 0.04f || wing.right > nose.right + 0.04f : "standing out to one side: " + wing;
        }
        assert wings.get(0).x() * wings.get(1).x() < 0 : "one on either side";
    }

    /** Once the disguise has grown over it, the moustache hides the mouth; while it is small, the mouth still shows. */
    static void theMoustacheHidesTheMouth() {
        CasitaRendererTest.Recorder worn = new CasitaRendererTest.Recorder(), small = new CasitaRendererTest.Recorder();
        new CasitaRenderer().draw(worn, wearing(WORN), STYLE, 0, 0, 1);
        new CasitaRenderer().draw(small, wearing(Disguise.of(0.3f, 0)), STYLE, 0, 0, 1);
        String smile = "strokeArc " + CasitaRendererTest.Recorder.hex(CasitaStyle.FEATURE_COLOR);
        assert worn.count(smile) == 0 : "no mouth under the moustache: " + worn.calls;
        assert small.count(smile) == 1 : "the smile while the disguise is small: " + small.calls;
    }

    /** The nose: shaded across, it starts from its shade, on the side away from the light. */
    private static PlacedFills.Fill nose(PlacedFills drawn) { return in(drawn, FLAT.shade(CasitaStyle.DISGUISE_NOSE)).get(0); }

    /** The lowest fill in the hair's color: the moustache, under the nose. */
    private static PlacedFills.Fill moustache(PlacedFills drawn) {
        PlacedFills.Fill lowest = null;
        for (PlacedFills.Fill hair : in(drawn, CasitaStyle.DISGUISE_HAIR)) if (lowest == null || hair.y() > lowest.y()) lowest = hair;
        return lowest;
    }

    /** Popped past its size, or with the eyebrows raised high, every part still lies on the house. */
    static void itStaysOnTheFace() {
        for (Disguise disguise : new Disguise[] {Disguise.of(1.1f, 0), Disguise.of(1, 1)}) {
            PlacedFills drawn = house(wearing(disguise));
            PlacedFills.Fill house = in(drawn, CasitaRendererTest.BODY).get(0);
            for (int color : new int[] {CasitaStyle.DISGUISE_FRAME, CasitaStyle.DISGUISE_LENS, FLAT.shade(CasitaStyle.DISGUISE_NOSE), CasitaStyle.DISGUISE_NOSE_WING, CasitaStyle.DISGUISE_HAIR}) {
                for (PlacedFills.Fill part : in(drawn, color)) assert part.liesWithin(house) : disguise + " on the house: " + part;
            }
        }
    }

    static void theBrowsRiseAsTheyWaggle() {
        List<PlacedFills.Fill> down = brows(Disguise.of(1, 0)), up = brows(Disguise.of(1, 1));
        assert down.size() == 2 && up.size() == 2 : "two eyebrows";
        for (int i = 0; i < 2; i++) {
            assert down.get(i).bottom > in(disguise(wearing(WORN), FLAT), CasitaStyle.DISGUISE_LENS).get(0).top - 0.02f : "at rest they sit on the rims: " + down.get(i);
            assert up.get(i).top < down.get(i).top - 0.035f : "raised well up: " + down.get(i) + " to " + up.get(i);
        }
    }

    /** The eyebrows: the fills in the hair's color above the eyes. */
    private static List<PlacedFills.Fill> brows(Disguise disguise) {
        List<PlacedFills.Fill> brows = new ArrayList<>();
        for (PlacedFills.Fill hair : in(disguise(wearing(disguise), FLAT), CasitaStyle.DISGUISE_HAIR)) if (hair.y() < CasitaGeometry.EYE_Y) brows.add(hair);
        return brows;
    }

    /** Half grown, it covers a quarter as much; gone, it draws nothing. */
    static void itGrowsFromNothing() {
        double whole = area(disguise(wearing(WORN), FLAT)), half = area(disguise(wearing(Disguise.of(0.5f, 0)), FLAT));
        assert Math.abs(half / whole - 0.25) < 0.02 : "grows as a whole: " + half / whole;
        assert disguise(wearing(Disguise.NONE), FLAT).fills.isEmpty() && disguise(wearing(Disguise.of(0.005f, 0)), FLAT).fills.isEmpty() : "nothing while it is gone";
        assert house(wearing(Disguise.NONE)).fills.size() == house(Pose.NEUTRAL).fills.size();
    }

    private static double area(PlacedFills drawn) {
        double sum = 0;
        for (PlacedFills.Fill fill : drawn.of(PlacedFills.Kind.SHADED)) sum += fill.area();
        return sum;
    }

    /** It stands in the scene's light: by moonlight its parts are darker than by day. */
    static void theNightDarkensIt() {
        CasitaStyle soft = STYLE.withSoftLight(true);
        PropLight day = PropLight.of(soft, HouseLight.TOP_RIGHT), night = PropLight.of(soft, LightTintTest.moonlight(HourLight.NIGHT_EXPOSURE));
        assert in(disguise(wearing(WORN), day), day.lit(CasitaStyle.DISGUISE_NOSE_WING)).size() == 2 : "the wings in their lit color";
        List<PlacedFills.Fill> byDay = disguise(wearing(WORN), day).of(PlacedFills.Kind.SHADED), byNight = disguise(wearing(WORN), night).of(PlacedFills.Kind.SHADED);
        for (int i = 0; i < byDay.size(); i++) {
            assert Colors.luminance(byNight.get(i).from) < Colors.luminance(byDay.get(i).from) : "darker by night: " + byDay.get(i) + " / " + byNight.get(i);
        }
    }
}
