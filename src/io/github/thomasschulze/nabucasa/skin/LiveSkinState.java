// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.nabucasa.skin;

import io.github.thomasschulze.nabucasa.animation.Phase;

/**
 * What the skin draws right now. The session writes it on the plugin's worker thread as events arrive; the views
 * read it on the main thread every frame. Each field is replaced whole, so a reader never sees half an update.
 */
public final class LiveSkinState {
    private volatile Phase phase = Phase.IDLE;
    private volatile float level;
    private volatile VoiceAppearance appearance = VoiceAppearance.DEFAULT;
    private volatile SkinSettings settings = SkinSettings.DEFAULT;
    private volatile boolean resultPanelExpected;

    public Phase phase() { return phase; }
    public float level() { return level; }
    public VoiceAppearance appearance() { return appearance; }
    public SkinSettings settings() { return settings; }
    /**
     * Whether KS is expected to show a result panel over the full screen look, which the house steps aside for. A
     * forecast from the turn's tools: KS does not tell plugins about its panel.
     */
    public boolean isResultPanelExpected() { return resultPanelExpected; }

    void setPhase(Phase phase) { this.phase = phase; }
    void setLevel(float level) { this.level = level; }
    void setAppearance(VoiceAppearance appearance) { this.appearance = appearance; }
    void setResultPanelExpected(boolean expected) { this.resultPanelExpected = expected; }
    public void setSettings(SkinSettings settings) { this.settings = settings; }

    /** Back to how a fresh plugin starts, keeping the settings, which KS passes again on start. */
    void reset() {
        phase = Phase.IDLE;
        level = 0;
        appearance = VoiceAppearance.DEFAULT;
        resultPanelExpected = false;
    }
}
