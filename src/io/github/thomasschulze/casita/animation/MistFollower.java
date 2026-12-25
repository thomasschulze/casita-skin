// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/**
 * Carries from frame to frame how much mist and dew the fog has left: it comes within {@link #COMES} seconds of fog and is
 * gone within {@link #GOES} after it. Not thread safe.
 */
final class MistFollower {
    /** How many seconds it takes until all is misted, and until all is clear again. */
    static final float COMES = 8, GOES = 12;

    private float mist = -1;

    /** The mist {@code step} seconds after the last frame, {@code seconds} into the show, 0 to 1; as the show starts, all that {@code weather} leaves. */
    float follow(Weather weather, float seconds, float step) {
        if (mist < 0 || seconds == 0 && step == 0) mist = settled(weather);
        else mist = weather == Weather.FOG ? Math.min(1, mist + Math.max(0, step) / COMES) : Math.max(0, mist - Math.max(0, step) / GOES);
        return mist;
    }

    /** What {@code weather} leaves in the end. */
    static float settled(Weather weather) { return weather == Weather.FOG ? 1 : 0; }
}
