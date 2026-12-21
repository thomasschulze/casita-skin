// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.SunPosition;

/**
 * The sun's elevation counted in steps of a twentieth of a degree, which it climbs in about 12 seconds: what the sun
 * colors is worked out once a step rather than every frame, and no step shows. Pure.
 */
final class SunStep {
    /** How many steps make a degree. */
    static final float PER_DEGREE = 20;

    private SunStep() {}

    /** The step {@code sun}'s elevation rounds to. */
    static int of(SunPosition sun) { return Math.round(sun.elevation() * PER_DEGREE); }

    /** Whether {@code sun} still stands at the step of {@code stepSun}, a sun at a step or null, on its course and with its noon. */
    static boolean holds(SunPosition stepSun, SunPosition sun) {
        return stepSun != null && of(sun) == of(stepSun) && sun.onSameCourse(stepSun);
    }

    /** {@code stepSun} itself while {@code sun} still stands at its step, else the sun at the step {@code sun} has come to. */
    static SunPosition follow(SunPosition stepSun, SunPosition sun) { return holds(stepSun, sun) ? stepSun : sun(of(sun), sun); }

    /** The sun at {@code step}, on {@code sun}'s course and with its noon. */
    static SunPosition sun(int step, SunPosition sun) { return sun.atElevation(step / PER_DEGREE); }
}
