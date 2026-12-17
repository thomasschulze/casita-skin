// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.nabucasa.skin;

import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;
import me.jxl.kiosk.plugins.PluginHost;

/**
 * Follows Voice Satellite for the skin and shows the overlay in the look KS asks for while the skin is picked. Only
 * the skin choice is followed all along; the turn's events are followed only while the skin is picked, so the plugin
 * costs nothing while another skin draws the turn. Events win over reads, which may be older. Callbacks run on the
 * plugin's serialized worker; the methods are synchronized for the read callbacks. Of {@code voice.text} it reads only
 * the tool lines, to know when KS will show a result panel; the words said and answered are not kept.
 */
public final class VoiceSkinSession {
    /** The overlay's key. */
    static final String OVERLAY_KEY = "nabucasa";
    /** The turn's events, followed only while the skin is picked. */
    static final String[] TURN_EVENTS = {"voice.overlay", "voice.level", "voice.state", "voice.appearance", "voice.text"};

    private final LiveSkinState state;
    private final OverlayLooks looks;
    private final SpeechOnset onset = new SpeechOnset();
    private PluginHost host;
    /** Bumped on every start and stop, so replies to an earlier session are dropped. */
    private int generation;
    private boolean selected;
    private boolean following;
    private String overlay = "hidden";
    private Look drawn;
    private String voiceState = "idle";
    private boolean satelliteEnabled = true;
    /** Counts events, so a read only applies what no newer event already said. */
    private int skinEvents;
    private int overlayEvents;
    private int stateEvents;
    private int appearanceEvents;

    public VoiceSkinSession(LiveSkinState state, OverlayLooks looks) {
        this.state = state;
        this.looks = looks;
    }

    public synchronized void start(PluginHost host) {
        this.host = host;
        generation++;
        try {
            host.subscribe("voice.skin");
        } catch (IllegalArgumentException | UnsupportedOperationException olderHost) {
            // Kiosk Satellite versions without voice skins never list this one.
            return;
        }
        readVoiceState();
    }

    public synchronized void onEvent(String event, Map<String, Object> payload) {
        if (host == null) return;
        switch (event) {
            case "ks.voice.skin":
                skinEvents++;
                selected = Boolean.TRUE.equals(payload.get("selected"));
                follow();
                break;
            case "ks.voice.overlay":
                overlayEvents++;
                String previous = overlay;
                overlay = String.valueOf(payload.get("overlay"));
                // The overlay coming up is a good moment to learn whether Voice Satellite is on, which only a read says.
                if (!Look.isShown(previous) && Look.isShown(overlay)) readVoiceState();
                break;
            case "ks.voice.state":
                stateEvents++;
                enterVoiceState(String.valueOf(payload.get("state")));
                // Only a running Voice Satellite sends events.
                satelliteEnabled = true;
                break;
            case "ks.voice.level":
                Object heard = payload.get("level");
                float level = heard instanceof Number ? ((Number) heard).floatValue() : 0;
                state.setLevel(level);
                // The answer can be audible before KS says responding; VoicePhases decides when that matters.
                if (onset.startsSpeech(level)) update();
                return;
            case "ks.voice.appearance":
                appearanceEvents++;
                state.setAppearance(VoiceAppearance.from(payload));
                return;
            case "ks.voice.text":
                forecastResultPanel(payload);
                return;
            default:
                return;
        }
        update();
    }

    public synchronized void stop() {
        if (host != null && drawn != null) host.hideOverlay(OVERLAY_KEY);
        host = null;
        generation++;
        selected = following = false;
        overlay = "hidden";
        drawn = null;
        voiceState = "idle";
        satelliteEnabled = true;
        onset.reset();
        state.reset();
    }

    /** The look on screen, or empty while nothing is drawn. */
    public synchronized Optional<Look> drawnLook() { return Optional.ofNullable(drawn); }

    /** Subscribes to the turn while the skin is picked and lets it go when another skin is. */
    private void follow() {
        if (selected == following) return;
        following = selected;
        for (String event : TURN_EVENTS) {
            try {
                if (following) host.subscribe(event);
                else host.unsubscribe(event);
            } catch (IllegalArgumentException olderHost) {
                // An event this Kiosk Satellite does not have.
            }
        }
        if (!following) {
            forgetTurn();
            return;
        }
        readVoiceState();
        readAppearance();
    }

    /**
     * Forgets the overlay and the turn once their events are no longer followed, so picking the skin again waits for
     * a fresh read or event instead of showing what was true back then. Counts as an event, so an older read that is
     * still on its way does not bring them back.
     */
    private void forgetTurn() {
        overlayEvents++;
        stateEvents++;
        overlay = "hidden";
        voiceState = "idle";
        onset.reset();
    }

    private void readVoiceState() {
        int current = generation, skin = skinEvents, shown = overlayEvents, turn = stateEvents;
        read("getVoiceState", data -> {
            if (current != generation) return;
            if (skin == skinEvents) selected = Boolean.TRUE.equals(data.get("skinSelected"));
            if (shown == overlayEvents && data.get("overlay") instanceof String) overlay = (String) data.get("overlay");
            if (turn == stateEvents) {
                if (data.get("state") instanceof String) enterVoiceState((String) data.get("state"));
                satelliteEnabled = !Boolean.FALSE.equals(data.get("enabled"));
            }
            follow();
            update();
        });
    }

    private void readAppearance() {
        int current = generation, heard = appearanceEvents;
        read("getVoiceAppearance", data -> {
            if (current == generation && heard == appearanceEvents) state.setAppearance(VoiceAppearance.from(data));
        });
    }

    private void read(String command, Consumer<Map<?, ?>> reply) {
        try {
            host.executeCommand(command, Collections.<String, Object>emptyMap(), (ok, data, error) -> {
                synchronized (VoiceSkinSession.this) {
                    if (ok && data instanceof Map && host != null) reply.accept((Map<?, ?>) data);
                }
            });
        } catch (UnsupportedOperationException | IllegalArgumentException olderHost) {
            // A Kiosk Satellite without this command; events alone still bring the skin up.
        }
    }

    /**
     * Takes Voice Satellite's state; a new one listens for the answer afresh. Leaving {@code idle} starts a new
     * interaction, such as a wake word, a {@code vs_show} or an announcement, whose view KS starts without the last
     * result panel even while the overlay stays up. A follow-up goes from {@code responding} straight to
     * {@code listening} and keeps the panel.
     */
    private void enterVoiceState(String next) {
        if (next.equals(voiceState)) return;
        if ("idle".equals(voiceState)) state.setResultPanelExpected(false);
        voiceState = next;
        onset.restart();
    }

    /**
     * Expects KS's result panel once a tool of the turn makes one, and only while the skin draws, so a late event
     * cannot carry into a later turn. An announcement shows no panel; a follow-up without such tools leaves the last
     * panel up, as KS does.
     */
    private void forecastResultPanel(Map<String, Object> text) {
        if (Boolean.TRUE.equals(text.get("announcement"))) state.setResultPanelExpected(false);
        else if (drawn != null && ResultPanelForecast.expectsPanel(text.get("tools"))) state.setResultPanelExpected(true);
    }

    /** Shows the look KS asks for while the skin is picked, and nothing otherwise. */
    private void update() {
        state.setPhase(VoicePhases.of(voiceState, satelliteEnabled, onset.speechHeard()));
        Look want = selected ? Look.forOverlay(overlay) : null;
        // KS clears its result panel with the overlay, too; nothing drawn means no panel to step aside for.
        if (want == null) state.setResultPanelExpected(false);
        if (want == drawn) return;
        drawn = want;
        if (want == null) {
            host.hideOverlay(OVERLAY_KEY);
            state.setLevel(0);
        } else {
            host.showOverlay(OVERLAY_KEY, looks.spec(want), looks.factory(want));
        }
    }
}
