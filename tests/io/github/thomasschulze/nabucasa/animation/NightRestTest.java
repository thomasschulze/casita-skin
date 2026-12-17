// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.nabucasa.animation;

public final class NightRestTest {
    public static void main(String[] args) {
        startsWithoutDozing();
        sleepsAndPeeksInLongRests();
        dozesAtTheEdgesOfAnAct();
        dozesAfterAChangeAndHopsInTheMorning();
        countsAChangeFromTheEndOfAnAct();
        dropsAChangeUndoneDuringAnAct();
        System.out.println("NightRestTest passed");
    }

    static void startsWithoutDozing() {
        NightRest rest = new NightRest();
        rest.reset(true);
        assert rest.on() && rest.restPhase(0, 0, 60_000) == Phase.SLEEPING : "asleep at once when the show starts at night";
        assert !rest.update(true, 10, 10) : "no change, no flip";
        rest.reset(false);
        assert rest.restPhase(0, 0, 15_000) == Phase.IDLE;
        Pose.Builder pose = Pose.NEUTRAL.toBuilder();
        rest.morningHop(pose, 500);
        assert pose.build().offsetY() == 0 : "no hop without a morning";
    }

    static void sleepsAndPeeksInLongRests() {
        NightRest rest = new NightRest();
        rest.reset(true);
        long length = 60_000, peekAt = length / 2;
        assert rest.restPhase(0, peekAt - 1, length) == Phase.SLEEPING;
        assert rest.restPhase(0, peekAt, length) == Phase.DOZING && rest.restPhase(0, peekAt + NightRest.PEEK_MS - 1, length) == Phase.DOZING;
        assert rest.restPhase(0, peekAt + NightRest.PEEK_MS, length) == Phase.SLEEPING;
        assert rest.restPhase(0, 10_000, NightRest.PEEK_IN_RESTS_FROM_MS - 1) == Phase.SLEEPING : "short rests have no peek";
    }

    static void dozesAtTheEdgesOfAnAct() {
        NightRest rest = new NightRest();
        rest.reset(true);
        assert rest.actPhase(Phase.IDLE, 0, 4000) == Phase.DOZING && rest.actPhase(Phase.IDLE, NightRest.DOZE_MS - 1, 4000) == Phase.DOZING;
        assert rest.actPhase(Phase.IDLE, NightRest.DOZE_MS, 4000) == Phase.IDLE;
        assert rest.actPhase(Phase.IDLE, 4000 - NightRest.DOZE_MS + 1, 4000) == Phase.DOZING : "and dozes off at its end";
        rest.reset(false);
        assert rest.actPhase(Phase.THINKING, 0, 4000) == Phase.THINKING : "by day the act decides";
    }

    static void dozesAfterAChangeAndHopsInTheMorning() {
        NightRest rest = new NightRest();
        rest.reset(false);
        assert rest.update(true, 1000, 1000) && rest.on();
        assert rest.restPhase(1000 + NightRest.DOZE_MS - 1, 0, 60_000) == Phase.DOZING : "dozes off";
        assert rest.restPhase(1000 + NightRest.DOZE_MS, 0, 60_000) == Phase.SLEEPING;
        assert rest.update(false, 9000, 9000) && !rest.on();
        assert rest.restPhase(9000, 0, 15_000) == Phase.DOZING && rest.restPhase(9000 + NightRest.DOZE_MS, 0, 15_000) == Phase.IDLE;
        float highest = 0;
        for (long ms = 9000; ms < 9000 + NightRest.DOZE_MS + Hop.DURATION_MS; ms += 10) {
            Pose.Builder pose = Pose.NEUTRAL.toBuilder();
            rest.morningHop(pose, ms);
            Pose shaped = pose.build();
            if (ms < 9000 + NightRest.DOZE_MS) assert shaped.offsetY() == 0 : "dozing first";
            highest = Math.min(highest, shaped.offsetY());
        }
        assert highest < -0.1f : "then the hop: " + highest;
        Pose.Builder night = Pose.NEUTRAL.toBuilder();
        rest.update(true, 20_000, 20_000);
        rest.morningHop(night, 20_000 + NightRest.DOZE_MS + 200);
        assert night.build().offsetY() == 0 : "no hop at nightfall";
    }

    static void countsAChangeFromTheEndOfAnAct() {
        NightRest rest = new NightRest();
        rest.reset(true);
        assert rest.update(false, 3000, 5000) && !rest.on() : "off at once, counted from 5000, where the act ends";
        assert rest.actPhase(Phase.IDLE, 2000, 4000) == Phase.IDLE : "the act plays on awake";
        assert rest.restPhase(5000, 0, 15_000) == Phase.DOZING && rest.restPhase(5000 + NightRest.DOZE_MS, 0, 15_000) == Phase.IDLE;
        Pose.Builder pose = Pose.NEUTRAL.toBuilder();
        rest.morningHop(pose, 5000 + NightRest.DOZE_MS + Hop.DURATION_MS / 2);
        assert pose.build().offsetY() < 0 : "the hop comes after the act";
    }

    static void dropsAChangeUndoneDuringAnAct() {
        NightRest rest = new NightRest();
        rest.reset(false);
        assert rest.update(true, 2000, 5000) && rest.on() : "on during an act that ends at 5000";
        assert rest.update(false, 3000, 5000) && !rest.on() : "and off again before it ends";
        assert rest.restPhase(5000, 0, 15_000) == Phase.IDLE : "no doze after the act";
        for (long ms = 5000; ms < 5000 + NightRest.DOZE_MS + Hop.DURATION_MS; ms += 10) {
            Pose.Builder pose = Pose.NEUTRAL.toBuilder();
            rest.morningHop(pose, ms);
            assert pose.build().offsetY() == 0 : "and no hop: " + ms;
        }

        // A change that took effect before stays in force: undoing a later, pending one brings its doze back.
        NightRest evening = new NightRest();
        evening.reset(false);
        evening.update(true, 1000, 1000);
        evening.update(false, 1500, 4000);
        evening.update(true, 1600, 4000);
        assert evening.on() && evening.restPhase(1700, 0, 60_000) == Phase.DOZING : "still dozing off from 1000";
        assert evening.restPhase(1000 + NightRest.DOZE_MS, 0, 60_000) == Phase.SLEEPING;
        assert evening.update(false, 4000, 4000) : "a change whose doze has begun is no longer pending";
        assert evening.restPhase(4000, 0, 15_000) == Phase.DOZING : "so the morning comes";
    }
}
