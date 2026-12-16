// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.haeuschen.animation;

public final class NightRestTest {
    public static void main(String[] args) {
        startsWithoutDozing();
        sleepsAndPeeksInLongRests();
        dozesAtTheEdgesOfAnAct();
        dozesAfterAChangeAndHopsInTheMorning();
        System.out.println("NightRestTest passed");
    }

    static void startsWithoutDozing() {
        NightRest rest = new NightRest();
        rest.reset(true);
        assert rest.on() && rest.restPhase(0, 0, 60_000) == Phase.SLEEPING : "asleep at once when the show starts at night";
        assert !rest.update(true, 10) : "no change, no flip";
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
        assert rest.update(true, 1000) && rest.on();
        assert rest.restPhase(1000 + NightRest.DOZE_MS - 1, 0, 60_000) == Phase.DOZING : "dozes off";
        assert rest.restPhase(1000 + NightRest.DOZE_MS, 0, 60_000) == Phase.SLEEPING;
        assert rest.update(false, 9000) && !rest.on();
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
        rest.update(true, 20_000);
        rest.morningHop(night, 20_000 + NightRest.DOZE_MS + 200);
        assert night.build().offsetY() == 0 : "no hop at nightfall";
    }
}
