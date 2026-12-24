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
        itsPartsArePaintedAsTheClouds();
        everyPartIsLitTowardTheLight();
        theLightMovesOverWithoutAJump();
        standingItShowsItsGripAndTurnedItsBottom();
        theHouseStandsInFrontOfItInItsShadow();
        itsWheelsTurnAsFarAsItRolls();
        itTurnsThroughAKickflipWithoutAJump();
        itStandsOnTheFloorAndFitsTheFigure();
        itGivesWhereItLands();
        theWheelsShowBelowTheDeck();
        theDeckIsThinBesideItsWheels();
        theNearWheelsShowAFaceANutAndItsBearing();
        theDeckShowsItsSevenPlies();
        theTrucksShowAPlateABushingAndAHanger();
        theTrucksAreBoltedThroughTheGrip();
        theNearWheelsStandApartWithoutAJumpInAKickflip();
        theNightDarkensIt();
        aLowSunGildsItsPartsTowardIt();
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

    /** The board alone, under a house standing on it, in {@code light}. */
    private static PlacedFills board(Skateboard board, PropLight light) {
        PlacedFills fills = new PlacedFills();
        new SkateboardRenderer().draw(fills, on(board), light, 0, 0, 1);
        assert fills.depth == 0 : "every save is restored";
        return fills;
    }

    private static List<PlacedFills.Fill> in(PlacedFills drawn, int color) {
        List<PlacedFills.Fill> fills = new ArrayList<>();
        for (PlacedFills.Fill fill : drawn.fills) if (fill.isIn(color)) fills.add(fill);
        return fills;
    }

    private static double area(PlacedFills drawn, int color) { return in(drawn, color).stream().mapToDouble(PlacedFills.Fill::area).sum(); }

    static void standingItShowsItsGripAndTurnedItsBottom() {
        PlacedFills upright = drawn(on(Skateboard.of(1, 0, 0, 0, 0))), over = drawn(on(Skateboard.of(1, 0, 0, 0, 0.5f)));
        assert in(upright, CasitaStyle.BOARD_GRIP).size() == 1 && in(upright, CasitaStyle.BOARD_BOTTOM).isEmpty() : "from above, standing on its wheels, its grip tape: " + upright.calls;
        assert in(over, CasitaStyle.BOARD_BOTTOM).size() == 1 && in(over, CasitaStyle.BOARD_GRIP).isEmpty() : "upside down, its bottom: " + over.calls;
        PlacedFills.Fill grip = in(upright, CasitaStyle.BOARD_GRIP).get(0);
        assert grip.width() > 2 * CasitaGeometry.HALF_WIDTH + 0.1f : "its nose and its tail reach out beside the house: " + grip.width();
        PropLight flat = PropLight.of(STYLE, HouseLight.TOP_RIGHT);
        assert in(upright, CasitaStyle.BOARD_WHEEL).size() == 2 && in(upright, flat.shade(CasitaStyle.BOARD_WHEEL)).size() == 2
                && in(upright, CasitaStyle.BOARD_EDGE).size() == 1 && in(upright, CasitaStyle.BOARD_PLY).size() == 3
                : "four wheels, the near two showing their faces, and the maple deck with its plies";
        // The trucks and wheels hang under the deck: hidden behind it from above, in front of it from below.
        assert lastOf(upright, CasitaStyle.BOARD_WHEEL) < firstOf(upright, CasitaStyle.BOARD_GRIP) && firstOf(over, CasitaStyle.BOARD_WHEEL) > firstOf(over, CasitaStyle.BOARD_BOTTOM);
    }

    /** Every part is painted as a cloud's lobe is: one blend from its lit color to its shade, and the near wheels' faces a gleam each. */
    static void itsPartsArePaintedAsTheClouds() {
        PropLight light = PropLight.of(STYLE.withSoftLight(true), HouseLight.TOP_RIGHT);
        PlacedFills drawn = board(Skateboard.of(1, 0, 0, 0, 0), light);
        List<PlacedFills.Fill> parts = drawn.of(PlacedFills.Kind.SHADED);
        assert parts.size() == 5 + 2 * 10 : "the deck, its darker plies and its face; at each end two treads, the axle, plate, bushing and hanger, "
                + "and a wheel's face, its bearing, its nut and the nut's top: " + parts;
        for (PlacedFills.Fill part : parts) assert part.from != part.to : "each blends from its lit color to its shade: " + part;
        assert drawn.of(PlacedFills.Kind.OUTLINE).isEmpty() && drawn.of(PlacedFills.Kind.CIRCLE).isEmpty() && drawn.of(PlacedFills.Kind.BALL).isEmpty()
                : "no flat parts or bearings: " + drawn.fills;
        float wheel = Colors.luminance(light.lit(CasitaStyle.BOARD_WHEEL));
        List<PlacedFills.Fill> wheels = in(drawn, light.lit(CasitaStyle.BOARD_WHEEL)), gleams = new ArrayList<>();
        for (PlacedFills.Fill glow : drawn.of(PlacedFills.Kind.GLOW)) if (Colors.luminance(glow.from) > wheel) gleams.add(glow);
        assert wheels.size() == 2 && gleams.size() == 2 : "a gleam on each near wheel's face: " + gleams;
        for (int i = 0; i < 2; i++) {
            PlacedFills.Fill on = wheels.get(i), gleam = gleams.get(i);
            assert on.covers(gleam.x(), gleam.y()) && (gleam.x() - on.x()) * light.towardX() + (gleam.y() - on.y()) * light.towardY() > 0
                    : "inside its wheel, toward the light: " + gleam + " on " + on;
        }
    }

    /** Each part is lit on its side toward the light and shaded on the far one, from whichever side the light comes. */
    static void everyPartIsLitTowardTheLight() {
        for (int side = -1; side <= 1; side += 2) {
            PropLight light = PropLight.of(STYLE.withSoftLight(true), HouseLight.toward(side, -1, 0xFFFFFFFF, 1, 1, 0xFF9DB4E0));
            for (float roll : new float[] {0, 0.5f}) {
                PlacedFills drawn = board(Skateboard.of(1, 0, 0, 0, roll), light);
                for (PlacedFills.Fill part : drawn.of(PlacedFills.Kind.SHADED)) {
                    assert (part.startX - part.endX) * side > 0 && part.startY < part.endY : "lit toward the light from " + side + ": " + part;
                }
            }
        }
    }

    /** As the light passes over the house, from a little left to a little right, each part's light moves over without a jump. */
    static void theLightMovesOverWithoutAJump() {
        List<PlacedFills.Fill> before = null;
        for (int step = -40; step <= 40; step++) {
            PropLight light = PropLight.of(STYLE.withSoftLight(true), HouseLight.toward(step / 100f, -1, 0xFFFFFFFF, 1, 1, 0xFF9DB4E0));
            PlacedFills drawn = board(Skateboard.of(1, 0, 0, 0, 0), light);
            List<PlacedFills.Fill> now = drawn.of(PlacedFills.Kind.SHADED);
            for (int i = 0; before != null && i < now.size(); i++) {
                PlacedFills.Fill was = before.get(i), is = now.get(i);
                assert Math.hypot(is.startX - was.startX, is.startY - was.startY) < 0.01 && Math.hypot(is.endX - was.endX, is.endY - was.endY) < 0.01
                        : "part " + i + " moves its light over smoothly at " + step / 100f + ": " + was + " to " + is;
            }
            before = now;
        }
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
            for (PlacedFills.Fill glow : drawn(pose).of(PlacedFills.Kind.GLOW)) if (glow.isIn(CasitaStyle.CONTACT_SHADOW)) shadow = Math.max(shadow, glow.alpha());
            assert lift > 0 || shadow > 0.25f : "its shadow lies on the deck: " + shadow;
            assert lift == 0 || shadow <= before && before - shadow < 0.15f : "and fades as it lifts off: " + shadow + " after " + before;
            before = shadow;
        }
        assert before == 0 : "high up there is none left: " + before;
    }

    /** A wheel rolls: one faint soft mark on each goes round by the way it covers over its radius, clockwise to the right. */
    static void itsWheelsTurnAsFarAsItRolls() {
        int steps = 60;
        float step = (float) (2 * Math.PI * SkateboardRenderer.WHEEL_RADIUS / steps);
        float[][] at = new float[steps][];
        float x = 0, y = 0;
        for (int i = 0; i < steps; i++) {
            at[i] = markAt(i * step);
            x += at[i][0] / steps;
            y += at[i][1] / steps;
        }
        // Spread evenly round one turn, the mark's places have the middle of the wheel's face as their average.
        double before = Double.NaN;
        for (int i = 0; i < steps; i++) {
            double now = Math.atan2((at[i][1] - y) / Math.cos(Math.toRadians(BoardView.CAMERA_DEGREES)), at[i][0] - x);
            if (i > 0) {
                double turned = Math.IEEEremainder(now - before, 2 * Math.PI);
                assert Math.abs(turned - step / SkateboardRenderer.WHEEL_RADIUS) < 0.01 : "turned " + turned + " at " + i * step;
            }
            before = now;
        }
    }

    /** Where the first wheel's mark is, seen from the board, rolled {@code offsetX} along. */
    private static float[] markAt(float offsetX) {
        PlacedFills drawn = drawn(on(Skateboard.of(1, offsetX, 0, 0, 0)));
        List<PlacedFills.Fill> marks = in(drawn, PropLight.of(STYLE, HouseLight.TOP_RIGHT).shade(CasitaStyle.BOARD_WHEEL, SkateboardRenderer.MARK_DEPTH));
        assert marks.size() == 2 : "one mark on each near wheel's face: " + marks.size();
        assert marks.get(0).kind == PlacedFills.Kind.GLOW && marks.get(0).alpha() <= 0.5f : "soft and faint: " + marks.get(0);
        return new float[] {marks.get(0).x() - offsetX, marks.get(0).y()};
    }

    static void itTurnsThroughAKickflipWithoutAJump() {
        int[] materials = {CasitaStyle.BOARD_GRIP, CasitaStyle.BOARD_BOTTOM, CasitaStyle.BOARD_EDGE, CasitaStyle.BOARD_TRUCK, CasitaStyle.BOARD_WHEEL};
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

    /** Squashed, it is flatter and wider by as much, so it keeps its area, and still stands on its wheels on the floor. */
    static void itGivesWhereItLands() {
        PropLight light = PropLight.of(STYLE, HouseLight.TOP_RIGHT);
        PlacedFills firm = board(Skateboard.of(1, 0, 0, 0, 0), light), given = board(Skateboard.of(1, 0, 0, 0, 0, -0.1f), light);
        PlacedFills.Fill deck = in(firm, CasitaStyle.BOARD_EDGE).get(0), flat = in(given, CasitaStyle.BOARD_EDGE).get(0);
        assert Math.abs(flat.area() / deck.area() - 1) < 0.01 : "it keeps its area: " + flat.area() / deck.area();
        assert flat.width() > 1.05f * deck.width() && flat.top > deck.top + 0.005f : "flatter and wider: " + flat + " from " + deck;
        CasitaRendererTest.Extent resting = new CasitaRendererTest.Extent();
        new SkateboardRenderer().draw(resting, on(Skateboard.of(1, 0, 0, 0, 0, -0.1f)), light, 0, 0, 1);
        assert Math.abs(resting.bottom - CasitaGeometry.FLOOR_Y) < 1e-3f : "still on its wheels on the floor: " + resting.bottom;
    }

    /** The board stands high enough on its wheels that they show whole below the deck, the trucks between them. */
    static void theWheelsShowBelowTheDeck() {
        float clear = -BoardView.THICKNESS / 2 - (SkateboardRenderer.AXLE + SkateboardRenderer.WHEEL_RADIUS);
        assert clear > 0.025f && clear < 0.045f : "the wheels clear the deck's bottom far enough for the trucks to show, not far: " + clear;
    }

    /** The deck is thin beside its wheels: its edge shows less than a third of a wheel's height. */
    static void theDeckIsThinBesideItsWheels() {
        float edge = BoardView.THICKNESS * (float) Math.cos(Math.toRadians(BoardView.CAMERA_DEGREES));
        assert edge < 2 * SkateboardRenderer.WHEEL_RADIUS / 3 : "a thin deck: " + edge;
    }

    /** The wheels' treads among {@code drawn}: each blends into the deep shade of the treads. */
    private static List<PlacedFills.Fill> treads(PlacedFills drawn, PropLight light) {
        List<PlacedFills.Fill> treads = new ArrayList<>();
        int deep = light.shade(CasitaStyle.BOARD_WHEEL, SkateboardRenderer.TREAD_SHADE);
        for (PlacedFills.Fill part : drawn.of(PlacedFills.Kind.SHADED)) if (part.to == deep) treads.add(part);
        return treads;
    }

    /**
     * Each near wheel shows its round face, lit, over its tread in the shade, and in the middle of the face a dark bearing,
     * the hex nut on the axle and the nut's lit top, so it reads as a wheel on an axle and not as a blob; the far wheels
     * show only their tread, deeper in the shade.
     */
    static void theNearWheelsShowAFaceANutAndItsBearing() {
        PropLight light = PropLight.of(STYLE.withSoftLight(true), HouseLight.TOP_RIGHT);
        PlacedFills drawn = board(Skateboard.of(1, 0, 0, 0, 0), light);
        List<PlacedFills.Fill> faces = in(drawn, light.lit(CasitaStyle.BOARD_WHEEL)), bearings = in(drawn, light.shade(CasitaStyle.BOARD_PLATE)),
                tops = in(drawn, light.lit(CasitaStyle.BOARD_BOLT)), treads = treads(drawn, light);
        assert faces.size() == 2 && bearings.size() == 2 && tops.size() == 2 && treads.size() == 4 : "four treads, two faces, each with its bearing and nut: " + drawn.fills;
        for (int end = 0; end < 2; end++) {
            PlacedFills.Fill far = treads.get(2 * end), near = treads.get(2 * end + 1), face = faces.get(end), bearing = bearings.get(end), top = tops.get(end);
            PlacedFills.Fill nut = drawn.fills.get(drawn.fills.indexOf(top) - 1);
            assert drawn.fills.indexOf(near) < drawn.fills.indexOf(face) && drawn.fills.indexOf(face) < drawn.fills.indexOf(bearing)
                    && drawn.fills.indexOf(bearing) < drawn.fills.indexOf(nut) : "tread, face, bearing, nut: " + drawn.fills;
            assert nut.isIn(light.lit(CasitaStyle.BOARD_TRUCK)) && !nut.isRound() : "a hex nut: " + nut;
            assert face.covers(bearing.x(), bearing.y()) && bearing.width() < 0.5f * face.width() && Math.abs(bearing.x() - face.x()) < 0.01f * face.width()
                    : "the bearing in the middle of the face: " + bearing + " on " + face;
            assert nut.width() < bearing.width() && top.width() < nut.width() && bearing.covers(top.x(), top.y()) : "the nut on the bearing, its top on it: " + nut + ", " + top;
            assert (top.x() - nut.x()) * light.towardX() + (top.y() - nut.y()) * light.towardY() > 0 : "the nut's top toward the light: " + top + " on " + nut;
            assert Colors.luminance(face.from) > Colors.luminance(near.from) && Colors.luminance(near.from) > Colors.luminance(far.from)
                    : "the face lit, the near tread in the shade, the far one deeper: " + face + ", " + near + ", " + far;
        }
    }

    /**
     * The deck is pressed from seven maple plies, which show on its edge light and darker by turns: the outer ones and
     * those between are the deck's own maple, and the three darker ones bands over it along the edge that shows, one
     * ply apart, up from the bottom while its top shows and down from it while its bottom does.
     */
    static void theDeckShowsItsSevenPlies() {
        PropLight light = PropLight.of(STYLE, HouseLight.TOP_RIGHT);
        float ply = BoardView.THICKNESS / BoardView.PLIES * (float) Math.cos(Math.toRadians(BoardView.CAMERA_DEGREES));
        for (float roll : new float[] {0, 0.5f}) {
            PlacedFills drawn = board(Skateboard.of(1, 0, 0, 0, roll), light);
            PlacedFills.Fill deck = in(drawn, CasitaStyle.BOARD_EDGE).get(0);
            List<PlacedFills.Fill> bands = in(drawn, CasitaStyle.BOARD_PLY);
            assert bands.size() == BoardView.PLIES / 2 : "three darker plies: " + bands;
            for (int i = 0; i < bands.size(); i++) {
                PlacedFills.Fill band = bands.get(i);
                assert band.top >= deck.top - 1e-4f && band.bottom <= deck.bottom + 1e-4f : "on the deck's edge, rolled " + roll + ": " + band + " on " + deck;
                // The second, fourth and sixth ply from the bottom; upside down the bottom lies higher on the screen.
                float plies = (deck.bottom - band.bottom) / ply, expected = roll == 0 ? 2 * i + 1 : BoardView.PLIES - 2 - 2 * i;
                assert Math.abs(plies - expected) < 0.1f : "ply " + (2 * i + 2) + " from the bottom, rolled " + roll + ": " + plies + " plies up";
            }
        }
    }

    /**
     * Each truck shows its parts as a real one does from the side: the plate under the deck, the yellow bushing on its
     * kingpin, set in toward the middle of the board, and the metal hanger that runs from the bushing down and out to the
     * axle, the axle in its darker metal.
     */
    static void theTrucksShowAPlateABushingAndAHanger() {
        PropLight light = PropLight.of(STYLE, HouseLight.TOP_RIGHT);
        PlacedFills drawn = board(Skateboard.of(1, 0, 0, 0, 0), light);
        List<PlacedFills.Fill> bushings = in(drawn, CasitaStyle.BOARD_BUSHING), hangers = in(drawn, CasitaStyle.BOARD_TRUCK), faces = in(drawn, CasitaStyle.BOARD_WHEEL);
        assert bushings.size() == 2 && faces.size() == 2 : "two trucks: " + drawn.fills;
        for (int end = 0; end < 2; end++) {
            PlacedFills.Fill bushing = bushings.get(end), face = faces.get(end), hanger = hangers.get(2 * end), plate = drawn.fills.get(drawn.fills.indexOf(bushing) - 1);
            PlacedFills.Fill axle = drawn.fills.get(drawn.fills.indexOf(plate) - 1);
            assert plate.isIn(CasitaStyle.BOARD_PLATE) && axle.isIn(CasitaStyle.BOARD_PLATE) && drawn.fills.indexOf(hanger) == drawn.fills.indexOf(bushing) + 1
                    : "axle, plate, bushing, hanger: " + drawn.fills;
            assert Math.abs(bushing.x()) < Math.abs(face.x()) - 0.03f : "the kingpin set in toward the middle: " + bushing + " beside " + face;
            assert plate.bottom < bushing.y() && plate.width() > 2 * bushing.width() : "the plate above the bushing, longer: " + plate + ", " + bushing;
            assert hanger.top < bushing.bottom && hanger.bottom > face.y() && Math.min(Math.abs(hanger.left), Math.abs(hanger.right)) < Math.abs(face.x())
                    : "the hanger from the bushing down to the axle: " + hanger;
        }
    }

    /** Four bolts hold each truck through the deck, their domed heads on the grip; upside down, the board shows none. */
    static void theTrucksAreBoltedThroughTheGrip() {
        PropLight light = PropLight.of(STYLE, HouseLight.TOP_RIGHT);
        for (float roll : new float[] {0, 0.5f}) {
            CasitaRendererTest.Recorder recorder = new CasitaRendererTest.Recorder();
            new SkateboardRenderer().draw(recorder, on(Skateboard.of(1, 0, 0, 0, roll)), light, 0, 0, 1);
            long heads = CasitaRendererTest.inColor(recorder, "oval", light.shade(CasitaStyle.BOARD_BOLT)), domes = CasitaRendererTest.inColor(recorder, "oval", CasitaStyle.BOARD_BOLT);
            assert roll == 0 ? heads == 8 && domes == 8 : heads == 0 && domes == 0 : "eight bolt heads, each with its lit dome, rolled " + roll + ": " + recorder.calls;
        }
    }

    /**
     * Through a kickflip the near and far wheels change over where the board stands on its edge; there the near treads
     * have darkened to the far ones' shade and their gleams have faded, so no wheel's color jumps from one degree to the next.
     */
    static void theNearWheelsStandApartWithoutAJumpInAKickflip() {
        PropLight light = PropLight.of(STYLE.withSoftLight(true), HouseLight.TOP_RIGHT);
        float lightest = Float.NaN, gleams = Float.NaN;
        for (int degree = 0; degree <= 360; degree++) {
            PlacedFills drawn = board(Skateboard.of(1, 0, 0, 0, degree / 360f), light);
            List<PlacedFills.Fill> treads = treads(drawn, light);
            assert treads.size() == 4 : "four treads at " + degree + ": " + drawn.fills;
            float tread = 0, gleam = 0;
            for (PlacedFills.Fill part : treads) tread = Math.max(tread, Colors.luminance(part.from));
            for (PlacedFills.Fill glow : drawn.of(PlacedFills.Kind.GLOW)) if (Colors.luminance(glow.from) > Colors.luminance(light.lit(CasitaStyle.BOARD_WHEEL))) gleam += glow.alpha();
            assert Float.isNaN(lightest) || Math.abs(tread - lightest) < 0.03f : "the near treads' shade jumps at " + degree + ": " + lightest + " to " + tread;
            assert Float.isNaN(gleams) || Math.abs(gleam - gleams) < 0.1f : "the gleams jump at " + degree + ": " + gleams + " to " + gleam;
            lightest = tread;
            gleams = gleam;
        }
    }

    static void theNightDarkensIt() {
        CasitaStyle soft = STYLE.withSoftLight(true);
        PropLight day = PropLight.of(soft, HouseLight.TOP_RIGHT), night = PropLight.of(soft, LightTintTest.moonlight(HourLight.NIGHT_EXPOSURE));
        PlacedFills byDay = board(Skateboard.of(1, 0, 0, 0, 0), day), byNight = board(Skateboard.of(1, 0, 0, 0, 0), night);
        assert byDay.fills.size() == byNight.fills.size();
        for (int i = 0; i < byDay.fills.size(); i++) {
            float sunlit = Colors.luminance(byDay.fills.get(i).from), moonlit = Colors.luminance(byNight.fills.get(i).from);
            assert moonlit <= sunlit : "darker by night: " + byNight.fills.get(i);
        }
        assert !in(byNight, night.lit(CasitaStyle.BOARD_WHEEL)).isEmpty() : "its colors in the moon's light";
    }

    /** A low sun's gold lies in each part's own blend, on its side toward the sun, and costs no fill more. */
    static void aLowSunGildsItsPartsTowardIt() {
        PropLight sunset = PropLight.of(STYLE.withSoftLight(true), LightTintTest.sunset(1));
        PlacedFills gilded = board(Skateboard.of(1, 0, 0, 0, 0), sunset), plain = board(Skateboard.of(1, 0, 0, 0, 0), PropLight.of(STYLE.withSoftLight(true), HouseLight.TOP_RIGHT));
        assert gilded.fills.size() == plain.fills.size() : "no fill more: " + gilded.fills.size() + " against " + plain.fills.size();
        int wheel = sunset.lit(CasitaStyle.BOARD_WHEEL);
        List<PlacedFills.Fill> faces = in(gilded, sunset.gilded(wheel, 0));
        assert faces.size() == 2 && sunset.gilded(wheel, 0) != wheel : "both near wheels' faces golden toward the sun: " + gilded.fills;
        for (PlacedFills.Fill face : faces) {
            assert face.startX > face.endX && face.startY < face.endY : "from the sun's side: " + face;
            assert (face.to & 0xFFFFFF) == (sunset.shade(CasitaStyle.BOARD_WHEEL) & 0xFFFFFF) : "its far side as before: " + face;
        }
    }

    static void aBoardThatIsGoneDrawsNothing() {
        assert drawn(on(Skateboard.of(0.005f, 0, 0, 0, 0))).calls.size() == 4 : "only the house and its face";
    }
}
