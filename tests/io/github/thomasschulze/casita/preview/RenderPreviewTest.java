// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.preview;

import io.github.thomasschulze.casita.animation.Act;
import io.github.thomasschulze.casita.animation.ActStage;
import io.github.thomasschulze.casita.animation.ShowFrame;
import java.util.Arrays;
import java.util.List;

/** The preview of a single act: which act a name means, and that its animation runs as long as the act does. */
public final class RenderPreviewTest {
    public static void main(String[] args) {
        anActIsNamedInAnyCase();
        aWrongNameListsEveryAct();
        everyActPlaysByDayAtItsOwnPace();
        System.out.println("RenderPreviewTest passed");
    }

    static void anActIsNamedInAnyCase() {
        for (String name : new String[] {"DANCE_PARTY", "dance_party", "Dance_Party"}) {
            assert RenderPreview.actNamed(name) == Act.DANCE_PARTY : name;
        }
    }

    static void aWrongNameListsEveryAct() {
        String message = null;
        try {
            RenderPreview.actNamed("dance_part");
        } catch (IllegalArgumentException error) {
            message = error.getMessage();
        }
        assert message != null && message.contains("dance_part") : message;
        List<String> named = Arrays.asList(message.split("[ ,.]+"));
        for (Act act : Act.values()) assert named.contains(act.name()) : act + " is missing: " + message;
    }

    static void everyActPlaysByDayAtItsOwnPace() {
        for (Act act : Act.values()) {
            ActStage stage = RenderPreview.stageByDay(act);
            List<ShowFrame> frames = RenderPreview.animationFrames(stage);
            for (ShowFrame frame : frames) assert frame.daylight().isDay() != act.needsNightSky() : act + " is shown in the wrong light";
            long shown = frames.size() * 40L, meant = act.durationMillis() + 600;
            assert Math.abs(shown - meant) <= 40 : act + " with its pause lasts " + meant + " ms, shown in " + shown;
        }
    }
}
