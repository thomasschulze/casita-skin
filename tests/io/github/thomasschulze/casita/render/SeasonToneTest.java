// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.SunPosition;
import io.github.thomasschulze.casita.animation.TimeOfYear;

/** The open sky's tone in each season: it can be told from the others', and is as rich, and at night as dim, as the sky without one. */
public final class SeasonToneTest {
    private static final TimeOfYear[] SEASONS = {WindTest.SPRING, WindTest.SUMMER, WindTest.AUTUMN, WindTest.WINTER};

    public static void main(String[] args) {
        eachSeasonHasATone();
        theToneGoesAsTheCloudsCloseTheSky();
        noColorJumpsFromHourToHour();
        theToneTurnsSmoothlyAsTheSunSinks();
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
        for (int i = 0; i <= 12; i++) {
            int from = a.colorAt(i / 12f), to = b.colorAt(i / 12f);
            for (int shift = 0; shift <= 16; shift += 8) most = Math.max(most, Math.abs(((from >> shift) & 0xFF) - ((to >> shift) & 0xFF)));
        }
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
                    int apart = apart(SkyGradient.at(SunPosition.TYPICAL_DAY, skyLight, stormy, year), SkyGradient.at(SunPosition.TYPICAL_DAY, skyLight, stormy));
                    assert apart < last : "less of it the less sky shows: " + apart + " at " + skyLight;
                    last = apart;
                }
                assert step(SkyGradient.at(SunPosition.TYPICAL_DAY, 0, stormy, year), SkyGradient.at(SunPosition.TYPICAL_DAY, 0, stormy)) == 0 : "none under a closed sky";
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

    static void theNightStaysDimAndBlue() {
        for (TimeOfYear year : SEASONS) {
            SkyGradient night = sky(SunPosition.TYPICAL_NIGHT, year);
            float sum = 0;
            for (int i = 0; i <= 100; i++) {
                int argb = night.colorAt(i / 100f);
                sum += Colors.luminance(argb);
                assert SkyGradientTest.blue(argb) > SkyGradientTest.red(argb) + 8 && SkyGradientTest.blue(argb) > SkyGradientTest.green(argb) + 8 : "a blue night: " + Integer.toHexString(argb) + " " + i + " % down in " + year;
            }
            assert sum / 101 <= 0.12f : "dim enough to sleep by: " + sum / 101 + " in " + year;
            assert Colors.luminance(night.bottom()) <= 0.22f : "its horizon too: " + Colors.luminance(night.bottom()) + " in " + year;
        }
    }

    static void theGlowStaysRichAndNeverMuddy() {
        for (TimeOfYear year : SEASONS) {
            for (float e = -30; e <= 60; e += 0.5f) {
                for (SunPosition sun : new SunPosition[] {SunPosition.rising(e), SunPosition.setting(e)}) {
                    SkyGradient sky = sky(sun, year);
                    for (float share = 0; share <= 1; share += 0.02f) {
                        int argb = sky.colorAt(share);
                        assert SkyGradientTest.saturation(argb) >= 0.12f || Colors.luminance(argb) > 0.7f : "muddy at " + sun + ", " + share + " down: " + Integer.toHexString(argb) + " in " + year;
                    }
                }
            }
        }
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
