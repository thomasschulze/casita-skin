// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Easing;

/**
 * The sun's light that gathers on the clouds drifting before it: how near it a billow lies and how that lights it.
 * Everything is worked out once for a {@link CloudLight}. Immutable.
 */
final class SunOnClouds {
    /** How far round the sun its light gathers on the clouds, in its radii, how strongly at most, and in how many steps, so the blends drawn with it can be kept. */
    private static final float REACH = 4.5f, STRENGTH = 0.6f, DENSE_STRENGTH = 0.35f;
    /** Under the sky light of the first, dense clouds, it gathers on them the least, from the second, thinner ones, the most. */
    private static final float DENSE_SKY = 0.2f, VEILED_SKY = 0.35f;
    private static final int STEPS = 12;

    private final float x, y, reach, shows, strength;
    private final int color;

    /**
     * The light of the sun {@code elevation} degrees high in {@code place}, over a horizon {@code horizon} down the screen,
     * on clouds that leave {@code skyLight} of the sky's light, while a lightning flash of {@code flash} outshines it.
     */
    SunOnClouds(SkyBodyPlace place, float horizon, float elevation, float skyLight, float flash) {
        x = place.centerX();
        // Once it has set, its afterglow stays on the horizon.
        y = Math.min(place.centerY(), horizon);
        reach = REACH * place.radius();
        shows = Sun.risen(place, horizon) * (1 - flash);
        strength = Easing.mix(DENSE_STRENGTH, STRENGTH, Easing.smooth((skyLight - DENSE_SKY) / (VEILED_SKY - DENSE_SKY)));
        // The color of a sun wholly behind clouds.
        color = VeiledSun.of(elevation, 0).core();
    }

    /** The sun's middle, or where on the horizon its afterglow stays. */
    float x() { return x; }
    float y() { return y; }

    /** How near the sun a billow {@code half} wide around {@code atX}, {@code atY} lies, 0 far off to 1 before it, in a few steps. */
    float near(float atX, float atY, float half) {
        float dx = atX - x, dy = atY - y, far = reach + half;
        if (shows <= 0 || dx * dx + dy * dy >= far * far) return 0;
        float apart = Math.max(0, (float) Math.sqrt(dx * dx + dy * dy) - half);
        return Math.round(STEPS * shows * Easing.smooth(1 - apart / reach)) / (float) STEPS;
    }

    /** {@code cloud}, a cloud's color, {@code near} the sun as {@link #near} tells. */
    int on(int cloud, float near) { return near == 0 ? cloud : Colors.mix(cloud, color, strength * near); }
}
