// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Easing;
import io.github.thomasschulze.casita.animation.Pose;
import io.github.thomasschulze.casita.animation.Skateboard;
import java.util.Map;

/**
 * Draws the skateboard from the side and a little from above, in the scene's light: a maple deck with a dyed ply, grip
 * tape with a soft sheen on top and a bright graphic below, two metal trucks and four urethane wheels that turn as it
 * rolls. As it turns about its long axis in a kickflip it shows each side in turn ({@link BoardView}). The house on it
 * throws a soft shadow on the deck, which fades as the house lifts off. Main thread only.
 */
final class SkateboardRenderer {
    /** The wheels, in house widths: their radius and width, how far out along the deck and how far apart across it they sit. */
    static final float WHEEL_RADIUS = 0.036f, WHEEL_WIDTH = 0.034f, WHEEL_X = 0.3f, WHEEL_SPREAD = 0.054f;
    /** How thick the plate is that holds a truck under the deck. */
    static final float PLATE = 0.011f;
    private static final float CAMERA_COS = (float) Math.cos(Math.toRadians(BoardView.CAMERA_DEGREES));
    private static final float CAMERA_SIN = (float) Math.sin(Math.toRadians(BoardView.CAMERA_DEGREES));
    /** How far the middle of the deck shows above the floor when the board stands on its wheels, the house's floor on its top. */
    static final float DECK_MIDDLE = Skateboard.STANDING_HEIGHT - BoardView.THICKNESS / 2 * CAMERA_COS;
    /** Where the axles sit, seen from the middle of the deck: as high as the near wheels' lowest edge then shows on the floor. */
    static final float AXLE = WHEEL_RADIUS - (DECK_MIDDLE - (WHEEL_SPREAD + WHEEL_WIDTH / 2) * CAMERA_SIN) / CAMERA_COS;

    /** How strong the house's shadow on the deck is, how far it reaches to either side and across, and how far up the house has lost it. */
    private static final float SHADOW_OPACITY = 0.5f, SHADOW_REACH = 0.56f, SHADOW_ACROSS = 0.036f, SHADOW_GONE_AT = 0.09f;
    /** The parts of a wheel's face, as shares of its radius: the core and its bearing, and the mark's three parts, their size and how far out they sit. */
    private static final float CORE = 0.56f, BEARING = 0.22f, MARK = 0.13f, MARK_OUT = 0.39f;
    /** How deep the deck's edge is shaded on its side away from the light (see {@link PropLight#shade(int, float)}). */
    private static final float EDGE_SHADE = 0.16f;
    /**
     * How far to either side of straight above the light moves the sheen and the shade over from one end of the board to
     * the other, as its direction across, and in how many steps, so a passing light draws few blends.
     */
    private static final float CROSSING = 0.2f;
    private static final int CROSSING_STEPS = 8;
    /** Below this share of its full width a side of the deck is too thin to see. */
    private static final float THINNEST = 0.015f;

    /** Where the grip tape's colors sit along it, from the tail: close enough that its sheen swells and fades without a crease. */
    static final float[] GRIP_SHARES = {0, 0.2f, 0.32f, 0.42f, 0.52f, 0.62f, 0.7f, 0.78f, 0.86f, 0.94f, 1};
    /** Where the sheen on the grip tape is strongest, and how far it reaches toward the tail and toward the nose. */
    private static final float SHEEN_AT = 0.62f, SHEEN_TO_TAIL = 0.55f, SHEEN_TO_NOSE = 0.4f;
    /** The graphic's stripes across the bottom, from the nose, where the light falls: where each color starts and ends. */
    static final float[] GRAPHIC_SHARES = {0, 0.385f, 0.39f, 0.43f, 0.435f, 0.5f, 0.505f, 0.545f, 0.55f, 1};
    /** Where a part's metal shows light and dark, from the side toward the light. */
    private static final float[] METAL_SHARES = {0, 0.35f, 0.6f, 1};
    private final int[] grip = new int[GRIP_SHARES.length], graphic = new int[GRAPHIC_SHARES.length], metal = new int[METAL_SHARES.length];

    /** A flip takes about half a second, so it shows about thirty of these; standing or in an ollie the board keeps one. */
    private final Map<Integer, BoardView> views = new KeptMap<>(64);

    /** Draws the board of {@code pose} under its house, drawn with its middle at {@code centerX}, {@code centerY} and {@code houseWidth} wide. */
    void draw(Painter painter, Pose pose, PropLight sceneLight, float centerX, float centerY, float houseWidth) {
        Skateboard board = pose.skateboard();
        BoardView view = view(board.roll());
        PropLight light = sceneLight.onTurned(board.tilt());
        float seen = Easing.clamp01(board.visibility());
        painter.save();
        painter.translate(centerX + board.offsetX() * houseWidth, centerY + (CasitaGeometry.FLOOR_Y + board.offsetY() - DECK_MIDDLE) * houseWidth);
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

    private void drawDeck(Painter painter, BoardView view, PropLight light, float seen) {
        fillAlong(painter, view.deck, light, CasitaStyle.BOARD_EDGE, seen);
        fillAlong(painter, view.plies, light, CasitaStyle.BOARD_PLY, seen);
        fillAlong(painter, view.ply, light, CasitaStyle.BOARD_EDGE, seen);
        if (Math.abs(view.sin) < THINNEST) return;
        if (view.showsTop()) drawGrip(painter, view, light, seen);
        else drawGraphic(painter, view, light, seen);
    }

    /** Fills a part as long as the deck, lit at its end toward the light. */
    private static void fillAlong(Painter painter, Outline part, PropLight light, int material, float seen) {
        float end = light.towardX() * BoardView.HALF_LENGTH * BoardView.DRAWN;
        painter.fillOutlineGradient(part, end, 0, Colors.fade(light.lit(material), seen), -end, 0, Colors.fade(light.shade(material, EDGE_SHADE), seen));
    }

    private void drawGrip(Painter painter, BoardView view, PropLight light, float seen) {
        int tape = Colors.fade(light.lit(CasitaStyle.BOARD_GRIP), seen), sheen = Colors.fade(light.lit(CasitaStyle.BOARD_GRIP_SHEEN), seen);
        // The sheen lies toward the light: toward the nose with it on the right, mirrored toward the tail with it on the left.
        float left = fromLeft(light);
        for (int i = 0; i < grip.length; i++) {
            grip[i] = Colors.mix(tape, sheen, Easing.mix(sheenAt(GRIP_SHARES[i]), sheenAt(1 - GRIP_SHARES[i]), left));
        }
        float end = BoardView.HALF_LENGTH * BoardView.DRAWN;
        painter.fillOutlineGradient(view.face, -end, 0, end, 0, grip, GRIP_SHARES);
    }

    /** How bright the grip's sheen is {@code share} of the way from the tail to the nose, 0 to 1, lit from the right. */
    private static float sheenAt(float share) {
        float off = share - SHEEN_AT;
        return Easing.smooth(1 - Math.abs(off) / (off < 0 ? SHEEN_TO_TAIL : SHEEN_TO_NOSE));
    }

    /** How far the light comes from the left, 0 to 1: it moves over as it passes above the board, in a few steps. */
    private static float fromLeft(PropLight light) {
        return Math.round(Easing.smooth((CROSSING - light.towardX()) / (2 * CROSSING)) * CROSSING_STEPS) / (float) CROSSING_STEPS;
    }

    /** Slanting stripes across the bright bottom: they slant on the board, so they stand up straighter the more of it shows. */
    private void drawGraphic(Painter painter, BoardView view, PropLight light, float seen) {
        int bottom = CasitaStyle.BOARD_BOTTOM, lit = Colors.fade(light.lit(bottom), seen), shade = Colors.fade(light.shade(bottom, 0.12f), seen);
        // The stripes stay where they are printed; the bottom shades toward its end away from the light, the left with it on the right.
        float left = fromLeft(light);
        graphic[0] = Colors.mix(lit, shade, left);
        graphic[1] = graphic[8] = lit;
        graphic[2] = graphic[3] = Colors.fade(light.lit(CasitaStyle.BOARD_STRIPES[0]), seen);
        graphic[4] = graphic[5] = Colors.fade(light.lit(CasitaStyle.BOARD_STRIPES[1]), seen);
        graphic[6] = graphic[7] = Colors.fade(light.lit(CasitaStyle.BOARD_STRIPES[2]), seen);
        graphic[9] = Colors.mix(shade, lit, left);
        // Along the board plus half as much across it, which the view has flattened by its sine.
        float across = 0.5f / Math.max(0.1f, view.sin), length = 1 + across * across, end = BoardView.HALF_LENGTH * BoardView.DRAWN / length;
        painter.fillOutlineGradient(view.face, end, end * across, -end, -end * across, graphic, GRAPHIC_SHARES);
    }

    /** The house's shadow on the deck, where the house stands on it or hovers over it. */
    private static void drawShadow(Painter painter, Pose pose, BoardView view, float seen) {
        Skateboard board = pose.skateboard();
        float lift = Skateboard.STANDING_HEIGHT - board.offsetY(), above = Math.max(0, -pose.offsetY() - lift);
        float strength = SHADOW_OPACITY * seen * (1 - Easing.smooth(above / SHADOW_GONE_AT)) * Easing.clamp01(-view.sin / CAMERA_SIN);
        if (strength < 0.01f) return;
        painter.save();
        painter.translate((pose.offsetX() - board.offsetX()) * BoardView.DRAWN, view.down(BoardView.THICKNESS / 2, 0));
        painter.scale(SHADOW_REACH * Math.abs(pose.drawnScaleX()) * BoardView.DRAWN, SHADOW_ACROSS * BoardView.DRAWN);
        painter.fillGlow(0, 0, 1, Colors.fade(CasitaStyle.CONTACT_SHADOW, strength));
        painter.restore();
    }

    /** The trucks and the wheels, the farther ones first. */
    private void drawUnderneath(Painter painter, BoardView view, PropLight light, double rolled, float seen) {
        float nearer = view.cos > 0 ? -WHEEL_SPREAD : WHEEL_SPREAD;
        for (int end = -1; end <= 1; end += 2) {
            painter.save();
            painter.translate(end * WHEEL_X * BoardView.DRAWN, 0);
            drawWheel(painter, view, light, -nearer, rolled, seen);
            drawTruck(painter, view, light, seen);
            drawWheel(painter, view, light, nearer, rolled, seen);
            painter.restore();
        }
    }

    private void drawTruck(Painter painter, BoardView view, PropLight light, float seen) {
        metal[0] = Colors.fade(light.lit(CasitaStyle.BOARD_TRUCK_SHINE), seen);
        metal[1] = Colors.fade(light.lit(CasitaStyle.BOARD_TRUCK), seen);
        metal[2] = Colors.fade(light.shade(CasitaStyle.BOARD_TRUCK), seen);
        metal[3] = Colors.fade(light.shade(CasitaStyle.BOARD_TRUCK, 0.12f), seen);
        fillMetal(painter, view.plate, light, 0.06f);
        fillMetal(painter, view.axle, light, 0.01f);
        fillMetal(painter, view.hanger, light, 0.035f);
    }

    private void fillMetal(Painter painter, Outline part, PropLight light, float half) {
        float end = (light.towardX() < 0 ? -half : half) * BoardView.DRAWN;
        painter.fillOutlineGradient(part, end, 0, -end, 0, metal, METAL_SHARES);
    }

    /** A wheel {@code across} the board from its middle: its rim, then the face toward the viewer with its core, its mark and its bearing. */
    private static void drawWheel(Painter painter, BoardView view, PropLight light, float across, double rolled, float seen) {
        float radius = WHEEL_RADIUS * BoardView.DRAWN, facing = view.cos > 0 ? -1 : 1;
        int lit = Colors.fade(light.lit(CasitaStyle.BOARD_WHEEL), seen), shade = Colors.fade(light.shade(CasitaStyle.BOARD_WHEEL), seen);
        painter.save();
        painter.translate(0, view.down(AXLE, across));
        painter.fillOutlineGradient(view.wheel, light.towardX() * radius, light.towardY() * radius, lit, -light.towardX() * radius, -light.towardY() * radius, shade);
        if (Math.abs(view.cos) > THINNEST) {
            painter.translate(0, facing * WHEEL_WIDTH / 2 * view.sin * BoardView.DRAWN);
            painter.scale(radius, radius * Math.abs(view.cos));
            painter.fillBall(0, 0, 0.95f, 0.55f * light.towardX(), 0.55f * light.towardY(), lit, Colors.fade(light.shade(CasitaStyle.BOARD_WHEEL, 0.14f), seen));
            painter.fillCircle(0, 0, CORE, Colors.fade(light.lit(CasitaStyle.BOARD_WHEEL_CORE), seen));
            for (int part = 0; part < 3; part++) {
                double angle = rolled + 2 * Math.PI * part / 3;
                painter.fillCircle(MARK_OUT * (float) Math.cos(angle), -facing * MARK_OUT * (float) Math.sin(angle), MARK, Colors.fade(light.lit(CasitaStyle.BOARD_WHEEL_MARK), seen));
            }
            painter.fillCircle(0, 0, BEARING, Colors.fade(light.lit(CasitaStyle.BOARD_TRUCK_SHINE), seen));
        }
        painter.restore();
    }
}
