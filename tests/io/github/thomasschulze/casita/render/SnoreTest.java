// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Easing;
import io.github.thomasschulze.casita.animation.Pose;
import java.util.ArrayList;
import java.util.List;

/** The z's of a sleeping house: bold comic letters, white on black ink, that pop up one after another and drift away. */
public final class SnoreTest {
    /** One snore, as the sleeping gesture plays it, in seconds. */
    private static final float SNORE_SECONDS = 3;

    public static void main(String[] args) {
        theZsAreComicLetters();
        theyKeepTheirColorsInAnyLight();
        eachLetterPopsPastItsSizeAndGrowsAsItRises();
        nothingJumpsWhileItSnores();
        System.out.println("SnoreTest passed");
    }

    private static Pose asleep(float cycle) { return Pose.NEUTRAL.toBuilder().sleepiness(1).eyeOpenness(0).snore(1, cycle).build(); }

    private static String rgb(int argb) { return CasitaRendererTest.Recorder.hex(argb).substring(2); }

    /** The letters {@code recorder} drew: each fill in order, with its color as drawn. */
    private static List<String> letters(CasitaRendererTest.Recorder recorder) {
        List<String> letters = new ArrayList<>();
        for (String call : recorder.calls) {
            if (call.startsWith("outline ") && (call.endsWith(rgb(CasitaStyle.SNORE_INK)) || call.endsWith(rgb(CasitaStyle.SNORE_FILL)))) letters.add(call);
        }
        return letters;
    }

    /** Three z's, each a filled letter laid on a slightly larger one in ink, not lines. */
    static void theZsAreComicLetters() {
        CasitaRendererTest.Recorder recorder = new CasitaRendererTest.Recorder();
        new CasitaRenderer().draw(recorder, asleep(0.4f), CasitaStyle.of(CasitaRendererTest.BODY), 0, 0, 10);
        List<String> letters = letters(recorder);
        assert letters.size() == 6 : "three letters, ink and fill: " + recorder.calls;
        for (int i = 0; i < letters.size(); i += 2) {
            assert letters.get(i).endsWith(rgb(CasitaStyle.SNORE_INK)) && letters.get(i + 1).endsWith(rgb(CasitaStyle.SNORE_FILL)) : "the ink under the fill: " + letters;
        }
        assert recorder.count("line") == 0 : "no strokes: " + recorder.calls;
    }

    /** Like the music notes they are drawn, not painted: the same white and ink whatever the house's color and light. */
    static void theyKeepTheirColorsInAnyLight() {
        CasitaRendererTest.Recorder recorder = new CasitaRendererTest.Recorder();
        FigureFit fit = FigureFit.within(0, 0, 400, 400, FigureFit.FULL_SCREEN_PADDING);
        new CasitaRenderer().draw(recorder, asleep(0.4f), CasitaStyle.of(0xFFE94F37).withSoftLight(true), fit, LightTintTest.moonlight(HourLight.NIGHT_EXPOSURE));
        assert letters(recorder).size() == 6 : "white on ink by moonlight too: " + recorder.calls;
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
