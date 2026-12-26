// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

import io.github.thomasschulze.casita.animation.CarCrash.Driver;
import java.util.Arrays;

/** What a crash makes of a sports car, as an act says it. */
public final class CarCrashTest {
    public static void main(String[] args) {
        aCarIsPixelguysAndWholeUnlessTold();
        aCrashChangesNothingElseOfTheCar();
        theDummySitsAtTheWheelOrNobodyDoes();
        inTheAirItIsTurnedByTwelfthsOfATurn();
        hoppingOnItsWheelsItIsNotInTheAir();
        theGlassFliesFromTheCrashOn();
        thrownItLosesWhatTheWeatherLeftOnIt();
        refusesWhatCannotBe();
        System.out.println("CarCrashTest passed");
    }

    private static SportsCar car() { return SportsCar.of(0.5f, 40, 1, 0, true, true, false, TireSmoke.NONE); }

    static void aCarIsPixelguysAndWholeUnlessTold() {
        for (CarCrash crash : new CarCrash[] {SportsCar.NONE.crash(), car().crash(), Act.PIXELGUY_DRIVE_IN.choreography().sportsCarAt(2000).crash()}) {
            assert crash.driver() == Driver.PIXELGUY && crash.risen() == 1 && !crash.isOrange() && !crash.isWrecked() : crash;
            assert !crash.isInTheAir() && crash.lift() == 0 && crash.twelfths() == 0 && !crash.hasGlass() : crash;
        }
    }

    static void aCrashChangesNothingElseOfTheCar() {
        SportsCar car = car(), wreck = car.with(CarCrash.WRECK).withHair(Pixelguy.Hair.FLYING);
        assert wreck.showing() && wreck.x() == car.x() && wreck.pitch() == car.pitch() && wreck.shakenDown() == car.shakenDown() && wreck.rearSpins() && !wreck.frontSpins();
        assert wreck.crash() == CarCrash.WRECK && wreck.hair() == Pixelguy.Hair.FLYING : "nor does his hair change the crash: " + wreck;
        assert car.crash() == CarCrash.NONE : "the car it was made of stays";
    }

    static void theDummySitsAtTheWheelOrNobodyDoes() {
        CarCrash comes = CarCrash.NONE.withDummy(1), rises = CarCrash.WRECK.withDummy(0.4f);
        assert comes.driver() == Driver.DUMMY && comes.risen() == 1 && !comes.isWrecked();
        assert rises.driver() == Driver.DUMMY && rises.risen() == 0.4f && rises.isWrecked();
        assert CarCrash.WRECK.driver() == Driver.NOBODY && CarCrash.ORANGE.driver() == Driver.NOBODY && CarCrash.ORANGE.isOrange();
    }

    static void inTheAirItIsTurnedByTwelfthsOfATurn() {
        CarCrash tossed = CarCrash.WRECK.tossed(0.5f, 4);
        assert tossed.isInTheAir() && tossed.lift() == 0.5f && tossed.twelfths() == 4 && tossed.isWrecked();
        assert CarCrash.WRECK.tossed(0.5f, 12).twelfths() == 0 && CarCrash.WRECK.tossed(0, 12).isInTheAir() : "a full turn is none, but it still flies";
        assert CarCrash.WRECK.tossed(0.5f, -1).twelfths() == 11 : "clockwise";
    }

    static void hoppingOnItsWheelsItIsNotInTheAir() {
        CarCrash hops = CarCrash.WRECK.tossed(0.5f, 4).hopping(0.02f);
        assert !hops.isInTheAir() && hops.lift() == 0.02f && hops.twelfths() == 0 && hops.isWrecked();
    }

    static void theGlassFliesFromTheCrashOn() {
        CarCrash shattered = CarCrash.WRECK.shattered(-0.9f, 120);
        assert shattered.hasGlass() && shattered.glassX() == -0.9f && shattered.glassMillis() == 120;
        assert CarCrash.WRECK.shattered(-0.9f, 0).hasGlass() && !CarCrash.WRECK.shattered(-0.9f, -1).hasGlass() : "none before it";
        assert shattered.tossed(0.1f, 1).hasGlass() && shattered.withDummy(1).hasGlass() && shattered.hopping(0).hasGlass() : "whatever else happens to the car";
    }

    static void thrownItLosesWhatTheWeatherLeftOnIt() {
        for (CarCrash stands : new CarCrash[] {CarCrash.NONE, CarCrash.WRECK, CarCrash.ORANGE}) assert stands.carries() == 1 : "all of it on a car that stands: " + stands;
        assert CarCrash.WRECK.tossed(0.5f, 4).carries() == 0 && CarCrash.WRECK.tossed(0.5f, 4).hopping(0).carries() == 0 : "none in the air, nor as it comes down";
        CarCrash gathers = CarCrash.WRECK.carrying(0.3f);
        assert gathers.carries() == 0.3f && gathers.isWrecked() && CarCrash.WRECK.carries() == 1;
        assert gathers.hopping(0.1f).carries() == 0.3f && gathers.withDummy(1).carries() == 0.3f && gathers.shattered(0, 5).carries() == 0.3f : "whatever else happens to the car";
    }

    static void refusesWhatCannotBe() {
        for (Runnable bad : Arrays.<Runnable>asList(
                () -> CarCrash.NONE.tossed(0.1f, 1), () -> CarCrash.ORANGE.tossed(0.1f, 1), () -> CarCrash.NONE.hopping(0.1f),
                () -> CarCrash.WRECK.tossed(-0.1f, 1), () -> CarCrash.WRECK.tossed(Float.NaN, 1), () -> CarCrash.WRECK.hopping(Float.POSITIVE_INFINITY),
                () -> CarCrash.NONE.withDummy(1.1f), () -> CarCrash.NONE.withDummy(Float.NaN), () -> CarCrash.ORANGE.withDummy(1),
                () -> CarCrash.WRECK.shattered(Float.NaN, 0), () -> CarCrash.ORANGE.shattered(0, 0),
                () -> CarCrash.WRECK.carrying(-0.1f), () -> CarCrash.WRECK.carrying(1.1f), () -> CarCrash.WRECK.carrying(Float.NaN), () -> car().with(null))) {
            try {
                bad.run();
            } catch (IllegalArgumentException expected) {
                continue;
            }
            throw new AssertionError("refused");
        }
    }
}
