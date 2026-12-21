// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * What the screensaver's show plays when. It starts with a rest, then plays a random act of the program, rests again
 * and so on; two acts in a row differ whenever more than one may play. Which acts may play, and how long the rests
 * last, follows the show mode: the usual show, the dances while music plays, or the night rest. An act that has begun
 * plays to its end even if the program or the show mode changes meanwhile; a rest starts over in the new show mode.
 * During the night rest the house sleeps through its rests, peeks around now and then and dozes awake for the quiet
 * acts; when the night rest begins or ends it dozes, and in the morning it then wakes with a hop, both counted from
 * the end of an act that plays on, and neither when the change is undone before that act ends (see {@link
 * NightRest}). Acts that need the night sky wait until its stars are out, by the sun as shown, which glides to where
 * it should stand (see {@link SunGlide}); acts that show a mood wait for weather that brings it. After a long gap, such
 * as with the screen off, the show starts over, its clock included. Pure Java and deterministic for a given {@link
 * Random}. Ask it in time order. Not thread safe.
 */
final class ShowSchedule {
    /**
     * After a gap longer than this, such as with the screen off, the show starts over with a rest instead of catching
     * up.
     */
    static final long RESTART_AFTER_MS = 60_000;
    /** Each rest is the show mode's rest length times 0.7 to 1.3. */
    static final float REST_SPREAD = 0.3f;
    /**
     * During the night rest the rests are this many times as long as the program's, and at least {@link
     * #MIN_NIGHT_REST_MS}.
     */
    static final int NIGHT_REST_FACTOR = 4;
    static final long MIN_NIGHT_REST_MS = 60_000;
    /**
     * While music plays the rests are this many times as short as the program's, and at least {@link
     * #MIN_MUSIC_REST_MS}.
     */
    static final int MUSIC_REST_DIVISOR = 4;
    static final long MIN_MUSIC_REST_MS = 2_000;

    /**
     * What the show plays at one moment: a rest when {@link #trick} is null, or an act; how far into it and how long it
     * lasts; what the house does; and the show's clock and sun at that moment. Immutable.
     */
    static final class Cue {
        private final float seconds;
        private final float stepSeconds;
        private final SunPosition sun;
        private final Trick trick;
        private final long intoMillis;
        private final long lengthMillis;
        private final Phase phase;
        private final long intoMorningHopMillis;
        private final boolean dancesToMusic;

        private Cue(float seconds, float stepSeconds, SunPosition sun, Trick trick, long intoMillis, long lengthMillis,
                Phase phase, long intoMorningHopMillis, boolean dancesToMusic) {
            this.seconds = seconds;
            this.stepSeconds = stepSeconds;
            this.sun = sun;
            this.trick = trick;
            this.intoMillis = intoMillis;
            this.lengthMillis = lengthMillis;
            this.phase = phase;
            this.intoMorningHopMillis = intoMorningHopMillis;
            this.dancesToMusic = dancesToMusic;
        }

        /** Seconds since the show last started, for loops that should not restart with each act; see {@link Clock}. */
        float seconds() { return seconds; }

        /** How far the show moved on since the cue asked before, in seconds; 0 when the show starts over. */
        float stepSeconds() { return stepSeconds; }

        /** Where the sun stands as shown: gliding toward where it should, or there. */
        SunPosition sun() { return sun; }

        /** The act that plays, or null while the house rests. */
        Trick trick() { return trick; }

        /** Whether the house rests: no act plays. */
        boolean isRest() { return trick == null; }

        /** How long the rest or the act has been going. */
        long intoMillis() { return intoMillis; }

        /** How long the rest or the act lasts in all. */
        long lengthMillis() { return lengthMillis; }

        /**
         * What the house plays. During an act: the act's own phase, but {@link Phase#DOZING} over its first and last
         * {@link NightRest#DOZE_MS} during the night rest. During a rest: {@link Phase#IDLE} without the night rest,
         * {@link Phase#SLEEPING} during it, and {@link Phase#DOZING} while it peeks around halfway through a long rest
         * and right after the night rest begins or ends.
         */
        Phase phase() { return phase; }

        /**
         * How far into the morning hop the resting house is, for {@link Hop#shape(long, Pose.Builder)}; negative when
         * no hop is under way, as always during an act.
         */
        long intoMorningHopMillis() { return intoMorningHopMillis; }

        /** Whether the show plays the dances to music, when the house bops along between them. */
        boolean dancesToMusic() { return dancesToMusic; }
    }

    /** The show mode: which acts may play and how long the rests last. */
    private enum ShowMode {
        /** The usual show: every act but those that need music, with the program's rests. */
        USUAL {
            @Override boolean allows(Trick trick) { return !trick.musicRole().needsMusic(); }
            @Override long restMillis(long programRestMillis) { return programRestMillis; }
        },
        /**
         * Music plays and a dance is on: only the dances, with rests {@link ShowSchedule#MUSIC_REST_DIVISOR} times
         * as short as the program's, but at least {@link ShowSchedule#MIN_MUSIC_REST_MS}.
         */
        MUSIC {
            @Override boolean allows(Trick trick) { return trick.musicRole().dances(); }
            @Override long restMillis(long programRestMillis) {
                return Math.max(MIN_MUSIC_REST_MS, programRestMillis / MUSIC_REST_DIVISOR);
            }
        },
        /**
         * The night rest, through music too: only the quiet acts, with rests {@link ShowSchedule#NIGHT_REST_FACTOR}
         * times as long as the program's, but at least {@link ShowSchedule#MIN_NIGHT_REST_MS}.
         */
        NIGHT_REST {
            @Override boolean allows(Trick trick) {
                return !trick.musicRole().needsMusic() && trick.playsDuringNightRest();
            }
            @Override long restMillis(long programRestMillis) {
                return Math.max(MIN_NIGHT_REST_MS, programRestMillis * NIGHT_REST_FACTOR);
            }
        };

        /** Whether {@code trick} may play in this show mode. */
        abstract boolean allows(Trick trick);

        /** The rest length of this show mode for a program whose rest is {@code programRestMillis}. */
        abstract long restMillis(long programRestMillis);
    }

    private final Random random;
    private final NightRest nightRest = new NightRest();
    private final SunGlide sunGlide = new SunGlide();

    private ShowProgram program = ShowProgram.DEFAULT;
    private boolean programHasDance = hasDance(program);
    private boolean nightRestOn;
    private boolean musicPlaying;
    private SunPosition sun = SunPosition.TYPICAL_NIGHT;
    private Weather weather = Weather.UNKNOWN;

    private boolean started;
    private long showStartedAt;
    private long lastMillis;

    /** The act that plays, or null while resting, and the act before it. */
    private Trick playing;
    private Trick last;
    /** When the current rest or act began and when it ends. */
    private long cueFrom;
    private long cueEndsAt;
    /** The show mode the current rest was drawn for. */
    private ShowMode restShowMode;

    ShowSchedule(Random random) { this.random = random; }

    /** The acts to pick from and the rest between them, from the next cue on. {@link ShowProgram#DEFAULT} at first. */
    void setProgram(ShowProgram program) {
        if (program == this.program) return;
        this.program = program;
        programHasDance = hasDance(program);
    }

    /** Whether the night rest is on, from the next cue on. Off at first. */
    void setNightRest(boolean on) { nightRestOn = on; }

    /** Whether music plays, from the next cue on. Off at first. */
    void setMusicPlaying(boolean musicPlaying) { this.musicPlaying = musicPlaying; }

    /**
     * Where the sun should stand, from the next cue on; the shown sun glides there. {@link SunPosition#TYPICAL_NIGHT}
     * at first.
     */
    void setSun(SunPosition sun) { this.sun = sun; }

    /** The weather the next acts must {@link Trick#suits suit}, from the next cue on. {@link Weather#UNKNOWN} at first. */
    void setWeather(Weather weather) { this.weather = weather; }

    /**
     * What the show plays at {@code uptimeMillis}, a monotonic clock in milliseconds; moves the show on to that moment.
     * {@link Cue#stepSeconds()} counts from the cue asked before. Ask in time order.
     */
    Cue cueAt(long uptimeMillis) {
        ShowMode showMode = showMode();
        if (!started || uptimeMillis - lastMillis > RESTART_AFTER_MS) startOver(uptimeMillis, showMode);
        float seconds = Clock.seconds(Math.max(0, uptimeMillis - showStartedAt));
        float stepSeconds = (uptimeMillis - lastMillis) / 1000f;
        SunPosition shownSun = sunGlide.follow(sun, stepSeconds);
        boolean withoutNightSky = !shownSun.hasNightSky();
        lastMillis = uptimeMillis;
        advanceTo(uptimeMillis, showMode, withoutNightSky);
        // A change of the night rest counts from now when the house rests, from the act's end when one plays on.
        nightRest.update(nightRestOn, uptimeMillis, playing == null ? uptimeMillis : cueEndsAt);
        // When the show mode changes during a rest, the rest starts over in the new one; an act plays to its end first.
        // A rest that began in this cue, after an act or after a rest when no act may play, is already drawn for it.
        if (playing == null && restShowMode != showMode) rest(uptimeMillis, showMode);
        long intoMillis = uptimeMillis - cueFrom, lengthMillis = cueEndsAt - cueFrom;
        Phase phase = playing == null
                ? nightRest.restPhase(uptimeMillis, intoMillis, lengthMillis)
                : nightRest.actPhase(playing.act().phaseAt(intoMillis), intoMillis, lengthMillis);
        long intoMorningHop = playing == null ? nightRest.intoMorningHopMillis(uptimeMillis) : -1;
        return new Cue(seconds, stepSeconds, shownSun, playing, intoMillis, lengthMillis, phase, intoMorningHop,
                showMode == ShowMode.MUSIC);
    }

    /**
     * The show mode to play. The night rest goes first, whether music plays or not: the house sleeps through it.
     * Otherwise the dances while music plays and the program has one; without a dance music changes nothing.
     */
    private ShowMode showMode() {
        if (nightRestOn) return ShowMode.NIGHT_REST;
        return musicPlaying && programHasDance ? ShowMode.MUSIC : ShowMode.USUAL;
    }

    /** Starts the show over at {@code uptimeMillis}: its clock, the night rest, the sun and a rest. */
    private void startOver(long uptimeMillis, ShowMode showMode) {
        started = true;
        showStartedAt = lastMillis = uptimeMillis;
        nightRest.reset(nightRestOn);
        sunGlide.reset(sun);
        rest(uptimeMillis, showMode);
    }

    /** Moves on through the rests and acts that ended by {@code uptimeMillis}. */
    private void advanceTo(long uptimeMillis, ShowMode showMode, boolean withoutNightSky) {
        while (uptimeMillis >= cueEndsAt) {
            if (playing != null) {
                last = playing;
                rest(cueEndsAt, showMode);
            } else {
                Trick next = pick(showMode, withoutNightSky);
                if (next == null) {
                    rest(cueEndsAt, showMode);
                } else {
                    playing = next;
                    cueFrom = cueEndsAt;
                    cueEndsAt = cueFrom + next.durationMillis();
                }
            }
        }
    }

    private void rest(long fromMillis, ShowMode showMode) {
        playing = null;
        restShowMode = showMode;
        cueFrom = fromMillis;
        float spread = 1 + REST_SPREAD * (2 * random.nextFloat() - 1);
        cueEndsAt = fromMillis + Math.max(1, (long) (showMode.restMillis(program.restMillis()) * spread));
    }

    /**
     * A random act of the program that the show mode allows and that suits the sky and the weather, not the last one if
     * there is another; null when there is none.
     */
    private Trick pick(ShowMode showMode, boolean withoutNightSky) {
        List<Trick> choices = new ArrayList<>();
        for (Trick trick : program.tricks()) {
            if (showMode.allows(trick) && trick.suits(weather) && !(withoutNightSky && trick.needsNightSky())) choices.add(trick);
        }
        if (choices.size() > 1) choices.remove(last);
        return choices.isEmpty() ? null : choices.get(random.nextInt(choices.size()));
    }

    private static boolean hasDance(ShowProgram program) {
        for (Trick trick : program.tricks()) if (ShowMode.MUSIC.allows(trick)) return true;
        return false;
    }
}
