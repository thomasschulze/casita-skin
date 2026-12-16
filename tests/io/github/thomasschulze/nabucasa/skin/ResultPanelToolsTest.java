// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.nabucasa.skin;

import java.util.Arrays;
import java.util.Collections;

public final class ResultPanelToolsTest {
    public static void main(String[] args) {
        knowsTheToolsWithAPanel();
        readsRawAndHumanizedNames();
        ignoresWhatIsNoToolList();
        System.out.println("ResultPanelToolsTest passed");
    }

    static void knowsTheToolsWithAPanel() {
        for (String tool : new String[] {"Search images", "Search videos", "Get weather forecast", "Get financial data", "Search wikipedia"}) {
            assert ResultPanelTools.showPanel(Collections.singletonList(tool)) : tool;
        }
        for (String tool : new String[] {"Search web", "Turn on", "Get live context", "Show entity card", ""}) {
            assert !ResultPanelTools.showPanel(Collections.singletonList(tool)) : tool;
        }
        assert ResultPanelTools.showPanel(Arrays.asList("Turn on", "Search images")) : "any tool of the turn counts";
    }

    static void readsRawAndHumanizedNames() {
        assert ResultPanelTools.showPanel(Collections.singletonList("weather__get_weather_forecast"));
        assert ResultPanelTools.showPanel(Collections.singletonList("financial-data__get_financial_data"));
        assert ResultPanelTools.showPanel(Collections.singletonList("SEARCH_IMAGES"));
        assert ResultPanelTools.showPanel(Collections.singletonList(" Search videos "));
    }

    static void ignoresWhatIsNoToolList() {
        assert !ResultPanelTools.showPanel(null);
        assert !ResultPanelTools.showPanel("Search images") : "a single string is no tool list";
        assert !ResultPanelTools.showPanel(Collections.emptyList());
        assert !ResultPanelTools.showPanel(Arrays.asList(1, null, true));
    }
}
