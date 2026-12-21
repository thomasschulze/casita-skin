// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/**
 * Speaking: the mouth opens with each syllable and changes between wide and round, the house sways gently and bounces
 * a little with the voice. The animator lays the nods on emphasis over it (see {@link Nod}).
 */
final class SpeakingGesture implements Gesture {
    @Override public void shape(Moment m, Pose.Builder out) {
        float sway = Easing.wave(m.seconds, 2.0f);
        float bounce = 0.03f * m.speech;
        float roundness = 0.5f + 0.5f * Easing.wave(m.seconds, 0.53f);
        out.tilt(2.5f * sway)
                .offset(0, -0.01f * m.speech)
                .scale(1 + bounce * 0.5f, 1 + bounce)
                .eyeSize(1 + 0.06f * m.speech)
                .mouth(MouthShape.OPEN)
                .mouthOpenness(m.speech)
                .mouthWidth(1.08f - 0.3f * roundness * m.speech);
    }
}
