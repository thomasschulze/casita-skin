// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Pose;

/**
 * Draws the little house solid, in a {@link Pose} with any {@link Painter}: the house pushed out {@link
 * CasitaGeometry#DEPTH} deep and seen through an {@link OrthoCamera}, each facet one color lit as {@link FacetShade}
 * says, low-poly on purpose, with its skateboard ({@link SolidBoard}), its legs and shoes ({@link SolidLegs}) seen
 * through the same camera. Its face, and a tear, are drawn flat onto its front wall while the camera sees that wall;
 * its back wall is plain. The accents around it stay flat, leaning, squashing and stretching with it but not turning.
 * The parts are drawn in fixed groups, back to front as they stand: the board, the legs, the shoes, the house, the
 * face, the accents; within a group, far to near. Where things stand sideways, the house, the board and the feet, is
 * the flat look's, so the acts line up as they do there. It reuses its own arrays and placements; a frame allocates
 * only the one small {@link BodyFrame} the flat look allocates too, and what the face and accents allocate there.
 * Main thread only.
 */
public final class SolidCasitaRenderer implements FigureRenderer {
    /** The most polygons the whole figure may fill in a frame, the house's silhouette included: the cost the slowest kiosks are held to. */
    static final int POLYGON_CAP = 150;
    /** How many straight pieces each rounded corner of the house is cut into. */
    static final int PIECES_PER_CORNER = 3;
    /** The solid house, built once. */
    static final Mesh HOUSE_MESH = Extrusion.of(CasitaGeometry.HOUSE, CasitaGeometry.DEPTH, PIECES_PER_CORNER);
    /** The z of the house's front wall in its mesh, where its face is drawn. */
    static final float FRONT_Z = HOUSE_MESH.z(HOUSE_MESH.corner(Extrusion.FRONT, 0));

    private final FaceRenderer face = new FaceRenderer();
    private final AccentRenderer accents = new AccentRenderer();
    private final SolidBoard skateboard = new SolidBoard();
    private final SolidLegs legs = new SolidLegs();
    /** The house turns and squashes about the middle of its floor, as the flat house does; the camera frames it there. */
    private final PartPlacement houseAt = new PartPlacement().pivotAt(0, CasitaGeometry.FLOOR_Y, 0);
    private final OrthoCamera camera = new OrthoCamera(HOUSE_MESH, 0, CasitaGeometry.FLOOR_Y, 0);
    private final ProjectedMesh house = new ProjectedMesh(HOUSE_MESH);
    private final WallMap wall = new WallMap();
    private final float[] corners = new float[2 * HOUSE_MESH.mostCorners()];
    private final ConvexHull silhouette = new ConvexHull(HOUSE_MESH.vertexCount());

    @Override
    public void draw(Painter painter, Pose pose, CasitaStyle style, float centerX, float centerY, float houseWidth) {
        // The legs and the accents do not turn with the house.
        BodyFrame around = BodyFrame.withoutTurn(pose, centerX, centerY, houseWidth);
        // Sees the house for this frame, so which walls show is known below.
        drawSolids(painter, pose, style, around, houseWidth);
        if (house.isFacing(Extrusion.FRONT)) {
            painter.save();
            around.enterFloor(painter);
            painter.scale(houseWidth, houseWidth);
            camera.mapWall(houseAt, FRONT_Z, wall);
            wall.enter(painter);
            face.draw(painter, pose, style.featureColor());
            accents.drawOnFrontWall(painter, pose);
            painter.restore();
        }
        painter.save();
        around.enter(painter);
        accents.drawAroundHouse(painter, pose, style.bodyColorAt(pose.sleepiness()));
        painter.restore();
    }

    /**
     * Draws what of the figure is solid, as {@link #draw} places it: the board, the legs, the shoes and the house, but
     * nothing flat on or around them, and keeps the house as this frame sees it. {@link #draw} goes on from here.
     */
    void drawSolids(Painter painter, Pose pose, CasitaStyle style, float centerX, float centerY, float houseWidth) {
        drawSolids(painter, pose, style, BodyFrame.withoutTurn(pose, centerX, centerY, houseWidth), houseWidth);
    }

    /** As {@link #drawSolids(Painter, Pose, CasitaStyle, float, float, float)}, around the body {@code around}, {@code houseWidth} wide. */
    private void drawSolids(Painter painter, Pose pose, CasitaStyle style, BodyFrame around, float houseWidth) {
        // The house's depth squashes and stretches with its width.
        houseAt.scale(pose.scaleX(), pose.scaleY(), pose.scaleX()).turn(pose.turn());
        camera.project(houseAt, house);
        painter.save();
        around.enterRestingFloor(painter);
        // The board goes under the house and keeps level while the house leans, squashes and stretches on it.
        if (pose.skateboard().showing()) skateboard.draw(painter, pose.skateboard(), camera);
        if (pose.legs().showing()) legs.draw(painter, pose, around, houseAt, camera, style.legColorAt(pose.sleepiness()));
        painter.restore();
        painter.save();
        around.enterFloor(painter);
        painter.scale(houseWidth, houseWidth);
        int body = style.bodyColorAt(pose.sleepiness());
        // Smoothed edges let a little of what is behind show between two facets; the silhouette filled first closes the gaps.
        house.silhouetteInto(silhouette);
        painter.fillPolygon(silhouette.corners(), silhouette.cornerCount(), FacetShade.of(body, house, Extrusion.FRONT));
        // A convex solid's facets seen never overlap, so they need no order among themselves.
        for (int f = 0; f < HOUSE_MESH.facetCount(); f++) {
            if (!house.isFacing(f)) continue;
            painter.fillPolygon(corners, house.cornersInto(f, corners), FacetShade.of(body, house, f));
        }
        painter.restore();
    }
}
