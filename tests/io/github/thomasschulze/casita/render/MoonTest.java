// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import static io.github.thomasschulze.casita.render.SkyGradientTest.blue;
import static io.github.thomasschulze.casita.render.SkyGradientTest.green;
import static io.github.thomasschulze.casita.render.SkyGradientTest.red;
import static io.github.thomasschulze.casita.render.SkyGradientTest.saturation;

import io.github.thomasschulze.casita.animation.MoonPhase;
import io.github.thomasschulze.casita.animation.SkyBodyMotion;
import io.github.thomasschulze.casita.animation.SunPosition;
import io.github.thomasschulze.casita.render.PlacedFills.Fill;
import io.github.thomasschulze.casita.render.PlacedFills.Kind;
import java.util.ArrayList;
import java.util.List;

/** The moon as a ball in its phase: a lit, shaded limb, earthshine on its dark part, a few soft maria and a cream halo. */
public final class MoonTest {
    private static final SkyBodyPlace PLACE = SkyBodyPlace.inCorner(1280, 800);
    /** Its shape changes in steps of a quarter of a degree. */
    private static final int STEPS = 1440;
    private static final MoonPhase NEW = MoonPhase.at(0), FULL = MoonPhase.at(180);
    private static final int MARIA = 5;

    public static void main(String[] args) {
        asMuchIsLitAsThePhaseSays();
        waxesOnOneSideAndWanesOnTheOther();
        neverJumpsThroughAWholeMonth();
        drawsTheSameWhateverItDrewBefore();
        itsDarkPartIsADiscOfItsOwn();
        aFullMoonIsCreamAllOver();
        itsMariaNeverShowOnTheDarkPart();
        aFullMoonShowsAllItsMaria();
        theSouthSeesItsMariaUpsideDown();
        itsLimbIsLitAndShadesTowardTheDark();
        itsMariaAreAWarmGreyBeige();
        nothingWithAnEdgeLeavesTheDisc();
        aWideCreamHaloSurroundsIt();
        itRocksAndSwellsInItsPlace();
        weatherDimsIt();
        aFaintMoonStaysCream();
        aFaintFullMoonFadesLess();
        noMoonComesOutSuddenlyAtDusk();
        System.out.println("MoonTest passed");
    }

    private static PlacedFills drawn(Moon moon, MoonPhase phase, SkyBodyMotion motion, float starlight) {
        PlacedFills painter = new PlacedFills();
        moon.draw(painter, PLACE, phase, motion, starlight);
        assert painter.depth == 0 : "every save is restored";
        return painter;
    }

    private static PlacedFills moon(SkyBodyMotion motion, float starlight) { return drawn(new Moon(), MoonPhase.WANING_CRESCENT, motion, starlight); }

    private static PlacedFills moon(MoonPhase phase) { return drawn(new Moon(), phase, SkyBodyMotion.REST, 1); }

    private static PlacedFills moon() { return moon(MoonPhase.WANING_CRESCENT); }

    /** The phase {@code step} quarter degrees after new moon, as the north or the south sees it. */
    private static MoonPhase step(int step, boolean south) {
        MoonPhase phase = MoonPhase.at(step * 360.0 / STEPS);
        return south ? phase.fromSouth() : phase;
    }

    /** The side the sun lights: its layers, the widest first. */
    private static List<Fill> litLayers(PlacedFills moon) { return moon.of(Kind.SHADED); }

    /** The lit side's last, opaque layer, brightest at the limb. */
    private static Fill brightest(PlacedFills moon) {
        List<Fill> layers = litLayers(moon);
        return layers.get(layers.size() - 1);
    }

    /** The maria: the glows smaller than the moon. */
    private static List<Fill> maria(PlacedFills moon) {
        List<Fill> maria = new ArrayList<>(moon.of(Kind.GLOW));
        maria.removeIf(glow -> glow.width() > 2 * PLACE.radius());
        return maria;
    }

    /** How brightly the sun lights the moon at the point, in disc radii from its middle, 0 to 1, all layers together. */
    private static float litAt(PlacedFills moon, float x, float y) {
        float dark = 1;
        float atX = PLACE.centerX() + x * PLACE.radius(), atY = PLACE.centerY() + y * PLACE.radius();
        for (Fill layer : litLayers(moon)) if (layer.covers(atX, atY)) dark *= 1 - layer.alpha();
        return 1 - dark;
    }

    /** The lit share of the disc, a soft edge by its strength, is the phase's, and a thin crescent stays at new moon. */
    static void asMuchIsLitAsThePhaseSays() {
        double disc = Math.PI * PLACE.radius() * PLACE.radius();
        for (int step = 0; step < STEPS; step++) {
            MoonPhase phase = step(step, false);
            double lit = 0, dark = 1;
            for (Fill layer : litLayers(moon(phase))) {
                lit += dark * layer.alpha() * layer.area() / disc;
                dark *= 1 - layer.alpha();
            }
            double told = Math.max(0.04, phase.litFraction());
            assert Math.abs(lit - told) < 0.006 : phase + ": " + lit + " lit instead of " + told;
        }
    }

    /** From the north a waxing moon is lit at the lower right and a waning one at the lower left; from the south the other way round. */
    static void waxesOnOneSideAndWanesOnTheOther() {
        for (int step = 0; step < STEPS; step++) {
            for (boolean south : new boolean[] {false, true}) {
                MoonPhase phase = step(step, south);
                PlacedFills moon = moon(phase);
                // The light falls along the line from the limb's middle to the shadow.
                Fill lit = brightest(moon);
                float x = (lit.startX - PLACE.centerX()) / PLACE.radius(), y = (lit.startY - PLACE.centerY()) / PLACE.radius();
                assert near((float) Math.hypot(x, y), 1) && y > 0.35 : phase + " is lit from below: " + x + ", " + y;
                boolean right = phase.isWaxing() != south;
                assert step == 0 ? Math.abs(x) < 1e-3 : x > 0 == right : phase + " is lit on its " + (right ? "right" : "left") + ": " + x;
                assert litAt(moon, 0.96f * x, 0.96f * y) == 1 : phase + ": its limb is lit";
                boolean farSideLit = litAt(moon, -0.96f * x, -0.96f * y) > 0;
                assert phase.litFraction() > 0.95 || !farSideLit : phase + ": the limb across is dark";
            }
        }
    }

    /**
     * From a step to the next the light changes little over the disc: at every step around new moon, where the lit side
     * turns, and around full moon, and at each 16th in between, where only the shadow moves on. At full moon the lit side
     * changes over, so the outlines turn; only the picture stays, which is why the light is compared and not they.
     */
    static void neverJumpsThroughAWholeMonth() {
        for (boolean south : new boolean[] {false, true}) {
            for (int step = 0; step < STEPS; step++) {
                double degrees = step * 360.0 / STEPS;
                boolean turns = degrees < 32 || degrees > 328 || Math.abs(degrees - 180) < 4;
                if (!turns && step % 16 != 0) continue;
                PlacedFills now = moon(step(step, south)), next = moon(step((step + 1) % STEPS, south));
                double change = 0;
                int points = 0;
                for (float x = -0.96f; x < 1; x += 0.08f) {
                    for (float y = -0.96f; y < 1; y += 0.08f) {
                        if (x * x + y * y > 0.99f * 0.99f) continue;
                        change += Math.abs(litAt(now, x, y) - litAt(next, x, y));
                        points++;
                    }
                }
                assert change / points < 0.01 : "after " + step(step, south) + " the light changes by " + change / points;
            }
        }
    }

    /** The moon keeps its shape while the phase stays within a step, but what it draws depends on the phase alone. */
    static void drawsTheSameWhateverItDrewBefore() {
        Moon kept = new Moon();
        MoonPhase[] month = {MoonPhase.at(100), MoonPhase.at(100.1), MoonPhase.at(100.2), MoonPhase.at(100.1), MoonPhase.at(100.1).fromSouth(), MoonPhase.at(100.1),
            MoonPhase.at(359.9), MoonPhase.at(0.1), MoonPhase.at(359.8), FULL, FULL.fromSouth(), MoonPhase.at(20)};
        for (MoonPhase phase : month) assert drawing(drawn(kept, phase, SkyBodyMotion.REST, 1)).equals(drawing(moon(phase))) : phase;
        assert drawing(moon(MoonPhase.at(100.1))).equals(drawing(moon(MoonPhase.at(100)))) && drawing(moon(MoonPhase.at(359.9))).equals(drawing(moon(NEW))) : "rounded to a step";
        assert !drawing(moon(MoonPhase.at(100.2))).equals(drawing(moon(MoonPhase.at(100)))) : "the next step";
        assert !drawing(moon(FULL)).equals(drawing(moon(FULL.fromSouth()))) : "the hemisphere shows within a step";
    }

    private static String drawing(PlacedFills moon) { return moon.fills.toString(); }

    /** Earthshine: the whole disc, a little lighter than the night around it and opaque, so no star shines through. */
    static void itsDarkPartIsADiscOfItsOwn() {
        Fill disc = moon().only(Kind.BALL);
        assert disc.x() == PLACE.centerX() && disc.y() == PLACE.centerY() && near(disc.width() / 2, PLACE.radius()) : "the whole moon in its place: " + disc;
        assert disc.alpha() == 1 && disc.to >>> 24 == 255 : "nothing shines through";
        int sky = SkyPalette.NIGHT[1];
        assert Colors.luminance(disc.from) > Colors.luminance(sky) + 0.04f && Colors.luminance(disc.from) < 0.4f : "a hint of earthshine: " + disc;
    }

    static void itsLimbIsLitAndShadesTowardTheDark() {
        for (Fill crescent : litLayers(moon())) {
            assert crescent.left < PLACE.centerX() - 0.95f * PLACE.radius() && crescent.bottom > PLACE.centerY() + 0.9f * PLACE.radius() : "the limb faces the house: " + crescent;
            assert Colors.luminance(crescent.from) * crescent.alpha() > Colors.luminance(crescent.to) * (crescent.to >>> 24) / 255 : "brightest at the limb: " + crescent;
        }
        Fill bright = brightest(moon());
        assert Colors.luminance(bright.from) > 0.85f && warm(bright.from) : "a light cream at the limb: " + bright;
        assert warm(bright.to) && Colors.luminance(bright.to) < Colors.luminance(bright.from) - 0.1f : "shading to a deeper honey cream: " + bright;
        assert saturation(bright.from) < 0.3f && saturation(bright.to) < 0.45f : "cream, not as yellow as the sun: " + bright;
    }

    /** The maria: a soft warm grey-beige, darker than the limb they lie on. */
    static void itsMariaAreAWarmGreyBeige() {
        float limb = Colors.luminance(brightest(moon(FULL)).from);
        for (Fill mare : maria(moon(FULL))) {
            assert warm(mare.from) && saturation(mare.from) < 0.25f && Colors.luminance(mare.from) < limb : "warm grey-beige: " + mare;
        }
    }

    static void nothingWithAnEdgeLeavesTheDisc() {
        for (int step = 0; step < STEPS; step += 5) {
            for (SkyBodyMotion motion : new SkyBodyMotion[] {SkyBodyMotion.REST, SkyBodyMotion.of(1, 1), SkyBodyMotion.of(-1, 0.5f)}) {
                PlacedFills moon = drawn(new Moon(), step(step, step % 2 == 0), motion, 1);
                float radius = moon.only(Kind.BALL).width() / 2;
                for (Fill fill : moon.fills) {
                    float reach = fill.farthest(PLACE.centerX(), PLACE.centerY());
                    if (fill.kind != Kind.GLOW || fill.width() < 2 * radius) assert reach < 1.01f * radius : "stays on the moon: " + fill;
                }
            }
        }
    }

    /** Full moon has no shadow, so no honey: it is a cream disc, whichever side was lit last. */
    static void aFullMoonIsCreamAllOver() {
        for (Fill layer : litLayers(moon(FULL))) assert layer.isIn(NightPalette.MOON) && (layer.to & 0xFFFFFF) == (layer.from & 0xFFFFFF) : "no shade: " + layer;
        for (float[] at : new float[][] {{0, 0}, {0.9f, 0}, {-0.9f, 0}, {0, 0.9f}, {0, -0.9f}}) {
            assert litAt(moon(FULL), at[0], at[1]) == 1 : "lit all over";
        }
    }

    /** A mare comes out only once the light has passed all of it, as nothing could cut it off at the shadow. */
    static void itsMariaNeverShowOnTheDarkPart() {
        for (int step = 0; step < STEPS; step++) {
            PlacedFills moon = moon(step(step, step % 2 == 0));
            Fill bright = brightest(moon);
            for (Fill mare : maria(moon)) {
                for (int i = 0; i < 12; i++) {
                    float x = mare.x() + 0.49f * mare.width() * (float) Math.cos(Math.PI * i / 6), y = mare.y() + 0.49f * mare.height() * (float) Math.sin(Math.PI * i / 6);
                    assert bright.covers(x, y) : step(step, step % 2 == 0) + ": reaches into the shadow: " + mare;
                }
            }
        }
        assert maria(moon(NEW)).isEmpty() : "none fits on the thinnest crescent";
        assert !maria(moon()).isEmpty() && !maria(moon(MoonPhase.at(70))).isEmpty() : "but some on a third of a moon, waning or waxing";
    }

    /** Also in the steps beside full moon, where the shadow's last trace changes sides. */
    static void aFullMoonShowsAllItsMaria() {
        List<Fill> full = maria(moon(FULL));
        for (double degrees : new double[] {179.75, 180, 180.25}) {
            List<Fill> maria = maria(moon(MoonPhase.at(degrees)));
            assert maria.size() == MARIA : degrees + ": " + maria;
            for (int i = 0; i < MARIA; i++) assert near(maria.get(i).x(), full.get(i).x()) && maria.get(i).alpha() == full.get(0).alpha() : "in its place and as strong as the others: " + maria.get(i);
        }
    }

    static void theSouthSeesItsMariaUpsideDown() {
        List<Fill> north = maria(moon(FULL)), south = maria(moon(FULL.fromSouth()));
        for (int i = 0; i < MARIA; i++) {
            assert near(south.get(i).x() - PLACE.centerX(), PLACE.centerX() - north.get(i).x()) && near(south.get(i).y() - PLACE.centerY(), PLACE.centerY() - north.get(i).y())
                    : "turned half round: " + north.get(i) + " and " + south.get(i);
        }
    }

    static void aWideCreamHaloSurroundsIt() {
        Fill halo = moon().of(Kind.GLOW).get(0);
        assert halo.x() == PLACE.centerX() && halo.width() > 6 * PLACE.radius() && halo.alpha() < 0.4f : "wide and faint: " + halo;
        assert warm(halo.from) && saturation(halo.from) < 0.4f : "a faint cream glow: " + halo;
    }

    static void itRocksAndSwellsInItsPlace() {
        PlacedFills calm = moon(), moving = moon(SkyBodyMotion.of(1, 1), 1), back = moon(SkyBodyMotion.of(-1, 0), 1);
        Fill disc = moving.only(Kind.BALL);
        assert disc.x() == PLACE.centerX() && disc.y() == PLACE.centerY() && near(disc.width(), calm.only(Kind.BALL).width() * (1 + Moon.SWELL)) : "swells in its place";
        Fill resting = litLayers(calm).get(0), rocked = litLayers(moving).get(0), rockedBack = litLayers(back).get(0);
        assert rocked.top < resting.top - 2 && rockedBack.top > resting.top + 2 || rocked.top > resting.top + 2 && rockedBack.top < resting.top - 2
                : "the crescent rocks one way and back: " + resting.top + ", " + rocked.top + ", " + rockedBack.top;
    }

    static void weatherDimsIt() {
        PlacedFills clear = moon(), dim = moon(SkyBodyMotion.REST, 0.35f);
        assert dim.fills.size() == clear.fills.size();
        for (int i = 0; i < dim.fills.size(); i++) assert dim.fills.get(i).alpha() < clear.fills.get(i).alpha() : "all of it is fainter: " + dim.fills.get(i);
        assert moon(SkyBodyMotion.REST, 0).fills.isEmpty() : "and gone behind a closed sky";
    }

    /**
     * Behind clouds or while it comes out at dusk, the lit side fades slower than the dark part, so a faint moon still
     * shows its phase in cream and not as a grey disc.
     */
    static void aFaintMoonStaysCream() {
        for (double degrees : new double[] {0, 45, 90, 135, 180, 290}) {
            PlacedFills dim = drawn(new Moon(), MoonPhase.at(degrees), SkyBodyMotion.REST, 0.35f);
            Fill limb = brightest(dim), disc = dim.only(Kind.BALL);
            assert limb.alpha() >= 0.55f && limb.isIn(NightPalette.MOON) : "the limb still a clear cream: " + limb;
            assert disc.alpha() <= 0.3f : "the dark part sinks into the sky first: " + disc;
        }
    }

    /** How strongly the lit side of the moon at {@code degrees} shows through {@code starlight}. */
    private static float limb(double degrees, float starlight) { return brightest(drawn(new Moon(), MoonPhase.at(degrees), SkyBodyMotion.REST, starlight)).alpha(); }

    /** A full moon has no dark part to set it off, so it would turn grey-beige where a crescent still looks cream. */
    static void aFaintFullMoonFadesLess() {
        assert limb(180, 0.35f) > 0.8f && limb(90, 0.35f) < 0.6f : "in fog: " + limb(180, 0.35f) + ", a half moon " + limb(90, 0.35f);
        for (float starlight : new float[] {0.05f, 0.2f, 0.35f, 0.8f}) {
            assert limb(90, starlight) == limb(20, starlight) : "up to a half moon all fade alike";
            for (int degrees = 90; degrees < 180; degrees += 5) {
                assert limb(degrees + 5, starlight) >= limb(degrees, starlight) : "the fuller, the clearer: at " + degrees + " through " + starlight;
                assert limb(degrees, starlight) == limb(360 - degrees, starlight) : "waning as waxing, at " + degrees;
            }
            assert limb(180, starlight) > limb(90, starlight) + 0.05f : "a full moon shows more through " + starlight;
        }
    }

    /** As the sun sinks by a twentieth of a degree, about 20 seconds, even a full moon brightens by a hair. */
    static void noMoonComesOutSuddenlyAtDusk() {
        for (double degrees : new double[] {20, 90, 135, 180}) {
            float last = 0;
            for (int step = 1; step <= 160; step++) {
                float starlight = SunPosition.setting(SunPosition.STARS_FROM_DEGREES - step / 20f).starlight(), now = limb(degrees, starlight);
                assert now >= last && now - last < 0.03f : "at " + degrees + " from " + last + " to " + now + " through " + starlight;
                last = now;
            }
            assert last == 1 : "and shines in full when the stars do";
        }
    }

    private static boolean near(float a, float b) { return Math.abs(a - b) < 0.5f; }

    /** Warm: more red than green, more green than blue, as cream and honey are. */
    private static boolean warm(int color) { return red(color) > green(color) && green(color) > blue(color); }
}
