// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import static io.github.thomasschulze.casita.render.SkyGradientTest.blue;
import static io.github.thomasschulze.casita.render.SkyGradientTest.red;

import io.github.thomasschulze.casita.animation.SunPosition;
import io.github.thomasschulze.casita.animation.TimeOfYear;
import io.github.thomasschulze.casita.animation.Weather;
import java.util.List;

/** The clouds as they come out on the screen: their light, their depths and how they move. */
public final class CloudsTest {
    /** The farthest anything drifts in half a second: what still reaches that far into the screen leaves it within the step. */
    static final float STEP_PIXELS = 18;

    public static void main(String[] args) {
        theSunAndTheMoonLightTheCloudsFromWhereTheyStand();
        theShadedSideIsBluerAndDarkerNeverGrey();
        theWorseTheWeatherTheDarkerItsClouds();
        aFlashLightsTheClouds();
        lightGathersInTheNearCrownsNotOnTheirEdge();
        cloudsBeforeTheSunCatchItsWarmLight();
        farCloudsAreSmallerPalerAndSlower();
        theBillowsSwellEachAtItsPace();
        aCloudKeepsItsColorsAsItBobs();
        theWindDrivesTheClouds();
        cloudsComeRoundOffTheScreen();
        cloudsLeaveTheHorizonToTheBank();
        puffsApartMakeNoBillow();
        aPartIsPaintedAsALobeIs();
        System.out.println("CloudsTest passed");
    }

    static CloudLight light(Weather weather, SunPosition sun, float flash, float width, float height) { return light(weather, sun, TimeOfYear.NONE, flash, width, height); }

    static CloudLight light(Weather weather, SunPosition sun, TimeOfYear year, float flash, float width, float height) {
        WeatherLook look = WeatherLook.of(weather, sun);
        ShowLayout layout = ShowLayout.of(width, height);
        return new CloudLight(sun, layout, SkyGradient.at(sun, look.skyLight, look.storm, year), look, flash);
    }

    /** The clouds' billows, in the order they are drawn: the same at any time. */
    static List<PlacedFills.Fill> billows(Weather weather, SunPosition sun, float flash, float seconds, float width, float height) {
        PlacedFills recorder = new PlacedFills();
        new Clouds().draw(recorder, Screen.of(width, height), seconds, WeatherLook.of(weather, sun), light(weather, sun, flash, width, height));
        return recorder.of(PlacedFills.Kind.SHADED);
    }

    static List<PlacedFills.Fill> billows(Weather weather, SunPosition sun, float seconds) { return billows(weather, sun, 0, seconds, 1280, 800); }

    static void theSunAndTheMoonLightTheCloudsFromWhereTheyStand() {
        SunPosition high = SunPosition.TYPICAL_DAY, low = SunPosition.setting(0), night = SunPosition.TYPICAL_NIGHT;
        for (float seconds : new float[] {0, 70, 300}) {
            for (SunPosition sun : new SunPosition[] {high, low, night}) {
                ShowLayout layout = ShowLayout.of(1280, 800);
                float keyX = (sun == night ? layout.moon() : layout.sunAt(sun)).centerX();
                for (PlacedFills.Fill billow : billows(Weather.PARTLY_CLOUDY, sun, seconds)) {
                    if (Math.abs(billow.x() - keyX) < 150) continue;
                    double toward = billow.startX - billow.endX;
                    assert toward * (keyX - billow.x()) > 0 : "lit on the side toward the light at " + billow.x() + " with the sun at " + sun.elevation();
                    if (sun != low) assert billow.startY < billow.endY : "a high light leaves the belly in the shade";
                }
            }
            List<PlacedFills.Fill> noon = billows(Weather.PARTLY_CLOUDY, high, seconds), sunset = billows(Weather.PARTLY_CLOUDY, low, seconds);
            for (int i = 0; i < noon.size(); i++) {
                assert slope(sunset.get(i)) > slope(noon.get(i)) : "the setting sun lights them from lower down";
            }
        }
    }

    /** How far down the light on {@code billow} comes from, -1 (straight above) to 1 (straight below). */
    static double slope(PlacedFills.Fill billow) {
        double dx = billow.startX - billow.endX, dy = billow.startY - billow.endY;
        return dy / Math.hypot(dx, dy);
    }


    static void theShadedSideIsBluerAndDarkerNeverGrey() {
        for (Weather weather : new Weather[] {Weather.PARTLY_CLOUDY, Weather.CLOUDY, Weather.STORM, Weather.SNOW}) {
            for (SunPosition sun : new SunPosition[] {SunPosition.TYPICAL_DAY, SunPosition.setting(1), SunPosition.TYPICAL_NIGHT}) {
                for (PlacedFills.Fill billow : billows(weather, sun, 0)) {
                    int lit = billow.from, shade = billow.to;
                    String where = weather + " with the sun at " + sun.elevation();
                    assert Colors.luminance(lit) > Colors.luminance(shade) : "a light and a dark side in " + where;
                    assert blue(shade) - red(shade) >= 12 : "the shade is a blue in " + where + ": " + Integer.toHexString(shade);
                    assert lit >>> 24 == 255 && shade >>> 24 == 255 : "opaque, so no seams show and they cost no blending";
                }
            }
        }
    }

    static float luminance(List<PlacedFills.Fill> billows) {
        float sum = 0;
        for (PlacedFills.Fill billow : billows) sum += Colors.luminance(billow.from) + Colors.luminance(billow.to);
        return sum / billows.size() / 2;
    }

    static void theWorseTheWeatherTheDarkerItsClouds() {
        for (SunPosition sun : new SunPosition[] {SunPosition.TYPICAL_DAY, SunPosition.TYPICAL_NIGHT}) {
            float fair = luminance(billows(Weather.PARTLY_CLOUDY, sun, 0)), cloudy = luminance(billows(Weather.CLOUDY, sun, 0)), storm = luminance(billows(Weather.STORM, sun, 0));
            assert fair > cloudy && cloudy > storm : "fair " + fair + ", cloudy " + cloudy + ", storm " + storm;
        }
        assert billows(Weather.CLOUDY, SunPosition.TYPICAL_DAY, 0).size() > billows(Weather.PARTLY_CLOUDY, SunPosition.TYPICAL_DAY, 0).size() : "and the more";
    }

    static void aFlashLightsTheClouds() {
        for (SunPosition sun : new SunPosition[] {SunPosition.TYPICAL_DAY, SunPosition.TYPICAL_NIGHT}) {
            List<PlacedFills.Fill> dark = billows(Weather.STORM, sun, 0, 5, 1280, 800), lit = billows(Weather.STORM, sun, 1, 5, 1280, 800);
            SkyBodyPlace corner = ShowLayout.of(1280, 800).sunAt(sun);
            float reach = 5 * corner.radius();
            for (int i = 0; i < dark.size(); i++) {
                PlacedFills.Fill before = dark.get(i);
                // Before the sun a billow is lit bright already.
                if (sun == SunPosition.TYPICAL_DAY && Math.hypot(before.x() - corner.centerX(), before.y() - corner.centerY()) < reach + before.width() / 2) continue;
                assert Colors.luminance(lit.get(i).from) > Colors.luminance(before.from) + 0.15f : "the flash on billow " + i;
            }
        }
        SkyBodyPlace sun = ShowLayout.of(1280, 800).sunAt(SunPosition.TYPICAL_DAY);
        assert light(Weather.STORM, SunPosition.TYPICAL_DAY, 1, 1280, 800).nearSun(sun.centerX(), sun.centerY(), 20) == 0 : "and outshines the sun";
    }

    /**
     * Light gathers inside the near crowns of an open sky, as a glow. No strip of it lies along an edge: one
     * a pixel or two wide between two drifting outlines flickers, as Android moves an outline's edge on in steps.
     */
    static void lightGathersInTheNearCrownsNotOnTheirEdge() {
        for (SunPosition sun : new SunPosition[] {SunPosition.TYPICAL_DAY, SunPosition.setting(0), SunPosition.TYPICAL_NIGHT}) {
            for (Weather weather : new Weather[] {Weather.PARTLY_CLOUDY, Weather.CLOUDY}) {
                PlacedFills recorder = new PlacedFills();
                new Clouds().draw(recorder, Screen.of(1280, 800), 30, WeatherLook.of(weather, sun), light(weather, sun, 0, 1280, 800));
                List<PlacedFills.Fill> shaded = recorder.of(PlacedFills.Kind.SHADED), gleams = recorder.of(PlacedFills.Kind.GLOW);
                String where = weather + " with the sun at " + sun.elevation();
                assert shaded.size() + gleams.size() == recorder.fills.size() : "nothing but billows and glows in " + where;
                for (int i = 1; i < shaded.size(); i++) {
                    PlacedFills.Fill behind = shaded.get(i - 1), before = shaded.get(i);
                    assert Math.hypot(before.x() - behind.x(), before.y() - behind.y()) > 6 : "no billow peeks out behind its like in " + where;
                }
                // The glow under a closed sky is the moon's on its ceiling.
                if (weather == Weather.CLOUDY) continue;
                assert gleams.size() == 3 : gleams.size() + " gleams in " + where;
                for (PlacedFills.Fill gleam : gleams) {
                    assert shaded.stream().anyMatch(crown -> gleam.left > crown.left && gleam.right < crown.right && gleam.top > crown.top && gleam.bottom < crown.bottom) : "inside its crown in " + where;
                }
            }
        }
    }

    /** A cloud drifting before the sun is lit warm and bright the nearer it comes, so it reads as a cloud before a light, not a shape cut out of it. */
    static void cloudsBeforeTheSunCatchItsWarmLight() {
        SunPosition day = SunPosition.TYPICAL_DAY;
        SkyBodyPlace sun = ShowLayout.of(1280, 800).sunAt(day), moon = ShowLayout.of(1280, 800).moon();
        CloudLight light = light(Weather.CLOUDY, day, 0, 1280, 800);
        assert light.nearSun(sun.centerX(), sun.centerY(), 20) == 1 && light.nearSun(0, 800, 20) == 0 : "before it, not far off";
        assert light(Weather.CLOUDY, SunPosition.TYPICAL_NIGHT, 0, 1280, 800).nearSun(moon.centerX(), moon.centerY(), 20) == 0 : "the sun's light, not the moon's";
        int lit = light.crown(1, 0.1f, 1), plain = light.crown(1, 0.1f, 0);
        assert red(lit) - blue(lit) > red(plain) - blue(plain) + 20 && Colors.luminance(lit) > Colors.luminance(plain) + 0.05f : "warmer and brighter: " + Integer.toHexString(lit);
        java.util.Set<Float> steps = new java.util.HashSet<>();
        float last = 0;
        for (float x = 0; x <= 1280; x++) {
            float near = light.nearSun(x, sun.centerY(), 20);
            assert Math.abs(near - last) < 0.1f : "it comes on smoothly at " + x;
            steps.add(near);
            last = near;
        }
        assert steps.size() <= 13 : "in a few steps, so the blends are kept: " + steps.size();
        // Each billow, followed across the sky: where it covers the sun, it is lit warmest.
        int warmest = Integer.MIN_VALUE, farthest = 0, covering = 0;
        for (int i = 0; i < billows(Weather.CLOUDY, day, 0).size() && warmest == Integer.MIN_VALUE; i++) {
            float farthestApart = 0;
            for (float seconds = 0; seconds < 620; seconds += 5) {
                PlacedFills.Fill billow = billows(Weather.CLOUDY, day, seconds).get(i);
                float apart = (float) Math.hypot(billow.x() - sun.centerX(), billow.y() - sun.centerY());
                int warmth = red(billow.from) - blue(billow.from);
                if (apart < billow.width() / 3) warmest = Math.max(warmest, warmth);
                if (apart > farthestApart) {
                    farthestApart = apart;
                    farthest = warmth;
                }
            }
            covering = i;
        }
        assert warmest > farthest + 15 : "billow " + covering + " warmer before the sun: " + warmest + " against " + farthest;
    }

    static void farCloudsAreSmallerPalerAndSlower() {
        SunPosition day = SunPosition.TYPICAL_DAY;
        List<PlacedFills.Fill> now = billows(Weather.PARTLY_CLOUDY, day, 20), later = billows(Weather.PARTLY_CLOUDY, day, 30);
        // The farthest is drawn first, the nearest last.
        int far = 0, near = now.size() - 1;
        assert now.get(near).height() > 1.5 * now.get(far).height() : "the near one is larger";
        float farPace = later.get(far).x() - now.get(far).x(), nearPace = later.get(near).x() - now.get(near).x();
        assert farPace > 1 && nearPace > 1.5 * farPace : "and faster: " + nearPace + " against " + farPace + " pixels in 10 s";
        int sky = SkyGradient.at(day, WeatherLook.of(Weather.PARTLY_CLOUDY, day).skyLight).colorAt(0.1f);
        assert contrast(now.get(far).from, sky) < contrast(now.get(near).from, sky) : "and stands out more";
    }

    static float contrast(int a, int b) { return Math.abs(Colors.luminance(a) - Colors.luminance(b)); }

    static void theBillowsSwellEachAtItsPace() {
        List<PlacedFills.Fill> first = billows(Weather.PARTLY_CLOUDY, SunPosition.TYPICAL_DAY, 0);
        int swelled = 0;
        for (int i = 1; i < first.size(); i++) {
            double least = 9, most = 0;
            for (float seconds = 0; seconds < 40; seconds += 1) {
                List<PlacedFills.Fill> then = billows(Weather.PARTLY_CLOUDY, SunPosition.TYPICAL_DAY, seconds);
                double against = then.get(i).height() / then.get(i - 1).height() / (first.get(i).height() / first.get(i - 1).height());
                least = Math.min(least, against);
                most = Math.max(most, against);
            }
            assert most / least < 1.2 : "gently: " + most / least;
            if (most / least > 1.02) swelled++;
        }
        assert swelled > first.size() / 2 : "each against its neighbour: " + swelled;
    }

    /**
     * A cloud's colors come from the height of its base, not from where it bobs to, so the blends drawn with them stay
     * the same as it floats up and down: at dusk, under a sky whose colors change quickly with the height, and with
     * the sun out of sight, whose warm light would follow it.
     */
    static void aCloudKeepsItsColorsAsItBobs() {
        SunPosition dusk = SunPosition.setting(-3);
        List<PlacedFills.Fill> first = billows(Weather.PARTLY_CLOUDY, dusk, 0);
        boolean bobbed = false;
        for (float seconds = 1; seconds < 40; seconds += 1) {
            List<PlacedFills.Fill> then = billows(Weather.PARTLY_CLOUDY, dusk, seconds);
            for (int i = 0; i < first.size(); i++) {
                PlacedFills.Fill was = first.get(i), is = then.get(i);
                assert is.from == was.from && is.to == was.to : "billow " + i + " at " + seconds + " s: " + Integer.toHexString(is.from) + " " + Integer.toHexString(is.to)
                        + " against " + Integer.toHexString(was.from) + " " + Integer.toHexString(was.to);
                bobbed |= Math.abs(is.bottom - was.bottom) > 2;
            }
        }
        assert bobbed : "the clouds did bob";
    }

    static void theWindDrivesTheClouds() {
        double windy = billows(Weather.WINDY, SunPosition.TYPICAL_DAY, 5).get(0).x() - billows(Weather.WINDY, SunPosition.TYPICAL_DAY, 0).get(0).x();
        double calm = billows(Weather.PARTLY_CLOUDY, SunPosition.TYPICAL_DAY, 5).get(0).x() - billows(Weather.PARTLY_CLOUDY, SunPosition.TYPICAL_DAY, 0).get(0).x();
        assert windy > 2.5 * calm && calm > 0 : windy + " against " + calm;
    }

    /** Over half an hour, a billow only jumps from one place to another while neither shows. */
    static void cloudsComeRoundOffTheScreen() {
        for (float[] screen : SkyBudgetTest.SCREENS) {
            for (Weather weather : new Weather[] {Weather.PARTLY_CLOUDY, Weather.CLOUDY, Weather.STORM, Weather.WINDY}) {
                List<PlacedFills.Fill> before = null;
                int rounds = 0;
                for (float seconds = 0; seconds < 1800; seconds += 0.5f) {
                    List<PlacedFills.Fill> now = billows(weather, SunPosition.TYPICAL_DAY, 0, seconds, screen[0], screen[1]);
                    for (int i = 0; before != null && i < now.size(); i++) {
                        boolean jumped = Math.hypot(now.get(i).x() - before.get(i).x(), now.get(i).y() - before.get(i).y()) > 0.05 * screen[0];
                        if (!jumped) continue;
                        rounds++;
                        assert !now.get(i).reachesInto(screen[0], screen[1], STEP_PIXELS) && !before.get(i).reachesInto(screen[0], screen[1], STEP_PIXELS) : weather + " jumps in sight at " + seconds;
                    }
                    before = now;
                }
                assert rounds > 0 : weather + " comes round";
            }
        }
    }

    /** The clouds hang in the upper part of the sky, above the house's feet and the cloud bank. */
    static void cloudsLeaveTheHorizonToTheBank() {
        for (float[] screen : SkyBudgetTest.SCREENS) {
            for (Weather weather : Weather.values()) {
                for (float seconds : new float[] {0, 111, 987}) {
                    for (PlacedFills.Fill billow : billows(weather, SunPosition.TYPICAL_DAY, 0, seconds, screen[0], screen[1])) {
                        assert billow.bottom < 0.62 * screen[1] : weather + " hangs down to " + billow.bottom / screen[1];
                    }
                }
            }
        }
    }

    static void puffsApartMakeNoBillow() {
        new CloudLobe(0, -0.2f, 0.2f, 0.3f, -0.2f, 0.2f);
        try {
            new CloudLobe(0, -0.2f, 0.2f, 1, -0.2f, 0.2f);
            throw new AssertionError("two pieces, of which only one would be drawn");
        } catch (IllegalArgumentException expected) {
            assert expected.getMessage().contains("piece") : expected.getMessage();
        }
    }

    /**
     * Any part, such as a prop's, painted as a lobe is: fully lit up to 0.65 of the way from its middle to its edge toward
     * the light, blending to its shade at the far edge, and a gleam gathered a little toward the light, inside its edge.
     */
    static void aPartIsPaintedAsALobeIs() {
        Outline part = Outline.smoothPolygon(new float[] {-40, -10, 40, -10, 40, 10, -40, 10});
        float dx = 0.6f, dy = -0.8f, reach = 40 * dx + 10 * -dy;
        PlacedFills drawn = new PlacedFills();
        CloudLobe.fillPart(drawn, part, 5, 7, 40, 10, dx, dy, 0xFFFFFFFF, 0xFF808080);
        CloudLobe.gleamPart(drawn, 5, 7, 10, dx, dy, 0x80FFFFFF);
        PlacedFills.Fill fill = drawn.only(PlacedFills.Kind.SHADED), gleam = drawn.only(PlacedFills.Kind.GLOW);
        assert near(fill.startX, 5 + 0.65f * reach * dx) && near(fill.startY, 7 + 0.65f * reach * dy) : "fully lit up to 0.65 toward the light: " + fill.startX + ", " + fill.startY;
        assert near(fill.endX, 5 - reach * dx) && near(fill.endY, 7 - reach * dy) : "its shade at the far edge: " + fill.endX + ", " + fill.endY;
        assert fill.from == 0xFFFFFFFF && fill.to == 0xFF808080;
        assert (gleam.x() - 5) * dx + (gleam.y() - 7) * dy > 1 : "the gleam lies toward the light";
        assert Math.hypot(gleam.x() - 5, gleam.y() - 7) + gleam.width() / 2 < 10 : "and inside the part's edge";
    }

    private static boolean near(float a, float b) { return Math.abs(a - b) < 1e-3f; }
}
