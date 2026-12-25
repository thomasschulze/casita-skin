// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.ShowFrame;

/**
 * Draws a {@link WeatherLook} around the house in three layers: in the sky (lightning and clouds, then the far cloud
 * bank on the horizon and wind), behind the house (rain, snow, hail, what the wind carries and fog, or in calm, dry weather
 * the {@link LoneLeaf}) and a little in front of it (all but the fog and the lone leaf). Everything is worked out from the clock and allocates nothing per frame. Main thread only.
 */
final class WeatherLayers {
    private final Clouds clouds = new Clouds();
    private final Rain rain = new Rain();
    private final Snow snow = new Snow();
    private final WetFlakes wetFlakes = new WetFlakes();
    private final Hail hail = new Hail();
    private final CloudBank bank = new CloudBank();
    private final AutumnHaze haze = new AutumnHaze();
    private final FogBands fog = new FogBands();
    private final WindRibbons wind = new WindRibbons();
    private final Leaves leaves = new Leaves();
    private final LoneLeaf loneLeaf = new LoneLeaf();
    private final LightningBolt lightning = new LightningBolt();

    /** Lightning and the clouds in the sky, in {@code sky}'s colors. The flash and its bolt light the sky behind the clouds. */
    void drawClouds(Painter painter, Screen screen, ShowFrame frame, SteppedSky sky) {
        lightning.drawSky(painter, screen, frame.lightningFlash(), frame.lightningStrike());
        if (sky.look().clouds > 0) clouds.draw(painter, screen, frame.seconds(), sky.look(), sky.cloudLight());
    }

    /** The far cloud bank on the horizon, wind and the haze of autumn, drawn after the clouds and the sun's light over them, which so stays behind these. */
    void drawBankAndWind(Painter painter, Screen screen, ShowFrame frame, SteppedSky sky) {
        WeatherLook look = sky.look();
        bank.draw(painter, screen, frame.seconds(), look, sky.cloudLight());
        if (look.wind) wind.draw(painter, screen, frame.seconds(), look.tint.wind);
        haze.draw(painter, screen, sky.sky(), frame.timeOfYear(), look.skyLight);
    }

    /** What falls or drifts on {@code layer}'s side of the house; in front, a flash of lightning lights the house too. */
    void drawAround(Painter painter, Screen screen, ShowFrame frame, SteppedSky sky, Layer layer) {
        WeatherLook look = sky.look();
        WeatherTint tint = look.tint;
        CloudLight light = sky.cloudLight();
        float seconds = frame.seconds();
        if (look.rainfall != Rainfall.NONE) rain.draw(painter, screen, seconds, look.rainfall, layer, tint);
        if (look.snow) snow.draw(painter, screen, seconds, layer, tint.snow);
        if (look.sleet()) wetFlakes.draw(painter, screen, seconds, look.rainfall, layer, tint.snow, light.daylight());
        if (look.hail) hail.draw(painter, screen, seconds, layer, tint.hail, light);
        if (look.wind) leaves.draw(painter, screen, seconds, layer, tint.leafLight, frame.timeOfYear());
        if (look.calmAndDry() && layer == Layer.BEHIND_HOUSE) loneLeaf.draw(painter, screen, seconds, frame.timeOfYear(), tint.leafLight);
        if (look.fog && layer == Layer.BEHIND_HOUSE) fog.draw(painter, screen, seconds, light);
        if (layer == Layer.IN_FRONT) lightning.drawFront(painter, screen, frame.lightningFlash(), frame.lightningStrike());
    }
}
