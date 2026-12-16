// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.haeuschen.render;

import static io.github.thomasschulze.haeuschen.animation.Easing.bump;
import static io.github.thomasschulze.haeuschen.animation.Easing.clamp01;
import static io.github.thomasschulze.haeuschen.animation.Easing.fraction;

import io.github.thomasschulze.haeuschen.animation.Pose;

/**
 * Draws what floats around the house: listening sound waves, thought bubbles and snoring z's, and for the screensaver
 * music notes, hearts and a tear. Everything stays inside the figure's room, {@link CasitaGeometry#FIGURE_WIDTH} by
 * {@link CasitaGeometry#FIGURE_HEIGHT}.
 */
final class AccentRenderer {
    /** Thought bubbles from the roof up and to the right: x, y and radius, as on the casita. */
    private static final float[][] BUBBLES = {{0.2375f, -0.2625f, 0.028f}, {0.325f, -0.3375f, 0.05f}, {0.43f, -0.45f, 0.069f}};
    private static final int WAVE_RINGS = 3;
    private static final int SNORE_LETTERS = 3;
    private static final int NOTES = 3;
    private static final int HEARTS = 3;
    /**
     * A heart one unit wide either side of its middle, drawn as one shape so a fading heart shows no seams: two
     * rounded lobes meeting in a notch at the top and a rounded point at the bottom.
     */
    static final Outline HEART = Outline.roundedPolygon(
            new float[] {0, -0.42f, 0.5f, -0.98f, 1.08f, -0.5f, 0.78f, 0.22f, 0, 1, -0.78f, 0.22f, -1.08f, -0.5f, -0.5f, -0.98f},
            new float[] {0.1f, 0.4f, 0.42f, 0.3f, 0.14f, 0.3f, 0.42f, 0.4f});

    /** A drop one unit either side of its middle: a point on top, round below. */
    static final Outline TEAR = Outline.roundedPolygon(
            new float[] {0, -1.25f, 0.8f, 0.2f, 0, 1, -0.8f, 0.2f},
            new float[] {0.08f, 0.6f, 0.75f, 0.6f});

    void draw(Painter painter, Pose pose, int color) {
        if (pose.soundWaves().visibility() > 0.01f) drawSoundWaves(painter, pose, color);
        if (pose.thoughts().visibility() > 0.01f) drawThoughts(painter, pose, color);
        if (pose.snore().visibility() > 0.01f) drawSnore(painter, pose, color);
        if (pose.notes().visibility() > 0.01f) drawNotes(painter, pose, color);
        if (pose.hearts().visibility() > 0.01f) drawHearts(painter, pose);
        if (pose.tear().visibility() > 0.01f) drawTear(painter, pose);
    }

    /** Ripples leave both walls and fade as they spread; a louder voice makes them stronger. */
    private void drawSoundWaves(Painter painter, Pose pose, int color) {
        float strength = pose.soundWaves().visibility() * (0.3f + 0.7f * clamp01(pose.soundLevel()));
        for (int ring = 0; ring < WAVE_RINGS; ring++) {
            float progress = fraction(pose.soundWaves().cycle() + ring / (float) WAVE_RINGS);
            float radius = 0.08f + 0.24f * progress;
            int ringColor = Colors.fade(color, strength * bump(progress));
            for (int side = -1; side <= 1; side += 2) {
                float cx = side * (CasitaGeometry.HALF_WIDTH - 0.02f);
                float cy = 0.17f;
                float start = side > 0 ? -35 : 145;
                painter.strokeArc(cx - radius, cy - radius, cx + radius, cy + radius, start, 70, 0.035f, ringColor);
            }
        }
    }

    /** The bubbles pop in one after another, then bob gently. */
    private void drawThoughts(Painter painter, Pose pose, int color) {
        for (int i = 0; i < BUBBLES.length; i++) {
            float grown = clamp01(pose.thoughts().visibility() * BUBBLES.length - i);
            if (grown <= 0) continue;
            double angle = 2 * Math.PI * (pose.thoughts().cycle() - i * 0.2f);
            float bob = -0.015f * (float) Math.sin(angle);
            float radius = BUBBLES[i][2] * grown * (1 + 0.08f * (float) Math.sin(angle));
            painter.fillCircle(BUBBLES[i][0], BUBBLES[i][1] + bob, radius, color);
        }
    }

    /** z's drift up and to the right, growing and fading. */
    private void drawSnore(Painter painter, Pose pose, int color) {
        for (int i = 0; i < SNORE_LETTERS; i++) {
            float progress = fraction(pose.snore().cycle() + i / (float) SNORE_LETTERS);
            float x = 0.3f + 0.25f * progress;
            float y = -0.3f - 0.28f * progress;
            float half = 0.03f + 0.035f * progress;
            int letter = Colors.fade(color, pose.snore().visibility() * bump(progress));
            float width = 0.022f;
            painter.strokeLine(x - half, y - half, x + half, y - half, width, letter);
            painter.strokeLine(x + half, y - half, x - half, y + half, width, letter);
            painter.strokeLine(x - half, y + half, x + half, y + half, width, letter);
        }
    }

    /** Eighth notes rise and sway on the left of the roof, growing and fading. */
    private void drawNotes(Painter painter, Pose pose, int color) {
        for (int i = 0; i < NOTES; i++) {
            float progress = fraction(pose.notes().cycle() + i / (float) NOTES);
            float x = -0.42f - 0.26f * progress + 0.04f * (float) Math.sin(2 * Math.PI * (progress * 1.5f + i * 0.3f));
            float y = -0.2f - 0.3f * progress;
            float size = 1 + 0.4f * progress;
            int note = Colors.fade(color, pose.notes().visibility() * bump(progress));
            float head = 0.045f * size, stemX = x + head * 0.85f, stemTop = y - 0.12f * size, width = 0.016f * size;
            painter.fillOval(x - head, y - head * 0.75f, x + head, y + head * 0.75f, note);
            painter.strokeLine(stemX, y, stemX, stemTop, width, note);
            painter.strokeLine(stemX, stemTop, stemX + 0.045f * size, stemTop + 0.045f * size, width, note);
        }
    }

    /** A tear wells up under the left eye, runs down the wall and fades before the floor. */
    private void drawTear(Painter painter, Pose pose) {
        float p = clamp01(pose.tear().cycle());
        float well = clamp01(p / 0.25f), run = clamp01((p - 0.25f) / 0.65f), fade = 1 - clamp01((p - 0.85f) / 0.15f);
        if (pose.tear().visibility() * fade <= 0.01f) return;
        // Under the eye where it looks, as the face draws it.
        float x = -CasitaGeometry.EYE_X + 0.035f * pose.lookX();
        float from = CasitaGeometry.EYE_Y + 0.03f * pose.lookY() + CasitaGeometry.EYE_RADIUS * pose.eyeSize() * 0.7f + 0.03f;
        float y = from + (0.4f - from) * run * run;
        float half = 0.05f * (0.4f + 0.6f * well);
        stamp(painter, TEAR, x, y, half, Colors.fade(CasitaStyle.TEAR_COLOR, pose.tear().visibility() * fade));
    }

    /** Fills a shape drawn one unit either side of its middle, with its middle at {@code x}, {@code y} and {@code half} units across. */
    private static void stamp(Painter painter, Outline shape, float x, float y, float half, int color) {
        painter.save();
        painter.translate(x, y);
        painter.scale(half, half);
        painter.fillOutline(shape, color);
        painter.restore();
    }

    /** Little hearts float up on the right of the roof, growing and fading. */
    private void drawHearts(Painter painter, Pose pose) {
        for (int i = 0; i < HEARTS; i++) {
            float progress = fraction(pose.hearts().cycle() + i / (float) HEARTS);
            float x = 0.24f + 0.2f * progress + 0.03f * (float) Math.sin(2 * Math.PI * (progress + i * 0.4f));
            float y = -0.3f - 0.26f * progress;
            float half = 0.04f + 0.03f * progress;
            stamp(painter, HEART, x, y, half, Colors.fade(CasitaStyle.HEART_COLOR, pose.hearts().visibility() * bump(progress)));
        }
    }
}
