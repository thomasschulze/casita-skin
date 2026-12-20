// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

/**
 * A cloud's shape: billows from the back to the front, each with its largest puff first, in units of the cloud's size
 * around its middle, up from a flat base at y 0. Immutable.
 */
final class CloudShape {
    /** A fair-weather heap: one big crown, a shoulder on either side and low billows before it, trailing off. */
    static final CloudShape HEAP = new CloudShape(
        new CloudLobe(0.10f, -0.62f, 0.43f,  -0.42f, -0.44f, 0.32f,  0.52f, -0.42f, 0.30f,  0.05f, -0.25f, 0.5f),
        new CloudLobe(-0.40f, -0.28f, 0.28f,  -0.78f, -0.20f, 0.23f,  -0.04f, -0.20f, 0.23f,  0.2f, -0.12f, 0.2f),
        new CloudLobe(0.36f, -0.22f, 0.26f,  0.04f, -0.11f, 0.16f,  0.70f, -0.14f, 0.19f,  0.93f, -0.07f, 0.12f));
    /** A long, low one with two humps. */
    static final CloudShape LONG = new CloudShape(
        new CloudLobe(-0.50f, -0.38f, 0.33f,  -0.1f, -0.2f, 0.32f,  0.38f, -0.28f, 0.27f,  0.74f, -0.14f, 0.2f),
        new CloudLobe(-0.72f, -0.18f, 0.22f,  -1.02f, -0.11f, 0.16f,  -0.40f, -0.12f, 0.17f,  -0.14f, -0.06f, 0.12f),
        new CloudLobe(0.24f, -0.16f, 0.20f,  -0.04f, -0.08f, 0.14f,  0.58f, -0.10f, 0.17f,  0.90f, -0.14f, 0.17f,  1.15f, -0.06f, 0.11f));
    /** A small puff. */
    static final CloudShape PUFF = new CloudShape(
        new CloudLobe(-0.10f, -0.40f, 0.35f,  0.32f, -0.26f, 0.25f,  0.1f, -0.1f, 0.35f),
        new CloudLobe(-0.24f, -0.19f, 0.21f,  -0.54f, -0.14f, 0.18f,  0.06f, -0.12f, 0.16f,  0.36f, -0.13f, 0.17f,  0.62f, -0.07f, 0.12f));
    /** A long, thin one, seen from far off. */
    static final CloudShape STREAK = new CloudShape(
        new CloudLobe(0.18f, -0.22f, 0.24f,  -0.16f, -0.12f, 0.2f,  0.48f, -0.10f, 0.18f,  -0.44f, -0.08f, 0.13f),
        new CloudLobe(-0.40f, -0.09f, 0.15f,  -0.64f, -0.08f, 0.13f,  -0.84f, -0.03f, 0.1f,  -0.16f, -0.05f, 0.12f,  0.06f, -0.06f, 0.13f,  0.30f, -0.08f, 0.14f,
                0.55f, -0.06f, 0.14f,  0.76f, -0.03f, 0.1f));
    /** A thunderhead: a tower of crowns on a broad foot. */
    static final CloudShape TOWER = new CloudShape(
        new CloudLobe(-0.20f, -1.00f, 0.38f,  0.24f, -1.24f, 0.36f,  0.56f, -0.86f, 0.33f,  0.16f, -0.62f, 0.52f,  0f, -0.28f, 0.6f,  0.5f, -0.3f, 0.45f),
        new CloudLobe(-0.34f, -0.54f, 0.36f,  -0.74f, -0.36f, 0.32f,  0.04f, -0.34f, 0.32f,  -0.3f, -0.2f, 0.4f),
        new CloudLobe(0.46f, -0.36f, 0.35f,  0.08f, -0.22f, 0.27f,  0.86f, -0.18f, 0.24f,  -0.26f, -0.10f, 0.18f,  -0.60f, -0.12f, 0.2f,  -0.88f, -0.07f, 0.14f,  1.10f, -0.07f, 0.13f));

    final CloudLobe[] lobes;
    /** How far it reaches from its middle to either side at most. */
    final float reach;

    private CloudShape(CloudLobe... lobes) {
        this.lobes = lobes;
        float farthest = 0;
        for (CloudLobe lobe : lobes) farthest = Math.max(farthest, Math.abs(lobe.middle) + lobe.half);
        reach = farthest;
    }
}
