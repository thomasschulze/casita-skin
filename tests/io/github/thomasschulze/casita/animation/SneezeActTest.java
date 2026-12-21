// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

public final class SneezeActTest {
    public static void main(String[] args) {
        theSneezeThrowsTheHouseAlongAnArc();
        startsAndEndsWhereItStood();
        System.out.println("SneezeActTest passed");
    }

    /** Forward first and down after, so the way out and back bows instead of running along one straight line. */
    static void theSneezeThrowsTheHouseAlongAnArc() {
        float farX = 0, farY = 0, chord = 0;
        long forwardMostAt = 0, lowestAt = 0;
        float forwardMost = 0, lowest = 0;
        for (long ms = 0; ms <= Trick.SNEEZE.durationMillis(); ms += 5) {
            Pose pose = ShowAnimatorTest.shaped(Trick.SNEEZE, ms);
            float away = (float) Math.hypot(pose.offsetX(), pose.offsetY());
            if (away > chord) { chord = away; farX = pose.offsetX(); farY = pose.offsetY(); }
            if (pose.offsetX() > forwardMost) { forwardMost = pose.offsetX(); forwardMostAt = ms; }
            if (pose.offsetY() > lowest) { lowest = pose.offsetY(); lowestAt = ms; }
        }
        float bow = 0;
        for (long ms = 0; ms <= Trick.SNEEZE.durationMillis(); ms += 5) {
            Pose pose = ShowAnimatorTest.shaped(Trick.SNEEZE, ms);
            bow = Math.max(bow, Math.abs(pose.offsetX() * farY - pose.offsetY() * farX) / chord);
        }
        assert bow >= 0.15f * chord : "bows by " + bow / chord + " of its chord";
        assert lowestAt > forwardMostAt : "forward at " + forwardMostAt + ", then down at " + lowestAt;
        assert Math.abs(forwardMost - 0.05f) < 1e-3f && Math.abs(lowest - 0.02f) < 1e-3f : "as far as before: " + forwardMost + ", " + lowest;
    }

    static void startsAndEndsWhereItStood() {
        for (long ms : new long[] {0, SneezeAct.SNEEZE_AT_MS, Trick.SNEEZE.durationMillis()}) {
            Pose pose = ShowAnimatorTest.shaped(Trick.SNEEZE, ms);
            assert Math.abs(pose.offsetX()) < 1e-6f && Math.abs(pose.offsetY()) < 1e-6f : "in its place at " + ms + ": " + pose.offsetX() + ", " + pose.offsetY();
        }
    }
}
