// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/**
 * The moonwalk: the house grows little legs in white socks and black shoes, stands up on them and moonwalks back and
 * forth across the scene to the beat while music notes rise. Facing right it glides backwards to the left, one shoe
 * planted on its toe while the other slides flat past it, spins round on its toes, glides all the way back to the
 * right facing left, spins again and glides back to the middle. There it rises onto the tips of both shoes, eyes shut
 * with a round "ooh", and settles back onto its floor as the legs tuck away.
 */
final class MoonwalkAct implements Choreography {
    /** How long the legs take to come out, and to tuck away at the end. */
    static final long LEGS_OUT_MS = 500, LEGS_IN_MS = 600;
    /** The toe stand at the end, after a breath: up on the tips of both shoes and down again. */
    static final float TOE_STAND_BEATS = 1.8f;
    /**
     * Out to the left, all the way across to the right and back to the middle, with a spin at either end, then a breath
     * and the toe stand.
     */
    static final MoonwalkRoute ROUTE = MoonwalkRoute.facingRight().glide(3).spin(1.2f).glide(6).spin(1.2f).glide(3)
            .hold(0.2f).toeStand(TOE_STAND_BEATS).build();
    /** The route starts once the house stands on its legs, and ends a moment before they tuck away. */
    static final long ROUTE_AT_MS = 600, SETTLE_MS = 100;
    static final long ROUTE_END_MS = ROUTE_AT_MS + Math.round(ROUTE.beats() * DanceBeat.BEAT_MS);
    static final long TOE_STAND_AT_MS = ROUTE_END_MS - Math.round(TOE_STAND_BEATS * DanceBeat.BEAT_MS);
    static final long DURATION_MS = ROUTE_END_MS + SETTLE_MS + LEGS_IN_MS;

    @Override public long durationMillis() { return DURATION_MS; }

    /** A dance, so it takes turns with the other dances while music plays. */
    @Override public MusicRole musicRole() { return MusicRole.DANCE; }

    @Override public void shape(long ms, Pose.Builder pose) {
        float on = Easing.window(ms, DURATION_MS, LEGS_OUT_MS, LEGS_IN_MS);
        float intoBeats = (ms - ROUTE_AT_MS) / (float) DanceBeat.BEAT_MS;
        ROUTE.carry(intoBeats, on, pose);
        // Eyes shut with a round "ooh" as it spins and stands on its toes.
        float eyesShut = ROUTE.flourish(intoBeats);
        pose.eyeSmile(Math.max(pose.eyeSmile(), 0.5f * on * (1 - eyesShut)));
        pose.eyeOpenness(Easing.mix(pose.eyeOpenness(), 0, eyesShut));
        if (eyesShut > 0.5f) pose.mouth(MouthShape.OPEN).mouthOpenness(0.45f).mouthWidth(0.5f);
        else if (on > DanceMove.FACE_FROM_STRENGTH) pose.mouth(MouthShape.SMILE);
        pose.notes(on, ms / (float) DanceBeat.NOTES_CYCLE_MS);
    }
}
