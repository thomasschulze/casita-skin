// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.preview;

import io.github.thomasschulze.casita.animation.CasitaAnimator;
import io.github.thomasschulze.casita.animation.MouthDrive;
import io.github.thomasschulze.casita.animation.MouthShape;
import io.github.thomasschulze.casita.animation.Phase;
import io.github.thomasschulze.casita.animation.Pose;
import java.util.Random;

public final class VoiceTurnScriptTest {
    public static void main(String[] args) {
        answersInWholeSyllablesUntilTheLast();
        System.out.println("VoiceTurnScriptTest passed");
    }

    /** The README's animation shows this turn; a mouth that only twitches does not look like talking. */
    static void answersInWholeSyllablesUntilTheLast() {
        CasitaAnimator animator = new CasitaAnimator(new Random(7));
        int syllables = 0;
        float before = 0, last = 0;
        for (long ms = 0; ms < VoiceTurnScript.END_MS; ms += 20) {
            Phase phase = VoiceTurnScript.phaseAt(ms);
            Pose pose = animator.poseAt(ms, phase, VoiceTurnScript.levelAt(ms), MouthDrive.VOICE_LEVEL);
            float openness = pose.mouth() == MouthShape.OPEN ? pose.mouthOpenness() : 0;
            if (last > before && last >= openness) {
                syllables++;
                assert last > 0.4f : "a whole syllable, no twitch, at " + (ms - 20) + ": " + last;
            }
            if (last > 0 && openness == 0) assert last < 0.1f : "the mouth closes before it smiles: " + last;
            before = last;
            last = openness;
        }
        assert syllables >= 8 : "it talks a while: " + syllables;
    }
}
