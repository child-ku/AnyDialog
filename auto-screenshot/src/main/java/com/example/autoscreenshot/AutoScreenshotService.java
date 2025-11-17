package com.example.autoscreenshot;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.AccessibilityServiceInfo;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class AutoScreenshotService extends AccessibilityService {

    private WindowManager windowManager;
    private View screenshotView;
    private Handler handler;

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        // 无障碍服务事件处理
    }

    @Override
    public void onInterrupt() {
        // 服务中断处理
    }

    @Override
    protected void onServiceConnected() {
        super.onServiceConnected();
        windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);
        handler = new Handler(Looper.getMainLooper());

        // 配置无障碍服务信息
        AccessibilityServiceInfo info = new AccessibilityServiceInfo();
        info.eventTypes = AccessibilityEvent.TYPES_ALL_MASK;
        info.feedbackType = AccessibilityServiceInfo.FEEDBACK_ALL_MASK;
        info.flags = AccessibilityServiceInfo.FLAG_DEFAULT;
        info.notificationTimeout = 100;
        info.canRetrieveWindowContent = true;
        setServiceInfo(info);
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null && "ACTION_TAKE_SCREENSHOT".equals(intent.getAction())) {
            // 使用延迟执行截图，确保服务已完全连接
            handler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    takeScreenshot();
                }
            }, 1000);
        }
        return START_STICKY;
    }

    // 执行截图操作
    private void takeScreenshot() {
        try {
            // 获取当前屏幕的根视图
            View rootView = getRootInActiveWindow();
            if (rootView == null) return;

            // 创建Bitmap并将根视图绘制到Bitmap上
            rootView.setDrawingCacheEnabled(true);
            Bitmap bitmap = Bitmap.createBitmap(rootView.getDrawingCache());
            rootView.setDrawingCacheEnabled(false);

            // 将截图传递给ScreenshotService保存
            Intent serviceIntent = new Intent(this, ScreenshotService.class);
            serviceIntent.setAction("ACTION_SAVE_SCREENSHOT");
            // 注意：直接传递Bitmap可能导致内存问题，实际应用中应保存为临时文件后传递路径
            // 这里简化处理，实际应用中需改进

            // 启动服务保存截图
            startService(serviceIntent);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (windowManager != null && screenshotView != null) {
            windowManager.removeView(screenshotView);
        }
        if (handler != null) {
            handler.removeCallbacksAndMessages(null);
        }
    }
}
