package com.example.tetris.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tetris.model.GameBoard
import com.example.tetris.model.GameState
import com.example.tetris.model.Tetromino
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Tetris游戏ViewModel
 */
class TetrisViewModel : ViewModel() {
    private val _gameState = MutableStateFlow(GameState())
    val gameState: StateFlow<GameState> = _gameState.asStateFlow()

    private var gameLoopJob: Job? = null

    init {
        startNewGame()
    }

    /**
     * 开始新游戏
     */
    fun startNewGame() {
        gameLoopJob?.cancel()
        
        val board = GameBoard()
        val firstTetromino = Tetromino.createRandom()
        val nextTetromino = Tetromino.createRandom()
        
        _gameState.value = GameState(
            board = board,
            currentTetromino = firstTetromino,
            currentX = 3, // 居中位置
            currentY = 0,
            nextTetromino = nextTetromino,
            score = 0,
            level = 1,
            linesCleared = 0,
            isGameOver = false,
            isPaused = false
        )
        
        startGameLoop()
    }

    /**
     * 启动游戏循环
     */
    private fun startGameLoop() {
        gameLoopJob = viewModelScope.launch {
            while (!_gameState.value.isGameOver) {
                if (!_gameState.value.isPaused) {
                    delay(_gameState.value.getDropInterval())
                    moveDown()
                } else {
                    delay(100)
                }
            }
        }
    }

    /**
     * 左移
     */
    fun moveLeft() {
        val state = _gameState.value
        if (state.isGameOver || state.isPaused || state.currentTetromino == null) return

        val newX = state.currentX - 1
        if (state.board.canPlaceTetromino(state.currentTetromino, newX, state.currentY)) {
            _gameState.value = state.copy(currentX = newX)
        }
    }

    /**
     * 右移
     */
    fun moveRight() {
        val state = _gameState.value
        if (state.isGameOver || state.isPaused || state.currentTetromino == null) return

        val newX = state.currentX + 1
        if (state.board.canPlaceTetromino(state.currentTetromino, newX, state.currentY)) {
            _gameState.value = state.copy(currentX = newX)
        }
    }

    /**
     * 下移
     */
    fun moveDown() {
        val state = _gameState.value
        if (state.isGameOver || state.isPaused || state.currentTetromino == null) return

        val newY = state.currentY + 1
        if (state.board.canPlaceTetromino(state.currentTetromino, state.currentX, newY)) {
            _gameState.value = state.copy(currentY = newY)
        } else {
            // 无法下移，固定方块
            lockTetromino()
        }
    }

    /**
     * 快速下落
     */
    fun drop() {
        val state = _gameState.value
        if (state.isGameOver || state.isPaused || state.currentTetromino == null) return

        var newY = state.currentY
        while (state.board.canPlaceTetromino(state.currentTetromino, state.currentX, newY + 1)) {
            newY++
        }
        _gameState.value = state.copy(currentY = newY)
        lockTetromino()
    }

    /**
     * 旋转
     */
    fun rotate() {
        val state = _gameState.value
        if (state.isGameOver || state.isPaused || state.currentTetromino == null) return

        val rotatedTetromino = state.currentTetromino.rotate()
        if (state.board.canPlaceTetromino(rotatedTetromino, state.currentX, state.currentY)) {
            _gameState.value = state.copy(currentTetromino = rotatedTetromino)
        } else {
            // 尝试墙踢（wall kick）
            for (dx in listOf(-1, 1, -2, 2)) {
                if (state.board.canPlaceTetromino(rotatedTetromino, state.currentX + dx, state.currentY)) {
                    _gameState.value = state.copy(
                        currentTetromino = rotatedTetromino,
                        currentX = state.currentX + dx
                    )
                    return
                }
            }
        }
    }

    /**
     * 固定方块到棋盘
     */
    private fun lockTetromino() {
        val state = _gameState.value
        if (state.currentTetromino == null) return

        // 复制棋盘并放置方块
        val newBoard = state.board.copy()
        newBoard.placeTetromino(state.currentTetromino, state.currentX, state.currentY)

        // 清除满行
        val clearedLines = newBoard.clearFullLines()
        val newLinesCleared = state.linesCleared + clearedLines
        val newScore = state.score + calculateScore(clearedLines, state.level)
        val newLevel = 1 + newLinesCleared / 10

        // 生成新方块
        val newTetromino = state.nextTetromino ?: Tetromino.createRandom()
        val nextTetromino = Tetromino.createRandom()
        val startX = 3
        val startY = 0

        // 检查游戏是否结束
        val isGameOver = !newBoard.canPlaceTetromino(newTetromino, startX, startY)

        _gameState.value = state.copy(
            board = newBoard,
            currentTetromino = if (isGameOver) null else newTetromino,
            currentX = startX,
            currentY = startY,
            nextTetromino = nextTetromino,
            score = newScore,
            level = newLevel,
            linesCleared = newLinesCleared,
            isGameOver = isGameOver
        )
    }

    /**
     * 计算分数
     */
    private fun calculateScore(lines: Int, level: Int): Int {
        return when (lines) {
            1 -> 40 * level
            2 -> 100 * level
            3 -> 300 * level
            4 -> 1200 * level
            else -> 0
        }
    }

    /**
     * 暂停/继续游戏
     */
    fun togglePause() {
        val state = _gameState.value
        if (!state.isGameOver) {
            _gameState.value = state.copy(isPaused = !state.isPaused)
        }
    }

    override fun onCleared() {
        super.onCleared()
        gameLoopJob?.cancel()
    }
}
