package com.realcts.app;

import android.accessibilityservice.AccessibilityService;
import android.content.Intent;
import android.content.SharedPreferences;
import android.accessibilityservice.AccessibilityServiceInfo;
import android.app.KeyguardManager;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.os.Build;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo.AccessibilityAction;

public final class SearchActionService extends AccessibilityService {
    // AOSP Launcher3 SystemActionConstants.SYSTEM_ACTION_ID_SEARCH_SCREEN.
    private static final int SEARCH_SCREEN = 500;
    private static volatile SearchActionService connected;

    private final Handler main = new Handler(Looper.getMainLooper());
    private long lastPanel = -10000;
    private final SharedPreferences.OnSharedPreferenceChangeListener changes = (prefs, key) -> {
        if (!State.accessibilityAllowed(this)) {
            disconnect();
        } else if ("assistantPanel".equals(key) || "mode".equals(key) || "paused".equals(key)) {
            configureEvents();
        }
    };
    private void configureEvents() {
        AccessibilityServiceInfo info = getServiceInfo();
        if (info == null) return;
        info.packageNames = new String[]{Capabilities.GOOGLE};
        info.eventTypes = panelEventsEnabled() ? AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED : 0;
        setServiceInfo(info);
    }
    @Override protected void onServiceConnected() {
        if (!State.accessibilityAllowed(this)) {
            disableSelf();
            return;
        }
        connected = this;
        State.prefs(this).registerOnSharedPreferenceChangeListener(changes);
        configureEvents();
    }
    private void detach() {
        if (connected == this) connected = null;
        main.removeCallbacksAndMessages(null);
        State.prefs(this).unregisterOnSharedPreferenceChangeListener(changes);
    }
    private void disconnect() {
        detach();
        disableSelf();
    }
    @Override public boolean onUnbind(Intent intent) { detach(); return super.onUnbind(intent); }
    @Override public void onDestroy() { detach(); super.onDestroy(); }
    static void disableConnected() {
        SearchActionService service = connected;
        if (service != null) service.disconnect();
    }
    static boolean isConnected() { return connected != null; }
    static boolean isAssistantPanel(CharSequence pkg, CharSequence cls) {
        return Capabilities.GOOGLE.contentEquals(pkg == null ? "" : pkg)
                && "com.google.android.apps.search.assistant.surfaces.voice.robin.ui.floaty.activity.FloatyActivity"
                    .contentEquals(cls == null ? "" : cls);
    }
    static boolean allowPanelEvents(boolean accessAllowed, boolean panel, boolean paused, TriggerStrategyManager.Mode mode) {
        return accessAllowed && panel && !paused && mode == TriggerStrategyManager.Mode.Automatic;
    }
    private boolean panelEventsEnabled() {
        SharedPreferences prefs = State.prefs(this);
        return allowPanelEvents(State.accessibilityAllowed(this), prefs.getBoolean("assistantPanel", false),
                prefs.getBoolean("paused", false), State.mode(this));
    }
    private boolean panelModeEnabled() {
        return panelEventsEnabled() && !getSystemService(KeyguardManager.class).isKeyguardLocked();
    }
    @Override public void onAccessibilityEvent(AccessibilityEvent event) {
        if (event.getEventType() != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED
                || !isAssistantPanel(event.getPackageName(), event.getClassName())
                || SystemClock.uptimeMillis() - event.getEventTime() > 1000
                || !panelModeEnabled()) return;
        long now = SystemClock.elapsedRealtime();
        if (now - lastPanel < 4000 || !new Capabilities(this).googleActive) return;
        lastPanel = now;
        if (!performGlobalAction(GLOBAL_ACTION_BACK)) {
            State.result(this, "Assistant panel detected. Android declined dismissal.");
            return;
        }
        main.postDelayed(() -> {
            if (connected != this || !panelModeEnabled()) return;
            try {
                startActivity(new Intent(this, LocalEntry.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_NO_ANIMATION));
            } catch (RuntimeException e) { State.result(this, "Android blocked the assistant-panel handoff."); }
        }, 350);
    }
    @Override public void onInterrupt() { }

    private boolean advertisesSearch() {
        if (Build.VERSION.SDK_INT < 30) return false;
        for (AccessibilityAction a : getSystemActions()) {
            if (a.getId() == SEARCH_SCREEN) return true;
        }
        return false;
    }
    static boolean available() {
        SearchActionService service = connected;
        return service != null && State.accessibilityAllowed(service) && service.advertisesSearch();
    }
    static boolean request() {
        SearchActionService service = connected;
        return service != null && State.accessibilityAllowed(service) && service.advertisesSearch()
                && Capabilities.GOOGLE.equals(Capabilities.resource(service, "config_defaultContextualSearchPackageName"))
                && service.performGlobalAction(SEARCH_SCREEN);
    }
}
