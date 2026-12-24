// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.screensaver;

import io.github.thomasschulze.casita.animation.Daylight;
import io.github.thomasschulze.casita.animation.MoonPhase;
import io.github.thomasschulze.casita.animation.SunPosition;
import io.github.thomasschulze.casita.animation.TimeOfYear;
import io.github.thomasschulze.casita.animation.Weather;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.IntSupplier;
import java.util.function.LongSupplier;
import me.jxl.kiosk.plugins.PluginHost;

/**
 * What is around the house in the screensaver: the weather, where the sun stands, which also lights the house in the
 * voice skin, the moon's phase, the time of year and whether music plays. It follows the weather entity, the sun entity and the media
 * player the user chose through Kiosk Satellite's entity events and reads those three entities and nothing else; the
 * phase and the time of year come from the clock. An entity a host refuses leaves the others followed; the plugin's log notes it once.
 *
 * <p>{@link #start}, {@link #configure}, {@link #onEvent} and {@link #stop} come on the plugin's worker. {@link
 * #weather()} and {@link #musicPlaying()} may be read from any thread, {@link #sun()}, {@link #moon()}
 * and {@link #timeOfYear} only from the thread of the clocks it was given.
 */
public final class Surroundings {
    /** The setting that names the weather entity, such as weather.home; empty for none. */
    static final String WEATHER_ENTITY_KEY = "weatherEntity";
    /** The setting that names the sun entity; empty for none. */
    static final String SUN_ENTITY_KEY = "sunEntity";
    /** The sun entity Home Assistant sets up by itself, followed unless the user chose another or none. */
    static final String DEFAULT_SUN_ENTITY_ID = "sun.sun";
    /** The setting that names the media player, such as media_player.living_room; empty for none. */
    static final String MUSIC_ENTITY_KEY = "musicEntity";
    /** Without the sun or the weather to tell, the night lasts from 19 until 7 o'clock on the device's clock. */
    static final int DUSK_HOUR = 19;
    static final int DAWN_HOUR = 7;
    private static final NightHours DARK = NightHours.between(DUSK_HOUR, DAWN_HOUR);

    private final EntityFeed<Weather> weather = new EntityFeed<>(
            new EntityChoice(WEATHER_ENTITY_KEY, "weather", ""), WeatherConditions::weatherOf, Weather.UNKNOWN,
            "This Kiosk Satellite cannot follow the weather entity, so the screensaver shows no weather.");
    private final EntityFeed<SunReading> sun = new EntityFeed<>(
            new EntityChoice(SUN_ENTITY_KEY, "sun", DEFAULT_SUN_ENTITY_ID), SunReading::of, SunReading.UNKNOWN,
            "This Kiosk Satellite cannot follow the sun entity, so the screensaver and the voice skin's light tell day from night by the weather or the clock.");
    private final EntityFeed<Boolean> music = new EntityFeed<>(
            new EntityChoice(MUSIC_ENTITY_KEY, "media_player", ""), Surroundings::isPlaying, Boolean.FALSE,
            "This Kiosk Satellite cannot follow the media player, so the screensaver does not dance to music.");
    /** In the order they are followed: a host that takes only so many entities refuses the last. */
    private final List<EntityFeed<?>> feeds = Arrays.asList(weather, sun, music);
    private final IntSupplier minuteOfDay;
    private final LongSupplier wallMillis;
    private final YearClock yearClock;

    /**
     * @param minuteOfDay the time of day, in minutes since local midnight, such as a {@link DeviceClock}
     * @param wallMillis the time now, in milliseconds since 1970 UTC, as {@link System#currentTimeMillis()} gives it
     */
    public Surroundings(IntSupplier minuteOfDay, LongSupplier wallMillis) {
        this.minuteOfDay = minuteOfDay;
        this.wallMillis = wallMillis;
        yearClock = new YearClock(wallMillis);
    }

    /** Starts following the chosen entities on {@code host}. Call it once the plugin starts, after {@link #configure}. */
    public void start(PluginHost host) {
        for (EntityFeed<?> feed : feeds) feed.start(host);
    }

    /** Follows the entities the settings now name; one that stays the same keeps what it said. */
    public void configure(Map<String, Object> settings) {
        for (EntityFeed<?> feed : feeds) feed.configure(settings);
    }

    /** Takes the chosen entities' states; every other event, such as one for an entity chosen before, is ignored. */
    public void onEvent(String event, Map<String, Object> payload) {
        for (EntityFeed<?> feed : feeds) feed.onEvent(event, payload);
    }

    /**
     * Forgets the host and what the entities said, but not which are chosen. Kiosk Satellite has already ended the
     * subscriptions, so they are not ended here; the next {@link #start} subscribes afresh.
     */
    public void stop() {
        for (EntityFeed<?> feed : feeds) feed.stop();
    }

    /** The weather to show now; {@link Weather#UNKNOWN} with no entity, before its first state or when that names no known condition. */
    public Weather weather() { return weather.current(); }

    /**
     * Where the sun stands now, from the best that is known: the sun entity if it says (see {@link SunReading}), else
     * the weather if it gives away day or night (sunny or clear at night), else the device's clock, by which it is dark
     * from {@link #DUSK_HOUR} until {@link #DAWN_HOUR}. Without the sun entity the sun is the {@link
     * SunPosition#typical typical} one of a day or a night.
     */
    public SunPosition sun() {
        Optional<SunPosition> told = sun.current().positionAt(wallMillis.getAsLong());
        if (told.isPresent()) return told.get();
        Optional<Daylight> guessed = weather.current().daylight();
        if (guessed.isPresent()) return SunPosition.typical(guessed.get());
        return SunPosition.typical(DARK.contains(minuteOfDay.getAsInt()) ? Daylight.NIGHT : Daylight.DAY);
    }

    /** The moon's phase now, as the north sees it: by the wall clock alone, whatever the entities say. */
    public MoonPhase moon() { return LunarCurve.phaseAt(wallMillis.getAsLong()); }

    /** The time of year by the device's date, as the north has it or, {@code inSouth}, the south. */
    public TimeOfYear timeOfYear(boolean inSouth) { return inSouth ? yearClock.south() : yearClock.north(); }

    /** Whether the media player plays now; false with no entity, before its first state or when it has none. */
    public boolean musicPlaying() { return music.current(); }

    /** Only Home Assistant's "playing" state plays; paused, idle, buffering, off and every other state do not. */
    private static Boolean isPlaying(EntityState player) {
        return "playing".equals(player.state());
    }
}
