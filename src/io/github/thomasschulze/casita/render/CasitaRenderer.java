// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Pose;

/** Draws the little house flat, in a {@link Pose} with any {@link Painter}: the look Casita has always had. Stateless. */
public final class CasitaRenderer implements FigureRenderer {
    private final FaceRenderer face = new FaceRenderer();
    private final AccentRenderer accents = new AccentRenderer();
    private final SkateboardRenderer skateboard = new SkateboardRenderer();
    private final LegsRenderer legs = new LegsRenderer();

    @Override
    public void draw(Painter painter, Pose pose, CasitaStyle style, float centerX, float centerY, float houseWidth) {
        int body = style.bodyColorAt(pose.sleepiness());
        // The board goes under the house and keeps level while the house leans, squashes and stretches on it.
        if (pose.skateboard().showing()) skateboard.draw(painter, pose.skateboard(), centerX, centerY, houseWidth);
        // The legs go behind the house, their tops hidden under its floor.
        BodyFrame frame = new BodyFrame(pose, centerX, centerY, houseWidth);
        if (pose.legs().showing()) legs.draw(painter, pose.legs(), frame, style.legColorAt(pose.sleepiness()));
        painter.save();
        frame.enter(painter);
        painter.fillOutline(CasitaGeometry.HOUSE, body);
        face.draw(painter, pose, style.featureColor());
        accents.draw(painter, pose, body);
        painter.restore();
    }
}
