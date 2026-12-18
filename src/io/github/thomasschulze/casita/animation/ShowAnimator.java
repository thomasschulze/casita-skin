// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

import java.util.Random;

/**
 * Animates the screensaver: the house rests as it does in the voice skin, breathing, blinking and looking about, and
 * now and then plays one of the program's acts. The whole house sways slowly from side to side, the sun or the moon
 * moves now and then (see {@link SkyBodyMotion}), and the house feels the weather: sad in the rain, happy in sunshine
 * and snow (see {@link MoodOverlay}). During the night rest it mostly sleeps (see {@link NightRest}): it rests asleep,
 * peeks around now and then, and wakes gently only for the quiet acts (see {@link Trick#playsDuringNightRest()}).
 * While music plays and a dance is on it dances: it plays only the dances, with short rests, and bops along between
 * them (see {@link MusicBop}); the acts that {@link MusicRole#needsMusic() need music} play only then.
 * Pure Java and deterministic for a given {@link Random}. It keeps state between frames, so ask it for frames in time
 * order. Not thread safe: call it from the drawing thread only.
 */
public final class ShowAnimator {
    /** How long the mood takes to hand the eyes to an act and to take them back. */
    static final long CALM_EASE_MS = 500;
    private final CasitaAnimator casita;
    private final ShowSchedule schedule;
    private final MoodOverlay mood = new MoodOverlay();
    private final MusicBop bop = new MusicBop();
    /** The frame's pose, refilled every frame, so each frame builds only the one pose it shows. */
    private final Pose.Builder pose = new Pose.Builder();
    private ShowRepertoire repertoire = new ShowRepertoire(ShowProgram.DEFAULT);
    private Weather weather = Weather.UNKNOWN;
    private SunPosition sun = SunPosition.TYPICAL_NIGHT;
    private final SunGlide sunGlide = new SunGlide();
    private final NightRest nightRest = new NightRest();
    private boolean nightRestWanted;
    private boolean musicPlaying;
    /** The kind of show the frame before played, or null before the first frame. */
    private ShowMode lastMode;
    private long startedAt = Long.MIN_VALUE;
    private long lastMillis;

    public ShowAnimator(Random random) {
        casita = new CasitaAnimator(random);
        schedule = new ShowSchedule(random);
    }

    /** The acts to pick from and the rest between them, from the next frame on. {@link ShowProgram#DEFAULT} at first. */
    public void setProgram(ShowProgram program) {
        if (program == null) throw new IllegalArgumentException("program is required");
        if (program != repertoire.program()) repertoire = new ShowRepertoire(program);
    }

    /** The weather to show and feel, from the next frame on; the house's mood follows it over a second or two. {@link Weather#UNKNOWN} at first. */
    public void setWeather(Weather weather) {
        if (weather == null) throw new IllegalArgumentException("weather is required");
        this.weather = weather;
    }

    /**
     * Where the sun stands, from the next frame on, whatever the weather: the sky's colors, the sun's height and the
     * stars follow it. A sun far from the last one glides there within a few seconds (see {@link SunGlide}); when the
     * show starts it stands there at once. Until the {@link SunPosition#hasNightSky() night sky is out} acts that
     * {@link Trick#needsNightSky() need it} are not picked. {@link SunPosition#TYPICAL_NIGHT} at first.
     */
    public void setSun(SunPosition sun) {
        if (sun == null) throw new IllegalArgumentException("sun is required");
        this.sun = sun;
    }

    /** Shorthand for {@link #setSun} with the {@link SunPosition#typical typical sun} of a day or a night. */
    public void setDaylight(Daylight daylight) {
        if (daylight == null) throw new IllegalArgumentException("daylight is required");
        setSun(SunPosition.typical(daylight));
    }

    /**
     * Whether the night rest is on, from the next frame on: the house mostly sleeps, with rests {@link
     * ShowProgram#forNightRest() four times as long, but at least a minute,} and only the acts that {@link
     * Trick#playsDuringNightRest() play during it}. It falls asleep, and when the night rest ends wakes with a hop. An
     * act that is playing ends first, and the dozing off, or the waking and the hop, follow it. Off at first.
     */
    public void setNightRest(boolean nightRest) { nightRestWanted = nightRest; }

    /**
     * Whether music plays, from the next frame on. While it does, the house plays only the acts that are {@link
     * MusicRole#dances() dances}, with {@link ShowProgram#forMusic() rests a quarter as long, but at least two
     * seconds,} and bops along in between; the acts that {@link MusicRole#needsMusic() need music} play only then. If no
     * dance is on, music changes nothing. When the music starts or stops during a rest, the rest starts over as the new
     * kind; an act that is playing ends first. The night rest goes before music: the house sleeps through it. Off at
     * first.
     */
    public void setMusicPlaying(boolean musicPlaying) { this.musicPlaying = musicPlaying; }

    /**
     * The frame at {@code uptimeMillis}, a monotonic clock in milliseconds such as the time since the device booted,
     * not the wall clock, so a change of time or time zone does not jolt the show. Advances the animation to that moment.
     */
    public ShowFrame frameAt(long uptimeMillis) {
        ShowMode mode = repertoire.modeFor(nightRestWanted, musicPlaying);
        ShowProgram current = repertoire.programFor(mode);
        // After a long gap, such as with the screen off, the show starts over, its clock included (see Clock).
        if (startedAt == Long.MIN_VALUE || uptimeMillis - lastMillis > ShowSchedule.RESTART_AFTER_MS) {
            startedAt = lastMillis = uptimeMillis;
            nightRest.reset(nightRestWanted);
            sunGlide.reset(sun);
            schedule.restart(uptimeMillis, current);
            lastMode = mode;
        }
        float seconds = Clock.seconds(Math.max(0, uptimeMillis - startedAt));
        float dtSeconds = (uptimeMillis - lastMillis) / 1000f;
        followOverlays(mode, dtSeconds);
        SunPosition shownSun = sunGlide.follow(sun, dtSeconds);
        // Acts that need the night sky wait until its stars are out, not merely until sunset.
        boolean noNightSky = !shownSun.hasNightSky();
        lastMillis = uptimeMillis;
        ShowFrame.Builder frame = new ShowFrame.Builder().seconds(seconds).sway(sway(seconds)).weather(weather).sun(shownSun)
                .skyBodyMotion(SkyBodyMotion.at(seconds));
        if (weather.hasLightning()) frame.lightning(Lightning.flashAt(seconds), Lightning.strikeAt(seconds));
        ShowSchedule.Cue cue = schedule.cueAt(uptimeMillis, current, noNightSky);
        // When the night rest or the music begins or ends, a rest starts over as the new kind. An act plays to its end
        // first, and the change counts from there, so the house still dozes off, or wakes with a hop, once the act is over.
        long dozeFrom = cue.isRest() ? uptimeMillis : uptimeMillis + cue.remainingMillis();
        // The night rest's own bookkeeping; it switches exactly when the mode turns to or from the night rest.
        nightRest.update(nightRestWanted, uptimeMillis, dozeFrom);
        boolean modeChanged = mode != lastMode;
        lastMode = mode;
        if (modeChanged && cue.isRest()) {
            schedule.restart(uptimeMillis, current);
            cue = schedule.cueAt(uptimeMillis, current, noNightSky);
        }
        if (cue.isRest()) {
            Phase phase = nightRest.restPhase(uptimeMillis, cue.intoMillis, cue.lengthMillis);
            boolean asleep = asleep(phase);
            casita.poseInto(uptimeMillis, phase, 0, MouthDrive.VOICE_LEVEL, pose);
            shapeOverlays(seconds, 1, asleep);
            if (!asleep) {
                mood.hopDuringRest(pose, cue.intoMillis, cue.lengthMillis);
                nightRest.morningHop(pose, uptimeMillis);
            }
            return frame.pose(pose.build()).build();
        }
        Act act = cue.trick.act();
        long into = cue.intoMillis;
        Phase phase = nightRest.actPhase(act.phaseAt(into), into, cue.lengthMillis);
        casita.poseInto(uptimeMillis, phase, act.levelAt(into), MouthDrive.VOICE_LEVEL, pose);
        act.shape(into, pose);
        float calm = 1 - Easing.window(into, cue.lengthMillis, CALM_EASE_MS, CALM_EASE_MS);
        shapeOverlays(seconds, calm, asleep(phase));
        return frame.trick(cue.trick).pose(pose.build()).shootingStar(act.shootingStarAt(into)).build();
    }

    /** Moves what lies over the house's pose, the weather's mood and the bop to music, {@code dtSeconds} on in {@code mode}. */
    private void followOverlays(ShowMode mode, float dtSeconds) {
        mood.follow(weather, dtSeconds);
        bop.follow(mode == ShowMode.MUSIC, dtSeconds);
    }

    /** Lays the weather's mood and the bop to music over the frame's pose, as {@link MoodOverlay#shape} says. */
    private void shapeOverlays(float seconds, float calm, boolean asleep) {
        mood.shape(pose, seconds, calm, asleep);
        bop.shape(pose, seconds, calm, asleep);
    }

    /** Whether the house sleeps or dozes in {@code phase}, when the weather's mood shows only a little. */
    private static boolean asleep(Phase phase) {
        return phase == Phase.SLEEPING || phase == Phase.DOZING;
    }

    private static float sway(float seconds) {
        return 2 * DriftPath.xAt(seconds) - 1;
    }
}
