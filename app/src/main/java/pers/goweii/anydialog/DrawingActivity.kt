package pers.goweii.anydialog

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.os.Bundle
import android.view.MotionEvent
import android.view.View
import android.widget.ImageButton
import android.widget.SeekBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import kotlinx.android.synthetic.main.activity_drawing.*
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.*

class DrawingActivity : AppCompatActivity() {

    private lateinit var canvasView: CanvasView
    private lateinit var btnSave: ImageButton
    private lateinit var btnClear: ImageButton
    private lateinit var btnColor: ImageButton
    private lateinit var btnBack: ImageButton
    private lateinit var seekBarSize: SeekBar
    private lateinit var tvSize: TextView

    private var currentColor = Color.BLACK
    private var currentSize = 5f

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_drawing)

        canvasView = findViewById(R.id.canvasView)
        btnSave = findViewById(R.id.btnSave)
        btnClear = findViewById(R.id.btnClear)
        btnColor = findViewById(R.id.btnColor)
        btnBack = findViewById(R.id.btnBack)
        seekBarSize = findViewById(R.id.seekBarSize)
        tvSize = findViewById(R.id.tvSize)

        btnSave.setOnClickListener {
            saveDrawing()
        }

        btnClear.setOnClickListener {
            canvasView.clear()
        }

        btnColor.setOnClickListener {
            // 这里可以添加颜色选择器
            currentColor = Color.RED // 临时设置为红色
            canvasView.setColor(currentColor)
        }

        btnBack.setOnClickListener {
            finish()
        }

        seekBarSize.progress = currentSize.toInt()
        tvSize.text = "${currentSize.toInt()}px"
        seekBarSize.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                currentSize = progress.toFloat()
                tvSize.text = "${progress}px"
                canvasView.setSize(currentSize)
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {}

            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        canvasView.setColor(currentColor)
        canvasView.setSize(currentSize)
    }

    private fun saveDrawing() {
        val bitmap = canvasView.getBitmap()
        val fileName = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date()) + ".png"
        val directory = getExternalFilesDir(null)
        if (directory != null) {
            val file = File(directory, fileName)

            try {
                val outputStream = FileOutputStream(file)
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream)
                outputStream.flush()
                outputStream.close()
                finish()
            } catch (e: IOException) {
                e.printStackTrace()
            }
        }
    }



    companion object {
        fun start(activity: Activity) {
            val intent = Intent(activity, DrawingActivity::class.java)
            activity.startActivity(intent)
        }
    }
}