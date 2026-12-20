// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Pose;
import io.github.thomasschulze.casita.animation.SunPosition;

/**
 * Draws the voice skin's house, full screen and docked, what {@link ShowScene} is for the screensaver: if the style has
 * a soft light, it is the {@link VoiceLight} of the hour. It keeps the last light, so drawing on under the same sun
 * makes nothing new. Main thread only.
 */
public final class VoiceHouse {
    /** The sun's elevation counts in steps of a twentieth of a degree, which it climbs in 12 seconds; no step shows. */
    private static final float STEPS_PER_DEGREE = 20;

    private final CasitaRenderer casita = new CasitaRenderer();
    /** The last light, and the sun it is for: its elevation in steps and whether it climbs. */
    private HouseLight light;
    private int lightStep;
    private boolean lightRising;

    /** Draws the house where {@code fit} places it, by the light of the sun at {@code sun}; flat, it needs no light of the hour. */
    public void draw(Painter painter, Pose pose, CasitaStyle style, FigureFit fit, SunPosition sun) {
        casita.draw(painter, pose, style, fit, style.hasSoftLight() ? lightOf(sun) : HouseLight.TOP_RIGHT);
    }

    private HouseLight lightOf(SunPosition sun) {
        int step = Math.round(sun.elevation() * STEPS_PER_DEGREE);
        if (light == null || step != lightStep || sun.isRising() != lightRising) {
            light = VoiceLight.at(SunPosition.of(step / STEPS_PER_DEGREE, sun.isRising()));
            lightStep = step;
            lightRising = sun.isRising();
        }
        return light;
    }
}
