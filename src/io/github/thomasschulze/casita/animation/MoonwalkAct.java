// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/**
 * The moonwalk: the house grows little legs in white socks and black shoes, stands up on them and moonwalks back and
 * forth across the scene to the beat while music notes rise. Facing right it glides backwards to the left, one shoe
 * planted on its toe while the other slides flat past it, spins round on its toes, glides all the way back to the
 * right facing left, spins again and glides back to the middle. There it rises onto the tips of both shoes, eyes shut
 * with a round "ooh", and settles back onto its floor as the legs tuck away.
 */
final class MoonwalkAct implements Act {
    static final long DURATION_MS = 9500;
    /** How long the legs take to come out, and to tuck away at the end. */
    static final long LEGS_OUT_MS = 500, LEGS_IN_MS = 600;
    /** How far it glides back on each step, one step a beat. */
    static final float STEP = 0.1f;
    /** Out to the left, all the way across to the right and back to the middle, with a spin at either end. */
    static final MoonwalkRoute ROUTE = MoonwalkRoute.facingRight(STEP).glide(3).spin(1.2f).glide(6).spin(1.2f).glide(3).build();
    static final long ROUTE_AT_MS = 600;
    static final long ROUTE_END_MS = ROUTE_AT_MS + (long) (ROUTE.beats() * DanceBeat.BEAT_MS);
    /** The toe stand at the end: up on the tips of both shoes, the house rising with its ankles. */
    static final long TOE_STAND_AT_MS = ROUTE_END_MS + 100, TOE_STAND_MS = 900;
    static final float TOE_STAND_RISE = 0.06f;

    @Override public long durationMillis() { return DURATION_MS; }

    /** A dance, so it takes turns with the other dances while music plays. */
    @Override public MusicRole musicRole() { return MusicRole.DANCE; }

    @Override public void shape(long ms, Pose.Builder pose) {
        float on = Easing.window(ms, DURATION_MS, LEGS_OUT_MS, LEGS_IN_MS);
        float beats = (ms - ROUTE_AT_MS) / (float) DanceBeat.BEAT_MS;
        ROUTE.carry(beats, on, pose);
        float toes = Easing.window(ms - TOE_STAND_AT_MS, TOE_STAND_MS, 200, 250);
        if (toes > 0) {
            pose.legs(pose.legs().onToes(toes));
            pose.offset(pose.offsetX(), pose.offsetY() - TOE_STAND_RISE * toes);
        }
        float spinning = ROUTE.spinning(beats);
        float eyesShut = Math.max(spinning, toes);
        pose.eyeSmile(Math.max(pose.eyeSmile(), 0.5f * on * (1 - eyesShut)));
        pose.eyeOpenness(Easing.mix(pose.eyeOpenness(), 0, eyesShut));
        if (eyesShut > 0.5f) pose.mouth(MouthShape.OPEN).mouthOpenness(0.45f).mouthWidth(0.5f);
        else if (on > DanceMove.FACE_FROM_STRENGTH) pose.mouth(MouthShape.SMILE);
        pose.notes(on, ms / (float) DanceBeat.NOTES_CYCLE_MS);
    }
}
