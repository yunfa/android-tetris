package com.example.tetris.model

/**
 * 游戏状态
 */
data class GameState(
    val board: GameBoard = GameBoard(),
    val currentTetromino: Tetromino? = null,
    val currentX: Int = 0,
    val currentY: Int = 0,
    val nextTetromino: Tetromino? = null,
    val score: Int = 0,
    val level: Int = 1,
    val linesCleared: Int = 0,
    val isGameOver: Boolean = false,
    val isPaused: Boolean = false
) {
    /**
     * 获取当前方块下落的速度（毫秒）
     */
    fun getDropInterval(): Long {
        return maxOf(100L, 1000L - (level - 1) * 100L)
    }
}
