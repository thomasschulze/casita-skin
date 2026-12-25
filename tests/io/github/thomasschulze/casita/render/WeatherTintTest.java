// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.SunPosition;
import io.github.thomasschulze.casita.animation.TimeOfYear;
import io.github.thomasschulze.casita.animation.Weather;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.ToDoubleFunction;

/** The weather's colors at night against those by day: as easy to see, without a jump between the two, and dim where they cover much of the screen. */
public final class WeatherTintTest {
    public static void main(String[] args) {
        whatFallsAndBlowsStandsOutAtNightAsByDay();
        theRainIsAsStrongLowDownAsHighUp();
        noColorJumpsThroughTwilight();
        theSheetsStayDimmerThanTheDropsAtNight();
        System.out.println("WeatherTintTest passed");
    }

    /** Each against the sky of its own weather: what falls and the wind's ribbons half way down, the rain also low down, where it is bluer, the clouds and the fog where they are and in the light they are painted in, which the tint's color alone does not tell. */
    static void whatFallsAndBlowsStandsOutAtNightAsByDay() {
        assertStandsOutAtNight("rain", sun -> contrast(tint(Weather.RAIN, sun).rain, Weather.RAIN, sun, 0.5f));
        assertStandsOutAtNight("snow", sun -> contrast(tint(Weather.SNOW, sun).snow, Weather.SNOW, sun, 0.5f));
        assertStandsOutAtNight("hail", sun -> contrast(tint(Weather.HAIL, sun).hail, Weather.HAIL, sun, 0.5f));
        assertStandsOutAtNight("wind", sun -> contrast(tint(Weather.WINDY, sun).wind, Weather.WINDY, sun, 0.5f));
        assertStandsOutAtNight("a drop on the glass", sun -> contrast(water(sun), Weather.RAIN, sun, 0.5f));
        assertStandsOutAtNight("fog", WeatherTintTest::fog);
        for (Weather weather : Weather.values()) {
            if (WeatherLook.of(weather, SunPosition.TYPICAL_DAY).rainfall != Rainfall.NONE) assertStandsOutAtNight("rain low down in " + weather, sun -> lowDrops(weather, sun));
            if (WeatherLook.of(weather, SunPosition.TYPICAL_DAY).clouds > 0) assertStandsOutAtNight("clouds in " + weather, sun -> clouds(weather, sun));
        }
    }

    /** Holds {@code contrast}, how much something stands out from what lies behind it by where the sun stands, at night to the day's. */
    private static void assertStandsOutAtNight(String what, ToDoubleFunction<SunPosition> contrast) {
        double day = contrast.applyAsDouble(SunPosition.TYPICAL_DAY), night = contrast.applyAsDouble(SunPosition.TYPICAL_NIGHT);
        assert day > 0 && night >= day : what + ": " + night + " at night, " + day + " by day";
    }

    /** How far the brightness of {@code argb}, as strong as it is, lies from the sky's of {@code weather}, {@code height} of the way down. */
    private static float contrast(int argb, Weather weather, SunPosition sun, float height) { return Math.abs(brighter(argb, weather, sun, height)); }

    /** How much brighter than the sky of {@code weather}, {@code height} of the way down, {@code argb} shows, as strong as it is; below 0 if darker. */
    static float brighter(int argb, Weather weather, SunPosition sun, float height) {
        WeatherLook look = WeatherLook.of(weather, sun);
        int sky = SkyGradient.at(sun, look.skyLight, look.storm, TimeOfYear.NONE).colorAt(Math.max(0, Math.min(1, height)));
        return (argb >>> 24) / 255f * (Colors.luminance(argb) - Colors.luminance(sky));
    }

    private static WeatherTint tint(Weather weather, SunPosition sun) { return WeatherLook.of(weather, sun).tint; }

    /** The drops behind the house on average, over a minute, while their foot is in the lowest tenth of the screen. */
    private static double lowDrops(Weather weather, SunPosition sun) {
        WeatherLook look = WeatherLook.of(weather, sun);
        List<Marks.Mark> low = new ArrayList<>();
        for (int seconds = 0; seconds < 60; seconds++) {
            Marks rain = Marks.of((painter, s) -> new Rain().draw(painter, Screen.of(1280, 800), s, look.rainfall, Layer.BEHIND_HOUSE, look.tint), seconds, 1280, 800);
            for (Marks.Mark drop : rain.of("oval")) if (drop.bottom > 720 && drop.bottom <= 800) low.add(drop);
        }
        return low.stream().mapToDouble(drop -> contrast(drop.argb, weather, sun, drop.y / 800)).average().orElse(0);
    }

    /** The clouds' billows on average, each half way between its lit and its shaded side. */
    private static double clouds(Weather weather, SunPosition sun) {
        return CloudsTest.billows(weather, sun, 61).stream().mapToDouble(billow -> contrast(Colors.mix(billow.from, billow.to, 0.5f), weather, sun, billow.y() / 800)).average().orElse(0);
    }

    /** The fog's banks on average, without the glow of the sun or the moon in them, which comes last. */
    private static double fog(SunPosition sun) {
        CloudLight light = CloudsTest.light(Weather.FOG, sun, 0, 1280, 800);
        List<Marks.Mark> glows = Marks.of((painter, s) -> new FogBands().draw(painter, Screen.of(1280, 800), s, light), 5, 1280, 800).of("glow"), banks = glows.subList(0, glows.size() - 1);
        return banks.stream().mapToDouble(bank -> contrast(bank.argb, Weather.FOG, sun, bank.y / 800)).average().orElse(0);
    }

    /** The light side of the water {@code rainy} weather leaves. */
    private static int water(SunPosition sun) {
        SteppedSky sky = new SteppedSky();
        sky.update(sun, Weather.RAIN, TimeOfYear.NONE, ShowLayout.of(1280, 800), 0);
        WaterLook look = new WaterLook();
        look.update(sky, 0);
        return look.light(1);
    }

    /** Toward the horizon the rain changes its color alone: its strength is the same all the way down, by day and at night. */
    static void theRainIsAsStrongLowDownAsHighUp() {
        for (WeatherTint tint : new WeatherTint[] {WeatherTint.DAY, WeatherTint.NIGHT}) {
            assert tint.rain >>> 24 == tint.rainLow >>> 24 : Integer.toHexString(tint.rain) + " high up, " + Integer.toHexString(tint.rainLow) + " low down";
        }
    }

    /** The tint's own colors: the light on the clouds, which {@link CloudLight} works out from them, takes larger steps. */
    static void noColorJumpsThroughTwilight() {
        int[] last = null;
        for (int step = 0; step <= 400; step++) {
            float elevation = 7 - 0.05f * step;
            int[] now = colors(WeatherTint.blended(SunPosition.setting(elevation).dayness()));
            for (int i = 0; last != null && i < now.length; i++) {
                int turned = SkyGradientTest.step(last[i], now[i]);
                assert turned <= 2 : turned + " of 255 at " + elevation + " degrees in color " + i;
            }
            last = now;
        }
    }

    /** All of a tint's colors. */
    private static int[] colors(WeatherTint tint) {
        int[] single = {tint.rain, tint.rainLow, tint.rainSheet, tint.snow, tint.hail, tint.fog, tint.wind, tint.leafLight};
        int[] colors = Arrays.copyOf(single, single.length + CloudTone.values().length);
        for (CloudTone tone : CloudTone.values()) colors[single.length + tone.ordinal()] = tint.cloud(tone);
        return colors;
    }

    /** The sheets of heavy rain cover much of the screen, so at night they stay dimmer than the drops; by day both are of one color. */
    static void theSheetsStayDimmerThanTheDropsAtNight() {
        assert Colors.luminance(sheet(WeatherTint.NIGHT)) < Colors.luminance(highDrop(WeatherTint.NIGHT)) : Integer.toHexString(sheet(WeatherTint.NIGHT)) + " and " + Integer.toHexString(highDrop(WeatherTint.NIGHT));
        assert (sheet(WeatherTint.DAY) & 0xFFFFFF) == (highDrop(WeatherTint.DAY) & 0xFFFFFF) : "one color by day";
    }

    private static int sheet(WeatherTint tint) { return pouring(tint).of("glow").get(0).argb; }

    /** The color of a drop high up, before it turns bluer toward the horizon. */
    private static int highDrop(WeatherTint tint) {
        for (Marks.Mark drop : pouring(tint).of("oval")) if (drop.bottom > 0 && drop.bottom < 200) return drop.argb;
        throw new AssertionError("no drop high up");
    }

    private static Marks pouring(WeatherTint tint) {
        return Marks.of((painter, s) -> new Rain().draw(painter, Screen.of(1280, 800), s, Rainfall.HEAVY, Layer.BEHIND_HOUSE, tint), 5, 1280, 800);
    }
}
