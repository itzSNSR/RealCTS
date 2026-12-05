package com.realcts.app;

import org.junit.Test;
import static org.junit.Assert.*;
import static com.realcts.app.TriggerStrategyManager.Mode;

public class PanelPolicyTest {
    @Test public void onlyTheConsentedAutomaticShortcutReceivesEvents() {
        for (Mode mode : Mode.values()) {
            assertEquals(mode == Mode.Automatic, SearchActionService.allowPanelEvents(true, true, false, mode));
            assertFalse(SearchActionService.allowPanelEvents(false, true, false, mode));
            assertFalse(SearchActionService.allowPanelEvents(true, false, false, mode));
            assertFalse(SearchActionService.allowPanelEvents(true, true, true, mode));
        }
    }

    @Test public void requiresExactGooglePackageAndPanelClass() {
        String panel = "com.google.android.apps.search.assistant.surfaces.voice.robin.ui.floaty.activity.FloatyActivity";
        assertTrue(SearchActionService.isAssistantPanel(Capabilities.GOOGLE, panel));
        assertFalse(SearchActionService.isAssistantPanel("other.app", panel));
        assertFalse(SearchActionService.isAssistantPanel(Capabilities.GOOGLE, "OtherWindow"));
        assertFalse(SearchActionService.isAssistantPanel(null, null));
    }
}
