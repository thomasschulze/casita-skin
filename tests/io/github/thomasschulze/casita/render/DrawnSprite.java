// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Act;
import io.github.thomasschulze.casita.animation.ActStage;
import io.github.thomasschulze.casita.animation.ShowFrame;
import io.github.thomasschulze.casita.animation.SportsCar;
import io.github.thomasschulze.casita.animation.SunPosition;
import io.github.thomasschulze.casita.animation.Weather;
import java.util.Random;
import java.util.function.Supplier;

/** The pixel sprites as every act shows them, with what a weather leaves on them. */
final class DrawnSprite {
    private DrawnSprite() {}

    interface Check { void check(ShowFrame frame, SpriteSurface sprite, Marks marks, String at); }

    /**
     * Hands over what the {@code traces}, new ones for each act, draw in {@code weather} on the sprite of {@code kind}, in
     * every act that shows it, every {@code stepMs} milliseconds; Pixelguy only where no parachute shelters him.
     */
    static void inEveryAct(Weather weather, SpriteSurface.Kind kind, int stepMs, Supplier<WeatherTraces> traces, Check check) {
        for (Act act : Act.values()) {
            PixelguyRenderer guy = new PixelguyRenderer();
            SportsCarRenderer car = new SportsCarRenderer(kind);
            ParachuteRenderer parachute = new ParachuteRenderer();
            WeatherTraces left = traces.get();
            PropLight light = PropLight.of(ShowSceneTest.STYLE, HouseLight.TOP_RIGHT);
            for (ShowFrame shown : new ActStage(act, new Random(3), stepMs).actFrames()) {
                ShowFrame frame = new ShowFrame.Builder().weather(weather).sun(SunPosition.TYPICAL_DAY).seconds(shown.seconds()).pose(shown.pose())
                        .pixelguy(shown.pixelguy()).parachute(shown.parachute()).sportsCar(shown.sportsCar()).otherCar(shown.otherCar()).build();
                CasitaRendererTest.Recorder off = new CasitaRendererTest.Recorder();
                SpriteSurface sprite;
                if (kind == SpriteSurface.Kind.PIXELGUY) {
                    if (!frame.pixelguy().showing() || frame.parachute().sheltering()) continue;
                    guy.draw(off, frame.pixelguy(), frame.pose(), DrawnHouse.FIT, light);
                    sprite = guy.surface();
                } else if (kind.isCar()) {
                    SportsCar drives = kind == SpriteSurface.Kind.SPORTS_CAR ? frame.sportsCar() : frame.otherCar();
                    if (!drives.showing()) continue;
                    car.draw(off, drives, DrawnHouse.FIT, light, Edges.NONE);
                    sprite = car.surface();
                } else {
                    if (!frame.parachute().showing()) continue;
                    parachute.draw(off, frame.parachute(), DrawnHouse.FIT, light);
                    sprite = parachute.surface();
                }
                if (!sprite.showing() || !left.prepare(frame, sky(frame))) continue;
                Marks marks = new Marks(1280, 800);
                left.onSprite(marks, frame, sprite);
                assert marks.cost.calls <= 2 : marks.cost.calls + " calls";
                check.check(frame, sprite, marks, act + " at " + frame.seconds());
            }
        }
    }

    /** The sky of {@code frame} on a screen of 1280 by 800. */
    static SteppedSky sky(ShowFrame frame) {
        SteppedSky sky = new SteppedSky();
        sky.update(frame.sun(), frame.weather(), frame.timeOfYear(), ShowLayout.of(1280, 800), 0);
        return sky;
    }
}
