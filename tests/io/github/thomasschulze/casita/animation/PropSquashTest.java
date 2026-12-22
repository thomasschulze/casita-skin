// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/**
 * The props give a little where the house comes down on them, as the house itself does (ADR 0003): the board as it lands
 * on it, a shoe as its heel comes down.
 */
public final class PropSquashTest {
    public static void main(String[] args) {
        theBoardGivesWhereTheHouseLandsOnIt();
        theShoesGiveAsTheyStep();
        System.out.println("PropSquashTest passed");
    }

    /**
     * In each board trick the board gives twice, as the house hops onto it and as it lands its trick, and only then: a
     * little, on the floor, with the house standing on its lowered deck.
     */
    static void theBoardGivesWhereTheHouseLandsOnIt() {
        for (Act act : new Act[] {Act.KICKFLIP, Act.OLLIE}) {
            Choreography trick = act.choreography();
            float deepest = 0;
            int gives = 0;
            boolean giving = false;
            for (long ms = 0; ms <= trick.durationMillis(); ms += 10) {
                Pose.Builder builder = Pose.NEUTRAL.toBuilder();
                trick.shape(ms, builder);
                Pose pose = builder.build();
                Skateboard board = pose.skateboard();
                assert board.squash() <= 0 && board.squash() > -0.08f : act + " only gives, and a little, at " + ms + ": " + board.squash();
                boolean now = board.squash() < -0.005f;
                if (now) {
                    assert Math.abs(board.offsetY()) < 0.005f : act + " gives only on the floor, at " + ms + ": " + board.offsetY();
                    assert Math.abs(-pose.offsetY() - board.deckHeight()) < 0.005f
                            : act + "'s house stands on the lowered deck at " + ms + ": " + -pose.offsetY() + " on " + board.deckHeight();
                }
                if (now && !giving) gives++;
                giving = now;
                deepest = Math.min(deepest, board.squash());
            }
            assert gives == 2 : act + " gives as the house hops on and as it lands its trick: " + gives;
            assert deepest < -0.03f : act + " gives enough to see: " + deepest;
        }
    }

    /** Through the moonwalk a shoe gives a little each time its heel comes down, one shoe at a time. */
    static void theShoesGiveAsTheyStep() {
        Choreography walk = Act.MOONWALK.choreography();
        float deepest = 0;
        for (long ms = 0; ms <= walk.durationMillis(); ms += 10) {
            Pose.Builder builder = Pose.NEUTRAL.toBuilder();
            walk.shape(ms, builder);
            Legs legs = builder.build().legs();
            if (!legs.showing()) continue;
            for (Foot foot : new Foot[] {legs.left(), legs.right()}) {
                assert foot.squash() <= 0 && foot.squash() > -0.08f : "a shoe only gives, and a little, at " + ms + ": " + foot;
                deepest = Math.min(deepest, foot.squash());
            }
            assert legs.left().squash() > -0.005f || legs.right().squash() > -0.005f : "one shoe at a time, at " + ms;
        }
        assert deepest < -0.03f : "the shoes give enough to see: " + deepest;
    }
}
