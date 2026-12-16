// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.haeuschen.render;

import io.github.thomasschulze.haeuschen.animation.Easing;
import io.github.thomasschulze.haeuschen.animation.Pose;
import io.github.thomasschulze.haeuschen.animation.ShowFrame;
import io.github.thomasschulze.haeuschen.animation.Weather;

/**
 * Draws the screensaver: the night sky with its stars, moon and now and then a shooting star, a hill, and the house
 * on it as large as the voice skin draws it full screen, with its shadow. With weather the sky shows it: a blue day
 * sky with the sun when it is sunny, otherwise the night with clouds, fog, rain, snow, hail, wind or a storm, and a
 * snowy hill in snow. Stateless apart from the fixed sky.
 */
public final class NightScene {
    /** How far the house sways to either side, as a share of the screen padding around it. */
    static final float SWAY_SHARE = 0.5f;
    /** The shooting star's path, as shares of the screen: from the top right down to the left, over the roof. */
    private static final float STAR_FROM_X = 0.93f, STAR_FROM_Y = 0.05f, STAR_TO_X = 0.1f, STAR_TO_Y = 0.33f;
    private static final int STAR_TAIL_PIECES = 8;

    private final StarField stars = new StarField();
    private final DaySky day = new DaySky();
    private final WeatherLayers weather = new WeatherLayers();
    private final CasitaRenderer casita = new CasitaRenderer();

    /** Fills the box from 0, 0 to {@code width}, {@code height} with one frame of the screensaver. */
    public void draw(Painter painter, ShowFrame frame, CasitaStyle style, float width, float height) {
        Weather now = frame.weather();
        float seconds = frame.seconds();
        boolean sunny = now == Weather.SUNNY;
        if (sunny) {
            day.draw(painter, width, height, seconds);
        } else {
            painter.fillRoundRect(0, 0, width, height, 0, NightPalette.SKY);
            stars.draw(painter, width, height, seconds, WeatherLayers.starlight(now));
            if (frame.hasShootingStar()) drawShootingStar(painter, frame.shootingStar(), width, height);
        }
        weather.drawSky(painter, now, frame.lightning(), width, height, seconds);

        FigureFit fit = FigureFit.within(0, 0, width, height, FigureFit.FULL_SCREEN_PADDING);
        float house = fit.houseWidth();
        float centerX = fit.centerX() + frame.sway() * Math.min(width, height) * FigureFit.FULL_SCREEN_PADDING * SWAY_SHARE;
        float floor = fit.centerY() + CasitaGeometry.FLOOR_Y * house;
        drawHill(painter, width, height, floor, now);
        weather.drawBehindHouse(painter, now, width, height, seconds);
        drawShadow(painter, frame.pose(), centerX, floor, house, sunny ? WeatherPalette.DAY_SHADOW : NightPalette.SHADOW);
        casita.draw(painter, frame.pose(), style, centerX, fit.centerY(), house);
        weather.drawInFront(painter, now, frame.lightning(), width, height, seconds);
    }

    /** A wide, gentle hill whose top is the house's floor in the middle of the screen: green by day, white in snow. */
    private static void drawHill(Painter painter, float width, float height, float floor, Weather weather) {
        float half = 1.1f * width;
        float depth = Math.max(0.9f * width, 2.2f * (height - floor));
        float left = width / 2 - half, right = width / 2 + half;
        int hill = NightPalette.HILL, rim = NightPalette.HILL_RIM;
        if (weather == Weather.SUNNY) {
            hill = WeatherPalette.DAY_HILL;
            rim = WeatherPalette.DAY_HILL_RIM;
        } else if (weather == Weather.SNOW) {
            hill = WeatherPalette.SNOW_HILL;
            rim = WeatherPalette.SNOW_HILL_RIM;
        }
        painter.fillOval(left, floor, right, floor + depth, hill);
        painter.strokeArc(left, floor, right, floor + depth, 180, 180, Math.max(1, 0.003f * Math.min(width, height)), rim);
    }

    /** A soft shadow under the house's middle, smaller and fainter the higher it jumps. */
    private static void drawShadow(Painter painter, Pose pose, float centerX, float floor, float house, int shadow) {
        double radians = Math.toRadians(pose.tilt());
        float middleX = pose.offsetX() + CasitaGeometry.FLOOR_Y * (float) Math.sin(radians);
        float lift = -(pose.offsetY() + CasitaGeometry.FLOOR_Y * (1 - (float) Math.cos(radians)));
        float high = Easing.clamp01(lift / 0.3f);
        float halfWidth = 0.5f * house * (1 - 0.45f * high), halfHeight = 0.035f * house * (1 - 0.45f * high);
        float x = centerX + middleX * house;
        painter.fillOval(x - halfWidth, floor - halfHeight, x + halfWidth, floor + halfHeight, Colors.fade(shadow, 1 - 0.6f * high));
    }

    /** A bright head with a fading tail, fading in and out itself as it crosses. */
    private static void drawShootingStar(Painter painter, float progress, float width, float height) {
        float side = Math.min(width, height);
        float dx = (STAR_TO_X - STAR_FROM_X) * width, dy = (STAR_TO_Y - STAR_FROM_Y) * height;
        float length = (float) Math.hypot(dx, dy);
        float headX = STAR_FROM_X * width + dx * progress, headY = STAR_FROM_Y * height + dy * progress;
        float tail = 0.3f * side, glow = (float) Math.sqrt(Easing.bump(progress));
        for (int i = 0; i < STAR_TAIL_PIECES; i++) {
            float from = tail * i / STAR_TAIL_PIECES, to = tail * (i + 1) / STAR_TAIL_PIECES;
            int color = Colors.fade(NightPalette.SHOOTING_STAR, glow * (1 - i / (float) STAR_TAIL_PIECES) * 0.8f);
            painter.strokeLine(headX - dx / length * from, headY - dy / length * from, headX - dx / length * to, headY - dy / length * to,
                    0.008f * side * (1 - 0.7f * i / STAR_TAIL_PIECES), color);
        }
        painter.fillCircle(headX, headY, 0.009f * side, Colors.fade(NightPalette.SHOOTING_STAR, glow));
    }
}
