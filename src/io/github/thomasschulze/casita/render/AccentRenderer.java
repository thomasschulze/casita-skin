// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import static io.github.thomasschulze.casita.animation.Easing.bump;
import static io.github.thomasschulze.casita.animation.Easing.clamp01;
import static io.github.thomasschulze.casita.animation.Easing.fraction;
import static io.github.thomasschulze.casita.animation.Easing.wave;

import io.github.thomasschulze.casita.animation.Accent;
import io.github.thomasschulze.casita.animation.Pose;

/**
 * Draws what floats around the house: listening sound waves, thought bubbles and snoring z's, and for the screensaver
 * music notes, hearts, a tear, glints of amazement, steam, a drop of sweat and the light bulb of an idea. Everything
 * stays inside the figure's room, {@link CasitaGeometry#FIGURE_WIDTH} by {@link CasitaGeometry#FIGURE_HEIGHT}, but the
 * music notes, which rise about 0.009 house widths above it just before each third of their cycle: they play only in
 * the screensaver, which has room around the figure. What hangs on the roof, the thought bubbles, steam, glints and
 * the bulb, moves with the roof's tip as the roof dips (see {@link HouseShape}) and rides the bend as the points of the
 * roof under it do, so it hangs off the roof as it does at rest. What sits on the body,
 * the sound waves at its walls, the tear and the drop of sweat, rides the bend with it (see {@link BodyFrame#enterAt});
 * the rest stays put.
 */
final class AccentRenderer {
    /** Thought bubbles from the roof up and to the right: x, y and radius, as on the ESP32-S3-Box casita. */
    private static final float[][] BUBBLES = {{0.2375f, -0.2625f, 0.028f}, {0.325f, -0.3375f, 0.05f}, {0.43f, -0.45f, 0.069f}};
    private static final int WAVE_RINGS = 3;
    private static final int SNORE_LETTERS = 3;
    private static final int NOTES = 3;
    private static final float NOTE_RIM = 0.006f;
    private static final int HEARTS = 3;
    /** The glints of amazement: the direction each flies off in, in degrees from straight up, in the order they pop. */
    private static final float[] SPARKLE_ANGLES = {-15, 45, -75, 15, -45, 75};
    /** Where the glints burst from, above the middle of the roof. */
    private static final float SPARKLE_FROM_Y = -0.22f;
    private static final int STEAM_PUFFS = 3;
    /** Where the bulb's glass sits: over the left of the roof, its radius and its glow's. */
    static final float BULB_X = -0.16f, BULB_Y = -0.52f, BULB_RADIUS = 0.085f, BULB_GLOW_RADIUS = 0.13f;
    private static final int BULB_RAYS = 5;
    /**
     * A heart one unit wide either side of its middle, drawn as one shape so a fading heart shows no seams: two
     * rounded lobes meeting in a notch at the top and a rounded point at the bottom.
     */
    static final Outline HEART = Outline.roundedPolygon(
            new float[] {0, -0.42f, 0.5f, -0.98f, 1.08f, -0.5f, 0.78f, 0.22f, 0, 1, -0.78f, 0.22f, -1.08f, -0.5f, -0.5f, -0.98f},
            new float[] {0.1f, 0.4f, 0.42f, 0.3f, 0.14f, 0.3f, 0.42f, 0.4f});

    /** A four-pointed glint one unit either side of its middle. */
    static final Outline GLINT = Outline.roundedPolygon(
            new float[] {0, -1, 0.2f, -0.2f, 1, 0, 0.2f, 0.2f, 0, 1, -0.2f, 0.2f, -1, 0, -0.2f, -0.2f},
            new float[] {0.08f, 0.05f, 0.08f, 0.05f, 0.08f, 0.05f, 0.08f, 0.05f});

    /** A drop one unit either side of its middle: a point on top, round below. */
    static final Outline TEAR = Outline.roundedPolygon(
            new float[] {0, -1.25f, 0.8f, 0.2f, 0, 1, -0.8f, 0.2f},
            new float[] {0.08f, 0.6f, 0.75f, 0.6f});

    /** Draws the accents of {@code pose} in the body {@code frame}, already entered, around the house. */
    void draw(Painter painter, Pose pose, int color, BodyFrame frame) {
        HouseShape shape = frame.shape();
        if (pose.soundWaves().showing()) drawSoundWaves(painter, pose, color, frame);
        if (pose.thoughts().showing() && onRoof(painter, shape)) {
            drawThoughts(painter, pose.thoughts(), color, frame);
            offRoof(painter, shape);
        }
        if (pose.snore().showing()) drawSnore(painter, pose.snore(), color);
        if (pose.notes().showing()) drawNotes(painter, pose.notes());
        if (pose.hearts().showing()) drawHearts(painter, pose.hearts());
        if (pose.tear().showing()) drawTear(painter, pose, frame);
        if (pose.steam().showing() && onRoof(painter, shape)) {
            drawSteam(painter, pose.steam(), frame);
            offRoof(painter, shape);
        }
        if (pose.sweat().showing()) drawSweat(painter, pose.sweat(), frame);
        if (pose.sparkles().showing() && onRoof(painter, shape)) {
            drawSparkles(painter, pose.sparkles(), frame);
            offRoof(painter, shape);
        }
        if (pose.bulb().showing() && onRoof(painter, shape)) {
            drawBulb(painter, pose.bulb(), frame);
            offRoof(painter, shape);
        }
    }

    /**
     * Moves the painter along with the roof's dip, for what hangs on the roof; each piece then rides the bend at its own
     * place ({@link BodyFrame#enterAt}), as a point of the body would, so it hangs off the roof as it does at rest.
     * Always true.
     */
    private static boolean onRoof(Painter painter, HouseShape shape) {
        if (shape != HouseShape.REST) {
            painter.save();
            painter.translate(shape.dipX(), shape.dipY());
        }
        return true;
    }

    private static void offRoof(Painter painter, HouseShape shape) {
        if (shape != HouseShape.REST) painter.restore();
    }

    /** Ripples leave both walls and fade as they spread; a louder voice makes them stronger. */
    private void drawSoundWaves(Painter painter, Pose pose, int color, BodyFrame frame) {
        float strength = pose.soundWaves().visibility() * (0.3f + 0.7f * clamp01(pose.soundLevel()));
        for (int side = -1; side <= 1; side += 2) {
            float cx = side * (CasitaGeometry.HALF_WIDTH - 0.02f), cy = 0.17f, start = side > 0 ? -35 : 145;
            frame.enterAt(painter, cx, cy);
            for (int ring = 0; ring < WAVE_RINGS; ring++) {
                float progress = fraction(pose.soundWaves().cycle() + ring / (float) WAVE_RINGS);
                float radius = 0.08f + 0.24f * progress;
                int ringColor = Colors.fade(color, strength * bump(progress));
                painter.strokeArc(cx - radius, cy - radius, cx + radius, cy + radius, start, 70, 0.035f, ringColor);
            }
            frame.leaveAt(painter);
        }
    }

    /** The bubbles pop in one after another, then bob gently. */
    private void drawThoughts(Painter painter, Accent thoughts, int color, BodyFrame frame) {
        for (int i = 0; i < BUBBLES.length; i++) {
            float grown = clamp01(thoughts.visibility() * BUBBLES.length - i);
            if (grown <= 0) continue;
            double angle = 2 * Math.PI * (thoughts.cycle() - i * 0.2f);
            float bob = -0.015f * (float) Math.sin(angle);
            float radius = BUBBLES[i][2] * grown * (1 + 0.08f * (float) Math.sin(angle));
            frame.enterAt(painter, BUBBLES[i][0], BUBBLES[i][1]);
            painter.fillCircle(BUBBLES[i][0], BUBBLES[i][1] + bob, radius, color);
            frame.leaveAt(painter);
        }
    }

    /** z's drift up and to the right, growing and fading. */
    private void drawSnore(Painter painter, Accent snore, int color) {
        for (int i = 0; i < SNORE_LETTERS; i++) {
            float progress = fraction(snore.cycle() + i / (float) SNORE_LETTERS);
            float x = 0.3f + 0.25f * progress;
            float y = -0.3f - 0.28f * progress;
            float half = 0.03f + 0.035f * progress;
            int letter = Colors.fade(color, snore.visibility() * bump(progress));
            float width = 0.022f;
            painter.strokeLine(x - half, y - half, x + half, y - half, width, letter);
            painter.strokeLine(x + half, y - half, x - half, y + half, width, letter);
            painter.strokeLine(x - half, y + half, x + half, y + half, width, letter);
        }
    }

    /**
     * Eighth notes rise and sway on the left of the roof, growing and fading: black, on a thin rim. The black comes in
     * before the rim and leaves after it, so the rim hardly shines through and the notes are black for as long as they show.
     */
    private void drawNotes(Painter painter, Accent notes) {
        for (int i = 0; i < NOTES; i++) {
            float progress = fraction(notes.cycle() + i / (float) NOTES);
            float x = -0.42f - 0.26f * progress + 0.04f * wave(progress * 1.5f + i * 0.3f, 1);
            float y = -0.194f - 0.3f * progress;
            float size = 1 + 0.4f * progress, ink = clamp01(2 * notes.visibility() * bump(progress));
            drawNote(painter, x, y, size, NOTE_RIM, Colors.fade(CasitaStyle.NOTE_RIM, ink * ink));
            drawNote(painter, x, y, size, 0, Colors.fade(CasitaStyle.NOTE_COLOR, ink));
        }
    }

    /** One note whose head is around {@code x}, {@code y}, each of its parts wider by {@code rim} all round. */
    private static void drawNote(Painter painter, float x, float y, float size, float rim, int argb) {
        float head = 0.045f * size, stemX = x + head * 0.85f, stemTop = y - 0.12f * size, width = 0.016f * size + 2 * rim;
        painter.fillOval(x - head - rim, y - head * 0.75f - rim, x + head + rim, y + head * 0.75f + rim, argb);
        painter.strokeLine(stemX, y, stemX, stemTop, width, argb);
        painter.strokeLine(stemX, stemTop, stemX + 0.045f * size, stemTop + 0.045f * size, width, argb);
    }

    /** A tear wells up under the left eye, runs down the wall and fades before the floor. */
    private void drawTear(Painter painter, Pose pose, BodyFrame frame) {
        float p = clamp01(pose.tear().cycle());
        float well = clamp01(p / 0.25f), run = clamp01((p - 0.25f) / 0.65f), fade = 1 - clamp01((p - 0.85f) / 0.15f);
        if (pose.tear().visibility() * fade <= 0.01f) return;
        // Under the eye where it looks, as the face draws it.
        float x = -CasitaGeometry.EYE_X + 0.035f * pose.lookX();
        float from = CasitaGeometry.EYE_Y + 0.03f * pose.lookY() + CasitaGeometry.EYE_RADIUS * pose.eyeSize() * 0.7f + 0.03f;
        float y = from + (0.4f - from) * run * run;
        float half = 0.05f * (0.4f + 0.6f * well);
        frame.enterAt(painter, x, y);
        stamp(painter, TEAR, x, y, half, Colors.fade(CasitaStyle.TEAR_COLOR, pose.tear().visibility() * fade));
        frame.leaveAt(painter);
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
    private void drawHearts(Painter painter, Accent hearts) {
        for (int i = 0; i < HEARTS; i++) {
            float progress = fraction(hearts.cycle() + i / (float) HEARTS);
            float x = 0.24f + 0.2f * progress + 0.03f * wave(progress + i * 0.4f, 1);
            float y = -0.3f - 0.26f * progress;
            float half = 0.04f + 0.03f * progress;
            stamp(painter, HEART, x, y, half, Colors.fade(CasitaStyle.HEART_COLOR, hearts.visibility() * bump(progress)));
        }
    }

    /** A drop of sweat wells up under the right of the roof, runs down the wall and fades before the floor. */
    private void drawSweat(Painter painter, Accent sweat, BodyFrame frame) {
        float p = clamp01(sweat.cycle());
        float well = clamp01(p / 0.2f), run = clamp01((p - 0.2f) / 0.7f), fade = 1 - clamp01((p - 0.8f) / 0.2f);
        if (sweat.visibility() * fade <= 0.01f) return;
        float x = 0.36f + 0.02f * run, y = -0.03f + 0.38f * run * run;
        float half = 0.06f * (0.4f + 0.6f * well);
        frame.enterAt(painter, x, y);
        stamp(painter, TEAR, x, y, half, Colors.fade(CasitaStyle.TEAR_COLOR, sweat.visibility() * fade));
        frame.leaveAt(painter);
    }

    /** Soft puffs of steam rise from the roof's tip, swaying, growing and fading. */
    private void drawSteam(Painter painter, Accent steam, BodyFrame frame) {
        for (int i = 0; i < STEAM_PUFFS; i++) {
            float progress = fraction(steam.cycle() + i / (float) STEAM_PUFFS);
            float x = (i % 2 == 0 ? 1 : -1) * 0.05f * progress + 0.025f * wave(progress + i * 0.37f, 1);
            float y = CasitaGeometry.ROOF_TIP_Y + 0.02f - 0.12f * progress;
            float radius = 0.03f + 0.045f * progress;
            frame.enterAt(painter, x, y);
            painter.fillCircle(x, y, radius, Colors.fade(CasitaStyle.STEAM_COLOR, 0.95f * steam.visibility() * (float) Math.sqrt(bump(progress))));
            frame.leaveAt(painter);
        }
    }

    /** Glints pop out one after another from above the roof, fly outward and fade. */
    private void drawSparkles(Painter painter, Accent sparkles, BodyFrame frame) {
        for (int i = 0; i < SPARKLE_ANGLES.length; i++) {
            float p = clamp01((sparkles.cycle() - 0.05f * i) / 0.7f);
            if (p <= 0) continue;
            float out = 1 - (1 - p) * (1 - p);
            double angle = Math.toRadians(SPARKLE_ANGLES[i]);
            float distance = 0.2f + 0.2f * out;
            float x = distance * (float) Math.sin(angle), y = SPARKLE_FROM_Y - distance * (float) Math.cos(angle);
            // Popping big at once, then shrinking as it fades; every other glint a little smaller.
            float half = (i % 2 == 0 ? 0.07f : 0.052f) * Math.min(clamp01(p / 0.12f), 1 - 0.5f * p);
            float alpha = sparkles.visibility() * (1 - clamp01((p - 0.55f) / 0.45f));
            frame.enterAt(painter, x, y);
            stamp(painter, GLINT, x, y, half, Colors.fade(CasitaStyle.SPARKLE_COLOR, alpha));
            frame.leaveAt(painter);
        }
    }

    /** The bulb pops up with a little overshoot, flashes a few rays and glows. */
    private void drawBulb(Painter painter, Accent bulb, BodyFrame frame) {
        float p = clamp01(bulb.cycle()), seen = bulb.visibility();
        float pop = clamp01(p / 0.12f);
        // Overshoots to 1.15 at about two thirds of the pop, then settles at 1.
        float size = pop < 1 ? pop * (1 + 0.45f * (1 - pop)) : 1;
        float r = BULB_RADIUS * size, cx = BULB_X, cy = BULB_Y;
        frame.enterAt(painter, cx, cy);
        painter.fillCircle(cx, cy, BULB_GLOW_RADIUS * size, Colors.fade(CasitaStyle.BULB_GLOW, 0.4f * seen));
        float rays = seen * (1 - clamp01((p - 0.35f) / 0.25f));
        if (rays > 0.01f) {
            int ray = Colors.fade(CasitaStyle.BULB_COLOR, rays);
            for (int i = 0; i < BULB_RAYS; i++) {
                double angle = Math.toRadians(-90 + 45 * (i - (BULB_RAYS - 1) / 2f));
                float cos = (float) Math.cos(angle), sin = (float) Math.sin(angle);
                painter.strokeLine(cx + cos * r * 1.3f, cy + sin * r * 1.3f, cx + cos * r * 1.55f, cy + sin * r * 1.55f, 0.02f, ray);
            }
        }
        painter.fillRoundRect(cx - 0.042f * size, cy + r * 0.7f, cx + 0.042f * size, cy + r * 0.7f + 0.055f * size, 0.015f * size,
                Colors.fade(CasitaStyle.BULB_BASE, seen));
        painter.fillCircle(cx, cy, r, Colors.fade(CasitaStyle.BULB_COLOR, seen));
        frame.leaveAt(painter);
    }
}
