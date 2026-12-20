// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Pose;
import io.github.thomasschulze.casita.animation.SunPosition;
import java.util.Collections;
import java.util.List;

public final class VoiceHouseTest {
    private static final CasitaStyle FLAT = CasitaStyle.of(CasitaStyle.DEFAULT_BODY_COLOR), LIT = FLAT.withSoftLight(true);
    private static final FigureFit FIT = FigureFit.within(0, 0, 400, 400, FigureFit.FULL_SCREEN_PADDING);

    public static void main(String[] args) {
        byDayItLooksAsBeforeTheLightFollowedTheSun();
        theLightFollowsTheSunFromFrameToFrame();
        withoutASoftLightTheSunChangesNothing();
        System.out.println("VoiceHouseTest passed");
    }

    /** The near and far end of the default blue's shading, as version 3.7.0 drew them. */
    static void byDayItLooksAsBeforeTheLightFollowedTheSun() {
        for (SunPosition sun : new SunPosition[] {SunPosition.TYPICAL_DAY, SunPosition.rising(15), SunPosition.setting(50)}) {
            assert draw(new VoiceHouse(), LIT, sun).get(0).equals("shaded FF2AC0E1 FF17A3D1") : sun + ": " + draw(new VoiceHouse(), LIT, sun).get(0);
        }
    }

    /** One house draws on and on, as on the kiosk: a later sun gives another light, the same sun the same one. */
    static void theLightFollowsTheSunFromFrameToFrame() {
        VoiceHouse house = new VoiceHouse();
        List<String> noon = draw(house, LIT, SunPosition.TYPICAL_DAY), dusk = draw(house, LIT, SunPosition.setting(-4));
        List<String> dawn = draw(house, LIT, SunPosition.rising(-4)), night = draw(house, LIT, SunPosition.TYPICAL_NIGHT);
        assert !noon.equals(dusk) && !dusk.equals(night) && !dawn.equals(dusk) : "each hour its light, the morning its own";
        assert draw(house, LIT, SunPosition.setting(-4)).equals(dusk) && draw(new VoiceHouse(), LIT, SunPosition.setting(-4)).equals(dusk);
    }

    static void withoutASoftLightTheSunChangesNothing() {
        List<String> noon = draw(new VoiceHouse(), FLAT, SunPosition.TYPICAL_DAY), night = draw(new VoiceHouse(), FLAT, SunPosition.TYPICAL_NIGHT);
        assert noon.equals(night) && noon.get(0).equals("outline FF18BCF2") : "the flat look at any hour: " + night;
        assert Collections.frequency(night, "oval FFF2F4F9") == 2 : "with its white eyes: " + night;
    }

    private static List<String> draw(VoiceHouse house, CasitaStyle style, SunPosition sun) {
        CasitaRendererTest.Recorder recorder = new CasitaRendererTest.Recorder();
        house.draw(recorder, Pose.NEUTRAL, style, FIT, sun);
        return recorder.calls;
    }
}
