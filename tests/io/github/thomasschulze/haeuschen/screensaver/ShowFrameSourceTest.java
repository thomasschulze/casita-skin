// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.haeuschen.screensaver;

import io.github.thomasschulze.haeuschen.animation.ShowAnimator;
import io.github.thomasschulze.haeuschen.animation.ShowFrame;
import io.github.thomasschulze.haeuschen.animation.Trick;
import io.github.thomasschulze.haeuschen.animation.Weather;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

public final class ShowFrameSourceTest {
    public static void main(String[] args) {
        appliesChangedSettingsAtOnce();
        showsTheWeatherAsItChanges();
        System.out.println("ShowFrameSourceTest passed");
    }

    static void appliesChangedSettingsAtOnce() {
        Map<String, Object> onlyFlips = new HashMap<>();
        for (Trick act : Trick.values()) onlyFlips.put(act.settingsKey(), false);
        onlyFlips.put(Trick.FLIP.settingsKey(), true);
        onlyFlips.put(ShowSettings.PAUSE_KEY, 5);
        Map<String, Object> none = new HashMap<>(onlyFlips);
        none.put(Trick.FLIP.settingsKey(), false);

        ShowSettings[] settings = {ShowSettings.from(onlyFlips)};
        ShowFrameSource frames = new ShowFrameSource(() -> settings[0], () -> Weather.UNKNOWN, new ShowAnimator(new Random(3)));
        int flips = 0;
        long ms = 0;
        for (; ms < 60_000; ms += 16) {
            ShowFrame frame = frames.frameAt(ms);
            assert !frame.trick().isPresent() || frame.trick().get() == Trick.FLIP : frame.trick();
            if (frame.trick().isPresent()) flips++;
        }
        assert flips > 0 : "flips with a short rest";
        settings[0] = ShowSettings.from(none);
        // A flip under way ends; after it the house only rests.
        for (long end = ms + Trick.FLIP.durationMillis(); ms < end; ms += 16) frames.frameAt(ms);
        for (long end = ms + 60_000; ms < end; ms += 16) assert !frames.frameAt(ms).trick().isPresent();
    }

    static void showsTheWeatherAsItChanges() {
        Weather[] weather = {Weather.UNKNOWN};
        ShowFrameSource frames = new ShowFrameSource(() -> ShowSettings.DEFAULT, () -> weather[0], new ShowAnimator(new Random(4)));
        assert frames.frameAt(0).weather() == Weather.UNKNOWN;
        weather[0] = Weather.SNOW;
        assert frames.frameAt(16).weather() == Weather.SNOW : "the next frame shows it";
    }
}
