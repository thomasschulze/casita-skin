// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/**
 * Dozing between naps: still half grey, the eyes open to a sleepy slit, it looks slowly around, stretches a little
 * and smiles softly, its top swaying slowly from side to side. No z's.
 */
final class DozingGesture implements Gesture {
    /** Half the drawing's resting eye height: open, but sleepy. */
    static final float EYE_SLIT = 0.5f;
    static final Loop BREATH = new Loop(4, Salt.DOZING_BREATH), SWAY = new Loop(9, Salt.DOZING_SWAY);

    @Override public void shape(Moment m, Pose.Builder out) {
        float breath = BREATH.at(m.seconds);
        float sway = SWAY.at(m.seconds);
        out.tilt(0.5f * sway)
                .bend(4 * sway)
                .scale(1 - 0.01f * breath, 1.02f + 0.02f * breath)
                .sleepiness(0.6f)
                .eyeOpenness(EYE_SLIT)
                .look(0.6f * Easing.wave(m.seconds, 6f), 0.15f)
                .mouth(MouthShape.SOFT_SMILE);
    }
}
