// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Easing;
import io.github.thomasschulze.casita.animation.Skateboard;

import static io.github.thomasschulze.casita.render.SkateboardRenderer.DECK_MIDDLE;
import static io.github.thomasschulze.casita.render.SkateboardRenderer.DECK_THICKNESS;
import static io.github.thomasschulze.casita.render.SkateboardRenderer.DECK_WIDTH;
import static io.github.thomasschulze.casita.render.SkateboardRenderer.HALF_FLAT;
import static io.github.thomasschulze.casita.render.SkateboardRenderer.HALF_LENGTH;
import static io.github.thomasschulze.casita.render.SkateboardRenderer.KICK;
import static io.github.thomasschulze.casita.render.SkateboardRenderer.WHEEL_DROP;
import static io.github.thomasschulze.casita.render.SkateboardRenderer.WHEEL_RADIUS;
import static io.github.thomasschulze.casita.render.SkateboardRenderer.WHEEL_SPREAD;
import static io.github.thomasschulze.casita.render.SkateboardRenderer.WHEEL_THICKNESS;
import static io.github.thomasschulze.casita.render.SkateboardRenderer.WHEEL_X;

/**
 * The skateboard in the solid look, the flat board's sizes made solid: a flat middle of the deck and two kicked-up
 * tails, {@link SkateboardRenderer#DECK_WIDTH} wide, grip tape on top and a bright bottom, on two trucks with four
 * eight-sided wheels. It stands where the flat board stands, as large on the page, so the house still lands on its
 * deck and its wheels on the floor, and it does not lean with the house. A kickflip rolls it about its long axis and
 * its tilt tips it, both about the deck's middle. The wheels and trucks hang on the deck's bottom side, so they are
 * drawn before the deck while the camera sees its grip tape and after it while the bottom shows. Main thread only.
 */
final class SolidBoard {
    /**
     * The deck's flat middle, in house widths at the board's full size, its tail toward -x and its nose toward +x, the
     * deck's middle at 0, 0, 0.
     */
    static final Mesh MIDDLE = Extrusion.between(new float[] {-HALF_FLAT, -DECK_THICKNESS / 2, HALF_FLAT, -DECK_THICKNESS / 2,
            HALF_FLAT, DECK_THICKNESS / 2, -HALF_FLAT, DECK_THICKNESS / 2}, -DECK_WIDTH / 2, DECK_WIDTH / 2);
    /** The tail, kicked up from the left end of {@link #MIDDLE}, in the same coordinates. */
    static final Mesh TAIL = kick(-1);
    /** The nose, kicked up from the right end of {@link #MIDDLE}, in the same coordinates. */
    static final Mesh NOSE = kick(1);
    /** How many straight sides a wheel has. */
    static final int WHEEL_SIDES = 8;
    /** The trucks' color, lit as round parts are. */
    private static final int TRUCK = FacetShade.facingCamera(CasitaStyle.BOARD_TRUCK);

    private final SolidPart middle = new SolidPart(MIDDLE, deckColors(MIDDLE));
    private final SolidPart[] deckParts = {middle, new SolidPart(TAIL, deckColors(TAIL)), new SolidPart(NOSE, deckColors(NOSE))};
    private final SolidPart[] wheels = new SolidPart[4];
    private final Truck[] trucks = {new Truck(-WHEEL_X), new Truck(WHEEL_X)};
    private final DepthOrder deck = new DepthOrder(deckParts);
    private final DepthOrder underside;
    /** The facet of the deck's middle that faces down, the board's bottom. */
    private final int bottom = facetMostAlong(MIDDLE, 0, 1, 0);
    private final PartPlacement place = new PartPlacement();
    private final float[] point = new float[3];
    private float size;

    SolidBoard() {
        int w = 0;
        for (int end = -1; end <= 1; end += 2) {
            for (int side = -1; side <= 1; side += 2) wheels[w++] = SolidPart.ofColor(wheel(end * WHEEL_X, side * WHEEL_SPREAD), CasitaStyle.BOARD_WHEEL);
        }
        underside = new DepthOrder(wheels[0], wheels[1], wheels[2], wheels[3], trucks[0], trucks[1]);
    }

    /**
     * Draws {@code board} as {@code camera} sees it, on a painter on the middle of the resting floor ({@link
     * BodyFrame#enterRestingFloor}).
     */
    void draw(Painter painter, Skateboard board, OrthoCamera camera) {
        float seen = Easing.clamp01(board.visibility());
        // It pops into being as the flat board does, and is as large on the page.
        size = SkateboardRenderer.sizeAt(seen);
        float scale = size / camera.restingScale();
        place.scale(scale, scale, scale).roll(360 * board.roll()).tip(board.tilt());
        for (SolidPart part : deckParts) part.see(camera, place);
        for (SolidPart wheel : wheels) wheel.see(camera, place);
        for (Truck truck : trucks) truck.see(camera);
        painter.save();
        // Lifted so the board's resting lowest point keeps to the floor line, as the house's does.
        painter.translate(board.offsetX(), board.offsetY() - DECK_MIDDLE);
        boolean bottomShows = middle.isFacing(bottom);
        if (!bottomShows) underside.drawFarToNear(painter, seen);
        deck.drawFarToNear(painter, seen);
        if (bottomShows) underside.drawFarToNear(painter, seen);
        painter.restore();
    }

    /** The tail ({@code end} -1) or the nose (1): from the end of the flat middle up {@link SkateboardRenderer#KICK} to the board's end. */
    private static Mesh kick(int end) {
        float t = DECK_THICKNESS / 2;
        return Extrusion.between(new float[] {end * HALF_FLAT, -t, end * HALF_LENGTH, -KICK - t, end * HALF_LENGTH, -KICK + t, end * HALF_FLAT, t},
                -DECK_WIDTH / 2, DECK_WIDTH / 2);
    }

    /** An eight-sided wheel at {@code x} along the board and {@code z} across it, its axle along z. */
    static Mesh wheel(float x, float z) {
        float[] rim = new float[2 * WHEEL_SIDES];
        for (int i = 0; i < WHEEL_SIDES; i++) {
            // Half a side turned, so the wheel stands on a flat side.
            double angle = 2 * Math.PI * (i + 0.5) / WHEEL_SIDES;
            rim[2 * i] = x + WHEEL_RADIUS * (float) Math.cos(angle);
            rim[2 * i + 1] = WHEEL_DROP + WHEEL_RADIUS * (float) Math.sin(angle);
        }
        return Extrusion.between(rim, z - WHEEL_THICKNESS / 2, z + WHEEL_THICKNESS / 2);
    }

    /** Grip tape on the facets facing up, the bright bottom on those facing down, the wood's edge all round. */
    private static int[] deckColors(Mesh mesh) {
        int[] colors = new int[mesh.facetCount()];
        for (int f = 0; f < colors.length; f++) {
            float up = -mesh.normal(f, 1);
            colors[f] = up > 0.5f ? CasitaStyle.BOARD_GRIP : up < -0.5f ? CasitaStyle.BOARD_BOTTOM : CasitaStyle.BOARD_EDGE;
        }
        return colors;
    }

    /** The facet of {@code mesh} whose normal points most along {@code x}, {@code y}, {@code z}. */
    private static int facetMostAlong(Mesh mesh, float x, float y, float z) {
        int best = 0;
        for (int f = 1; f < mesh.facetCount(); f++) {
            if (mesh.normal(f, 0) * x + mesh.normal(f, 1) * y + mesh.normal(f, 2) * z
                    > mesh.normal(best, 0) * x + mesh.normal(best, 1) * y + mesh.normal(best, 2) * z) best = f;
        }
        return best;
    }

    /** One truck, at {@code x} along the board: a kingpin down from the deck and an axle across between its two wheels. */
    private final class Truck implements SeenPart {
        private final float x;
        private float rootX, rootY, axleX, axleY, nearX, nearY, farX, farY, depth;

        Truck(float x) { this.x = x; }

        void see(OrthoCamera camera) {
            camera.pointInto(place, x, DECK_THICKNESS / 2, 0, point);
            rootX = point[0];
            rootY = point[1];
            camera.pointInto(place, x, WHEEL_DROP, 0, point);
            axleX = point[0];
            axleY = point[1];
            depth = point[2];
            camera.pointInto(place, x, WHEEL_DROP, WHEEL_SPREAD, point);
            nearX = point[0];
            nearY = point[1];
            camera.pointInto(place, x, WHEEL_DROP, -WHEEL_SPREAD, point);
            farX = point[0];
            farY = point[1];
        }

        @Override public float depth() { return depth; }

        @Override public void draw(Painter painter, float opacity) {
            int color = Colors.fade(TRUCK, opacity);
            float width = SkateboardRenderer.TRUCK_WIDTH * size;
            painter.strokeLine(rootX, rootY, axleX, axleY, width, color);
            painter.strokeLine(farX, farY, nearX, nearY, width, color);
        }
    }
}
