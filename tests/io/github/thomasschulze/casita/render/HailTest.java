// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import java.util.List;

/** Hail and sleet's wet flakes as they show on the screen: hail fast with a trail, wet flakes slower than rain and faster than snow. */
public final class HailTest {
    private static final int COLOR = 0xFFABCDEF;

    public static void main(String[] args) {
        hailIsFastGlassyBallsWithATrail();
        wetFlakesFallFasterThanSnowAndSlowerThanHail();
        nothingJumps();
        bothStayCheap();
        System.out.println("HailTest passed");
    }

    private static Marks hail(Layer layer, float seconds) {
        return Marks.of((painter, s) -> new Hail().draw(painter, 1280, 800, s, layer, COLOR), seconds, 1280, 800);
    }

    private static Marks wetFlakes(Layer layer, float seconds) {
        return Marks.of((painter, s) -> new WetFlakes().draw(painter, 1280, 800, s, Rainfall.THIN, layer, COLOR), seconds, 1280, 800);
    }

    static void hailIsFastGlassyBallsWithATrail() {
        for (Layer layer : Layer.values()) {
            List<Marks.Mark> marks = hail(layer, 5).all;
            for (int i = 0; i < marks.size(); i++) {
                if (!marks.get(i).kind.equals("ball")) continue;
                Marks.Mark ball = marks.get(i), trail = marks.get(i - 1);
                assert trail.kind.equals("shaded") && trail.y < ball.y && trail.alpha() < ball.alpha() : "a trail behind it: " + trail + " and " + ball;
            }
        }
        long front = balls(hail(Layer.IN_FRONT, 5)), behind = balls(hail(Layer.BEHIND_HOUSE, 5));
        assert front > 0 && 3 * front <= behind : "at most every fourth in front: " + front + " and " + behind;
    }

    private static long balls(Marks marks) { return marks.of("ball").size(); }

    /** How fast its balls fall, in screen heights a second. */
    private static double speed(Marks.Scene scene) {
        List<Marks.Mark> now = Marks.of(scene, 5, 1280, 800).of("ball"), next = Marks.of(scene, 5.01f, 1280, 800).of("ball");
        double down = 0;
        int count = 0;
        for (int i = 0; i < now.size(); i++) {
            double moved = next.get(i).y - now.get(i).y;
            if (moved > 0) {
                down += moved;
                count++;
            }
        }
        return down / count / 0.01 / 800;
    }

    static void wetFlakesFallFasterThanSnowAndSlowerThanHail() {
        double hail = speed((painter, s) -> new Hail().draw(painter, 1280, 800, s, Layer.BEHIND_HOUSE, COLOR));
        double wet = speed((painter, s) -> new WetFlakes().draw(painter, 1280, 800, s, Rainfall.THIN, Layer.BEHIND_HOUSE, COLOR));
        double snow = speed((painter, s) -> new Snow().draw(painter, 1280, 800, s, Layer.BEHIND_HOUSE, COLOR));
        assert hail > 2 * wet && wet > 3 * snow : "hail " + hail + ", wet flakes " + wet + ", snow " + snow + " screens a second";
    }

    static void nothingJumps() {
        for (Layer layer : Layer.values()) {
            Marks.assertNothingJumps("hail " + layer, (painter, s) -> new Hail().draw(painter, 1280, 800, s, layer, COLOR), 300, 3, 24, 1280, 800);
            Marks.assertNothingJumps("wet flakes " + layer, (painter, s) -> new WetFlakes().draw(painter, 1280, 800, s, Rainfall.THIN, layer, COLOR), 300, 6, 8, 1280, 800);
        }
    }

    static void bothStayCheap() {
        int hail = hail(Layer.BEHIND_HOUSE, 5).cost.calls + hail(Layer.IN_FRONT, 5).cost.calls;
        int sleet = wetFlakes(Layer.BEHIND_HOUSE, 5).cost.calls + wetFlakes(Layer.IN_FRONT, 5).cost.calls
                + RainTest.rain(Rainfall.THIN, Layer.BEHIND_HOUSE, 5, 1280, 800).cost.calls + RainTest.rain(Rainfall.THIN, Layer.IN_FRONT, 5, 1280, 800).cost.calls;
        assert hail <= 145 && sleet <= 160 : "hail in " + hail + " calls, sleet in " + sleet;
    }
}
