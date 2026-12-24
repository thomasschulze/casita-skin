// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/**
 * The solid house trailing its own turn ({@link Pose#turn()}), as a soft body on a turning floor does: while it spins its
 * top is left behind, so it twists from the floor up to the roof's tip ({@link Pose#twist()}), and it stretches a little.
 * As the turn stops, the top swings on just past the front, the house sinks a little, and both settle. The floor turns
 * exactly as the act says and the feet stay where the act put them. Nothing here has keyframes of its own.
 *
 * <p>{@link BodyTrail} curves the body against what moves it across the screen and does not feel a turn; this feels nothing
 * else. It reads the finished pose. Keeps state between frames: ask for frames in time order. The same moment twice adds the
 * same; after a gap of more than {@link CasitaAnimator#FRESH_START_AFTER_MS} it starts at rest. Not thread safe.
 */
final class TurnTrail {
    /** The farthest the roof's tip is pulled behind the floor, in degrees; its spring swings a little farther. */
    static final float MOST_TWIST = 26;
    /** How far a slow turn pulls it, in degrees for each degree a second. */
    private static final float TWIST_PULL = 0.05f;
    /** The most the turn stretches the house, as a share of its height, and how far a slow turn does for each degree a second. */
    private static final float MOST_STRETCH = 0.05f, STRETCH_PULL = 1.2e-4f;
    /** The springs: both swing past rest and are still within about 0.8 s. */
    private static final float TWIST_FREQUENCY = 18, TWIST_DAMPING = 0.4f, STRETCH_FREQUENCY = 15, STRETCH_DAMPING = 0.35f;
    /** Closer to rest than this, in degrees and as a share of the height, a spring that is not pulled is at rest: less than half a pixel on a kiosk. */
    private static final float TWIST_AT_REST = 0.1f, STRETCH_AT_REST = 5e-4f;

    private final Spring twistSpring = new Spring(TWIST_FREQUENCY, TWIST_DAMPING), stretchSpring = new Spring(STRETCH_FREQUENCY, STRETCH_DAMPING);
    /** How far the tip is ahead of the floor, in degrees, and how much taller the house is. */
    private float twist, stretch;
    private long lastFrameAt = Long.MIN_VALUE;
    private float lastTurn;

    /** Forgets the motion so far: the next frame starts at rest, as after a gap. */
    void reset() { lastFrameAt = Long.MIN_VALUE; }

    /** Lets the house of {@code pose} trail its turn since the last frame, at {@code nowMillis}. */
    void apply(long nowMillis, Pose.Builder pose) {
        if (nowMillis != lastFrameAt) advance(nowMillis, pose.turn());
        pose.twist(pose.twist() + twist).squashOrStretch(stretch);
    }

    private void advance(long nowMillis, float turn) {
        if (FollowThrough.startsAtRest(lastFrameAt, nowMillis)) {
            twist = stretch = 0;
            twistSpring.stop();
            stretchSpring.stop();
        } else {
            float gap = (nowMillis - lastFrameAt) / 1000f;
            // The turn is counted the short way round, so its change is too.
            float speed = (float) Math.IEEEremainder(turn - lastTurn, 360) / gap;
            twist = twistSpring.follow(twist, -pull(speed, TWIST_PULL, MOST_TWIST), gap);
            stretch = stretchSpring.follow(stretch, pull(Math.abs(speed), STRETCH_PULL, MOST_STRETCH), gap);
            if (speed == 0) {
                twist = twistSpring.settled(twist, TWIST_AT_REST);
                stretch = stretchSpring.settled(stretch, STRETCH_AT_REST);
            }
        }
        lastFrameAt = nowMillis;
        lastTurn = turn;
    }

    /** What a turn of {@code speed} pulls a spring to: {@code share} of a slow one, never past {@code most}. */
    private static float pull(float speed, float share, float most) { return most * (float) Math.tanh(share * speed / most); }
}
