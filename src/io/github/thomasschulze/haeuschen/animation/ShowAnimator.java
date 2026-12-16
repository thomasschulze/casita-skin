// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.haeuschen.animation;

import java.util.Random;

/**
 * Animates the screensaver: the house rests as it does in the voice skin, breathing, blinking and looking about, and
 * now and then plays one of the program's acts. The whole house sways slowly from side to side. Pure Java and
 * deterministic for a given {@link Random}. It keeps state between frames, so ask it for frames in time order. Not
 * thread safe: call it from the drawing thread only.
 */
public final class ShowAnimator {
    private final CasitaAnimator casita;
    private final ShowSchedule schedule;
    private ShowProgram program = ShowProgram.DEFAULT;
    private long startedAt = Long.MIN_VALUE;

    public ShowAnimator(Random random) {
        casita = new CasitaAnimator(random);
        schedule = new ShowSchedule(random);
    }

    /** The acts to pick from and the rest between them, from the next frame on. {@link ShowProgram#DEFAULT} at first. */
    public void setProgram(ShowProgram program) {
        if (program == null) throw new IllegalArgumentException("program is required");
        this.program = program;
    }

    /** The frame at {@code nowMillis}. Advances the animation to that moment. */
    public ShowFrame frameAt(long nowMillis) {
        if (startedAt == Long.MIN_VALUE) startedAt = nowMillis;
        float seconds = Math.max(0, nowMillis - startedAt) / 1000f;
        ShowSchedule.Cue cue = schedule.cueAt(nowMillis, program);
        if (cue.trick == null) {
            return new ShowFrame(null, casita.poseAt(nowMillis, Phase.IDLE), sway(seconds), Act.NO_SHOOTING_STAR, seconds);
        }
        Act act = cue.trick.act();
        long into = cue.intoMillis;
        Pose.Builder pose = casita.poseAt(nowMillis, act.phaseAt(into), act.levelAt(into), MouthDrive.VOICE_LEVEL).toBuilder();
        act.shape(into, pose);
        return new ShowFrame(cue.trick, pose.build(), sway(seconds), act.shootingStarAt(into), seconds);
    }

    private static float sway(float seconds) {
        return 2 * DriftPath.xAt(seconds) - 1;
    }
}
