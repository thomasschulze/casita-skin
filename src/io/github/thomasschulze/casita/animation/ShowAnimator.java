// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

import io.github.thomasschulze.casita.animation.Pixelguy.Hair;
import java.util.Random;

/**
 * Animates the screensaver: in its pauses the house breathes, blinks and looks about as it does in the voice skin,
 * and now and then it plays one of the program's acts. The whole house sways slowly from side to side, the sun or the moon
 * moves now and then (see {@link SkyBodyMotion}), and the house feels the weather: in the rain it now and then plays a sad
 * act, in sunshine and snow a happy one, and it flinches at lightning (see {@link WeatherOverlay}); the rain makes it wet (see {@link WetnessFollower}) and snow gathers on it (see {@link SnowFollower}), and fog leaves mist (see {@link MistFollower}). During the night rest it mostly sleeps (see {@link #setNightRest}): it sleeps
 * through its pauses, peeks around now and then, and wakes gently only for the quiet acts (see {@link
 * Act#playsDuringNightRest()}). While music plays and a dance is on it dances (see {@link #setMusicPlaying}): it
 * plays only the dances, with short pauses, and bops along between them (see {@link MusicBop}); the acts that {@link
 * MusicRole#needsMusic() need music} play only then. Pure Java and deterministic for a given {@link Random}. It keeps
 * state between frames, so ask it for frames in time order. Not thread safe: call it from the drawing thread only.
 */
public final class ShowAnimator {
    /** How long the bop to music takes to give way to an act and to come back. */
    static final long CALM_EASE_MS = 500;
    private final CasitaAnimator casita;
    private final ShowSchedule schedule;
    private final WeatherOverlay weatherOverlay = new WeatherOverlay();
    private final MusicBop bop = new MusicBop();
    private final FollowThrough followThrough = new FollowThrough();
    private final HairSwing hairSwing = new HairSwing();
    /** The frame's pose, refilled every frame, so each frame builds only the one pose it shows. */
    private final Pose.Builder pose = new Pose.Builder();
    private final WetnessFollower wetness = new WetnessFollower();
    private final SnowFollower snow = new SnowFollower();
    private Bouts hailing = Bouts.settled(false), blowing = Bouts.settled(false);
    private final MistFollower mist = new MistFollower();
    private Weather weather = Weather.UNKNOWN;
    private MoonPhase moon = MoonPhase.WANING_CRESCENT;
    private TimeOfYear timeOfYear = TimeOfYear.NONE;

    public ShowAnimator(Random random) {
        casita = new CasitaAnimator(random);
        schedule = new ShowSchedule(random);
    }

    /** The acts to pick from and the pause between them, from the next frame on. {@link ShowProgram#DEFAULT} at first. */
    public void setProgram(ShowProgram program) {
        if (program == null) throw new IllegalArgumentException("program is required");
        schedule.setProgram(program);
    }

    /**
     * The weather to show and feel, from the next frame on: the acts that show a mood play only in weather that brings it,
     * though one that is playing ends first. {@link Weather#UNKNOWN} at first.
     */
    public void setWeather(Weather weather) {
        if (weather == null) throw new IllegalArgumentException("weather is required");
        this.weather = weather;
        schedule.setWeather(weather);
    }

    /**
     * Where the sun stands, from the next frame on, whatever the weather: the sky's colors, the sun's height and the
     * stars follow it. A sun far from the last one glides there within a few seconds (see {@link SunGlide}); when the
     * show starts it stands there at once. Until the {@link SunPosition#hasNightSky() night sky is out} acts that
     * {@link Act#needsNightSky() need it} are not picked. {@link SunPosition#TYPICAL_NIGHT} at first.
     */
    public void setSun(SunPosition sun) {
        if (sun == null) throw new IllegalArgumentException("sun is required");
        schedule.setSun(sun);
    }

    /**
     * The moon's phase to show, from the next frame on. It turns so slowly that nothing glides: a phase far from the last
     * one, as after the device's clock was set, shows at once. {@link MoonPhase#WANING_CRESCENT} at first.
     */
    public void setMoon(MoonPhase moon) {
        if (moon == null) throw new IllegalArgumentException("moon is required");
        this.moon = moon;
    }

    /**
     * Where the year stands, from the next frame on. The seasons pass so slowly that nothing glides: a date far from the
     * last one, as after the device's clock was set, shows at once. {@link TimeOfYear#NONE} at first.
     */
    public void setTimeOfYear(TimeOfYear timeOfYear) {
        if (timeOfYear == null) throw new IllegalArgumentException("timeOfYear is required");
        this.timeOfYear = timeOfYear;
    }

    /** Shorthand for {@link #setSun} with the {@link SunPosition#typical typical sun} of a day or a night. */
    public void setDaylight(Daylight daylight) {
        if (daylight == null) throw new IllegalArgumentException("daylight is required");
        setSun(SunPosition.typical(daylight));
    }

    /**
     * Whether the night rest is on, from the next frame on: the house mostly sleeps, with pauses four times as long, but
     * at least a minute, and only the acts that {@link Act#playsDuringNightRest() play during it}. It falls asleep,
     * and when the night rest ends wakes with a hop. An act that is playing ends first: the dozing off begins
     * over its last {@link NightRest#DOZE_MS}, and the waking and the hop follow it. Off at first.
     */
    public void setNightRest(boolean nightRest) { schedule.setNightRest(nightRest); }

    /**
     * Whether music plays, from the next frame on. While it does, the house plays only the acts that are {@link
     * MusicRole#dances() dances}, with pauses a quarter as long, but at least two seconds, and bops along in between;
     * the acts that {@link MusicRole#needsMusic() need music} play only then. If no dance is on, music changes nothing.
     * When the music starts or stops during a pause, the pause starts over as the new kind; an act that is playing ends
     * first. The night rest goes before music: the house sleeps through it. Off at first.
     */
    public void setMusicPlaying(boolean musicPlaying) { schedule.setMusicPlaying(musicPlaying); }

    /**
     * The frame at {@code uptimeMillis}, a monotonic clock in milliseconds such as the time since the device booted,
     * not the wall clock, so a change of time or time zone does not jolt the show. Advances the animation to that moment.
     */
    public ShowFrame frameAt(long uptimeMillis) {
        // What plays when, the show's clock and the sun as shown; after a long gap, such as with the screen off, the
        // show starts over, its clock included (see Clock). The cue comes before the pose: both draw from the same
        // Random, so this order fixes the show for a seed.
        ShowSchedule.Cue cue = schedule.cueAt(uptimeMillis);
        float seconds = cue.seconds();
        weatherOverlay.follow(weather, cue.stepSeconds());
        bop.follow(cue.dancesToMusic(), cue.stepSeconds());
        ShowFrame.Builder frame = new ShowFrame.Builder().seconds(seconds).sway(sway(seconds)).weather(weather)
                .sun(cue.sun()).moon(moon).timeOfYear(timeOfYear).skyBodyMotion(SkyBodyMotion.at(seconds));
        if (weather.hasLightning()) frame.lightning(Lightning.flashAt(seconds), Lightning.strikeAt(seconds));
        Phase phase = cue.phase();
        boolean asleep = asleep(phase);
        casita.setActing(!cue.isPause());
        if (cue.isPause()) {
            casita.poseInto(uptimeMillis, phase, 0, MouthDrive.VOICE_LEVEL, pose);
            weatherOverlay.shape(pose, seconds, 0, asleep);
            bop.shape(pose, seconds, 1, asleep);
            if (!asleep) Hop.shape(cue.intoMorningHopMillis(), pose);
            followThrough.apply(uptimeMillis, pose);
            return weathered(frame, cue, pose.build(), Pixelguy.NONE, false).build();
        }
        Choreography choreography = cue.act().choreography();
        long into = cue.intoMillis();
        casita.poseInto(uptimeMillis, phase, choreography.levelAt(into), MouthDrive.VOICE_LEVEL, pose);
        choreography.shape(into, pose);
        float calm = 1 - Easing.window(into, cue.lengthMillis(), CALM_EASE_MS, CALM_EASE_MS);
        weatherOverlay.shape(pose, seconds, choreography.flakeGazeAt(into), asleep);
        bop.shape(pose, seconds, calm, asleep);
        followThrough.apply(uptimeMillis, pose);
        Pixelguy guy = choreography.pixelguyAt(into);
        Parachute chute = choreography.parachuteAt(into);
        Hair hair = hairSwing.at(choreography, into);
        SportsCar car = choreography.sportsCarAt(into);
        boolean inTheCar = car.showing() && !guy.showing() && car.crash().driver() != CarCrash.Driver.NOBODY;
        return weathered(frame, cue, pose.build(), guy, chute.sheltering() || inTheCar).act(cue.act())
                .shootingStar(choreography.shootingStarAt(into)).pixelguy(guy.withHair(hair))
                .rope(choreography.ropeAt(into)).parachute(chute).spell(choreography.spellAt(into)).sportsCar(car.withHair(hair))
                .otherCar(choreography.otherCarAt(into)).build();
    }

    /** Puts the house in {@code shown} into {@code frame} with what the weather has left on it by then, and on {@code guy}, {@code sheltered} under his parachute or in his car. */
    private ShowFrame.Builder weathered(ShowFrame.Builder frame, ShowSchedule.Cue cue, Pose shown, Pixelguy guy, boolean sheltered) {
        float seconds = cue.seconds(), step = cue.stepSeconds();
        hailing = hailing.then(weather == Weather.HAIL, seconds, step);
        blowing = blowing.then(weather == Weather.WINDY, seconds, step);
        return frame.pose(shown).hailing(hailing).blowing(blowing).mist(mist.follow(weather, seconds, step)).wetness(wetness.follow(weather, seconds, step, shown)).snowCover(snow.follow(weather, seconds, step, shown, guy, sheltered));
    }

    /** Whether the house sleeps or dozes in {@code phase}, when it only stirs at lightning and does not bop. */
    private static boolean asleep(Phase phase) {
        return phase == Phase.SLEEPING || phase == Phase.DOZING;
    }

    private static float sway(float seconds) {
        return 2 * DriftPath.xAt(seconds) - 1;
    }
}
