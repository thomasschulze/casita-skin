// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.skin;

import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;
import me.jxl.kiosk.plugins.OverlaySpec;
import me.jxl.kiosk.plugins.PluginHost;

/**
 * Follows Voice Satellite for the skin and shows the overlay in the look KS asks for while the skin is picked. Only the
 * skin choice is followed all along; the turn's events are followed only while the skin is picked, so the plugin costs
 * nothing while another skin draws the turn. Events win over reads, which may be older. Callbacks run on the plugin's
 * serialized worker; the methods are synchronized for the read callbacks. Of {@code voice.text} it reads only the tool
 * lines and whether it is an announcement, to know when KS will show a result panel; the words said and answered are
 * not read. A Kiosk Satellite that lacks an event or a command refuses it with an IllegalArgumentException or an
 * UnsupportedOperationException; the session does without it. Only the first subscription, in {@link #start}, also
 * survives any other refusal, so the plugin's other parts start all the same; elsewhere such a failure is a bug and
 * shows.
 */
public final class VoiceSkinSession {
    /** The overlay's key. */
    static final String OVERLAY_KEY = "casita";
    /** The turn's events, followed only while the skin is picked. */
    static final String[] TURN_EVENTS = {"voice.overlay", "voice.level", "voice.state", "voice.appearance", "voice.text"};

    private final LiveSkinState state;
    private final OverlayLooks looks;
    private final SpeechOnset onset = new SpeechOnset();
    private final ResultPanelExpectation resultPanel = new ResultPanelExpectation();
    private PluginHost host;
    /** Bumped on every start and stop, so replies to an earlier session are dropped. */
    private int generation;
    private boolean selected;
    private boolean following;
    private String overlay = "hidden";
    private Look drawn;
    /** Whether {@link #drawn} was shown as opaque. */
    private boolean drawnOpaque;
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
        } catch (RuntimeException refused) {
            host.log("Kiosk Satellite refused the voice skin's events, so the skin stays away: " + refused);
            return;
        }
        readVoiceState();
    }

    /** Takes an event KS sends; one without a payload is ignored. */
    public synchronized void onEvent(String event, Map<String, Object> payload) {
        if (host == null || payload == null) return;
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
                applyAppearance(payload);
                return;
            case "ks.voice.text":
                state.setResultPanelExpected(resultPanel.onTextHeard(payload, drawn != null));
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
        // Both forget the result panel: the session's expectation and what the drawing thread reads.
        resultPanel.reset();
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
            } catch (IllegalArgumentException | UnsupportedOperationException olderHost) {
                // An event this Kiosk Satellite does not have.
            }
        }
        if (!following) {
            forgetTurn();
            return;
        }
        // The appearance may have changed while another skin was picked. Forgotten only now, as a look still fading out
        // draws with it; read first, as a look that is up already needs it.
        state.setAppearance(VoiceAppearance.DEFAULT);
        readAppearance();
        readVoiceState();
    }

    /**
     * Forgets the overlay and the turn once their events are no longer followed, so picking the skin again waits for
     * a fresh read or event instead of showing what was true back then. Counts as an event, so an older read that is
     * still on its way does not bring them back, nor an old appearance.
     */
    private void forgetTurn() {
        overlayEvents++;
        stateEvents++;
        appearanceEvents++;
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
            if (current == generation && heard == appearanceEvents) applyAppearance(data);
        });
    }

    private void applyAppearance(Map<?, ?> settings) {
        state.setAppearance(VoiceAppearance.from(settings));
        if (drawn != null) show(drawn);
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
     * interaction (see {@link ResultPanelExpectation#onInteractionStarted()}).
     */
    private void enterVoiceState(String next) {
        if (next.equals(voiceState)) return;
        if ("idle".equals(voiceState)) state.setResultPanelExpected(resultPanel.onInteractionStarted());
        voiceState = next;
        onset.restart();
    }

    /** Shows the look KS asks for while the skin is picked, and nothing otherwise. */
    private void update() {
        state.setPhase(VoicePhases.of(voiceState, satelliteEnabled, onset.speechHeard()));
        Look want = selected ? Look.forOverlay(overlay) : null;
        if (want != null) {
            show(want);
            return;
        }
        state.setResultPanelExpected(resultPanel.onOverlayGone());
        if (drawn == null) return;
        drawn = null;
        host.hideOverlay(OVERLAY_KEY);
        state.setLevel(0);
    }

    /**
     * Shows {@code look} unless it is on screen already. Being opaque is part of the overlay, so a look that turns
     * see-through is shown again; it then swaps in place, without another entrance. It is not shown again to turn
     * opaque: a see-through view draws an opaque backdrop just as well, and KS stops a plugin that changes its
     * overlays more than eight times a second, as a Background moving back and forth across 100 % otherwise could.
     */
    private void show(Look look) {
        boolean opaque = look == Look.FULL && state.appearance().isBackdropOpaque();
        if (look == drawn && (opaque || !drawnOpaque)) return;
        OverlaySpec spec = looks.spec(look, opaque);
        if (look == drawn) spec.enter(OverlaySpec.NONE);
        drawn = look;
        drawnOpaque = opaque;
        host.showOverlay(OVERLAY_KEY, spec, looks.factory(look, opaque));
    }
}
