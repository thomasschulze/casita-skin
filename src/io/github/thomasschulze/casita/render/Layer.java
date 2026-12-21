// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

/** Which side of the house a part of the weather is drawn on. */
enum Layer {
    /** Behind the house, where most of the weather goes. */
    BEHIND_HOUSE,
    /** In front of the house: a little of it, faint enough to keep the house easy to see. */
    IN_FRONT;

    /** The number of the {@code k}th thing of one kind on this side, counted down from -1 in front, so no two of the kind share their noise. */
    int numbered(int k) { return this == IN_FRONT ? -1 - k : k; }
}
