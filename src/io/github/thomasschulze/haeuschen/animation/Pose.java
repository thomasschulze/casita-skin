// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.haeuschen.animation;

/**
 * One frame of the little house, independent of how it is drawn. Lengths are in house widths, angles in degrees and
 * amounts from 0 to 1 unless noted. Immutable; build one with {@link Builder}.
 */
public final class Pose {
    /** The pose at rest: upright, eyes open, smiling, no decorations. */
    public static final Pose NEUTRAL = new Builder().build();

    private final float tilt;
    private final float offsetX;
    private final float offsetY;
    private final float scaleX;
    private final float scaleY;
    private final float sleepiness;
    private final float eyeOpenness;
    private final float eyeSize;
    private final float lookX;
    private final float lookY;
    private final MouthShape mouth;
    private final float mouthOpenness;
    private final float mouthWidth;
    private final float thoughts;
    private final float thoughtCycle;
    private final float soundWaves;
    private final float soundLevel;
    private final float soundCycle;
    private final float snore;
    private final float snoreCycle;

    private Pose(Builder b) {
        tilt = b.tilt;
        offsetX = b.offsetX;
        offsetY = b.offsetY;
        scaleX = b.scaleX;
        scaleY = b.scaleY;
        sleepiness = b.sleepiness;
        eyeOpenness = b.eyeOpenness;
        eyeSize = b.eyeSize;
        lookX = b.lookX;
        lookY = b.lookY;
        mouth = b.mouth;
        mouthOpenness = b.mouthOpenness;
        mouthWidth = b.mouthWidth;
        thoughts = b.thoughts;
        thoughtCycle = b.thoughtCycle;
        soundWaves = b.soundWaves;
        soundLevel = b.soundLevel;
        soundCycle = b.soundCycle;
        snore = b.snore;
        snoreCycle = b.snoreCycle;
    }

    /** Lean around the bottom center, in degrees. Positive leans right. */
    public float tilt() { return tilt; }
    /** Shift from the resting place, in house widths. */
    public float offsetX() { return offsetX; }
    /** Shift from the resting place, in house widths. Negative is up. */
    public float offsetY() { return offsetY; }
    /** Horizontal stretch around the bottom center; 1 is the resting width. */
    public float scaleX() { return scaleX; }
    /** Vertical stretch around the bottom center; 1 is the resting height. */
    public float scaleY() { return scaleY; }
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
    /** How far an {@link MouthShape#OPEN} mouth is open. */
    public float mouthOpenness() { return mouthOpenness; }
    /** 1 for the resting mouth width; narrower makes a rounder "o". */
    public float mouthWidth() { return mouthWidth; }
    /** How far the thought bubbles have appeared; they pop in one after another. */
    public float thoughtVisibility() { return thoughts; }
    /** Where the thought bubbles are in their loop, 0 to 1. */
    public float thoughtCycle() { return thoughtCycle; }
    /** How visible the listening sound waves are. */
    public float soundWaveVisibility() { return soundWaves; }
    /** How loud the voice is that the sound waves show. */
    public float soundLevel() { return soundLevel; }
    /** Where the sound waves are in their loop, 0 to 1. */
    public float soundCycle() { return soundCycle; }
    /** How visible the snoring z's are. */
    public float snoreVisibility() { return snore; }
    /** Where the snoring z's are in their loop, 0 to 1. */
    public float snoreCycle() { return snoreCycle; }

    public Builder toBuilder() { return new Builder(this); }

    /**
     * This pose with the body at rest: no lean ({@link #tilt()}), no shift ({@link #offsetX()}, {@link #offsetY()})
     * and no squash or stretch ({@link #scaleX()}, {@link #scaleY()}). The face and the accents stay as they are.
     */
    public Pose withoutBodyMotion() {
        return toBuilder().tilt(0).offset(0, 0).scale(1, 1).build();
    }

    /** Builds a {@link Pose}. Starts from the neutral pose. */
    public static final class Builder {
        private float tilt;
        private float offsetX;
        private float offsetY;
        private float scaleX = 1;
        private float scaleY = 1;
        private float sleepiness;
        private float eyeOpenness = 1;
        private float eyeSize = 1;
        private float lookX;
        private float lookY;
        private MouthShape mouth = MouthShape.SMILE;
        private float mouthOpenness;
        private float mouthWidth = 1;
        private float thoughts;
        private float thoughtCycle;
        private float soundWaves;
        private float soundLevel;
        private float soundCycle;
        private float snore;
        private float snoreCycle;

        public Builder() {}

        private Builder(Pose p) {
            tilt = p.tilt;
            offsetX = p.offsetX;
            offsetY = p.offsetY;
            scaleX = p.scaleX;
            scaleY = p.scaleY;
            sleepiness = p.sleepiness;
            eyeOpenness = p.eyeOpenness;
            eyeSize = p.eyeSize;
            lookX = p.lookX;
            lookY = p.lookY;
            mouth = p.mouth;
            mouthOpenness = p.mouthOpenness;
            mouthWidth = p.mouthWidth;
            thoughts = p.thoughts;
            thoughtCycle = p.thoughtCycle;
            soundWaves = p.soundWaves;
            soundLevel = p.soundLevel;
            soundCycle = p.soundCycle;
            snore = p.snore;
            snoreCycle = p.snoreCycle;
        }

        public Builder tilt(float degrees) { tilt = degrees; return this; }
        public Builder offset(float x, float y) { offsetX = x; offsetY = y; return this; }
        public Builder scale(float x, float y) { scaleX = x; scaleY = y; return this; }
        public Builder sleepiness(float amount) { sleepiness = amount; return this; }
        public Builder eyeOpenness(float amount) { eyeOpenness = amount; return this; }
        public Builder eyeSize(float factor) { eyeSize = factor; return this; }
        public Builder look(float x, float y) { lookX = x; lookY = y; return this; }
        public Builder mouth(MouthShape shape) { mouth = shape; return this; }
        public Builder mouthOpenness(float amount) { mouthOpenness = amount; return this; }
        public Builder mouthWidth(float factor) { mouthWidth = factor; return this; }
        public Builder thoughts(float visibility, float cycle) { thoughts = visibility; thoughtCycle = cycle; return this; }
        public Builder soundWaves(float visibility, float level, float cycle) { soundWaves = visibility; soundLevel = level; soundCycle = cycle; return this; }
        public Builder snore(float visibility, float cycle) { snore = visibility; snoreCycle = cycle; return this; }

        float tilt() { return tilt; }
        float offsetX() { return offsetX; }
        float offsetY() { return offsetY; }
        float scaleX() { return scaleX; }
        float scaleY() { return scaleY; }
        float eyeOpenness() { return eyeOpenness; }

        public Pose build() { return new Pose(this); }
    }
}
