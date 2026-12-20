// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Easing;

/**
 * The ceiling of an overcast sky: a soft, dense deck of cloud hanging from the top edge in two rows of billows, the
 * nearer one deeper, darker in its body and faster. Its billows hang down to a ragged lower edge that catches the light,
 * and where the near row hangs shallow the far one glows through, paler, as a little brighter sky. Each row drifts to
 * the right at its own pace and breathes; its billows come round again off the screen. How far it hangs comes from
 * {@link WeatherLook#ceiling}. The same billows every time. Immutable.
 */
final class CloudDeck {
    /** One row of billows: shapes laid side by side in turn, each its spacing on from the last. */
    private static final class Row {
        final CloudLobe[] shapes;
        /** How far apart the shapes lie, in the deck's heights. */
        final float spacing;
        /** The seconds it takes to drift one spacing on. */
        final float spacingSeconds;
        /** How much light the row's lowest billows catch against the shade of the deck's body, and how much air lies over its body's shade. */
        final float tip, air;

        Row(float spacing, float spacingSeconds, float tip, float air, CloudLobe... shapes) {
            this.shapes = shapes;
            this.spacing = spacing;
            this.spacingSeconds = spacingSeconds;
            this.tip = tip;
            this.air = air;
        }

        /** How far the widest shape reaches from its middle, in the deck's heights. */
        float reach() {
            float reach = 0;
            for (CloudLobe shape : shapes) reach = Math.max(reach, shape.half);
            return reach;
        }
    }

    /** The far row first. A mound is its middle, how far down it hangs and half its width, in the deck's heights. */
    private static final Row[] ROWS = {
        new Row(4.0f, 420, 0.95f, 1,
                CloudLobe.mounds(0.8f, 0.86f, 1.1f, 2.4f, 0.74f, 0.9f, 3.8f, 0.9f, 1.0f),
                CloudLobe.mounds(0.7f, 0.78f, 0.9f, 2.2f, 0.92f, 1.2f, 3.8f, 0.7f, 0.9f),
                CloudLobe.mounds(0.9f, 0.84f, 1.2f, 2.6f, 0.68f, 0.8f, 3.9f, 0.88f, 1.0f)),
        new Row(3.6f, 300, 0.85f, 0.5f,
                CloudLobe.mounds(0.7f, 0.75f, 1.0f, 2.0f, 0.52f, 0.7f, 3.3f, 0.86f, 1.1f),
                CloudLobe.mounds(0.8f, 0.62f, 0.9f, 2.3f, 0.82f, 1.2f, 3.6f, 0.5f, 0.6f),
                CloudLobe.mounds(0.6f, 0.55f, 0.7f, 1.8f, 0.8f, 1.0f, 3.3f, 0.66f, 1.0f)),
        new Row(4.6f, 210, 0.7f, 0,
                CloudLobe.mounds(1.0f, 1.0f, 1.3f, 2.5f, 0.7f, 0.7f),
                CloudLobe.mounds(0.9f, 0.75f, 0.9f, 2.3f, 1.05f, 1.2f),
                CloudLobe.mounds(1.2f, 0.9f, 1.4f)),
    };
    /** How much of the glow of the sky low down lies on the deck's lit side, and in a storm. */
    private static final float HORIZON_GLOW = 0.5f, STORM_GLOW = 0.15f;
    /** How much of its light a storm's deck catches, as it hangs heavier and darker. */
    private static final float STORM_LIGHT = 0.55f;
    /** How flat the billows hang: their height against their width. */
    private static final float FLAT = 0.7f;
    /** How far above the top edge the billows hang from, in the deck's heights. */
    private static final float BASE_ABOVE = 0.1f;
    /** How far a row draws up as it breathes in, as a share of its depth. */
    private static final float BREATH = 0.06f;

    /** Draws the ceiling of {@code look}, if it has one, on a screen {@code width} by {@code height}. */
    void draw(Painter painter, float width, float height, float seconds, WeatherLook look, CloudLight light) {
        if (look.ceiling <= 0) return;
        // A unit across is wider than one down, so the billows hang as broad, flattened bases.
        float unit = look.ceiling * Math.min(width, height), across = unit / FLAT, scale = across / CloudLobe.DRAWN;
        // Lit by the clouds' lit side and the glow of the sky low down, which warms it at sunset; a storm's keeps its cold.
        int shade = light.shade(1, 0), airy = light.shade(0, 0);
        float glow = look.storm ? STORM_GLOW : HORIZON_GLOW, lightness = look.storm ? STORM_LIGHT : 1;
        for (int r = 0; r < ROWS.length; r++) {
            Row row = ROWS[r];
            float spacing = row.spacing * across, reach = row.reach() * across;
            // Enough billows that the one coming round is out of sight at either end of its way.
            int count = (int) Math.ceil((width + 2 * reach) / spacing);
            float track = count * spacing, drift = seconds * look.cloudPace * spacing / row.spacingSeconds;
            float breath = 1 - BREATH * (0.5f + 0.5f * Easing.wave(seconds, 29 + 11 * r));
            int top = Colors.mix(shade, airy, row.air);
            painter.save();
            // The base above the top edge, so the billows' ends curl into it out of sight.
            painter.translate(0, -BASE_ABOVE * unit);
            painter.scale(scale, -FLAT * scale * breath);
            float at = 0;
            for (int i = 0; i < count; i++) {
                float x = Easing.fraction((i * spacing + drift) / track) * track - reach;
                CloudLobe shape = row.shapes[i % row.shapes.length];
                // Brighter and warmer where the sun stands behind it.
                int tip = Colors.mix(shade, light.underside(glow, light.nearSun(x, unit / 2, shape.half * across)), lightness * row.tip);
                painter.translate((x - at) / scale, 0);
                at = x;
                shape.fillDown(painter, tip, top);
            }
            painter.restore();
        }
        light.shineThroughCeiling(painter);
    }
}
