package pers.goweii.anydialog.chess

import java.util.*

class ChessBoard {
    companion object {
        const val EMPTY = 0
        const val RED_KING = 1
        const val RED_ADVISOR = 2
        const val RED_ELEPHANT = 3
        const val RED_HORSE = 4
        const val RED_CHARIOT = 5
        const val RED_CANNON = 6
        const val RED_SOLDIER = 7
        const val BLACK_KING = 8
        const val BLACK_ADVISOR = 9
        const val BLACK_ELEPHANT = 10
        const val BLACK_HORSE = 11
        const val BLACK_CHARIOT = 12
        const val BLACK_CANNON = 13
        const val BLACK_SOLDIER = 14

        const val RED = 1
        const val BLACK = 2
    }

    var board: Array<IntArray> = Array(10) { IntArray(9) }
    var currentPlayer: Int = RED
    var moveHistory: MutableList<String> = mutableListOf()
    var startTime: Long = System.currentTimeMillis()
    var endTime: Long = 0
    var winner: Int = 0

    init {
        initBoard()
    }

    private fun initBoard() {
        // 红方棋子
        board[0][0] = RED_CHARIOT
        board[0][1] = RED_HORSE
        board[0][2] = RED_ELEPHANT
        board[0][3] = RED_ADVISOR
        board[0][4] = RED_KING
        board[0][5] = RED_ADVISOR
        board[0][6] = RED_ELEPHANT
        board[0][7] = RED_HORSE
        board[0][8] = RED_CHARIOT
        board[2][1] = RED_CANNON
        board[2][7] = RED_CANNON
        for (i in 0 until 9) {
            board[3][i] = RED_SOLDIER
        }

        // 黑方棋子
        board[9][0] = BLACK_CHARIOT
        board[9][1] = BLACK_HORSE
        board[9][2] = BLACK_ELEPHANT
        board[9][3] = BLACK_ADVISOR
        board[9][4] = BLACK_KING
        board[9][5] = BLACK_ADVISOR
        board[9][6] = BLACK_ELEPHANT
        board[9][7] = BLACK_HORSE
        board[9][8] = BLACK_CHARIOT
        board[7][1] = BLACK_CANNON
        board[7][7] = BLACK_CANNON
        for (i in 0 until 9) {
            board[6][i] = BLACK_SOLDIER
        }
    }

    fun reset() {
        initBoard()
        currentPlayer = RED
        moveHistory.clear()
        startTime = System.currentTimeMillis()
        endTime = 0
        winner = 0
    }

    fun isRedPiece(piece: Int): Boolean {
        return piece in 1..7
    }

    fun isBlackPiece(piece: Int): Boolean {
        return piece in 8..14
    }

    fun isEnemy(piece1: Int, piece2: Int): Boolean {
        return (isRedPiece(piece1) && isBlackPiece(piece2)) || (isBlackPiece(piece1) && isRedPiece(piece2))
    }

    fun canMove(fromRow: Int, fromCol: Int, toRow: Int, toCol: Int): Boolean {
        val piece = board[fromRow][fromCol]
        if (piece == EMPTY) return false

        // 检查是否是当前玩家的棋子
        if ((currentPlayer == RED && !isRedPiece(piece)) || (currentPlayer == BLACK && !isBlackPiece(piece))) {
            return false
        }

        // 检查目标位置是否是自己的棋子
        val targetPiece = board[toRow][toCol]
        if (targetPiece != EMPTY && !isEnemy(piece, targetPiece)) {
            return false
        }

        // 不同棋子的移动规则
        when (piece) {
            RED_KING, BLACK_KING -> return canMoveKing(fromRow, fromCol, toRow, toCol)
            RED_ADVISOR, BLACK_ADVISOR -> return canMoveAdvisor(fromRow, fromCol, toRow, toCol)
            RED_ELEPHANT, BLACK_ELEPHANT -> return canMoveElephant(fromRow, fromCol, toRow, toCol)
            RED_HORSE, BLACK_HORSE -> return canMoveHorse(fromRow, fromCol, toRow, toCol)
            RED_CHARIOT, BLACK_CHARIOT -> return canMoveChariot(fromRow, fromCol, toRow, toCol)
            RED_CANNON, BLACK_CANNON -> return canMoveCannon(fromRow, fromCol, toRow, toCol)
            RED_SOLDIER, BLACK_SOLDIER -> return canMoveSoldier(fromRow, fromCol, toRow, toCol)
        }
        return false
    }

    private fun canMoveKing(fromRow: Int, fromCol: Int, toRow: Int, toCol: Int): Boolean {
        // 帅/将只能在九宫格内移动
        val isRedKing = board[fromRow][fromCol] == RED_KING
        val minRow = if (isRedKing) 0 else 7
        val maxRow = if (isRedKing) 2 else 9
        val minCol = 3
        val maxCol = 5

        if (toRow !in minRow..maxRow || toCol !in minCol..maxCol) return false

        // 只能走一步
        val rowDiff = Math.abs(toRow - fromRow)
        val colDiff = Math.abs(toCol - fromCol)
        return (rowDiff == 1 && colDiff == 0) || (rowDiff == 0 && colDiff == 1)
    }

    private fun canMoveAdvisor(fromRow: Int, fromCol: Int, toRow: Int, toCol: Int): Boolean {
        // 士只能在九宫格内走斜线
        val isRed = board[fromRow][fromCol] == RED_ADVISOR
        val minRow = if (isRed) 0 else 7
        val maxRow = if (isRed) 2 else 9
        val minCol = 3
        val maxCol = 5

        if (toRow !in minRow..maxRow || toCol !in minCol..maxCol) return false

        // 走斜线，距离为√2
        val rowDiff = Math.abs(toRow - fromRow)
        val colDiff = Math.abs(toCol - fromCol)
        return rowDiff == 1 && colDiff == 1
    }

    private fun canMoveElephant(fromRow: Int, fromCol: Int, toRow: Int, toCol: Int): Boolean {
        // 象只能走田字
        val rowDiff = Math.abs(toRow - fromRow)
        val colDiff = Math.abs(toCol - fromCol)
        if (rowDiff != 2 || colDiff != 2) return false

        // 不能过河
        val isRed = board[fromRow][fromCol] == RED_ELEPHANT
        if (isRed && toRow > 4) return false
        if (!isRed && toRow < 5) return false

        // 田字中心不能有棋子
        val centerRow = (fromRow + toRow) / 2
        val centerCol = (fromCol + toCol) / 2
        return board[centerRow][centerCol] == EMPTY
    }

    private fun canMoveHorse(fromRow: Int, fromCol: Int, toRow: Int, toCol: Int): Boolean {
        // 马走日字
        val rowDiff = Math.abs(toRow - fromRow)
        val colDiff = Math.abs(toCol - fromCol)
        if (!(rowDiff == 1 && colDiff == 2 || rowDiff == 2 && colDiff == 1)) return false

        // 检查绊马腿
        if (rowDiff == 2) {
            val middleRow = (fromRow + toRow) / 2
            if (board[middleRow][fromCol] != EMPTY) return false
        } else {
            val middleCol = (fromCol + toCol) / 2
            if (board[fromRow][middleCol] != EMPTY) return false
        }
        return true
    }

    private fun canMoveChariot(fromRow: Int, fromCol: Int, toRow: Int, toCol: Int): Boolean {
        // 车走直线
        if (fromRow != toRow && fromCol != toCol) return false

        // 检查路径上是否有棋子
        if (fromRow == toRow) {
            val start = Math.min(fromCol, toCol) + 1
            val end = Math.max(fromCol, toCol)
            for (i in start until end) {
                if (board[fromRow][i] != EMPTY) return false
            }
        } else {
            val start = Math.min(fromRow, toRow) + 1
            val end = Math.max(fromRow, toRow)
            for (i in start until end) {
                if (board[i][fromCol] != EMPTY) return false
            }
        }
        return true
    }

    private fun canMoveCannon(fromRow: Int, fromCol: Int, toRow: Int, toCol: Int): Boolean {
        // 炮走直线
        if (fromRow != toRow && fromCol != toCol) return false

        val targetPiece = board[toRow][toCol]
        val isCapture = targetPiece != EMPTY

        // 计算中间棋子数量
        var count = 0
        if (fromRow == toRow) {
            val start = Math.min(fromCol, toCol) + 1
            val end = Math.max(fromCol, toCol)
            for (i in start until end) {
                if (board[fromRow][i] != EMPTY) count++
            }
        } else {
            val start = Math.min(fromRow, toRow) + 1
            val end = Math.max(fromRow, toRow)
            for (i in start until end) {
                if (board[i][fromCol] != EMPTY) count++
            }
        }

        // 吃子需要一个炮架，不吃子需要没有炮架
        return if (isCapture) count == 1 else count == 0
    }

    private fun canMoveSoldier(fromRow: Int, fromCol: Int, toRow: Int, toCol: Int): Boolean {
        val isRed = board[fromRow][fromCol] == RED_SOLDIER
        val rowDiff = toRow - fromRow
        val colDiff = Math.abs(toCol - fromCol)

        // 未过河只能向前
        if ((isRed && fromRow < 5) || (!isRed && fromRow > 4)) {
            if (isRed && rowDiff != 1) return false
            if (!isRed && rowDiff != -1) return false
            if (colDiff != 0) return false
        } else {
            // 过河后可以左右前
            if (isRed && rowDiff < 0) return false
            if (!isRed && rowDiff > 0) return false
            if (Math.abs(rowDiff) + colDiff != 1) return false
        }
        return true
    }

    fun move(fromRow: Int, fromCol: Int, toRow: Int, toCol: Int): Boolean {
        if (!canMove(fromRow, fromCol, toRow, toCol)) return false

        // 记录走棋
        val move = "${System.currentTimeMillis()},$currentPlayer,$fromRow,$fromCol,$toRow,$toCol"
        moveHistory.add(move)

        // 移动棋子
        board[toRow][toCol] = board[fromRow][fromCol]
        board[fromRow][fromCol] = EMPTY

        // 切换玩家
        currentPlayer = if (currentPlayer == RED) BLACK else RED

        return true
    }

    fun getPieceName(piece: Int): String {
        return when (piece) {
            RED_KING -> "帅"
            RED_ADVISOR -> "仕"
            RED_ELEPHANT -> "相"
            RED_HORSE -> "马"
            RED_CHARIOT -> "车"
            RED_CANNON -> "炮"
            RED_SOLDIER -> "兵"
            BLACK_KING -> "将"
            BLACK_ADVISOR -> "士"
            BLACK_ELEPHANT -> "象"
            BLACK_HORSE -> "馬"
            BLACK_CHARIOT -> "車"
            BLACK_CANNON -> "砲"
            BLACK_SOLDIER -> "卒"
            else -> ""
        }
    }
}
