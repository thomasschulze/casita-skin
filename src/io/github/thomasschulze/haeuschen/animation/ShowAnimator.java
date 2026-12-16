// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.haeuschen.animation;

import java.util.Random;

/**
 * Animates the screensaver: the house rests as it does in the voice skin, breathing, blinking and looking about, and
 * now and then plays one of the program's acts. The whole house sways slowly from side to side, and it feels the
 * weather: sad in the rain, happy in sunshine and snow (see {@link MoodOverlay}). At night it mostly sleeps: it rests
 * asleep, peeks around now and then, and wakes gently only for the quiet acts (see {@link Trick#quiet()}). Pure Java
 * and deterministic for a given {@link Random}. It keeps state between frames, so ask it for frames in time order.
 * Not thread safe: call it from the drawing thread only.
 */
public final class ShowAnimator {
    /** How long the mood takes to hand the eyes to an act and to take them back. */
    static final long CALM_EASE_MS = 500;
    /** How long the house dozes between sleeping and being awake: falling asleep, waking for an act or in the morning. */
    static final long DOZE_MS = 1200;
    /** At night, a rest at least this long has the house peek around half way through it, for {@link #PEEK_MS}. */
    static final long PEEK_IN_RESTS_FROM_MS = 30_000;
    static final long PEEK_MS = 4000;
    private final CasitaAnimator casita;
    private final ShowSchedule schedule;
    private final MoodOverlay mood = new MoodOverlay();
    private ShowProgram program = ShowProgram.DEFAULT;
    private ShowProgram nightProgram = ShowProgram.DEFAULT.atNight();
    private Weather weather = Weather.UNKNOWN;
    private boolean night;
    /** Whether the frames so far were at night, and since when; {@link Long#MIN_VALUE} for since the start. */
    private boolean shownNight;
    private long nightChangedAt = Long.MIN_VALUE;
    private long startedAt = Long.MIN_VALUE;
    private long lastMillis;

    public ShowAnimator(Random random) {
        casita = new CasitaAnimator(random);
        schedule = new ShowSchedule(random);
    }

    /** The acts to pick from and the rest between them, from the next frame on. {@link ShowProgram#DEFAULT} at first. */
    public void setProgram(ShowProgram program) {
        if (program == null) throw new IllegalArgumentException("program is required");
        if (program != this.program) nightProgram = program.atNight();
        this.program = program;
    }

    /** The weather to show and feel, from the next frame on; the house's mood follows it over a second or two. {@link Weather#UNKNOWN} at first. */
    public void setWeather(Weather weather) {
        if (weather == null) throw new IllegalArgumentException("weather is required");
        this.weather = weather;
    }

    /**
     * Whether it is the night's rest, from the next frame on: the house mostly sleeps, with rests {@link
     * ShowProgram#atNight() four times as long} and only the quiet acts. It falls asleep, and in the morning wakes
     * with a hop. Day at first.
     */
    public void setNight(boolean night) { this.night = night; }

    /** The frame at {@code nowMillis}. Advances the animation to that moment. */
    public ShowFrame frameAt(long nowMillis) {
        ShowProgram current = night ? nightProgram : program;
        // After a long gap, such as with the screen off, the show starts over, its clock included (see Clock).
        if (startedAt == Long.MIN_VALUE || nowMillis - lastMillis > ShowSchedule.RESTART_AFTER_MS) {
            startedAt = lastMillis = nowMillis;
            shownNight = night;
            nightChangedAt = Long.MIN_VALUE;
            schedule.restart(nowMillis, current);
        }
        float seconds = Clock.seconds(Math.max(0, nowMillis - startedAt));
        mood.follow(weather, (nowMillis - lastMillis) / 1000f);
        lastMillis = nowMillis;
        ShowFrame.Builder frame = new ShowFrame.Builder().seconds(seconds).sway(sway(seconds)).weather(weather);
        if (weather.hasLightning()) frame.lightning(Lightning.flashAt(seconds), Lightning.strikeAt(seconds));
        ShowSchedule.Cue cue = schedule.cueAt(nowMillis, current, weather.daytime());
        if (night != shownNight) {
            // Night falls or day breaks: a rest starts over as the new one; an act plays to its end first.
            shownNight = night;
            nightChangedAt = nowMillis;
            if (cue.trick == null) {
                schedule.restart(nowMillis, current);
                cue = schedule.cueAt(nowMillis, current, weather.daytime());
            }
        }
        long sinceChange = nightChangedAt == Long.MIN_VALUE ? Long.MAX_VALUE : nowMillis - nightChangedAt;
        if (cue.trick == null) {
            Phase phase = restPhase(cue, sinceChange);
            boolean asleep = phase != Phase.IDLE;
            Pose.Builder pose = casita.poseAt(nowMillis, phase).toBuilder();
            mood.shape(pose, seconds, 1, asleep);
            if (!asleep) {
                mood.hopDuringRest(pose, cue.intoMillis, cue.lengthMillis);
                // Good morning: awake after dozing, with a hop.
                Hop.shape(sinceChange - DOZE_MS, pose);
            }
            return frame.pose(pose.build()).build();
        }
        Act act = cue.trick.act();
        long into = cue.intoMillis;
        Phase phase = act.phaseAt(into);
        // At night the house dozes awake for the act and dozes off again after it.
        if (night && (into < DOZE_MS || cue.lengthMillis - into < DOZE_MS)) phase = Phase.DOZING;
        Pose.Builder pose = casita.poseAt(nowMillis, phase, act.levelAt(into), MouthDrive.VOICE_LEVEL).toBuilder();
        act.shape(into, pose);
        float calm = 1 - Easing.window(into, cue.lengthMillis, CALM_EASE_MS, CALM_EASE_MS);
        mood.shape(pose, seconds, calm, false);
        return frame.trick(cue.trick).pose(pose.build()).shootingStar(act.shootingStarAt(into)).build();
    }

    /**
     * What the house does while resting: by day it is awake; at night it sleeps and peeks around half way through a
     * long rest. Right after night falls or day breaks it dozes for a moment.
     */
    private Phase restPhase(ShowSchedule.Cue cue, long sinceChange) {
        if (sinceChange < DOZE_MS) return Phase.DOZING;
        if (!night) return Phase.IDLE;
        long peekAt = cue.lengthMillis / 2;
        boolean peeking = cue.lengthMillis >= PEEK_IN_RESTS_FROM_MS && cue.intoMillis >= peekAt && cue.intoMillis < peekAt + PEEK_MS;
        return peeking ? Phase.DOZING : Phase.SLEEPING;
    }

    private static float sway(float seconds) {
        return 2 * DriftPath.xAt(seconds) - 1;
    }
}
