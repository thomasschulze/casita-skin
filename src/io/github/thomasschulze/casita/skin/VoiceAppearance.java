// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.skin;

import io.github.thomasschulze.casita.animation.Easing;
import io.github.thomasschulze.casita.animation.MouthDrive;
import java.util.Map;

/** Voice Satellite > Appearance as a skin follows it. Text size does not apply: this skin shows no text. Immutable. */
public final class VoiceAppearance {
    /** Voice Only's backdrop is opaque by default. */
    static final float DEFAULT_BACKDROP_OPACITY = 1f;
    public static final VoiceAppearance DEFAULT = new VoiceAppearance("auto", null, true);

    private final String theme;
    private final Float background;
    private final boolean reactive;

    private VoiceAppearance(String theme, Float background, boolean reactive) {
        this.theme = theme;
        this.background = background;
        this.reactive = reactive;
    }

    /** From the {@code getVoiceAppearance} reply or a {@code voice.appearance} event. */
    static VoiceAppearance from(Map<?, ?> settings) {
        String theme = settings.get("theme") instanceof String ? (String) settings.get("theme") : "auto";
        Float background = settings.get("background") instanceof Number ? ((Number) settings.get("background")).floatValue() : null;
        return new VoiceAppearance(theme, background, !Boolean.FALSE.equals(settings.get("reactive")));
    }

    /** Whether to draw the dark palette: Light and Dark force theirs, Auto follows the KS theme. */
    public boolean isDark(boolean ksThemeDark) {
        if ("dark".equals(theme)) return true;
        if ("light".equals(theme)) return false;
        return ksThemeDark;
    }

    /** The full screen backdrop's opacity, 0 to 1: the Background setting, or opaque for Skin default. */
    public float backdropOpacity() {
        return background == null ? DEFAULT_BACKDROP_OPACITY : Easing.clamp01(background);
    }

    /** Whether nothing under the full screen backdrop shows through. */
    boolean isBackdropOpaque() { return backdropOpacity() >= 1; }

    /** The voice level drives the mouth, unless Reactive activity bar is off: KS then sends no level, so it babbles. */
    public MouthDrive mouthDrive() { return reactive ? MouthDrive.VOICE_LEVEL : MouthDrive.BABBLE; }
}
