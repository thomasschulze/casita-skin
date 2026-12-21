// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/**
 * A spring that pulls one value to a target: it gathers speed and slows down again, and swings past the target if it is
 * damped less than critically. It keeps only the value's speed; the value itself is the caller's. Each step is the
 * spring's exact solution, so any frame rate ends up at the same place and no step can make it swing out of hand.
 */
final class Spring {
    private final float frequency, damping;
    private float velocity;

    /**
     * @param frequency how fast it pulls, in radians a second
     * @param damping 1 (critical) to come to rest without passing the target, less to swing past it
     */
    Spring(float frequency, float damping) {
        if (!(frequency > 0) || !(damping > 0) || damping > 1) throw new IllegalArgumentException("frequency " + frequency + ", damping " + damping);
        this.frequency = frequency;
        this.damping = damping;
    }

    /** Takes the value's speed away. */
    void stop() { velocity = 0; }

    /** Gives the value a push: that much more speed, for each second. */
    void push(float speed) { velocity += speed; }

    /**
     * {@code value}, or exactly 0 with its speed taken away once it is closer to 0 than {@code atRest} and too slow to get
     * further than that again.
     */
    float settled(float value, float atRest) {
        if (Math.abs(value) >= atRest || Math.abs(velocity) >= atRest * frequency) return value;
        velocity = 0;
        return 0;
    }

    /** How fast the value moves, for each second. */
    float speed() { return velocity; }

    /** Where the value is {@code dtSeconds} after {@code from}, pulled toward {@code to}. */
    float follow(float from, float to, float dtSeconds) {
        return damping == 1 ? followCritically(from, to, dtSeconds) : followSwinging(from, to, dtSeconds);
    }

    private float followCritically(float from, float to, float dtSeconds) {
        float away = from - to, push = velocity + frequency * away;
        float decay = (float) Math.exp(-frequency * dtSeconds);
        velocity = (velocity - frequency * push * dtSeconds) * decay;
        return to + (away + push * dtSeconds) * decay;
    }

    private float followSwinging(float from, float to, float dtSeconds) {
        double fading = damping * frequency, swinging = frequency * Math.sqrt(1 - damping * damping);
        double away = from - to, push = (velocity + fading * away) / swinging;
        double decay = Math.exp(-fading * dtSeconds), cos = Math.cos(swinging * dtSeconds), sin = Math.sin(swinging * dtSeconds);
        velocity = (float) (decay * ((swinging * push - fading * away) * cos - (fading * push + swinging * away) * sin));
        return (float) (to + decay * (away * cos + push * sin));
    }
}
