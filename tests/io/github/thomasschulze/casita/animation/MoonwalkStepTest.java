// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/** The moonwalk's step through a glide, for each glide the routes use, facing either way. */
public final class MoonwalkStepTest {
    private static final float[] GLIDES = {1.6f, 3, 6};
    /** A hundredth of a beat. */
    private static final float STEP = 0.01f;

    public static void main(String[] args) {
        for (float beats : GLIDES) {
            for (float facing = -1; facing <= 1; facing += 2) {
                MoonwalkStep step = new MoonwalkStep(beats, facing);
                String glide = beats + " beats facing " + facing;
                startsAndEndsStandingStill(step, beats, facing, glide);
                aPlantedFootStaysExactlyPut(step, beats, glide);
                theFeetSlideSoftly(step, beats, glide);
                theHeelsSwapAroundTheBeat(step, beats, glide);
                theShoeWhoseHeelComesDownGives(step, beats, glide);
            }
        }
        System.out.println("MoonwalkStepTest passed");
    }

    /**
     * As a heel comes down at a swap, its shoe gives a little and springs back before the next swap: only while its heel
     * is low and not rising, and never at either end of the glide.
     */
    static void theShoeWhoseHeelComesDownGives(MoonwalkStep step, float beats, String glide) {
        float deepest = 0;
        for (int side = -1; side <= 1; side += 2) {
            for (float at = 0; at <= beats; at += STEP) {
                Stride now = step.strideAt(side, at), before = step.strideAt(side, Math.max(0, at - STEP));
                assert now.squash <= 0 && now.squash > -0.08f : "it only gives, and a little, at " + at + ": " + glide;
                if (now.squash < -1e-3f) {
                    assert now.heelLift <= 0.5f && now.heelLift <= before.heelLift + 1e-5f : "as its heel comes down, at " + at + ": " + glide;
                }
                deepest = Math.min(deepest, now.squash);
            }
            assert step.strideAt(side, 0).squash == 0 && step.strideAt(side, beats).squash == 0 : "not at either end: " + glide;
        }
        assert deepest < -0.03f : "it gives enough to see: " + deepest + ", " + glide;
    }

    /** Where the foot on {@code side} is in the scene, sideways from where its hip was as the glide began. */
    private static float footAt(MoonwalkStep step, int side, float beats) { return step.glidedAt(beats) + step.strideAt(side, beats).fromHip; }

    /** The house eases into and out of the glide, its feet under its hips and flat at either end; it glides a step a beat, backwards only. */
    static void startsAndEndsStandingStill(MoonwalkStep step, float beats, float facing, String glide) {
        assert Math.abs(step.glideDistance() + facing * MoonwalkStep.LENGTH * beats) < 1e-5f : "a step a beat: " + glide;
        for (float at : new float[] {0, beats}) {
            for (int side = -1; side <= 1; side += 2) {
                Stride stride = step.strideAt(side, at);
                assert Math.abs(stride.fromHip) < 1e-5f && stride.heelLift < 1e-5f && stride.onTip == 0 : "under the hip and flat at " + at + ": " + glide;
            }
        }
        float cruise = Math.abs(step.glidedAt(beats / 2 + STEP) - step.glidedAt(beats / 2));
        assert Math.abs(step.glidedAt(STEP)) < 0.05f * cruise && Math.abs(step.glideDistance() - step.glidedAt(beats - STEP)) < 0.05f * cruise
                : "it starts and stops softly: " + glide;
        for (float at = 0; at < beats; at += STEP) {
            assert (step.glidedAt(at + STEP) - step.glidedAt(at)) * facing <= 1e-7f : "never a step forward at " + at + ": " + glide;
        }
    }

    /** A foot whose heel is up stands still on the floor while the house glides back over it. */
    static void aPlantedFootStaysExactlyPut(MoonwalkStep step, float beats, String glide) {
        for (int side = -1; side <= 1; side += 2) {
            for (float at = 0; at + STEP <= beats; at += STEP) {
                if (step.strideAt(side, at).heelLift > 0.99f && step.strideAt(side, at + STEP).heelLift > 0.99f) {
                    assert Math.abs(footAt(step, side, at + STEP) - footAt(step, side, at)) < 1e-5f : "planted at " + at + ": " + glide;
                }
            }
        }
    }

    /** The sliding foot never goes faster than about a house width a second, and each foot keeps to its own side of the house. */
    static void theFeetSlideSoftly(MoonwalkStep step, float beats, String glide) {
        float seconds = STEP * DanceBeat.BEAT_MS / 1000f;
        for (int side = -1; side <= 1; side += 2) {
            for (float at = 0; at + STEP <= beats; at += STEP) {
                float speed = Math.abs(footAt(step, side, at + STEP) - footAt(step, side, at)) / seconds;
                assert speed < 1 : "slides at " + speed + " house widths a second at " + at + ": " + glide;
                assert Math.abs(step.strideAt(side, at).fromHip) < Legs.HIP_X : "the feet never cross, at " + at + ": " + glide;
            }
        }
    }

    /** On every beat the heels swap at once, over 0.4 beats around it: the one goes up as the other comes down. */
    static void theHeelsSwapAroundTheBeat(MoonwalkStep step, float beats, String glide) {
        for (int beat = 1; beat < beats; beat++) {
            float left = step.strideAt(-1, beat).heelLift, right = step.strideAt(1, beat).heelLift;
            assert Math.abs(left - 0.5f) < 0.01f && Math.abs(right - 0.5f) < 0.01f : "half way through the swap on beat " + beat + ": " + glide;
            float before = beat - MoonwalkStep.SWAP_BEATS / 2 - STEP, after = beat + MoonwalkStep.SWAP_BEATS / 2 + STEP;
            for (int side = -1; side <= 1; side += 2) {
                float from = step.strideAt(side, before).heelLift, to = step.strideAt(side, after).heelLift;
                assert (from < 0.01f && to > 0.99f) || (from > 0.99f && to < 0.01f) : "one swap on beat " + beat + " of side " + side + ": " + from + " to " + to + ", " + glide;
            }
        }
        boolean oneFlatOneUp = false;
        for (float at = 0; at <= beats; at += STEP) {
            float left = step.strideAt(-1, at).heelLift, right = step.strideAt(1, at).heelLift;
            oneFlatOneUp |= Math.min(left, right) < 0.01f && Math.max(left, right) > 0.99f;
        }
        assert oneFlatOneUp : "one shoe flat, the other's heel up: " + glide;
    }
}
