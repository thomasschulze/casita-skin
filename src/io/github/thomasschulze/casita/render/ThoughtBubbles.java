// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Accent;
import io.github.thomasschulze.casita.animation.Easing;
import io.github.thomasschulze.casita.animation.Idea;
import io.github.thomasschulze.casita.animation.Pose;

/**
 * The thought bubbles that rise from the roof up and to the right, three flat round discs in the house's color, small to
 * large, as on the ESP32-S3-Box casita, in the screensaver with a low sun's soft gold on their side toward it. They pop in one after another, bob gently and hang off the roof as it bends and
 * dips. When an idea comes they gather: the small ones drift into the large one, which swells to the size of the bulb's
 * round glass and fades as the glass shows, leaving the bend of the house for the place in the scene where the bulb
 * hangs. Stateless.
 */
final class ThoughtBubbles {
    /** The large one's radius before it swells into the bulb's glass, in house widths. */
    static final float LARGE_RADIUS = 0.069f;
    /** The bubbles: x, y and radius, as on the ESP32-S3-Box casita. The large one hangs where the bulb lights up. */
    private static final float[][] BUBBLES = {{0.2375f, -0.2625f, 0.028f}, {0.325f, -0.3375f, 0.05f}, {IdeaBulb.X, IdeaBulb.Y, LARGE_RADIUS}};
    private static final int LARGE = BUBBLES.length - 1;
    /** By how much of the gathering each small bubble has reached the large one. */
    private static final float[] JOINED = {0.72f, 0.56f};
    /** How far a bubble swells and shrinks as it bobs, as a share of its radius. */
    private static final float BOB = 0.08f;
    /**
     * From when on in the gathering the large one clears to glass: once the glass is fully there under it, so no sky shows
     * between; the bulb's cap comes in with it, so no cap hangs under a whole bubble.
     */
    static final float CLEARS_FROM = IdeaBulb.GLASS_BY;

    /**
     * By how much of the gathering the large bubble has settled on the glass: a little after it starts to clear, so the
     * glass's neck, which reaches past its round, stays hidden while the bubble is whole, and the glass is as large as the
     * bubble before the sky could show round it.
     */
    private static final float SETTLED_BY = 0.75f;

    /** A bubble with a lit side, {@link AccentRenderer#DRAWN} times as large as its radius of 1. */
    private static final Outline DISC = disc(24);

    private static Outline disc(int count) {
        // The outline runs through the middles of its edges, so its corners lie a little outside the circle.
        float out = AccentRenderer.DRAWN / (float) Math.cos(Math.PI / count);
        float[] points = new float[2 * count];
        for (int i = 0; i < count; i++) {
            points[2 * i] = out * (float) Math.cos(2 * Math.PI * i / count);
            points[2 * i + 1] = out * (float) Math.sin(2 * Math.PI * i / count);
        }
        return Outline.smoothPolygon(points);
    }

    /** How far the large bubble has settled on the glass, 0 to 1: it bobs less and less, and the glass under it grows to its size. */
    static float settled(float gathered) { return Easing.smooth(gathered / SETTLED_BY); }

    /** Draws the thoughts of {@code pose} around the house whose body is {@code body}, in the house's {@code color}, under {@code light}. */
    void draw(Painter painter, Pose pose, BodyFrame body, int color, PropLight light) {
        Accent thoughts = pose.thoughts();
        if (!thoughts.showing()) return;
        float gathered = Idea.gathered(pose.bulb()), free = Easing.smooth(gathered), still = 1 - settled(gathered);
        float size = (float) Math.sqrt(pose.drawnScaleX() * pose.drawnScaleY());
        // The large one is where the bulb lights up, and draws the others there.
        float largeX = IdeaBulb.x(pose.bulb(), body), largeY = IdeaBulb.y(pose.bulb(), body);
        // As it clears to glass, what is left of the others clears with it.
        float seen = 1 - Easing.smooth((gathered - CLEARS_FROM) / (1 - CLEARS_FROM));
        if (seen <= 0) return;
        painter.save();
        body.enterScene(painter);
        for (int i = 0; i < BUBBLES.length; i++) {
            float grown = Easing.clamp01(thoughts.visibility() * BUBBLES.length - i);
            if (grown <= 0) continue;
            float bob = Easing.wave(thoughts.cycle() - i * 0.2f, 1) * still;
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
            radius *= grown * (1 + BOB * bob);
            y -= 0.015f * bob;
            if (radius <= 0) continue;
            if (light.gilds()) AccentRenderer.stampGilded(painter, DISC, x, y, radius, Colors.fade(color, seen), light);
            else painter.fillCircle(x, y, radius, Colors.fade(color, seen));
        }
        painter.restore();
    }
}
