// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.nabucasa.render;

import io.github.thomasschulze.nabucasa.animation.Easing;
import io.github.thomasschulze.nabucasa.animation.ShowFrame;

/**
 * Draws the screensaver's show: by day a blue sky with the sun, at night a dark one with its stars, moon and now and
 * then a shooting star, and the house floating in it just as large and in the same place as the voice skin draws it
 * full screen. Sun and moon share one place top right (see {@link SkyBodyPlace}). The sky shows the weather as its
 * {@link WeatherLook} says: clouds, fog, rain, snow, hail, wind or a storm, which grey the day and dim the night.
 * Stateless apart from the fixed sky.
 */
public final class ShowScene {
    /** How far the house sways to either side, as a share of the screen padding around it. */
    static final float SWAY_SHARE = 0.5f;
    /** The shooting star's path, as shares of the screen: from the top, left of the moon, down to the left over the roof. */
    private static final float STAR_FROM_X = 0.72f, STAR_FROM_Y = 0.03f, STAR_TO_X = 0.08f, STAR_TO_Y = 0.33f;
    private static final int STAR_TAIL_PIECES = 8;

    private final StarField stars = new StarField();
    private final DaySky day = new DaySky();
    private final Sun sun = new Sun();
    private final Moon moon = new Moon();
    private final WeatherLayers weather = new WeatherLayers();
    private final NabuCasaRenderer nabuCasa = new NabuCasaRenderer();

    /** Fills the box from 0, 0 to {@code width}, {@code height} with one frame of the screensaver. */
    public void draw(Painter painter, ShowFrame frame, NabuCasaStyle style, float width, float height) {
        WeatherLook look = WeatherLook.of(frame.weather(), frame.daylight());
        float seconds = frame.seconds(), flash = frame.lightningFlash();
        SkyBodyPlace place = SkyBodyPlace.inCorner(width, height);
        if (look.day) {
            day.draw(painter, width, height, look.skyLight);
            sun.draw(painter, place, frame.skyBodyMotion(), Math.min(width, height), look.skyLight);
        } else {
            painter.fillRoundRect(0, 0, width, height, 0, NightPalette.SKY);
            stars.draw(painter, width, height, seconds, look.skyLight);
            moon.draw(painter, place, frame.skyBodyMotion(), look.skyLight);
            if (frame.hasShootingStar()) drawShootingStar(painter, frame.shootingStarProgress(), look.skyLight, width, height);
        }
        weather.drawSky(painter, look, flash, frame.lightningStrike(), width, height, seconds);

        float sway = frame.sway() * Math.min(width, height) * FigureFit.FULL_SCREEN_PADDING * SWAY_SHARE;
        FigureFit fit = FigureFit.within(0, 0, width, height, FigureFit.FULL_SCREEN_PADDING).shiftedBy(sway);
        weather.drawAround(painter, look, Layer.BEHIND_HOUSE, flash, width, height, seconds);
        nabuCasa.draw(painter, frame.pose(), style, fit);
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
