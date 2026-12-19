

package com.hotwav.demo;

import android.app.Service;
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
import android.view.View;
import android.view.WindowManager;
import android.widget.VideoView;

public class FloatingVideoService extends Service {

    private WindowManager windowManager;
    private VideoView videoView;
    private Handler handler = new Handler();
    private static final long IDLE_TIME = 30000;

    private final Runnable showVideo = () -> show();

    @Override
    public void onCreate() {
        super.onCreate();
        windowManager = (WindowManager)
            getSystemService(WINDOW_SERVICE);
        show();
    }

    private void show() {
        if (videoView != null &&
            videoView.getParent() != null) return;

        videoView = new VideoView(this);

        WindowManager.LayoutParams params =
            new WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.MATCH_PARENT,
                Build.VERSION.SDK_INT >= 26
                    ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                    : WindowManager.LayoutParams.TYPE_PHONE,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT
            );

        params.gravity = Gravity.TOP | Gravity.START;

        videoView.setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                hide();
                Intent home = new Intent(Intent.ACTION_MAIN);
                home.addCategory(Intent.CATEGORY_HOME);
                home.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(home);
                handler.removeCallbacks(showVideo);
                handler.postDelayed(showVideo, IDLE_TIME);
                return true;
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

    private Uri findVideo() {
        String selection =
            MediaStore.Video.Media.DISPLAY_NAME + "=?";
        String[] args = {"demo.mp4"};

        try (Cursor cursor = getContentResolver().query(
            MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
            new String[]{MediaStore.Video.Media._ID},
            selection, args, null)) {

            if (cursor != null && cursor.moveToFirst()) {
                long id = cursor.getLong(0);
                return ContentUris.withAppendedId(
                    MediaStore.Video.Media.EXTERNAL_CONTENT_URI, id);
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
