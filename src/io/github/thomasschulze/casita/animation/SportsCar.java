// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

import io.github.thomasschulze.casita.animation.Pixelguy.Face;
import io.github.thomasschulze.casita.animation.Pixelguy.Hair;

/**
 * A sports car in front of the house, Pixelguy's with him at the wheel or, in the crash test, also the orange one, in which
 * nobody is seen: where it is, how far its nose is up, how far he has turned to us and the look of his face and hair, whether
 * it shakes, which wheels spin, the smoke of its burnout and what a {@link CarCrash} makes of it. Like him on foot it belongs to the scene, not to the house. Immutable.
 */
public final class SportsCar {
    /** No car at all. */
    public static final SportsCar NONE = new SportsCar(false, 0, 0, 0, 0, false, false, false, TireSmoke.NONE, Face.NEUTRAL, Hair.STILL, CarCrash.NONE);
    /** How many cells its nose rises or dives at most, the tail going the other way: PITCH in tools/pixelguy/sports_car.py. */
    public static final int MOST_PITCH = 2;
    /** How long each frame of what flickers shows: the shaking body and the spinning wheels. */
    private static final long FLICKER_MS = 40;

    private final boolean showing;
    private final float x;
    private final long flicker;
    private final float pitch, turnedToUs;
    private final boolean shaking, rearSpins, frontSpins;
    private final TireSmoke smoke;
    private final Face face;
    private final Hair hair;
    private final CarCrash crash;

    private SportsCar(boolean showing, float x, long flicker, float pitch, float turnedToUs, boolean shaking, boolean rearSpins, boolean frontSpins,
            TireSmoke smoke, Face face, Hair hair, CarCrash crash) {
        this.showing = showing;
        this.x = x;
        this.flicker = flicker;
        this.pitch = pitch;
        this.turnedToUs = turnedToUs;
        this.shaking = shaking;
        this.rearSpins = rearSpins;
        this.frontSpins = frontSpins;
        this.smoke = smoke;
        this.face = face;
        this.hair = hair;
        this.crash = crash;
    }

    /**
     * The car with its middle {@code x} house widths from the house's resting middle, positive right, which drifts slowly
     * with the house's sway, {@code ms} into its act. His face is neutral and his hair still.
     *
     * @param pitch how many cells the nose is up, or, negative, down
     * @param turnedToUs how far he has turned his head from the road to us, 0 to 1
     * @param shaking whether the running engine shakes the body
     * @param rearSpins whether the rear wheels spin too fast to see their holes; else they roll as far as the car goes
     * @param frontSpins the same of the front wheels
     */
    static SportsCar of(float x, long ms, float pitch, float turnedToUs, boolean shaking, boolean rearSpins, boolean frontSpins, TireSmoke smoke) {
        if (!Float.isFinite(x) || ms < 0) throw new IllegalArgumentException("the car is somewhere, some time: " + x + ", " + ms);
        if (!(Math.abs(pitch) <= MOST_PITCH)) throw new IllegalArgumentException("a pitch is up to " + MOST_PITCH + " cells: " + pitch);
        if (!(turnedToUs >= 0 && turnedToUs <= 1)) throw new IllegalArgumentException("he turns from 0 to 1: " + turnedToUs);
        if (smoke == null) throw new IllegalArgumentException("smoke is required; use TireSmoke.NONE for none");
        return new SportsCar(true, x, ms / FLICKER_MS, pitch, turnedToUs, shaking, rearSpins, frontSpins, smoke, Face.NEUTRAL, Hair.STILL, CarCrash.NONE);
    }

    /** The car with him showing this expression, his hair in this shape. */
    SportsCar looking(Face face, Hair hair) {
        if (face == null || hair == null) throw new IllegalArgumentException("Pixelguy always has a face and hair: " + face + ", " + hair);
        return new SportsCar(showing, x, flicker, pitch, turnedToUs, shaking, rearSpins, frontSpins, smoke, face, hair, crash);
    }

    /** The car with this made of it. */
    SportsCar with(CarCrash crash) {
        if (crash == null) throw new IllegalArgumentException("crash is required; use CarCrash.NONE for none");
        return new SportsCar(showing, x, flicker, pitch, turnedToUs, shaking, rearSpins, frontSpins, smoke, face, hair, crash);
    }

    /** The car with his hair in this shape, if there is a car. */
    SportsCar withHair(Hair hair) { return showing ? looking(face, hair) : this; }

    /** Whether there is a car to draw. */
    public boolean showing() { return showing; }
    /** Where its middle is, in house widths from the house's resting middle, positive right. */
    public float x() { return x; }
    /** How many cells its nose is up, down if negative. */
    public float pitch() { return pitch; }
    /** How far he has turned his head to us, 0 to 1. */
    public float turnedToUs() { return turnedToUs; }
    /** The expression on his face. */
    public Face face() { return face; }
    /** The shape of his hair. */
    public Hair hair() { return hair; }
    /** Whether the shaking has the body down in this frame. */
    public boolean shakenDown() { return shaking && flicker % 2 == 1; }
    public boolean rearSpins() { return rearSpins; }
    public boolean frontSpins() { return frontSpins; }
    /** The number of the frame a spinning wheel shows, counted on and on. */
    public long spin() { return flicker; }
    /** The smoke of its burnout, or {@link TireSmoke#NONE}. */
    public TireSmoke smoke() { return smoke; }
    /** What the crash test asks of it, or {@link CarCrash#NONE}. */
    public CarCrash crash() { return crash; }

    @Override public String toString() { return showing ? "SportsCar(" + x + ", nose up " + pitch + ", " + smoke + (crash == CarCrash.NONE ? "" : ", " + crash) + ")" : "SportsCar.NONE"; }
}
