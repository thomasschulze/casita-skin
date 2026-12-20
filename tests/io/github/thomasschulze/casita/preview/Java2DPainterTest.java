// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.preview;

import io.github.thomasschulze.casita.render.Outline;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.function.Consumer;

public final class Java2DPainterTest {
    private static final int SIZE = 200, MIDDLE = SIZE / 2;

    public static void main(String[] args) {
        aVerticalGradientPassesThroughItsStops();
        anOutlinePassesThroughItsStopsAlongItsLine();
        aGlowFallsOffSmoothlyToNothing();
        aGlowLiesOverWhatIsBehindIt();
        aBallIsLitFromWhereTheLightIs();
        aTranslucentBallLetsTheSkyThrough();
        whatIsDrawnNextIsUntouched();
        System.out.println("Java2DPainterTest passed");
    }

    /** A black square with what {@code drawing} draws on it. */
    static BufferedImage draw(Consumer<Java2DPainter> drawing) {
        BufferedImage image = new BufferedImage(SIZE, SIZE, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        drawing.accept(new Java2DPainter(g));
        g.dispose();
        return image;
    }

    static int red(BufferedImage image, int x, int y) { return image.getRGB(x, y) >> 16 & 0xFF; }

    static int green(BufferedImage image, int x, int y) { return image.getRGB(x, y) >> 8 & 0xFF; }

    static boolean near(int a, int b) { return Math.abs(a - b) <= 3; }

    static void aVerticalGradientPassesThroughItsStops() {
        BufferedImage sky = draw(p -> p.fillVerticalGradient(20, 0, SIZE, SIZE, new int[] {0xFF000000, 0xFFC80000, 0xFF640000}, new float[] {0, 0.25f, 1}));
        assert near(red(sky, 50, 1), 4) && near(red(sky, 50, 25), 100) : "rising from the top";
        assert near(red(sky, 50, 50), 200) : "the middle color a quarter of the way down: " + red(sky, 50, 50);
        assert near(red(sky, 50, 125), 150) && near(red(sky, 50, SIZE - 1), 100) : "and from there to the last";
        assert red(sky, 50, 50) == red(sky, SIZE - 1, 50) && red(sky, 10, 50) == 0 : "the same all across its box, nothing beside it";
    }

    /** From one point to the other through the stops, the same across the line and beyond either end that end's color. */
    static void anOutlinePassesThroughItsStopsAlongItsLine() {
        Outline square = Outline.roundedPolygon(new float[] {0, 0, SIZE, 0, SIZE, SIZE, 0, SIZE}, new float[] {0, 0, 0, 0});
        BufferedImage house = draw(p -> p.fillOutlineGradient(square, 180, 100, 20, 100, new int[] {0xFF000000, 0xFFC80000, 0xFF640000}, new float[] {0, 0.25f, 1}));
        assert near(red(house, 190, 50), 0) && near(red(house, 180, 150), 0) : "the first color from the first point on";
        assert near(red(house, 140, 20), 200) && near(red(house, 80, 120), 150) : "the second a quarter of the way, then on to the last: " + red(house, 80, 120);
        assert near(red(house, 20, 100), 100) && near(red(house, 5, 199), 100) : "the last from the second point on";
    }

    static void aGlowFallsOffSmoothlyToNothing() {
        BufferedImage glow = draw(p -> p.fillGlow(MIDDLE, MIDDLE, 80, 0xFFFFFFFF));
        assert near(red(glow, MIDDLE, MIDDLE), 255) && near(red(glow, MIDDLE + 40, MIDDLE), 128) : "full in the middle, half of it half way out";
        assert red(glow, MIDDLE + 81, MIDDLE) == 0 && red(glow, 5, 5) == 0 : "nothing beyond the rim";
        for (int x = MIDDLE + 1; x < SIZE; x++) {
            int step = red(glow, x - 1, MIDDLE) - red(glow, x, MIDDLE);
            assert step >= 0 && step <= 6 : "no edge anywhere, at " + x + ": " + step;
        }
        assert red(glow, MIDDLE + 78, MIDDLE) <= 1 : "fading into the rim";
        assert near(red(glow, MIDDLE, MIDDLE + 40), 128) && near(red(glow, MIDDLE - 40, MIDDLE), 128) : "alike all round";
    }

    static void aGlowLiesOverWhatIsBehindIt() {
        BufferedImage glow = draw(p -> {
            p.fillCircle(MIDDLE, MIDDLE, 90, 0xFF640000);
            p.fillGlow(MIDDLE, MIDDLE, 80, 0x80FFFFFF);
        });
        assert near(red(glow, MIDDLE, MIDDLE), 178) && near(green(glow, MIDDLE, MIDDLE), 128) : "half through in the middle: " + red(glow, MIDDLE, MIDDLE);
        assert near(red(glow, MIDDLE + 40, MIDDLE), 139) && near(red(glow, MIDDLE + 79, MIDDLE), 100) : "and nothing of it at the rim";
    }

    static void aBallIsLitFromWhereTheLightIs() {
        float slant = (float) Math.sqrt(0.5);
        for (float[] light : new float[][] {{1, 0}, {0, -1}, {-1, 0}, {slant, slant}}) {
            BufferedImage ball = draw(p -> p.fillBall(MIDDLE, MIDDLE, 60, light[0], light[1], 0xFFFFFFFF, 0xFF500000));
            int dx = Math.round(50 * light[0]), dy = Math.round(50 * light[1]);
            int lit = red(ball, MIDDLE + dx, MIDDLE + dy), middle = red(ball, MIDDLE, MIDDLE), shade = red(ball, MIDDLE - dx, MIDDLE - dy);
            assert lit > middle && middle > shade + 50 && shade >= 0x50 && shade < 0x70 : "lit toward " + light[0] + ", " + light[1] + ": " + lit + " " + middle + " " + shade;
            assert near(red(ball, MIDDLE + dy, MIDDLE - dx), red(ball, MIDDLE - dy, MIDDLE + dx)) : "alike on either side of the light";
            assert red(ball, MIDDLE + 62, MIDDLE) == 0 && red(ball, MIDDLE, MIDDLE - 62) == 0 : "a disc of its radius";
        }
        BufferedImage front = draw(p -> p.fillBall(MIDDLE, MIDDLE, 60, 0, 0, 0xFFFFFFFF, 0xFF500000));
        assert near(red(front, MIDDLE, MIDDLE), 255) && near(red(front, MIDDLE + 50, MIDDLE), red(front, MIDDLE, MIDDLE - 50)) : "lit from the front";
    }

    static void aTranslucentBallLetsTheSkyThrough() {
        BufferedImage ball = draw(p -> {
            p.fillVerticalGradient(0, 0, SIZE, SIZE, new int[] {0xFF00C800, 0xFF00C800}, new float[] {0, 1});
            p.fillBall(MIDDLE, MIDDLE, 60, 1, 0, 0xFFFF0000, 0x00FF0000);
        });
        assert green(ball, MIDDLE + 30, MIDDLE) < 5 && red(ball, MIDDLE + 30, MIDDLE) > 250 : "solid where it is lit";
        assert near(green(ball, MIDDLE - 58, MIDDLE), 200) && red(ball, MIDDLE - 58, MIDDLE) < 5 : "clear on its far side";
    }

    /** The shapes move and fade the canvas for themselves only. */
    static void whatIsDrawnNextIsUntouched() {
        BufferedImage image = draw(p -> {
            p.save();
            p.translate(10, 0);
            p.fillGlow(150, 150, 20, 0x20FFFFFF);
            p.fillBall(150, 150, 20, 0, 1, 0x20FFFFFF, 0x20FFFFFF);
            p.fillVerticalGradient(130, 130, 170, 170, new int[] {0x20FFFFFF, 0}, new float[] {0, 1});
            p.fillCircle(40, 50, 10, 0xFFFFFFFF);
            p.restore();
        });
        assert red(image, 50, 50) == 255 && red(image, 50, 42) == 255 && red(image, 50, 38) == 0 && red(image, 39, 50) == 0 : "a full white disc where it belongs";
    }
}
