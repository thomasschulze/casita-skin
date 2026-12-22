// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Accent;
import io.github.thomasschulze.casita.animation.Easing;
import io.github.thomasschulze.casita.animation.Idea;
import io.github.thomasschulze.casita.animation.Pose;

/**
 * The thought bubbles that rise from the roof up and to the right, white comic bubbles inked in black: two round ones and
 * a large one with a cloud's scalloped edge. They pop in one after another, bob gently, the large one rocking a little,
 * and hang off the roof as it bends and dips. When an idea comes they gather: the small ones drift into the large one,
 * which swells to the size of the bulb's glass and fades as the glass shows, leaving the bend of the house for the place
 * in the scene where the bulb hangs. Stateless.
 */
final class ThoughtBubbles {
    /** The large one's radius before it swells into the bulb's glass, in house widths. */
    static final float LARGE_RADIUS = 0.069f;
    /** The bubbles: x, y and radius, as on the ESP32-S3-Box casita. The large one hangs where the bulb lights up. */
    private static final float[][] BUBBLES = {{0.2375f, -0.2625f, 0.028f}, {0.325f, -0.3375f, 0.05f}, {IdeaBulb.X, IdeaBulb.Y, LARGE_RADIUS}};
    private static final int LARGE = BUBBLES.length - 1;
    /** By how much of the gathering each small bubble has reached the large one. */
    private static final float[] JOINED = {0.72f, 0.56f};
    /** From when on in the gathering the large one clears to glass: once the glass is fully there under it, so no sky shows between. */
    private static final float CLEARS_FROM = IdeaBulb.GLASS_BY;
    /** From when on in the gathering their ink clears, as fast but ahead of the white, so they go pale, not grey, over the glass. */
    private static final float INK_CLEARS_FROM = CLEARS_FROM - 0.15f;
    /** How thick the ink runs round each bubble at its size, in house widths, and how far the large one rocks either way as it bobs, in degrees. */
    private static final float INK = 0.012f, ROCK = 4;
    /** The large one's edge: seven bumps, its ink as thick as the small ones'. */
    private static final InkedShape CLOUD = InkedShape.cloud(7, 0.2f, INK / BUBBLES[LARGE][2]);

    /** Draws the thoughts of {@code pose} around the house whose body is {@code body}. */
    void draw(Painter painter, Pose pose, BodyFrame body) {
        Accent thoughts = pose.thoughts();
        if (!thoughts.showing()) return;
        float gathered = Idea.gathered(pose.bulb()), free = Easing.smooth(gathered);
        float size = (float) Math.sqrt(Math.abs(pose.drawnScaleX() * pose.drawnScaleY()));
        // The large one is where the bulb lights up, and draws the others there.
        float largeX = IdeaBulb.x(pose.bulb(), body), largeY = IdeaBulb.y(pose.bulb(), body);
        // As it clears to glass, what is left of the others clears with it.
        float seen = 1 - Easing.smooth((gathered - CLEARS_FROM) / (1 - CLEARS_FROM));
        float inked = 1 - Easing.smooth((gathered - INK_CLEARS_FROM) / (1 - CLEARS_FROM));
        if (seen <= 0) return;
        painter.save();
        body.enterScene(painter);
        for (int i = 0; i < BUBBLES.length; i++) {
            float grown = Easing.clamp01(thoughts.visibility() * BUBBLES.length - i);
            if (grown <= 0) continue;
            float bob = Easing.wave(thoughts.cycle() - i * 0.2f, 1) * (1 - free);
            float x = largeX, y = largeY, radius = BUBBLES[i][2] * size;
            if (i == LARGE) {
                radius = Easing.mix(radius, IdeaBulb.RADIUS, free);
            } else {
                // A small one shrinks into the large one as it drifts there, and is gone as it arrives.
                float joined = Easing.smooth(gathered / JOINED[i]);
                x = Easing.mix(body.hungX(BUBBLES[i][0], BUBBLES[i][1]), largeX, joined);
                y = Easing.mix(body.hungY(BUBBLES[i][0], BUBBLES[i][1]), largeY, joined);
                radius *= 1 - joined * joined;
            }
            radius *= grown * (1 + 0.08f * bob);
            y -= 0.015f * bob;
            // The ink keeps its share of the bubble as it grows, swells and shrinks.
            if (i == LARGE) CLOUD.draw(painter, x, y, radius, ROCK * bob, seen, inked);
            else InkedShape.drawDisc(painter, x, y, radius, radius * INK / BUBBLES[i][2], seen, inked);
        }
        painter.restore();
    }
}
