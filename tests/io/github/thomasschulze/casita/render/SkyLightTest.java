// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import static io.github.thomasschulze.casita.render.SkyGradientTest.blue;
import static io.github.thomasschulze.casita.render.SkyGradientTest.channel;
import static io.github.thomasschulze.casita.render.SkyGradientTest.green;
import static io.github.thomasschulze.casita.render.SkyGradientTest.hue;
import static io.github.thomasschulze.casita.render.SkyGradientTest.red;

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
        theLowSunLaysAGoldenSheen();
        theSheenStaysGoldOverACoolColor();
        theAfterglowLaysAWarmerGold();
        theSheenComesAndGoesWithoutAJump();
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
        int low = light(SunPosition.setting(0), 1, 0).color();
        assert warmth(low) < warmth(noon.color()) + 50 : "but a pale orange, not the low sky's own: " + Integer.toHexString(low);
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

    /** The hour's sheen, laid from where the sun stands: from the lower right as it sets. */
    static void aLowSunLaysItsSheenFacingWhereItStands() {
        for (SunPosition sun : new SunPosition[] {SunPosition.TYPICAL_DAY, SunPosition.setting(15), SunPosition.setting(-12), SunPosition.TYPICAL_NIGHT}) {
            assert light(sun, 1, 0).sheen().strength() == 0 : "none at " + sun;
        }
        for (float[] screen : new float[][] {{1600, 1000}, {800, 1280}}) {
            ShowLayout layout = ShowLayout.of(screen[0], screen[1]);
            for (SunPosition sun : new SunPosition[] {SunPosition.setting(3), SunPosition.setting(0), SunPosition.rising(1)}) {
                HouseLight light = SkyLight.at(sun, layout, layout.houseAt(0), SkyGradient.at(sun, 1), 1, 0);
                assert light.sheen().strength() == HourLight.sheen(sun) && light.sheen().color() == HourLight.sheenColor(sun, SkyGradient.at(sun, 1)) : "the hour's sheen at " + sun;
                float[] toSun = SkyLight.toward(layout.sunAt(sun), layout.houseAt(0));
                assert light.towardX() * toSun[0] + light.towardY() * toSun[1] > 0.99f : "facing the sun at " + sun + " on " + screen[0] + "x" + screen[1];
            }
            HouseLight sunset = SkyLight.at(SunPosition.setting(0), layout, layout.houseAt(0), SkyGradient.at(SunPosition.setting(0), 1), 1, 0);
            assert sunset.towardX() > 0.3f && sunset.towardY() > 0 : "from the lower right: " + sunset.towardX() + ", " + sunset.towardY();
        }
    }

    /**
     * Through dusk the light turns from the sun to the moon without a jump, less than 7 degrees in each tenth of a degree
     * the sun sinks, about half a minute, so a slow turn over some 5 degrees of the sun even on a portrait screen, where
     * the sun sinks far below the house; while the sheen is strong it comes from the sun still.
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
                float[] toSun = SkyLight.toward(layout.sunAt(sun), house);
                if (light.sheen().strength() > 0.7f) assert light.towardX() * toSun[0] + light.towardY() * toSun[1] > 0.9f : "the sheen faces the sun at " + sun;
            }
        }
    }

    /** A few clouds leave most of it, dense clouds, rain and storms hardly any; a flash is white, not gold. */
    static void cloudsAndLightningTakeTheSheenAway() {
        SunPosition sun = SunPosition.setting(0);
        float clear = light(sun, 1, 0).sheen().strength(), partly = light(sun, 0.8f, 0).sheen().strength();
        assert partly > 0.5f * clear && partly < 0.85f * clear : "a few clouds: " + partly;
        assert light(sun, 0.35f, 0).sheen().strength() == 0 && light(sun, 0.2f, 0).sheen().strength() == 0 : "dense clouds, rain, a storm";
        assert light(sun, 1, 1).sheen().strength() == 0 && Math.abs(light(sun, 1, 0.5f).sheen().strength() - clear / 2) < 0.01f : "lightning";
    }

    /** None by day or by night; full at sunset, a little softer and rosier at sunrise, a pale honey gold, fading through dusk. */
    static void theLowSunLaysAGoldenSheen() {
        for (SunPosition sun : new SunPosition[] {SunPosition.TYPICAL_DAY, SunPosition.setting(15), SunPosition.rising(15), SunPosition.setting(-12), SunPosition.TYPICAL_NIGHT}) {
            assert light(sun, 1, 0).sheen().strength() == 0 : "no sheen at " + sun;
        }
        HouseLight sunset = light(SunPosition.setting(0), 1, 0), sunrise = light(SunPosition.rising(0), 1, 0);
        assert sunset.sheen().strength() > 0.95f && sunrise.sheen().strength() < sunset.sheen().strength() && sunrise.sheen().strength() > 0.7f : sunset.sheen().strength() + ", " + sunrise.sheen().strength();
        float dusk = light(SunPosition.setting(-6), 1, 0).sheen().strength(), late = light(SunPosition.setting(-10), 1, 0).sheen().strength();
        assert dusk > 0.5f && dusk < sunset.sheen().strength() && late < 0.3f && late > 0 : "fading through dusk: " + dusk + ", " + late;
        assert light(SunPosition.setting(10), 1, 0).sheen().strength() > 0.2f && light(SunPosition.setting(10), 1, 0).sheen().strength() < 0.7f : "growing from 15 degrees down";
        float evening = hue(sunset.sheen().color()), morning = hue(sunrise.sheen().color());
        assert evening > 30 && evening < 50 && Colors.luminance(sunset.sheen().color()) > 0.75f : "a light honey gold: " + Integer.toHexString(sunset.sheen().color());
        assert morning < evening : "rosier in the morning: " + Integer.toHexString(sunrise.sheen().color());
        float saturation = SkyGradientTest.saturation(sunset.sheen().color());
        assert saturation <= 0.42f : "a pale gold, not a saturated honey: " + saturation;
    }

    /**
     * The default blue, a navy and a green: cool colors the low sun's sheen turns gold at the point nearest the sun. A
     * violet is left out, as under the sheen it turns lilac, as it should.
     */
    private static final int[] GOLDEN_UNDER_THE_SHEEN = {CasitaStyle.DEFAULT_BODY_COLOR, 0xFF1F3A8A, 0xFF2E9E5B};

    /**
     * At sunset, the sheen at its full, the point nearest the sun on the default blue, a navy and a green is a warm
     * gold, not a khaki or a grey: red its strongest channel and blue its weakest, a hue of at most 55 degrees, and its
     * weakest channel at most 85 % of its strongest. A fainter sheen over a blue mixes toward the grey between the two.
     */
    static void theSheenStaysGoldOverACoolColor() {
        for (int body : GOLDEN_UNDER_THE_SHEEN) {
            int top = top(body, SunPosition.setting(0));
            assert red(top) >= green(top) && green(top) >= blue(top) : "warm: " + Integer.toHexString(top);
            float hue = hue(top), saturation = SkyGradientTest.saturation(top);
            assert hue <= 55 && saturation >= 0.15f : Integer.toHexString(top) + ": " + hue + " degrees, " + saturation;
        }
    }

    /**
     * Once the sun has set, the sheen's color is lifted ever less toward the warm white, so the afterglow keeps a warm
     * gold over a blue: at -4 degrees the point nearest the sun on the default blue, a navy and a green has its weakest
     * channel at most 75 % of its strongest, and at -6 degrees, the sheen fading, the default blue's at most 88 %. At
     * sunset, with the sun on the horizon, the sheen is still the pale gold.
     */
    static void theAfterglowLaysAWarmerGold() {
        for (int body : GOLDEN_UNDER_THE_SHEEN) {
            int top = top(body, SunPosition.setting(-4));
            assert red(top) >= blue(top) && SkyGradientTest.saturation(top) >= 0.25f : "warm at -4 degrees: " + Integer.toHexString(top);
        }
        int dusk = top(CasitaStyle.DEFAULT_BODY_COLOR, SunPosition.setting(-6));
        assert red(dusk) >= blue(dusk) && SkyGradientTest.saturation(dusk) >= 0.12f : "still warm at -6 degrees: " + Integer.toHexString(dusk);
        SkyGradient sunset = SkyGradient.at(SunPosition.setting(0), 1);
        assert HourLight.sheenColor(SunPosition.setting(0), sunset) == HourLight.sheenColor(SunPosition.setting(1), sunset) : "pale while the sun is up";
    }

    /** A tenth of a degree changes the sheen by at most 3 % of its full strength, and its color by at most 3 steps. */
    static void theSheenComesAndGoesWithoutAJump() {
        for (boolean rising : new boolean[] {true, false}) {
            HouseLight last = light(SunPosition.of(-25, rising), 1, 0);
            for (int tenth = -249; tenth <= 250; tenth++) {
                HouseLight next = light(SunPosition.of(tenth / 10f, rising), 1, 0);
                assert Math.abs(next.sheen().strength() - last.sheen().strength()) <= 0.03f : "at " + tenth / 10f;
                if (next.sheen().strength() > 0 && last.sheen().strength() > 0) {
                    for (int shift = 0; shift <= 16; shift += 8) assert Math.abs(channel(next.sheen().color(), shift) - channel(last.sheen().color(), shift)) <= 3 : "at " + tenth / 10f;
                }
                last = next;
            }
        }
    }

    private static HouseLight light(SunPosition sun, float skyLight, float flash) {
        return SkyLight.at(sun, LAYOUT, LAYOUT.houseAt(0), SkyGradient.at(sun, skyLight), skyLight, flash);
    }

    /** The color of the resting house at its point nearest the light, where a low sun's sheen falls. */
    private static int top(int body, SunPosition sun) {
        HouseLight light = light(sun, 1, 0);
        return ShadingTest.blend(LightTint.lit(body, light), light).argbs[0];
    }

    /** Red minus blue: how warm a color is. */
    static int warmth(int argb) { return ((argb >> 16) & 0xFF) - (argb & 0xFF); }
}
