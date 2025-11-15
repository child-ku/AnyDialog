package pers.goweii.anydialog

import android.os.Bundle
import android.os.Handler
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import android.widget.SeekBar
import androidx.appcompat.app.AppCompatActivity
import pers.goweii.anydialog.chess.ChessBoard
import pers.goweii.anydialog.db.DBManager
import pers.goweii.anydialog.db.entity.GameRecord
import pers.goweii.anydialog.db.dao.GameRecordDao
import java.util.*

class ReplayActivity : AppCompatActivity() {
    private lateinit var chessBoard: ChessBoard
    private lateinit var boardViews: Array<Array<ImageView>>
    private lateinit var tvCurrentStep: TextView
    private lateinit var seekBar: SeekBar
    private lateinit var tvWinner: TextView
    private var gameRecord: GameRecord? = null
    private var moves: List<String> = listOf()
    private var currentStep: Int = 0
    private var isPlaying: Boolean = false
    private val handler = Handler()
    private val playInterval: Long = 1000 // 每步间隔1秒

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_replay)

        val recordId = intent.getLongExtra("record_id", -1)
        if (recordId == -1L) {
            finish()
            return
        }

        // 获取游戏记录
        val dao = DBManager.getDaoSession()?.gameRecordDao
        gameRecord = dao?.load(recordId)
        if (gameRecord == null) {
            finish()
            return
        }

        // 解析走棋记录
        moves = gameRecord?.recordContent?.split("|") ?: listOf()
        if (moves.isEmpty() || moves[0].isEmpty()) {
            finish()
            return
        }

        // 初始化视图
        initViews()

        // 初始化棋盘
        chessBoard = ChessBoard()
        updateBoard()

        // 设置SeekBar
        seekBar.max = moves.size
        updateStepInfo()

        findViewById<View>(R.id.btn_back).setOnClickListener { finish() }
        findViewById<View>(R.id.btn_play_pause).setOnClickListener { togglePlay() }
        findViewById<View>(R.id.btn_prev).setOnClickListener { prevStep() }
        findViewById<View>(R.id.btn_next).setOnClickListener { nextStep() }
        findViewById<View>(R.id.btn_restart).setOnClickListener { restart() }

        tvWinner.text = when (gameRecord?.winner) {
            ChessBoard.RED -> "获胜者：红方"
            ChessBoard.BLACK -> "获胜者：黑方"
            else -> "平局"
        }
    }

    private fun initViews() {
        tvCurrentStep = findViewById(R.id.tv_current_step)
        seekBar = findViewById(R.id.seekbar)
        tvWinner = findViewById(R.id.tv_winner)
        boardViews = Array(10) { row ->
            Array(9) { col ->
                val iv = findViewById<ImageView>(
                    resources.getIdentifier("iv_${row}_$col", "id", packageName)
                )
                iv
            }
        }

        seekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser) {
                    currentStep = progress
                    updateReplay()
                }
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })
    }

    private fun updateBoard() {
        for (row in 0 until 10) {
            for (col in 0 until 9) {
                val piece = chessBoard.board[row][col]
                val iv = boardViews[row][col]
                when (piece) {
                    ChessBoard.RED_KING -> iv.setImageResource(R.drawable.red_king)
                    ChessBoard.RED_ADVISOR -> iv.setImageResource(R.drawable.red_advisor)
                    ChessBoard.RED_ELEPHANT -> iv.setImageResource(R.drawable.red_elephant)
                    ChessBoard.RED_HORSE -> iv.setImageResource(R.drawable.red_horse)
                    ChessBoard.RED_CHARIOT -> iv.setImageResource(R.drawable.red_chariot)
                    ChessBoard.RED_CANNON -> iv.setImageResource(R.drawable.red_cannon)
                    ChessBoard.RED_SOLDIER -> iv.setImageResource(R.drawable.red_soldier)
                    ChessBoard.BLACK_KING -> iv.setImageResource(R.drawable.black_king)
                    ChessBoard.BLACK_ADVISOR -> iv.setImageResource(R.drawable.black_advisor)
                    ChessBoard.BLACK_ELEPHANT -> iv.setImageResource(R.drawable.black_elephant)
                    ChessBoard.BLACK_HORSE -> iv.setImageResource(R.drawable.black_horse)
                    ChessBoard.BLACK_CHARIOT -> iv.setImageResource(R.drawable.black_chariot)
                    ChessBoard.BLACK_CANNON -> iv.setImageResource(R.drawable.black_cannon)
                    ChessBoard.BLACK_SOLDIER -> iv.setImageResource(R.drawable.black_soldier)
                    else -> iv.setImageResource(0)
                }
            }
        }
    }

    private fun updateStepInfo() {
        tvCurrentStep.text = "第 ${currentStep + 1}/${moves.size} 步"
        seekBar.progress = currentStep
    }

    private fun updateReplay() {
        // 重新初始化棋盘
        chessBoard.reset()
        // 执行到当前步骤
        for (i in 0 until currentStep) {
            val move = moves[i].split(",")
            if (move.size >= 6) {
                val fromRow = move[2].toInt()
                val fromCol = move[3].toInt()
                val toRow = move[4].toInt()
                val toCol = move[5].toInt()
                chessBoard.move(fromRow, fromCol, toRow, toCol)
            }
        }
        updateBoard()
        updateStepInfo()
    }

    private fun togglePlay() {
        isPlaying = !isPlaying
        if (isPlaying) {
            playNextStep()
        } else {
            handler.removeCallbacksAndMessages(null)
        }
        // TODO: 更新播放按钮状态
    }

    private fun playNextStep() {
        if (currentStep < moves.size) {
            currentStep++
            updateReplay()
            handler.postDelayed({ playNextStep() }, playInterval)
        } else {
            isPlaying = false
        }
    }

    private fun prevStep() {
        if (currentStep > 0) {
            currentStep--
            updateReplay()
        }
    }

    private fun nextStep() {
        if (currentStep < moves.size) {
            currentStep++
            updateReplay()
        }
    }

    private fun restart() {
        currentStep = 0
        updateReplay()
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacksAndMessages(null)
    }
}
