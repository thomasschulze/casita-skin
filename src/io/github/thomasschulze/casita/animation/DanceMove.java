// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/**
 * One move of the dance party, {@link #BEATS_PER_MOVE} beats of {@link DanceBeat#BEAT_MS} long. Each shapes the pose on
 * top of what it is, beat by beat, as strongly as it is asked to: at a strength of 0 it leaves the pose as it is, so
 * moves chain without a jump when the dance lets one fade out before the next. Offsets are in house widths; negative y
 * is up.
 */
enum DanceMove {
    /** Steps to one side and then the other, bouncing on every beat and leaning into the step, eyes happily shut. */
    STEP_TOUCH {
        @Override void shape(float intoBeats, float strength, Pose.Builder pose) {
            float side = (float) Math.sin(Math.PI * intoBeats / 2);
            float bounce = Math.abs((float) Math.sin(Math.PI * intoBeats));
            pose.tilt(pose.tilt() + 9 * strength * side);
            pose.offset(pose.offsetX() + 0.07f * strength * side, pose.offsetY() - 0.035f * strength * bounce);
            pose.stretch(1 + 0.03f * strength * (1 - bounce), 1 - 0.04f * strength * (1 - bounce));
            pose.look(Easing.mix(pose.lookX(), 0.6f * side, strength), pose.lookY());
            if (showsFace(strength)) pose.eyeOpenness(0).mouth(MouthShape.SMILE);
        }
    },
    /** Twists low and fast, tipping from side to side twice a beat while it sinks a little, with a round "ooh". */
    TWIST {
        @Override void shape(float intoBeats, float strength, Pose.Builder pose) {
            float twist = (float) Math.sin(2 * Math.PI * intoBeats);
            float low = Math.abs(twist);
            pose.tilt(pose.tilt() + 14 * strength * twist);
            pose.offset(pose.offsetX(), pose.offsetY() + 0.02f * strength * low);
            pose.stretch(1 + 0.05f * strength * low, 1 - 0.06f * strength * low);
            pose.look(Easing.mix(pose.lookX(), -0.7f * twist, strength), pose.lookY());
            if (showsFace(strength)) pose.mouth(MouthShape.OPEN).mouthOpenness(0.4f).mouthWidth(0.5f);
        }
    },
    /**
     * Spins once about its upright axis from the second beat on, over two and a half beats: it narrows to a sliver,
     * shows its mirror side and turns back to the front, lifting a little, eyes shut.
     */
    SPIN {
        @Override void shape(float intoBeats, float strength, Pose.Builder pose) {
            float progress = (intoBeats - SPIN_FROM_BEAT) / SPIN_BEATS;
            double turn = 2 * Math.PI * Easing.smooth(progress);
            float width = (float) Math.cos(turn);
            // Edge-on the house would vanish; a sliver keeps it there.
            if (Math.abs(width) < SPIN_MIN_WIDTH) width = Math.copySign(SPIN_MIN_WIDTH, width);
            float lift = Easing.bump(progress);
            pose.stretch(Easing.mix(1, width, strength), 1 + 0.04f * strength * lift);
            pose.offset(pose.offsetX(), pose.offsetY() - 0.04f * strength * lift);
            pose.look(Easing.mix(pose.lookX(), 0.8f * (float) Math.sin(turn), strength), pose.lookY());
            if (showsFace(strength)) pose.eyeOpenness(0).mouth(MouthShape.SMILE);
        }
    },
    /** Moonwalks: glides backwards to the left and back again, its feet stepping every half beat, looking ahead. */
    MOONWALK {
        @Override void shape(float intoBeats, float strength, Pose.Builder pose) {
            float glide = Easing.bump(intoBeats / BEATS_PER_MOVE);
            float step = Math.abs((float) Math.sin(2 * Math.PI * intoBeats));
            pose.tilt(pose.tilt() + 6 * strength * glide);
            pose.offset(pose.offsetX() - 0.09f * strength * glide, pose.offsetY() - 0.015f * strength * step);
            pose.look(Easing.mix(pose.lookX(), 0.7f, strength), pose.lookY());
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
            pose.stretch(1 + 0.05f * strength * hit, 1 - 0.09f * strength * hit);
            if (showsFace(strength)) pose.eyeOpenness(0).mouth(MouthShape.OPEN).mouthOpenness(0.8f).mouthWidth(0.8f);
        }
    },
    /** Leans far over to the right and then to the left, in slow motion, standing tall and following with its eyes. */
    LEAN {
        @Override void shape(float intoBeats, float strength, Pose.Builder pose) {
            float lean = (float) Math.sin(2 * Math.PI * intoBeats / BEATS_PER_MOVE);
            pose.tilt(pose.tilt() + 18 * strength * lean);
            pose.offset(pose.offsetX() + 0.04f * strength * lean, pose.offsetY());
            pose.stretch(1 - 0.03f * strength * Math.abs(lean), 1 + 0.05f * strength * Math.abs(lean));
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
            float air = Easing.bump((intoBeats - 1) / 0.9f);
            float landing = Easing.bump((intoBeats - 1.9f) / 0.5f);
            float posing = Easing.smooth((intoBeats - 2.3f) / 0.5f);
            float squash = 0.1f * crouch + 0.08f * landing - 0.06f * air;
            pose.stretch(1 + 0.6f * strength * squash, 1 - strength * squash);
            pose.offset(pose.offsetX(), pose.offsetY() - 0.16f * strength * air);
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
    /** The spin turns from this beat on, for this many beats. */
    static final float SPIN_FROM_BEAT = 1, SPIN_BEATS = 2.5f;
    /** How narrow the house gets, as a share of its width, while it is edge-on in the spin. */
    static final float SPIN_MIN_WIDTH = 0.06f;
    /** The finale's sparkles burst out just after the leap and twinkle until the move ends. */
    static final float FINALE_SPARKLES_AT_BEAT = 1.2f;
    static final long FINALE_SPARKLES_MS = MOVE_MS - (long) (FINALE_SPARKLES_AT_BEAT * DanceBeat.BEAT_MS);

    /**
     * Shapes the pose {@code intoBeats} beats into the move, 0 to {@link #BEATS_PER_MOVE}, as strongly as
     * {@code strength}: 1 for the whole move, 0 for none of it.
     */
    abstract void shape(float intoBeats, float strength, Pose.Builder pose);

    /** Whether a move at {@code strength} shows its own face. */
    private static boolean showsFace(float strength) { return strength > FACE_FROM_STRENGTH; }
}
