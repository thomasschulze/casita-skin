// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/**
 * Very hard thinking, the voice skin's thinking pushed further: it looks up with a "hmm", squints and sways slowly
 * and heavily, bending far over from side to side, then strains, pressing itself down six times while a drop of sweat
 * runs down its wall, each press pushes a burst of steam out behind the roof and the thought bubbles bob faster. Then it lets go: the
 * bubbles drift together, swell and clear to the glass of a light bulb. "Aha!": it lights up, the eyes open wide, it
 * grins up at it and hops, and the bulb dims and fades. The drawing shares the timing ({@link Idea}).
 */
final class PonderAct implements Choreography {
    static final long DURATION_MS = 9000;
    static final long STRAIN_FROM_MS = 2200;
    /** One press while it strains; it lets go after the last. */
    static final long PRESS_MS = 700;
    static final long LETS_GO_AT_MS = STRAIN_FROM_MS + Idea.STEAM_PRESSES * PRESS_MS;
    /** The bulb's run: the thoughts gather into it, then it shines. */
    static final long BULB_MS = 2500;
    static final long AHA_AT_MS = LETS_GO_AT_MS + (long) (Idea.GATHERED * BULB_MS);
    /** One drop of sweat, from the top of the wall to the floor. */
    static final float SWEAT_SECONDS = 1.8f;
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
        long sinceStrain = ms - STRAIN_FROM_MS, strainMs = LETS_GO_AT_MS - STRAIN_FROM_MS;
        float strain = Easing.window(sinceStrain, strainMs, 1200, 250);
        float strained = Math.max(0, Math.min(strainMs, sinceStrain)) / 1000f;
        long sinceAha = ms - AHA_AT_MS;
        float aha = Easing.window(sinceAha, 2000, 120, 600);

        // Slow and heavy sway, mostly a bend, with a tremble while it strains.
        float sway = Easing.wave(seconds, SWAY_SECONDS);
        pose.tilt(Easing.mix(pose.tilt(), SWAY_TILT * sway + 0.8f * strain * Easing.wave(seconds, 0.09f), think));
        pose.bend(Easing.mix(pose.bend(), SWAY_BEND * sway, think));
        // Pressing: the house squeezes itself down and lets up, from the start of the strain on.
        float press = strain * (0.5f + 0.5f * Easing.wave(strained - PRESS_MS / 4000f, PRESS_MS / 1000f));
        pose.squashOrStretch(-0.06f * press);
        pose.eyeOpenness(Math.min(pose.eyeOpenness(), 1 - 0.4f * think - 0.3f * strain));

        // From the idea on the thoughts are the bulb's: left to fade by themselves, the largest would go first.
        Accent thoughts = pose.thoughts();
        if (sinceAha >= 0) pose.thoughts(0, 0);
        else if (thoughts.showing()) pose.thoughts(thoughts.visibility(), Easing.fraction((seconds + strained) / THOUGHT_SECONDS));
        pose.sweat(strain, Easing.fraction(strained / SWEAT_SECONDS));
        pose.steam(Easing.window(sinceStrain, strainMs, 200, 100), Easing.clamp01(sinceStrain / (float) strainMs));

        Hop.shape(sinceAha - 100, pose);
        pose.eyeSize(pose.eyeSize() * (1 + 0.3f * aha));
        pose.eyeOpenness(Easing.mix(pose.eyeOpenness(), 1, aha));
        // Up at the bulb, to the right over the roof.
        pose.look(Easing.mix(pose.lookX(), 0.55f, aha), Easing.mix(pose.lookY(), -0.75f, aha));
        if (aha > 0.2f) pose.mouth(MouthShape.OPEN).mouthOpenness(0.45f).mouthWidth(1.08f);
        long sinceLetGo = ms - LETS_GO_AT_MS;
        pose.bulb(Easing.window(sinceLetGo, BULB_MS, 100, 450), Easing.clamp01(sinceLetGo / (float) BULB_MS));
    }
}
