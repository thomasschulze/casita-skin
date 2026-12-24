// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/**
 * One move of the dance party, {@link #BEATS_PER_MOVE} beats of {@link DanceBeat#BEAT_MS} long. Each shapes the pose on
 * top of what it is, beat by beat, as strongly as it is asked to: at a strength of 0 it leaves the pose as it is, so
 * moves chain without a jump when the dance lets one fade out before the next. Offsets are in house widths; negative y
 * is up.
 */
enum DanceMove {
    /** Steps to one side and then the other, bouncing on every beat and curving into the step hips first, eyes happily shut. */
    STEP_TOUCH {
        @Override void shape(float intoBeats, float strength, Pose.Builder pose) {
            float side = (float) Math.sin(Math.PI * intoBeats / 2);
            float bounce = Math.abs((float) Math.sin(Math.PI * intoBeats));
            sway(pose, strength, Math.PI * intoBeats / 2, 3, 8, 12);
            pose.offset(pose.offsetX() + 0.07f * strength * side, pose.offsetY() - 0.035f * strength * bounce);
            pose.squashOrStretch(-0.04f * strength * (1 - bounce));
            pose.look(Easing.mix(pose.lookX(), 0.6f * side, strength), pose.lookY());
            if (showsFace(strength)) pose.eyeOpenness(0).mouth(MouthShape.SMILE);
        }
    },
    /**
     * Twists low and fast, turning its middle from side to side twice a beat, further than its top, while it sinks
     * a little, with a round "ooh".
     */
    TWIST {
        @Override void shape(float intoBeats, float strength, Pose.Builder pose) {
            float twist = (float) Math.sin(2 * Math.PI * intoBeats);
            float low = Math.abs(twist);
            // Its middle goes out and its top comes back, an S.
            pose.tilt(pose.tilt() + 5 * strength * twist).counterBend(pose.counterBend() + 16 * strength * twist);
            pose.offset(pose.offsetX(), pose.offsetY() + 0.02f * strength * low);
            pose.squashOrStretch(-0.06f * strength * low);
            pose.look(Easing.mix(pose.lookX(), -0.7f * twist, strength), pose.lookY());
            if (showsFace(strength)) pose.mouth(MouthShape.OPEN).mouthOpenness(0.4f).mouthWidth(0.5f);
        }
    },
    /**
     * Spins once about its upright axis as a solid house, showing its walls and its back: it winds up a little to the left,
     * goes round to the right, swings a little too far and settles, lifting a little on its way, eyes open.
     */
    SPIN {
        @Override void shape(float intoBeats, float strength, Pose.Builder pose) {
            float degrees = Easing.keyed(SPIN_AT_BEATS, SPIN_DEGREES, intoBeats);
            float lift = Easing.bump((intoBeats - SPIN_AT_BEATS[1]) / (SPIN_AT_BEATS[3] - SPIN_AT_BEATS[1]));
            // Counted the short way round, so once round it faces you again rather than being a whole turn away.
            pose.turn(pose.turn() + strength * (float) Math.IEEEremainder(degrees, 360));
            pose.squashOrStretch(0.04f * strength * lift);
            pose.offset(pose.offsetX(), pose.offsetY() - 0.04f * strength * lift);
            pose.look(Easing.mix(pose.lookX(), 0.8f * (float) Math.sin(Math.toRadians(degrees)), strength), pose.lookY());
            pose.eyeOpenness(Easing.mix(pose.eyeOpenness(), 1, strength));
            if (showsFace(strength)) pose.mouth(MouthShape.SMILE);
        }
    },
    /**
     * Moonwalks on little legs: glides backwards to the left facing right, one shoe planted on its toe while the other
     * slides flat past it, spins round on its toes and glides back to the middle facing left. Its spin is too quick to
     * shut its eyes for, as the moonwalk act does, so it smiles throughout.
     */
    MOONWALK {
        @Override void shape(float intoBeats, float strength, Pose.Builder pose) {
            MOONWALK_ROUTE.carry(intoBeats, strength, pose);
            if (showsFace(strength)) pose.mouth(MouthShape.SMILE);
        }
    },
    /** Jumps on the second and the fourth beat, eyes wide and mouth open with glee. */
    JUMP {
        @Override void shape(float intoBeats, float strength, Pose.Builder pose) {
            long intoBeat = (long) ((intoBeats - Math.floor(intoBeats)) * DanceBeat.BEAT_MS);
            if (Math.floor(intoBeats) % 2 == 1) Hop.shape(intoBeat, 0.9f * strength, pose);
            pose.eyeSize(pose.eyeSize() * (1 + 0.2f * strength));
            if (showsFace(strength)) pose.eyeOpenness(1).mouth(MouthShape.OPEN).mouthOpenness(0.6f).mouthWidth(0.7f);
        }
    },
    /** Rocks out: squashes hard on every beat with a little head toss to alternate sides, eyes squeezed shut, mouth wide open. */
    ROCK_OUT {
        @Override void shape(float intoBeats, float strength, Pose.Builder pose) {
            float hit = (float) Math.pow(Math.abs(Math.sin(Math.PI * intoBeats)), 3);
            float side = Math.floor(intoBeats) % 2 == 0 ? 1 : -1;
            pose.tilt(pose.tilt() + 5 * strength * side * hit);
            pose.offset(pose.offsetX(), pose.offsetY() + 0.015f * strength * hit);
            pose.squashOrStretch(-0.09f * strength * hit);
            if (showsFace(strength)) pose.eyeOpenness(0).mouth(MouthShape.OPEN).mouthOpenness(0.8f).mouthWidth(0.8f);
        }
    },
    /**
     * Leans far over to the right and then to the left, hips first and in slow motion, curving all the way up, standing
     * tall and following with its eyes.
     */
    LEAN {
        @Override void shape(float intoBeats, float strength, Pose.Builder pose) {
            float lean = (float) Math.sin(2 * Math.PI * intoBeats / BEATS_PER_MOVE);
            sway(pose, strength, 2 * Math.PI * intoBeats / BEATS_PER_MOVE, 6, 14, 12);
            pose.offset(pose.offsetX() + 0.04f * strength * lean, pose.offsetY());
            pose.squashOrStretch(0.05f * strength * Math.abs(lean));
            pose.look(Easing.mix(pose.lookX(), 0.8f * lean, strength), pose.lookY());
            if (showsFace(strength)) pose.mouth(MouthShape.SMILE);
        }
    },
    /**
     * The finale: crouches on the first beat, leaps high on the second as golden sparkles burst around the roof, lands
     * squashed and strikes a pose, leaning back with a wink and a grin.
     */
    FINALE {
        @Override void shape(float intoBeats, float strength, Pose.Builder pose) {
            if (!(strength > 0)) return;
            float crouch = Easing.bump(intoBeats);
            float leap = (intoBeats - 1) / 0.9f;
            float air = Easing.bump(leap);
            float landing = Easing.bump((intoBeats - 1.9f) / 0.5f);
            float posing = Easing.smooth((intoBeats - 2.3f) / 0.5f);
            float squash = 0.1f * crouch + 0.08f * landing - 0.06f * air;
            pose.squashOrStretch(-strength * squash);
            pose.offset(pose.offsetX(), pose.offsetY() - 0.16f * strength * Easing.arc(leap));
            pose.tilt(pose.tilt() - 8 * strength * posing);
            long sinceSparkles = (long) ((intoBeats - FINALE_SPARKLES_AT_BEAT) * DanceBeat.BEAT_MS);
            pose.sparkles(strength * Easing.window(sinceSparkles, FINALE_SPARKLES_MS, 80, 500),
                    Easing.clamp01(sinceSparkles / (float) FINALE_SPARKLES_MS));
            pose.eyeSize(pose.eyeSize() * (1 + 0.3f * strength * air));
            pose.wink(Math.max(pose.wink(), strength * posing));
            pose.eyeSmile(Math.max(pose.eyeSmile(), 0.6f * strength * posing));
            if (showsFace(strength)) {
                if (posing > 0.3f) pose.mouth(MouthShape.SMILE);
                else pose.mouth(MouthShape.OPEN).mouthOpenness(0.7f).mouthWidth(0.6f);
            }
        }
    };

    /** How many beats a move lasts. */
    static final int BEATS_PER_MOVE = 4;
    /** How long one move lasts. */
    static final long MOVE_MS = BEATS_PER_MOVE * DanceBeat.BEAT_MS;
    /**
     * Above this strength a dance shows its own face, eyes and mouth; below it the house keeps the face it has. Every
     * move reads it, and so does the plain dance ({@link DanceAct}), so all dances turn their faces alike.
     */
    static final float FACE_FROM_STRENGTH = 0.5f;
    /**
     * How far the spin has turned, in degrees, at some of its beats: wound up, round and past, settled. It turns only while
     * the dance party gives the move its full strength.
     */
    private static final float[] SPIN_AT_BEATS = {0.4f, 0.9f, 3.1f, 3.5f}, SPIN_DEGREES = {0, -15, 366, 360};
    /** The moonwalk's way: out to the left and back, a step a beat, with a spin between; it lasts the whole move. */
    static final MoonwalkRoute MOONWALK_ROUTE = MoonwalkRoute.facingRight().glide(1.6f).spin(0.8f).glide(1.6f).build();
    /** The finale's sparkles burst out just after the leap and twinkle until the move ends. */
    static final float FINALE_SPARKLES_AT_BEAT = 1.2f;
    static final long FINALE_SPARKLES_MS = MOVE_MS - (long) (FINALE_SPARKLES_AT_BEAT * DanceBeat.BEAT_MS);

    /**
     * Shapes the pose {@code intoBeats} beats into the move, 0 to {@link #BEATS_PER_MOVE}, as strongly as
     * {@code strength}: 1 for the whole move, 0 for none of it.
     */
    abstract void shape(float intoBeats, float strength, Pose.Builder pose);

    /**
     * Sways the body to the right and back to the left, once for every full turn of {@code phase} in radians: its floor tips
     * by {@code tips} degrees and its top curves {@code bends} degrees further. The hips lead: a quarter of a sway ahead of
     * the top the lower half curves out by {@code swings} degrees, so in the middle the body stands in an S.
     */
    static void sway(Pose.Builder pose, float strength, double phase, float tips, float bends, float swings) {
        float side = strength * (float) Math.sin(phase), hips = strength * (float) Math.cos(phase);
        pose.tilt(pose.tilt() + tips * side);
        pose.bend(pose.bend() + bends * side).counterBend(pose.counterBend() + swings * hips);
    }

    /** Whether a move at {@code strength} shows its own face. */
    private static boolean showsFace(float strength) { return strength > FACE_FROM_STRENGTH; }
}
