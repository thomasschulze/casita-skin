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
import java.util.function.LongToDoubleFunction;

public final class ShowAnimatorTest {
    public static void main(String[] args) {
        theFrameCarriesTheCuesActSunAndClock();
        theFrameCarriesTheMoonInPausesAndActs();
        theFrameCarriesTheTimeOfYearInPausesAndActs();
        settersRefuseNull();
        theFrameCarriesPixelguy();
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
        theDancePartySpinsOnceRoundAsASolidHouse();
        onlyTheSpinsTwistTheHouse();
        theMoonwalkSpinsTheWayItsShoesSwing();
        danceMovesLeaveThePoseAloneAtNoStrength();
        anActTakesNoLeanFromTheIdleGaze();
        happyGrinsAndHopsForJoy();
        happyWatchesTheFlakesInSnowOnly();
        sadSagsAndShedsATear();
        moodActsKeepAnotherMouth();
        miniCasitaBatsItsLashesAndLooksBack();
        miniCasitaHoldsItsBodyStillWhileItsEyesPlay();
        miniCasitaKeepsItsOwnBlinksOutOfTheLashBat();
        pixelTurnsIntoPixelsGapesAndLooksAroundConfused();
        zakCasitaPopsOnADisguiseWagglesItsBrowsAndPopsItOff();
        pixelguyRunsInTumblesStrollsBackWavesAndJogsOff();
        pixelguyClimbsTheHouseSitsOnItsRoofAndJogsOffToTheLeft();
        pixelguySeatedLooksToBothSides();
        theHouseIsAstonishedByTheClimber();
        pixelguyDropsInOnARopeSlidesDownTheRoofAndIsBumpedOff();
        theHouseWatchesHimComeAndBumpsHimWithItsSide();
        theRopeDropsShakesAsHeComesAndIsPulledUp();
        pixelguyRunsThroughFromTheLeftToTheRight();
        theHouseWatchesHimRunThroughAndLooksAfterHim();
        pixelguySkatesPastWithATurnAHeelflipAndAManual();
        theHouseGapesAtHimHopsForJoyAndLooksAfterHim();
        pixelguySinksDownOnAParachuteGathersItAndStrollsOffWithIt();
        hisParachuteFallsLiesAndIsGathered();
        theHouseLooksUpForHimAndHopsForJoyThatHeHasLanded();
        pixelguySneaksUpCastsASpellAndRunsOffToTheRight();
        theSpellTurnsTheHouseIntoPixelsUntilHeIsGone();
        theSpellPlaysWhileHeCastsIt();
        theSportsCarRacesInStopsBurnsItsTiresAndShootsOff();
        thePartsOfTheSportsCarFollowItsWay();
        theHouseGaspsAtTheSportsCarAndHopsForJoyAfterIt();
        theYellowCarCrashesIntoTheHouseAndIsThrownOverIt();
        theDummyFliesOverTheRoofGetsUpDazedAndIsBuried();
        theShowHasBothCars();
        theHouseTakesTheFirstCrashAndWatchesTheDummy();
        theHouseWatchesTheCarFlyOverItAndLaughsAtTheDummy();
        noneOfItsPoseJumpsInTheCrashTest();
        pixelguyJogsAndRunsAtOnePace();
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
        animator.setProgram(new ShowProgram(EnumSet.of(Act.WINK), 5000));
        SunPosition dawn = SunPosition.rising(-6), noon = SunPosition.setting(40);
        animator.setSun(dawn);
        long at = 0;
        ShowFrame frame;
        while (!(frame = animator.frameAt(at)).act().isPresent()) at += 16;
        assert frame.act().get() == Act.WINK && Math.abs(frame.seconds() - at / 1000f) < 1e-3f : "the act and the show's clock: " + frame.seconds();
        assert frame.sun().equals(dawn) && frame.daylight() == Daylight.NIGHT : "the sun as shown: " + frame.sun();
        animator.setSun(noon);
        ShowFrame soon = animator.frameAt(at + 500);
        assert soon.sun().elevation() > dawn.elevation() && soon.sun().elevation() < noon.elevation() : "the sun on its way: " + soon.sun();
        ShowFrame later = animator.frameAt(at + ShowSchedule.RESTART_AFTER_MS + 1000);
        assert !later.act().isPresent() && later.seconds() == 0 : "after a long gap the show and its clock start over with a pause";
        assert later.sun().equals(noon) && later.daylight() == Daylight.DAY : "the sun stands where it should: " + later.sun();
        ShowFrame next = animator.frameAt(at + ShowSchedule.RESTART_AFTER_MS + 1016);
        assert Math.abs(next.seconds() - 0.016f) < 1e-4f : "then the clock runs on";
    }

    static void theFrameCarriesTheMoonInPausesAndActs() {
        ShowAnimator animator = new ShowAnimator(new Random(5));
        animator.setProgram(new ShowProgram(EnumSet.of(Act.WINK), 5000));
        assert animator.frameAt(0).moon() == MoonPhase.WANING_CRESCENT : "a waning crescent at first";
        MoonPhase first = MoonPhase.at(100), south = first.fromSouth();
        animator.setMoon(first);
        long at = 16;
        ShowFrame frame = animator.frameAt(at);
        assert !frame.act().isPresent() && frame.moon() == first : "from the next frame on, in a pause";
        while (!(frame = animator.frameAt(at)).act().isPresent()) at += 16;
        assert frame.moon() == first : "in an act";
        animator.setMoon(south);
        frame = animator.frameAt(at + 16);
        assert frame.act().isPresent() && frame.moon() == south : "at once, without a glide";
        assert new ShowFrame.Builder().pose(Pose.NEUTRAL).build().moon() == MoonPhase.WANING_CRESCENT : "a frame built for a moment too";
    }

    static void theFrameCarriesTheTimeOfYearInPausesAndActs() {
        ShowAnimator animator = new ShowAnimator(new Random(5));
        animator.setProgram(new ShowProgram(EnumSet.of(Act.WINK), 5000));
        assert animator.frameAt(0).timeOfYear() == TimeOfYear.NONE : "no season until the date is told";
        TimeOfYear autumn = TimeOfYear.at(300);
        animator.setTimeOfYear(autumn);
        long at = 16;
        ShowFrame frame = animator.frameAt(at);
        assert !frame.act().isPresent() && frame.timeOfYear() == autumn : "from the next frame on, in a pause";
        while (!(frame = animator.frameAt(at)).act().isPresent()) at += 16;
        assert frame.timeOfYear() == autumn : "in an act";
        assert new ShowFrame.Builder().pose(Pose.NEUTRAL).build().timeOfYear() == TimeOfYear.NONE : "a frame built for a moment has none either";
    }

    static void settersRefuseNull() {
        ShowAnimator animator = new ShowAnimator(new Random(1));
        for (Runnable bad : Arrays.<Runnable>asList(() -> animator.setProgram(null), () -> animator.setWeather(null),
                () -> animator.setSun(null), () -> animator.setMoon(null), () -> animator.setTimeOfYear(null), () -> animator.setDaylight(null))) {
            try {
                bad.run();
                assert false : "refused";
            } catch (IllegalArgumentException expected) {
                // as it should
            }
        }
    }

    /**
     * A frame has no Pixelguy unless one is given; Pixelguy is where he stands and how high he flies, which way he faces,
     * the move he makes and how far into it he is.
     */
    static void theFrameCarriesPixelguy() {
        assert new ShowFrame.Builder().pose(Pose.NEUTRAL).build().pixelguy() == Pixelguy.NONE : "none by default";
        assert !Pixelguy.NONE.showing() && Pixelguy.of(0, 0, false, Pixelguy.Move.STAND, 0).showing();
        Pixelguy guy = Pixelguy.of(-0.3f, 0.2f, true, Pixelguy.Move.WAVE, 2.5f);
        assert new ShowFrame.Builder().pose(Pose.NEUTRAL).pixelguy(guy).build().pixelguy().equals(guy) : "carried as given";
        assert guy.x() == -0.3f && guy.lift() == 0.2f && guy.facingLeft() && guy.move() == Pixelguy.Move.WAVE && guy.progress() == 2.5f
                : guy.toString();
        assert guy.equals(Pixelguy.of(-0.3f, 0.2f, true, Pixelguy.Move.WAVE, 2.5f))
                && guy.hashCode() == Pixelguy.of(-0.3f, 0.2f, true, Pixelguy.Move.WAVE, 2.5f).hashCode();
        assert !guy.equals(Pixelguy.of(-0.3f, 0.2f, false, Pixelguy.Move.WAVE, 2.5f)) && !guy.equals(Pixelguy.NONE);
        assert !guy.equals(Pixelguy.of(-0.3f, 0.2f, true, Pixelguy.Move.RUN, 2.5f));
        assert guy.grip() == 0 && guy.holding(1).grip() == 1 && !guy.equals(guy.holding(1)) && guy.holding(1).equals(guy.holding(1)) : "holding on or not";
        assert guy.holding(0.5f).x() == guy.x() && guy.holding(0.5f).lift() == guy.lift() : "holding on leaves him where he is";
        for (Pixelguy.Move move : Pixelguy.Move.values()) {
            boolean loops = EnumSet.of(Pixelguy.Move.WALK, Pixelguy.Move.RUN, Pixelguy.Move.JOG, Pixelguy.Move.STROLL,
                    Pixelguy.Move.WAVE, Pixelguy.Move.SNEAK, Pixelguy.Move.CLIMB, Pixelguy.Move.SIT, Pixelguy.Move.ROPE,
                    Pixelguy.Move.SLIDE, Pixelguy.Move.PUSH, Pixelguy.Move.MANUAL, Pixelguy.Move.GATHER, Pixelguy.Move.CARRY, Pixelguy.Move.GIGGLE).contains(move);
            assert move.loops() == loops : move + ": the gaits, the wave, the sitting, the pushing, the manual, the gathering and the giggle count cycles, every other move runs once";
            if (loops) assert Pixelguy.of(0, 0, false, move, 7.5f).progress() == 7.5f : move + " counts past 1";
            boolean dummyThrown = EnumSet.of(Pixelguy.Move.DUMMY_FLY, Pixelguy.Move.DUMMY_TOPPLE, Pixelguy.Move.DUMMY_LIE).contains(move);
            if (move.name().startsWith("DUMMY_")) assert move.shakesOff() == dummyThrown : move + ": in the air, falling and hitting the ground the dummy loses what lies on it, getting up and rocking it does not";
        }
        for (Runnable bad : Arrays.<Runnable>asList(
                () -> Pixelguy.of(Float.NaN, 0, false, Pixelguy.Move.STAND, 0),
                () -> Pixelguy.of(0, Float.POSITIVE_INFINITY, false, Pixelguy.Move.STAND, 0),
                () -> Pixelguy.of(0, -0.01f, false, Pixelguy.Move.STAND, 0),
                () -> Pixelguy.of(0, 0, false, null, 0),
                () -> Pixelguy.of(0, 0, false, Pixelguy.Move.RUN, -1),
                () -> Pixelguy.of(0, 0, false, Pixelguy.Move.RUN, Float.NaN),
                () -> Pixelguy.of(0, 0, false, Pixelguy.Move.SOMERSAULT, 1.01f),
                () -> guy.holding(-0.01f), () -> guy.holding(1.01f), () -> guy.holding(Float.NaN))) {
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
        for (Act act : Act.values()) {
            ActStage stage = new ActStage(act, new Random(2), 16);
            List<ShowFrame> frames = stage.actFrames();
            for (ShowFrame frame : frames) assert frame.act().get() == act : act + " alone: " + frame.act();
            assert Math.abs(frames.size() * 16 - act.durationMillis()) <= 16 : act + " all of it: " + frames.size() + " frames";
            assert stage.actFrames() == frames : "asked again, the same act";
            Weather weather = frames.get(0).weather();
            assert weather == (act == Act.HAPPY ? Weather.SUNNY : act == Act.SAD ? Weather.RAIN : Weather.UNKNOWN)
                    : act + " in the first weather it suits: " + weather;
            List<ShowFrame> pause = stage.pauseAfter(1000);
            assert !pause.isEmpty() : act + " then a pause";
            for (ShowFrame frame : pause) assert !frame.act().isPresent() : act + " no act in the pause: " + frame.act();
        }
        ActStage byDay = new ActStage(Act.SHOOTING_STAR, new Random(2), 16);
        byDay.animator().setSun(SunPosition.TYPICAL_DAY);
        boolean failed = false;
        try {
            byDay.actFrames();
        } catch (IllegalStateException expected) {
            failed = true;
        }
        assert failed : "an act that cannot play fails rather than hangs";
    }

    /** Plays one act on its own and returns its frames and one second of the pause after it, the music stopped (see {@link ActStage}). */
    static List<ShowFrame> play(Act act) {
        ActStage stage = new ActStage(act, new Random(6), 16);
        List<ShowFrame> frames = new ArrayList<>(stage.actFrames());
        frames.addAll(stage.pauseAfter(1000));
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
        for (Act act : Act.values()) {
            Choreography choreography = act.choreography();
            Pose.Builder start = Pose.NEUTRAL.toBuilder(), end = Pose.NEUTRAL.toBuilder();
            choreography.shape(0, start);
            choreography.shape(choreography.durationMillis(), end);
            for (Pose shaped : new Pose[] {start.build(), end.build()}) {
                float turn = shaped.tilt() % 360;
                assert Math.abs(turn) < 0.5f && Math.abs(shaped.offsetX()) < 0.005f && Math.abs(shaped.offsetY()) < 0.005f : act + " " + turn;
                assert Math.abs(shaped.drawnScaleX() - 1) < 0.005f && Math.abs(shaped.drawnScaleY() - 1) < 0.005f && shaped.turn() == 0 : act;
                assert shaped.wink() < 0.01f && shaped.eyeSmile() < 0.01f && shaped.lashes() < 0.01f && shaped.brows() < 0.01f : act;
                for (Accent accent : accents(shaped)) assert !accent.showing() : act + " " + accent;
                assert !shaped.skateboard().showing() : act + " " + shaped.skateboard();
                assert !shaped.legs().showing() : act + " " + shaped.legs();
                assert shaped.pixelation() == 0 : act + " is drawn smooth: " + shaped.pixelation();
                assert !shaped.disguise().showing() : act + " " + shaped.disguise();
            }
            assert choreography.phaseAt(choreography.durationMillis() - 1) == Phase.IDLE : act + " ends awake";
            for (ShowFrame frame : play(act)) {
                assert finite(frame.pose()) : act;
                assert act == Act.MINI_CASITA || frame.pose().lashes() == 0 : act + " keeps its everyday face";
            }
            List<ShowFrame> frames = play(act);
            Pose last = frames.get(frames.size() - 1).pose();
            assert Math.abs(last.offsetY()) < 0.01f && Math.abs(last.tilt()) < 3 : act + " settles: " + last.tilt();
            assert !frames.get(frames.size() - 1).hasShootingStar();
            assert frames.get(frames.size() - 1).pixelguy() == Pixelguy.NONE : act + " leaves no Pixelguy behind";
            assert frames.get(frames.size() - 1).rope() == Rope.NONE : act + " leaves no rope behind";
            assert frames.get(frames.size() - 1).parachute() == Parachute.NONE : act + " leaves no parachute behind";
            assert frames.get(frames.size() - 1).sportsCar() == SportsCar.NONE && frames.get(frames.size() - 1).otherCar() == SportsCar.NONE : act + " leaves no sports car behind";
        }
    }

    static void flipTurnsAFullCircleAboutTheMiddle() {
        Choreography flip = Act.FLIP.choreography();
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
        Choreography chat = Act.CHAT.choreography();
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
        for (ShowFrame frame : play(Act.CHAT)) opened |= frame.pose().mouth() == MouthShape.OPEN && frame.pose().mouthOpenness() > 0.4f;
        assert opened : "the mouth moves";
    }

    /** A mouth that twitches a little, again and again, does not look like talking. */
    static void chatOpensItsMouthForWholeSyllablesUntilTheLast() {
        List<ShowFrame> frames = play(Act.CHAT);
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
        for (ShowFrame frame : play(Act.NAP)) {
            slept |= frame.pose().sleepiness() > 0.9f && frame.pose().snore().visibility() > 0.5f;
            rose |= frame.pose().offsetY() < -0.08f;
        }
        assert slept && rose;
    }

    static void shootingStarCrossesAndTheEyesFollow() {
        List<ShowFrame> frames = play(Act.SHOOTING_STAR);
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
        float last = SCurveTest.turnAt(shaped(Act.SHOOTING_STAR, ShootingStarAct.STAR_FROM_MS), 1);
        assert Math.abs(last - 10) < 1e-3f : "bent toward where the star comes from: " + last;
        long eyesPassTheMiddle = 0, bodyPassesTheMiddle = 0;
        for (long ms = ShootingStarAct.STAR_FROM_MS; ms <= ShootingStarAct.WISH_FROM_MS; ms += 10) {
            Pose pose = shaped(Act.SHOOTING_STAR, ms);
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
        for (ShowFrame frame : play(Act.WINK)) {
            wink = Math.max(wink, frame.pose().wink());
            hearts = Math.max(hearts, frame.pose().hearts().visibility());
        }
        assert wink > 0.99f && hearts > 0.9f;
    }

    static void danceSendsNotes() {
        float notes = 0, lean = 0;
        for (ShowFrame frame : play(Act.DANCE)) {
            notes = Math.max(notes, frame.pose().notes().visibility());
            lean = Math.max(lean, Math.abs(frame.pose().tilt() + frame.pose().bend()));
        }
        assert notes > 0.9f && lean > 8 : notes + ", " + lean;
    }

    static void wowGaspsWithBigEyesAndSparkles() {
        float eyes = 0, sparkles = 0, hop = 0;
        boolean oh = false, smiled = false;
        for (ShowFrame frame : play(Act.WOW)) {
            Pose pose = frame.pose();
            eyes = Math.max(eyes, pose.eyeSize());
            sparkles = Math.max(sparkles, pose.sparkles().visibility());
            hop = Math.min(hop, pose.offsetY());
            oh |= pose.mouth() == MouthShape.OPEN && pose.mouthWidth() < 0.6f && pose.mouthOpenness() > 0.7f && pose.sparkles().showing();
            smiled |= frame.act().isPresent() && pose.mouth() == MouthShape.SMILE && pose.eyeSmile() > 0.5f;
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
        assertTraits(Act.WOW, "actWow", Mood.NEUTRAL, MusicRole.NOT_A_DANCE);
    }

    /**
     * {@code act} has the switch {@code settingsKey}, the mood {@code mood} and the part {@code role} in the music, and
     * like most acts it stays out of the night rest and needs no night sky.
     */
    private static void assertTraits(Act act, String settingsKey, Mood mood, MusicRole role) {
        assert act.settingsKey().equals(settingsKey) : act + "'s switch: " + act.settingsKey();
        assert act.choreography().mood() == mood && act.musicRole() == role : act + ": " + act.choreography().mood() + ", " + act.musicRole();
        assert !act.playsDuringNightRest() && !act.needsNightSky() : act + " stays out of the night rest";
    }

    static void kickflipRidesAndFlipsTheBoard() {
        Choreography kickflip = Act.KICKFLIP.choreography();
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
            float floor = -pose.offsetY(), deckTop = board.deckHeight();
            assert floor > deckTop - 0.005f : "the house never sinks into the board at " + ms + ": " + floor + " < " + deckTop;
            boolean flipping = board.roll() > 0 && board.roll() < 1;
            if (flipping) {
                // Turning, the board reaches up by up to half its width or its wheels; the house stays clear above it.
                // Half the drawn deck's width (BoardView.WIDTH), which the render package keeps.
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
        assertTraits(Act.KICKFLIP, "actKickflip", Mood.NEUTRAL, MusicRole.NOT_A_DANCE);
    }

    static void ollieLeapsWithTheBoardUnderItsFeet() {
        Choreography ollie = Act.OLLIE.choreography();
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
            float floor = -pose.offsetY(), deckTop = board.deckHeight();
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
        assertTraits(Act.OLLIE, "actOllie", Mood.NEUTRAL, MusicRole.NOT_A_DANCE);
    }

    static void dancePartyDancesEveryMoveOfItsRoutine() {
        Choreography party = Act.DANCE_PARTY.choreography();
        assert party.durationMillis() == 8 * 2000 && DancePartyAct.ROUTINE.size() == 8 : "eight moves of four beats at 120 a minute";
        assert EnumSet.copyOf(DancePartyAct.ROUTINE).equals(EnumSet.allOf(DanceMove.class)) : "every move once";
        assert DancePartyAct.ROUTINE.get(DancePartyAct.ROUTINE.size() - 1) == DanceMove.FINALE : "the finale comes last";
        java.util.Map<DanceMove, float[]> seen = new java.util.EnumMap<>(DanceMove.class);
        for (DanceMove move : DanceMove.values()) {
            // lowest offset x, highest offset x, highest lift, largest lean, lowest height, sparkles, wink, notes
            seen.put(move, new float[] {0, 0, 0, 0, 1, 0, 0, 0});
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
            s[4] = Math.min(s[4], p.scaleY());
            s[5] = Math.max(s[5], p.sparkles().visibility());
            s[6] = Math.max(s[6], p.wink());
            s[7] = Math.max(s[7], p.notes().visibility());
            assert Math.abs(p.offsetX()) < 0.2f && p.offsetY() > -0.25f && Math.abs(p.tilt()) < 20 : "stays in its frame at " + ms;
        }
        assert seen.get(DanceMove.STEP_TOUCH)[0] < -0.06f && seen.get(DanceMove.STEP_TOUCH)[1] > 0.06f : "steps to both sides";
        assert seen.get(DanceMove.TWIST)[3] > 8.5f && seen.get(DanceMove.TWIST)[4] < 0.96f : "twists low";
        assert seen.get(DanceMove.MOONWALK)[0] < -0.08f && seen.get(DanceMove.MOONWALK)[1] < 0.01f : "glides back to the left";
        assert seen.get(DanceMove.JUMP)[2] > 0.1f : "jumps: " + seen.get(DanceMove.JUMP)[2];
        assert seen.get(DanceMove.ROCK_OUT)[4] < 0.93f : "squashes hard on the beat";
        assert seen.get(DanceMove.LEAN)[3] > 16 : "leans far over";
        float[] finale = seen.get(DanceMove.FINALE);
        assert finale[2] > 0.14f && finale[5] > 0.8f && finale[6] > 0.9f : "leaps with sparkles and winks: " + Arrays.toString(finale);
        for (DanceMove move : DanceMove.values()) {
            assert seen.get(move)[7] > 0.99f : "notes rise all along: " + move;
            if (move != DanceMove.FINALE) assert seen.get(move)[5] < 0.01f && seen.get(move)[6] < 0.01f : "only the finale sparkles and winks: " + move;
        }
        assertTraits(Act.DANCE_PARTY, "actDanceParty", Mood.NEUTRAL, MusicRole.DANCE_ONLY_TO_MUSIC);
        for (Act act : Act.values()) {
            assert act.musicRole().needsMusic() == (act == Act.DANCE_PARTY) : act;
            assert act.musicRole().dances() == (act == Act.DANCE || act == Act.DANCE_PARTY || act == Act.MOONWALK) : act;
        }
    }

    /**
     * The moonwalk: on its legs it glides out to the left facing right, across to the right facing left and back to
     * the middle, always backwards, a planted shoe up on its toe staying put on the floor while the other slides flat;
     * it spins at either end and ends up on the tips of both shoes.
     */
    static void moonwalkGlidesBackAndForthOnItsToes() {
        Choreography moonwalk = Act.MOONWALK.choreography();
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
        boolean facedLeft = false;
        for (ShowFrame frame : play(Act.MOONWALK)) {
            facedLeft |= frame.pose().legs().facing() < -0.99f;
            assert frame.pose().notes().visibility() < 0.01f || frame.pose().legs().visibility() > 0 : "notes only while it dances";
        }
        assert facedLeft : "turns round to glide back";
        assertTraits(Act.MOONWALK, "actMoonwalk", Mood.NEUTRAL, MusicRole.DANCE);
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

    /**
     * The dance party spins once to the right from the second beat on, over two and a half beats, straight away and never
     * back, its eyes open. Its moonwalk spins as the moonwalk does; no other move turns the house.
     */
    static void theDancePartySpinsOnceRoundAsASolidHouse() {
        for (int index = 0; index < DancePartyAct.ROUTINE.size(); index++) {
            DanceMove move = DancePartyAct.ROUTINE.get(index);
            long from = index * DanceMove.MOVE_MS;
            if (move == DanceMove.SPIN) {
                assertSpinsOnce(Act.DANCE_PARTY, from, from + 500, from + 1750, 1);
                for (long ms = from; ms < from + DanceMove.MOVE_MS; ms++) assert shaped(Act.DANCE_PARTY, ms).squash() == 0 : "it leaves the stretch to its turn trail at " + ms;
                for (long ms = from + 500; ms <= from + 1750; ms++) assert shaped(Act.DANCE_PARTY, ms).eyeOpenness() == 1 : "its eyes stay open at " + ms;
            } else if (move == DanceMove.MOONWALK) {
                assertSpinsOnce(Act.DANCE_PARTY, from, from + 800, from + 1200, -1);
            } else {
                for (long ms = from; ms < from + DanceMove.MOVE_MS; ms++) assert shaped(Act.DANCE_PARTY, ms).turn() == 0 : move + " faces you at " + ms;
            }
        }
    }

    /** In its show each spin leaves the roof behind on its way; no other act, and no pause, twists the house. */
    static void onlyTheSpinsTwistTheHouse() {
        for (Act act : Act.values()) {
            float left = 0, right = 0;
            for (ShowFrame frame : new ActStage(act, new Random(6), 16).actFrames()) {
                left = Math.min(left, frame.pose().twist());
                right = Math.max(right, frame.pose().twist());
            }
            if (act == Act.MOONWALK || act == Act.DANCE_PARTY) assert left < -15 && right > 15 : act + " spins both ways: " + left + ", " + right;
            else assert left == 0 && right == 0 : act + " twists the house: " + left + ", " + right;
        }
    }

    /** At either end the moonwalk turns as a solid house the way its shoes swing round through the front: to the left, then to the right. */
    static void theMoonwalkSpinsTheWayItsShoesSwing() {
        long first = MoonwalkAct.ROUTE_AT_MS + 1500, second = first + 600 + 3000;
        assertSpinsOnce(Act.MOONWALK, 0, first, first + 600, -1);
        assertSpinsOnce(Act.MOONWALK, first + 600, second, second + 600, 1);
        for (long ms = second + 600; ms <= Act.MOONWALK.durationMillis(); ms++) assert shaped(Act.MOONWALK, ms).turn() == 0 : "faces you at " + ms;
        for (long ms = first + 1; ms < first + 600; ms++) {
            Pose p = shaped(Act.MOONWALK, ms);
            // The shoes swing half round while the house goes once round, both toward the same side.
            double shoes = Math.cos(Math.toRadians((p.turn() > 0 ? p.turn() - 360 : p.turn()) / 2));
            assert Math.abs(p.legs().facing() - shoes) < 1e-3f : "at " + ms + ": " + p.legs().facing() + ", " + shoes;
        }
    }

    /** From {@code from} on, {@code act} faces you until {@code startsAt}, then turns once round to {@code side} by {@code endsAt}, never back and without a jump. */
    private static void assertSpinsOnce(Act act, long from, long startsAt, long endsAt, int side) {
        float before = 0, turned = 0, fastest = 1.5f * 360 / (endsAt - startsAt);
        for (long ms = from; ms <= endsAt; ms++) {
            float turn = shaped(act, ms).turn(), step = side * (float) Math.IEEEremainder(turn - before, 360);
            if (ms <= startsAt) assert turn == 0 : act + " faces you at " + ms + ": " + turn;
            assert step > -1e-3f && step < 1.02f * fastest : act + " turns one way without a jump at " + ms + ": " + step;
            turned += step;
            before = turn;
        }
        assert Math.abs(turned - 360) < 0.1f && Math.abs(before) < 0.1f : act + " goes once round: " + turned + ", " + before;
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
                assert p.drawnScaleX() == 1 && p.drawnScaleY() == 1 && p.turn() == 0 && p.lookX() == resting.lookX() && p.eyeSize() == resting.eyeSize() : move + " at " + beat;
                assert p.mouth() == resting.mouth() && p.eyeOpenness() == resting.eyeOpenness() && p.wink() == resting.wink() : move + " at " + beat;
                assert p.eyeSmile() == resting.eyeSmile() && p.sparkles().equals(resting.sparkles()) : move + " at " + beat;
            }
        }
    }

    static void zakCasitaPopsOnADisguiseWagglesItsBrowsAndPopsItOff() {
        long length = Act.ZAK_CASITA.durationMillis();
        float leftmost = 0, rightmost = 0, mostShut = 1, mostCrouch = 0, mostSize = 0, mostStretch = 0, mostLeft = 0, mostRight = 0;
        float mostSmile = 0, worn = Float.MAX_VALUE;
        int waggles = 0;
        boolean browsUp = false;
        for (long ms = 0; ms <= length; ms += 10) {
            Pose pose = shaped(Act.ZAK_CASITA, ms);
            Disguise disguise = pose.disguise();
            if (ms < ZakCasitaAct.POP_AT_MS) {
                assert !disguise.showing() : "no disguise before it pops on, at " + ms;
                leftmost = Math.min(leftmost, pose.lookX());
                rightmost = Math.max(rightmost, pose.lookX());
                if (ms >= ZakCasitaAct.CROUCH_AT_MS) {
                    mostShut = Math.min(mostShut, pose.eyeOpenness());
                    mostCrouch = Math.min(mostCrouch, pose.squash());
                }
            } else if (ms < ZakCasitaAct.POP_AT_MS + ZakCasitaAct.POP_MS) {
                mostSize = Math.max(mostSize, disguise.size());
                mostStretch = Math.max(mostStretch, pose.squash());
            } else if (ms < ZakCasitaAct.OFF_AT_MS) {
                worn = Math.min(worn, disguise.size());
                // Each waggle raises the eyebrows high and lets them down again.
                if (!browsUp && disguise.browLift() > 0.9f) {
                    waggles++;
                    browsUp = true;
                } else if (disguise.browLift() < 0.5f) {
                    browsUp = false;
                }
                mostLeft = Math.max(mostLeft, -pose.bend());
                mostRight = Math.max(mostRight, pose.bend());
                assert Math.abs(pose.lookX()) < 0.05f && Math.abs(pose.lookY()) < 0.05f : "the eyes stay behind the lenses at " + ms;
            } else if (ms >= ZakCasitaAct.OFF_AT_MS + ZakCasitaAct.OFF_MS) {
                assert !disguise.showing() : "the disguise is gone at " + ms;
                mostSmile = Math.max(mostSmile, pose.eyeSmile());
            }
        }
        assert leftmost < -0.6f && rightmost > 0.6f : "glances left and right before it disguises itself: " + leftmost + ", " + rightmost;
        assert mostShut < 0.2f && mostCrouch < -0.06f : "crouches with its eyes squeezed shut: " + mostShut + ", " + mostCrouch;
        assert mostSize > 1.05f : "the disguise pops on past its size: " + mostSize;
        assert mostStretch > 0.1f : "and the house stretches tall with it: " + mostStretch;
        assert worn > 0.95f : "then wears it at its size: " + worn;
        assert waggles == 2 : "waggles its eyebrows twice: " + waggles;
        assert mostLeft > 5 && mostRight > 5 : "looks about, bending either way: " + mostLeft + ", " + mostRight;
        assert mostSmile > 0.5f : "smiles once the disguise is off: " + mostSmile;
        assertTraits(Act.ZAK_CASITA, "actZakCasita", Mood.NEUTRAL, MusicRole.NOT_A_DANCE);
    }

    /**
     * Pixelguy runs in from beyond the left edge, brakes in front of the house, turns a cartwheel, a flick-flack and a
     * somersault, the last two high in the air, strolls back, turns to the house, looks up, waves and jogs off to the
     * left. The house's eyes follow him, up too; its brows grow, shoot up at the somersault and again at the wave and are
     * down by the end; it bends toward him where he stands and after him as he leaves.
     */
    static void pixelguyRunsInTumblesStrollsBackWavesAndJogsOff() {
        Choreography act = Act.PIXELGUY.choreography();
        long length = act.durationMillis();
        List<Pixelguy.Move> beats = new ArrayList<>();
        float mostCartwheelLift = 0, mostFlickFlackLift = 0, mostSomersaultLift = 0;
        Pixelguy first = act.pixelguyAt(0), last = Pixelguy.NONE;
        for (long ms = 0; ms <= length; ms += 10) {
            Pixelguy guy = act.pixelguyAt(ms);
            if (!guy.showing()) {
                assert last.showing() || ms == 0 : "gone only once he has jogged off, at " + ms;
                assert ms >= PixelguyAct.ROUTE.endOf(Pixelguy.Move.JOG) : "he stays until he is off, at " + ms;
                continue;
            }
            last = guy;
            if (beats.isEmpty() || beats.get(beats.size() - 1) != guy.move()) beats.add(guy.move());
            if (guy.move() == Pixelguy.Move.CARTWHEEL) mostCartwheelLift = Math.max(mostCartwheelLift, guy.lift());
            if (guy.move() == Pixelguy.Move.FLICK_FLACK) mostFlickFlackLift = Math.max(mostFlickFlackLift, guy.lift());
            if (guy.move() == Pixelguy.Move.SOMERSAULT) mostSomersaultLift = Math.max(mostSomersaultLift, guy.lift());
            boolean left = guy.move() == Pixelguy.Move.STROLL || guy.move() == Pixelguy.Move.JOG;
            assert guy.facingLeft() == left : "facing the way he goes, the house while he stands: " + guy + " at " + ms;
            if (guy.move() == Pixelguy.Move.LOOK_UP || guy.move() == Pixelguy.Move.WAVE) {
                assert guy.x() == PixelguyAct.STOP : "he waves from his place beside the house: " + guy;
            }
        }
        Pixelguy.Move[] expected = {Pixelguy.Move.RUN, Pixelguy.Move.SKID, Pixelguy.Move.CROUCH, Pixelguy.Move.STAND,
                Pixelguy.Move.CARTWHEEL, Pixelguy.Move.CROUCH, Pixelguy.Move.FLICK_FLACK, Pixelguy.Move.LAND, Pixelguy.Move.CROUCH,
                Pixelguy.Move.SOMERSAULT, Pixelguy.Move.LAND, Pixelguy.Move.CROUCH, Pixelguy.Move.STAND, Pixelguy.Move.STROLL,
                Pixelguy.Move.STAND, Pixelguy.Move.LOOK_UP, Pixelguy.Move.WAVE, Pixelguy.Move.LOOK_UP, Pixelguy.Move.STAND, Pixelguy.Move.JOG};
        assert beats.equals(Arrays.asList(expected)) : "the beats: " + beats;
        assert first.x() <= -PixelguyRoute.OFF && !first.facingLeft() && last.x() <= -PixelguyRoute.OFF + 0.02f : "from beyond the left edge and back: " + first + ", " + last;
        Pixelguy braked = act.pixelguyAt(PixelguyAct.ROUTE.startOf(Pixelguy.Move.CARTWHEEL) - 10);
        assert Math.abs(braked.x()) < 0.05f && braked.lift() == 0 : "brakes in front of the house: " + braked;
        assert mostCartwheelLift == 0 : "a cartwheel goes over the hands on the floor: " + mostCartwheelLift;
        assert mostFlickFlackLift > 12 / Pixelguy.CELLS_PER_HOUSE && mostSomersaultLift > 60 / Pixelguy.CELLS_PER_HOUSE : "high in the air: " + mostFlickFlackLift + ", " + mostSomersaultLift;
        assert PixelguyAct.STOP < -0.4f : "he waves from beside the house, clear of its face";

        // In a gait the steps follow the distance, so the feet never slide.
        for (Pixelguy.Move gait : new Pixelguy.Move[] {Pixelguy.Move.RUN, Pixelguy.Move.STROLL, Pixelguy.Move.JOG}) {
            long from = PixelguyAct.ROUTE.startOf(gait), to = PixelguyAct.ROUTE.endOf(gait) - 1;
            Pixelguy a = act.pixelguyAt(from), b = act.pixelguyAt((from + to) / 2), c = act.pixelguyAt(to);
            float early = (b.progress() - a.progress()) / Math.abs(b.x() - a.x()), late = (c.progress() - b.progress()) / Math.abs(c.x() - b.x());
            assert Math.abs(early - late) < 0.02f * early && b.progress() > a.progress() : gait + " steps per house width: " + early + ", " + late;
        }

        // The house: its eyes follow him, it raises its brows, bends toward him and after him.
        long somersault = PixelguyAct.ROUTE.takeOffOf(Pixelguy.Move.SOMERSAULT), wave = PixelguyAct.ROUTE.startOf(Pixelguy.Move.WAVE);
        long stroll = (PixelguyAct.ROUTE.startOf(Pixelguy.Move.STROLL) + PixelguyAct.ROUTE.endOf(Pixelguy.Move.STROLL)) / 2;
        long gone = PixelguyAct.ROUTE.endOf(Pixelguy.Move.JOG);
        Pose atStop = shaped(Act.PIXELGUY, wave + 600), landed = shaped(Act.PIXELGUY, PixelguyAct.ROUTE.endOf(Pixelguy.Move.SOMERSAULT) + 100);
        Pose standing = shaped(Act.PIXELGUY, PixelguyAct.ROUTE.startOf(Pixelguy.Move.SOMERSAULT));
        Pose flying = shaped(Act.PIXELGUY, somersault + (PixelguyAct.ROUTE.endOf(Pixelguy.Move.SOMERSAULT) - somersault) / 2);
        assert atStop.lookX() < -0.6f && landed.lookX() > 0.4f : "the eyes follow him: " + atStop.lookX() + ", " + landed.lookX();
        assert flying.lookY() < standing.lookY() - 0.3f : "and up as he flies: " + flying.lookY() + ", " + standing.lookY();
        assert shaped(Act.PIXELGUY, 2000).brows() > 0.9f : "brows grown";
        assert shaped(Act.PIXELGUY, somersault + 300).browLift() > 0.9f : "the brows shoot up at the somersault";
        assert shaped(Act.PIXELGUY, somersault + 300).eyeSize() > 1.1f : "eyes wide at the somersault";
        assert shaped(Act.PIXELGUY, stroll).browLift() < 0.2f : "the brows down again while he strolls back";
        assert shaped(Act.PIXELGUY, wave + 300).browLift() > 0.7f : "and up again at the wave";
        assert shaped(Act.PIXELGUY, wave + 300).mouth() == MouthShape.OPEN : "an oh at the wave";
        assert atStop.bend() < -5 : "bent toward him beside it: " + atStop.bend();
        assert shaped(Act.PIXELGUY, gone - 100).bend() <= -7 : "bent after him as he leaves: " + shaped(Act.PIXELGUY, gone - 100).bend();
        Pose end = shaped(Act.PIXELGUY, length);
        assert end.brows() == 0 && end.browLift() == 0 && Math.abs(end.bend()) < 0.01f : "at rest by the end";
        assertTraits(Act.PIXELGUY, "actPixelguy", Mood.NEUTRAL, MusicRole.NOT_A_DANCE);
    }

    /**
     * His moves in {@code act}, one after another, in which he shows until {@code goneAt} and only ever goes on
     * {@code way}, -1 for the left and 1 for the right, or either way with 0. Nothing jumps: neither his way nor his hold, as he grabs the house and lets go of it.
     */
    private static List<Pixelguy.Move> beatsOn(int way, Choreography act, long goneAt) {
        List<Pixelguy.Move> beats = new ArrayList<>();
        Pixelguy last = act.pixelguyAt(0);
        for (long ms = 0; ms <= act.durationMillis(); ms++) {
            Pixelguy guy = act.pixelguyAt(ms);
            assert guy.showing() == ms < goneAt : "he shows until he is off, at " + ms;
            if (!guy.showing()) continue;
            if (beats.isEmpty() || beats.get(beats.size() - 1) != guy.move()) beats.add(guy.move());
            assert Math.abs(guy.x() - last.x()) < 0.005f && Math.abs(guy.lift() - last.lift()) < 0.005f
                    && Math.abs(guy.grip() - last.grip()) < 0.02f : "a jump at " + ms + ": " + last + " to " + guy;
            assert way * (guy.x() - last.x()) >= -1e-6f : "always on the same way, at " + ms;
            last = guy;
        }
        return beats;
    }

    /** He comes from the right, goes up on that side, sits on the tip for 4.5 s, goes down on the left and leaves there. */
    static void pixelguyClimbsTheHouseSitsOnItsRoofAndJogsOffToTheLeft() {
        Choreography act = Act.PIXELGUY_CLIMB.choreography();
        List<Pixelguy.Move> beats = beatsOn(-1, act, PixelguyClimbAct.GONE_AT_MS);
        Pixelguy first = act.pixelguyAt(0), last = act.pixelguyAt(PixelguyClimbAct.GONE_AT_MS - 1);
        for (long ms = 0; ms < PixelguyClimbAct.GONE_AT_MS; ms++) {
            Pixelguy guy = act.pixelguyAt(ms);
            if (guy.lift() == 0) assert guy.grip() == 0 : "on the floor he holds on to nothing: " + guy;
            boolean backwards = guy.x() < 0 && guy.move() != Pixelguy.Move.STAND && guy.move() != Pixelguy.Move.JOG;
            if (guy.x() != 0) assert guy.facingLeft() == !backwards : "facing the way he goes, but the roof as he goes down: " + guy;
        }
        Pixelguy.Move[] expected = {Pixelguy.Move.JOG, Pixelguy.Move.SNEAK, Pixelguy.Move.LOOK_UP, Pixelguy.Move.CROUCH, Pixelguy.Move.LEAP,
                Pixelguy.Move.HANG, Pixelguy.Move.PULL_UP, Pixelguy.Move.CLIMB, Pixelguy.Move.CROUCH,
                Pixelguy.Move.LOOK_LEFT, Pixelguy.Move.SIT, Pixelguy.Move.LOOK_RIGHT, Pixelguy.Move.SIT, Pixelguy.Move.LOOK_LEFT, Pixelguy.Move.SIT,
                Pixelguy.Move.CROUCH,
                Pixelguy.Move.CLIMB, Pixelguy.Move.PULL_UP, Pixelguy.Move.HANG, Pixelguy.Move.LEAP, Pixelguy.Move.LAND, Pixelguy.Move.CROUCH,
                Pixelguy.Move.STAND, Pixelguy.Move.JOG};
        assert beats.equals(Arrays.asList(expected)) : "the beats: " + beats;
        assert first.x() >= PixelguyRoute.OFF && last.x() <= -PixelguyRoute.OFF + 0.02f : "from the right to the left: " + first + ", " + last;
        Pixelguy seated = act.pixelguyAt(PixelguyClimbAct.SITS_AT_MS + 1000);
        assert seated.x() == 0 && seated.grip() == 1 && seated.lift() > 0.8f : "on the middle of the roof: " + seated;
        assert PixelguyClimbAct.GETS_UP_AT_MS - PixelguyClimbAct.SITS_AT_MS == 4500 : "he sits for 4.5 s";
        assertTraits(Act.PIXELGUY_CLIMB, "actPixelguy", Mood.NEUTRAL, MusicRole.NOT_A_DANCE);
    }

    /**
     * Seated he faces us, looks to the right, to us again, to the left and to us again, turning his head halfway first and
     * on the way back, and is never mirrored, so his light falls from one side all the while.
     */
    static void pixelguySeatedLooksToBothSides() {
        List<String> looks = new ArrayList<>();
        Pixelguy seated = Act.PIXELGUY_CLIMB.choreography().pixelguyAt(PixelguyClimbAct.SITS_AT_MS);
        for (long ms = PixelguyClimbAct.SITS_AT_MS; ms < PixelguyClimbAct.GETS_UP_AT_MS; ms++) {
            Pixelguy guy = Act.PIXELGUY_CLIMB.choreography().pixelguyAt(ms);
            assert guy.x() == 0 && guy.lift() == seated.lift() && guy.grip() == 1 : "he keeps his seat, at " + ms + ": " + guy;
            assert !guy.facingLeft() : "seated he is never mirrored, at " + ms;
            String side = guy.move() == Pixelguy.Move.LOOK_LEFT ? "left" : "right";
            String look = guy.move() == Pixelguy.Move.SIT ? "us" : guy.progress() == 0 ? "halfway " + side : side;
            if (looks.isEmpty() || !looks.get(looks.size() - 1).equals(look)) looks.add(look);
        }
        assert looks.equals(Arrays.asList("us", "halfway right", "right", "halfway right", "us", "halfway left", "left", "halfway left", "us")) : looks;
    }

    /** It suspects nothing until he grabs it, then starts, looks up at him, blinks, smiles and bends after him. */
    static void theHouseIsAstonishedByTheClimber() {
        long grab = PixelguyClimbAct.GRAB_AT_MS, sits = PixelguyClimbAct.SITS_AT_MS;
        for (long ms = 0; ms <= grab; ms += 20) {
            Pose pose = shaped(Act.PIXELGUY_CLIMB, ms);
            assert pose.brows() == 0 && pose.bend() == 0 && pose.eyeSize() == 1 && pose.mouth() == MouthShape.SMILE && pose.lookX() <= 0
                    : "it suspects nothing and looks the other way, at " + ms;
        }
        Pose startled = shaped(Act.PIXELGUY_CLIMB, grab + 300), climbed = shaped(Act.PIXELGUY_CLIMB, grab + 600);
        assert startled.eyeSize() > 1.15f && startled.browLift() > 0.9f && startled.mouth() == MouthShape.ROUND : "big eyes, brows up and an O";
        assert startled.lookX() > 0.9f : "it looks at him: " + startled.lookX();
        assert climbed.bend() > 5 : "bent toward him: " + climbed.bend();
        assert shaped(Act.PIXELGUY_CLIMB, sits + 90).scaleY() < 0.92f : "it gives under him as he sits down";
        Pose watching = shaped(Act.PIXELGUY_CLIMB, sits + 700);
        assert watching.lookY() < -0.9f && Math.abs(watching.lookX()) < 0.01f : "it looks up at him: " + watching.lookX() + ", " + watching.lookY();
        assert Math.abs(watching.bend()) < 0.01f && watching.brows() == 1 && watching.mouth() == MouthShape.ROUND : "upright, still in wonder";
        int blinks = 0;
        boolean shut = false;
        for (long ms = sits; ms < PixelguyClimbAct.GETS_UP_AT_MS; ms += 10) {
            boolean now = shaped(Act.PIXELGUY_CLIMB, ms).eyeOpenness() < 0.2f;
            if (now && !shut) blinks++;
            shut = now;
        }
        assert blinks == 2 : "it blinks twice: " + blinks;
        Pose smiling = shaped(Act.PIXELGUY_CLIMB, PixelguyClimbAct.GETS_UP_AT_MS - 200);
        assert smiling.mouth() == MouthShape.SMILE && smiling.eyeSize() == 1 && smiling.lookY() < -0.9f : "then smiles up at him";
        Pose after = shaped(Act.PIXELGUY_CLIMB, PixelguyClimbAct.GONE_AT_MS - 100), end = shaped(Act.PIXELGUY_CLIMB, PixelguyClimbAct.DURATION_MS);
        assert after.bend() < -5 && after.lookX() < -0.9f : "bent after him as he leaves: " + after.bend();
        assert end.brows() == 0 && Math.abs(end.bend()) < 0.01f : "at rest by the end";
    }

    /**
     * He comes down a rope from above, sits on the tip, slides down the left side of the roof, is bumped off beside the
     * wall, flies up, turns a somersault, lands and jogs off to the left.
     */
    static void pixelguyDropsInOnARopeSlidesDownTheRoofAndIsBumpedOff() {
        Choreography act = Act.PIXELGUY_DROP_IN.choreography();
        List<Pixelguy.Move> beats = beatsOn(-1, act, PixelguyDropInAct.GONE_AT_MS);
        Pixelguy first = act.pixelguyAt(0), last = first;
        float highest = 0;
        for (long ms = 0; ms < PixelguyDropInAct.GONE_AT_MS; ms++) {
            Pixelguy guy = act.pixelguyAt(ms);
            boolean toUs = guy.move() == Pixelguy.Move.SIT || guy.move() == Pixelguy.Move.LOOK_LEFT;
            assert guy.facingLeft() != toUs : "facing the way he goes, seated us: " + guy;
            if (guy.move() == Pixelguy.Move.ROPE) assert guy.grip() == 0 && guy.lift() <= last.lift() : "down the rope, not held by the house: " + guy;
            if (ms >= PixelguyDropInAct.BUMP_AT_MS) {
                assert guy.grip() == 0 : "off the house for good: " + guy;
                highest = Math.max(highest, guy.lift());
            }
            last = guy;
        }
        Pixelguy.Move[] expected = {Pixelguy.Move.ROPE, Pixelguy.Move.LOOK_LEFT, Pixelguy.Move.SIT, Pixelguy.Move.LOOK_LEFT, Pixelguy.Move.SLIDE,
                Pixelguy.Move.TOSSED, Pixelguy.Move.SOMERSAULT, Pixelguy.Move.LAND, Pixelguy.Move.CROUCH, Pixelguy.Move.STAND, Pixelguy.Move.JOG};
        assert beats.equals(Arrays.asList(expected)) : "the beats: " + beats;
        assert first.lift() == PixelguyDropInAct.ABOVE && last.x() <= -PixelguyRoute.OFF + 0.02f : "from above to the left: " + first + ", " + last;
        assert highest > act.pixelguyAt(PixelguyDropInAct.BUMP_AT_MS).lift() + 0.3f : "bumped high up: " + highest;
        assertTraits(Act.PIXELGUY_DROP_IN, "actPixelguy", Mood.NEUTRAL, MusicRole.NOT_A_DANCE);
    }

    /** It suspects nothing until the rope hits it, looks up with an "o", smiles once he sits, swings its hips and grins after him. */
    static void theHouseWatchesHimComeAndBumpsHimWithItsSide() {
        long hit = PixelguyDropInAct.ROPE_HITS_AT_MS, bump = PixelguyDropInAct.BUMP_AT_MS, gone = PixelguyDropInAct.GONE_AT_MS;
        for (long ms = 0; ms <= hit; ms += 10) {
            Pose pose = shaped(Act.PIXELGUY_DROP_IN, ms);
            assert pose.brows() == 0 && pose.bend() == 0 && pose.scaleY() == 1 && pose.lookY() == 0 && pose.mouth() == MouthShape.SMILE : "it suspects nothing at " + ms;
        }
        assert shaped(Act.PIXELGUY_DROP_IN, hit + 130).scaleY() < 0.96f : "the rope's end hits it";
        Pose startled = shaped(Act.PIXELGUY_DROP_IN, hit + 400), sitting = shaped(Act.PIXELGUY_DROP_IN, PixelguyDropInAct.SITS_AT_MS + 90);
        assert startled.eyeSize() > 1.12f && startled.browLift() > 0.9f && startled.mouth() == MouthShape.ROUND && startled.lookY() < -0.9f
                : "it starts and looks up";
        assert sitting.scaleY() < 0.92f : "it gives under him as he sits down";
        assert shaped(Act.PIXELGUY_DROP_IN, PixelguyDropInAct.SLIDES_AT_MS).mouth() == MouthShape.SMILE : "then smiles";
        Pose windUp = shaped(Act.PIXELGUY_DROP_IN, bump - 150), hips = shaped(Act.PIXELGUY_DROP_IN, bump + 60);
        assert windUp.offsetX() > 0.15f && windUp.tilt() > 2 && windUp.counterBend() > 4 : "it swings its hips to the right first";
        assert hips.offsetX() < 0.05f && hips.tilt() < -1 && hips.counterBend() < -8 : "then to the left, ahead of its roof";
        assert shaped(Act.PIXELGUY_DROP_IN, bump + 300).browLift() > 0.9f : "its brows shoot up as he flies";
        Pose grin = shaped(Act.PIXELGUY_DROP_IN, gone - 200), end = shaped(Act.PIXELGUY_DROP_IN, PixelguyDropInAct.DURATION_MS);
        assert grin.eyeSmile() > 0.8f && grin.bend() < -5 && grin.lookX() < -0.9f : "it grins and bends after him";
        assert end.brows() == 0 && end.eyeSmile() == 0 && Math.abs(end.bend()) < 0.01f : "at rest by the end";
    }

    /** The rope falls onto the tip, hangs straight where he holds it, never jumps and is gone before he slides far. */
    static void theRopeDropsShakesAsHeComesAndIsPulledUp() {
        Choreography act = Act.PIXELGUY_DROP_IN.choreography();
        Rope before = act.ropeAt(0);
        assert before.end() >= PixelguyDropInAct.ABOVE : "from above: " + before;
        Rope down = act.ropeAt(PixelguyDropInAct.ROPE_HITS_AT_MS);
        assert Math.abs(down.end() - PixelguyRoute.TIP_LIFT) < 0.05f : "down to the tip: " + down;
        float shaken = 0;
        for (long ms = 1; ms <= PixelguyDropInAct.DURATION_MS; ms++) {
            Rope rope = act.ropeAt(ms);
            if (!rope.showing()) {
                assert ms > PixelguyDropInAct.SITS_AT_MS && ms < PixelguyDropInAct.SLIDES_AT_MS && before.end() > 2.9f
                        : "gone once it is up, at " + ms + ": " + before;
                break;
            }
            assert Math.abs(rope.end() - before.end()) < 0.01f : "its end never jumps, at " + ms;
            for (float up = 1; up < 3; up += 0.1f) {
                if (rope.end() > up || before.end() > up) continue;
                assert Math.abs(rope.swingAt(up) - before.swingAt(up)) < 0.004f : "nor does it, at " + ms + ", " + up;
            }
            Pixelguy guy = act.pixelguyAt(ms);
            if (guy.move() == Pixelguy.Move.ROPE) {
                assert rope.swingAt(guy.lift() + 0.26f) == 0 && rope.swingAt(guy.lift() + 0.4f) == 0 : "straight from his hands up, at " + ms;
                if (guy.lift() > 1.3f && ms > 1800) shaken = Math.max(shaken, Math.abs(rope.swingAt(rope.end())));
            }
            before = rope;
        }
        assert act.ropeAt(PixelguyDropInAct.SLIDES_AT_MS) == Rope.NONE : "out of his way as he slides";
        assert shaken > 0.015f : "it shakes before he can be seen: " + shaken;
        assert Rope.of(2, 2, 0.1f, 0.1f).swingAt(1) == 0 && !Rope.NONE.showing() : "held at its end it does not swing";
        for (float bad : new float[] {Float.NaN, Float.POSITIVE_INFINITY}) {
            try {
                Rope.of(bad, 1, 0, 0);
                assert false : "refused: " + bad;
            } catch (IllegalArgumentException expected) {
                // as it should
            }
        }
    }

    /** He runs in from beyond the left edge, past the house and on beyond the right one, and does nothing else. */
    static void pixelguyRunsThroughFromTheLeftToTheRight() {
        Choreography act = Act.PIXELGUY_RUN_THROUGH.choreography();
        List<Pixelguy.Move> beats = beatsOn(1, act, PixelguyRunThroughAct.GONE_AT_MS);
        assert beats.equals(Arrays.asList(Pixelguy.Move.RUN)) : "he only runs: " + beats;
        Pixelguy first = act.pixelguyAt(0), last = act.pixelguyAt(PixelguyRunThroughAct.GONE_AT_MS - 1);
        assert first.x() <= -PixelguyRoute.OFF && last.x() >= PixelguyRoute.OFF - 0.02f : "from the left to the right: " + first + ", " + last;
        for (long ms = 0; ms < PixelguyRunThroughAct.GONE_AT_MS; ms++) {
            Pixelguy guy = act.pixelguyAt(ms);
            assert !guy.facingLeft() && guy.lift() == 0 && guy.grip() == 0 : "on the floor, facing the way he goes: " + guy;
        }
        assertTraits(Act.PIXELGUY_RUN_THROUGH, "actPixelguy", Mood.NEUTRAL, MusicRole.NOT_A_DANCE);
    }

    /**
     * It suspects nothing until he is in view, starts and looks at him, its body after its eyes, turns with him as he
     * passes and keeps looking and bending after him once he is gone, blinking twice.
     */
    static void theHouseWatchesHimRunThroughAndLooksAfterHim() {
        long notices = PixelguyRunThroughAct.NOTICES_AT_MS, gone = PixelguyRunThroughAct.GONE_AT_MS, length = PixelguyRunThroughAct.DURATION_MS;
        for (long ms = 0; ms <= notices; ms += 10) {
            Pose pose = shaped(Act.PIXELGUY_RUN_THROUGH, ms);
            assert pose.brows() == 0 && pose.bend() == 0 && pose.eyeSize() == 1 && pose.scaleY() == 1 && pose.lookX() == 0 && pose.mouth() == MouthShape.SMILE
                    : "it suspects nothing at " + ms;
        }
        Pose glanced = shaped(Act.PIXELGUY_RUN_THROUGH, notices + 150), startled = shaped(Act.PIXELGUY_RUN_THROUGH, notices + 400);
        assert glanced.lookX() < -0.95f && glanced.bend() == 0 : "the eyes first: " + glanced.lookX() + ", " + glanced.bend();
        assert startled.eyeSize() > 1.12f && startled.browLift() > 0.9f && startled.mouth() == MouthShape.ROUND && startled.scaleY() > 1.05f
                : "big eyes, brows up, an o and a stretch";
        assert startled.bend() < -5 : "then the body: " + startled.bend();

        // Eyes and body swing across with him, the eyes ahead, neither ever back or in a jump.
        long eyesAcross = 0, bodyAcross = 0;
        Pose last = startled;
        for (long ms = notices + 401; ms <= gone; ms++) {
            Pose pose = shaped(Act.PIXELGUY_RUN_THROUGH, ms);
            assert pose.lookX() >= last.lookX() - 1e-5f && pose.bend() >= last.bend() - 1e-5f : "on to the right only, at " + ms;
            assert pose.lookX() - last.lookX() < 0.01f && pose.bend() - last.bend() < 0.05f : "no jump at " + ms;
            if (eyesAcross == 0 && pose.lookX() > 0) eyesAcross = ms;
            if (bodyAcross == 0 && pose.bend() > 0) bodyAcross = ms;
            last = pose;
        }
        assert Math.abs(eyesAcross - gone / 2) < 5 : "the eyes are on him as he passes the middle: " + eyesAcross;
        assert Math.abs(bodyAcross - eyesAcross - PixelguyWatch.BODY_BEHIND_MS) < 5 : "the body 150 ms behind them: " + bodyAcross;
        Pose calm = shaped(Act.PIXELGUY_RUN_THROUGH, notices + 1300);
        assert calm.eyeSize() == 1 && calm.browLift() == 0 && calm.scaleY() == 1 && calm.mouth() == MouthShape.SMILE : "calm again as he has passed";

        int blinks = 0;
        boolean shut = false;
        for (long ms = gone; ms <= length - 700; ms += 10) {
            Pose pose = shaped(Act.PIXELGUY_RUN_THROUGH, ms);
            assert pose.lookX() > 0.99f && pose.bend() > 5.9f && pose.tilt() > 1.4f && pose.brows() == 1 : "still looking after him, at " + ms;
            boolean now = pose.eyeOpenness() < 0.2f;
            if (now && !shut) blinks++;
            shut = now;
        }
        assert blinks == 2 : "it blinks twice: " + blinks;
        Pose end = shaped(Act.PIXELGUY_RUN_THROUGH, length);
        assert end.brows() == 0 && end.lookX() == 0 && Math.abs(end.bend()) < 0.01f && end.eyeOpenness() == 1 : "at rest by the end";
    }

    /**
     * He pushes in from beyond the left edge, jumps half a turn on the left of the house, rolls on with his back to us, turns back
     * on the floor in front of it, does a heelflip on its right and leaves on two wheels. He rolls at one speed until he has landed, then at half of it.
     */
    static void pixelguySkatesPastWithATurnAHeelflipAndAManual() {
        Choreography act = Act.PIXELGUY_SKATE.choreography();
        List<Pixelguy.Move> beats = beatsOn(1, act, PixelguySkateAct.GONE_AT_MS);
        assert beats.equals(Arrays.asList(Pixelguy.Move.PUSH, Pixelguy.Move.RIDE, Pixelguy.Move.POP, Pixelguy.Move.SKATE_TURN, Pixelguy.Move.FAKIE,
                Pixelguy.Move.SKATE_TURN, Pixelguy.Move.RIDE, Pixelguy.Move.POP, Pixelguy.Move.HEELFLIP, Pixelguy.Move.RIDE, Pixelguy.Move.MANUAL)) : "his beats: " + beats;
        assertFlies(act, PixelguySkateAct.TURN_AT_MS, PixelguySkateAct.TURN_AIR_MS);
        assertFlies(act, PixelguySkateAct.FLIP_AT_MS, PixelguySkateAct.FLIP_AIR_MS);
        long manualAt = PixelguySkateAct.ROUTE.startOf(Pixelguy.Move.MANUAL);
        for (long ms = 0; ms < PixelguySkateAct.GONE_AT_MS; ms++) {
            Pixelguy guy = act.pixelguyAt(ms);
            assert !guy.facingLeft() && guy.grip() == 0 : "never mirrored, never on the house: " + guy;
            boolean flying = ms > PixelguySkateAct.TURN_AT_MS && ms < PixelguySkateAct.TURNED_AT_MS || ms > PixelguySkateAct.FLIP_AT_MS && ms < PixelguySkateAct.FLIPPED_AT_MS;
            assert flying == (guy.lift() > 0) : "off the floor only in his two tricks, at " + ms + ": " + guy;
            if (ms + 100 >= PixelguySkateAct.GONE_AT_MS || ms + 100 > PixelguySkateAct.FLIPPED_AT_MS && ms < manualAt) continue;
            float speed = (act.pixelguyAt(ms + 100).x() - guy.x()) / 0.1f;
            assert Math.abs(speed - (ms < manualAt ? 0.5f : 0.25f)) < 1e-3f : "house widths a second at " + ms + ": " + speed;
        }
        float turnFrom = act.pixelguyAt(PixelguySkateAct.TURN_AT_MS).x(), turnTo = act.pixelguyAt(PixelguySkateAct.TURNED_AT_MS).x();
        float flipFrom = act.pixelguyAt(PixelguySkateAct.FLIP_AT_MS).x(), flipTo = act.pixelguyAt(PixelguySkateAct.FLIPPED_AT_MS).x();
        assert turnFrom < -0.6f && turnTo < -0.4f && flipFrom > 0.35f && flipTo > 0.6f : "a trick on either side of the house: " + turnFrom + " to " + turnTo + ", " + flipFrom + " to " + flipTo;
        float pivot = act.pixelguyAt(PixelguySkateAct.PIVOT_AT_MS + PixelguySkateAct.PIVOT_MS / 2).x();
        assert Math.abs(pivot) < 0.15f : "he turns back in front of it: " + pivot;
        assert act.pixelguyAt(PixelguySkateAct.TURN_AT_MS + 100).progress() < 0.2f && act.pixelguyAt(PixelguySkateAct.PIVOT_AT_MS + 10).progress() > 0.9f
                : "half a turn in the air, and backwards through it on the floor";
        assertTraits(Act.PIXELGUY_SKATE, "actPixelguy", Mood.NEUTRAL, MusicRole.NOT_A_DANCE);
    }

    /** From {@code takeOff} he flies on one parabola for {@code airMs}, whatever he does on it, at the gravity of his somersault. */
    private static void assertFlies(Choreography act, long takeOff, long airMs) {
        for (long into = 0; into <= airMs; into++) {
            float lift = act.pixelguyAt(takeOff + into).lift(), meant = PixelguyRoute.bowOf(airMs) * Easing.arc(into / (float) airMs);
            assert Math.abs(lift - meant) < 1e-4f : "on his parabola " + into + " ms after take-off: " + lift + ", not " + meant;
        }
    }

    /**
     * It suspects nothing until he is in view, watches him with raised brows, makes an "o" at the half turn, has bigger eyes
     * yet and stretches at the heelflip, then hops twice, grinning with its eyes squeezed, and looks after him until he is gone.
     */
    static void theHouseGapesAtHimHopsForJoyAndLooksAfterHim() {
        long notices = PixelguySkateAct.NOTICES_AT_MS, gone = PixelguySkateAct.GONE_AT_MS, length = PixelguySkateAct.DURATION_MS;
        for (long ms = 0; ms <= notices; ms += 10) {
            Pose pose = shaped(Act.PIXELGUY_SKATE, ms);
            assert pose.brows() == 0 && pose.bend() == 0 && pose.eyeSize() == 1 && pose.lookX() == 0 && pose.mouth() == MouthShape.SMILE : "it suspects nothing at " + ms;
        }
        Pose curious = shaped(Act.PIXELGUY_SKATE, notices + 600), gapes = shaped(Act.PIXELGUY_SKATE, PixelguySkateAct.TURN_AT_MS + 300);
        Pose amazed = shaped(Act.PIXELGUY_SKATE, PixelguySkateAct.FLIP_AT_MS + 300);
        assert curious.lookX() < -0.99f && curious.bend() < -5.9f && curious.mouth() == MouthShape.SMILE && curious.browLift() > 0.3f && curious.eyeSize() > 1.04f : "curious, bent toward him";
        assert gapes.mouth() == MouthShape.ROUND && gapes.eyeSize() > 1.09f && gapes.browLift() > 0.7f && gapes.scaleY() == 1 : "an o at the half turn";
        assert amazed.mouth() == MouthShape.ROUND && amazed.eyeSize() > 1.19f && amazed.browLift() > 0.95f && amazed.scaleY() > 1.05f && amazed.eyeOpenness() == 1
                : "bigger eyes yet and a stretch at the heelflip";

        Pose last = curious;
        for (long ms = notices + 601; ms <= length; ms++) {
            Pose pose = shaped(Act.PIXELGUY_SKATE, ms);
            assert Math.abs(pose.lookX() - last.lookX()) < 0.01f && Math.abs(pose.bend() - last.bend()) < 0.05f && Math.abs(pose.eyeSize() - last.eyeSize()) < 0.01f
                    && Math.abs(pose.scaleY() - last.scaleY()) < 0.01f && Math.abs(pose.offsetY() - last.offsetY()) < 0.005f : "no jump at " + ms;
            if (ms <= gone) assert pose.lookX() >= last.lookX() - 1e-5f && pose.bend() >= last.bend() - 1e-5f : "it only turns on with him, at " + ms;
            last = pose;
        }
        Pose first = shaped(Act.PIXELGUY_SKATE, PixelguySkateAct.FIRST_HOP_AT_MS + (long) (Hop.APEX * Hop.DURATION_MS));
        Pose second = shaped(Act.PIXELGUY_SKATE, PixelguySkateAct.SECOND_HOP_AT_MS + (long) (Hop.APEX * Hop.DURATION_MS));
        assert first.offsetY() < -0.13f && second.offsetY() < -0.09f && second.offsetY() > first.offsetY() : "two hops, the second lower: " + first.offsetY() + ", " + second.offsetY();
        for (Pose hop : new Pose[] {first, second}) assert hop.eyeSmile() > 0.8f && hop.mouth() == MouthShape.OPEN && hop.bend() > 5.9f : "grinning after him, its eyes squeezed";

        int blinks = 0;
        boolean shut = false;
        for (long ms = gone - 1500; ms <= length - 700; ms += 10) {
            Pose pose = shaped(Act.PIXELGUY_SKATE, ms);
            assert pose.lookX() > 0.99f && pose.bend() > 5.9f && pose.mouth() == MouthShape.SMILE && pose.eyeSmile() < 0.01f : "calm, it looks after him at " + ms;
            boolean now = pose.eyeOpenness() < 0.2f;
            if (now && !shut) blinks++;
            shut = now;
        }
        assert blinks == 2 : "it blinks twice: " + blinks;
        assert last.brows() == 0 && last.lookX() == 0 && Math.abs(last.bend()) < 0.01f && last.eyeOpenness() == 1 && last.eyeSmile() == 0 : "at rest by the end";
    }

    /**
     * He sinks from above, fast and then steadily, floating to the right and the left, lands to the left of the house, looks up
     * at it, turns to his parachute, gathers it, swings the pack onto his back and strolls off to the left. Nothing jumps.
     */
    static void pixelguySinksDownOnAParachuteGathersItAndStrollsOffWithIt() {
        Choreography act = Act.PIXELGUY_PARACHUTE.choreography();
        long lands = PixelguyParachuteAct.LANDS_AT_MS, gone = PixelguyParachuteAct.GONE_AT_MS;
        List<Pixelguy.Move> beats = new ArrayList<>();
        Pixelguy last = act.pixelguyAt(0);
        assert last.lift() == PixelguyParachuteAct.ABOVE : "from above: " + last;
        int turns = 0;
        float way = -1;
        for (long ms = 0; ms <= act.durationMillis(); ms++) {
            Pixelguy guy = act.pixelguyAt(ms);
            assert guy.showing() == ms < gone && guy.grip() == 0 : "he shows until he is off, at " + ms;
            if (!guy.showing()) continue;
            if (beats.isEmpty() || beats.get(beats.size() - 1) != guy.move()) beats.add(guy.move());
            assert Math.abs(guy.x() - last.x()) < 0.002f && guy.lift() <= last.lift() && last.lift() - guy.lift() < 0.003f : "a jump at " + ms + ": " + last + " to " + guy;
            assert guy.facingLeft() == ms >= lands + 1400 : "to the house until he has looked up at it, then to the left: " + guy;
            if (ms < lands) {
                assert guy.move() == Pixelguy.Move.PARACHUTE && guy.lift() > 0 : "in the air: " + guy;
                assert Math.abs(guy.progress() - last.progress()) < 0.003f : "he swings softly, at " + ms;
                if (Math.signum(guy.x() - last.x()) == -way) {
                    turns++;
                    way = -way;
                }
            } else {
                assert guy.lift() == 0 : "on the floor: " + guy;
            }
            last = guy;
        }
        assert turns == 4 : "to the left and the right by turns, three times to the left: " + turns;
        assert Math.abs(act.pixelguyAt(lands - 1000).lift() - act.pixelguyAt(lands - 500).lift() - 0.21f) < 0.001f : "steadily down at last";
        assert beats.equals(Arrays.asList(Pixelguy.Move.PARACHUTE, Pixelguy.Move.LAND, Pixelguy.Move.CROUCH, Pixelguy.Move.STAND, Pixelguy.Move.LOOK_UP,
                Pixelguy.Move.STAND, Pixelguy.Move.CROUCH, Pixelguy.Move.GATHER, Pixelguy.Move.SHOULDER, Pixelguy.Move.CARRY)) : beats.toString();
        assert last.x() <= -PixelguyRoute.OFF + 0.02f : "off to the left: " + last;
        assertTraits(Act.PIXELGUY_PARACHUTE, "actPixelguy", Mood.NEUTRAL, MusicRole.NOT_A_DANCE);
    }

    /** The parachute goes where he goes and leans the other way than he swings; then it falls, lies in a heap and is gathered, and is gone once it is packed. */
    static void hisParachuteFallsLiesAndIsGathered() {
        Choreography act = Act.PIXELGUY_PARACHUTE.choreography();
        List<Parachute.State> states = new ArrayList<>();
        float mostLeft = 1, mostRight = 0;
        for (long ms = 0; ms <= act.durationMillis(); ms++) {
            Parachute parachute = act.parachuteAt(ms);
            Pixelguy guy = act.pixelguyAt(ms);
            assert parachute.showing() == ms < PixelguyParachuteAct.ROUTE.endOf(Pixelguy.Move.GATHER) : "until it is packed, at " + ms;
            if (!parachute.showing()) continue;
            if (states.isEmpty() || states.get(states.size() - 1) != parachute.state()) states.add(parachute.state());
            assert parachute.x() == guy.x() && parachute.lift() == guy.lift() : "its lines in his hands: " + parachute + ", " + guy;
            assert (parachute.state() == Parachute.State.OPEN) == (guy.move() == Pixelguy.Move.PARACHUTE) : "open while he hangs on it: " + parachute;
            if (parachute.state() != Parachute.State.OPEN) continue;
            assert Math.abs(parachute.progress() + guy.progress() - 1) < 1e-6f : "the one leans as far as the other swings: " + parachute + ", " + guy;
            mostLeft = Math.min(mostLeft, parachute.progress());
            mostRight = Math.max(mostRight, parachute.progress());
        }
        assert states.equals(Arrays.asList(Parachute.State.values())) : states.toString();
        assert mostLeft < 0.01f && mostRight > 0.99f : "it leans all the way to both sides: " + mostLeft + " to " + mostRight;
        assert !Parachute.NONE.showing();
        for (Runnable bad : Arrays.<Runnable>asList(
                () -> Parachute.of(Float.NaN, 0, Parachute.State.OPEN, 0), () -> Parachute.of(0, -0.1f, Parachute.State.OPEN, 0),
                () -> Parachute.of(0, Float.POSITIVE_INFINITY, Parachute.State.OPEN, 0), () -> Parachute.of(0, 0, null, 0),
                () -> Parachute.of(0, 0, Parachute.State.HEAP, 1.01f), () -> Parachute.of(0, 0, Parachute.State.HEAP, Float.NaN))) {
            try {
                bad.run();
            } catch (IllegalArgumentException expected) {
                continue;
            }
            throw new AssertionError("refused");
        }
    }

    /**
     * It looks up for him a second before he can be seen, makes a round "o" as he comes and until he lands, laughs and hops
     * as he looks up at it, watches him gather with open eyes, grins after him and looks after him.
     */
    static void theHouseLooksUpForHimAndHopsForJoyThatHeHasLanded() {
        long sees = PixelguyParachuteAct.SEES_AT_MS, lands = PixelguyParachuteAct.LANDS_AT_MS, hop = PixelguyParachuteAct.HOP_AT_MS;
        for (long ms = 0; ms <= PixelguyParachuteAct.LOOKS_UP_AT_MS; ms += 10) {
            Pose pose = shaped(Act.PIXELGUY_PARACHUTE, ms);
            assert pose.lookY() == 0 && pose.brows() == 0 && pose.bend() == 0 : "it suspects nothing at " + ms;
        }
        Pose looksUp = shaped(Act.PIXELGUY_PARACHUTE, sees - 500), startled = shaped(Act.PIXELGUY_PARACHUTE, sees + 400);
        assert looksUp.lookY() < -0.99f && looksUp.brows() == 1 && looksUp.mouth() == MouthShape.SMILE : "up, half a second before it sees him";
        assert startled.eyeSize() > 1.12f && startled.browLift() > 0.9f && startled.mouth() == MouthShape.ROUND : "big eyes, brows up and an o";
        Pose sinking = shaped(Act.PIXELGUY_PARACHUTE, lands - 100);
        assert sinking.mouth() == MouthShape.ROUND && sinking.lookX() < -0.99f && sinking.lookY() > -0.3f && sinking.bend() < -5.9f : "it marvels until he is down";
        Choreography act = Act.PIXELGUY_PARACHUTE.choreography();
        assert act.pixelguyAt(hop).move() == Pixelguy.Move.LOOK_UP && act.pixelguyAt(hop + Hop.DURATION_MS).move() == Pixelguy.Move.LOOK_UP : "he sees it hop";
        Pose top = shaped(Act.PIXELGUY_PARACHUTE, hop + 190);
        assert top.offsetY() < -0.13f && top.mouth() == MouthShape.OPEN && top.eyeSmile() > 0.99f : "it hops, laughing: " + top.offsetY();
        Pose watching = shaped(Act.PIXELGUY_PARACHUTE, PixelguyParachuteAct.ROUTE.startOf(Pixelguy.Move.GATHER) + 700);
        assert watching.eyeSmile() == 0 && watching.mouth() == MouthShape.SMILE && watching.bend() < -5.9f && watching.lookY() > 0.3f : "it watches him gather";
        Pose grin = shaped(Act.PIXELGUY_PARACHUTE, PixelguyParachuteAct.ROUTE.startOf(Pixelguy.Move.CARRY) + 1000), end = shaped(Act.PIXELGUY_PARACHUTE, PixelguyParachuteAct.DURATION_MS);
        assert grin.eyeSmile() > 0.8f && grin.lookX() < -0.99f && grin.bend() < -5.9f : "it grins after him";
        Pose after = shaped(Act.PIXELGUY_PARACHUTE, PixelguyParachuteAct.GONE_AT_MS - 600);
        assert after.eyeSmile() == 0 && after.lookX() < -0.99f && after.bend() < -5.9f : "and looks after him, its eyes open again";
        assert end.eyeSmile() == 0 && end.brows() == 0 && end.lookX() == 0 && Math.abs(end.bend()) < 0.01f : "at rest by the end";
    }


    /**
     * He comes from the right, sneaks up to one place beside the house, casts his spell there, all its pictures in order and
     * the thrust's two by turns, giggles, turns round and runs off to where he came from.
     */
    static void pixelguySneaksUpCastsASpellAndRunsOffToTheRight() {
        Choreography act = Act.PIXELGUY_SPELL.choreography();
        List<Pixelguy.Move> beats = beatsOn(0, act, PixelguySpellAct.GONE_AT_MS);
        assert beats.equals(Arrays.asList(Pixelguy.Move.JOG, Pixelguy.Move.SNEAK, Pixelguy.Move.LOOK_UP, Pixelguy.Move.CONJURE, Pixelguy.Move.GIGGLE,
                Pixelguy.Move.CROUCH, Pixelguy.Move.RUN)) : beats;
        assert act.pixelguyAt(0).x() >= PixelguyRoute.OFF && act.pixelguyAt(PixelguySpellAct.GONE_AT_MS - 1).x() >= PixelguyRoute.OFF - 0.02f : "from the right and back";
        float last = 0;
        for (long ms = 0; ms < PixelguySpellAct.GONE_AT_MS; ms++) {
            Pixelguy guy = act.pixelguyAt(ms);
            boolean leaving = guy.move() == Pixelguy.Move.CROUCH || guy.move() == Pixelguy.Move.RUN;
            assert guy.facingLeft() != leaving && guy.lift() == 0 && guy.grip() == 0 : "facing the house until he leaves, on the floor: " + guy;
            if (guy.move() != Pixelguy.Move.JOG && guy.move() != Pixelguy.Move.SNEAK && guy.move() != Pixelguy.Move.RUN) {
                assert guy.x() == PixelguySpellAct.CASTS_AT : "in one place: " + guy;
            }
            if (guy.move() == Pixelguy.Move.CONJURE && guy.progress() < 13 / 15f) {
                assert guy.progress() >= last : "one picture after another, at " + ms;
                last = guy.progress();
            }
        }
        assertTraits(Act.PIXELGUY_SPELL, "actPixelguy", Mood.NEUTRAL, MusicRole.NOT_A_DANCE);
    }

    /**
     * It looks the other way until he sweeps his arms, leans over to see, ducks, and is thrown back and stretched as the
     * spell hits and it turns into pixels, a step at a time. It gapes, looks down at itself, blinking twice, then at him
     * and after him, and turns smooth again once he is gone.
     */
    static void theSpellTurnsTheHouseIntoPixelsUntilHeIsGone() {
        long hit = PixelguySpellAct.HIT_AT_MS, gone = PixelguySpellAct.GONE_AT_MS, smooth = PixelguySpellAct.SMOOTH_AT_MS, length = PixelguySpellAct.DURATION_MS;
        for (long ms = 0; ms <= PixelguySpellAct.SWEEPS_AT_MS; ms += 10) {
            Pose pose = shaped(Act.PIXELGUY_SPELL, ms);
            assert pose.brows() == 0 && pose.bend() == 0 && pose.lookX() <= 0 && pose.lookX() >= -0.4f && pose.mouth() == MouthShape.SMILE : "it suspects nothing at " + ms;
        }
        Pose curious = shaped(Act.PIXELGUY_SPELL, PixelguySpellAct.SWEEPS_AT_MS + 850), ducked = shaped(Act.PIXELGUY_SPELL, hit - 100);
        assert curious.lookX() > 0.99f && curious.bend() > 2 && curious.bend() < 4 && curious.brows() == 1 : "it leans over to see: " + curious.bend();
        assert ducked.squash() < -0.08f : "it ducks as the sparks come: " + ducked.squash();
        Pose thrown = shaped(Act.PIXELGUY_SPELL, hit + 230);
        assert thrown.bend() < -5.9f && thrown.squash() > 0.1f && thrown.eyeOpenness() < 0.1f && thrown.browLift() > 1 : "thrown back, tall, its eyes shut: " + thrown.bend();

        float last = 0;
        for (long ms = 0; ms <= length; ms += 10) {
            Pose pose = shaped(Act.PIXELGUY_SPELL, ms);
            if (ms <= hit) assert pose.pixelation() == 0 : "smooth until the spell hits, at " + ms;
            else if (ms <= smooth) assert pose.pixelation() >= last : "into pixels and no way back, at " + ms;
            else assert pose.pixelation() <= last : "smooth again, at " + ms;
            if (ms >= hit + PixelTurn.MORPH_MS && ms <= smooth) assert pose.pixelation() == 1 && pose.mouth() == MouthShape.ROUND : "pixel Casita gapes at " + ms;
            last = pose.pixelation();
        }
        assert smooth > gone : "it stays enchanted until he is gone";

        int blinks = 0;
        boolean shut = false;
        for (long ms = PixelguySpellAct.LOOKS_DOWN_AT_MS + 200; ms <= PixelguySpellAct.LOOKS_BACK_AT_MS - 200; ms += 10) {
            Pose pose = shaped(Act.PIXELGUY_SPELL, ms);
            assert Math.abs(pose.lookX()) < 0.01f && pose.lookY() > 0.75f : "down at itself at " + ms;
            boolean now = pose.eyeOpenness() < 0.2f;
            if (now && !shut) blinks++;
            shut = now;
        }
        assert blinks == 2 : "it blinks twice: " + blinks;
        for (long ms = PixelguySpellAct.LOOKS_BACK_AT_MS + 650; ms < gone; ms += 10) {
            Pose pose = shaped(Act.PIXELGUY_SPELL, ms);
            assert pose.lookX() > 0.99f && pose.bend() > 3 && pose.browLift() > 0.99f : "at him and after him at " + ms;
        }
        Pose glad = shaped(Act.PIXELGUY_SPELL, PixelguySpellAct.SMILE_AT_MS + 300), end = shaped(Act.PIXELGUY_SPELL, length);
        assert glad.mouth() == MouthShape.SMILE && glad.eyeSmile() > 0.6f && glad.pixelation() < 0.01f : "smooth and glad";
        assert end.brows() == 0 && end.lookX() == 0 && end.bend() == 0 && end.eyeSmile() == 0 && end.eyeSize() == 1 : "at rest by the end";

        Pose before = shaped(Act.PIXELGUY_SPELL, 0);
        for (long ms = 1; ms <= length; ms++) {
            Pose pose = shaped(Act.PIXELGUY_SPELL, ms);
            assert Math.abs(pose.lookX() - before.lookX()) < 0.02f && Math.abs(pose.lookY() - before.lookY()) < 0.02f && Math.abs(pose.bend() - before.bend()) < 0.08f
                    && Math.abs(pose.squash() - before.squash()) < 0.01f : "no jump at " + ms;
            before = pose;
        }
    }

    /** From the first sweep on until a while after he has thrown it, the frame carries his spell, the same for the same moment. */
    static void theSpellPlaysWhileHeCastsIt() {
        assert new ShowFrame.Builder().pose(Pose.NEUTRAL).build().spell() == Spell.NONE && !Spell.NONE.showing() : "none by default";
        Choreography act = Act.PIXELGUY_SPELL.choreography();
        for (long ms = 0; ms <= PixelguySpellAct.DURATION_MS; ms++) {
            boolean casting = ms >= PixelguySpellAct.SWEEPS_AT_MS && ms < PixelguySpellAct.SWEEPS_AT_MS + Spell.LENGTH_MS;
            assert act.spellAt(ms).showing() == casting : "a spell while he casts it, at " + ms;
        }
        List<String> once = new ArrayList<>(), again = new ArrayList<>();
        act.spellAt(PixelguySpellAct.HIT_AT_MS + 90).each((x, up, cells, hue) -> once.add(x + " " + up + " " + cells + " " + hue));
        act.spellAt(PixelguySpellAct.HIT_AT_MS + 90).each((x, up, cells, hue) -> again.add(x + " " + up + " " + cells + " " + hue));
        assert !once.isEmpty() && once.equals(again) : "all from the clock";
        Spell.NONE.each((x, up, cells, hue) -> {
            throw new AssertionError("no spark without a spell");
        });
        ShowAnimator animator = new ActStage(Act.PIXELGUY_SPELL, new Random(5), 10).animator();
        assert animator.frameAt(0).spell() == Spell.NONE : "none in a pause";
    }

    /** It races in from the left, brakes to a full stop beside the house, stands, and shoots off to the right, faster and faster. Nothing jumps. */
    static void theSportsCarRacesInStopsBurnsItsTiresAndShootsOff() {
        Choreography act = Act.PIXELGUY_DRIVE_IN.choreography();
        long stops = SportsCarRide.STOPS_AT_MS, launch = SportsCarRide.LAUNCH_AT_MS, gone = SportsCarRide.GONE_AT_MS;
        SportsCar last = act.sportsCarAt(0);
        float speed = 0;
        assert last.x() < -2 : "from beyond the left edge: " + last;
        for (long ms = 0; ms <= act.durationMillis(); ms++) {
            SportsCar car = act.sportsCarAt(ms);
            assert car.showing() == ms < gone : "it shows until it is off, at " + ms;
            assert act.pixelguyAt(ms) == Pixelguy.NONE : "he is part of its frames";
            if (!car.showing()) continue;
            float step = car.x() - last.x();
            assert step >= 0 && step < 0.005f : "on to the right only, without a jump, at " + ms + ": " + step;
            assert Math.abs(car.pitch() - last.pitch()) < 0.05f && Math.abs(car.turnedToUs() - last.turnedToUs()) < 0.01f : "it rocks and he turns softly, at " + ms;
            if (ms >= stops && ms <= launch) assert car.x() == SportsCarRide.STOP_X : "it stands from " + stops + " to " + launch + ": " + car;
            if (ms > launch + 1) assert step >= speed - 1e-5f : "faster and faster, at " + ms;
            speed = step;
            last = car;
        }
        assert last.x() > 2 && speed > 0.003f : "beyond the right edge at full speed: " + last + ", " + speed;
        assert launch - stops > 3500 && launch - stops < 3800 : "it stands for " + (launch - stops) + " ms";
        assertTraits(Act.PIXELGUY_DRIVE_IN, "actPixelguy", Mood.NEUTRAL, MusicRole.NOT_A_DANCE);
    }

    /**
     * Its nose dives as it brakes and rises with each rev, in the burnout and as it shoots off; standing, he turns to us and
     * back before he revs; the engine shakes the body as it revs and burns; only the rear wheels spin in the burnout, and the
     * smoke begins with it and stays where it was.
     */
    static void thePartsOfTheSportsCarFollowItsWay() {
        Choreography act = Act.PIXELGUY_DRIVE_IN.choreography();
        long stops = SportsCarRide.STOPS_AT_MS, burnout = SportsCarRide.BURNOUT_AT_MS, launch = SportsCarRide.LAUNCH_AT_MS;
        SportsCar braking = act.sportsCarAt(stops - 400), standing = act.sportsCarAt(stops + 400), toUs = act.sportsCarAt(SportsCarRide.LOOKS_AT_US_MS + 400);
        assert act.sportsCarAt(100).frontSpins() && act.sportsCarAt(100).pitch() == 0 : "level as it races in, its wheels a blur";
        assert braking.pitch() == -SportsCar.MOST_PITCH && standing.pitch() == 0 : "its nose dives, and comes to rest: " + braking + ", " + standing;
        assert !standing.rearSpins() && !standing.frontSpins() && standing.turnedToUs() == 0 && toUs.turnedToUs() == 1 : "at rest he looks at us";
        assert act.sportsCarAt(SportsCarRide.REVS_AT_MS[0]).turnedToUs() == 0 : "and to the road again before he revs";
        for (long revs : SportsCarRide.REVS_AT_MS) {
            assert act.sportsCarAt(revs + SportsCarRide.REV_MS / 2).pitch() > 1.9f && act.sportsCarAt(revs + SportsCarRide.REV_MS).pitch() < 0.1f : "a rev lifts it: " + revs;
            assert shakes(act, revs + 80, 100) : "and shakes it";
        }
        SportsCar burning = act.sportsCarAt(burnout + 800), off = act.sportsCarAt(launch + 300);
        assert burning.pitch() == 1 && burning.rearSpins() && !burning.frontSpins() && shakes(act, burnout, launch - burnout) : "on the spot, the rear wheels spinning";
        assert off.pitch() == 2 && off.rearSpins() && off.frontSpins() && !shakes(act, launch, 500) && !shakes(act, stops, 1000) : "off, its nose up";
        assert !act.sportsCarAt(SportsCarRide.SMOKES_AT_MS - 1).smoke().showing() && burning.smoke().millis() == 800 - (SportsCarRide.SMOKES_AT_MS - burnout) : "smoking from the start of it";
        assert off.smoke().showing() && off.smoke().carX() == SportsCarRide.STOP_X : "the smoke stays: " + off;
        assert !SportsCar.NONE.showing() && !TireSmoke.NONE.showing();
        for (Runnable bad : Arrays.<Runnable>asList(
                () -> SportsCar.of(Float.NaN, 0, 0, 0, false, false, false, TireSmoke.NONE), () -> SportsCar.of(0, -1, 0, 0, false, false, false, TireSmoke.NONE),
                () -> SportsCar.of(0, 0, 2.1f, 0, false, false, false, TireSmoke.NONE), () -> SportsCar.of(0, 0, Float.NaN, 0, false, false, false, TireSmoke.NONE),
                () -> SportsCar.of(0, 0, 0, 1.1f, false, false, false, TireSmoke.NONE), () -> SportsCar.of(0, 0, 0, 0, false, false, false, null))) {
            try {
                bad.run();
            } catch (IllegalArgumentException expected) {
                continue;
            }
            throw new AssertionError("refused");
        }
    }

    /** Whether the engine shakes the car within {@code during} milliseconds from {@code from} on. */
    private static boolean shakes(Choreography act, long from, long during) {
        for (long ms = from; ms < from + during; ms += 10) if (act.sportsCarAt(ms).shakenDown()) return true;
        return false;
    }

    /**
     * Its eyes dart to the engine before its body follows; as the car stops it leaps up with huge eyes and an "o", more
     * startled than by anything he does on foot, then leans in and looks the car over. It starts at each rev, leans away from the burnout
     * with narrowed eyes, whips round after the car and hops for joy.
     */
    static void theHouseGaspsAtTheSportsCarAndHopsForJoyAfterIt() {
        Act act = Act.PIXELGUY_DRIVE_IN;
        long gasp = PixelguyDriveInAct.GASP_AT_MS, burnout = SportsCarRide.BURNOUT_AT_MS, passes = PixelguyDriveInAct.PASSES_AT_MS, hops = PixelguyDriveInAct.HOPS_AT_MS;
        for (long ms = 0; ms <= PixelguyDriveInAct.NOTICES_AT_MS; ms += 10) {
            Pose pose = shaped(act, ms);
            assert pose.lookX() == 0 && pose.brows() == 0 && pose.bend() == 0 && pose.mouth() == MouthShape.SMILE : "it suspects nothing at " + ms;
        }
        Pose glances = shaped(act, PixelguyDriveInAct.NOTICES_AT_MS + PixelguyWatch.BODY_BEHIND_MS);
        assert glances.lookX() < -0.95f && glances.bend() == 0 : "the eyes first: " + glances.lookX() + ", " + glances.bend();
        float leap = 0, tallest = 0, eyes = 0;
        for (long ms = gasp; ms < gasp + 700; ms += 5) {
            Pose pose = shaped(act, ms);
            leap = Math.max(leap, -pose.offsetY());
            tallest = Math.max(tallest, pose.scaleY());
            eyes = Math.max(eyes, pose.eyeSize());
        }
        assert leap > 0.1f && tallest > 1.15f && eyes > 1.38f : "it leaps " + leap + ", stretches to " + tallest + ", its eyes grow to " + eyes;
        Pose gasps = shaped(act, SportsCarRide.STOPS_AT_MS);
        assert gasps.mouth() == MouthShape.ROUND && gasps.mouthOpenness() > 0.85f && gasps.browLift() > 0.95f && gasps.sparkles().showing() : "an o as the car stops";
        assert gasps.bend() > shaped(act, gasp - 200).bend() + 3 : "thrown back: " + gasps.bend();
        Pose leansIn = shaped(act, gasp + 700);
        assert leansIn.bend() < -5.9f && leansIn.mouth() == MouthShape.ROUND && leansIn.lookX() < -0.95f : "then it leans in: " + leansIn.bend();
        float along = -1;
        for (long ms = PixelguyDriveInAct.LOOKS_IT_OVER_AT_MS; ms < PixelguyDriveInAct.LOOKS_IT_OVER_AT_MS + PixelguyDriveInAct.LOOKS_IT_OVER_MS; ms += 10) along = Math.max(along, shaped(act, ms).lookX());
        assert along > -0.2f : "it looks the car over up to its nose: " + along;
        for (long revs : SportsCarRide.REVS_AT_MS) {
            Pose starts = shaped(act, revs + 160), before = shaped(act, revs);
            assert starts.mouth() == MouthShape.ROUND && starts.eyeSize() > before.eyeSize() + 0.1f && starts.scaleY() < before.scaleY() - 0.04f : "it starts at the rev at " + revs;
        }
        Pose away = shaped(act, burnout + 800);
        assert away.bend() > 5 && away.lookX() < -0.95f && away.eyeOpenness() < 0.6f && away.mouth() == MouthShape.OPEN : "away from the smoke: " + away.bend();
        Pose turned = shaped(act, passes + 250);
        assert turned.bend() > away.bend() + 1 && turned.lookX() > 0.95f && turned.eyeSize() > 1.05f : "round after it: " + turned.bend() + ", " + turned.lookX();
        Pose top = shaped(act, hops + 190), end = shaped(act, PixelguyDriveInAct.DURATION_MS);
        assert top.offsetY() < -0.1f && top.eyeSmile() > 0.8f && top.mouth() == MouthShape.SMILE : "it hops for joy: " + top.offsetY();
        assert end.brows() == 0 && end.lookX() == 0 && Math.abs(end.bend()) < 0.01f && end.eyeOpenness() == 1 && end.eyeSmile() == 0 && end.eyeSize() == 1 : "at rest by the end";

        Pose last = shaped(act, 0);
        for (long ms = 1; ms <= PixelguyDriveInAct.DURATION_MS; ms++) {
            Pose pose = shaped(act, ms);
            assert Math.abs(pose.bend() - last.bend()) < 0.15f && Math.abs(pose.lookX() - last.lookX()) < 0.02f && Math.abs(pose.offsetY() - last.offsetY()) < 0.004f
                    && Math.abs(pose.eyeSize() - last.eyeSize()) < 0.01f : "no jump at " + ms;
            last = pose;
        }
    }

    /**
     * The yellow car runs into the house's left wall and is a wreck, which rests there until the orange car comes from the
     * right and throws it over the roof, once round; it lands on its wheels, bounces twice, stands empty, has the dummy's head
     * rise in its window and drives off to the right. The orange car never brakes. Neither jumps.
     */
    static void theYellowCarCrashesIntoTheHouseAndIsThrownOverIt() {
        Choreography act = Act.PIXELGUY_CRASH_TEST.choreography();
        long crash = 1115, toss = 6455, lands = 7875, rises = 8675, leaves = 9675, gone = 10590;
        float cell = 1 / Pixelguy.CELLS_PER_HOUSE, rests = act.sportsCarAt(toss - 1).x(), highest = 0;
        SportsCar last = act.sportsCarAt(0), other = SportsCar.NONE;
        assert last.x() < -2 : "from beyond the left edge: " + last;
        for (long ms = 0; ms <= act.durationMillis(); ms++) {
            SportsCar car = act.sportsCarAt(ms);
            CarCrash state = car.crash();
            assert car.showing() == ms < gone : "it shows until it is off, at " + ms;
            if (!car.showing()) continue;
            assert !state.isOrange() && state.isWrecked() == ms >= crash : "a wreck from the crash on, at " + ms + ": " + state;
            assert state.isInTheAir() == (ms >= toss && ms < lands) : "in the air from the second crash until it lands, at " + ms;
            boolean driven = ms < crash + 50 || ms >= rises;
            assert state.driver() == (driven ? CarCrash.Driver.DUMMY : CarCrash.Driver.NOBODY) : "the dummy until he flies out and once he turns up again, at " + ms;
            // Its nose is 14 cells shorter from one frame to the next, and at the wall in the second of them.
            float step = car.x() - last.x(), ofNose = ms == crash ? step - 14 * cell : step;
            assert Math.abs(ofNose) < (ms == crash ? 4 * cell : 0.005f) && Math.abs(state.lift() - last.crash().lift()) < 0.006f : "without a jump, at " + ms + ": " + car;
            if (ms > crash + 200 && ms < toss) assert step <= 0 : "the wall pushes it back, at " + ms;
            else if (ms > toss || ms < crash) assert step >= 0 : "on to the right, at " + ms;
            if (ms > crash + 600 && ms < toss) assert car.x() == rests && state.lift() == 0 : "it rests, at " + ms;
            if (ms >= toss && ms < lands) {
                int turned = Math.floorMod(state.twelfths() - last.crash().twelfths(), 12);
                assert turned <= 1 : "it turns one way, a step at a time, at " + ms;
                highest = Math.max(highest, state.lift());
            } else assert state.twelfths() == 0 : "on its wheels, at " + ms;
            if (ms >= lands + 340) assert state.lift() == 0 : "it has bounced, at " + ms;
            if (ms < toss) assert state.carries() == 1 : "the weather lies on it until it is thrown, at " + ms;
            else assert ms <= lands ? state.carries() == 0 : state.carries() >= last.crash().carries() : "thrown off, then it gathers again, at " + ms + ": " + state.carries();
            last = car;
        }
        assert last.x() > 2 : "beyond the right edge: " + last;
        assert Math.abs(act.sportsCarAt(crash).x() + 90 * cell + 0.5f) < cell : "its nose at the wall: " + act.sportsCarAt(crash);
        assert Math.abs(rests + 0.867f) < 0.001f && Math.abs(act.sportsCarAt(lands).x() - 0.76f) < 0.005f : "from " + rests + " to " + act.sportsCarAt(lands);
        assert Math.abs(highest / cell - 241) < 2 && act.sportsCarAt((toss + lands) / 2).crash().twelfths() == 6 : "upside down at the top, " + highest / cell + " cells up";
        assert act.sportsCarAt(lands + 110).crash().lift() > 4 * cell && act.sportsCarAt(lands + 280).crash().lift() > cell : "it bounces twice";
        assert act.sportsCarAt(rises).crash().risen() == 0 && act.sportsCarAt(rises + 225).crash().risen() == 0.5f && act.sportsCarAt(rises + 450).crash().risen() == 1 : "his head rises";
        assert act.sportsCarAt(leaves).x() == act.sportsCarAt(lands).x() && act.sportsCarAt(leaves + 50).x() > act.sportsCarAt(lands).x() : "then he drives off";
        assert Math.abs(act.sportsCarAt(leaves).crash().carries() - 0.5f) < 0.05f : "half of what the weather leaves lies on it by then: " + act.sportsCarAt(leaves).crash().carries();
        assert !shakes(act, 0, leaves - 450) && shakes(act, leaves - 450, 100) : "his engine shakes it from just before that on";
        for (long bursts : new long[] {crash, toss}) {
            assert act.sportsCarAt(bursts).crash().glassMillis() == 0 && act.sportsCarAt(bursts + 700).crash().glassMillis() == 700 : "glass bursts at " + bursts;
        }
        assert !act.sportsCarAt(crash - 1).crash().hasGlass() : "but not before";

        for (long ms = 0; ms <= act.durationMillis(); ms++) {
            SportsCar car = act.otherCarAt(ms);
            assert !car.showing() || car.crash().isOrange() && car.crash().carries() == 1 : car;
            if (car.showing() && other.showing()) assert Math.abs(other.x() - car.x() - 0.0021f) < 1e-5f : "to the left at one speed, at " + ms;
            else if (car.showing()) assert car.x() > 2 && ms > 5000 : "from beyond the right edge: " + car + " at " + ms;
            else if (other.showing()) assert other.x() < -2 && ms > toss : "beyond the left edge: " + other + " at " + ms;
            other = car;
        }
        float nose = act.otherCarAt(toss).x() - 104 * cell, before = rests + 90 * cell;
        assert Math.abs(nose - before + 22 * cell) < cell : "its nose 22 cells under the wreck's: " + nose + ", " + before;
        assertTraits(Act.PIXELGUY_CRASH_TEST, "actPixelguy", Mood.NEUTRAL, MusicRole.NOT_A_DANCE);
        assert act.durationMillis() == 11240 : act.durationMillis();
    }

    /**
     * The dummy flies out through the windscreen head first and over the roof, lands on his head beside the right wall,
     * topples onto his back, lies there, gets up slowly and rocks on his feet until the wreck comes down on him. He faces
     * right all along, whatever happens to him.
     */
    static void theDummyFliesOverTheRoofGetsUpDazedAndIsBuried() {
        Choreography act = Act.PIXELGUY_CRASH_TEST.choreography();
        long flies = 1165, plants = 2565, topples = 2675, bounces = 3005, lies = 3155, getsUp = 3805, stands = 5305, floored = 7775, buried = 7875;
        List<Pixelguy.Move> beats = new ArrayList<>();
        List<Long> starts = new ArrayList<>();
        Pixelguy last = Pixelguy.NONE;
        float cell = 1 / Pixelguy.CELLS_PER_HOUSE, highest = 0;
        for (long ms = 0; ms <= act.durationMillis(); ms++) {
            Pixelguy guy = act.pixelguyAt(ms);
            assert guy.showing() == (ms >= flies && ms < buried) : "out of the car from his flight until it buries him, at " + ms;
            if (!guy.showing()) continue;
            assert !guy.facingLeft() && guy.grip() == 0 && guy.face() == Pixelguy.Face.NEUTRAL : guy;
            if (beats.isEmpty() || guy.move() != last.move()) {
                beats.add(guy.move());
                starts.add(ms);
            } else {
                assert Math.abs(guy.x() - last.x()) < 0.002f && Math.abs(guy.lift() - last.lift()) < 0.006f : "without a jump, at " + ms + ": " + guy;
            }
            boolean flying = ms < plants || ms > bounces && ms < lies;
            assert flying == (guy.lift() > 0) : "off the floor in his flight and as he bounces, at " + ms + ": " + guy;
            highest = Math.max(highest, guy.lift());
            last = guy;
        }
        assert beats.equals(Arrays.asList(Pixelguy.Move.DUMMY_FLY, Pixelguy.Move.DUMMY_TOPPLE, Pixelguy.Move.DUMMY_LIE, Pixelguy.Move.DUMMY_GET_UP, Pixelguy.Move.DUMMY_ROCK, Pixelguy.Move.DUMMY_LIE))
                && starts.equals(Arrays.asList(flies, plants, bounces, getsUp, stands, floored)) : beats + " at " + starts;
        Pixelguy out = act.pixelguyAt(flies), down = act.pixelguyAt(plants), lying = act.pixelguyAt(lies), dazed = act.pixelguyAt(stands);
        assert Math.abs(out.x() - act.sportsCarAt(flies).x()) < 0.15f && Math.abs(out.lift() / cell - 42) < 1 : "out of the windscreen: " + out;
        assert highest > 234 * cell && highest < 260 * cell : "over the roof: " + highest / cell + " cells up";
        assert Math.abs(down.x() - 0.57f) < 0.005f && act.pixelguyAt(topples - 1).equals(down) : "he sticks on his head: " + down;
        assert Math.abs(lying.x() - 0.70f) < 0.005f && act.pixelguyAt(getsUp - 1).x() == lying.x() : "he lies still: " + lying;
        assert Math.abs(dazed.x() - 0.81f) < 0.005f && act.pixelguyAt(floored - 1).x() == dazed.x() : "on his feet where they were: " + dazed;
        for (long cycle = 0; cycle < 3; cycle++) {
            assert Math.abs(act.pixelguyAt(stands + 720 * cycle + 360).progress() - 0.5f) < 1e-3f : "he rocks back and forth once in 0.72 seconds";
        }
    }

    /** The show's frames have the orange car where the act has it, together with the yellow one, and no act but this one has it. */
    static void theShowHasBothCars() {
        for (Act act : Act.values()) {
            List<ShowFrame> frames = new ActStage(act, new Random(5), 20).actFrames();
            int seen = 0;
            for (int i = 0; i < frames.size(); i++) {
                SportsCar shown = frames.get(i).otherCar(), yellow = frames.get(i).sportsCar();
                if (!shown.showing()) continue;
                seen++;
                // The act begins within the step before its first frame.
                float x = act.choreography().otherCarAt(20L * i).x();
                assert shown.crash().isOrange() && shown.x() <= x && shown.x() > x - 20 * 0.0021f : act + " at " + 20 * i + ": " + shown + ", not at " + x;
                assert yellow.showing() && !yellow.crash().isOrange() : "together with the yellow one, at " + 20 * i;
            }
            // 4.4 house widths at 2.1 a second.
            assert act == Act.PIXELGUY_CRASH_TEST ? Math.abs(seen - 4400 / 2.1 / 20) < 2 : seen == 0 : act + " shows it in " + seen + " frames";
        }
    }

    /**
     * Its eyes dart to the car before its body leans toward it. The crash shuts them and shoves it to the right, the hips ahead of
     * the roof, past its middle and back to rest; then its eyes follow the dummy up over the roof and down, wide open, and
     * stay on him, worried.
     */
    static void theHouseTakesTheFirstCrashAndWatchesTheDummy() {
        Act act = Act.PIXELGUY_CRASH_TEST;
        long notices = 200, crash = 1115, lands = 2565;
        for (long ms = 0; ms <= notices; ms += 10) {
            Pose pose = shaped(act, ms);
            assert pose.lookX() == 0 && pose.brows() == 0 && pose.bend() == 0 && pose.mouth() == MouthShape.SMILE : "it suspects nothing at " + ms;
        }
        Pose glances = shaped(act, notices + 150), startled = shaped(act, notices + 400), before = shaped(act, crash - 1);
        assert glances.lookX() < -0.95f && glances.bend() == 0 : "the eyes first: " + glances.lookX() + ", " + glances.bend();
        assert startled.eyeSize() > 1.12f && startled.browLift() > 0.9f && startled.mouth() == MouthShape.ROUND && startled.bend() < -5.9f : "big eyes, an o, and the body after them";
        assert before.offsetX() == 0 && before.scaleY() == 1 && before.eyeOpenness() == 1 : "nothing happens before it is hit";

        long widest = 0, hips = 0, roof = 0;
        float least = 0, sprungBack = 0, furthest = 0;
        for (long ms = crash; ms < lands; ms++) {
            Pose pose = shaped(act, ms);
            if (widest == 0 && pose.offsetX() > 0.084f) widest = ms;
            if (hips == 0 && pose.counterBend() > 8.9f) hips = ms;
            if (ms < crash + 600 && pose.bend() > furthest) {
                roof = ms;
                furthest = pose.bend();
            }
            least = Math.min(least, pose.offsetX());
            sprungBack = Math.min(sprungBack, pose.bend());
        }
        assert widest > 0 && widest <= crash + 100 : "shoved 0.085 house widths at once: " + (widest - crash);
        assert hips > 0 && hips < crash + 100 && roof > crash + 250 && roof < crash + 360 : "the hips lead, the roof whips after: " + (hips - crash) + ", " + (roof - crash);
        assert least < -0.01f && least > -0.02f && sprungBack < -1 : "a little past the middle: " + least + ", " + sprungBack;
        Pose hit = shaped(act, crash + 80), key = shaped(act, crash + 300), rests = shaped(act, crash + 1000);
        assert hit.eyeOpenness() < 0.05f && hit.scaleY() > 1.05f && hit.counterBend() > 8 : "it squeezes its eyes shut, slimmer: " + hit.eyeOpenness() + ", " + hit.scaleY();
        assert key.bend() > 6.5f && key.tilt() > 4 && key.offsetX() > 0.05f : "its key pose, bent away from the car: " + key.bend();
        assert rests.offsetX() == 0 && rests.counterBend() == 0 && rests.scaleY() == 1 : "at rest again";

        // Up, over the roof and down after him, as wide as they get.
        Choreography choreography = act.choreography();
        looksAfterWhatFliesOverIt(act, crash + 260, lands, ms -> choreography.pixelguyAt(ms).lift());
        for (long ms = lands + 200; ms < 5500; ms += 100) {
            Pose pose = shaped(act, ms);
            assert pose.lookX() > 0.95f && pose.lookY() > 0.2f && pose.eyeOpenness() == 1 && pose.mouth() == MouthShape.ROUND && pose.browLift() > 0.5f : "its eyes on him, worried, at " + ms;
            if (ms > lands + 300) assert pose.bend() > 5.9f : "bent toward him, at " + ms;
        }
    }

    /** From {@code fromMs} to {@code toMs} its eyes go along to the right with what flies so high over it, up to that, and are wide open over an o as that is over the roof. */
    private static void looksAfterWhatFliesOverIt(Act act, long fromMs, long toMs, LongToDoubleFunction liftAt) {
        float last = -1;
        boolean overTheRoof = false;
        for (long ms = fromMs; ms < toMs; ms += 5) {
            Pose pose = shaped(act, ms);
            assert pose.lookX() >= last - 1e-5f : "along with it to the right, at " + ms;
            if (liftAt.applyAsDouble(ms) > 0.7f) assert pose.lookY() < -0.95f : "up to it, at " + ms;
            overTheRoof |= pose.lookY() < -0.95f && Math.abs(pose.lookX()) < 0.1f && pose.eyeSize() > 1.25f && pose.mouth() == MouthShape.ROUND;
            last = pose.lookX();
        }
        assert overTheRoof : "wide eyes and an o as it is over the roof";
    }

    /**
     * It hears the orange car and leans out of its way, shuts its eyes as that throws the wreck, follows the wreck over the roof and
     * down, hops as the ground shakes under it, stares at the empty car and laughs only once the dummy's head shows.
     */
    static void theHouseWatchesTheCarFlyOverItAndLaughsAtTheDummy() {
        Act act = Act.PIXELGUY_CRASH_TEST;
        long hears = 5564, toss = 6455, lands = 7875, rises = 8675;
        Pose heard = shaped(act, hears + 150), away = shaped(act, toss - 60);
        assert heard.lookX() > 0.95f && heard.lookY() > 0.65f && shaped(act, hears + 300).browLift() > 0.95f : "it starts at the orange car: " + heard.lookY();
        assert away.bend() < -1 && away.offsetX() == 0 && away.lookX() < 0 : "leaning back, its eyes along with the car: " + away.bend() + ", " + away.lookX();
        for (long hit : new long[] {toss, lands}) {
            assert shaped(act, hit - 40).eyeOpenness() == 1 && shaped(act, hit + 40).eyeOpenness() < 0.05f && shaped(act, hit + 300).eyeOpenness() == 1 : "its eyes shut at " + hit;
        }
        Choreography choreography = act.choreography();
        looksAfterWhatFliesOverIt(act, toss + 200, lands, ms -> choreography.sportsCarAt(ms).crash().lift());
        for (long ms = toss + 200; ms < lands; ms += 5) assert shaped(act, ms).offsetX() == 0 : "it stays where it is, at " + ms;
        assert shaped(act, lands).lookY() > 0.6f : "and down with it: " + shaped(act, lands).lookY();
        float highest = 0;
        for (long ms = lands; ms < lands + 450; ms += 5) highest = Math.max(highest, -shaped(act, ms).offsetY());
        assert Math.abs(highest - 0.077f) < 0.002f : "the ground throws it up: " + highest;
        for (long ms = lands + 340; ms < rises; ms += 20) {
            Pose pose = shaped(act, ms);
            assert pose.eyeOpenness() == 1 && pose.eyeSmile() == 0 && pose.mouth() == MouthShape.ROUND && pose.lookX() > 0.95f && pose.eyeSize() > 1.05f : "aghast at the empty car, at " + ms;
        }
        for (long ms = 0; ms < rises + 420; ms += 5) assert shaped(act, ms).eyeSmile() == 0 && shaped(act, ms).mouth() != MouthShape.OPEN : "nothing to laugh about until his head shows, at " + ms;
        Pose laughs = shaped(act, rises + 1000), after = shaped(act, rises + 1900), end = shaped(act, act.durationMillis());
        assert laughs.mouth() == MouthShape.OPEN && laughs.mouthOpenness() > 0.4f && laughs.eyeSmile() > 0.8f && laughs.lookX() > 0.95f && laughs.bend() > 5.9f : "it laughs, bent toward him";
        assert after.eyeSmile() > 0.8f && after.lookX() > 0.95f : "and after him";
        assert end.brows() == 0 && end.lookX() == 0 && Math.abs(end.bend()) < 0.01f && end.eyeOpenness() == 1 && end.eyeSmile() == 0 && end.eyeSize() == 1 : "at rest by the end";
    }

    /** From one millisecond to the next no part of it moves further than its fastest movements take it: a squeeze of the eyes in 40 of them. Only a mouth of another shape comes at once. */
    static void noneOfItsPoseJumpsInTheCrashTest() {
        Act act = Act.PIXELGUY_CRASH_TEST;
        Pose last = shaped(act, 0);
        for (long ms = 1; ms <= act.durationMillis(); ms++) {
            Pose pose = shaped(act, ms);
            float[][] parts = {{pose.tilt(), last.tilt(), 0.05f}, {pose.bend(), last.bend(), 0.15f}, {pose.counterBend(), last.counterBend(), 0.2f}, {pose.offsetX(), last.offsetX(), 0.002f},
                {pose.offsetY(), last.offsetY(), 0.004f}, {pose.scaleX(), last.scaleX(), 0.005f}, {pose.scaleY(), last.scaleY(), 0.005f}, {pose.lookX(), last.lookX(), 0.03f}, {pose.lookY(), last.lookY(), 0.03f},
                {pose.eyeOpenness(), last.eyeOpenness(), 0.04f}, {pose.eyeSize(), last.eyeSize(), 0.01f}, {pose.eyeSmile(), last.eyeSmile(), 0.01f}, {pose.brows(), last.brows(), 0.02f},
                {pose.browLift(), last.browLift(), 0.03f}, {pose.mouthOpenness(), pose.mouth() == last.mouth() ? last.mouthOpenness() : pose.mouthOpenness(), 0.01f}, {pose.mouthWidth(), last.mouthWidth(), 0.02f}};
            for (int i = 0; i < parts.length; i++) assert Math.abs(parts[i][0] - parts[i][1]) < parts[i][2] : "part " + i + " jumps at " + ms + " from " + parts[i][1] + " to " + parts[i][0];
            last = pose;
        }
    }

    /** Wherever he jogs or runs, he is as fast and takes as many steps. */
    static void pixelguyJogsAndRunsAtOnePace() {
        assertPace(1.54f / 2.3f, 0.315f, pace(Pixelguy.Move.JOG, PixelguyAct.ROUTE, PixelguyAct.GONE_AT_MS - 1000),
                pace(Pixelguy.Move.JOG, PixelguyClimbAct.ROUTE, 0), pace(Pixelguy.Move.JOG, PixelguySpellAct.ROUTE, 0), pace(Pixelguy.Move.JOG, PixelguyClimbAct.ROUTE, PixelguyClimbAct.GONE_AT_MS - 1000),
                pace(Pixelguy.Move.JOG, PixelguyDropInAct.ROUTE, PixelguyDropInAct.GONE_AT_MS - 1000));
        assertPace(1.6f / 1.3f, 0.24f, pace(Pixelguy.Move.RUN, PixelguyAct.ROUTE, 0), pace(Pixelguy.Move.RUN, PixelguyRunThroughAct.ROUTE, 0),
                pace(Pixelguy.Move.RUN, PixelguyRunThroughAct.ROUTE, PixelguyRunThroughAct.GONE_AT_MS - 1000),
                pace(Pixelguy.Move.RUN, PixelguySpellAct.ROUTE, PixelguySpellAct.GONE_AT_MS - 1000));
    }

    private static void assertPace(float housesPerSecond, float stepSeconds, float[]... paces) {
        for (float[] pace : paces) {
            assert Math.abs(pace[0] - housesPerSecond) < 0.002f : "house widths a second: " + pace[0];
            assert Math.abs(pace[1] - 1 / stepSeconds) < 0.01f : "steps a second: " + pace[1];
        }
    }

    private static float[] pace(Pixelguy.Move gait, PixelguyRoute route, long fromMs) {
        Pixelguy from = route.at(fromMs), to = route.at(fromMs + 900);
        assert from.move() == gait && to.move() == gait : from + ", " + to;
        return new float[] {Math.abs(to.x() - from.x()) / 0.9f, (to.progress() - from.progress()) / 0.9f};
    }

    /** {@code act} alone, {@code ms} into it, on a house at rest. */
    static Pose shaped(Act act, long ms) {
        Pose.Builder pose = new Pose.Builder();
        act.choreography().shape(ms, pose);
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
            animator.setProgram(new ShowProgram(EnumSet.of(Act.HAPPY), 5000));
            animator.setWeather(Weather.SNOW);
            int intoAct = 0;
            for (long ms = 0; ms < 40_000; ms += 16) {
                ShowFrame frame = animator.frameAt(ms);
                float lean = Math.abs(frame.pose().tilt());
                intoAct = frame.act().isPresent() ? intoAct + 16 : 0;
                if (intoAct == 0) mostInPauses = Math.max(mostInPauses, lean);
                if (intoAct > 500) assert lean < 0.01f : "upright " + intoAct + " ms into the act, seed " + seed + ": " + lean;
            }
        }
        assert mostInPauses > 1 : "leans after its eyes in the pauses: " + mostInPauses;
    }

    static void happyGrinsAndHopsForJoy() {
        long length = Act.HAPPY.durationMillis();
        assert length == 6500 : length;
        List<Long> hops = new ArrayList<>();
        boolean up = false;
        for (long ms = 0; ms <= length; ms += 10) {
            Pose pose = shaped(Act.HAPPY, ms);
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
        assert shaped(Act.HAPPY, 1200 + (long) (Hop.APEX * Hop.DURATION_MS)).offsetY() < -0.13f : "full hops";
        assertTraits(Act.HAPPY, "actHappy", Mood.HAPPY, MusicRole.NOT_A_DANCE);
    }

    /** {@code act} from its first frame to its last, in {@code weather}, in the show of {@code seed}. */
    static List<ShowFrame> playIn(Weather weather, Act act, long seed) {
        ActStage stage = new ActStage(act, new Random(seed), 16);
        stage.animator().setWeather(weather);
        return stage.actFrames();
    }

    static void happyWatchesTheFlakesInSnowOnly() {
        List<ShowFrame> snow = playIn(Weather.SNOW, Act.HAPPY, 6), sun = playIn(Weather.SUNNY, Act.HAPPY, 6);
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
        for (Act act : Act.values()) {
            for (long ms = 0; ms < act.durationMillis(); ms += 50) {
                assert act == Act.HAPPY || act.choreography().flakeGazeAt(ms) == 0 : act + " looks where it wants";
            }
        }
        assert Act.HAPPY.choreography().flakeGazeAt(0) == 0 && Act.HAPPY.choreography().flakeGazeAt(6500) == 0;
    }

    static void sadSagsAndShedsATear() {
        long length = Act.SAD.durationMillis();
        assert length == 7000 : length;
        long firstTear = -1, lastTear = -1;
        float cycle = 0;
        for (long ms = 0; ms <= length; ms += 10) {
            Pose pose = shaped(Act.SAD, ms);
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
        assertTraits(Act.SAD, "actSad", Mood.SAD, MusicRole.NOT_A_DANCE);
    }

    /**
     * Turns aside as its lids fall, opens them twice to look back at you against its lean, flutters three times, looks
     * down and glances back once more.
     */
    static void miniCasitaBatsItsLashesAndLooksBack() {
        long length = Act.MINI_CASITA.durationMillis();
        assert length == 6200 : length;
        int flutters = 0, glances = 0;
        boolean wasShut = false, wasBack = false;
        for (long ms = 0; ms <= length; ms += 10) {
            Pose pose = shaped(Act.MINI_CASITA, ms);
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
        Pose shy = shaped(Act.MINI_CASITA, 5000);
        assert shy.lookX() > 0.5f && shy.lookY() > 0.5f : "looks down and away: " + shy.lookX() + ", " + shy.lookY();
        assertTraits(Act.MINI_CASITA, "actMiniCasita", Mood.NEUTRAL, MusicRole.NOT_A_DANCE);
    }

    /** In the show, where the idle house sways and breathes, the body rests while the eyes play, but breathes on. */
    static void miniCasitaHoldsItsBodyStillWhileItsEyesPlay() {
        List<ShowFrame> frames = play(Act.MINI_CASITA);
        float least = Float.MAX_VALUE, most = 0;
        for (int i = 1300 / 16; i <= 4500 / 16; i++) {
            Pose pose = frames.get(i).pose();
            assert Math.abs(pose.bend() - 8) < 0.3f && Math.abs(pose.tilt() - 2) < 0.3f : "still at " + i * 16 + ": " + pose.bend() + ", " + pose.tilt();
            least = Math.min(least, pose.scaleY());
            most = Math.max(most, pose.scaleY());
        }
        assert most - least > 0.005f : "it breathes on: " + (most - least);
    }

    /** Whenever the house's own blinks fall, the eyes look back wide open; at its ends the act leaves the lids alone. */
    static void miniCasitaKeepsItsOwnBlinksOutOfTheLashBat() {
        for (int seed = 0; seed < 40; seed++) {
            List<ShowFrame> frames = playIn(Weather.UNKNOWN, Act.MINI_CASITA, seed);
            for (int i = 0; i < frames.size(); i++) {
                long ms = i * 16L;
                // The first frame can be up to a step into the act, so stay a step inside each look.
                if (ms < 1376 || ms > 1760 && ms < 2944 || ms > 3600) continue;
                assert frames.get(i).pose().eyeOpenness() == 1 : "open at " + ms + ", seed " + seed + ": " + frames.get(i).pose().eyeOpenness();
            }
        }
        for (long ms : new long[] {0, 500, 4700, 6200}) {
            Pose.Builder blinking = new Pose.Builder().eyeOpenness(0.3f);
            Act.MINI_CASITA.choreography().shape(ms, blinking);
            assert Math.abs(blinking.build().eyeOpenness() - 0.3f) < 1e-5f : "its own lids at " + ms;
        }
    }

    /**
     * Ducks, then turns into a pixel sprite step by step with a stretch, gapes with a round "O", looks left leaning left,
     * right leaning right and down at itself with a blink, and turns smooth again before it smiles.
     */
    static void pixelTurnsIntoPixelsGapesAndLooksAroundConfused() {
        long length = Act.PIXEL.durationMillis();
        assert length == PixelAct.DURATION_MS && length >= 5000 && length <= 8000 : length;
        float ducked = 0, stretched = 0, before = 0;
        boolean blinked = false;
        for (long ms = 0; ms <= length; ms += 10) {
            Pose pose = shaped(Act.PIXEL, ms);
            assert pose.pixelation() >= 0 && pose.pixelation() <= 1 : "pixelation at " + ms + ": " + pose.pixelation();
            if (ms < PixelAct.PIXELATE_AT_MS) {
                assert pose.pixelation() == 0 : "smooth until it pixelates, at " + ms;
                ducked = Math.min(ducked, pose.squash());
            } else if (ms <= PixelAct.PIXELATE_AT_MS + PixelTurn.MORPH_MS) {
                assert pose.pixelation() >= before : "turns into pixels without going back, at " + ms;
                stretched = Math.max(stretched, pose.squash());
            }
            if (ms >= PixelAct.PIXELATE_AT_MS + PixelTurn.MORPH_MS && ms <= PixelAct.SMOOTH_AT_MS) {
                assert pose.pixelation() == 1 : "a whole sprite at " + ms + ": " + pose.pixelation();
            }
            if (ms > PixelAct.SMOOTH_AT_MS && ms <= PixelAct.SMOOTH_AT_MS + PixelTurn.MORPH_MS) {
                assert pose.pixelation() <= before : "turns smooth without going back, at " + ms;
            }
            if (ms >= PixelAct.SMOOTH_AT_MS + PixelTurn.MORPH_MS) assert pose.pixelation() == 0 : "smooth again at " + ms;
            if (ms >= PixelAct.GAPE_AT_MS + 200 && ms <= PixelAct.SMOOTH_AT_MS) {
                assert pose.mouth() == MouthShape.ROUND && pose.mouthOpenness() > 0.9f : "a big O at " + ms + ": " + pose.mouth() + " " + pose.mouthOpenness();
            }
            if (ms >= PixelAct.LOOK_DOWN_AT_MS && ms <= PixelAct.SMOOTH_AT_MS) blinked |= pose.eyeOpenness() < 0.2f;
            before = pose.pixelation();
        }
        assert ducked < -0.06f : "ducks before it pixelates: " + ducked;
        assert stretched > 0.08f : "pops up tall as it turns into pixelation: " + stretched;
        assert blinked : "blinks while it looks itself over";
        Pose whole = shaped(Act.PIXEL, PixelAct.GAPE_AT_MS - 50);
        assert Math.abs(whole.eyeSize() - 1 - PixelTurn.EYES_GROW) < 1e-4f : "wide eyes in the whole sprite, before it gapes: " + whole.eyeSize();

        Pose left = shaped(Act.PIXEL, PixelAct.LOOK_LEFT_AT_MS + 400), right = shaped(Act.PIXEL, PixelAct.LOOK_RIGHT_AT_MS + 400);
        assert left.lookX() < -0.8f && left.tilt() + left.bend() < -6 : "looks left, leaning that way: " + left.lookX() + ", " + left.tilt();
        assert right.lookX() > 0.8f && right.tilt() + right.bend() > 6 : "then right, leaning that way: " + right.lookX() + ", " + right.tilt();
        Pose down = shaped(Act.PIXEL, PixelAct.LOOK_DOWN_AT_MS + 300);
        assert down.lookY() > 0.6f && Math.abs(down.lookX()) < 0.2f : "then down at itself: " + down.lookX() + ", " + down.lookY();
        Pose smiling = shaped(Act.PIXEL, PixelAct.SMILE_AT_MS + 200);
        assert smiling.mouth() == MouthShape.SMILE && smiling.pixelation() == 0 : "smiles once it is smooth again";

        assertTraits(Act.PIXEL, "actPixel", Mood.NEUTRAL, MusicRole.NOT_A_DANCE);
    }

    static void nightRestStartingDuringMiniCasitaDozesOffSmoothly() {
        List<ShowFrame> frames = playIntoNightRest(Act.MINI_CASITA, Weather.UNKNOWN);
        Pose previous = null;
        for (int i = 0; i < frames.size(); i++) {
            Pose pose = frames.get(i).pose();
            long into = i * 16L;
            if (into > 4700) {
                assert Math.abs(pose.eyeOpenness() - previous.eyeOpenness()) < 0.35f && Math.abs(pose.lashes() - previous.lashes()) < 0.05f
                        && Math.abs(pose.bend() - previous.bend()) < 1 : "nothing jumps at " + into;
            }
            if (into >= Act.MINI_CASITA.durationMillis()) assert pose.lashes() == 0 : "no lashes on the sleeping house at " + into;
            previous = pose;
        }
        assert asleep(previous) : "then it sleeps";
    }

    /** The moods turn only a smile, so a house dozing off as its night begins keeps its sleepy mouth. */
    static void moodActsKeepAnotherMouth() {
        int moods = 0;
        for (Act act : Act.values()) {
            if (act.choreography().mood() == Mood.NEUTRAL) continue;
            moods++;
            for (long ms = 0; ms <= act.durationMillis(); ms += 16) {
                Pose.Builder dozing = new Pose.Builder().mouth(MouthShape.SOFT_SMILE);
                act.choreography().shape(ms, dozing);
                assert dozing.mouth() == MouthShape.SOFT_SMILE && dozing.mouthOpenness() == 0 : act + " keeps it at " + ms + ": " + dozing.mouth();
            }
        }
        assert moods > 0 : "some acts show a mood";
    }

    static void aMoodFlinchesAtLightningToo() {
        int flinches = 0;
        // Which moments of the act a flash meets depends on the show, so several shows.
        for (int seed = 0; seed < 5; seed++) {
            for (ShowFrame frame : playIn(Weather.STORM, Act.SAD, seed)) {
                float since = Lightning.sinceStrikeAt(frame.seconds());
                if (since < 0.1f || since >= 0.15f) continue;
                assert frame.pose().eyeSize() > 1.2f : "wide eyes at the flash: " + frame.pose().eyeSize();
                flinches++;
            }
        }
        assert flinches > 0 : "lightning struck during the act";
    }

    /** {@code act} from its first frame until 5 seconds after its end, one every 16 ms, the night rest starting 3 seconds in. */
    private static List<ShowFrame> playIntoNightRest(Act act, Weather weather) {
        ShowAnimator animator = new ShowAnimator(new Random(4));
        animator.setProgram(new ShowProgram(EnumSet.of(act), 5000));
        animator.setWeather(weather);
        long start = 0;
        while (!animator.frameAt(start).act().isPresent()) start += 16;
        List<ShowFrame> frames = new ArrayList<>();
        for (long into = 0; into < act.durationMillis() + 5000; into += 16) {
            if (into > 3000) animator.setNightRest(true);
            frames.add(animator.frameAt(start + into));
        }
        return frames;
    }

    static void nightRestStartingDuringSadDozesOffWithoutATear() {
        List<ShowFrame> frames = playIntoNightRest(Act.SAD, Weather.RAIN);
        boolean cried = false;
        Pose previous = null;
        for (int i = 0; i < frames.size(); i++) {
            ShowFrame frame = frames.get(i);
            Pose pose = frame.pose();
            long into = i * 16L;
            assert frame.act().isPresent() == (into < Act.SAD.durationMillis()) : "the act plays to its end: " + into;
            cried |= pose.tear().showing();
            assert !(pose.sleepiness() > 0.1f && pose.tear().showing()) : "no tear on a sleepy house at " + into;
            if (into > Act.SAD.durationMillis() - NightRest.DOZE_MS) assert pose.mouth() == MouthShape.SOFT_SMILE : "dozing off at " + into + ": " + pose.mouth();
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
        ShowProgram program = new ShowProgram(EnumSet.of(Act.WINK, Act.FLIP), 5000);
        // The same show with and without music, frame for frame: no bopping.
        ShowAnimator music = new ShowAnimator(new Random(14)), silence = new ShowAnimator(new Random(14));
        music.setProgram(program);
        silence.setProgram(program);
        for (long ms = 0; ms < 5 * 60_000L; ms += 16) {
            // The music starts and stops now and then, which restarts no pause here.
            music.setMusicPlaying(ms / 7000 % 2 == 0);
            ShowFrame a = music.frameAt(ms), b = silence.frameAt(ms);
            assert a.pose().tilt() == b.pose().tilt() && a.pose().offsetY() == b.pose().offsetY() : "no bopping without a dance: " + ms;
        }
    }

    static void theNightRestSleepsThroughTheMusic() {
        ShowAnimator animator = new ShowAnimator(new Random(15));
        animator.setProgram(new ShowProgram(EnumSet.allOf(Act.class), 15_000));
        animator.setNightRest(true);
        animator.setMusicPlaying(true);
        ShowAnimator silence = new ShowAnimator(new Random(15));
        silence.setProgram(new ShowProgram(EnumSet.allOf(Act.class), 15_000));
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
        animator.setProgram(new ShowProgram(EnumSet.of(Act.DANCE, Act.DANCE_PARTY), 5000));
        animator.setMusicPlaying(true);
        ShowFrame previous = animator.frameAt(0);
        float steepest = 0, pauseTilt = 0;
        int edges = 0;
        for (long ms = 16; ms < 3 * 60_000L; ms += 16) {
            ShowFrame frame = animator.frameAt(ms);
            boolean edge = frame.act().isPresent() != previous.act().isPresent();
            if (edge) edges++;
            if (edge || !frame.act().isPresent() && !previous.act().isPresent()) {
                steepest = Math.max(steepest, Math.abs(frame.pose().tilt() - previous.pose().tilt()));
            }
            if (!frame.act().isPresent() && ms > 2000) pauseTilt = Math.max(pauseTilt, Math.abs(frame.pose().tilt()));
            previous = frame;
        }
        assert edges > 10 : "acts come and go: " + edges;
        assert steepest < 2 : "no jump between pause and act: " + steepest;
        assert pauseTilt > 2.5f : "bops in the pauses: " + pauseTilt;
    }

    static void ponderStrainsUntilTheBulbLights() {
        List<ShowFrame> frames = play(Act.PONDER);
        long firstSteam = -1, firstSweat = -1, firstBulb = -1, length = Act.PONDER.durationMillis();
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
        assert Act.PONDER.choreography().phaseAt(0) == Phase.THINKING;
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
        animator.setProgram(new ShowProgram(EnumSet.allOf(Act.class), 15_000));
        animator.setWeather(Weather.CLEAR_NIGHT);
        animator.setNightRest(true);
        int sleeping = 0, frames = 0, peeks = 0;
        boolean wasPeeking = false;
        for (long ms = 0; ms < 30 * 60_000L; ms += 50, frames++) {
            ShowFrame frame = animator.frameAt(ms);
            if (asleep(frame.pose())) sleeping++;
            boolean peeking = !frame.act().isPresent() && frame.pose().eyeOpenness() > 0.3f && frame.pose().sleepiness() > 0.3f;
            if (peeking && !wasPeeking) peeks++;
            wasPeeking = peeking;
        }
        assert sleeping > frames * 0.8f : "mostly asleep: " + sleeping / (float) frames;
        assert peeks >= 5 : "it peeks around now and then: " + peeks;

        // An act at night starts dozing: half grey, waking gently.
        ShowAnimator yawning = new ShowAnimator(new Random(9));
        yawning.setProgram(new ShowProgram(EnumSet.of(Act.YAWN), 5000));
        yawning.setNightRest(true);
        long ms = 0;
        ShowFrame frame;
        while (!(frame = yawning.frameAt(ms)).act().isPresent()) ms += 16;
        assert frame.pose().sleepiness() > 0.5f : "still sleepy as the act starts";
        ShowFrame middle = null;
        for (long end = ms + Act.YAWN.durationMillis() / 2; ms < end; ms += 16) middle = yawning.frameAt(ms);
        assert middle.pose().sleepiness() < 0.1f && !middle.pose().snore().showing() : "awake for it";
        while ((frame = yawning.frameAt(ms)).act().isPresent()) ms += 16;
        for (long end = ms + 3000; ms < end; ms += 16) frame = yawning.frameAt(ms);
        assert asleep(frame.pose()) : "asleep again after it";
    }

    static void nightFallsAndDayBreaksSmoothly() {
        ShowAnimator animator = new ShowAnimator(new Random(2));
        animator.setProgram(new ShowProgram(EnumSet.noneOf(Act.class), 15_000));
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
        dancing.setProgram(new ShowProgram(EnumSet.of(Act.DANCE), 5000));
        long ms = 0;
        while (!dancing.frameAt(ms).act().isPresent()) ms += 16;
        for (long end = ms + Act.DANCE.durationMillis() / 2; ms < end; ms += 16) dancing.frameAt(ms);
        dancing.setNightRest(true);
        while (dancing.frameAt(ms).act().isPresent()) ms += 16;
        long danceEnded = ms;
        boolean dozing = true;
        for (; ms < danceEnded + NightRest.DOZE_MS; ms += 16) dozing &= !asleep(dancing.frameAt(ms).pose());
        assert dozing : "dozes off after the dance, not asleep at once";
        Pose later = null;
        for (long end = ms + 3000; ms < end; ms += 16) later = dancing.frameAt(ms).pose();
        assert asleep(later) : "then asleep";

        // Day breaks half way through a yawn: the yawn plays on, then the house wakes with a hop.
        ShowAnimator yawning = new ShowAnimator(new Random(4));
        yawning.setProgram(new ShowProgram(EnumSet.of(Act.YAWN), 5000));
        yawning.setNightRest(true);
        ms = 0;
        while (!yawning.frameAt(ms).act().isPresent()) ms += 16;
        for (long end = ms + Act.YAWN.durationMillis() / 2; ms < end; ms += 16) yawning.frameAt(ms);
        yawning.setNightRest(false);
        while (yawning.frameAt(ms).act().isPresent()) ms += 16;
        float highest = 0;
        for (long end = ms + NightRest.DOZE_MS + Hop.DURATION_MS; ms < end; ms += 16) highest = Math.min(highest, yawning.frameAt(ms).pose().offsetY());
        assert highest < -0.08f : "wakes with a hop after the yawn: " + highest;

        // The night rest switched on and off again during a dance by day: after the dance no doze and no hop.
        ShowAnimator flipping = new ShowAnimator(new Random(4));
        flipping.setProgram(new ShowProgram(EnumSet.of(Act.DANCE), 5000));
        ms = 0;
        while (!flipping.frameAt(ms).act().isPresent()) ms += 16;
        for (long end = ms + Act.DANCE.durationMillis() / 3; ms < end; ms += 16) flipping.frameAt(ms);
        flipping.setNightRest(true);
        for (long end = ms + Act.DANCE.durationMillis() / 3; ms < end; ms += 16) flipping.frameAt(ms);
        flipping.setNightRest(false);
        while (flipping.frameAt(ms).act().isPresent()) ms += 16;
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
            assert x.act().equals(y.act()) && x.pose().tilt() == y.pose().tilt() && x.pose().eyeOpenness() == y.pose().eyeOpenness();
        }
    }

    static void refusesBadFrames() {
        for (Runnable bad : Arrays.<Runnable>asList(
                () -> new ShowFrame.Builder().pose(Pose.NEUTRAL).sway(1.5f).build(),
                () -> new ShowFrame.Builder().pose(Pose.NEUTRAL).shootingStar(1.5f).build(),
                () -> new ShowFrame.Builder().pose(Pose.NEUTRAL).shootingStar(-0.5f).build(),
                () -> new ShowFrame.Builder().pose(Pose.NEUTRAL).seconds(-1).build(),
                () -> new ShowFrame.Builder().pose(Pose.NEUTRAL).moon(null).build(),
                () -> new ShowFrame.Builder().pose(Pose.NEUTRAL).pixelguy(null).build(),
                () -> new ShowFrame.Builder().pose(Pose.NEUTRAL).parachute(null).build(),
                () -> new ShowFrame.Builder().pose(Pose.NEUTRAL).sportsCar(null).build(),
                () -> new ShowFrame.Builder().pose(Pose.NEUTRAL).otherCar(null).build(),
                () -> new ShowFrame.Builder().pose(Pose.NEUTRAL).rope(null).build(),
                () -> new ShowFrame.Builder().build(),
                () -> new ShowProgram(EnumSet.allOf(Act.class), 0))) {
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
