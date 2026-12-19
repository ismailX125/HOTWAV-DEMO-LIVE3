
package com.hotwav.demo;

import android.accessibilityservice.AccessibilityService;
import android.view.accessibility.AccessibilityEvent;
import android.content.Intent;

public class UserActivityService extends AccessibilityService {

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {

        if (event == null) return;

        if (getPackageName().equals(
            String.valueOf(event.getPackageName())
        )) {
            return;
        }

        int type = event.getEventType();

        if (
            type == AccessibilityEvent.TYPE_VIEW_CLICKED ||
            type == AccessibilityEvent.TYPE_VIEW_SCROLLED ||
            type == AccessibilityEvent.TYPE_VIEW_TEXT_CHANGED ||
            type == AccessibilityEvent.TYPE_VIEW_FOCUSED ||
            type == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED ||
            type == AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED
        ) {
            Intent intent = new Intent(
                "com.hotwav.demo.USER_ACTIVITY"
            );

            sendBroadcast(intent);
        }
    }

    @Override
    public void onInterrupt() {
    }
}
