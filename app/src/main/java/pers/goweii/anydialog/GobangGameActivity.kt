package pers.goweii.anydialog

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.util.*

class GobangGameActivity : AppCompatActivity() {
    private lateinit var boardView: GobangBoardView
    private lateinit var btnBack: Button
    private lateinit var btnRestart: Button
    private lateinit var btnHistory: Button
    private lateinit var tvCurrentPlayer: TextView
    private var startTime: Long = 0
    private var currentPlayer: Boolean = true // true: 黑方, false: 白方
    private val handler = Handler(Looper.getMainLooper())
    private val timerRunnable = object : Runnable {
        override fun run() {
            updateTime()
            handler.postDelayed(this, 1000)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_gobang_game)
        initViews()
        startTime = System.currentTimeMillis()
        handler.post(timerRunnable)
    }

    private fun initViews() {
        boardView = findViewById(R.id.boardView)
        btnBack = findViewById(R.id.btnBack)
        btnRestart = findViewById(R.id.btnRestart)
        btnHistory = findViewById(R.id.btnHistory)
        tvCurrentPlayer = findViewById(R.id.tvCurrentPlayer)

        boardView.setOnGameOverListener(object : GobangBoardView.OnGameOverListener {
            override fun onGameOver(winner: Boolean, score: Int) {
                handler.removeCallbacks(timerRunnable)
                val duration = System.currentTimeMillis() - startTime
                // 游戏记录功能已移除
                // 显示游戏结束信息
                showGameOverDialog(winner, score)
            }
        })

        btnBack.setOnClickListener {
            handler.removeCallbacks(timerRunnable)
            finish()
        }

        btnRestart.setOnClickListener {
            restartGame()
        }

        btnHistory.setOnClickListener {
            startActivity(Intent(this, GameHistoryActivity::class.java))
        }

        updatePlayerInfo()
    }

    private fun updatePlayerInfo() {
        tvCurrentPlayer.text = if (currentPlayer) "当前玩家: 黑方" else "当前玩家: 白方"
    }

    private fun updateTime() {
        val duration = System.currentTimeMillis() - startTime
        val seconds = (duration / 1000).toInt()
        val minutes = seconds / 60
        val remainingSeconds = seconds % 60
        val timeText = String.format(Locale.getDefault(), "时间: %02d:%02d", minutes, remainingSeconds)
        findViewById<TextView>(R.id.tvTime).text = timeText
    }

    private fun restartGame() {
        boardView.reset()
        currentPlayer = true
        updatePlayerInfo()
        startTime = System.currentTimeMillis()
        handler.post(timerRunnable)
    }

    private fun showGameOverDialog(winner: Boolean, score: Int) {
        val winnerStr = if (winner) "黑方" else "白方"
        val content = "游戏结束！${winnerStr}获胜！"
        val dialog = android.app.AlertDialog.Builder(this)
            .setTitle("游戏结果")
            .setMessage(content)
            .setPositiveButton("确定") { _, _ -> finish() }
            .create()
        dialog.show()
    }
}
