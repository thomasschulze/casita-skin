// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.screensaver;

import io.github.thomasschulze.casita.animation.SunPosition;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public final class SunFeedTest {
    public static void main(String[] args) {
        readsTheSunsStates();
        followsSunSunUnlessChosenOtherwise();
        takesOnlySunEntities();
        olderHostsTellByTheClock();
        System.out.println("SunFeedTest passed");
    }

    static Map<String, Object> settings(Object entity) {
        Map<String, Object> settings = new HashMap<>();
        settings.put(SunFeed.ENTITY_KEY, entity);
        return settings;
    }

    /** Where the feed's sun stands now, if it knows. */
    static Optional<SunPosition> sun(SunFeed feed) { return feed.current().positionAt(0); }

    static void readsTheSunsStates() {
        SunFeed feed = new SunFeed();
        EntityFeedTest.Host host = new EntityFeedTest.Host();
        feed.start(host);
        feed.onEvent("ks.ha.entity.sun.sun", SunReadingTest.payload(SunReadingTest.SNAPSHOT_MILLIS));
        Optional<SunPosition> sun = feed.current().positionAt(SunReadingTest.SNAPSHOT_MILLIS);
        assert sun.isPresent() && Math.abs(sun.get().elevation() - SunReadingTest.SNAPSHOT_ELEVATION) < 0.01 && sun.get().isRising()
                : "the attributes' elevation: " + sun;
    }

    static void followsSunSunUnlessChosenOtherwise() {
        EntityFeedTest.Host host = new EntityFeedTest.Host();
        SunFeed feed = new SunFeed();
        feed.configure(new HashMap<>());
        assert !sun(feed).isPresent() : "nothing before start";
        feed.start(host);
        assert host.calls.equals(Collections.singletonList("+ha.entity.sun.sun")) : "sun.sun while the setting is missing: " + host.calls;
        feed.onEvent("ks.ha.entity.sun.sun", EntityFeedTest.state("available", "above_horizon"));
        assert sun(feed).equals(Optional.of(SunPosition.TYPICAL_DAY)) : "without attributes the typical day";
        feed.onEvent("ks.ha.entity.sun.sun", EntityFeedTest.state("available", "below_horizon"));
        assert sun(feed).equals(Optional.of(SunPosition.TYPICAL_NIGHT));
        feed.configure(settings(""));
        assert host.calls.equals(Arrays.asList("+ha.entity.sun.sun", "-ha.entity.sun.sun")) && !sun(feed).isPresent() : "none chosen: " + host.calls;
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
        EntityFeedTest.Host host = new EntityFeedTest.Host();
        host.refusal = new UnsupportedOperationException("SDK 1 required");
        SunFeed feed = new SunFeed();
        feed.start(host);
        assert host.logs.size() == 1 && host.logs.get(0).contains("sun entity") && !sun(feed).isPresent() : host.logs;
    }
}
