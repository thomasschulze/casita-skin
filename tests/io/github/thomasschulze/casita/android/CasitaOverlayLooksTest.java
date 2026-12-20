// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.android;

import io.github.thomasschulze.casita.animation.CasitaAnimator;
import io.github.thomasschulze.casita.animation.SunPosition;
import io.github.thomasschulze.casita.skin.LiveSkinState;
import io.github.thomasschulze.casita.skin.Look;
import io.github.thomasschulze.casita.skin.SkinFrameSource;
import java.util.Random;
import me.jxl.kiosk.plugins.OverlaySpec;

/** Only where the looks sit and what KS may assume about them; the tests draw no view. */
public final class CasitaOverlayLooksTest {
    private static final LiveSkinState STATE = new LiveSkinState();
    private static final CasitaOverlayLooks LOOKS =
            new CasitaOverlayLooks(STATE, new SkinFrameSource(STATE, () -> SunPosition.TYPICAL_DAY, new CasitaAnimator(new Random(1))));

    public static void main(String[] args) {
        theFullLookIsOpaqueWhenAsked();
        theDockedLookNeverIs();
        System.out.println("CasitaOverlayLooksTest passed");
    }

    /** KS takes an opaque overlay only in its top layer, filling the screen with no inset. */
    static void theFullLookIsOpaqueWhenAsked() {
        OverlaySpec spec = LOOKS.spec(Look.FULL, true);
        assert spec.opaque() && spec.onTop();
        assert spec.width() == OverlaySpec.FILL && spec.height() == OverlaySpec.FILL && spec.inset() == 0;
        assert !LOOKS.spec(Look.FULL, false).opaque() : "a see-through backdrop needs the dashboard under it";
    }

    /** KS refuses an opaque overlay that does not fill the screen, so the card must not claim to be one. */
    static void theDockedLookNeverIs() {
        assert !LOOKS.spec(Look.DOCKED, true).opaque();
    }
}
