// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

import static io.github.thomasschulze.casita.animation.PixelguyRoute.gait;
import static io.github.thomasschulze.casita.animation.PixelguyRoute.jog;
import static io.github.thomasschulze.casita.animation.PixelguyRoute.run;
import static io.github.thomasschulze.casita.animation.PixelguyRoute.still;
import static io.github.thomasschulze.casita.animation.PixelguyRoute.stunt;

import io.github.thomasschulze.casita.animation.Pixelguy.Face;
import io.github.thomasschulze.casita.animation.Pixelguy.Move;
import io.github.thomasschulze.casita.animation.PixelguyRoute.Leg;

/**
 * Pixelguy sneaks up from the right, pushes back his sleeves, sweeps his arms round and casts a spell that turns the
 * house into pixel Casita; he giggles and runs off to the right. The house suspects nothing until he sweeps his arms: it
 * leans over to see, is thrown back as the spell hits, gapes, looks down at itself, then at him and after him, and turns
 * smooth again once he is gone, and smiles.
 */
final class PixelguySpellAct implements Choreography {
    /** Where he casts his spell. */
    static final float CASTS_AT = 0.76f;
    /** CONJURE's pictures in tools/pixelguy/author.py: the sleeves, the sweep, the coil and the two of the thrust. */
    private static final int SLEEVES = 0, SWEEP = 4, COIL = 12, THRUST = 13, PICTURES = 15;
    /** How long each of the thrust's two pictures shows, in turns, so his hands tremble as he holds them out. */
    private static final long TREMBLE_MS = 110;

    static final PixelguyRoute ROUTE = new PixelguyRoute(
        jog(PixelguyRoute.OFF, 1.3f),
        gait(Move.SNEAK, 1588, 1.3f, CASTS_AT, true, 241),
        still(Move.LOOK_UP, 300, CASTS_AT, true).wearing(Face.MISCHIEF),
        conjure(560, SLEEVES, SWEEP).wearing(Face.MISCHIEF),
        conjure(Spell.SWEEP_MS, SWEEP, COIL),
        conjure(Spell.COIL_MS, COIL, THRUST),
        tremble(0), tremble(1), tremble(0), tremble(1), tremble(0), tremble(1), tremble(0), tremble(1), tremble(0), tremble(1),
        gait(Move.GIGGLE, 2100, CASTS_AT, CASTS_AT, true, 140),
        still(Move.CROUCH, 140, CASTS_AT, false).wearing(Face.JOY),
        run(CASTS_AT, PixelguyRoute.OFF));

    static final long CONJURES_AT_MS = ROUTE.startOf(Move.CONJURE);
    static final long SWEEPS_AT_MS = CONJURES_AT_MS + 560;
    /** When the first sparks hit the house, which then turns into pixels. */
    static final long HIT_AT_MS = SWEEPS_AT_MS + Spell.HITS_AT_MS;
    static final long GIGGLES_AT_MS = ROUTE.startOf(Move.GIGGLE);
    static final long GONE_AT_MS = ROUTE.length();
    /** When the mouth falls open into its "O", when it looks down at itself and when it looks at him again. */
    static final long GAPE_AT_MS = HIT_AT_MS + 200, LOOKS_DOWN_AT_MS = 6150, LOOKS_BACK_AT_MS = 7150;
    /** When it turns smooth again and when the closing "O" becomes a smile. */
    static final long SMOOTH_AT_MS = GONE_AT_MS + 150, SMILE_AT_MS = SMOOTH_AT_MS + 550;
    static final long DURATION_MS = 10700;

    private static final PixelTurn TURN = new PixelTurn(HIT_AT_MS, SMOOTH_AT_MS);
    /** Its blinks as it looks down at itself, and how long each lasts. */
    private static final long[] BLINKS_AT_MS = {LOOKS_DOWN_AT_MS + 400, LOOKS_DOWN_AT_MS + 650};
    private static final long BLINK_MS = 160;
    /** How long the hit shuts its eyes. */
    private static final long FLINCH_MS = 420;
    /** How it leans, -1 (left, away from him) to 1 (right): over to see him, thrown back by the hit, upright, after him and upright. */
    private static final float[] LEAN_AT = {SWEEPS_AT_MS + 150, SWEEPS_AT_MS + 800, HIT_AT_MS - 60, HIT_AT_MS + 220, HIT_AT_MS + 650, LOOKS_DOWN_AT_MS,
        LOOKS_BACK_AT_MS + 150, LOOKS_BACK_AT_MS + 650, SMOOTH_AT_MS - 100, SMOOTH_AT_MS + 500};
    private static final float[] LEAN = {0, 0.4f, 0.4f, -1, -1, 0, 0, 0.6f, 0.6f, 0};

    @Override public long durationMillis() { return DURATION_MS; }

    @Override public Pixelguy pixelguyAt(long ms) { return ROUTE.at(ms); }

    @Override public Spell spellAt(long ms) { return Spell.of(CASTS_AT, ms - SWEEPS_AT_MS); }

    @Override public void shape(long ms, Pose.Builder pose) {
        float on = Easing.window(ms, DURATION_MS, 500, 700);
        TURN.shape(ms, pose);

        // Until he sweeps his arms, it looks the other way; then at him, but for the moment it looks itself over.
        Pixelguy guy = ROUTE.lastSeenAt(ms);
        float noticed = Easing.smooth((ms - SWEEPS_AT_MS) / 200f);
        float down = Easing.window(ms - LOOKS_DOWN_AT_MS, LOOKS_BACK_AT_MS - LOOKS_DOWN_AT_MS, 200, 200);
        float lookX = Easing.mix(Easing.mix(-0.4f, PixelguyWatch.aside(guy), noticed), 0, down);
        float lookY = Easing.mix(Easing.mix(0, PixelguyWatch.down(guy), noticed), 0.8f, down);
        pose.look(Easing.mix(pose.lookX(), lookX, on), Easing.mix(pose.lookY(), lookY, on));
        PixelguyWatch.leanToward(pose, Easing.keyed(LEAN_AT, LEAN, ms));

        // Its brows go up as he sweeps his arms and shoot up with the hit, clear of the pixels' wide eyes.
        float raised = noticed * (1 - Easing.smooth((ms - SMOOTH_AT_MS) / 500f));
        pose.brows(raised).browLift(raised * (0.6f + 0.4f * Easing.backOut((ms - HIT_AT_MS) / 250f)));
        float shut = Math.max(Easing.bump((ms - HIT_AT_MS) / (float) FLINCH_MS), Easing.bumps(ms, BLINKS_AT_MS, BLINK_MS));
        pose.eyeOpenness(pose.eyeOpenness() * (1 - shut));

        float open = Easing.smooth((ms - GAPE_AT_MS) / 200f) * (1 - 0.8f * Easing.smooth((ms - SMILE_AT_MS + 400) / 400f));
        if (ms < SMILE_AT_MS && open > 0.1f) pose.mouth(MouthShape.ROUND).mouthOpenness(open);
        else if (ms >= SMILE_AT_MS) pose.mouth(MouthShape.SMILE);
        pose.eyeSmile(Math.max(pose.eyeSmile(), 0.7f * Easing.window(ms - SMILE_AT_MS, DURATION_MS - SMILE_AT_MS, 250, 450)));
    }

    /** CONJURE's pictures {@code from} to before {@code to}, each for an equal share of {@code ms}. */
    private static Leg conjure(long ms, int from, int to) {
        // A hair inside the pictures' bounds, so no rounding shows a neighbour.
        return stunt(Move.CONJURE, ms, CASTS_AT, CASTS_AT, true, (from + 0.01f) / PICTURES, (to - 0.01f) / PICTURES);
    }

    private static Leg tremble(int picture) { return conjure(TREMBLE_MS, THRUST + picture, THRUST + picture + 1).wearing(Face.EFFORT); }
}
