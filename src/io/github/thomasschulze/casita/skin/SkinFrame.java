// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.skin;

import io.github.thomasschulze.casita.animation.Pose;

/** One frame of the voice skin: the house's pose and how far it has stepped aside, both at the same moment. Immutable. */
public final class SkinFrame {
    private final Pose pose;
    private final float amountAside;

    SkinFrame(Pose pose, float amountAside) {
        this.pose = pose;
        this.amountAside = amountAside;
    }

    public Pose pose() { return pose; }

    /**
     * How far the house has stepped aside for KS's result panel, from 0 in place to 1 fully aside. Only the full screen
     * look uses it; docked, KS shows no panel and the card stays as it is.
     */
    public float amountAside() { return amountAside; }
}
