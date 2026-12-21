// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/**
 * Sad about the rain: frowns, sags a little and droops to one side, looks down with small, tired eyes and sheds one tear
 * down that side. Plays only in weather that makes the house sad.
 */
final class SadAct implements Choreography {
    static final long DURATION_MS = 7000;
    /** How long the sadness takes to come and to go; it goes as fast as the house dozes off, should its night begin. */
    static final long IN_MS = 1000, OUT_MS = NightRest.DOZE_MS;
    /** When the tear wells up, and how long it runs. */
    static final long TEAR_AT_MS = 2000, TEAR_MS = 2600;

    @Override public long durationMillis() { return DURATION_MS; }

    @Override public Mood mood() { return Mood.SAD; }

    @Override public void shape(long ms, Pose.Builder pose) {
        float sadness = Easing.window(ms, DURATION_MS, IN_MS, OUT_MS);
        if (Mood.turnsMouth(pose, sadness)) pose.mouth(MouthShape.FROWN);
        pose.eyeSize(pose.eyeSize() * (1 - 0.15f * sadness));
        pose.eyeOpenness(pose.eyeOpenness() * (1 - 0.3f * sadness));
        float down = 0.8f * sadness;
        pose.look(Easing.mix(pose.lookX(), 0.4f * pose.lookX(), down), Easing.mix(pose.lookY(), 0.85f, down));
        pose.squashOrStretch(-0.04f * sadness);
        pose.bend(pose.bend() - 8 * sadness);
        long intoTear = ms - TEAR_AT_MS;
        if (intoTear >= 0 && intoTear < TEAR_MS) pose.tear(1, intoTear / (float) TEAR_MS);
    }
}
