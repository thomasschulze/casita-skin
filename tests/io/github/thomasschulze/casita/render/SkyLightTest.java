// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.SunPosition;

public final class SkyLightTest {
    private static final float WIDTH = 1600, HEIGHT = 1000;
    private static final ShowLayout LAYOUT = ShowLayout.of(WIDTH, HEIGHT);

    public static void main(String[] args) {
        comesFromTheSunOrTheMoonOnTheRight();
        warmsAtSunsetAndPalesAtNight();
        cloudsSoftenItAndLightningBrightensIt();
        everyScreenGivesALight();
        itDimsByNightAndUnderCloudsAndTheSkyFillsTheShadow();
        System.out.println("SkyLightTest passed");
    }

    static void comesFromTheSunOrTheMoonOnTheRight() {
        HouseLight noon = light(SunPosition.TYPICAL_DAY, 1, 0);
        assert noon.towardX() > 0.5f && noon.towardY() < -0.3f : "from the top right: " + noon.towardX() + ", " + noon.towardY();
        HouseLight low = light(SunPosition.setting(1), 1, 0);
        assert low.towardX() > 0.8f && Math.abs(low.towardY()) < 0.5f : "a low sun lights it from the side: " + low.towardY();
        HouseLight night = light(SunPosition.TYPICAL_NIGHT, 1, 0);
        assert night.towardX() > 0.5f && night.towardY() < -0.3f : "the moon in its corner";
    }

    static void warmsAtSunsetAndPalesAtNight() {
        HouseLight noon = light(SunPosition.TYPICAL_DAY, 1, 0), sunset = light(SunPosition.setting(1), 1, 0), night = light(SunPosition.TYPICAL_NIGHT, 1, 0);
        assert noon.color() == HouseLight.WARM_WHITE : "a warm white by day";
        assert warmth(sunset.color()) > warmth(noon.color()) + 30 : "warmer at sunset: " + Integer.toHexString(sunset.color());
        assert night.color() == SkyLight.MOONLIGHT && night.strength() < noon.strength() : "pale moonlight, fainter";
        assert noon.strength() == SkyLight.DAY_STRENGTH && night.strength() == SkyLight.NIGHT_STRENGTH;
    }

    static void cloudsSoftenItAndLightningBrightensIt() {
        HouseLight clear = light(SunPosition.TYPICAL_DAY, 1, 0), overcast = light(SunPosition.TYPICAL_DAY, 0.2f, 0);
        assert overcast.strength() < 0.6f * clear.strength() : "fainter under clouds: " + overcast.strength();
        HouseLight flash = light(SunPosition.TYPICAL_NIGHT, 0.2f, 1);
        assert flash.strength() >= 0.9f && flash.color() == 0xFFFFFFFF : "bright at a flash";
    }

    static void itDimsByNightAndUnderCloudsAndTheSkyFillsTheShadow() {
        assert light(SunPosition.TYPICAL_DAY, 1, 0).exposure() == 1 : "full by a clear day";
        assert Math.abs(light(SunPosition.TYPICAL_NIGHT, 1, 0).exposure() - SkyLight.NIGHT_EXPOSURE) < 1e-6f : "dimmer by night";
        float overcastNight = light(SunPosition.TYPICAL_NIGHT, 0, 0).exposure();
        assert Math.abs(overcastNight - SkyLight.NIGHT_EXPOSURE * SkyLight.OVERCAST_EXPOSURE) < 1e-6f : "dimmer still under clouds: " + overcastNight;
        HouseLight flash = light(SunPosition.TYPICAL_NIGHT, 0, 1);
        assert flash.exposure() == 1 && flash.fill() == 0xFFFFFFFF : "a flash lights it fully";
        for (SunPosition sun : new SunPosition[] {SunPosition.TYPICAL_DAY, SunPosition.setting(1), SunPosition.TYPICAL_NIGHT}) {
            assert light(sun, 0.7f, 0).fill() == SkyGradient.at(sun, 0.7f).top() : "the shadow side takes the top of the sky";
        }
        assert SkyLight.NIGHT_EXPOSURE < SkyLight.OVERCAST_EXPOSURE && SkyLight.OVERCAST_EXPOSURE < 1;
    }

    /** On a landscape or portrait screen, a house in any place, even on the sun's disc, gets a light, at any hour. */
    static void everyScreenGivesALight() {
        float[][] screens = {{1600, 1000}, {800, 1280}, {1000, 1000}};
        SunPosition[] suns = {SunPosition.TYPICAL_DAY, SunPosition.setting(1), SunPosition.setting(-4), SunPosition.TYPICAL_NIGHT};
        for (float[] screen : screens) {
            ShowLayout layout = ShowLayout.of(screen[0], screen[1]);
            for (SunPosition sun : suns) {
                SkyGradient sky = SkyGradient.at(sun, 1);
                for (float sway = -1; sway <= 1; sway += 0.5f) SkyLight.at(sun, layout, layout.houseAt(sway), sky, 1, 0);
                SkyBodyPlace disc = layout.sunAt(sun);
                FigureFit near = FigureFit.within(disc.centerX() - 100, disc.centerY() - 100, disc.centerX() + 100, disc.centerY() + 100, 0);
                float drop = near.centerY() - disc.centerY();
                FigureFit onTheSun = FigureFit.within(disc.centerX() - 100, disc.centerY() - 100 - drop, disc.centerX() + 100, disc.centerY() + 100 - drop, 0);
                assert onTheSun.centerX() == disc.centerX() && Math.abs(onTheSun.centerY() - disc.centerY()) < 1e-3f;
                SkyLight.at(sun, layout, onTheSun, sky, 1, 0);
            }
        }
    }

    private static HouseLight light(SunPosition sun, float skyLight, float flash) {
        return SkyLight.at(sun, LAYOUT, LAYOUT.houseAt(0), SkyGradient.at(sun, skyLight), skyLight, flash);
    }

    /** Red minus blue: how warm a color is. */
    private static int warmth(int argb) { return ((argb >> 16) & 0xFF) - (argb & 0xFF); }
}
