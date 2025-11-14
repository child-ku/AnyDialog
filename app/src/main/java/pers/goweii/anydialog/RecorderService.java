package pers.goweii.anydialog;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.media.MediaRecorder;
import android.os.Binder;
import android.os.Build;
import android.os.Environment;
import android.os.IBinder;
import android.util.Log;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;

import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;

public class RecorderService extends Service {

    private static final String CHANNEL_ID = "RecorderServiceChannel";
    private static final String TAG = "RecorderService";

    private MediaRecorder mediaRecorder;
    private String filePath;
    private boolean isRecording = false;
    private boolean isPaused = false;
    private long startTime;
    private long pausedTime;

    private final IBinder binder = new RecorderBinder();

    public class RecorderBinder extends Binder {
        public RecorderService getService() {
            return RecorderService.this;
        }
    }

    @Override
    public void onCreate() {
        super.onCreate();
        createNotificationChannel();
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return binder;
    }

    public boolean isRecording() {
        return isRecording;
    }

    public boolean isPaused() {
        return isPaused;
    }

    public void startRecording() throws IOException {
        if (isRecording) {
            return;
        }

        mediaRecorder = new MediaRecorder();
        mediaRecorder.setAudioSource(MediaRecorder.AudioSource.MIC);
        mediaRecorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4);
        mediaRecorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC);

        filePath = getOutputFilePath();
        mediaRecorder.setOutputFile(filePath);

        mediaRecorder.prepare();
        mediaRecorder.start();

        isRecording = true;
        isPaused = false;
        startTime = System.currentTimeMillis();

        startForeground(1, createNotification("录音中...", false));
    }

    public void pauseRecording() {
        if (!isRecording || isPaused) {
            return;
        }

        mediaRecorder.pause();
        isPaused = true;
        pausedTime = System.currentTimeMillis();

        startForeground(1, createNotification("录音已暂停", true));
    }

    public void resumeRecording() throws IOException {
        if (!isRecording || !isPaused) {
            return;
        }

        mediaRecorder.resume();
        isPaused = false;

        startForeground(1, createNotification("录音中...", false));
    }

    public void stopRecording() {
        if (!isRecording) {
            return;
        }

        mediaRecorder.stop();
        mediaRecorder.release();
        mediaRecorder = null;

        isRecording = false;
        isPaused = false;

        stopForeground(true);
    }

    public long getRecordedTime() {
        if (!isRecording) {
            return 0;
        }
        long currentTime = System.currentTimeMillis();
        if (isPaused) {
            return (pausedTime - startTime) / 1000;
        } else {
            return (currentTime - startTime) / 1000;
        }
    }

    public String getFilePath() {
        return filePath;
    }

    private String getOutputFilePath() {
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        String fileName = "RECORD_" + timeStamp + ".mp4";
        File storageDir = getExternalFilesDir(Environment.DIRECTORY_MUSIC);
        return new File(storageDir, fileName).getAbsolutePath();
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel serviceChannel = new NotificationChannel(
                    CHANNEL_ID,
                    "Recorder Service Channel",
                    NotificationManager.IMPORTANCE_DEFAULT
            );

            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(serviceChannel);
            }
        }
    }

    private Notification createNotification(String content, boolean isPaused) {
        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle("录音服务")
                .setContentText(content)
                .setSmallIcon(android.R.drawable.ic_mic_white)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT);

        if (isPaused) {
            builder.addAction(android.R.drawable.ic_media_play, "继续", null);
        } else {
            builder.addAction(android.R.drawable.ic_media_pause, "暂停", null);
        }
        builder.addAction(android.R.drawable.ic_menu_close_clear_cancel, "停止", null);

        return builder.build();
    }
}