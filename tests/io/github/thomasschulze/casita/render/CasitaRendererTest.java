// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.ActStage;
import io.github.thomasschulze.casita.animation.Accent;
import io.github.thomasschulze.casita.animation.CasitaAnimator;
import io.github.thomasschulze.casita.animation.Foot;
import io.github.thomasschulze.casita.animation.Legs;
import io.github.thomasschulze.casita.animation.MouthDrive;
import io.github.thomasschulze.casita.animation.MouthShape;
import io.github.thomasschulze.casita.animation.Phase;
import io.github.thomasschulze.casita.animation.Pose;
import io.github.thomasschulze.casita.animation.PoseTest;
import io.github.thomasschulze.casita.animation.ShowFrame;
import io.github.thomasschulze.casita.animation.Skateboard;
import io.github.thomasschulze.casita.animation.Trick;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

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
        long count(String prefix) { return calls.stream().filter(c -> c.startsWith(prefix)).count(); }
    }

    public static void main(String[] args) {
        drawsEachPart();
        drawsTheScreensaversExtras();
        theNotesAreBlackForAsLongAsTheyShow();
        drawsTheWeathersMoods();
        drawsAmazementStrainAndIdeas();
        everyAccentStaysInsideTheFigure();
        drawsTheSkateboard();
        skateboardStaysInsideTheFigure();
        actsThatLeaveTheFloorStayInsideTheFigure();
        bendingActsStayWhereTheyFit();
        gesturesBendOnlyWhereTheyFit();
        drawsTheLegs();
        bodyFramePlacesPointsWhereItDrawsThem();
        theFaceRidesTheBend();
        lashesAreThreeStrokesPerEyeAndOnlyThereWhenGrown();
        theLashesTurnWithTheirLid();
        theLashesNeverJumpAsTheLidFalls();
        theLashesStayOnTheHouseClearOfTheMouth();
        theThoughtsStayClearOfTheBentRoof();
        fitsTheFigureInsideThePadding();
        tracesTheHouseOutline();
        aFlatHouseIsFilledOnceAndALitOneIsShaded();
        theLightTintsTheLegsAndAccentsButNotTheFace();
        mixesColors();
        System.out.println("CasitaRendererTest passed");
    }

    /**
     * By moonlight the legs and what floats in the house's color take its tinted shade, as the body does; the face stays
     * its own white. Without a soft light every color is the style's own.
     */
    static void theLightTintsTheLegsAndAccentsButNotTheFace() {
        HouseLight moon = LightTintTest.moonlight(HourLight.NIGHT_EXPOSURE);
        Pose pose = Pose.NEUTRAL.toBuilder().legs(Legs.of(1, 1, Foot.AT_REST, Foot.AT_REST)).thoughts(1, 0.25f).build();
        FigureFit fit = FigureFit.within(0, 0, 400, 400, FigureFit.FULL_SCREEN_PADDING);
        CasitaStyle style = CasitaStyle.of(0xFFE94F37);
        Recorder lit = new Recorder(), flat = new Recorder();
        new CasitaRenderer().draw(lit, pose, style.withSoftLight(true), fit, moon);
        new CasitaRenderer().draw(flat, pose, style, fit, moon);
        int tinted = LightTint.lit(0xFFE94F37, moon);
        assert lit.calls.contains("line " + Recorder.hex(CasitaStyle.legColorOf(tinted))) : "tinted legs: " + lit.calls;
        assert lit.calls.contains("circle " + Recorder.hex(tinted)) : "tinted thought bubbles: " + lit.calls;
        assert lit.count("oval " + Recorder.hex(CasitaStyle.FEATURE_COLOR)) == 2 : "the eyes keep their white: " + lit.calls;
        assert flat.calls.contains("line " + Recorder.hex(CasitaStyle.legColorOf(style.bodyColorAt(0)))) && flat.calls.contains("circle FFE94F37") : "flat: " + flat.calls;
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
        assert thinking.count("circle") == 3 && thinking.count("roundRect") == 2 && thinking.count("arc") == 1 : "line, bump and its foot: " + thinking.calls;

        Recorder asleep = new Recorder();
        renderer.draw(asleep, Pose.NEUTRAL.toBuilder().sleepiness(1).eyeOpenness(0).snore(1, 0.4f).build(), style, 0, 0, 10);
        assert asleep.calls.get(0).equals("outline " + Recorder.hex(CasitaStyle.SLEEPING_BODY_COLOR));
        assert asleep.count("roundRect") == 2 : "closed eyes are lines";
        assert asleep.count("line") == 9 : "three z's of three strokes";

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
        assert music.count("oval") == 2 + 2 * 3 && music.count("line") == 2 * 3 * 2 : "three notes, each a head, a stem and a flag over their rim";
        assert inColor(music, "oval", CasitaStyle.NOTE_RIM) + inColor(music, "oval", CasitaStyle.NOTE_COLOR) == 6 : "black in a grey rim, whatever the house's color: " + music.calls;

        Recorder love = new Recorder();
        renderer.draw(love, Pose.NEUTRAL.toBuilder().hearts(1, 0.3f).build(), style, 0, 0, 10);
        String heart = Recorder.hex(CasitaStyle.HEART_COLOR).substring(2);
        assert love.calls.stream().filter(c -> c.startsWith("outline") && c.endsWith(heart)).count() == 3 : "three hearts, each one shape";
        assert love.depth == 0;
    }

    /** Fading in and out with the note or with the whole dance, the grey rim never shines through the black. */
    static void theNotesAreBlackForAsLongAsTheyShow() {
        String rimColor = Recorder.hex(CasitaStyle.NOTE_RIM).substring(2), noteColor = Recorder.hex(CasitaStyle.NOTE_COLOR).substring(2);
        int seen = 0, solid = 0;
        for (float visibility : new float[] {0.3f, 0.7f, 1}) {
            for (float cycle = 0; cycle < 1; cycle += 0.01f) {
                Recorder music = new Recorder();
                new CasitaRenderer().draw(music, Pose.NEUTRAL.toBuilder().notes(visibility, cycle).build(), CasitaStyle.of(0xFF112233), 0, 0, 10);
                float rim = -1;
                for (String call : music.calls) {
                    if (!call.startsWith("oval ")) continue;
                    float opacity = Integer.parseInt(call.substring(5, 7), 16) / 255f;
                    if (call.endsWith(rimColor)) rim = opacity;
                    if (!call.endsWith(noteColor)) continue;
                    assert rim >= 0 && rim * (1 - opacity) < 0.15f : "the rim shines through: " + rim + " under " + opacity;
                    if (visibility < 1) continue;
                    seen++;
                    if (opacity == 1) solid++;
                }
            }
        }
        assert solid > seen / 2 : "black through most of its way: " + solid + " of " + seen;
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
        assert inColor(strain, "circle", CasitaStyle.STEAM_COLOR) == 3 : "three puffs of steam: " + strain.calls;
        assert inColor(strain, "outline", CasitaStyle.TEAR_COLOR) == 1 : "a drop of sweat";
        assert strain.depth == 0;

        Recorder idea = new Recorder();
        renderer.draw(idea, Pose.NEUTRAL.toBuilder().bulb(1, 0.2f).build(), style, 0, 0, 10);
        assert inColor(idea, "circle", CasitaStyle.BULB_COLOR) == 1 && inColor(idea, "circle", CasitaStyle.BULB_GLOW) == 1
                && inColor(idea, "roundRect", CasitaStyle.BULB_BASE) == 1 : "a glowing bulb on its base: " + idea.calls;
        assert inColor(idea, "line", CasitaStyle.BULB_COLOR) == 5 : "flashing rays as it lights";
        Recorder lit = new Recorder();
        renderer.draw(lit, Pose.NEUTRAL.toBuilder().bulb(1, 0.8f).build(), style, 0, 0, 10);
        assert inColor(lit, "line", CasitaStyle.BULB_COLOR) == 0 : "then it just glows";
        Recorder none = new Recorder();
        renderer.draw(none, Pose.NEUTRAL.toBuilder().bulb(0, 0.5f).steam(0.005f, 0.3f).build(), style, 0, 0, 10);
        assert none.calls.size() == 4 : "nothing for accents that are not showing: " + none.calls;
    }

    /** Tracks the extent of everything drawn, in the units of the first translation and scale: the house's own. */
    static final class Extent implements Painter {
        float left = Float.MAX_VALUE, top = Float.MAX_VALUE, right = -Float.MAX_VALUE, bottom = -Float.MAX_VALUE;
        private final java.util.ArrayDeque<float[]> saved = new java.util.ArrayDeque<>();
        private float tx, ty, sx = 1, sy = 1;
        private boolean house = true;
        public void save() { saved.push(new float[] {tx, ty, sx, sy}); }
        public void restore() { float[] t = saved.pop(); tx = t[0]; ty = t[1]; sx = t[2]; sy = t[3]; }
        public void translate(float dx, float dy) { tx += dx * sx; ty += dy * sy; }
        public void rotate(float degrees) { assert degrees == 0 : "upright only"; }
        public void scale(float x, float y) { sx *= x; sy *= y; }
        void cover(float l, float t, float r, float b) {
            left = Math.min(left, tx + l * sx);
            right = Math.max(right, tx + r * sx);
            top = Math.min(top, ty + t * sy);
            bottom = Math.max(bottom, ty + b * sy);
        }
        // A stamped shape reaches at most 1.25 units from its middle; the house itself is not an accent.
        public void fillOutline(Outline outline, int argb) { if (house) house = false; else cover(-1, -1.25f, 1, 1.25f); }
        public void fillOutlineGradient(Outline outline, float fromX, float fromY, int fromArgb, float toX, float toY, int toArgb) { fillOutline(outline, fromArgb); }
        public void fillOutlineGradient(Outline outline, float fromX, float fromY, float toX, float toY, int[] argbs, float[] shares) { fillOutline(outline, argbs[0]); }
        public void fillCircle(float cx, float cy, float r, int argb) { cover(cx - r, cy - r, cx + r, cy + r); }
        public void fillOval(float l, float t, float r, float b, int argb) { cover(l, t, r, b); }
        public void fillRoundRect(float l, float t, float r, float b, float radius, int argb) { cover(l, t, r, b); }
        public void fillArc(float l, float t, float r, float b, float start, float sweep, int argb) { cover(l, t, r, b); }
        public void strokeArc(float l, float t, float r, float b, float start, float sweep, float w, int argb) { cover(l - w, t - w, r + w, b + w); }
        public void strokeLine(float x1, float y1, float x2, float y2, float w, int argb) {
            cover(Math.min(x1, x2) - w / 2, Math.min(y1, y2) - w / 2, Math.max(x1, x2) + w / 2, Math.max(y1, y2) + w / 2);
        }
        public void fillVerticalGradient(float l, float t, float r, float b, int[] argbs, float[] shares) { cover(l, t, r, b); }
        public void fillGlow(float cx, float cy, float r, int argb) { fillCircle(cx, cy, r, argb); }
        public void fillBall(float cx, float cy, float r, float lightX, float lightY, int litArgb, int shadeArgb) { fillCircle(cx, cy, r, litArgb); }
    }

    /**
     * How far the music notes may rise above the figure's room, in house widths: they play only in the screensaver's
     * dances, where the scene has room around the figure, and reach about 0.0092 higher just before each third of
     * their cycle, as a note starts over.
     */
    static final float NOTES_ABOVE_THE_FIGURE = 0.0095f;

    /**
     * Every accent draws something and stays in the figure's room at every moment of its cycle, so nothing is cut off at
     * the voice skin's size; the music notes alone may rise {@link #NOTES_ABOVE_THE_FIGURE} above it. The accents come
     * from the pose itself (PoseTest.accentsOf), so a new one is checked here without touching the test.
     */
    static void everyAccentStaysInsideTheFigure() {
        CasitaRenderer renderer = new CasitaRenderer();
        CasitaStyle style = CasitaStyle.of(0xFF112233);
        float halfWidth = CasitaGeometry.FIGURE_WIDTH / 2, middle = -CasitaGeometry.FIGURE_DROP, halfHeight = CasitaGeometry.FIGURE_HEIGHT / 2;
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
                assert extent.left >= -halfWidth && extent.right <= halfWidth
                        : accent + " inside sideways at " + cycle + ": " + extent.left + ", " + extent.right;
                assert extent.top >= middle - halfHeight - above && extent.bottom <= middle + halfHeight
                        : accent + " inside up and down at " + cycle + ": " + extent.top + ", " + extent.bottom;
            }
        }
    }

    /** The board shows its maple edge upright, its bright bottom and its grip tape on its sides, and four wheels; none without one. */
    static void drawsTheSkateboard() {
        CasitaRenderer renderer = new CasitaRenderer();
        CasitaStyle style = CasitaStyle.of(0xFF112233);
        Recorder upright = new Recorder();
        renderer.draw(upright, Pose.NEUTRAL.toBuilder().skateboard(Skateboard.of(1, 0, 0, 0, 0)).build(), style, 0, 0, 10);
        assert inColor(upright, "line", CasitaStyle.BOARD_EDGE) == 3 && inColor(upright, "oval", CasitaStyle.BOARD_WHEEL) == 4 : upright.calls;
        assert inColor(upright, "line", CasitaStyle.BOARD_GRIP) == 0 && inColor(upright, "line", CasitaStyle.BOARD_BOTTOM) == 0 : "only the edge upright";
        assert upright.calls.indexOf("outline FF112233") > upright.calls.lastIndexOf("line " + Recorder.hex(CasitaStyle.BOARD_EDGE)) : "the house stands in front of it";
        assert upright.depth == 0;
        Recorder bottom = new Recorder(), grip = new Recorder();
        renderer.draw(bottom, Pose.NEUTRAL.toBuilder().skateboard(Skateboard.of(1, 0, 0, 0, 0.25f)).build(), style, 0, 0, 10);
        renderer.draw(grip, Pose.NEUTRAL.toBuilder().skateboard(Skateboard.of(1, 0, 0, 0, 0.75f)).build(), style, 0, 0, 10);
        assert inColor(bottom, "line", CasitaStyle.BOARD_BOTTOM) == 3 && inColor(bottom, "line", CasitaStyle.BOARD_GRIP) == 0 : bottom.calls;
        assert inColor(grip, "line", CasitaStyle.BOARD_GRIP) == 3 && inColor(grip, "line", CasitaStyle.BOARD_BOTTOM) == 0 : grip.calls;
        // Showing its bottom, the wheels point at the viewer and are drawn over the deck; showing its grip, they hide behind it.
        assert bottom.calls.lastIndexOf("oval " + Recorder.hex(CasitaStyle.BOARD_WHEEL)) > bottom.calls.indexOf("line " + Recorder.hex(CasitaStyle.BOARD_BOTTOM));
        assert grip.calls.indexOf("oval " + Recorder.hex(CasitaStyle.BOARD_WHEEL)) < grip.calls.indexOf("line " + Recorder.hex(CasitaStyle.BOARD_EDGE));
        Recorder none = new Recorder();
        renderer.draw(none, Pose.NEUTRAL.toBuilder().skateboard(Skateboard.of(0.005f, 0, 0, 0, 0)).build(), style, 0, 0, 10);
        assert none.calls.size() == 4 : "nothing for a board that is not showing: " + none.calls;
    }

    /**
     * The legs: two legs with white socks behind the house, two black shoes on the resting floor while the house stands
     * on them, and a shoe up on its toe reaches above the floor; nothing without legs.
     */
    static void drawsTheLegs() {
        CasitaRenderer renderer = new CasitaRenderer();
        CasitaStyle style = CasitaStyle.of(0xFF112233);
        Pose standing = Pose.NEUTRAL.toBuilder().offset(0, -Legs.liftAt(1))
                .legs(Legs.of(1, 1, Foot.of(Legs.hipX(-1, 1), 0), Foot.of(Legs.hipX(1, 1), 0))).build();
        Recorder recorder = new Recorder();
        renderer.draw(recorder, standing, style, 0, 0, 10);
        assert inColor(recorder, "line", CasitaStyle.legColorOf(style.bodyColorAt(0))) == 4 && inColor(recorder, "line", CasitaStyle.SOCK_COLOR) == 2 : recorder.calls;
        assert inColor(recorder, "roundRect", CasitaStyle.SHOE_COLOR) == 2 : recorder.calls;
        assert recorder.calls.indexOf("outline FF112233") > recorder.calls.lastIndexOf("roundRect " + Recorder.hex(CasitaStyle.SHOE_COLOR)) : "behind the house";
        assert recorder.depth == 0;
        Extent flat = new Extent();
        renderer.draw(flat, standing, style, 0, 0, 1);
        assert Math.abs(flat.bottom - CasitaGeometry.FLOOR_Y) < 1e-3f : "the shoes stand on the floor: " + flat.bottom;
        Recorder none = new Recorder();
        renderer.draw(none, Pose.NEUTRAL.toBuilder().legs(Legs.of(0.005f, 1, Foot.AT_REST, Foot.AT_REST)).build(), style, 0, 0, 10);
        assert none.calls.size() == 4 : "nothing for legs that are not showing: " + none.calls;
        assert CasitaStyle.legColorOf(style.bodyColorAt(0)) != style.bodyColorAt(0)
                && CasitaStyle.legColorOf(style.bodyColorAt(1)) != CasitaStyle.legColorOf(style.bodyColorAt(0)) : "a shade of the house, grey as it sleeps";
        // The toe stand lifts the house a little less than the drawn ankles rise, so the legs reach with soft knees.
        float rise = LegsRenderer.ankleRiseOnToes();
        assert rise >= Legs.TOE_STAND_RISE && rise < Legs.TOE_STAND_RISE + 0.01f
                : "the drawn ankle rises a little more than the house on its toes, so the knees stay soft: " + rise + " against " + Legs.TOE_STAND_RISE;
    }

    /**
     * A point of the body lies in the scene just where the body draws it, bent, bowed or straight: the hips stay on the
     * leaning, stretched floor, and a feature entered at its place sits on the bent body, turned as the body turns there.
     */
    static void bodyFramePlacesPointsWhereItDrawsThem() {
        Pose straight = Pose.NEUTRAL.toBuilder().tilt(12).offset(0.1f, -0.2f).scale(0.7f, 1.1f).build();
        Pose bent = straight.toBuilder().bend(-15).scale(1.3f, 0.6f).build();
        for (Pose pose : new Pose[] {straight, bent}) {
            BodyFrame frame = new BodyFrame(pose, 3, 4, 2);
            BentAxis axis = frame.shape().axis();
            for (float[] point : new float[][] {{-Legs.HIP_X, Legs.HIP_UP}, {Legs.HIP_X, Legs.HIP_UP}, {0.4f, 0.5f}, {0, 0}}) {
                float bodyX = point[0], aboveFloor = point[1], y = CasitaGeometry.FLOOR_Y - aboveFloor;
                TurnedExtent drawn = new TurnedExtent(), placed = new TurnedExtent(), riding = new TurnedExtent();
                frame.enter(drawn);
                drawn.point(axis.x(bodyX, y), axis.y(bodyX, y));
                frame.enterScene(placed);
                placed.point(frame.sceneX(bodyX, aboveFloor), frame.sceneY(bodyX, aboveFloor));
                assert Math.abs(drawn.left - placed.left) < 1e-4f && Math.abs(drawn.top - placed.top) < 1e-4f
                        : "same place: " + drawn.left + ", " + drawn.top + " and " + placed.left + ", " + placed.top;
                frame.enter(riding);
                frame.enterAt(riding, bodyX, y);
                riding.point(bodyX, y);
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
        assert Legs.hipX(1, 0.7f) == Legs.hipBodyX(1) * 0.7f && Legs.hipX(-1, 1) == Legs.hipBodyX(-1) && Legs.hipBodyX(-1) == -Legs.HIP_X;
        assert Legs.liftAt(0) == 0 && Legs.liftAt(1) == Legs.STANDING_HEIGHT : "full legs lift the house to its standing height";
        boolean refused = false;
        try { Legs.hipX(0, 1); } catch (IllegalArgumentException expected) { refused = true; }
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
                            float x = lash[end], y = lash[end + 1], room = Float.MAX_VALUE;
                            for (int i = 0; i < walls.length; i += 2) room = Math.min(room, (float) Math.hypot(walls[i] - x, walls[i + 1] - y));
                            assert room > 0.03f && Math.abs(x) < 0.5f : "clear of the walls, bent " + bend + ": " + room;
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

    /** However far the body bends either way, the thought bubbles hang off the roof and never sink into it. */
    static void theThoughtsStayClearOfTheBentRoof() {
        for (float bend = -Pose.MAX_BEND; bend <= Pose.MAX_BEND; bend += 2) {
            for (float counterBend = -Pose.MAX_COUNTER_BEND; counterBend <= Pose.MAX_COUNTER_BEND; counterBend += 5) {
                Pose pose = Pose.NEUTRAL.toBuilder().bend(bend).counterBend(counterBend).thoughts(1, 0.25f).build();
                TurnedExtent painter = new TurnedExtent();
                new CasitaRenderer().draw(painter, pose, CasitaStyle.of(0xFF112233), 0, 0, 1);
                float[] outline = HouseShape.of(pose).points();
                assert painter.circles.size() == 3 : "three bubbles: " + painter.circles.size();
                for (float[] bubble : painter.circles) assert !inside(outline, bubble[0], bubble[1]) : "bubble in the roof at bend " + bend + ", " + counterBend + ": "
                         + bubble[0] + ", " + bubble[1];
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

    /** Whether x, y lies inside the polygon {@code outline}, as x, y pairs. */
    static boolean inside(float[] outline, float x, float y) {
        boolean in = false;
        for (int i = 0, n = outline.length / 2, j = n - 1; i < n; j = i++) {
            float xi = outline[2 * i], yi = outline[2 * i + 1], xj = outline[2 * j], yj = outline[2 * j + 1];
            if ((yi > y) != (yj > y) && x < (xj - xi) * (y - yi) / (yj - yi) + xi) in = !in;
        }
        return in;
    }

    /** Upright the wheels stand on the floor; turning through a kickflip and rolled aside, the board stays in the figure's room. */
    static void skateboardStaysInsideTheFigure() {
        CasitaRenderer renderer = new CasitaRenderer();
        CasitaStyle style = CasitaStyle.of(0xFF112233);
        Extent resting = new Extent();
        renderer.draw(resting, Pose.NEUTRAL.toBuilder().skateboard(Skateboard.of(1, 0, 0, 0, 0)).build(), style, 0, 0, 1);
        assert Math.abs(resting.bottom - CasitaGeometry.FLOOR_Y) < 1e-4f : "on its wheels on the floor: " + resting.bottom;
        float halfWidth = CasitaGeometry.FIGURE_WIDTH / 2, middle = -CasitaGeometry.FIGURE_DROP, halfHeight = CasitaGeometry.FIGURE_HEIGHT / 2;
        for (float x : new float[] {-0.2f, 0, 0.2f}) {
            for (int step = 0; step <= 100; step++) {
                Extent extent = new Extent();
                renderer.draw(extent, Pose.NEUTRAL.toBuilder().skateboard(Skateboard.of(1, x, -0.03f, 0, step / 100f)).build(), style, 0, 0, 1);
                assert extent.left >= -halfWidth && extent.right <= halfWidth : "inside sideways: " + extent.left + ", " + extent.right;
                assert extent.bottom <= middle + halfHeight : "inside below: " + extent.bottom;
            }
        }
    }

    /**
     * The extent of the board and the house, turned, leaning and tipped as they are drawn; the face and the accents
     * drawn after the house are left out, as they stay on it or are measured on their own.
     */
    static final class TurnedExtent implements Painter, PathSink {
        float left = Float.MAX_VALUE, top = Float.MAX_VALUE, right = -Float.MAX_VALUE, bottom = -Float.MAX_VALUE;
        private final java.util.ArrayDeque<float[]> saved = new java.util.ArrayDeque<>();
        // The transform maps x, y to a * x + c * y + tx, b * x + d * y + ty.
        private float a = 1, b, c, d = 1, tx, ty;
        private boolean houseDrawn;
        /** For each oval filled: where its middle lands and how far it is turned, in degrees. */
        final List<float[]> ovals = new ArrayList<>();
        /** For each circle filled: where its middle lands. */
        final List<float[]> circles = new ArrayList<>();
        /** For each line stroked: where its two ends land, x1, y1, x2, y2. */
        final List<float[]> lines = new ArrayList<>();
        public void save() { saved.push(new float[] {a, b, c, d, tx, ty}); }
        public void restore() { float[] t = saved.pop(); a = t[0]; b = t[1]; c = t[2]; d = t[3]; tx = t[4]; ty = t[5]; }
        public void translate(float dx, float dy) { tx += a * dx + c * dy; ty += b * dx + d * dy; }
        public void rotate(float degrees) {
            float cos = (float) Math.cos(Math.toRadians(degrees)), sin = (float) Math.sin(Math.toRadians(degrees));
            float na = a * cos + c * sin, nb = b * cos + d * sin, nc = -a * sin + c * cos, nd = -b * sin + d * cos;
            a = na; b = nb; c = nc; d = nd;
        }
        public void scale(float sx, float sy) { a *= sx; b *= sx; c *= sy; d *= sy; }
        void point(float x, float y) {
            if (houseDrawn) return;
            float px = a * x + c * y + tx, py = b * x + d * y + ty;
            left = Math.min(left, px); right = Math.max(right, px); top = Math.min(top, py); bottom = Math.max(bottom, py);
        }
        void box(float l, float t, float r, float bt) { point(l, t); point(r, t); point(l, bt); point(r, bt); }
        public void fillOutline(Outline outline, int argb) { if (!houseDrawn) outline.trace(this); houseDrawn = true; }
        public void fillOutlineGradient(Outline outline, float fromX, float fromY, int fromArgb, float toX, float toY, int toArgb) { fillOutline(outline, fromArgb); }
        public void fillOutlineGradient(Outline outline, float fromX, float fromY, float toX, float toY, int[] argbs, float[] shares) { fillOutline(outline, argbs[0]); }
        public void moveTo(float x, float y) { point(x, y); }
        public void lineTo(float x, float y) { point(x, y); }
        public void quadTo(float controlX, float controlY, float x, float y) { point(controlX, controlY); point(x, y); }
        public void close() {}
        public void fillCircle(float cx, float cy, float r, int argb) {
            circles.add(new float[] {a * cx + c * cy + tx, b * cx + d * cy + ty});
            box(cx - r, cy - r, cx + r, cy + r);
        }
        public void fillOval(float l, float t, float r, float bt, int argb) {
            float x = (l + r) / 2, y = (t + bt) / 2;
            ovals.add(new float[] {a * x + c * y + tx, b * x + d * y + ty, (float) Math.toDegrees(Math.atan2(b, a))});
            box(l, t, r, bt);
        }
        public void fillRoundRect(float l, float t, float r, float bt, float radius, int argb) { box(l, t, r, bt); }
        public void fillArc(float l, float t, float r, float bt, float start, float sweep, int argb) { box(l, t, r, bt); }
        public void strokeArc(float l, float t, float r, float bt, float start, float sweep, float w, int argb) { box(l - w, t - w, r + w, bt + w); }
        public void strokeLine(float x1, float y1, float x2, float y2, float w, int argb) {
            lines.add(new float[] {a * x1 + c * y1 + tx, b * x1 + d * y1 + ty, a * x2 + c * y2 + tx, b * x2 + d * y2 + ty});
            box(Math.min(x1, x2) - w / 2, Math.min(y1, y2) - w / 2, Math.max(x1, x2) + w / 2, Math.max(y1, y2) + w / 2);
        }
        public void fillVerticalGradient(float l, float t, float r, float bt, int[] argbs, float[] shares) {}
        public void fillGlow(float cx, float cy, float r, int argb) { fillCircle(cx, cy, r, argb); }
        public void fillBall(float cx, float cy, float r, float lightX, float lightY, int litArgb, int shadeArgb) { fillCircle(cx, cy, r, litArgb); }
    }

    /** Somersaulting, riding, flipping or tipped nose up in the ollie, or moonwalking on its legs, the house and its props stay in the figure's room in every frame. */
    static void actsThatLeaveTheFloorStayInsideTheFigure() {
        CasitaRenderer renderer = new CasitaRenderer();
        CasitaStyle style = CasitaStyle.of(0xFF112233);
        float halfWidth = CasitaGeometry.FIGURE_WIDTH / 2, middle = -CasitaGeometry.FIGURE_DROP, halfHeight = CasitaGeometry.FIGURE_HEIGHT / 2;
        for (Trick trick : new Trick[] {Trick.FLIP, Trick.KICKFLIP, Trick.OLLIE, Trick.MOONWALK}) {
            for (ShowFrame frame : new ActStage(trick, new Random(4), 16).act()) {
                TurnedExtent extent = new TurnedExtent();
                renderer.draw(extent, frame.pose(), style, 0, 0, 1);
                assert extent.left >= -halfWidth && extent.right <= halfWidth : trick + " inside sideways: " + extent.left + ", " + extent.right;
                assert extent.top >= middle - halfHeight && extent.bottom <= middle + halfHeight
                        : trick + " inside up and down: " + extent.top + ", " + extent.bottom;
            }
        }
    }

    /** Wherever an act keeps the house in the figure's room standing straight, it keeps it there bent too. */
    static void bendingActsStayWhereTheyFit() {
        int bent = 0;
        for (Trick trick : Trick.values()) {
            for (ShowFrame frame : new ActStage(trick, new Random(4), 16).act()) {
                if (frame.pose().bend() == 0 && frame.pose().counterBend() == 0) continue;
                bent++;
                fitsBentWhereItFitsStraight(trick.toString(), frame.pose());
            }
        }
        assert bent > 100 : "the acts bend: " + bent;
    }

    /** Bending and swaying through every gesture, loud or quiet, the house stays in the figure's room where it did straight. */
    static void gesturesBendOnlyWhereTheyFit() {
        for (Phase phase : Phase.values()) {
            for (float level : new float[] {0, 1}) {
                CasitaAnimator animator = new CasitaAnimator(new Random(7));
                for (long ms = 0; ms < 20_000; ms += 16) fitsBentWhereItFitsStraight(phase + " at " + ms, animator.poseAt(ms, phase, level, MouthDrive.VOICE_LEVEL));
            }
        }
    }

    /**
     * On each side, the house in {@code pose} stays in the figure's room, within a rounding too small to see, unless it
     * already leaves it standing straight.
     */
    private static void fitsBentWhereItFitsStraight(String what, Pose pose) {
        float halfWidth = CasitaGeometry.FIGURE_WIDTH / 2, top = -CasitaGeometry.FIGURE_DROP - CasitaGeometry.FIGURE_HEIGHT / 2;
        float bottom = top + CasitaGeometry.FIGURE_HEIGHT, unseen = 1e-4f;
        TurnedExtent curved = new TurnedExtent(), straight = new TurnedExtent();
        CasitaRenderer renderer = new CasitaRenderer();
        CasitaStyle style = CasitaStyle.of(0xFF112233);
        renderer.draw(curved, pose, style, 0, 0, 1);
        renderer.draw(straight, pose.toBuilder().bend(0).counterBend(0).build(), style, 0, 0, 1);
        assert curved.left >= -halfWidth - unseen || straight.left < -halfWidth : what + " left: " + curved.left;
        assert curved.right <= halfWidth + unseen || straight.right > halfWidth : what + " right: " + curved.right;
        assert curved.top >= top - unseen || straight.top < top : what + " top: " + curved.top;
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
        assert CasitaStyle.of(0xFF112233).bodyColorAt(1) == CasitaStyle.SLEEPING_BODY_COLOR;
    }

    static boolean near(float a, float b) { return Math.abs(a - b) < 1e-3f; }
}
