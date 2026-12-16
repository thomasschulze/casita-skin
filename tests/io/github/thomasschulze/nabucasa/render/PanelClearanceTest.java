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

    static boolean same(FigureFit a, FigureFit b) {
        return a.centerX() == b.centerX() && a.centerY() == b.centerY() && a.houseWidth() == b.houseWidth();
    }

    static void landscapeKeepsLeftOfThePanel() {
        float width = 1280, height = 800, density = 2;
        FigureFit centered = PanelClearance.fullScreenFit(width, height, density, 0);
        FigureFit aside = PanelClearance.fullScreenFit(width, height, density, 1);
        // The widest panel starts 37.5 % of the width from the right, and KS keeps 40 dp before it.
        assert right(aside) <= width * 0.625f - 40 * density + 0.01f : right(aside);
        assert left(aside) >= -0.01f && top(aside) >= -0.01f && bottom(aside) <= height + 0.01f;
        assert right(centered) > width * 0.625f - 40 * density : "centered, the panel would cover it";
        assert aside.houseWidth() < centered.houseWidth() && aside.houseWidth() > 0 : "smaller, but still there";
        assert same(centered, FigureFit.within(0, 0, width, height, FigureFit.FULL_SCREEN_PADDING)) : "in place it is Voice Only's fit";
        assert PanelClearance.fullScreenFit(100, 90, 2, 1).houseWidth() == 0 : "no room, no house";
    }

    static void portraitKeepsBelowThePanel() {
        float width = 800, height = 1280;
        FigureFit aside = PanelClearance.fullScreenFit(width, height, 2, 1);
        assert top(aside) >= height * 0.5f - 0.01f : "the panel fills the top half at most";
        assert bottom(aside) <= height + 0.01f && left(aside) >= -0.01f && right(aside) <= width + 0.01f;
        assert Math.abs(aside.centerX() - width / 2) < 0.01f : "it stays centered across";
        assert same(aside, PanelClearance.fullScreenFit(width, height, 3, 1)) : "the gap is a landscape matter";
    }

    static void stepsAsideSmoothly() {
        FigureFit from = PanelClearance.fullScreenFit(1280, 800, 2, 0), to = PanelClearance.fullScreenFit(1280, 800, 2, 1);
        FigureFit half = PanelClearance.fullScreenFit(1280, 800, 2, 0.5f);
        assert Math.abs(half.centerX() - (from.centerX() + to.centerX()) / 2) < 0.01f;
        assert Math.abs(half.houseWidth() - (from.houseWidth() + to.houseWidth()) / 2) < 0.01f;
        assert same(PanelClearance.fullScreenFit(1280, 800, 2, 2), to) : "clamped";
        assert same(PanelClearance.fullScreenFit(1280, 800, 2, -1), from);
        assert same(from.towards(to, 1), to) && same(from.towards(to, 0), from);
    }
}
