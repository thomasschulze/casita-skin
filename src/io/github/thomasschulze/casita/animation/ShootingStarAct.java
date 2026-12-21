// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/**
 * A shooting star crosses the sky: the house follows it with big eyes and an "oh", its body bending after it, then shuts
 * its eyes and wishes.
 */
final class ShootingStarAct implements Choreography {
    static final long DURATION_MS = 5200;
    static final long STAR_FROM_MS = 700;
    static final long STAR_MS = 1700;
    static final long WISH_FROM_MS = 2700;
    static final long WISH_MS = 1600;
    /** How long the body lags behind the eyes as they follow the star. */
    private static final long BODY_BEHIND_MS = 150;

    @Override public long durationMillis() { return DURATION_MS; }

    @Override public float shootingStarAt(long ms) {
        float progress = crossedAt(ms);
        return progress >= 0 && progress <= 1 ? progress : ShowFrame.NO_SHOOTING_STAR;
    }

    /** How far the star has crossed at {@code ms}, below 0 before it comes and above 1 once it is gone. */
    private static float crossedAt(long ms) { return (ms - STAR_FROM_MS) / (float) STAR_MS; }

    @Override public void shape(long ms, Pose.Builder pose) {
        float on = Easing.window(ms, DURATION_MS, 500, 700);
        float watching = Easing.window(ms - STAR_FROM_MS + 300, STAR_MS + 600, 300, 400);
        float follow = Easing.clamp01(crossedAt(ms));
        float bodyFollow = Easing.smooth(crossedAt(ms - BODY_BEHIND_MS));
        float toward = on * (1 - 2 * bodyFollow);
        float wish = Easing.window(ms - WISH_FROM_MS, WISH_MS, 250, 350);
        // The star runs from the top right to the left, so the eyes do too.
        pose.look(Easing.mix(pose.lookX(), 0.9f - 1.8f * follow, on), Easing.mix(pose.lookY(), -0.85f, on));
        pose.tilt(pose.tilt() + 3 * toward);
        pose.bend(pose.bend() + 7 * toward);
        pose.eyeSize(pose.eyeSize() * (1 + 0.2f * watching));
        if (watching > 0.2f) pose.mouth(MouthShape.OPEN).mouthOpenness(0.35f).mouthWidth(0.55f);
        if (wish > 0.2f) pose.eyeOpenness(0).mouth(MouthShape.SMILE);
        pose.squashOrStretch(0.03f * wish);
    }

    @Override public boolean needsNightSky() { return true; }

    @Override public boolean playsDuringNightRest() { return true; }
}
