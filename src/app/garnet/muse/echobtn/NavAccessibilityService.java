package app.garnet.muse.echobtn;

import android.accessibilityservice.AccessibilityService;
import android.view.accessibility.AccessibilityEvent;

public class NavAccessibilityService extends AccessibilityService {
    static NavAccessibilityService instance;

    @Override protected void onServiceConnected() { instance = this; }
    @Override public void onAccessibilityEvent(AccessibilityEvent e) {}
    @Override public void onInterrupt() {}
    @Override public boolean onUnbind(android.content.Intent i) {
        if (instance == this) instance = null;
        return super.onUnbind(i);
    }

    static boolean back() {
        return instance != null && instance.performGlobalAction(GLOBAL_ACTION_BACK);
    }
    static boolean recents() {
        return instance != null && instance.performGlobalAction(GLOBAL_ACTION_RECENTS);
    }
}
