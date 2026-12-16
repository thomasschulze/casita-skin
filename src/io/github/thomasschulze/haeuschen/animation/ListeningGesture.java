// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.haeuschen.animation;

/**
 * Listening: wide eyes and a happy smile, the house leans an ear toward the speaker, sound waves beside it pulse
 * with the voice and the whole house swells a little when the voice is loud.
 */
final class ListeningGesture implements Gesture {
    @Override public Pose target(Moment m) {
        float swell = 0.05f * m.level;
        return new Pose.Builder()
                .tilt(-7 + 1.5f * Easing.wave(m.seconds, 2.2f))
                .offset(0, -0.012f * m.level)
                .scale(1 + swell, 1 + swell)
                .eyeSize(1.18f)
                .look(-0.15f, -0.1f)
                .mouth(MouthShape.SMILE)
                .soundWaves(Accent.of(1, m.cycle(1.2f)), m.level)
                .build();
    }
}
