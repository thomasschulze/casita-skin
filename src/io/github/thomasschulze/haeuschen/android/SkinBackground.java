// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.haeuschen.android;

import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import io.github.thomasschulze.haeuschen.render.Colors;

/**
 * What sits behind the house: Voice Only's backdrop full screen, with its light paper gradient, or the card of the
 * docked look.
 */
final class SkinBackground {
    static final int DARK_BACKDROP = 0xFF121316;
    static final int LIGHT_BACKDROP_TOP = 0xFFF5F4F2;
    static final int LIGHT_BACKDROP_BOTTOM = 0xFFE7E4DF;
    static final int DARK_CARD = 0xFF2A2B2F;
    static final int LIGHT_CARD = 0xFFFFFFFF;
    static final int DARK_CARD_EDGE = 0x33FFFFFF;
    static final int LIGHT_CARD_EDGE = 0x1F000000;

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF box = new RectF();
    private int gradientHeight = -1;
    private float gradientOpacity = -1;
    private LinearGradient gradient;

    void drawBackdrop(Canvas canvas, int width, int height, boolean dark, float opacity) {
        paint.setStyle(Paint.Style.FILL);
        if (dark) {
            paint.setShader(null);
            paint.setColor(Colors.fade(DARK_BACKDROP, opacity));
        } else {
            if (gradient == null || gradientHeight != height || gradientOpacity != opacity) {
                gradient = new LinearGradient(0, 0, 0, height, Colors.fade(LIGHT_BACKDROP_TOP, opacity), Colors.fade(LIGHT_BACKDROP_BOTTOM, opacity), Shader.TileMode.CLAMP);
                gradientHeight = height;
                gradientOpacity = opacity;
            }
            paint.setColor(0xFFFFFFFF);
            paint.setShader(gradient);
        }
        canvas.drawRect(0, 0, width, height, paint);
        paint.setShader(null);
    }

    void drawCard(Canvas canvas, int width, int height, float radius, float edge, boolean dark) {
        paint.setShader(null);
        box.set(edge / 2, edge / 2, width - edge / 2, height - edge / 2);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(dark ? DARK_CARD : LIGHT_CARD);
        canvas.drawRoundRect(box, radius, radius, paint);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(edge);
        paint.setColor(dark ? DARK_CARD_EDGE : LIGHT_CARD_EDGE);
        canvas.drawRoundRect(box, radius, radius, paint);
    }
}
