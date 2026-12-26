// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Pose;

/** Draws the little house in a {@link Pose} with any {@link Painter}. Reused from frame to frame on the main thread. */
public final class CasitaRenderer {
    private final FaceRenderer face = new FaceRenderer();
    private final AccentRenderer accents = new AccentRenderer();
    private final SkateboardRenderer skateboard = new SkateboardRenderer();
    private final LegsRenderer legs = new LegsRenderer();
    private final SteamPlume steam = new SteamPlume();
    private final ThoughtBubbles thoughts = new ThoughtBubbles();
    private final IdeaBulb bulb = new IdeaBulb();
    private final DisguiseRenderer disguise = new DisguiseRenderer();
    private final Shading shading = new Shading();
    private final SolidHouse solid = new SolidHouse(shading);
    private final PixelCasita pixelCasita = new PixelCasita();
    private final HouseSurface surface = new HouseSurface(solid);
    /** The body last drawn. */
    private BodyFrame drawn;

    /** Draws the house where {@code fit} places it. If the style has a soft light, it is {@code light}. */
    void draw(Painter painter, Pose pose, CasitaStyle style, FigureFit fit, HouseLight light) {
        draw(painter, pose, style, fit, light, PropLight.of(style, light));
    }

    /**
     * The same, but pixel Casita and the disguise in {@code still}, the light on the house at rest, so no cell of
     * theirs changes its tone because the house sways across the screen.
     */
    void draw(Painter painter, Pose pose, CasitaStyle style, FigureFit fit, HouseLight light, PropLight still) {
        paint(painter, pose, style, fit.centerX(), fit.centerY(), fit.houseWidth(), light, still);
    }

    /**
     * Draws the house with its middle at {@code centerX}, {@code centerY} and {@code houseWidth} wide, leaving out
     * the room the figure's accents need. The pose's lean, bend, squash and stretch turn around the middle of the
     * floor, so the house stays planted while it moves. If the style has a soft light, it is that of a clear day, from the
     * top right.
     */
    public void draw(Painter painter, Pose pose, CasitaStyle style, float centerX, float centerY, float houseWidth) {
        paint(painter, pose, style, centerX, centerY, houseWidth, HouseLight.TOP_RIGHT, PropLight.of(style, HouseLight.TOP_RIGHT));
    }

    /** The surface of the house {@link #draw} has just drawn, in {@code pose} where {@code fit} places it, for the weather to land on. Good until the next frame. */
    HouseSurface surface(Pose pose, FigureFit fit) {
        surface.place(pose, fit, drawn);
        return surface;
    }

    private void paint(Painter painter, Pose pose, CasitaStyle style, float centerX, float centerY, float houseWidth, HouseLight light,
                       PropLight still) {
        // The soft light tints the house's color, and what is drawn in it, its accents and thought bubbles, with it; the face keeps its white.
        PropLight props = PropLight.of(style, light);
        int body = props.lit(style.bodyColorAt(pose.sleepiness()));
        // The board goes under the house and keeps level while the house leans, squashes and stretches on it.
        if (pose.skateboard().showing()) skateboard.draw(painter, pose, props, centerX, centerY, houseWidth);
        // The legs go behind the house, their tops hidden under its floor.
        BodyFrame frame = new BodyFrame(pose, centerX, centerY, houseWidth);
        drawn = frame;
        // The steam rises from behind the roof.
        steam.draw(painter, pose.steam(), frame, props);
        if (pose.legs().showing()) legs.draw(painter, pose.legs(), frame, props);
        painter.save();
        frame.enter(painter);
        // Pixel Casita fades in over the smooth house, then is drawn alone, its face in its cells; the accents stay smooth.
        // Its shading is part of its look, so without a soft light it keeps it, lit from the top right as the props are.
        float pixels = PixelCasita.opacity(pose.pixelation());
        if (pixels < 1) {
            if (frame.turned()) solid.draw(painter, frame, body, style.hasSoftLight(), light);
            else if (style.hasSoftLight()) shading.fill(painter, frame, body, light);
            else painter.fillOutline(frame.shape().outline(), body);
            bulb.lightRoof(painter, pose.bulb(), frame);
            face.draw(painter, pose, style.featureColor(), frame);
        }
        if (pixels > 0) {
            pixelCasita.draw(painter, frame, pose, body, still, pixels, face, style.featureColor());
        }
        disguise.draw(painter, pose, frame, still);
        accents.draw(painter, pose, body, frame, props);
        painter.restore();
        // The bulb and the thoughts hang in the scene before the house.
        bulb.draw(painter, pose.bulb(), frame, props);
        thoughts.draw(painter, pose, frame, body, props);
    }
}
