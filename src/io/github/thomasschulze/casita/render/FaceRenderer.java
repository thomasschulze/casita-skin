// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import static io.github.thomasschulze.casita.render.CasitaGeometry.EYE_RADIUS;
import static io.github.thomasschulze.casita.render.CasitaGeometry.EYE_X;
import static io.github.thomasschulze.casita.render.CasitaGeometry.EYE_Y;
import static io.github.thomasschulze.casita.render.CasitaGeometry.LOOK_X;
import static io.github.thomasschulze.casita.render.CasitaGeometry.LOOK_Y;
import static io.github.thomasschulze.casita.render.CasitaGeometry.MOUTH_Y;
import static io.github.thomasschulze.casita.render.CasitaGeometry.STROKE;

import io.github.thomasschulze.casita.animation.Easing;
import io.github.thomasschulze.casita.animation.Pose;

/** Draws the eyes and the mouth in house units, each riding the front where it sits on it (see {@link BodyFrame#enterOnFront}). */
final class FaceRenderer {
    /** Below this openness the eyes are drawn as Casita's closed lines. */
    private static final float CLOSED_BELOW = 0.25f;
    private static final float SMILE_RADIUS = 0.131f;
    private static final float SOFT_SMILE_RADIUS = 0.11f;
    private static final float FROWN_RADIUS = 0.11f;
    /** Above this {@link Pose#eyeSmile()} the open eyes become happy arcs. */
    private static final float ARCS_ABOVE = 0.5f;
    /** Half the width and half the thickness of the line a shut eye is drawn as. */
    private static final float CLOSED_HALF_WIDTH = 0.065f, CLOSED_HALF_HEIGHT = 0.0225f;
    /** How far up from level each lash points on an open eye, which is also where on the eye's rim it grows, and on a shut one. */
    private static final float[] LASH_OPEN_DEGREES = {75, 48, 20}, LASH_SHUT_DEGREES = {-80, -62, -38};
    /** Where along a shut eye each lash grows, from its middle, 0, to its outer end, 1. */
    private static final float[] LASH_SHUT_ROOTS = {0, 0.5f, 0.95f};
    /** How long each lash is and how thick they all are, as shares of the open eye's height. */
    private static final float[] LASH_LENGTHS = {0.48f, 0.48f, 0.36f};
    private static final float LASH_WIDTH = 0.12f;
    /** Below this length, as a share of the full one, the lashes are not drawn. */
    private static final float LASHES_FROM = 0.01f;
    /** Below this growth the brows are not drawn. */
    private static final float BROWS_FROM = 0.01f;
    /** A grown brow's half width and thickness, as shares of the eye's radius, and how far its middle sits above the eye's top, in house widths. */
    private static final float BROW_HALF_WIDTH = 1.0f, BROW_WIDTH = 0.42f, BROW_GAP = 0.035f;
    /** How far a fully raised brow rises, in house widths, how far its inner end turns up, in degrees, and how much more it arches. */
    private static final float BROW_RISE = 0.06f, BROW_TURN = 8, BROW_ARCH = 0.35f;
    /** The part of its circle a brow is drawn along: from where it starts, in degrees clockwise from the right, over how many. */
    private static final float BROW_START = 200, BROW_SWEEP = 140;
    private static final float OPEN_HALF_WIDTH = 0.175f;
    private static final float OPEN_MIN_DEPTH = 0.035f;
    private static final float OPEN_MAX_DEPTH = 0.17f;
    /** The round "O": how far its ring's middle sits below the smile's, and its radius closed and wide open. */
    private static final float ROUND_DROP = 0.075f, ROUND_MIN_RADIUS = 0.04f, ROUND_MAX_RADIUS = 0.085f;

    /** Draws the face of {@code pose} in {@code color} on the body {@code frame}, already entered, each feature unless the front is turned away where it sits. */
    void draw(Painter painter, Pose pose, int color, BodyFrame frame) {
        if (frame.showsFront(EYE_Y - EYE_RADIUS, EYE_Y + EYE_RADIUS) && !DisguiseRenderer.hidesTheEyes(pose.disguise())) drawEyes(painter, pose, color, frame);
        if (!frame.showsFront(MOUTH_Y, MOUTH_Y + SMILE_RADIUS) || DisguiseRenderer.hidesTheMouth(pose.disguise())) return;
        frame.enterOnFront(painter, 0, MOUTH_Y);
        drawMouth(painter, pose, color);
        frame.leaveFront(painter);
    }

    private void drawEyes(Painter painter, Pose pose, int color, BodyFrame frame) {
        float y = EYE_Y + LOOK_Y * pose.lookY();
        float shift = LOOK_X * pose.lookX();
        float radius = EYE_RADIUS * pose.eyeSize();
        for (int side = -1; side <= 1; side += 2) {
            float x = side * EYE_X + shift;
            // A wink shuts the right eye only.
            float openness = side > 0 ? pose.eyeOpenness() * (1 - Easing.clamp01(pose.wink())) : pose.eyeOpenness();
            frame.enterOnFront(painter, x, y);
            if (openness < CLOSED_BELOW) {
                painter.fillRoundRect(x - CLOSED_HALF_WIDTH, y - CLOSED_HALF_HEIGHT, x + CLOSED_HALF_WIDTH, y + CLOSED_HALF_HEIGHT,
                        CLOSED_HALF_HEIGHT, color);
            } else if (pose.eyeSmile() > ARCS_ABOVE) {
                // Squinting with joy: an arch like a closed, smiling eye.
                float arc = radius * 0.95f, top = y - arc * 0.45f;
                painter.strokeArc(x - arc, top, x + arc, top + 2 * arc, 180, 180, STROKE, color);
            } else {
                // Starting to squint flattens the eyes a little before they turn into arcs.
                float half = Math.max(0.03f, radius * openness * (1 - 0.4f * Easing.clamp01(pose.eyeSmile() / ARCS_ABOVE)));
                painter.fillOval(x - radius, y - half, x + radius, y + half, color);
            }
            if (pose.lashes() > LASHES_FROM) drawLashes(painter, side, x, y, radius, openness, pose.lashes(), color);
            if (pose.brows() > BROWS_FROM) drawBrow(painter, side, x, y - radius, radius, pose.brows(), pose.browLift(), color);
            frame.leaveFront(painter);
        }
    }

    /**
     * Three lashes on the outer half of the upper lid of the eye at {@code x}, {@code y}. Where they grow and point
     * follows from the lid's openness alone, whichever shape the eye is drawn as, so they never jump as it shuts.
     */
    private static void drawLashes(Painter painter, int side, float x, float y, float radius, float openness, float grown, int color) {
        for (int i = 0; i < LASH_LENGTHS.length; i++) {
            double root = Math.toRadians(LASH_OPEN_DEGREES[i]);
            double points = Math.toRadians(Easing.mix(LASH_SHUT_DEGREES[i], LASH_OPEN_DEGREES[i], openness));
            float length = 2 * radius * LASH_LENGTHS[i] * grown;
            float rootX = x + side * Easing.mix(CLOSED_HALF_WIDTH * LASH_SHUT_ROOTS[i], radius * (float) Math.cos(root), openness);
            float rootY = y + Easing.mix(CLOSED_HALF_HEIGHT, -radius * (float) Math.sin(root), openness);
            painter.strokeLine(rootX, rootY, rootX + side * length * (float) Math.cos(points), rootY - length * (float) Math.sin(points),
                    2 * radius * LASH_WIDTH * grown, color);
        }
    }

    /**
     * The brow over the eye at {@code x} whose top is at {@code eyeTop}: a flat arch that grows out from its middle and,
     * raised, rises, arches more and turns its inner end, by the nose, up.
     */
    private static void drawBrow(Painter painter, int side, float x, float eyeTop, float radius, float grown, float lift, int color) {
        float half = BROW_HALF_WIDTH * radius * grown, arch = half * (BROW_ARCH + BROW_ARCH * lift);
        // The brow's middle, its highest point, is the top of the arc's box.
        float middle = eyeTop - BROW_GAP - BROW_RISE * lift;
        painter.save();
        painter.translate(x, middle);
        painter.rotate(side * BROW_TURN * lift);
        painter.translate(-x, -middle);
        painter.strokeArc(x - half, middle, x + half, middle + 2 * arch, BROW_START, BROW_SWEEP, BROW_WIDTH * radius * grown, color);
        painter.restore();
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
            case ROUND: {
                float radius = Easing.mix(ROUND_MIN_RADIUS, ROUND_MAX_RADIUS, pose.mouthOpenness()), y = MOUTH_Y + ROUND_DROP;
                painter.strokeArc(-radius, y - radius, radius, y + radius, 0, 360, STROKE, color);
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
