// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.skin;

import io.github.thomasschulze.casita.animation.MouthDrive;
import io.github.thomasschulze.casita.animation.Phase;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public final class SkinSettingsTest {
    public static void main(String[] args) {
        Map<String, Object> values = new HashMap<>();
        values.put(SkinSettings.HOUSE_COLOR_KEY, "#ff8800");
        values.put(SkinSettings.BODY_MOTION_KEY, false);
        SkinSettings settings = SkinSettings.from(values);
        assert settings.houseColor().getAsInt() == 0xFFFF8800 && !settings.isBodyMotionEnabled();
        values.put(SkinSettings.HOUSE_COLOR_KEY, "orange");
        assert !SkinSettings.from(values).houseColor().isPresent() : "a bad color leaves the default to the drawing";
        assert SkinSettings.from(Collections.<String, Object>emptyMap()).isBodyMotionEnabled();
        assert !SkinSettings.DEFAULT.houseColor().isPresent();
        assert SkinSettings.from(null) == SkinSettings.DEFAULT : "no map, the defaults";
        assert !SkinSettings.DEFAULT.isSolid() && !settings.isSolid() : "the flat look by default";
        values.put(SkinSettings.SOLID_KEY, true);
        assert SkinSettings.from(values).isSolid();
        values.put(SkinSettings.SOLID_KEY, "true");
        assert !SkinSettings.from(values).isSolid() : "only a real true turns the 3D look on";

        Map<String, Object> appearance = new HashMap<>();
        appearance.put("theme", "light");
        appearance.put("background", 0.4);
        appearance.put("reactive", false);
        VoiceAppearance light = VoiceAppearance.from(appearance);
        assert !light.isDark(true) && light.backdropOpacity() == 0.4f && light.mouthDrive() == MouthDrive.BABBLE;
        assert VoiceAppearance.DEFAULT.isDark(true) && !VoiceAppearance.DEFAULT.isDark(false);
        assert VoiceAppearance.DEFAULT.backdropOpacity() == 1 && VoiceAppearance.DEFAULT.mouthDrive() == MouthDrive.VOICE_LEVEL;

        assert VoicePhases.of("listening", true, false) == Phase.LISTENING;
        assert VoicePhases.of("processing", true, false) == Phase.THINKING;
        assert VoicePhases.of("processing", true, true) == Phase.SPEAKING : "the answer is already audible";
        assert VoicePhases.of("responding", true, false) == Phase.SPEAKING;
        assert VoicePhases.of("idle", true, false) == Phase.IDLE;
        assert VoicePhases.of("listening", false, false) == Phase.SLEEPING;
        System.out.println("SkinSettingsTest passed");
    }
}
