package pers.goweii.linkgame

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.os.CountDownTimer
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.*
import kotlin.collections.ArrayList

class LinkGameActivity : AppCompatActivity() {
    private lateinit var gridView: androidx.gridlayout.widget.GridLayout
    private lateinit var timeTv: TextView
    private lateinit var scoreTv: TextView
    private lateinit var restartBtn: Button
    private lateinit var recordsBtn: Button

    private val gridSize = 8
    private val totalCells = gridSize * gridSize
    private val cellImages = IntArray(totalCells)
    private val cellButtons = Array(gridSize) { Array(gridSize) { Button(this) } }
    private var firstSelected: Pair<Int, Int>? = null
    private var secondSelected: Pair<Int, Int>? = null

    private var score = 0
    private var timeLeft = 300
    private lateinit var timer: CountDownTimer
    private lateinit var prefs: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_link_game)

        prefs = getSharedPreferences("link_game", Context.MODE_PRIVATE)
        gridView = findViewById(R.id.gridView)
        timeTv = findViewById(R.id.timeTv)
        scoreTv = findViewById(R.id.scoreTv)
        restartBtn = findViewById(R.id.restartBtn)
        recordsBtn = findViewById(R.id.recordsBtn)

        gridView.columnCount = gridSize
        gridView.rowCount = gridSize

        initGame()

        restartBtn.setOnClickListener {
            restartGame()
        }

        recordsBtn.setOnClickListener {
            val intent = Intent(this, RecordsActivity::class.java)
            startActivity(intent)
        }
    }

    private fun initGame() {
        // 初始化图片数组
        val images = arrayOf(
            R.drawable.ic_launcher_background,
            R.drawable.ic_launcher_background,
            R.drawable.ic_launcher_foreground,
            R.drawable.ic_launcher_foreground,
            R.mipmap.ic_launcher,
            R.mipmap.ic_launcher,
            R.mipmap.ic_launcher_round,
            R.mipmap.ic_launcher_round,
            R.drawable.ic_launcher_background,
            R.drawable.ic_launcher_background,
            R.drawable.ic_launcher_foreground,
            R.drawable.ic_launcher_foreground,
            R.mipmap.ic_launcher,
            R.mipmap.ic_launcher,
            R.mipmap.ic_launcher_round,
            R.mipmap.ic_launcher_round
        )

        // 填充单元格数组
        for (i in 0 until totalCells / 2) {
            cellImages[i * 2] = images[i]
            cellImages[i * 2 + 1] = images[i]
        }
        // 打乱数组
        cellImages.shuffle()

        // 创建网格按钮
        for (row in 0 until gridSize) {
            for (col in 0 until gridSize) {
                val btn = ImageView(this)
                val params = androidx.gridlayout.widget.GridLayout.LayoutParams()
                params.columnSpec = androidx.gridlayout.widget.GridLayout.spec(col)
                params.rowSpec = androidx.gridlayout.widget.GridLayout.spec(row)
                params.width = 80
                params.height = 80
                params.setMargins(5, 5, 5, 5)

                btn.layoutParams = params
                btn.setImageResource(cellImages[row * gridSize + col])
                btn.scaleType = ImageView.ScaleType.CENTER_CROP
                btn.isEnabled = true
                btn.tag = Pair(row, col)
                btn.setOnClickListener { handleCellClick(it) }

                gridView.addView(btn)
                cellButtons[row][col] = btn as Button
            }
        }

        // 初始化计时器
        timer = object : CountDownTimer((timeLeft * 1000L), 1000) {
            override fun onTick(millisUntilFinished: Long) {
                timeLeft = (millisUntilFinished / 1000).toInt()
                updateTime()
            }

            override fun onFinish() {
                endGame()
            }
        }
        timer.start()

        updateScore()
    }

    private fun handleCellClick(view: View) {
        val (row, col) = view.tag as Pair<Int, Int>
        val button = view as Button

        if (firstSelected == null) {
            firstSelected = Pair(row, col)
            button.alpha = 0.5f
        } else if (secondSelected == null) {
            secondSelected = Pair(row, col)
            button.alpha = 0.5f

            // 检查是否匹配
            val firstIndex = firstSelected!!.first * gridSize + firstSelected!!.second
            val secondIndex = secondSelected!!.first * gridSize + secondSelected!!.second

            if (cellImages[firstIndex] == cellImages[secondIndex]) {
                // 匹配成功
                score += 10
                updateScore()

                // 移除按钮
                cellButtons[firstSelected!!.first][firstSelected!!.second].isEnabled = false
                cellButtons[secondSelected!!.first][secondSelected!!.second].isEnabled = false

                // 检查游戏是否结束
                if (checkGameEnd()) {
                    endGame()
                }
            } else {
                // 匹配失败，恢复透明度
                val firstBtn = cellButtons[firstSelected!!.first][firstSelected!!.second]
                val secondBtn = cellButtons[secondSelected!!.first][secondSelected!!.second]
                firstBtn.alpha = 1.0f
                secondBtn.alpha = 1.0f
            }

            firstSelected = null
            secondSelected = null
        }
    }

    private fun checkGameEnd(): Boolean {
        for (row in 0 until gridSize) {
            for (col in 0 until gridSize) {
                if (cellButtons[row][col].isEnabled) {
                    return false
                }
            }
        }
        return true
    }

    private fun endGame() {
        timer.cancel()
        // 保存游戏记录
        saveGameRecord()
        // 可以添加游戏结束提示
    }

    private fun saveGameRecord() {
        val records = getGameRecords()
        val record = GameRecord(System.currentTimeMillis(), timeLeft, score)
        records.add(record)

        // 按时间顺序排序
        records.sortBy { it.time }

        // 保存到SharedPreferences
        val editor = prefs.edit()
        val gson = com.google.gson.Gson()
        val json = gson.toJson(records)
        editor.putString("records", json)
        editor.apply()
    }

    private fun getGameRecords(): ArrayList<GameRecord> {
        val json = prefs.getString("records", "[]")
        val gson = com.google.gson.Gson()
        val type = object : com.google.gson.reflect.TypeToken<ArrayList<GameRecord>>() {}.type
        return gson.fromJson(json, type) ?: ArrayList()
    }

    private fun restartGame() {
        timer.cancel()
        gridView.removeAllViews()
        score = 0
        timeLeft = 300
        firstSelected = null
        secondSelected = null
        initGame()
    }

    private fun updateTime() {
        val minutes = timeLeft / 60
        val seconds = timeLeft % 60
        timeTv.text = String.format("%02d:%02d", minutes, seconds)
    }

    private fun updateScore() {
        scoreTv.text = "Score: $score"
    }
}

class GameRecord(val time: Long, val timeLeft: Int, val score: Int) {
    fun getTimeString(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        return sdf.format(Date(time))
    }

    fun getTimeLeftString(): String {
        val minutes = timeLeft / 60
        val seconds = timeLeft % 60
        return String.format("%02d:%02d", minutes, seconds)
    }
}
