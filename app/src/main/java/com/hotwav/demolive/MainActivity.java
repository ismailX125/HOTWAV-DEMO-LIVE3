
package com.hotwav.demo;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.net.Uri;
import android.provider.Settings;
import android.widget.Toast;
import android.os.Build;

public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M &&
            !Settings.canDrawOverlays(this)) {

            Intent permissionIntent = new Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:" + getPackageName())
            );

            startActivity(permissionIntent);
            Toast.makeText(this,
                "اسمح للتطبيق بالظهور فوق التطبيقات",
                Toast.LENGTH_LONG).show();

        } else {
            startDemoService();
        }
    }

    private void startDemoService() {
        Intent service = new Intent(
            this, FloatingVideoService.class);

        if (Build.VERSION.SDK_INT >= 26) {
            startForegroundService(service);
        } else {
            startService(service);
        }

        finish();
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (Build.VERSION.SDK_INT < 23 ||
            Settings.canDrawOverlays(this)) {
            startDemoService();
        }
    }
}
