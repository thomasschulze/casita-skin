// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Easing;
import io.github.thomasschulze.casita.animation.Skateboard;

/**
 * Draws the skateboard seen from the side: a deck with upturned tails on two trucks with wheels. As it rolls about
 * its long axis in a kickflip the deck shows its grip tape or its bright bottom, and the wheels swing over to the
 * other side, the far ones behind the deck. Stateless.
 */
final class SkateboardRenderer {
    /** The deck, in house widths: half its length, half its flat middle, how far the tails turn up, its thickness and its width. */
    static final float HALF_LENGTH = 0.5f, HALF_FLAT = 0.38f, KICK = 0.045f, DECK_THICKNESS = 0.03f, DECK_WIDTH = 0.18f;
    /** The wheels: their radius and thickness, how far out along the deck each sits and how far from its middle across. */
    static final float WHEEL_RADIUS = 0.035f, WHEEL_THICKNESS = 0.04f, WHEEL_X = 0.32f, WHEEL_SPREAD = 0.055f;
    /** The trucks' height: what is left of the deck's height above the floor, so the wheels stand on the floor. */
    static final float TRUCK_HEIGHT = Skateboard.STANDING_HEIGHT - DECK_THICKNESS - 2 * WHEEL_RADIUS;
    /** How far the middle of the deck sits above the floor when the board stands on its wheels. */
    static final float DECK_MIDDLE = Skateboard.STANDING_HEIGHT - DECK_THICKNESS / 2;
    /** How thick a truck is drawn. */
    static final float TRUCK_WIDTH = 0.026f;
    /** How far below the middle of the deck the wheels' axles sit. */
    static final float WHEEL_DROP = DECK_THICKNESS / 2 + TRUCK_HEIGHT + WHEEL_RADIUS;

    /** How large the board is, a share of its full size, while it is {@code seen} visible: it pops into being from a little smaller. */
    static float sizeAt(float seen) {
        return 0.7f + 0.3f * seen;
    }

    /** Draws {@code board} under the house drawn with its middle at {@code centerX}, {@code centerY} and {@code houseWidth} wide. */
    void draw(Painter painter, Skateboard board, float centerX, float centerY, float houseWidth) {
        float seen = Easing.clamp01(board.visibility());
        double turn = 2 * Math.PI * board.roll();
        float cos = (float) Math.cos(turn), sin = (float) Math.sin(turn);
        painter.save();
        painter.translate(centerX + board.offsetX() * houseWidth,
                centerY + (CasitaGeometry.FLOOR_Y + board.offsetY() - DECK_MIDDLE) * houseWidth);
        painter.rotate(board.tilt());
        float size = houseWidth * sizeAt(seen);
        painter.scale(size, size);
        drawWheels(painter, cos, sin, seen, true);
        drawDeck(painter, cos, sin, seen);
        drawWheels(painter, cos, sin, seen, false);
        painter.restore();
    }

    /**
     * The deck as a thick line along its length, tails up: as thick as its edge when upright, as wide as the board
     * when on its side. A part {@code up} above the middle and {@code across} away from the viewer appears {@code
     * -(up * cos - across * sin)} below it, so the top faces the viewer while {@code sin} is below 0.
     */
    private static void drawDeck(Painter painter, float cos, float sin, float seen) {
        float tailY = -KICK * cos;
        float edge = Math.abs(cos) * DECK_THICKNESS + Math.abs(sin) * DECK_WIDTH;
        deck(painter, tailY, edge, Colors.fade(CasitaStyle.BOARD_EDGE, seen));
        float face = Math.abs(sin) * DECK_WIDTH - 0.012f;
        if (face > 0.004f) {
            int color = sin < 0 ? CasitaStyle.BOARD_GRIP : CasitaStyle.BOARD_BOTTOM;
            deck(painter, tailY, face, Colors.fade(color, seen * Easing.clamp01(face / 0.03f)));
        }
    }

    private static void deck(Painter painter, float tailY, float width, int color) {
        painter.strokeLine(-HALF_LENGTH, tailY, -HALF_FLAT, 0, width, color);
        painter.strokeLine(-HALF_FLAT, 0, HALF_FLAT, 0, width, color);
        painter.strokeLine(HALF_FLAT, 0, HALF_LENGTH, tailY, width, color);
    }

    /** The two wheels further from the viewer than the deck, or the two nearer, each on its truck. */
    private static void drawWheels(Painter painter, float cos, float sin, float seen, boolean far) {
        float halfHeight = Math.abs(cos) * WHEEL_RADIUS + Math.abs(sin) * WHEEL_THICKNESS / 2;
        int truck = Colors.fade(CasitaStyle.BOARD_TRUCK, seen), wheel = Colors.fade(CasitaStyle.BOARD_WHEEL, seen);
        for (int side = -1; side <= 1; side += 2) {
            float across = side * WHEEL_SPREAD;
            // Positive is away from the viewer.
            float away = -WHEEL_DROP * sin + across * cos;
            if ((away > 0) != far) continue;
            float y = WHEEL_DROP * cos + across * sin;
            float rootY = DECK_THICKNESS / 2 * cos + across * sin;
            for (int end = -1; end <= 1; end += 2) {
                float x = end * WHEEL_X;
                painter.strokeLine(x, rootY, x, y, TRUCK_WIDTH, truck);
                painter.fillOval(x - WHEEL_RADIUS, y - halfHeight, x + WHEEL_RADIUS, y + halfHeight, wheel);
            }
        }
    }
}
