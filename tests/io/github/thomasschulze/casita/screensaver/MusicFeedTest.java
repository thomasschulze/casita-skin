// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.screensaver;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public final class MusicFeedTest {
    public static void main(String[] args) {
        playsOnlyWhilePlaying();
        silentUnlessAvailable();
        followsTheChosenMediaPlayer();
        switchesMediaPlayersAndIgnoresTheOldOne();
        followsNothingWithoutAnEntity();
        takesOnlyMediaPlayers();
        olderHostsDoNotDance();
        stopForgetsTheMusic();
        System.out.println("MusicFeedTest passed");
    }

    static Map<String, Object> settings(Object entity) {
        Map<String, Object> settings = new HashMap<>();
        settings.put(MusicFeed.ENTITY_KEY, entity);
        return settings;
    }

    /** What the feed reads from an entity event with this status and state. */
    static boolean playingOf(String status, Object state) { return MusicFeed.playingOf(EntityState.of(WeatherFeedTest.state(status, state))); }

    static void playsOnlyWhilePlaying() {
        assert playingOf("available", "playing");
        for (Object state : new Object[] {"paused", "idle", "buffering", "on", "off", "standby", "unknown", "unavailable", "Playing", "", null, 1}) {
            assert !playingOf("available", state) : state;
        }
    }

    static void silentUnlessAvailable() {
        for (String status : new String[] {"unknown", "unavailable", "missing", "not_configured", "connecting", "disconnected", "too_large", null}) {
            assert !playingOf(status, "playing") : status;
        }
    }

    static void followsTheChosenMediaPlayer() {
        WeatherFeedTest.Host host = new WeatherFeedTest.Host();
        MusicFeed feed = new MusicFeed();
        feed.configure(settings("media_player.living_room"));
        assert host.calls.isEmpty() && !feed.isPlaying() : "nothing before start";
        feed.start(host);
        assert host.calls.equals(Collections.singletonList("+ha.entity.media_player.living_room")) : host.calls;
        feed.onEvent("ks.ha.entity.media_player.living_room", WeatherFeedTest.state("available", "playing"));
        assert feed.isPlaying() : "plays";
        feed.onEvent("ks.ha.entity.media_player.living_room", WeatherFeedTest.state("available", "paused"));
        assert !feed.isPlaying() : "paused is no music";
        feed.onEvent("ks.ha.entity.media_player.living_room", WeatherFeedTest.state("available", "playing"));
        feed.onEvent("ks.ha.entity.media_player.living_room", WeatherFeedTest.state("disconnected", null));
        assert !feed.isPlaying() : "no music while HA is away";
        feed.onEvent("ks.voice.state", WeatherFeedTest.state("available", "playing"));
        assert !feed.isPlaying() : "other events say nothing about the music";
    }

    static void switchesMediaPlayersAndIgnoresTheOldOne() {
        WeatherFeedTest.Host host = new WeatherFeedTest.Host();
        MusicFeed feed = new MusicFeed();
        feed.configure(settings("media_player.kitchen"));
        feed.start(host);
        feed.onEvent("ks.ha.entity.media_player.kitchen", WeatherFeedTest.state("available", "playing"));
        feed.configure(settings(" media_player.office "));
        assert host.calls.equals(Arrays.asList("+ha.entity.media_player.kitchen", "-ha.entity.media_player.kitchen",
                "+ha.entity.media_player.office")) : host.calls;
        assert !feed.isPlaying() : "the old player's music is gone";
        feed.onEvent("ks.ha.entity.media_player.kitchen", WeatherFeedTest.state("available", "playing"));
        assert !feed.isPlaying() : "a late event for the old player is ignored";
        feed.onEvent("ks.ha.entity.media_player.office", WeatherFeedTest.state("available", "playing"));
        assert feed.isPlaying();
    }

    static void followsNothingWithoutAnEntity() {
        WeatherFeedTest.Host host = new WeatherFeedTest.Host();
        MusicFeed feed = new MusicFeed();
        feed.configure(new HashMap<>());
        feed.start(host);
        assert host.calls.isEmpty() && !feed.isPlaying() : "no media player by default";
        feed.configure(settings(""));
        assert host.calls.isEmpty();
    }

    static void takesOnlyMediaPlayers() {
        for (Object value : new Object[] {"weather.home", "media_player", "media_player.", "Media_Player.Kitchen", "media_player.a; b", 42, null}) {
            assert MusicFeed.entityIdFrom(settings(value)).isEmpty() : value;
        }
        assert MusicFeed.entityIdFrom(settings("media_player.living_room")).equals("media_player.living_room");
        assert MusicFeed.entityIdFrom(null).isEmpty() : "empty by default";
    }

    static void olderHostsDoNotDance() {
        WeatherFeedTest.Host host = new WeatherFeedTest.Host();
        host.refusal = new UnsupportedOperationException("SDK 1 required");
        MusicFeed feed = new MusicFeed();
        feed.configure(settings("media_player.kitchen"));
        feed.start(host);
        assert host.logs.size() == 1 && host.logs.get(0).contains("media player") : host.logs;
        feed.onEvent("ks.ha.entity.media_player.kitchen", WeatherFeedTest.state("available", "playing"));
        assert !feed.isPlaying() : "nothing was subscribed";
    }

    static void stopForgetsTheMusic() {
        WeatherFeedTest.Host host = new WeatherFeedTest.Host();
        MusicFeed feed = new MusicFeed();
        feed.configure(settings("media_player.kitchen"));
        feed.start(host);
        feed.onEvent("ks.ha.entity.media_player.kitchen", WeatherFeedTest.state("available", "playing"));
        feed.stop();
        assert !feed.isPlaying() && host.calls.size() == 1 : "KS has already revoked the host: " + host.calls;
    }
}
