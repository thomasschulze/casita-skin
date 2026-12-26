// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import static io.github.thomasschulze.casita.animation.Easing.bump;
import static io.github.thomasschulze.casita.animation.Easing.clamp01;
import static io.github.thomasschulze.casita.animation.Easing.fraction;
import static io.github.thomasschulze.casita.animation.Easing.smooth;
import static io.github.thomasschulze.casita.animation.Easing.wave;

import io.github.thomasschulze.casita.animation.Accent;
import io.github.thomasschulze.casita.animation.Pose;
import java.util.Arrays;
import java.util.Map;

/**
 * Draws what floats around the house: listening sound waves, z's as it sleeps and, for the screensaver, music notes, all
 * in its color, and hearts, a tear, glints of amazement and a drop of sweat: all flat, in one color each, with no ink
 * or shading, but for the soft gold of the screensaver's low sun, which lies on the hearts' side toward it and on every other accent as
 * a whole. The thoughts, steam and bulb have classes of their own
 * ({@link ThoughtBubbles}, {@link SteamPlume}, {@link IdeaBulb}). Everything stays inside the figure's room, {@link CasitaGeometry#FIGURE_WIDTH} by {@link CasitaGeometry#FIGURE_HEIGHT}, but the
 * music notes, which rise about 0.002 house widths above it just before each third of their cycle: they play only in
 * the screensaver, which has room around the figure. The glints move with the roof's tip as the roof dips (see
 * {@link HouseShape}) and ride the bend as the points of the roof under them do. What sits on the body,
 * the sound waves at its walls, the tear and the drop of sweat, rides the bend with it (see {@link BodyFrame#enterAt});
 * the rest stays put, but for the notes, which make room for a turned house.
 */
final class AccentRenderer {
    private static final int WAVE_RINGS = 3;
    private static final int SNORE_LETTERS = 3;
    /** The z's, the notes, the hearts and a gilded thought bubble are made this many times larger than their units, as the canvas keeps a path at its size. */
    static final float DRAWN = 100;
    /** A z's half height at its settled size, and how thick its strokes are once it has popped up, in house widths. */
    private static final float LETTER = 0.029f, LETTER_STROKE = 0.022f;
    /** How far each z leans, in degrees clockwise, and how far it rocks either way as it drifts. */
    private static final float[] LETTER_TILTS = {-14, 9, -4};
    private static final float LETTER_ROCK = 5;
    /** The z's, one for each hundredth of their strokes' width against their half height, which narrows as they grow past their size. */
    private final Map<Integer, Outline> letters = new KeptMap<>(64);
    private static final int NOTES = 3;
    /** How far aside the notes keep from a house turned sideways where they start, in house widths. */
    private static final float NOTES_ASIDE = 0.12f;
    /** A note's head is this wide either side of its middle at its starting size, in house widths, and its other parts are measured in it. */
    private static final float NOTE_HEAD = 0.045f;
    /** An eighth note, its head's middle at the origin, drawn as one shape so a fading note shows no darker joins. */
    static final Outline NOTE = note();
    private static final int HEARTS = 3;
    /** The glints of amazement: the direction each flies off in, in degrees from straight up, in the order they pop. */
    private static final float[] SPARKLE_ANGLES = {-15, 45, -75, 15, -45, 75};
    /** Where the glints burst from, above the middle of the roof. */
    private static final float SPARKLE_FROM_Y = -0.22f;
    /** How far the heart's lower sides swell out from the classic curve's toward a sine's, 0 to 1. */
    private static final float HEART_PLUMP = 0.6f;
    /** How far the heart is raised, in its units, so it reaches about as far above its middle as below: its point reaches lower than its lobes. */
    private static final float HEART_RAISE = 0.14f;
    /**
     * A heart one unit wide either side of its middle, drawn as one shape so a fading heart shows no seams: two round
     * lobes meeting in a soft notch at the top and a rounded point at the bottom, on one smooth curve all round.
     */
    private static final Outline HEART = heart(32);

    /**
     * A heart through {@code count} points: the classic heart curve, x = sin³ t and y from four cosines, for its lobes and
     * notch; below its widest, x is taken {@link #HEART_PLUMP} of the way to sin t, so its lower sides swell out and its
     * point is round rather than pinched. Both halves meet at the widest, where x is 1 either way and runs straight down,
     * so no kink shows. One unit wide either side of its middle and about as tall, made {@link #DRAWN} times as
     * large. The outline runs through the middles of its edges.
     */
    private static Outline heart(int count) {
        float[] points = new float[2 * count];
        for (int i = 0; i < count; i++) {
            double t = 2 * Math.PI * i / count, sin = Math.sin(t);
            double y = 13 * Math.cos(t) - 5 * Math.cos(2 * t) - 2 * Math.cos(3 * t) - Math.cos(4 * t);
            double plump = Math.cos(t) < 0 ? HEART_PLUMP : 0;
            points[2 * i] = (float) (sin * (plump + (1 - plump) * sin * sin)) * DRAWN;
            points[2 * i + 1] = (float) (-y / 16 - HEART_RAISE) * DRAWN;
        }
        return Outline.smoothPolygon(points);
    }

    /**
     * An eighth note in units of its head's half width, made {@link #DRAWN} times as large: an oval head; a stem
     * whose right edge runs straight up from the head's right end; and a flag as wide running down to the right from the
     * stem's top, one head's half width across and as far down. Its round ends and the head are traced through points on
     * them; the head runs smoothly on into the stem, the other joins are sharp.
     */
    private static Outline note() {
        float half = 0.008f / NOTE_HEAD, stemX = 1 - half, top = -0.12f / NOTE_HEAD;
        float headHeight = 0.75f, joinAngle = -(float) Math.acos(stemX - half);
        int flagEnd = 6, stemTop = 5, steps = 20;
        double step = (2 * Math.PI + joinAngle) / steps;
        float[] points = new float[128], cuts = new float[64];
        int count = 0;
        // Up the stem's right edge to the flag's lower edge, the flag's round end, the stem's round top, down to the head.
        // The head's right end is cut to the middle of its last chord, so the head runs on into the stem without a kink.
        count = corner(points, cuts, count, 1, 0, (float) Math.hypot(1 - Math.cos(step), headHeight * Math.sin(step)) / 2);
        count = corner(points, cuts, count, 1, top + half * (1 + (float) Math.sqrt(2)), 0);
        count = arc(points, cuts, count, stemX + 1, top + 1, half, 135, -45, flagEnd);
        count = arc(points, cuts, count, stemX, top, half, -45, -180, stemTop);
        count = corner(points, cuts, count, stemX - half, headHeight * (float) Math.sin(joinAngle), 0);
        // Round the head the long way, from where the stem leaves it back to its right end.
        for (int i = 1; i < steps; i++) {
            double angle = joinAngle - i * step;
            count = corner(points, cuts, count, (float) Math.cos(angle), headHeight * (float) Math.sin(angle), Float.MAX_VALUE);
        }
        return Outline.scaled(Arrays.copyOf(points, 2 * count), Arrays.copyOf(cuts, count), DRAWN);
    }

    /** Puts the corner {@code x}, {@code y} with its cut at {@code count} and returns the next free place. */
    private static int corner(float[] points, float[] cuts, int count, float x, float y, float cut) {
        points[2 * count] = x;
        points[2 * count + 1] = y;
        cuts[count] = cut;
        return count + 1;
    }

    /**
     * Puts {@code steps} + 1 points along a circle around {@code cx}, {@code cy}, {@code radius} large, from {@code from}
     * to {@code to} degrees clockwise from the right on screen, each cut to the middles of the chords between them.
     */
    private static int arc(float[] points, float[] cuts, int count, float cx, float cy, float radius, float from, float to, int steps) {
        float step = (to - from) / steps, cut = radius * (float) Math.abs(Math.sin(Math.toRadians(step / 2)));
        for (int i = 0; i <= steps; i++) {
            double angle = Math.toRadians(from + i * step);
            count = corner(points, cuts, count, cx + radius * (float) Math.cos(angle), cy + radius * (float) Math.sin(angle), cut);
        }
        return count;
    }

    /** A four-pointed glint one unit either side of its middle. */
    static final Outline GLINT = Outline.roundedPolygon(
            new float[] {0, -1, 0.2f, -0.2f, 1, 0, 0.2f, 0.2f, 0, 1, -0.2f, 0.2f, -1, 0, -0.2f, -0.2f},
            new float[] {0.08f, 0.05f, 0.08f, 0.05f, 0.08f, 0.05f, 0.08f, 0.05f});

    /** A drop one unit either side of its middle: a point on top, round below. */
    static final Outline TEAR = Outline.roundedPolygon(
            new float[] {0, -1.25f, 0.8f, 0.2f, 0, 1, -0.8f, 0.2f},
            new float[] {0.08f, 0.6f, 0.75f, 0.6f});

    /**
     * Draws the accents of {@code pose} in the body {@code frame}, already entered, around the house whose color is
     * {@code body}, under {@code light}.
     */
    void draw(Painter painter, Pose pose, int body, BodyFrame frame, PropLight light) {
        int color = light.gildedWhole(body);
        if (pose.soundWaves().showing()) drawSoundWaves(painter, pose, color, frame);
        if (pose.snore().showing()) drawSnore(painter, pose.snore(), color);
        if (pose.notes().showing()) drawNotes(painter, pose.notes(), color, frame);
        if (pose.hearts().showing()) drawHearts(painter, pose.hearts(), light.onTurned(pose.tilt()));
        if (pose.tear().showing()) drawTear(painter, pose, frame, light);
        if (pose.sweat().showing()) drawSweat(painter, pose.sweat(), frame, light);
        if (pose.sparkles().showing()) drawSparkles(painter, pose.sparkles(), frame, light);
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
     * z's of three strokes in the house's color pop up one after another above the roof's right side, a little past their
     * size, each leaning its own way, then sway up and to the right, rocking and growing, and fade.
     */
    private void drawSnore(Painter painter, Accent snore, int color) {
        for (int i = 0; i < SNORE_LETTERS; i++) {
            float progress = fraction(snore.cycle() + i / (float) SNORE_LETTERS);
            float seen = snore.visibility() * smooth(progress / 0.08f) * (1 - smooth((progress - 0.7f) / 0.3f));
            if (seen <= 0) continue;
            float x = 0.27f + 0.3f * progress + 0.02f * wave(progress, 0.5f), y = -0.27f - 0.29f * progress;
            float size = letterSize(progress), half = LETTER * size;
            // Its strokes thicken as it pops up, then keep their width as it grows on.
            int stroke = Math.round(100 * LETTER_STROKE / LETTER / Math.max(1, size));
            painter.save();
            painter.translate(x, y);
            painter.rotate(LETTER_TILTS[i] + LETTER_ROCK * wave(progress, 0.6f));
            painter.scale(half / DRAWN, half / DRAWN);
            painter.fillOutline(letter(stroke), Colors.fade(color, seen));
            painter.restore();
        }
    }

    /** The z whose strokes are {@code stroke} hundredths of its half height wide, kept once made. */
    private Outline letter(int stroke) {
        Outline letter = letters.get(stroke);
        if (letter == null) {
            letter = z(stroke / 100f);
            letters.put(stroke, letter);
        }
        return letter;
    }

    /**
     * A z one unit high either side of its middle, made {@link #DRAWN} times as large, as one shape: a top bar, a
     * diagonal down to the left and a bottom bar, each {@code stroke} wide, their outer corners rounded as a stroke's
     * round ends are, so a fading z shows no darker spots where its strokes would overlap.
     */
    private static Outline z(float stroke) {
        float h = 1, t = stroke / 2, slant = t * (float) (Math.sqrt(2) - 1), across = t * (float) (Math.sqrt(2) + 1);
        float[] points = {
            -h - t, -h - t, h + t, -h - t, h + t, -h + t, h + slant, -h + t, -h + across, h - t, h + t, h - t,
            h + t, h + t, -h - t, h + t, -h - t, h - t, -h - slant, h - t, h - across, -h + t, -h - t, -h + t,
        };
        float[] cuts = {t, t, t, 0, 0, t, t, t, t, 0, 0, t};
        return Outline.scaled(points, cuts, DRAWN);
    }

    /** How large a z is {@code progress} into its rise, 0 to 1, against its settled size: it pops past it, then grows. */
    static float letterSize(float progress) {
        float pop = 0.25f * bump(clamp01((progress - 0.04f) / 0.2f));
        return smooth(progress / 0.12f) * (1 + pop) * (1 + progress);
    }

    /**
     * Eighth notes in the house's color rise and sway on the left of the roof, growing and fading. They come in and go
     * fast, solid most of their way. While the house shows a corner as it turns, which reaches farther out than its walls,
     * those low beside it keep out of its way.
     */
    private void drawNotes(Painter painter, Accent notes, int color, BodyFrame frame) {
        for (int i = 0; i < NOTES; i++) {
            float progress = fraction(notes.cycle() + i / (float) NOTES);
            float x = -0.42f - 0.26f * progress + 0.04f * wave(progress * 1.5f + i * 0.3f, 1);
            x -= NOTES_ASIDE * Math.abs(frame.turnSin()) * (1 - progress);
            float y = -0.194f - 0.3f * progress;
            float size = 1 + 0.4f * progress, seen = clamp01(2 * notes.visibility() * bump(progress));
            stamp(painter, NOTE, x, y, NOTE_HEAD * size / DRAWN, Colors.fade(color, seen));
        }
    }

    /** A tear wells up under the left eye, runs down the wall and fades before the floor. */
    private void drawTear(Painter painter, Pose pose, BodyFrame frame, PropLight light) {
        float p = clamp01(pose.tear().cycle());
        float well = clamp01(p / 0.25f), run = clamp01((p - 0.25f) / 0.65f), fade = 1 - clamp01((p - 0.85f) / 0.15f);
        if (pose.tear().visibility() * fade <= 0.01f) return;
        // Under the eye where it looks, as the face draws it.
        float x = -CasitaGeometry.EYE_X + CasitaGeometry.LOOK_X * pose.lookX();
        float from = CasitaGeometry.EYE_Y + CasitaGeometry.LOOK_Y * pose.lookY() + CasitaGeometry.EYE_RADIUS * pose.eyeSize() * 0.7f + 0.03f;
        float y = from + (0.4f - from) * run * run;
        float half = 0.05f * (0.4f + 0.6f * well);
        frame.enterOnFront(painter, x, y);
        stamp(painter, TEAR, x, y, half, Colors.fade(light.gildedWhole(CasitaStyle.TEAR_COLOR), pose.tear().visibility() * fade));
        frame.leaveFront(painter);
    }

    /** Fills a shape drawn one unit either side of its middle, with its middle at {@code x}, {@code y} and {@code half} units across. */
    private static void stamp(Painter painter, Outline shape, float x, float y, float half, int color) {
        painter.save();
        painter.translate(x, y);
        painter.scale(half, half);
        painter.fillOutline(shape, color);
        painter.restore();
    }

    /** The same for a shape made {@link #DRAWN} times as large, a low sun's gold on its side toward {@code light}. */
    static void stampGilded(Painter painter, Outline shape, float x, float y, float half, int color, PropLight light) {
        painter.save();
        painter.translate(x, y);
        painter.scale(half / DRAWN, half / DRAWN);
        CloudLobe.fillGilded(painter, shape, 0, 0, DRAWN, light, color, color);
        painter.restore();
    }

    /** Little red hearts float up on the right of the roof, growing and fading. They come in and go fast, solid red most of their way. */
    private void drawHearts(Painter painter, Accent hearts, PropLight light) {
        for (int i = 0; i < HEARTS; i++) {
            float progress = fraction(hearts.cycle() + i / (float) HEARTS);
            float x = 0.24f + 0.2f * progress + 0.03f * wave(progress + i * 0.4f, 1);
            float y = -0.3f - 0.26f * progress;
            float half = 0.04f + 0.03f * progress;
            float seen = clamp01(2 * hearts.visibility() * bump(progress));
            int color = Colors.fade(CasitaStyle.HEART_COLOR, seen);
            if (light.gilds()) stampGilded(painter, HEART, x, y, half, color, light);
            else stamp(painter, HEART, x, y, half / DRAWN, color);
        }
    }

    /** A drop of sweat wells up under the right of the roof, runs down the wall and fades before the floor. */
    private void drawSweat(Painter painter, Accent sweat, BodyFrame frame, PropLight light) {
        float p = clamp01(sweat.cycle());
        float well = clamp01(p / 0.2f), run = clamp01((p - 0.2f) / 0.7f), fade = 1 - clamp01((p - 0.8f) / 0.2f);
        if (sweat.visibility() * fade <= 0.01f) return;
        float x = 0.36f + 0.02f * run, y = -0.03f + 0.38f * run * run;
        float half = 0.06f * (0.4f + 0.6f * well);
        frame.enterAt(painter, x, y);
        stamp(painter, TEAR, x, y, half, Colors.fade(light.gildedWhole(CasitaStyle.TEAR_COLOR), sweat.visibility() * fade));
        frame.leaveAt(painter);
    }

    /**
     * Glints pop out one after another from above the roof, fly outward and fade. They move with the roof's tip as the
     * roof dips, and each rides the bend at its own place ({@link BodyFrame#enterAt}), so they hang off the roof as at rest.
     */
    private void drawSparkles(Painter painter, Accent sparkles, BodyFrame frame, PropLight light) {
        int color = light.gildedWhole(CasitaStyle.SPARKLE_COLOR);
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
            stamp(painter, GLINT, x, y, half, Colors.fade(color, alpha));
            frame.leaveAt(painter);
        }
        painter.restore();
    }
}
