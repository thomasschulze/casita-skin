// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.haeuschen.skin;

import io.github.thomasschulze.haeuschen.animation.Phase;
import io.github.thomasschulze.haeuschen.render.CasitaStyle;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public final class SkinSettingsTest {
    public static void main(String[] args) {
        Map<String, Object> values = new HashMap<>();
        values.put("houseColor", "#ff8800");
        values.put("gestures", false);
        SkinSettings settings = SkinSettings.from(values);
        assert settings.houseColor() == 0xFFFF8800 && !settings.gestures();
        values.put("houseColor", "orange");
        assert SkinSettings.from(values).houseColor() == CasitaStyle.DEFAULT_BODY : "a bad color keeps the default";
        assert SkinSettings.from(Collections.<String, Object>emptyMap()).gestures();

        Map<String, Object> appearance = new HashMap<>();
        appearance.put("theme", "light");
        appearance.put("background", 0.4);
        appearance.put("reactive", false);
        VoiceAppearance light = VoiceAppearance.from(appearance);
        assert !light.isDark(true) && light.backdropOpacity() == 0.4f && !light.reactive();
        assert VoiceAppearance.DEFAULT.isDark(true) && !VoiceAppearance.DEFAULT.isDark(false);
        assert VoiceAppearance.DEFAULT.backdropOpacity() == 1 && VoiceAppearance.DEFAULT.reactive();

        assert VoicePhases.of("listening", true) == Phase.LISTENING;
        assert VoicePhases.of("processing", true) == Phase.THINKING;
        assert VoicePhases.of("responding", true) == Phase.SPEAKING;
        assert VoicePhases.of("idle", true) == Phase.IDLE;
        assert VoicePhases.of("listening", false) == Phase.SLEEPING;
        System.out.println("SkinSettingsTest passed");
    }
}
