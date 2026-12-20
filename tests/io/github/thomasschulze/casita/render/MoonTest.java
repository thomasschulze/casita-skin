// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import static io.github.thomasschulze.casita.render.SkyGradientTest.blue;
import static io.github.thomasschulze.casita.render.SkyGradientTest.green;
import static io.github.thomasschulze.casita.render.SkyGradientTest.red;
import static io.github.thomasschulze.casita.render.SkyGradientTest.saturation;

import io.github.thomasschulze.casita.animation.SkyBodyMotion;
import io.github.thomasschulze.casita.render.PlacedFills.Fill;
import io.github.thomasschulze.casita.render.PlacedFills.Kind;
import java.util.List;

/** The crescent moon as a ball: a lit, shaded limb, earthshine on its dark part, a few soft maria and a cream halo. */
public final class MoonTest {
    private static final SkyBodyPlace PLACE = SkyBodyPlace.inCorner(1280, 800);

    public static void main(String[] args) {
        itsDarkPartIsADiscOfItsOwn();
        itsLimbIsLitAndShadesTowardTheDark();
        itsMariaAreAWarmGreyBeige();
        nothingWithAnEdgeLeavesTheDisc();
        aWideCreamHaloSurroundsIt();
        itRocksAndSwellsInItsPlace();
        weatherDimsIt();
        aFaintMoonStaysACreamCrescent();
        System.out.println("MoonTest passed");
    }

    private static PlacedFills moon(SkyBodyMotion motion, float starlight) {
        PlacedFills painter = new PlacedFills();
        new Moon().draw(painter, PLACE, motion, starlight);
        assert painter.depth == 0 : "every save is restored";
        return painter;
    }

    private static PlacedFills moon() { return moon(SkyBodyMotion.REST, 1); }

    /** The side the moon's light falls on: the crescent's layers, the widest first. */
    private static List<Fill> crescents(PlacedFills moon) { return moon.of(Kind.SHADED); }

    /** The crescent's last, opaque layer, brightest at the limb. */
    private static Fill brightestCrescent() {
        List<Fill> crescents = crescents(moon());
        return crescents.get(crescents.size() - 1);
    }

    /** Earthshine: the whole disc, a little lighter than the night around it and opaque, so no star shines through. */
    static void itsDarkPartIsADiscOfItsOwn() {
        Fill disc = moon().only(Kind.BALL);
        assert disc.x() == PLACE.centerX() && disc.y() == PLACE.centerY() && near(disc.width() / 2, PLACE.radius()) : "the whole moon in its place: " + disc;
        assert disc.alpha() == 1 && disc.to >>> 24 == 255 : "nothing shines through";
        int sky = SkyPalette.NIGHT[1];
        assert Colors.luminance(disc.from) > Colors.luminance(sky) + 0.04f && Colors.luminance(disc.from) < 0.4f : "a hint of earthshine: " + disc;
    }

    static void itsLimbIsLitAndShadesTowardTheDark() {
        for (Fill crescent : crescents(moon())) {
            assert crescent.left < PLACE.centerX() - 0.95f * PLACE.radius() && crescent.bottom > PLACE.centerY() + 0.9f * PLACE.radius() : "the limb faces the house: " + crescent;
            assert Colors.luminance(crescent.from) * crescent.alpha() > Colors.luminance(crescent.to) * (crescent.to >>> 24) / 255 : "brightest at the limb: " + crescent;
        }
        Fill bright = brightestCrescent();
        assert Colors.luminance(bright.from) > 0.85f && warm(bright.from) : "a light cream at the limb: " + bright;
        assert warm(bright.to) && Colors.luminance(bright.to) < Colors.luminance(bright.from) - 0.1f : "shading to a deeper honey cream: " + bright;
        assert saturation(bright.from) < 0.3f && saturation(bright.to) < 0.45f : "cream, not as yellow as the sun: " + bright;
    }

    /** The maria: a soft warm grey-beige, darker than the limb they lie on. */
    static void itsMariaAreAWarmGreyBeige() {
        float limb = Colors.luminance(brightestCrescent().from);
        for (Fill mare : moon().of(Kind.GLOW)) {
            if (mare.width() < PLACE.radius()) assert warm(mare.from) && saturation(mare.from) < 0.25f && Colors.luminance(mare.from) < limb : "warm grey-beige: " + mare;
        }
    }

    static void nothingWithAnEdgeLeavesTheDisc() {
        for (SkyBodyMotion motion : new SkyBodyMotion[] {SkyBodyMotion.REST, SkyBodyMotion.of(1, 1), SkyBodyMotion.of(-1, 0.5f)}) {
            PlacedFills moon = moon(motion, 1);
            float radius = moon.only(Kind.BALL).width() / 2;
            int maria = 0;
            for (Fill fill : moon.fills) {
                float reach = fill.farthest(PLACE.centerX(), PLACE.centerY());
                if (fill.kind != Kind.GLOW || fill.width() < radius) assert reach < 1.01f * radius : "stays on the moon: " + fill;
                if (fill.kind == Kind.GLOW && fill.width() < radius) maria++;
            }
            assert maria >= 2 && maria <= 3 : "two or three maria: " + maria;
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
        Fill resting = crescents(calm).get(0), rocked = crescents(moving).get(0), rockedBack = crescents(back).get(0);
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
     * Behind clouds or while it comes out at dusk, the lit limb fades slower than the dark part, so a faint moon still
     * reads as a cream crescent and not as a grey disc.
     */
    static void aFaintMoonStaysACreamCrescent() {
        PlacedFills dim = moon(SkyBodyMotion.REST, 0.35f);
        List<Fill> crescents = crescents(dim);
        Fill limb = crescents.get(crescents.size() - 1), disc = dim.only(Kind.BALL);
        assert limb.alpha() >= 0.55f : "the limb still a clear cream: " + limb;
        assert disc.alpha() <= 0.3f : "the dark part sinks into the sky first: " + disc;
    }

    private static boolean near(float a, float b) { return Math.abs(a - b) < 0.5f; }

    /** Warm: more red than green, more green than blue, as cream and honey are. */
    private static boolean warm(int color) { return red(color) > green(color) && green(color) > blue(color); }
}
