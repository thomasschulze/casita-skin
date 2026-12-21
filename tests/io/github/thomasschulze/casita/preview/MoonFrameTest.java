// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.preview;

import io.github.thomasschulze.casita.animation.MoonPhase;
import io.github.thomasschulze.casita.animation.Pose;
import io.github.thomasschulze.casita.animation.ShowFrame;
import io.github.thomasschulze.casita.animation.SunPosition;
import io.github.thomasschulze.casita.animation.Weather;
import io.github.thomasschulze.casita.render.CasitaStyle;
import io.github.thomasschulze.casita.render.ShowScene;

/** The moon on rendered frames: where its lit side changes over, at new and at full moon, neither its light nor its colors jump. */
public final class MoonFrameTest {
    private static final int WIDTH = 1280, HEIGHT = 800;
    /** The box around the moon, whose radius is 52 px. */
    private static final int SIZE = 120, LEFT = WIDTH - RenderPreview.MOON_INSET - SIZE / 2, TOP = RenderPreview.MOON_INSET - SIZE / 2;
    /** Steps of the moon's shape to either side of new and full moon, a quarter of a degree each. */
    private static final int STEPS = 8;

    public static void main(String[] args) {
        theBoxHoldsTheMoon();
        // Next to full moon nothing moves but a sliver of shadow at the limb; at new moon the crescent turns by half a pixel a step.
        nothingJumpsAround(180, 0.35, 12);
        nothingJumpsAround(0, 1.5, 255);
        System.out.println("MoonFrameTest passed");
    }

    /** A full moon reaches from side to side of the box but not out of it, so what follows looks at the moon and not at the sky. */
    static void theBoxHoldsTheMoon() {
        int[] box = moon(new ShowScene(), MoonPhase.at(180), Weather.CLEAR_NIGHT);
        for (int along : new int[] {12, SIZE / 2, SIZE - 13}) assert isLight(box[SIZE / 2 * SIZE + along]) && isLight(box[along * SIZE + SIZE / 2]) : "the moon at " + along;
        for (int along : new int[] {4, SIZE - 5}) assert !isLight(box[SIZE / 2 * SIZE + along]) && !isLight(box[along * SIZE + SIZE / 2]) : "the sky at " + along;
    }

    private static boolean isLight(int rgb) { return (rgb >> 16 & 0xFF) > 128; }

    /** From step to step the box changes by at most {@code mostMean} levels of a channel on average, and no pixel by more than {@code mostAnywhere}. */
    static void nothingJumpsAround(double degrees, double mostMean, int mostAnywhere) {
        ShowScene scene = new ShowScene();
        for (Weather weather : new Weather[] {Weather.CLEAR_NIGHT, Weather.FOG}) {
            for (boolean south : new boolean[] {false, true}) {
                int[] last = null;
                for (int step = -STEPS; step <= STEPS; step++) {
                    MoonPhase phase = MoonPhase.at(degrees + step / 4.0);
                    if (south) phase = phase.fromSouth();
                    int[] now = moon(scene, phase, weather);
                    if (last != null) {
                        long sum = 0;
                        int most = 0;
                        for (int i = 0; i < now.length; i++) {
                            for (int shift = 0; shift <= 16; shift += 8) {
                                int change = Math.abs((now[i] >> shift & 0xFF) - (last[i] >> shift & 0xFF));
                                sum += change;
                                most = Math.max(most, change);
                            }
                        }
                        double mean = sum / (3.0 * now.length);
                        assert mean <= mostMean && most <= mostAnywhere : "at " + phase + " in " + weather + " the moon changes by " + mean + " on average and " + most + " at most";
                    }
                    last = now;
                }
            }
        }
    }

    private static int[] moon(ShowScene scene, MoonPhase phase, Weather weather) {
        ShowFrame frame = new ShowFrame.Builder().pose(Pose.NEUTRAL).weather(weather).sun(SunPosition.TYPICAL_NIGHT).moon(phase).build();
        return Java2DPainterTest.draw(painter -> {
            painter.translate(-LEFT, -TOP);
            scene.draw(painter, frame, CasitaStyle.of(CasitaStyle.DEFAULT_BODY_COLOR), WIDTH, HEIGHT);
        }).getRGB(0, 0, SIZE, SIZE, null, 0, SIZE);
    }
}
