package com.hotwav.demo;

import android.app.Service;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Intent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.IntentFilter;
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
    private final Handler handler = new Handler();

    private static final long IDLE_TIME = 30000;
    private static final String CHANNEL_ID = "hotwav_demo";
    private static final String ACTION_USER_ACTIVITY =
            "com.hotwav.demo.USER_ACTIVITY";

    private final Runnable showVideo = new Runnable() {
        @Override
        public void run() {
            show();
        }
    };

    private final BroadcastReceiver activityReceiver =
            new BroadcastReceiver() {
                @Override
                public void onReceive(Context context, Intent intent) {
                    resetIdleTimer();
                }
            };

    @Override
    public void onCreate() {
        super.onCreate();

        createNotification();

        windowManager = (WindowManager)
                getSystemService(WINDOW_SERVICE);

        IntentFilter filter = new IntentFilter(ACTION_USER_ACTIVITY);

        if (Build.VERSION.SDK_INT >= 33) {
            registerReceiver(
                    activityReceiver,
                    filter,
                    Context.RECEIVER_NOT_EXPORTED
            );
        } else {
            registerReceiver(activityReceiver, filter);
        }

        resetIdleTimer();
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

        Notification notification;

        if (Build.VERSION.SDK_INT >= 26) {
            notification = new Notification.Builder(this, CHANNEL_ID)
                    .setContentTitle("HOTWAV DEMO")
                    .setContentText("خدمة عرض الفيديو تعمل")
                    .setSmallIcon(android.R.drawable.ic_media_play)
                    .build();
        } else {
            notification = new Notification.Builder(this)
                    .setContentTitle("HOTWAV DEMO")
                    .setContentText("خدمة عرض الفيديو تعمل")
                    .setSmallIcon(android.R.drawable.ic_media_play)
                    .build();
        }

        startForeground(1, notification);
    }

    private void resetIdleTimer() {
        handler.removeCallbacks(showVideo);

        hide();

        handler.postDelayed(showVideo, IDLE_TIME);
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

        videoView.setOnTouchListener((view, event) -> {
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                hide();
                goHome();
                resetIdleTimer();
            }
            return true;
        });

        windowManager.addView(videoView, params);

        Uri uri = findVideo();

        if (uri != null) {
            videoView.setVideoURI(uri);

            videoView.setOnPreparedListener(mediaPlayer -> {
                mediaPlayer.setLooping(true);
                videoView.start();
            });
        }
    }

    private void hide() {
        if (videoView != null) {
            try {
                windowManager.removeView(videoView);
            } catch (Exception ignored) {
            }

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
        String selection = MediaStore.Video.Media.DISPLAY_NAME + "=?";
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
        } catch (Exception ignored) {
        }

        return null;
    }

    @Override
    public void onDestroy() {
        handler.removeCallbacks(showVideo);

        try {
            unregisterReceiver(activityReceiver);
        } catch (Exception ignored) {
        }

        hide();
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
