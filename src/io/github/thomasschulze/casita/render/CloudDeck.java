// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Easing;

/**
 * The ceiling of an overcast sky: a soft, dense deck of cloud hanging from the top edge in three rows of billows, the
 * nearer the deeper, the darker in its body and the faster. Its billows hang down to a ragged lower edge that catches the light,
 * and where the near row hangs shallow the far one glows through, paler, as a little brighter sky. Each row drifts to
 * the right at its own pace and breathes; its billows come round again off the screen. How far it hangs comes from
 * {@link WeatherLook#ceiling}, and deeper on a portrait screen. The same billows every time. Main thread only.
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
        /** How far the widest shape reaches from its middle, in the deck's heights. */
        final float reach;

        Row(float spacing, float spacingSeconds, float tip, float air, CloudLobe... shapes) {
            this.shapes = shapes;
            this.spacing = spacing;
            this.spacingSeconds = spacingSeconds;
            this.tip = tip;
            this.air = air;
            float widest = 0;
            for (CloudLobe shape : shapes) widest = Math.max(widest, shape.half);
            reach = widest;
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
    /** How flat the billows hang: their height against their width. */
    private static final float FLAT = 0.7f;
    /** How far above the top edge the billows hang from, in the deck's heights. */
    private static final float BASE_ABOVE = 0.1f;
    /** How far a row draws up as it breathes in, as a share of its depth. */
    private static final float BREATH = 0.06f;
    /** On a screen taller than wide, how much of its height beyond its width deepens the ceiling, so it hangs as heavy as on a wide one. */
    private static final float TALL_DEPTH = 0.8f;

    private final Standpoint stands = new Standpoint();

    /** Draws the ceiling of {@code look}, if it has one, on {@code screen}. */
    void draw(Painter painter, Screen screen, float seconds, WeatherLook look, CloudLight light) {
        if (look.ceiling <= 0) return;
        // A unit across is wider than one down, so the billows hang as broad, flattened bases; on a tall screen they hang deeper, as wide as ever.
        float width = screen.width, side = screen.side, across = look.ceiling * side / FLAT, unit = look.ceiling * (side + TALL_DEPTH * (screen.height - side));
        float scale = across / CloudLobe.DRAWN;
        // Lit by the clouds' lit side and, as much as their tone has it, the glow of the sky low down, which warms it at sunset.
        CloudTone tone = look.cloudTone;
        int shade = light.shade(1, 0), airy = light.shade(0, 0), lit = light.underside(tone.deckGlow, 0);
        for (int r = 0; r < ROWS.length; r++) {
            Row row = ROWS[r];
            float spacing = row.spacing * across, reach = row.reach * across, tipLight = tone.deckLight * row.tip;
            // Enough billows that the one coming round is out of sight at either end of its way.
            int count = (int) Math.ceil((width + 2 * reach) / spacing);
            float track = count * spacing, drift = seconds * look.cloudPace * spacing / row.spacingSeconds;
            float breath = 1 - BREATH * (0.5f + 0.5f * Easing.wave(seconds, 29 + 11 * r));
            int top = Colors.mix(shade, airy, row.air), tip = Colors.mix(shade, lit, tipLight);
            painter.save();
            // The base above the top edge, so the billows' ends curl into it out of sight.
            painter.translate(0, -BASE_ABOVE * unit);
            painter.scale(scale, -unit / CloudLobe.DRAWN * breath);
            stands.start(scale, 1);
            for (int i = 0; i < count; i++) {
                float x = Easing.fraction((i * spacing + drift) / track) * track - reach;
                CloudLobe shape = row.shapes[i % row.shapes.length];
                // Brighter and warmer where the sun stands behind it.
                float nearSun = light.nearSun(x, unit / 2, shape.half * across);
                stands.moveTo(painter, x, 0);
                shape.fillDown(painter, nearSun == 0 ? tip : Colors.mix(shade, light.underside(tone.deckGlow, nearSun), tipLight), top);
            }
            painter.restore();
        }
        light.shineThroughCeiling(painter);
    }
}
