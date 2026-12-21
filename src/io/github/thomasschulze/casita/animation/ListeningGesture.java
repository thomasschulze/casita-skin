// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/**
 * Listening: wide eyes and a happy smile, the house curls an ear toward the speaker, bending over more than it leans,
 * sound waves beside it pulse with the voice and the whole house swells a little when the voice is loud.
 */
final class ListeningGesture implements Gesture {
    static final Loop SWAY = new Loop(2.2f, Salt.LISTENING_SWAY);

    @Override public void shape(Moment m, Pose.Builder out) {
        float swell = 0.05f * m.level;
        float sway = SWAY.at(m.seconds);
        out.tilt(-3 + 0.5f * sway)
                .bend(-10 + 1.5f * sway)
                .offset(0, -0.012f * m.level)
                .size(1 + swell)
                .eyeSize(1.18f)
                .look(-0.15f, -0.1f)
                .mouth(MouthShape.SMILE)
                .soundWaves(Accent.of(1, m.cycle(1.2f)), m.level);
    }
}
