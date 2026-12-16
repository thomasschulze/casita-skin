// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.haeuschen.render;

/** Which side of the house a part of the weather is drawn on. */
enum Layer {
    /** Behind the house, where most of the weather goes. */
    BEHIND_HOUSE,
    /** In front of the house: a little of it, faint enough to keep the house easy to see. */
    IN_FRONT
}
