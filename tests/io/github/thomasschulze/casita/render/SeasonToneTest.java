// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.SunPosition;
import io.github.thomasschulze.casita.animation.TimeOfYear;

/** The open sky's tone in each season: it can be told from the others', and is as rich, and at night as dim, as the sky without one. */
public final class SeasonToneTest {
    private static final TimeOfYear[] SEASONS = WindTest.SEASONS;

    public static void main(String[] args) {
        eachSeasonHasATone();
        theToneGoesAsTheCloudsCloseTheSky();
        noColorJumpsFromHourToHour();
        theToneTurnsSmoothlyAsTheSunSinks();
        aHighNoonDeepensTheBlueInEverySeason();
        theNightStaysDimAndBlue();
        theGlowStaysRichAndNeverMuddy();
        aPassingLiesBetweenItsSeasons();
        System.out.println("SeasonToneTest passed");
    }

    private static SkyGradient sky(SunPosition sun, TimeOfYear year) { return SkyGradient.at(sun, 1, false, year); }

    private static int apart(SkyGradient a, SkyGradient b) {
        int most = 0;
        for (int i = 0; i <= 12; i++) most = Math.max(most, SkyGradientTest.apart(a.colorAt(i / 12f), b.colorAt(i / 12f)));
        return most;
    }

    /** The widest step of any channel between two skies. */
    private static int step(SkyGradient a, SkyGradient b) {
        int most = 0;
        for (int i = 0; i <= 12; i++) most = Math.max(most, SkyGradientTest.step(a.colorAt(i / 12f), b.colorAt(i / 12f)));
        return most;
    }

    static void eachSeasonHasATone() {
        for (SunPosition sun : new SunPosition[] {SunPosition.TYPICAL_DAY, SunPosition.setting(0), SunPosition.rising(0), SunPosition.TYPICAL_NIGHT}) {
            for (int a = 0; a < 4; a++) {
                int least = sun == SunPosition.TYPICAL_NIGHT ? 12 : 30;
                assert apart(sky(sun, SEASONS[a]), SkyGradient.at(sun, 1)) >= 8 : SEASONS[a] + " leans away at " + sun + ": " + apart(sky(sun, SEASONS[a]), SkyGradient.at(sun, 1));
                for (int b = 0; b < a; b++) {
                    int apart = apart(sky(sun, SEASONS[a]), sky(sun, SEASONS[b]));
                    assert apart >= least : SEASONS[a] + " and " + SEASONS[b] + " at " + sun + ": " + apart;
                }
            }
        }
        assert step(SkyGradient.at(SunPosition.TYPICAL_DAY, 1, false, TimeOfYear.NONE), SkyGradient.at(SunPosition.TYPICAL_DAY, 1)) == 0 : "none without a date";
    }

    static void theToneGoesAsTheCloudsCloseTheSky() {
        for (TimeOfYear year : SEASONS) {
            for (boolean stormy : new boolean[] {false, true}) {
                int last = 1000;
                for (float skyLight : new float[] {1, 0.7f, 0.35f, 0.2f}) {
                    int apart = apart(SkyGradient.at(SunPosition.TYPICAL_DAY, skyLight, stormy, year), SkyGradient.at(SunPosition.TYPICAL_DAY, skyLight, stormy, TimeOfYear.NONE));
                    assert apart < last : "less of it the less sky shows: " + apart + " at " + skyLight;
                    last = apart;
                }
                assert step(SkyGradient.at(SunPosition.TYPICAL_DAY, 0, stormy, year), SkyGradient.at(SunPosition.TYPICAL_DAY, 0, stormy, TimeOfYear.NONE)) == 0 : "none under a closed sky";
            }
        }
    }

    static void noColorJumpsFromHourToHour() {
        for (SunPosition sun : new SunPosition[] {SunPosition.TYPICAL_DAY, SunPosition.setting(0), SunPosition.TYPICAL_NIGHT}) {
            SkyGradient last = sky(sun, TimeOfYear.at(364 + 23 / 24.0));
            for (int hour = 0; hour < 365 * 24; hour++) {
                SkyGradient next = sky(sun, TimeOfYear.at(hour / 24.0));
                assert step(last, next) <= 2 : step(last, next) + " of 255 at hour " + hour + " of the year, " + sun;
                last = next;
            }
        }
    }

    static void theToneTurnsSmoothlyAsTheSunSinks() {
        for (TimeOfYear year : SEASONS) {
            for (float e = 60; e > -30; e -= 0.05f) {
                assert step(sky(SunPosition.setting(e), year), sky(SunPosition.setting(e - 0.05f), year)) <= 4 : "at " + e + " in " + year;
            }
        }
    }

    /**
     * From 30 to 50 degrees the upper half of the sky deepens as far as it does without a season, 37 of 255 in the red at the
     * top; below and above that it rests. The warm horizon keeps its hue rather than turn olive.
     */
    static void aHighNoonDeepensTheBlueInEverySeason() {
        SkyGradient bareDay = SkyGradient.at(SunPosition.setting(30), 1), bareNoon = SkyGradient.at(SunPosition.setting(50), 1);
        for (TimeOfYear year : WindTest.YEAR) {
            SkyGradient day = sky(SunPosition.setting(30), year), noon = sky(SunPosition.setting(50), year);
            int red = SkyGradientTest.red(day.top()) - SkyGradientTest.red(noon.top());
            assert Math.abs(red - 37) <= 2 : red + " of 255 less red at the top in " + year;
            for (int i = 0; i <= 6; i++) {
                int from = day.colorAt(i / 12f), to = noon.colorAt(i / 12f), bareFrom = bareDay.colorAt(i / 12f), bareTo = bareNoon.colorAt(i / 12f);
                for (int shift = 0; shift <= 16; shift += 8) {
                    int step = ((to >> shift) & 0xFF) - ((from >> shift) & 0xFF), bare = ((bareTo >> shift) & 0xFF) - ((bareFrom >> shift) & 0xFF);
                    assert Math.abs(step - bare) <= 2 : step + " rather than " + bare + " of 255, stop " + i + " in " + year;
                }
            }
            if (year != TimeOfYear.NONE) assert SkyGradientTest.apart(day.bottom(), noon.bottom()) <= 8 : "the horizon keeps its hue in " + year + ": " + Integer.toHexString(day.bottom()) + ", " + Integer.toHexString(noon.bottom());
            assert step(sky(SunPosition.setting(12), year), day) == 0 && step(noon, sky(SunPosition.setting(65), year)) == 0 : "one blue from 12 to 30 degrees, one from 50 on, in " + year;
        }
    }

    static void theNightStaysDimAndBlue() {
        for (TimeOfYear year : SEASONS) SkyGradientTest.assertDimHorizon(sky(SunPosition.TYPICAL_NIGHT, year), "in " + year);
        for (int hour = 0; hour < TimeOfYear.DAYS * 24; hour++) {
            SkyGradientTest.assertDimAndBlueInEveryWeather(TimeOfYear.at(hour / 24.0), hour / 24 + " days and " + hour % 24 + " hours into the year");
        }
    }

    static void theGlowStaysRichAndNeverMuddy() {
        for (TimeOfYear year : SEASONS) SkyGradientTest.assertNeverMuddy(year, 0.7f);
    }

    /** Half way through a passing the sky stands between its two seasons, not back at the sky without one. */
    static void aPassingLiesBetweenItsSeasons() {
        SkyGradient summer = sky(SunPosition.TYPICAL_DAY, WindTest.SUMMER), autumn = sky(SunPosition.TYPICAL_DAY, WindTest.AUTUMN), between = sky(SunPosition.TYPICAL_DAY, WindTest.EARLY_AUTUMN);
        for (int i = 0; i <= 12; i++) {
            for (int shift = 0; shift <= 16; shift += 8) {
                int from = (summer.colorAt(i / 12f) >> shift) & 0xFF, to = (autumn.colorAt(i / 12f) >> shift) & 0xFF, at = (between.colorAt(i / 12f) >> shift) & 0xFF;
                assert Math.abs(at - (from + to) / 2f) <= 2 : from + " " + at + " " + to + " at " + i;
            }
        }
    }
}
