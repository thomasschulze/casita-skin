// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/**
 * The timing of hard thinking and the idea it leads to, which {@link PonderAct} and the drawing share, so the steam comes
 * out as the house presses and the thoughts have become the bulb just as it lights up.
 */
public final class Idea {
    /**
     * How far into the bulb's run ({@link Pose#bulb()}, 0 to 1) the thought bubbles have gathered into it: until then
     * they drift together, swell and clear to glass, from then on the bulb is lit.
     */
    public static final float GATHERED = 0.16f;
    /**
     * How many times the house presses over the steam's run ({@link Pose#steam()}, 0 to 1). Every press but the last
     * pushes out a burst of steam, so the last burst has the time of a press to dissolve.
     */
    public static final int STEAM_PRESSES = 6;
    /** How long the bulb's run lasts: the thoughts gather into it, then it shines. */
    public static final long BULB_MS = 2500;

    private Idea() {}

    /** How far the thoughts have gathered into the bulb, 0 to 1, from its {@code bulb} accent. */
    public static float gathered(Accent bulb) { return bulb.showing() ? Easing.clamp01(bulb.cycle() / GATHERED) : 0; }
}
