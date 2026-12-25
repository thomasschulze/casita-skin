// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.SunPosition;
import io.github.thomasschulze.casita.animation.TimeOfYear;
import io.github.thomasschulze.casita.animation.Weather;
import java.util.List;

/** The weather's colors at night against those by day: as easy to see, without a jump between the two, and dim where they cover much of the screen. */
public final class WeatherTintTest {
    public static void main(String[] args) {
        whatFallsAndBlowsStandsOutAtNightAsByDay();
        noColorJumpsThroughTwilight();
        theSheetsStayDimmerThanTheDropsAtNight();
        System.out.println("WeatherTintTest passed");
    }

    /** Each against the sky of its own weather: what falls and blows half way down, the clouds and the fog where they are and in the light they are painted in, which the tint's color alone does not tell. */
    static void whatFallsAndBlowsStandsOutAtNightAsByDay() {
        assertStandsOutAtNight("rain", sun -> contrast(tint(Weather.RAIN, sun).rain, Weather.RAIN, sun, 0.5f));
        assertStandsOutAtNight("snow", sun -> contrast(tint(Weather.SNOW, sun).snow, Weather.SNOW, sun, 0.5f));
        assertStandsOutAtNight("hail", sun -> contrast(tint(Weather.HAIL, sun).hail, Weather.HAIL, sun, 0.5f));
        assertStandsOutAtNight("wind", sun -> contrast(tint(Weather.WINDY, sun).wind, Weather.WINDY, sun, 0.5f));
        assertStandsOutAtNight("a drop on the glass", sun -> contrast(water(sun), Weather.RAIN, sun, 0.5f));
        assertStandsOutAtNight("fog", WeatherTintTest::fog);
        for (Weather weather : Weather.values()) {
            if (WeatherLook.of(weather, SunPosition.TYPICAL_DAY).clouds > 0) assertStandsOutAtNight("clouds in " + weather, sun -> clouds(weather, sun));
        }
    }

    /** How much something stands out from what lies behind it with the sun at {@code sun}. */
    private interface Contrast { float at(SunPosition sun); }

    private static void assertStandsOutAtNight(String what, Contrast contrast) {
        float day = contrast.at(SunPosition.TYPICAL_DAY), night = contrast.at(SunPosition.TYPICAL_NIGHT);
        assert day > 0 && night >= day : what + ": " + night + " at night, " + day + " by day";
    }

    /** How far the brightness of {@code argb}, as strong as it is, lies from the sky's of {@code weather}, {@code height} of the way down. */
    private static float contrast(int argb, Weather weather, SunPosition sun, float height) {
        WeatherLook look = WeatherLook.of(weather, sun);
        int sky = SkyGradient.at(sun, look.skyLight, look.storm, TimeOfYear.NONE).colorAt(Math.max(0, Math.min(1, height)));
        return (argb >>> 24) / 255f * Math.abs(Colors.luminance(argb) - Colors.luminance(sky));
    }

    private static WeatherTint tint(Weather weather, SunPosition sun) { return WeatherLook.of(weather, sun).tint; }

    /** The clouds' billows on average, each half way between its lit and its shaded side. */
    private static float clouds(Weather weather, SunPosition sun) {
        List<PlacedFills.Fill> billows = CloudsTest.billows(weather, sun, 0, 61, 1280, 800);
        float sum = 0;
        for (PlacedFills.Fill billow : billows) sum += contrast(Colors.mix(billow.from, billow.to, 0.5f), weather, sun, billow.y() / 800);
        return sum / billows.size();
    }

    /** The fog's banks on average, without the glow of the sun or the moon in them, which comes last. */
    private static float fog(SunPosition sun) {
        CloudLight light = CloudsTest.light(Weather.FOG, sun, 0, 1280, 800);
        List<Marks.Mark> glows = Marks.of((painter, s) -> new FogBands().draw(painter, Screen.of(1280, 800), s, light), 5, 1280, 800).of("glow"), banks = glows.subList(0, glows.size() - 1);
        float sum = 0;
        for (Marks.Mark bank : banks) sum += contrast(bank.argb, Weather.FOG, sun, bank.y / 800);
        return sum / banks.size();
    }

    /** The light side of the water {@code rainy} weather leaves. */
    private static int water(SunPosition sun) {
        SteppedSky sky = new SteppedSky();
        sky.update(sun, Weather.RAIN, TimeOfYear.NONE, ShowLayout.of(1280, 800), 0);
        WaterLook look = new WaterLook();
        look.update(sky, 0);
        return look.light(1);
    }

    static void noColorJumpsThroughTwilight() {
        int[] last = null;
        for (int step = 0; step <= 400; step++) {
            float elevation = 7 - 0.05f * step;
            int[] now = colors(WeatherTint.blended(SunPosition.setting(elevation).dayness()));
            for (int i = 0; last != null && i < now.length; i++) {
                for (int shift = 0; shift <= 24; shift += 8) {
                    int turned = Math.abs(((now[i] >>> shift) & 0xFF) - ((last[i] >>> shift) & 0xFF));
                    assert turned <= 2 : turned + " of 255 at " + elevation + " degrees in color " + i;
                }
            }
            last = now;
        }
    }

    /** All of a tint's colors. */
    private static int[] colors(WeatherTint tint) {
        int[] colors = new int[8 + CloudTone.values().length];
        int[] others = {tint.rain, tint.rainLow, tint.rainSheet, tint.snow, tint.hail, tint.fog, tint.wind, tint.leafLight};
        System.arraycopy(others, 0, colors, 0, others.length);
        for (CloudTone tone : CloudTone.values()) colors[others.length + tone.ordinal()] = tint.cloud(tone);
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
