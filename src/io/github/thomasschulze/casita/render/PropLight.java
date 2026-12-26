// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Pose;

/**
 * The scene's light on what the house rides, wears and thinks of: its skateboard, its legs, socks and shoes, and the
 * bulb, and on Pixelguy and what comes with him. Each material shows a lit color toward the light and a shade away from it,
 * tinted as the house itself is ({@link LightTint}), so a prop stands in the same sunset or moonlight; black, grey and white clothes take
 * only its brightness ({@link #neutralLit}). A small thing turns away from the
 * light faster than a wall does, so its shade is deeper than the house's. Without a soft light a prop keeps its form,
 * lit from the top right, and its own colors. Immutable.
 */
final class PropLight {
    /** How far a prop's shade is mixed toward the deep shadow the legs are shaded with. */
    private static final float SHADE_DEPTH = 0.3f;
    /** The steps the house's lean turns the light in on a pixel sprite in the body, in degrees. */
    private static final float LEAN_STEP = 15;

    /** How far across a lit thing the gold lies that an accent in one color takes as a whole. */
    private static final float WHOLE_SHARE = 0.3f;
    /** How far a full sheen takes a gleam's white toward its gold. */
    private static final float GLEAM_GOLD = 0.3f;

    private final HouseLight light;
    /** Whether the light colors what it falls on, or only gives it form. */
    private final boolean tints;
    private final float towardX, towardY;

    private PropLight(HouseLight light, boolean tints, float towardX, float towardY) {
        this.light = light;
        this.tints = tints;
        this.towardX = towardX;
        this.towardY = towardY;
    }

    /** The light on the props of a house drawn in {@code style}: {@code light} if the style has a soft light. */
    static PropLight of(CasitaStyle style, HouseLight light) {
        HouseLight from = style.hasSoftLight() ? light : HouseLight.TOP_RIGHT;
        return new PropLight(from, style.hasSoftLight(), from.towardX(), from.towardY());
    }

    /** The same light as seen on a canvas turned by {@code degrees}, clockwise, so a tipped prop is still lit from where the light stands. */
    PropLight onTurned(float degrees) {
        if (degrees == 0) return this;
        double turn = Math.toRadians(degrees);
        float cos = (float) Math.cos(turn), sin = (float) Math.sin(turn);
        return new PropLight(light, tints, towardX * cos + towardY * sin, towardY * cos - towardX * sin);
    }

    /** The same light as seen on a canvas mirrored left to right. */
    PropLight onMirrored() { return new PropLight(light, tints, -towardX, towardY); }

    /**
     * The same light as a pixel sprite in the body of {@code pose} sees it, pixel Casita or the disguise: turned back by the lean in steps of
     * {@link #LEAN_STEP}, so its tones hold still while the house leans a little or wobbles. While it sways across the screen,
     * {@link RestingLight} holds them.
     */
    PropLight inBody(Pose pose) { return onTurned(LEAN_STEP * Math.round(pose.tilt() / LEAN_STEP)); }

    /**
     * Whether a low sun lays its gold on the props, the accents and Pixelguy with what comes with him ({@link Gilding}): only
     * in the screensaver, as the voice skin's light has no sheen.
     */
    boolean gilds() { return tints && light.sheen().strength() > 0; }

    /**
     * {@code color}, as the light already shows it, under a low sun's gold, {@code share} of the way across the thing, 0 at
     * the point nearest the light: the color itself by day, by night and without a soft light.
     */
    int gilded(int color, float share) { return gilds() ? Gilding.at(color, light.sheen(), share) : color; }

    /** The same for an accent in one color, too small or too thin to have a lit side. */
    int gildedWhole(int color) { return gilded(color, WHOLE_SHARE); }

    /**
     * The color {@code material} shows {@code share} of the way across a sprite whose shading is drawn in, 0 at the point
     * nearest the light: only {@link #lit} by day and by night; under a low sun gilded, and as much lighter toward it and dimmer
     * away from it as the house is, so far as the sheen has come.
     */
    int across(int material, float share) {
        return gilds() ? shaded(material, share, light.sheen().strength()) : lit(material);
    }

    /** The same, but as much lighter and dimmer at any hour, as Pixelguy is: without a soft light, {@link #lit} only. */
    int shaded(int material, float share) { return tints ? shaded(material, share, 1) : lit(material); }

    private int shaded(int material, float share, float much) {
        return gilded(Colors.scaled(lit(material), 1 + much * Shading.depth(light) * (1 - 2 * share)), share);
    }

    /** The white a gleam is mixed toward, a little golden in a low sun. */
    int gleam() { return gilds() ? Colors.mix(0xFFFFFFFF, light.sheen().color(), GLEAM_GOLD * light.sheen().strength()) : 0xFFFFFFFF; }

    /** The direction toward the light, a unit vector, y down. */
    float towardX() { return towardX; }
    float towardY() { return towardY; }

    /** The color {@code material} shows where the light falls on it. */
    int lit(int material) { return tints ? LightTint.lit(material, light) : material; }

    /** The color {@code material} shows on its side away from the light. */
    int shade(int material) { return shade(material, SHADE_DEPTH); }

    /**
     * The color black, grey or white {@code material} shows where the light falls on it: as bright as {@link #lit} makes
     * it, but without the light's hue, so black and white clothes stay black and white under a blue moon or a warm sun.
     */
    int neutralLit(int material) {
        int lit = lit(material);
        float before = Colors.luminance(material);
        return before > 0 ? Colors.scaled(material, Colors.luminance(lit) / before) : lit;
    }

    /**
     * The color black, grey or white {@code material} shows on its side away from the light: its {@link #neutralLit}
     * color taken toward plain black as far as {@link #shade(int)} takes a color into shadow, without the sky's blue the
     * shadow gives other things, which turns black and white clothes blue.
     */
    int neutralShade(int material) { return neutralShade(material, SHADE_DEPTH); }

    /** The same, {@code depth} of the way to black, 0 to 1. */
    int neutralShade(int material, float depth) { return Colors.mix(neutralLit(material), 0xFF000000, depth); }

    /** The same shade, {@code depth} of the way to the deep shadow, 0 to 1: less for a thing the light shines into. */
    int shade(int material, float depth) {
        int lit = lit(material);
        return Colors.mix(tints ? LightTint.shadow(lit, light) : lit, Shading.SHADOW, depth);
    }
}
