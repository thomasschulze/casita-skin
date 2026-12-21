// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.screensaver;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import me.jxl.kiosk.plugins.PluginHost;

/**
 * How every entity feed follows its entity, tested once on a feed of a made-up domain; {@link SurroundingsTest} covers
 * only what the weather, the sun and the music each add: the reading, the domain, the default and the note in the log.
 */
public final class EntityFeedTest {
    /** Records subscriptions; a host may refuse all of them, as an older one does, or only one. */
    static final class Host implements PluginHost {
        final List<String> calls = new ArrayList<>();
        final List<String> logs = new ArrayList<>();
        /** What this host throws when it refuses an event, or null to take them all. */
        RuntimeException refusal;
        /** The only event {@link #refusal} concerns, such as one entity too many, or null for every event. */
        String refusedEvent;
        private void refuse(String event) {
            if (refusal != null && (refusedEvent == null || refusedEvent.equals(event))) throw refusal;
        }
        @Override public void subscribe(String event) {
            refuse(event);
            calls.add("+" + event);
        }
        @Override public void unsubscribe(String event) {
            refuse(event);
            calls.add("-" + event);
        }
        public void showWindow(String title, String message, String button) {}
        public void hideWindow() {}
        public void log(String message) { logs.add(message); }
    }

    /** The statuses with which Kiosk Satellite says an entity has no state; null for an event without a status. */
    static final String[] UNAVAILABLE = {"unknown", "unavailable", "missing", "not_configured", "connecting", "disconnected", "too_large", null};
    private static final String KEY = "thingEntity", UNKNOWN = "(no state yet)", REFUSED = "cannot follow the thing";

    public static void main(String[] args) {
        subscribesToTheChosenEntity();
        unknownUnlessAvailable();
        switchesEntitiesAndIgnoresTheOldOne();
        followsNothingWithoutAnEntity();
        refusedSubscriptionsFollowNothing();
        triesAFailedSubscriptionAgain();
        stopLeavesTheSubscriptionToKioskSatellite();
        System.out.println("EntityFeedTest passed");
    }

    /** A feed of the domain thing that reads its entity's state as it is. */
    static EntityFeed<String> feed() {
        return new EntityFeed<>(new EntityChoice(KEY, "thing", ""), entity -> (String) entity.state(), UNKNOWN, REFUSED);
    }

    static Map<String, Object> settings(Object entity) {
        Map<String, Object> settings = new HashMap<>();
        settings.put(KEY, entity);
        return settings;
    }

    /** An entity event's payload with {@code status} and {@code state}. */
    static Map<String, Object> state(String status, Object state) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("status", status);
        payload.put("state", state);
        return payload;
    }

    static void subscribesToTheChosenEntity() {
        Host host = new Host();
        EntityFeed<String> feed = feed();
        feed.configure(settings("thing.home"));
        assert host.calls.isEmpty() && feed.current().equals(UNKNOWN) : "nothing before start";
        feed.start(host);
        assert host.calls.equals(Collections.singletonList("+ha.entity.thing.home")) : host.calls;
        feed.onEvent("ks.ha.entity.thing.home", state("available", "on"));
        assert feed.current().equals("on") : "reads the entity's state";
        feed.onEvent("ks.voice.state", state("available", "off"));
        feed.onEvent("ks.ha.entity.thing.other", state("available", "off"));
        assert feed.current().equals("on") : "other events say nothing";
        feed.configure(settings("thing.home"));
        assert feed.current().equals("on") && host.calls.size() == 1 : "the same entity again changes nothing: " + host.calls;
    }

    /** Whatever state an event still names, it says nothing while Home Assistant has none for the entity. */
    static void unknownUnlessAvailable() {
        EntityFeed<String> feed = feed();
        feed.configure(settings("thing.home"));
        feed.start(new Host());
        for (String status : UNAVAILABLE) {
            feed.onEvent("ks.ha.entity.thing.home", state("available", "on"));
            assert feed.current().equals("on");
            feed.onEvent("ks.ha.entity.thing.home", state(status, "on"));
            assert feed.current().equals(UNKNOWN) : status;
        }
    }

    static void switchesEntitiesAndIgnoresTheOldOne() {
        Host host = new Host();
        EntityFeed<String> feed = feed();
        feed.configure(settings("thing.home"));
        feed.start(host);
        feed.onEvent("ks.ha.entity.thing.home", state("available", "on"));
        feed.configure(settings(" thing.cabin "));
        assert host.calls.equals(Arrays.asList("+ha.entity.thing.home", "-ha.entity.thing.home", "+ha.entity.thing.cabin")) : host.calls;
        assert feed.current().equals(UNKNOWN) : "the old entity's state is gone";
        feed.onEvent("ks.ha.entity.thing.home", state("available", "on"));
        assert feed.current().equals(UNKNOWN) : "a late event for the old entity is ignored";
        feed.onEvent("ks.ha.entity.thing.cabin", state("available", "off"));
        assert feed.current().equals("off");
    }

    static void followsNothingWithoutAnEntity() {
        Host host = new Host();
        EntityFeed<String> feed = feed();
        feed.configure(settings(""));
        feed.start(host);
        assert host.calls.isEmpty();
        feed.configure(settings("thing.home"));
        feed.onEvent("ks.ha.entity.thing.home", state("available", "on"));
        feed.configure(settings(""));
        assert host.calls.equals(Arrays.asList("+ha.entity.thing.home", "-ha.entity.thing.home")) : host.calls;
        assert feed.current().equals(UNKNOWN);
        feed.onEvent("ks.ha.entity.thing.home", state("available", "on"));
        assert feed.current().equals(UNKNOWN) : "nothing followed, nothing read";
        feed.configure(new HashMap<>());
        assert host.calls.size() == 2 : "a missing setting is the default, here none";
    }

    static void refusedSubscriptionsFollowNothing() {
        for (RuntimeException refusal : new RuntimeException[] {new UnsupportedOperationException("SDK 1 required"), new IllegalArgumentException("Unknown event"), new IllegalStateException("Too many entities")}) {
            Host host = new Host();
            host.refusal = refusal;
            EntityFeed<String> feed = feed();
            feed.configure(settings("thing.home"));
            feed.start(host);
            assert host.logs.equals(Collections.singletonList(REFUSED)) && feed.current().equals(UNKNOWN) : host.logs;
            feed.onEvent("ks.ha.entity.thing.home", state("available", "on"));
            assert feed.current().equals(UNKNOWN) : "nothing was subscribed";
            feed.configure(settings("thing.cabin"));
            assert host.logs.size() == 2 : "tries the new entity, and does not end what never began";
        }
    }

    static void triesAFailedSubscriptionAgain() {
        Host host = new Host();
        host.refusal = new IllegalStateException("Not connected yet");
        EntityFeed<String> feed = feed();
        feed.configure(settings("thing.home"));
        feed.start(host);
        assert host.calls.isEmpty() && host.logs.size() == 1;
        feed.configure(settings("thing.home"));
        feed.configure(settings("thing.home"));
        assert host.calls.isEmpty() && host.logs.size() == 1 : "tried again, but the log notes it once: " + host.logs;
        host.refusal = null;
        feed.configure(settings("thing.home"));
        assert host.calls.equals(Collections.singletonList("+ha.entity.thing.home")) : "the same entity, tried again: " + host.calls;
        feed.onEvent("ks.ha.entity.thing.home", state("available", "on"));
        assert feed.current().equals("on");
        feed.configure(settings("thing.home"));
        assert host.calls.size() == 1 : "once followed, not again: " + host.calls;
        feed.configure(settings("thing.cabin"));
        host.refusal = new IllegalStateException("Not connected");
        feed.configure(settings("thing.home"));
        assert host.logs.size() == 2 : "refused again after it once worked, so the log notes it again: " + host.logs;
    }

    static void stopLeavesTheSubscriptionToKioskSatellite() {
        Host host = new Host();
        EntityFeed<String> feed = feed();
        feed.configure(settings("thing.home"));
        feed.start(host);
        feed.onEvent("ks.ha.entity.thing.home", state("available", "on"));
        feed.stop();
        assert host.calls.size() == 1 : "KS has already revoked the host: " + host.calls;
        assert feed.current().equals(UNKNOWN) : "what the entity said is forgotten";
        Host again = new Host();
        feed.start(again);
        assert again.calls.equals(Collections.singletonList("+ha.entity.thing.home")) : "subscribes afresh: " + again.calls;
    }
}
