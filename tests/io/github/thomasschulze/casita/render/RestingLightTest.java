// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.CrashedCars;
import io.github.thomasschulze.casita.animation.Parachute;
import io.github.thomasschulze.casita.animation.Pixelguy;
import io.github.thomasschulze.casita.animation.Pose;
import io.github.thomasschulze.casita.animation.ShowFrame;
import io.github.thomasschulze.casita.animation.SunPosition;
import io.github.thomasschulze.casita.animation.TimeOfYear;
import io.github.thomasschulze.casita.animation.Weather;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** The light on Pixelguy and what comes with him is kept while nothing changes it, and is never an old one. */
public final class RestingLightTest {
    private static final CasitaStyle SOFT = CasitaStyle.of(CasitaStyle.DEFAULT_BODY_COLOR).withSoftLight(true), FLAT = SOFT.withSoftLight(false);
    private static final ShowLayout WIDE = ShowLayout.of(1280, 800), TALL = ShowLayout.of(800, 1280);

    /** What the light follows from. */
    private static final class Moment {
        final String what;
        final CasitaStyle style;
        final SunPosition sun;
        final Weather weather;
        final TimeOfYear year;
        final ShowLayout layout;
        final float flash;

        Moment(String what, CasitaStyle style, SunPosition sun, Weather weather, TimeOfYear year, ShowLayout layout, float flash) {
            this.what = what;
            this.style = style;
            this.sun = sun;
            this.weather = weather;
            this.year = year;
            this.layout = layout;
            this.flash = flash;
        }

        PropLight in(RestingLight light, SteppedSky colors) {
            colors.update(sun, weather, year, layout, flash);
            return light.at(style, colors, layout, flash);
        }

        PixelguyTest.Cells drawnBy(ShowScene scene) {
            PixelguyTest.Cells cells = new PixelguyTest.Cells();
            Pixelguy guy = Pixelguy.of(0.7f, 0, true, Pixelguy.Move.STAND, 0);
            ShowFrame frame = new ShowFrame.Builder().pose(Pose.NEUTRAL).sun(sun).weather(weather).timeOfYear(year).lightning(flash, 1).pixelguy(guy)
                    .parachute(Parachute.of(0.7f, 0.2f, Parachute.State.OPEN, 0)).sportsCar(CrashedCars.withDummy(-0.4f)).otherCar(CrashedCars.orange(0.4f)).build();
            scene.draw(cells, frame, style, layout.screen().width, layout.screen().height);
            return cells;
        }
    }

    /** Each differs from the one before it in one thing. */
    private static List<Moment> moments() {
        SunPosition low = SunPosition.setting(3), lower = SunPosition.setting(1);
        TimeOfYear autumn = TimeOfYear.at(300);
        List<Moment> all = new ArrayList<>();
        all.add(new Moment("the first", SOFT, low, Weather.SUNNY, TimeOfYear.NONE, WIDE, 0));
        all.add(new Moment("the soft light goes off", FLAT, low, Weather.SUNNY, TimeOfYear.NONE, WIDE, 0));
        all.add(new Moment("the soft light goes on", SOFT, low, Weather.SUNNY, TimeOfYear.NONE, WIDE, 0));
        all.add(new Moment("the sun sinks", SOFT, lower, Weather.SUNNY, TimeOfYear.NONE, WIDE, 0));
        all.add(new Moment("a flash", SOFT, lower, Weather.SUNNY, TimeOfYear.NONE, WIDE, 0.5f));
        all.add(new Moment("the flash fades", SOFT, lower, Weather.SUNNY, TimeOfYear.NONE, WIDE, 0.49f));
        all.add(new Moment("the flash is over", SOFT, lower, Weather.SUNNY, TimeOfYear.NONE, WIDE, 0));
        all.add(new Moment("clouds", SOFT, lower, Weather.PARTLY_CLOUDY, TimeOfYear.NONE, WIDE, 0));
        all.add(new Moment("the autumn", SOFT, lower, Weather.PARTLY_CLOUDY, autumn, WIDE, 0));
        all.add(new Moment("the morning", SOFT, SunPosition.rising(1), Weather.PARTLY_CLOUDY, autumn, WIDE, 0));
        all.add(new Moment("the screen is turned", SOFT, SunPosition.rising(1), Weather.PARTLY_CLOUDY, autumn, TALL, 0));
        all.add(new Moment("the night", SOFT, SunPosition.TYPICAL_NIGHT, Weather.PARTLY_CLOUDY, autumn, TALL, 0));
        return all;
    }

    public static void main(String[] args) {
        itIsKeptWhileNothingChangesIt();
        whateverChangesItGivesTheNewLight();
        aSceneThatHasDrawnBeforeDrawsAsANewOne();
        System.out.println("RestingLightTest passed");
    }

    static void itIsKeptWhileNothingChangesIt() {
        for (Moment moment : moments()) {
            RestingLight light = new RestingLight();
            SteppedSky colors = new SteppedSky();
            assert moment.in(light, colors) == moment.in(light, colors) : "the very same light: " + moment.what;
        }
    }

    static void whateverChangesItGivesTheNewLight() {
        RestingLight light = new RestingLight();
        SteppedSky colors = new SteppedSky();
        String last = "";
        for (Moment moment : moments()) {
            String now = look(moment.in(light, colors));
            assert now.equals(look(moment.in(new RestingLight(), new SteppedSky()))) : "the light of that moment: " + moment.what;
            // The autumn colors the sky's lower part, which lights no prop.
            assert !now.equals(last) || moment.year != TimeOfYear.NONE : "another light: " + moment.what;
            last = now;
        }
    }

    /** What a light does to a few colors on both of its sides, and where it comes from. */
    private static String look(PropLight light) {
        StringBuilder look = new StringBuilder(light.towardX() + ", " + light.towardY());
        for (int color : new int[] {0xFFF6BE1E, 0xFFF58F3C, 0xFF6F8FB4, 0xFFE8ECF2}) {
            look.append(' ').append(light.lit(color)).append(' ').append(light.shaded(color, 0)).append(' ').append(light.across(color, 1));
        }
        return look.toString();
    }

    /** Pixelguy, his parachute and both cars take each new light at once, whatever was kept for the one before. */
    static void aSceneThatHasDrawnBeforeDrawsAsANewOne() {
        ShowScene scene = new ShowScene();
        for (Moment moment : moments()) {
            for (int time = 0; time < 2; time++) {
                PixelguyTest.Cells now = moment.drawnBy(scene), fresh = moment.drawnBy(new ShowScene());
                assert now.calls.equals(fresh.calls) && now.rects.size() == fresh.rects.size() && now.rects.size() > 2000 : moment.what + ", " + now.rects.size() + " and " + fresh.rects.size();
                for (int i = 0; i < now.rects.size(); i++) assert Arrays.equals(now.rects.get(i), fresh.rects.get(i)) : moment.what + ", fill " + i;
            }
        }
    }
}
