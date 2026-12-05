package com.realcts.app;

import android.content.ComponentName;
import android.content.Context;

/** Standard cannot change the system assistant, including outstanding transactions from older builds. */
final class VoiceInteractionSwitcher {
    private final Context context;
    VoiceInteractionSwitcher(Context context) { this.context = context; }
    boolean pending() { return context.getSharedPreferences("vis-transaction", 0).contains("temporary"); }
    void recover() {
        if (pending()) throw new IllegalStateException("Install the matching advanced build to finish saved voice-service recovery.");
    }
    void acquire(ComponentName ignored) { throw new IllegalStateException("Temporary switching requires the advanced build."); }
}
