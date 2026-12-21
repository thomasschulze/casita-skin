// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Accent;
import io.github.thomasschulze.casita.animation.Easing;
import io.github.thomasschulze.casita.animation.Idea;
import io.github.thomasschulze.casita.animation.Pose;

/**
 * The thought bubbles that rise from the roof up and to the right, shaded balls in the house's color: they pop in one
 * after another, bob gently and hang off the roof as it bends and dips. When an idea comes they gather: the small ones
 * drift into the large one, which swells to the size of the bulb's glass and clears, leaving the bend of the house for the
 * place in the scene where the bulb hangs. Stateless.
 */
final class ThoughtBubbles {
    /** The bubbles: x, y and radius, as on the ESP32-S3-Box casita. The large one hangs where the bulb lights up. */
    private static final float[][] BUBBLES = {{0.2375f, -0.2625f, 0.028f}, {0.325f, -0.3375f, 0.05f}, {IdeaBulb.X, IdeaBulb.Y, 0.069f}};
    private static final int LARGE = BUBBLES.length - 1;
    /** By how much of the gathering each small bubble has reached the large one, and from when on that one clears to glass. */
    private static final float[] JOINED = {0.72f, 0.56f};
    private static final float CLEARS_FROM = 0.5f;
    /** How far toward the light a ball's lit side lies: more from the front than from the side. */
    private static final float SIDEWAYS = 0.6f;

    /** Draws the thoughts of {@code pose} around the house whose body is {@code body}, painted {@code color} before the light falls on it. */
    void draw(Painter painter, Pose pose, BodyFrame body, int color, PropLight light) {
        Accent thoughts = pose.thoughts();
        if (!thoughts.showing()) return;
        float gathered = Idea.gathered(pose.bulb()), free = Easing.smooth(gathered);
        float size = (float) Math.sqrt(Math.abs(pose.drawnScaleX() * pose.drawnScaleY()));
        // The large one is where the bulb lights up, and draws the others there.
        float largeX = IdeaBulb.x(pose.bulb(), body), largeY = IdeaBulb.y(pose.bulb(), body);
        int lit = light.lit(color), shade = light.shade(color);
        // As it clears to glass, what is left of the others clears with it.
        float seen = 1 - Easing.smooth((gathered - CLEARS_FROM) / (1 - CLEARS_FROM));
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
            if (seen <= 0 || radius <= 0) continue;
            painter.fillBall(x, y - 0.015f * bob, radius * grown * (1 + 0.08f * bob), SIDEWAYS * light.towardX(), SIDEWAYS * light.towardY(),
                    Colors.fade(lit, seen), Colors.fade(shade, seen));
        }
        painter.restore();
    }
}
