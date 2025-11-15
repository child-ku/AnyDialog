package pers.goweii.tetris.game

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.view.View

class TetrisGame(private val view: View) {

    companion object {
        const val BOARD_WIDTH = 10
        const val BOARD_HEIGHT = 20
        const val BLOCK_SIZE = 30
    }

    private val board = Array(BOARD_HEIGHT) { IntArray(BOARD_WIDTH) }
    private var currentPiece: TetrisPiece? = null
    private var currentX: Int = 0
    private var currentY: Int = 0
    private var score = 0
    private var level = 1
    private var lines = 0

    private val paint = Paint().apply {
        style = Paint.Style.FILL
        strokeWidth = 2f
    }

    init {
        spawnPiece()
    }

    private fun spawnPiece() {
        currentPiece = TetrisPiece.random()
        currentX = BOARD_WIDTH / 2 - currentPiece!!.shape[0].size / 2
        currentY = 0
    }

    fun draw(canvas: Canvas) {
        // 绘制游戏板
        for (y in 0 until BOARD_HEIGHT) {
            for (x in 0 until BOARD_WIDTH) {
                if (board[y][x] != 0) {
                    paint.color = Color.rgb(100, 100, 100)
                    canvas.drawRect(
                        x * BLOCK_SIZE.toFloat(),
                        y * BLOCK_SIZE.toFloat(),
                        (x + 1) * BLOCK_SIZE.toFloat(),
                        (y + 1) * BLOCK_SIZE.toFloat(),
                        paint
                    )
                }
            }
        }
        // 绘制当前方块
        currentPiece?.let { piece ->
            paint.color = Color.RED
            for (y in piece.shape.indices) {
                for (x in piece.shape[y].indices) {
                    if (piece.shape[y][x] != 0) {
                        canvas.drawRect(
                            (currentX + x) * BLOCK_SIZE.toFloat(),
                            (currentY + y) * BLOCK_SIZE.toFloat(),
                            (currentX + x + 1) * BLOCK_SIZE.toFloat(),
                            (currentY + y + 1) * BLOCK_SIZE.toFloat(),
                            paint
                        )
                    }
                }
            }
        }
    }

    fun moveLeft() {
        if (canMove(currentX - 1, currentY, currentPiece?.shape ?: return)) {
            currentX--
            view.invalidate()
        }
    }

    fun moveRight() {
        if (canMove(currentX + 1, currentY, currentPiece?.shape ?: return)) {
            currentX++
            view.invalidate()
        }
    }

    fun moveDown() {
        if (canMove(currentX, currentY + 1, currentPiece?.shape ?: return)) {
            currentY++
            view.invalidate()
        } else {
            mergePiece()
            var linesCleared = clearLines()
            if (linesCleared > 0) {
                lines += linesCleared
                score += when (linesCleared) {
                    1 -> 100 * level
                    2 -> 300 * level
                    3 -> 500 * level
                    4 -> 800 * level
                    else -> 0
                }
                level = lines / 10 + 1
                view.invalidate()
            }
            spawnPiece()
        }
    }

    fun drop() {
        while (canMove(currentX, currentY + 1, currentPiece?.shape ?: return)) {
            currentY++
        }
        mergePiece()
        var linesCleared = clearLines()
        if (linesCleared > 0) {
            lines += linesCleared
            score += when (linesCleared) {
                1 -> 100 * level
                2 -> 300 * level
                3 -> 500 * level
                4 -> 800 * level
                else -> 0
            }
            level = lines / 10 + 1
            view.invalidate()
        }
        spawnPiece()
    }

    fun rotate() {
        currentPiece?.let { piece ->
            val rotated = piece.rotate()
            if (canMove(currentX, currentY, rotated)) {
                currentPiece = piece.copy(shape = rotated)
                view.invalidate()
            }
        }
    }

    private fun canMove(x: Int, y: Int, shape: Array<IntArray>): Boolean {
        for (i in shape.indices) {
            for (j in shape[i].indices) {
                if (shape[i][j] != 0) {
                    val newX = x + j
                    val newY = y + i
                    if (newX < 0 || newX >= BOARD_WIDTH || newY >= BOARD_HEIGHT) {
                        return false
                    }
                    if (newY >= 0 && board[newY][newX] != 0) {
                        return false
                    }
                }
            }
        }
        return true
    }

    private fun mergePiece() {
        currentPiece?.let { piece ->
            for (i in piece.shape.indices) {
                for (j in piece.shape[i].indices) {
                    if (piece.shape[i][j] != 0) {
                        val newY = currentY + i
                        val newX = currentX + j
                        if (newY >= 0 && newY < BOARD_HEIGHT && newX >= 0 && newX < BOARD_WIDTH) {
                            board[newY][newX] = 1
                        }
                    }
                }
            }
        }
    }

    private fun clearLines(): Int {
        var linesCleared = 0
        for (y in BOARD_HEIGHT - 1 downTo 0) {
            var full = true
            for (x in 0 until BOARD_WIDTH) {
                if (board[y][x] == 0) {
                    full = false
                    break
                }
            }
            if (full) {
                for (yy in y downTo 1) {
                    System.arraycopy(board[yy - 1], 0, board[yy], 0, BOARD_WIDTH)
                }
                board[0] = IntArray(BOARD_WIDTH)
                linesCleared++
                y++ // 重新检查当前行
            }
        }
        return linesCleared
    }
}

data class TetrisPiece(val shape: Array<IntArray>) {
    fun rotate(): Array<IntArray> {
        val size = shape.size
        val rotated = Array(size) { IntArray(size) }
        for (i in 0 until size) {
            for (j in 0 until size) {
                rotated[i][j] = shape[size - j - 1][i]
            }
        }
        return rotated
    }

    companion object {
        val I = arrayOf(
            intArrayOf(0, 0, 0, 0),
            intArrayOf(1, 1, 1, 1),
            intArrayOf(0, 0, 0, 0),
            intArrayOf(0, 0, 0, 0)
        )

        val O = arrayOf(
            intArrayOf(1, 1),
            intArrayOf(1, 1)
        )

        val T = arrayOf(
            intArrayOf(0, 1, 0),
            intArrayOf(1, 1, 1),
            intArrayOf(0, 0, 0)
        )

        val S = arrayOf(
            intArrayOf(0, 1, 1),
            intArrayOf(1, 1, 0),
            intArrayOf(0, 0, 0)
        )

        val Z = arrayOf(
            intArrayOf(1, 1, 0),
            intArrayOf(0, 1, 1),
            intArrayOf(0, 0, 0)
        )

        val J = arrayOf(
            intArrayOf(1, 0, 0),
            intArrayOf(1, 1, 1),
            intArrayOf(0, 0, 0)
        )

        val L = arrayOf(
            intArrayOf(0, 0, 1),
            intArrayOf(1, 1, 1),
            intArrayOf(0, 0, 0)
        )

        fun random(): TetrisPiece {
            val pieces = listOf(I, O, T, S, Z, J, L)
            return TetrisPiece(pieces.random())
        }
    }
}