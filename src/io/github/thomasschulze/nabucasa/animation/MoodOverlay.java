// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.nabucasa.animation;

/**
 * How the weather shows on the house, laid over whatever it does. Rain makes it sad: a frown, smaller droopy eyes
 * that look down, a slump and now and then a tear; in a storm it flinches at each flash of lightning. Sun and snow
 * make it happy: a grin, squinting eyes (unless an act opens them wide) and little hops of joy between the acts; in snow it looks up at the flakes.
 * The moods fade in and out over a second or two, so a change of weather never jumps. Acts play on regardless; while
 * one is in full swing the house looks where the act wants and cries no tears. Asleep it only shows a little: a
 * frown in the rain, no tears, and at lightning it just stirs. Not thread safe.
 */
final class MoodOverlay {
    /** How fast a mood comes and goes: this share of the way every 1/60 second, so about two seconds in all. */
    static final float RATE_PER_FRAME = 0.03f;
    /** Above this much of a mood the house's smile turns into a frown or a grin. */
    static final float MOUTH_TURNS_AT = 0.5f;
    /** A tear every 8 to 15 seconds, each running for 2.6 seconds. */
    static final float TEAR_SLOT_SECONDS = 11.5f, TEAR_JITTER_SECONDS = 3.5f, TEAR_SECONDS = 2.6f;
    private static final int TEAR_SALT = 3;
    /** Between the acts a happy house hops first after 1.2 seconds, then every 2.6 seconds. */
    static final long FIRST_HOP_MS = 1200, HOP_EVERY_MS = 2600;
    /** Eyes opened this much wider than at rest keep their round shape in a happy mood. */
    static final float WIDE_EYES = 0.25f;
    /** How long the house flinches after a strike of lightning. */
    static final float FLINCH_SECONDS = 0.7f;

    private float sadness;
    private float joy;
    private float upwardGaze;
    private float flinching;

    /** Moves the moods toward what {@code weather} makes the house feel, {@code dtSeconds} later. */
    void follow(Weather weather, float dtSeconds) {
        float keep = Easing.keep(RATE_PER_FRAME, Math.max(0, dtSeconds));
        sadness = Easing.approachKeeping(sadness, weather.mood() == Mood.SAD ? 1 : 0, keep);
        joy = Easing.approachKeeping(joy, weather.mood() == Mood.HAPPY ? 1 : 0, keep);
        upwardGaze = Easing.approachKeeping(upwardGaze, weather.gazesUp() ? 1 : 0, keep);
        flinching = Easing.approachKeeping(flinching, weather.hasLightning() ? 1 : 0, keep);
    }

    /** How sad the house is now, 0 to 1. */
    float sadness() { return sadness; }
    /** How happy the house is now, 0 to 1. */
    float joy() { return joy; }

    /**
     * Lays the moods over the pose at {@code seconds} of the show. {@code calm} is 1 while the house rests and falls to
     * 0 while an act is in full swing, where the act decides where the eyes look. {@code asleep} while it sleeps or
     * dozes, when the moods show only a little.
     */
    void shape(Pose.Builder pose, float seconds, float calm, boolean asleep) {
        if (sadness > 0.001f) sad(pose, seconds, calm, asleep);
        if (joy > 0.001f && !asleep) happy(pose, seconds, calm);
        if (flinching > 0.001f) flinch(pose, seconds, asleep);
    }

    /** The hops of joy, {@code intoRestMillis} into a rest of {@code restMillis}; only hops that end before the rest does. */
    void hopDuringRest(Pose.Builder pose, long intoRestMillis, long restMillis) {
        if (joy <= 0.001f || intoRestMillis < FIRST_HOP_MS) return;
        long since = intoRestMillis - FIRST_HOP_MS;
        long hopStart = since - since % HOP_EVERY_MS;
        if (FIRST_HOP_MS + hopStart + Hop.DURATION_MS > restMillis) return;
        long intoHop = since % HOP_EVERY_MS;
        pose.scale(pose.scaleX() * Easing.mix(1, Hop.scaleXFactorAt(intoHop), joy),
                pose.scaleY() * Easing.mix(1, Hop.scaleYFactorAt(intoHop), joy));
        pose.offset(pose.offsetX(), pose.offsetY() + Hop.offsetYAt(intoHop) * joy);
    }

    private void sad(Pose.Builder pose, float seconds, float calm, boolean asleep) {
        float s = sadness;
        boolean smiling = pose.mouth() == MouthShape.SMILE || asleep && pose.mouth() == MouthShape.SOFT_SMILE;
        if (smiling && s >= MOUTH_TURNS_AT) pose.mouth(MouthShape.FROWN);
        if (asleep) {
            pose.scale(pose.scaleX() * (1 + 0.015f * s), pose.scaleY() * (1 - 0.025f * s));
            return;
        }
        pose.eyeSize(pose.eyeSize() * (1 - 0.15f * s));
        pose.eyeOpenness(pose.eyeOpenness() * (1 - 0.3f * s));
        float down = 0.8f * s * calm;
        pose.look(Easing.mix(pose.lookX(), 0.4f * pose.lookX(), down), Easing.mix(pose.lookY(), 0.85f, down));
        pose.scale(pose.scaleX() * (1 + 0.03f * s), pose.scaleY() * (1 - 0.05f * s));
        float since = Beats.sinceBeat(seconds, TEAR_SLOT_SECONDS, TEAR_JITTER_SECONDS, TEAR_SALT);
        if (since >= 0 && since < TEAR_SECONDS) pose.tear(s * calm, since / TEAR_SECONDS);
    }

    private void happy(Pose.Builder pose, float seconds, float calm) {
        float h = joy;
        if (pose.mouth() == MouthShape.SMILE && h >= MOUTH_TURNS_AT) {
            pose.mouth(MouthShape.OPEN).mouthOpenness(0.45f).mouthWidth(1.08f);
        }
        // Eyes an act opens wide, in amazement or surprise, stay round.
        float wide = Easing.clamp01((pose.eyeSize() - 1) / WIDE_EYES);
        pose.eyeSmile(Math.max(pose.eyeSmile(), h * (1 - wide)));
        float up = upwardGaze * calm;
        if (up > 0.001f) {
            // Watching the flakes drift down: up and slowly from side to side.
            pose.look(Easing.mix(pose.lookX(), 0.6f * Easing.wave(seconds, 7), up), Easing.mix(pose.lookY(), -0.8f, up));
        }
    }

    /** A quick squash with wide eyes at each strike of lightning; asleep, only a small stir. */
    private void flinch(Pose.Builder pose, float seconds, boolean asleep) {
        float since = Lightning.sinceStrikeAt(seconds);
        if (since < 0 || since >= FLINCH_SECONDS) return;
        // In at once with the flash, out again slowly.
        float f = flinching * Math.min(Easing.clamp01(since / 0.08f), 1 - Easing.smooth((since - 0.15f) / (FLINCH_SECONDS - 0.15f)));
        if (asleep) {
            pose.scale(pose.scaleX() * (1 + 0.02f * f), pose.scaleY() * (1 - 0.03f * f));
            pose.tilt(pose.tilt() + 1.5f * f);
            return;
        }
        pose.scale(pose.scaleX() * (1 + 0.07f * f), pose.scaleY() * (1 - 0.1f * f));
        pose.eyeSize(pose.eyeSize() * (1 + 0.45f * f));
        pose.eyeOpenness(Easing.mix(pose.eyeOpenness(), 1, f));
    }
}
