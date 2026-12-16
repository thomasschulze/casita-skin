// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.haeuschen.render;

/** Receives the steps of an {@link Outline}, such as an Android or Java2D path being built. */
public interface PathSink {
    void moveTo(float x, float y);
    void lineTo(float x, float y);
    /** A quadratic curve through the control point to {@code x}, {@code y}. */
    void quadTo(float controlX, float controlY, float x, float y);
    /** Closes the shape back to its first point. */
    void close();
}
