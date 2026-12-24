// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

/** The colors of the snow that lies in the scene's light: where the light falls on it, its shaded side, and the shadow it throws on what it lies on. Main thread only. */
final class SnowLook {
    /** How far out in the air and how high in the sky the clouds' light is taken from. */
    private static final int NEAR = 2;
    private static final float HIGH = 0.25f;
    /** The shadow under the cap, before the light. */
    private static final int SHADOW = 0xFF0C3A68;

    private int lit, shade, shadow;

    /** Brings them up to {@code sky}. */
    void update(SteppedSky sky) {
        int light = sky.cloudLight().crown(NEAR, HIGH, 0), snow = sky.look().tint.snow | 0xFF000000;
        lit = Colors.mix(light, snow, 0.8f);
        shade = Colors.mix(sky.cloudLight().shade(NEAR, HIGH), IceLight.shadeOf(lit), 0.7f);
        shadow = Colors.mix(SHADOW, sky.sky().top() | 0xFF000000, 0.2f);
    }

    /** The side toward the light; the {@code slush}ier the snow, 0 to 1, the greyer. */
    int lit(float slush) { return Colors.mix(lit, shade, 0.3f * slush); }
    int shade() { return shade; }
    /** The shadow, {@code opacity} strong. */
    int shadow(float opacity) { return Colors.fade(shadow, opacity); }
}
