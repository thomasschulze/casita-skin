// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.nabucasa.render;

public final class PanelClearanceTest {
    public static void main(String[] args) {
        landscapeKeepsLeftOfThePanel();
        portraitKeepsBelowThePanel();
        stepsAsideSmoothly();
        System.out.println("PanelClearanceTest passed");
    }

    /** The figure's edges: sound waves, bubbles and z's included, as FigureFit places it. */
    static float left(FigureFit fit) { return fit.centerX() - fit.houseWidth() * NabuCasaGeometry.FIGURE_WIDTH / 2; }
    static float right(FigureFit fit) { return fit.centerX() + fit.houseWidth() * NabuCasaGeometry.FIGURE_WIDTH / 2; }
    static float top(FigureFit fit) {
        return fit.centerY() - NabuCasaGeometry.FIGURE_DROP * fit.houseWidth() - fit.houseWidth() * NabuCasaGeometry.FIGURE_HEIGHT / 2;
    }
    static float bottom(FigureFit fit) {
        return fit.centerY() - NabuCasaGeometry.FIGURE_DROP * fit.houseWidth() + fit.houseWidth() * NabuCasaGeometry.FIGURE_HEIGHT / 2;
    }

    static void landscapeKeepsLeftOfThePanel() {
        float width = 1280, height = 800, gap = 80;
        FigureFit centered = FigureFit.within(0, 0, width, height, FigureFit.FULL_SCREEN_PADDING);
        FigureFit aside = PanelClearance.besidePanel(width, height, gap, FigureFit.FULL_SCREEN_PADDING);
        // The widest panel starts 37.5 % of the width from the right, KS keeps the gap before it.
        assert right(aside) <= width * 0.625f - gap + 0.01f : right(aside);
        assert left(aside) >= -0.01f && top(aside) >= -0.01f && bottom(aside) <= height + 0.01f;
        assert right(centered) > width * 0.625f - gap : "centered, the panel would cover it";
        assert aside.houseWidth() < centered.houseWidth() && aside.houseWidth() > 0 : "smaller, but still there";
        assert PanelClearance.besidePanel(100, 90, 80, FigureFit.FULL_SCREEN_PADDING).houseWidth() == 0 : "no room, no house";
    }

    static void portraitKeepsBelowThePanel() {
        float width = 800, height = 1280;
        FigureFit aside = PanelClearance.besidePanel(width, height, 80, FigureFit.FULL_SCREEN_PADDING);
        assert top(aside) >= height * 0.5f - 0.01f : "the panel fills the top half at most";
        assert bottom(aside) <= height + 0.01f && left(aside) >= -0.01f && right(aside) <= width + 0.01f;
        assert Math.abs(aside.centerX() - width / 2) < 0.01f : "it stays centered across";
    }

    static void stepsAsideSmoothly() {
        FigureFit from = FigureFit.within(0, 0, 1280, 800, FigureFit.FULL_SCREEN_PADDING);
        FigureFit to = PanelClearance.besidePanel(1280, 800, 80, FigureFit.FULL_SCREEN_PADDING);
        FigureFit start = from.towards(to, 0), end = from.towards(to, 1), half = from.towards(to, 0.5f);
        assert start.centerX() == from.centerX() && start.houseWidth() == from.houseWidth();
        assert end.centerX() == to.centerX() && end.centerY() == to.centerY() && end.houseWidth() == to.houseWidth();
        assert Math.abs(half.centerX() - (from.centerX() + to.centerX()) / 2) < 0.01f;
        assert from.towards(to, 2).houseWidth() == to.houseWidth() && from.towards(to, -1).houseWidth() == from.houseWidth() : "clamped";
    }
}
