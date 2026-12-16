// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.nabucasa.skin;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Tells from the tools of a turn whether KS will put a result panel on screen. A plugin never gets the results
 * themselves, only the tool lines of {@code voice.text}, so this is a forecast: a tool that fails shows no panel.
 * <p>
 * Matches Kiosk Satellite 2026.12.24 (app/lib/managers/voice/chat_log.dart: humanizeToolName names the lines,
 * resultsFromTool decides which results make a panel) and the tool names of voice-satellite-card-llm-tools as of
 * 2026-12-16. Should KS ever translate the tool lines, nothing matches any more and the house simply stays in place.
 */
final class ResultPanelForecast {
    /**
     * The Voice Satellite LLM Tools whose results KS shows in a panel: images, videos, the weather, a quote,
     * Wikipedia's picture and the web search's featured image, which KS shows whenever a hit has a thumbnail. A
     * search without one shows no panel, so the house then steps aside for nothing, as for a tool that fails.
     * Written as KS humanizes tool names, lower case.
     */
    static final Set<String> PANEL_TOOLS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            "search images", "search videos", "get weather forecast", "get financial data", "search wikipedia",
            "search web")));

    private ResultPanelForecast() {}

    /**
     * Whether any of {@code toolLines}, the {@code tools} of a {@code voice.text} event, makes a panel. Takes the
     * lines as KS humanizes them ("Search images") and also raw names ("weather__get_weather_forecast"), in any case.
     */
    static boolean expectsPanel(Object toolLines) {
        if (!(toolLines instanceof List)) return false;
        for (Object tool : (List<?>) toolLines) {
            if (tool instanceof String && PANEL_TOOLS.contains(normalized((String) tool))) return true;
        }
        return false;
    }

    /** "weather__get_weather_forecast" and "Get weather forecast" both read "get weather forecast". */
    private static String normalized(String tool) {
        int prefix = tool.lastIndexOf("__");
        String name = prefix < 0 ? tool : tool.substring(prefix + 2);
        return name.replace('_', ' ').trim().toLowerCase(Locale.ROOT);
    }
}
