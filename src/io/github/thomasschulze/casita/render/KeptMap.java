// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * A map that keeps only the {@code kept} entries looked up or put most recently, letting the least recently used go
 * first, so a cache of shapes made as the house moves, or of blends made as the sky changes, does not grow without end
 * on a kiosk that runs for weeks.
 */
final class KeptMap<K, V> extends LinkedHashMap<K, V> {
    private static final long serialVersionUID = 1L;
    private final int kept;

    KeptMap(int kept) {
        super(2 * kept, 0.75f, true);
        this.kept = kept;
    }

    @Override protected boolean removeEldestEntry(Map.Entry<K, V> eldest) { return size() > kept; }
}
