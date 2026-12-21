// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/**
 * "Ah... ah... choo!": arches back breathing in with a rising "ah", whips its top forward in the sneeze with eyes
 * squeezed, shakes it off.
 */
final class SneezeAct implements Choreography {
    static final long INHALE_MS = 1500;
    static final long SNEEZE_AT_MS = 1700;
    static final long SNEEZE_MS = 550;
    /** The sneeze throws the house forward first and down this much later, so it moves on an arc. */
    private static final long DOWN_AFTER_MS = 110;

    @Override public long durationMillis() { return 3400; }

    @Override public void shape(long ms, Pose.Builder pose) {
        // Breathing in: grows to 1, held until the sneeze, then released as the sneeze snaps forward.
        float inhale = ms < SNEEZE_AT_MS ? Easing.smooth(ms / (float) INHALE_MS) : 1 - Easing.smooth((ms - SNEEZE_AT_MS) / 120f);
        float tremble = ms > INHALE_MS && ms < SNEEZE_AT_MS ? 0.6f * Easing.wave(ms / 1000f, 0.07f) : 0;
        float sneeze = Easing.bump((ms - SNEEZE_AT_MS) / (float) SNEEZE_MS);
        float down = Easing.bump((ms - SNEEZE_AT_MS - DOWN_AFTER_MS) / (float) SNEEZE_MS);
        float shake = Easing.settle(ms - SNEEZE_AT_MS - SNEEZE_MS, 4, 0.18f, 900);

        pose.tilt(pose.tilt() - 3 * inhale + tremble + 5 * sneeze + shake);
        pose.bend(pose.bend() - 9 * inhale + 14 * sneeze);
        pose.offset(pose.offsetX() + 0.05f * sneeze, pose.offsetY() + 0.02f * down);
        pose.squashOrStretch(0.06f * inhale - 0.10f * sneeze);
        pose.look(Easing.mix(pose.lookX(), 0, inhale), Easing.mix(pose.lookY(), -0.5f, inhale));
        if (inhale > 0.15f) {
            pose.eyeOpenness(Math.min(pose.eyeOpenness(), 1 - 0.45f * inhale));
            pose.mouth(MouthShape.OPEN).mouthOpenness(0.45f * inhale).mouthWidth(0.62f);
        }
        if (sneeze > 0.05f) {
            pose.eyeOpenness(0);
            pose.mouth(MouthShape.OPEN).mouthOpenness(Math.max(0.5f, sneeze)).mouthWidth(1.12f);
        }
    }
}
