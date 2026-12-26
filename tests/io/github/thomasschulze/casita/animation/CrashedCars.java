// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

import io.github.thomasschulze.casita.animation.Pixelguy.Hair;

/** The cars of the crash test in any state, at any place, for the tests of how they are drawn. */
public final class CrashedCars {
    private CrashedCars() {}

    /** The orange car at {@code x} house widths, its wheels spinning. */
    public static SportsCar orange(float x) { return SportsCar.of(x, 0, 0, 0, false, true, true, TireSmoke.NONE).with(CarCrash.ORANGE); }

    /** The yellow car, whole, with the dummy at the wheel. */
    public static SportsCar withDummy(float x) { return standing(x).with(CarCrash.NONE.withDummy(1)); }

    /** The yellow car, whole, with Pixelguy at the wheel. */
    public static SportsCar whole(float x) { return standing(x); }

    /** That one with both its wheels spinning, as the orange one's do. */
    public static SportsCar racing(float x) { return SportsCar.of(x, 0, 0, 0, false, true, true, TireSmoke.NONE); }

    /** The wreck on its wheels, nobody in it. */
    public static SportsCar wreck(float x) { return standing(x).with(CarCrash.WRECK); }

    /** The wreck on its wheels, the dummy's head risen so far into its window, his hair in this shape. */
    public static SportsCar wreckWithDummy(float x, float risen, Hair hair) { return standing(x).with(CarCrash.WRECK.withDummy(risen)).withHair(hair); }

    /** The wreck in the air. */
    public static SportsCar tossed(float x, float lift, int twelfths) { return standing(x).with(CarCrash.WRECK.tossed(lift, twelfths)); }

    /** That wreck hopping on its wheels. */
    public static SportsCar hopping(SportsCar wreck, float lift) { return wreck.with(wreck.crash().hopping(lift)); }

    /** That car with the glass that burst out of it {@code ms} ago, when it was at {@code x}. */
    public static SportsCar shattered(SportsCar car, float x, long ms) { return car.with(car.crash().shattered(x, ms)); }

    /** That car, its nose so many cells up. */
    public static SportsCar pitched(SportsCar car, float pitch) { return SportsCar.of(car.x(), 0, pitch, 0, false, false, false, TireSmoke.NONE).with(car.crash()); }

    private static SportsCar standing(float x) { return SportsCar.of(x, 0, 0, 0, false, false, false, TireSmoke.NONE); }
}
