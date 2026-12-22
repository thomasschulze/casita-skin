// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Easing;
import io.github.thomasschulze.casita.animation.Pose;
import io.github.thomasschulze.casita.animation.Skateboard;
import java.util.Map;

/**
 * Draws the skateboard from the side and a little from above, in the scene's light, each part painted as a cloud's lobe
 * is ({@link CloudLobe#fillPart}): the deck pressed from seven maple plies, which show on its edge, and the side of it
 * that shows, dark grip tape on top with the trucks' bolts and orange below; at either end a truck of a plate, a yellow
 * bushing, a hanger and an axle; and four wheels, their treads in the shade and the near ones' faces lit, each face with
 * its bearing, the hex nut and the axle's tip in the middle, a gleam and a faint soft mark that shows it turn as it rolls.
 * As it turns about its long axis in a kickflip it shows each side in turn ({@link BoardView}). The house on it throws a
 * soft shadow on the deck, which fades as the house lifts off. Main thread only.
 */
final class SkateboardRenderer {
    /** The wheels, in house widths: their radius and width, how far out along the deck and how far apart across it they sit. */
    static final float WHEEL_RADIUS = 0.048f, WHEEL_WIDTH = 0.04f, WHEEL_X = 0.3f, WHEEL_SPREAD = 0.054f;
    private static final float CAMERA_COS = (float) Math.cos(Math.toRadians(BoardView.CAMERA_DEGREES));
    private static final float CAMERA_SIN = (float) Math.sin(Math.toRadians(BoardView.CAMERA_DEGREES));
    /** How far the middle of the deck shows above the floor when the board stands on its wheels, the house's floor on its top. */
    static final float DECK_MIDDLE = Skateboard.STANDING_HEIGHT - BoardView.THICKNESS / 2 * CAMERA_COS;
    /** Where the axles sit, seen from the middle of the deck: as high as the near wheels' lowest edge then shows on the floor. */
    static final float AXLE = WHEEL_RADIUS - (DECK_MIDDLE - (WHEEL_SPREAD + WHEEL_WIDTH / 2) * CAMERA_SIN) / CAMERA_COS;

    /** How strong the house's shadow on the deck is, how far it reaches to either side and across, and how far up the house has lost it. */
    private static final float SHADOW_OPACITY = 0.5f, SHADOW_REACH = 0.56f, SHADOW_ACROSS = 0.036f, SHADOW_GONE_AT = 0.09f;
    /** How strong the gleam on a wheel is. */
    private static final float GLEAM = 0.45f;
    /** A wheel's mark: its radius and how far out it sits, as shares of the wheel's, and how strong it is. */
    private static final float MARK = 0.2f, MARK_OUT = 0.68f, MARK_STRENGTH = 0.35f;
    /**
     * What sits in the middle of a wheel's outer face, as shares of the wheel's radius: the bearing, the hex nut on the axle
     * to its corners, the nut's top face, and the axle's tip; and how far the nut's top lies toward the light, so the nut
     * shows its bevel.
     */
    static final float BEARING = 0.44f, NUT = 0.3f, NUT_TOP = 0.2f, TIP = 0.09f, NUT_TOWARD = 0.05f;
    /** How deep the shade on the wheels' tread goes (see {@link PropLight#shade(int, float)}), below the faces' shade. */
    static final float TREAD_SHADE = 0.75f;
    /** How far toward the deep shadow the lit side of a near wheel's tread goes, and of a far wheel's. */
    private static final float NEAR_TREAD = 0.3f, FAR_TREAD = 0.55f;
    /** From how far the wheels' faces show, as the cosine of the board's turn, the near wheels stand fully apart from the far ones. */
    private static final float FACE_FULL = 0.3f;
    /** How far the mark's color goes toward the wheel's shade (see {@link PropLight#shade(int, float)}). */
    static final float MARK_DEPTH = 0.5f;
    /** The bolts that hold a truck: their heads' radius, and how far from the middle of the truck they sit along the board and across it, in house widths. */
    static final float BOLT = 0.0075f, BOLT_ALONG = 0.022f, BOLT_ACROSS = 0.02f;
    /** Below this share of its full width a side of the deck is too thin to see. */
    private static final float THINNEST = 0.015f;

    /** A flip takes about half a second, so it shows about thirty of these; standing or in an ollie the board keeps one. */
    private final Map<Integer, BoardView> views = new KeptMap<>(64);

    /** Draws the board of {@code pose} under its house, drawn with its middle at {@code centerX}, {@code centerY} and {@code houseWidth} wide. */
    void draw(Painter painter, Pose pose, PropLight sceneLight, float centerX, float centerY, float houseWidth) {
        Skateboard board = pose.skateboard();
        BoardView view = view(board.roll());
        PropLight light = sceneLight.onTurned(board.tilt());
        float seen = Easing.clamp01(board.visibility());
        painter.save();
        // It gives about where it stands, flatter and wider by as much, so its kept outlines serve squashed too.
        painter.translate(centerX + board.offsetX() * houseWidth, centerY + (CasitaGeometry.FLOOR_Y + board.offsetY()) * houseWidth);
        painter.scale(1 / (1 + board.squash()), 1 + board.squash());
        painter.translate(0, -DECK_MIDDLE * houseWidth);
        painter.rotate(board.tilt());
        // It pops into being from a little smaller as it appears.
        float size = houseWidth * (0.7f + 0.3f * seen) / BoardView.DRAWN;
        painter.scale(size, size);
        double rolled = board.offsetX() / WHEEL_RADIUS;
        // What hangs under the deck is behind it while its top shows, and before it while its bottom does.
        if (view.showsTop()) drawUnderneath(painter, view, light, rolled, seen);
        drawDeck(painter, view, light, seen);
        if (view.showsTop()) drawShadow(painter, pose, view, seen);
        else drawUnderneath(painter, view, light, rolled, seen);
        painter.restore();
    }

    private BoardView view(float roll) {
        int degrees = Math.floorMod(Math.round(360 * roll), 360);
        BoardView view = views.get(degrees);
        if (view == null) {
            view = new BoardView(degrees);
            views.put(degrees, view);
        }
        return view;
    }

    /** The deck, lit along its length, its darker plies on its edge, and over them its grip tape and bolts or its bottom, whichever shows. */
    private static void drawDeck(Painter painter, BoardView view, PropLight light, float seen) {
        float along = 0.6f * BoardView.HALF_LENGTH * BoardView.DRAWN, thick = BoardView.THICKNESS * BoardView.DRAWN;
        fill(painter, view.deck, 0, 0, along, thick, light, CasitaStyle.BOARD_EDGE, seen);
        for (Outline ply : view.darkPlies) fill(painter, ply, 0, 0, along, thick, light, CasitaStyle.BOARD_PLY, seen);
        if (Math.abs(view.sin) < THINNEST) return;
        float across = thick + BoardView.WIDTH / 2 * Math.abs(view.sin) * BoardView.DRAWN;
        fill(painter, view.face, 0, 0, along, across, light, view.showsTop() ? CasitaStyle.BOARD_GRIP : CasitaStyle.BOARD_BOTTOM, seen);
        if (view.showsTop()) drawBolts(painter, view, light, seen);
    }

    /** Four bolt heads on the grip over each truck, domed: in the shade, with a lit cap toward the light. */
    private static void drawBolts(Painter painter, BoardView view, PropLight light, float seen) {
        float rx = BOLT * BoardView.DRAWN, ry = rx * Math.abs(view.sin), capX = 0.25f * rx * light.towardX(), capY = 0.25f * ry * light.towardY();
        int shade = Colors.fade(light.shade(CasitaStyle.BOARD_BOLT), seen), lit = Colors.fade(light.lit(CasitaStyle.BOARD_BOLT), seen);
        for (int end = -1; end <= 1; end += 2) {
            for (int along = -1; along <= 1; along += 2) {
                for (int across = -1; across <= 1; across += 2) {
                    float x = (end * WHEEL_X + along * BOLT_ALONG) * BoardView.DRAWN, y = view.down(BoardView.TOP, across * BOLT_ACROSS);
                    painter.fillOval(x - rx, y - ry, x + rx, y + ry, shade);
                    painter.fillOval(x + capX - 0.6f * rx, y + capY - 0.6f * ry, x + capX + 0.6f * rx, y + capY + 0.6f * ry, lit);
                }
            }
        }
    }

    /** Paints {@code part}, drawn where it lies, in {@code material} as a lobe is round {@code x}, {@code y}, reaching {@code halfX} and {@code halfY} from there. */
    private static void fill(Painter painter, Outline part, float x, float y, float halfX, float halfY, PropLight light, int material, float seen) {
        fill(painter, part, x, y, halfX, halfY, light, light.lit(material), light.shade(material), seen);
    }

    /** Paints {@code part} as a lobe is, from {@code lit} toward the light to {@code shade} away from it. */
    private static void fill(Painter painter, Outline part, float x, float y, float halfX, float halfY, PropLight light, int lit, int shade, float seen) {
        CloudLobe.fillPart(painter, part, x, y, halfX, halfY, light.towardX(), light.towardY(), Colors.fade(lit, seen), Colors.fade(shade, seen));
    }

    /** Paints a truck's {@code part} in {@code material} as a lobe is, where it lies. */
    private static void fill(Painter painter, BoardView.Part part, PropLight light, int material, float seen) {
        fill(painter, part.outline, part.x, part.y, part.halfX, part.halfY, light, material, seen);
    }

    /** The house's shadow on the deck, where the house stands on it or hovers over it. */
    private static void drawShadow(Painter painter, Pose pose, BoardView view, float seen) {
        Skateboard board = pose.skateboard();
        float above = Math.max(0, -pose.offsetY() - board.deckHeight());
        float strength = SHADOW_OPACITY * seen * (1 - Easing.smooth(above / SHADOW_GONE_AT)) * Easing.clamp01(-view.sin / CAMERA_SIN);
        if (strength < 0.01f) return;
        painter.save();
        painter.translate((pose.offsetX() - board.offsetX()) * BoardView.DRAWN, view.down(BoardView.THICKNESS / 2, 0));
        painter.scale(SHADOW_REACH * Math.abs(pose.drawnScaleX()) * BoardView.DRAWN, SHADOW_ACROSS * BoardView.DRAWN);
        painter.fillGlow(0, 0, 1, Colors.fade(CasitaStyle.CONTACT_SHADOW, strength));
        painter.restore();
    }

    /**
     * The trucks and the wheels, the farther ones first: at each end the far wheel, the truck, its kingpin turned toward
     * the middle of the board, and the near wheel.
     */
    private static void drawUnderneath(Painter painter, BoardView view, PropLight light, double rolled, float seen) {
        float nearer = view.cos > 0 ? -WHEEL_SPREAD : WHEEL_SPREAD;
        for (int end = -1; end <= 1; end += 2) {
            painter.save();
            painter.translate(end * WHEEL_X * BoardView.DRAWN, 0);
            drawWheel(painter, view, light, -nearer, rolled, seen);
            // The trucks are drawn for the left end; the right one is its mirror.
            painter.save();
            if (end > 0) painter.scale(-1, 1);
            drawTruck(painter, view, end > 0 ? light.onMirrored() : light, seen);
            painter.restore();
            drawWheel(painter, view, light, nearer, rolled, seen);
            painter.restore();
        }
    }

    /** A truck seen from the middle of its axle, the middle of the board toward larger x: the axle, the plate, the bushing and the hanger. */
    private static void drawTruck(Painter painter, BoardView view, PropLight light, float seen) {
        fill(painter, view.axle, light, CasitaStyle.BOARD_PLATE, seen);
        fill(painter, view.plate, light, CasitaStyle.BOARD_PLATE, seen);
        fill(painter, view.bushing, light, CasitaStyle.BOARD_BUSHING, seen);
        fill(painter, view.hanger, light, CasitaStyle.BOARD_TRUCK, seen);
    }

    /**
     * The middle of a wheel's face, {@code radius} round and shown {@code face} as tall as wide: the dark bearing, the hex
     * nut on the axle, in the shade with its top lit toward the light, and the axle's tip.
     */
    private static void drawAxleEnd(Painter painter, BoardView view, PropLight light, float radius, float face, float seen) {
        float r = BEARING * radius, nut = NUT * radius, top = NUT_TOP * radius, tip = TIP * radius, toward = NUT_TOWARD * radius;
        fill(painter, view.bearing, 0, 0, r, r * face, light, light.shade(CasitaStyle.BOARD_PLATE), light.shade(CasitaStyle.BOARD_PLATE, 0.6f), seen);
        fill(painter, view.nut, 0, 0, nut, nut * face, light, CasitaStyle.BOARD_TRUCK, seen);
        painter.save();
        painter.translate(toward * light.towardX(), toward * light.towardY() * face);
        fill(painter, view.nutTop, 0, 0, top, top * face, light, light.lit(CasitaStyle.BOARD_BOLT), light.lit(CasitaStyle.BOARD_TRUCK), seen);
        painter.restore();
        painter.fillOval(-tip, -tip * face, tip, tip * face, Colors.fade(light.shade(CasitaStyle.BOARD_PLATE, 0.5f), seen));
    }

    /**
     * A wheel {@code across} the board from its middle: its tread, in the shade; and, on the side nearer the viewer, on its
     * face toward the viewer the lit face, its mark, its bearing, nut and axle tip, and a gleam. The far wheels show only their tread, deeper in
     * the shade, so the near ones stand apart from them. As the faces turn away, with the board on its edge, the near
     * treads darken and the gleams fade to the far ones', so nothing jumps where near and far change over.
     */
    private static void drawWheel(Painter painter, BoardView view, PropLight light, float across, double rolled, float seen) {
        float radius = WHEEL_RADIUS * BoardView.DRAWN, facing = view.cos > 0 ? -1 : 1, face = Math.abs(view.cos);
        // Nearer the viewer than the middle of the board, a wheel shows its face, the more the more it is turned toward them.
        float shown = Easing.clamp01(-across * view.cos / (WHEEL_SPREAD * FACE_FULL));
        int lit = light.lit(CasitaStyle.BOARD_WHEEL), shade = light.shade(CasitaStyle.BOARD_WHEEL), deep = light.shade(CasitaStyle.BOARD_WHEEL, TREAD_SHADE);
        painter.save();
        painter.translate(0, view.down(AXLE, across));
        int tread = light.shade(CasitaStyle.BOARD_WHEEL, Easing.mix(FAR_TREAD, NEAR_TREAD, shown));
        fill(painter, view.wheel, 0, 0, radius, radius, light, tread, deep, seen);
        if (shown > 0 && face > THINNEST) {
            painter.save();
            painter.translate(0, facing * WHEEL_WIDTH / 2 * view.sin * BoardView.DRAWN);
            fill(painter, view.rim, 0, 0, radius, radius * face, light, lit, shade, seen);
            painter.save();
            painter.scale(radius, radius * face);
            painter.fillGlow(MARK_OUT * (float) Math.cos(rolled), -facing * MARK_OUT * (float) Math.sin(rolled), MARK,
                    Colors.fade(light.shade(CasitaStyle.BOARD_WHEEL, MARK_DEPTH), MARK_STRENGTH * seen));
            painter.restore();
            drawAxleEnd(painter, view, light, radius, face, seen);
            painter.restore();
            CloudLobe.gleamPart(painter, 0, 0, radius, light.towardX(), light.towardY(), Colors.fade(Colors.mix(lit, 0xFFFFFFFF, 0.5f), GLEAM * shown * seen));
        }
        painter.restore();
    }
}
