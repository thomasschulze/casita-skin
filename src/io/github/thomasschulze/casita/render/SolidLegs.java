// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Easing;
import io.github.thomasschulze.casita.animation.Legs;
import io.github.thomasschulze.casita.animation.Pose;

/**
 * The house's legs in the solid look: each runs from its hip under the solid house's floor, carried with the house as
 * it turns, leans, squashes and stretches, down to the ankle of a {@link SolidShoe} on the resting floor, its knee
 * bending out ahead as the flat legs' do ({@link BentLeg}). The legs are round, so they are stroked, lit once as a
 * facet facing the camera ({@link FacetShade#facingCamera}), and their thickness is the flat leg's at the camera's
 * scale. As they appear they grow out from under the floor, as far as the house rises on them, and the shoes grow
 * from their toes as the flat shoes do ({@link LegsRenderer#shoeSizeAt}). All the legs are drawn, far to near, before
 * the shoes, far to near, so each shoe covers its leg's end. Main thread only.
 */
final class SolidLegs {
    /** The white sock, lit as the legs are. */
    private static final int SOCK = FacetShade.facingCamera(CasitaStyle.SOCK_COLOR);

    private final SolidShoe[] shoes = {new SolidShoe(), new SolidShoe()};
    private final SolidLeg[] legs = {new SolidLeg(-1, shoes[0]), new SolidLeg(1, shoes[1])};
    private final DepthOrder legOrder = new DepthOrder(legs);
    private final DepthOrder shoeOrder = new DepthOrder(shoes);
    private final float[] point = new float[3];
    // How this frame's legs are stroked, before they fade in.
    private float width, sockLength;
    private int color;

    /**
     * Draws the legs of {@code pose} in {@code legColor} under the solid house placed by {@code houseAt} on its {@code
     * body}, as {@code camera} sees them, on a painter on the middle of the resting floor ({@link
     * BodyFrame#enterRestingFloor}).
     */
    void draw(Painter painter, Pose pose, BodyFrame body, PartPlacement houseAt, OrthoCamera camera, int legColor) {
        Legs seenLegs = pose.legs();
        float seen = Easing.clamp01(seenLegs.visibility());
        float ahead = LegsRenderer.aheadOf(seenLegs.facing());
        float size = LegsRenderer.shoeSizeAt(seen);
        shoes[0].see(camera, seenLegs.left(), seenLegs.facing(), size, pose.offsetX());
        shoes[1].see(camera, seenLegs.right(), seenLegs.facing(), size, pose.offsetX());
        // The legs grow out of the floor as they appear, just as far as the house rises on them; standing on flat feet
        // they reach from the hip down to the ankle.
        float length = Legs.liftAt(seen) + camera.uprightScale() * (Legs.HIP_UP - LegsRenderer.ANKLE_UP * LegsRenderer.SHOE_HEIGHT * size);
        for (SolidLeg leg : legs) leg.reach(body, houseAt, camera, length, ahead);
        width = LegsRenderer.LEG_WIDTH * camera.restingScale();
        sockLength = LegsRenderer.SOCK_LENGTH * camera.restingScale();
        color = FacetShade.facingCamera(legColor);
        legOrder.drawFarToNear(painter, seen);
        shoeOrder.drawFarToNear(painter, seen);
    }

    /** The leg on {@code side} (-1 left, 1 right, as seen while the house faces you) down to its shoe. */
    private final class SolidLeg implements SeenPart {
        private final int side;
        private final SolidShoe shoe;
        private final BentLeg shape = new BentLeg();
        private float depth;

        SolidLeg(int side, SolidShoe shoe) {
            this.side = side;
            this.shoe = shoe;
        }

        /** Runs the leg from its hip on the house placed by {@code houseAt} on {@code body} to its shoe's ankle, {@code length} long. */
        void reach(BodyFrame body, PartPlacement houseAt, OrthoCamera camera, float length, float ahead) {
            camera.pointInto(houseAt, Legs.hipBodyX(side), CasitaGeometry.FLOOR_Y - Legs.HIP_UP, 0, point);
            float hipX = body.restingFloorX(point[0], point[1]), hipY = body.restingFloorY(point[0], point[1]);
            depth = (point[2] + shoe.ankleDepth()) / 2;
            shape.reach(hipX, hipY, shoe.ankleX(), shoe.ankleY(), length, ahead);
        }

        @Override public float depth() { return depth; }

        /** Thigh, shin and sock. */
        @Override public void draw(Painter painter, float opacity) {
            shape.draw(painter, width, sockLength, Colors.fade(color, opacity), Colors.fade(SOCK, opacity));
        }
    }
}
