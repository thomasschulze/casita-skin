// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.nabucasa.render;

/**
 * The room KS's result panel leaves full screen, where the house goes while the panel shows. KS draws the panel over
 * a plugin skin without telling the plugin where, so these shares follow KS's own layout: in landscape the panel
 * stands at the right, at most 37.5 % of the width from its right edge, and keeps a gap to the left; in portrait it
 * fills the top half at most.
 */
public final class PanelClearance {
    /** In landscape, the share of the width left of the widest panel (images and videos), before the gap. */
    static final float LANDSCAPE_FREE_WIDTH = 0.625f;
    /** In portrait, where the tallest panel ends, as a share of the height. */
    static final float PORTRAIT_PANEL_BOTTOM = 0.5f;
    /** The gap KS keeps between its chat and the panel, in dp. */
    public static final int GAP_DP = 40;

    private PanelClearance() {}

    /**
     * The fit beside the panel in a {@code width} by {@code height} screen with {@code paddingFraction} as for
     * {@link FigureFit#within}. {@code gap} is {@link #GAP_DP} in the screen's pixels.
     */
    public static FigureFit besidePanel(float width, float height, float gap, float paddingFraction) {
        if (height > width) return FigureFit.within(0, height * PORTRAIT_PANEL_BOTTOM, width, height, paddingFraction);
        return FigureFit.within(0, 0, Math.max(0, width * LANDSCAPE_FREE_WIDTH - gap), height, paddingFraction);
    }
}
