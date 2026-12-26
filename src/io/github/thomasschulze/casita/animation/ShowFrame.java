// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

import java.util.Optional;

/**
 * One frame of the screensaver: the act playing, the house's pose, its sway, the sky by the sun's position with the
 * moon's phase and the time of year, the motion of its sun or moon, its shooting star, Pixelguy in front of the house, his rope, his parachute, the sparks of his spell, his sports car and the other one, and the weather with its lightning. Immutable; {@link ShowAnimator}
 * makes them, and {@link Builder} makes one for a chosen moment.
 */
public final class ShowFrame {
    /** The shooting star's progress in a frame without one. */
    public static final float NO_SHOOTING_STAR = -1;

    private final Act act;
    private final Pose pose;
    private final float sway;
    private final float shootingStar;
    private final Pixelguy pixelguy;
    private final Rope rope;
    private final Parachute parachute;
    private final Spell spell;
    private final SportsCar sportsCar;
    private final SportsCar otherCar;
    private final SkyBodyMotion skyBodyMotion;
    private final float seconds;
    private final Weather weather;
    private final Wetness wetness;
    private final SnowCover snowCover;
    private final Bouts hailing;
    private final float mist;
    private final Bouts blowing;
    private final SunPosition sun;
    private final MoonPhase moon;
    private final TimeOfYear timeOfYear;
    private final float lightningFlash;
    private final int lightningStrike;

    private ShowFrame(Builder b) {
        act = b.act;
        pose = b.pose;
        sway = b.sway;
        shootingStar = b.shootingStar;
        pixelguy = b.pixelguy;
        rope = b.rope;
        parachute = b.parachute;
        spell = b.spell;
        sportsCar = b.sportsCar;
        otherCar = b.otherCar;
        skyBodyMotion = b.skyBodyMotion;
        seconds = b.seconds;
        weather = b.weather;
        wetness = b.wetness != null ? b.wetness : Wetness.settled(b.weather, b.seconds);
        snowCover = b.snowCover != null ? b.snowCover : SnowCover.settled(b.weather);
        hailing = b.hailing != null ? b.hailing : Bouts.settled(b.weather == Weather.HAIL);
        mist = b.mist >= 0 ? b.mist : MistFollower.settled(b.weather);
        blowing = b.blowing != null ? b.blowing : Bouts.settled(b.weather == Weather.WINDY);
        sun = b.sun;
        moon = b.moon;
        timeOfYear = b.timeOfYear;
        lightningFlash = b.lightningFlash;
        lightningStrike = b.lightningStrike;
    }

    /** The act playing, or empty in a pause. */
    public Optional<Act> act() { return Optional.ofNullable(act); }
    public Pose pose() { return pose; }
    /** Where the whole house sways to, -1 (left) to 1 (right), so it does not burn into the screen. */
    public float sway() { return sway; }
    /** Whether a shooting star crosses the sky in this frame. */
    public boolean hasShootingStar() { return shootingStar >= 0; }
    /** How far the shooting star has crossed the sky, 0 to 1; {@link #NO_SHOOTING_STAR} without one. */
    public float shootingStarProgress() { return shootingStar; }
    /** Pixelguy in front of the house, or {@link Pixelguy#NONE}. */
    public Pixelguy pixelguy() { return pixelguy; }
    /** The rope hanging over the house, or {@link Rope#NONE}. */
    public Rope rope() { return rope; }
    /** The parachute Pixelguy comes down on, or {@link Parachute#NONE}. */
    public Parachute parachute() { return parachute; }
    /** The spell Pixelguy casts on the house, or {@link Spell#NONE}. */
    public Spell spell() { return spell; }
    /** Pixelguy's sports car in front of the house, or {@link SportsCar#NONE}. */
    public SportsCar sportsCar() { return sportsCar; }
    /** The other sports car, in front of him and his, or {@link SportsCar#NONE}. */
    public SportsCar otherCar() { return otherCar; }
    /** How the sun by day, or the moon at night, moves in this frame. */
    public SkyBodyMotion skyBodyMotion() { return skyBodyMotion; }
    /** Seconds since the screensaver's animation started, for the sky's slow motion and the stars' twinkle. */
    public float seconds() { return seconds; }
    /** The weather the sky shows. */
    public Weather weather() { return weather; }
    /** How wet the rain has made the scene and the glass, also for a while after it. */
    public Wetness wetness() { return wetness; }
    /** The snow that lies on the scene, also for a while after it has stopped falling. */
    public SnowCover snowCover() { return snowCover; }
    /** When it hailed: a stone that was thrown then ends its fall. */
    public Bouts hailing() { return hailing; }
    /** How much mist lies on the glass and dew on the scene, 0 to 1: they come with the fog and go after it. */
    public float mist() { return mist; }
    /** When it was windy: a leaf that was on its way then sticks, and is torn off again. */
    public Bouts blowing() { return blowing; }
    /** Where the sun stands: the sky's colors, the sun's height and the stars follow it. */
    public SunPosition sun() { return sun; }
    /** The moon's phase, which the moon shows at night; the light it gives stays the same. */
    public MoonPhase moon() { return moon; }
    /** Where the year stands: what the wind carries and the tone of the open sky follow its seasons. */
    public TimeOfYear timeOfYear() { return timeOfYear; }
    /** Whether the sky is the day's or the night's: day while the sun is above the horizon. */
    public Daylight daylight() { return sun.daylight(); }
    /** How brightly lightning lights the sky in this frame, 0 (none) to 1. */
    public float lightningFlash() { return lightningFlash; }
    /** Which strike of lightning the flash belongs to, so each strike can be drawn a bolt of its own. */
    public int lightningStrike() { return lightningStrike; }

    /**
     * Builds a {@link ShowFrame}. Starts with no act, no sway, no shooting star, no Pixelguy, no rope, no parachute, no spell, no sports car nor another, the sun or moon at rest, at 0 seconds
     * and with no weather at night ({@link SunPosition#TYPICAL_NIGHT}) under a {@link MoonPhase#WANING_CRESCENT waning crescent} in no season;
     * the pose is required. {@link #build()} refuses values out of range.
     */
    public static final class Builder {
        private Act act;
        private Pose pose;
        private float sway;
        private float shootingStar = NO_SHOOTING_STAR;
        private Pixelguy pixelguy = Pixelguy.NONE;
        private Rope rope = Rope.NONE;
        private Parachute parachute = Parachute.NONE;
        private Spell spell = Spell.NONE;
        private SportsCar sportsCar = SportsCar.NONE;
        private SportsCar otherCar = SportsCar.NONE;
        private SkyBodyMotion skyBodyMotion = SkyBodyMotion.REST;
        private float seconds;
        private Weather weather = Weather.UNKNOWN;
        private Wetness wetness;
        private SnowCover snowCover;
        private Bouts hailing;
        private float mist = -1;
        private Bouts blowing;
        private SunPosition sun = SunPosition.TYPICAL_NIGHT;
        private MoonPhase moon = MoonPhase.WANING_CRESCENT;
        private TimeOfYear timeOfYear = TimeOfYear.NONE;
        private float lightningFlash;
        private int lightningStrike;

        /** The act playing; null in a pause. */
        public Builder act(Act act) { this.act = act; return this; }
        public Builder pose(Pose pose) { this.pose = pose; return this; }
        /** Where the whole house sways to, -1 (left) to 1 (right). */
        public Builder sway(float sway) { this.sway = sway; return this; }
        /** How far a shooting star has crossed the sky, 0 to 1, or {@link #NO_SHOOTING_STAR}. */
        public Builder shootingStar(float progress) { this.shootingStar = progress; return this; }
        /** Pixelguy in front of the house, or {@link Pixelguy#NONE}. */
        public Builder pixelguy(Pixelguy pixelguy) { this.pixelguy = pixelguy; return this; }
        /** The rope hanging over the house, or {@link Rope#NONE}. */
        public Builder rope(Rope rope) { this.rope = rope; return this; }
        /** The parachute Pixelguy comes down on, or {@link Parachute#NONE}. */
        public Builder parachute(Parachute parachute) { this.parachute = parachute; return this; }
        /** The spell Pixelguy casts on the house, or {@link Spell#NONE}. */
        public Builder spell(Spell spell) { this.spell = spell; return this; }
        /** Pixelguy's sports car in front of the house, or {@link SportsCar#NONE}. */
        public Builder sportsCar(SportsCar sportsCar) { this.sportsCar = sportsCar; return this; }
        /** The other sports car, in front of him and his, or {@link SportsCar#NONE}. */
        public Builder otherCar(SportsCar otherCar) { this.otherCar = otherCar; return this; }
        /** How the sun or the moon moves. */
        public Builder skyBodyMotion(SkyBodyMotion motion) { this.skyBodyMotion = motion; return this; }
        /** Seconds since the animation started, 0 or more. */
        public Builder seconds(float seconds) { this.seconds = seconds; return this; }
        public Builder weather(Weather weather) { this.weather = weather; return this; }
        /** How wet it is; unless told, as wet as the weather makes it in the end. */
        public Builder wetness(Wetness wetness) { this.wetness = wetness; return this; }
        /** The snow that lies; unless told, what the weather leaves in the end. */
        public Builder snowCover(SnowCover snowCover) { this.snowCover = snowCover; return this; }
        /** Left out, it has hailed for ever or never. */
        public Builder hailing(Bouts hailing) { this.hailing = hailing; return this; }
        /** Left out, it is what the weather leaves in the end. */
        public Builder mist(float mist) { this.mist = mist; return this; }
        /** Left out, it has been windy for ever or never. */
        public Builder blowing(Bouts blowing) { this.blowing = blowing; return this; }
        /** Where the sun stands. */
        public Builder sun(SunPosition sun) { this.sun = sun; return this; }
        /** The moon's phase. */
        public Builder moon(MoonPhase moon) { this.moon = moon; return this; }
        /** Where the year stands, or {@link TimeOfYear#NONE}. */
        public Builder timeOfYear(TimeOfYear timeOfYear) { this.timeOfYear = timeOfYear; return this; }
        /** Shorthand for {@link #sun} with the {@link SunPosition#typical typical sun} of a day or a night; refuses null at once. */
        public Builder daylight(Daylight daylight) { this.sun = SunPosition.typical(daylight); return this; }
        /** A flash of lightning, 0 (none) to 1, and the strike it belongs to. */
        public Builder lightning(float flash, int strike) { this.lightningFlash = flash; this.lightningStrike = strike; return this; }

        public ShowFrame build() {
            if (pose == null) throw new IllegalArgumentException("pose is required");
            if (weather == null) throw new IllegalArgumentException("weather is required");
            if (sun == null) throw new IllegalArgumentException("sun is required");
            if (moon == null) throw new IllegalArgumentException("moon is required");
            if (timeOfYear == null) throw new IllegalArgumentException("timeOfYear is required; use TimeOfYear.NONE for none");
            if (pixelguy == null) throw new IllegalArgumentException("pixelguy is required; use Pixelguy.NONE for none");
            if (rope == null) throw new IllegalArgumentException("rope is required; use Rope.NONE for none");
            if (parachute == null) throw new IllegalArgumentException("parachute is required; use Parachute.NONE for none");
            if (spell == null) throw new IllegalArgumentException("spell is required; use Spell.NONE for none");
            if (sportsCar == null) throw new IllegalArgumentException("sportsCar is required; use SportsCar.NONE for none");
            if (otherCar == null) throw new IllegalArgumentException("otherCar is required; use SportsCar.NONE for none");
            if (skyBodyMotion == null) throw new IllegalArgumentException("skyBodyMotion is required");
            if (!(sway >= -1 && sway <= 1)) throw new IllegalArgumentException("sway must be -1 to 1, was " + sway);
            if (shootingStar != NO_SHOOTING_STAR && !(shootingStar >= 0 && shootingStar <= 1)) {
                throw new IllegalArgumentException("shootingStar must be 0 to 1 or NO_SHOOTING_STAR, was " + shootingStar);
            }
            if (!(seconds >= 0)) throw new IllegalArgumentException("seconds must not be negative, was " + seconds);
            if (!(lightningFlash >= 0 && lightningFlash <= 1)) throw new IllegalArgumentException("lightning must be 0 to 1, was " + lightningFlash);
            return new ShowFrame(this);
        }
    }
}
