// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Where a moonwalk goes, passage by passage from the resting place, facing right first: glides backwards, the house
 * facing one way (see {@link MoonwalkStep}), spins about its upright axis that turn it to face the other way, holds
 * and a toe stand. It carries the house along on its legs, as strongly as asked, so a dance can fade it in and out.
 * Lengths are in house widths, time in beats of {@link DanceBeat}. Immutable; build one with {@link #facingRight}.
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
    /** How long a toe stand takes to rise onto the tips of the shoes, and to come down again, in beats. */
    static final float TOE_STAND_UP_BEATS = 0.4f, TOE_STAND_DOWN_BEATS = 0.5f;

    private final List<Passage> passages;
    private final float beats;

    private MoonwalkRoute(List<Passage> passages) {
        this.passages = Collections.unmodifiableList(new ArrayList<>(passages));
        Passage last = passages.get(passages.size() - 1);
        this.beats = last.fromBeat + last.beats;
    }

    /** Starts a route from the resting place, facing right. */
    static Builder facingRight() { return new Builder(); }

    /** How many beats the whole route takes. */
    float beats() { return beats; }

    /**
     * Carries the house {@code intoBeats} into the route, as strongly as {@code strength}, on top of the pose: up on its
     * legs, along the route, leaning and looking the way it faces, turning about its upright axis as it spins and
     * rising in a toe stand. Before the route it stands at the start, after it at the end; at a strength of 0 it leaves
     * the pose as it is.
     */
    void carry(float intoBeats, float strength, Pose.Builder pose) {
        if (!(strength > 0)) return;
        Passage passage = passageAt(intoBeats);
        Placement at = passage.placeAt(Math.max(0, Math.min(passage.beats, intoBeats - passage.fromBeat)));
        pose.tilt(pose.tilt() + LEAN * strength * at.facing * Math.abs(FlatTurn.width(at.turn)));
        pose.offset(pose.offsetX() + strength * at.x, pose.offsetY() - (Legs.liftAt(strength) - strength * DIP * at.dip));
        pose.turn(pose.turn() + SpinTurn.faded(at.turn, strength));
        pose.stretch(Easing.mix(1, SIZE_ON_LEGS, strength), Easing.mix(1, SIZE_ON_LEGS, strength));
        pose.look(Easing.mix(pose.lookX(), LOOK * at.facing, strength), pose.lookY());
        // The feet go under the hips where the house now stands, as wide as it is drawn, turn and stretch included.
        float middle = pose.offsetX(), width = pose.flatWidth();
        pose.legs(Legs.of(strength, at.facing,
                onFloor(at.left, -1, strength, middle, width), onFloor(at.right, 1, strength, middle, width)));
        // Its ankles lift it as it rises onto its toes, the feet staying on the floor.
        if (at.rise > 0) pose.offset(pose.offsetX(), pose.offsetY() - strength * at.rise);
    }

    /**
     * How far the house is into a flourish {@code intoBeats} into the route, 0 to 1: the middle of a spin or the height of a
     * toe stand. 0 while it glides or holds, so a dance can show its flourish face.
     */
    float flourish(float intoBeats) {
        Passage passage = passageAt(intoBeats);
        return passage.flourish(intoBeats - passage.fromBeat);
    }

    private Passage passageAt(float intoBeats) {
        for (Passage passage : passages) if (intoBeats < passage.fromBeat + passage.beats) return passage;
        return passages.get(passages.size() - 1);
    }

    /**
     * The foot on {@code side} where its {@code stride} puts it, on the floor of the scene under a house standing with
     * its floor's middle at {@code middle} and drawn {@code width} wide ({@link Pose#flatWidth()}): the one place a
     * step's foot becomes a {@link Foot}. Under the hip without its lean ({@link Legs#hipX}); motion laid on afterwards
     * moves the hips, not the planted feet.
     */
    private static Foot onFloor(Stride stride, int side, float strength, float middle, float width) {
        return Foot.of(middle + Legs.hipX(side, width) + strength * stride.fromHip, strength * stride.heelLift);
    }

    /**
     * Where a passage puts the house at one moment: how far sideways, which way it faces, -1 to 1, how far it has
     * turned about its upright axis as it spins, in degrees, how far it dips and rises, and where each foot steps from
     * its hip.
     */
    private static final class Placement {
        final float x, facing, turn, dip, rise;
        final Stride left, right;

        Placement(float x, float facing, float turn, float dip, float rise, Stride left, Stride right) {
            this.x = x;
            this.facing = facing;
            this.turn = turn;
            this.dip = dip;
            this.rise = rise;
            this.left = left;
            this.right = right;
        }

        /**
         * Standing still at {@code x}, facing {@code facing}, turned {@code turn} degrees, feet under the hips with
         * heels {@code heelLift} up.
         */
        static Placement standing(float x, float facing, float turn, float heelLift, float rise) {
            Stride stride = Stride.underHip(heelLift);
            return new Placement(x, facing, turn, 0, rise, stride, stride);
        }
    }

    /** One part of the route: where it starts, how long it lasts, where the house stands and which way it faces as it starts. */
    private abstract static class Passage {
        final float fromBeat, beats, fromX, facing;

        Passage(float fromBeat, float beats, float fromX, float facing) {
            if (!(beats > 0)) throw new IllegalArgumentException("a passage needs beats, got " + beats);
            this.fromBeat = fromBeat;
            this.beats = beats;
            this.fromX = fromX;
            this.facing = facing;
        }

        /** Where the house is {@code intoBeats} into the passage, 0 to {@link #beats}. */
        abstract Placement placeAt(float intoBeats);

        /** How far into a flourish the house is {@code intoBeats} into the passage, 0 to 1; none unless the passage says so. */
        float flourish(float intoBeats) { return 0; }

        /** Where the house stands at the end of the passage. */
        float toX() { return fromX; }

        /** Which way it faces at the end of the passage. */
        float toFacing() { return facing; }
    }

    /** Glides backwards, a step a beat, facing the same way all along. */
    private static final class Glide extends Passage {
        private final MoonwalkStep step;

        Glide(float fromBeat, float beats, float fromX, float facing) {
            super(fromBeat, beats, fromX, facing);
            step = new MoonwalkStep(beats, facing);
        }

        @Override Placement placeAt(float intoBeats) {
            return new Placement(fromX + step.glidedAt(intoBeats), facing, 0, step.dipAt(intoBeats), 0,
                    step.strideAt(-1, intoBeats), step.strideAt(1, intoBeats));
        }

        @Override float toX() { return fromX + step.glideDistance(); }
    }

    /** Spins once round on its toes, its body a whole turn, its shoes half of one, to face the other way. */
    private static final class Spin extends Passage {
        Spin(float fromBeat, float beats, float fromX, float facing) { super(fromBeat, beats, fromX, facing); }

        @Override Placement placeAt(float intoBeats) {
            float progress = intoBeats / beats;
            // Its shoes swing round with it, from the one way through the front to the other.
            return Placement.standing(fromX, facing * SpinTurn.pointingAt(progress), SpinTurn.degreesAt(progress),
                    SPIN_HEEL_LIFT * Easing.bump(progress), 0);
        }

        @Override float flourish(float intoBeats) { return Easing.bump(intoBeats / beats); }

        @Override float toFacing() { return -facing; }
    }

    /** Stands still on flat feet, as a breath between two passages. */
    private static final class Hold extends Passage {
        Hold(float fromBeat, float beats, float fromX, float facing) { super(fromBeat, beats, fromX, facing); }

        @Override Placement placeAt(float intoBeats) { return Placement.standing(fromX, facing, 0, 0, 0); }
    }

    /** Rises onto the tips of both shoes, the house lifted by its ankles, and comes down again. */
    private static final class ToeStand extends Passage {
        ToeStand(float fromBeat, float beats, float fromX, float facing) { super(fromBeat, beats, fromX, facing); }

        @Override Placement placeAt(float intoBeats) {
            float toes = toes(intoBeats);
            return Placement.standing(fromX, facing, 0, toes, Legs.TOE_STAND_RISE * toes);
        }

        /** The face follows the feet up onto the toes and down again. */
        @Override float flourish(float intoBeats) { return toes(intoBeats); }

        /** How far up on the tips of its shoes the house is, 0 to 1. */
        private float toes(float intoBeats) {
            return Math.min(Easing.smooth(intoBeats / TOE_STAND_UP_BEATS), Easing.smooth((beats - intoBeats) / TOE_STAND_DOWN_BEATS));
        }
    }

    /** Lays out a route, passage by passage. */
    static final class Builder {
        private final List<Passage> passages = new ArrayList<>();
        private float beat, x, facing = 1;

        private Builder() {}

        /** Glides backwards for {@code beats}, one step a beat, facing the way it faces now. */
        Builder glide(float beats) { return add(new Glide(beat, beats, x, facing)); }

        /** Spins once round on its toes for {@code beats}, ending up facing the other way. */
        Builder spin(float beats) { return add(new Spin(beat, beats, x, facing)); }

        /** Stands still on flat feet for {@code beats}. */
        Builder hold(float beats) { return add(new Hold(beat, beats, x, facing)); }

        /** Rises onto the tips of both shoes and comes down again, over {@code beats}. */
        Builder toeStand(float beats) { return add(new ToeStand(beat, beats, x, facing)); }

        MoonwalkRoute build() {
            if (passages.isEmpty()) throw new IllegalStateException("a route needs at least one passage");
            return new MoonwalkRoute(passages);
        }

        private Builder add(Passage passage) {
            passages.add(passage);
            beat += passage.beats;
            x = passage.toX();
            facing = passage.toFacing();
            return this;
        }
    }
}
