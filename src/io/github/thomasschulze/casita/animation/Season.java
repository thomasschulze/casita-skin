// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/** The four seasons of the screensaver's year, each with the day it starts to come in the north; see {@link TimeOfYear}. */
public enum Season {
    /** From 1 March, there in full from 29 March to 17 May. */
    SPRING(59),
    /** From 18 May, there in full from 15 June to 6 September. */
    SUMMER(137),
    /** From 7 September, there in full from 5 October to 16 November. */
    AUTUMN(249),
    /** From 17 November, there in full from 15 December to 28 February. */
    WINTER(320);

    /** On which day of a common year it starts to come, 0 for 1 January. */
    final int comesOnDay;

    Season(int comesOnDay) { this.comesOnDay = comesOnDay; }
}
