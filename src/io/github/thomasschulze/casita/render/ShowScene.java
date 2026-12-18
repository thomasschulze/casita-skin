// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Easing;
import io.github.thomasschulze.casita.animation.ShowFrame;
import io.github.thomasschulze.casita.animation.SunPosition;

/**
 * Draws the screensaver's show: the sky as the sun's elevation colors it (see {@link SkyGradient}), from the dark
 * night through dawn, sunrise, day and noon to sunset and dusk; the sun climbing from the bottom edge to its place top
 * right and sinking again, orange near the horizon; at night and late in twilight the stars, the moon top right and now
 * and then a shooting star; and the house floating in it just as large and in the same place as the voice skin draws
 * it full screen. The sky shows the weather as its {@link WeatherLook} says: clouds, fog, rain, snow, hail, wind or a
 * storm, which grey the day and dim the night. Where each sits comes from its {@link ShowLayout}, kept until the
 * screen's size changes. Main thread only.
 */
public final class ShowScene {
    /** The shooting star's head's radius, as a share of the screen's shorter side. */
    static final float STAR_HEAD = 0.009f;
    private static final int STAR_TAIL_PIECES = 8;

    private final StarField stars = new StarField();
    private final Sun sun = new Sun();
    private final Moon moon = new Moon();
    private final WeatherLayers weather = new WeatherLayers();
    private final FigureRenderer casita;
    private ShowLayout layout;

    /** The show with the flat house in it. */
    public ShowScene() { this(new CasitaRenderer()); }

    /** The show with the house drawn by {@code figure}, flat or solid. */
    public ShowScene(FigureRenderer figure) {
        if (figure == null) throw new IllegalArgumentException("figure is required");
        this.casita = figure;
    }

    /** Fills the box from 0, 0 to {@code width}, {@code height} with one frame of the screensaver. */
    public void draw(Painter painter, ShowFrame frame, CasitaStyle style, float width, float height) {
        if (layout == null || !layout.isFor(width, height)) layout = ShowLayout.of(width, height);
        SunPosition sunPosition = frame.sun();
        WeatherLook look = WeatherLook.of(frame.weather(), sunPosition);
        float seconds = frame.seconds(), flash = frame.lightningFlash();
        SkyGradient sky = SkyGradient.at(sunPosition, look.skyLight);
        sky.draw(painter, width, height);
        float starlight = look.skyLight * sunPosition.starlight();
        if (starlight > 0) {
            SkyBodyPlace moonPlace = layout.moon();
            stars.draw(painter, width, height, seconds, starlight);
            moon.draw(painter, moonPlace, frame.skyBodyMotion(), starlight, sky.colorAt(moonPlace.centerY() / height));
            if (frame.hasShootingStar()) drawShootingStar(painter, layout, frame.shootingStarProgress(), starlight, width, height);
        }
        sun.draw(painter, layout.sunAt(sunPosition), sunPosition, frame.skyBodyMotion(), width, height, look.skyLight);
        weather.drawSky(painter, look, flash, frame.lightningStrike(), width, height, seconds);

        FigureFit fit = layout.houseAt(frame.sway());
        weather.drawAround(painter, look, Layer.BEHIND_HOUSE, flash, width, height, seconds);
        casita.draw(painter, frame.pose(), style, fit);
        weather.drawAround(painter, look, Layer.IN_FRONT, flash, width, height, seconds);
    }

    /** A bright head with a fading tail, fading in and out itself as it crosses, and dimmed like the stars by clouds. */
    private static void drawShootingStar(Painter painter, ShowLayout layout, float progress, float starlight, float width, float height) {
        float side = Math.min(width, height);
        float dx = layout.shootingStarRunX(), dy = layout.shootingStarRunY();
        float length = (float) Math.hypot(dx, dy);
        ShowLayout.Spot head = layout.shootingStarAt(progress);
        float headX = head.x(), headY = head.y();
        float tail = 0.3f * side, glow = starlight * (float) Math.sqrt(Easing.bump(progress));
        for (int i = 0; i < STAR_TAIL_PIECES; i++) {
            float from = tail * i / STAR_TAIL_PIECES, to = tail * (i + 1) / STAR_TAIL_PIECES;
            int color = Colors.fade(NightPalette.SHOOTING_STAR, glow * (1 - i / (float) STAR_TAIL_PIECES) * 0.8f);
            painter.strokeLine(headX - dx / length * from, headY - dy / length * from, headX - dx / length * to, headY - dy / length * to,
                    0.008f * side * (1 - 0.7f * i / STAR_TAIL_PIECES), color);
        }
        painter.fillCircle(headX, headY, STAR_HEAD * side, Colors.fade(NightPalette.SHOOTING_STAR, glow));
    }
}
