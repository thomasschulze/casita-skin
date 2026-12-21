// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

public final class ShowAnimatorTest {
    public static void main(String[] args) {
        theFrameCarriesTheCuesActSunAndClock();
        theFrameCarriesTheMoonInPausesAndActs();
        settersRefuseNull();
        byDayTheFrameShowsTheDaysSky();
        thePhasesShowJustThePhaseAccents();
        everyActStartsAndEndsAtRest();
        theStagePlaysAnyActOnItsOwn();
        flipTurnsAFullCircleAboutTheMiddle();
        chatListensThinksAndTalks();
        chatOpensItsMouthForWholeSyllablesUntilTheLast();
        napSleepsDozesAndWakesWithAHop();
        shootingStarCrossesAndTheEyesFollow();
        theBodyBendsAfterTheShootingStar();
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
        anActTakesNoLeanFromTheIdleGaze();
        happyGrinsAndHopsForJoy();
        happyWatchesTheFlakesInSnowOnly();
        sadSagsAndShedsATear();
        moodActsKeepAnotherMouth();
        miniCasitaBatsItsLashesAndLooksBack();
        miniCasitaHoldsItsBodyStillWhileItsEyesPlay();
        miniCasitaKeepsItsOwnBlinksOutOfTheLashBat();
        nightRestStartingDuringMiniCasitaDozesOffSmoothly();
        aMoodFlinchesAtLightningToo();
        nightRestStartingDuringSadDozesOffWithoutATear();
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

    static void theFrameCarriesTheCuesActSunAndClock() {
        assert new ShowAnimator(new Random(5)).frameAt(0).sun() == SunPosition.TYPICAL_NIGHT : "the night's sun at first";
        ShowAnimator animator = new ShowAnimator(new Random(5));
        animator.setProgram(new ShowProgram(EnumSet.of(Trick.WINK), 5000));
        SunPosition dawn = SunPosition.rising(-6), noon = SunPosition.setting(40);
        animator.setSun(dawn);
        long at = 0;
        ShowFrame frame;
        while (!(frame = animator.frameAt(at)).trick().isPresent()) at += 16;
        assert frame.trick().get() == Trick.WINK && Math.abs(frame.seconds() - at / 1000f) < 1e-3f : "the act and the show's clock: " + frame.seconds();
        assert frame.sun().equals(dawn) && frame.daylight() == Daylight.NIGHT : "the sun as shown: " + frame.sun();
        animator.setSun(noon);
        ShowFrame soon = animator.frameAt(at + 500);
        assert soon.sun().elevation() > dawn.elevation() && soon.sun().elevation() < noon.elevation() : "the sun on its way: " + soon.sun();
        ShowFrame later = animator.frameAt(at + ShowSchedule.RESTART_AFTER_MS + 1000);
        assert !later.trick().isPresent() && later.seconds() == 0 : "after a long gap the show and its clock start over with a rest";
        assert later.sun().equals(noon) && later.daylight() == Daylight.DAY : "the sun stands where it should: " + later.sun();
        ShowFrame next = animator.frameAt(at + ShowSchedule.RESTART_AFTER_MS + 1016);
        assert Math.abs(next.seconds() - 0.016f) < 1e-4f : "then the clock runs on";
    }

    static void theFrameCarriesTheMoonInPausesAndActs() {
        ShowAnimator animator = new ShowAnimator(new Random(5));
        animator.setProgram(new ShowProgram(EnumSet.of(Trick.WINK), 5000));
        assert animator.frameAt(0).moon() == MoonPhase.WANING_CRESCENT : "a waning crescent at first";
        MoonPhase first = MoonPhase.at(100), south = first.fromSouth();
        animator.setMoon(first);
        long at = 16;
        ShowFrame frame = animator.frameAt(at);
        assert !frame.trick().isPresent() && frame.moon() == first : "from the next frame on, in a pause";
        while (!(frame = animator.frameAt(at)).trick().isPresent()) at += 16;
        assert frame.moon() == first : "in an act";
        animator.setMoon(south);
        frame = animator.frameAt(at + 16);
        assert frame.trick().isPresent() && frame.moon() == south : "at once, without a glide";
        assert new ShowFrame.Builder().pose(Pose.NEUTRAL).build().moon() == MoonPhase.WANING_CRESCENT : "a frame built for a moment too";
    }

    static void settersRefuseNull() {
        ShowAnimator animator = new ShowAnimator(new Random(1));
        for (Runnable bad : Arrays.<Runnable>asList(() -> animator.setProgram(null), () -> animator.setWeather(null),
                () -> animator.setSun(null), () -> animator.setMoon(null), () -> animator.setDaylight(null))) {
            try {
                bad.run();
                assert false : "refused";
            } catch (IllegalArgumentException expected) {
                // as it should
            }
        }
    }

    static void byDayTheFrameShowsTheDaysSky() {
        ShowAnimator rainyDay = new ShowAnimator(new Random(8));
        rainyDay.setWeather(Weather.RAIN);
        rainyDay.setDaylight(Daylight.DAY);
        for (long ms = 0; ms < 60_000L; ms += 50) {
            ShowFrame frame = rainyDay.frameAt(ms);
            assert frame.daylight() == Daylight.DAY && frame.weather() == Weather.RAIN : "the day's sky, whatever the weather";
            assert frame.sun().equals(SunPosition.TYPICAL_DAY) : "the typical day's sun: " + frame.sun();
        }
        assert new ShowAnimator(new Random(1)).frameAt(0).daylight() == Daylight.NIGHT : "night at first";
    }

    static void theStagePlaysAnyActOnItsOwn() {
        for (Trick trick : Trick.values()) {
            ActStage stage = new ActStage(trick, new Random(2), 16);
            List<ShowFrame> act = stage.act();
            for (ShowFrame frame : act) assert frame.trick().get() == trick : trick + " alone: " + frame.trick();
            assert Math.abs(act.size() * 16 - trick.durationMillis()) <= 16 : trick + " all of it: " + act.size() + " frames";
            assert stage.act() == act : "asked again, the same act";
            Weather weather = act.get(0).weather();
            assert weather == (trick == Trick.HAPPY ? Weather.SUNNY : trick == Trick.SAD ? Weather.RAIN : Weather.UNKNOWN)
                    : trick + " in the first weather it suits: " + weather;
            List<ShowFrame> rest = stage.restAfter(1000);
            assert !rest.isEmpty() : trick + " then a rest";
            for (ShowFrame frame : rest) assert !frame.trick().isPresent() : trick + " the rest is a rest: " + frame.trick();
        }
        ActStage byDay = new ActStage(Trick.SHOOTING_STAR, new Random(2), 16);
        byDay.animator().setSun(SunPosition.TYPICAL_DAY);
        boolean failed = false;
        try {
            byDay.act();
        } catch (IllegalStateException expected) {
            failed = true;
        }
        assert failed : "an act that cannot play fails rather than hangs";
    }

    /** Plays one act on its own and returns its frames and one second of rest after it, the music stopped (see {@link ActStage}). */
    static List<ShowFrame> play(Trick trick) {
        ActStage stage = new ActStage(trick, new Random(6), 16);
        List<ShowFrame> frames = new ArrayList<>(stage.act());
        frames.addAll(stage.restAfter(1000));
        return frames;
    }

    /** Whether every float field of the pose and each accent's visibility and cycle are finite. */
    static boolean finite(Pose p) {
        for (float value : PoseTest.floatsOf(p).values()) {
            if (Float.isNaN(value) || Float.isInfinite(value)) return false;
        }
        for (Accent accent : PoseTest.accentsOf(p).values()) {
            float value = accent.visibility() + accent.cycle();
            if (Float.isNaN(value) || Float.isInfinite(value)) return false;
        }
        return true;
    }

    /**
     * The accents the house's own phases show, as it listens, thinks and sleeps. The smoother eases them, as it runs
     * before an act shapes the pose; an act brings every other accent and fades it in and out itself. A new phase
     * accent belongs here.
     */
    static final Set<String> PHASE_ACCENTS = new HashSet<>(Arrays.asList("soundWaves", "thoughts", "snore"));

    /** The accents an act may bring: all but those the house's own phases show. */
    static List<Accent> accents(Pose p) {
        List<Accent> accents = new ArrayList<>();
        for (Map.Entry<String, Accent> entry : PoseTest.accentsOf(p).entrySet()) {
            if (!PHASE_ACCENTS.contains(entry.getKey())) accents.add(entry.getValue());
        }
        return accents;
    }

    /** PHASE_ACCENTS names just the accents the house's own phases show, so a new one cannot be left out of it. */
    static void thePhasesShowJustThePhaseAccents() {
        Set<String> shown = new HashSet<>();
        for (Phase phase : Phase.values()) {
            CasitaAnimator casita = new CasitaAnimator(new Random(1));
            Pose.Builder pose = new Pose.Builder();
            for (long ms = 0; ms < 10_000; ms += 16) {
                casita.poseInto(ms, phase, 0.5f, MouthDrive.VOICE_LEVEL, pose);
                for (Map.Entry<String, Accent> entry : PoseTest.accentsOf(pose.build()).entrySet()) {
                    if (entry.getValue().showing()) shown.add(entry.getKey());
                }
            }
        }
        assert shown.equals(PHASE_ACCENTS) : "the phases show " + shown + ", PHASE_ACCENTS names " + PHASE_ACCENTS;
    }

    /**
     * Each act starts and ends at rest: no tilt, offset or squash, and none of the accents it may bring showing (all
     * but PHASE_ACCENTS, which the house's own phases show and the smoother eases).
     */
    static void everyActStartsAndEndsAtRest() {
        for (Trick trick : Trick.values()) {
            Act act = trick.act();
            Pose.Builder start = Pose.NEUTRAL.toBuilder(), end = Pose.NEUTRAL.toBuilder();
            act.shape(0, start);
            act.shape(act.durationMillis(), end);
            for (Pose shaped : new Pose[] {start.build(), end.build()}) {
                float turn = shaped.tilt() % 360;
                assert Math.abs(turn) < 0.5f && Math.abs(shaped.offsetX()) < 0.005f && Math.abs(shaped.offsetY()) < 0.005f : trick + " " + turn;
                assert Math.abs(shaped.drawnScaleX() - 1) < 0.005f && Math.abs(shaped.drawnScaleY() - 1) < 0.005f : trick;
                assert shaped.wink() < 0.01f && shaped.eyeSmile() < 0.01f && shaped.lashes() < 0.01f : trick;
                for (Accent accent : accents(shaped)) assert !accent.showing() : trick + " " + accent;
                assert !shaped.skateboard().showing() : trick + " " + shaped.skateboard();
                assert !shaped.legs().showing() : trick + " " + shaped.legs();
            }
            assert act.phaseAt(act.durationMillis() - 1) == Phase.IDLE : trick + " ends awake";
            for (ShowFrame frame : play(trick)) {
                assert finite(frame.pose()) : trick;
                assert trick == Trick.MINI_CASITA || frame.pose().lashes() == 0 : trick + " keeps its everyday face";
            }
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
            float middle = Pose.MIDDLE_ABOVE_FLOOR * pose.drawnScaleY();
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

    /** A mouth that twitches a little, again and again, does not look like talking. */
    static void chatOpensItsMouthForWholeSyllablesUntilTheLast() {
        List<ShowFrame> frames = play(Trick.CHAT);
        int syllables = 0;
        float before = 0, last = 0;
        for (int i = 0; i < frames.size(); i++) {
            Pose pose = frames.get(i).pose();
            float openness = pose.mouth() == MouthShape.OPEN ? pose.mouthOpenness() : 0;
            if (last > before && last >= openness) {
                syllables++;
                assert last > 0.4f : "a whole syllable, no twitch, at " + (i - 1) * 16 + ": " + last;
            }
            if (last > 0 && openness == 0) assert last < 0.1f : "the mouth closes before it smiles: " + last;
            before = last;
            last = openness;
        }
        assert syllables >= 8 : "it talks a while: " + syllables;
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

    /** The body bends after the star as well, a little behind the eyes, and is bent the whole way to the other side by the wish. */
    static void theBodyBendsAfterTheShootingStar() {
        float last = SCurveTest.turnAt(shaped(Trick.SHOOTING_STAR, ShootingStarAct.STAR_FROM_MS), 1);
        assert Math.abs(last - 10) < 1e-3f : "bent toward where the star comes from: " + last;
        long eyesPassTheMiddle = 0, bodyPassesTheMiddle = 0;
        for (long ms = ShootingStarAct.STAR_FROM_MS; ms <= ShootingStarAct.WISH_FROM_MS; ms += 10) {
            Pose pose = shaped(Trick.SHOOTING_STAR, ms);
            float top = SCurveTest.turnAt(pose, 1);
            assert top <= last + 1e-4f : "it only ever turns with the star, at " + ms;
            if (eyesPassTheMiddle == 0 && pose.lookX() <= 0) eyesPassTheMiddle = ms;
            if (bodyPassesTheMiddle == 0 && top <= 0) bodyPassesTheMiddle = ms;
            last = top;
        }
        long behind = bodyPassesTheMiddle - eyesPassTheMiddle;
        assert behind >= 100 && behind <= 200 : "the eyes lead by " + behind + " ms";
        assert Math.abs(last + 10) < 1e-3f : "bent after it by the wish: " + last;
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
            lean = Math.max(lean, Math.abs(frame.pose().tilt() + frame.pose().bend()));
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

        Pose.Builder dipping = new Pose.Builder();
        new WowAct().shape(WowAct.GASP_AT_MS - WowAct.DIP_MS / 2, dipping);
        assert dipping.tilt() > 2.9f && dipping.offsetY() > 0.01f && dipping.eyeOpenness() < 0.7f
                : "dips forward with narrowed eyes before the gasp: " + dipping.tilt() + ", " + dipping.eyeOpenness();
        Pose.Builder gasping = new Pose.Builder();
        new WowAct().shape(WowAct.GASP_AT_MS + 150, gasping);
        assert gasping.bend() < -8 && gasping.tilt() < -1 : "then the gasp whips its top back: " + gasping.bend() + ", " + gasping.tilt();
        assert Trick.WOW.settingsKey().equals("actWow") && !Trick.WOW.playsDuringNightRest();
    }

    static void kickflipRidesAndFlipsTheBoard() {
        Act kickflip = Trick.KICKFLIP.act();
        float mostRoll = 0, mostRide = 0, mostAcross = 0, mostSparkles = 0;
        boolean stood = false, watched = false;
        for (long ms = 0; ms <= kickflip.durationMillis(); ms += 10) {
            Pose.Builder builder = Pose.NEUTRAL.toBuilder();
            kickflip.shape(ms, builder);
            Pose pose = builder.build();
            Skateboard board = pose.skateboard();
            mostRoll = Math.max(mostRoll, board.roll());
            mostRide = Math.max(mostRide, pose.offsetX());
            mostAcross = Math.max(mostAcross, -pose.offsetX());
            mostSparkles = Math.max(mostSparkles, pose.sparkles().visibility());
            if (!board.showing()) continue;
            float floor = -pose.offsetY(), deckTop = Skateboard.STANDING_HEIGHT - board.offsetY();
            assert floor > deckTop - 0.005f : "the house never sinks into the board at " + ms + ": " + floor + " < " + deckTop;
            boolean flipping = board.roll() > 0 && board.roll() < 1;
            if (flipping) {
                // Turning, the board reaches up by up to half its width or its wheels; the house stays clear above it.
                // Half the drawn deck's width (SkateboardRenderer.DECK_WIDTH), which the render package keeps.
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
        assert mostRide > 0.15f && mostAcross > 0.15f : "rolls to the right, then across to the left: " + mostRide + ", " + mostAcross;
        assert watched : "watches the board flip with big eyes";
        assert mostSparkles > 0.9f : "and glints when it lands";
        assert Trick.KICKFLIP.settingsKey().equals("actKickflip") && !Trick.KICKFLIP.playsDuringNightRest() && !Trick.KICKFLIP.needsNightSky();
    }

    static void ollieLeapsWithTheBoardUnderItsFeet() {
        Act ollie = Trick.OLLIE.act();
        float mostNoseUp = 0, mostLeap = 0, mostRide = 0, mostAcross = 0, mostWink = 0;
        boolean stood = false, lookedUp = false;
        for (long ms = 0; ms <= ollie.durationMillis(); ms += 10) {
            Pose.Builder builder = Pose.NEUTRAL.toBuilder();
            ollie.shape(ms, builder);
            Pose pose = builder.build();
            Skateboard board = pose.skateboard();
            assert board.roll() == 0 : "an ollie never turns the board over at " + ms;
            mostRide = Math.max(mostRide, -pose.offsetX());
            mostAcross = Math.max(mostAcross, pose.offsetX());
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
        assert mostRide > 0.13f && mostAcross > 0.13f : "rolls to the left, then across to the right: " + mostRide + ", " + mostAcross;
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
            s[3] = Math.max(s[3], SCurveTest.furthestTurn(p));
            s[4] = Math.min(s[4], p.drawnScaleX());
            s[5] = Math.min(s[5], p.scaleY());
            s[6] = Math.max(s[6], p.sparkles().visibility());
            s[7] = Math.max(s[7], p.wink());
            s[8] = Math.max(s[8], p.notes().visibility());
            assert Math.abs(p.drawnScaleX()) >= SpinTurn.MIN_WIDTH * MoonwalkRoute.SIZE_ON_LEGS - 1e-4f : "never quite edge-on: " + p.drawnScaleX() + " at " + ms;
            assert Math.abs(p.offsetX()) < 0.2f && p.offsetY() > -0.25f && Math.abs(p.tilt()) < 20 : "stays in its frame at " + ms;
        }
        assert seen.get(DanceMove.STEP_TOUCH)[0] < -0.06f && seen.get(DanceMove.STEP_TOUCH)[1] > 0.06f : "steps to both sides";
        assert seen.get(DanceMove.TWIST)[3] > 8.5f && seen.get(DanceMove.TWIST)[5] < 0.96f : "twists low";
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
            spunNarrow |= Math.abs(frame.pose().drawnScaleX()) < 0.2f;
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
        Pose resting = Pose.NEUTRAL.toBuilder().tilt(2).bend(3).counterBend(-1).offset(0.01f, -0.02f).look(0.3f, 0.1f).wink(0.4f).sparkles(0.5f, 0.3f).build();
        for (DanceMove move : DanceMove.values()) {
            for (float beat = 0; beat <= DanceMove.BEATS_PER_MOVE; beat += 0.05f) {
                Pose.Builder builder = resting.toBuilder();
                move.shape(beat, 0, builder);
                Pose p = builder.build();
                assert p.bend() == resting.bend() && p.counterBend() == resting.counterBend() : move + " at " + beat;
                assert p.tilt() == resting.tilt() && p.offsetX() == resting.offsetX() && p.offsetY() == resting.offsetY() : move + " at " + beat;
                assert p.drawnScaleX() == 1 && p.drawnScaleY() == 1 && p.lookX() == resting.lookX() && p.eyeSize() == resting.eyeSize() : move + " at " + beat;
                assert p.mouth() == resting.mouth() && p.eyeOpenness() == resting.eyeOpenness() && p.wink() == resting.wink() : move + " at " + beat;
                assert p.eyeSmile() == resting.eyeSmile() && p.sparkles().equals(resting.sparkles()) : move + " at " + beat;
            }
        }
    }

    /** {@code trick} alone, {@code ms} into it, on a house at rest. */
    static Pose shaped(Trick trick, long ms) {
        Pose.Builder pose = new Pose.Builder();
        trick.act().shape(ms, pose);
        return pose.build();
    }

    /**
     * In an act the eyes look where the act has them look, so the house stands up from the lean it had after its own
     * gaze and takes it up again only in the pause.
     */
    static void anActTakesNoLeanFromTheIdleGaze() {
        float mostInPauses = 0;
        for (int seed = 0; seed < 12; seed++) {
            ShowAnimator animator = new ShowAnimator(new Random(seed));
            animator.setProgram(new ShowProgram(EnumSet.of(Trick.HAPPY), 5000));
            animator.setWeather(Weather.SNOW);
            int intoAct = 0;
            for (long ms = 0; ms < 40_000; ms += 16) {
                ShowFrame frame = animator.frameAt(ms);
                float lean = Math.abs(frame.pose().tilt());
                intoAct = frame.trick().isPresent() ? intoAct + 16 : 0;
                if (intoAct == 0) mostInPauses = Math.max(mostInPauses, lean);
                if (intoAct > 500) assert lean < 0.01f : "upright " + intoAct + " ms into the act, seed " + seed + ": " + lean;
            }
        }
        assert mostInPauses > 1 : "leans after its eyes in the pauses: " + mostInPauses;
    }

    static void happyGrinsAndHopsForJoy() {
        long length = Trick.HAPPY.durationMillis();
        assert length == 6500 : length;
        List<Long> hops = new ArrayList<>();
        boolean up = false;
        for (long ms = 0; ms <= length; ms += 10) {
            Pose pose = shaped(Trick.HAPPY, ms);
            boolean grinning = pose.mouth() == MouthShape.OPEN;
            assert grinning || pose.mouth() == MouthShape.SMILE : "a grin or its smile at " + ms + ": " + pose.mouth();
            assert grinning == (pose.eyeSmile() >= 0.5f) : "the mouth turns half way in and half way out, at " + ms + ": " + pose.eyeSmile();
            if (grinning) assert pose.mouthOpenness() == 0.45f && pose.mouthWidth() == 1.08f : "an open grin at " + ms;
            if (ms >= 800 && ms <= length - 1200) assert pose.eyeSmile() > 0.999f : "eyes shut with joy at " + ms + ": " + pose.eyeSmile();
            assert !pose.tear().showing() && pose.lookX() == 0 && pose.lookY() == 0 : "no tear, and its eyes stay its own at " + ms;
            boolean now = pose.offsetY() < -0.001f;
            if (now && !up) hops.add(ms);
            up = now;
            boolean hopping = ms >= 1200 && ms < 1200 + Hop.DURATION_MS || ms >= 3800 && ms < 3800 + Hop.DURATION_MS;
            if (!hopping) assert pose.offsetY() == 0 && pose.scaleY() == 1 : "still but for its hops, at " + ms;
        }
        assert hops.size() == 2 : "two hops: " + hops;
        long takeOff = (long) (Hop.TAKE_OFF * Hop.DURATION_MS);
        assert Math.abs(hops.get(0) - 1200 - takeOff) <= 10 && Math.abs(hops.get(1) - 3800 - takeOff) <= 10 : "at 1.2 and 3.8 s: " + hops;
        assert shaped(Trick.HAPPY, 1200 + (long) (Hop.APEX * Hop.DURATION_MS)).offsetY() < -0.13f : "full hops";
        assert Trick.HAPPY.settingsKey().equals("actHappy") && Trick.HAPPY.act().mood() == Mood.HAPPY && Trick.HAPPY.musicRole() == MusicRole.NOT_A_DANCE;
        assert !Trick.HAPPY.playsDuringNightRest() && !Trick.HAPPY.needsNightSky();
    }

    /** {@code trick} from its first frame to its last, in {@code weather}, in the show of {@code seed}. */
    static List<ShowFrame> playIn(Weather weather, Trick trick, long seed) {
        ActStage stage = new ActStage(trick, new Random(seed), 16);
        stage.animator().setWeather(weather);
        return stage.act();
    }

    static void happyWatchesTheFlakesInSnowOnly() {
        List<ShowFrame> snow = playIn(Weather.SNOW, Trick.HAPPY, 6), sun = playIn(Weather.SUNNY, Trick.HAPPY, 6);
        float leftmost = 1, rightmost = -1, highestInTheSun = 0;
        for (int i = 0; i < snow.size(); i++) {
            Pose pose = snow.get(i).pose();
            long ms = i * 16L;
            highestInTheSun = Math.min(highestInTheSun, sun.get(i).pose().lookY());
            if (i > 0) {
                Pose before = snow.get(i - 1).pose();
                assert Math.abs(pose.lookY() - before.lookY()) < 0.06f : "its eyes glide up and back, at " + ms;
            }
            if (ms < 800 || ms > 5300) continue;
            assert pose.lookY() < -0.75f : "up at the flakes at " + ms + ": " + pose.lookY();
            leftmost = Math.min(leftmost, pose.lookX());
            rightmost = Math.max(rightmost, pose.lookX());
        }
        assert rightmost - leftmost > 0.6f : "following them from side to side: " + leftmost + ", " + rightmost;
        assert highestInTheSun > -0.3f : "the sun does not make it look up: " + highestInTheSun;
        for (Trick trick : Trick.values()) {
            for (long ms = 0; ms < trick.durationMillis(); ms += 50) {
                assert trick == Trick.HAPPY || trick.act().flakeGazeAt(ms) == 0 : trick + " looks where it wants";
            }
        }
        assert Trick.HAPPY.act().flakeGazeAt(0) == 0 && Trick.HAPPY.act().flakeGazeAt(6500) == 0;
    }

    static void sadSagsAndShedsATear() {
        long length = Trick.SAD.durationMillis();
        assert length == 7000 : length;
        long firstTear = -1, lastTear = -1;
        float cycle = 0;
        for (long ms = 0; ms <= length; ms += 10) {
            Pose pose = shaped(Trick.SAD, ms);
            boolean frowning = pose.mouth() == MouthShape.FROWN;
            assert frowning || pose.mouth() == MouthShape.SMILE : "a frown or its smile at " + ms + ": " + pose.mouth();
            assert frowning == (ms >= 500 && ms <= length - 600) : "the mouth turns half way in and half way out, at " + ms;
            assert pose.eyeSmile() == 0 && pose.offsetY() == 0 : "no joy at " + ms;
            if (ms >= 1000 && ms <= length - 1200) {
                assert Math.abs(pose.eyeSize() - 0.85f) < 1e-3f && Math.abs(pose.eyeOpenness() - 0.7f) < 1e-3f : "small, tired eyes at " + ms;
                assert pose.lookY() > 0.6f : "looking down at " + ms + ": " + pose.lookY();
                assert Math.abs(pose.scaleY() - 0.96f) < 1e-3f : "sagging 4 % at " + ms + ": " + pose.scaleY();
                assert pose.bend() == -8 && pose.tilt() == 0 : "drooping to the side of the tear at " + ms + ": " + pose.bend();
            }
            if (!pose.tear().showing()) continue;
            if (firstTear < 0) firstTear = ms;
            lastTear = ms;
            assert pose.tear().visibility() > 0.99f && pose.tear().cycle() >= cycle : "one tear, running down, at " + ms;
            cycle = pose.tear().cycle();
        }
        assert firstTear == 2000 && lastTear == 4590 && cycle > 0.99f : "the tear from 2.0 to 4.6 s: " + firstTear + " to " + lastTear + ", " + cycle;
        assert Trick.SAD.settingsKey().equals("actSad") && Trick.SAD.act().mood() == Mood.SAD && Trick.SAD.musicRole() == MusicRole.NOT_A_DANCE;
        assert !Trick.SAD.playsDuringNightRest() && !Trick.SAD.needsNightSky();
    }

    /**
     * Turns aside as its lids fall, opens them twice to look back at you against its lean, flutters three times, looks
     * down and glances back once more.
     */
    static void miniCasitaBatsItsLashesAndLooksBack() {
        long length = Trick.MINI_CASITA.durationMillis();
        assert length == 6200 : length;
        int flutters = 0, glances = 0;
        boolean wasShut = false, wasBack = false;
        for (long ms = 0; ms <= length; ms += 10) {
            Pose pose = shaped(Trick.MINI_CASITA, ms);
            boolean shut = pose.eyeOpenness() < 0.25f, back = pose.lookX() < -0.3f;
            if (ms >= 800 && ms <= 1130 || ms >= 1930 && ms <= 2680) {
                assert pose.eyeOpenness() == 0 : "shut at " + ms + ": " + pose.eyeOpenness();
                assert pose.mouth() == MouthShape.SOFT_SMILE : "smiling on, so it is shy and not asleep, at " + ms;
            }
            if (ms >= 1360 && ms <= 1780 || ms >= 2930 && ms <= 3630) {
                assert pose.eyeOpenness() == 1 : "wide open at " + ms + ": " + pose.eyeOpenness();
                assert back && pose.lookY() == 0 : "looking back at you at " + ms + ": " + pose.lookX() + ", " + pose.lookY();
            }
            if (ms >= 3630 && ms <= 4500 && shut && !wasShut) flutters++;
            if (ms > 4750 && back && !wasBack) glances++;
            if (ms >= 800 && ms <= 5400) {
                assert Math.abs(pose.bend() - 8) < 1e-3f && Math.abs(pose.tilt() - 2) < 1e-3f : "turned aside at " + ms + ": " + pose.bend() + ", " + pose.tilt();
                assert pose.lashes() == 1 : "long lashes at " + ms + ": " + pose.lashes();
            }
            assert !pose.hearts().showing() && pose.wink() == 0 && pose.offsetY() == 0 : "no hearts, no wink, no hop at " + ms;
            wasShut = shut;
            wasBack = back;
        }
        assert flutters == 3 : "three quick blinks: " + flutters;
        assert glances == 1 : "one glance back at the end: " + glances;
        Pose shy = shaped(Trick.MINI_CASITA, 5000);
        assert shy.lookX() > 0.5f && shy.lookY() > 0.5f : "looks down and away: " + shy.lookX() + ", " + shy.lookY();
        assert Trick.MINI_CASITA.settingsKey().equals("actMiniCasita") && Trick.MINI_CASITA.act().mood() == Mood.NEUTRAL;
        assert Trick.MINI_CASITA.musicRole() == MusicRole.NOT_A_DANCE && !Trick.MINI_CASITA.playsDuringNightRest() && !Trick.MINI_CASITA.needsNightSky();
    }

    /** In the show, where the idle house sways and breathes, the body rests while the eyes play, but breathes on. */
    static void miniCasitaHoldsItsBodyStillWhileItsEyesPlay() {
        List<ShowFrame> act = play(Trick.MINI_CASITA);
        float least = Float.MAX_VALUE, most = 0;
        for (int i = 1300 / 16; i <= 4500 / 16; i++) {
            Pose pose = act.get(i).pose();
            assert Math.abs(pose.bend() - 8) < 0.3f && Math.abs(pose.tilt() - 2) < 0.3f : "still at " + i * 16 + ": " + pose.bend() + ", " + pose.tilt();
            least = Math.min(least, pose.scaleY());
            most = Math.max(most, pose.scaleY());
        }
        assert most - least > 0.005f : "it breathes on: " + (most - least);
    }

    /** Whenever the house's own blinks fall, the eyes look back wide open; at its ends the act leaves the lids alone. */
    static void miniCasitaKeepsItsOwnBlinksOutOfTheLashBat() {
        for (int seed = 0; seed < 40; seed++) {
            List<ShowFrame> act = playIn(Weather.UNKNOWN, Trick.MINI_CASITA, seed);
            for (int i = 0; i < act.size(); i++) {
                long ms = i * 16L;
                // The first frame can be up to a step into the act, so stay a step inside each look.
                if (ms < 1376 || ms > 1760 && ms < 2944 || ms > 3600) continue;
                assert act.get(i).pose().eyeOpenness() == 1 : "open at " + ms + ", seed " + seed + ": " + act.get(i).pose().eyeOpenness();
            }
        }
        for (long ms : new long[] {0, 500, 4700, 6200}) {
            Pose.Builder blinking = new Pose.Builder().eyeOpenness(0.3f);
            Trick.MINI_CASITA.act().shape(ms, blinking);
            assert Math.abs(blinking.build().eyeOpenness() - 0.3f) < 1e-5f : "its own lids at " + ms;
        }
    }

    static void nightRestStartingDuringMiniCasitaDozesOffSmoothly() {
        List<ShowFrame> frames = playIntoNightRest(Trick.MINI_CASITA, Weather.UNKNOWN);
        Pose previous = null;
        for (int i = 0; i < frames.size(); i++) {
            Pose pose = frames.get(i).pose();
            long into = i * 16L;
            if (into > 4700) {
                assert Math.abs(pose.eyeOpenness() - previous.eyeOpenness()) < 0.35f && Math.abs(pose.lashes() - previous.lashes()) < 0.05f
                        && Math.abs(pose.bend() - previous.bend()) < 1 : "nothing jumps at " + into;
            }
            if (into >= Trick.MINI_CASITA.durationMillis()) assert pose.lashes() == 0 : "no lashes on the sleeping house at " + into;
            previous = pose;
        }
        assert asleep(previous) : "then it sleeps";
    }

    /** The moods turn only a smile, so a house dozing off as its night begins keeps its sleepy mouth. */
    static void moodActsKeepAnotherMouth() {
        for (Trick trick : new Trick[] {Trick.HAPPY, Trick.SAD}) {
            Pose.Builder dozing = new Pose.Builder().mouth(MouthShape.SOFT_SMILE);
            trick.act().shape(3000, dozing);
            assert dozing.mouth() == MouthShape.SOFT_SMILE && dozing.mouthOpenness() == 0 : trick + " keeps it: " + dozing.mouth();
        }
    }

    static void aMoodFlinchesAtLightningToo() {
        int flinches = 0;
        // Which moments of the act a flash meets depends on the show, so several shows.
        for (int seed = 0; seed < 5; seed++) {
            for (ShowFrame frame : playIn(Weather.STORM, Trick.SAD, seed)) {
                float since = Lightning.sinceStrikeAt(frame.seconds());
                if (since < 0.1f || since >= 0.15f) continue;
                assert frame.pose().eyeSize() > 1.2f : "wide eyes at the flash: " + frame.pose().eyeSize();
                flinches++;
            }
        }
        assert flinches > 0 : "lightning struck during the act";
    }

    /** {@code trick} from its first frame until 5 seconds after its end, one every 16 ms, the night rest starting 3 seconds in. */
    private static List<ShowFrame> playIntoNightRest(Trick trick, Weather weather) {
        ShowAnimator animator = new ShowAnimator(new Random(4));
        animator.setProgram(new ShowProgram(EnumSet.of(trick), 5000));
        animator.setWeather(weather);
        long start = 0;
        while (!animator.frameAt(start).trick().isPresent()) start += 16;
        List<ShowFrame> frames = new ArrayList<>();
        for (long into = 0; into < trick.durationMillis() + 5000; into += 16) {
            if (into > 3000) animator.setNightRest(true);
            frames.add(animator.frameAt(start + into));
        }
        return frames;
    }

    static void nightRestStartingDuringSadDozesOffWithoutATear() {
        List<ShowFrame> frames = playIntoNightRest(Trick.SAD, Weather.RAIN);
        boolean cried = false;
        Pose previous = null;
        for (int i = 0; i < frames.size(); i++) {
            ShowFrame frame = frames.get(i);
            Pose pose = frame.pose();
            long into = i * 16L;
            assert frame.trick().isPresent() == (into < Trick.SAD.durationMillis()) : "the act plays to its end: " + into;
            cried |= pose.tear().showing();
            assert !(pose.sleepiness() > 0.1f && pose.tear().showing()) : "no tear on a sleepy house at " + into;
            if (into > Trick.SAD.durationMillis() - NightRest.DOZE_MS) assert pose.mouth() == MouthShape.SOFT_SMILE : "dozing off at " + into + ": " + pose.mouth();
            if (previous != null) {
                assert Math.abs(pose.lookY() - previous.lookY()) < 0.2f && Math.abs(pose.eyeSize() - previous.eyeSize()) < 0.05f
                        && Math.abs(pose.scaleY() - previous.scaleY()) < 0.02f && Math.abs(pose.sleepiness() - previous.sleepiness()) < 0.25f
                        : "nothing jumps at " + into;
            }
            previous = pose;
        }
        assert cried : "it cried before the night";
        assert asleep(previous) : "then it sleeps";
    }

    static void withoutDancesMusicChangesNothing() {
        ShowProgram program = new ShowProgram(EnumSet.of(Trick.WINK, Trick.FLIP), 5000);
        // The same show with and without music, frame for frame: no bopping.
        ShowAnimator music = new ShowAnimator(new Random(14)), silence = new ShowAnimator(new Random(14));
        music.setProgram(program);
        silence.setProgram(program);
        for (long ms = 0; ms < 5 * 60_000L; ms += 16) {
            // The music starts and stops now and then, which restarts no rest here.
            music.setMusicPlaying(ms / 7000 % 2 == 0);
            ShowFrame a = music.frameAt(ms), b = silence.frameAt(ms);
            assert a.pose().tilt() == b.pose().tilt() && a.pose().offsetY() == b.pose().offsetY() : "no bopping without a dance: " + ms;
        }
    }

    static void theNightRestSleepsThroughTheMusic() {
        ShowAnimator animator = new ShowAnimator(new Random(15));
        animator.setProgram(new ShowProgram(EnumSet.allOf(Trick.class), 15_000));
        animator.setNightRest(true);
        animator.setMusicPlaying(true);
        ShowAnimator silence = new ShowAnimator(new Random(15));
        silence.setProgram(new ShowProgram(EnumSet.allOf(Trick.class), 15_000));
        silence.setNightRest(true);
        int sleeping = 0, frames = 0;
        for (long ms = 0; ms < 30 * 60_000L; ms += 50, frames++) {
            ShowFrame frame = animator.frameAt(ms), quiet = silence.frameAt(ms);
            assert frame.pose().tilt() == quiet.pose().tilt() && frame.pose().offsetY() == quiet.pose().offsetY() : "no bopping at night: " + ms;
            if (asleep(frame.pose())) sleeping++;
        }
        assert sleeping > frames * 0.8f : "mostly asleep: " + sleeping / (float) frames;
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
        // Its own slow, heavy sway takes over from the thinking gesture's, in the bend as in the lean.
        for (long ms : new long[] {1000, 1500, 2000}) {
            Pose.Builder thinking = new Pose.Builder().tilt(1).bend(6);
            new PonderAct().shape(ms, thinking);
            float sway = Easing.wave(ms / 1000f, PonderAct.SWAY_SECONDS);
            assert Math.abs(thinking.bend() - PonderAct.SWAY_BEND * sway) < 1e-4f && Math.abs(thinking.tilt() - PonderAct.SWAY_TILT * sway) < 1e-4f
                    : "the heavy sway, not the gesture's, at " + ms + ": " + thinking.bend() + ", " + thinking.tilt();
        }
    }

    static boolean asleep(Pose pose) { return pose.sleepiness() > 0.9f && pose.eyeOpenness() < 0.05f; }

    static void atNightItMostlySleeps() {
        ShowAnimator animator = new ShowAnimator(new Random(9));
        animator.setProgram(new ShowProgram(EnumSet.allOf(Trick.class), 15_000));
        animator.setWeather(Weather.CLEAR_NIGHT);
        animator.setNightRest(true);
        int sleeping = 0, frames = 0, peeks = 0;
        boolean wasPeeking = false;
        for (long ms = 0; ms < 30 * 60_000L; ms += 50, frames++) {
            ShowFrame frame = animator.frameAt(ms);
            if (asleep(frame.pose())) sleeping++;
            boolean peeking = !frame.trick().isPresent() && frame.pose().eyeOpenness() > 0.3f && frame.pose().sleepiness() > 0.3f;
            if (peeking && !wasPeeking) peeks++;
            wasPeeking = peeking;
        }
        assert sleeping > frames * 0.8f : "mostly asleep: " + sleeping / (float) frames;
        assert peeks >= 5 : "it peeks around now and then: " + peeks;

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
                () -> new ShowFrame.Builder().pose(Pose.NEUTRAL).moon(null).build(),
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
