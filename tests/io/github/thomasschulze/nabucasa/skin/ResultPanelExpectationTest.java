// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.nabucasa.skin;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public final class ResultPanelExpectationTest {
    public static void main(String[] args) {
        startsWithoutAPanel();
        panelToolsBringAPanelWhileDrawing();
        panelToolsBringNoPanelWhileNothingIsDrawn();
        aTextWithoutPanelToolsLeavesThePanelAsItIs();
        anAnnouncementTakesThePanelAway();
        aNewInteractionTakesThePanelAway();
        thePanelGoesWithTheOverlay();
        aResetTakesThePanelAway();
        System.out.println("ResultPanelExpectationTest passed");
    }

    static Map<String, Object> text(boolean announcement, String... tools) {
        Map<String, Object> text = new HashMap<>();
        text.put("tools", Arrays.asList(tools));
        text.put("announcement", announcement);
        return text;
    }

    /** An expectation with a panel expected. */
    static ResultPanelExpectation withAPanel() {
        ResultPanelExpectation panel = new ResultPanelExpectation();
        assert panel.onTextHeard(text(false, "Search images"), true) : "each event returns the expectation it leads to";
        assert panel.expected();
        return panel;
    }

    static void startsWithoutAPanel() {
        assert !new ResultPanelExpectation().expected();
    }

    static void panelToolsBringAPanelWhileDrawing() {
        ResultPanelExpectation panel = new ResultPanelExpectation();
        assert panel.onTextHeard(text(false, "Turn on", "Get financial data"), true);
        assert panel.expected();
    }

    static void panelToolsBringNoPanelWhileNothingIsDrawn() {
        ResultPanelExpectation panel = new ResultPanelExpectation();
        assert !panel.onTextHeard(text(false, "Search images"), false);
        assert !panel.expected() : "a late event must not carry into the next turn";
    }

    static void aTextWithoutPanelToolsLeavesThePanelAsItIs() {
        ResultPanelExpectation panel = withAPanel();
        assert panel.onTextHeard(text(false, "Turn on"), true);
        assert panel.expected() : "a follow-up keeps the last panel";
        Map<String, Object> noTools = new HashMap<>();
        noTools.put("tools", Collections.emptyList());
        assert panel.onTextHeard(noTools, true);
        assert panel.expected();
        ResultPanelExpectation none = new ResultPanelExpectation();
        assert !none.onTextHeard(text(false, "Turn on"), true);
        assert !none.expected() : "turning a light on shows no panel";
    }

    static void anAnnouncementTakesThePanelAway() {
        ResultPanelExpectation panel = withAPanel();
        assert !panel.onTextHeard(text(true, "Search images"), true);
        assert !panel.expected() : "an announcement shows no panel, whatever tools it lists";
    }

    static void aNewInteractionTakesThePanelAway() {
        ResultPanelExpectation panel = withAPanel();
        assert !panel.onInteractionStarted();
        assert !panel.expected();
    }

    static void thePanelGoesWithTheOverlay() {
        ResultPanelExpectation panel = withAPanel();
        assert !panel.onOverlayGone();
        assert !panel.expected();
    }

    static void aResetTakesThePanelAway() {
        ResultPanelExpectation panel = withAPanel();
        panel.reset();
        assert !panel.expected();
    }
}
