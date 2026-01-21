package com.example.tetris.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.tetris.model.GameBoard
import com.example.tetris.model.Position
import com.example.tetris.model.Tetromino

/**
 * 游戏棋盘组件
 */
@Composable
fun GameBoardView(
    board: GameBoard,
    currentTetromino: Tetromino?,
    currentX: Int,
    currentY: Int,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .aspectRatio(board.width.toFloat() / board.height.toFloat())
            .background(Color(0xFF000000))
            .border(2.dp, Color.Gray)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cellWidth = size.width / board.width
            val cellHeight = size.height / board.height

            // 绘制棋盘上的已固定方块
            for (y in 0 until board.height) {
                for (x in 0 until board.width) {
                    val color = board.getColor(x, y)
                    if (color != null) {
                        drawCell(x, y, color, cellWidth, cellHeight)
                    }
                }
            }

            // 绘制当前下落的方块
            currentTetromino?.let { tetromino ->
                tetromino.blocks.forEach { block ->
                    val x = block.x + currentX
                    val y = block.y + currentY
                    if (x >= 0 && x < board.width && y >= 0 && y < board.height) {
                        drawCell(x, y, tetromino.color, cellWidth, cellHeight)
                    }
                }
            }

            // 绘制网格线
            for (x in 0..board.width) {
                drawLine(
                    color = Color.DarkGray.copy(alpha = 0.3f),
                    start = Offset(x * cellWidth, 0f),
                    end = Offset(x * cellWidth, size.height),
                    strokeWidth = 1f
                )
            }
            for (y in 0..board.height) {
                drawLine(
                    color = Color.DarkGray.copy(alpha = 0.3f),
                    start = Offset(0f, y * cellHeight),
                    end = Offset(size.width, y * cellHeight),
                    strokeWidth = 1f
                )
            }
        }
    }
}

/**
 * Canvas绘制扩展函数：绘制单个方块
 */
private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawCell(
    x: Int,
    y: Int,
    color: Color,
    cellWidth: Float,
    cellHeight: Float
) {
    val left = x * cellWidth
    val top = y * cellHeight
    val padding = 1f

    // 绘制方块主体
    drawRect(
        color = color,
        topLeft = Offset(left + padding, top + padding),
        size = Size(cellWidth - padding * 2, cellHeight - padding * 2)
    )

    // 绘制方块高光（左上）
    drawRect(
        color = color.copy(alpha = 0.5f),
        topLeft = Offset(left + padding, top + padding),
        size = Size(cellWidth - padding * 2, 2f)
    )
    drawRect(
        color = color.copy(alpha = 0.5f),
        topLeft = Offset(left + padding, top + padding),
        size = Size(2f, cellHeight - padding * 2)
    )

    // 绘制方块阴影（右下）
    drawRect(
        color = Color.Black.copy(alpha = 0.3f),
        topLeft = Offset(left + cellWidth - padding - 2f, top + padding),
        size = Size(2f, cellHeight - padding * 2)
    )
    drawRect(
        color = Color.Black.copy(alpha = 0.3f),
        topLeft = Offset(left + padding, top + cellHeight - padding - 2f),
        size = Size(cellWidth - padding * 2, 2f)
    )
}

/**
 * 下一个方块预览组件
 */
@Composable
fun NextTetrominoView(
    tetromino: Tetromino?,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(100.dp)
            .background(Color(0xFF000000))
            .border(2.dp, Color.Gray)
    ) {
        tetromino?.let {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val gridSize = 4
                val cellSize = size.width / gridSize

                // 计算方块的边界以居中显示
                val minX = it.blocks.minOf { pos -> pos.x }
                val maxX = it.blocks.maxOf { pos -> pos.x }
                val minY = it.blocks.minOf { pos -> pos.y }
                val maxY = it.blocks.maxOf { pos -> pos.y }
                
                val width = maxX - minX + 1
                val height = maxY - minY + 1
                val offsetX = (gridSize - width) / 2f - minX
                val offsetY = (gridSize - height) / 2f - minY

                it.blocks.forEach { block ->
                    val x = block.x + offsetX
                    val y = block.y + offsetY
                    drawCell(
                        x.toInt(),
                        y.toInt(),
                        it.color,
                        cellSize,
                        cellSize
                    )
                }
            }
        }
    }
}
