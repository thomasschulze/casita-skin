// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

/**
 * Where the house goes full screen while KS shows a result panel over the skin. KS draws the panel without telling
 * the plugin where, so these shares follow KS's own layout: in landscape the panel stands at the right, at most
 * 37.5 % of the width from its right edge, and keeps a gap to its left; in portrait it fills the top half at most.
 * <p>
 * Matches Kiosk Satellite 2026.12.24: app/lib/ui/assist/assist_panels.dart (panelTop, panelMaxPortrait,
 * chatRightInset) and assist_overlay.dart (_panel).
 */
public final class PanelClearance {
    /** In landscape, the share of the width left of the widest panel (images and videos), before the gap. */
    static final float LANDSCAPE_FREE_WIDTH = 0.625f;
    /** In portrait, where the tallest panel ends, as a share of the height. */
    static final float PORTRAIT_PANEL_BOTTOM = 0.5f;
    /** The gap KS keeps between its chat and the panel, in dp. */
    static final float GAP_DP = 40;

    private PanelClearance() {}

    /**
     * The house full screen in a {@code width} by {@code height} screen, {@code amountAside} of the way, 0 to 1, from
     * the middle to beside the panel, with Voice Only's padding. {@code pixelsPerDp} is the screen's density.
     */
    public static FigureFit fullScreenFit(float width, float height, float pixelsPerDp, float amountAside) {
        FigureFit centered = FigureFit.within(0, 0, width, height, FigureFit.FULL_SCREEN_PADDING);
        if (amountAside <= 0) return centered;
        return centered.towards(besidePanel(width, height, pixelsPerDp), amountAside);
    }

    /**
     * How far the house's middle moves to the right as it steps fully aside, in widths of the house in place (it
     * shrinks on the way): left, so below 0, in landscape, about 0 in portrait.
     */
    public static float asideAcross(float width, float height, float pixelsPerDp) {
        return fullScreenFit(width, height, pixelsPerDp, 0).housesAcrossTo(fullScreenFit(width, height, pixelsPerDp, 1));
    }

    /** How far the house's middle moves down as it steps fully aside, as {@link #asideAcross} measures it. */
    public static float asideDown(float width, float height, float pixelsPerDp) {
        return fullScreenFit(width, height, pixelsPerDp, 0).housesDownTo(fullScreenFit(width, height, pixelsPerDp, 1));
    }

    /** The fit beside the panel: left of it in landscape, below it in portrait, where the gap does not apply. */
    static FigureFit besidePanel(float width, float height, float pixelsPerDp) {
        if (height > width) {
            return FigureFit.within(0, height * PORTRAIT_PANEL_BOTTOM, width, height, FigureFit.FULL_SCREEN_PADDING);
        }
        float right = Math.max(0, width * LANDSCAPE_FREE_WIDTH - GAP_DP * pixelsPerDp);
        return FigureFit.within(0, 0, right, height, FigureFit.FULL_SCREEN_PADDING);
    }
}
