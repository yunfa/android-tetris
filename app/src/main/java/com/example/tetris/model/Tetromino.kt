package com.example.tetris.model

import androidx.compose.ui.graphics.Color

/**
 * 方块形状类型
 */
enum class TetrominoType {
    I, O, T, S, Z, J, L
}

/**
 * 方块位置
 */
data class Position(val x: Int, val y: Int)

/**
 * 俄罗斯方块
 */
data class Tetromino(
    val type: TetrominoType,
    val blocks: List<Position>,
    val color: Color,
    val rotationState: Int = 0
) {
    companion object {
        // 方块颜色定义
        private val colors = mapOf(
            TetrominoType.I to Color(0xFF00F0F0),
            TetrominoType.O to Color(0xFFF0F000),
            TetrominoType.T to Color(0xFFA000F0),
            TetrominoType.S to Color(0xFF00F000),
            TetrominoType.Z to Color(0xFFF00000),
            TetrominoType.J to Color(0xFF0000F0),
            TetrominoType.L to Color(0xFFF0A000)
        )

        // I形状 (4个旋转状态)
        private val shapeI = listOf(
            listOf(Position(0, 1), Position(1, 1), Position(2, 1), Position(3, 1)),
            listOf(Position(2, 0), Position(2, 1), Position(2, 2), Position(2, 3)),
            listOf(Position(0, 2), Position(1, 2), Position(2, 2), Position(3, 2)),
            listOf(Position(1, 0), Position(1, 1), Position(1, 2), Position(1, 3))
        )

        // O形状 (不旋转)
        private val shapeO = listOf(
            listOf(Position(0, 0), Position(1, 0), Position(0, 1), Position(1, 1))
        )

        // T形状
        private val shapeT = listOf(
            listOf(Position(1, 0), Position(0, 1), Position(1, 1), Position(2, 1)),
            listOf(Position(1, 0), Position(1, 1), Position(2, 1), Position(1, 2)),
            listOf(Position(0, 1), Position(1, 1), Position(2, 1), Position(1, 2)),
            listOf(Position(1, 0), Position(0, 1), Position(1, 1), Position(1, 2))
        )

        // S形状
        private val shapeS = listOf(
            listOf(Position(1, 0), Position(2, 0), Position(0, 1), Position(1, 1)),
            listOf(Position(1, 0), Position(1, 1), Position(2, 1), Position(2, 2)),
            listOf(Position(1, 1), Position(2, 1), Position(0, 2), Position(1, 2)),
            listOf(Position(0, 0), Position(0, 1), Position(1, 1), Position(1, 2))
        )

        // Z形状
        private val shapeZ = listOf(
            listOf(Position(0, 0), Position(1, 0), Position(1, 1), Position(2, 1)),
            listOf(Position(2, 0), Position(1, 1), Position(2, 1), Position(1, 2)),
            listOf(Position(0, 1), Position(1, 1), Position(1, 2), Position(2, 2)),
            listOf(Position(1, 0), Position(0, 1), Position(1, 1), Position(0, 2))
        )

        // J形状
        private val shapeJ = listOf(
            listOf(Position(0, 0), Position(0, 1), Position(1, 1), Position(2, 1)),
            listOf(Position(1, 0), Position(2, 0), Position(1, 1), Position(1, 2)),
            listOf(Position(0, 1), Position(1, 1), Position(2, 1), Position(2, 2)),
            listOf(Position(1, 0), Position(1, 1), Position(0, 2), Position(1, 2))
        )

        // L形状
        private val shapeL = listOf(
            listOf(Position(2, 0), Position(0, 1), Position(1, 1), Position(2, 1)),
            listOf(Position(1, 0), Position(1, 1), Position(1, 2), Position(2, 2)),
            listOf(Position(0, 1), Position(1, 1), Position(2, 1), Position(0, 2)),
            listOf(Position(0, 0), Position(1, 0), Position(1, 1), Position(1, 2))
        )

        /**
         * 创建随机方块
         */
        fun createRandom(): Tetromino {
            val type = TetrominoType.values().random()
            return create(type)
        }

        /**
         * 创建指定类型的方块
         */
        fun create(type: TetrominoType): Tetromino {
            val shapes = when (type) {
                TetrominoType.I -> shapeI
                TetrominoType.O -> shapeO
                TetrominoType.T -> shapeT
                TetrominoType.S -> shapeS
                TetrominoType.Z -> shapeZ
                TetrominoType.J -> shapeJ
                TetrominoType.L -> shapeL
            }
            return Tetromino(
                type = type,
                blocks = shapes[0],
                color = colors[type]!!,
                rotationState = 0
            )
        }
    }

    /**
     * 旋转方块
     */
    fun rotate(): Tetromino {
        val shapes = when (type) {
            TetrominoType.I -> Companion.shapeI
            TetrominoType.O -> return this // O型不需要旋转
            TetrominoType.T -> Companion.shapeT
            TetrominoType.S -> Companion.shapeS
            TetrominoType.Z -> Companion.shapeZ
            TetrominoType.J -> Companion.shapeJ
            TetrominoType.L -> Companion.shapeL
        }
        val nextRotation = (rotationState + 1) % shapes.size
        return copy(blocks = shapes[nextRotation], rotationState = nextRotation)
    }

    /**
     * 移动方块
     */
    fun move(dx: Int, dy: Int): Tetromino {
        return copy(blocks = blocks.map { Position(it.x + dx, it.y + dy) })
    }
}
