// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.nabucasa.skin;

import java.util.Arrays;
import java.util.Collections;

public final class ResultPanelForecastTest {
    public static void main(String[] args) {
        knowsTheToolsWithAPanel();
        readsRawAndHumanizedNames();
        ignoresWhatIsNoToolList();
        System.out.println("ResultPanelForecastTest passed");
    }

    static void knowsTheToolsWithAPanel() {
        for (String tool : new String[] {"Search images", "Search videos", "Get weather forecast", "Get financial data", "Search wikipedia", "Search web"}) {
            assert ResultPanelForecast.expectsPanel(Collections.singletonList(tool)) : tool;
        }
        for (String tool : new String[] {"Turn on", "Get live context", "Show entity card", ""}) {
            assert !ResultPanelForecast.expectsPanel(Collections.singletonList(tool)) : tool;
        }
        assert ResultPanelForecast.expectsPanel(Arrays.asList("Turn on", "Search images")) : "any tool of the turn counts";
    }

    static void readsRawAndHumanizedNames() {
        assert ResultPanelForecast.expectsPanel(Collections.singletonList("weather__get_weather_forecast"));
        assert ResultPanelForecast.expectsPanel(Collections.singletonList("financial-data__get_financial_data"));
        assert ResultPanelForecast.expectsPanel(Collections.singletonList("SEARCH_IMAGES"));
        assert ResultPanelForecast.expectsPanel(Collections.singletonList("voice_satellite_llm_tools_web_search__search_web"));
        assert ResultPanelForecast.expectsPanel(Collections.singletonList(" Search videos "));
    }

    static void ignoresWhatIsNoToolList() {
        assert !ResultPanelForecast.expectsPanel(null);
        assert !ResultPanelForecast.expectsPanel("Search images") : "a single string is no tool list";
        assert !ResultPanelForecast.expectsPanel(Collections.emptyList());
        assert !ResultPanelForecast.expectsPanel(Arrays.asList(1, null, true));
    }
}
