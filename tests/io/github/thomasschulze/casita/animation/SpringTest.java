// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

public final class SpringTest {
    public static void main(String[] args) {
        oneLongStepEndsWhereManyShortOnesDo();
        aCriticallyDampedSpringNeverSwingsPast();
        aLooserSpringSwingsPastOnce();
        stoppedItStartsFromRest();
        pushedItSwingsOutAndSettlesAtExactlyNothing();
        System.out.println("SpringTest passed");
    }

    static void oneLongStepEndsWhereManyShortOnesDo() {
        for (float damping : new float[] {1, 0.6f}) {
            Spring once = new Spring(20, damping), often = new Spring(20, damping);
            float far = 0, near = 0;
            for (int round = 0; round < 5; round++) {
                far = once.follow(far, 3, 0.096f);
                for (int i = 0; i < 6; i++) near = often.follow(near, 3, 0.016f);
                assert Math.abs(far - near) < 1e-5f && Math.abs(once.speed() - often.speed()) < 1e-3f : "damping " + damping + ": " + far + ", " + near;
            }
        }
    }

    static void aCriticallyDampedSpringNeverSwingsPast() {
        Spring spring = new Spring(20, 1);
        float value = 0;
        for (int i = 0; i < 200; i++) {
            float next = spring.follow(value, 1, 0.01f);
            assert next >= value && next <= 1 + 1e-6f : value + " to " + next;
            value = next;
        }
        assert Math.abs(value - 1) < 1e-4f : value;
    }

    /** With a damping of 0.6 it passes its target by exp(-0.6 pi / 0.8), 9.5 %, half a swing after it set off. */
    static void aLooserSpringSwingsPastOnce() {
        Spring spring = new Spring(40, 0.6f);
        float value = 0, most = 0, mostAt = 0;
        for (int i = 1; i <= 400; i++) {
            value = spring.follow(value, 1, 0.001f);
            if (value > most) { most = value; mostAt = i / 1000f; }
        }
        assert Math.abs(most - 1.0948f) < 0.002f && Math.abs(mostAt - Math.PI / 32) < 0.002 : most + " at " + mostAt;
        assert Math.abs(value - 1) < 1e-3f : "settled: " + value;
    }

    static void stoppedItStartsFromRest() {
        Spring moving = new Spring(20, 0.6f), fresh = new Spring(20, 0.6f);
        moving.follow(0, 5, 0.05f);
        assert moving.speed() > 0;
        moving.stop();
        assert moving.speed() == 0 && moving.follow(0, 1, 0.016f) == fresh.follow(0, 1, 0.016f);
    }

    /** It settles only once it is slow as well as close: passing 0 at speed it goes on. */
    static void pushedItSwingsOutAndSettlesAtExactlyNothing() {
        Spring spring = new Spring(40, 0.6f);
        spring.push(1);
        assert spring.settled(0, 0.0001f) == 0 && spring.speed() == 1 : "at 0, but on its way";
        float value = 0, most = 0;
        for (int i = 0; i < 40; i++) {
            value = spring.settled(spring.follow(value, 0, 0.016f), 0.0001f);
            most = Math.max(most, value);
        }
        assert most > 0.01f && value == 0 && spring.speed() == 0 : most + ", then " + value;
    }
}
