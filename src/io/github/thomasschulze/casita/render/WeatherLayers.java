// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

/**
 * Draws a {@link WeatherLook} around the house in three layers: in the sky (lightning, clouds, the far cloud bank on the
 * horizon and wind), behind the house (rain, snow, hail and fog) and a little in front of it. Everything is worked out
 * from the clock and allocates nothing per frame. Main thread only.
 */
final class WeatherLayers {
    private final Clouds clouds = new Clouds();
    private final Rain rain = new Rain();
    private final Snow snow = new Snow();
    private final WetFlakes wetFlakes = new WetFlakes();
    private final Hail hail = new Hail();
    private final CloudBank bank = new CloudBank();
    private final FogBands fog = new FogBands();
    private final WindRibbons wind = new WindRibbons();
    private final Leaves leaves = new Leaves();
    private final LightningBolt lightning = new LightningBolt();

    /**
     * Lightning, clouds, the far cloud bank and wind in the sky. The flash and its bolt light the sky behind the clouds;
     * {@code lightningStrike} picks the bolt's shape.
     */
    void drawSky(Painter painter, WeatherLook look, CloudLight cloudLight, float lightningFlash, int lightningStrike, float width, float height, float seconds) {
        lightning.drawSky(painter, width, height, lightningFlash, lightningStrike);
        if (look.clouds > 0) clouds.draw(painter, width, height, seconds, look, cloudLight);
        bank.draw(painter, width, height, seconds, look, cloudLight);
        if (look.wind) wind.draw(painter, width, height, seconds, look.tint.wind);
    }

    /** What falls or drifts on {@code layer}'s side of the house, which stands on {@code floorY}; in front, a flash of lightning lights the house too. */
    void drawAround(Painter painter, WeatherLook look, CloudLight cloudLight, Layer layer, float floorY, float lightningFlash, int lightningStrike, float width, float height, float seconds) {
        WeatherTint tint = look.tint;
        if (look.rainfall != Rainfall.NONE) rain.draw(painter, width, height, seconds, look.rainfall, layer, tint.rain);
        if (look.snow) snow.draw(painter, width, height, seconds, layer, tint.snow);
        if (look.sleet()) wetFlakes.draw(painter, width, height, seconds, look.rainfall, layer, tint.snow);
        if (look.hail) hail.draw(painter, width, height, seconds, layer, tint.hail, cloudLight);
        if (look.wind) leaves.draw(painter, width, height, seconds, layer, tint.leafLight);
        if (look.fog) fog.draw(painter, width, height, seconds, layer, cloudLight, floorY);
        if (layer == Layer.IN_FRONT) lightning.drawFront(painter, width, height, lightningFlash, lightningStrike);
    }
}
