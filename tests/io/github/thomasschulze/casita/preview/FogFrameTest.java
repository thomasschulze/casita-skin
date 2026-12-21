// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.preview;

import io.github.thomasschulze.casita.animation.Pose;
import io.github.thomasschulze.casita.animation.ShowFrame;
import io.github.thomasschulze.casita.animation.SunPosition;
import io.github.thomasschulze.casita.animation.Weather;
import io.github.thomasschulze.casita.render.CasitaStyle;
import io.github.thomasschulze.casita.render.FigureFit;
import io.github.thomasschulze.casita.render.ShowScene;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;

/** The house in fog, on rendered frames: it stands in the fog, with no pale strip lying across its feet. */
public final class FogFrameTest {
    private static final int[][] SCREENS = {{1280, 800}, {800, 1280}};
    private static final SunPosition[] SUNS = {SunPosition.TYPICAL_DAY, SunPosition.setting(1), SunPosition.TYPICAL_NIGHT};
    /** How far, as a share of the house's width, the bottom of its body is looked at, and the most its color may change there. */
    private static final float FEET = 0.12f;
    private static final int MOST_CHANGE = 16;

    public static void main(String[] args) {
        theBodyKeepsItsColorDownToTheFloor();
        System.out.println("FogFrameTest passed");
    }

    static void theBodyKeepsItsColorDownToTheFloor() {
        ShowScene scene = new ShowScene();
        CasitaStyle style = CasitaStyle.of(CasitaStyle.DEFAULT_BODY_COLOR).withSoftLight(true);
        for (int[] screen : SCREENS) {
            FigureFit house = FigureFit.within(0, 0, screen[0], screen[1], FigureFit.FULL_SCREEN_PADDING);
            float size = house.houseWidth(), floor = house.centerY() + Pose.MIDDLE_ABOVE_FLOOR * house.houseWidth();
            BufferedImage image = new BufferedImage(screen[0], screen[1], BufferedImage.TYPE_INT_RGB);
            Graphics2D g = image.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            for (SunPosition sun : SUNS) {
                scene.draw(new Java2DPainter(g), new ShowFrame.Builder().pose(Pose.NEUTRAL).weather(Weather.FOG).sun(sun).seconds(20).build(), style, screen[0], screen[1]);
                for (float across = -0.4f; across <= 0.4f; across += 0.1f) {
                    int x = Math.round(house.centerX() + across * size);
                    int above = image.getRGB(x, Math.round(floor - (FEET + 0.02f) * size));
                    for (int y = Math.round(floor - FEET * size); y < floor - 3; y++) {
                        int change = distance(above, image.getRGB(x, y));
                        assert change <= MOST_CHANGE : "a strip across the feet on " + screen[0] + "x" + screen[1] + " with the sun at " + sun.elevation()
                                + ": " + change + " at " + x + ", " + y;
                    }
                }
            }
            g.dispose();
        }
    }

    /** The largest difference in one channel. */
    private static int distance(int a, int b) {
        int most = 0;
        for (int shift = 0; shift <= 16; shift += 8) most = Math.max(most, Math.abs((a >> shift & 0xFF) - (b >> shift & 0xFF)));
        return most;
    }
}
