// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.haeuschen.render;

import io.github.thomasschulze.haeuschen.animation.Pose;

/** Draws what floats around the house: listening sound waves, thought bubbles and snoring z's. */
final class AccentRenderer {
    /** Thought bubbles from the roof up and to the right: x, y and radius, as on the casita. */
    private static final float[][] BUBBLES = {{0.2375f, -0.2625f, 0.028f}, {0.325f, -0.3375f, 0.05f}, {0.43f, -0.45f, 0.069f}};
    private static final int WAVE_RINGS = 3;
    private static final int SNORE_LETTERS = 3;

    void draw(Painter painter, Pose pose, int color) {
        if (pose.soundWaves() > 0.01f) drawSoundWaves(painter, pose, color);
        if (pose.thoughts() > 0.01f) drawThoughts(painter, pose, color);
        if (pose.snore() > 0.01f) drawSnore(painter, pose, color);
    }

    /** Ripples leave both walls and fade as they spread; a louder voice makes them stronger. */
    private void drawSoundWaves(Painter painter, Pose pose, int color) {
        float strength = pose.soundWaves() * (0.3f + 0.7f * clamp01(pose.soundLevel()));
        for (int ring = 0; ring < WAVE_RINGS; ring++) {
            float progress = fraction(pose.soundCycle() + ring / (float) WAVE_RINGS);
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
            float grown = clamp01(pose.thoughts() * BUBBLES.length - i);
            if (grown <= 0) continue;
            double angle = 2 * Math.PI * (pose.thoughtCycle() - i * 0.2f);
            float bob = -0.015f * (float) Math.sin(angle);
            float radius = BUBBLES[i][2] * grown * (1 + 0.08f * (float) Math.sin(angle));
            painter.fillCircle(BUBBLES[i][0], BUBBLES[i][1] + bob, radius, color);
        }
    }

    /** z's drift up and to the right, growing and fading. */
    private void drawSnore(Painter painter, Pose pose, int color) {
        for (int i = 0; i < SNORE_LETTERS; i++) {
            float progress = fraction(pose.snoreCycle() + i / (float) SNORE_LETTERS);
            float x = 0.3f + 0.25f * progress;
            float y = -0.3f - 0.28f * progress;
            float half = 0.03f + 0.035f * progress;
            int letter = Colors.fade(color, pose.snore() * bump(progress));
            float width = 0.022f;
            painter.strokeLine(x - half, y - half, x + half, y - half, width, letter);
            painter.strokeLine(x + half, y - half, x - half, y + half, width, letter);
            painter.strokeLine(x - half, y + half, x + half, y + half, width, letter);
        }
    }

    private static float fraction(float value) {
        return value - (float) Math.floor(value);
    }

    private static float bump(float progress) {
        return (float) Math.sin(Math.PI * clamp01(progress));
    }

    private static float clamp01(float value) {
        return value < 0 ? 0 : value > 1 ? 1 : value;
    }
}
