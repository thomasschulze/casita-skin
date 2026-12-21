// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Pose;
import io.github.thomasschulze.casita.animation.Skateboard;
import java.util.ArrayList;
import java.util.List;

/** The board the house rides, seen from the side and a little from above, however far it has turned about its long axis. */
public final class SkateboardTest {
    private static final CasitaStyle STYLE = CasitaStyle.of(CasitaRendererTest.BODY);

    public static void main(String[] args) {
        itsTapeAndBottomShineTowardTheLight();
        theSheenMovesOverAsTheLightPasses();
        standingItShowsItsGripAndTurnedItsGraphic();
        theHouseStandsInFrontOfItInItsShadow();
        itsWheelsTurnAsFarAsItRolls();
        itTurnsThroughAKickflipWithoutAJump();
        itStandsOnTheFloorAndFitsTheFigure();
        theNightDarkensIt();
        aBoardThatIsGoneDrawsNothing();
        System.out.println("SkateboardTest passed");
    }

    private static Pose on(Skateboard board) { return Pose.NEUTRAL.toBuilder().offset(0, -Skateboard.STANDING_HEIGHT).skateboard(board).build(); }

    private static PlacedFills drawn(Pose pose) {
        PlacedFills fills = new PlacedFills();
        new CasitaRenderer().draw(fills, pose, STYLE, 0, 0, 1);
        assert fills.depth == 0 : "every save is restored";
        return fills;
    }

    private static List<PlacedFills.Fill> in(PlacedFills drawn, int color) {
        List<PlacedFills.Fill> fills = new ArrayList<>();
        for (PlacedFills.Fill fill : drawn.fills) if (fill.isIn(color)) fills.add(fill);
        return fills;
    }

    private static double area(PlacedFills drawn, int color) { return in(drawn, color).stream().mapToDouble(PlacedFills.Fill::area).sum(); }

    static void standingItShowsItsGripAndTurnedItsGraphic() {
        PlacedFills upright = drawn(on(Skateboard.of(1, 0, 0, 0, 0))), over = drawn(on(Skateboard.of(1, 0, 0, 0, 0.5f)));
        assert in(upright, CasitaStyle.BOARD_GRIP).size() == 1 && in(upright, CasitaStyle.BOARD_BOTTOM).isEmpty() : "from above, standing on its wheels, its grip tape: " + upright.calls;
        assert in(over, CasitaStyle.BOARD_BOTTOM).size() == 1 && in(over, CasitaStyle.BOARD_GRIP).isEmpty() : "upside down, its graphic: " + over.calls;
        PlacedFills.Fill grip = in(upright, CasitaStyle.BOARD_GRIP).get(0);
        assert grip.width() > 2 * CasitaGeometry.HALF_WIDTH + 0.1f : "its nose and its tail reach out beside the house: " + grip.width();
        assert in(upright, CasitaStyle.BOARD_WHEEL).size() >= 4 && in(upright, CasitaStyle.BOARD_PLY).size() == 1 : "four wheels, and a dyed ply in the maple";
        // The trucks and wheels hang under the deck: hidden behind it from above, in front of it from below.
        assert lastOf(upright, CasitaStyle.BOARD_WHEEL) < firstOf(upright, CasitaStyle.BOARD_GRIP) && firstOf(over, CasitaStyle.BOARD_WHEEL) > firstOf(over, CasitaStyle.BOARD_BOTTOM);
    }

    /** The grip tape's sheen and the bright bottom's lit end lie toward the light, from whichever side it comes. */
    static void itsTapeAndBottomShineTowardTheLight() {
        for (int side = -1; side <= 1; side += 2) {
            PropLight light = PropLight.of(STYLE.withSoftLight(true), HouseLight.toward(side, -1, 0xFFFFFFFF, 1, 1, 0xFF9DB4E0));
            // The tape's stops run from the tail on the left to the nose, the bottom's from the right to the left.
            float sheen = brightest(stops(on(Skateboard.of(1, 0, 0, 0, 0)), light, SkateboardRenderer.GRIP_SHARES.length), true);
            float shade = brightest(stops(on(Skateboard.of(1, 0, 0, 0, 0.5f)), light, SkateboardRenderer.GRAPHIC_SHARES.length), false);
            assert side > 0 ? sheen > 0.5f : sheen < 0.5f : "the sheen toward the light from " + side + ": " + sheen;
            assert side > 0 ? shade > 0.5f : shade < 0.5f : "the bottom's shade away from the light from " + side + ": " + shade;
        }
    }

    /** As the light passes over the house, from a little left to a little right, the sheen and the shade move over without a jump. */
    static void theSheenMovesOverAsTheLightPasses() {
        List<String[]> grip = null, bottom = null;
        for (int step = -40; step <= 40; step++) {
            PropLight light = PropLight.of(STYLE.withSoftLight(true), HouseLight.toward(step / 100f, -1, 0xFFFFFFFF, 1, 1, 0xFF9DB4E0));
            List<String[]> tape = stops(on(Skateboard.of(1, 0, 0, 0, 0)), light, SkateboardRenderer.GRIP_SHARES.length);
            List<String[]> under = stops(on(Skateboard.of(1, 0, 0, 0, 0.5f)), light, SkateboardRenderer.GRAPHIC_SHARES.length);
            if (grip != null) {
                assert near(grip, tape) : "the tape's sheen moves over smoothly at " + step / 100f;
                assert near(bottom, under) : "the bottom's shade moves over smoothly at " + step / 100f;
            }
            grip = tape;
            bottom = under;
        }
    }

    /** Whether each stop of {@code a} has about the color of the same stop of {@code b}: no channel a sixteenth apart. */
    private static boolean near(List<String[]> a, List<String[]> b) {
        for (int i = 0; i < a.size(); i++) {
            int x = (int) Long.parseLong(a.get(i)[1], 16), y = (int) Long.parseLong(b.get(i)[1], 16);
            for (int shift = 0; shift < 32; shift += 8) if (Math.abs((x >>> shift & 0xFF) - (y >>> shift & 0xFF)) > 16) return false;
        }
        return true;
    }

    /** The stops of the one gradient of {@code count} stops drawn for {@code pose} in {@code light}: share, color. */
    private static List<String[]> stops(Pose pose, PropLight light, int count) {
        CasitaRendererTest.Recorder recorder = new CasitaRendererTest.Recorder();
        new SkateboardRenderer().draw(recorder, pose, light, 0, 0, 1);
        List<String[]> found = new ArrayList<>();
        for (String call : recorder.calls) {
            String[] parts = call.split(" ");
            if (!parts[0].equals("shaded") || parts.length != 2 * count - 1) continue;
            assert found.isEmpty() : "one gradient of " + count + " stops: " + recorder.calls;
            found.add(new String[] {"0", parts[1]});
            for (int i = 2; i < parts.length - 1; i += 2) found.add(new String[] {parts[i], parts[i + 1]});
            found.add(new String[] {"1", parts[parts.length - 1]});
        }
        assert !found.isEmpty() : "a gradient of " + count + " stops: " + recorder.calls;
        return found;
    }

    /** The share of the brightest stop, or of the darkest. */
    private static float brightest(List<String[]> stops, boolean brightest) {
        float share = 0, best = brightest ? -1 : 2;
        for (String[] stop : stops) {
            float luminance = Colors.luminance((int) Long.parseLong(stop[1], 16));
            if (brightest ? luminance > best : luminance < best) {
                best = luminance;
                share = Float.parseFloat(stop[0]);
            }
        }
        return share;
    }

    private static int firstOf(PlacedFills drawn, int color) { return drawn.fills.indexOf(in(drawn, color).get(0)); }
    private static int lastOf(PlacedFills drawn, int color) { return drawn.fills.lastIndexOf(in(drawn, color).get(in(drawn, color).size() - 1)); }

    static void theHouseStandsInFrontOfItInItsShadow() {
        PlacedFills standing = drawn(on(Skateboard.of(1, 0, 0, 0, 0)));
        assert firstOf(standing, CasitaRendererTest.BODY) > lastOf(standing, CasitaStyle.BOARD_GRIP) : "the house stands in front of it";
        float before = Float.NaN;
        for (float lift = 0; lift < 0.12f; lift += 0.01f) {
            Pose pose = Pose.NEUTRAL.toBuilder().offset(0, -Skateboard.STANDING_HEIGHT - lift).skateboard(Skateboard.of(1, 0, 0, 0, 0)).build();
            float shadow = 0;
            for (PlacedFills.Fill glow : drawn(pose).of(PlacedFills.Kind.GLOW)) shadow = Math.max(shadow, glow.alpha());
            assert lift > 0 || shadow > 0.25f : "its shadow lies on the deck: " + shadow;
            assert lift == 0 || shadow <= before && before - shadow < 0.15f : "and fades as it lifts off: " + shadow + " after " + before;
            before = shadow;
        }
        assert before == 0 : "high up there is none left: " + before;
    }

    /** A wheel rolls: its mark goes round by the way it covers over its radius, clockwise to the right. */
    static void itsWheelsTurnAsFarAsItRolls() {
        float step = 0.004f;
        double before = markAngle(0);
        for (float x = step; x < 0.2f; x += step) {
            double now = markAngle(x), turned = Math.IEEEremainder(now - before, 2 * Math.PI / 3);
            assert Math.abs(turned - step / SkateboardRenderer.WHEEL_RADIUS) < 0.01 : "turned " + turned + " at " + x;
            before = now;
        }
    }

    /** How far the first wheel's mark has gone round, up to a third of a turn, as its three parts look alike. */
    private static double markAngle(float offsetX) {
        PlacedFills drawn = drawn(on(Skateboard.of(1, offsetX, 0, 0, 0)));
        List<PlacedFills.Fill> marks = in(drawn, CasitaStyle.BOARD_WHEEL_MARK);
        assert marks.size() == 12 : "three parts to each wheel's mark, as more would seem to turn backwards: " + marks.size();
        float x = (marks.get(0).x() + marks.get(1).x() + marks.get(2).x()) / 3, y = (marks.get(0).y() + marks.get(1).y() + marks.get(2).y()) / 3;
        return Math.atan2((marks.get(0).y() - y) / Math.cos(Math.toRadians(BoardView.CAMERA_DEGREES)), marks.get(0).x() - x);
    }

    static void itTurnsThroughAKickflipWithoutAJump() {
        int[] materials = {CasitaStyle.BOARD_GRIP, CasitaStyle.BOARD_BOTTOM, CasitaStyle.BOARD_PLY, CasitaStyle.BOARD_TRUCK, CasitaStyle.BOARD_WHEEL};
        double[] before = null;
        CasitaRendererTest.Extent reached = null;
        double mostGrip = 0, mostBottom = 0;
        for (int step = 0; step <= 720; step++) {
            Pose pose = on(Skateboard.of(1, 0, 0, 0, step / 720f));
            PlacedFills drawn = drawn(pose);
            double[] now = new double[materials.length];
            for (int i = 0; i < materials.length; i++) now[i] = area(drawn, materials[i]);
            CasitaRendererTest.Extent reaches = new CasitaRendererTest.Extent();
            new SkateboardRenderer().draw(reaches, pose, PropLight.of(STYLE, HouseLight.TOP_RIGHT), 0, 0, 1);
            for (int i = 0; before != null && i < now.length; i++) assert Math.abs(now[i] - before[i]) < 0.006 : "a jump in " + Integer.toHexString(materials[i]) + " at " + step + ": " + before[i] + " to " + now[i];
            if (reached != null) assert Math.abs(reaches.top - reached.top) < 0.005f && Math.abs(reaches.bottom - reached.bottom) < 0.005f : "its edge jumps at " + step;
            before = now;
            reached = reaches;
            mostGrip = Math.max(mostGrip, now[0]);
            mostBottom = Math.max(mostBottom, now[1]);
        }
        assert mostGrip > 0.17 && mostBottom > 0.17 : "it shows all of either side on its way round: " + mostGrip + ", " + mostBottom;
    }

    static void itStandsOnTheFloorAndFitsTheFigure() {
        CasitaRendererTest.Extent resting = new CasitaRendererTest.Extent();
        new SkateboardRenderer().draw(resting, on(Skateboard.of(1, 0, 0, 0, 0)), PropLight.of(STYLE, HouseLight.TOP_RIGHT), 0, 0, 1);
        assert Math.abs(resting.bottom - CasitaGeometry.FLOOR_Y) < 1e-3f : "on its near wheels on the floor: " + resting.bottom;
        for (float x : new float[] {-0.2f, 0, 0.2f}) {
            for (int step = 0; step <= 100; step++) {
                CasitaRendererTest.Extent extent = new CasitaRendererTest.Extent();
                new SkateboardRenderer().draw(extent, on(Skateboard.of(1, x, -0.03f, 0, step / 100f)), PropLight.of(STYLE, HouseLight.TOP_RIGHT), 0, 0, 1);
                extent.assertInsideTheFigure("rolled aside " + x + " and turned " + step + " %", 0);
            }
        }
    }

    static void theNightDarkensIt() {
        CasitaStyle soft = STYLE.withSoftLight(true);
        PropLight day = PropLight.of(soft, HouseLight.TOP_RIGHT), night = PropLight.of(soft, LightTintTest.moonlight(HourLight.NIGHT_EXPOSURE));
        PlacedFills byDay = new PlacedFills(), byNight = new PlacedFills();
        new SkateboardRenderer().draw(byDay, on(Skateboard.of(1, 0, 0, 0, 0)), day, 0, 0, 1);
        new SkateboardRenderer().draw(byNight, on(Skateboard.of(1, 0, 0, 0, 0)), night, 0, 0, 1);
        assert byDay.fills.size() == byNight.fills.size();
        for (int i = 0; i < byDay.fills.size(); i++) {
            float sunlit = Colors.luminance(byDay.fills.get(i).from), moonlit = Colors.luminance(byNight.fills.get(i).from);
            assert moonlit <= sunlit : "darker by night: " + byNight.fills.get(i);
        }
        assert !in(byNight, night.lit(CasitaStyle.BOARD_WHEEL)).isEmpty() : "its colors in the moon's light";
    }

    static void aBoardThatIsGoneDrawsNothing() {
        assert drawn(on(Skateboard.of(0.005f, 0, 0, 0, 0))).calls.size() == 4 : "only the house and its face";
    }
}
