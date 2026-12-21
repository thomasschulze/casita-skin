// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

/**
 * A storm's lightning: a branching bolt with a hot core in a soft glow, of a shape of its own for each strike (see {@link
 * BoltShape}), and the cold light it throws on the sky around it, strongest where it strikes and fading away from there. How
 * bright and which strike come from the frame, so the house flinches at the same moment. Main thread only.
 */
final class LightningBolt {
    /** How strong the light on the sky is where it strikes, and the light over everything, the house included: no stronger than an even flash may be. */
    private static final float SKY_LIGHT = 0.4f, FRONT_LIGHT = 0.115f;
    /** How far the light reaches, as shares of the side of a square as large as the screen. */
    private static final float SKY_REACH = 0.67f, FRONT_REACH = 0.4f;
    /** The glow along the bolt: how many lights, how far each reaches next to the way to the next one, so they flow into one, and how strong. */
    private static final int LIGHTS = 9;
    private static final float LIGHT_REACH = 1.25f, LIGHT = 0.27f, HALO = 0.3f;

    /** The latest strike's bolt, made as it strikes and kept until the next. */
    private BoltShape bolt;

    /** The light on the sky and the bolt of {@code strike}, behind the clouds and the house. */
    void drawSky(Painter painter, float width, float height, float flash, int strike) {
        if (flash <= 0.01f) return;
        BoltShape bolt = boltOf(strike, width, height);
        float apart = (bolt.y(1) - bolt.y(0)) / LIGHTS;
        painter.fillGlow(bolt.x(0.2f), bolt.y(0.2f), SKY_REACH * (float) Math.sqrt(width * height), Colors.fade(WeatherPalette.LIGHTNING_SKY, SKY_LIGHT * flash));
        for (int i = 0; i < LIGHTS; i++) {
            float share = i / (float) LIGHTS;
            painter.fillGlow(bolt.x(share), bolt.y(share), (1 - 0.35f * share) * LIGHT_REACH * apart, Colors.fade(WeatherPalette.BOLT_GLOW, (1 - 0.75f * share) * LIGHT * flash));
        }
        painter.fillOutline(bolt.halo(), Colors.fade(WeatherPalette.BOLT_GLOW, HALO * flash));
        // The branches go out before the trunk does.
        for (int i = 0; i < BoltShape.BRANCHES; i++) painter.fillOutline(bolt.branch(i), Colors.fade(WeatherPalette.BOLT, 0.8f * flash * flash));
        painter.fillOutline(bolt.core(), Colors.fade(WeatherPalette.BOLT, flash));
    }

    /** A fainter light over everything, the house included, from the same place. */
    void drawFront(Painter painter, float width, float height, float flash, int strike) {
        if (flash <= 0.01f) return;
        BoltShape bolt = boltOf(strike, width, height);
        painter.fillGlow(bolt.x(0.35f), bolt.y(0.35f), FRONT_REACH * (float) Math.sqrt(width * height), Colors.fade(WeatherPalette.LIGHTNING_SKY, FRONT_LIGHT * flash));
    }

    private BoltShape boltOf(int strike, float width, float height) {
        if (bolt == null || !bolt.isFor(strike, width, height)) bolt = new BoltShape(strike, width, height);
        return bolt;
    }
}
