// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.ShowFrame;
import io.github.thomasschulze.casita.animation.SunPosition;

/**
 * Draws the screensaver's show: the sky as the sun's elevation colors it (see {@link SkyGradient}), from the dark
 * night through dawn, sunrise, day and noon to sunset and dusk; the sun climbing from the bottom edge to its place top
 * right and sinking again, red gold near the horizon, where its light spreads wide (see {@link HorizonGlow}); at night
 * and late in twilight the stars, the moon in its phase top right and now and then a shooting star; and the house floating in it just as large and in the same place as the voice skin draws
 * it full screen, lit by its sky if the style has a soft light (see {@link SkyLight}), with Pixelguy in front of it while
 * one of his acts plays ({@link PixelguyRenderer}), his rope, his parachute or the sparks of his spell behind him
 * ({@link RopeRenderer}, {@link ParachuteRenderer}, {@link SpellRenderer}), or his sports car, and in front of that another one ({@link SportsCarRenderer}). The sky shows the weather as
 * its {@link WeatherLook} says: clouds, always a far bank of them low on the horizon, fog, rain, snow, hail, wind or a
 * storm, which grey the day and dim the night; the sun's light lies over the clouds that drift before it (see {@link
 * Sun#drawThroughClouds}). What the weather leaves on the house, on what stands before it and on the glass is drawn right after each (see {@link
 * AllTraces}). Where each sits comes from its {@link ShowLayout}, kept until the
 * screen's size changes. The colors the sun gives the sky, the clouds and the house follow it in {@link SunStep steps}
 * (see {@link SteppedSky}), while the sun's disc and its glow on the horizon move on smoothly. Main thread only.
 */
public final class ShowScene {
    private final StarField stars = new StarField();
    private final HorizonGlow horizonGlow = new HorizonGlow();
    private final Sun sun = new Sun();
    private final Moon moon = new Moon();
    private final ShootingStar shootingStar = new ShootingStar();
    private final WeatherLayers weather = new WeatherLayers();
    private final CasitaRenderer casita = new CasitaRenderer();
    private final PixelguyRenderer pixelguy = new PixelguyRenderer();
    private final RopeRenderer rope = new RopeRenderer();
    private final ParachuteRenderer parachute = new ParachuteRenderer();
    private final SpellRenderer spell = new SpellRenderer();
    private final SportsCarRenderer sportsCar = new SportsCarRenderer(SpriteSurface.Kind.SPORTS_CAR);
    private final SportsCarRenderer otherCar = new SportsCarRenderer(SpriteSurface.Kind.OTHER_CAR);
    private final AllTraces traces = new AllTraces();
    private final SteppedSky colors = new SteppedSky();
    private ShowLayout layout;

    /** Fills the box from 0, 0 to {@code width}, {@code height} with one frame of the screensaver. */
    public void draw(Painter painter, ShowFrame frame, CasitaStyle style, float width, float height) {
        if (layout == null || !layout.screen().isSized(width, height)) layout = ShowLayout.of(width, height);
        Screen screen = layout.screen();
        SunPosition sunPosition = frame.sun();
        float flash = frame.lightningFlash();
        colors.update(sunPosition, frame.weather(), frame.timeOfYear(), layout, flash);
        WeatherLook look = colors.look();
        SkyGradient sky = colors.sky();
        sky.draw(painter, width, height);
        SkyBodyPlace sunPlace = layout.sunAt(sunPosition);
        horizonGlow.draw(painter, sunPlace, sunPosition, screen, look.skyLight);
        float starlight = look.skyLight * sunPosition.starlight();
        if (starlight > 0) {
            SkyBodyPlace moonPlace = layout.moon();
            stars.draw(painter, screen, frame.seconds(), starlight, moonPlace);
            moon.draw(painter, moonPlace, frame.moon(), frame.skyBodyMotion(), starlight);
            if (frame.hasShootingStar()) shootingStar.draw(painter, layout, frame.shootingStarProgress(), starlight);
        }
        sun.draw(painter, sunPlace, sunPosition, frame.skyBodyMotion(), screen, look.skyLight);
        weather.drawClouds(painter, screen, frame, colors);
        sun.drawThroughClouds(painter, sunPlace, sunPosition, frame.skyBodyMotion(), screen, look.skyLight);
        weather.drawBankAndWind(painter, screen, frame, colors);

        FigureFit fit = layout.houseAt(frame.sway());
        HouseLight light = SkyLight.at(colors.sun(), layout, fit, sky, look.skyLight, flash);
        weather.drawAround(painter, screen, frame, colors, Layer.BEHIND_HOUSE);
        casita.draw(painter, frame.pose(), style, fit, light);
        boolean traced = traces.prepare(frame, colors);
        if (traced) traces.onHouse(painter, frame, casita.surface(frame.pose(), fit));
        // As the light falls on the house at rest, so the bands of light on a sprite's cells hold still while it sways.
        PropLight still = PropLight.of(style, SkyLight.at(colors.sun(), layout, layout.houseAt(0), sky, look.skyLight, flash));
        if (frame.rope().showing()) {
            rope.draw(painter, frame.rope(), fit, still);
            if (traced) traces.onRope(painter, frame, fit);
        }
        if (frame.parachute().showing()) {
            parachute.draw(painter, frame.parachute(), fit, still);
            if (traced) traces.onSprite(painter, frame, parachute.surface());
        }
        if (frame.spell().showing()) spell.draw(painter, frame.spell(), fit);
        if (frame.pixelguy().showing()) {
            pixelguy.draw(painter, frame.pixelguy(), frame.pose(), fit, still);
            if (traced) traces.onSprite(painter, frame, pixelguy.surface());
        }
        if (frame.sportsCar().showing()) {
            sportsCar.draw(painter, frame.sportsCar(), fit, still);
            if (traced) traces.onSprite(painter, frame, sportsCar.surface());
        }
        if (frame.otherCar().showing()) {
            otherCar.draw(painter, frame.otherCar(), fit, still);
            if (traced) traces.onSprite(painter, frame, otherCar.surface());
        }
        weather.drawAround(painter, screen, frame, colors, Layer.IN_FRONT);
        if (traced) traces.onGlass(painter, frame, screen, layout.houseAt(0));
    }
}
