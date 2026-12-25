// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

/** The colors of the hailstones that hit the scene, as those that fall past it have them ({@link Hail}), and where their light comes from. Main thread only. */
final class HailLook {
    /** How far out in the air and how high in the sky the light is taken from. */
    private static final int NEAR = 2;
    private static final float HIGH = 0.5f;

    private int lit, shade, spot;
    private float towardX, towardY;

    /** Brings them up to {@code sky} for stones around {@code x}, {@code y} on the screen. */
    void update(SteppedSky sky, float x, float y) {
        CloudLight light = sky.cloudLight();
        int own = sky.look().tint.hail | 0xFF000000;
        lit = Colors.mix(own, light.brightest(NEAR, HIGH), 0.4f);
        shade = Colors.mix(light.shade(NEAR, HIGH), own, 0.35f) | 0xFF000000;
        spot = Colors.mix(lit, 0xFFFFFFFF, 0.8f);
        double toward = Math.toRadians(light.degreesToward(x, y));
        towardX = (float) Math.cos(toward);
        towardY = (float) Math.sin(toward);
    }

    int lit() { return lit; }
    int shade() { return shade; }
    /** The bright spot on the lit side. */
    int spot() { return spot; }
    /** The unit vector toward the light. */
    float towardX() { return towardX; }
    float towardY() { return towardY; }
}
