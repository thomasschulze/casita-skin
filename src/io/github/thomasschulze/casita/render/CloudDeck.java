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
        /** How far apart the shapes lie, in the deck's heights, less than any is wide, so they always overlap. */
        final float spacing;
        /** The seconds it takes to drift one spacing on. */
        final float spacingSeconds;
        /** How much of the light the row's lowest billows catch: of the bright sky behind, for the far row, or of the clouds' lit side. */
        final float glow;

        Row(float spacing, float spacingSeconds, float glow, CloudLobe... shapes) {
            this.shapes = shapes;
            this.spacing = spacing;
            this.spacingSeconds = spacingSeconds;
            this.glow = glow;
            for (CloudLobe shape : shapes) {
                if (2 * shape.half < spacing * 1.1f) throw new IllegalArgumentException("billows that leave the top open between them");
            }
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
        new Row(2.9f, 210, 0.55f,
                CloudLobe.mounds(0.5f, 0.62f, 0.6f, 1.6f, 0.76f, 0.7f, 2.75f, 0.58f, 0.62f),
                CloudLobe.mounds(0.55f, 0.7f, 0.65f, 1.7f, 0.52f, 0.55f, 2.7f, 0.72f, 0.7f),
                CloudLobe.mounds(0.45f, 0.56f, 0.55f, 1.45f, 0.7f, 0.65f, 2.6f, 0.64f, 0.7f)),
        new Row(2.6f, 130, 0.8f,
                CloudLobe.mounds(0.5f, 0.75f, 0.55f, 1.45f, 1.0f, 0.7f, 2.45f, 0.6f, 0.55f),
                CloudLobe.mounds(0.45f, 0.9f, 0.6f, 1.35f, 0.55f, 0.45f, 2.3f, 0.85f, 0.65f),
                CloudLobe.mounds(0.55f, 0.62f, 0.5f, 1.5f, 0.82f, 0.6f, 2.5f, 0.95f, 0.6f)),
    };
    /** How far a row draws up as it breathes in, as a share of its depth. */
    private static final float BREATH = 0.06f;

    /** Draws the ceiling of {@code look}, if it has one, on a screen {@code width} by {@code height}. */
    void draw(Painter painter, float width, float height, float seconds, WeatherLook look, CloudLight light) {
        if (look.ceiling <= 0) return;
        float unit = look.ceiling * Math.min(width, height), scale = unit / CloudLobe.DRAWN;
        for (int r = 0; r < ROWS.length; r++) {
            Row row = ROWS[r];
            float spacing = row.spacing * unit, reach = row.reach() * unit;
            // Enough billows that the one coming round is out of sight at either end of its way.
            int count = (int) Math.ceil((width + 2 * reach) / spacing);
            float track = count * spacing, drift = seconds * look.cloudPace * spacing / row.spacingSeconds;
            float breath = 1 - BREATH * (0.5f + 0.5f * Easing.wave(seconds, 29 + 11 * r));
            int depth = r == 0 ? 0 : 1, tip = r == 0 ? light.farCrown(row.glow) : Colors.mix(light.shade(depth, look.ceiling), light.crown(depth, look.ceiling), row.glow);
            int top = light.shade(depth, 0);
            painter.save();
            painter.scale(scale, -scale * breath);
            float at = 0;
            for (int i = 0; i < count; i++) {
                float x = Easing.fraction((i * spacing + drift) / track) * track - reach;
                painter.translate((x - at) / scale, 0);
                at = x;
                row.shapes[i % row.shapes.length].fillDown(painter, tip, top);
            }
            painter.restore();
        }
    }
}
