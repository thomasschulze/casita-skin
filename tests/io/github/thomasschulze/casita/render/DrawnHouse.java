// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Act;
import io.github.thomasschulze.casita.animation.ActStage;
import io.github.thomasschulze.casita.animation.Pose;
import io.github.thomasschulze.casita.animation.ShowFrame;
import java.awt.geom.Area;
import java.awt.geom.Path2D;
import java.util.Random;

/** All that a bare house is filled with, as one shape on the screen, to hold what should lie on it against. */
final class DrawnHouse extends CasitaRendererTest.Recorder {
    static final FigureFit FIT = ShowLayout.of(1280, 800).houseAt(0);

    final MovedCanvas canvas = new MovedCanvas();
    final Area filled = new Area();
    @Override public void save() { canvas.save(); }
    @Override public void restore() { canvas.restore(); }
    @Override public void translate(float dx, float dy) { canvas.translate(dx, dy); }
    @Override public void rotate(float degrees) { canvas.rotate(degrees); }
    @Override public void scale(float sx, float sy) { canvas.scale(sx, sy); }
    @Override public void fillOutline(Outline outline, int argb) {
        float[] points = outline.points(8, Float.MAX_VALUE);
        Path2D.Float path = new Path2D.Float();
        path.moveTo(points[0], points[1]);
        for (int i = 2; i < points.length; i += 2) path.lineTo(points[i], points[i + 1]);
        path.closePath();
        filled.add(new Area(canvas.toScreen().createTransformedShape(path)));
    }

    /** Places {@code surface} on the house in {@code pose}. */
    static void place(HouseSurface surface, Pose pose) { place(surface, pose, FIT); }

    private static void place(HouseSurface surface, Pose pose, FigureFit fit) { surface.place(pose, fit, new BodyFrame(pose, fit.centerX(), fit.centerY(), fit.houseWidth())); }

    /** The surface of the house in {@code pose}. */
    static HouseSurface surface(Pose pose) { return surface(pose, FIT); }

    /** The same where {@code fit} puts it. */
    static HouseSurface surface(Pose pose, FigureFit fit) {
        HouseSurface surface = new HouseSurface(new SolidHouse(new Shading()));
        place(surface, pose, fit);
        return surface;
    }

    interface Drawn { void check(Pose pose, HouseSurface surface, DrawnHouse house, String at); }

    /** Hands over the bare house in poses of every act, turned ones and all, with its surface. */
    static void inEveryAct(Drawn drawn) {
        for (Act act : Act.values()) {
            int[] at = {0};
            for (ShowFrame frame : new ActStage(act, new Random(3), 610).actFrames()) check(frame.pose(), act + " in frame " + at[0]++, drawn);
        }
        for (int turn = 0; turn < 360; turn += 15) {
            for (int twist = -20; twist <= 20; twist += 20) check(Pose.NEUTRAL.toBuilder().turn(turn).twist(twist).build(), "turned " + turn + ", twisted " + twist, drawn);
        }
    }

    static void check(Pose pose, String at, Drawn drawn) {
        SolidHouse solid = new SolidHouse(new Shading());
        BodyFrame frame = new BodyFrame(pose, FIT.centerX(), FIT.centerY(), FIT.houseWidth());
        DrawnHouse house = new DrawnHouse();
        house.save();
        frame.enter(house);
        if (frame.turned()) solid.draw(house, frame, -1, false, HouseLight.TOP_RIGHT);
        else house.fillOutline(frame.shape().outline(), -1);
        house.restore();
        HouseSurface surface = new HouseSurface(solid);
        DrawnHouse.place(surface, pose);
        if (surface.cell() == 0) drawn.check(pose, surface, house, at);
    }
}
