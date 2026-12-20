// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.ShowFrame;
import io.github.thomasschulze.casita.animation.SunPosition;

/**
 * Draws the screensaver's show: the sky as the sun's elevation colors it (see {@link SkyGradient}), from the dark
 * night through dawn, sunrise, day and noon to sunset and dusk; the sun climbing from the bottom edge to its place top
 * right and sinking again, red gold near the horizon, where its light spreads wide (see {@link HorizonGlow}); at night
 * and late in twilight the stars, the moon top right and now and then a shooting star; and the house floating in it just as large and in the same place as the voice skin draws
 * it full screen, lit by its sky if the style has a soft light (see {@link SkyLight}). The sky shows the weather as
 * its {@link WeatherLook} says: clouds, always a far bank of them low on the horizon, fog, rain, snow, hail, wind or a
 * storm, which grey the day and dim the night; the sun's light lies over the clouds that drift before it (see {@link
 * Sun#drawThroughClouds}). Where each sits comes from its {@link ShowLayout}, kept until the
 * screen's size changes. Main thread only.
 */
public final class ShowScene {
    private final StarField stars = new StarField();
    private final HorizonGlow horizonGlow = new HorizonGlow();
    private final Sun sun = new Sun();
    private final Moon moon = new Moon();
    private final ShootingStar shootingStar = new ShootingStar();
    private final WeatherLayers weather = new WeatherLayers();
    private final CasitaRenderer casita = new CasitaRenderer();
    private ShowLayout layout;

    /** Fills the box from 0, 0 to {@code width}, {@code height} with one frame of the screensaver. */
    public void draw(Painter painter, ShowFrame frame, CasitaStyle style, float width, float height) {
        if (layout == null || !layout.isFor(width, height)) layout = ShowLayout.of(width, height);
        SunPosition sunPosition = frame.sun();
        WeatherLook look = WeatherLook.of(frame.weather(), sunPosition);
        float seconds = frame.seconds(), flash = frame.lightningFlash();
        SkyGradient sky = SkyGradient.at(sunPosition, look.skyLight, look.storm);
        sky.draw(painter, width, height);
        SkyBodyPlace sunPlace = layout.sunAt(sunPosition);
        horizonGlow.draw(painter, sunPlace, sunPosition, width, height, look.skyLight);
        float starlight = look.skyLight * sunPosition.starlight();
        if (starlight > 0) {
            SkyBodyPlace moonPlace = layout.moon();
            stars.draw(painter, width, height, seconds, starlight, moonPlace);
            moon.draw(painter, moonPlace, frame.skyBodyMotion(), starlight);
            if (frame.hasShootingStar()) shootingStar.draw(painter, layout, frame.shootingStarProgress(), starlight, width, height);
        }
        sun.draw(painter, sunPlace, sunPosition, frame.skyBodyMotion(), width, height, look.skyLight);
        CloudLight cloudLight = new CloudLight(sunPosition, layout, sky, look, flash);
        weather.drawClouds(painter, look, cloudLight, flash, frame.lightningStrike(), width, height, seconds);
        sun.drawThroughClouds(painter, sunPlace, sunPosition, frame.skyBodyMotion(), height, look.skyLight);
        weather.drawBankAndWind(painter, look, cloudLight, width, height, seconds);

        FigureFit fit = layout.houseAt(frame.sway());
        HouseLight light = SkyLight.at(sunPosition, layout, fit, sky, look.skyLight, flash);
        weather.drawAround(painter, look, cloudLight, Layer.BEHIND_HOUSE, flash, frame.lightningStrike(), width, height, seconds);
        casita.draw(painter, frame.pose(), style, fit, light);
        weather.drawAround(painter, look, cloudLight, Layer.IN_FRONT, flash, frame.lightningStrike(), width, height, seconds);
    }
}
