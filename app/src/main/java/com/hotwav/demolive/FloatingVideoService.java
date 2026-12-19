
package com.hotwav.demo;

import android.app.Service;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Intent;
import android.graphics.PixelFormat;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.provider.MediaStore;
import android.content.ContentUris;
import android.database.Cursor;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.WindowManager;
import android.widget.VideoView;
import android.provider.Settings;

public class FloatingVideoService extends Service {

    private WindowManager windowManager;
    private VideoView videoView;
    private Handler handler = new Handler();

    private static final long IDLE_TIME = 30000;
    private static final String CHANNEL_ID = "hotwav_demo";

    private final Runnable showVideo = () -> show();

    @Override
    public void onCreate() {
        super.onCreate();

        createNotification();

        windowManager = (WindowManager)
            getSystemService(WINDOW_SERVICE);

        show();
    }

    private void createNotification() {
        NotificationManager manager =
            getSystemService(NotificationManager.class);

        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel channel =
                new NotificationChannel(
                    CHANNEL_ID,
                    "HOTWAV DEMO",
                    NotificationManager.IMPORTANCE_LOW
                );

            manager.createNotificationChannel(channel);
        }

        Notification notification =
            new Notification.Builder(this, CHANNEL_ID)
                .setContentTitle("HOTWAV DEMO")
                .setContentText("خدمة عرض الفيديو تعمل")
                .setSmallIcon(android.R.drawable.ic_media_play)
                .build();

        startForeground(1, notification);
    }

    private void show() {
        if (videoView != null) return;

        if (Build.VERSION.SDK_INT >= 23 &&
            !Settings.canDrawOverlays(this)) {
            return;
        }

        videoView = new VideoView(this);

        int type = Build.VERSION.SDK_INT >= 26
            ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            : WindowManager.LayoutParams.TYPE_PHONE;

        WindowManager.LayoutParams params =
            new WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.MATCH_PARENT,
                type,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT
            );

        params.gravity = Gravity.TOP | Gravity.START;

        videoView.setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                hide();
                goHome();

                handler.removeCallbacks(showVideo);
                handler.postDelayed(showVideo, IDLE_TIME);
            }
            return true;
        });

        windowManager.addView(videoView, params);

        Uri uri = findVideo();

        if (uri != null) {
            videoView.setVideoURI(uri);

            videoView.setOnPreparedListener(mp -> {
                mp.setLooping(true);
                videoView.start();
            });
        }
    }

    private void hide() {
        if (videoView != null) {
            try {
                windowManager.removeView(videoView);
            } catch (Exception ignored) {}

            videoView = null;
        }
    }

    private void goHome() {
        Intent intent = new Intent(Intent.ACTION_MAIN);
        intent.addCategory(Intent.CATEGORY_HOME);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
    }

    private Uri findVideo() {
        String selection =
            MediaStore.Video.Media.DISPLAY_NAME + "=?";

        String[] args = {"demo.mp4"};

        try (Cursor cursor = getContentResolver().query(
            MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
            new String[]{MediaStore.Video.Media._ID},
            selection,
            args,
            null
        )) {
            if (cursor != null && cursor.moveToFirst()) {
                long id = cursor.getLong(0);

                return ContentUris.withAppendedId(
                    MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
                    id
                );
            }
        }

        return null;
    }

    @Override
    public void onDestroy() {
        handler.removeCallbacks(showVideo);
        hide();
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
