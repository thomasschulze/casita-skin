// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Easing;
import io.github.thomasschulze.casita.animation.Pose;
import io.github.thomasschulze.casita.animation.Skateboard;

/**
 * Where weather meets the house as it was just drawn: along its roof's edge, on its front, off its eaves and on what it
 * stands on. {@link CasitaRenderer#surface} places it anew for every frame that asks. Its places are in the scene, in house
 * widths around the house's resting middle ({@link BodyFrame#enterScene}); {@link #px} and {@link #py} take them to the
 * screen. Main thread only.
 */
final class HouseSurface {
    /** How far beside its middle the deck still catches what falls, and how high the board's top lies over its deck. */
    private static final float DECK_HALF = BoardView.HALF_LENGTH - 0.02f, DECK_TOP = 0.012f;

    private final SolidHouse solid;
    private Pose pose;
    private BodyFrame body;
    private BentAxis axis;
    /** The outline of the house, bent, where it is not turned. */
    private float[] outline;
    private float centerX, centerY, unit, cell;
    private float edgeX, edgeY, alongX, alongY;
    private float slopeOver;

    /** For the house whose turned form {@code solid} draws. */
    HouseSurface(SolidHouse solid) { this.solid = solid; }

    /** Places it on the house in {@code pose}, whose {@code body} was drawn where {@code fit} says. */
    void place(Pose pose, FigureFit fit, BodyFrame body) {
        this.pose = pose;
        centerX = fit.centerX();
        centerY = fit.centerY();
        unit = fit.houseWidth();
        this.body = body;
        axis = body.shape().axis();
        outline = body.shape().points();
        cell = PixelCasita.opacity(pose.pixelation()) >= 0.5f ? 1f / PixelCasita.cellsAcross(pose.pixelation()) : 0;
    }

    Pose pose() { return pose; }
    /** The house's width on the screen, and a place in the scene there. */
    float unit() { return unit; }
    float px(float x) { return centerX + x * unit; }
    float py(float y) { return centerY + y * unit; }

    /** How large the cells of Pixel Casita are, in house widths; 0 while the house is smooth. */
    float cell() { return cell; }

    /**
     * Finds the edge of the roof over the body's {@code x}, on a turned house over that far from the middle of what shows,
     * for {@link #edgeX} to {@link #alongY}. False beside the house.
     */
    boolean roofAt(float x) {
        if (solid()) {
            float y = solid.roofAt(Math.abs(x));
            if (Float.isNaN(y)) return false;
            float slope = Math.signum(x) * solid.roofSlopeAt(Math.abs(x));
            float bentX = axis.x(x, y), bentY = axis.y(x, y), step = 0.01f;
            edge(bentX, bentY, axis.x(x + step, y + step * slope), axis.y(x + step, y + step * slope));
            return true;
        }
        float y = topOver(x);
        if (y == Float.MAX_VALUE) return false;
        edge(x, y, x + 1, y + slopeOver);
        return true;
    }

    /** As {@link #roofAt}, but counted along the roof wherever a bend or a turn has taken it: {@code out} is 0 at its tip and 0.5 to either side at its eaves. */
    boolean overRoof(float out) { return roofAt(wide() * out + swayAt(out)); }

    /** How far a bend takes the roof's edge aside there, 0 on a turned house, whose roof {@link #roofAt} takes unbent. */
    float swayAt(float out) {
        if (solid()) return 0;
        float y = Easing.mix(CasitaGeometry.ROOF_TIP_Y, CasitaGeometry.EAVE_Y, Math.min(1, 2 * Math.abs(out)));
        return axis.x(out, y) - out;
    }

    /** Whether anything lands on the edge {@link #roofAt} found: not where it is turned over, as upside down, when the house turns its floor up. */
    boolean catches() { return alongX > 0; }

    private boolean solid() { return body.turned() && cell == 0; }

    /** Keeps the edge at one point of the bent body, running toward the other, as the house leans and is squashed. */
    private void edge(float x, float y, float towardX, float towardY) {
        edgeX = body.drawnX(x, y);
        edgeY = body.drawnY(x, y);
        float dx = body.drawnX(towardX, towardY) - edgeX, dy = body.drawnY(towardX, towardY) - edgeY, length = (float) Math.hypot(dx, dy);
        alongX = dx / length;
        alongY = dy / length;
    }

    /** The edge {@link #roofAt} found, in the scene, and the unit vector along it to the house's right; out of the house is {@code alongY}, {@code -alongX}. */
    float edgeX() { return edgeX; }
    float edgeY() { return edgeY; }
    float alongX() { return alongX; }
    float alongY() { return alongY; }

    /** Where the body's point {@code x}, {@code y} on the house's front lies in the scene, going with it as the house turns. */
    float frontX(float x, float y) { return bodyX(body.acrossOnFront(x, y), y); }
    float frontY(float x, float y) { return bodyY(body.acrossOnFront(x, y), y); }

    /** How wide the front looks at height {@code y}: 1 facing you, 0 edge-on, less turned away. */
    float frontWidth(float y) { return body.frontWidth(y); }

    /** How far under the roof's edge the front's point {@code x}, {@code y} lies in the body, on a house that is not turned; less than 0 outside. */
    float underRoof(float x, float y) {
        float bentX = axis.x(x, y), bentY = axis.y(x, y);
        float top = topOver(bentX);
        return top == Float.MAX_VALUE ? -1 : bentY - top;
    }

    /** Where the outline's top lies over the bent body's {@code x}, with how steeply it runs down there in {@link #slopeOver}; {@code MAX_VALUE} beside it. */
    float topOver(float x) {
        float y = Float.MAX_VALUE;
        for (int i = 0, n = outline.length, j = n - 2; i < n; j = i, i += 2) {
            float ax = outline[j], bx = outline[i];
            if ((x < ax) == (x < bx)) continue;
            float slope = (outline[i + 1] - outline[j + 1]) / (bx - ax), at = outline[j + 1] + slope * (x - ax);
            if (at >= y) continue;
            y = at;
            slopeOver = slope;
        }
        return y;
    }

    /** How far the house reaches to either side at height {@code y}, unbent. */
    float reachAt(float y) { return solid() ? solid.reachAt(y) : 0.5f; }

    /** How wide it looks at its eaves, 1 for a house that is not turned. */
    float wide() { return reachAt(CasitaGeometry.EAVE_Y) / 0.5f; }

    /** Where the point {@code x}, {@code y} of what shows of the house, unbent, lies in the scene. */
    float bodyX(float x, float y) { return body.drawnX(axis.x(x, y), axis.y(x, y)); }
    float bodyY(float x, float y) { return body.drawnY(axis.x(x, y), axis.y(x, y)); }

    /** Where in the scene the body's own point {@code x}, {@code y}, bend and all, is drawn. */
    float drawnX(float x, float y) { return body.drawnX(x, y); }
    float drawnY(float x, float y) { return body.drawnY(x, y); }

    /** Whether it stands more or less on its floor, not over on its side or its roof. */
    boolean upright() { return Math.cos(Math.toRadians(pose.tilt())) > 0.5; }

    /** Whether the house stands on the deck of a level skateboard. */
    boolean onDeck() {
        Skateboard board = pose.skateboard();
        return board.visibility() > 0.95f && Math.abs(board.tilt()) < 4 && Math.abs(board.roll() - Math.round(board.roll())) < 0.02f && Math.abs(board.offsetY()) < 0.02f;
    }

    /** What lies under {@code x} in the scene: the floor, or the deck it stands on. */
    float ground(float x) {
        Skateboard board = pose.skateboard();
        return CasitaGeometry.FLOOR_Y - (onDeck() && Math.abs(x - board.offsetX()) < DECK_HALF ? board.deckHeight() + DECK_TOP : 0);
    }
}
