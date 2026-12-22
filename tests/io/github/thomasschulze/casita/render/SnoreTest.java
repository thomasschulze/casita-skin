// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Easing;
import io.github.thomasschulze.casita.animation.Pose;

/** The z's of a sleeping house: plain z's of three strokes in its color, that pop up one after another and drift away. */
public final class SnoreTest {
    /** One snore, as the sleeping gesture plays it, in seconds. */
    private static final float SNORE_SECONDS = 3;

    public static void main(String[] args) {
        eachZIsOneShape();
        theyTakeTheHousesColorInItsLight();
        eachLetterPopsPastItsSizeAndGrowsAsItRises();
        nothingJumpsWhileItSnores();
        System.out.println("SnoreTest passed");
    }

    private static Pose asleep(float cycle) { return Pose.NEUTRAL.toBuilder().sleepiness(1).eyeOpenness(0).snore(1, cycle).build(); }

    /**
     * Three z's, each a top bar, a diagonal and a bottom bar, as the house's first z's were, but each one shape, so a
     * fading z shows no darker spots where its strokes meet.
     */
    static void eachZIsOneShape() {
        CasitaRendererTest.Recorder recorder = new CasitaRendererTest.Recorder();
        new CasitaRenderer().draw(recorder, asleep(0.4f), CasitaStyle.of(CasitaRendererTest.BODY), 0, 0, 10);
        assert CasitaRendererTest.inColor(recorder, "outline", CasitaStyle.SLEEPING_BODY_COLOR) == 1 + 3 : "the body and three letters: " + recorder.calls;
        assert recorder.count("line") == 0 : "no strokes laid over each other: " + recorder.calls;
    }

    /** They are drawn in the sleeping house's color as its light tints it, as the sound waves are. */
    static void theyTakeTheHousesColorInItsLight() {
        CasitaRendererTest.Recorder recorder = new CasitaRendererTest.Recorder();
        FigureFit fit = FigureFit.within(0, 0, 400, 400, FigureFit.FULL_SCREEN_PADDING);
        CasitaStyle style = CasitaStyle.of(0xFFE94F37).withSoftLight(true);
        HouseLight moon = LightTintTest.moonlight(HourLight.NIGHT_EXPOSURE);
        new CasitaRenderer().draw(recorder, asleep(0.4f), style, fit, moon);
        int tinted = PropLight.of(style, moon).lit(style.bodyColorAt(1));
        assert tinted != CasitaStyle.SLEEPING_BODY_COLOR && CasitaRendererTest.inColor(recorder, "outline", tinted) == 3 : "the grey in the moon's tint: " + recorder.calls;
    }

    /** A letter pops up a little past its size, settles, then grows slowly as it drifts away. */
    static void eachLetterPopsPastItsSizeAndGrowsAsItRises() {
        float popped = 0;
        for (float progress = 0; progress <= 0.2f; progress += 0.005f) popped = Math.max(popped, AccentRenderer.letterSize(progress));
        float settled = AccentRenderer.letterSize(0.3f), away = AccentRenderer.letterSize(0.95f);
        assert popped > 1.1f * settled : "pops past its size: " + popped + " against " + settled;
        assert AccentRenderer.letterSize(0) < 0.2f * settled : "from nothing";
        assert away > 1.3f * settled : "grows as it rises: " + away + " against " + settled;
    }

    /** Over two snores no letter jumps or flashes in or out, also as the cycle starts over. */
    static void nothingJumpsWhileItSnores() {
        CasitaRenderer renderer = new CasitaRenderer();
        CasitaStyle style = CasitaStyle.of(CasitaRendererTest.BODY);
        Marks.assertNothingJumps("the z's", (painter, seconds) -> renderer.draw(painter, asleep(Easing.fraction(seconds / SNORE_SECONDS)), style, 640, 400, 500),
                0, 2 * SNORE_SECONDS, 6, 1280, 800);
    }
}
