// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.haeuschen.animation;

import java.util.Random;

/**
 * Animates the screensaver: the house rests as it does in the voice skin, breathing, blinking and looking about, and
 * now and then plays one of the program's acts. The whole house sways slowly from side to side, and it feels the
 * weather: sad in the rain, happy in sunshine and snow (see {@link MoodOverlay}). Pure Java and
 * deterministic for a given {@link Random}. It keeps state between frames, so ask it for frames in time order. Not
 * thread safe: call it from the drawing thread only.
 */
public final class ShowAnimator {
    /** How long the mood takes to hand the eyes to an act and to take them back. */
    static final long CALM_EASE_MS = 500;
    private final CasitaAnimator casita;
    private final ShowSchedule schedule;
    private final MoodOverlay mood = new MoodOverlay();
    private ShowProgram program = ShowProgram.DEFAULT;
    private Weather weather = Weather.UNKNOWN;
    private long startedAt = Long.MIN_VALUE;
    private long lastMillis;

    public ShowAnimator(Random random) {
        casita = new CasitaAnimator(random);
        schedule = new ShowSchedule(random);
    }

    /** The acts to pick from and the rest between them, from the next frame on. {@link ShowProgram#DEFAULT} at first. */
    public void setProgram(ShowProgram program) {
        if (program == null) throw new IllegalArgumentException("program is required");
        this.program = program;
    }

    /** The weather to show and feel, from the next frame on; the house's mood follows it over a second or two. {@link Weather#UNKNOWN} at first. */
    public void setWeather(Weather weather) {
        if (weather == null) throw new IllegalArgumentException("weather is required");
        this.weather = weather;
    }

    /** The frame at {@code nowMillis}. Advances the animation to that moment. */
    public ShowFrame frameAt(long nowMillis) {
        if (startedAt == Long.MIN_VALUE) startedAt = lastMillis = nowMillis;
        float seconds = Math.max(0, nowMillis - startedAt) / 1000f;
        mood.follow(weather, (nowMillis - lastMillis) / 1000f);
        lastMillis = nowMillis;
        float lightning = weather == Weather.STORM ? Lightning.flashAt(seconds) : 0;
        ShowSchedule.Cue cue = schedule.cueAt(nowMillis, program);
        if (cue.trick == null) {
            Pose.Builder pose = casita.poseAt(nowMillis, Phase.IDLE).toBuilder();
            mood.shape(pose, seconds, 1);
            mood.hopDuringRest(pose, cue.intoMillis, cue.lengthMillis);
            return new ShowFrame(null, pose.build(), sway(seconds), Act.NO_SHOOTING_STAR, seconds, weather, lightning);
        }
        Act act = cue.trick.act();
        long into = cue.intoMillis;
        Pose.Builder pose = casita.poseAt(nowMillis, act.phaseAt(into), act.levelAt(into), MouthDrive.VOICE_LEVEL).toBuilder();
        act.shape(into, pose);
        float calm = 1 - Easing.window(into, cue.lengthMillis, CALM_EASE_MS, CALM_EASE_MS);
        mood.shape(pose, seconds, calm);
        return new ShowFrame(cue.trick, pose.build(), sway(seconds), act.shootingStarAt(into), seconds, weather, lightning);
    }

    private static float sway(float seconds) {
        return 2 * DriftPath.xAt(seconds) - 1;
    }
}
