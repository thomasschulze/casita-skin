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
    private final CasitaRenderer casita = new CasitaRenderer();
    /** The last light, and the sun of the {@link SunStep step} it is for. */
    private HouseLight light;
    private SunPosition lightSun;

    /** Draws the house where {@code fit} places it, by the light of the sun at {@code sun}; flat, it needs no light of the hour. */
    public void draw(Painter painter, Pose pose, CasitaStyle style, FigureFit fit, SunPosition sun) {
        casita.draw(painter, pose, style, fit, style.hasSoftLight() ? lightOf(sun) : HouseLight.TOP_RIGHT);
    }

    private HouseLight lightOf(SunPosition sun) {
        SunPosition stepSun = SunStep.follow(lightSun, sun);
        if (stepSun != lightSun) {
            lightSun = stepSun;
            light = VoiceLight.at(lightSun);
        }
        return light;
    }
}
