// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.nabucasa.render;

import static io.github.thomasschulze.nabucasa.render.NabuCasaGeometry.EYE_RADIUS;
import static io.github.thomasschulze.nabucasa.render.NabuCasaGeometry.EYE_X;
import static io.github.thomasschulze.nabucasa.render.NabuCasaGeometry.EYE_Y;
import static io.github.thomasschulze.nabucasa.render.NabuCasaGeometry.MOUTH_Y;
import static io.github.thomasschulze.nabucasa.render.NabuCasaGeometry.STROKE;

import io.github.thomasschulze.nabucasa.animation.Easing;
import io.github.thomasschulze.nabucasa.animation.Pose;

/** Draws the eyes and the mouth in house units. */
final class FaceRenderer {
    /** Below this openness the eyes are drawn as Nabu Casa's closed lines. */
    private static final float CLOSED_BELOW = 0.25f;
    private static final float SMILE_RADIUS = 0.131f;
    private static final float SOFT_SMILE_RADIUS = 0.11f;
    private static final float FROWN_RADIUS = 0.11f;
    /** Above this {@link Pose#eyeSmile()} the open eyes become happy arcs. */
    private static final float ARCS_ABOVE = 0.5f;
    private static final float OPEN_HALF_WIDTH = 0.175f;
    private static final float OPEN_MIN_DEPTH = 0.035f;
    private static final float OPEN_MAX_DEPTH = 0.17f;

    void draw(Painter painter, Pose pose, int color) {
        drawEyes(painter, pose, color);
        drawMouth(painter, pose, color);
    }

    private void drawEyes(Painter painter, Pose pose, int color) {
        float y = EYE_Y + 0.03f * pose.lookY();
        float shift = 0.035f * pose.lookX();
        float radius = EYE_RADIUS * pose.eyeSize();
        for (int side = -1; side <= 1; side += 2) {
            float x = side * EYE_X + shift;
            // A wink shuts the right eye only.
            float openness = side > 0 ? pose.eyeOpenness() * (1 - Easing.clamp01(pose.wink())) : pose.eyeOpenness();
            if (openness < CLOSED_BELOW) {
                painter.fillRoundRect(x - 0.065f, y - 0.0225f, x + 0.065f, y + 0.0225f, 0.0225f, color);
            } else if (pose.eyeSmile() > ARCS_ABOVE) {
                // Squinting with joy: an arch like a closed, smiling eye.
                float arc = radius * 0.95f, top = y - arc * 0.45f;
                painter.strokeArc(x - arc, top, x + arc, top + 2 * arc, 180, 180, STROKE, color);
            } else {
                // Starting to squint flattens the eyes a little before they turn into arcs.
                float half = Math.max(0.03f, radius * openness * (1 - 0.4f * Easing.clamp01(pose.eyeSmile() / ARCS_ABOVE)));
                painter.fillOval(x - radius, y - half, x + radius, y + half, color);
            }
        }
    }

    private void drawMouth(Painter painter, Pose pose, int color) {
        switch (pose.mouth()) {
            case SMILE:
                smile(painter, SMILE_RADIUS, color);
                break;
            case SOFT_SMILE:
                smile(painter, SOFT_SMILE_RADIUS, color);
                break;
            case OPEN: {
                float half = OPEN_HALF_WIDTH * pose.mouthWidth();
                float depth = OPEN_MIN_DEPTH + (OPEN_MAX_DEPTH - OPEN_MIN_DEPTH) * Easing.clamp01(pose.mouthOpenness());
                painter.fillArc(-half, MOUTH_Y - depth, half, MOUTH_Y + depth, 0, 180, color);
                break;
            }
            case HMM: {
                float line = MOUTH_Y + 0.0925f;
                painter.fillRoundRect(-0.16f, line - STROKE / 2, 0.16f, line + STROKE / 2, STROKE / 2, color);
                // The bump ends where the line ends, so its side runs straight down into the line's round end, and
                // its foot reaches into the middle of the line, so no seam shows where the two meet.
                float bump = 0.094f, bumpX = 0.16f - bump, foot = line - STROKE / 2;
                painter.fillArc(bumpX - bump, foot - bump, bumpX + bump, foot + bump, 180, 180, color);
                painter.fillRoundRect(bumpX - bump, foot - 0.005f, bumpX + bump, line, 0, color);
                break;
            }
            case FROWN: {
                // The top of a circle sitting low, so its ends turn down.
                float top = MOUTH_Y + 0.035f;
                painter.strokeArc(-FROWN_RADIUS, top, FROWN_RADIUS, top + 2 * FROWN_RADIUS, 180, 180, STROKE, color);
                break;
            }
            default:
                throw new IllegalStateException("Unknown mouth " + pose.mouth());
        }
    }

    private static void smile(Painter painter, float radius, int color) {
        painter.strokeArc(-radius, MOUTH_Y - radius, radius, MOUTH_Y + radius, 0, 180, STROKE, color);
    }
}
