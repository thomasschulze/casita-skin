// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Pose;

/**
 * Draws the little house solid, in a {@link Pose} with any {@link Painter}: the house pushed out {@link
 * CasitaGeometry#DEPTH} deep and seen through an {@link OrthoCamera}, each facet one color lit as {@link FacetShade}
 * says, low-poly on purpose. Its face, and a tear, are drawn flat onto its front wall while the viewer sees that wall;
 * its back wall is plain. The accents around it stay flat, leaning, squashing and stretching with it but not turning,
 * and so do its skateboard and its legs for now. It reuses its own arrays, so a frame allocates nothing for the house.
 * Main thread only.
 */
public final class SolidCasitaRenderer implements FigureRenderer {
    /** The most polygons the solid figure may fill in a frame, silhouette included: the cost the slowest kiosks are held to. */
    static final int POLYGON_CAP = 150;
    /** How many straight pieces each rounded corner of the house is cut into. */
    static final int PIECES_PER_CORNER = 3;
    /** The solid house, built once. */
    static final Mesh HOUSE_MESH = Extrusion.of(CasitaGeometry.HOUSE, CasitaGeometry.DEPTH, PIECES_PER_CORNER);
    /** The depth of the house's front wall, read off the mesh, where its face is drawn. */
    static final float FRONT_Z = HOUSE_MESH.z(HOUSE_MESH.corner(Extrusion.FRONT, 0));

    private final FaceRenderer face = new FaceRenderer();
    private final AccentRenderer accents = new AccentRenderer();
    private final SkateboardRenderer skateboard = new SkateboardRenderer();
    private final LegsRenderer legs = new LegsRenderer();
    /** The house turns and squashes about the middle of its floor, as the flat house does. */
    private final PartPlacement houseAt = new PartPlacement().pivotAt(0, CasitaGeometry.FLOOR_Y, 0);
    private final OrthoCamera camera = new OrthoCamera(HOUSE_MESH, houseAt);
    private final ProjectedMesh house = new ProjectedMesh(HOUSE_MESH);
    private final WallMap wall = new WallMap();
    private final float[] corners = new float[2 * HOUSE_MESH.mostCorners()];
    private final ConvexHull silhouette = new ConvexHull(HOUSE_MESH.vertexCount());

    @Override
    public void draw(Painter painter, Pose pose, CasitaStyle style, float centerX, float centerY, float houseWidth) {
        int body = style.bodyColorAt(pose.sleepiness());
        // The board goes under the house and keeps level while the house leans, squashes and stretches on it.
        if (pose.skateboard().showing()) skateboard.draw(painter, pose.skateboard(), centerX, centerY, houseWidth);
        // The legs and the accents do not turn with the house.
        BodyFrame around = BodyFrame.withoutTurn(pose, centerX, centerY, houseWidth);
        if (pose.legs().showing()) legs.draw(painter, pose.legs(), around, style.legColorAt(pose.sleepiness()));
        // The house's depth squashes and stretches with its width.
        houseAt.scale(pose.scaleX(), pose.scaleY(), pose.scaleX()).turn(pose.turn());
        camera.project(houseAt, house);
        painter.save();
        around.enterFloor(painter);
        painter.scale(houseWidth, houseWidth);
        // Smoothed edges let a little of what is behind show between two facets; the silhouette filled first closes the gaps.
        house.silhouetteInto(silhouette);
        painter.fillPolygon(silhouette.corners(), silhouette.cornerCount(), FacetShade.of(body, house, Extrusion.FRONT));
        // A convex solid's facets seen never overlap, so they need no order among themselves.
        for (int f = 0; f < HOUSE_MESH.facetCount(); f++) {
            if (!house.isFacing(f)) continue;
            painter.fillPolygon(corners, house.cornersInto(f, corners), FacetShade.of(body, house, f));
        }
        if (house.isFacing(Extrusion.FRONT)) {
            camera.mapWall(houseAt, FRONT_Z, wall);
            wall.enter(painter);
            face.draw(painter, pose, style.featureColor());
            accents.drawOnFrontWall(painter, pose);
        }
        painter.restore();
        painter.save();
        around.enter(painter);
        accents.drawAroundHouse(painter, pose, body);
        painter.restore();
    }
}
