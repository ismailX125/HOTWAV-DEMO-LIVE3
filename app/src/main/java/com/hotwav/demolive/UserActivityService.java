package com.hotwav.demo;

import android.accessibilityservice.AccessibilityService;
import android.view.accessibility.AccessibilityEvent;
import android.content.Intent;

public class UserActivityService extends AccessibilityService {

    private static final String ACTION_USER_ACTIVITY =
            "com.hotwav.demo.USER_ACTIVITY";

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {

        if (event == null) return;

        CharSequence packageName = event.getPackageName();

        if (packageName != null &&
                getPackageName().contentEquals(packageName)) {
            return;
        }

        int type = event.getEventType();

        switch (type) {
            case AccessibilityEvent.TYPE_VIEW_CLICKED:
            case AccessibilityEvent.TYPE_VIEW_LONG_CLICKED:
            case AccessibilityEvent.TYPE_VIEW_SELECTED:
            case AccessibilityEvent.TYPE_VIEW_SCROLLED:
            case AccessibilityEvent.TYPE_VIEW_TEXT_CHANGED:
            case AccessibilityEvent.TYPE_VIEW_FOCUSED:
            case AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED:
            case AccessibilityEvent.TYPE_WINDOWS_CHANGED:

                Intent intent = new Intent(ACTION_USER_ACTIVITY);
                sendBroadcast(intent);
                break;
        }
    }

    @Override
    public void onInterrupt() {
    }
}
