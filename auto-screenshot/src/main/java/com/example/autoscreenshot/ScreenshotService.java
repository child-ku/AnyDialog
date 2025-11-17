package com.example.autoscreenshot;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Build;
import android.os.Environment;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.widget.Toast;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ScreenshotService extends Service {

    private static final long SCREENSHOT_INTERVAL = 3 * 60 * 1000; // 3分钟
    private static final String SCREENSHOT_DIR = Environment.getExternalStorageDirectory() + File.separator + "AutoScreenshot";
    private DBHelper dbHelper;
    private Handler handler;
    private Runnable screenshotRunnable;

    @Override
    public void onCreate() {
        super.onCreate();
        dbHelper = new DBHelper(this);
        handler = new Handler(Looper.getMainLooper());
        startScreenshotLoop();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        return START_STICKY;
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    // 开始截图循环
    private void startScreenshotLoop() {
        screenshotRunnable = new Runnable() {
            @Override
            public void run() {
                takeScreenshot();
                handler.postDelayed(this, SCREENSHOT_INTERVAL);
            }
        };
        handler.postDelayed(screenshotRunnable, SCREENSHOT_INTERVAL);
    }

    // 截图并保存
    private void takeScreenshot() {
        // 使用无障碍服务执行截图
        Intent intent = new Intent(this, AutoScreenshotService.class);
        intent.setAction("ACTION_TAKE_SCREENSHOT");
        startService(intent);
    }

    // 保存截图并记录到数据库
    public void saveScreenshot(Bitmap bitmap) {
        if (bitmap == null) return;

        // 创建截图目录
        File dir = new File(SCREENSHOT_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        // 生成文件名（使用时间戳）
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss", Locale.getDefault());
        String timestamp = sdf.format(new Date());
        String fileName = "Screenshot_" + timestamp + ".png";
        File file = new File(dir, fileName);

        try {
            FileOutputStream fos = new FileOutputStream(file);
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, fos);
            fos.flush();
            fos.close();

            // 记录到数据库
            dbHelper.addScreenshot(timestamp, file.getAbsolutePath());

            // 显示保存成功信息
            handler.post(new Runnable() {
                @Override
                public void run() {
                    Toast.makeText(ScreenshotService.this, "截图已保存: " + timestamp, Toast.LENGTH_SHORT).show();
                }
            });

        } catch (IOException e) {
            e.printStackTrace();
            handler.post(new Runnable() {
                @Override
                public void run() {
                    Toast.makeText(ScreenshotService.this, "截图保存失败", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        // 停止截图循环
        if (handler != null && screenshotRunnable != null) {
            handler.removeCallbacks(screenshotRunnable);
        }
        if (dbHelper != null) {
            dbHelper.close();
        }
    }
}
