// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.SunPosition;

/**
 * Where the sun and the moon sit: the same disc, the moon always and the high sun high in the top right corner, as far
 * from the top edge as from the right one, clear of the house's roof and thought bubbles on landscape and portrait
 * screens. The far reach of the sun's rays stays on the screen there. A lower sun stands straight below that spot, down
 * to the bottom edge of the screen, the horizon, which its middle touches at 0 degrees, just after sunrise and before
 * sunset. The sun reaches the spot at 30 degrees or, on a day whose noon stands lower, as in winter, at that day's
 * noon. Immutable.
 */
final class SkyBodyPlace {
    /** The disc's radius, as a share of the screen's shorter side. */
    static final float RADIUS = 0.065f;
    /** How far the disc's middle sits from the top edge and from the right edge, as a share of the shorter side. */
    static final float INSET = 0.17f;

    /**
     * The elevation, in degrees, from which on the sun stands in the corner; below it, it sinks toward the horizon. On
     * a day whose noon stands lower, the sun reaches the corner at that noon instead, but no lower than {@link
     * #SUN_LOWEST_CORNER_DEGREES}.
     */
    static final float SUN_IN_CORNER_DEGREES = 30f;
    /** The lowest elevation, in degrees, at which the sun reaches its corner, for days whose noon barely clears the horizon. */
    static final float SUN_LOWEST_CORNER_DEGREES = 5f;
    /** How far below the horizon the sun goes, as a share of its way up, before it holds still out of sight. */
    static final float SUN_DEEPEST_SHARE = 0.3f;

    private final float centerX;
    private final float centerY;
    private final float radius;

    private SkyBodyPlace(float centerX, float centerY, float radius) {
        this.centerX = centerX;
        this.centerY = centerY;
        this.radius = radius;
    }

    /** The place on a screen from 0, 0 to {@code width}, {@code height}. */
    static SkyBodyPlace inCorner(float width, float height) {
        float side = Math.min(width, height);
        return new SkyBodyPlace(width - INSET * side, INSET * side, RADIUS * side);
    }

    /**
     * The sun's place where {@code sun} stands on a screen from 0, 0 to {@code width}, {@code height}: in the corner
     * from {@link #cornerDegrees} on, on the bottom edge at 0 degrees, and in between rising quickly at first and
     * slowly toward the top, as the sine of the share of its way. Below the horizon it sinks as on a day with its
     * corner at {@link #SUN_IN_CORNER_DEGREES}.
     */
    static SkyBodyPlace ofSun(float width, float height, SunPosition sun) { return ofSun(inCorner(width, height), height, sun); }

    /** The same on a screen {@code height} high whose corner place, as {@link #inCorner} gives it, is {@code corner}. */
    static SkyBodyPlace ofSun(SkyBodyPlace corner, float height, SunPosition sun) {
        // Below the horizon the way is that of a 30-degree day whatever the noon, so the sun sets out of sight alike every day.
        float topDegrees = sun.elevation() < 0 ? SUN_IN_CORNER_DEGREES : cornerDegrees(sun);
        float way = Math.max(-SUN_DEEPEST_SHARE, Math.min(1, sun.elevation() / topDegrees));
        if (way >= 1) return corner;
        float rise = (float) Math.sin(way * Math.PI / 2);
        return new SkyBodyPlace(corner.centerX, height + (corner.centerY - height) * rise, corner.radius);
    }

    /**
     * The elevation, in degrees, at which {@code sun} reaches its corner: {@link #SUN_IN_CORNER_DEGREES}, or the day's
     * noon elevation where that is lower, but no lower than {@link #SUN_LOWEST_CORNER_DEGREES}.
     */
    static float cornerDegrees(SunPosition sun) {
        if (!sun.noonElevation().isPresent()) return SUN_IN_CORNER_DEGREES;
        float noon = (float) sun.noonElevation().getAsDouble();
        return Math.max(SUN_LOWEST_CORNER_DEGREES, Math.min(SUN_IN_CORNER_DEGREES, noon));
    }

    float centerX() { return centerX; }
    float centerY() { return centerY; }
    float radius() { return radius; }
}
