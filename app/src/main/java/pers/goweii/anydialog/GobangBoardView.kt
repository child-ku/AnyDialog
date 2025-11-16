package pers.goweii.anydialog

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View

class GobangBoardView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {
    private val boardSize = 15
    private val gridSize = 40
    private val chessRadius = 15
    private val boardPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val chessPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val winnerPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val board = Array(boardSize) { IntArray(boardSize) } // 0: 空, 1: 黑, 2: 白
    private var currentPlayer = 1
    private var isGameOver = false
    private var onGameOverListener: OnGameOverListener? = null

    init {
        boardPaint.color = Color.rgb(210, 155, 100)
        boardPaint.style = Paint.Style.FILL
        winnerPaint.color = Color.RED
        winnerPaint.strokeWidth = 5f
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val size = (boardSize + 1) * gridSize + chessRadius * 2
        setMeasuredDimension(size, size)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        // 绘制棋盘背景
        canvas.drawRect(paddingLeft.toFloat(), paddingTop.toFloat(), width.toFloat() - paddingRight, height.toFloat() - paddingBottom, boardPaint)
        // 绘制网格线
        val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        gridPaint.color = Color.BLACK
        gridPaint.strokeWidth = 2f
        for (i in 0 until boardSize) {
            val x = chessRadius + gridSize * (i + 1)
            val y = chessRadius + gridSize * (i + 1)
            canvas.drawLine(chessRadius.toFloat() + gridSize, y.toFloat(), (boardSize * gridSize + chessRadius).toFloat(), y.toFloat(), gridPaint)
            canvas.drawLine(x.toFloat(), chessRadius.toFloat() + gridSize, x.toFloat(), (boardSize * gridSize + chessRadius).toFloat(), gridPaint)
        }
        // 绘制棋子
        for (i in 0 until boardSize) {
            for (j in 0 until boardSize) {
                if (board[i][j] != 0) {
                    chessPaint.color = if (board[i][j] == 1) Color.BLACK else Color.WHITE
                    val x = chessRadius + gridSize * (j + 1)
                    val y = chessRadius + gridSize * (i + 1)
                    canvas.drawCircle(x.toFloat(), y.toFloat(), chessRadius.toFloat(), chessPaint)
                }
            }
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (isGameOver || event.action != MotionEvent.ACTION_DOWN) {
            return super.onTouchEvent(event)
        }

        val x = event.x
        val y = event.y
        val col = ((x - chessRadius) / gridSize).toInt() - 1
        val row = ((y - chessRadius) / gridSize).toInt() - 1

        if (row in 0 until boardSize && col in 0 until boardSize && board[row][col] == 0) {
            board[row][col] = currentPlayer
            invalidate()
            if (checkWin(row, col)) {
                isGameOver = true
                val winner = currentPlayer == 1
                val score = calculateScore(winner)
                onGameOverListener?.onGameOver(winner, score)
            } else {
                currentPlayer = if (currentPlayer == 1) 2 else 1
            }
        }
        return true
    }

    private fun checkWin(row: Int, col: Int): Boolean {
        val player = board[row][col]
        // 水平方向
        var count = 1
        for (i in col - 1 downTo 0) {
            if (board[row][i] == player) count++ else break
        }
        for (i in col + 1 until boardSize) {
            if (board[row][i] == player) count++ else break
        }
        if (count >= 5) return true
        // 垂直方向
        count = 1
        for (i in row - 1 downTo 0) {
            if (board[i][col] == player) count++ else break
        }
        for (i in row + 1 until boardSize) {
            if (board[i][col] == player) count++ else break
        }
        if (count >= 5) return true
        // 对角线1
        count = 1
        for (i in 1..Math.min(row, col)) {
            if (board[row - i][col - i] == player) count++ else break
        }
        for (i in 1..Math.min(boardSize - row - 1, boardSize - col - 1)) {
            if (board[row + i][col + i] == player) count++ else break
        }
        if (count >= 5) return true
        // 对角线2
        count = 1
        for (i in 1..Math.min(row, boardSize - col - 1)) {
            if (board[row - i][col + i] == player) count++ else break
        }
        for (i in 1..Math.min(boardSize - row - 1, col)) {
            if (board[row + i][col - i] == player) count++ else break
        }
        if (count >= 5) return true
        return false
    }

    private fun calculateScore(winner: Boolean): Int {
        // 简单的得分计算逻辑
        return if (winner) 100 else 0
    }

    fun reset() {
        for (i in 0 until boardSize) {
            for (j in 0 until boardSize) {
                board[i][j] = 0
            }
        }
        currentPlayer = 1
        isGameOver = false
        invalidate()
    }

    fun setOnGameOverListener(listener: OnGameOverListener) {
        this.onGameOverListener = listener
    }

    interface OnGameOverListener {
        fun onGameOver(winner: Boolean, score: Int)
    }
}
