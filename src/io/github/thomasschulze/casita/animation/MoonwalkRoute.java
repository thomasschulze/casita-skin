// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Where a moonwalk goes: glides backwards, the house facing one way (see {@link MoonwalkStep}), and spins about its
 * upright axis that turn it to face the other way, one after another from the resting place, facing right first. It
 * carries the house along on its legs, as strongly as asked, so a dance can fade it in and out. Lengths are in house
 * widths, time in beats of {@link DanceBeat}. Immutable; build one with {@link #facingRight}.
 */
final class MoonwalkRoute {
    /** How far the house leans into the way it faces while it glides, in degrees. */
    static final float LEAN = 4;
    /** How far the house dips as its heels swap, in house widths. */
    static final float DIP = 0.012f;
    /** How far both heels come up as it spins on its toes. */
    static final float SPIN_HEEL_LIFT = 0.8f;
    /** How large the house draws itself on its legs, so that it has room above for its roof. */
    static final float SIZE_ON_LEGS = 0.88f;
    /** How far the eyes look the way it faces, -1 to 1: ahead, while it glides back. */
    static final float LOOK = 0.7f;

    private final MoonwalkStep step;
    private final List<Passage> passages;
    private final float beats;

    private MoonwalkRoute(MoonwalkStep step, List<Passage> passages) {
        this.step = step;
        this.passages = Collections.unmodifiableList(new ArrayList<>(passages));
        Passage last = passages.get(passages.size() - 1);
        this.beats = last.fromBeat + last.beats;
    }

    /** Starts a route from the resting place, facing right, that glides back {@code stepLength} house widths a beat. */
    static Builder facingRight(float stepLength) { return new Builder(new MoonwalkStep(stepLength)); }

    /** How many beats the whole route takes. */
    float beats() { return beats; }

    /**
     * Carries the house {@code beats} into the route, as strongly as {@code strength}, on top of the pose: up on its
     * legs, along the route, leaning and looking the way it faces and narrowing as it spins. Before the route it
     * stands at the start, after it at the end; at a strength of 0 it leaves the pose as it is.
     */
    void carry(float beats, float strength, Pose.Builder pose) {
        if (!(strength > 0)) return;
        Passage passage = passageAt(beats);
        float into = Math.max(0, Math.min(passage.beats, beats - passage.fromBeat));
        float x, facing, width = 1, dip = 0;
        float[] shift = new float[2], heel = new float[2];
        if (passage.spins) {
            float progress = into / passage.beats;
            double turn = 2 * Math.PI * Easing.smooth(progress);
            x = passage.fromX;
            width = SpinTurn.widthAt(turn);
            // Its shoes swing round with it, from the one way through the front to the other.
            facing = passage.facing * (float) Math.cos(turn / 2);
            heel[0] = heel[1] = SPIN_HEEL_LIFT * Easing.bump(progress);
        } else {
            x = passage.fromX + step.glided(into, passage.facing);
            facing = passage.facing;
            dip = step.dip(into);
            for (int i = 0; i < 2; i++) {
                shift[i] = step.footShift(side(i), into, passage.beats, facing);
                heel[i] = step.heelLift(side(i), into, passage.beats, facing);
            }
        }
        pose.tilt(pose.tilt() + LEAN * strength * facing * Math.abs(width));
        pose.offset(pose.offsetX() + strength * x, pose.offsetY() - strength * (Legs.STANDING_HEIGHT - DIP * dip));
        pose.stretch(Easing.mix(1, SIZE_ON_LEGS * width, strength), Easing.mix(1, SIZE_ON_LEGS, strength));
        pose.look(Easing.mix(pose.lookX(), LOOK * facing, strength), pose.lookY());
        float hips = Legs.HIP_X * pose.scaleX();
        pose.legs(Legs.of(strength, facing,
                Foot.at(pose.offsetX() - hips + strength * shift[0], strength * heel[0]),
                Foot.at(pose.offsetX() + hips + strength * shift[1], strength * heel[1])));
    }

    /** How far into a spin the house is {@code beats} into the route: 0 while it glides, up to 1 halfway round. */
    float spinning(float beats) {
        Passage passage = passageAt(beats);
        return passage.spins ? Easing.bump((beats - passage.fromBeat) / passage.beats) : 0;
    }

    private Passage passageAt(float beats) {
        for (Passage passage : passages) if (beats < passage.fromBeat + passage.beats) return passage;
        return passages.get(passages.size() - 1);
    }

    /** The foot on the left (-1) for index 0, on the right (1) for index 1. */
    private static int side(int index) { return index == 0 ? -1 : 1; }

    /** One glide or spin of the route, where it starts and which way the house faces as it starts. */
    private static final class Passage {
        final boolean spins;
        final float fromBeat, beats, fromX, facing;

        Passage(boolean spins, float fromBeat, float beats, float fromX, float facing) {
            if (!(beats > 0)) throw new IllegalArgumentException("a glide or spin needs beats, got " + beats);
            this.spins = spins;
            this.fromBeat = fromBeat;
            this.beats = beats;
            this.fromX = fromX;
            this.facing = facing;
        }
    }

    /** Lays out a route, glide by glide and spin by spin. */
    static final class Builder {
        private final MoonwalkStep step;
        private final List<Passage> passages = new ArrayList<>();
        private float beat, x, facing = 1;

        private Builder(MoonwalkStep step) { this.step = step; }

        /** Glides backwards for {@code beats}, one step a beat, facing the way it faces now. */
        Builder glide(float beats) {
            passages.add(new Passage(false, beat, beats, x, facing));
            beat += beats;
            x += step.glided(beats, facing);
            return this;
        }

        /** Spins once round on its toes for {@code beats}, ending up facing the other way. */
        Builder spin(float beats) {
            passages.add(new Passage(true, beat, beats, x, facing));
            beat += beats;
            facing = -facing;
            return this;
        }

        MoonwalkRoute build() {
            if (passages.isEmpty()) throw new IllegalStateException("a route needs at least one glide or spin");
            return new MoonwalkRoute(step, passages);
        }
    }
}
