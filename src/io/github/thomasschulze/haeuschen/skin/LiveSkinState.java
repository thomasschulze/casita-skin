// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.haeuschen.skin;

import io.github.thomasschulze.haeuschen.animation.Phase;

/**
 * What the skin draws right now. The session writes it on the plugin's worker thread as events arrive; the views
 * read it on the main thread every frame. Each field is replaced whole, so a reader never sees half an update.
 */
public final class LiveSkinState {
    private volatile Phase phase = Phase.IDLE;
    private volatile float level;
    private volatile VoiceAppearance appearance = VoiceAppearance.DEFAULT;
    private volatile SkinSettings settings = SkinSettings.DEFAULT;

    public Phase phase() { return phase; }
    public float level() { return level; }
    public VoiceAppearance appearance() { return appearance; }
    public SkinSettings settings() { return settings; }

    void setPhase(Phase phase) { this.phase = phase; }
    void setLevel(float level) { this.level = level; }
    void setAppearance(VoiceAppearance appearance) { this.appearance = appearance; }
    public void setSettings(SkinSettings settings) { this.settings = settings; }

    /** Back to how a fresh plugin starts, keeping the settings, which KS passes again on start. */
    void reset() {
        phase = Phase.IDLE;
        level = 0;
        appearance = VoiceAppearance.DEFAULT;
    }
}
