// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import static io.github.thomasschulze.casita.animation.Easing.bump;
import static io.github.thomasschulze.casita.animation.Easing.clamp01;
import static io.github.thomasschulze.casita.animation.Easing.fraction;
import static io.github.thomasschulze.casita.animation.Easing.smooth;
import static io.github.thomasschulze.casita.animation.Easing.wave;

import io.github.thomasschulze.casita.animation.Accent;
import io.github.thomasschulze.casita.animation.Pose;

/**
 * Draws what floats around the house: listening sound waves and bold comic z's as it sleeps, and for the screensaver music notes,
 * hearts, a tear, glints of amazement and a drop of sweat. The thoughts, steam and bulb have classes of their own
 * ({@link ThoughtBubbles}, {@link SteamPlume}, {@link IdeaBulb}). Everything stays inside the figure's room, {@link CasitaGeometry#FIGURE_WIDTH} by {@link CasitaGeometry#FIGURE_HEIGHT}, but the
 * music notes, which rise about 0.009 house widths above it just before each third of their cycle: they play only in
 * the screensaver, which has room around the figure. The glints move with the roof's tip as the roof dips (see
 * {@link HouseShape}) and ride the bend as the points of the roof under them do. What sits on the body,
 * the sound waves at its walls, the tear and the drop of sweat, rides the bend with it (see {@link BodyFrame#enterAt});
 * the rest stays put.
 */
final class AccentRenderer {
    private static final int WAVE_RINGS = 3;
    private static final int SNORE_LETTERS = 3;
    /** A z's half height at its settled size, in house widths, and how thick its ink runs round it, in its own half heights. */
    private static final float LETTER = 0.029f, INK = 0.34f;
    /** How far each z leans, in degrees clockwise, and how far it rocks either way as it drifts. */
    private static final float[] LETTER_TILTS = {-14, 9, -4};
    private static final float LETTER_ROCK = 5;
    /** The z's are made this many times larger than their half height, as the canvas keeps a path at its size. */
    private static final float LETTER_DRAWN = 100;
    /**
     * A bold comic z one half height above and below its middle: a top bar rising a little to the right, a thick
     * diagonal and a wider bottom bar. Its ink is the same letter grown by {@link #INK} all round.
     */
    private static final float[] Z = {-0.8f, -1, 0.85f, -1.08f, 0.85f, -0.62f, -0.18f, 0.52f, 0.88f, 0.5f, 0.9f, 1, -0.85f, 1.06f,
        -0.85f, 0.62f, 0.15f, -0.55f, -0.8f, -0.55f};
    private static final float[] Z_CUTS = {0.12f, 0.12f, 0.06f, 0.06f, 0.06f, 0.12f, 0.12f, 0.06f, 0.06f, 0.06f};
    private static final Outline LETTER_FILL = letter(Z, 0), LETTER_INK = letter(Outline.inset(Z, -INK), INK);
    private static final int NOTES = 3;
    private static final float NOTE_RIM = 0.006f;
    private static final int HEARTS = 3;
    /** The glints of amazement: the direction each flies off in, in degrees from straight up, in the order they pop. */
    private static final float[] SPARKLE_ANGLES = {-15, 45, -75, 15, -45, 75};
    /** Where the glints burst from, above the middle of the roof. */
    private static final float SPARKLE_FROM_Y = -0.22f;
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
        if (pose.soundWaves().showing()) drawSoundWaves(painter, pose, color, frame);
        if (pose.snore().showing()) drawSnore(painter, pose.snore());
        if (pose.notes().showing()) drawNotes(painter, pose.notes());
        if (pose.hearts().showing()) drawHearts(painter, pose.hearts());
        if (pose.tear().showing()) drawTear(painter, pose, frame);
        if (pose.sweat().showing()) drawSweat(painter, pose.sweat(), frame);
        if (pose.sparkles().showing()) drawSparkles(painter, pose.sparkles(), frame);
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

    /**
     * Bold comic z's pop up one after another above the roof's right side, a little past their size, each leaning its own
     * way, then sway up and to the right, rocking and growing, and fade.
     */
    private void drawSnore(Painter painter, Accent snore) {
        for (int i = 0; i < SNORE_LETTERS; i++) {
            float progress = fraction(snore.cycle() + i / (float) SNORE_LETTERS);
            float seen = snore.visibility() * smooth(progress / 0.08f) * (1 - smooth((progress - 0.7f) / 0.3f));
            if (seen <= 0) continue;
            float x = 0.27f + 0.3f * progress + 0.02f * wave(progress, 0.5f), y = -0.27f - 0.29f * progress;
            float size = LETTER * letterSize(progress) / LETTER_DRAWN;
            painter.save();
            painter.translate(x, y);
            painter.rotate(LETTER_TILTS[i] + LETTER_ROCK * wave(progress, 0.6f));
            painter.scale(size, size);
            // Ink and white fade together, so a fading z still reads on a white card as on the night sky.
            painter.fillOutline(LETTER_INK, Colors.fade(CasitaStyle.SNORE_INK, seen));
            painter.fillOutline(LETTER_FILL, Colors.fade(CasitaStyle.SNORE_FILL, seen));
            painter.restore();
        }
    }

    /** How large a z is {@code progress} into its rise, 0 to 1, against its settled size: it pops past it, then grows. */
    static float letterSize(float progress) {
        float pop = 0.25f * bump(clamp01((progress - 0.04f) / 0.2f));
        return smooth(progress / 0.12f) * (1 + pop) * (1 + progress);
    }

    /** A z through {@code points} in its half heights, its corners rounded {@code grown} more, made {@link #LETTER_DRAWN} times as large. */
    private static Outline letter(float[] points, float grown) {
        float[] cuts = new float[Z_CUTS.length];
        for (int i = 0; i < cuts.length; i++) cuts[i] = Z_CUTS[i] + grown;
        return Outline.scaled(points, cuts, LETTER_DRAWN);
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

    /**
     * Glints pop out one after another from above the roof, fly outward and fade. They move with the roof's tip as the
     * roof dips, and each rides the bend at its own place ({@link BodyFrame#enterAt}), so they hang off the roof as at rest.
     */
    private void drawSparkles(Painter painter, Accent sparkles, BodyFrame frame) {
        HouseShape shape = frame.shape();
        painter.save();
        painter.translate(shape.dipX(), shape.dipY());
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
        painter.restore();
    }
}
