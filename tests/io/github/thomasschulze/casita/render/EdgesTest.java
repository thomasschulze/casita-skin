// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Act;
import io.github.thomasschulze.casita.animation.ActStage;
import io.github.thomasschulze.casita.animation.CrashedCars;
import io.github.thomasschulze.casita.animation.ShowFrame;
import io.github.thomasschulze.casita.animation.SportsCar;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** What is left out as it lies beside the screen: the cars come from and go far beyond it, and the wreck rests with its tail there on narrow ones. */
public final class EdgesTest {
    public static void main(String[] args) {
        onlyWhatTouchesNoPixelIsHidden();
        ofTheCarsNothingBesideTheScreenIsPaintedAndAllElseStays();
        theSceneKeepsToItsOwnEdges();
        System.out.println("EdgesTest passed");
    }

    static void onlyWhatTouchesNoPixelIsHidden() {
        Edges edges = Edges.of(800);
        assert edges.hide(-9, 0) && edges.hide(800, 809) && edges.hide(-9, -1) && edges.hide(801, 809) : "up to the edge and beyond it";
        assert !edges.hide(-9, 0.01f) && !edges.hide(799.99f, 809) && !edges.hide(-9, 809) && !edges.hide(3, 4) : "over the edge, over both and on the screen";
        assert !Edges.NONE.hide(-1e9f, -1e8f) && !Edges.NONE.hide(1e8f, 1e9f) : "without edges nothing";
    }

    /** All through both acts with a car, on wide and narrow screens, by day and at sunset, the car, whoever is in it, its smoke and its glass are those very fills, in their order, that touch the screen. */
    static void ofTheCarsNothingBesideTheScreenIsPaintedAndAllElseStays() {
        for (Act act : new Act[] {Act.PIXELGUY_DRIVE_IN, Act.PIXELGUY_CRASH_TEST}) {
            List<ShowFrame> frames = new ActStage(act, new Random(5), 60).actFrames();
            for (int[] screen : new int[][] {{1280, 800}, {800, 1280}, {1024, 768}}) {
                int hidden = 0, cut = 0;
                for (ShowFrame frame : frames) {
                    FigureFit fit = ShowLayout.of(screen[0], screen[1]).houseAt(frame.sway());
                    for (SportsCar car : new SportsCar[] {frame.sportsCar(), frame.otherCar()}) {
                        for (PropLight light : new PropLight[] {PixelguyTest.PLAIN, SportsCarTest.SUNSET}) {
                            PixelguyTest.Cells all = SportsCarTest.draw(car, fit, light), seen = SportsCarTest.draw(car, fit, light, Edges.of(screen[0]));
                            List<String> onScreen = new ArrayList<>();
                            for (int i = 0; i < all.rects.size(); i++) if (all.rects.get(i)[2] > 0 && all.rects.get(i)[0] < screen[0]) onScreen.add(fill(all, i));
                            List<String> painted = new ArrayList<>();
                            for (int i = 0; i < seen.rects.size(); i++) painted.add(fill(seen, i));
                            assert painted.equals(onScreen) : act + " at " + frame.seconds() + " on " + screen[0] + "x" + screen[1] + ": " + painted.size() + " fills, " + onScreen.size() + " touch the screen: " + car;
                            if (painted.size() < all.rects.size()) hidden++;
                            if (painted.size() < all.rects.size() && !painted.isEmpty()) cut++;
                        }
                    }
                }
                assert hidden > 20 && cut > 5 : act + " on " + screen[0] + "x" + screen[1] + ": " + hidden + " cars not all on the screen, " + cut + " in part";
            }
        }
    }

    /** A fill with its place and all its colors. */
    private static String fill(PixelguyTest.Cells cells, int i) {
        float[] rect = cells.rects.get(i);
        return rect[0] + " " + rect[1] + " " + rect[2] + " " + rect[3] + " " + cells.calls.get(i);
    }

    /** Beyond the edges of its screen the scene paints neither car, and draws all else as without them. */
    static void theSceneKeepsToItsOwnEdges() {
        List<String> empty = SportsCarTest.scene(SportsCar.NONE, SportsCar.NONE, SportsCarTest.STYLE).calls;
        for (float x : new float[] {-2.2f, 2.2f}) {
            assert SportsCarTest.scene(CrashedCars.withDummy(x), CrashedCars.orange(x), SportsCarTest.STYLE).calls.equals(empty) : "at " + x;
            assert !SportsCarTest.scene(CrashedCars.withDummy(x / 4), SportsCar.NONE, SportsCarTest.STYLE).calls.equals(empty) : "seen at " + x / 4;
        }
    }
}
