// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

/**
 * One of the house's legs on the drawing, from its hip to its ankle, both looks share: where its knee goes, bending
 * out ahead where the leg is longer than the way down, and how thigh, shin and white sock are stroked. Reused frame
 * after frame. Main thread only.
 */
final class BentLeg {
    /** How much thicker than the leg the sock is drawn. */
    static final float SOCK_WIDTH_SHARE = 1.1f;

    private float hipX, hipY, kneeX, kneeY, ankleX, ankleY;

    /**
     * Runs the leg from {@code hipX}, {@code hipY} to {@code ankleX}, {@code ankleY}, {@code length} long: where the way
     * is shorter, the knee bends out to the side {@code ahead} points to, -1 left or 1 right; only its sign counts.
     */
    void reach(float hipX, float hipY, float ankleX, float ankleY, float length, float ahead) {
        this.hipX = hipX;
        this.hipY = hipY;
        this.ankleX = ankleX;
        this.ankleY = ankleY;
        float dx = ankleX - hipX, dy = ankleY - hipY;
        float reach = (float) Math.hypot(dx, dy);
        float midX = (hipX + ankleX) / 2, midY = (hipY + ankleY) / 2;
        if (reach < length && reach > 1e-6f) {
            // The knee bends out ahead, to the side of the leg the shoe points to.
            float bend = (float) Math.sqrt(length * length - reach * reach) / 2;
            float normalX = -dy / reach, normalY = dx / reach;
            if (normalX * ahead < 0) { normalX = -normalX; normalY = -normalY; }
            midX += bend * normalX;
            midY += bend * normalY;
        }
        kneeX = midX;
        kneeY = midY;
    }

    /** Thigh and shin {@code width} thick in {@code color}, a sock {@code sockLength} up from the ankle in {@code sockColor}. */
    void draw(Painter painter, float width, float sockLength, int color, int sockColor) {
        painter.strokeLine(hipX, hipY, kneeX, kneeY, width, color);
        painter.strokeLine(kneeX, kneeY, ankleX, ankleY, width, color);
        float shin = (float) Math.hypot(ankleX - kneeX, ankleY - kneeY);
        if (shin > 1e-6f) {
            float sock = Math.min(sockLength, shin) / shin;
            painter.strokeLine(ankleX + (kneeX - ankleX) * sock, ankleY + (kneeY - ankleY) * sock,
                    ankleX, ankleY, width * SOCK_WIDTH_SHARE, sockColor);
        }
    }
}
