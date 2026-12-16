// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.haeuschen.animation;

/**
 * Follows the voice level with a fast attack and a slower release, so the mouth snaps open on a syllable and closes
 * a little softer. KS sends about 30 levels a second, the view draws up to 60 frames.
 */
final class LevelEnvelope {
    private static final float ATTACK_PER_FRAME = 0.5f;
    private static final float RELEASE_PER_FRAME = 0.2f;
    private float value;

    float update(float level, float dtSeconds) {
        float target = Easing.clamp01(level);
        float rate = target > value ? ATTACK_PER_FRAME : RELEASE_PER_FRAME;
        value = Easing.approach(value, target, rate, dtSeconds);
        return value;
    }

    float value() { return value; }
}
