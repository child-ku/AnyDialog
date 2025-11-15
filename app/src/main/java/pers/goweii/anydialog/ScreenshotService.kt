package pers.goweii.anydialog

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.PixelFormat
import android.hardware.display.DisplayManager
import android.media.Image
import android.media.ImageReader
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.Display
import android.view.WindowManager
import pers.goweii.anydialog.db.ScreenshotDao
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.Executors

class ScreenshotService : AccessibilityService() {

    private val handler = Handler(Looper.getMainLooper())
    private val executor = Executors.newSingleThreadExecutor()
    private var screenshotRunnable: Runnable? = null
    private val SCREENSHOT_INTERVAL = 3 * 60 * 1000L // 3分钟
    private lateinit var screenshotDao: ScreenshotDao

    override fun onCreate() {
        super.onCreate()
        screenshotDao = ScreenshotDao(this)
        startScreenshotTimer()
    }

    override fun onAccessibilityEvent(event: android.view.accessibility.AccessibilityEvent?) {
        // 无需处理事件
    }

    override fun onInterrupt() {
        // 服务中断
    }

    private fun startScreenshotTimer() {
        screenshotRunnable = object : Runnable {
            override fun run() {
                takeScreenshot()
                handler.postDelayed(this, SCREENSHOT_INTERVAL)
            }
        }
        handler.postDelayed(screenshotRunnable!!, SCREENSHOT_INTERVAL)
    }

    private fun takeScreenshot() {
        executor.execute {
            try {
                val displayManager = getSystemService(DISPLAY_SERVICE) as DisplayManager
                val displays = displayManager.displays
                if (displays.isEmpty()) return@execute

                val display = displays[0]
                val width = display.width
                val height = display.height

                val imageReader = ImageReader.newInstance(width, height, PixelFormat.RGBA_8888, 1)
                val virtualDisplay = displayManager.createVirtualDisplay(
                    "Screenshot",
                    width, height, resources.displayMetrics.densityDpi,
                    imageReader.surface,
                    DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR
                )

                // 等待ImageReader准备好
                Thread.sleep(100)

                val image: Image? = imageReader.acquireLatestImage()
                if (image != null) {
                    val bitmap = image.toBitmap()
                    image.close()
                    saveScreenshot(bitmap)
                    bitmap.recycle()
                }

                virtualDisplay.release()
            } catch (e: Exception) {
                Log.e("ScreenshotService", "Failed to take screenshot", e)
            }
        }
    }

    private fun Image.toBitmap(): Bitmap {
        val planes = planes
        val buffer = planes[0].buffer
        val pixelStride = planes[0].pixelStride
        val rowStride = planes[0].rowStride
        val rowPadding = rowStride - pixelStride * width

        val bitmap = Bitmap.createBitmap(
            width + rowPadding / pixelStride, height, Bitmap.Config.ARGB_8888
        )
        bitmap.copyPixelsFromBuffer(buffer)
        return Bitmap.createBitmap(bitmap, 0, 0, width, height)
    }

    private fun saveScreenshot(bitmap: Bitmap) {
        val timestamp = System.currentTimeMillis()
        val dateFormat = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault())
        val filename = "Screenshot_${dateFormat.format(Date(timestamp))}.png"
        val directory = getExternalFilesDir(null) ?: filesDir
        val file = File(directory, filename)

        try {
            val outputStream = FileOutputStream(file)
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream)
            outputStream.flush()
            outputStream.close()

            // 保存记录到数据库
            screenshotDao.insertRecord(timestamp, file.absolutePath)
            Log.d("ScreenshotService", "Screenshot saved: ${file.absolutePath}")
        } catch (e: IOException) {
            Log.e("ScreenshotService", "Failed to save screenshot", e)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        screenshotRunnable?.let { handler.removeCallbacks(it) }
        executor.shutdown()
    }
}