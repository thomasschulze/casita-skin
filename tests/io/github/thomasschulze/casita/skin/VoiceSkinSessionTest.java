// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.skin;

import io.github.thomasschulze.casita.animation.MouthDrive;
import io.github.thomasschulze.casita.animation.Phase;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import me.jxl.kiosk.plugins.OverlayFactory;
import me.jxl.kiosk.plugins.OverlaySpec;
import me.jxl.kiosk.plugins.PluginHost;

public final class VoiceSkinSessionTest {
    static final class Host implements PluginHost {
        final Set<String> subscriptions = new HashSet<>();
        final Map<String, CommandCallback> reads = new HashMap<>();
        final Map<String, OverlaySpec> overlays = new HashMap<>();
        int shows;
        boolean older;
        /** What this host throws on any subscription, such as a host that is not ready; null for none. */
        RuntimeException refusal;
        final List<String> logs = new ArrayList<>();
        /** Events this host does not have, such as voice.text before its release. */
        final Set<String> missing = new HashSet<>();
        /** Events this host refuses as unsupported, as hosts without an SDK feature do. */
        final Set<String> unsupported = new HashSet<>();
        /** Commands this host does not know, which it refuses as Kiosk Satellite refuses unknown names. */
        final Set<String> unknownCommands = new HashSet<>();
        public void executeCommand(String command, Map<String, Object> arguments, CommandCallback callback) {
            assert arguments.isEmpty();
            if (unknownCommands.contains(command)) throw new IllegalArgumentException("Unknown command " + command);
            reads.put(command, callback);
        }
        public void subscribe(String event) {
            if (refusal != null) throw refusal;
            if (older || missing.contains(event)) throw new IllegalArgumentException("Unknown KS event");
            if (unsupported.contains(event)) throw new UnsupportedOperationException("SDK 2 required");
            subscriptions.add(event);
        }
        public void unsubscribe(String event) {
            if (unsupported.contains(event)) throw new UnsupportedOperationException("SDK 2 required");
            subscriptions.remove(event);
        }
        public void showOverlay(String key, OverlaySpec spec, OverlayFactory factory) {
            assert key.matches("[a-z][a-z0-9_]{0,39}") : key;
            overlays.put(key, spec);
            shows++;
        }
        public void hideOverlay(String key) { overlays.remove(key); }
        OverlaySpec shown() { return overlays.get(VoiceSkinSession.OVERLAY_KEY); }
        public void showWindow(String title, String message, String button) {}
        public void hideWindow() {}
        public void log(String message) { logs.add(message); }
        public void status(String message, boolean error) {}
    }

    /** Hands out specs the test can tell apart: the look by its width, and whether it was asked to be opaque. */
    static final class Looks implements OverlayLooks {
        /** Whether the last view was asked to draw an opaque backdrop. */
        boolean opaqueView;
        public OverlaySpec spec(Look look, boolean opaque) {
            OverlaySpec spec = look == Look.FULL ? OverlaySpec.fullScreen() : OverlaySpec.at(OverlaySpec.BOTTOM);
            return spec.opaque(opaque).enter(OverlaySpec.FADE);
        }
        public OverlayFactory factory(Look look, boolean opaque) {
            opaqueView = opaque;
            return (context, theme) -> null;
        }
    }

    static Map<String, Object> map(Object... pairs) {
        Map<String, Object> value = new HashMap<>();
        for (int i = 0; i < pairs.length; i += 2) value.put((String) pairs[i], pairs[i + 1]);
        return value;
    }

    public static void main(String[] args) {
        followsOnlyTheSkinUntilPicked();
        drawsTheLookKsAsksFor();
        onlyAnOpaqueFullLookHidesTheDashboard();
        showsTheLookAgainWhenItsBackdropTurnsSeeThrough();
        aLookOnceSeeThroughStaysSoWhileOnScreen();
        theViewIsAsOpaqueAsItsOverlay();
        anAppearanceReadLateStillCounts();
        followsTheTurnIntoPhases();
        speaksAsSoonAsTheAnswerIsAudible();
        theMicrophonesLastLevelIsNoAnswer();
        hidingTheOverlayDoesNotSilenceTheMicrophone();
        eventsWinOverOlderReads();
        sleepsWhileVoiceSatelliteIsOff();
        stepsAsideWhenAnotherSkinIsPicked();
        pickedAgainWaitsForTheOverlay();
        pickedAgainForgetsTheOldBackground();
        olderHostsNeverDraw();
        stepsAsideForAResultPanel();
        theResultPanelStaysUntilTheOverlayHides();
        aNewTurnTakesTheResultPanelAway();
        noResultPanelWithoutAnOverlay();
        toolsBeforeTheOverlayShowNoPanel();
        aFollowUpKeepsTheResultPanel();
        aWakeWordAfterIdleTakesTheResultPanelAway();
        anAnnouncementTakesTheResultPanelAway();
        aLateTextAfterTheOverlayHidShowsNoPanel();
        aRestartedSessionShowsNoPanel();
        levelAndAppearanceLeaveTheResultPanelAlone();
        followsTheTurnWithoutVoiceText();
        aSkinPickedAgainStartsInPlace();
        hostsWithoutAReadStillDraw();
        unsupportedTurnEventsAreSkipped();
        eventsWithoutAPayloadAreIgnored();
        anyRefusalAtStartOnlyLogsIt();
        System.out.println("VoiceSkinSessionTest passed");
    }

    static VoiceSkinSession picked(Host host, LiveSkinState state, Looks looks) {
        VoiceSkinSession session = new VoiceSkinSession(state, looks);
        session.start(host);
        session.onEvent("ks.voice.skin", map("selected", true));
        return session;
    }

    static void followsOnlyTheSkinUntilPicked() {
        Host host = new Host();
        VoiceSkinSession session = new VoiceSkinSession(new LiveSkinState(), new Looks());
        session.start(host);
        assert host.subscriptions.equals(Collections.singleton("voice.skin")) : host.subscriptions;
        assert host.reads.keySet().equals(Collections.singleton("getVoiceState"));
        host.reads.get("getVoiceState").onResult(true, map("enabled", true, "state", "idle", "skinSelected", false, "overlay", "full"), null);
        assert host.overlays.isEmpty() && !session.drawnLook().isPresent() : "another skin draws the turn";
        session.onEvent("ks.voice.skin", map("selected", true));
        assert host.subscriptions.containsAll(Arrays.asList(VoiceSkinSession.TURN_EVENTS));
        assert host.reads.containsKey("getVoiceAppearance");
        assert session.drawnLook().get() == Look.FULL : "the overlay was already up";
    }

    static void drawsTheLookKsAsksFor() {
        Host host = new Host();
        VoiceSkinSession session = picked(host, new LiveSkinState(), new Looks());
        assert host.overlays.isEmpty() : "nothing until the overlay shows";
        session.onEvent("ks.voice.overlay", map("overlay", "full"));
        assert host.shown().width() == OverlaySpec.FILL && session.drawnLook().get() == Look.FULL;
        session.onEvent("ks.voice.overlay", map("overlay", "docked"));
        assert host.shown().width() == OverlaySpec.WRAP && session.drawnLook().get() == Look.DOCKED;
        int shows = host.shows;
        session.onEvent("ks.voice.overlay", map("overlay", "docked"));
        assert host.shows == shows : "the same look is not shown again";
        session.onEvent("ks.voice.overlay", map("overlay", "hidden"));
        assert host.overlays.isEmpty() && !session.drawnLook().isPresent();
    }

    static void onlyAnOpaqueFullLookHidesTheDashboard() {
        Host host = new Host();
        VoiceSkinSession session = picked(host, new LiveSkinState(), new Looks());
        session.onEvent("ks.voice.overlay", map("overlay", "full"));
        assert host.shown().opaque() : "the skin's own backdrop is opaque";
        assert host.shown().enter().equals(OverlaySpec.FADE) : "a look coming up makes its entrance";
        session.onEvent("ks.voice.overlay", map("overlay", "docked"));
        assert !host.shown().opaque() : "the docked card leaves the dashboard in view";
        session.onEvent("ks.voice.overlay", map("overlay", "hidden"));
        session.onEvent("ks.voice.appearance", map("theme", "auto", "background", 0.9, "reactive", true));
        assert host.overlays.isEmpty() : "the appearance alone shows nothing";
        session.onEvent("ks.voice.overlay", map("overlay", "full"));
        assert !host.shown().opaque() : "the dashboard shows through";
    }

    static void showsTheLookAgainWhenItsBackdropTurnsSeeThrough() {
        Host host = new Host();
        VoiceSkinSession session = picked(host, new LiveSkinState(), new Looks());
        session.onEvent("ks.voice.overlay", map("overlay", "full"));
        int shows = host.shows;
        session.onEvent("ks.voice.appearance", map("theme", "dark", "background", 1, "reactive", true));
        assert host.shows == shows : "still opaque, so nothing to show again";
        session.onEvent("ks.voice.appearance", map("theme", "dark", "background", 0.5, "reactive", true));
        assert host.shows == shows + 1 && !host.shown().opaque() : "the dashboard is needed again";
        assert host.shown().enter().equals(OverlaySpec.NONE) : "it swaps in place, without another entrance";
        session.onEvent("ks.voice.appearance", map("theme", "dark", "background", 0.4, "reactive", true));
        assert host.shows == shows + 1 : "still see-through";
        session.onEvent("ks.voice.overlay", map("overlay", "docked"));
        session.onEvent("ks.voice.appearance", map("theme", "dark", "background", 1, "reactive", true));
        session.onEvent("ks.voice.appearance", map("theme", "dark", "background", 0.5, "reactive", true));
        assert host.shows == shows + 2 : "docked, the backdrop does not matter";
    }

    /** KS stops a plugin that changes its overlays more than eight times a second, which a slider could bring about. */
    static void aLookOnceSeeThroughStaysSoWhileOnScreen() {
        Host host = new Host();
        VoiceSkinSession session = picked(host, new LiveSkinState(), new Looks());
        session.onEvent("ks.voice.overlay", map("overlay", "full"));
        int shows = host.shows;
        for (int i = 0; i < 20; i++) {
            session.onEvent("ks.voice.appearance", map("theme", "dark", "background", 0.99, "reactive", true));
            session.onEvent("ks.voice.appearance", map("theme", "dark", "background", 1, "reactive", true));
        }
        assert host.shows == shows + 1 : "shown again once, not at every crossing, but " + (host.shows - shows);
        assert !host.shown().opaque();
        session.onEvent("ks.voice.overlay", map("overlay", "hidden"));
        session.onEvent("ks.voice.overlay", map("overlay", "full"));
        assert host.shown().opaque() : "coming up again, it hides the dashboard again";
    }

    /** KS draws nothing under an opaque overlay, so its view must not turn see-through before another takes over. */
    static void theViewIsAsOpaqueAsItsOverlay() {
        Host host = new Host();
        Looks looks = new Looks();
        VoiceSkinSession session = picked(host, new LiveSkinState(), looks);
        session.onEvent("ks.voice.overlay", map("overlay", "full"));
        assert host.shown().opaque() && looks.opaqueView;
        session.onEvent("ks.voice.appearance", map("theme", "dark", "background", 0.5, "reactive", true));
        assert !host.shown().opaque() && !looks.opaqueView;
    }

    static void anAppearanceReadLateStillCounts() {
        Host host = new Host();
        VoiceSkinSession session = picked(host, new LiveSkinState(), new Looks());
        session.onEvent("ks.voice.overlay", map("overlay", "full"));
        host.reads.get("getVoiceAppearance").onResult(true, map("theme", "auto", "background", 0.5, "reactive", true), null);
        assert !host.shown().opaque() : "the read came after the look, which was shown as opaque";
    }

    static void followsTheTurnIntoPhases() {
        Host host = new Host();
        LiveSkinState state = new LiveSkinState();
        VoiceSkinSession session = picked(host, state, new Looks());
        session.onEvent("ks.voice.overlay", map("overlay", "full"));
        session.onEvent("ks.voice.state", map("state", "listening"));
        assert state.phase() == Phase.LISTENING;
        session.onEvent("ks.voice.level", map("level", 0.7));
        assert state.level() == 0.7f;
        session.onEvent("ks.voice.state", map("state", "processing"));
        assert state.phase() == Phase.THINKING;
        session.onEvent("ks.voice.state", map("state", "responding"));
        assert state.phase() == Phase.SPEAKING;
        session.onEvent("ks.voice.appearance", map("theme", "dark", "background", 0.5, "reactive", false));
        assert state.appearance().isDark(false) && state.appearance().mouthDrive() == MouthDrive.BABBLE;
        session.onEvent("ks.voice.overlay", map("overlay", "hidden"));
        assert state.level() == 0 : "the level resets with the overlay";
    }

    static void speaksAsSoonAsTheAnswerIsAudible() {
        Host host = new Host();
        LiveSkinState state = new LiveSkinState();
        VoiceSkinSession session = picked(host, state, new Looks());
        session.onEvent("ks.voice.overlay", map("overlay", "full"));
        session.onEvent("ks.voice.state", map("state", "listening"));
        session.onEvent("ks.voice.level", map("level", 0.02));
        session.onEvent("ks.voice.state", map("state", "processing"));
        session.onEvent("ks.voice.level", map("level", 0.1));
        assert state.phase() == Phase.THINKING : "a murmur below the speech level is no answer";
        session.onEvent("ks.voice.level", map("level", 0.4));
        assert state.phase() == Phase.SPEAKING : "the answer plays before KS says responding";
        session.onEvent("ks.voice.level", map("level", 0));
        assert state.phase() == Phase.SPEAKING : "a pause between words keeps it speaking";
        session.onEvent("ks.voice.state", map("state", "responding"));
        assert state.phase() == Phase.SPEAKING;
        session.onEvent("ks.voice.state", map("state", "idle"));
        session.onEvent("ks.voice.state", map("state", "processing"));
        assert state.phase() == Phase.THINKING : "the next turn thinks again until its answer is heard";
    }

    static void theMicrophonesLastLevelIsNoAnswer() {
        Host host = new Host();
        LiveSkinState state = new LiveSkinState();
        VoiceSkinSession session = picked(host, state, new Looks());
        session.onEvent("ks.voice.overlay", map("overlay", "full"));
        session.onEvent("ks.voice.state", map("state", "listening"));
        session.onEvent("ks.voice.level", map("level", 0.6));
        session.onEvent("ks.voice.state", map("state", "processing"));
        session.onEvent("ks.voice.level", map("level", 0.5));
        assert state.phase() == Phase.THINKING : "the microphone still rings as thinking starts";
        session.onEvent("ks.voice.level", map("level", 0.01));
        session.onEvent("ks.voice.level", map("level", 0.3));
        assert state.phase() == Phase.SPEAKING : "after the silence the level is the answer";
    }

    static void hidingTheOverlayDoesNotSilenceTheMicrophone() {
        Host host = new Host();
        LiveSkinState state = new LiveSkinState();
        VoiceSkinSession session = picked(host, state, new Looks());
        session.onEvent("ks.voice.overlay", map("overlay", "full"));
        session.onEvent("ks.voice.state", map("state", "listening"));
        session.onEvent("ks.voice.level", map("level", 0.6));
        session.onEvent("ks.voice.overlay", map("overlay", "hidden"));
        assert state.level() == 0 : "nothing is drawn, so the mouth rests";
        session.onEvent("ks.voice.overlay", map("overlay", "full"));
        session.onEvent("ks.voice.state", map("state", "processing"));
        session.onEvent("ks.voice.level", map("level", 0.4));
        assert state.phase() == Phase.THINKING : "the microphone rang on while the overlay was hidden";
    }

    static void eventsWinOverOlderReads() {
        Host host = new Host();
        LiveSkinState state = new LiveSkinState();
        VoiceSkinSession session = picked(host, state, new Looks());
        PluginHost.CommandCallback stateRead = host.reads.get("getVoiceState");
        PluginHost.CommandCallback appearanceRead = host.reads.get("getVoiceAppearance");
        session.onEvent("ks.voice.overlay", map("overlay", "docked"));
        session.onEvent("ks.voice.state", map("state", "responding"));
        session.onEvent("ks.voice.appearance", map("theme", "dark", "reactive", true));
        stateRead.onResult(true, map("enabled", true, "state", "idle", "skinSelected", true, "overlay", "hidden"), null);
        appearanceRead.onResult(true, map("theme", "light", "reactive", false), null);
        assert session.drawnLook().get() == Look.DOCKED && state.phase() == Phase.SPEAKING;
        assert state.appearance().isDark(false) && state.appearance().mouthDrive() == MouthDrive.VOICE_LEVEL;
    }

    static void sleepsWhileVoiceSatelliteIsOff() {
        Host host = new Host();
        LiveSkinState state = new LiveSkinState();
        VoiceSkinSession session = new VoiceSkinSession(state, new Looks());
        session.start(host);
        // Preview with Voice Satellite off.
        host.reads.get("getVoiceState").onResult(true, map("enabled", false, "state", "idle", "skinSelected", true, "overlay", "full"), null);
        assert session.drawnLook().get() == Look.FULL && state.phase() == Phase.SLEEPING;
        session.onEvent("ks.voice.state", map("state", "listening"));
        assert state.phase() == Phase.LISTENING : "events come only from a running Voice Satellite";
    }

    static void stepsAsideWhenAnotherSkinIsPicked() {
        Host host = new Host();
        LiveSkinState state = new LiveSkinState();
        VoiceSkinSession session = picked(host, state, new Looks());
        session.onEvent("ks.voice.overlay", map("overlay", "full"));
        session.onEvent("ks.voice.skin", map("selected", false));
        assert host.overlays.isEmpty();
        assert host.subscriptions.equals(Collections.singleton("voice.skin")) : host.subscriptions;
        session.onEvent("ks.voice.skin", map("selected", true));
        session.onEvent("ks.voice.overlay", map("overlay", "full"));
        session.stop();
        assert host.overlays.isEmpty() && !session.drawnLook().isPresent();
        // Replies to a stopped session are dropped.
        host.reads.get("getVoiceState").onResult(true, map("enabled", true, "state", "listening", "skinSelected", true, "overlay", "full"), null);
        assert host.overlays.isEmpty() && state.phase() == Phase.IDLE;
    }

    static void olderHostsNeverDraw() {
        Host host = new Host();
        host.older = true;
        VoiceSkinSession session = new VoiceSkinSession(new LiveSkinState(), new Looks());
        session.start(host);
        assert host.reads.isEmpty() && host.subscriptions.isEmpty();
    }

    static void stepsAsideForAResultPanel() {
        Host host = new Host();
        LiveSkinState state = new LiveSkinState();
        VoiceSkinSession session = picked(host, state, new Looks());
        assert host.subscriptions.contains("voice.text");
        session.onEvent("ks.voice.overlay", map("overlay", "full"));
        session.onEvent("ks.voice.text", map("command", "how much is bitcoin", "tools", Collections.emptyList(), "announcement", false));
        assert !state.isResultPanelExpected() : "no tool yet";
        session.onEvent("ks.voice.text", map("tools", Arrays.asList("Turn on"), "announcement", false));
        assert !state.isResultPanelExpected() : "turning a light on shows no panel";
        session.onEvent("ks.voice.text", map("tools", Arrays.asList("Turn on", "Get financial data"), "announcement", false));
        assert state.isResultPanelExpected() : "a quote shows a panel";
        session.onEvent("ks.voice.text", map("tools", Collections.emptyList(), "announcement", true));
        assert !state.isResultPanelExpected() : "an announcement shows no panel";
    }

    static void theResultPanelStaysUntilTheOverlayHides() {
        Host host = new Host();
        LiveSkinState state = new LiveSkinState();
        VoiceSkinSession session = picked(host, state, new Looks());
        session.onEvent("ks.voice.overlay", map("overlay", "full"));
        session.onEvent("ks.voice.text", map("tools", Arrays.asList("Search images"), "announcement", false));
        session.onEvent("ks.voice.text", map("tools", Arrays.asList("Turn on"), "announcement", false));
        assert state.isResultPanelExpected() : "KS keeps the last panel through a follow-up turn";
        session.onEvent("ks.voice.overlay", map("overlay", "docked"));
        assert state.isResultPanelExpected() : "docking keeps the turn; only the full screen look steps aside";
        session.onEvent("ks.voice.overlay", map("overlay", "hidden"));
        assert !state.isResultPanelExpected() : "the panel goes with the overlay";
        session.onEvent("ks.voice.overlay", map("overlay", "full"));
        session.onEvent("ks.voice.text", map("tools", Arrays.asList("Get weather forecast"), "announcement", false));
        session.onEvent("ks.voice.skin", map("selected", false));
        assert !state.isResultPanelExpected() : "another skin draws the turn";
        session.onEvent("ks.voice.skin", map("selected", true));
        session.onEvent("ks.voice.text", map("tools", Arrays.asList("Search videos"), "announcement", false));
        session.stop();
        assert !state.isResultPanelExpected() : "a stopped session starts in place";
    }

    static void aNewTurnTakesTheResultPanelAway() {
        Host host = new Host();
        LiveSkinState state = new LiveSkinState();
        VoiceSkinSession session = picked(host, state, new Looks());
        session.onEvent("ks.voice.overlay", map("overlay", "full"));
        session.onEvent("ks.voice.state", map("state", "listening"));
        session.onEvent("ks.voice.state", map("state", "processing"));
        session.onEvent("ks.voice.text", map("tools", Arrays.asList("Search images"), "announcement", false));
        session.onEvent("ks.voice.state", map("state", "responding"));
        // A follow-up listens right after the answer.
        session.onEvent("ks.voice.state", map("state", "listening"));
        session.onEvent("ks.voice.text", map("tools", Collections.emptyList(), "announcement", false));
        assert state.isResultPanelExpected() : "a follow-up keeps the panel";
        session.onEvent("ks.voice.state", map("state", "processing"));
        session.onEvent("ks.voice.state", map("state", "responding"));
        // The turn is over; the panel lingers with the overlay.
        session.onEvent("ks.voice.state", map("state", "idle"));
        assert state.isResultPanelExpected() && session.drawnLook().get() == Look.FULL : "the panel lingers";
        // A wake word starts a new turn on the overlay still up.
        session.onEvent("ks.voice.state", map("state", "listening"));
        assert !state.isResultPanelExpected() : "a new turn starts without the panel";
        session.onEvent("ks.voice.state", map("state", "processing"));
        session.onEvent("ks.voice.text", map("tools", Arrays.asList("Search videos"), "announcement", false));
        assert state.isResultPanelExpected() : "the new turn brings its own panel";
        session.onEvent("ks.voice.state", map("state", "idle"));
        // vs_show starts thinking straight away.
        session.onEvent("ks.voice.state", map("state", "processing"));
        assert !state.isResultPanelExpected() : "vs_show starts without the panel";
    }

    static void noResultPanelWithoutAnOverlay() {
        Host host = new Host();
        LiveSkinState state = new LiveSkinState();
        VoiceSkinSession session = picked(host, state, new Looks());
        session.onEvent("ks.voice.text", map("tools", Arrays.asList("Search wikipedia"), "announcement", false));
        assert !state.isResultPanelExpected() : "a late event must not carry into the next turn";
    }

    /** A session with the full screen look up and a panel expected, in the middle of a turn's answer. */
    static VoiceSkinSession withAResultPanel(Host host, LiveSkinState state) {
        VoiceSkinSession session = picked(host, state, new Looks());
        session.onEvent("ks.voice.overlay", map("overlay", "full"));
        session.onEvent("ks.voice.state", map("state", "listening"));
        session.onEvent("ks.voice.state", map("state", "processing"));
        session.onEvent("ks.voice.text", map("tools", Arrays.asList("Search images"), "announcement", false));
        session.onEvent("ks.voice.state", map("state", "responding"));
        assert state.isResultPanelExpected();
        return session;
    }

    static void toolsBeforeTheOverlayShowNoPanel() {
        Host host = new Host();
        LiveSkinState state = new LiveSkinState();
        VoiceSkinSession session = picked(host, state, new Looks());
        session.onEvent("ks.voice.state", map("state", "listening"));
        session.onEvent("ks.voice.state", map("state", "processing"));
        session.onEvent("ks.voice.text", map("tools", Arrays.asList("Search images"), "announcement", false));
        assert !state.isResultPanelExpected() : "nothing is drawn yet";
        session.onEvent("ks.voice.overlay", map("overlay", "full"));
        session.onEvent("ks.voice.state", map("state", "responding"));
        assert !state.isResultPanelExpected() : "the overlay coming up later does not bring the panel back";
    }

    static void aFollowUpKeepsTheResultPanel() {
        Host host = new Host();
        LiveSkinState state = new LiveSkinState();
        VoiceSkinSession session = withAResultPanel(host, state);
        session.onEvent("ks.voice.state", map("state", "listening"));
        assert state.isResultPanelExpected() : "responding straight to listening is a follow-up";
        session.onEvent("ks.voice.state", map("state", "processing"));
        assert state.isResultPanelExpected();
    }

    static void aWakeWordAfterIdleTakesTheResultPanelAway() {
        Host host = new Host();
        LiveSkinState state = new LiveSkinState();
        VoiceSkinSession session = withAResultPanel(host, state);
        session.onEvent("ks.voice.state", map("state", "idle"));
        assert state.isResultPanelExpected() : "the panel lingers while idle";
        session.onEvent("ks.voice.state", map("state", "listening"));
        assert !state.isResultPanelExpected() : "leaving idle starts a new interaction";
    }

    static void anAnnouncementTakesTheResultPanelAway() {
        Host host = new Host();
        LiveSkinState state = new LiveSkinState();
        VoiceSkinSession session = withAResultPanel(host, state);
        session.onEvent("ks.voice.text", map("tools", Arrays.asList("Search images"), "announcement", true));
        assert !state.isResultPanelExpected() : "an announcement shows no panel, whatever tools it lists";
    }

    static void aLateTextAfterTheOverlayHidShowsNoPanel() {
        Host host = new Host();
        LiveSkinState state = new LiveSkinState();
        VoiceSkinSession session = withAResultPanel(host, state);
        session.onEvent("ks.voice.overlay", map("overlay", "hidden"));
        assert !state.isResultPanelExpected();
        session.onEvent("ks.voice.text", map("tools", Arrays.asList("Get weather forecast"), "announcement", false));
        assert !state.isResultPanelExpected() : "nothing is drawn, so a late text carries nothing over";
    }

    static void aRestartedSessionShowsNoPanel() {
        Host host = new Host();
        LiveSkinState state = new LiveSkinState();
        VoiceSkinSession session = withAResultPanel(host, state);
        session.stop();
        assert !state.isResultPanelExpected();
        session.start(host);
        session.onEvent("ks.voice.skin", map("selected", true));
        session.onEvent("ks.voice.overlay", map("overlay", "full"));
        session.onEvent("ks.voice.state", map("state", "responding"));
        assert session.drawnLook().get() == Look.FULL && !state.isResultPanelExpected() : "started again, it starts in place";
    }

    static void levelAndAppearanceLeaveTheResultPanelAlone() {
        Host host = new Host();
        LiveSkinState state = new LiveSkinState();
        VoiceSkinSession session = withAResultPanel(host, state);
        session.onEvent("ks.voice.level", map("level", 0.01));
        session.onEvent("ks.voice.level", map("level", 0.6));
        session.onEvent("ks.voice.appearance", map("theme", "dark", "reactive", true));
        assert state.isResultPanelExpected() : "level and appearance keep the panel";
        Host other = new Host();
        LiveSkinState none = new LiveSkinState();
        VoiceSkinSession plain = picked(other, none, new Looks());
        plain.onEvent("ks.voice.overlay", map("overlay", "full"));
        plain.onEvent("ks.voice.state", map("state", "processing"));
        plain.onEvent("ks.voice.level", map("level", 0.01));
        plain.onEvent("ks.voice.level", map("level", 0.6));
        plain.onEvent("ks.voice.appearance", map("theme", "light", "reactive", false));
        assert !none.isResultPanelExpected() : "nor do they bring one";
    }

    static void followsTheTurnWithoutVoiceText() {
        Host host = new Host();
        host.missing.add("voice.text");
        LiveSkinState state = new LiveSkinState();
        VoiceSkinSession session = picked(host, state, new Looks());
        assert host.subscriptions.contains("voice.state") && !host.subscriptions.contains("voice.text");
        session.onEvent("ks.voice.overlay", map("overlay", "full"));
        assert session.drawnLook().get() == Look.FULL && !state.isResultPanelExpected();
    }

    static void aSkinPickedAgainStartsInPlace() {
        Host host = new Host();
        LiveSkinState state = new LiveSkinState();
        VoiceSkinSession session = picked(host, state, new Looks());
        session.onEvent("ks.voice.overlay", map("overlay", "full"));
        session.onEvent("ks.voice.skin", map("selected", false));
        // A voice.text still queued from before the other skin was picked arrives.
        session.onEvent("ks.voice.text", map("tools", Arrays.asList("Search images"), "announcement", false));
        assert !state.isResultPanelExpected() : "another skin draws the turn";
        session.onEvent("ks.voice.skin", map("selected", true));
        session.onEvent("ks.voice.overlay", map("overlay", "full"));
        assert session.drawnLook().get() == Look.FULL && !state.isResultPanelExpected() : "picked again, it starts in place";
    }

    /** Background may have changed while another skin was picked; a look once see-through would stay so on screen. */
    static void pickedAgainForgetsTheOldBackground() {
        Host host = new Host();
        LiveSkinState state = new LiveSkinState();
        VoiceSkinSession session = picked(host, state, new Looks());
        PluginHost.CommandCallback oldRead = host.reads.get("getVoiceAppearance");
        session.onEvent("ks.voice.appearance", map("theme", "auto", "background", 0.5, "reactive", true));
        session.onEvent("ks.voice.skin", map("selected", false));
        assert state.appearance().backdropOpacity() == 0.5f : "a look fading out keeps its appearance";
        session.onEvent("ks.voice.skin", map("selected", true));
        session.onEvent("ks.voice.overlay", map("overlay", "full"));
        oldRead.onResult(true, map("theme", "auto", "background", 0.5, "reactive", true), null);
        host.reads.get("getVoiceAppearance").onResult(true, map("theme", "auto", "background", 1, "reactive", true), null);
        assert host.shown().opaque() : "Background is at 100 % by now";
    }

    static void pickedAgainWaitsForTheOverlay() {
        Host host = new Host();
        LiveSkinState state = new LiveSkinState();
        VoiceSkinSession session = picked(host, state, new Looks());
        PluginHost.CommandCallback olderRead = host.reads.get("getVoiceState");
        session.onEvent("ks.voice.overlay", map("overlay", "full"));
        session.onEvent("ks.voice.state", map("state", "responding"));
        session.onEvent("ks.voice.skin", map("selected", false));
        assert host.overlays.isEmpty();
        // A read from before the other skin was picked must not bring the old overlay back.
        olderRead.onResult(true, map("enabled", true, "state", "responding", "skinSelected", true, "overlay", "full"), null);
        session.onEvent("ks.voice.skin", map("selected", true));
        assert host.overlays.isEmpty() && !session.drawnLook().isPresent() : "the overlay hid while another skin was picked";
        host.reads.get("getVoiceState").onResult(true, map("enabled", true, "state", "listening", "skinSelected", true, "overlay", "docked"), null);
        assert session.drawnLook().get() == Look.DOCKED && state.phase() == Phase.LISTENING : "the fresh read decides";
    }

    static void hostsWithoutAReadStillDraw() {
        Host host = new Host();
        host.unknownCommands.add("getVoiceAppearance");
        LiveSkinState state = new LiveSkinState();
        VoiceSkinSession session = picked(host, state, new Looks());
        assert host.subscriptions.containsAll(Arrays.asList(VoiceSkinSession.TURN_EVENTS));
        session.onEvent("ks.voice.overlay", map("overlay", "full"));
        session.onEvent("ks.voice.state", map("state", "listening"));
        assert session.drawnLook().get() == Look.FULL && state.phase() == Phase.LISTENING;
    }

    static void unsupportedTurnEventsAreSkipped() {
        Host host = new Host();
        host.unsupported.add("voice.appearance");
        LiveSkinState state = new LiveSkinState();
        VoiceSkinSession session = picked(host, state, new Looks());
        assert host.subscriptions.contains("voice.overlay") && host.subscriptions.contains("voice.text") : "the rest still followed: " + host.subscriptions;
        session.onEvent("ks.voice.overlay", map("overlay", "full"));
        assert session.drawnLook().get() == Look.FULL;
        session.onEvent("ks.voice.skin", map("selected", false));
        assert !session.drawnLook().isPresent() && !host.subscriptions.contains("voice.overlay") : "and let go again";
    }

    static void eventsWithoutAPayloadAreIgnored() {
        Host host = new Host();
        LiveSkinState state = new LiveSkinState();
        VoiceSkinSession session = picked(host, state, new Looks());
        session.onEvent("ks.voice.overlay", map("overlay", "full"));
        for (String event : VoiceSkinSession.TURN_EVENTS) session.onEvent("ks." + event, null);
        session.onEvent("ks.voice.skin", null);
        assert session.drawnLook().get() == Look.FULL : "nothing changed";
    }

    static void anyRefusalAtStartOnlyLogsIt() {
        Host host = new Host();
        host.refusal = new IllegalStateException("Not ready");
        VoiceSkinSession session = new VoiceSkinSession(new LiveSkinState(), new Looks());
        session.start(host);
        assert host.logs.size() == 1 && host.logs.get(0).contains("Not ready") : host.logs;
        assert host.reads.isEmpty() && !session.drawnLook().isPresent() : "the skin stays away";
        Host older = new Host();
        older.older = true;
        new VoiceSkinSession(new LiveSkinState(), new Looks()).start(older);
        assert older.logs.isEmpty() : "an older host is no news";
    }
}
