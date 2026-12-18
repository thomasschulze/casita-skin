// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Random;

public final class ShowAnimatorTest {
    public static void main(String[] args) {
        restsFirstThenPlaysWithinThePause();
        playsOnlyTheProgramsActsWithoutRepeats();
        restsAllAlongWithoutActs();
        followsAProgramChangeAfterTheCurrentAct();
        startsOverAfterALongGap();
        byDayNoShootingStar();
        theSunStandsAtOnceAtFirstThenGlides();
        noShootingStarBeforeTheStarsAreOut();
        everyActStartsAndEndsAtRest();
        flipTurnsAFullCircleAboutTheMiddle();
        chatListensThinksAndTalks();
        napSleepsDozesAndWakesWithAHop();
        shootingStarCrossesAndTheEyesFollow();
        winkShutsOneEyeAndSendsHearts();
        danceSendsNotes();
        wowGaspsWithBigEyesAndSparkles();
        ponderStrainsUntilTheBulbLights();
        kickflipRidesAndFlipsTheBoard();
        ollieLeapsWithTheBoardUnderItsFeet();
        dancePartyDancesEveryMoveOfItsRoutine();
        moonwalkGlidesBackAndForthOnItsToes();
        dancePartysMoonwalkStepsOnLegs();
        danceMovesLeaveThePoseAloneAtNoStrength();
        withMusicItPlaysOnlyTheDances();
        musicStartingDuringARestCutsTheRestShort();
        aDanceUnderWayEndsWhenTheMusicStops();
        withoutDancesMusicChangesNothing();
        theNightRestSleepsThroughTheMusic();
        bopsToTheMusicBetweenTheActsWithoutJumps();
        atNightItMostlySleeps();
        nightFallsAndDayBreaksSmoothly();
        nightFallingOrEndingDuringAnActCountsFromItsEnd();
        swaysSlowlyWithinItsRange();
        sameSeedSameShow();
        refusesBadFrames();
        keepsMovingSmoothlyAfterWeeks();
        System.out.println("ShowAnimatorTest passed");
    }

    /** The acts that start in {@code minutes} of the show, in order. */
    static List<Trick> acts(ShowSchedule schedule, ShowProgram program, long fromMs, int minutes) {
        List<Trick> played = new ArrayList<>();
        Trick previous = null;
        for (long ms = fromMs; ms < fromMs + minutes * 60_000L; ms += 100) {
            Trick now = schedule.cueAt(ms, program, false).trick;
            if (now != null && now != previous) played.add(now);
            previous = now;
        }
        return played;
    }

    static void restsFirstThenPlaysWithinThePause() {
        for (int seed = 0; seed < 20; seed++) {
            ShowSchedule schedule = new ShowSchedule(new Random(seed));
            ShowProgram program = new ShowProgram(EnumSet.of(Trick.WINK), 10_000);
            long first = -1;
            for (long ms = 0; first < 0; ms += 10) if (schedule.cueAt(ms, program, false).trick != null) first = ms;
            assert first >= 7000 && first <= 13_010 : "the first act comes after one rest: " + first;
        }
    }

    static void playsOnlyTheProgramsActsWithoutRepeats() {
        ShowProgram program = new ShowProgram(EnumSet.of(Trick.DANCE, Trick.FLIP, Trick.HICCUP), 5000);
        List<Trick> played = acts(new ShowSchedule(new Random(2)), program, 0, 30);
        assert played.size() > 50 : played.size();
        assert program.tricks().containsAll(played) : played;
        for (int i = 1; i < played.size(); i++) assert played.get(i) != played.get(i - 1) : "never twice in a row: " + played;
        assert EnumSet.copyOf(played).equals(program.tricks()) : "each comes up: " + played;
        // With one act, it is the only choice, so it may come again.
        assert new java.util.HashSet<>(acts(new ShowSchedule(new Random(2)), new ShowProgram(EnumSet.of(Trick.YAWN), 5000), 0, 5))
                .equals(Collections.singleton(Trick.YAWN));
    }

    static void restsAllAlongWithoutActs() {
        ShowAnimator animator = new ShowAnimator(new Random(3));
        animator.setProgram(new ShowProgram(EnumSet.noneOf(Trick.class), 5000));
        for (long ms = 0; ms < 120_000; ms += 50) assert !animator.frameAt(ms).trick().isPresent();
    }

    static void followsAProgramChangeAfterTheCurrentAct() {
        ShowSchedule schedule = new ShowSchedule(new Random(4));
        ShowProgram all = ShowProgram.DEFAULT, winkOnly = new ShowProgram(EnumSet.of(Trick.WINK), 5000);
        long ms = 0;
        Trick playing = null;
        while (playing == null) playing = schedule.cueAt(ms += 50, all, false).trick;
        Trick before = playing;
        // The act that began plays to its end, then only winks follow.
        while (schedule.cueAt(ms, winkOnly, false).trick == before && before != Trick.WINK) ms += 50;
        List<Trick> after = acts(schedule, winkOnly, ms, 3);
        assert !after.isEmpty() && new java.util.HashSet<>(after).equals(Collections.singleton(Trick.WINK)) : after;
    }

    static void startsOverAfterALongGap() {
        ShowSchedule schedule = new ShowSchedule(new Random(5));
        ShowProgram program = new ShowProgram(EnumSet.of(Trick.WINK), 5000);
        long ms = 0;
        while (schedule.cueAt(ms, program, false).trick == null) ms += 50;
        schedule.restart(ms + 10, program);
        ShowSchedule.Cue cue = schedule.cueAt(ms + 10, program, false);
        assert cue.trick == null && cue.intoMillis == 0 : "a restart begins with a rest";

        ShowAnimator animator = new ShowAnimator(new Random(5));
        animator.setProgram(program);
        long at = 0;
        while (!animator.frameAt(at).trick().isPresent()) at += 16;
        ShowFrame later = animator.frameAt(at + ShowSchedule.RESTART_AFTER_MS + 1000);
        assert !later.trick().isPresent() && later.seconds() == 0 : "after a long gap the show and its clock start over with a rest";
        ShowFrame next = animator.frameAt(at + ShowSchedule.RESTART_AFTER_MS + 1016);
        assert !next.trick().isPresent() && Math.abs(next.seconds() - 0.016f) < 1e-4f : "0 ms into that rest, then on";
    }

    static void byDayNoShootingStar() {
        ShowAnimator rainyDay = new ShowAnimator(new Random(8));
        rainyDay.setProgram(new ShowProgram(EnumSet.allOf(Trick.class), 5000));
        rainyDay.setWeather(Weather.RAIN);
        rainyDay.setDaylight(Daylight.DAY);
        java.util.Set<Trick> played = EnumSet.noneOf(Trick.class);
        for (long ms = 0; ms < 30 * 60_000L; ms += 50) {
            ShowFrame frame = rainyDay.frameAt(ms);
            assert frame.daylight() == Daylight.DAY && frame.weather() == Weather.RAIN : "the day's sky, whatever the weather";
            frame.trick().ifPresent(played::add);
        }
        assert !played.contains(Trick.SHOOTING_STAR) : "no wishing on a star the day sky does not show";
        assert !played.contains(Trick.DANCE_PARTY) : "no dance party without music";
        assert played.size() == Trick.values().length - 2 : "every other act plays by day: " + played;

        ShowAnimator onlyStars = new ShowAnimator(new Random(8));
        onlyStars.setProgram(new ShowProgram(EnumSet.of(Trick.SHOOTING_STAR), 5000));
        onlyStars.setDaylight(Daylight.DAY);
        long ms = 0;
        for (; ms < 60_000; ms += 50) assert !onlyStars.frameAt(ms).trick().isPresent() : "by day it only rests";
        onlyStars.setDaylight(Daylight.NIGHT);
        boolean wished = false;
        for (long end = ms + 30_000; ms < end; ms += 50) wished |= onlyStars.frameAt(ms).trick().isPresent();
        assert wished : "at night the shooting star comes";
        assert Trick.SHOOTING_STAR.needsNightSky() && !Trick.DANCE.needsNightSky();
        assert new ShowAnimator(new Random(1)).frameAt(0).daylight() == Daylight.NIGHT : "night at first";
        try {
            onlyStars.setDaylight(null);
            assert false : "daylight is required";
        } catch (IllegalArgumentException expected) {
            // as it should
        }
    }

    /** Just after sunset, at -1.5 degrees, the sky is still light: the shooting star waits until the stars are out at dusk. */
    static void noShootingStarBeforeTheStarsAreOut() {
        ShowAnimator onlyStars = new ShowAnimator(new Random(8));
        onlyStars.setProgram(new ShowProgram(EnumSet.of(Trick.SHOOTING_STAR), 5000));
        onlyStars.setSun(SunPosition.setting(-1.5f));
        long ms = 0;
        for (; ms < 60_000; ms += 50) {
            ShowFrame frame = onlyStars.frameAt(ms);
            assert frame.daylight() == Daylight.NIGHT && !frame.trick().isPresent() : "after sunset, but no stars yet: it only rests";
        }
        onlyStars.setSun(SunPosition.setting(-8));
        boolean wished = false;
        for (long end = ms + 30_000; ms < end; ms += 50) wished |= onlyStars.frameAt(ms).trick().isPresent();
        assert wished : "once the stars are out the shooting star comes";
    }

    static void theSunStandsAtOnceAtFirstThenGlides() {
        ShowAnimator animator = new ShowAnimator(new Random(4));
        assert animator.frameAt(0).sun() == SunPosition.TYPICAL_NIGHT : "the night's sun at first";
        SunPosition dawn = SunPosition.rising(-6), noon = SunPosition.setting(40);
        animator = new ShowAnimator(new Random(4));
        animator.setSun(dawn);
        assert animator.frameAt(0).sun().equals(dawn) : "where the show starts, the sun stands at once";
        animator.setSun(noon);
        ShowFrame soon = animator.frameAt(500);
        assert soon.sun().elevation() > dawn.elevation() && soon.sun().elevation() < noon.elevation() : "on its way: " + soon.sun();
        ShowFrame later = animator.frameAt(10_000);
        assert Math.abs(later.sun().elevation() - noon.elevation()) < 0.01f && later.daylight() == Daylight.DAY : "there: " + later.sun();
        try {
            animator.setSun(null);
            assert false : "the sun is required";
        } catch (IllegalArgumentException expected) {
            // as it should
        }
    }

    /** Drives one act from start to end and returns its frames; an act that needs music plays to music, which stops at its end. */
    static List<ShowFrame> play(Trick trick) {
        ShowAnimator animator = new ShowAnimator(new Random(6));
        animator.setProgram(new ShowProgram(EnumSet.of(trick), 5000));
        animator.setMusicPlaying(trick.musicRole().needsMusic());
        List<ShowFrame> frames = new ArrayList<>();
        long ms = 0;
        while (!animator.frameAt(ms).trick().isPresent()) ms += 16;
        ShowFrame frame;
        while ((frame = animator.frameAt(ms)).trick().isPresent()) {
            frames.add(frame);
            ms += 16;
        }
        animator.setMusicPlaying(false);
        // One more second of rest, to see it settle.
        for (long end = ms + 1000; ms < end; ms += 16) frames.add(animator.frameAt(ms));
        return frames;
    }

    static boolean finite(Pose p) {
        for (float value : new float[] {p.tilt(), p.offsetX(), p.offsetY(), p.scaleX(), p.scaleY(), p.eyeOpenness(), p.eyeSize(),
                p.lookX(), p.lookY(), p.mouthOpenness(), p.mouthWidth(), p.wink(), p.eyeSmile()}) {
            if (Float.isNaN(value) || Float.isInfinite(value)) return false;
        }
        for (Accent accent : accents(p)) {
            float value = accent.visibility() + accent.cycle();
            if (Float.isNaN(value) || Float.isInfinite(value)) return false;
        }
        return true;
    }

    /** The accents an act may bring, all but those the house's own phases show. */
    static Accent[] accents(Pose p) {
        return new Accent[] {p.notes(), p.hearts(), p.tear(), p.sparkles(), p.steam(), p.sweat(), p.bulb()};
    }

    static void everyActStartsAndEndsAtRest() {
        for (Trick trick : Trick.values()) {
            Act act = trick.act();
            Pose.Builder start = Pose.NEUTRAL.toBuilder(), end = Pose.NEUTRAL.toBuilder();
            act.shape(0, start);
            act.shape(act.durationMillis(), end);
            for (Pose shaped : new Pose[] {start.build(), end.build()}) {
                float turn = shaped.tilt() % 360;
                assert Math.abs(turn) < 0.5f && Math.abs(shaped.offsetX()) < 0.005f && Math.abs(shaped.offsetY()) < 0.005f : trick + " " + turn;
                assert Math.abs(shaped.scaleX() - 1) < 0.005f && Math.abs(shaped.scaleY() - 1) < 0.005f : trick;
                assert shaped.wink() < 0.01f && shaped.eyeSmile() < 0.01f : trick;
                for (Accent accent : accents(shaped)) assert !accent.showing() : trick + " " + accent;
                assert !shaped.skateboard().showing() : trick + " " + shaped.skateboard();
                assert !shaped.legs().showing() : trick + " " + shaped.legs();
            }
            assert act.phaseAt(act.durationMillis() - 1) == Phase.IDLE : trick + " ends awake";
            for (ShowFrame frame : play(trick)) assert finite(frame.pose()) : trick;
            List<ShowFrame> frames = play(trick);
            Pose last = frames.get(frames.size() - 1).pose();
            assert Math.abs(last.offsetY()) < 0.01f && Math.abs(last.tilt()) < 3 : trick + " settles: " + last.tilt();
            assert !frames.get(frames.size() - 1).hasShootingStar();
        }
    }

    static void flipTurnsAFullCircleAboutTheMiddle() {
        Act flip = Trick.FLIP.act();
        float most = 0;
        for (long ms = 0; ms <= flip.durationMillis(); ms += 10) {
            Pose.Builder builder = Pose.NEUTRAL.toBuilder();
            flip.shape(ms, builder);
            Pose pose = builder.build();
            most = Math.max(most, pose.tilt());
            // Where the middle of the house goes: the floor's middle plus the middle, turned with the house.
            double radians = Math.toRadians(pose.tilt());
            float middle = Pose.MIDDLE_ABOVE_FLOOR * pose.scaleY();
            float middleX = pose.offsetX() + middle * (float) Math.sin(radians);
            // Only the turn goes round the middle; the landing's little wobble leans on the floor like every lean.
            if (pose.tilt() > 10) assert Math.abs(middleX) < 0.01f : "turns about its middle at " + ms + ": " + middleX;
        }
        assert most > 350 : "a full circle: " + most;
    }

    static void chatListensThinksAndTalks() {
        Act chat = Trick.CHAT.act();
        List<Phase> phases = new ArrayList<>();
        for (long ms = 0; ms < chat.durationMillis(); ms += 50) {
            Phase phase = chat.phaseAt(ms);
            if (phases.isEmpty() || phases.get(phases.size() - 1) != phase) phases.add(phase);
        }
        assert phases.equals(Arrays.asList(Phase.LISTENING, Phase.THINKING, Phase.SPEAKING, Phase.IDLE)) : phases;
        float loudest = 0;
        for (long ms = ChatAct.THINK_UNTIL_MS; ms < ChatAct.SPEAK_UNTIL_MS; ms += 10) loudest = Math.max(loudest, chat.levelAt(ms));
        assert loudest > 0.5f : "it talks: " + loudest;
        boolean opened = false;
        for (ShowFrame frame : play(Trick.CHAT)) opened |= frame.pose().mouth() == MouthShape.OPEN && frame.pose().mouthOpenness() > 0.4f;
        assert opened : "the mouth moves";
    }

    static void napSleepsDozesAndWakesWithAHop() {
        boolean slept = false, rose = false;
        for (ShowFrame frame : play(Trick.NAP)) {
            slept |= frame.pose().sleepiness() > 0.9f && frame.pose().snore().visibility() > 0.5f;
            rose |= frame.pose().offsetY() < -0.08f;
        }
        assert slept && rose;
    }

    static void shootingStarCrossesAndTheEyesFollow() {
        List<ShowFrame> frames = play(Trick.SHOOTING_STAR);
        float first = Float.NaN, lastSeen = Float.NaN, lookStart = 0, lookEnd = 0;
        for (ShowFrame frame : frames) {
            if (!frame.hasShootingStar()) continue;
            if (Float.isNaN(first)) {
                first = frame.shootingStarProgress();
                lookStart = frame.pose().lookX();
            }
            lastSeen = frame.shootingStarProgress();
            lookEnd = frame.pose().lookX();
        }
        assert first < 0.05f && lastSeen > 0.95f : first + " to " + lastSeen;
        assert lookStart > 0.3f && lookEnd < -0.3f : "the eyes follow it right to left: " + lookStart + ", " + lookEnd;
    }

    static void winkShutsOneEyeAndSendsHearts() {
        float wink = 0, hearts = 0;
        for (ShowFrame frame : play(Trick.WINK)) {
            wink = Math.max(wink, frame.pose().wink());
            hearts = Math.max(hearts, frame.pose().hearts().visibility());
        }
        assert wink > 0.99f && hearts > 0.9f;
    }

    static void danceSendsNotes() {
        float notes = 0, lean = 0;
        for (ShowFrame frame : play(Trick.DANCE)) {
            notes = Math.max(notes, frame.pose().notes().visibility());
            lean = Math.max(lean, Math.abs(frame.pose().tilt()));
        }
        assert notes > 0.9f && lean > 8 : notes + ", " + lean;
    }

    static void wowGaspsWithBigEyesAndSparkles() {
        float eyes = 0, sparkles = 0, hop = 0;
        boolean oh = false, smiled = false;
        for (ShowFrame frame : play(Trick.WOW)) {
            Pose pose = frame.pose();
            eyes = Math.max(eyes, pose.eyeSize());
            sparkles = Math.max(sparkles, pose.sparkles().visibility());
            hop = Math.min(hop, pose.offsetY());
            oh |= pose.mouth() == MouthShape.OPEN && pose.mouthWidth() < 0.6f && pose.mouthOpenness() > 0.7f && pose.sparkles().showing();
            smiled |= frame.trick().isPresent() && pose.mouth() == MouthShape.SMILE && pose.eyeSmile() > 0.5f;
        }
        assert eyes > 1.45f && sparkles > 0.9f && oh : "huge eyes, a round open mouth, sparkles: " + eyes + ", " + sparkles;
        assert hop < -0.08f : "a little hop: " + hop;
        assert smiled : "and a happy smile after";
        assert Trick.WOW.settingsKey().equals("actWow") && !Trick.WOW.playsDuringNightRest();
    }

    static void kickflipRidesAndFlipsTheBoard() {
        Act kickflip = Trick.KICKFLIP.act();
        float mostRoll = 0, mostRide = 0, mostSparkles = 0;
        boolean stood = false, watched = false;
        for (long ms = 0; ms <= kickflip.durationMillis(); ms += 10) {
            Pose.Builder builder = Pose.NEUTRAL.toBuilder();
            kickflip.shape(ms, builder);
            Pose pose = builder.build();
            Skateboard board = pose.skateboard();
            mostRoll = Math.max(mostRoll, board.roll());
            mostRide = Math.max(mostRide, Math.abs(pose.offsetX()));
            mostSparkles = Math.max(mostSparkles, pose.sparkles().visibility());
            if (!board.showing()) continue;
            float floor = -pose.offsetY(), deckTop = Skateboard.STANDING_HEIGHT - board.offsetY();
            assert floor > deckTop - 0.005f : "the house never sinks into the board at " + ms + ": " + floor + " < " + deckTop;
            boolean flipping = board.roll() > 0 && board.roll() < 1;
            if (flipping) {
                // Turning, the board reaches up by up to half its width or its wheels; the house stays clear above it.
                float reach = 0.09f * (float) Math.sin(Math.PI * board.roll());
                assert floor - deckTop > reach : "room for the turning board at " + ms + ": " + (floor - deckTop) + " < " + reach;
                watched |= pose.lookY() > 0.5f && pose.eyeSize() > 1.1f;
            }
            if (ms > SkateRide.RIDE_AT_MS && ms < KickflipAct.CROUCH_AT_MS) {
                stood |= Math.abs(floor - deckTop) < 0.002f;
                assert Math.abs(pose.offsetX() - board.offsetX()) < 1e-4f : "the board rides along at " + ms;
            }
        }
        assert mostRoll > 0.99f : "a full turn of the board: " + mostRoll;
        assert stood : "the house stands on the deck while it rides";
        assert mostRide > 0.15f : "rolls to the side and back: " + mostRide;
        assert watched : "watches the board flip with big eyes";
        assert mostSparkles > 0.9f : "and glints when it lands";
        assert Trick.KICKFLIP.settingsKey().equals("actKickflip") && !Trick.KICKFLIP.playsDuringNightRest() && !Trick.KICKFLIP.needsNightSky();
    }

    static void ollieLeapsWithTheBoardUnderItsFeet() {
        Act ollie = Trick.OLLIE.act();
        float mostNoseUp = 0, mostLeap = 0, mostRide = 0, mostWink = 0;
        boolean stood = false, lookedUp = false;
        for (long ms = 0; ms <= ollie.durationMillis(); ms += 10) {
            Pose.Builder builder = Pose.NEUTRAL.toBuilder();
            ollie.shape(ms, builder);
            Pose pose = builder.build();
            Skateboard board = pose.skateboard();
            assert board.roll() == 0 : "an ollie never turns the board over at " + ms;
            mostRide = Math.max(mostRide, -pose.offsetX());
            mostWink = Math.max(mostWink, pose.wink());
            if (!board.showing()) continue;
            float floor = -pose.offsetY(), deckTop = Skateboard.STANDING_HEIGHT - board.offsetY();
            assert floor > deckTop - 0.005f : "the house never sinks into the board at " + ms + ": " + floor + " < " + deckTop;
            boolean flying = ms > OllieAct.POP_AT_MS && ms < OllieAct.LANDED_AT_MS;
            if (flying) {
                // Board and house leap together: the deck stays right under its floor, tipped as far as the house.
                assert Math.abs(floor - deckTop) < 0.002f : "the board sticks to its floor at " + ms + ": " + (floor - deckTop);
                assert Math.abs(pose.tilt() - board.tilt()) < 0.5f : "its feet flat on the deck at " + ms + ": " + pose.tilt() + " vs " + board.tilt();
                assert Math.abs(pose.offsetX() - board.offsetX()) < 1e-4f : "right above the board at " + ms;
                mostNoseUp = Math.max(mostNoseUp, -board.tilt());
                mostLeap = Math.max(mostLeap, -board.offsetY());
                lookedUp |= pose.lookY() < -0.3f && pose.eyeSize() > 1.1f;
            }
            if (ms > SkateRide.RIDE_AT_MS && ms < OllieAct.CROUCH_AT_MS) {
                stood |= Math.abs(floor - deckTop) < 0.002f;
                assert Math.abs(pose.offsetX() - board.offsetX()) < 1e-4f : "the board rides along at " + ms;
            }
        }
        assert mostNoseUp > 15 : "the pop tips the nose up: " + mostNoseUp;
        assert mostLeap > 0.14f && mostLeap > KickflipAct.BOARD_POP : "board and house leap high together: " + mostLeap;
        assert stood : "the house stands on the deck while it rides";
        assert mostRide > 0.13f : "rolls to the left and back: " + mostRide;
        assert lookedUp : "looks up with big eyes while it leaps";
        assert mostWink > 0.95f : "and winks when it has landed";
        assert Trick.OLLIE.settingsKey().equals("actOllie") && !Trick.OLLIE.playsDuringNightRest() && !Trick.OLLIE.needsNightSky();
    }

    static void dancePartyDancesEveryMoveOfItsRoutine() {
        Act party = Trick.DANCE_PARTY.act();
        assert party.durationMillis() == 8 * 2000 && DancePartyAct.ROUTINE.size() == 8 : "eight moves of four beats at 120 a minute";
        assert EnumSet.copyOf(DancePartyAct.ROUTINE).equals(EnumSet.allOf(DanceMove.class)) : "every move once";
        assert DancePartyAct.ROUTINE.get(DancePartyAct.ROUTINE.size() - 1) == DanceMove.FINALE : "the finale comes last";
        java.util.Map<DanceMove, float[]> seen = new java.util.EnumMap<>(DanceMove.class);
        for (DanceMove move : DanceMove.values()) {
            // lowest offset x, highest offset x, highest lift, largest lean, narrowest width, lowest height, sparkles, wink, notes
            seen.put(move, new float[] {0, 0, 0, 0, 1, 1, 0, 0, 0});
        }
        for (long ms = 0; ms <= party.durationMillis(); ms += 10) {
            Pose.Builder builder = Pose.NEUTRAL.toBuilder();
            party.shape(ms, builder);
            Pose p = builder.build();
            float[] s = seen.get(DancePartyAct.ROUTINE.get(DancePartyAct.moveIndexAt(ms)));
            s[0] = Math.min(s[0], p.offsetX());
            s[1] = Math.max(s[1], p.offsetX());
            s[2] = Math.max(s[2], -p.offsetY());
            s[3] = Math.max(s[3], Math.abs(p.tilt()));
            s[4] = Math.min(s[4], p.scaleX());
            s[5] = Math.min(s[5], p.scaleY());
            s[6] = Math.max(s[6], p.sparkles().visibility());
            s[7] = Math.max(s[7], p.wink());
            s[8] = Math.max(s[8], p.notes().visibility());
            assert Math.abs(p.scaleX()) >= SpinTurn.MIN_WIDTH * MoonwalkRoute.SIZE_ON_LEGS - 1e-4f : "never quite edge-on: " + p.scaleX() + " at " + ms;
            assert Math.abs(p.offsetX()) < 0.2f && p.offsetY() > -0.25f && Math.abs(p.tilt()) < 20 : "stays in its frame at " + ms;
        }
        assert seen.get(DanceMove.STEP_TOUCH)[0] < -0.06f && seen.get(DanceMove.STEP_TOUCH)[1] > 0.06f : "steps to both sides";
        assert seen.get(DanceMove.TWIST)[3] > 12 && seen.get(DanceMove.TWIST)[5] < 0.96f : "twists low";
        assert seen.get(DanceMove.SPIN)[4] < 0 : "turns all the way round, mirror side to the front";
        assert seen.get(DanceMove.MOONWALK)[0] < -0.08f && seen.get(DanceMove.MOONWALK)[1] < 0.01f : "glides back to the left";
        assert seen.get(DanceMove.JUMP)[2] > 0.1f : "jumps: " + seen.get(DanceMove.JUMP)[2];
        assert seen.get(DanceMove.ROCK_OUT)[5] < 0.93f : "squashes hard on the beat";
        assert seen.get(DanceMove.LEAN)[3] > 16 : "leans far over";
        float[] finale = seen.get(DanceMove.FINALE);
        assert finale[2] > 0.14f && finale[6] > 0.8f && finale[7] > 0.9f : "leaps with sparkles and winks: " + Arrays.toString(finale);
        for (DanceMove move : DanceMove.values()) {
            assert seen.get(move)[8] > 0.99f : "notes rise all along: " + move;
            if (move != DanceMove.FINALE) assert seen.get(move)[6] < 0.01f && seen.get(move)[7] < 0.01f : "only the finale sparkles and winks: " + move;
        }
        assert Trick.DANCE_PARTY.settingsKey().equals("actDanceParty") && Trick.DANCE_PARTY.musicRole() == MusicRole.DANCE_ONLY_TO_MUSIC;
        assert !Trick.DANCE_PARTY.playsDuringNightRest() && !Trick.DANCE_PARTY.needsNightSky();
        for (Trick trick : Trick.values()) {
            assert trick.musicRole().needsMusic() == (trick == Trick.DANCE_PARTY) : trick;
            assert trick.musicRole().dances() == (trick == Trick.DANCE || trick == Trick.DANCE_PARTY || trick == Trick.MOONWALK) : trick;
        }
    }

    /**
     * The moonwalk: on its legs it glides out to the left facing right, across to the right facing left and back to
     * the middle, always backwards, a planted shoe up on its toe staying put on the floor while the other slides flat;
     * it spins at either end and ends up on the tips of both shoes.
     */
    static void moonwalkGlidesBackAndForthOnItsToes() {
        Act moonwalk = Trick.MOONWALK.act();
        float mostLeft = 0, mostRight = 0, highestToeStand = 0;
        boolean alwaysBackwards = true, plantedStaysPut = true, oneFlatOneOnItsToe = false;
        Pose previous = null;
        for (long ms = 0; ms <= moonwalk.durationMillis(); ms += 10) {
            Pose.Builder builder = Pose.NEUTRAL.toBuilder();
            moonwalk.shape(ms, builder);
            Pose p = builder.build();
            Legs legs = p.legs();
            mostLeft = Math.min(mostLeft, p.offsetX());
            mostRight = Math.max(mostRight, p.offsetX());
            if (ms > MoonwalkAct.ROUTE_AT_MS && ms < MoonwalkAct.ROUTE_END_MS) {
                assert legs.visibility() > 0.99f && p.offsetY() < -Legs.STANDING_HEIGHT + 0.02f : "stands on its legs at " + ms;
            }
            if (previous != null && Math.abs(legs.facing()) > 0.99f) {
                float moved = p.offsetX() - previous.offsetX();
                // Gliding means moving against the way it faces; never a step forward.
                if (moved * legs.facing() > 1e-4f) alwaysBackwards = false;
                Foot[] now = {legs.left(), legs.right()}, before = {previous.legs().left(), previous.legs().right()};
                for (int i = 0; i < 2; i++) {
                    if (now[i].heelLift() > 0.99f && before[i].heelLift() > 0.99f && Math.abs(now[i].x() - before[i].x()) > 1e-3f) plantedStaysPut = false;
                }
                float flat = Math.min(now[0].heelLift(), now[1].heelLift()), toe = Math.max(now[0].heelLift(), now[1].heelLift());
                oneFlatOneOnItsToe |= flat < 0.01f && toe > 0.99f;
            }
            if (ms > MoonwalkAct.TOE_STAND_AT_MS) {
                highestToeStand = Math.max(highestToeStand, Math.min(legs.left().heelLift(), legs.right().heelLift()));
            }
            assert p.offsetY() > -0.3f && Math.abs(p.tilt()) < 8 : "stays in its frame at " + ms;
            previous = p;
        }
        assert mostLeft < -0.28f && mostRight > 0.28f : "goes all the way to both sides: " + mostLeft + ", " + mostRight;
        assert alwaysBackwards : "glides backwards only";
        assert plantedStaysPut : "the shoe on its toe stays put on the floor";
        assert oneFlatOneOnItsToe : "one shoe flat, the other up on its toe";
        assert highestToeStand > 0.99f : "ends up on the tips of both shoes";
        boolean facedLeft = false, spunNarrow = false;
        for (ShowFrame frame : play(Trick.MOONWALK)) {
            facedLeft |= frame.pose().legs().facing() < -0.99f;
            spunNarrow |= Math.abs(frame.pose().scaleX()) < 0.2f;
            assert frame.pose().notes().visibility() < 0.01f || frame.pose().legs().visibility() > 0 : "notes only while it dances";
        }
        assert facedLeft && spunNarrow : "turns round with a spin to glide back";
        assert Trick.MOONWALK.settingsKey().equals("actMoonwalk") && Trick.MOONWALK.musicRole() == MusicRole.DANCE;
        assert !Trick.MOONWALK.playsDuringNightRest() && !Trick.MOONWALK.needsNightSky();
    }

    /** The dance party's moonwalk stands on the same legs and steps, and no other move grows legs. */
    static void dancePartysMoonwalkStepsOnLegs() {
        assert Math.abs(DanceMove.MOONWALK_ROUTE.beats() - DanceMove.BEATS_PER_MOVE) < 1e-4f : "the moonwalk lasts the whole move";
        boolean onToe = false, flat = false;
        for (DanceMove move : DanceMove.values()) {
            for (float beat = 0; beat <= DanceMove.BEATS_PER_MOVE; beat += 0.05f) {
                Pose.Builder builder = Pose.NEUTRAL.toBuilder();
                move.shape(beat, 1, builder);
                Legs legs = builder.build().legs();
                if (move != DanceMove.MOONWALK) {
                    assert !legs.showing() : move + " grows no legs";
                    continue;
                }
                assert legs.showing() : "moonwalks on legs at beat " + beat;
                onToe |= Math.max(legs.left().heelLift(), legs.right().heelLift()) > 0.99f;
                flat |= Math.min(legs.left().heelLift(), legs.right().heelLift()) < 0.01f;
            }
        }
        assert onToe && flat : "one shoe on its toe, one flat";
    }

    static void danceMovesLeaveThePoseAloneAtNoStrength() {
        Pose resting = Pose.NEUTRAL.toBuilder().tilt(2).offset(0.01f, -0.02f).look(0.3f, 0.1f).wink(0.4f).sparkles(0.5f, 0.3f).build();
        for (DanceMove move : DanceMove.values()) {
            for (float beat = 0; beat <= DanceMove.BEATS_PER_MOVE; beat += 0.05f) {
                Pose.Builder builder = resting.toBuilder();
                move.shape(beat, 0, builder);
                Pose p = builder.build();
                assert p.tilt() == resting.tilt() && p.offsetX() == resting.offsetX() && p.offsetY() == resting.offsetY() : move + " at " + beat;
                assert p.scaleX() == 1 && p.scaleY() == 1 && p.lookX() == resting.lookX() && p.eyeSize() == resting.eyeSize() : move + " at " + beat;
                assert p.mouth() == resting.mouth() && p.eyeOpenness() == resting.eyeOpenness() && p.wink() == resting.wink() : move + " at " + beat;
                assert p.eyeSmile() == resting.eyeSmile() && p.sparkles().equals(resting.sparkles()) : move + " at " + beat;
            }
        }
    }

    static void withMusicItPlaysOnlyTheDances() {
        ShowAnimator animator = new ShowAnimator(new Random(11));
        animator.setProgram(new ShowProgram(EnumSet.allOf(Trick.class), 15_000));
        animator.setMusicPlaying(true);
        List<Trick> played = new ArrayList<>();
        List<Long> rests = new ArrayList<>();
        Trick previous = null;
        long restFrom = 0;
        for (long ms = 0; ms < 10 * 60_000L; ms += 50) {
            Trick now = animator.frameAt(ms).trick().orElse(null);
            if (now != null && now != previous) {
                played.add(now);
                if (previous == null && restFrom > 0) rests.add(ms - restFrom);
            }
            if (now == null && previous != null) restFrom = ms;
            previous = now;
        }
        assert EnumSet.copyOf(played).equals(EnumSet.of(Trick.DANCE, Trick.DANCE_PARTY, Trick.MOONWALK)) : "only the dances, all of them: " + played;
        for (int i = 1; i < played.size(); i++) assert played.get(i) != played.get(i - 1) : "they take turns: " + played;
        // A quarter of 15 seconds, give or take 30%.
        for (long rest : rests) assert rest >= 2600 && rest <= 4950 : "short rests: " + rests;

        ShowProgram program = new ShowProgram(EnumSet.allOf(Trick.class), 15_000);
        assert program.forMusic().tricks().equals(EnumSet.of(Trick.DANCE, Trick.DANCE_PARTY, Trick.MOONWALK)) && program.forMusic().pauseMillis() == 3750;
        assert new ShowProgram(EnumSet.allOf(Trick.class), 5000).forMusic().pauseMillis() == 2000 : "at least two seconds";
        assert new ShowProgram(EnumSet.allOf(Trick.class), 120_000).forMusic().pauseMillis() == 30_000;
        assert !program.forUsualShow().tricks().contains(Trick.DANCE_PARTY) && program.forUsualShow().tricks().size() == Trick.values().length - 1;
        assert !program.forNightRest().tricks().contains(Trick.DANCE_PARTY);
    }

    static void musicStartingDuringARestCutsTheRestShort() {
        ShowAnimator animator = new ShowAnimator(new Random(12));
        animator.setProgram(new ShowProgram(EnumSet.allOf(Trick.class), 60_000));
        long ms = 0;
        for (; ms < 10_000; ms += 16) assert !animator.frameAt(ms).trick().isPresent() : "the first rest lasts 42 seconds or more";
        animator.setMusicPlaying(true);
        long musicFrom = ms;
        Trick first = null;
        for (; first == null && ms < musicFrom + 60_000; ms += 16) first = animator.frameAt(ms).trick().orElse(null);
        assert first != null && first.musicRole().dances() : "a dance follows: " + first;
        assert ms - musicFrom <= 15_000 * 13 / 10 + 50 : "after a rest a quarter as long: " + (ms - musicFrom);
    }

    static void aDanceUnderWayEndsWhenTheMusicStops() {
        ShowAnimator animator = new ShowAnimator(new Random(13));
        animator.setProgram(new ShowProgram(EnumSet.of(Trick.DANCE_PARTY, Trick.WINK), 5000));
        animator.setMusicPlaying(true);
        long ms = 0;
        while (!animator.frameAt(ms).trick().isPresent()) ms += 16;
        long started = ms;
        for (long end = ms + Trick.DANCE_PARTY.durationMillis() / 2; ms < end; ms += 16) animator.frameAt(ms);
        animator.setMusicPlaying(false);
        for (; ms < started + Trick.DANCE_PARTY.durationMillis() - 16; ms += 16) {
            assert animator.frameAt(ms).trick().equals(java.util.Optional.of(Trick.DANCE_PARTY)) : "the dance plays to its end";
        }
        while (animator.frameAt(ms).trick().isPresent()) ms += 16;
        assert ms - started <= Trick.DANCE_PARTY.durationMillis() + 16 : "and ends on time";
        java.util.Set<Trick> after = EnumSet.noneOf(Trick.class);
        for (long end = ms + 5 * 60_000L; ms < end; ms += 50) animator.frameAt(ms).trick().ifPresent(after::add);
        assert after.equals(EnumSet.of(Trick.WINK)) : "then no dance party without music: " + after;
    }

    static void withoutDancesMusicChangesNothing() {
        ShowProgram program = new ShowProgram(EnumSet.of(Trick.WINK, Trick.FLIP), 5000);
        assert program.forMusic().tricks().isEmpty() && program.forUsualShow() == program;
        ShowRepertoire repertoire = new ShowRepertoire(program);
        boolean nightRest = true, noNightRest = false, musicPlaying = true;
        assert repertoire.modeFor(noNightRest, musicPlaying) == ShowMode.USUAL && repertoire.modeFor(nightRest, musicPlaying) == ShowMode.NIGHT_REST;
        assert new ShowRepertoire(ShowProgram.DEFAULT).modeFor(noNightRest, musicPlaying) == ShowMode.MUSIC;
        for (ShowMode mode : ShowMode.values()) assert repertoire.programFor(mode) != null : mode;
        // The same show with and without music, frame for frame: the same acts at the same times, and no bopping.
        ShowAnimator music = new ShowAnimator(new Random(14)), silence = new ShowAnimator(new Random(14));
        music.setProgram(program);
        silence.setProgram(program);
        java.util.Set<Trick> played = EnumSet.noneOf(Trick.class);
        for (long ms = 0; ms < 5 * 60_000L; ms += 16) {
            // The music starts and stops now and then, which restarts no rest here.
            music.setMusicPlaying(ms / 7000 % 2 == 0);
            ShowFrame a = music.frameAt(ms), b = silence.frameAt(ms);
            assert a.trick().equals(b.trick()) && a.pose().tilt() == b.pose().tilt() && a.pose().offsetY() == b.pose().offsetY()
                    : "music changes nothing without a dance: " + ms;
            a.trick().ifPresent(played::add);
        }
        assert played.equals(program.tricks()) : "its acts play on: " + played;
    }

    static void theNightRestSleepsThroughTheMusic() {
        ShowAnimator animator = new ShowAnimator(new Random(15));
        animator.setProgram(new ShowProgram(EnumSet.allOf(Trick.class), 15_000));
        animator.setNightRest(true);
        animator.setMusicPlaying(true);
        ShowAnimator silence = new ShowAnimator(new Random(15));
        silence.setProgram(new ShowProgram(EnumSet.allOf(Trick.class), 15_000));
        silence.setNightRest(true);
        java.util.Set<Trick> played = EnumSet.noneOf(Trick.class);
        int sleeping = 0, frames = 0;
        for (long ms = 0; ms < 30 * 60_000L; ms += 50, frames++) {
            ShowFrame frame = animator.frameAt(ms), quiet = silence.frameAt(ms);
            assert frame.trick().equals(quiet.trick()) && frame.pose().tilt() == quiet.pose().tilt() && frame.pose().offsetY() == quiet.pose().offsetY()
                    : "the music changes nothing at night, no bopping either: " + ms;
            frame.trick().ifPresent(played::add);
            if (asleep(frame.pose())) sleeping++;
        }
        assert sleeping > frames * 0.8f : "mostly asleep: " + sleeping / (float) frames;
        assert played.equals(EnumSet.of(Trick.YAWN, Trick.SHOOTING_STAR)) : "only the quiet acts: " + played;
    }

    static void bopsToTheMusicBetweenTheActsWithoutJumps() {
        MusicBop bop = new MusicBop();
        for (int i = 0; i < 120; i++) bop.follow(true, 1 / 60f);
        assert bop.groove() > 0.95f : "in after two seconds: " + bop.groove();
        Pose.Builder rocked = Pose.NEUTRAL.toBuilder();
        bop.shape(rocked, DanceBeat.BEAT_MS / 2000f, 1, false);
        assert rocked.build().tilt() > 0.9f * MusicBop.ROCK_DEGREES && rocked.build().offsetY() < -0.9f * MusicBop.BOUNCE_HOUSE_WIDTHS : "rocks and bounces on the beat";
        for (boolean asleep : new boolean[] {true, false}) {
            Pose.Builder still = Pose.NEUTRAL.toBuilder();
            bop.shape(still, DanceBeat.BEAT_MS / 2000f, asleep ? 1 : 0, asleep);
            assert still.build().tilt() == 0 && still.build().offsetY() == 0 : "not asleep, and not while an act is in full swing";
        }
        for (int i = 0; i < 120; i++) bop.follow(false, 1 / 60f);
        assert bop.groove() < 0.05f : "out after two seconds: " + bop.groove();

        ShowAnimator animator = new ShowAnimator(new Random(16));
        animator.setProgram(new ShowProgram(EnumSet.of(Trick.DANCE, Trick.DANCE_PARTY), 5000));
        animator.setMusicPlaying(true);
        ShowFrame previous = animator.frameAt(0);
        float steepest = 0, restTilt = 0;
        int edges = 0;
        for (long ms = 16; ms < 3 * 60_000L; ms += 16) {
            ShowFrame frame = animator.frameAt(ms);
            boolean edge = frame.trick().isPresent() != previous.trick().isPresent();
            if (edge) edges++;
            if (edge || !frame.trick().isPresent() && !previous.trick().isPresent()) {
                steepest = Math.max(steepest, Math.abs(frame.pose().tilt() - previous.pose().tilt()));
            }
            if (!frame.trick().isPresent() && ms > 2000) restTilt = Math.max(restTilt, Math.abs(frame.pose().tilt()));
            previous = frame;
        }
        assert edges > 10 : "acts come and go: " + edges;
        assert steepest < 2 : "no jump between rest and act: " + steepest;
        assert restTilt > 2.5f : "bops while it rests: " + restTilt;
    }

    static void ponderStrainsUntilTheBulbLights() {
        List<ShowFrame> frames = play(Trick.PONDER);
        long firstSteam = -1, firstSweat = -1, firstBulb = -1, length = Trick.PONDER.durationMillis();
        float squeezed = 1, squint = 1;
        boolean thought = false, grinned = false;
        for (int i = 0; i < frames.size(); i++) {
            Pose pose = frames.get(i).pose();
            long at = i * 16L;
            if (firstSteam < 0 && pose.steam().visibility() > 0.5f) firstSteam = at;
            if (firstSweat < 0 && pose.sweat().visibility() > 0.5f) firstSweat = at;
            if (firstBulb < 0 && pose.bulb().visibility() > 0.5f) firstBulb = at;
            if (pose.steam().showing()) {
                squeezed = Math.min(squeezed, pose.scaleY());
                squint = Math.min(squint, pose.eyeOpenness());
            }
            thought |= pose.thoughts().visibility() > 0.9f && pose.mouth() == MouthShape.HMM;
            grinned |= pose.bulb().showing() && pose.mouth() == MouthShape.OPEN && pose.eyeSize() > 1.2f;
            assert !(pose.bulb().showing() && (pose.steam().showing() || pose.sweat().showing())) : "the strain is over when the bulb lights";
        }
        assert thought : "it thinks with a hmm and thought bubbles";
        assert firstSteam > 0 && firstSweat > 0 && firstBulb > firstSteam && firstBulb > firstSweat : firstSteam + ", " + firstSweat + ", " + firstBulb;
        assert firstBulb > length * 0.7f && firstBulb < length : "the bulb near the end: " + firstBulb;
        assert squeezed < 0.95f && squint < 0.5f : "it presses and squints: " + squeezed + ", " + squint;
        assert grinned : "aha: wide eyes and a grin";
        assert Trick.PONDER.act().phaseAt(0) == Phase.THINKING;
    }

    static boolean asleep(Pose pose) { return pose.sleepiness() > 0.9f && pose.eyeOpenness() < 0.05f; }

    static void atNightItMostlySleeps() {
        ShowAnimator animator = new ShowAnimator(new Random(9));
        animator.setProgram(new ShowProgram(EnumSet.allOf(Trick.class), 15_000));
        animator.setWeather(Weather.CLEAR_NIGHT);
        animator.setNightRest(true);
        java.util.Set<Trick> played = EnumSet.noneOf(Trick.class);
        int sleeping = 0, frames = 0, peeks = 0;
        boolean wasPeeking = false;
        for (long ms = 0; ms < 30 * 60_000L; ms += 50, frames++) {
            ShowFrame frame = animator.frameAt(ms);
            frame.trick().ifPresent(played::add);
            if (asleep(frame.pose())) sleeping++;
            boolean peeking = !frame.trick().isPresent() && frame.pose().eyeOpenness() > 0.3f && frame.pose().sleepiness() > 0.3f;
            if (peeking && !wasPeeking) peeks++;
            wasPeeking = peeking;
        }
        assert sleeping > frames * 0.8f : "mostly asleep: " + sleeping / (float) frames;
        assert played.equals(EnumSet.of(Trick.YAWN, Trick.SHOOTING_STAR)) : "only the quiet acts: " + played;
        assert peeks >= 5 : "it peeks around now and then: " + peeks;
        for (Trick trick : Trick.values()) assert trick.playsDuringNightRest() == (trick == Trick.YAWN || trick == Trick.SHOOTING_STAR) : trick;

        ShowProgram program = new ShowProgram(EnumSet.allOf(Trick.class), 15_000);
        assert program.forNightRest().tricks().equals(EnumSet.of(Trick.YAWN, Trick.SHOOTING_STAR)) && program.forNightRest().pauseMillis() == 60_000;
        assert new ShowProgram(EnumSet.allOf(Trick.class), 30_000).forNightRest().pauseMillis() == 120_000;

        // An act at night starts dozing: half grey, waking gently.
        ShowAnimator yawning = new ShowAnimator(new Random(9));
        yawning.setProgram(new ShowProgram(EnumSet.of(Trick.YAWN), 5000));
        yawning.setNightRest(true);
        long ms = 0;
        ShowFrame frame;
        while (!(frame = yawning.frameAt(ms)).trick().isPresent()) ms += 16;
        assert frame.pose().sleepiness() > 0.5f : "still sleepy as the act starts";
        ShowFrame middle = null;
        for (long end = ms + Trick.YAWN.durationMillis() / 2; ms < end; ms += 16) middle = yawning.frameAt(ms);
        assert middle.pose().sleepiness() < 0.1f && !middle.pose().snore().showing() : "awake for it";
        while ((frame = yawning.frameAt(ms)).trick().isPresent()) ms += 16;
        for (long end = ms + 3000; ms < end; ms += 16) frame = yawning.frameAt(ms);
        assert asleep(frame.pose()) : "asleep again after it";
    }

    static void nightFallsAndDayBreaksSmoothly() {
        ShowAnimator animator = new ShowAnimator(new Random(2));
        animator.setProgram(new ShowProgram(EnumSet.noneOf(Trick.class), 15_000));
        long ms = 0;
        Pose previous = animator.frameAt(ms).pose();
        float steepest = 0, highest = 0;
        boolean fellAsleep = false, rose = false;
        for (ms = 16; ms < 40_000; ms += 16) {
            if (ms == 10_000) animator.setNightRest(true);
            if (ms == 25_008) animator.setNightRest(false);
            Pose pose = animator.frameAt(ms).pose();
            steepest = Math.max(steepest, Math.abs(pose.sleepiness() - previous.sleepiness()));
            if (ms > 10_000 && ms < 15_000) fellAsleep |= asleep(pose);
            if (ms > 25_008 && ms < 28_000) highest = Math.min(highest, pose.offsetY());
            if (ms > 28_000) rose |= !asleep(pose) && pose.sleepiness() < 0.05f;
            previous = pose;
        }
        assert steepest < 0.25f : "no jump between frames: " + steepest;
        assert fellAsleep && rose : "falls asleep, wakes up";
        assert highest < -0.08f : "wakes with a hop: " + highest;
    }

    static void nightFallingOrEndingDuringAnActCountsFromItsEnd() {
        // Night falls half way through a dance: the dance plays on, and only then the house dozes off.
        ShowAnimator dancing = new ShowAnimator(new Random(4));
        dancing.setProgram(new ShowProgram(EnumSet.of(Trick.DANCE), 5000));
        long ms = 0;
        while (!dancing.frameAt(ms).trick().isPresent()) ms += 16;
        for (long end = ms + Trick.DANCE.durationMillis() / 2; ms < end; ms += 16) dancing.frameAt(ms);
        dancing.setNightRest(true);
        while (dancing.frameAt(ms).trick().isPresent()) ms += 16;
        long danceEnded = ms;
        boolean dozing = true;
        for (; ms < danceEnded + NightRest.DOZE_MS; ms += 16) dozing &= !asleep(dancing.frameAt(ms).pose());
        assert dozing : "dozes off after the dance, not asleep at once";
        Pose later = null;
        for (long end = ms + 3000; ms < end; ms += 16) later = dancing.frameAt(ms).pose();
        assert asleep(later) : "then asleep";

        // Day breaks half way through a yawn: the yawn plays on, then the house wakes with a hop.
        ShowAnimator yawning = new ShowAnimator(new Random(4));
        yawning.setProgram(new ShowProgram(EnumSet.of(Trick.YAWN), 5000));
        yawning.setNightRest(true);
        ms = 0;
        while (!yawning.frameAt(ms).trick().isPresent()) ms += 16;
        for (long end = ms + Trick.YAWN.durationMillis() / 2; ms < end; ms += 16) yawning.frameAt(ms);
        yawning.setNightRest(false);
        while (yawning.frameAt(ms).trick().isPresent()) ms += 16;
        float highest = 0;
        for (long end = ms + NightRest.DOZE_MS + Hop.DURATION_MS; ms < end; ms += 16) highest = Math.min(highest, yawning.frameAt(ms).pose().offsetY());
        assert highest < -0.08f : "wakes with a hop after the yawn: " + highest;

        // The night rest switched on and off again during a dance by day: after the dance no doze and no hop.
        ShowAnimator flipping = new ShowAnimator(new Random(4));
        flipping.setProgram(new ShowProgram(EnumSet.of(Trick.DANCE), 5000));
        ms = 0;
        while (!flipping.frameAt(ms).trick().isPresent()) ms += 16;
        for (long end = ms + Trick.DANCE.durationMillis() / 3; ms < end; ms += 16) flipping.frameAt(ms);
        flipping.setNightRest(true);
        for (long end = ms + Trick.DANCE.durationMillis() / 3; ms < end; ms += 16) flipping.frameAt(ms);
        flipping.setNightRest(false);
        while (flipping.frameAt(ms).trick().isPresent()) ms += 16;
        float sleepiest = 0;
        highest = 0;
        for (long end = ms + NightRest.DOZE_MS + Hop.DURATION_MS; ms < end; ms += 16) {
            Pose pose = flipping.frameAt(ms).pose();
            sleepiest = Math.max(sleepiest, pose.sleepiness());
            highest = Math.min(highest, pose.offsetY());
        }
        assert sleepiest < 0.1f && highest > -0.02f : "nothing to wake from: " + sleepiest + ", " + highest;
    }

    static void swaysSlowlyWithinItsRange() {
        ShowAnimator animator = new ShowAnimator(new Random(7));
        float lowest = 1, highest = -1, previous = animator.frameAt(0).sway();
        for (long ms = 16; ms < 200_000; ms += 16) {
            float sway = animator.frameAt(ms).sway();
            assert sway >= -1 && sway <= 1;
            assert Math.abs(sway - previous) < 0.002f : "slow";
            previous = sway;
            lowest = Math.min(lowest, sway);
            highest = Math.max(highest, sway);
        }
        assert lowest < -0.95f && highest > 0.95f : "the whole range";
    }

    static void sameSeedSameShow() {
        ShowAnimator a = new ShowAnimator(new Random(9)), b = new ShowAnimator(new Random(9));
        for (long ms = 0; ms < 90_000; ms += 33) {
            ShowFrame x = a.frameAt(ms), y = b.frameAt(ms);
            assert x.trick().equals(y.trick()) && x.pose().tilt() == y.pose().tilt() && x.pose().eyeOpenness() == y.pose().eyeOpenness();
        }
    }

    static void refusesBadFrames() {
        for (Runnable bad : Arrays.<Runnable>asList(
                () -> new ShowFrame.Builder().pose(Pose.NEUTRAL).sway(1.5f).build(),
                () -> new ShowFrame.Builder().pose(Pose.NEUTRAL).shootingStar(1.5f).build(),
                () -> new ShowFrame.Builder().pose(Pose.NEUTRAL).shootingStar(-0.5f).build(),
                () -> new ShowFrame.Builder().pose(Pose.NEUTRAL).seconds(-1).build(),
                () -> new ShowFrame.Builder().build(),
                () -> new ShowProgram(EnumSet.allOf(Trick.class), 0))) {
            try {
                bad.run();
                assert false : "refused";
            } catch (IllegalArgumentException expected) {
                // fine
            }
        }
    }

    static void keepsMovingSmoothlyAfterWeeks() {
        long day = 24 * 3600_000L;
        ShowAnimator animator = new ShowAnimator(new Random(10));
        // Frames now and then, never with a gap long enough to start over, for 30 days.
        for (long ms = 0; ms < 30 * day; ms += 50_000) animator.frameAt(ms);
        ShowFrame a = animator.frameAt(30 * day), b = animator.frameAt(30 * day + 16), c = animator.frameAt(30 * day + 32);
        assert a.seconds() != b.seconds() && b.seconds() != c.seconds() : "16 ms apart are still apart: " + a.seconds() + " " + b.seconds();
        assert a.sway() != b.sway() || b.sway() != c.sway() : "the sway still moves";
        assert Math.abs((c.seconds() - a.seconds()) - 0.032f) < 0.004f : "at the right pace";

        ShowAnimator resumed = new ShowAnimator(new Random(10));
        resumed.frameAt(0);
        assert resumed.frameAt(40 * day).seconds() == 0 : "after a long gap the show and its clock start over";
        assert resumed.frameAt(40 * day + 16).seconds() > 0;
        assert Clock.seconds(Clock.WRAP_MILLIS + 16) == Clock.seconds(16) : "the clock comes round";
    }
}
