// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/**
 * The screensaver's acts: the one list of them, in the order the settings and the docs follow (ADR 0023). Each can be
 * turned on or off in the settings, under its own key, but all of Pixelguy's under one; the screensaver picks among
 * those on.
 */
public enum Act {
    /** Listens, thinks and talks, as in a voice turn. */
    CHAT("actChat", new ChatAct()),
    /** Falls asleep, dozes and wakes with a hop. */
    NAP("actNap", new NapAct()),
    /** Breathes in, sneezes and shakes it off. */
    SNEEZE("actSneeze", new SneezeAct()),
    /** Sways and bounces to the beat with music notes. */
    DANCE("actDance", new DanceAct()),
    /** Stretches with a big yawn. */
    YAWN("actYawn", new YawnAct()),
    /** Crouches, jumps a somersault and lands. */
    FLIP("actFlip", new FlipAct()),
    /** Winks and sends hearts. */
    WINK("actWink", new WinkAct()),
    /** Watches a shooting star cross the sky and makes a wish. */
    SHOOTING_STAR("actShootingStar", new ShootingStarAct()),
    /** Hiccups a few times. */
    HICCUP("actHiccup", new HiccupAct()),
    /** Gasps "wow" with huge eyes and a round mouth while glints burst around the roof. */
    WOW("actWow", new WowAct()),
    /** Thinks very hard, sweating and steaming, until a light bulb pops up: "Aha!". */
    PONDER("actPonder", new PonderAct()),
    /** Hops on a skateboard, rolls about and lands a kickflip. */
    KICKFLIP("actKickflip", new KickflipAct()),
    /** Hops on a skateboard, rolls about and leaps an ollie, the board stuck to its floor. */
    OLLIE("actOllie", new OllieAct()),
    /** Only while music plays: dances a whole routine of different moves, from a step touch and a spin to a jump finale. */
    DANCE_PARTY("actDanceParty", new DancePartyAct()),
    /** Grows little legs and moonwalks back and forth across the scene, spinning on its toes at either end. */
    MOONWALK("actMoonwalk", new MoonwalkAct()),
    /** Only in sun and snow: grins and hops for joy. */
    HAPPY("actHappy", new HappyAct()),
    /** Only in rain, storm, hail and sleet: frowns, sags and sheds a tear. */
    SAD("actSad", new SadAct()),
    /** Turns aside shyly, bats its long lashes and glances back at you. */
    MINI_CASITA("actMiniCasita", new MiniCasitaAct()),
    /** Turns into a pixel sprite, gapes with a round "O", looks itself over in confusion and turns smooth again. */
    PIXEL("actPixel", new PixelAct()),
    /** Grows big glasses, a nose, bushy eyebrows and a moustache, waggles its eyebrows and looks about in disguise. */
    ZAK_CASITA("actZakCasita", new ZakCasitaAct()),
    /** Watches Pixelguy run in, turn a cartwheel, a flick-flack and a somersault, wave up at it and jog off. */
    PIXELGUY("actPixelguy", new PixelguyAct()),
    /** Is climbed by Pixelguy, who sneaks up, sits on its roof for a while and jogs off, and looks up at him in wonder. */
    PIXELGUY_CLIMB("actPixelguy", new PixelguyClimbAct()),
    /** Is dropped in on by Pixelguy, who comes down a rope and slides down its roof, and bumps him off with its side. */
    PIXELGUY_DROP_IN("actPixelguy", new PixelguyDropInAct()),
    /** Is startled by Pixelguy, who runs past it from the left to the right, and looks after him. */
    PIXELGUY_RUN_THROUGH("actPixelguy", new PixelguyRunThroughAct()),
    /** Watches Pixelguy skate past with half a turn in the air and a heelflip, hops for joy and looks after him as he leaves on two wheels. */
    PIXELGUY_SKATE("actPixelguy", new PixelguySkateAct()),
    /** Pixelguy sinks down on a parachute, gathers it and strolls off with it on his back; the house hops for joy as he lands. */
    PIXELGUY_PARACHUTE("actPixelguy", new PixelguyParachuteAct()),
    /** Is turned into pixels by Pixelguy, who sneaks up, casts a spell on it, giggles and runs off, and turns smooth again once he is gone. */
    PIXELGUY_SPELL("actPixelguy", new PixelguySpellAct()),
    /** Gasps at the sports car Pixelguy races in with, flinches at its burnout and grins after it. */
    PIXELGUY_DRIVE_IN("actPixelguy", new PixelguyDriveInAct()),
    /** Is run into by Pixelguy, a crash test dummy at the wheel of his sports car, watches him and then the car fly over its roof, and laughs as he drives off unmoved. */
    PIXELGUY_CRASH_TEST("actPixelguy", new PixelguyCrashTestAct());

    private final String settingsKey;
    private final Choreography choreography;

    Act(String settingsKey, Choreography choreography) {
        this.settingsKey = settingsKey;
        this.choreography = choreography;
    }

    /** The key of the act's switch in the plugin's settings, as the manifest declares it. Pixelguy's acts share one. */
    public String settingsKey() { return settingsKey; }

    /** Whether the act needs the night sky, so the show leaves it out until the stars are out ({@link SunPosition#hasNightSky()}). */
    public boolean needsNightSky() { return choreography.needsNightSky(); }

    /**
     * Whether the act plays during the night rest, being quiet: the house wakes gently for it and falls asleep again.
     * Every other act waits for the morning.
     */
    public boolean playsDuringNightRest() { return choreography.playsDuringNightRest(); }

    /**
     * How the act goes with music: while music plays the show plays only the dances, if any are on, and an act that
     * {@link MusicRole#needsMusic() needs music} it leaves out without.
     */
    public MusicRole musicRole() { return choreography.musicRole(); }

    /** Whether the act may play in {@code weather}: one that shows a mood only where the weather brings it, any other always. */
    public boolean suits(Weather weather) { return choreography.mood() == Mood.NEUTRAL || choreography.mood() == weather.mood(); }

    /** How long the act takes. */
    public long durationMillis() { return choreography.durationMillis(); }

    Choreography choreography() { return choreography; }
}
