// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Easing;
import java.util.Arrays;

/**
 * The house turned about its upright axis as a solid thing: its outline carried back in depth as {@link SolidForm} says, and
 * seen level from far away. It shows its front, or its blank back, one wall and one slope of the roof, each lit by the way
 * it faces. Twisted ({@link io.github.thomasschulze.casita.animation.Pose#twist()}), it turns farther or less far from row
 * to row, so where one side gives way to the next it shows both, each at its own rows. The house turns first and bends
 * after, as its bend is meant on the screen. The parts lie side by side, the
 * wall and the slope reaching just under the front, so no darker rim shines through at the house's edge; the front
 * reaches out to the far edge and down to the floor. Its shading's blend stays where the resting house has it, as the
 * light does not turn with the house, so the turn starts and ends without a jump. Reused from frame to frame on the main
 * thread.
 */
final class SolidHouse {
    /** At how many places along the rounding the outline is looked for. */
    private static final int ROUNDING_STEPS = 16;
    /** How far the wall and the roof reach under the front, so no seam shows. */
    private static final float UNDER = 0.02f;
    /** Below this cosine the front or back is too narrow to draw. */
    private static final float EDGE_ON = 1e-3f;
    /** How far to the right of you the light stands at the most, in degrees: as far as its direction on the screen points aside. */
    private static final float LIGHT_ASIDE = 60;
    /** How far a side that faces the light more than the resting front grows lighter, and one that faces it less darker. */
    private static final float LIGHTER = 0.22f, DARKER = 0.66f;
    /** The most the front or back darkens, so the face stays clear on it. */
    private static final float FRONT_DARKEST = 0.25f;
    /** How much of its wall's light a slope of the roof takes, and how much more it gets from above. */
    private static final float ROOF_SHARE = 0.55f, ROOF_MORE = 0.1f;
    /** How strongly the sides differ at the least, however faint the light. */
    private static final float LEAST_CONTRAST = 0.5f;
    /** How deep the color is that a side away from the light is taken toward. */
    private static final float DARK_DEPTH = 0.35f;
    /**
     * In how many steps a side's tone goes from the resting front's to the lightest or darkest: too fine to see, and coarse
     * enough that one spin does not push every other blend out of those the painter keeps.
     */
    private static final int TONES = 64;

    /** How far below the eaves' height the outline still rounds into the walls. */
    private static final float EAVE_ROUNDING = 0.05f;

    private final Shading shading;
    /** The unbent shape the rows are of. */
    private HouseShape shape;
    /** The right half of the unbent outline from the roof's tip down to the floor: at each height, half the house's width. */
    private float[] rowY, rowHalf;
    /** At each row and each place along the rounding, half the width the outline still has there and how far from the middle in depth it lies. */
    private float[] halfThere, depthThere;
    /** At each row, how far the turned house reaches to either side, and where its front starts. */
    private float[] reach, near;
    /** At each row, the cosine and the sine of how far the house has turned there, which differ from row to row as it twists. */
    private float[] cosAt, sinAt;
    private Part leftWall, rightWall, leftRoof, rightRoof, front, back;

    SolidHouse(Shading shading) { this.shading = shading; }

    /** One side of the house: the rows it covers, from {@code first} on, and its corners, all sharp. */
    private static final class Part {
        final int first, rows;
        final float[] points, cuts;

        Part(int first, int rows) {
            this.first = first;
            this.rows = rows;
            points = new float[4 * rows];
            cuts = new float[2 * rows];
        }
    }

    /**
     * Draws the turned house on {@code painter}, already in the body {@code frame} ({@link BodyFrame#enter}), showing {@code
     * body} at rest: in a {@code soft} light shaded by {@code light}, else each side in one plain color.
     */
    void draw(Painter painter, BodyFrame frame, int body, boolean soft, HouseLight light) {
        measure(frame.shape().straight());
        turn(frame);
        HouseLight from = soft ? light : HouseLight.TOP_RIGHT;
        double aside = Math.toRadians(LIGHT_ASIDE * from.towardX());
        float contrast = soft ? Math.max(LEAST_CONTRAST, Shading.depth(light) / Shading.DEPTH) : 1;
        int dark = Colors.mix(body, Shading.SHADOW, DARK_DEPTH);
        if (soft) dark = Shading.farColor(dark, light);
        BentAxis axis = frame.shape().axis();
        // Each side takes one tone, by the way its middle faces.
        double walls = frame.turnAt((CasitaGeometry.EAVE_Y + CasitaGeometry.FLOOR_Y) / 2), slopes = frame.turnAt((CasitaGeometry.ROOF_TIP_Y + CasitaGeometry.EAVE_Y) / 2);
        for (int side = -1; side <= 1; side += 2) {
            Part wall = side < 0 ? leftWall : rightWall, roof = side < 0 ? leftRoof : rightRoof;
            if (placeWall(wall, side, axis)) fill(painter, frame, wall, toned(body, dark, contrast * facing(walls + side * Math.PI / 2, aside)), soft, light);
            float slope = ROOF_SHARE * facing(slopes + side * Math.PI / 2, aside) + ROOF_MORE;
            if (placeWall(roof, side, axis)) fill(painter, frame, roof, toned(body, dark, contrast * slope), soft, light);
        }
        double middle = frame.turnAt(0);
        for (int face = 1; face >= -1; face -= 2) {
            Part part = face > 0 ? front : back;
            if (!placeFace(part, face, axis)) continue;
            float facing = facing(face > 0 ? middle : middle + Math.PI, aside), most = FRONT_DARKEST / DARKER;
            if (facing < 0) facing = most * (float) Math.tanh(facing / most);
            fill(painter, frame, part, toned(body, dark, contrast * facing), soft, light);
        }
    }

    /** How much more a side turned {@code yaw} to the right of you faces the light {@code aside} to the right than the resting front does. */
    private static float facing(double yaw, double aside) { return (float) (Math.max(0, Math.cos(yaw - aside)) - Math.cos(aside)); }

    private static int toned(int body, int dark, float exactly) {
        float facing = Math.round(TONES * exactly) / (float) TONES;
        return facing >= 0 ? Colors.mix(body, 0xFFFFFFFF, LIGHTER * facing) : Colors.mix(body, dark, -DARKER * facing);
    }

    private void fill(Painter painter, BodyFrame frame, Part part, int color, boolean soft, HouseLight light) {
        if (soft) shading.fillPart(painter, frame, part.points, part.cuts, color, light);
        else painter.fillRoundedPolygon(part.points, part.cuts, color);
    }

    /** Reads the rows off {@code straight}, a shape that is not bent, unless they are its already. */
    private void measure(HouseShape straight) {
        if (straight == shape) return;
        shape = straight;
        float[] outline = straight.points();
        float[] ys = new float[outline.length / 2], halves = new float[outline.length / 2];
        int count = 0;
        for (int i = 0; i < outline.length; i += 2) {
            float x = outline[i], y = outline[i + 1];
            if (x < 0) continue;
            // The outline runs down its right side, then along the floor.
            if (count > 0 && y < ys[count - 1] + 1e-5f) {
                halves[count - 1] = Math.max(halves[count - 1], x);
                continue;
            }
            ys[count] = y;
            halves[count++] = x;
        }
        rowY = Arrays.copyOf(ys, count);
        rowHalf = Arrays.copyOf(halves, count);
        int eave = 1;
        while (eave < count - 2 && rowY[eave] < CasitaGeometry.EAVE_Y) eave++;
        leftRoof = new Part(0, eave + 1);
        rightRoof = new Part(0, eave + 1);
        leftWall = new Part(eave - 1, count - eave + 1);
        rightWall = new Part(eave - 1, count - eave + 1);
        front = new Part(0, count);
        back = new Part(0, count);
        cosAt = new float[count];
        sinAt = new float[count];
        reach = new float[count];
        near = new float[count];
        halfThere = new float[count * (ROUNDING_STEPS + 1)];
        depthThere = new float[count * (ROUNDING_STEPS + 1)];
        for (int row = 0, at = 0; row < count; row++) {
            float y = rowY[row], end = y < 0 ? -rowY[0] : rowY[count - 1];
            // How far along the rounding the outline still reaches this height.
            float last = SolidForm.alongAt(Math.max(SolidForm.shrunk(1), Math.abs(y) / end));
            for (int i = 0; i <= ROUNDING_STEPS; i++, at++) {
                float along = last * i / ROUNDING_STEPS, size = SolidForm.shrunk(along);
                halfThere[at] = size * halfAt(y / size, row);
                depthThere[at] = SolidForm.HALF_DEPTH - SolidForm.ROUNDING * (1 - along);
            }
        }
    }

    /** Finds {@link #reach} and {@link #near} at every row, turned there as far as {@code frame} says. */
    private void turn(BodyFrame frame) {
        for (int row = 0, at = 0; row < rowY.length; row++) {
            double turned = frame.turnAt(rowY[row]);
            cosAt[row] = (float) Math.cos(turned);
            sinAt[row] = (float) Math.sin(turned);
            float cos = Math.abs(cosAt[row]), sin = Math.abs(sinAt[row]), most = -Float.MAX_VALUE;
            for (int i = 0; i <= ROUNDING_STEPS; i++, at++) most = Math.max(most, halfThere[at] * cos + depthThere[at] * sin);
            float inward = SolidForm.shrunk(1 - cos), middle = SolidForm.HALF_DEPTH - SolidForm.ROUNDING * cos, swell = SolidForm.swell(rowHalf[row], cos, sin);
            reach[row] = most + swell;
            near[row] = Math.min(most, middle * sin - inward * halfAt(rowY[row] / inward, row) * cos) + swell;
        }
    }

    /** Half the unbent house's width at height {@code y}, between its rows, looked for from row {@code from} on. */
    private float halfAt(float y, int from) { return between(rowHalf, y, from); }

    /** What the rows' {@code widths} come to at height {@code y}, looked for from row {@code from} on. */
    private float between(float[] widths, float y, int from) {
        int below = Math.max(1, from);
        while (below > 1 && rowY[below - 1] > y) below--;
        while (below < rowY.length - 1 && rowY[below] < y) below++;
        return Easing.mix(widths[below - 1], widths[below], (y - rowY[below - 1]) / (rowY[below] - rowY[below - 1]));
    }

    /**
     * Writes the corners of the wall or slope on {@code side} of the house, -1 its left, 1 its right, and says whether it is
     * turned to you anywhere. Where the twist hides it at a row, it has no width there, at the edge it goes in at.
     */
    private boolean placeWall(Part part, int side, BentAxis axis) {
        boolean shows = false;
        for (int i = 0; i < part.rows; i++) {
            int row = part.first + i;
            // The left wall is out to the left while the front shows, and round to the right while the back does.
            float out = cosAt[row] > 0 ? side : -side;
            float inner = -reach[row];
            if (sinAt[row] * side < 0) {
                inner = Math.min(reach[row], near[row] + Math.min(UNDER, near[row] + reach[row]));
                shows = true;
            }
            put(part, i, -out * inner, out * reach[row], axis);
        }
        return shows;
    }

    /** Writes the corners of the front, {@code face} 1, or the back, -1, and says whether any of it shows. */
    private boolean placeFace(Part part, int face, BentAxis axis) {
        boolean shows = false;
        for (int row = 0; row < part.rows; row++) {
            boolean here = cosAt[row] * face > EDGE_ON;
            // It leaves over the side it turns to, so that is where it has no width once it is out of sight.
            float out = sinAt[row] * face >= 0 ? 1 : -1;
            put(part, row, out * (here ? near[row] : reach[row]), out * reach[row], axis);
            shows |= here;
        }
        return shows;
    }

    /** Writes row {@code i} of {@code part}, from {@code x} to {@code otherX}: down its right edge and up its left. */
    private void put(Part part, int i, float x, float otherX, BentAxis axis) {
        float y = rowY[part.first + i];
        put(part.points, i, Math.max(x, otherX), y, axis);
        put(part.points, 2 * part.rows - 1 - i, Math.min(x, otherX), y, axis);
    }

    /** How far the turned house last drawn reaches to either side of its axis at height {@code y}, before its bend. */
    float reachAt(float y) { return between(reach, y, 1); }

    /** The height of its roof's edge {@code out} from its axis, before its bend; NaN beyond its eaves. */
    float roofAt(float out) {
        int row = roofRow(out);
        if (row <= 0) return row < 0 ? Float.NaN : rowY[0];
        return Easing.mix(rowY[row - 1], rowY[row], (out - reach[row - 1]) / (reach[row] - reach[row - 1]));
    }

    /** How steeply that edge runs down outward. */
    float roofSlopeAt(float out) {
        int row = roofRow(out);
        return row <= 0 ? 0 : (rowY[row] - rowY[row - 1]) / (reach[row] - reach[row - 1]);
    }

    /** The first row of the roof that reaches {@code out}; -1 if none does. */
    private int roofRow(float out) {
        for (int row = 0; row < rowY.length && rowY[row] <= CasitaGeometry.EAVE_Y + EAVE_ROUNDING; row++) if (reach[row] >= out) return row;
        return -1;
    }

    private static void put(float[] part, int corner, float x, float y, BentAxis axis) {
        part[2 * corner] = axis.x(x, y);
        part[2 * corner + 1] = axis.y(x, y);
    }
}
