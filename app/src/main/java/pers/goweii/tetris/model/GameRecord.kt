package pers.goweii.tetris.model

data class GameRecord(
    val id: Long = 0,
    val time: Long,
    val score: Int,
    val level: Int,
    val lines: Int,
    val data: String
)