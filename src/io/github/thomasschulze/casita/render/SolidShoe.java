// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Easing;
import io.github.thomasschulze.casita.animation.Foot;

import static io.github.thomasschulze.casita.render.LegsRenderer.ANKLE_BACK;
import static io.github.thomasschulze.casita.render.LegsRenderer.ANKLE_UP;
import static io.github.thomasschulze.casita.render.LegsRenderer.RIM;
import static io.github.thomasschulze.casita.render.LegsRenderer.SHOE_HEIGHT;
import static io.github.thomasschulze.casita.render.LegsRenderer.SHOE_LENGTH;
import static io.github.thomasschulze.casita.render.LegsRenderer.TOE_ANGLE;

/**
 * One of the house's shoes in the solid look, the flat shoe's sizes made solid: a black upper, heel square and toe
 * rounded off, on a slightly larger grey sole. It stands on the resting floor where its {@link Foot} says, its toe
 * pointing the way the legs face, and a heel lift tips it up onto its toe about the toe's tip, as the flat shoe turns.
 * Main thread only.
 */
final class SolidShoe implements SeenPart {
    /** How wide the shoe is across, in house widths. */
    static final float SHOE_WIDTH = 0.085f;
    /** How thick the grey sole is under the black upper. */
    static final float SOLE = 2 * RIM;
    /** The sole, in the shoe's own lengths: its toe to +x, its middle at x = 0 and its bottom at y = 0, on the floor. */
    static final Mesh SOLE_MESH = Extrusion.between(new float[] {-SHOE_LENGTH / 2, -SOLE, SHOE_LENGTH / 2, -SOLE,
            SHOE_LENGTH / 2, 0, -SHOE_LENGTH / 2, 0}, -SHOE_WIDTH / 2, SHOE_WIDTH / 2);
    /** The upper on the sole, {@link LegsRenderer#RIM} in from its edges, seen from the side: square at the heel, round at the toe. */
    static final Mesh UPPER_MESH = Extrusion.between(new float[] {
            -SHOE_LENGTH / 2 + RIM, -SOLE,
            -SHOE_LENGTH / 2 + RIM, -SHOE_HEIGHT,
            0.15f * SHOE_LENGTH, -SHOE_HEIGHT,
            0.4f * SHOE_LENGTH, -0.75f * SHOE_HEIGHT,
            SHOE_LENGTH / 2 - RIM, -0.4f * SHOE_HEIGHT,
            SHOE_LENGTH / 2 - RIM, -SOLE}, -SHOE_WIDTH / 2 + RIM, SHOE_WIDTH / 2 - RIM);

    private final SolidPart sole = SolidPart.ofColor(SOLE_MESH, CasitaStyle.SHOE_RIM);
    private final SolidPart upper = SolidPart.ofColor(UPPER_MESH, CasitaStyle.SHOE_COLOR);
    /** The shoe turns, tips and grows about its toe's tip on the floor. */
    private final PartPlacement place = new PartPlacement().pivotAt(SHOE_LENGTH / 2, 0, 0);
    private final float[] ankle = new float[3];
    private float shiftX;

    /**
     * Places the shoe of {@code foot}, {@code size} of its full size, pointing {@code facing} as {@link
     * io.github.thomasschulze.casita.animation.Legs#facing()} says, and sees it through {@code camera}. Its foot's place
     * is told sideways from the house's resting middle; the shoe stands {@code houseX}, the house's sideways shift
     * ({@link io.github.thomasschulze.casita.animation.Pose#offsetX()}, in house widths), less than that from the
     * figure's origin, and {@link #draw} and {@link #ankleX} add it back on the drawing, so the house and its feet keep
     * the flat look's sideways places.
     */
    void see(OrthoCamera camera, Foot foot, float facing, float size, float houseX) {
        float ahead = Math.max(-1, Math.min(1, facing));
        float across = (float) Math.sqrt(1 - ahead * ahead);
        float half = size * SHOE_LENGTH / 2;
        // The toe swings from the right (facing 1) through the front (0, toward +z) to the left (-1).
        place.at(foot.x() - houseX + ahead * half, 0, across * half)
                .scale(size, size, size)
                .tip(TOE_ANGLE * Easing.clamp01(foot.heelLift()))
                .turn((float) -Math.toDegrees(Math.acos(ahead)));
        sole.see(camera, place);
        upper.see(camera, place);
        camera.pointInto(place, SHOE_LENGTH / 2 - ANKLE_BACK * SHOE_LENGTH, -ANKLE_UP * SHOE_HEIGHT, 0, ankle);
        shiftX = houseX;
    }

    /** Where the ankle lands on the drawing, on the resting floor ({@link BodyFrame#enterRestingFloor}). */
    float ankleX() { return ankle[0] + shiftX; }

    float ankleY() { return ankle[1]; }

    /** How near the ankle lies, as a {@link SeenPart}'s depth. */
    float ankleDepth() { return ankle[2]; }

    @Override public float depth() { return sole.depth(); }

    /** The sole, then the upper standing on it, on a painter on the resting floor. */
    @Override public void draw(Painter painter, float opacity) {
        painter.save();
        painter.translate(shiftX, 0);
        sole.draw(painter, opacity);
        upper.draw(painter, opacity);
        painter.restore();
    }
}
