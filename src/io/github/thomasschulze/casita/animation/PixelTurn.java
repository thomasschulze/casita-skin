// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/**
 * How the house turns into pixel Casita and back in an act: it ducks before each change and stretches through it, the
 * first the bigger one, and its eyes widen with the pixels, to a size that makes round pixel eyes. Immutable.
 */
final class PixelTurn {
    /** How long it takes to turn, either way. */
    static final long MORPH_MS = 600;
    /** How long before it turns into pixels, and before it turns smooth again, it ducks. */
    static final long DUCKS_BEFORE_MS = 250, DUCKS_BEFORE_SMOOTH_MS = 150;
    /** How much wider the eyes grow in the sprite. */
    static final float EYES_GROW = 0.2f;

    private final long pixelatesAt, smoothAt;

    /** Turns into pixels from {@code pixelatesAt} and smooth again from {@code smoothAt}, in milliseconds into the act. */
    PixelTurn(long pixelatesAt, long smoothAt) {
        this.pixelatesAt = pixelatesAt;
        this.smoothAt = smoothAt;
    }

    /** Shapes {@code pose} {@code ms} into the act. */
    void shape(long ms, Pose.Builder pose) {
        float pixelation = Math.min(Easing.clamp01((ms - pixelatesAt) / (float) MORPH_MS), 1 - Easing.clamp01((ms - smoothAt) / (float) MORPH_MS));
        pose.pixelation(pixelation);
        pose.eyeSize(pose.eyeSize() * (1 + EYES_GROW * pixelation));
        pose.squashOrStretch(-0.09f * Easing.bump((ms - pixelatesAt + DUCKS_BEFORE_MS) / 300f) + 0.11f * Easing.bump((ms - pixelatesAt) / 500f)
                - 0.06f * Easing.bump((ms - smoothAt + DUCKS_BEFORE_SMOOTH_MS) / 300f) + 0.06f * Easing.bump((ms - smoothAt) / 500f));
    }
}
