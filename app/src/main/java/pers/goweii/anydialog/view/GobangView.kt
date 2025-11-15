package pers.goweii.anydialog.view

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View

class GobangView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val GRID_SIZE = 20
    private val CELL_SIZE = 30
    private val PIECE_RADIUS = 14

    private val chessboard = Array(GRID_SIZE) { IntArray(GRID_SIZE) }
    private var currentPlayer = 1 // 1: 黑方, 2: 白方
    private var gameOver = false

    private var onGameOverListener: OnGameOverListener? = null
    private var onPlayerChangedListener: OnPlayerChangedListener? = null

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    interface OnGameOverListener {
        fun onGameOver(winner: Int) // 0: 和局, 1: 黑方胜, 2: 白方胜
    }

    interface OnPlayerChangedListener {
        fun onPlayerChanged(player: Int) // 1: 黑方, 2: 白方
    }

    fun setOnGameOverListener(listener: OnGameOverListener) {
        onGameOverListener = listener
    }

    fun setOnPlayerChangedListener(listener: OnPlayerChangedListener) {
        onPlayerChangedListener = listener
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        drawChessboard(canvas)
        drawPieces(canvas)
    }

    private fun drawChessboard(canvas: Canvas) {
        paint.color = Color.BLACK
        paint.strokeWidth = 2f

        for (i in 0 until GRID_SIZE) {
            canvas.drawLine(
                (CELL_SIZE + i * CELL_SIZE).toFloat(),
                CELL_SIZE.toFloat(),
                (CELL_SIZE + i * CELL_SIZE).toFloat(),
                (CELL_SIZE + (GRID_SIZE - 1) * CELL_SIZE).toFloat(),
                paint
            )
            canvas.drawLine(
                CELL_SIZE.toFloat(),
                (CELL_SIZE + i * CELL_SIZE).toFloat(),
                (CELL_SIZE + (GRID_SIZE - 1) * CELL_SIZE).toFloat(),
                (CELL_SIZE + i * CELL_SIZE).toFloat(),
                paint
            )
        }
    }

    private fun drawPieces(canvas: Canvas) {
        for (i in 0 until GRID_SIZE) {
            for (j in 0 until GRID_SIZE) {
                if (chessboard[i][j] != 0) {
                    val x = CELL_SIZE + i * CELL_SIZE
                    val y = CELL_SIZE + j * CELL_SIZE

                    if (chessboard[i][j] == 1) {
                        paint.color = Color.BLACK
                    } else {
                        paint.color = Color.WHITE
                    }

                    canvas.drawCircle(x.toFloat(), y.toFloat(), PIECE_RADIUS.toFloat(), paint)
                }
            }
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (gameOver || event.action != MotionEvent.ACTION_DOWN) {
            return false
        }

        val x = (event.x / CELL_SIZE).toInt() - 1
        val y = (event.y / CELL_SIZE).toInt() - 1

        if (x < 0 || x >= GRID_SIZE || y < 0 || y >= GRID_SIZE || chessboard[x][y] != 0) {
            return false
        }

        chessboard[x][y] = currentPlayer
        invalidate()

        if (checkWin(x, y)) {
            gameOver = true
            onGameOverListener?.onGameOver(currentPlayer)
        } else if (checkDraw()) {
            gameOver = true
            onGameOverListener?.onGameOver(0)
        } else {
            currentPlayer = if (currentPlayer == 1) 2 else 1
            onPlayerChangedListener?.onPlayerChanged(currentPlayer)
        }

        return true
    }

    private fun checkWin(x: Int, y: Int): Boolean {
        val player = chessboard[x][y]

        // 横向检查
        var count = 1
        var i = x - 1
        while (i >= 0 && chessboard[i][y] == player) {
            count++
            i--
        }
        i = x + 1
        while (i < GRID_SIZE && chessboard[i][y] == player) {
            count++
            i++
        }
        if (count >= 5) return true

        // 纵向检查
        count = 1
        i = y - 1
        while (i >= 0 && chessboard[x][i] == player) {
            count++
            i--
        }
        i = y + 1
        while (i < GRID_SIZE && chessboard[x][i] == player) {
            count++
            i++
        }
        if (count >= 5) return true

        // 对角线检查
        count = 1
        i = x - 1
        var j = y - 1
        while (i >= 0 && j >= 0 && chessboard[i][j] == player) {
            count++
            i--
            j--
        }
        i = x + 1
        j = y + 1
        while (i < GRID_SIZE && j < GRID_SIZE && chessboard[i][j] == player) {
            count++
            i++
            j++
        }
        if (count >= 5) return true

        // 反对角线检查
        count = 1
        i = x - 1
        j = y + 1
        while (i >= 0 && j < GRID_SIZE && chessboard[i][j] == player) {
            count++
            i--
            j++
        }
        i = x + 1
        j = y - 1
        while (i < GRID_SIZE && j >= 0 && chessboard[i][j] == player) {
            count++
            i++
            j--
        }
        if (count >= 5) return true

        return false
    }

    private fun checkDraw(): Boolean {
        for (i in 0 until GRID_SIZE) {
            for (j in 0 until GRID_SIZE) {
                if (chessboard[i][j] == 0) {
                    return false
                }
            }
        }
        return true
    }

    fun restart() {
        for (i in 0 until GRID_SIZE) {
            for (j in 0 until GRID_SIZE) {
                chessboard[i][j] = 0
            }
        }
        currentPlayer = 1
        gameOver = false
        invalidate()
        onPlayerChangedListener?.onPlayerChanged(currentPlayer)
    }

    fun undo() {
        // 简单的悔棋实现，实际项目中需要记录历史步骤
    }

    fun getCurrentPlayer(): Int {
        return currentPlayer
    }
}