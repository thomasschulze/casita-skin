// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.haeuschen.animation;

/** "Ha... ha... tschi!": leans back breathing in with a rising "ah", sneezes forward with eyes squeezed, shakes it off. */
final class SneezeAct implements Act {
    static final long INHALE_MS = 1500;
    static final long SNEEZE_AT_MS = 1700;
    static final long SNEEZE_MS = 550;

    @Override public long durationMillis() { return 3400; }

    @Override public void shape(long ms, Pose.Builder pose) {
        // Breathing in: grows to 1, held until the sneeze, then released as the sneeze snaps forward.
        float inhale = ms < SNEEZE_AT_MS ? Easing.smooth(ms / (float) INHALE_MS) : 1 - Easing.smooth((ms - SNEEZE_AT_MS) / 120f);
        float tremble = ms > INHALE_MS && ms < SNEEZE_AT_MS ? 0.6f * Easing.wave(ms / 1000f, 0.07f) : 0;
        float sneeze = Easing.bump((ms - SNEEZE_AT_MS) / (float) SNEEZE_MS);
        long after = ms - SNEEZE_AT_MS - SNEEZE_MS;
        float shake = after > 0 ? 4 * Easing.wave(after / 1000f, 0.18f) * (1 - Easing.smooth(after / 900f)) : 0;

        pose.tilt(pose.tilt() - 7 * inhale + tremble + 12 * sneeze + shake);
        pose.offset(pose.offsetX() + 0.05f * sneeze, pose.offsetY() + 0.02f * sneeze);
        pose.scale(pose.scaleX() * (1 - 0.02f * inhale + 0.07f * sneeze), pose.scaleY() * (1 + 0.07f * inhale - 0.12f * sneeze));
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
