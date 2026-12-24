// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/** Rain as it shows on the screen: near and far, leaning with the gusts, and within its share of a frame's cost. */
public final class RainTest {
    private static final int COLOR = 0xFFABCDEF;
    private static final float WIDTH = 1280, HEIGHT = 800;
    private static final Set<Rainfall> KINDS = EnumSet.complementOf(EnumSet.of(Rainfall.NONE));

    public static void main(String[] args) {
        nearRainIsLargerAndLongerThanFarRain();
        aFewFallBeforeTheHouse();
        itLeansWithTheGustsAllTogether();
        nothingJumps();
        itStaysCheap();
        System.out.println("RainTest passed");
    }

    static Marks rain(Rainfall rainfall, Layer layer, float seconds, float width, float height) {
        return Marks.of((painter, s) -> new Rain().draw(painter, Screen.of(width, height), s, rainfall, layer, COLOR), seconds, width, height);
    }

    private static double averageTall(List<Marks.Mark> marks) { return marks.stream().mapToDouble(Marks.Mark::tall).average().orElse(0); }

    /** The single drops, without the veil of fine rain far off, the sheets and the heads of near drops. */
    private static List<Marks.Mark> drops(Marks marks) {
        List<Marks.Mark> drops = new ArrayList<>();
        Marks.Mark last = null;
        for (Marks.Mark mark : marks.all) {
            boolean head = last != null && Math.abs(last.bottom - mark.bottom) < 3 && Math.abs(last.x - mark.x) < 30 && mark.tall() < last.tall();
            if (mark.kind.equals("oval") && !head) drops.add(mark);
            last = mark;
        }
        return drops;
    }

    static void nearRainIsLargerAndLongerThanFarRain() {
        for (Rainfall rainfall : KINDS) {
            double near = averageTall(drops(rain(rainfall, Layer.IN_FRONT, 5, WIDTH, HEIGHT))), others = averageTall(drops(rain(rainfall, Layer.BEHIND_HOUSE, 5, WIDTH, HEIGHT)));
            assert near > 1.4 * others : rainfall + ": near drops are longer: " + near + " vs " + others;
        }
    }

    static void aFewFallBeforeTheHouse() {
        for (Rainfall rainfall : KINDS) {
            int front = drops(rain(rainfall, Layer.IN_FRONT, 5, WIDTH, HEIGHT)).size(), behind = drops(rain(rainfall, Layer.BEHIND_HOUSE, 5, WIDTH, HEIGHT)).size();
            assert front > 0 && 3 * front <= behind : rainfall + ": at most every fourth in front: " + front + " and " + behind;
        }
    }

    /** How far sideways each drop is as it falls, near or far, for every pixel down: the same for all, and it comes and goes. */
    static void itLeansWithTheGustsAllTogether() {
        double least = 9, most = 0;
        for (float seconds = 0; seconds < 60; seconds += 0.5f) {
            double lean = leanAt(Layer.IN_FRONT, seconds);
            assert Math.abs(lean - leanAt(Layer.BEHIND_HOUSE, seconds)) < 0.05 : "near and far lean alike after " + seconds;
            least = Math.min(least, lean);
            most = Math.max(most, lean);
        }
        assert least > 0 && most < 0.5 && most - least > 0.1 : "gusts lean it and let go: " + least + " to " + most;
    }

    /** The lean of the first drop on its way down from {@code from} on: so few fall near that at some moments none is in the middle of the screen. */
    private static double leanAt(Layer layer, float from) {
        for (float seconds = from; seconds < from + 0.5f; seconds += 0.05f) {
            List<Marks.Mark> now = drops(rain(Rainfall.LIGHT, layer, seconds, WIDTH, HEIGHT)), next = drops(rain(Rainfall.LIGHT, layer, seconds + 0.01f, WIDTH, HEIGHT));
            for (int i = 0; i < now.size(); i++) {
                Marks.Mark a = now.get(i), b = next.get(i);
                if (a.y > 100 && b.y > a.y && a.x > 200 && a.x < 1000) return (a.x - b.x) / (b.y - a.y);
            }
        }
        throw new AssertionError("no drop on its way down");
    }

    static void nothingJumps() {
        for (Rainfall rainfall : KINDS) {
            for (Layer layer : Layer.values()) {
                for (float[] screen : new float[][] {{1280, 800}, {800, 1280}, {480, 480}}) {
                    float width = screen[0], height = screen[1];
                    Rain rain = new Rain();
                    Marks.assertNothingJumps(rainfall + " rain " + layer, (painter, s) -> rain.draw(painter, Screen.of(width, height), s, rainfall, layer, COLOR),
                            500, 4, 0.03f * height, width, height);
                }
            }
        }
    }

    static void itStaysCheap() {
        for (Rainfall rainfall : KINDS) {
            Marks front = rain(rainfall, Layer.IN_FRONT, 5, WIDTH, HEIGHT), behind = rain(rainfall, Layer.BEHIND_HOUSE, 5, WIDTH, HEIGHT);
            int calls = front.cost.calls + behind.cost.calls;
            double cover = front.cost.cover() + behind.cost.cover();
            assert calls <= 140 && cover < 1 : rainfall + ": " + calls + " calls, " + cover + " screens";
        }
    }
}
