// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.SunPosition;
import io.github.thomasschulze.casita.animation.Weather;

/**
 * What the sun colors in the screensaver's sky: the weather's {@link WeatherLook look}, the {@link SkyGradient sky} and
 * the {@link CloudLight light on the clouds}. They follow the sun in {@link SunStep steps} and are kept while the
 * step, the sun's course and the weather stay, the cloud light also while the layout and the lightning flash's step
 * do, so most frames work out none of them. A new noon is taken up with the next step. Main thread only.
 */
final class SteppedSky {
    private SunPosition sun;
    private int step;
    private Weather weather;
    private ShowLayout layout;
    private int flashStep;
    private WeatherLook look;
    private SkyGradient sky;
    private CloudLight cloudLight;

    /** Brings the colors up to the sun at {@code sun} in {@code weather}, on a screen laid out as {@code layout}, with a lightning flash of {@code flash}, 0 to 1. */
    void update(SunPosition sun, Weather weather, ShowLayout layout, float flash) {
        int step = SunStep.of(sun);
        boolean newColors = this.sun == null || step != this.step || sun.isRising() != this.sun.isRising() || weather != this.weather;
        if (newColors) {
            this.sun = SunStep.sun(step, sun);
            this.step = step;
            this.weather = weather;
            look = WeatherLook.of(weather, this.sun);
            sky = SkyGradient.at(this.sun, look.skyLight, look.storm);
        }
        int flashStep = CloudLight.flashStep(flash);
        if (newColors || layout != this.layout || flashStep != this.flashStep) {
            cloudLight = new CloudLight(this.sun, layout, sky, look, flash);
            this.layout = layout;
            this.flashStep = flashStep;
        }
    }

    /** The sun of the step, which the colors are for. */
    SunPosition sun() { return sun; }
    WeatherLook look() { return look; }
    SkyGradient sky() { return sky; }
    CloudLight cloudLight() { return cloudLight; }
}
