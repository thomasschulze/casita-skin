// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/**
 * Very hard thinking, the voice skin's thinking pushed further: it looks up with a "hmm", squints and sways slowly
 * and heavily, bending far over from side to side, then strains, pressing itself down in pulses while a drop of sweat runs down its wall, steam puffs
 * from the roof and the thought bubbles bob faster. Then "Aha!": a light bulb pops up over the roof, the eyes open
 * wide, it grins and hops, and the bulb fades.
 */
final class PonderAct implements Choreography {
    static final long DURATION_MS = 9000;
    static final long STRAIN_FROM_MS = 2200;
    static final long AHA_AT_MS = 6800;
    static final long BULB_MS = 2100;
    /** One drop of sweat, from the top of the wall to the floor. */
    static final float SWEAT_SECONDS = 1.8f;
    /** One round of steam puffs. */
    static final float STEAM_SECONDS = 1.4f;
    /** One bob of the thought bubbles while thinking calmly; straining makes them about twice as fast. */
    static final float THOUGHT_SECONDS = 1.8f;
    /**
     * The slow, heavy sway that takes over from the thinking gesture's: its period in seconds, and how far it bends and
     * leans at most, in degrees.
     */
    static final float SWAY_SECONDS = 3.6f, SWAY_BEND = 8, SWAY_TILT = 2;

    @Override public long durationMillis() { return DURATION_MS; }

    @Override public Phase phaseAt(long ms) { return ms < AHA_AT_MS ? Phase.THINKING : Phase.IDLE; }

    @Override public void shape(long ms, Pose.Builder pose) {
        float seconds = ms / 1000f;
        float think = Easing.window(ms, AHA_AT_MS, 600, 400);
        long sinceStrain = ms - STRAIN_FROM_MS;
        float strain = Easing.window(sinceStrain, AHA_AT_MS - STRAIN_FROM_MS, 1200, 250);
        float strained = Math.max(0, sinceStrain) / 1000f;
        long sinceAha = ms - AHA_AT_MS;
        float aha = Easing.window(sinceAha, 2000, 120, 600);

        // Slow and heavy sway, mostly a bend, with a tremble while it strains.
        float sway = Easing.wave(seconds, SWAY_SECONDS);
        pose.tilt(Easing.mix(pose.tilt(), SWAY_TILT * sway + 0.8f * strain * Easing.wave(seconds, 0.09f), think));
        pose.bend(Easing.mix(pose.bend(), SWAY_BEND * sway, think));
        // Pressing: the house squeezes itself down in pulses.
        float press = strain * (0.5f + 0.5f * Easing.wave(seconds, 0.75f));
        pose.squashOrStretch(-0.06f * press);
        pose.eyeOpenness(Math.min(pose.eyeOpenness(), 1 - 0.4f * think - 0.3f * strain));

        Accent thoughts = pose.thoughts();
        if (thoughts.showing()) pose.thoughts(thoughts.visibility(), Easing.fraction((seconds + strained) / THOUGHT_SECONDS));
        pose.sweat(strain, Easing.fraction(strained / SWEAT_SECONDS));
        pose.steam(strain, Easing.fraction(strained / STEAM_SECONDS));

        Hop.shape(sinceAha - 100, pose);
        pose.eyeSize(pose.eyeSize() * (1 + 0.3f * aha));
        pose.eyeOpenness(Easing.mix(pose.eyeOpenness(), 1, aha));
        // Up at the bulb, over the left of the roof.
        pose.look(Easing.mix(pose.lookX(), -0.45f, aha), Easing.mix(pose.lookY(), -0.7f, aha));
        if (aha > 0.2f) pose.mouth(MouthShape.OPEN).mouthOpenness(0.45f).mouthWidth(1.08f);
        pose.bulb(Easing.window(sinceAha, BULB_MS, 150, 500), Easing.clamp01(sinceAha / (float) BULB_MS));
    }
}
