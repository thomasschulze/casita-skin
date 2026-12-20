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
        aLowSunLaysItsSheenFacingWhereItStands();
        theLightTurnsToTheMoonOnlyAsTheSheenFades();
        cloudsAndLightningTakeTheSheenAway();
        System.out.println("SkyLightTest passed");
    }

    static void comesFromTheSunOrTheMoonOnTheRight() {
        HouseLight noon = light(SunPosition.TYPICAL_DAY, 1, 0);
        assert noon.towardX() > 0.5f && noon.towardY() < -0.3f : "from the top right: " + noon.towardX() + ", " + noon.towardY();
        HouseLight low = light(SunPosition.setting(1), 1, 0);
        assert low.towardX() > 0.8f && low.towardY() > 0 && low.towardY() < 0.6f : "a low sun lights it from the lower right: " + low.towardY();
        HouseLight night = light(SunPosition.TYPICAL_NIGHT, 1, 0);
        assert night.towardX() > 0.5f && night.towardY() < -0.3f : "the moon in its corner";
    }

    static void warmsAtSunsetAndPalesAtNight() {
        HouseLight noon = light(SunPosition.TYPICAL_DAY, 1, 0), sunset = light(SunPosition.setting(1), 1, 0), night = light(SunPosition.TYPICAL_NIGHT, 1, 0);
        assert noon.color() == HouseLight.WARM_WHITE : "a warm white by day";
        assert warmth(sunset.color()) > warmth(noon.color()) + 30 : "warmer at sunset: " + Integer.toHexString(sunset.color());
        assert night.color() == HourLight.MOONLIGHT && night.strength() < noon.strength() : "pale moonlight, fainter";
        assert noon.strength() == HourLight.DAY_STRENGTH && night.strength() == HourLight.NIGHT_STRENGTH;
    }

    static void cloudsSoftenItAndLightningBrightensIt() {
        HouseLight clear = light(SunPosition.TYPICAL_DAY, 1, 0), overcast = light(SunPosition.TYPICAL_DAY, 0.2f, 0);
        assert overcast.strength() < 0.6f * clear.strength() : "fainter under clouds: " + overcast.strength();
        HouseLight flash = light(SunPosition.TYPICAL_NIGHT, 0.2f, 1);
        assert flash.strength() >= 0.9f && flash.color() == 0xFFFFFFFF : "bright at a flash";
    }

    static void itDimsByNightAndUnderCloudsAndTheSkyFillsTheShadow() {
        assert light(SunPosition.TYPICAL_DAY, 1, 0).exposure() == 1 : "full by a clear day";
        assert Math.abs(light(SunPosition.TYPICAL_NIGHT, 1, 0).exposure() - HourLight.NIGHT_EXPOSURE) < 1e-6f : "dimmer by night";
        float overcastNight = light(SunPosition.TYPICAL_NIGHT, 0, 0).exposure();
        assert Math.abs(overcastNight - HourLight.NIGHT_EXPOSURE * SkyLight.OVERCAST_EXPOSURE) < 1e-6f : "dimmer still under clouds: " + overcastNight;
        HouseLight flash = light(SunPosition.TYPICAL_NIGHT, 0, 1);
        assert flash.exposure() == 1 && flash.fill() == 0xFFFFFFFF : "a flash lights it fully";
        for (SunPosition sun : new SunPosition[] {SunPosition.TYPICAL_DAY, SunPosition.setting(1), SunPosition.TYPICAL_NIGHT}) {
            assert light(sun, 0.7f, 0).fill() == SkyGradient.at(sun, 0.7f).top() : "the shadow side takes the top of the sky";
        }
        assert HourLight.NIGHT_EXPOSURE < SkyLight.OVERCAST_EXPOSURE && SkyLight.OVERCAST_EXPOSURE < 1;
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

    /** The same sheen as the voice skin's, by the hour, but laid from where the sun stands: from the lower right as it sets. */
    static void aLowSunLaysItsSheenFacingWhereItStands() {
        for (SunPosition sun : new SunPosition[] {SunPosition.TYPICAL_DAY, SunPosition.setting(15), SunPosition.setting(-12), SunPosition.TYPICAL_NIGHT}) {
            assert light(sun, 1, 0).sheen() == 0 : "none at " + sun;
        }
        for (float[] screen : new float[][] {{1600, 1000}, {800, 1280}}) {
            ShowLayout layout = ShowLayout.of(screen[0], screen[1]);
            for (SunPosition sun : new SunPosition[] {SunPosition.setting(3), SunPosition.setting(0), SunPosition.rising(1)}) {
                HouseLight light = SkyLight.at(sun, layout, layout.houseAt(0), SkyGradient.at(sun, 1), 1, 0);
                assert light.sheen() == HourLight.sheen(sun) && light.sheenColor() == HourLight.sheenColor(SkyGradient.at(sun, 1)) : "the hour's sheen at " + sun;
                float[] toSun = toward(layout.sunAt(sun), layout.houseAt(0));
                assert light.towardX() * toSun[0] + light.towardY() * toSun[1] > 0.99f : "facing the sun at " + sun + " on " + screen[0] + "x" + screen[1];
            }
            HouseLight sunset = SkyLight.at(SunPosition.setting(0), layout, layout.houseAt(0), SkyGradient.at(SunPosition.setting(0), 1), 1, 0);
            assert sunset.towardX() > 0.3f && sunset.towardY() > 0 : "from the lower right: " + sunset.towardX() + ", " + sunset.towardY();
        }
    }

    /**
     * Through dusk the light turns from the sun to the moon without a jump, less than 7 degrees in each tenth of a degree
     * the sun sinks, about half a minute, so a slow turn of some 20 minutes even on a portrait screen, where the sun sinks
     * far below the house; while the sheen is strong it comes from the sun still.
     */
    static void theLightTurnsToTheMoonOnlyAsTheSheenFades() {
        for (float[] screen : new float[][] {{1600, 1000}, {800, 1280}}) {
            ShowLayout layout = ShowLayout.of(screen[0], screen[1]);
            FigureFit house = layout.houseAt(0);
            double last = Double.NaN;
            for (int tenth = 60; tenth >= -150; tenth--) {
                SunPosition sun = SunPosition.setting(tenth / 10f);
                HouseLight light = SkyLight.at(sun, layout, house, SkyGradient.at(sun, 1), 1, 0);
                double angle = Math.toDegrees(Math.atan2(light.towardY(), light.towardX()));
                assert Double.isNaN(last) || Math.abs(angle - last) < 7 : "a step at " + sun + ": " + last + " to " + angle;
                last = angle;
                float[] toSun = toward(layout.sunAt(sun), house);
                if (light.sheen() > 0.7f) assert light.towardX() * toSun[0] + light.towardY() * toSun[1] > 0.9f : "the sheen faces the sun at " + sun;
            }
        }
    }

    /** A few clouds leave most of it, dense clouds, rain and storms hardly any; a flash is white, not gold. */
    static void cloudsAndLightningTakeTheSheenAway() {
        SunPosition sun = SunPosition.setting(0);
        float clear = light(sun, 1, 0).sheen(), partly = light(sun, 0.8f, 0).sheen();
        assert partly > 0.5f * clear && partly < 0.85f * clear : "a few clouds: " + partly;
        assert light(sun, 0.35f, 0).sheen() < 0.1f * clear && light(sun, 0.2f, 0).sheen() == 0 : "dense clouds, rain, a storm";
        assert light(sun, 1, 1).sheen() == 0 && Math.abs(light(sun, 1, 0.5f).sheen() - clear / 2) < 0.01f : "lightning";
    }

    /** The direction from the house's middle to the middle of {@code place}, a unit vector. */
    private static float[] toward(SkyBodyPlace place, FigureFit house) {
        float dx = place.centerX() - house.centerX(), dy = place.centerY() - house.centerY(), length = (float) Math.hypot(dx, dy);
        return new float[] {dx / length, dy / length};
    }

    private static HouseLight light(SunPosition sun, float skyLight, float flash) {
        return SkyLight.at(sun, LAYOUT, LAYOUT.houseAt(0), SkyGradient.at(sun, skyLight), skyLight, flash);
    }

    /** Red minus blue: how warm a color is. */
    static int warmth(int argb) { return ((argb >> 16) & 0xFF) - (argb & 0xFF); }
}
