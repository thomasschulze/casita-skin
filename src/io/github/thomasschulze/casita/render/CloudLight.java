// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Easing;
import io.github.thomasschulze.casita.animation.SunPosition;

/**
 * The light on one frame's clouds, cloud bank and fog, worked out once from the sky, the weather and the hour's light
 * ({@link HourLight}), so all of them share one key light: where the sun or the moon stands, the color a cloud's side toward it takes,
 * and the bluer, violet color of the side away from it, which the sky fills. The farther away a cloud, the more of the
 * sky's own color lies over it. A cloud that drifts before the sun takes its warm light, the more the nearer, a low sun
 * shines through the cloud bank from behind, and a flash of lightning lights the clouds with the rest. Immutable.
 */
final class CloudLight {
    /** The depths clouds drift at, from the farthest, 0, to the nearest. */
    static final int DEPTHS = 3;
    /** How much of the sky's color lies over a cloud, by depth. */
    private static final float[] AIR = {0.46f, 0.2f, 0};
    /** The hue a cloud's shaded side leans toward, so it is never grey, and how far. */
    private static final int SHADE_HUE = 0xFF6A68D0;
    private static final float SHADE_LEAN = 0.26f;
    /** How much of the sky's color fills the shaded side. */
    private static final float SKY_FILL = 0.4f;
    /** How much of the key light's color a cloud's lit side takes by night and by a clear day. */
    private static final float MOONLIT = 0.22f, SUNLIT = 0.85f;
    /** How much light the open sky sheds from above, against the sun's or the moon's 1: it keeps the bellies in the shade. */
    private static final float FROM_ABOVE = 0.6f;
    /** The low sun colors the clouds while it stands between the outer two of these, in degrees, and most between the inner two. */
    private static final float LOW_FROM = -7, LOW_FULL_FROM = -1, LOW_FULL_TO = 0, LOW_TO = 6;
    /** Above this, in degrees, the sun is clear of the cloud bank and no longer shines through it. */
    private static final float CLEAR_OF_BANK = 2.5f;
    /** How strong the light gathers on a crown by night and by day. */
    private static final float MOON_GLEAM = 0.28f, SUN_GLEAM = 0.55f;
    /** The low sun's own light, paler than the horizon it glows on. */
    private static final int LOW_SUN = 0xFFFFE9A8;
    /** What a flash of lightning turns the lit and the shaded side toward: cold, and never grey. */
    private static final int FLASH = 0xFFDDE6FF, FLASH_SHADE = 0xFF5A6BC4;
    /** In how many steps a flash fades on the clouds, as each is a new set of colors. */
    private static final int FLASH_STEPS = 8;
    /** How much of a flash the air between the clouds takes. */
    private static final float AIR_FLASH = 0.4f;
    /** How much of the low sky's glow the lit side takes while the sun is low. */
    private static final float LOW_GLOW = 0.75f;

    /** How far round the sun its light gathers on the clouds, in its radii, how strongly at most, and in how many steps, so the blends drawn with it can be kept. */
    private static final float SUN_REACH = 4.5f, SUNLIT_EDGE = 0.6f, DENSE_SUNLIT_EDGE = 0.35f;
    /** Under the sky light of the first, dense clouds, it gathers on them the least, from the second, thinner ones, the most. */
    private static final float DENSE_SKY = 0.2f, VEILED_SKY = 0.35f;
    private static final int SUN_STEPS = 12;

    /** How far the moon's light reaches on a ceiling before it, as a share of the screen's shorter side, and how strong it is at most. */
    private static final float MOON_PATCH = 0.3f, MOON_PATCH_STRENGTH = 0.3f;
    /** Below which elevation of the sun, in degrees, the moon's patch on a ceiling comes on, and below which it is full. */
    private static final float MOON_PATCH_FROM = -6, MOON_PATCH_FULL = -12;
    /** How much of the clouds' own lit color lies in the glow on a ceiling's underside, the rest being the horizon's, and how much of the low sun's light it takes at most. */
    private static final float UNDERSIDE_GLOW = 0.6f, UNDERSIDE_SUN = 0.6f;

    private final SkyGradient sky;
    private final float moonX, moonY, moonlight;
    private final float keyX, keyY, sunX, sunY, side, sunReach, sunShows;
    private final int crown, shade, rim, gleam, lowSun, sunGlow;
    private final float gleamStrength, afterglow, behind, fogGlow, flash, sunlitEdge, day;

    /**
     * The light with the sun at {@code sun} on a screen laid out as {@code layout}, under {@code sky} in the weather of
     * {@code look}, with a lightning flash of {@code lightningFlash}, 0 to 1.
     */
    CloudLight(SunPosition sun, ShowLayout layout, SkyGradient sky, WeatherLook look, float lightningFlash) {
        this.sky = sky;
        side = layout.side();
        flash = flashStep(lightningFlash) / (float) FLASH_STEPS;
        // The sun's afterglow hands over to the moon as the stars come out, later than on the house, which stands lower.
        float night = sun.starlight(), clear = look.skyLight, elevation = sun.elevation();
        day = sun.dayness();
        SkyBodyPlace sunPlace = layout.sunAt(sun), moonPlace = layout.moon();
        keyX = Easing.mix(sunPlace.centerX(), moonPlace.centerX(), night);
        keyY = Easing.mix(sunPlace.centerY(), moonPlace.centerY(), night);
        sunX = sunPlace.centerX();
        moonX = moonPlace.centerX();
        moonY = moonPlace.centerY();
        // Not before the sun's own glow has left the clouds; and a flash outshines it.
        moonlight = night * Easing.smooth((MOON_PATCH_FROM - elevation) / (MOON_PATCH_FROM - MOON_PATCH_FULL)) * (1 - flash);
        // Once it has set, its afterglow stays on the horizon.
        sunY = Math.min(sunPlace.centerY(), layout.horizon());
        int own = look.fog ? look.tint.fog : look.tint.cloud(look.cloudTone), light = HourLight.color(sun, sky), key = Colors.mix(light, Colors.normalized(light), day);
        int lit = Colors.mix(own, key, Easing.mix(MOONLIT, SUNLIT, (float) Math.sqrt(day)) * Easing.mix(0.08f, 1, clear));
        afterglow = Easing.smooth((elevation - LOW_FROM) / (LOW_FULL_FROM - LOW_FROM)) * Easing.smooth((LOW_TO - elevation) / (LOW_TO - LOW_FULL_TO)) * Easing.mix(0.2f, 1, clear);
        lit = Colors.mix(lit, Colors.mix(sky.bottom(), 0xFFFFFFFF, 0.2f), LOW_GLOW * afterglow);
        // In fog the sun glows through all of it instead.
        behind = look.fog ? 0 : afterglow * Easing.smooth(1 - elevation / CLEAR_OF_BANK);
        int hue = Colors.scaled(SHADE_HUE, 1.15f * Colors.luminance(own));
        int dark = Colors.mix(Colors.mix(own, sky.top(), SKY_FILL), hue, SHADE_LEAN);
        crown = Colors.mix(lit, FLASH, 0.8f * flash);
        shade = Colors.mix(dark, FLASH_SHADE, 0.4f * flash);
        gleam = Colors.mix(Colors.mix(lit, key, 0.5f), FLASH, flash);
        rim = Colors.mix(gleam, key, Easing.mix(0.25f, 0.5f, day));
        gleamStrength = Easing.mix(MOON_GLEAM, SUN_GLEAM, Math.max(day, flash));
        lowSun = Colors.mix(Colors.normalized(sky.bottom()), LOW_SUN, 0.5f);
        fogGlow = Easing.mix(0.28f, 0.5f, day);
        sunReach = SUN_REACH * sunPlace.radius();
        // A flash outshines it.
        sunShows = Sun.risen(sunPlace, layout.horizon()) * (1 - flash);
        sunlitEdge = Easing.mix(DENSE_SUNLIT_EDGE, SUNLIT_EDGE, Easing.smooth((clear - DENSE_SKY) / (VEILED_SKY - DENSE_SKY)));
        sunGlow = Sun.veiledLight(Sun.lowness(elevation));
    }

    /** The step a lightning flash of {@code flash}, 0 to 1, lights the clouds in: within a step their light stays the same. */
    static int flashStep(float flash) { return Math.round(flash * FLASH_STEPS); }

    /** How much of the day's light there is, 0 at night to 1 by day, as {@link SunPosition#dayness()} tells. */
    float daylight() { return day; }

    /**
     * How near the sun a billow {@code half} wide around {@code x}, {@code y} lies, 0 far off to 1 before it, in a few
     * steps: the nearer, the more its light gathers on the billow's side toward it.
     */
    float nearSun(float x, float y, float half) {
        float dx = x - sunX, dy = y - sunY, far = sunReach + half;
        if (sunShows <= 0 || dx * dx + dy * dy >= far * far) return 0;
        float apart = Math.max(0, (float) Math.sqrt(dx * dx + dy * dy) - half);
        return Math.round(SUN_STEPS * sunShows * Easing.smooth(1 - apart / sunReach)) / (float) SUN_STEPS;
    }

    /** Where the light comes from as seen from {@code x}, {@code y}: clockwise from the right, in whole degrees, so the blends drawn with it can be kept. */
    int degreesToward(float x, float y) {
        double distance = Math.max(1, Math.hypot(keyX - x, keyY - y));
        return (int) Math.round(Math.toDegrees(Math.atan2((keyY - y) / distance - FROM_ABOVE, (keyX - x) / distance)));
    }

    /** The side toward the light of a cloud at {@code depth}, {@code height} of the way down the screen, on its crown. */
    /** The same, {@code nearSun} near the sun as {@link #nearSun} tells, which lights it warmer and brighter. */
    int crown(int depth, float height, float nearSun) { return throughAir(sunlit(crown, nearSun), depth, height); }
    /** The same side of the billows before it, a little in its shade. */
    int billow(int depth, float height, float nearSun) { return throughAir(sunlit(Colors.mix(shade, crown, 0.82f), nearSun), depth, height); }
    /** The side away from the light. */
    int shade(int depth, float height) { return throughAir(shade, depth, height); }
    /** The light on a crown's very edge. */
    int rim(int depth, float height) { return throughAir(rim, depth, height); }
    /** The light that gathers on a crown. */
    int gleam(int depth, float height) { return Colors.fade(throughAir(gleam, depth, height), gleamStrength); }

    private int sunlit(int color, float nearSun) { return nearSun == 0 ? color : Colors.mix(color, sunGlow, sunlitEdge * nearSun); }

    private int throughAir(int color, int depth, float height) { return Colors.mix(color, air(height), AIR[depth]); }

    /** The sky's color there, the flash in it. */
    private int air(float height) { return Colors.mix(sky.colorAt(height), FLASH, AIR_FLASH * flash); }

    /** The crowns and the feet of clouds far off on the horizon, whose own color shows by {@code share} through the horizon's. */
    int farCrown(float share) { return Colors.mix(air(1), crown, share); }
    int farFoot(float share) { return Colors.mix(air(1), shade, share); }

    /** The fog's color, from the far fog high up, 0, to the near fog, 1. */
    int fog(float nearness) { return Colors.mix(air(Easing.mix(0.55f, 1, nearness)), crown, Easing.mix(0.3f, 0.75f, nearness)); }

    /** The low sun's light through what lies before it, reaching {@code reach} of the screen's shorter side, {@code strength} strong at most. */
    void shineLow(Painter painter, float reach, float strength) {
        if (behind > 0.01f) painter.fillGlow(sunX, sunY, reach * side, Colors.fade(lowSun, behind * strength));
    }

    /**
     * The light on the underside of a closed sky's ceiling: the clouds' lit side with {@code glow} of the glow of the sky
     * low down, which the low sun warms further, and {@code nearSun} near the sun as {@link #nearSun} tells.
     */
    int underside(float glow, float nearSun) {
        return sunlit(Colors.mix(Colors.mix(crown, farCrown(UNDERSIDE_GLOW), glow), lowSun, UNDERSIDE_SUN * afterglow), nearSun);
    }

    /** The moon behind a closed sky's ceiling, a faint, wide patch of its light on it. */
    void shineThroughCeiling(Painter painter) {
        if (moonlight > 0.01f) painter.fillGlow(moonX, moonY, MOON_PATCH * side, Colors.fade(gleam, MOON_PATCH_STRENGTH * moonlight));
    }

    /** The sun or the moon as a wide, soft glow in the fog. */
    void shineThroughFog(Painter painter) { painter.fillGlow(keyX, keyY, 0.36f * side, Colors.fade(Colors.mix(gleam, lowSun, 0.5f * afterglow), fogGlow)); }
}
