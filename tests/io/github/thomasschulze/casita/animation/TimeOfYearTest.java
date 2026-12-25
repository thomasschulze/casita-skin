// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

public final class TimeOfYearTest {
    /** Days after the start of 1 January in a common year, on which a season is there in full. */
    private static final int LATE_APRIL = 114, MID_JULY = 195, LATE_OCTOBER = 299, MID_JANUARY = 14;
    private static final double HOUR = 1 / 24.0;

    public static void main(String[] args) {
        eachSeasonIsThereInFullInItsTime();
        aSeasonComesOverFourWeeksFromItsDay();
        theSharesAlwaysAddUpToOne();
        nothingJumpsNotEvenAtNewYear();
        atMostTwoSeasonsMeet();
        theSouthIsHalfAYearOn();
        theSeasonAtAShareFollowsTheShares();
        withoutADateThereIsNoSeason();
        anyDayLiesWithinTheYear();
        equalTimesAreEqual();
        System.out.println("TimeOfYearTest passed");
    }

    private static void inFull(Season season, TimeOfYear year, Object when) {
        for (Season other : Season.values()) assert year.share(other) == (other == season ? 1 : 0) : when + ": " + year;
    }

    static void eachSeasonIsThereInFullInItsTime() {
        inFull(Season.SPRING, TimeOfYear.at(LATE_APRIL), "25 April");
        inFull(Season.SUMMER, TimeOfYear.at(MID_JULY), "15 July");
        inFull(Season.AUTUMN, TimeOfYear.at(LATE_OCTOBER), "27 October");
        inFull(Season.WINTER, TimeOfYear.at(MID_JANUARY), "15 January");
        inFull(Season.WINTER, TimeOfYear.at(357.75), "Christmas Eve");
    }

    /** The first and the last moment of every passing: 1 to 28 March, 18 May to 14 June, 7 September to 4 October, 17 November to 14 December. */
    static void aSeasonComesOverFourWeeksFromItsDay() {
        int[] starts = {59, 137, 249, 320};
        for (Season season : Season.values()) {
            int start = starts[season.ordinal()];
            Season before = Season.values()[(season.ordinal() + 3) % 4];
            inFull(before, TimeOfYear.at(start), "as " + season + " starts to come");
            assert Math.abs(TimeOfYear.at(start + 14).share(season) - 0.5f) < 1e-5f : "half there after two weeks: " + TimeOfYear.at(start + 14);
            assert TimeOfYear.at(start + 1).share(season) > 0 && TimeOfYear.at(start + 27).share(season) < 1 : "over all four weeks";
            inFull(season, TimeOfYear.at(start + 28), season + " four weeks on");
        }
    }

    static void theSharesAlwaysAddUpToOne() {
        for (double day = 0; day < 365; day += HOUR) {
            for (TimeOfYear year : new TimeOfYear[] {TimeOfYear.at(day), TimeOfYear.atInSouth(day)}) {
                float sum = 0;
                for (Season season : Season.values()) {
                    assert year.share(season) >= 0 && year.share(season) <= 1 : year;
                    sum += year.share(season);
                }
                assert Math.abs(sum - 1) < 1e-6f : year;
            }
        }
    }

    /** From hour to hour a share moves by less than a quarter of a percentage point, over midnights and the turn of the year too. */
    static void nothingJumpsNotEvenAtNewYear() {
        for (int hour = 0; hour < 365 * 24; hour++) {
            double day = hour * HOUR, next = (hour + 1) % (365 * 24) * HOUR;
            for (Season season : Season.values()) {
                assert Math.abs(TimeOfYear.at(next).share(season) - TimeOfYear.at(day).share(season)) < 0.0025f : "in the north on day " + day;
                assert Math.abs(TimeOfYear.atInSouth(next).share(season) - TimeOfYear.atInSouth(day).share(season)) < 0.0025f : "in the south on day " + day;
            }
        }
    }

    static void atMostTwoSeasonsMeet() {
        for (double day = 0; day < 365; day += 0.25) {
            int there = 0;
            for (Season season : Season.values()) if (TimeOfYear.at(day).share(season) > 0) there++;
            assert there == 1 || there == 2 : TimeOfYear.at(day);
        }
    }

    static void theSouthIsHalfAYearOn() {
        inFull(Season.AUTUMN, TimeOfYear.atInSouth(LATE_APRIL), "25 April in the south");
        inFull(Season.WINTER, TimeOfYear.atInSouth(MID_JULY), "15 July in the south");
        inFull(Season.SPRING, TimeOfYear.atInSouth(LATE_OCTOBER), "27 October in the south");
        inFull(Season.SUMMER, TimeOfYear.atInSouth(MID_JANUARY), "15 January in the south");
    }

    /** A number from 0 to 1 picks a season as often as that season has its share, which gives each leaf its kind. */
    static void theSeasonAtAShareFollowsTheShares() {
        TimeOfYear june = TimeOfYear.at(137 + 7);
        int springs = 0, tries = 10_000;
        for (int i = 0; i < tries; i++) {
            Season season = june.seasonAt(i / (float) tries);
            assert season == Season.SPRING || season == Season.SUMMER : season;
            if (season == Season.SPRING) springs++;
        }
        assert Math.abs(springs / (float) tries - june.share(Season.SPRING)) < 0.001f : springs;
        assert TimeOfYear.at(MID_JULY).seasonAt(0) == Season.SUMMER && TimeOfYear.at(MID_JULY).seasonAt(0.99999f) == Season.SUMMER;
    }

    static void withoutADateThereIsNoSeason() {
        for (Season season : Season.values()) assert TimeOfYear.NONE.share(season) == 0;
        assert TimeOfYear.NONE.seasonAt(0) == null;
    }

    static void anyDayLiesWithinTheYear() {
        assert TimeOfYear.at(365 + LATE_APRIL).equals(TimeOfYear.at(LATE_APRIL)) && TimeOfYear.at(LATE_APRIL - 365).equals(TimeOfYear.at(LATE_APRIL));
        for (double bad : new double[] {Double.NaN, Double.POSITIVE_INFINITY}) {
            try {
                TimeOfYear.at(bad);
                assert false : "refused: " + bad;
            } catch (IllegalArgumentException expected) {
                // as it should
            }
        }
    }

    /** Two moments of the same full season are equal, so what is kept by the time of year is kept through all of it. */
    static void equalTimesAreEqual() {
        assert TimeOfYear.at(MID_JULY).equals(TimeOfYear.at(MID_JULY + 1)) && TimeOfYear.at(MID_JULY).hashCode() == TimeOfYear.at(MID_JULY + 1).hashCode();
        assert !TimeOfYear.at(140).equals(TimeOfYear.at(141)) && !TimeOfYear.at(MID_JULY).equals(TimeOfYear.NONE) && !TimeOfYear.NONE.equals(null);
    }
}
