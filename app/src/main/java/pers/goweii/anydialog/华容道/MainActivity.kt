package pers.goweii.anydialog.华容道

import android.content.Intent
import android.media.MediaPlayer
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import pers.goweii.anydialog.R
import java.util.*

class MainActivity : AppCompatActivity() {

    companion object {
        private const val TAG = "Number华容道"
        private const val SIZE = 4
        private const val EMPTY = SIZE * SIZE
    }

    private val handler = Handler(Looper.getMainLooper())
    private val timer = Timer()
    private var startTime: Long = 0
    private var elapsedTime: Long = 0
    private var isTimerRunning = false
    private var isMusicPlaying = false
    private var musicPlayer: MediaPlayer? = null

    private var board = IntArray(SIZE * SIZE)
    private var emptyPosition = 0
    private var moveCount = 0
    private var gameState = GameState.NOT_STARTED

    private lateinit var tvTime: TextView
    private lateinit var tvMoves: TextView
    private lateinit var btnStart: Button
    private lateinit var btnRecord: Button
    private lateinit var btnMusic: Button
    private lateinit var btnHint: Button
    private lateinit var boardLayout: ViewGroup

    private enum class GameState {
        NOT_STARTED, RUNNING, PAUSED, FINISHED
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_华容道_main)

        initViews()
        initBoard()
        updateUI()
    }

    private fun initViews() {
        tvTime = findViewById(R.id.tv_time)
        tvMoves = findViewById(R.id.tv_moves)
        btnStart = findViewById(R.id.btn_start)
        btnRecord = findViewById(R.id.btn_record)
        btnMusic = findViewById(R.id.btn_music)
        btnHint = findViewById(R.id.btn_hint)
        boardLayout = findViewById(R.id.board_layout)

        btnStart.setOnClickListener { toggleGame() }
        btnRecord.setOnClickListener { showRecord() }
        btnMusic.setOnClickListener { toggleMusic() }
        btnHint.setOnClickListener { showHint() }

        // 初始化棋盘按钮
        for (i in 0 until SIZE * SIZE) {
            val button = Button(this)
            button.textSize = 24f
            button.setTextColor(ContextCompat.getColor(this, R.color.colorPrimaryDark))
            button.setBackgroundResource(R.drawable.btn_tile)
            button.layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            button.setOnClickListener { onTileClick(i) }
            boardLayout.addView(button)
        }
    }

    private fun initBoard() {
        // 创建初始有序棋盘
        for (i in 0 until SIZE * SIZE) {
            board[i] = i + 1
        }
        // 打乱棋盘
        shuffleBoard()
    }

    private fun shuffleBoard() {
        do {
            board.shuffle()
            emptyPosition = board.indexOf(EMPTY)
        } while (!isSolvable() || isAlreadySolved())
    }

    private fun isSolvable(): Boolean {
        var inversions = 0
        for (i in 0 until SIZE * SIZE) {
            if (board[i] == EMPTY) continue
            for (j in 0 until i) {
                if (board[j] > board[i]) {
                    inversions++
                }
            }
        }
        // 4x4棋盘的可解性判断
        return if (SIZE % 2 == 1) {
            inversions % 2 == 0
        } else {
            val emptyRow = SIZE - emptyPosition / SIZE
            (emptyRow % 2 == 0) == (inversions % 2 == 0)
        }
    }

    private fun isAlreadySolved(): Boolean {
        for (i in 0 until SIZE * SIZE) {
            if (board[i] != i + 1) {
                return false
            }
        }
        return true
    }

    private fun updateUI() {
        for (i in 0 until SIZE * SIZE) {
            val button = boardLayout.getChildAt(i) as Button
            if (board[i] == EMPTY) {
                button.visibility = View.INVISIBLE
            } else {
                button.visibility = View.VISIBLE
                button.text = board[i].toString()
            }
        }
        tvMoves.text = "步数: $moveCount"
        updateTimerUI()
    }

    private fun updateTimerUI() {
        val minutes = (elapsedTime / 1000) / 60
        val seconds = (elapsedTime / 1000) % 60
        tvTime.text = String.format("时间: %02d:%02d", minutes, seconds)
    }

    private fun toggleGame() {
        when (gameState) {
            GameState.NOT_STARTED -> startGame()
            GameState.RUNNING -> pauseGame()
            GameState.PAUSED -> resumeGame()
            GameState.FINISHED -> restartGame()
        }
    }

    private fun startGame() {
        startTime = System.currentTimeMillis()
        isTimerRunning = true
        timer.schedule(object : TimerTask() {
            override fun run() {
                elapsedTime = System.currentTimeMillis() - startTime
                handler.post { updateTimerUI() }
            }
        }, 0, 1000)
        gameState = GameState.RUNNING
        btnStart.text = "暂停"
    }

    private fun pauseGame() {
        timer.cancel()
        isTimerRunning = false
        gameState = GameState.PAUSED
        btnStart.text = "继续"
    }

    private fun resumeGame() {
        startTime = System.currentTimeMillis() - elapsedTime
        timer.schedule(object : TimerTask() {
            override fun run() {
                elapsedTime = System.currentTimeMillis() - startTime
                handler.post { updateTimerUI() }
            }
        }, 0, 1000)
        isTimerRunning = true
        gameState = GameState.RUNNING
        btnStart.text = "暂停"
    }

    private fun restartGame() {
        timer.cancel()
        isTimerRunning = false
        elapsedTime = 0
        moveCount = 0
        gameState = GameState.NOT_STARTED
        btnStart.text = "开始"
        initBoard()
        updateUI()
    }

    private fun onTileClick(position: Int) {
        if (gameState != GameState.RUNNING) return

        if (canMove(position, emptyPosition)) {
            swapTiles(position, emptyPosition)
            moveCount++
            emptyPosition = position
            updateUI()

            if (isGameFinished()) {
                finishGame()
            }
        }
    }

    private fun canMove(pos1: Int, pos2: Int): Boolean {
        val row1 = pos1 / SIZE
        val col1 = pos1 % SIZE
        val row2 = pos2 / SIZE
        val col2 = pos2 % SIZE

        return (row1 == row2 && Math.abs(col1 - col2) == 1) ||
                (col1 == col2 && Math.abs(row1 - row2) == 1)
    }

    private fun swapTiles(pos1: Int, pos2: Int) {
        val temp = board[pos1]
        board[pos1] = board[pos2]
        board[pos2] = temp
    }

    private fun isGameFinished(): Boolean {
        return isAlreadySolved()
    }

    private fun finishGame() {
        timer.cancel()
        isTimerRunning = false
        gameState = GameState.FINISHED
        btnStart.text = "重新开始"
        Toast.makeText(this, "恭喜你完成游戏！", Toast.LENGTH_LONG).show()

        // 保存游戏记录
        GlobalScope.launch(Dispatchers.IO) {
            val record = GameRecord(
                time = elapsedTime,
                moves = moveCount,
                timestamp = System.currentTimeMillis(),
                isWin = true
            )
            GameDatabase.getInstance(applicationContext).recordDao().insert(record)
        }
    }

    private fun showRecord() {
        val intent = Intent(this, RecordActivity::class.java)
        startActivity(intent)
    }

    private fun toggleMusic() {
        if (musicPlayer == null) {
            musicPlayer = MediaPlayer.create(this, R.raw.background_music)
            musicPlayer?.isLooping = true
        }

        if (isMusicPlaying) {
            musicPlayer?.pause()
            btnMusic.text = "开启音乐"
        } else {
            musicPlayer?.start()
            btnMusic.text = "关闭音乐"
        }
        isMusicPlaying = !isMusicPlaying
    }

    private fun showHint() {
        // 简单的提示逻辑：显示下一步可能的移动
        val possibleMoves = mutableListOf<Int>()
        val row = emptyPosition / SIZE
        val col = emptyPosition % SIZE

        if (row > 0) possibleMoves.add(emptyPosition - SIZE)
        if (row < SIZE - 1) possibleMoves.add(emptyPosition + SIZE)
        if (col > 0) possibleMoves.add(emptyPosition - 1)
        if (col < SIZE - 1) possibleMoves.add(emptyPosition + 1)

        Toast.makeText(this, "可移动的位置: ${possibleMoves.map { board[it] }}", Toast.LENGTH_SHORT).show()
    }

    override fun onDestroy() {
        super.onDestroy()
        timer.cancel()
        musicPlayer?.release()
        musicPlayer = null
    }
}