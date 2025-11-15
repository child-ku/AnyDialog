package pers.goweii.anydialog

import android.content.Intent
import android.media.MediaPlayer
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import pers.goweii.anydialog.chess.ChessBoard
import pers.goweii.anydialog.db.DBManager
import pers.goweii.anydialog.db.entity.GameRecord

import java.text.SimpleDateFormat
import java.util.*

class ChessActivity : AppCompatActivity() {
    private lateinit var chessBoard: ChessBoard
    private lateinit var boardViews: Array<Array<ImageView>>
    private lateinit var tvCurrentPlayer: TextView
    private lateinit var tvTimer: TextView
    private var selectedRow: Int = -1
    private var selectedCol: Int = -1
    private var mediaPlayer: MediaPlayer? = null
    private var isMusicPlaying: Boolean = false
    private var timer: Timer? = null
    private val dateFormat = SimpleDateFormat("HH:mm:ss", Locale.CHINA)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_chess)

        // 初始化数据库
        DBManager.init(this)

        // 初始化视图
        initViews()

        // 初始化棋盘
        chessBoard = ChessBoard()
        updateBoard()

        // 初始化音乐播放器
        initMusicPlayer()

        // 启动计时器
        startTimer()
    }

    private fun initViews() {
        tvCurrentPlayer = findViewById(R.id.tv_current_player)
        tvTimer = findViewById(R.id.tv_timer)
        boardViews = Array(10) { row ->
            Array(9) { col ->
                val iv = findViewById<ImageView>(
                    resources.getIdentifier("iv_${row}_$col", "id", packageName)
                )
                iv.tag = Pair(row, col)
                iv.setOnClickListener { onChessPieceClick(it) }
                iv
            }
        }

        findViewById<View>(R.id.btn_new_game).setOnClickListener { newGame() }
        findViewById<View>(R.id.btn_game_records).setOnClickListener { showGameRecords() }
        findViewById<View>(R.id.btn_toggle_music).setOnClickListener { toggleMusic() }
        findViewById<View>(R.id.btn_back).setOnClickListener { finish() }
    }

    private fun initMusicPlayer() {
        // 暂时注释音乐部分，因为缺少R.raw.chess_music资源
        // mediaPlayer = MediaPlayer.create(this, R.raw.chess_music)
        // mediaPlayer?.isLooping = true
    }

    private fun onChessPieceClick(view: View) {
        val (row, col) = view.tag as Pair<Int, Int>
        val piece = chessBoard.board[row][col]

        if (selectedRow == -1 && selectedCol == -1) {
            // 第一次点击，选择棋子
            if (piece != ChessBoard.EMPTY) {
                selectedRow = row
                selectedCol = col
                // TODO: 高亮选中的棋子
            }
        } else {
            // 第二次点击，尝试移动
            if (selectedRow == row && selectedCol == col) {
                // 取消选择
                selectedRow = -1
                selectedCol = -1
            } else {
                // 尝试移动
                if (chessBoard.move(selectedRow, selectedCol, row, col)) {
                    updateBoard()
                    updateCurrentPlayer()
                    selectedRow = -1
                    selectedCol = -1
                }
            }
        }
    }

    private fun updateBoard() {
        for (row in 0 until 10) {
            for (col in 0 until 9) {
                val piece = chessBoard.board[row][col]
                val iv = boardViews[row][col]
                when (piece) {
                    // 暂时注释棋子图片设置，因为缺少drawable资源
            ChessBoard.RED_KING -> iv.setImageResource(0)
            ChessBoard.RED_ADVISOR -> iv.setImageResource(0)
            ChessBoard.RED_ELEPHANT -> iv.setImageResource(0)
            ChessBoard.RED_HORSE -> iv.setImageResource(0)
            ChessBoard.RED_CHARIOT -> iv.setImageResource(0)
            ChessBoard.RED_CANNON -> iv.setImageResource(0)
            ChessBoard.RED_SOLDIER -> iv.setImageResource(0)
            ChessBoard.BLACK_KING -> iv.setImageResource(0)
            ChessBoard.BLACK_ADVISOR -> iv.setImageResource(0)
            ChessBoard.BLACK_ELEPHANT -> iv.setImageResource(0)
            ChessBoard.BLACK_HORSE -> iv.setImageResource(0)
            ChessBoard.BLACK_CHARIOT -> iv.setImageResource(0)
            ChessBoard.BLACK_CANNON -> iv.setImageResource(0)
            ChessBoard.BLACK_SOLDIER -> iv.setImageResource(0)
                    else -> iv.setImageResource(0)
                }
            }
        }
    }

    private fun updateCurrentPlayer() {
        tvCurrentPlayer.text = if (chessBoard.currentPlayer == ChessBoard.RED) "当前玩家：红方" else "当前玩家：黑方"
    }

    private fun startTimer() {
        timer = Timer()
        timer?.scheduleAtFixedRate(object : TimerTask() {
            override fun run() {
                runOnUiThread {
                    val elapsed = System.currentTimeMillis() - chessBoard.startTime
                    tvTimer.text = "时间：${formatTime(elapsed)}"
                }
            }
        }, 0, 1000)
    }

    private fun formatTime(millis: Long): String {
        val seconds = millis / 1000
        val h = seconds / 3600
        val m = (seconds % 3600) / 60
        val s = seconds % 60
        return String.format(Locale.CHINA, "%02d:%02d:%02d", h, m, s)
    }

    private fun newGame() {
        chessBoard.reset()
        updateBoard()
        updateCurrentPlayer()
        tvTimer.text = "时间：00:00:00"
    }

    private fun showGameRecords() {
        startActivity(Intent(this, GameRecordsActivity::class.java))
    }

    private fun toggleMusic() {
        // 暂时注释音乐部分，因为缺少R.raw.chess_music资源
        /*mediaPlayer?.let { mp ->
            isMusicPlaying = !isMusicPlaying
            if (isMusicPlaying) {
                mp.start()
            } else {
                mp.pause()
            }
            // TODO: 更新音乐按钮状态
        }*/
    }

    private fun saveGameRecord() {
        chessBoard.endTime = System.currentTimeMillis()
        val duration = chessBoard.endTime - chessBoard.startTime

        val record = GameRecord()
        record.startTime = chessBoard.startTime
        record.endTime = chessBoard.endTime
        record.duration = duration
        record.winner = chessBoard.winner
        record.recordContent = chessBoard.moveHistory.joinToString("|")

        val dao = DBManager.getDaoSession()?.gameRecordDao
        dao?.insert(record)
    }

    override fun onDestroy() {
        super.onDestroy()
        timer?.cancel()
        mediaPlayer?.release()
    }
}
