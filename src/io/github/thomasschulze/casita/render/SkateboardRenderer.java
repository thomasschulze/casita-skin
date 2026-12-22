// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Easing;
import io.github.thomasschulze.casita.animation.Pose;
import io.github.thomasschulze.casita.animation.Skateboard;
import java.util.Map;

/**
 * Draws the skateboard from the side and a little from above, in the scene's light, each part painted as a cloud's lobe
 * is ({@link CloudLobe#fillPart}): the maple deck and the side of it that shows, dark grip tape on top and orange below,
 * a rounded truck at either end and four wheels, each with a gleam and a faint soft mark that shows it turn as it rolls.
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
    private static final float MARK = 0.3f, MARK_OUT = 0.45f, MARK_STRENGTH = 0.35f;
    /** How far the mark's color goes toward the wheel's shade (see {@link PropLight#shade(int, float)}). */
    static final float MARK_DEPTH = 0.5f;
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

    /** The deck, lit along its length, and over it its grip tape or its bottom, whichever shows. */
    private static void drawDeck(Painter painter, BoardView view, PropLight light, float seen) {
        float along = 0.6f * BoardView.HALF_LENGTH * BoardView.DRAWN, thick = BoardView.THICKNESS * BoardView.DRAWN;
        fill(painter, view.deck, 0, along, thick, light, CasitaStyle.BOARD_EDGE, seen);
        if (Math.abs(view.sin) < THINNEST) return;
        float across = thick + BoardView.WIDTH / 2 * Math.abs(view.sin) * BoardView.DRAWN;
        fill(painter, view.face, 0, along, across, light, view.showsTop() ? CasitaStyle.BOARD_GRIP : CasitaStyle.BOARD_BOTTOM, seen);
    }

    /** Paints {@code part} in {@code material} as a lobe is, round {@code y} below the deck's middle, reaching {@code halfX} and {@code halfY} from there. */
    private static void fill(Painter painter, Outline part, float y, float halfX, float halfY, PropLight light, int material, float seen) {
        CloudLobe.fillPart(painter, part, 0, y, halfX, halfY, light.towardX(), light.towardY(),
                Colors.fade(light.lit(material), seen), Colors.fade(light.shade(material), seen));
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

    /** The trucks and the wheels, the farther ones first. */
    private static void drawUnderneath(Painter painter, BoardView view, PropLight light, double rolled, float seen) {
        float nearer = view.cos > 0 ? -WHEEL_SPREAD : WHEEL_SPREAD;
        float deck = view.down(-BoardView.THICKNESS / 2, 0), axle = view.down(AXLE, 0);
        for (int end = -1; end <= 1; end += 2) {
            painter.save();
            painter.translate(end * WHEEL_X * BoardView.DRAWN, 0);
            drawWheel(painter, view, light, -nearer, rolled, seen);
            float truckHalf = BoardView.TRUCK_HALF * BoardView.DRAWN, truckTall = Math.abs(axle - deck) / 2 + BoardView.TRUCK_ROUND * BoardView.DRAWN;
            fill(painter, view.truck, (deck + axle) / 2, truckHalf, truckTall, light, CasitaStyle.BOARD_TRUCK, seen);
            drawWheel(painter, view, light, nearer, rolled, seen);
            painter.restore();
        }
    }

    /** A wheel {@code across} the board from its middle: the wheel, its mark on the face toward the viewer, and its gleam. */
    private static void drawWheel(Painter painter, BoardView view, PropLight light, float across, double rolled, float seen) {
        float radius = WHEEL_RADIUS * BoardView.DRAWN, facing = view.cos > 0 ? -1 : 1;
        int lit = light.lit(CasitaStyle.BOARD_WHEEL);
        painter.save();
        painter.translate(0, view.down(AXLE, across));
        fill(painter, view.wheel, 0, radius, radius, light, CasitaStyle.BOARD_WHEEL, seen);
        if (Math.abs(view.cos) > THINNEST) {
            painter.save();
            painter.translate(0, facing * WHEEL_WIDTH / 2 * view.sin * BoardView.DRAWN);
            painter.scale(radius, radius * Math.abs(view.cos));
            painter.fillGlow(MARK_OUT * (float) Math.cos(rolled), -facing * MARK_OUT * (float) Math.sin(rolled), MARK,
                    Colors.fade(light.shade(CasitaStyle.BOARD_WHEEL, MARK_DEPTH), MARK_STRENGTH * seen));
            painter.restore();
        }
        CloudLobe.gleamPart(painter, 0, 0, radius, light.towardX(), light.towardY(), Colors.fade(Colors.mix(lit, 0xFFFFFFFF, 0.5f), GLEAM * seen));
        painter.restore();
    }
}
