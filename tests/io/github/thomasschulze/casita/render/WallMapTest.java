// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import java.util.Random;

public final class WallMapTest {
    public static void main(String[] args) {
        carriesPointsAsTheMatrixSays();
        System.out.println("WallMapTest passed");
    }

    /** Whatever the map, mirrored ones included, the painter's turn, scale and turn carry each point where the matrix does. */
    static void carriesPointsAsTheMatrixSays() {
        Random random = new Random(1);
        WallMap map = new WallMap();
        float[][] matrices = {{1, 0, 0, 1}, {0.9f, 0.1f, 0, 0.98f}, {-1, 0, 0, 1}, {0, 1, -1, 0}, {0.3f, -0.2f, 0.5f, 0.01f}};
        for (int i = 0; i < 200; i++) {
            float[] abcd = i < matrices.length ? matrices[i] : new float[] {gauss(random), gauss(random), gauss(random), gauss(random)};
            float tx = gauss(random), ty = gauss(random);
            map.set(abcd[0], abcd[1], abcd[2], abcd[3], tx, ty);
            CasitaRendererTest.TurnedExtent painter = new CasitaRendererTest.TurnedExtent();
            map.enter(painter);
            for (float[] p : new float[][] {{0, 0}, {1, 0}, {0, 1}, {0.3f, -0.7f}}) {
                float[] at = painter.map(p[0], p[1]);
                float x = abcd[0] * p[0] + abcd[2] * p[1] + tx, y = abcd[1] * p[0] + abcd[3] * p[1] + ty;
                assert Math.abs(at[0] - x) < 1e-4f && Math.abs(at[1] - y) < 1e-4f
                        : "matrix " + java.util.Arrays.toString(abcd) + " at " + p[0] + ", " + p[1] + ": " + at[0] + ", " + at[1] + " not " + x + ", " + y;
            }
        }
    }

    private static float gauss(Random random) { return (float) random.nextGaussian(); }
}
