// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

public final class MoonPhaseTest {
    public static void main(String[] args) {
        theLitFractionFollowsTheElongation();
        waxesUntilFullAndThenWanes();
        anyAngleWrapsIntoOneRound();
        refusesWhatIsNoAngle();
        theSouthSeesTheSamePhase();
        equalPhasesAreEqual();
        System.out.println("MoonPhaseTest passed");
    }

    static void theLitFractionFollowsTheElongation() {
        double[][] fractions = {{0, 0}, {60, 0.25}, {90, 0.5}, {120, 0.75}, {180, 1}, {240, 0.75}, {270, 0.5}, {300, 0.25}};
        for (double[] at : fractions) {
            assert Math.abs(MoonPhase.at(at[0]).litFraction() - at[1]) < 1e-9 : at[0] + " degrees: " + MoonPhase.at(at[0]).litFraction();
        }
    }

    static void waxesUntilFullAndThenWanes() {
        for (double waxing : new double[] {0, 1, 90, 179.9}) assert MoonPhase.at(waxing).isWaxing() : waxing;
        for (double waning : new double[] {180, 181, 270, 359.9}) assert !MoonPhase.at(waning).isWaxing() : waning;
    }

    /** Just short of a full round too, where a float would round up to 360 and a tiny negative angle ends there. */
    static void anyAngleWrapsIntoOneRound() {
        double[][] wrapped = {{360, 0}, {450, 90}, {-90, 270}, {-720, 0}, {-0.0, 0}, {1e9 * 360 + 45, 45}};
        for (double[] angle : wrapped) assert MoonPhase.at(angle[0]).elongation() == angle[1] : angle[0] + " degrees: " + MoonPhase.at(angle[0]);
        for (double edge : new double[] {359.99999, 359.9999999999999, Math.nextDown(360.0), -1e-14, -Double.MIN_VALUE, Math.nextUp(360.0)}) {
            double elongation = MoonPhase.at(edge).elongation();
            assert elongation >= 0 && elongation < 360 : edge + " degrees: " + elongation;
        }
    }

    static void refusesWhatIsNoAngle() {
        for (double bad : new double[] {Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY}) {
            try {
                MoonPhase.at(bad);
                assert false : bad;
            } catch (IllegalArgumentException expected) {
                // as it should
            }
        }
    }

    static void theSouthSeesTheSamePhase() {
        MoonPhase north = MoonPhase.at(50), south = north.fromSouth();
        assert !north.isFromSouth() && south.isFromSouth() : "from the north unless said otherwise";
        assert south.elongation() == 50 && south.litFraction() == north.litFraction() && south.isWaxing() : "as much lit, and waxing too";
        assert south.fromSouth().equals(south) : "not back to the north";
        assert south.atElongation(-60).equals(MoonPhase.at(300).fromSouth()) && north.atElongation(-60).equals(MoonPhase.at(300)) : "at any phase";
    }

    static void equalPhasesAreEqual() {
        MoonPhase phase = MoonPhase.at(50);
        assert phase.equals(MoonPhase.at(410)) && phase.hashCode() == MoonPhase.at(410).hashCode();
        assert !phase.equals(MoonPhase.at(50.1)) && !phase.equals(phase.fromSouth()) && !phase.equals(null);
        assert phase.fromSouth().equals(MoonPhase.at(50).fromSouth()) && phase.fromSouth().hashCode() == MoonPhase.at(50).fromSouth().hashCode();
    }
}
