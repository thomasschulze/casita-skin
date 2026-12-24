// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

import static io.github.thomasschulze.casita.animation.PixelguyRoute.CELL;
import static io.github.thomasschulze.casita.animation.PixelguyRoute.SLOPE_TOP;
import static io.github.thomasschulze.casita.animation.PixelguyRoute.TIP_LIFT;
import static io.github.thomasschulze.casita.animation.PixelguyRoute.gait;
import static io.github.thomasschulze.casita.animation.PixelguyRoute.jog;
import static io.github.thomasschulze.casita.animation.PixelguyRoute.look;
import static io.github.thomasschulze.casita.animation.PixelguyRoute.sit;
import static io.github.thomasschulze.casita.animation.PixelguyRoute.still;
import static io.github.thomasschulze.casita.animation.PixelguyRoute.stunt;

import io.github.thomasschulze.casita.animation.Pixelguy.Move;
import io.github.thomasschulze.casita.animation.PixelguyRoute.Leg;

/**
 * A rope drops onto the roof's tip, Pixelguy comes down it, sits for a moment and slides down the left side of the roof.
 * As he tips over the eave the house swings its hips out from under him and back, and bumps him with its side: he flies up, turns a
 * somersault, lands and jogs off. The house starts as the rope hits it, watches him come and grins after him.
 */
final class PixelguyDropInAct implements Choreography {
    /** How far the rope is before his hip: ROPE in tools/pixelguy/author.py. It hangs over the middle of the roof. */
    private static final float ROPE_BEFORE_HIM = 10 * CELL;
    /** From how high up he and the rope come: above the top edge of every usual screen, up to a portrait one 2.8 times as high as wide. */
    static final float ABOVE = 3.4f;
    /** How far the rope's end hangs down before the roof's tip. */
    private static final float ROPE_END = TIP_LIFT - 0.03f;
    /** How high his hands are over his sprite's floor as he holds the rope. */
    private static final float HANDS = 65 * CELL;
    /** Where he stops sliding down the rope and goes on hand under hand, and where he lets go. */
    private static final float HAND_UNDER_HAND = 1.45f, LETS_GO = 0.92f;
    /** How far he sinks with each hand's grip: 10 units of 1.5 cells in tools/pixelguy/author.py. */
    private static final float GRIP = 15 * CELL;
    private static final long CLIMB_MS = 1750;
    /** How far below the roof under his hip his sprite's floor lies as he slides. */
    private static final float SLIDE_DEPTH = 24 * CELL;
    /** Where he starts to brake with his heels, and where he tips over the eave. */
    private static final float BRAKES_AT = 0.36f, TIPS_AT = 0.47f;
    /** Where the house's side meets him and where he lands, clear of the edge of every usual screen. */
    private static final float BUMP_X = -0.495f, BUMP_LIFT = 0.24f, LANDS_AT = -0.78f;
    /** His flight: how long, when he starts to turn, and how high its bow. */
    private static final long FLIGHT_MS = 1000, TURNS_AFTER_MS = 300;
    private static final float PEAK = PixelguyRoute.bowOf(FLIGHT_MS);

    static final PixelguyRoute ROUTE = new PixelguyRoute(ABOVE,
        onRope(850, ABOVE, 0),
        onRope(1100, HAND_UNDER_HAND, 0).braking(),
        onRope(CLIMB_MS, LETS_GO, (HAND_UNDER_HAND - LETS_GO) / GRIP),
        // lets go, turning to us as he drops onto the tip, sits and looks where to go
        stunt(Move.LOOK_LEFT, 200, ROPE_BEFORE_HIM, 0, false, 0, 0).onHouse(PixelguyRoute.SEAT_LIFT).falling(),
        sit(900),
        look(Move.LOOK_LEFT, 120, 0), look(Move.LOOK_LEFT, 480, 1),
        // pushes off, slides down the left side, brakes too late and tips over the eave, letting go of the house
        slide(160, 0, -SLOPE_TOP).onHouse(slideLift(SLOPE_TOP)).braking(),
        slide(560, -SLOPE_TOP, -BRAKES_AT).onHouse(slideLift(BRAKES_AT)).falling(),
        slide(200, -BRAKES_AT, -TIPS_AT).aloft(slideLift(TIPS_AT)).braking(),
        slide(310, -TIPS_AT, BUMP_X).aloft(BUMP_LIFT).falling(),
        flight(Move.TOSSED, 0, TURNS_AFTER_MS, 0),
        flight(Move.SOMERSAULT, TURNS_AFTER_MS, FLIGHT_MS, 0.2f),
        still(Move.LAND, 220, LANDS_AT, true),
        still(Move.CROUCH, 160, LANDS_AT, true),
        still(Move.STAND, 260, LANDS_AT, true),
        jog(LANDS_AT, -PixelguyRoute.OFF));

    /** When the rope's end reaches the roof. */
    static final long ROPE_HITS_AT_MS = 650;
    static final long SITS_AT_MS = ROUTE.startOf(Move.SIT);
    static final long SLIDES_AT_MS = ROUTE.startOf(Move.SLIDE);
    /** When the house's side meets him. */
    static final long BUMP_AT_MS = ROUTE.startOf(Move.TOSSED);
    static final long LANDS_AT_MS = ROUTE.startOf(Move.LAND);
    static final long GONE_AT_MS = ROUTE.length();
    static final long DURATION_MS = GONE_AT_MS + 700;
    /** When the rope is pulled up, once he sits, and how long that takes. */
    private static final long PULLED_UP_AT_MS = SITS_AT_MS + 350, PULL_UP_MS = 900;

    /**
     * The bump, in milliseconds from when it meets him: the house swings its hips to the right, waits, swings them to the
     * left through him, holds and settles. Its foot goes aside by OFFSETS; COUNTER_BENDS puts its hips ahead of its roof.
     */
    private static final float[] SWINGS_AT_MS = {-330, -170, -90, 45, 90, 480};
    private static final float[] OFFSETS = {0, 0.17f, 0.17f, 0.045f, 0.045f, 0}, TILTS = {0, 3, 3, -2, -2, 0},
            COUNTER_BENDS = {0, 6, 6, -10, -10, 0};

    @Override public long durationMillis() { return DURATION_MS; }

    @Override public Pixelguy pixelguyAt(long ms) { return ROUTE.at(ms); }

    /** Snakes down, jerks as it reaches its length, shakes as he comes, and is pulled up once he sits. */
    @Override public Rope ropeAt(long ms) {
        long pulled = ms - PULLED_UP_AT_MS;
        if (ms < 0 || pulled >= PULL_UP_MS) return Rope.NONE;
        if (pulled >= 0) {
            float up = pulled / (float) PULL_UP_MS;
            return Rope.of(Easing.mix(ROPE_END, ABOVE, up * up), ABOVE, 0.05f * Easing.bump(up), 0);
        }
        float fallen = Easing.clamp01(ms / (float) ROPE_HITS_AT_MS);
        long after = ms - ROPE_HITS_AT_MS;
        float end = Easing.mix(ABOVE, ROPE_END, fallen * fallen) + Math.abs(Easing.settle(after, 0.07f, 0.44f, 700));
        float whip = Easing.settle(after, 0.06f, 0.5f, 1100);
        float shake = 0.022f * Easing.wave(ms / 1000f, 0.39f) * Easing.window(ms - 1000, SITS_AT_MS - 1000, 500, 300);
        return Rope.of(end, ROUTE.at(ms).lift() + HANDS, whip + shake, 0.035f * (1 - Easing.smooth(after / 500f)));
    }

    @Override public void shape(long ms, Pose.Builder pose) {
        float on = Easing.window(ms, DURATION_MS, 500, 700);
        long hit = ms - ROPE_HITS_AT_MS;
        if (hit <= 0) return;
        float noticed = Easing.smooth(hit / 160f) * on;
        Pixelguy guy = ROUTE.lastSeenAt(ms);
        pose.look(Easing.mix(pose.lookX(), PixelguyWatch.aside(guy), noticed), Easing.mix(pose.lookY(), PixelguyWatch.down(guy), noticed));

        float startled = PixelguyWatch.startled(hit);
        float puzzled = noticed * (1 - Easing.smooth((ms - SITS_AT_MS - 300) / 400f));
        float amazed = Easing.backOut((ms - BUMP_AT_MS) / 250f) * (1 - Easing.smooth((ms - LANDS_AT_MS) / 300f));
        float surprised = Math.max(startled, amazed), grins = Easing.smooth((ms - LANDS_AT_MS - 150) / 350f) * on;
        pose.brows(noticed).browLift(Math.max(surprised, 0.6f * puzzled));
        pose.eyeSize(pose.eyeSize() * (1 + Math.max(0.15f * surprised, 0.08f * puzzled)));
        if (puzzled > 0.3f) pose.mouth(MouthShape.ROUND).mouthOpenness(0.3f + 0.3f * startled);
        pose.eyeSmile(Math.max(pose.eyeSmile(), 0.85f * grins));

        // It bends toward him, but for the bump, which its hips give, until he is down again.
        float sinceBump = ms - BUMP_AT_MS;
        float bumping = Easing.smooth((ms - SLIDES_AT_MS) / 300f) * (1 - Easing.smooth((ms - LANDS_AT_MS + 200) / 400f));
        float side = PixelguyWatch.aside(ROUTE.lastSeenAt(ms - PixelguyWatch.BODY_BEHIND_MS)) * noticed * (1 - bumping);
        PixelguyWatch.leanToward(pose, side);
        pose.counterBend(pose.counterBend() + Easing.keyed(SWINGS_AT_MS, COUNTER_BENDS, sinceBump));
        pose.tilt(pose.tilt() + Easing.keyed(SWINGS_AT_MS, TILTS, sinceBump));
        pose.offset(pose.offsetX() + Easing.keyed(SWINGS_AT_MS, OFFSETS, sinceBump), pose.offsetY());
        pose.squashOrStretch(-0.05f * Easing.bump(hit / 260f) + PixelguyWatch.givesUnderHim(ms - SITS_AT_MS));
    }

    /** Him on the rope, facing it and the left, down to {@code lift} in {@code grips} of a hand; with none he slides down it. */
    private static Leg onRope(long ms, float lift, float grips) {
        return stunt(Move.ROPE, ms, ROPE_BEFORE_HIM, ROPE_BEFORE_HIM, true, 0, grips).aloft(lift);
    }

    /** Him sliding on his seat, waving his arms. */
    private static Leg slide(long ms, float fromX, float toX) { return gait(Move.SLIDE, ms, fromX, toX, true, 180); }

    private static float slideLift(float aside) { return RoofLine.heightAt(aside) - SLIDE_DEPTH; }

    /**
     * The part of his flight from {@code fromMs} to {@code toMs} after the bump, his move from {@code fromProgress} to its
     * end: both parts lie on the one parabola, of which a part {@code d} as long bows {@code d * d} as high.
     */
    private static Leg flight(Move move, long fromMs, long toMs, float fromProgress) {
        float from = fromMs / (float) FLIGHT_MS, to = toMs / (float) FLIGHT_MS;
        return stunt(move, toMs - fromMs, Easing.mix(BUMP_X, LANDS_AT, from), Easing.mix(BUMP_X, LANDS_AT, to), true, fromProgress, 1)
                .flying(PEAK * (to - from) * (to - from)).aloft(Easing.mix(BUMP_LIFT, 0, to) + PEAK * Easing.arc(to));
    }
}
