// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Easing;

/** The two colors of water in the scene's light: where the sky shines through it and its dark side. Main thread only. */
final class WaterLook {
    private int light, dark;
    private float strength;

    /** Brings them up to {@code sky} with a lightning flash of {@code flash}, 0 to 1, in the clouds' steps. */
    void update(SteppedSky sky, float flash) {
        CloudLight clouds = sky.cloudLight();
        float day = clouds.daylight(), lit = Math.max(day, CloudLight.stepped(flash));
        int rain = sky.look().tint.rain | 0xFF000000;
        int glow = Colors.mix(sky.sky().colorAt(0.95f), clouds.brightest(2, 0.2f), 0.4f);
        light = Colors.mix(Colors.mix(glow, rain, Easing.mix(0.85f, 0.35f, day)), 0xFFFFFFFF, Easing.mix(0.12f, 0.6f, lit));
        dark = Colors.mix(Colors.scaled(sky.sky().top(), 0.5f), 0xFF1E3566, 0.45f) | 0xFF000000;
        strength = Easing.mix(0.72f, 1, lit);
    }

    /** The light color, {@code opacity} strong by day and in a flash, less at night. */
    int light(float opacity) { return Colors.fade(light, opacity * strength); }
    /** The dark color, {@code opacity} strong. */
    int dark(float opacity) { return Colors.fade(dark, opacity); }
    /** The color between them, {@code share} of the way to the light one. */
    int between(float share, float opacity) { return Colors.fade(Colors.mix(dark, light, share), opacity); }
}
