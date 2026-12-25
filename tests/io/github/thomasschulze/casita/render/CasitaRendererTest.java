// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.ActStage;
import io.github.thomasschulze.casita.animation.ActsShowing;
import io.github.thomasschulze.casita.animation.Accent;
import io.github.thomasschulze.casita.animation.CasitaAnimator;
import io.github.thomasschulze.casita.animation.Foot;
import io.github.thomasschulze.casita.animation.JumpTest;
import io.github.thomasschulze.casita.animation.Legs;
import io.github.thomasschulze.casita.animation.MouthDrive;
import io.github.thomasschulze.casita.animation.MouthShape;
import io.github.thomasschulze.casita.animation.Phase;
import io.github.thomasschulze.casita.animation.Pose;
import io.github.thomasschulze.casita.animation.PoseTest;
import io.github.thomasschulze.casita.animation.ShowFrame;
import io.github.thomasschulze.casita.animation.Act;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.stream.Collectors;

public final class CasitaRendererTest {
    /** Records what is drawn, by operation and color, and the first translation. */
    static class Recorder implements Painter {
        final List<String> calls = new ArrayList<>();
        float firstX = Float.NaN, firstY = Float.NaN;
        int depth;
        public void save() { depth++; }
        public void restore() { depth--; }
        public void translate(float dx, float dy) { if (Float.isNaN(firstX)) { firstX = dx; firstY = dy; } }
        public void rotate(float degrees) {}
        public void scale(float sx, float sy) {}
        public void fillOutline(Outline outline, int argb) { calls.add("outline " + hex(argb)); }
        public void fillOutlineGradient(Outline outline, float fromX, float fromY, int fromArgb, float toX, float toY, int toArgb) {
            calls.add("shaded " + hex(fromArgb) + " " + hex(toArgb));
        }
        /** Recorded as "shaded" and its colors, with each stop's share after the first and before the last: "shaded A 0.3 B C". */
        public void fillOutlineGradient(Outline outline, float fromX, float fromY, float toX, float toY, int[] argbs, float[] shares) {
            assert argbs.length >= 2 && argbs.length == shares.length && shares[0] == 0 && shares[shares.length - 1] == 1 : "stops from one end to the other";
            StringBuilder call = new StringBuilder("shaded");
            for (int i = 0; i < argbs.length; i++) {
                assert i == 0 || shares[i] > shares[i - 1] : "shares rise: " + shares[i];
                if (i > 0 && i < argbs.length - 1) call.append(' ').append(shares[i]);
                call.append(' ').append(hex(argbs[i]));
            }
            calls.add(call.toString());
        }
        public void fillShapes(float[] points, int corners, int count, boolean soft, int argb) { calls.add("shapes " + count + " " + hex(argb)); }
        public void fillCircle(float cx, float cy, float radius, int argb) { calls.add("circle " + hex(argb)); }
        public void fillOval(float left, float top, float right, float bottom, int argb) { calls.add("oval " + hex(argb)); }
        public void fillRoundRect(float left, float top, float right, float bottom, float radius, int argb) { calls.add("roundRect " + hex(argb)); }
        public void fillArc(float left, float top, float right, float bottom, float startDegrees, float sweepDegrees, int argb) { calls.add("arc " + hex(argb)); }
        public void strokeArc(float left, float top, float right, float bottom, float startDegrees, float sweepDegrees, float width, int argb) { calls.add("strokeArc " + hex(argb)); }
        public void strokeLine(float x1, float y1, float x2, float y2, float width, int argb) { calls.add("line " + hex(argb)); }
        public void fillVerticalGradient(float left, float top, float right, float bottom, int[] argbs, float[] shares) {
            assert argbs.length >= 2 && argbs.length == shares.length && shares[0] == 0 && shares[shares.length - 1] == 1 : "stops from the top to the bottom";
            StringBuilder call = new StringBuilder("gradient");
            for (int i = 0; i < argbs.length; i++) {
                assert i == 0 || shares[i] > shares[i - 1] : "shares rise: " + shares[i];
                call.append(' ').append(hex(argbs[i]));
            }
            calls.add(call.toString());
        }
        public void fillGlow(float cx, float cy, float radius, int argb) { calls.add("glow " + hex(argb)); }
        public void fillBall(float cx, float cy, float radius, float lightX, float lightY, int litArgb, int shadeArgb) {
            assert Math.hypot(lightX, lightY) < 1.001 : "a light's direction is at most 1 long: " + lightX + ", " + lightY;
            calls.add("ball " + hex(litArgb) + " " + hex(shadeArgb));
        }
        static String hex(int argb) { return String.format("%08X", argb); }
        /** The color a recorded call names in {@link #hex}. */
        static int color(String hex) { return (int) Long.parseLong(hex, 16); }
        long count(String prefix) { return calls.stream().filter(c -> c.startsWith(prefix)).count(); }
    }

    public static void main(String[] args) {
        drawsEachPart();
        drawsTheScreensaversExtras();
        theNotesAreFlatInTheHousesColor();
        theNotesKeepClearOfTheHouse();
        theHeartsAreSolidRedMostOfTheirWay();
        aLowSunGildsEveryAccentButNotTheFace();
        drawsTheWeathersMoods();
        theRoundMouthIsARingThatGrows();
        drawsAmazementStrainAndIdeas();
        everyAccentStaysInsideTheFigure();
        actsThatLeaveTheFloorStayInsideTheFigure();
        theRisingRoofIsNotCutOffOnAnyScreen();
        bendingActsStayWhereTheyFit();
        gesturesBendOnlyWhereTheyFit();
        drawsTheLegs();
        bodyFramePlacesPointsWhereItDrawsThem();
        theFaceRidesTheBend();
        lashesAreThreeStrokesPerEyeAndOnlyThereWhenGrown();
        theLashesTurnWithTheirLid();
        theLashesNeverJumpAsTheLidFalls();
        theLashesStayOnTheHouseClearOfTheMouth();
        browsAreTwoArcsAndOnlyThereWhenGrown();
        theBrowsStayOnTheHouseAboveTheEyes();
        raisedBrowsSitHigherTheirInnerEndsMost();
        theBrowsRideTheBend();
        theBrowsNeverJumpAsTheyGrowOrRise();
        theThoughtsStayClearOfTheBentRoof();
        fitsTheFigureInsideThePadding();
        tracesTheHouseOutline();
        aFlatHouseIsFilledOnceAndALitOneIsShaded();
        theLightTintsTheLegsButNotTheFace();
        mixesColors();
        System.out.println("CasitaRendererTest passed");
    }

    /**
     * By moonlight the legs darken as the body does, without its blue (LegsTest.theClothesStayBlackAndWhiteInAnyLight);
     * the face stays its own white. Without a soft light
     * every color is the style's own. The thought bubbles take the body's tinted color (IdeaTest.theBubblesAreFlatDiscsInTheHousesColor).
     */
    static void theLightTintsTheLegsButNotTheFace() {
        HouseLight moon = LightTintTest.moonlight(HourLight.NIGHT_EXPOSURE);
        Pose pose = Pose.NEUTRAL.toBuilder().legs(Legs.of(1, 1, Foot.AT_REST, Foot.AT_REST)).build();
        FigureFit fit = FigureFit.within(0, 0, 400, 400, FigureFit.FULL_SCREEN_PADDING);
        CasitaStyle style = CasitaStyle.of(0xFFE94F37);
        Recorder lit = new Recorder(), flat = new Recorder();
        new CasitaRenderer().draw(lit, pose, style.withSoftLight(true), fit, moon);
        new CasitaRenderer().draw(flat, pose, style, fit, moon);
        assert shadedLegs(lit, PropLight.of(style.withSoftLight(true), moon)) == 2 : "legs darkened by the moon: " + lit.calls;
        assert lit.count("oval " + Recorder.hex(CasitaStyle.FEATURE_COLOR)) == 2 : "the eyes keep their white: " + lit.calls;
        assert shadedLegs(flat, PropLight.of(style, moon)) == 2 : "flat: " + flat.calls;
    }

    /** How many legs {@code recorder} drew in black trousers, shaded across between their sheen and their shade in {@code light}. */
    static long shadedLegs(Recorder recorder, PropLight light) {
        Set<String> shades = trouserShades(light);
        return recorder.calls.stream().filter(c -> isTrousers(c, shades)).count();
    }

    /** The colors the trousers take across in {@code light}, from their shade to their sheen. */
    static Set<String> trouserShades(PropLight light) {
        Set<String> shades = new HashSet<>();
        int lit = light.neutralLit(CasitaStyle.TROUSERS_SHEEN), shade = light.neutralShade(CasitaStyle.TROUSERS), steps = 2 * LegsRenderer.LIGHT_STEPS;
        for (int step = 0; step <= steps; step++) {
            shades.add(Recorder.hex(Colors.mix(shade, lit, step / (float) steps)));
        }
        return shades;
    }

    /** {@code call} with each of its colors made fully opaque, so a fill that fades can be matched by its colors. */
    static String fullyOpaque(String call) {
        String[] parts = call.split(" ");
        for (int i = 1; i < parts.length; i++) if (parts[i].length() == 8) parts[i] = "FF" + parts[i].substring(2);
        return String.join(" ", parts);
    }

    /** Whether {@code call} fills a trouser leg, shaded across between two of {@code shades}. */
    static boolean isTrousers(String call, Set<String> shades) {
        String[] parts = call.split(" ");
        return parts.length == 3 && parts[0].equals("shaded") && shades.contains(parts[1]) && shades.contains(parts[2]) && !parts[1].equals(parts[2]);
    }

    /** Without a soft light the body is one fill, as it always was; with one, it is one shaded fill in the light's tint. */
    static void aFlatHouseIsFilledOnceAndALitOneIsShaded() {
        CasitaStyle flat = CasitaStyle.of(0xFF112233);
        FigureFit fit = FigureFit.within(0, 0, 400, 400, FigureFit.FULL_SCREEN_PADDING);
        HouseLight light = HouseLight.toward(1, -1, 0xFFFFEEDD, 0.5f, 1, 0xFFFFFFFF);
        Recorder recorder = new Recorder();
        new CasitaRenderer().draw(recorder, Pose.NEUTRAL, flat, fit, light);
        assert recorder.calls.get(0).equals("outline FF112233") && !recorder.calls.get(1).startsWith("outline") : "the flat look is untouched";
        recorder = new Recorder();
        new CasitaRenderer().draw(recorder, Pose.NEUTRAL, flat.withSoftLight(true), fit, light);
        int lit = LightTint.lit(0xFF112233, light);
        assert recorder.calls.get(0).equals("shaded " + Recorder.hex(Shading.nearColor(lit, light)) + " "
                + Recorder.hex(Shading.farColor(lit, light))) : "the shaded body first, tinted by the light: " + recorder.calls.get(0);
        assert !recorder.calls.get(1).startsWith("outline") : "and no rim over it: " + recorder.calls.get(1);
        assert !flat.withSoftLight(true).withSoftLight(false).hasSoftLight() && flat.withSoftLight(false) == flat;
    }

    static void drawsEachPart() {
        CasitaRenderer renderer = new CasitaRenderer();
        CasitaStyle style = CasitaStyle.of(0xFF112233);

        Recorder neutral = new Recorder();
        renderer.draw(neutral, Pose.NEUTRAL, style, 100, 100, 50);
        assert neutral.depth == 0 : "every save is restored";
        assert neutral.calls.get(0).equals("outline FF112233") : neutral.calls;
        assert neutral.count("oval") == 2 && neutral.count("strokeArc") == 1 : neutral.calls;

        Recorder thinking = new Recorder();
        renderer.draw(thinking, Pose.NEUTRAL.toBuilder().mouth(MouthShape.HMM).thoughts(1, 0).build(), style, 0, 0, 10);
        assert thinking.count("circle") == 3 && inColor(thinking, "circle", 0xFF112233) == 3 && thinking.count("roundRect") == 2 && thinking.count("arc") == 1
                : "three bubbles in the house's color; line, bump and its foot: " + thinking.calls;

        Recorder asleep = new Recorder();
        renderer.draw(asleep, Pose.NEUTRAL.toBuilder().sleepiness(1).eyeOpenness(0).snore(1, 0.4f).build(), style, 0, 0, 10);
        assert asleep.calls.get(0).equals("outline " + Recorder.hex(CasitaStyle.SLEEPING_BODY_COLOR));
        assert asleep.count("roundRect") == 2 : "closed eyes are lines";
        assert inColor(asleep, "outline", CasitaStyle.SLEEPING_BODY_COLOR) == 1 + 3 && asleep.count("line") == 0 : "the body and three z's, each one shape in its grey: " + asleep.calls;

        Recorder listening = new Recorder();
        renderer.draw(listening, Pose.NEUTRAL.toBuilder().soundWaves(Accent.of(1, 0.2f), 0.5f).build(), style, 0, 0, 10);
        assert listening.count("strokeArc") == 1 + 6 : "three ripples on each side";
    }

    static void drawsTheScreensaversExtras() {
        CasitaRenderer renderer = new CasitaRenderer();
        CasitaStyle style = CasitaStyle.of(0xFF112233);

        Recorder winking = new Recorder();
        renderer.draw(winking, Pose.NEUTRAL.toBuilder().wink(1).build(), style, 0, 0, 10);
        assert winking.count("oval") == 1 && winking.count("roundRect") == 1 : "one eye open, one shut: " + winking.calls;

        Recorder music = new Recorder();
        renderer.draw(music, Pose.NEUTRAL.toBuilder().notes(1, 0.3f).build(), style, 0, 0, 10);
        assert inColor(music, "outline", 0xFF112233) == 1 + 3 && music.count("outline") == 1 + 3 : "the body and three notes, each one shape in its color: " + music.calls;
        assert music.count("oval") == 2 && music.count("line") == 0 : "no head, stem or flag drawn apart: " + music.calls;

        Recorder love = new Recorder();
        renderer.draw(love, Pose.NEUTRAL.toBuilder().hearts(1, 0.3f).build(), style, 0, 0, 10);
        assert inColor(love, "outline", CasitaStyle.HEART_COLOR) == 3 && love.count("outline") == 1 + 3 : "the body and three hearts, each one red shape without ink: " + love.calls;
        assert love.depth == 0;
    }

    /**
     * Flat, in the house's color as its light tints it, like the z's and the thoughts, so they show on the day and the
     * night sky alike: they come in and go fast, solid most of their way.
     */
    static void theNotesAreFlatInTheHousesColor() {
        HouseLight moon = LightTintTest.moonlight(HourLight.NIGHT_EXPOSURE);
        CasitaStyle style = CasitaStyle.of(0xFFE94F37).withSoftLight(true);
        String tinted = Recorder.hex(PropLight.of(style, moon).lit(0xFFE94F37)).substring(2);
        assert !tinted.equals("E94F37") : "the moon tints the house's color";
        FigureFit fit = FigureFit.within(0, 0, 400, 400, FigureFit.FULL_SCREEN_PADDING);
        int seen = 0, solid = 0;
        for (float cycle = 0; cycle < 1; cycle += 0.01f) {
            Recorder music = new Recorder();
            new CasitaRenderer().draw(music, Pose.NEUTRAL.toBuilder().notes(1, cycle).build(), style, fit, moon);
            int notes = 0;
            for (String call : music.calls) {
                if (!call.startsWith("outline ") || !call.endsWith(tinted)) continue;
                notes++;
                if (call.startsWith("outline FF")) solid++;
            }
            assert notes <= 3 : "three notes at the most: " + music.calls;
            seen += notes;
        }
        assert seen > 100 && solid > seen / 2 : "solid through most of their way: " + solid + " of " + seen;
    }

    /** How far a music note seen at least half keeps from the house, in the body's house widths, through every dance. */
    static final float NOTES_CLEAR_OF_THE_HOUSE = 0.04f;

    /**
     * In the house's color a note over the body would merge into it, so through every frame of the acts with music notes,
     * bending, leaning, swaying and turning, a note seen at least half keeps {@link #NOTES_CLEAR_OF_THE_HOUSE} from the
     * house. The gap is measured in the body's own lengths.
     */
    static void theNotesKeepClearOfTheHouse() {
        int notes = 0;
        for (Act act : ActsShowing.notes()) {
            for (ShowFrame frame : new ActStage(act, new Random(4), 16).actFrames()) {
                NotesAndBody extent = new NotesAndBody(frame.pose().turn() != 0 || frame.pose().twist() != 0);
                // Its legs stand under it, clear of the notes.
                new CasitaRenderer().draw(extent, frame.pose().toBuilder().legs(Legs.NONE).build(), CasitaStyle.of(BODY), 0, 0, 1);
                for (float[] note : extent.notes) {
                    notes++;
                    for (int i = 0; i < note.length; i += 2) {
                        float gap = Float.MAX_VALUE;
                        for (float[] part : extent.body) gap = Math.min(gap, gap(part, note[i], note[i + 1]));
                        assert gap >= NOTES_CLEAR_OF_THE_HOUSE : act + " at " + frame.seconds() + " s: a note " + gap + " from the house";
                    }
                }
            }
        }
        assert notes > 1000 : "the dances show notes: " + notes;
    }

    /** The body's outline, or each part of a turned house, and the music notes seen at least half, in the body's own lengths. */
    private static final class NotesAndBody extends Extent {
        final List<float[]> notes = new ArrayList<>();
        final List<float[]> body = new ArrayList<>();
        private final boolean turned;
        private java.awt.geom.AffineTransform screenToBody;

        NotesAndBody(boolean turned) { this.turned = turned; }

        @Override public void fillOutline(Outline outline, int argb) {
            if (outline == AccentRenderer.NOTE && argb >>> 24 >= 0x80) {
                float[] points = outline.points(6, Float.MAX_VALUE);
                java.awt.geom.AffineTransform noteToBody = new java.awt.geom.AffineTransform(screenToBody);
                noteToBody.concatenate(canvas.toScreen());
                noteToBody.transform(points, 0, points, 0, points.length / 2);
                notes.add(points);
            } else if (outline != AccentRenderer.NOTE && (turned || argb == BODY && body.isEmpty())) {
                body.add(outline.points(6, Float.MAX_VALUE));
                try {
                    screenToBody = canvas.toScreen().createInverse();
                } catch (java.awt.geom.NoninvertibleTransformException e) {
                    throw new AssertionError(e);
                }
            }
        }
    }

    /** How far the point {@code x}, {@code y} lies outside the closed polygon {@code points}, negative inside it. */
    static float gap(float[] points, float x, float y) {
        float nearest = Float.MAX_VALUE;
        for (int i = 0, count = points.length / 2, j = count - 1; i < count; j = i++) {
            float ax = points[2 * j], ay = points[2 * j + 1], dx = points[2 * i] - ax, dy = points[2 * i + 1] - ay;
            float length = dx * dx + dy * dy;
            float along = length == 0 ? 0 : Math.max(0, Math.min(1, ((x - ax) * dx + (y - ay) * dy) / length));
            nearest = Math.min(nearest, (float) Math.hypot(ax + along * dx - x, ay + along * dy - y));
        }
        return PixelGrid.inside(points, x, y) ? -nearest : nearest;
    }

    /** Plain red hearts, without ink: they come in and go fast, solid red most of their way. */
    static void theHeartsAreSolidRedMostOfTheirWay() {
        String heartColor = Recorder.hex(CasitaStyle.HEART_COLOR).substring(2);
        int seen = 0, solid = 0;
        for (float cycle = 0; cycle < 1; cycle += 0.01f) {
            Recorder love = new Recorder();
            new CasitaRenderer().draw(love, Pose.NEUTRAL.toBuilder().hearts(1, cycle).build(), CasitaStyle.of(0xFF112233), 0, 0, 10);
            for (String call : love.calls) {
                if (!call.startsWith("outline ") || !call.endsWith(heartColor)) continue;
                seen++;
                if (call.startsWith("outline FF")) solid++;
            }
        }
        assert solid > seen / 2 : "solid red through most of its way: " + solid + " of " + seen;
    }

    /**
     * Under a low sun each accent takes its slight gold: the hearts on their side toward it, all others, small or thin, as
     * a whole. The face keeps its white and the house its own sheen.
     */
    static void aLowSunGildsEveryAccentButNotTheFace() {
        CasitaStyle style = CasitaStyle.of(CasitaStyle.DEFAULT_BODY_COLOR).withSoftLight(true);
        HouseLight sunset = LightTintTest.sunset(1);
        PropLight light = PropLight.of(style, sunset);
        FigureFit fit = FigureFit.within(0, 0, 400, 400, FigureFit.FULL_SCREEN_PADDING);
        int gold = light.gildedWhole(light.lit(style.bodyColor())), drop = light.gildedWhole(CasitaStyle.TEAR_COLOR), glint = light.gildedWhole(CasitaStyle.SPARKLE_COLOR);
        assert gold != light.lit(style.bodyColor()) && drop != CasitaStyle.TEAR_COLOR && glint != CasitaStyle.SPARKLE_COLOR;
        Recorder bare = new Recorder(), all = new Recorder();
        new CasitaRenderer().draw(bare, Pose.NEUTRAL, style, fit, sunset);
        new CasitaRenderer().draw(all, Pose.NEUTRAL.toBuilder().notes(1, 0.3f).soundWaves(Accent.of(1, 0.3f), 1).tear(1, 0.6f).sweat(1, 0.55f).sparkles(1, 0.4f).hearts(1, 0.3f).build(), style, fit, sunset);
        assert inColor(all, "outline", gold) == 3 && inColor(all, "strokeArc", gold) == 6 : "three notes and six waves: " + all.calls;
        assert inColor(all, "outline", drop) == 2 && inColor(all, "outline", glint) > 0 : "the tear, the sweat and the glints: " + all.calls;
        String golden = Recorder.hex(light.gilded(CasitaStyle.HEART_COLOR, 0)).substring(2), red = Recorder.hex(CasitaStyle.HEART_COLOR).substring(2);
        assert !golden.equals(red) && all.calls.stream().filter(c -> c.startsWith("shaded ") && c.startsWith(golden, 9) && c.endsWith(red)).count() == 3 : "three hearts from gold to red: " + all.calls;
        List<String> house = new ArrayList<>(all.calls);
        house.retainAll(bare.calls);
        assert house.equals(bare.calls) : "house and face as without them: " + house + " against " + bare.calls;
        for (String call : bare.calls) assert call.startsWith("shaded ") || call.endsWith(Recorder.hex(CasitaStyle.FEATURE_COLOR)) : "the face in its white: " + call;
    }

    static void drawsTheWeathersMoods() {
        CasitaRenderer renderer = new CasitaRenderer();
        CasitaStyle style = CasitaStyle.of(0xFF112233);
        String feature = Recorder.hex(CasitaStyle.FEATURE_COLOR);

        Recorder sad = new Recorder();
        renderer.draw(sad, Pose.NEUTRAL.toBuilder().mouth(MouthShape.FROWN).tear(1, 0.5f).build(), style, 0, 0, 10);
        assert sad.count("strokeArc " + feature) == 1 && sad.count("oval") == 2 : "a frown under round eyes: " + sad.calls;
        assert sad.count("outline " + Recorder.hex(CasitaStyle.TEAR_COLOR)) == 1 : "a tear: " + sad.calls;
        Recorder gone = new Recorder();
        renderer.draw(gone, Pose.NEUTRAL.toBuilder().tear(1, 1).build(), style, 0, 0, 10);
        assert gone.count("outline") == 1 : "a tear that has run down is gone";

        Recorder happy = new Recorder();
        renderer.draw(happy, Pose.NEUTRAL.toBuilder().eyeSmile(1).build(), style, 0, 0, 10);
        assert happy.count("oval") == 0 && happy.count("strokeArc " + feature) == 3 : "two happy arcs and the smile: " + happy.calls;
        Recorder blinking = new Recorder();
        renderer.draw(blinking, Pose.NEUTRAL.toBuilder().eyeSmile(1).eyeOpenness(0).build(), style, 0, 0, 10);
        assert blinking.count("roundRect") == 2 : "it still blinks";
        Recorder starting = new Recorder();
        renderer.draw(starting, Pose.NEUTRAL.toBuilder().eyeSmile(0.3f).build(), style, 0, 0, 10);
        assert starting.count("oval") == 2 : "round eyes until the smile is half in";
    }

    /** The "O" is a whole ring in the face's color, below the eyes, and it grows as it opens. */
    static void theRoundMouthIsARingThatGrows() {
        float[] small = roundMouth(0), big = roundMouth(1);
        assert small[0] == 360 && big[0] == 360 : "a whole ring: " + small[0] + ", " + big[0];
        assert big[1] > 1.8f * small[1] : "it grows as it opens: " + small[1] + " to " + big[1];
        float eyesBottom = CasitaGeometry.EYE_Y + CasitaGeometry.EYE_RADIUS * 1.2f;
        assert big[2] - big[1] - CasitaGeometry.STROKE / 2 > eyesBottom : "below even wide eyes: " + (big[2] - big[1]);
    }

    /** The sweep, radius and middle's height of the round mouth's ring at {@code openness}, in house widths. */
    private static float[] roundMouth(float openness) {
        float[] ring = new float[3];
        Recorder recorder = new Recorder() {
            @Override public void strokeArc(float left, float top, float right, float bottom, float start, float sweep, float width, int argb) {
                super.strokeArc(left, top, right, bottom, start, sweep, width, argb);
                assert argb == CasitaStyle.FEATURE_COLOR && width == CasitaGeometry.STROKE && near(right - left, bottom - top) : "a round ring in the face's line";
                ring[0] = sweep;
                ring[1] = (right - left) / 2;
                ring[2] = (top + bottom) / 2;
            }
        };
        new CasitaRenderer().draw(recorder, Pose.NEUTRAL.toBuilder().mouth(MouthShape.ROUND).mouthOpenness(openness).build(),
                CasitaStyle.of(0xFF112233), 0, 0, 1);
        assert recorder.count("strokeArc") == 1 && recorder.count("oval") == 2 : "two eyes and a ring: " + recorder.calls;
        return ring;
    }

    /** How many calls of {@code operation} drew in {@code color}, whatever its opacity. */
    static long inColor(Recorder recorder, String operation, int color) {
        String rgb = Recorder.hex(color).substring(2);
        return recorder.calls.stream().filter(c -> c.startsWith(operation + " ") && c.endsWith(rgb)).count();
    }

    static void drawsAmazementStrainAndIdeas() {
        CasitaRenderer renderer = new CasitaRenderer();
        CasitaStyle style = CasitaStyle.of(0xFF112233);

        Recorder wow = new Recorder();
        renderer.draw(wow, Pose.NEUTRAL.toBuilder().sparkles(1, 0.5f).build(), style, 0, 0, 10);
        assert inColor(wow, "outline", CasitaStyle.SPARKLE_COLOR) == 6 : "six glints: " + wow.calls;
        Recorder early = new Recorder();
        renderer.draw(early, Pose.NEUTRAL.toBuilder().sparkles(1, 0.06f).build(), style, 0, 0, 10);
        assert inColor(early, "outline", CasitaStyle.SPARKLE_COLOR) == 2 : "they pop out one after another: " + early.calls;

        Recorder strain = new Recorder();
        renderer.draw(strain, Pose.NEUTRAL.toBuilder().steam(1, 0.2f).sweat(1, 0.5f).build(), style, 0, 0, 10);
        assert strain.count("shaded") == 1 && strain.count("glow") == 1 : "a burst of steam, a billow and its gleam: " + strain.calls;
        assert inColor(strain, "outline", CasitaStyle.TEAR_COLOR) == 1 : "a drop of sweat";
        assert strain.depth == 0;

        Recorder idea = new Recorder();
        renderer.draw(idea, Pose.NEUTRAL.toBuilder().bulb(1, 0.5f).build(), style, 0, 0, 10);
        assert inColor(idea, "glow", CasitaStyle.BULB_GLOW) == 1 : "one soft halo: " + idea.calls;
        assert inColor(idea, "strokeArc", CasitaStyle.BULB_HOT) == 1 : "a glowing filament: " + idea.calls;
        assert inColor(idea, "glow", CasitaStyle.BULB_COLOR) == 0 : "no rays: " + idea.calls;
        Recorder cold = new Recorder();
        renderer.draw(cold, Pose.NEUTRAL.toBuilder().bulb(1, 0.15f).build(), style, 0, 0, 10);
        assert inColor(cold, "glow", CasitaStyle.BULB_GLOW) == 0 && inColor(cold, "strokeArc", CasitaStyle.BULB_WIRE) == 1 : "white glass before it lights: " + cold.calls;
        Recorder none = new Recorder();
        renderer.draw(none, Pose.NEUTRAL.toBuilder().bulb(0, 0.5f).steam(0.005f, 0.3f).build(), style, 0, 0, 10);
        assert none.calls.size() == 4 : "nothing for accents that are not showing: " + none.calls;
    }

    /** The house's color in these tests: what is filled in it as an outline is the house itself, not a prop. */
    static final int BODY = 0xFF112233;
    /** How far past the figure's room a glow may reach, in house widths: the voice skin's padding full screen, as it has no edge to be cut. */
    static final float GLOW_ROOM = CasitaGeometry.FIGURE_HEIGHT * FigureFit.FULL_SCREEN_PADDING / (1 - 2 * FigureFit.FULL_SCREEN_PADDING);

    /**
     * Tracks how far what is drawn reaches on the screen, wherever the canvas was moved, turned and stretched to: what
     * has an edge in {@link #left} to {@link #bottom}, and the glows, which have none, on their own. The house, known by
     * its color, is left out, so what is measured is what is drawn around it.
     */
    static class Extent implements Painter {
        float left = Float.MAX_VALUE, top = Float.MAX_VALUE, right = -Float.MAX_VALUE, bottom = -Float.MAX_VALUE;
        float glowLeft = Float.MAX_VALUE, glowTop = Float.MAX_VALUE, glowRight = -Float.MAX_VALUE, glowBottom = -Float.MAX_VALUE;
        final MovedCanvas canvas = new MovedCanvas();
        final int house;
        Extent() { this(BODY); }
        Extent(int house) { this.house = house; }
        public void save() { canvas.save(); }
        public void restore() { canvas.restore(); }
        public void translate(float dx, float dy) { canvas.translate(dx, dy); }
        public void rotate(float degrees) { canvas.rotate(degrees); }
        public void scale(float sx, float sy) { canvas.scale(sx, sy); }
        /** Whether what is drawn now counts. */
        boolean counts() { return true; }
        /** The house's outline is about to be filled. */
        void house(Outline outline) {}
        /** Where the point drawn at {@code x}, {@code y} lands on the screen, as x, y. */
        final float[] onScreen(float x, float y) {
            float[] point = {x, y};
            canvas.toScreen().transform(point, 0, point, 0, 1);
            return point;
        }
        void point(float x, float y) {
            if (!counts()) return;
            float[] p = onScreen(x, y);
            left = Math.min(left, p[0]); right = Math.max(right, p[0]); top = Math.min(top, p[1]); bottom = Math.max(bottom, p[1]);
        }
        final void trace(Outline outline) {
            float[] points = outline.points(16, Float.MAX_VALUE);
            for (int i = 0; i < points.length; i += 2) point(points[i], points[i + 1]);
        }
        private void box(float l, float t, float r, float b) { point(l, t); point(r, t); point(l, b); point(r, b); }
        private void round(float l, float t, float r, float b) {
            for (int i = 0; i < 72; i++) point((l + r) / 2 + (r - l) / 2 * (float) Math.cos(Math.PI * i / 36), (t + b) / 2 + (b - t) / 2 * (float) Math.sin(Math.PI * i / 36));
        }
        public void fillOutline(Outline outline, int argb) { if (argb == house) house(outline); else if (argb >>> 24 > 0) trace(outline); }
        public void fillOutlineGradient(Outline outline, float fromX, float fromY, int fromArgb, float toX, float toY, int toArgb) { trace(outline); }
        public void fillOutlineGradient(Outline outline, float fromX, float fromY, float toX, float toY, int[] argbs, float[] shares) { trace(outline); }
        public void fillShapes(float[] points, int corners, int count, boolean soft, int argb) { for (int i = 0; i < 2 * corners * count; i += 2) point(points[i], points[i + 1]); }
        public void fillCircle(float cx, float cy, float r, int argb) { round(cx - r, cy - r, cx + r, cy + r); }
        public void fillOval(float l, float t, float r, float b, int argb) { round(l, t, r, b); }
        public void fillRoundRect(float l, float t, float r, float b, float radius, int argb) { box(l, t, r, b); }
        public void fillArc(float l, float t, float r, float b, float start, float sweep, int argb) { box(l, t, r, b); }
        public void strokeArc(float l, float t, float r, float b, float start, float sweep, float w, int argb) { box(l - w, t - w, r + w, b + w); }
        public void strokeLine(float x1, float y1, float x2, float y2, float w, int argb) {
            box(Math.min(x1, x2) - w / 2, Math.min(y1, y2) - w / 2, Math.max(x1, x2) + w / 2, Math.max(y1, y2) + w / 2);
        }
        public void fillVerticalGradient(float l, float t, float r, float b, int[] argbs, float[] shares) { box(l, t, r, b); }
        public void fillGlow(float cx, float cy, float r, int argb) {
            if (argb >>> 24 == 0) return;
            for (int i = 0; i < 72; i++) {
                float[] p = onScreen(cx + r * (float) Math.cos(Math.PI * i / 36), cy + r * (float) Math.sin(Math.PI * i / 36));
                glowLeft = Math.min(glowLeft, p[0]); glowRight = Math.max(glowRight, p[0]); glowTop = Math.min(glowTop, p[1]); glowBottom = Math.max(glowBottom, p[1]);
            }
        }
        public void fillBall(float cx, float cy, float r, float lightX, float lightY, int litArgb, int shadeArgb) { fillCircle(cx, cy, r, litArgb); }

        /** What has an edge stays in the figure's room, up to {@code above} higher, and no glow reaches past it by more than the padding. */
        final void assertInsideTheFigure(String what, float above) {
            float halfWidth = CasitaGeometry.FIGURE_WIDTH / 2, middle = -CasitaGeometry.FIGURE_DROP, halfHeight = CasitaGeometry.FIGURE_HEIGHT / 2;
            assert left >= -halfWidth && right <= halfWidth : what + " inside sideways: " + left + ", " + right;
            assert top >= middle - halfHeight - above && bottom <= middle + halfHeight : what + " inside up and down: " + top + ", " + bottom;
            assert glowLeft >= -halfWidth - GLOW_ROOM && glowRight <= halfWidth + GLOW_ROOM : what + " glows inside the padding sideways: " + glowLeft + ", " + glowRight;
            assert glowTop >= middle - halfHeight - GLOW_ROOM && glowBottom <= middle + halfHeight + GLOW_ROOM : what + " glows inside the padding: " + glowTop + ", " + glowBottom;
        }
    }

    /**
     * How far the music notes may rise above the figure's room, in house widths: they play only in the screensaver's
     * dances, where the scene has room around the figure, and reach about 0.0017 higher just before each third of
     * their cycle, as a note starts over.
     */
    static final float NOTES_ABOVE_THE_FIGURE = 0.002f;

    /**
     * Every accent draws something and stays in the figure's room at every moment of its cycle, so nothing is cut off at
     * the voice skin's size; the music notes alone may rise {@link #NOTES_ABOVE_THE_FIGURE} above it. The accents come
     * from the pose itself (PoseTest.accentsOf), so a new one is checked here without touching the test.
     */
    static void everyAccentStaysInsideTheFigure() {
        CasitaRenderer renderer = new CasitaRenderer();
        CasitaStyle style = CasitaStyle.of(0xFF112233);
        Recorder neutral = new Recorder();
        renderer.draw(neutral, Pose.NEUTRAL, style, 0, 0, 1);
        for (String accent : PoseTest.accentsOf(Pose.NEUTRAL).keySet()) {
            Recorder drawn = new Recorder();
            renderer.draw(drawn, PoseTest.setAccent(Pose.NEUTRAL.toBuilder(), accent, Accent.of(1, 0.5f)).build(), style, 0, 0, 1);
            assert drawn.calls.size() > neutral.calls.size() : accent + " draws something";
            float above = accent.equals("notes") ? NOTES_ABOVE_THE_FIGURE : 1e-4f;
            // A cycle in hundredths, and just before each third besides, where a note peaks before it starts over.
            float[] cycles = new float[104];
            for (int step = 0; step <= 100; step++) cycles[step] = step / 100f;
            for (int third = 1; third <= 3; third++) cycles[100 + third] = third / 3f - 1e-5f;
            for (float cycle : cycles) {
                Pose pose = PoseTest.setAccent(Pose.NEUTRAL.toBuilder(), accent, Accent.of(1, cycle)).build();
                Extent extent = new Extent();
                renderer.draw(extent, pose, style, 0, 0, 1);
                extent.assertInsideTheFigure(accent + " at " + cycle, above);
            }
        }
    }

    /**
     * The legs: two shaded legs with white socks behind the house, two black shoes with a grey rim on the resting floor
     * while the house stands on them; nothing without legs.
     */
    static void drawsTheLegs() {
        CasitaRenderer renderer = new CasitaRenderer();
        CasitaStyle style = CasitaStyle.of(0xFF112233);
        Pose standing = Pose.NEUTRAL.toBuilder().offset(0, -Legs.liftAt(1))
                .legs(Legs.of(1, 1, Foot.of(Legs.hipX(-1, 1, 0), 0), Foot.of(Legs.hipX(1, 1, 0), 0))).build();
        Recorder recorder = new Recorder();
        renderer.draw(recorder, standing, style, 0, 0, 10);
        PropLight light = PropLight.of(style, HouseLight.TOP_RIGHT);
        assert shadedLegs(recorder, light) == 2 : "two legs in black trousers: " + recorder.calls;
        String rim = "shaded " + Recorder.hex(CasitaStyle.SHOE_RIM);
        long socks = recorder.calls.stream().filter(c -> c.startsWith("shaded ")
                && Colors.luminance(Recorder.color(c.split(" ")[1])) > 0.8f && Colors.luminance(Recorder.color(c.split(" ")[2])) > 0.8f).count();
        String leather = Recorder.hex(light.neutralShade(CasitaStyle.SHOE_COLOR));
        assert socks == 2 && recorder.count(rim) == 2 : "white socks, a grey rim round each shoe's leather: " + recorder.calls;
        assert recorder.count("outline " + Recorder.hex(CasitaStyle.SHOE_RIM)) == 4 : "the socks and trousers on a grey rim, to show on the night sky: " + recorder.calls;
        assert recorder.calls.indexOf("outline " + Recorder.hex(CasitaStyle.SHOE_RIM)) < recorder.calls.indexOf("outline FF112233") : "behind the house";
        // Growing in, the black covers its rim, which comes in after it, so the leg fades in black, not grey.
        Recorder growing = new Recorder();
        renderer.draw(growing, standing.toBuilder().legs(Legs.of(0.5f, 1, Foot.of(Legs.hipX(-1, 1, 0), 0), Foot.of(Legs.hipX(1, 1, 0), 0))).build(), style, 0, 0, 10);
        String rgbRim = Recorder.hex(CasitaStyle.SHOE_RIM).substring(2);
        int rimAt = -1;
        for (int i = 0; i < growing.calls.size() && rimAt < 0; i++) if (growing.calls.get(i).startsWith("outline ") && growing.calls.get(i).endsWith(rgbRim)) rimAt = i;
        assert rimAt >= 0 : "a rim: " + growing.calls;
        // The trousers in the half light of legs half grown: faded, so matched by their colors alone.
        int legAt = rimAt;
        Set<String> shades = trouserShades(light);
        while (!isTrousers(fullyOpaque(growing.calls.get(legAt)), shades)) legAt++;
        int rimAlpha = Integer.parseInt(growing.calls.get(rimAt).substring(8, 10), 16), legAlpha = Integer.parseInt(growing.calls.get(legAt).substring(7, 9), 16);
        assert rimAlpha < 0.7f * legAlpha : "the rim fades in after the black: " + growing.calls.get(rimAt) + ", " + growing.calls.get(legAt);
        assert recorder.calls.stream().filter(c -> c.startsWith("shaded ") && c.endsWith(" " + leather)).count() == 2 : "black leather: " + recorder.calls;
        int house = recorder.calls.indexOf("outline FF112233");
        assert house > 0 : "the house is drawn: " + recorder.calls;
        for (int i = house; i < recorder.calls.size(); i++) assert !recorder.calls.get(i).startsWith("shaded") : "all of it behind the house: " + recorder.calls;
        assert recorder.depth == 0;
        Extent flat = new Extent();
        renderer.draw(flat, standing, style, 0, 0, 1);
        assert Math.abs(flat.bottom - CasitaGeometry.FLOOR_Y) < 1e-3f : "the shoes stand on the floor: " + flat.bottom;
        Recorder none = new Recorder();
        renderer.draw(none, Pose.NEUTRAL.toBuilder().legs(Legs.of(0.005f, 1, Foot.AT_REST, Foot.AT_REST)).build(), style, 0, 0, 10);
        assert none.calls.size() == 4 : "nothing for legs that are not showing: " + none.calls;
        Recorder red = new Recorder();
        renderer.draw(red, standing, CasitaStyle.of(0xFFE94F37), 0, 0, 10);
        assert shadedLegs(red, light) == 2 : "black trousers on a house of any color: " + red.calls;
        assert Colors.luminance(CasitaStyle.TROUSERS) < 0.1f && Colors.luminance(CasitaStyle.TROUSERS_SHEEN) < 0.22f : "black, with a dark sheen";
        // The toe stand lifts the house a little less than the drawn ankles carry the legs, so they reach with soft knees.
        float reach = LegsRenderer.toeStandReach();
        assert reach > 0.95f && reach < 0.99f : "on its toes the legs reach nearly their length, the knees soft: " + reach;
    }

    /**
     * A point of the body lies in the scene just where the body draws it, bent, bowed or straight: the hips stay on the
     * leaning, stretched floor, and a feature entered at its place sits on the bent body, turned as the body turns there.
     */
    static void bodyFramePlacesPointsWhereItDrawsThem() {
        Pose straight = Pose.NEUTRAL.toBuilder().tilt(12).offset(0.1f, -0.2f).scale(0.7f, 1.1f).build();
        Pose bent = straight.toBuilder().bend(-15).scale(1.3f, 0.6f).build();
        for (Pose pose : new Pose[] {straight, bent, straight.toBuilder().turn(70).build(), bent.toBuilder().turn(-150).twist(25).build()}) {
            BodyFrame frame = new BodyFrame(pose, 3, 4, 2);
            BentAxis axis = frame.shape().axis();
            for (float[] point : new float[][] {{-Legs.HIP_X, Legs.HIP_UP}, {Legs.HIP_X, Legs.HIP_UP}, {0.4f, 0.5f}, {0, 0}}) {
                float bodyX = point[0], aboveFloor = point[1], y = CasitaGeometry.FLOOR_Y - aboveFloor;
                // The point lies in the middle of the house's depth, so a turn carries it toward the axis and across; a twist leaves the hips on the floor alone.
                float across = bodyX * (float) Math.cos(Math.toRadians(pose.turn()));
                TurnedExtent drawn = new TurnedExtent(), placed = new TurnedExtent(), riding = new TurnedExtent();
                frame.enter(drawn);
                drawn.point(axis.x(across, y), axis.y(across, y));
                frame.enterScene(placed);
                placed.point(frame.sceneX(bodyX, aboveFloor), frame.sceneY(bodyX, aboveFloor));
                assert Math.abs(drawn.left - placed.left) < 1e-4f && Math.abs(drawn.top - placed.top) < 1e-4f
                        : "same place: " + drawn.left + ", " + drawn.top + " and " + placed.left + ", " + placed.top;
                frame.enter(riding);
                frame.enterAt(riding, across, y);
                riding.point(across, y);
                assert Math.abs(drawn.left - riding.left) < 1e-4f && Math.abs(drawn.top - riding.top) < 1e-4f
                        : "a feature sits on the bent body: " + drawn.left + ", " + drawn.top + " and " + riding.left + ", " + riding.top;
                frame.leaveAt(riding);
            }
        }
        BodyFrame frame = new BodyFrame(bent, 0, 0, 1);
        float heightScale = frame.shape().heightScale();
        assert heightScale < 1 : "the squash bows the walls: " + heightScale;
        TurnedExtent floor = new TurnedExtent(), tip = new TurnedExtent();
        frame.enter(floor);
        floor.point(0, CasitaGeometry.FLOOR_Y);
        frame.enter(tip);
        tip.point(0, CasitaGeometry.ROOF_TIP_Y);
        float height = (float) Math.hypot(tip.left - floor.left, tip.top - floor.top);
        assert Math.abs(height - BentAxis.LENGTH * 0.6f * heightScale) < 1e-4f : "the bowed house is that much lower: " + height;
        // The route puts the feet under the hips the drawing reaches up to.
        assert Legs.hipX(1, 0.7f, 0) == Legs.hipBodyX(1) * 0.7f && Legs.hipX(-1, 1, 0) == Legs.hipBodyX(-1) && Legs.hipBodyX(-1) == -Legs.HIP_X;
        assert Legs.liftAt(0) == 0 && Legs.liftAt(1) == Legs.STANDING_HEIGHT : "full legs lift the house to its standing height";
        boolean refused = false;
        try { Legs.hipX(0, 1, 0); } catch (IllegalArgumentException expected) { refused = true; }
        assert refused : "a side is -1 or 1";
    }

    /** Bent, the eyes sit on the curved body where its spine carries them, each turned as far as the body turns there. */
    static void theFaceRidesTheBend() {
        Pose pose = Pose.NEUTRAL.toBuilder().tilt(5).bend(Pose.MAX_BEND).build();
        TurnedExtent painter = new TurnedExtent();
        new CasitaRenderer().draw(painter, pose, CasitaStyle.of(0xFF112233), 0, 0, 1);
        BentAxis axis = HouseShape.of(pose).axis();
        assert painter.ovals.size() == 2 : "two open eyes: " + painter.ovals.size();
        for (int eye = 0; eye < 2; eye++) {
            float x = (2 * eye - 1) * CasitaGeometry.EYE_X, y = CasitaGeometry.EYE_Y;
            TurnedExtent expected = new TurnedExtent();
            new BodyFrame(pose, 0, 0, 1).enter(expected);
            expected.point(axis.x(x, y), axis.y(x, y));
            float[] oval = painter.ovals.get(eye);
            assert Math.abs(oval[0] - expected.left) < 1e-4f && Math.abs(oval[1] - expected.top) < 1e-4f
                    : "eye " + eye + " on the bent body: " + oval[0] + ", " + oval[1] + " not " + expected.left + ", " + expected.top;
            assert Math.abs(oval[2] - 5 - axis.turnDegrees(y)) < 1e-3f : "turned with the body: " + oval[2];
        }
        assert axis.x(CasitaGeometry.EYE_X, CasitaGeometry.EYE_Y) > CasitaGeometry.EYE_X + 0.01f : "the bend carries the face over";
    }

    static void lashesAreThreeStrokesPerEyeAndOnlyThereWhenGrown() {
        CasitaStyle style = CasitaStyle.of(0xFF112233);
        for (Pose bare : new Pose[] {Pose.NEUTRAL, Pose.NEUTRAL.toBuilder().eyeOpenness(0).build(), Pose.NEUTRAL.toBuilder().eyeSmile(1).build()}) {
            Recorder without = new Recorder(), with = new Recorder();
            new CasitaRenderer().draw(without, bare, style, 0, 0, 1);
            new CasitaRenderer().draw(with, bare.toBuilder().lashes(1).build(), style, 0, 0, 1);
            assert without.count("line") == 0 : "no lashes on its everyday face: " + without.calls;
            assert inColor(with, "line", CasitaStyle.FEATURE_COLOR) == 6 : "three on each eye, in the eyes' color: " + with.calls;
            with.calls.removeIf(call -> call.startsWith("line"));
            assert with.calls.equals(without.calls) : "and nothing else changes: " + with.calls;
        }
        float half = length(lashes(Pose.NEUTRAL.toBuilder().lashes(0.5f).build()).get(0));
        assert Math.abs(half - length(lashes(Pose.NEUTRAL.toBuilder().lashes(1).build()).get(0)) / 2) < 1e-4f : "they grow: " + half;
    }

    /** Up on an open eye, level half way, hanging down on a shut one, always away from the nose and alike on both eyes. */
    static void theLashesTurnWithTheirLid() {
        Pose.Builder pose = Pose.NEUTRAL.toBuilder().lashes(1);
        List<float[]> open = lashes(pose.build()), level = lashes(pose.eyeOpenness(0.5f).build()), shut = lashes(pose.eyeOpenness(0).build());
        for (int i = 0; i < 6; i++) {
            assert rise(open.get(i)) > 19 && rise(open.get(i)) < 80 : "up when open: " + rise(open.get(i));
            assert Math.abs(rise(level.get(i))) < 10 : "level half way: " + rise(level.get(i));
            assert rise(shut.get(i)) < -19 && rise(shut.get(i)) > -85 : "down when shut: " + rise(shut.get(i));
        }
        for (List<float[]> lashes : java.util.Arrays.asList(open, level, shut)) {
            for (int i = 0; i < 3; i++) {
                float[] left = lashes.get(i), right = lashes.get(i + 3);
                assert right[2] > right[0] && right[0] >= CasitaGeometry.EYE_X : "outward from the outer half of the eye: " + right[0] + " to " + right[2];
                for (int end = 0; end < 4; end++) {
                    assert Math.abs(left[end] - (end % 2 == 0 ? -right[end] : right[end])) < 1e-5f : "both eyes alike";
                }
            }
        }
        List<float[]> wink = lashes(Pose.NEUTRAL.toBuilder().lashes(1).wink(1).build());
        for (int i = 0; i < 6; i++) {
            assert java.util.Arrays.equals(wink.get(i), (i < 3 ? open : shut).get(i)) : "a wink takes only the right eye's lashes down";
        }
    }

    /** The eye turns from an oval into a line on its way down; its lashes glide on. */
    static void theLashesNeverJumpAsTheLidFalls() {
        for (float size : new float[] {1, 1.45f}) {
            List<float[]> before = null;
            for (int step = 0; step <= 1000; step++) {
                List<float[]> now = lashes(Pose.NEUTRAL.toBuilder().lashes(1).eyeSize(size).eyeOpenness(step / 1000f).build());
                for (int i = 0; before != null && i < 6; i++) {
                    for (int end = 0; end < 4; end++) {
                        assert Math.abs(now.get(i)[end] - before.get(i)[end]) < 5e-4f : "at " + step + ", eyes of " + size;
                    }
                }
                before = now;
            }
        }
    }

    /** With the eyes open or shut, looking anywhere, upright or bent, the lashes stay inside the walls and off the mouth. */
    static void theLashesStayOnTheHouseClearOfTheMouth() {
        for (float bend : new float[] {-10, 0, 10}) {
            for (float openness = 0; openness <= 1; openness += 0.125f) {
                for (int gaze = 0; gaze < 9; gaze++) {
                    Pose pose = Pose.NEUTRAL.toBuilder().lashes(1).bend(bend).eyeOpenness(openness).look(gaze % 3 - 1, gaze / 3 - 1).build();
                    float[] walls = HouseShape.of(pose).points();
                    BentAxis axis = HouseShape.of(pose).axis();
                    float mouthX = axis.x(0, CasitaGeometry.MOUTH_Y), mouthY = axis.y(0, CasitaGeometry.MOUTH_Y);
                    for (float[] lash : lashes(pose)) {
                        for (int end = 0; end < 4; end += 2) {
                            float x = lash[end], y = lash[end + 1], room = HouseShapeTest.distanceToOutline(walls, x, y);
                            assert PixelGrid.inside(walls, x, y) && room > 0.03f : "inside the walls, bent " + bend + ": " + room;
                            assert y < mouthY || Math.hypot(x - mouthX, y - mouthY) > 0.17f : "clear of the smile, bent " + bend;
                        }
                    }
                }
            }
        }
    }

    /** The lashes of {@code pose}, each its root and its tip as x1, y1, x2, y2 on a house one wide: the left eye's first. */
    private static List<float[]> lashes(Pose pose) {
        TurnedExtent painter = new TurnedExtent();
        new CasitaRenderer().draw(painter, pose, CasitaStyle.of(0xFF112233), 0, 0, 1);
        assert painter.lines.size() == 6 : "three lashes on each eye: " + painter.lines.size();
        return painter.lines;
    }

    private static float length(float[] lash) { return (float) Math.hypot(lash[2] - lash[0], lash[3] - lash[1]); }

    /** How far a lash points up from level, in degrees; negative down. */
    private static float rise(float[] lash) {
        return (float) Math.toDegrees(Math.atan2(lash[1] - lash[3], Math.abs(lash[2] - lash[0])));
    }

    /** A face with a round open mouth, so the only arcs stroked are the brows. */
    private static Pose.Builder browFace() { return Pose.NEUTRAL.toBuilder().mouth(MouthShape.OPEN); }

    static void browsAreTwoArcsAndOnlyThereWhenGrown() {
        CasitaStyle style = CasitaStyle.of(0xFF112233);
        for (Pose bare : new Pose[] {Pose.NEUTRAL, Pose.NEUTRAL.toBuilder().eyeOpenness(0).build(), Pose.NEUTRAL.toBuilder().lashes(1).build()}) {
            Recorder without = new Recorder(), with = new Recorder(), barely = new Recorder();
            new CasitaRenderer().draw(without, bare, style, 0, 0, 1);
            new CasitaRenderer().draw(with, bare.toBuilder().brows(1).browLift(1).build(), style, 0, 0, 1);
            new CasitaRenderer().draw(barely, bare.toBuilder().brows(0.005f).build(), style, 0, 0, 1);
            assert barely.calls.equals(without.calls) : "no brows on its everyday face: " + barely.calls;
            assert inColor(with, "strokeArc", CasitaStyle.FEATURE_COLOR) == inColor(without, "strokeArc", CasitaStyle.FEATURE_COLOR) + 2
                    : "one on each eye, in the eyes' color: " + with.calls;
        }
        // The disguise hides the eyes and brings brows of its own.
        Pose disguised = Pose.NEUTRAL.toBuilder().disguise(io.github.thomasschulze.casita.animation.Disguise.of(1, 0)).build();
        Recorder plain = new Recorder(), browed = new Recorder();
        new CasitaRenderer().draw(plain, disguised, style, 0, 0, 1);
        new CasitaRenderer().draw(browed, disguised.toBuilder().brows(1).build(), style, 0, 0, 1);
        assert browed.calls.equals(plain.calls) : "the disguise's brows only: " + browed.calls;
        float half = width(brows(browFace().brows(0.5f).build()).get(0)), full = width(brows(browFace().brows(1).build()).get(0));
        assert Math.abs(half - full / 2) < 1e-3f : "they grow: " + half + " of " + full;
    }

    /**
     * Resting or raised past the top, open, shut or wide, looking anywhere and bent either way, the brows stay inside the
     * walls, clear of the roof's edge, and above the eyes.
     */
    static void theBrowsStayOnTheHouseAboveTheEyes() {
        for (float bend : new float[] {-10, 0, 10}) {
            for (float lift : new float[] {0, 0.5f, 1, 1.25f}) {
                for (float size : new float[] {1, 1.15f}) {
                    for (int gaze = 0; gaze < 9; gaze++) {
                        float lookY = gaze / 3 - 1;
                        Pose pose = browFace().brows(1).browLift(lift).eyeSize(size).bend(bend).look(gaze % 3 - 1, lookY).build();
                        float[] walls = HouseShape.of(pose).points();
                        float eyeTop = CasitaGeometry.EYE_Y + 0.03f * lookY - CasitaGeometry.EYE_RADIUS * size;
                        for (float[] brow : brows(pose)) {
                            for (int i = 0; i < brow.length; i += 2) {
                                float x = brow[i], y = brow[i + 1], room = HouseShapeTest.distanceToOutline(walls, x, y);
                                assert PixelGrid.inside(walls, x, y) && room > 0.03f : "inside the walls, bent " + bend + ", lifted " + lift + ": " + room;
                                assert bend != 0 || y < eyeTop - 0.01f : "above the eye, lifted " + lift + ": " + y + " not above " + eyeTop;
                            }
                        }
                    }
                }
            }
        }
    }

    /** Raised, the brows sit higher, and their inner ends, by the nose, higher than their outer ones. */
    static void raisedBrowsSitHigherTheirInnerEndsMost() {
        List<float[]> resting = brows(browFace().brows(1).build()), raised = brows(browFace().brows(1).browLift(1).build());
        for (int side = 0; side < 2; side++) {
            float[] rest = resting.get(side), up = raised.get(side);
            assert top(rest) - top(up) > 0.05f : "up by at least a twentieth of the house: " + (top(rest) - top(up));
            int last = up.length - 2, inner = Math.abs(up[0]) < Math.abs(up[last]) ? 0 : last, outer = last - inner;
            assert up[inner + 1] < up[outer + 1] - 0.005f : "the inner end higher: " + up[inner + 1] + " and " + up[outer + 1];
            assert Math.abs(rest[1] - rest[last + 1]) < 1e-4f : "level at rest";
            float[] other = raised.get(1 - side);
            for (int i = 0; i < up.length; i += 2) {
                assert Math.abs(up[i] + other[last - i]) < 1e-4f && Math.abs(up[i + 1] - other[last - i + 1]) < 1e-4f : "both brows alike, mirrored";
            }
        }
    }

    /** Bent, each brow stays where it sits over its eye, turned with the eye as the body turns there. */
    static void theBrowsRideTheBend() {
        Pose straight = browFace().brows(1).build(), bent = straight.toBuilder().bend(Pose.MAX_BEND).build();
        TurnedExtent upright = new TurnedExtent(), curved = new TurnedExtent();
        new CasitaRenderer().draw(upright, straight, CasitaStyle.of(0xFF112233), 0, 0, 1);
        new CasitaRenderer().draw(curved, bent, CasitaStyle.of(0xFF112233), 0, 0, 1);
        for (int eye = 0; eye < 2; eye++) {
            float[] restEye = upright.ovals.get(eye), bentEye = curved.ovals.get(eye);
            float[] restBrow = middle(upright.arcs.get(eye)), bentBrow = middle(curved.arcs.get(eye));
            double above = restEye[1] - restBrow[1], turn = Math.toRadians(bentEye[2]);
            assert Math.abs(restBrow[0] - restEye[0]) < 1e-4f && above > 0.05f : "over its eye: " + above;
            assert Math.abs(bentBrow[0] - (bentEye[0] + above * Math.sin(turn))) < 1e-3f
                    && Math.abs(bentBrow[1] - (bentEye[1] - above * Math.cos(turn))) < 1e-3f : "turned with the eye by " + bentEye[2];
        }
        assert curved.ovals.get(1)[2] > 3 : "the bend turns the face";
    }

    /** Growing in and shooting up, every point of the brows glides. */
    static void theBrowsNeverJumpAsTheyGrowOrRise() {
        List<float[]> before = null;
        for (int step = 15; step <= 1000; step++) {
            List<float[]> now = brows(browFace().brows(step / 1000f).build());
            assertGlides(before, now, "growing at " + step);
            before = now;
        }
        before = null;
        for (int step = 0; step <= 1250; step++) {
            List<float[]> now = brows(browFace().brows(1).browLift(step / 1000f).build());
            assertGlides(before, now, "rising at " + step);
            before = now;
        }
    }

    private static void assertGlides(List<float[]> before, List<float[]> now, String when) {
        for (int brow = 0; before != null && brow < 2; brow++) {
            for (int i = 0; i < now.get(brow).length; i++) {
                assert Math.abs(now.get(brow)[i] - before.get(brow)[i]) < 1e-3f : when + ": " + now.get(brow)[i] + " from " + before.get(brow)[i];
            }
        }
    }

    /** The brows of {@code pose}, which strokes no other arc, each as points along it on a house one wide: the left brow's first. */
    private static List<float[]> brows(Pose pose) {
        TurnedExtent painter = new TurnedExtent();
        new CasitaRenderer().draw(painter, pose, CasitaStyle.of(0xFF112233), 0, 0, 1);
        assert painter.arcs.size() == 2 : "one brow on each eye: " + painter.arcs.size();
        return painter.arcs;
    }

    private static float width(float[] brow) { return Math.abs(brow[brow.length - 2] - brow[0]); }

    /** The highest point of {@code brow}. */
    private static float top(float[] brow) {
        float top = Float.MAX_VALUE;
        for (int i = 1; i < brow.length; i += 2) top = Math.min(top, brow[i]);
        return top;
    }

    /** The point half way along {@code arc}. */
    private static float[] middle(float[] arc) {
        int half = arc.length / 4 * 2;
        return new float[] {arc[half], arc[half + 1]};
    }

    /** However far the body bends either way, the thought bubbles hang off the roof and never sink into it. */
    static void theThoughtsStayClearOfTheBentRoof() {
        for (float bend = -Pose.MAX_BEND; bend <= Pose.MAX_BEND; bend += 2) {
            for (float counterBend = -Pose.MAX_COUNTER_BEND; counterBend <= Pose.MAX_COUNTER_BEND; counterBend += 5) {
                Pose pose = Pose.NEUTRAL.toBuilder().bend(bend).counterBend(counterBend).thoughts(1, 0.25f).build();
                PlacedFills painter = new PlacedFills();
                new CasitaRenderer().draw(painter, pose, CasitaStyle.of(0xFF112233), 0, 0, 1);
                float[] outline = HouseShape.of(pose).points();
                List<PlacedFills.Fill> bubbles = painter.fills.stream().filter(f -> f.kind == PlacedFills.Kind.CIRCLE && f.isIn(0xFF112233)).collect(Collectors.toList());
                assert bubbles.size() == 3 : "three bubbles: " + bubbles;
                for (PlacedFills.Fill bubble : bubbles) assert !PixelGrid.inside(outline, bubble.x(), bubble.y()) : "bubble in the roof at bend " + bend + ", " + counterBend + ": " + bubble;
            }
        }
    }

    /** The area inside {@code outline}, x, y pairs. */
    static double area(float[] outline) {
        double twice = 0;
        for (int i = 0, before = outline.length - 2; i < outline.length; before = i, i += 2) {
            twice += (double) outline[before] * outline[i + 1] - (double) outline[i] * outline[before + 1];
        }
        return Math.abs(twice) / 2;
    }

    /**
     * The extent of the house and of what is drawn before it, its board, its legs and its steam, turned, leaning and
     * tipped as they are drawn; the face and the accents drawn after the house are left out, as they stay on it or are
     * measured on their own.
     */
    static final class TurnedExtent extends Extent {
        private boolean houseDrawn;
        /** For each oval filled: where its middle lands and how far it is turned, in degrees. */
        final List<float[]> ovals = new ArrayList<>();
        /** For each line stroked: where its two ends land, x1, y1, x2, y2. */
        final List<float[]> lines = new ArrayList<>();
        /** For each arc stroked: where {@link #ARC_POINTS} points evenly along it land, x, y pairs from its start. */
        final List<float[]> arcs = new ArrayList<>();
        static final int ARC_POINTS = 9;
        TurnedExtent() {}
        TurnedExtent(int house) { super(house); }
        /** What {@code pose} draws on a house one wide around 0, 0. */
        static TurnedExtent of(Pose pose) {
            CasitaStyle style = CasitaStyle.of(BODY);
            if (pose.turn() != 0 || pose.twist() != 0) {
                // A turned house shows no outline of its color, so all that is drawn counts, but for the notes beside it.
                TurnedExtent solid = new TurnedExtent(0);
                new CasitaRenderer().draw(solid, pose.toBuilder().notes(0, 0).build(), style, 0, 0, 1);
                return solid;
            }
            TurnedExtent extent = new TurnedExtent(style.bodyColorAt(pose.sleepiness()));
            // Pixel Casita has no outline to measure; PixelCasitaTest keeps it inside its smooth house.
            new CasitaRenderer().draw(extent, pose.toBuilder().pixelation(0).build(), style, 0, 0, 1);
            assert extent.houseDrawn : "the house is known by its color";
            return extent;
        }
        @Override boolean counts() { return !houseDrawn; }
        @Override void house(Outline outline) {
            trace(outline);
            houseDrawn = true;
        }
        @Override public void fillCircle(float cx, float cy, float r, int argb) {
            super.fillCircle(cx, cy, r, argb);
        }
        @Override public void fillOval(float l, float t, float r, float b, int argb) {
            float[] middle = onScreen((l + r) / 2, (t + b) / 2);
            java.awt.geom.AffineTransform at = canvas.toScreen();
            ovals.add(new float[] {middle[0], middle[1], (float) Math.toDegrees(Math.atan2(at.getShearY(), at.getScaleX()))});
            super.fillOval(l, t, r, b, argb);
        }
        @Override public void strokeLine(float x1, float y1, float x2, float y2, float w, int argb) {
            float[] from = onScreen(x1, y1), to = onScreen(x2, y2);
            lines.add(new float[] {from[0], from[1], to[0], to[1]});
            super.strokeLine(x1, y1, x2, y2, w, argb);
        }
        @Override public void strokeArc(float l, float t, float r, float b, float start, float sweep, float w, int argb) {
            float[] points = new float[2 * ARC_POINTS];
            for (int i = 0; i < ARC_POINTS; i++) {
                double at = Math.toRadians(start + sweep * i / (ARC_POINTS - 1));
                float[] point = onScreen((l + r) / 2 + (r - l) / 2 * (float) Math.cos(at), (t + b) / 2 + (b - t) / 2 * (float) Math.sin(at));
                points[2 * i] = point[0];
                points[2 * i + 1] = point[1];
            }
            arcs.add(points);
            super.strokeArc(l, t, r, b, start, sweep, w, argb);
        }
    }

    /**
     * How far the roof may rise above the figure's room at the most, in house widths: less than a third of the padding
     * around it, {@link #GLOW_ROOM}.
     */
    static final float MOST_ABOVE_THE_FIGURE = 0.035f;

    /**
     * How far the roof may rise above the figure's room in {@code pose} of {@code act}, in house widths: only in these acts,
     * and only while the house stretches. It rises up to 0.020 in the Kickflip, 0.025 in the Ollie, 0.027 in the Wow, 0.003
     * in the Dance party's finale and 0.034 as Pixelguy drives in.
     */
    private static float roomAbove(Act act, Pose pose) {
        if (pose.squash() <= 0.02f) return 0;
        switch (act) {
            case KICKFLIP: case OLLIE: case WOW: return 0.03f;
            case DANCE_PARTY: return 0.005f;
            case PIXELGUY_DRIVE_IN: return MOST_ABOVE_THE_FIGURE;
            default: return 0;
        }
    }

    /**
     * Jumping, somersaulting, riding the board or moonwalking on its legs, the house and its props stay in the figure's room
     * in every frame, but for the roof as {@link #roomAbove} has it, in every show, as the breath the act plays over differs
     * from one to the next.
     */
    static void actsThatLeaveTheFloorStayInsideTheFigure() {
        for (Act act : JumpTest.actsOffTheFloor()) staysInsideTheFigure(act);
        // It stays on the floor, but swings its hips far aside.
        staysInsideTheFigure(Act.PIXELGUY_DROP_IN);
    }

    private static void staysInsideTheFigure(Act act) {
        for (int seed = 0; seed < 8; seed++) {
            for (ShowFrame frame : new ActStage(act, new Random(seed), 16).actFrames()) {
                TurnedExtent.of(frame.pose()).assertInsideTheFigure(act + ", show " + seed, roomAbove(act, frame.pose()));
            }
        }
    }

    /** As high as the roof may rise, it lies on the screensaver's screen, lying or upright, those of long phones included. */
    static void theRisingRoofIsNotCutOffOnAnyScreen() {
        for (float[] screen : SkyBudgetTest.USUAL_SCREENS) theRisingRoofLiesOn(screen[0], screen[1]);
        for (int[] screen : PixelguyTest.SCREENS) theRisingRoofLiesOn(screen[0], screen[1]);
    }

    /** With 0.02 house widths to spare. */
    private static void theRisingRoofLiesOn(float width, float height) {
        FigureFit fit = ShowLayout.of(width, height).houseAt(0);
        float top = -CasitaGeometry.FIGURE_DROP - CasitaGeometry.FIGURE_HEIGHT / 2 - MOST_ABOVE_THE_FIGURE;
        float room = fit.centerY() / fit.houseWidth() + top;
        assert room > 0.02f : "the roof leaves " + width + " by " + height + ": " + room;
    }

    /** Wherever an act keeps the house in the figure's room standing straight, it keeps it there bent too. */
    static void bendingActsStayWhereTheyFit() {
        int bent = 0;
        for (Act act : Act.values()) {
            for (ShowFrame frame : new ActStage(act, new Random(4), 16).actFrames()) {
                if (frame.pose().bend() == 0 && frame.pose().counterBend() == 0) continue;
                bent++;
                fitsBentWhereItFitsStraight(act.toString(), frame.pose(), roomAbove(act, frame.pose()));
            }
        }
        assert bent > 100 : "the acts bend: " + bent;
    }

    /** Bending and swaying through every gesture, loud or quiet, the house stays in the figure's room where it did straight. */
    static void gesturesBendOnlyWhereTheyFit() {
        for (Phase phase : Phase.values()) {
            for (float level : new float[] {0, 1}) {
                CasitaAnimator animator = new CasitaAnimator(new Random(7));
                for (long ms = 0; ms < 20_000; ms += 16) fitsBentWhereItFitsStraight(phase + " at " + ms, animator.poseAt(ms, phase, level, MouthDrive.VOICE_LEVEL), 0);
            }
        }
    }

    /**
     * On each side, the house in {@code pose} stays in the figure's room, up to {@code above} higher and within a rounding
     * too small to see, unless it already leaves it standing straight.
     */
    private static void fitsBentWhereItFitsStraight(String what, Pose pose, float above) {
        float halfWidth = CasitaGeometry.FIGURE_WIDTH / 2, top = -CasitaGeometry.FIGURE_DROP - CasitaGeometry.FIGURE_HEIGHT / 2;
        float bottom = top + CasitaGeometry.FIGURE_HEIGHT, unseen = 1e-4f;
        TurnedExtent curved = TurnedExtent.of(pose), straight = TurnedExtent.of(pose.toBuilder().bend(0).counterBend(0).build());
        assert curved.left >= -halfWidth - unseen || straight.left < -halfWidth : what + " left: " + curved.left;
        assert curved.right <= halfWidth + unseen || straight.right > halfWidth : what + " right: " + curved.right;
        assert curved.top >= top - above - unseen || straight.top < top : what + " top: " + curved.top;
        assert curved.bottom <= bottom + unseen || straight.bottom > bottom : what + " bottom: " + curved.bottom;
    }

    static void fitsTheFigureInsideThePadding() {
        // Wide box: the height limits the figure.
        // The box runs from left, top to right, bottom, like Painter: 1000 by 400 here.
        FigureFit wide = FigureFit.within(10, 20, 1010, 420, FigureFit.FULL_SCREEN_PADDING);
        float inner = 400 - 2 * 400 * FigureFit.FULL_SCREEN_PADDING;
        assert near(wide.houseWidth(), inner / CasitaGeometry.FIGURE_HEIGHT) : wide.houseWidth();
        assert near(wide.centerX(), 510) && wide.centerY() > 220 : "centered, the house a little low: " + wide.centerY();
        assert near(wide.centerY(), 220 + CasitaGeometry.FIGURE_DROP * wide.houseWidth());
        // Tall box: the width limits it, and the whole figure stays inside the padding.
        FigureFit tall = FigureFit.within(0, 0, 300, 900, FigureFit.DOCKED_PADDING);
        assert near(tall.houseWidth() * CasitaGeometry.FIGURE_WIDTH, 300 - 2 * 300 * FigureFit.DOCKED_PADDING);
        assert FigureFit.within(0, 0, 10, 10, 0.6f).houseWidth() == 0 : "no room, no house";
        assert FigureFit.within(50, 50, 10, 10, FigureFit.FULL_SCREEN_PADDING).houseWidth() == 0 : "an inverted box has no room";
        try {
            FigureFit.within(0, 0, 100, 100, -0.1f);
            assert false : "a negative padding is refused";
        } catch (IllegalArgumentException expected) {
            assert expected.getMessage().contains("-0.1") : expected.getMessage();
        }

        Recorder fitted = new Recorder();
        new CasitaRenderer().draw(fitted, Pose.NEUTRAL, CasitaStyle.of(0xFF000000), wide, HouseLight.TOP_RIGHT);
        assert near(fitted.firstX, wide.centerX()) && near(fitted.firstY, wide.centerY() + Pose.MIDDLE_ABOVE_FLOOR * wide.houseWidth());
    }

    static void tracesTheHouseOutline() {
        StringBuilder steps = new StringBuilder();
        CasitaGeometry.HOUSE.trace(new PathSink() {
            public void moveTo(float x, float y) { steps.append('M'); }
            public void lineTo(float x, float y) { steps.append('L'); }
            public void quadTo(float controlX, float controlY, float x, float y) { steps.append('Q'); }
            public void close() { steps.append('Z'); }
        });
        assert steps.toString().equals("MQLQLQLQLQZ") : steps;
        try {
            Outline.roundedPolygon(new float[] {0, 0, 1, 0, 1, 1}, new float[] {0.1f});
            assert false : "a missing corner cut is refused";
        } catch (IllegalArgumentException expected) {
            assert expected.getMessage().contains("6 coordinates and 1 corner cuts") : expected.getMessage();
        }
    }

    static void mixesColors() {
        assert Colors.mix(0xFF000000, 0xFFFFFFFF, 0.5f) == 0xFF808080;
        assert Colors.mix(0x00102030, 0xFF102030, 1) == 0xFF102030;
        assert Colors.fade(0xFF123456, 0) == 0x00123456;
        assert Colors.over(0xFF000000, 0x80FFFFFF) == 0xFF808080 : "half white over black";
        assert Colors.over(0xFF123456, 0x00FFFFFF) == 0xFF123456 && Colors.over(0, 0x80123456) == 0x80123456 : "nothing over, or over nothing";
        int faint = Colors.over(0x80FF0000, 0x800000FF);
        assert faint >>> 24 == 0xC0 && (faint & 0xFF) > ((faint >>> 16) & 0xFF) : "two halves make three quarters, the top one stronger: " + Integer.toHexString(faint);
        assert CasitaStyle.of(0xFF112233).bodyColorAt(1) == CasitaStyle.SLEEPING_BODY_COLOR;
    }

    static boolean near(float a, float b) { return Math.abs(a - b) < 1e-3f; }
}
