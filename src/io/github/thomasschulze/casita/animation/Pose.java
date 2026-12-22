// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/**
 * One frame of the little house, independent of how it is drawn. Lengths are in house widths, angles in degrees and
 * amounts from 0 to 1 unless noted. Immutable; build one with {@link Builder}.
 */
public final class Pose {
    /**
     * How far the house's middle sits above its floor, in house widths: the drawing is as tall as it is wide, less a
     * little. The lean, squash and stretch turn around the middle of the floor; this says where the middle goes.
     */
    public static final float MIDDLE_ABOVE_FLOOR = 0.4875f;
    /** The most the roof's tip dips or swings back up, in house widths (see {@link #roofDip()}). */
    public static final float MAX_ROOF_DIP = 0.03f;
    /** The most the body bends either way, in degrees at its roof's tip (see {@link #bend()}). */
    public static final float MAX_BEND = 20f;
    /** The most the body curves back either way, in degrees (see {@link #counterBend()}). */
    public static final float MAX_COUNTER_BEND = 20f;
    /** The pose at rest: upright, eyes open, smiling, no decorations. */
    public static final Pose NEUTRAL = new Builder().build();

    private final float tilt;
    private final float bend;
    private final float counterBend;
    private final float offsetX;
    private final float offsetY;
    private final float scaleX;
    private final float scaleY;
    private final float size;
    private final float turnWidth;
    private final float sleepiness;
    private final float eyeOpenness;
    private final float eyeSize;
    private final float lookX;
    private final float lookY;
    private final MouthShape mouth;
    private final float mouthOpenness;
    private final float mouthWidth;
    private final Accent thoughts;
    private final Accent soundWaves;
    private final float soundLevel;
    private final Accent snore;
    private final float wink;
    private final float lashes;
    private final float brows;
    private final float browLift;
    private final Accent notes;
    private final Accent hearts;
    private final float eyeSmile;
    private final Accent tear;
    private final Accent sparkles;
    private final Accent steam;
    private final Accent sweat;
    private final Accent bulb;
    private final Skateboard skateboard;
    private final Legs legs;
    private final Disguise disguise;
    private final float roofDip;
    private final float pixelation;

    private Pose(Builder b) {
        tilt = b.tilt;
        bend = b.bend;
        counterBend = b.counterBend;
        offsetX = b.offsetX;
        offsetY = b.offsetY;
        scaleX = b.scaleX;
        scaleY = b.scaleY;
        size = b.size;
        turnWidth = b.turnWidth;
        sleepiness = b.sleepiness;
        eyeOpenness = b.eyeOpenness;
        eyeSize = b.eyeSize;
        lookX = b.lookX;
        lookY = b.lookY;
        mouth = b.mouth;
        mouthOpenness = b.mouthOpenness;
        mouthWidth = b.mouthWidth;
        thoughts = b.thoughts;
        soundWaves = b.soundWaves;
        soundLevel = b.soundLevel;
        snore = b.snore;
        wink = b.wink;
        lashes = b.lashes;
        brows = b.brows;
        browLift = b.browLift;
        notes = b.notes;
        hearts = b.hearts;
        eyeSmile = b.eyeSmile;
        tear = b.tear;
        sparkles = b.sparkles;
        steam = b.steam;
        sweat = b.sweat;
        bulb = b.bulb;
        skateboard = b.skateboard;
        legs = b.legs;
        disguise = b.disguise;
        roofDip = b.roofDip;
        pixelation = b.pixelation;
    }

    /** Lean around the bottom center, in degrees. Positive leans right. */
    public float tilt() { return tilt; }
    /**
     * How far the body bends along its spine, from its floor up to its roof's tip, in degrees at the tip: a curve
     * through the whole house, where {@link #tilt()} leans it straight. Positive bends right, as a positive lean does;
     * the floor stays where it is. Drawn up to {@link #MAX_BEND} either way.
     */
    public float bend() { return bend; }

    /**
     * How much of the bend sits low in the body rather than high, in degrees: the lower half curves by half of it more
     * and the upper half by half of it less, so the tip turns only as far as {@link #bend()} says. On a body with no
     * bend it makes an S, curving right first and back again when positive. The floor stays where it is. Drawn up to
     * {@link #MAX_COUNTER_BEND} either way.
     */
    public float counterBend() { return counterBend; }
    /** Shift from the resting place, in house widths. */
    public float offsetX() { return offsetX; }
    /** Shift from the resting place, in house widths. Negative is up. */
    public float offsetY() { return offsetY; }
    /**
     * Horizontal squash or stretch around the bottom center; 1 is the resting width. How wide the house is drawn also
     * takes its size and its turn: {@link #drawnScaleX()}.
     */
    public float scaleX() { return scaleX; }
    /** Vertical squash or stretch around the bottom center; 1 is the resting height. See {@link #drawnScaleY()}. */
    public float scaleY() { return scaleY; }
    /** How large the house is drawn, wide and high alike, around the bottom center; 1 is its resting size. No squash or stretch. */
    public float size() { return size; }
    /**
     * How wide the house looks as it turns about its upright axis: 1 facing you, near 0 edge-on, -1 showing its mirror
     * side. No squash or stretch.
     */
    public float turnWidth() { return turnWidth; }
    /** How wide the house is drawn, as a share of its resting width: squash, size and turn together. Negative when mirrored. */
    public float drawnScaleX() { return scaleX * size * turnWidth; }
    /** How high the house is drawn, as a share of its resting height: squash and size together. */
    public float drawnScaleY() { return scaleY * size; }
    /**
     * How far the house is squashed or stretched, as {@code Builder.squashOrStretch} takes it: negative for flat and
     * wide, positive for tall and slim, 0 when squeezed to nothing. Its {@link #size()} and its {@link #turnWidth() turn} are none.
     */
    public float squash() {
        if (!(scaleX > 1e-3f) || !(scaleY > 0)) return 0;
        return (float) Math.sqrt(scaleY / scaleX) - 1;
    }
    /** 0 draws the house in its own color, 1 in sleepy grey. */
    public float sleepiness() { return sleepiness; }
    /** 1 for open eyes, 0 for closed lines. */
    public float eyeOpenness() { return eyeOpenness; }
    /** 1 for the resting eye size; larger for wide eyes. */
    public float eyeSize() { return eyeSize; }
    /** Where the eyes look, -1 (left) to 1 (right). */
    public float lookX() { return lookX; }
    /** Where the eyes look, -1 (up) to 1 (down). */
    public float lookY() { return lookY; }
    public MouthShape mouth() { return mouth; }
    /** How far an {@link MouthShape#OPEN} or {@link MouthShape#ROUND} mouth is open. */
    public float mouthOpenness() { return mouthOpenness; }
    /** 1 for the resting mouth width; narrower makes a rounder "o". */
    public float mouthWidth() { return mouthWidth; }
    /** The thought bubbles: they pop in one after another as they become visible, then bob in their loop. */
    public Accent thoughts() { return thoughts; }
    /** The listening sound waves, rippling out in their loop. */
    public Accent soundWaves() { return soundWaves; }
    /** How loud the voice is that the sound waves show. */
    public float soundLevel() { return soundLevel; }
    /** The snoring z's, drifting up in their loop. */
    public Accent snore() { return snore; }
    /** How far the right eye (as seen on screen) is shut on top of {@link #eyeOpenness()}: 0 open, 1 a wink. */
    public float wink() { return wink; }
    /** How far the eyes' lashes have grown: 0 none, as on Casita's everyday face, 1 full length. Screensaver only. */
    public float lashes() { return lashes; }
    /** How far Casita's own brows have grown: 0 none, as on its everyday face, 1 full. Screensaver only. */
    public float brows() { return brows; }
    /** How far the brows are raised: 0 resting, 1 high; a little past 1 as they overshoot. Screensaver only. */
    public float browLift() { return browLift; }
    /** The music notes, rising in their loop. Only the screensaver plays music. */
    public Accent notes() { return notes; }
    /** The little hearts, floating up in their loop. Only the screensaver shows them. */
    public Accent hearts() { return hearts; }
    /** How far the open eyes squint into happy arcs, 0 (round eyes) to 1. Screensaver only. */
    public float eyeSmile() { return eyeSmile; }
    /**
     * The tear that runs down from the left eye (as seen on screen), its cycle how far it has run: 0 welling up at the
     * eye, 1 gone at the floor. Screensaver only.
     */
    public Accent tear() { return tear; }
    /** The glints of amazement bursting out around the roof, its cycle how far they have flown, 0 to 1. Screensaver only. */
    public Accent sparkles() { return sparkles; }
    /** The puffs of steam rising from the roof's tip while the house thinks hard, in their loop. Screensaver only. */
    public Accent steam() { return steam; }
    /** The drop of sweat that runs down the right wall (as seen on screen), in its loop. Screensaver only. */
    public Accent sweat() { return sweat; }
    /** The light bulb of an idea over the roof, its cycle how far it has popped up and lit, 0 to 1. Screensaver only. */
    public Accent bulb() { return bulb; }
    /** The skateboard under the house, drawn on its own and not with the house's lean, squash or stretch. Screensaver only. */
    public Skateboard skateboard() { return skateboard; }
    /** The legs the house dances on, joined to its floor while their feet stay on the resting floor. Screensaver only. */
    public Legs legs() { return legs; }
    /** The glasses, nose, eyebrows and moustache the house wears in disguise, drawn on its face. Screensaver only. */
    public Disguise disguise() { return disguise; }
    /**
     * How far the roof's tip is down from its resting place, in house widths, negative up. 0 is the exact resting shape;
     * the eaves, walls and face never move with it (see {@link RoofDip}).
     */
    public float roofDip() { return roofDip; }
    /**
     * How far the house has turned into a pixel sprite, its face in pixels too: 0 drawn smooth, 1 its coarsest
     * pixels. Screensaver only.
     */
    public float pixelation() { return pixelation; }

    public Builder toBuilder() { return new Builder(this); }

    /**
     * This pose with the body at rest: no lean ({@link #tilt()}), no shift ({@link #offsetX()}, {@link #offsetY()})
     * no bend ({@link #bend()}, {@link #counterBend()}), no squash or stretch ({@link #scaleX()}, {@link #scaleY()}), its
     * resting size, facing you, and no dip of the roof ({@link #roofDip()}). The face and the accents stay as they are.
     */
    public Pose withoutBodyMotion() {
        return toBuilder().withoutBodyMotion().build();
    }

    /** Builds a {@link Pose}. Starts from the neutral pose. */
    public static final class Builder {
        private float tilt;
        private float bend;
        private float counterBend;
        private float offsetX;
        private float offsetY;
        private float scaleX;
        private float scaleY;
        private float size;
        private float turnWidth;
        private float sleepiness;
        private float eyeOpenness;
        private float eyeSize;
        private float lookX;
        private float lookY;
        private MouthShape mouth;
        private float mouthOpenness;
        private float mouthWidth;
        private Accent thoughts;
        private Accent soundWaves;
        private float soundLevel;
        private Accent snore;
        private float wink;
        private float lashes;
        private float brows;
        private float browLift;
        private Accent notes;
        private Accent hearts;
        private float eyeSmile;
        private Accent tear;
        private Accent sparkles;
        private Accent steam;
        private Accent sweat;
        private Accent bulb;
        private Skateboard skateboard;
        private Legs legs;
        private Disguise disguise;
        private float roofDip;
        private float pixelation;

        public Builder() { reset(); }

        private Builder(Pose p) { set(p); }

        /** Back to the neutral pose, as a new builder starts. */
        Builder reset() {
            tilt = 0;
            bend = 0;
            counterBend = 0;
            offsetX = 0;
            offsetY = 0;
            scaleX = 1;
            scaleY = 1;
            size = 1;
            turnWidth = 1;
            sleepiness = 0;
            eyeOpenness = 1;
            eyeSize = 1;
            lookX = 0;
            lookY = 0;
            mouth = MouthShape.SMILE;
            mouthOpenness = 0;
            mouthWidth = 1;
            thoughts = Accent.NONE;
            soundWaves = Accent.NONE;
            soundLevel = 0;
            snore = Accent.NONE;
            wink = 0;
            lashes = 0;
            brows = 0;
            browLift = 0;
            notes = Accent.NONE;
            hearts = Accent.NONE;
            eyeSmile = 0;
            tear = Accent.NONE;
            sparkles = Accent.NONE;
            steam = Accent.NONE;
            sweat = Accent.NONE;
            bulb = Accent.NONE;
            skateboard = Skateboard.NONE;
            legs = Legs.NONE;
            disguise = Disguise.NONE;
            roofDip = 0;
            pixelation = 0;
            return this;
        }

        /** Takes every field of {@code p}. */
        Builder set(Pose p) {
            tilt = p.tilt;
            bend = p.bend;
            counterBend = p.counterBend;
            offsetX = p.offsetX;
            offsetY = p.offsetY;
            scaleX = p.scaleX;
            scaleY = p.scaleY;
            size = p.size;
            turnWidth = p.turnWidth;
            sleepiness = p.sleepiness;
            eyeOpenness = p.eyeOpenness;
            eyeSize = p.eyeSize;
            lookX = p.lookX;
            lookY = p.lookY;
            mouth = p.mouth;
            mouthOpenness = p.mouthOpenness;
            mouthWidth = p.mouthWidth;
            thoughts = p.thoughts;
            soundWaves = p.soundWaves;
            soundLevel = p.soundLevel;
            snore = p.snore;
            wink = p.wink;
            lashes = p.lashes;
            brows = p.brows;
            browLift = p.browLift;
            notes = p.notes;
            hearts = p.hearts;
            eyeSmile = p.eyeSmile;
            tear = p.tear;
            sparkles = p.sparkles;
            steam = p.steam;
            sweat = p.sweat;
            bulb = p.bulb;
            skateboard = p.skateboard;
            legs = p.legs;
            disguise = p.disguise;
            roofDip = p.roofDip;
            pixelation = p.pixelation;
            return this;
        }

        /** Takes every field of {@code other}. */
        Builder set(Builder other) {
            tilt = other.tilt;
            bend = other.bend;
            counterBend = other.counterBend;
            offsetX = other.offsetX;
            offsetY = other.offsetY;
            scaleX = other.scaleX;
            scaleY = other.scaleY;
            size = other.size;
            turnWidth = other.turnWidth;
            sleepiness = other.sleepiness;
            eyeOpenness = other.eyeOpenness;
            eyeSize = other.eyeSize;
            lookX = other.lookX;
            lookY = other.lookY;
            mouth = other.mouth;
            mouthOpenness = other.mouthOpenness;
            mouthWidth = other.mouthWidth;
            thoughts = other.thoughts;
            soundWaves = other.soundWaves;
            soundLevel = other.soundLevel;
            snore = other.snore;
            wink = other.wink;
            lashes = other.lashes;
            brows = other.brows;
            browLift = other.browLift;
            notes = other.notes;
            hearts = other.hearts;
            eyeSmile = other.eyeSmile;
            tear = other.tear;
            sparkles = other.sparkles;
            steam = other.steam;
            sweat = other.sweat;
            bulb = other.bulb;
            skateboard = other.skateboard;
            legs = other.legs;
            disguise = other.disguise;
            roofDip = other.roofDip;
            pixelation = other.pixelation;
            return this;
        }

        /** Puts the body at rest, as {@link Pose#withoutBodyMotion()} says; the face and the accents stay. */
        Builder withoutBodyMotion() { return tilt(0).bend(0).counterBend(0).offset(0, 0).scale(1, 1).size(1).turnWidth(1).roofDip(0); }

        public Builder tilt(float degrees) { tilt = degrees; return this; }
        /** Bends the body, as {@link Pose#bend()} says. */
        public Builder bend(float degrees) { bend = degrees; return this; }
        /** Curves the body back on itself, as {@link Pose#counterBend()} says. */
        public Builder counterBend(float degrees) { counterBend = degrees; return this; }
        public Builder offset(float x, float y) { offsetX = x; offsetY = y; return this; }
        public Builder scale(float x, float y) { scaleX = x; scaleY = y; return this; }
        /** Draws the whole house {@code factor} times its resting size, as {@link Pose#size()} says. */
        public Builder size(float factor) { size = factor; return this; }
        /** Turns the house about its upright axis, as {@link Pose#turnWidth()} says. */
        public Builder turnWidth(float width) { turnWidth = width; return this; }
        /**
         * Squashes or stretches the house like something soft, keeping its area: {@code amount} more height (positive,
         * tall and slim) or less (negative, flat and wide), and the width that keeps height times width as it was. It
         * multiplies the scale the house has so far.
         */
        Builder squashOrStretch(float amount) { return scale(scaleX / (1 + amount), scaleY * (1 + amount)); }
        public Builder sleepiness(float amount) { sleepiness = amount; return this; }
        public Builder eyeOpenness(float amount) { eyeOpenness = amount; return this; }
        public Builder eyeSize(float factor) { eyeSize = factor; return this; }
        public Builder look(float x, float y) { lookX = x; lookY = y; return this; }
        public Builder mouth(MouthShape shape) { mouth = shape; return this; }
        public Builder mouthOpenness(float amount) { mouthOpenness = amount; return this; }
        public Builder mouthWidth(float factor) { mouthWidth = factor; return this; }
        public Builder thoughts(float visibility, float cycle) { return thoughts(Accent.of(visibility, cycle)); }
        public Builder thoughts(Accent accent) { thoughts = required(accent); return this; }
        public Builder soundWaves(Accent accent, float level) { soundWaves = required(accent); soundLevel = level; return this; }
        public Builder snore(float visibility, float cycle) { return snore(Accent.of(visibility, cycle)); }
        public Builder snore(Accent accent) { snore = required(accent); return this; }
        public Builder wink(float amount) { wink = amount; return this; }
        public Builder lashes(float amount) { lashes = amount; return this; }
        /** How far the brows have grown, as {@link Pose#brows()} says. */
        public Builder brows(float amount) { brows = amount; return this; }
        /** How far the brows are raised, as {@link Pose#browLift()} says. */
        public Builder browLift(float amount) { browLift = amount; return this; }
        public Builder notes(float visibility, float cycle) { return notes(Accent.of(visibility, cycle)); }
        public Builder notes(Accent accent) { notes = required(accent); return this; }
        public Builder hearts(float visibility, float cycle) { return hearts(Accent.of(visibility, cycle)); }
        public Builder hearts(Accent accent) { hearts = required(accent); return this; }
        public Builder eyeSmile(float amount) { eyeSmile = amount; return this; }
        public Builder tear(float visibility, float cycle) { return tear(Accent.of(visibility, cycle)); }
        public Builder tear(Accent accent) { tear = required(accent); return this; }
        public Builder sparkles(float visibility, float cycle) { return sparkles(Accent.of(visibility, cycle)); }
        public Builder sparkles(Accent accent) { sparkles = required(accent); return this; }
        public Builder steam(float visibility, float cycle) { return steam(Accent.of(visibility, cycle)); }
        public Builder steam(Accent accent) { steam = required(accent); return this; }
        public Builder sweat(float visibility, float cycle) { return sweat(Accent.of(visibility, cycle)); }
        public Builder sweat(Accent accent) { sweat = required(accent); return this; }
        public Builder bulb(float visibility, float cycle) { return bulb(Accent.of(visibility, cycle)); }
        public Builder bulb(Accent accent) { bulb = required(accent); return this; }
        public Builder skateboard(Skateboard board) {
            if (board == null) throw new IllegalArgumentException("skateboard is required; use Skateboard.NONE for none");
            skateboard = board;
            return this;
        }
        /** How far the roof's tip dips, as {@link Pose#roofDip()} says. */
        public Builder roofDip(float down) { roofDip = down; return this; }
        /** How far the house has turned into pixels, as {@link Pose#pixelation()} says. */
        public Builder pixelation(float amount) { pixelation = amount; return this; }
        public Builder legs(Legs dancingLegs) {
            if (dancingLegs == null) throw new IllegalArgumentException("legs are required; use Legs.NONE for none");
            legs = dancingLegs;
            return this;
        }

        public Builder disguise(Disguise worn) {
            if (worn == null) throw new IllegalArgumentException("disguise is required; use Disguise.NONE for none");
            disguise = worn;
            return this;
        }

        private static Accent required(Accent accent) {
            if (accent == null) throw new IllegalArgumentException("accent is required; use Accent.NONE for none");
            return accent;
        }

        float tilt() { return tilt; }
        float bend() { return bend; }
        float counterBend() { return counterBend; }
        float offsetX() { return offsetX; }
        float offsetY() { return offsetY; }
        float scaleX() { return scaleX; }
        float scaleY() { return scaleY; }
        float size() { return size; }
        float turnWidth() { return turnWidth; }
        float drawnScaleX() { return scaleX * size * turnWidth; }
        float drawnScaleY() { return scaleY * size; }
        float sleepiness() { return sleepiness; }
        float eyeOpenness() { return eyeOpenness; }
        float eyeSize() { return eyeSize; }
        float lookX() { return lookX; }
        float lookY() { return lookY; }
        MouthShape mouth() { return mouth; }
        float mouthOpenness() { return mouthOpenness; }
        float mouthWidth() { return mouthWidth; }
        float eyeSmile() { return eyeSmile; }
        float wink() { return wink; }
        float brows() { return brows; }
        float browLift() { return browLift; }
        Accent thoughts() { return thoughts; }
        Accent soundWaves() { return soundWaves; }
        float soundLevel() { return soundLevel; }
        Accent snore() { return snore; }
        Legs legs() { return legs; }
        float roofDip() { return roofDip; }

        public Pose build() { return new Pose(this); }
    }
}
