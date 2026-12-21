// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.screensaver;

import io.github.thomasschulze.casita.animation.Daylight;
import io.github.thomasschulze.casita.animation.MoonPhase;
import io.github.thomasschulze.casita.animation.SunPosition;
import io.github.thomasschulze.casita.animation.Weather;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** What the three entities say together; {@link EntityFeedTest} covers how each is followed. */
public final class SurroundingsTest {
    static final String WEATHER = "weather.home", SUN = "sun.sun", MUSIC = "media_player.kitchen";

    /** Surroundings that follow one entity of each kind and hear their states as Kiosk Satellite sends them. */
    static final class Told {
        final EntityFeedTest.Host host;
        /** The device's time of day, midnight unless a test sets it. */
        int minute;
        /** The wall clock, in milliseconds since 1970 UTC. */
        long wallMillis;
        final Surroundings surroundings = new Surroundings(() -> minute, () -> wallMillis);

        Told() { this(new EntityFeedTest.Host()); }

        Told(EntityFeedTest.Host host) {
            this.host = host;
            surroundings.configure(settings());
            surroundings.start(host);
        }

        void weather(String state) { hear(WEATHER, EntityFeedTest.state("available", state)); }
        void sun(String state) { hear(SUN, EntityFeedTest.state("available", state)); }
        void music(String state) { hear(MUSIC, EntityFeedTest.state("available", state)); }
        void hear(String entity, Map<String, Object> payload) { surroundings.onEvent("ks.ha.entity." + entity, payload); }
        Daylight daylight() { return surroundings.sun().daylight(); }
    }

    public static void main(String[] args) {
        theSunComesFromItsEntityThenTheWeatherThenTheClock();
        theSunEntityOverrulesEveryWeather();
        onlySunnyAndClearNightTellTheTimeOfDay();
        withoutSunOrWeatherItIsDarkFromSevenToSeven();
        followsSunSunUnlessChosenOtherwise();
        takesOnlyEntitiesOfEachSettingsDomain();
        readsTheWeather();
        theMoonFollowsTheWallClockAlone();
        musicPlaysOnlyWhilePlaying();
        oneRefusedEntityLeavesTheOthersFollowed();
        stopForgetsWhatTheEntitiesSaid();
        subscribesToWeatherSunAndMusicInThatOrder();
        System.out.println("SurroundingsTest passed");
    }

    /** Settings that choose an entity of each kind. */
    static Map<String, Object> settings() {
        Map<String, Object> settings = new HashMap<>();
        settings.put(Surroundings.WEATHER_ENTITY_KEY, WEATHER);
        settings.put(Surroundings.SUN_ENTITY_KEY, SUN);
        settings.put(Surroundings.MUSIC_ENTITY_KEY, MUSIC);
        return settings;
    }

    /** What new surroundings ask of the host when they start with {@code settings}. */
    static List<String> callsWith(Map<String, Object> settings) {
        EntityFeedTest.Host host = new EntityFeedTest.Host();
        Surroundings surroundings = new Surroundings(() -> 0, () -> 0L);
        surroundings.configure(settings);
        assert host.calls.isEmpty() : "nothing before start";
        surroundings.start(host);
        return host.calls;
    }

    /** One pair of surroundings all along, so each source takes over from the last as soon as it can or must. */
    static void theSunComesFromItsEntityThenTheWeatherThenTheClock() {
        Told told = new Told();
        told.minute = 12 * 60;
        told.wallMillis = SunReadingTest.SNAPSHOT_MILLIS;
        told.weather("clear-night");
        told.hear(SUN, SunReadingTest.payload(SunReadingTest.SNAPSHOT_MILLIS));
        SunPosition before = told.surroundings.sun();
        assert Math.abs(before.elevation() - SunReadingTest.SNAPSHOT_ELEVATION) < 0.01 && before.isRising() : "where its attributes place it: " + before;
        told.wallMillis = SunReadingTest.at("2026-12-18T11:06:52Z");
        SunPosition noon = told.surroundings.sun();
        assert noon.elevation() > 10 && noon.daylight() == Daylight.DAY : "moves on by the wall clock, whatever the weather says: " + noon;

        told.hear(SUN, EntityFeedTest.state("unavailable", "above_horizon"));
        assert told.surroundings.sun() == SunPosition.TYPICAL_NIGHT : "without the sun entity, clear-night says night";
        told.minute = 16 * 60 + 30;
        assert told.surroundings.sun() == SunPosition.TYPICAL_NIGHT : "a winter afternoon too";
        told.minute = 21 * 60;
        told.weather("sunny");
        assert told.surroundings.sun() == SunPosition.TYPICAL_DAY : "sunny says day, a long summer evening";

        told.weather("cloudy");
        assert told.surroundings.sun() == SunPosition.TYPICAL_NIGHT : "cloudy says neither, so the clock decides";
        told.minute = 9 * 60;
        assert told.surroundings.sun() == SunPosition.TYPICAL_DAY;
        told.sun("below_horizon");
        assert told.surroundings.sun() == SunPosition.TYPICAL_NIGHT : "the sun entity is back: with only its state, a typical night";
    }

    static void theSunEntityOverrulesEveryWeather() {
        Told told = new Told();
        for (String[] condition : WeatherConditionsTest.CONDITIONS) {
            told.weather(condition[0]);
            told.sun("above_horizon");
            told.minute = 23 * 60;
            assert told.surroundings.sun() == SunPosition.TYPICAL_DAY : condition[0];
            told.sun("below_horizon");
            told.minute = 12 * 60;
            assert told.surroundings.sun() == SunPosition.TYPICAL_NIGHT : condition[0];
        }
    }

    static void onlySunnyAndClearNightTellTheTimeOfDay() {
        Told told = new Told();
        for (String[] condition : WeatherConditionsTest.CONDITIONS) {
            told.weather(condition[0]);
            told.minute = 21 * 60;
            assert told.daylight() == (condition[0].equals("sunny") ? Daylight.DAY : Daylight.NIGHT) : condition[0] + " at 21:00";
            told.minute = 12 * 60;
            assert told.daylight() == (condition[0].equals("clear-night") ? Daylight.NIGHT : Daylight.DAY) : condition[0] + " at 12:00";
        }
    }

    /** With the case from the field: cloudy at 10:48 and no sun entity was once the night sky. */
    static void withoutSunOrWeatherItIsDarkFromSevenToSeven() {
        Told told = new Told();
        told.weather("cloudy");
        for (int night : new int[] {0, 6 * 60 + 59, 19 * 60, 23 * 60 + 59}) {
            told.minute = night;
            assert told.surroundings.sun() == SunPosition.TYPICAL_NIGHT : "at minute " + night;
        }
        for (int day : new int[] {7 * 60, 10 * 60 + 48, 18 * 60 + 59}) {
            told.minute = day;
            assert told.surroundings.sun() == SunPosition.TYPICAL_DAY : "at minute " + day;
        }
    }

    static void followsSunSunUnlessChosenOtherwise() {
        List<String> onlySunSun = Collections.singletonList("+ha.entity.sun.sun");
        assert callsWith(new HashMap<>()).equals(onlySunSun) : "sun.sun while the settings are missing, and nothing else";
        assert callsWith(null).equals(onlySunSun);
        EntityFeedTest.Host host = new EntityFeedTest.Host();
        Surroundings surroundings = new Surroundings(() -> 0, () -> 0L);
        surroundings.start(host);
        assert host.calls.equals(onlySunSun) : "never configured: " + host.calls;
        surroundings.onEvent("ks.ha.entity.sun.sun", EntityFeedTest.state("available", "above_horizon"));
        assert surroundings.sun() == SunPosition.TYPICAL_DAY;
        surroundings.configure(Collections.singletonMap(Surroundings.SUN_ENTITY_KEY, ""));
        assert host.calls.equals(Arrays.asList("+ha.entity.sun.sun", "-ha.entity.sun.sun")) : "none chosen: " + host.calls;
        assert surroundings.sun() == SunPosition.TYPICAL_NIGHT : "and at midnight the clock says night";
    }

    static void takesOnlyEntitiesOfEachSettingsDomain() {
        Object[] noWeather = {"sensor.outside", "weather", "weather.", "Weather.Home", "weather.home; x", 42, null, ""};
        Object[] noSun = {"weather.home", "sun", "sun.", "Sun.Sun", 42, null, ""};
        Object[] noMusic = {"weather.home", "media_player", "media_player.", "Media_Player.Kitchen", "media_player.a; b", 42, null, ""};
        takesOnly(Surroundings.WEATHER_ENTITY_KEY, "weather.forecast_home", noWeather);
        takesOnly(Surroundings.SUN_ENTITY_KEY, "sun.sun", noSun);
        takesOnly(Surroundings.MUSIC_ENTITY_KEY, "media_player.living_room", noMusic);
    }

    /** The setting {@code key} follows {@code entity}, also with blanks around it, and nothing for each of {@code others}. */
    static void takesOnly(String key, String entity, Object[] others) {
        Map<String, Object> settings = new HashMap<>();
        settings.put(Surroundings.SUN_ENTITY_KEY, "");
        for (Object other : others) {
            settings.put(key, other);
            assert callsWith(settings).isEmpty() : key + " takes " + other;
        }
        for (String chosen : new String[] {entity, " " + entity + " "}) {
            settings.put(key, chosen);
            assert callsWith(settings).equals(Collections.singletonList("+ha.entity." + entity)) : key + " refuses '" + chosen + "'";
        }
    }

    static void readsTheWeather() {
        Told told = new Told();
        assert told.surroundings.weather() == Weather.UNKNOWN : "before its first state";
        told.weather("rainy");
        assert told.surroundings.weather() == Weather.RAIN;
    }

    /** The device's clock tells the phase; no entity is asked for it, and none changes it. */
    static void theMoonFollowsTheWallClockAlone() {
        Told told = new Told();
        told.wallMillis = SunReadingTest.at("2026-12-24T01:28:00Z");
        MoonPhase phase = LunarCurve.phaseAt(told.wallMillis);
        assert phase.litFraction() > 0.99 && told.surroundings.moon().equals(phase) : "full on 24 December 2026: " + told.surroundings.moon();
        told.weather("clear-night");
        told.sun("below_horizon");
        told.minute = 23 * 60;
        assert told.surroundings.moon().equals(phase) : "whatever the entities and the time of day say";
        told.surroundings.stop();
        assert told.surroundings.moon().equals(phase) : "and without a host";
    }

    static void musicPlaysOnlyWhilePlaying() {
        Told told = new Told();
        assert !told.surroundings.musicPlaying() : "before its first state";
        for (Object state : new Object[] {"paused", "idle", "buffering", "on", "off", "standby", "unknown", "unavailable", "Playing", "", null, 1}) {
            told.music("playing");
            assert told.surroundings.musicPlaying();
            told.hear(MUSIC, EntityFeedTest.state("available", state));
            assert !told.surroundings.musicPlaying() : state;
        }
    }

    static void oneRefusedEntityLeavesTheOthersFollowed() {
        String[][] notes = {
                {WEATHER, "This Kiosk Satellite cannot follow the weather entity, so the screensaver shows no weather."},
                {SUN, "This Kiosk Satellite cannot follow the sun entity, so the screensaver and the voice skin's light tell day from night by the weather or the clock."},
                {MUSIC, "This Kiosk Satellite cannot follow the media player, so the screensaver does not dance to music."}};
        for (String[] note : notes) {
            String refused = note[0];
            EntityFeedTest.Host host = new EntityFeedTest.Host();
            host.refusal = new IllegalStateException("Too many entities");
            host.refusedEvent = "ha.entity." + refused;
            Told told = new Told(host);
            Surroundings surroundings = told.surroundings;
            surroundings.configure(settings());
            surroundings.configure(settings());
            assert host.logs.equals(Collections.singletonList(note[1])) : "its own note, once: " + host.logs;
            told.weather("rainy");
            told.sun("above_horizon");
            told.music("playing");
            assert surroundings.weather() == (refused.equals(WEATHER) ? Weather.UNKNOWN : Weather.RAIN) : refused;
            assert surroundings.sun() == (refused.equals(SUN) ? SunPosition.TYPICAL_NIGHT : SunPosition.TYPICAL_DAY) : refused;
            assert surroundings.musicPlaying() != refused.equals(MUSIC) : refused;
        }
    }

    static void stopForgetsWhatTheEntitiesSaid() {
        Told told = new Told();
        told.weather("rainy");
        told.sun("above_horizon");
        told.music("playing");
        int calls = told.host.calls.size();
        told.surroundings.stop();
        assert told.host.calls.size() == calls : "Kiosk Satellite ends the subscriptions itself: " + told.host.calls;
        assert told.surroundings.weather() == Weather.UNKNOWN && !told.surroundings.musicPlaying();
        assert told.surroundings.sun() == SunPosition.TYPICAL_NIGHT : "at midnight the clock says night";
        EntityFeedTest.Host again = new EntityFeedTest.Host();
        told.surroundings.start(again);
        assert again.calls.equals(told.host.calls) : "the chosen entities stay, so it follows them afresh: " + again.calls;
    }

    /** Kiosk Satellite may refuse the last ones with "Too many entities", so the order says which matter most. */
    static void subscribesToWeatherSunAndMusicInThatOrder() {
        assert callsWith(settings()).equals(Arrays.asList("+ha.entity." + WEATHER, "+ha.entity." + SUN, "+ha.entity." + MUSIC));
    }
}
