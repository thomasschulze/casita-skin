// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Season;
import io.github.thomasschulze.casita.animation.SunPosition;
import io.github.thomasschulze.casita.animation.TimeOfYear;
import java.util.Arrays;
import java.util.List;

/** The wind's ribbons and leaves as they show on the screen: they come and go in clusters, blow to the right and stay off the face. */
public final class WindTest {
    private static final int COLOR = 0xFFABCDEF;
    /** Days on which each season is there in full, one in the middle of a passing, and no date at all. */
    static final TimeOfYear SPRING = TimeOfYear.at(114), SUMMER = TimeOfYear.at(199), AUTUMN = TimeOfYear.at(299), WINTER = TimeOfYear.at(19), EARLY_AUTUMN = TimeOfYear.at(263);
    /** By season. */
    static final TimeOfYear[] SEASONS = {SPRING, SUMMER, AUTUMN, WINTER};
    static final TimeOfYear[] YEAR = {SPRING, SUMMER, AUTUMN, WINTER, EARLY_AUTUMN, TimeOfYear.NONE};

    public static void main(String[] args) {
        ribbonsGrowInAndShrinkAway();
        gustsComeInClustersWithRests();
        leavesTumbleAcrossToTheRight();
        leavesInFrontPassBelowTheFace();
        leavesAreDimmerAtNight();
        eachSeasonLetsItsOwnFly();
        eachSeasonKeepsItsColorsAtNight();
        leavesStandOutFromTheNightSky();
        moreFlyInAutumnAndFewInWinter();
        aPassingMixesBothSeasons();
        nothingJumpsInAnySeason();
        nothingJumps();
        itStaysCheap();
        System.out.println("WindTest passed");
    }

    private static Marks ribbons(float seconds, float width, float height) {
        return Marks.of((painter, s) -> new WindRibbons().draw(painter, Screen.of(width, height), s, COLOR), seconds, width, height);
    }

    private static Marks leaves(Layer layer, float seconds, float width, float height, int light) {
        return leaves(layer, seconds, width, height, light, TimeOfYear.NONE);
    }

    private static Marks leaves(Layer layer, float seconds, float width, float height, int light, TimeOfYear year) {
        return Marks.of((painter, s) -> new Leaves().draw(painter, Screen.of(width, height), s, layer, light, year), seconds, width, height);
    }

    /** A ribbon is never cut on or off: from nothing it grows long, then shrinks to nothing. */
    static void ribbonsGrowInAndShrinkAway() {
        WindRibbons ribbons = new WindRibbons();
        float before = 0, longest = 0;
        for (float seconds = 0; seconds < 40; seconds += 0.02f) {
            float wide = 0;
            for (Marks.Mark mark : Marks.of((painter, s) -> ribbons.draw(painter, Screen.of(1280, 800), s, COLOR), seconds, 1280, 800).all) wide += mark.wide() * mark.alpha();
            assert Math.abs(wide - before) < 90 || seconds == 0 : "grows and shrinks smoothly, after " + seconds + " s from " + before + " to " + wide;
            before = wide;
            longest = Math.max(longest, wide);
        }
        assert longest > 400 : "long flowing ribbons: " + longest;
    }

    static void gustsComeInClustersWithRests() {
        int still = 0, blowing = 0;
        for (float seconds = 0; seconds < 120; seconds += 0.25f) {
            if (ribbons(seconds, 1280, 800).visible().isEmpty()) still++; else blowing++;
        }
        assert still > 10 && blowing > 2 * still : "mostly blowing, with rests: " + blowing + " and " + still;
    }

    static void leavesTumbleAcrossToTheRight() {
        for (Layer layer : Layer.values()) {
            Marks now = leaves(layer, 20, 1280, 800, 0xFFFFFFFF), next = leaves(layer, 22, 1280, 800, 0xFFFFFFFF);
            assert !now.all.isEmpty() : "leaves " + layer;
            int right = 0;
            for (int i = 0; i < now.all.size(); i++) {
                float moved = next.all.get(i).x - now.all.get(i).x;
                // One that left on the right comes in again on the left.
                if (moved > 0 || moved < -1000) right++;
            }
            assert right == now.all.size() : "they blow to the right: " + right + " of " + now.all.size();
        }
    }

    static void leavesInFrontPassBelowTheFace() {
        for (float[] screen : SnowTest.SCREENS) {
            FigureFit house = ShowLayout.of(screen[0], screen[1]).houseAt(0);
            float chin = house.centerY() + (CasitaGeometry.MOUTH_Y + 0.1f) * house.houseWidth();
            for (TimeOfYear year : YEAR) {
                for (float seconds = 0; seconds < 200; seconds += 0.4f) {
                    for (Marks.Mark leaf : leaves(Layer.IN_FRONT, seconds, screen[0], screen[1], 0xFFFFFFFF, year).visible()) {
                        assert leaf.top > chin : leaf + " over the face after " + seconds + " s on " + screen[0] + "x" + screen[1] + " in " + year;
                    }
                }
            }
        }
    }

    static void leavesAreDimmerAtNight() {
        List<Marks.Mark> day = leaves(Layer.BEHIND_HOUSE, 20, 1280, 800, WeatherTint.DAY.leafLight).of("shaded"), night = leaves(Layer.BEHIND_HOUSE, 20, 1280, 800, WeatherTint.NIGHT.leafLight).of("shaded");
        for (int i = 0; i < day.size(); i++) {
            assert Colors.luminance(night.get(i).argb) < 0.75f * Colors.luminance(day.get(i).argb) : "by day " + day.get(i) + ", at night " + night.get(i);
        }
    }

    /** Petals and young leaves in spring, green leaves and dandelion seeds in summer, colored leaves in autumn, dry ones in winter. */
    static void eachSeasonLetsItsOwnFly() {
        int[] petals = new int[4], seeds = new int[4], maples = new int[4], dry = new int[4];
        for (int s = 0; s < 4; s++) {
            for (int n = 0; n < 1000; n++) {
                SeasonLeaf leaf = SeasonLeaf.of(SEASONS[s], n);
                if (leaf.outline == SeasonLeaf.PETAL) petals[s]++;
                if (leaf.outline == SeasonLeaf.SEED) seeds[s]++;
                if (leaf.outline == SeasonLeaf.MAPLE) maples[s]++;
                if (leaf.outline == SeasonLeaf.DRY) dry[s]++;
                if (leaf.outline == SeasonLeaf.LEAF) {
                    float hue = SkyGradientTest.hue(leaf.lit);
                    assert s != Season.WINTER.ordinal() : "no leaf of summer in winter";
                    assert s == Season.AUTUMN.ordinal() ? hue < 45 : hue > 70 && hue < 140 : "green until autumn, then gold and rust: " + Integer.toHexString(leaf.lit) + " in " + SEASONS[s];
                }
            }
        }
        assert petals[0] > 700 && petals[0] < 800 && petals[1] + petals[2] + petals[3] == 0 : "mostly petals in spring alone: " + Arrays.toString(petals);
        assert seeds[1] > 200 && seeds[1] < 300 && seeds[0] + seeds[2] + seeds[3] == 0 : "some dandelion seeds in summer alone: " + Arrays.toString(seeds);
        assert maples[2] > 500 && maples[2] < 700 && maples[0] + maples[1] + maples[3] == 0 : "mostly maple leaves in autumn alone: " + Arrays.toString(maples);
        assert dry[3] == 1000 && dry[0] + dry[1] + dry[2] == 0 : "only dry leaves in winter alone: " + Arrays.toString(dry);
    }

    /** Lit by the night, each keeps the hue and the richness it has by day, so the seasons can still be told apart by them. */
    static void eachSeasonKeepsItsColorsAtNight() {
        for (Season season : Season.values()) {
            for (int n = 0; n < 200; n++) {
                SeasonLeaf leaf = SeasonLeaf.of(season, n);
                for (int day : new int[] {leaf.lit, leaf.shade}) {
                    int night = Colors.multiply(day, WeatherTint.NIGHT.leafLight);
                    String which = Integer.toHexString(day) + " by day, " + Integer.toHexString(night) + " at night in " + season;
                    float richness = SkyGradientTest.saturation(day);
                    assert Math.abs(SkyGradientTest.saturation(night) - richness) < 0.05f : "as rich: " + which;
                    // Nearly white has no hue to keep.
                    if (richness <= 0.15f) continue;
                    float turned = Math.abs(SkyGradientTest.hue(night) - SkyGradientTest.hue(day));
                    assert Math.min(turned, 360 - turned) < 6 : "of the same hue: " + which;
                }
            }
        }
    }

    /** In any calm or windy sky of its season, wherever it flies, what the wind carries is far from the color behind it. */
    static void leavesStandOutFromTheNightSky() {
        for (Season season : Season.values()) {
            for (float skyLight : new float[] {1, 0.8f, 0.35f}) {
                SkyGradient sky = SkyGradient.at(SunPosition.TYPICAL_NIGHT, skyLight, false, SEASONS[season.ordinal()]);
                for (int n = 0; n < 200; n++) {
                    SeasonLeaf leaf = SeasonLeaf.of(season, n);
                    int middle = Colors.multiply(Colors.mix(leaf.lit, leaf.shade, 0.5f), WeatherTint.NIGHT.leafLight);
                    for (float height = 0.14f; height <= 0.86f; height += 0.02f) {
                        int apart = SkyGradientTest.apart(middle, sky.colorAt(height));
                        assert apart >= 95 : Integer.toHexString(middle) + " before " + Integer.toHexString(sky.colorAt(height)) + " in " + season + ", sky light " + skyLight + ": " + apart;
                    }
                }
            }
        }
    }

    static void moreFlyInAutumnAndFewInWinter() {
        int[] flying = new int[4];
        int moments = 200;
        for (int s = 0; s < 4; s++) {
            for (int i = 0; i < moments; i++) for (Layer layer : Layer.values()) flying[s] += leaves(layer, 3.7f * i, 1280, 800, 0xFFFFFFFF, SEASONS[s]).of("shaded").size();
        }
        assert flying[0] == 9 * moments && flying[1] == 9 * moments && flying[2] == 13 * moments : "nine, in autumn thirteen: " + Arrays.toString(flying);
        assert flying[3] > 2 * moments && flying[3] < 4 * moments : "about three in winter: " + flying[3];
    }

    static void aPassingMixesBothSeasons() {
        int green = 0, colored = 0;
        for (int n = 0; n < 1000; n++) {
            SeasonLeaf leaf = SeasonLeaf.of(EARLY_AUTUMN, n);
            if (leaf == SeasonLeaf.of(SUMMER, n)) green++;
            else if (leaf == SeasonLeaf.of(AUTUMN, n)) colored++;
            else assert false : "one of the two seasons'";
        }
        assert green > 400 && colored > 400 : "half and half in the middle of September: " + green + " and " + colored;
    }

    /** Which things fly hangs on their trip, so one comes or goes only beyond the screen's edge, in a passing too. */
    static void nothingJumpsInAnySeason() {
        for (TimeOfYear year : YEAR) {
            Leaves leaves = new Leaves();
            for (Layer layer : Layer.values()) {
                Marks.assertNothingJumps("leaves " + layer + " in " + year, (painter, s) -> leaves.draw(painter, Screen.of(1280, 800), s, layer, 0xFFFFFFFF, year), 100, 40, 6, 1280, 800);
            }
        }
    }

    static void nothingJumps() {
        WindRibbons ribbons = new WindRibbons();
        Marks.assertNothingJumps("wind", (painter, s) -> ribbons.draw(painter, Screen.of(1280, 800), s, COLOR), 100, 30, 24, 1280, 800);
    }

    static void itStaysCheap() {
        for (float seconds = 0; seconds < 60; seconds += 0.5f) {
            for (TimeOfYear year : YEAR) {
                int calls = ribbons(seconds, 1280, 800).cost.calls;
                for (Layer layer : Layer.values()) calls += leaves(layer, seconds, 1280, 800, 0xFFFFFFFF, year).cost.calls;
                assert calls <= 120 : calls + " calls after " + seconds + " in " + year;
            }
        }
    }
}
