// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/**
 * What the weather does to the house from one moment to the next, laid over whatever it does: in a storm it flinches at
 * each flash of lightning, asleep it just stirs, and in snow its eyes follow the flakes as far as the act that plays lets
 * them ({@link Choreography#flakeGazeAt}). Both come and go over a second or two, so a change of weather never jumps. Whether the
 * weather makes the house happy or sad shows only in its acts ({@link HappyAct}, {@link SadAct}). Not thread safe.
 */
final class WeatherOverlay {
    /** How fast a weather's effect comes and goes: this share of the way every 1/60 second, so about two seconds in all. */
    static final float RATE_PER_FRAME = 0.03f;
    /** How long the house flinches after a strike of lightning. */
    static final float FLINCH_SECONDS = 0.7f;

    private float flinching;
    private float upwardGaze;

    /** Moves the effects toward those of {@code weather}, {@code dtSeconds} later. */
    void follow(Weather weather, float dtSeconds) {
        float keep = Easing.keep(RATE_PER_FRAME, Math.max(0, dtSeconds));
        flinching = Easing.approachKeeping(flinching, weather.hasLightning() ? 1 : 0, keep);
        upwardGaze = Easing.approachKeeping(upwardGaze, weather.gazesUp() ? 1 : 0, keep);
    }

    /**
     * Lays the weather over the pose at {@code seconds} of the show. {@code flakeGaze} is how far the act lets the eyes
     * follow the flakes, 0 to 1; {@code asleep} while the house sleeps or dozes, when it only stirs at lightning.
     */
    void shape(Pose.Builder pose, float seconds, float flakeGaze, boolean asleep) {
        gaze(pose, seconds, upwardGaze * flakeGaze);
        if (flinching > 0.001f) flinch(pose, seconds, asleep);
    }

    /** Watching the flakes drift down: up and slowly from side to side. */
    private static void gaze(Pose.Builder pose, float seconds, float up) {
        if (up <= 0.001f) return;
        pose.look(Easing.mix(pose.lookX(), 0.6f * Easing.wave(seconds, 7), up), Easing.mix(pose.lookY(), -0.8f, up));
    }

    /** A quick squash with wide eyes at each strike of lightning; asleep, only a small stir. */
    private void flinch(Pose.Builder pose, float seconds, boolean asleep) {
        float since = Lightning.sinceStrikeAt(seconds);
        if (since < 0 || since >= FLINCH_SECONDS) return;
        // In at once with the flash, out again slowly.
        float f = flinching * Math.min(Easing.clamp01(since / 0.08f), 1 - Easing.smooth((since - 0.15f) / (FLINCH_SECONDS - 0.15f)));
        if (asleep) {
            pose.squashOrStretch(-0.025f * f);
            pose.tilt(pose.tilt() + 1.5f * f);
            return;
        }
        pose.squashOrStretch(-0.08f * f);
        pose.eyeSize(pose.eyeSize() * (1 + 0.45f * f));
        pose.eyeOpenness(Easing.mix(pose.eyeOpenness(), 1, f));
    }
}
