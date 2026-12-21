// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/** The show's schedule, asked only as the animator asks it: its conditions set, then one cue per moment. */
public final class ShowScheduleTest {
    public static void main(String[] args) {
        restsFirstThenPlaysWithinTheRest();
        playsOnlyTheProgramsActsWithoutRepeats();
        restsAllAlongWithoutActs();
        followsAProgramChangeAfterTheCurrentAct();
        startsOverAfterALongGap();
        theSunStandsAtOnceAtFirstThenGlides();
        actsThatNeedTheNightSkyWaitForTheStars();
        moodActsPlayOnlyInTheirWeather();
        aMoodActPlaysToItsEndWhenTheWeatherChanges();
        noMoodActPlaysToMusicOrDuringTheNightRest();
        restsWhileTheOnlyActDoesNotSuitTheWeather();
        theUsualShowLeavesOutWhatNeedsMusic();
        withMusicOnlyTheDancesPlay();
        withoutDancesMusicChangesNothing();
        theNightRestPlaysOnlyTheQuietActsThroughMusic();
        restsLastAsLongAsTheKindOfShowSays();
        aRestStartsOverWhenTheKindOfShowChanges();
        anActPlaysToItsEndWhenTheKindOfShowChanges();
        aShowModeChangeAsAnActEndsDrawsOneRest();
        startsAsleepAtNightAndAwakeByDay();
        sleepsAndPeeksInLongRests();
        dozesAtTheEdgesOfAnActAtNight();
        dozesAfterAChangeAndHopsInTheMorning();
        countsAChangeFromTheEndOfAnAct();
        dropsAChangeUndoneDuringAnAct();
        keepsTheNightWhenAMorningIsUndoneDuringAnAct();
        System.out.println("ShowScheduleTest passed");
    }

    static ShowSchedule schedule(long seed, ShowProgram program) {
        ShowSchedule schedule = new ShowSchedule(new Random(seed));
        schedule.setProgram(program);
        return schedule;
    }

    static ShowProgram program(long restMillis, Trick... tricks) {
        return new ShowProgram(tricks.length == 0 ? EnumSet.noneOf(Trick.class) : EnumSet.of(tricks[0], tricks), restMillis);
    }

    /** The acts that start in {@code minutes} from {@code fromMs}, in order. */
    /** The acts that are dances, which the show plays while music plays. */
    static Set<Trick> dances() {
        Set<Trick> dances = EnumSet.noneOf(Trick.class);
        for (Trick trick : Trick.values()) if (trick.musicRole().dances()) dances.add(trick);
        return dances;
    }

    static List<Trick> acts(ShowSchedule schedule, long fromMs, int minutes) {
        List<Trick> played = new ArrayList<>();
        Trick previous = null;
        for (long ms = fromMs; ms < fromMs + minutes * 60_000L; ms += 100) {
            Trick now = schedule.cueAt(ms).trick();
            if (now != null && now != previous) played.add(now);
            previous = now;
        }
        return played;
    }

    /** The lengths of the rests that begin in {@code minutes} from {@code fromMs}. */
    static List<Long> rests(ShowSchedule schedule, long fromMs, int minutes) {
        List<Long> rests = new ArrayList<>();
        boolean resting = false;
        for (long ms = fromMs; ms < fromMs + minutes * 60_000L; ms += 100) {
            ShowSchedule.Cue cue = schedule.cueAt(ms);
            if (cue.isRest() && (!resting || cue.intoMillis() < 100)) rests.add(cue.lengthMillis());
            resting = cue.isRest();
        }
        return rests;
    }

    /** Asks every 10 ms from {@code fromMs} until an act plays and returns when that is. */
    static long nextActAt(ShowSchedule schedule, long fromMs) {
        long ms = fromMs;
        while (schedule.cueAt(ms).isRest()) ms += 10;
        return ms;
    }

    static void restsFirstThenPlaysWithinTheRest() {
        for (int seed = 0; seed < 20; seed++) {
            ShowSchedule schedule = schedule(seed, program(10_000, Trick.WINK));
            ShowSchedule.Cue start = schedule.cueAt(0);
            assert start.isRest() && start.intoMillis() == 0 : "the show starts with a rest";
            long first = nextActAt(schedule, 10);
            assert first >= 7000 && first <= 13_010 : "the first act comes after one rest: " + first;
        }
    }

    static void playsOnlyTheProgramsActsWithoutRepeats() {
        ShowProgram program = program(5000, Trick.DANCE, Trick.FLIP, Trick.HICCUP);
        List<Trick> played = acts(schedule(2, program), 0, 30);
        assert played.size() > 50 : played.size();
        assert program.tricks().containsAll(played) : played;
        for (int i = 1; i < played.size(); i++) assert played.get(i) != played.get(i - 1) : "never twice in a row: " + played;
        assert EnumSet.copyOf(played).equals(program.tricks()) : "each comes up: " + played;
        // With one act, it is the only choice, so it may come again.
        assert new HashSet<>(acts(schedule(2, program(5000, Trick.YAWN)), 0, 5)).equals(Collections.singleton(Trick.YAWN));
    }

    static void restsAllAlongWithoutActs() {
        ShowSchedule schedule = schedule(3, program(5000));
        for (long ms = 0; ms < 120_000; ms += 50) assert schedule.cueAt(ms).isRest();
    }

    static void followsAProgramChangeAfterTheCurrentAct() {
        ShowSchedule schedule = schedule(4, ShowProgram.DEFAULT);
        long ms = nextActAt(schedule, 0);
        Trick before = schedule.cueAt(ms).trick();
        schedule.setProgram(program(5000, Trick.WINK));
        // The act that began plays to its end, then only winks follow.
        while (schedule.cueAt(ms).trick() == before && before != Trick.WINK) ms += 50;
        List<Trick> after = acts(schedule, ms, 3);
        assert !after.isEmpty() && new HashSet<>(after).equals(Collections.singleton(Trick.WINK)) : after;
    }

    static void startsOverAfterALongGap() {
        ShowSchedule schedule = schedule(5, program(5000, Trick.WINK));
        long at = nextActAt(schedule, 0);
        ShowSchedule.Cue later = schedule.cueAt(at + ShowSchedule.RESTART_AFTER_MS + 1000);
        assert later.isRest() && later.intoMillis() == 0 : "a restart begins with a rest";
        assert later.seconds() == 0 && later.stepSeconds() == 0 : "the show's clock starts over, without a step";
        ShowSchedule.Cue next = schedule.cueAt(at + ShowSchedule.RESTART_AFTER_MS + 1016);
        assert next.isRest() && next.intoMillis() == 16 : "then on";
        assert Math.abs(next.seconds() - 0.016f) < 1e-4f && Math.abs(next.stepSeconds() - 0.016f) < 1e-6f;
        ShowSchedule.Cue justInTime = schedule.cueAt(at + 2 * ShowSchedule.RESTART_AFTER_MS + 1016);
        assert justInTime.seconds() > 60 && justInTime.stepSeconds() == 60 : "a gap of just the limit catches up";
    }

    static void theSunStandsAtOnceAtFirstThenGlides() {
        assert schedule(4, ShowProgram.DEFAULT).cueAt(0).sun() == SunPosition.TYPICAL_NIGHT : "the night's sun at first";
        SunPosition dawn = SunPosition.rising(-6), noon = SunPosition.setting(40);
        ShowSchedule schedule = schedule(4, ShowProgram.DEFAULT);
        schedule.setSun(dawn);
        assert schedule.cueAt(0).sun().equals(dawn) : "where the show starts, the sun stands at once";
        schedule.setSun(noon);
        SunPosition soon = schedule.cueAt(500).sun();
        assert soon.elevation() > dawn.elevation() && soon.elevation() < noon.elevation() : "on its way: " + soon;
        assert Math.abs(schedule.cueAt(10_000).sun().elevation() - noon.elevation()) < 0.01f : "there";
        schedule.setSun(dawn);
        assert schedule.cueAt(10_000 + ShowSchedule.RESTART_AFTER_MS + 1).sun().equals(dawn) : "after a long gap it stands there at once";
    }

    static void actsThatNeedTheNightSkyWaitForTheStars() {
        ShowSchedule byDay = schedule(8, program(5000, Trick.SHOOTING_STAR, Trick.WINK, Trick.FLIP));
        byDay.setSun(SunPosition.TYPICAL_DAY);
        assert new HashSet<>(acts(byDay, 0, 30)).equals(EnumSet.of(Trick.WINK, Trick.FLIP)) : "no shooting star by day";
        ShowSchedule everything = schedule(8, ShowProgram.DEFAULT);
        everything.setSun(SunPosition.TYPICAL_DAY);
        Set<Trick> byDayAll = EnumSet.noneOf(Trick.class);
        for (Trick trick : Trick.values()) if (!trick.needsNightSky() && !trick.musicRole().needsMusic() && trick.suits(Weather.UNKNOWN)) byDayAll.add(trick);
        assert new HashSet<>(acts(everything, 0, 30)).equals(byDayAll) : "every other act but the moods plays by day";

        ShowSchedule dusk = schedule(9, program(5000, Trick.SHOOTING_STAR, Trick.WINK));
        dusk.setSun(SunPosition.TYPICAL_DAY);
        long ms = 0;
        for (; ms < 5 * 60_000L; ms += 50) dusk.cueAt(ms);
        dusk.setSun(SunPosition.TYPICAL_NIGHT);
        boolean starsSeen = false;
        Trick previous = null;
        for (long end = ms + 10 * 60_000L; ms < end; ms += 50) {
            ShowSchedule.Cue cue = dusk.cueAt(ms);
            boolean starts = cue.trick() == Trick.SHOOTING_STAR && previous != Trick.SHOOTING_STAR;
            assert !starts || cue.sun().hasNightSky() : "a shooting star only once the stars are out: " + cue.sun();
            starsSeen |= starts;
            previous = cue.trick();
        }
        assert starsSeen : "then the shooting star comes";

        ShowSchedule twilight = schedule(8, program(5000, Trick.SHOOTING_STAR));
        twilight.setSun(SunPosition.setting(-1.5f));
        for (ms = 0; ms < 60_000; ms += 50) assert twilight.cueAt(ms).isRest() : "after sunset, but no stars yet: only rests";
        twilight.setSun(SunPosition.setting(-8));
        boolean wished = false;
        for (long end = ms + 30_000; ms < end; ms += 50) wished |= !twilight.cueAt(ms).isRest();
        assert wished : "once the stars are out the shooting star comes";
    }

    /** The house is happy only in sun and snow and sad only in what falls wet or hard; without weather it is neither. */
    static void moodActsPlayOnlyInTheirWeather() {
        Set<Weather> happy = EnumSet.of(Weather.SUNNY, Weather.SNOW);
        Set<Weather> sad = EnumSet.of(Weather.RAIN, Weather.POURING, Weather.STORM, Weather.HAIL, Weather.SLEET);
        for (Weather weather : Weather.values()) {
            ShowSchedule schedule = schedule(17, program(5000, Trick.HAPPY, Trick.SAD, Trick.WINK));
            schedule.setWeather(weather);
            Set<Trick> expected = EnumSet.of(Trick.WINK);
            if (happy.contains(weather)) expected.add(Trick.HAPPY);
            if (sad.contains(weather)) expected.add(Trick.SAD);
            Set<Trick> played = new HashSet<>(acts(schedule, 0, 10));
            assert played.equals(expected) : weather + ": " + played;
            for (Trick trick : Trick.values()) {
                assert trick.suits(weather) == (trick == Trick.HAPPY ? happy : trick == Trick.SAD ? sad : EnumSet.allOf(Weather.class)).contains(weather)
                        : trick + " in " + weather;
            }
        }
        Set<Trick> withoutWeather = new HashSet<>(acts(schedule(17, ShowProgram.DEFAULT), 0, 30));
        assert !withoutWeather.contains(Trick.HAPPY) && !withoutWeather.contains(Trick.SAD) : "no weather at first, so no mood: " + withoutWeather;
    }

    static void aMoodActPlaysToItsEndWhenTheWeatherChanges() {
        ShowSchedule schedule = schedule(18, program(5000, Trick.HAPPY, Trick.SAD));
        schedule.setWeather(Weather.RAIN);
        long found = nextActAt(schedule, 0), end = found - schedule.cueAt(found).intoMillis() + Trick.SAD.durationMillis();
        assert schedule.cueAt(found).trick() == Trick.SAD;
        schedule.setWeather(Weather.SUNNY);
        for (long ms = found; ms < end; ms += 10) assert schedule.cueAt(ms).trick() == Trick.SAD : "the act plays on in the sun, at " + ms;
        assert schedule.cueAt(end).isRest() : "and ends on time";
        assert new HashSet<>(acts(schedule, end, 5)).equals(Collections.singleton(Trick.HAPPY)) : "then the sun makes it happy";
    }

    static void noMoodActPlaysToMusicOrDuringTheNightRest() {
        for (Weather weather : new Weather[] {Weather.SUNNY, Weather.RAIN}) {
            ShowSchedule music = schedule(19, program(5000, Trick.values()));
            music.setWeather(weather);
            music.setMusicPlaying(true);
            assert new HashSet<>(acts(music, 0, 10)).equals(dances()) : "only the dances in " + weather;
            ShowSchedule night = schedule(19, program(5000, Trick.values()));
            night.setWeather(weather);
            night.setNightRest(true);
            assert new HashSet<>(acts(night, 0, 2 * 60)).equals(EnumSet.of(Trick.YAWN, Trick.SHOOTING_STAR)) : "only the quiet acts in " + weather;
        }
    }

    static void restsWhileTheOnlyActDoesNotSuitTheWeather() {
        ShowSchedule schedule = schedule(20, program(5000, Trick.HAPPY));
        schedule.setWeather(Weather.RAIN);
        long ms = 0;
        for (; ms < 2 * 60_000L; ms += 50) assert schedule.cueAt(ms).isRest() : "nothing to be happy about at " + ms;
        schedule.setWeather(Weather.SNOW);
        assert new HashSet<>(acts(schedule, ms, 1)).equals(Collections.singleton(Trick.HAPPY)) : "happy once it snows";
    }

    static void theUsualShowLeavesOutWhatNeedsMusic() {
        Set<Trick> played = new HashSet<>(acts(schedule(10, program(5000, Trick.DANCE_PARTY, Trick.DANCE, Trick.WINK)), 0, 30));
        assert played.equals(EnumSet.of(Trick.DANCE, Trick.WINK)) : "no dance party without music: " + played;
        assert new HashSet<>(acts(schedule(10, program(5000, Trick.DANCE_PARTY)), 0, 10)).isEmpty() : "rests all along instead";
    }

    static void withMusicOnlyTheDancesPlay() {
        ShowSchedule schedule = schedule(11, program(15_000, Trick.values()));
        schedule.setMusicPlaying(true);
        assert schedule.cueAt(0).dancesToMusic() : "the dances to music";
        List<Trick> played = acts(schedule, 0, 10);
        assert EnumSet.copyOf(played).equals(dances()) : "only the dances, all of them: " + played;
        for (int i = 1; i < played.size(); i++) assert played.get(i) != played.get(i - 1) : "they take turns: " + played;
    }

    static void withoutDancesMusicChangesNothing() {
        ShowProgram program = program(5000, Trick.WINK, Trick.FLIP);
        ShowSchedule music = schedule(14, program), silence = schedule(14, program);
        for (long ms = 0; ms < 5 * 60_000L; ms += 16) {
            // The music starts and stops now and then, which restarts no rest here.
            music.setMusicPlaying(ms / 20_000 % 2 == 0);
            ShowSchedule.Cue withMusic = music.cueAt(ms), without = silence.cueAt(ms);
            assert withMusic.trick() == without.trick() && withMusic.intoMillis() == without.intoMillis()
                    && withMusic.lengthMillis() == without.lengthMillis() : "the same show at " + ms;
            assert !withMusic.dancesToMusic();
        }
    }

    static void theNightRestPlaysOnlyTheQuietActsThroughMusic() {
        ShowSchedule schedule = schedule(15, program(15_000, Trick.values()));
        schedule.setNightRest(true);
        schedule.setMusicPlaying(true);
        assert !schedule.cueAt(0).dancesToMusic() : "the night rest goes before music";
        Set<Trick> played = new HashSet<>(acts(schedule, 0, 4 * 60));
        assert played.equals(EnumSet.of(Trick.YAWN, Trick.SHOOTING_STAR)) : "only the quiet acts: " + played;
        for (Trick trick : Trick.values()) assert trick.playsDuringNightRest() == (trick == Trick.YAWN || trick == Trick.SHOOTING_STAR) : trick;
    }

    static void restsLastAsLongAsTheKindOfShowSays() {
        assertRests(15_000, false, false, 15_000, "the program's rest");
        assertRests(15_000, true, false, 3750, "a quarter with music");
        assertRests(5000, true, false, 2000, "but at least two seconds");
        assertRests(120_000, true, false, 30_000, "a quarter of two minutes");
        assertRests(15_000, false, true, 60_000, "at least a minute at night");
        assertRests(30_000, false, true, 120_000, "four times as long at night");
    }

    /** The rests of a show of every act are {@code expected} milliseconds, give or take 30%, and not all alike. */
    static void assertRests(long restMillis, boolean music, boolean nightRest, long expected, String what) {
        ShowSchedule schedule = schedule(16, program(restMillis, Trick.values()));
        schedule.setMusicPlaying(music);
        schedule.setNightRest(nightRest);
        List<Long> rests = rests(schedule, 0, (int) Math.max(10, expected * 20 / 60_000));
        assert rests.size() >= 5 : what + ": " + rests;
        for (long rest : rests) assert rest >= expected * 7 / 10 - 1 && rest <= expected * 13 / 10 : what + ": " + rests;
        assert new HashSet<>(rests).size() > 1 : what + ", at random: " + rests;
    }

    static void aRestStartsOverWhenTheKindOfShowChanges() {
        ShowSchedule schedule = schedule(12, program(60_000, Trick.values()));
        for (long ms = 0; ms < 10_000; ms += 16) assert schedule.cueAt(ms).isRest() : "the first rest lasts 42 seconds or more";
        schedule.setMusicPlaying(true);
        ShowSchedule.Cue cue = schedule.cueAt(10_000);
        assert cue.isRest() && cue.intoMillis() == 0 && cue.lengthMillis() <= 15_000 * 13 / 10 : "a new rest a quarter as long: " + cue.lengthMillis();
        long first = nextActAt(schedule, 10_010);
        assert schedule.cueAt(first).trick().musicRole().dances() : "a dance follows";
    }

    /**
     * The show mode changes in the very cue an act or a rest ends: the rest that follows is drawn once, from that end.
     */
    static void aShowModeChangeAsAnActEndsDrawsOneRest() {
        ShowSchedule schedule = schedule(16, program(5000, Trick.WINK));
        long found = nextActAt(schedule, 0);
        long end = found - schedule.cueAt(found).intoMillis() + Trick.WINK.durationMillis();
        assert schedule.cueAt(end - 10).trick() == Trick.WINK;
        schedule.setNightRest(true);
        ShowSchedule.Cue cue = schedule.cueAt(end + 5);
        assert cue.isRest() && cue.intoMillis() == 5 : "the rest starts as the act ends: " + cue.intoMillis() + " ms into it";
        long nightRest = Math.max(ShowSchedule.MIN_NIGHT_REST_MS, 5000 * ShowSchedule.NIGHT_REST_FACTOR);
        assert cue.lengthMillis() >= nightRest * (1 - ShowSchedule.REST_SPREAD) : "a rest of the night: " + cue.lengthMillis();

        // The same show with the change made a cue later: the rest, drawn once in either, lasts just as long.
        ShowSchedule later = schedule(16, program(5000, Trick.WINK));
        nextActAt(later, 0);
        later.cueAt(end - 10);
        later.setNightRest(true);
        later.cueAt(end - 5);
        assert later.cueAt(end + 5).lengthMillis() == cue.lengthMillis() : "one draw, the same rest";

        // A rest ends as the night rest begins, and the wink may not play at night: the next rest, drawn once, follows on.
        ShowSchedule resting = schedule(16, program(5000, Trick.WINK));
        long restEnds = resting.cueAt(0).lengthMillis();
        assert resting.cueAt(restEnds - 10).isRest();
        resting.setNightRest(true);
        ShowSchedule.Cue next = resting.cueAt(restEnds + 5);
        assert next.isRest() && next.intoMillis() == 5 : "the next rest starts as the last ends: " + next.intoMillis() + " ms into it";
    }

    static void anActPlaysToItsEndWhenTheKindOfShowChanges() {
        ShowSchedule schedule = schedule(13, program(5000, Trick.DANCE_PARTY, Trick.WINK));
        schedule.setMusicPlaying(true);
        long started = nextActAt(schedule, 0);
        long length = Trick.DANCE_PARTY.durationMillis();
        assert schedule.cueAt(started).trick() == Trick.DANCE_PARTY;
        schedule.setMusicPlaying(false);
        for (long ms = started + 16; ms < started + length; ms += 16) {
            ShowSchedule.Cue cue = schedule.cueAt(ms);
            assert cue.trick() == Trick.DANCE_PARTY && cue.lengthMillis() == length : "the dance plays to its end: " + ms;
        }
        assert schedule.cueAt(started + length).isRest() : "and ends on time";
        assert new HashSet<>(acts(schedule, started + length, 5)).equals(EnumSet.of(Trick.WINK)) : "then no dance party without music";
    }

    static void startsAsleepAtNightAndAwakeByDay() {
        ShowSchedule night = schedule(20, program(15_000));
        night.setNightRest(true);
        assert night.cueAt(0).phase() == Phase.SLEEPING : "asleep at once when the show starts at night";
        ShowSchedule day = schedule(20, program(15_000));
        for (long ms = 0; ms < 60_000; ms += 100) {
            ShowSchedule.Cue cue = day.cueAt(ms);
            assert cue.phase() == Phase.IDLE && cue.intoMorningHopMillis() < 0 : "awake, and no hop without a morning: " + ms;
        }
    }

    static void sleepsAndPeeksInLongRests() {
        ShowSchedule schedule = schedule(21, program(15_000));
        schedule.setNightRest(true);
        int peeks = 0;
        boolean wasPeeking = false;
        for (long ms = 0; ms < 20 * 60_000L; ms += 100) {
            ShowSchedule.Cue cue = schedule.cueAt(ms);
            long peekAt = cue.lengthMillis() / 2;
            boolean peeking = cue.intoMillis() >= peekAt && cue.intoMillis() < peekAt + NightRest.PEEK_MS;
            assert cue.lengthMillis() >= NightRest.PEEK_IN_RESTS_FROM_MS : "night rests are long";
            assert cue.phase() == (peeking ? Phase.DOZING : Phase.SLEEPING) : "asleep, peeking halfway: " + cue.intoMillis() + " of " + cue.lengthMillis();
            if (peeking && !wasPeeking) peeks++;
            wasPeeking = peeking;
        }
        assert peeks >= 10 : "a peek in every rest: " + peeks;
    }

    static void dozesAtTheEdgesOfAnActAtNight() {
        ShowSchedule night = schedule(22, program(15_000, Trick.YAWN));
        night.setNightRest(true);
        assertActPhases(night, nextActAt(night, 0), true);
        ShowSchedule day = schedule(22, program(5000, Trick.CHAT));
        assertActPhases(day, nextActAt(day, 0), false);
    }

    /** Through the act that starts at {@code startMs}: its own phase, dozing at its edges if {@code dozingAtTheEdges}. */
    static void assertActPhases(ShowSchedule schedule, long startMs, boolean dozingAtTheEdges) {
        Trick trick = schedule.cueAt(startMs).trick();
        for (long ms = startMs; ms < startMs + trick.durationMillis(); ms += 10) {
            ShowSchedule.Cue cue = schedule.cueAt(ms);
            long into = cue.intoMillis();
            boolean edge = into < NightRest.DOZE_MS || cue.lengthMillis() - into < NightRest.DOZE_MS;
            Phase expected = dozingAtTheEdges && edge ? Phase.DOZING : trick.act().phaseAt(into);
            assert cue.trick() == trick && cue.phase() == expected : trick + " at " + into + ": " + cue.phase();
            assert cue.intoMorningHopMillis() < 0 : "no hop during an act";
        }
    }

    static void dozesAfterAChangeAndHopsInTheMorning() {
        ShowSchedule schedule = schedule(23, program(15_000));
        schedule.cueAt(0);
        schedule.setNightRest(true);
        assert schedule.cueAt(1000).phase() == Phase.DOZING && schedule.cueAt(1000 + NightRest.DOZE_MS - 1).phase() == Phase.DOZING : "dozes off";
        assert schedule.cueAt(1000 + NightRest.DOZE_MS).phase() == Phase.SLEEPING;
        assert schedule.cueAt(8000).intoMorningHopMillis() < 0 : "no hop at nightfall";
        schedule.setNightRest(false);
        assert schedule.cueAt(9000).phase() == Phase.DOZING && schedule.cueAt(9000 + NightRest.DOZE_MS).phase() == Phase.IDLE : "wakes";
        assertMorningHop(schedule, 9000, 9000 + NightRest.DOZE_MS);
    }

    /** From {@code fromMs}: no hop until {@code hopAtMs}, then the morning hop through to its end, then none. */
    static void assertMorningHop(ShowSchedule schedule, long fromMs, long hopAtMs) {
        for (long ms = fromMs; ms < hopAtMs + Hop.DURATION_MS + 500; ms += 10) {
            long into = schedule.cueAt(ms).intoMorningHopMillis();
            boolean hopping = ms >= hopAtMs && ms < hopAtMs + Hop.DURATION_MS;
            assert into == (hopping ? ms - hopAtMs : into) && (into >= 0) == hopping : "the hop at " + ms + ": " + into;
        }
    }

    static void countsAChangeFromTheEndOfAnAct() {
        ShowSchedule schedule = schedule(24, program(15_000, Trick.YAWN));
        schedule.setNightRest(true);
        long start = nextActAt(schedule, 0), end = start + Trick.YAWN.durationMillis();
        schedule.cueAt(start + 2000);
        schedule.setNightRest(false);
        for (long ms = start + 2000; ms < end; ms += 10) {
            ShowSchedule.Cue cue = schedule.cueAt(ms);
            assert cue.trick() == Trick.YAWN && cue.phase() == Trick.YAWN.act().phaseAt(cue.intoMillis()) : "the act plays on awake: " + ms;
        }
        assert schedule.cueAt(end).phase() == Phase.DOZING && schedule.cueAt(end + NightRest.DOZE_MS).phase() == Phase.IDLE
                : "the doze counts from the act's end";
        assertMorningHop(schedule, end + NightRest.DOZE_MS, end + NightRest.DOZE_MS);
    }

    /** A change undone while an act plays on drops its doze and hop: after the act the house simply rests on. */
    static void dropsAChangeUndoneDuringAnAct() {
        // NightRest drops an earlier change's doze with it, which only holds while every act outlasts a doze and a hop.
        for (Trick trick : Trick.values()) {
            assert trick.durationMillis() > NightRest.DOZE_MS + Hop.DURATION_MS : trick + " outlasts a doze and a hop";
        }
        ShowSchedule schedule = schedule(25, program(5000, Trick.WINK));
        long start = nextActAt(schedule, 0), end = start + Trick.WINK.durationMillis();
        schedule.setNightRest(true);
        schedule.cueAt(start + 500);
        schedule.setNightRest(false);
        schedule.cueAt(start + 1000);
        for (long ms = end; ms < end + NightRest.DOZE_MS + Hop.DURATION_MS + 500; ms += 10) {
            ShowSchedule.Cue cue = schedule.cueAt(ms);
            assert cue.isRest() && cue.phase() == Phase.IDLE && cue.intoMorningHopMillis() < 0 : "no doze and no hop after the act: " + ms;
        }
    }

    /**
     * The night began in a rest, long before the act; a morning undone during the act leaves the house asleep after it,
     * that earlier doze long over.
     */
    static void keepsTheNightWhenAMorningIsUndoneDuringAnAct() {
        ShowSchedule schedule = schedule(26, program(15_000, Trick.YAWN));
        schedule.cueAt(0);
        schedule.setNightRest(true);
        long start = nextActAt(schedule, 16), end = start + Trick.YAWN.durationMillis();
        schedule.setNightRest(false);
        schedule.cueAt(start + 1500);
        schedule.setNightRest(true);
        schedule.cueAt(start + 2000);
        assert schedule.cueAt(end - 1).phase() == Phase.DOZING : "still the night's act, dozing off at its end";
        for (long ms = end; ms < end + 10_000; ms += 10) {
            ShowSchedule.Cue cue = schedule.cueAt(ms);
            assert cue.phase() == Phase.SLEEPING && cue.intoMorningHopMillis() < 0 : "asleep at once after it, no morning: " + ms;
        }
    }
}
