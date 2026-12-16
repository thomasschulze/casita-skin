// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.haeuschen.render;

/** The colors of the little house. Immutable. */
public final class CasitaStyle {
    /** The blue of the ESP32-S3-Box casita. */
    public static final int DEFAULT_BODY = 0xFF18BCF2;
    /** The casita's grey while it sleeps. */
    public static final int SLEEP_BODY = 0xFF595959;
    /** The casita's off-white eyes and mouth. */
    public static final int FEATURES = 0xFFF2F4F9;

    private final int body;
    private final int sleepBody;
    private final int features;

    public CasitaStyle(int body, int sleepBody, int features) {
        this.body = body;
        this.sleepBody = sleepBody;
        this.features = features;
    }

    /** The casita's own colors with the house painted {@code body}. */
    public static CasitaStyle withBody(int body) { return new CasitaStyle(body, SLEEP_BODY, FEATURES); }

    public int body() { return body; }
    public int sleepBody() { return sleepBody; }
    public int features() { return features; }

    /** The house color for a pose that is {@code sleepiness} asleep. */
    public int bodyAt(float sleepiness) { return Colors.mix(body, sleepBody, sleepiness); }
}
