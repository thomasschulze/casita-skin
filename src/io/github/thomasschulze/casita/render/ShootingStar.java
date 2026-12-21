// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Easing;
import io.github.thomasschulze.casita.animation.Salt;

/**
 * The shooting star: a bright head with a soft glow, one smooth tail that tapers and fades behind it, and a few warm
 * sparks that it lets go along the way, which slow down, sink and die out. All of it fades in and out as it crosses and
 * is dimmed like the stars by clouds. Immutable.
 */
final class ShootingStar {
    /** The head's radius and how long the tail is, as shares of the screen's shorter side, and the glow in head radii. */
    static final float HEAD = 0.006f;
    private static final float TAIL = 0.42f, GLOW = 7f, GLOW_OPACITY = 0.55f;
    /** The tail, a wide faint layer and a slim bright one in it, so its edge is soft: half their widths in head radii and their strength. */
    private static final Outline[] TAPERS = {taper(1.7f), taper(1.15f), taper(0.7f)};
    private static final float[] TAPER_OPACITIES = {0.16f, 0.3f, 0.8f};

    private static final int SPARKS = 5;
    /** When the first spark leaves the head, how long after it each next one does and how long each lives, as shares of the crossing. */
    private static final float SPARK_FROM = 0.2f, SPARK_EVERY = 0.11f, SPARK_LIFE = 0.3f;
    /** How far along the path a spark still flies after it is let go, as a share of it, and how far it sinks, as a share of the shorter side. */
    private static final float SPARK_FLIGHT = 0.1f, SPARK_FALL = 0.06f;

    /**
     * Draws it {@code progress} of the way along its path, 0 to 1, on the screen of {@code layout}.
     *
     * @param starlight how much of it shows through the weather and the twilight, 0 to 1
     */
    void draw(Painter painter, ShowLayout layout, float progress, float starlight) {
        float side = layout.screen().side, shown = starlight * (float) Math.sqrt(Easing.bump(progress));
        ShowLayout.Spot head = layout.shootingStarAt(progress);
        drawSparks(painter, layout, progress, starlight, side);
        painter.fillGlow(head.x(), head.y(), GLOW * HEAD * side, Colors.fade(NightPalette.SHOOTING_STAR_TAIL, GLOW_OPACITY * shown));
        painter.save();
        painter.translate(head.x(), head.y());
        painter.rotate((float) Math.toDegrees(Math.atan2(-layout.shootingStarRunY(), -layout.shootingStarRunX())));
        painter.scale(TAIL * side, TAIL * side);
        for (int i = 0; i < TAPERS.length; i++) {
            painter.fillOutlineGradient(TAPERS[i], 0, 0, Colors.fade(NightPalette.SHOOTING_STAR, TAPER_OPACITIES[i] * shown), 1, 0, NightPalette.SHOOTING_STAR_TAIL & 0xFFFFFF);
        }
        painter.restore();
        painter.fillCircle(head.x(), head.y(), HEAD * side, Colors.fade(NightPalette.SHOOTING_STAR, shown));
    }

    private static void drawSparks(Painter painter, ShowLayout layout, float progress, float starlight, float side) {
        for (int i = 0; i < SPARKS; i++) {
            float left = SPARK_FROM + i * SPARK_EVERY, age = (progress - left) / SPARK_LIFE;
            if (age <= 0 || age >= 1) continue;
            // It starts out as fast as the head and runs out of speed while it falls ever faster.
            float spent = 1 - age, flown = SPARK_FLIGHT * (1 - spent * spent * spent) * (0.7f + 0.3f * Easing.noise(i, Salt.SPARK_FLIGHT));
            ShowLayout.Spot from = layout.shootingStarAt(left);
            float x = from.x() + layout.shootingStarRunX() * flown, y = from.y() + layout.shootingStarRunY() * flown + SPARK_FALL * side * age * age;
            float size = HEAD * (0.75f - 0.12f * (i % 3)) * (1 - 0.5f * age);
            painter.fillCircle(x, y, size * side, Colors.fade(NightPalette.SPARK, starlight * Easing.smooth(8 * age) * (1 - age * age)));
        }
    }

    /** A tail along x, from its round end at 0, where it is widest, to its tip at 1, in lengths of the tail. */
    private static Outline taper(float halfWidthInHeads) {
        float half = halfWidthInHeads * HEAD / TAIL;
        return Outline.roundedPolygon(new float[] {-half, -half, 0.2f, -0.72f * half, 1, 0, 0.2f, 0.72f * half, -half, half},
                new float[] {half, 0.2f, 0.001f, 0.2f, half});
    }
}
