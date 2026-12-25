// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Easing;
import io.github.thomasschulze.casita.animation.Salt;
import io.github.thomasschulze.casita.animation.TimeOfYear;

/**
 * One thing the wind blows against a place where it sticks: it comes in on an arc, tumbling, slaps on, flutters harder and
 * harder and is torn off up to the right. It remembers what it is from when it set out, so the year changes none that
 * sticks, and where it was torn off, so the house does not drag it along. Main thread only.
 */
final class StuckLeaf {
    /** How long it takes in, and off again until it is out of sight or nearly so, in seconds. */
    static final float COMES_S = 0.95f, GOES_S = 1.6f;
    /** How long before it is torn off it starts to loosen, in seconds. */
    private static final float LOOSENS_S = 1.5f;

    private SeasonLeaf kind;
    private int number = Integer.MIN_VALUE;
    /** How long it would stick, and how long it does, in seconds. */
    private float stays, until;
    /** Whether it has had a place, and whether that has let it go. */
    private boolean placed, off;
    private float x, y, lies;

    /** Looks at the thing numbered {@code n}, which sticks for {@code stays} seconds: what it is it owes to the {@code year} in which it is first looked at. */
    void sets(int n, TimeOfYear year, float stays) {
        if (n == number) return;
        number = n;
        kind = kindOf(n, year);
        this.stays = until = stays;
        placed = off = false;
    }

    /** What the thing numbered {@code n} is that sets out in {@code year}, or null if none does. */
    static SeasonLeaf kindOf(int n, TimeOfYear year) { return Leaves.anyFlies(Easing.noise(n, Salt.STUCK_LEAF, 4), year) ? SeasonLeaf.of(year, n) : null; }

    /** Whether {@code t} seconds after it set out it is still on its way to its place or sticks there, so that it goes where that goes. Once let go, it never does again. */
    boolean holds(float t) { return !off && t < COMES_S + until; }

    /** Its place is at {@code x}, {@code y} on the screen, where it lies turned by {@code lies} degrees. */
    void at(float x, float y, float lies) {
        this.x = x;
        this.y = y;
        this.lies = lies;
        placed = true;
    }

    /** Its place has gone: it is torn off now, or flies on as it arrives. Without having had one it does not show at all. */
    void letGo(float t) {
        if (!placed) kind = null;
        off = true;
        until = Math.max(0, Math.min(until, t - COMES_S));
    }

    /** Draws it {@code t} seconds after it set out, {@code size} long, on a screen {@code side} on its shorter side; it sets out {@code from} to the left of its place, and {@code rises} is how much of the way up or down it takes, 1 for all of it. */
    void draw(Painter painter, float t, float size, float side, float from, float rises, int light) {
        float stuck = t - COMES_S, gone = stuck - until;
        if (kind == null || !placed || gone > GOES_S) return;
        if (stuck < 0) {
            float away = -stuck / COMES_S, far = away * (0.55f + 0.45f * away);
            float down = side * (-0.13f * Easing.bump(far) + 0.05f * far);
            paint(painter, x - from * far, y + rises * down, size, -260 * far * far - 40 * far, 1 - 0.75f * Math.abs((float) Math.sin(7 * far)) * Easing.smooth(5 * far), light);
        } else if (gone < 0) {
            paint(painter, x, y, size, flutter(stuck), broad(stuck), light);
        } else {
            float ahead = side * (0.25f * gone + 0.75f * gone * gone), up = side * (0.42f * gone * (1 - 0.8f * Math.min(1, gone)) + 0.02f * (float) Math.sin(5 * gone));
            float turn = flutter(until) * (1 - Easing.smooth(gone / 0.3f)) - 20 * Easing.smooth(gone / 0.3f) + 330 * gone * gone + 60 * gone;
            float tumbles = 1 - 0.75f * Math.abs((float) Math.sin(6 * gone));
            paint(painter, x + ahead, y - rises * up, size, turn, Easing.mix(broad(until), tumbles, Easing.smooth(4 * gone)), light);
        }
    }

    /** How loose it is after it has stuck for that long, 0 to 1. */
    private float loose(float stuck) { return 1 - Easing.clamp01((stays - stuck) / LOOSENS_S); }

    /** How far it turns as it flutters then, in degrees: from the slap as it lands to ever harder ones. */
    private float flutter(float stuck) {
        float loose = loose(stuck), gust = 0.35f + 0.35f * (float) Math.sin(1.7f * stuck + number % 100), slap = 22 * (float) Math.exp(-7 * stuck) * (float) Math.sin(24 * stuck);
        return (3 + 5 * gust + 16 * loose * loose) * (float) Math.sin(13 * stuck + 2.5f * loose * stuck) + slap - 20 * loose * loose;
    }

    /** How broad it shows then. */
    private float broad(float stuck) { return 1 - Easing.smooth(8 * stuck) * (0.07f + 0.3f * loose(stuck)) * (0.5f + 0.5f * (float) Math.sin(17 * stuck)); }

    private void paint(Painter painter, float x, float y, float size, float turn, float broad, int light) { kind.draw(painter, x, y, size, lies + turn, broad, light, 1); }
}
