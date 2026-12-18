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
 * storm, which grey the day and dim the night. Stateless apart from the fixed sky.
 */
public final class ShowScene {
    /** How far the house sways to either side, as a share of the screen padding around it. */
    static final float SWAY_SHARE = 0.5f;
    /** The shooting star's path, as shares of the screen: from the top, left of the moon, down to the left over the roof. */
    private static final float STAR_FROM_X = 0.72f, STAR_FROM_Y = 0.03f, STAR_TO_X = 0.08f, STAR_TO_Y = 0.33f;
    private static final int STAR_TAIL_PIECES = 8;

    private final StarField stars = new StarField();
    private final Sun sun = new Sun();
    private final Moon moon = new Moon();
    private final WeatherLayers weather = new WeatherLayers();
    private final CasitaRenderer casita = new CasitaRenderer();

    /** Fills the box from 0, 0 to {@code width}, {@code height} with one frame of the screensaver. */
    public void draw(Painter painter, ShowFrame frame, CasitaStyle style, float width, float height) {
        SunPosition sunPosition = frame.sun();
        WeatherLook look = WeatherLook.of(frame.weather(), sunPosition);
        float seconds = frame.seconds(), flash = frame.lightningFlash();
        SkyGradient sky = SkyGradient.at(sunPosition, look.skyLight);
        sky.draw(painter, width, height);
        float starlight = look.skyLight * sunPosition.starlight();
        if (starlight > 0) {
            SkyBodyPlace corner = SkyBodyPlace.inCorner(width, height);
            stars.draw(painter, width, height, seconds, starlight);
            moon.draw(painter, corner, frame.skyBodyMotion(), starlight, sky.colorAt(corner.centerY() / height));
            if (frame.hasShootingStar()) drawShootingStar(painter, frame.shootingStarProgress(), starlight, width, height);
        }
        sun.draw(painter, sunPosition, frame.skyBodyMotion(), width, height, look.skyLight);
        weather.drawSky(painter, look, flash, frame.lightningStrike(), width, height, seconds);

        float sway = frame.sway() * Math.min(width, height) * FigureFit.FULL_SCREEN_PADDING * SWAY_SHARE;
        FigureFit fit = FigureFit.within(0, 0, width, height, FigureFit.FULL_SCREEN_PADDING).shiftedBy(sway);
        weather.drawAround(painter, look, Layer.BEHIND_HOUSE, flash, width, height, seconds);
        casita.draw(painter, frame.pose(), style, fit);
        weather.drawAround(painter, look, Layer.IN_FRONT, flash, width, height, seconds);
    }

    /** A bright head with a fading tail, fading in and out itself as it crosses, and dimmed like the stars by clouds. */
    private static void drawShootingStar(Painter painter, float progress, float starlight, float width, float height) {
        float side = Math.min(width, height);
        float dx = (STAR_TO_X - STAR_FROM_X) * width, dy = (STAR_TO_Y - STAR_FROM_Y) * height;
        float length = (float) Math.hypot(dx, dy);
        float headX = STAR_FROM_X * width + dx * progress, headY = STAR_FROM_Y * height + dy * progress;
        float tail = 0.3f * side, glow = starlight * (float) Math.sqrt(Easing.bump(progress));
        for (int i = 0; i < STAR_TAIL_PIECES; i++) {
            float from = tail * i / STAR_TAIL_PIECES, to = tail * (i + 1) / STAR_TAIL_PIECES;
            int color = Colors.fade(NightPalette.SHOOTING_STAR, glow * (1 - i / (float) STAR_TAIL_PIECES) * 0.8f);
            painter.strokeLine(headX - dx / length * from, headY - dy / length * from, headX - dx / length * to, headY - dy / length * to,
                    0.008f * side * (1 - 0.7f * i / STAR_TAIL_PIECES), color);
        }
        painter.fillCircle(headX, headY, 0.009f * side, Colors.fade(NightPalette.SHOOTING_STAR, glow));
    }
}
