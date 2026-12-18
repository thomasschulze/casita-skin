// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.ActStage;
import io.github.thomasschulze.casita.animation.Foot;
import io.github.thomasschulze.casita.animation.Legs;
import io.github.thomasschulze.casita.animation.Pose;
import io.github.thomasschulze.casita.animation.ShowFrame;
import io.github.thomasschulze.casita.animation.Skateboard;
import io.github.thomasschulze.casita.animation.Trick;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** The solid figure's board, legs and shoes, and the polygons the whole figure costs. */
public final class SolidFigureTest {
    private static final CasitaStyle STYLE = CasitaStyle.withBodyColor(0xFF112233);
    private static final Legs STANDING = Legs.of(1, 1, Foot.of(Legs.hipX(-1, 1), 0), Foot.of(Legs.hipX(1, 1), 0));

    public static void main(String[] args) {
        everyFrameOfEveryActStaysUnderTheCap();
        drawsItsGroupsBackToFront();
        legsReachFromTheHipsToTheShoes();
        shoesPointTheWayTheLegsFaceAndRiseOntoTheirToes();
        aKickflipShowsTheBoardsBottom();
        theBoardKeepsLevelWhileTheHouseLeans();
        depthOrderDrawsFarToNear();
        System.out.println("SolidFigureTest passed");
    }

    /** However the acts move it, the whole figure, house, board, legs and shoes, fills at most the cap in every frame. */
    static void everyFrameOfEveryActStaysUnderTheCap() {
        SolidCasitaRenderer solid = new SolidCasitaRenderer();
        int most = 0;
        Trick costliest = null;
        for (Trick trick : Trick.values()) {
            for (ShowFrame frame : new ActStage(trick, new Random(4), 16).act()) {
                Tracer tracer = new Tracer();
                solid.draw(tracer, frame.pose(), STYLE, 0, 0, 1);
                int polygons = tracer.count("polygon");
                assert polygons <= SolidCasitaRenderer.POLYGON_CAP : trick + ": " + polygons + " polygons";
                if (polygons > most) {
                    most = polygons;
                    costliest = trick;
                }
            }
        }
        System.out.println("  most polygons in a frame: " + most + " (" + costliest + "), cap " + SolidCasitaRenderer.POLYGON_CAP);
    }

    /** The board, then the legs, then the shoes, then the house: each group drawn as it is drawn alone. */
    static void drawsItsGroupsBackToFront() {
        Pose plain = Pose.NEUTRAL;
        Pose board = plain.toBuilder().skateboard(Skateboard.of(1, 0, 0, 0, 0)).build();
        Pose legs = plain.toBuilder().legs(STANDING).build();
        Pose both = plain.toBuilder().skateboard(Skateboard.of(1, 0, 0, 0, 0)).legs(STANDING).build();
        List<String> house = solids(plain), all = solids(both);
        List<String> boardGroup = withoutTail(solids(board), house.size()), legsGroup = withoutTail(solids(legs), house.size());
        assert !boardGroup.isEmpty() && !legsGroup.isEmpty();
        List<String> expected = new ArrayList<>(boardGroup);
        expected.addAll(legsGroup);
        expected.addAll(house);
        assert all.equals(expected) : "board, legs, shoes, house: " + all;
        int lastLine = -1, firstPolygon = Integer.MAX_VALUE;
        for (int i = 0; i < legsGroup.size(); i++) {
            if (legsGroup.get(i).startsWith("line")) lastLine = i;
            else firstPolygon = Math.min(firstPolygon, i);
        }
        assert lastLine == 5 && firstPolygon == 6 : "two legs of thigh, shin and sock, then the shoes: " + legsGroup;
        assert boardGroup.stream().allMatch(c -> c.startsWith("polygon") || c.startsWith("line")) : boardGroup;
    }

    /** Each leg runs from under the house down to its shoe's ankle. */
    static void legsReachFromTheHipsToTheShoes() {
        Tracer tracer = new Tracer();
        new SolidCasitaRenderer().drawSolids(tracer, Pose.NEUTRAL.toBuilder().legs(STANDING).offset(0, -Legs.liftAt(1)).build(), STYLE, 0, 0, 1);
        List<Tracer.Shape> lines = tracer.shapes("line"), polygons = tracer.shapes("polygon");
        assert lines.size() == 6 : lines.size() + " lines";
        // The house is drawn last: its silhouette comes first of its polygons, the shoes' facets before it.
        int shoeFacets = polygons.size() - 1 - visibleHouseFacets();
        float[] house = Tracer.box(polygons.subList(shoeFacets, polygons.size()));
        float[] shoes = Tracer.box(polygons.subList(0, shoeFacets));
        for (int leg = 0; leg < 2; leg++) {
            Tracer.Shape thigh = lines.get(3 * leg), shin = lines.get(3 * leg + 1);
            float hipX = thigh.xy[0], hipY = thigh.xy[1], ankleX = shin.xy[2], ankleY = shin.xy[3];
            assert hipX > house[0] && hipX < house[2] && hipY > house[1] && hipY < house[3] + 0.01f : "the hip under the house: " + hipX + ", " + hipY;
            assert ankleX > shoes[0] && ankleX < shoes[2] && ankleY > shoes[1] && ankleY < shoes[3] : "the ankle in its shoe: " + ankleX + ", " + ankleY;
            assert Math.abs(thigh.xy[2] - shin.xy[0]) < 1e-6f && Math.abs(thigh.xy[3] - shin.xy[1]) < 1e-6f : "thigh and shin meet at the knee";
        }
        assert lines.get(0).xy[0] > lines.get(3).xy[0] : "the far leg, the right one, is drawn first";
    }

    private static int visibleHouseFacets() {
        Tracer plain = new Tracer();
        new SolidCasitaRenderer().drawSolids(plain, Pose.NEUTRAL, STYLE, 0, 0, 1);
        return plain.count("polygon") - 1;
    }

    /**
     * A shoe's toe points the way the legs face, so its ankle sits behind the shoe's middle; up on its toe its ankle
     * rises about as far as the flat shoe's, at the camera's scale.
     */
    static void shoesPointTheWayTheLegsFaceAndRiseOntoTheirToes() {
        OrthoCamera camera = new OrthoCamera(SolidCasitaRenderer.HOUSE_MESH, 0, CasitaGeometry.FLOOR_Y, 0);
        SolidShoe shoe = new SolidShoe();
        shoe.see(camera, Foot.of(0.2f, 0), 1, 1, 0.2f);
        float right = shoe.ankleX(), flat = shoe.ankleY();
        shoe.see(camera, Foot.of(0.2f, 0), -1, 1, 0.2f);
        float left = shoe.ankleX();
        float[] middle = new float[3];
        camera.pointInto(new PartPlacement(), 0, 0, 0, middle);
        float footX = middle[0] + 0.2f;
        assert right < footX && left > footX : "the ankle sits behind the middle, away from the toe: " + right + ", " + left + " about " + footX;
        assert Math.abs(shoe.ankleY() - flat) < 5e-3f : "pointing either way, the ankle is about as high";
        shoe.see(camera, Foot.of(0.2f, 1), 1, 1, 0.2f);
        float rise = flat - shoe.ankleY(), expected = camera.uprightScale() * LegsRenderer.ankleRiseOnToes();
        assert Math.abs(rise - expected) < 0.15f * expected : "on its toe the ankle rises " + rise + ", about " + expected;
        shoe.see(camera, Foot.of(0.2f, 0), 1, 0.6f, 0.2f);
        assert shoe.ankleY() > flat : "a shoe still growing in has its ankle lower";
    }

    /** Upright the board shows its grip tape and hides its bottom; flipped half round it shows its bright bottom. */
    static void aKickflipShowsTheBoardsBottom() {
        OrthoCamera camera = new OrthoCamera(SolidCasitaRenderer.HOUSE_MESH, 0, CasitaGeometry.FLOOR_Y, 0);
        SolidBoard board = new SolidBoard();
        Tracer upright = new Tracer(), flipped = new Tracer();
        board.draw(upright, Skateboard.of(1, 0, 0, 0, 0), camera);
        board.draw(flipped, Skateboard.of(1, 0, 0, 0, 0.5f), camera);
        assert upright.shades(CasitaStyle.BOARD_GRIP) > 0 && upright.shades(CasitaStyle.BOARD_BOTTOM) == 0 : "upright: grip tape on top";
        assert flipped.shades(CasitaStyle.BOARD_BOTTOM) > 0 && flipped.shades(CasitaStyle.BOARD_GRIP) == 0 : "upside down: the bottom";
        assert upright.shades(CasitaStyle.BOARD_WHEEL) > 0 && upright.count("line") == 4 : "four wheels on two trucks";
        int lastWheel = -1, firstGrip = Integer.MAX_VALUE;
        for (int i = 0; i < upright.shapes.size(); i++) {
            Tracer.Shape shape = upright.shapes.get(i);
            if (Tracer.isShadeOf(shape.argb, CasitaStyle.BOARD_WHEEL)) lastWheel = i;
            if (Tracer.isShadeOf(shape.argb, CasitaStyle.BOARD_GRIP)) firstGrip = Math.min(firstGrip, i);
        }
        assert lastWheel < firstGrip : "upright, the wheels hang under the deck, drawn before it";
    }

    /** The board does not lean with the house standing on it. */
    static void theBoardKeepsLevelWhileTheHouseLeans() {
        Skateboard riding = Skateboard.of(1, 0, 0, 0, 0);
        Tracer level = new Tracer(), leaning = new Tracer();
        SolidCasitaRenderer solid = new SolidCasitaRenderer();
        solid.drawSolids(level, Pose.NEUTRAL.toBuilder().skateboard(riding).build(), STYLE, 0, 0, 1);
        solid.drawSolids(leaning, Pose.NEUTRAL.toBuilder().skateboard(riding).tilt(12).build(), STYLE, 0, 0, 1);
        int boardShapes = level.shapes.size() - 1 - visibleHouseFacets();
        for (int i = 0; i < boardShapes; i++) {
            float[] a = level.shapes.get(i).xy, b = leaning.shapes.get(i).xy;
            for (int k = 0; k < a.length; k++) assert Math.abs(a[k] - b[k]) < 1e-6f : "the board stays where it was";
        }
    }

    static void depthOrderDrawsFarToNear() {
        List<String> drawn = new ArrayList<>();
        DepthOrder order = new DepthOrder(part("near", 1, drawn), part("far", -1, drawn), part("middle", 0, drawn), part("also middle", 0, drawn));
        order.drawFarToNear(new Tracer(), 1);
        assert drawn.toString().equals("[far, middle, also middle, near]") : drawn;
    }

    private static SeenPart part(String name, float depth, List<String> drawn) {
        return new SeenPart() {
            public float depth() { return depth; }
            public void draw(Painter painter, float opacity) { drawn.add(name); }
        };
    }

    /** What {@link SolidCasitaRenderer#drawSolids} draws for {@code pose}, call by call, as kind and color. */
    private static List<String> solids(Pose pose) {
        Tracer tracer = new Tracer();
        new SolidCasitaRenderer().drawSolids(tracer, pose, STYLE, 0, 0, 1);
        List<String> calls = new ArrayList<>();
        for (Tracer.Shape shape : tracer.shapes) calls.add(shape.kind + " " + CasitaRendererTest.Recorder.hex(shape.argb));
        return calls;
    }

    private static List<String> withoutTail(List<String> calls, int tail) { return new ArrayList<>(calls.subList(0, calls.size() - tail)); }

    /** Records each polygon and line where it lands on the page, with its color, in the order drawn. */
    static final class Tracer implements Painter {
        static final class Shape {
            final String kind;
            final float[] xy;
            final int argb;
            Shape(String kind, float[] xy, int argb) { this.kind = kind; this.xy = xy; this.argb = argb; }
        }

        final List<Shape> shapes = new ArrayList<>();
        private final ArrayDeque<float[]> saved = new ArrayDeque<>();
        // The transform maps x, y to a * x + c * y + tx, b * x + d * y + ty.
        private float a = 1, b, c, d = 1, tx, ty;

        public void save() { saved.push(new float[] {a, b, c, d, tx, ty}); }
        public void restore() { float[] t = saved.pop(); a = t[0]; b = t[1]; c = t[2]; d = t[3]; tx = t[4]; ty = t[5]; }
        public void translate(float dx, float dy) { tx += a * dx + c * dy; ty += b * dx + d * dy; }
        public void rotate(float degrees) {
            float cos = (float) Math.cos(Math.toRadians(degrees)), sin = (float) Math.sin(Math.toRadians(degrees));
            float na = a * cos + c * sin, nb = b * cos + d * sin, nc = -a * sin + c * cos, nd = -b * sin + d * cos;
            a = na; b = nb; c = nc; d = nd;
        }
        public void scale(float sx, float sy) { a *= sx; b *= sx; c *= sy; d *= sy; }
        public void fillPolygon(float[] xy, int pointCount, int argb) { shapes.add(new Shape("polygon", mapped(xy, pointCount), argb)); }
        public void strokeLine(float x1, float y1, float x2, float y2, float width, int argb) {
            shapes.add(new Shape("line", mapped(new float[] {x1, y1, x2, y2}, 2), argb));
        }
        public void fillOutline(Outline outline, int argb) {}
        public void fillCircle(float cx, float cy, float r, int argb) {}
        public void fillOval(float l, float t, float r, float bt, int argb) {}
        public void fillRoundRect(float l, float t, float r, float bt, float radius, int argb) {}
        public void fillArc(float l, float t, float r, float bt, float start, float sweep, int argb) {}
        public void strokeArc(float l, float t, float r, float bt, float start, float sweep, float w, int argb) {}
        public void fillVerticalGradient(float l, float t, float r, float bt, int topArgb, int bottomArgb) {}

        private float[] mapped(float[] xy, int pointCount) {
            float[] out = new float[2 * pointCount];
            for (int i = 0; i < pointCount; i++) {
                out[2 * i] = a * xy[2 * i] + c * xy[2 * i + 1] + tx;
                out[2 * i + 1] = b * xy[2 * i] + d * xy[2 * i + 1] + ty;
            }
            return out;
        }

        int count(String kind) { return shapes(kind).size(); }

        List<Shape> shapes(String kind) {
            List<Shape> found = new ArrayList<>();
            for (Shape shape : shapes) if (shape.kind.equals(kind)) found.add(shape);
            return found;
        }

        /** How many polygons are filled in a shade of {@code base}, as {@link FacetShade} lights it. */
        int shades(int base) {
            int found = 0;
            for (Shape shape : shapes("polygon")) if (isShadeOf(shape.argb, base)) found++;
            return found;
        }

        /** Whether {@code argb} is {@code base} lit by some brightness from {@link FacetShade#AMBIENT} to 1. */
        static boolean isShadeOf(int argb, int base) {
            for (float toLight = 0; toLight <= 1; toLight += 0.001f) {
                int shade = FacetShade.of(base, toLight * FacetShade.LIGHT_X, toLight * FacetShade.LIGHT_Y, toLight * FacetShade.LIGHT_Z);
                if (close(shade, argb)) return true;
            }
            return false;
        }

        private static boolean close(int x, int y) {
            for (int shift = 0; shift <= 24; shift += 8) {
                if (Math.abs(((x >>> shift) & 0xFF) - ((y >>> shift) & 0xFF)) > 1) return false;
            }
            return true;
        }

        /** Left, top, right and bottom round every point of {@code shapes}. */
        static float[] box(List<Shape> shapes) {
            float[] box = {Float.MAX_VALUE, Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE};
            for (Shape shape : shapes) {
                for (int i = 0; i < shape.xy.length / 2; i++) {
                    box[0] = Math.min(box[0], shape.xy[2 * i]);
                    box[1] = Math.min(box[1], shape.xy[2 * i + 1]);
                    box[2] = Math.max(box[2], shape.xy[2 * i]);
                    box[3] = Math.max(box[3], shape.xy[2 * i + 1]);
                }
            }
            return box;
        }
    }
}
