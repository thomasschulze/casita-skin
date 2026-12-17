// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.nabucasa.screensaver;

import io.github.thomasschulze.nabucasa.animation.Daylight;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public final class SunFeedTest {
    public static void main(String[] args) {
        readsTheSunsStates();
        followsSunSunUnlessChosenOtherwise();
        switchesEntitiesAndForgetsTheOldState();
        takesOnlySunEntities();
        olderHostsTellByTheClock();
        System.out.println("SunFeedTest passed");
    }

    static Map<String, Object> settings(Object entity) {
        Map<String, Object> settings = new HashMap<>();
        settings.put(SunFeed.ENTITY_KEY, entity);
        return settings;
    }

    static void readsTheSunsStates() {
        assert SunFeed.daylightOf("available", "above_horizon").equals(Optional.of(Daylight.DAY));
        assert SunFeed.daylightOf("available", "below_horizon").equals(Optional.of(Daylight.NIGHT));
        for (Object state : new Object[] {"unknown", "unavailable", "Above_Horizon", "", null, 1}) {
            assert !SunFeed.daylightOf("available", state).isPresent() : state;
        }
        for (String status : new String[] {"unknown", "unavailable", "missing", "disconnected", null}) {
            assert !SunFeed.daylightOf(status, "above_horizon").isPresent() : status;
        }
    }

    static void followsSunSunUnlessChosenOtherwise() {
        WeatherFeedTest.Host host = new WeatherFeedTest.Host();
        SunFeed feed = new SunFeed();
        feed.configure(new HashMap<>());
        assert !feed.current().isPresent() : "nothing before start";
        feed.start(host);
        assert host.calls.equals(Collections.singletonList("+ha.entity.sun.sun")) : "sun.sun while the setting is missing: " + host.calls;
        feed.onEvent("ks.ha.entity.sun.sun", WeatherFeedTest.state("available", "above_horizon"));
        assert feed.current().equals(Optional.of(Daylight.DAY));
        feed.onEvent("ks.ha.entity.sun.sun", WeatherFeedTest.state("available", "below_horizon"));
        assert feed.current().equals(Optional.of(Daylight.NIGHT));
        feed.onEvent("ks.ha.entity.weather.home", WeatherFeedTest.state("available", "above_horizon"));
        assert feed.current().equals(Optional.of(Daylight.NIGHT)) : "other entities are ignored";
        feed.configure(settings(SunFeed.DEFAULT_ENTITY_ID));
        assert host.calls.size() == 1 : "the same entity again changes nothing";
        feed.configure(settings(""));
        assert host.calls.equals(Arrays.asList("+ha.entity.sun.sun", "-ha.entity.sun.sun")) && !feed.current().isPresent() : "none chosen: " + host.calls;
        feed.stop();
        assert !feed.current().isPresent();
    }

    static void switchesEntitiesAndForgetsTheOldState() {
        WeatherFeedTest.Host host = new WeatherFeedTest.Host();
        SunFeed feed = new SunFeed();
        feed.configure(settings("sun.sun"));
        feed.start(host);
        feed.onEvent("ks.ha.entity.sun.sun", WeatherFeedTest.state("available", "above_horizon"));
        feed.configure(settings("sun.cabin"));
        assert host.calls.equals(Arrays.asList("+ha.entity.sun.sun", "-ha.entity.sun.sun", "+ha.entity.sun.cabin")) : host.calls;
        assert !feed.current().isPresent() : "the old entity's state is gone";
        feed.onEvent("ks.ha.entity.sun.sun", WeatherFeedTest.state("available", "above_horizon"));
        assert !feed.current().isPresent() : "a late event for the old entity is ignored";
    }

    static void takesOnlySunEntities() {
        for (Object value : new Object[] {"weather.home", "sun", "sun.", "Sun.Sun", 42, null, ""}) {
            assert SunFeed.entityIdFrom(settings(value)).isEmpty() : value;
        }
        assert SunFeed.entityIdFrom(settings(" sun.sun ")).equals("sun.sun");
        assert SunFeed.entityIdFrom(new HashMap<>()).equals(SunFeed.DEFAULT_ENTITY_ID);
        assert SunFeed.entityIdFrom(null).equals(SunFeed.DEFAULT_ENTITY_ID);
    }

    static void olderHostsTellByTheClock() {
        WeatherFeedTest.Host host = new WeatherFeedTest.Host();
        host.refusal = new UnsupportedOperationException("SDK 1 required");
        SunFeed feed = new SunFeed();
        feed.start(host);
        assert host.logs.size() == 1 && !feed.current().isPresent() : host.logs;
        feed.onEvent("ks.ha.entity.sun.sun", WeatherFeedTest.state("available", "above_horizon"));
        assert !feed.current().isPresent() : "nothing was subscribed";
    }
}
