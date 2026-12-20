// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

/**
 * Draws a {@link WeatherLook} around the house in three layers: in the sky (lightning, clouds, the far cloud bank on the
 * horizon and wind), behind the house (rain, snow, hail and fog) and a little in front of it. Everything is worked out
 * from the clock and allocates nothing per frame. Main thread only.
 */
final class WeatherLayers {
    /** Each kind of falling thing has its own pattern, so in sleet the rain and the snow do not fall together. */
    private static final long RAIN_SEED = 1, SNOW_SEED = 2, HAIL_SEED = 3;

    private final Clouds clouds = new Clouds();
    private final Precipitation rain = new Precipitation(RAIN_SEED);
    private final Precipitation snow = new Precipitation(SNOW_SEED);
    private final Precipitation hail = new Precipitation(HAIL_SEED);
    private final CloudBank bank = new CloudBank();
    private final FogBands fog = new FogBands();
    private final WindStreaks wind = new WindStreaks();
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
    void drawAround(Painter painter, WeatherLook look, CloudLight cloudLight, Layer layer, float floorY, float lightningFlash, float width, float height, float seconds) {
        WeatherTint tint = look.tint;
        if (look.rainStreaks > 0) rain.drawRain(painter, width, height, seconds, look.rainStreaks, look.rainfall, layer, tint.rain);
        if (look.snowflakes > 0) snow.drawSnow(painter, width, height, seconds, look.snowflakes, layer, tint.snow);
        if (look.hailstones > 0) hail.drawHail(painter, width, height, seconds, look.hailstones, layer, tint.hail);
        if (look.fog) fog.draw(painter, width, height, seconds, layer, cloudLight, floorY);
        if (layer == Layer.IN_FRONT) lightning.drawFront(painter, width, height, lightningFlash);
    }
}
