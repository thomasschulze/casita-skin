// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.SunPosition;
import io.github.thomasschulze.casita.animation.TimeOfYear;
import io.github.thomasschulze.casita.animation.Weather;

public final class SteppedSkyTest {
    private static final ShowLayout LANDSCAPE = ShowLayout.of(1280, 800);

    public static void main(String[] args) {
        theSunCountsInTwentiethsOfADegree();
        theColorsAreKeptWhileTheStepStays();
        anotherStepCourseOrWeatherGivesNewColors();
        theCloudLightAlsoFollowsTheLayoutAndTheFlashInItsSteps();
        System.out.println("SteppedSkyTest passed");
    }

    /** The step's sun stands at the nearest twentieth of a degree, keeps its course and its noon. */
    static void theSunCountsInTwentiethsOfADegree() {
        assert SunStep.of(SunPosition.setting(2.024f)) == 40 && SunStep.of(SunPosition.setting(2.026f)) == 41 : "a twentieth of a degree";
        assert SunStep.of(SunPosition.rising(-0.01f)) == 0 && SunStep.of(SunPosition.TYPICAL_NIGHT) == -600;
        SunPosition winter = SunPosition.rising(3.013f).withNoonElevation(14);
        assert SunStep.sun(SunStep.of(winter), winter).equals(SunPosition.rising(3).withNoonElevation(14)) : SunStep.sun(SunStep.of(winter), winter);
        assert SunStep.sun(1800, SunPosition.setting(89.99f)).equals(SunPosition.setting(90)) : "the step at the zenith is still a sun";
        SunPosition step = SunPosition.setting(2);
        assert SunStep.holds(step, SunPosition.setting(2.02f)) && SunStep.holds(step, SunPosition.setting(1.98f)) : "within the step";
        assert !SunStep.holds(step, SunPosition.setting(2.03f)) && !SunStep.holds(step, SunPosition.rising(2)) && !SunStep.holds(null, step)
                : "another step, the other course, or none yet";
        assert !SunStep.holds(step, SunPosition.setting(2).withNoonElevation(15)) && SunStep.holds(step.withNoonElevation(15), SunPosition.setting(2.01f).withNoonElevation(15))
                : "a day with another noon, whose sun stands elsewhere";
        assert SunStep.follow(step, SunPosition.setting(2.02f)) == step : "the very same sun within the step";
        assert SunStep.follow(step, SunPosition.setting(2.04f)).equals(SunPosition.setting(2.05f)) && SunStep.follow(null, SunPosition.setting(2.01f)).equals(step) : "else the sun of the new step";
    }

    /** A sun a hundredth of a degree on makes nothing new: the look, the sky and the cloud light are the same objects. */
    static void theColorsAreKeptWhileTheStepStays() {
        SteppedSky colors = new SteppedSky();
        colors.update(SunPosition.setting(2.01f), Weather.PARTLY_CLOUDY, TimeOfYear.NONE, LANDSCAPE, 0);
        WeatherLook look = colors.look();
        SkyGradient sky = colors.sky();
        CloudLight light = colors.cloudLight();
        assert colors.sun().equals(SunPosition.setting(2)) : "lit by the step's sun: " + colors.sun();
        colors.update(SunPosition.setting(2.02f), Weather.PARTLY_CLOUDY, TimeOfYear.NONE, LANDSCAPE, 0);
        assert colors.look() == look && colors.sky() == sky && colors.cloudLight() == light : "kept within the step";
        assert sameSky(sky, SkyGradient.at(SunPosition.setting(2), look.skyLight)) : "the step's sky";
    }

    /** The next step, the other course or another weather each work the colors out anew. */
    static void anotherStepCourseOrWeatherGivesNewColors() {
        SteppedSky colors = new SteppedSky();
        colors.update(SunPosition.setting(2.01f), Weather.SUNNY, TimeOfYear.NONE, LANDSCAPE, 0);
        SkyGradient first = colors.sky();
        colors.update(SunPosition.setting(2.03f), Weather.SUNNY, TimeOfYear.NONE, LANDSCAPE, 0);
        assert colors.sky() != first && colors.sun().equals(SunPosition.setting(2.05f)) : "the next step";
        SkyGradient next = colors.sky();
        colors.update(SunPosition.rising(2.03f), Weather.SUNNY, TimeOfYear.NONE, LANDSCAPE, 0);
        assert colors.sky() != next && colors.sun().isRising() : "the morning's";
        SkyGradient morning = colors.sky();
        colors.update(SunPosition.rising(2.03f), Weather.CLOUDY, TimeOfYear.NONE, LANDSCAPE, 0);
        assert colors.sky() != morning && colors.look().skyLight < 1 : "an overcast one";
        CloudLight cloudy = colors.cloudLight();
        colors.update(SunPosition.rising(2.03f).withNoonElevation(15), Weather.CLOUDY, TimeOfYear.NONE, LANDSCAPE, 0);
        assert colors.cloudLight() != cloudy && colors.sun().noonElevation().isPresent() : "a noon that becomes known";
        SkyGradient noSeason = colors.sky();
        colors.update(SunPosition.rising(2.03f).withNoonElevation(15), Weather.CLOUDY, TimeOfYear.at(300), LANDSCAPE, 0);
        SkyGradient autumn = colors.sky();
        assert autumn != noSeason : "another time of year";
        colors.update(SunPosition.rising(2.03f).withNoonElevation(15), Weather.CLOUDY, TimeOfYear.at(301), LANDSCAPE, 0);
        assert colors.sky() == autumn : "a day on in the full season, the same sky";
    }

    /** The light on the clouds is worked out anew for another screen and for each step of a flash, the sky not. */
    static void theCloudLightAlsoFollowsTheLayoutAndTheFlashInItsSteps() {
        SteppedSky colors = new SteppedSky();
        colors.update(SunPosition.setting(-3), Weather.STORM, TimeOfYear.NONE, LANDSCAPE, 0);
        SkyGradient sky = colors.sky();
        CloudLight calm = colors.cloudLight();
        ShowLayout tall = ShowLayout.of(800, 1280);
        colors.update(SunPosition.setting(-3), Weather.STORM, TimeOfYear.NONE, tall, 0);
        assert colors.cloudLight() != calm && colors.sky() == sky : "a new screen, the same sky";
        CloudLight portrait = colors.cloudLight();
        colors.update(SunPosition.setting(-3), Weather.STORM, TimeOfYear.NONE, tall, 0.5f);
        assert colors.cloudLight() != portrait && colors.sky() == sky : "a flash lights the clouds";
        CloudLight flash = colors.cloudLight();
        colors.update(SunPosition.setting(-3), Weather.STORM, TimeOfYear.NONE, tall, 0.51f);
        assert colors.cloudLight() == flash : "within one step of the flash nothing changes";
    }

    private static boolean sameSky(SkyGradient a, SkyGradient b) {
        for (float share = 0; share <= 1; share += 0.125f) if (a.colorAt(share) != b.colorAt(share)) return false;
        return true;
    }
}
