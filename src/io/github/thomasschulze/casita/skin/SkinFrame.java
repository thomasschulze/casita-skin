// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.skin;

import io.github.thomasschulze.casita.animation.Pose;
import io.github.thomasschulze.casita.animation.SunPosition;

/** One frame of the voice skin: the house's pose, how far it has stepped aside and the sun that lights it, all at the same
 * moment. Immutable. */
public final class SkinFrame {
    private final Pose pose;
    private final float amountAside;
    private final SunPosition sun;

    SkinFrame(Pose pose, float amountAside, SunPosition sun) {
        this.pose = pose;
        this.amountAside = amountAside;
        this.sun = sun;
    }

    public Pose pose() { return pose; }

    /**
     * How far the house has stepped aside for KS's result panel, from 0 in place to 1 fully aside. Only the full screen
     * look uses it; docked, KS shows no panel and the card stays as it is.
     */
    public float amountAside() { return amountAside; }

    /** Where the sun stands as shown, for the soft light on the house: gliding toward where it should, or there. */
    public SunPosition sun() { return sun; }
}
