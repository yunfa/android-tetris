package com.example.tetris.model

import androidx.compose.ui.graphics.Color

/**
 * 游戏棋盘
 */
class GameBoard(
    val width: Int = 10,
    val height: Int = 20
) {
    // 棋盘网格，null表示空格，Color表示已填充的颜色
    private val grid: Array<Array<Color?>> = Array(height) { Array(width) { null } }

    /**
     * 获取指定位置的颜色
     */
    fun getColor(x: Int, y: Int): Color? {
        if (x < 0 || x >= width || y < 0 || y >= height) return null
        return grid[y][x]
    }

    /**
     * 检查位置是否被占用
     */
    fun isOccupied(x: Int, y: Int): Boolean {
        if (x < 0 || x >= width || y < 0 || y >= height) return true
        return grid[y][x] != null
    }

    /**
     * 检查方块是否可以放置在指定位置
     */
    fun canPlaceTetromino(tetromino: Tetromino, offsetX: Int, offsetY: Int): Boolean {
        return tetromino.blocks.all { block ->
            val x = block.x + offsetX
            val y = block.y + offsetY
            x >= 0 && x < width && y >= 0 && y < height && grid[y][x] == null
        }
    }

    /**
     * 放置方块到棋盘
     */
    fun placeTetromino(tetromino: Tetromino, offsetX: Int, offsetY: Int) {
        tetromino.blocks.forEach { block ->
            val x = block.x + offsetX
            val y = block.y + offsetY
            if (x >= 0 && x < width && y >= 0 && y < height) {
                grid[y][x] = tetromino.color
            }
        }
    }

    /**
     * 清除已填满的行，返回清除的行数
     */
    fun clearFullLines(): Int {
        var clearedLines = 0
        var y = height - 1
        while (y >= 0) {
            if (isLineFull(y)) {
                removeLine(y)
                clearedLines++
                // 不减y，因为上面的行下移了
            } else {
                y--
            }
        }
        return clearedLines
    }

    /**
     * 检查一行是否已填满
     */
    private fun isLineFull(y: Int): Boolean {
        return grid[y].all { it != null }
    }

    /**
     * 移除一行并让上面的行下落
     */
    private fun removeLine(lineY: Int) {
        for (y in lineY downTo 1) {
            grid[y] = grid[y - 1].copyOf()
        }
        grid[0] = Array(width) { null }
    }

    /**
     * 清空棋盘
     */
    fun clear() {
        for (y in 0 until height) {
            for (x in 0 until width) {
                grid[y][x] = null
            }
        }
    }

    /**
     * 复制棋盘状态
     */
    fun copy(): GameBoard {
        val newBoard = GameBoard(width, height)
        for (y in 0 until height) {
            for (x in 0 until width) {
                newBoard.grid[y][x] = this.grid[y][x]
            }
        }
        return newBoard
    }

    /**
     * 获取完整的网格数据用于UI渲染
     */
    fun getGrid(): Array<Array<Color?>> {
        return grid.map { it.copyOf() }.toTypedArray()
    }
}
