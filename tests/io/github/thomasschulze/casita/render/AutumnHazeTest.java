// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.SunPosition;
import io.github.thomasschulze.casita.animation.TimeOfYear;
import java.util.List;

public final class AutumnHazeTest {
    public static void main(String[] args) {
        itVeilsTheFootOfTheSkyInAutumn();
        itGoesWithTheSeasonAndTheClouds();
        System.out.println("AutumnHazeTest passed");
    }

    private static List<PlacedFills.Fill> haze(TimeOfYear year, float skyLight) {
        PlacedFills recorder = new PlacedFills();
        new AutumnHaze().draw(recorder, Screen.of(1280, 800), SkyGradient.at(SunPosition.TYPICAL_DAY, skyLight, false, year), year, skyLight);
        return recorder.fills;
    }

    static void itVeilsTheFootOfTheSkyInAutumn() {
        List<PlacedFills.Fill> fills = haze(WindTest.AUTUMN, 1);
        assert fills.size() == 1 : "one fill: " + fills.size();
        PlacedFills.Fill veil = fills.get(0);
        assert Math.abs(veil.top - 560) < 0.01 && veil.bottom >= 800 && veil.left <= 0 && veil.right >= 1280 : "the lowest three tenths of the screen";
        assert veil.from >>> 24 == 0 && Math.abs((veil.to >>> 24) - 127) <= 1 : "from nothing to half as dense at the bottom edge: " + Integer.toHexString(veil.from) + " " + Integer.toHexString(veil.to);
        assert SkyGradientTest.apart(veil.to | 0xFF000000, SkyGradient.at(SunPosition.TYPICAL_DAY, 1, false, WindTest.AUTUMN).colorAt(0.95f)) <= 3 : "in the low sky's color";
    }

    static void itGoesWithTheSeasonAndTheClouds() {
        for (TimeOfYear year : new TimeOfYear[] {WindTest.SPRING, WindTest.SUMMER, WindTest.WINTER, TimeOfYear.NONE}) assert haze(year, 1).isEmpty() : year;
        assert haze(WindTest.AUTUMN, 0).isEmpty() : "none under a closed sky";
        int full = haze(WindTest.AUTUMN, 1).get(0).to >>> 24;
        assert Math.abs((haze(WindTest.EARLY_AUTUMN, 1).get(0).to >>> 24) - full / 2f) < 3 && Math.abs((haze(WindTest.AUTUMN, 0.5f).get(0).to >>> 24) - full / 2f) < 3 : "half of it half way, and under half a sky";
    }
}
