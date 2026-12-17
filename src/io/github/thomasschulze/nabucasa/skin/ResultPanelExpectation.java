// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.nabucasa.skin;

import java.util.Map;

/**
 * Whether KS is expected to show a result panel, which the house steps aside for, decided in one place from the
 * events of the turn. KS does not tell plugins about its panel, so this follows how KS treats it: a tool of the turn
 * brings one, a new interaction or an announcement starts without it, and it goes with the overlay. Its rules depend
 * on the order in which Kiosk Satellite sends its events. Each event returns the expectation it leads to, which the
 * session passes on to {@link LiveSkinState} for the drawing thread in the same step. Not thread safe: the session
 * calls it on its worker.
 */
final class ResultPanelExpectation {
    private boolean expected;

    /**
     * Voice Satellite left {@code idle}: a new interaction starts, such as a wake word, a {@code vs_show} or an
     * announcement, and KS starts its view without the last panel even while the overlay stays up. A follow-up goes
     * from {@code responding} straight to {@code listening}, which is no new interaction, and keeps the panel.
     *
     * @return whether a result panel is expected now
     */
    boolean onInteractionStarted() { return expected = false; }

    /**
     * A {@code voice.text} of the turn. An announcement shows no panel. A text whose tools make a panel brings one,
     * but only while the skin is {@code drawing}, so a late event cannot carry into a later turn. A text without such
     * tools leaves the last panel up, as KS does through a follow-up.
     *
     * @param voiceText the payload of the {@code voice.text} event
     * @param drawing whether the skin draws its overlay now
     * @return whether a result panel is expected now
     */
    boolean onTextHeard(Map<String, Object> voiceText, boolean drawing) {
        if (Boolean.TRUE.equals(voiceText.get("announcement"))) expected = false;
        else if (drawing && ResultPanelForecast.expectsPanel(voiceText.get("tools"))) expected = true;
        return expected;
    }

    /**
     * Nothing is drawn any more: KS clears its panel with the overlay, so there is no panel to step aside for.
     *
     * @return whether a result panel is expected now
     */
    boolean onOverlayGone() { return expected = false; }

    /** Back to how a fresh session starts. */
    void reset() { expected = false; }

    /** Whether KS is expected to show a result panel now. */
    boolean expected() { return expected; }
}
